package com.psu.training.nomination;

import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.common.exception.NotFoundException;
import com.psu.training.employee.domain.Employee;
import com.psu.training.employee.EmployeeService;
import com.psu.training.nomination.domain.Nomination;
import com.psu.training.nomination.domain.NominationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing training nominations.
 * 
 * Business rules:
 * - One nomination per employee per schedule
 * - Nomination must exist before attendance can be recorded
 * - Employee must exist in employees table
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class NominationService {

    private final NominationRepository nominationRepository;
    private final EmployeeService employeeService;
    private final com.psu.training.governance.service.ProgramLifecycleService lifecycleService;

    /**
     * Nominate an employee for a program/schedule
     */
    public Nomination nominateEmployee(Long programId, String programCode, String programTitle,
            Long scheduleId, String employeeId,
            String nominatedBy, String remarks) {
        log.info("Nominating employee {} for schedule {}", employeeId, scheduleId);

        // Validate employee exists
        Employee employee = employeeService.findByEmployeeId(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + employeeId));

        // Check if already nominated
        if (nominationRepository.existsByScheduleIdAndEmployeeId(scheduleId, employeeId)) {
            throw new BusinessRuleException(
                    String.format("Employee %s already nominated for schedule %d", employeeId, scheduleId));
        }

        // Create nomination with employee snapshot
        Nomination nomination = Nomination.builder()
                .programId(programId)
                .programCode(programCode)
                .programTitle(programTitle)
                .scheduleId(scheduleId)
                .employeeId(employee.getEmployeeId())
                .name(employee.getName())
                .department(employee.getDepartment())
                .designation(employee.getDesignation())
                .status(NominationStatus.NOMINATED)
                .nominationDate(LocalDate.now())
                .nominatedBy(nominatedBy)
                .remarks(remarks)
                .createdBy(nominatedBy)
                .build();

        Nomination saved = nominationRepository.save(nomination);

        // Update governance metrics
        lifecycleService.updateMetrics(programId, (int) nominationRepository.countByScheduleId(scheduleId), null, null,
                null, null, null);

        return saved;
    }

    /**
     * Bulk nominate employees
     */
    public List<Nomination> bulkNominate(Long programId, String programCode, String programTitle,
            Long scheduleId, List<String> employeeIds,
            String nominatedBy, String remarks) {
        log.info("Bulk nominating {} employees for schedule {}", employeeIds.size(), scheduleId);

        List<Nomination> nominations = new ArrayList<>();

        for (String employeeId : employeeIds) {
            try {
                Nomination nomination = nominateEmployee(
                        programId, programCode, programTitle, scheduleId,
                        employeeId, nominatedBy, remarks);
                nominations.add(nomination);
            } catch (BusinessRuleException e) {
                // Skip if already nominated
                log.warn("Skipping employee {}: {}", employeeId, e.getMessage());
            }
        }

        return nominations;
    }

    /**
     * Update nomination status
     */
    public Nomination updateNominationStatus(Long id, NominationStatus status, String updatedBy) {
        if (id == null) {
            throw new IllegalArgumentException("Nomination ID cannot be null");
        }
        log.info("Updating nomination {} to status {}", id, status);

        Nomination nomination = nominationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nomination not found: " + id));

        nomination.setStatus(status);
        nomination.setUpdatedBy(updatedBy);

        Nomination savedNomination = nominationRepository.save(nomination);
        if (savedNomination == null) {
            throw new RuntimeException("Failed to save nomination");
        }
        return savedNomination;
    }

    /**
     * Remove nomination
     */
    public void removeNomination(Long id, String deletedBy) {
        if (id == null) {
            throw new IllegalArgumentException("Nomination ID cannot be null");
        }
        log.info("Removing nomination {} by {}", id, deletedBy);

        Nomination nomination = nominationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nomination not found: " + id));

        nominationRepository.delete(nomination);

        // Update governance metrics
        lifecycleService.updateMetrics(nomination.getProgramId(),
                (int) nominationRepository.countByScheduleId(nomination.getScheduleId()), null, null, null, null, null);
    }

    /**
     * Get nominations for a schedule
     */
    @Transactional(readOnly = true)
    public List<Nomination> getScheduleNominations(Long scheduleId) {
        log.debug("Retrieving nominations for schedule {}", scheduleId);
        return nominationRepository.findByScheduleId(scheduleId);
    }

    /**
     * Get nomination statistics
     */
    @Transactional(readOnly = true)
    public NominationStats getNominationStats(Long scheduleId) {
        long total = nominationRepository.countByScheduleId(scheduleId);
        long nominated = nominationRepository.countByScheduleIdAndStatus(scheduleId, NominationStatus.NOMINATED);
        long confirmed = nominationRepository.countByScheduleIdAndStatus(scheduleId, NominationStatus.CONFIRMED);
        long cancelled = nominationRepository.countByScheduleIdAndStatus(scheduleId, NominationStatus.CANCELLED);
        long withdrawn = nominationRepository.countByScheduleIdAndStatus(scheduleId, NominationStatus.WITHDRAWN);

        return new NominationStats(total, nominated, confirmed, cancelled, withdrawn);
    }

    /**
     * Check if employee is nominated for schedule
     */
    @Transactional(readOnly = true)
    public boolean isEmployeeNominated(Long scheduleId, String employeeId) {
        return nominationRepository.existsByScheduleIdAndEmployeeId(scheduleId, employeeId);
    }

    /**
     * Statistics record
     */
    public record NominationStats(
            long total,
            long nominated,
            long confirmed,
            long cancelled,
            long withdrawn) {
    }
}
