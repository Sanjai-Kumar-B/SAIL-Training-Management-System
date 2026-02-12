package com.psu.training.governance.domain;

import java.util.Map;
import java.util.Set;

/**
 * Program state machine transition rules.
 * 
 * Defines valid state transitions for program lifecycle.
 * Enforced at service layer before any status change.
 * 
 * Design Philosophy:
 * - Explicit is better than implicit
 * - Fail fast on invalid transitions
 * - Complete audit trail of all attempts
 */
public class ProgramStateTransitionRules {

    /**
     * Valid state transitions map.
     * Key: Current status
     * Value: Set of allowed next statuses
     */
    private static final Map<ProgramStatus, Set<ProgramStatus>> VALID_TRANSITIONS = Map.ofEntries(
            // Planning Phase
            Map.entry(ProgramStatus.DRAFT, Set.of(
                    ProgramStatus.SCHEDULED,
                    ProgramStatus.CANCELLED)),

            Map.entry(ProgramStatus.SCHEDULED, Set.of(
                    ProgramStatus.NOMINATION_OPEN,
                    ProgramStatus.RESCHEDULED,
                    ProgramStatus.CANCELLED)),

            Map.entry(ProgramStatus.NOMINATION_OPEN, Set.of(
                    ProgramStatus.NOMINATION_CLOSED,
                    ProgramStatus.RESCHEDULED,
                    ProgramStatus.CANCELLED)),

            Map.entry(ProgramStatus.NOMINATION_CLOSED, Set.of(
                    ProgramStatus.READY_TO_START,
                    ProgramStatus.RESCHEDULED,
                    ProgramStatus.CANCELLED)),

            // Execution Phase
            Map.entry(ProgramStatus.READY_TO_START, Set.of(
                    ProgramStatus.IN_PROGRESS,
                    ProgramStatus.RESCHEDULED,
                    ProgramStatus.CANCELLED)),

            Map.entry(ProgramStatus.IN_PROGRESS, Set.of(
                    ProgramStatus.COMPLETED)),

            Map.entry(ProgramStatus.COMPLETED, Set.of(
                    ProgramStatus.ATTENDANCE_PENDING)),

            // Post-Execution Phase (Data Entry)
            Map.entry(ProgramStatus.ATTENDANCE_PENDING, Set.of(
                    ProgramStatus.ATTENDANCE_RECORDED)),

            Map.entry(ProgramStatus.ATTENDANCE_RECORDED, Set.of(
                    ProgramStatus.FEEDBACK_PENDING)),

            Map.entry(ProgramStatus.FEEDBACK_PENDING, Set.of(
                    ProgramStatus.FEEDBACK_RECORDED)),

            Map.entry(ProgramStatus.FEEDBACK_RECORDED, Set.of(
                    ProgramStatus.EFFECTIVENESS_PENDING)),

            Map.entry(ProgramStatus.EFFECTIVENESS_PENDING, Set.of(
                    ProgramStatus.EFFECTIVENESS_RECORDED)),

            Map.entry(ProgramStatus.EFFECTIVENESS_RECORDED, Set.of(
                    ProgramStatus.CLOSED)),

            // Special States
            Map.entry(ProgramStatus.RESCHEDULED, Set.of(
                    ProgramStatus.SCHEDULED // Reschedule creates new schedule
            )),

            // Terminal States (no further transitions)
            Map.entry(ProgramStatus.CANCELLED, Set.of()),
            Map.entry(ProgramStatus.CLOSED, Set.of()));

    /**
     * Check if transition from one status to another is valid.
     * 
     * @param from Current status
     * @param to   Target status
     * @return true if transition is allowed, false otherwise
     */
    public static boolean isValidTransition(ProgramStatus from, ProgramStatus to) {
        if (from == null || to == null) {
            return false;
        }

        Set<ProgramStatus> allowedTransitions = VALID_TRANSITIONS.get(from);
        return allowedTransitions != null && allowedTransitions.contains(to);
    }

    /**
     * Get all valid next statuses for a given current status.
     * 
     * @param currentStatus Current program status
     * @return Set of allowed next statuses
     */
    public static Set<ProgramStatus> getValidNextStatuses(ProgramStatus currentStatus) {
        return VALID_TRANSITIONS.getOrDefault(currentStatus, Set.of());
    }

    /**
     * Check if a status is terminal (no further transitions allowed).
     * 
     * @param status Status to check
     * @return true if terminal, false otherwise
     */
    public static boolean isTerminalStatus(ProgramStatus status) {
        return status != null && status.isTerminal();
    }

    /**
     * Get transition type based on from/to statuses.
     * 
     * @param from Current status
     * @param to   Target status
     * @return Appropriate transition type
     */
    public static TransitionType getTransitionType(ProgramStatus from, ProgramStatus to) {
        if (to == ProgramStatus.CANCELLED) {
            return TransitionType.CANCELLATION;
        } else if (to == ProgramStatus.RESCHEDULED || from == ProgramStatus.RESCHEDULED) {
            return TransitionType.RESCHEDULE;
        } else {
            return TransitionType.NORMAL;
        }
    }
}
