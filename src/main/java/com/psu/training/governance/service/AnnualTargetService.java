package com.psu.training.governance.service;

import com.psu.training.governance.domain.AnnualTrainingTarget;
import com.psu.training.governance.repository.AnnualTrainingTargetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing annual training targets.
 * 
 * Responsibilities:
 * - Set and update MTI yearly targets
 * - Validate target constraints
 * - Track target revisions
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnnualTargetService {

    private final AnnualTrainingTargetRepository targetRepository;

    /**
     * Set annual target for a year.
     * 
     * @param targetYear          Year
     * @param targetEvents        Number of events to conduct
     * @param targetParticipants  Number of participants
     * @param targetTrainingHours Total training hours (optional)
     * @param setBy               Who set the target
     * @param remarks             Additional notes
     * @return Created target
     */
    @Transactional
    public AnnualTrainingTarget setTarget(Integer targetYear,
            Integer targetEvents,
            Integer targetParticipants,
            Integer targetTrainingHours,
            String setBy,
            String remarks) {

        log.info("Setting annual target for year {}", targetYear);

        // Check if target already exists
        if (targetRepository.existsByTargetYear(targetYear)) {
            throw new IllegalStateException(
                    "Target already exists for year " + targetYear + ". Use updateTarget() to modify.");
        }

        // Validate inputs
        validateTargetInputs(targetEvents, targetParticipants, targetTrainingHours);

        AnnualTrainingTarget target = AnnualTrainingTarget.builder()
                .targetYear(targetYear)
                .targetEvents(targetEvents)
                .targetParticipants(targetParticipants)
                .targetTrainingHours(targetTrainingHours)
                .setBy(setBy)
                .setDate(LocalDate.now())
                .remarks(remarks)
                .createdDate(LocalDateTime.now())
                .createdBy(setBy)
                .build();

        target = targetRepository.save(target);

        log.info("Annual target set for year {}: {} events, {} participants",
                targetYear, targetEvents, targetParticipants);

        return target;
    }

    /**
     * Update existing annual target.
     * 
     * @param targetYear          Year
     * @param targetEvents        Number of events to conduct
     * @param targetParticipants  Number of participants
     * @param targetTrainingHours Total training hours (optional)
     * @param updatedBy           Who updated the target
     * @param remarks             Additional notes
     * @return Updated target
     */
    @Transactional
    public AnnualTrainingTarget updateTarget(Integer targetYear,
            Integer targetEvents,
            Integer targetParticipants,
            Integer targetTrainingHours,
            String updatedBy,
            String remarks) {

        log.info("Updating annual target for year {}", targetYear);

        AnnualTrainingTarget target = getTargetByYear(targetYear);

        // Validate inputs
        validateTargetInputs(targetEvents, targetParticipants, targetTrainingHours);

        target.setTargetEvents(targetEvents);
        target.setTargetParticipants(targetParticipants);
        target.setTargetTrainingHours(targetTrainingHours);
        target.setRemarks(remarks);
        target.setLastModifiedDate(LocalDateTime.now());
        target.setLastModifiedBy(updatedBy);

        target = targetRepository.save(target);

        log.info("Annual target updated for year {}: {} events, {} participants",
                targetYear, targetEvents, targetParticipants);

        return target;
    }

    /**
     * Get target by year.
     */
    public AnnualTrainingTarget getTargetByYear(Integer year) {
        return targetRepository.findByTargetYear(year)
                .orElseThrow(() -> new IllegalArgumentException("Target not found for year " + year));
    }

    /**
     * Find target by year (optional).
     */
    public Optional<AnnualTrainingTarget> findTargetByYear(Integer year) {
        return targetRepository.findByTargetYear(year);
    }

    /**
     * Get all targets ordered by year descending.
     */
    public List<AnnualTrainingTarget> getAllTargets() {
        return targetRepository.findAllOrderByYearDesc();
    }

    /**
     * Get targets within year range.
     */
    public List<AnnualTrainingTarget> getTargetsByYearRange(Integer startYear, Integer endYear) {
        return targetRepository.findByYearRange(startYear, endYear);
    }

    /**
     * Check if target exists for year.
     */
    public boolean targetExistsForYear(Integer year) {
        return targetRepository.existsByTargetYear(year);
    }

    /**
     * Validate target inputs.
     */
    private void validateTargetInputs(Integer targetEvents,
            Integer targetParticipants,
            Integer targetTrainingHours) {

        if (targetEvents == null || targetEvents <= 0) {
            throw new IllegalArgumentException("Target events must be greater than 0");
        }

        if (targetParticipants == null || targetParticipants <= 0) {
            throw new IllegalArgumentException("Target participants must be greater than 0");
        }

        if (targetTrainingHours != null && targetTrainingHours < 0) {
            throw new IllegalArgumentException("Target training hours cannot be negative");
        }
    }
}
