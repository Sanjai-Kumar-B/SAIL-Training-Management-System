package com.psu.training.program.domain;

/**
 * Program lifecycle states.
 * 
 * Valid state transitions:
 * CREATED → SCHEDULED → CONDUCTED → CLOSED
 * 
 * No backward transitions are allowed.
 * This enforces the business rule that programs follow a strict lifecycle.
 */
public enum ProgramStatus {
    /**
     * Program has been created but not yet scheduled
     */
    CREATED,

    /**
     * Program has been scheduled with a date and time
     */
    SCHEDULED,

    /**
     * Program has been conducted (in progress or completed)
     * Attendance can only be recorded in this state
     */
    CONDUCTED,

    /**
     * Program has been closed
     * Training history is generated only in this state
     */
    CLOSED;

    /**
     * Check if transition to another status is valid.
     * 
     * @param toStatus Target status
     * @return true if transition is valid
     */
    public boolean canTransitionTo(ProgramStatus toStatus) {
        if (this == toStatus) {
            return false; // No self-transition
        }

        return switch (this) {
            case CREATED -> toStatus == SCHEDULED;
            case SCHEDULED -> toStatus == CONDUCTED;
            case CONDUCTED -> toStatus == CLOSED;
            case CLOSED -> false; // No transitions from CLOSED
        };
    }

    /**
     * Get the next valid status in the lifecycle.
     * 
     * @return Next status, or null if no valid next status
     */
    public ProgramStatus getNextStatus() {
        return switch (this) {
            case CREATED -> SCHEDULED;
            case SCHEDULED -> CONDUCTED;
            case CONDUCTED -> CLOSED;
            case CLOSED -> null;
        };
    }
}
