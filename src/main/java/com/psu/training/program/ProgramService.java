package com.psu.training.program;

import com.psu.training.audit.AuditService;
import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.common.exception.InvalidStateTransitionException;
import com.psu.training.common.exception.NotFoundException;
import com.psu.training.program.domain.Program;
import com.psu.training.program.domain.ProgramStatus;
import com.psu.training.program.ProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing training programs.
 * 
 * This service enforces critical business rules:
 * - Programs follow strict lifecycle: CREATED → SCHEDULED → CONDUCTED → CLOSED
 * - No backward state transitions allowed
 * - State-specific validations (e.g., scheduled date required for SCHEDULED
 * status)
 * - All state changes are audited
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProgramService {

    private final ProgramRepository programRepository;
    private final AuditService auditService;
    private final com.psu.training.governance.service.ProgramLifecycleService lifecycleService;

    /**
     * Create a new training program in CREATED status.
     * 
     * @param program Program data
     * @return Created program
     * @throws BusinessRuleException if program code already exists
     */
    public Program createProgram(Program program) {
        log.info("Creating new program: {}", program.getProgramCode());

        // Business rule: Program code must be unique
        if (programRepository.existsByProgramCode(program.getProgramCode())) {
            throw new BusinessRuleException(
                    String.format("Program with code %s already exists", program.getProgramCode()));
        }

        // Ensure program starts in CREATED status
        program.setStatus(ProgramStatus.CREATED);
        program.setScheduledDate(null);
        program.setConductedDate(null);
        program.setClosedDate(null);

        Program savedProgram = programRepository.save(program);

        // Initialize Governance Lifecycle
        lifecycleService.initializeLifecycle(savedProgram.getId(), program.getCreatedBy());
        log.info("Initialized governance lifecycle for program {}", savedProgram.getProgramCode());

        return savedProgram;
    }

    /**
     * Schedule a program (transition CREATED → SCHEDULED).
     * 
     * @param programId     Program ID
     * @param scheduledDate When the program is scheduled
     * @param modifiedBy    Who is scheduling the program
     * @return Updated program
     * @throws BusinessRuleException if program not found or invalid state
     */
    public Program scheduleProgram(Long programId, LocalDateTime scheduledDate, String modifiedBy) {
        log.info("Scheduling program ID: {}", programId);

        Program program = findProgramById(programId);

        // Validate state transition
        validateStateTransition(program, ProgramStatus.SCHEDULED);

        // Business rule: Scheduled date is required
        if (scheduledDate == null) {
            throw new BusinessRuleException("Scheduled date is required");
        }

        // Business rule: Scheduled date must be in the future
        if (scheduledDate.isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Scheduled date must be in the future");
        }

        ProgramStatus oldStatus = program.getStatus();
        program.setStatus(ProgramStatus.SCHEDULED);
        program.setScheduledDate(scheduledDate);
        program.setLastModifiedBy(modifiedBy);

        Program savedProgram = programRepository.save(program);

        // Audit the state transition
        auditService.logProgramStateTransition(
                savedProgram.getId(),
                savedProgram.getProgramCode(),
                oldStatus.name(),
                ProgramStatus.SCHEDULED.name(),
                modifiedBy);

        return savedProgram;
    }

    /**
     * Mark program as conducted (transition SCHEDULED → CONDUCTED).
     * 
     * @param programId     Program ID
     * @param conductedDate When the program was conducted
     * @param modifiedBy    Who is marking the program as conducted
     * @return Updated program
     * @throws BusinessRuleException if program not found or invalid state
     */
    public Program markAsConducted(Long programId, LocalDateTime conductedDate, String modifiedBy) {
        log.info("Marking program ID {} as conducted", programId);

        Program program = findProgramById(programId);

        // Validate state transition
        validateStateTransition(program, ProgramStatus.CONDUCTED);

        // Business rule: Conducted date is required
        if (conductedDate == null) {
            throw new BusinessRuleException("Conducted date is required");
        }

        ProgramStatus oldStatus = program.getStatus();
        program.setStatus(ProgramStatus.CONDUCTED);
        program.setConductedDate(conductedDate);
        program.setLastModifiedBy(modifiedBy);

        Program savedProgram = programRepository.save(program);

        // Audit the state transition
        auditService.logProgramStateTransition(
                savedProgram.getId(),
                savedProgram.getProgramCode(),
                oldStatus.name(),
                ProgramStatus.CONDUCTED.name(),
                modifiedBy);

        return savedProgram;
    }

    /**
     * Close a program (transition CONDUCTED → CLOSED).
     * This triggers training history generation.
     * 
     * @param programId  Program ID
     * @param modifiedBy Who is closing the program
     * @return Updated program
     * @throws BusinessRuleException if program not found or invalid state
     */
    public Program closeProgram(Long programId, String modifiedBy) {
        log.info("Closing program ID: {}", programId);

        Program program = findProgramById(programId);

        // Validate state transition
        validateStateTransition(program, ProgramStatus.CLOSED);

        ProgramStatus oldStatus = program.getStatus();
        program.setStatus(ProgramStatus.CLOSED);
        program.setClosedDate(LocalDateTime.now());
        program.setLastModifiedBy(modifiedBy);

        Program closedProgram = programRepository.save(program);

        // Audit the state transition
        auditService.logProgramStateTransition(
                closedProgram.getId(),
                closedProgram.getProgramCode(),
                oldStatus.name(),
                ProgramStatus.CLOSED.name(),
                modifiedBy);

        // TODO: Trigger training history generation
        // This will be handled by TrainingHistoryService
        log.info("Program {} closed. Training history generation should be triggered.",
                program.getProgramCode());

        return closedProgram;
    }

    /**
     * Find program by ID.
     * 
     * @param programId Program ID
     * @return Program
     * @throws BusinessRuleException if not found
     */
    @Transactional(readOnly = true)
    public Program findProgramById(Long programId) {
        return programRepository.findById(programId)
                .orElseThrow(() -> new BusinessRuleException(
                        String.format("Program with ID %d not found", programId)));
    }

    /**
     * Find program by code.
     * 
     * @param programCode Program code
     * @return Program if found
     */
    @Transactional(readOnly = true)
    public Optional<Program> findByProgramCode(String programCode) {
        return programRepository.findByProgramCode(programCode);
    }

    /**
     * Find all programs with a specific status.
     * 
     * @param status Program status
     * @return List of programs
     */
    @Transactional(readOnly = true)
    public List<Program> findByStatus(ProgramStatus status) {
        return programRepository.findByStatusOrderByScheduledDateDesc(status);
    }

    /**
     * Find programs scheduled within a date range.
     * 
     * @param startDate Start date
     * @param endDate   End date
     * @return List of programs
     */
    @Transactional(readOnly = true)
    public List<Program> findScheduledBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return programRepository.findByScheduledDateBetween(startDate, endDate);
    }

    /**
     * Find programs by category.
     * 
     * @param category Program category
     * @return List of programs
     */
    @Transactional(readOnly = true)
    public List<Program> findByCategory(String category) {
        return programRepository.findByCategoryOrderByScheduledDateDesc(category);
    }

    /**
     * Update program details (only allowed for non-CLOSED programs).
     * 
     * @param programId      Program ID
     * @param updatedProgram Updated program data
     * @param modifiedBy     Who is updating the program
     * @return Updated program
     * @throws BusinessRuleException if program is closed or not found
     */
    public Program updateProgramDetails(Long programId, Program updatedProgram, String modifiedBy) {
        log.info("Updating program ID: {}", programId);

        Program program = findProgramById(programId);

        // Business rule: Cannot update closed programs
        if (program.getStatus() == ProgramStatus.CLOSED) {
            throw new BusinessRuleException("Cannot update a closed program");
        }

        // Update allowed fields (not status or dates)
        program.setTitle(updatedProgram.getTitle());
        program.setDescription(updatedProgram.getDescription());
        program.setCategory(updatedProgram.getCategory());
        program.setDurationHours(updatedProgram.getDurationHours());
        program.setVenue(updatedProgram.getVenue());
        program.setTrainer(updatedProgram.getTrainer());
        program.setMaxParticipants(updatedProgram.getMaxParticipants());
        program.setRemarks(updatedProgram.getRemarks());
        program.setLastModifiedBy(modifiedBy);

        return programRepository.save(program);
    }

    /**
     * Find all programs.
     * Used by migration utility to build program code mapping.
     * 
     * @return List of all programs
     */
    @Transactional(readOnly = true)
    public List<Program> findAll() {
        return programRepository.findAll();
    }

    /**
     * Validate if a state transition is allowed.
     * 
     * @param program      Current program
     * @param targetStatus Target status
     * @throws InvalidStateTransitionException if transition is not allowed
     */
    private void validateStateTransition(Program program, ProgramStatus targetStatus) {
        if (!program.getStatus().canTransitionTo(targetStatus)) {
            throw new InvalidStateTransitionException(
                    program.getStatus().name(),
                    targetStatus.name());
        }
    }
}
