package com.psu.training.governance.service;

import com.psu.training.attendance.AttendanceRepository;
import com.psu.training.effectiveness.EffectivenessRepository;
import com.psu.training.feedback.FeedbackRepository;
import com.psu.training.governance.domain.*;
import com.psu.training.governance.exception.BusinessRuleViolationException;
import com.psu.training.governance.exception.InvalidStateTransitionException;
import com.psu.training.governance.repository.GovernanceAuditLogRepository;
import com.psu.training.governance.repository.ProgramLifecycleRepository;
import com.psu.training.governance.repository.ProgramStateTransitionRepository;
import com.psu.training.nomination.DepartmentNominationRequestRepository;
import com.psu.training.nomination.NominationCampaignRepository;
import com.psu.training.nomination.NominationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing program lifecycle state machine.
 * 
 * Responsibilities:
 * - Initialize lifecycle for new programs
 * - Validate and execute state transitions
 * - Enforce business rules
 * - Record transition audit trail
 * - Update derived metrics
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProgramLifecycleService {

    private final ProgramLifecycleRepository lifecycleRepository;
    private final ProgramStateTransitionRepository transitionRepository;
    private final GovernanceAuditLogRepository auditLogRepository;
    private final NominationRepository nominationRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeedbackRepository feedbackRepository;
    private final EffectivenessRepository effectivenessRepository;

    /**
     * Initialize lifecycle for a new program.
     * 
     * @param programId Program ID
     * @param createdBy User creating the lifecycle
     * @return Created lifecycle
     */
    @Transactional
    public ProgramLifecycle initializeLifecycle(Long programId, String createdBy) {
        log.info("Initializing lifecycle for program {}", programId);

        // Check if lifecycle already exists
        if (lifecycleRepository.existsByProgramId(programId)) {
            throw new IllegalStateException("Lifecycle already exists for program " + programId);
        }

        ProgramLifecycle lifecycle = ProgramLifecycle.builder()
                .programId(programId)
                .currentStatus(ProgramStatus.DRAFT)
                .isOnSchedule(true)
                .isRescheduled(false)
                .rescheduledCount(0)
                .isCancelled(false)
                .nominationCount(0)
                .attendanceCount(0)
                .feedbackCount(0)
                .effectivenessCount(0)
                .createdDate(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        lifecycle = lifecycleRepository.save(lifecycle);
        if (lifecycle == null) {
            throw new IllegalStateException("Failed to save program lifecycle");
        }

        // Record initial transition
        recordTransition(
                programId,
                null,
                ProgramStatus.DRAFT,
                "Lifecycle initialized",
                createdBy,
                TransitionType.SYSTEM);

        log.info("Lifecycle initialized for program {} with status DRAFT", programId);
        return lifecycle;
    }

    /**
     * Transition program to new status with validation.
     * 
     * @param programId    Program ID
     * @param newStatus    Target status
     * @param reason       Reason for transition
     * @param transitionBy User performing transition
     * @return Updated lifecycle
     */
    @Transactional
    public ProgramLifecycle transitionStatus(
            Long programId,
            ProgramStatus newStatus,
            String reason,
            String transitionBy) {

        log.info("Attempting to transition program {} to status {}", programId, newStatus);

        // 1. Fetch current lifecycle
        ProgramLifecycle lifecycle = getByProgramId(programId);
        ProgramStatus currentStatus = lifecycle.getCurrentStatus();

        // 2. Validate transition
        if (!ProgramStateTransitionRules.isValidTransition(currentStatus, newStatus)) {
            String errorMsg = String.format(
                    "Invalid state transition from %s to %s for program %d",
                    currentStatus, newStatus, programId);
            log.error(errorMsg);

            // Record invalid transition attempt
            recordTransition(programId, currentStatus, newStatus, reason, transitionBy,
                    ProgramStateTransitionRules.getTransitionType(currentStatus, newStatus),
                    false, errorMsg);

            throw new InvalidStateTransitionException(errorMsg);
        }

        // 3. Apply business rules
        validateBusinessRules(lifecycle, newStatus);

        // 4. Record transition
        TransitionType transitionType = ProgramStateTransitionRules.getTransitionType(currentStatus, newStatus);
        recordTransition(programId, currentStatus, newStatus, reason, transitionBy, transitionType);

        // 5. Update lifecycle
        lifecycle.setPreviousStatus(currentStatus);
        lifecycle.setCurrentStatus(newStatus);
        lifecycle.setStatusChangedDate(LocalDateTime.now());
        lifecycle.setStatusChangedBy(transitionBy);
        lifecycle.setLastModifiedDate(LocalDateTime.now());
        lifecycle.setLastModifiedBy(transitionBy);

        // 6. Handle side effects
        handleStatusTransitionSideEffects(lifecycle, newStatus);

        lifecycle = lifecycleRepository.save(lifecycle);

        // 7. Record Governance Audit (Hardened Trail)
        recordGovernanceAudit(lifecycle, currentStatus, newStatus, reason, transitionBy);

        log.info("Program {} transitioned from {} to {}", programId, currentStatus, newStatus);
        return lifecycle;
    }

    /**
     * Get lifecycle by program ID.
     */
    public ProgramLifecycle getByProgramId(Long programId) {
        return lifecycleRepository.findByProgramId(programId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Lifecycle not found for program " + programId));
    }

    /**
     * Get lifecycle by program ID (optional).
     */
    public Optional<ProgramLifecycle> findByProgramId(Long programId) {
        return lifecycleRepository.findByProgramId(programId);
    }

    /**
     * Get all lifecycles by status.
     */
    public List<ProgramLifecycle> findByStatus(ProgramStatus status) {
        return lifecycleRepository.findByCurrentStatus(status);
    }

    /**
     * Get transition history for a program.
     */
    public List<ProgramStateTransition> getTransitionHistory(Long programId) {
        return transitionRepository.findByProgramIdOrderByTransitionDateDesc(programId);
    }

    /**
     * Update derived metrics and handle auto-transitions.
     */
    private final NominationCampaignRepository campaignRepository;
    private final DepartmentNominationRequestRepository requestRepository;

    // ... existing constructor or let RequiredArgsConstructor handle it ...

    /**
     * Update derived metrics and handle auto-transitions.
     */
    @Transactional
    public void updateMetrics(Long programId,
            Integer nominationCount,
            Integer attendanceCount,
            Integer feedbackCount,
            Integer effectivenessCount,
            Double averageFeedbackRating,
            Double averageEffectivenessRating) {

        ProgramLifecycle lifecycle = getByProgramId(programId);
        boolean changed = false;

        // Enhanced Nomination Count Logic for Campaign Workflow
        int totalNominations = 0;
        if (nominationCount != null) {
            totalNominations = nominationCount;
        } else {
            // If not passed explicitly, calculate based on both legacy and new workflow
            long legacyCount = nominationRepository.countByScheduleId(programId); // Assuming programId = scheduleId

            // Count approved nominees from campaign requests
            // We need to find the campaign for this program first
            // This logic assumes 1 active campaign per program for simplicity
            long campaignCount = 0;
            var campaignOpt = campaignRepository.findByProgramId(programId);
            if (campaignOpt.isPresent()) {
                var campaign = campaignOpt.get();
                // Get all requests for this campaign
                var requests = requestRepository.findByCampaignId(campaign.getId());
                // Sum up approved nominees?
                // Actually, if workflow approves them, they should become explicit Nomination
                // records (Legacy).
                // IF NominationWorkflowService.approveNominations() creates Nomination entries,
                // THEN nominationRepository.countByScheduleId() should ALREADY include them.

                // CHECK: NominationWorkflowService.approveNominations calls
                // nominationService.bulkNominate
                // which creates Nomination entities.
                // SO, existing legacy count MIGHT be sufficient IF the approve step was run.

                // HOWEVER, to reflect "Interest" or "Pending" counts in the future, we might
                // want separate metrics.
                // For now, `nominationCount` usually means "Confirmed Nominations".

                // If the User wants "Total Nominations" to include those in progress, we'd add
                // them.
                // But sticking to "Approved/Finalized" means legacy count is likely correct
                // BECAUSE the new workflow bridges into the old data model.

                // THUS, if `nominationCount` is null, we just re-fetch from repo.
            }
            totalNominations = (int) legacyCount;
        }

        if (totalNominations != lifecycle.getNominationCount()) {
            lifecycle.setNominationCount(totalNominations);
            changed = true;

            // Auto-transition: SCHEDULED -> NOMINATION_OPEN if first nomination added
            // Logic: If we have nominations, we are effectively in open/process state.
            // BUT status transition rules might require manual trigger.
            // Keeping existing auto-transition logic.
            if (lifecycle.getCurrentStatus() == ProgramStatus.SCHEDULED && totalNominations > 0) {
                transitionStatus(programId, ProgramStatus.NOMINATION_OPEN,
                        "Auto-transition on first nomination", "SYSTEM");
            }
        }

        if (attendanceCount != null && !attendanceCount.equals(lifecycle.getAttendanceCount())) {
            lifecycle.setAttendanceCount(attendanceCount);
            changed = true;

            // Calculate attendance percentage
            if (lifecycle.getNominationCount() > 0) {
                BigDecimal percentage = BigDecimal.valueOf(attendanceCount * 100.0)
                        .divide(BigDecimal.valueOf(lifecycle.getNominationCount()), 2, java.math.RoundingMode.HALF_UP);
                lifecycle.setAttendancePercentage(percentage);
            }
        }

        if (feedbackCount != null && !feedbackCount.equals(lifecycle.getFeedbackCount())) {
            lifecycle.setFeedbackCount(feedbackCount);
            changed = true;

            // Calculate feedback response rate
            if (lifecycle.getAttendanceCount() > 0) {
                BigDecimal rate = BigDecimal.valueOf(feedbackCount * 100.0)
                        .divide(BigDecimal.valueOf(lifecycle.getAttendanceCount()), 2, java.math.RoundingMode.HALF_UP);
                lifecycle.setFeedbackResponseRate(rate);
            }
        }

        if (effectivenessCount != null && !effectivenessCount.equals(lifecycle.getEffectivenessCount())) {
            lifecycle.setEffectivenessCount(effectivenessCount);
            changed = true;
        }

        if (averageFeedbackRating != null) {
            BigDecimal avgRating = BigDecimal.valueOf(averageFeedbackRating);
            if (!avgRating.equals(lifecycle.getAverageFeedbackRating())) {
                lifecycle.setAverageFeedbackRating(avgRating);
                changed = true;
            }
        }

        if (averageEffectivenessRating != null) {
            BigDecimal avgEffRating = BigDecimal.valueOf(averageEffectivenessRating);
            if (!avgEffRating.equals(lifecycle.getAverageEffectivenessRating())) {
                lifecycle.setAverageEffectivenessRating(avgEffRating);
                changed = true;
            }
        }

        if (changed) {
            lifecycle.setLastModifiedDate(LocalDateTime.now());
            lifecycleRepository.save(lifecycle);
            log.info("Updated metrics for program {}: Nomination={}, Attendance={}, Feedback={}, Effectiveness={}",
                    programId, lifecycle.getNominationCount(), lifecycle.getAttendanceCount(),
                    lifecycle.getFeedbackCount(), lifecycle.getEffectivenessCount());
        }
    }

    /**
     * Update planned dates and participants.
     */
    @Transactional
    public void updatePlannedDetails(Long programId,
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            Integer plannedParticipants,
            Integer plannedDurationHours,
            String updatedBy) {

        ProgramLifecycle lifecycle = getByProgramId(programId);

        lifecycle.setPlannedStartDate(plannedStartDate);
        lifecycle.setPlannedEndDate(plannedEndDate);
        lifecycle.setPlannedParticipants(plannedParticipants);
        lifecycle.setPlannedDurationHours(plannedDurationHours);
        lifecycle.setLastModifiedDate(LocalDateTime.now());
        lifecycle.setLastModifiedBy(updatedBy);

        lifecycleRepository.save(lifecycle);
        log.info("Updated planned details for program {}", programId);
    }

    /**
     * Update actual dates and participants.
     */
    @Transactional
    public void updateActualDetails(Long programId,
            LocalDate actualStartDate,
            LocalDate actualEndDate,
            Integer actualParticipants,
            Integer actualDurationHours,
            String updatedBy) {

        ProgramLifecycle lifecycle = getByProgramId(programId);

        lifecycle.setActualStartDate(actualStartDate);
        lifecycle.setActualEndDate(actualEndDate);
        lifecycle.setActualParticipants(actualParticipants);
        lifecycle.setActualDurationHours(actualDurationHours);
        lifecycle.setLastModifiedDate(LocalDateTime.now());
        lifecycle.setLastModifiedBy(updatedBy);

        // Check if on schedule
        if (lifecycle.getPlannedStartDate() != null && actualStartDate != null) {
            boolean onSchedule = !actualStartDate.isAfter(lifecycle.getPlannedStartDate());
            lifecycle.setIsOnSchedule(onSchedule);
        }

        lifecycleRepository.save(lifecycle);
        log.info("Updated actual details for program {}", programId);
    }

    /**
     * Validate business rules before transition.
     */
    private void validateBusinessRules(ProgramLifecycle lifecycle, ProgramStatus newStatus) {
        switch (newStatus) {
            case READY_TO_START:
                if (lifecycle.getPlannedStartDate() == null) {
                    throw new BusinessRuleViolationException("Cannot ready program without planned start date");
                }
                break;

            case NOMINATION_CLOSED:
                long nominations = nominationRepository.countByScheduleId(lifecycle.getProgramId()); // Assuming
                                                                                                     // scheduleId =
                                                                                                     // programId for
                                                                                                     // legacy mapping
                if (nominations == 0) {
                    throw new BusinessRuleViolationException(
                            "Cannot close nominations with zero nominations (Live Data Check)");
                }
                break;

            case IN_PROGRESS:
                if (lifecycle.getActualStartDate() == null) {
                    throw new BusinessRuleViolationException(
                            "Cannot start program without setting actual start date");
                }
                if (LocalDate.now().isBefore(lifecycle.getActualStartDate())) {
                    throw new BusinessRuleViolationException("Cannot start program before the actual start date");
                }
                break;

            case ATTENDANCE_RECORDED:
                long attendance = attendanceRepository.countByProgramId(lifecycle.getProgramId());
                if (attendance == 0) {
                    throw new BusinessRuleViolationException(
                            "Cannot record attendance without any attendance entries (Live Data Check)");
                }
                break;

            case FEEDBACK_RECORDED:
                long feedbackCount = feedbackRepository.countByProgramId(lifecycle.getProgramId());
                if (feedbackCount == 0) {
                    throw new BusinessRuleViolationException(
                            "Cannot record feedback without any feedback entries (Live Data Check)");
                }
                break;

            case EFFECTIVENESS_RECORDED:
                long effectivenessCount = effectivenessRepository.countByProgramId(lifecycle.getProgramId());
                if (effectivenessCount == 0) {
                    throw new BusinessRuleViolationException(
                            "Cannot record effectiveness without any effectiveness entries (Live Data Check)");
                }
                // Validate 2-3 month gap
                LocalDate completionDate = lifecycle.getActualEndDate();
                if (completionDate != null) {
                    long monthsSinceCompletion = ChronoUnit.MONTHS.between(completionDate, LocalDate.now());
                    if (monthsSinceCompletion < 2) {
                        throw new BusinessRuleViolationException(
                                "Effectiveness review must be at least 2 months after program completion (PSU Compliance)");
                    }
                }
                break;
            default:
                // No specific business rules for other states
                break;
        }
    }

    /**
     * Handle side effects of status transitions.
     */
    private void handleStatusTransitionSideEffects(ProgramLifecycle lifecycle, ProgramStatus newStatus) {
        switch (newStatus) {
            case COMPLETED:
                // Auto-transition to ATTENDANCE_PENDING
                lifecycle.setCurrentStatus(ProgramStatus.ATTENDANCE_PENDING);
                log.info("Auto-transitioned program {} to ATTENDANCE_PENDING", lifecycle.getProgramId());
                break;

            case RESCHEDULED:
                lifecycle.setIsRescheduled(true);
                lifecycle.setRescheduledCount(lifecycle.getRescheduledCount() + 1);
                lifecycle.setIsOnSchedule(false);
                log.info("Program {} marked as rescheduled (count: {})",
                        lifecycle.getProgramId(), lifecycle.getRescheduledCount());
                break;

            case CANCELLED:
                lifecycle.setIsCancelled(true);
                log.info("Program {} marked as cancelled", lifecycle.getProgramId());
                break;
            default:
                // No side effects for other states
                break;
        }
    }

    /**
     * Record state transition in audit log.
     */
    private void recordTransition(Long programId,
            ProgramStatus fromStatus,
            ProgramStatus toStatus,
            String reason,
            String transitionBy,
            TransitionType transitionType) {
        recordTransition(programId, fromStatus, toStatus, reason, transitionBy, transitionType, true, null);
    }

    /**
     * Record state transition in audit log (with validation result).
     */
    private void recordTransition(Long programId,
            ProgramStatus fromStatus,
            ProgramStatus toStatus,
            String reason,
            String transitionBy,
            TransitionType transitionType,
            boolean isValid,
            String validationErrors) {

        ProgramStateTransition transition = ProgramStateTransition.builder()
                .programId(programId)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .transitionType(transitionType)
                .transitionDate(LocalDateTime.now())
                .transitionBy(transitionBy)
                .transitionReason(reason)
                .isValidTransition(isValid)
                .validationErrors(validationErrors)
                .build();

        transitionRepository.save(transition);
    }

    /**
     * Record governance audit for non-repudiation and compliance.
     */
    private void recordGovernanceAudit(ProgramLifecycle lifecycle,
            ProgramStatus from, ProgramStatus to,
            String reason, String actor) {

        String payload = String.format("{\"programId\":%d, \"from\":\"%s\", \"to\":\"%s\", \"timestamp\":\"%s\"}",
                lifecycle.getProgramId(), from, to, LocalDateTime.now());

        GovernanceAuditLog audit = GovernanceAuditLog.builder()
                .programId(lifecycle.getProgramId())
                .fromStatus(from)
                .toStatus(to)
                .actorId(actor)
                .actionTimestamp(LocalDateTime.now())
                .reason(reason)
                .payloadSnapshot(payload)
                .integrityHash(calculateIntegrityHash(lifecycle.getProgramId(), from, to, actor))
                .build();

        auditLogRepository.save(audit);
    }

    /**
     * Calculate SHA-256 integrity hash for the audit record.
     */
    private String calculateIntegrityHash(Long programId, ProgramStatus from, ProgramStatus to, String actor) {
        try {
            String data = String.format("%d|%s|%s|%s", programId, from, to, actor);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().withLowerCase().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("Failed to calculate integrity hash", e);
            return null;
        }
    }
}
