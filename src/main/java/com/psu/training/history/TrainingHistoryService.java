package com.psu.training.history;

import com.psu.training.attendance.domain.Attendance;
import com.psu.training.attendance.AttendanceService;
import com.psu.training.audit.AuditService;
import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.employee.domain.Employee;
import com.psu.training.employee.EmployeeService;
import com.psu.training.history.domain.TrainingHistory;
import com.psu.training.history.TrainingHistoryRepository;
import com.psu.training.program.domain.Program;
import com.psu.training.program.domain.ProgramStatus;
import com.psu.training.program.ProgramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing training history.
 * 
 * This service enforces CRITICAL business rules:
 * - Training history is APPEND-ONLY (no updates or deletes)
 * - History records are generated ONLY when program status is CLOSED
 * - Once created, history records are IMMUTABLE
 * 
 * NO UPDATE OR DELETE METHODS ARE PROVIDED.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TrainingHistoryService {

    private final TrainingHistoryRepository trainingHistoryRepository;
    private final ProgramService programService;
    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;
    private final AuditService auditService;

    /**
     * Generate training history records for a CLOSED program.
     * 
     * This method should be called when a program transitions to CLOSED status.
     * It creates immutable history records for all employees who attended the
     * program.
     * 
     * @param programId   Program ID
     * @param generatedBy Who is generating the history
     * @return List of created history records
     * @throws BusinessRuleException if program is not CLOSED
     */
    public List<TrainingHistory> generateHistoryForProgram(Long programId, String generatedBy) {
        log.info("Generating training history for program ID: {}", programId);

        // Business rule: History can only be generated for CLOSED programs
        Program program = programService.findProgramById(programId);
        if (program.getStatus() != ProgramStatus.CLOSED) {
            throw new BusinessRuleException(
                    String.format("Training history can only be generated for CLOSED programs. " +
                            "Current status: %s", program.getStatus()));
        }

        // Get all attendance records for the program
        List<Attendance> attendanceRecords = attendanceService.getAttendanceByProgram(programId);

        if (attendanceRecords.isEmpty()) {
            log.warn("No attendance records found for program {}. No history will be generated.",
                    programId);
            return List.of();
        }

        // Create history records for each attendance
        List<TrainingHistory> historyRecords = attendanceRecords.stream()
                .map(attendance -> createHistoryRecord(program, attendance, generatedBy))
                .toList();

        // Save all history records
        List<TrainingHistory> savedRecords = trainingHistoryRepository.saveAll(historyRecords);

        // Audit the history generation
        auditService.logHistoryGeneration(
                program.getId(),
                program.getProgramCode(),
                savedRecords.size(),
                generatedBy);

        log.info("Generated {} training history records for program {}",
                savedRecords.size(), program.getProgramCode());

        return savedRecords;
    }

    /**
     * Get training history for an employee.
     * 
     * @param employeeId Employee ID
     * @return List of training history records
     */
    @Transactional(readOnly = true)
    public List<TrainingHistory> getEmployeeHistory(String employeeId) {
        log.debug("Retrieving training history for employee {}", employeeId);
        return trainingHistoryRepository.findByEmployeeIdOrderByCompletionDateDesc(employeeId);
    }

    /**
     * Get training history for a program.
     * 
     * @param programId Program ID
     * @return List of training history records
     */
    @Transactional(readOnly = true)
    public List<TrainingHistory> getProgramHistory(Long programId) {
        log.debug("Retrieving training history for program {}", programId);
        return trainingHistoryRepository.findByProgramIdOrderByEmployeeName(programId);
    }

    /**
     * Get training history within a date range.
     * 
     * @param startDate Start date
     * @param endDate   End date
     * @return List of training history records
     */
    @Transactional(readOnly = true)
    public List<TrainingHistory> getHistoryByDateRange(LocalDate startDate, LocalDate endDate) {
        return trainingHistoryRepository.findByCompletionDateBetween(startDate, endDate);
    }

    /**
     * Get training history by category.
     * 
     * @param category Program category
     * @return List of training history records
     */
    @Transactional(readOnly = true)
    public List<TrainingHistory> getHistoryByCategory(String category) {
        return trainingHistoryRepository.findByProgramCategoryOrderByCompletionDateDesc(category);
    }

    /**
     * Get training history by department.
     * 
     * @param department Department name
     * @return List of training history records
     */
    @Transactional(readOnly = true)
    public List<TrainingHistory> getHistoryByDepartment(String department) {
        return trainingHistoryRepository.findByDepartmentOrderByCompletionDateDesc(department);
    }

    /**
     * Count training completions for an employee.
     * 
     * @param employeeId Employee ID
     * @return Number of completed trainings
     */
    @Transactional(readOnly = true)
    public long countEmployeeTrainings(String employeeId) {
        return trainingHistoryRepository.countByEmployeeId(employeeId);
    }

    /**
     * Create TrainingHistory from migration (append-only, with audit).
     * 
     * This method is specifically for data migration utilities.
     * It ensures:
     * - Append-only behavior (no updates/deletes)
     * - Audit logging with MIGRATION_INSERT action
     * - Service-layer guarantees enforced
     * 
     * @param history     TrainingHistory entity to persist
     * @param performedBy Who is performing the migration
     * @return Persisted TrainingHistory
     */
    public TrainingHistory createFromMigration(TrainingHistory history, String performedBy) {
        log.info("Creating training history from migration for employee {} in program {}",
                history.getEmployeeId(), history.getProgramCode());

        // Persist (append-only)
        TrainingHistory saved = trainingHistoryRepository.save(history);

        // Audit logging
        auditService.logAction(
                "TrainingHistory",
                saved.getId().toString(),
                com.psu.training.audit.domain.AuditAction.MIGRATION_INSERT,
                performedBy,
                null,
                null,
                String.format("Migrated training history for employee %s in program %s",
                        history.getEmployeeId(), history.getProgramCode()));

        return saved;
    }

    /**
     * Check if history exists for an employee in a program.
     * 
     * @param employeeId Employee ID
     * @param programId  Program ID
     * @return true if history exists
     */
    @Transactional(readOnly = true)
    public boolean historyExists(String employeeId, Long programId) {
        return trainingHistoryRepository.existsByEmployeeIdAndProgramId(employeeId, programId);
    }

    /**
     * Create a training history record from program and attendance data.
     * 
     * @param program     Program
     * @param attendance  Attendance record
     * @param generatedBy Who is generating the history
     * @return Training history record
     */
    private TrainingHistory createHistoryRecord(Program program, Attendance attendance,
            String generatedBy) {
        // Get employee snapshot for the month when program was conducted
        YearMonth programMonth = YearMonth.from(program.getConductedDate());
        Optional<Employee> employeeOpt = employeeService.findByEmployeeIdAndMonth(
                attendance.getEmployeeId(), programMonth);

        // Build immutable history record
        TrainingHistory.TrainingHistoryBuilder builder = TrainingHistory.builder()
                .employeeId(attendance.getEmployeeId())
                .employeeName(attendance.getEmployeeName())
                .programId(program.getId())
                .programCode(program.getProgramCode())
                .programTitle(program.getTitle())
                .programCategory(program.getCategory())
                .completionDate(attendance.getAttendanceDate())
                .durationHours(program.getDurationHours())
                .attendanceStatus(attendance.getStatus().name())
                .trainer(program.getTrainer())
                .venue(program.getVenue())
                .generatedBy(generatedBy)
                .remarks(program.getRemarks());

        // Add employee details from snapshot if available
        employeeOpt.ifPresent(employee -> {
            builder.department(employee.getDepartment());
            builder.designation(employee.getDesignation());
        });

        return builder.build();
    }

    // NOTE: NO UPDATE OR DELETE METHODS
    // Training history is append-only and immutable
}
