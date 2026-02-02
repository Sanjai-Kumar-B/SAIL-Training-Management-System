package com.psu.training.orchestration;

import com.psu.training.attendance.domain.Attendance;
import com.psu.training.attendance.domain.AttendanceStatus;
import com.psu.training.attendance.AttendanceService;
import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.history.domain.TrainingHistory;
import com.psu.training.history.TrainingHistoryService;
import com.psu.training.program.domain.Program;
import com.psu.training.program.domain.ProgramStatus;
import com.psu.training.program.ProgramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service orchestration for training program lifecycle management.
 * 
 * This service coordinates multiple business services to implement
 * end-to-end workflows without duplicating business rules.
 * 
 * Key responsibilities:
 * - Coordinate service calls in correct order
 * - Manage transaction boundaries
 * - Ensure data consistency across services
 * - NO direct repository access
 * - NO business rule duplication
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TrainingLifecycleService {

    private final ProgramService programService;
    private final AttendanceService attendanceService;
    private final TrainingHistoryService trainingHistoryService;

    /**
     * Close a training program with coordinated workflow.
     * 
     * This method orchestrates the complete program closure process:
     * 1. Validates program status is CONDUCTED
     * 2. Fetches PRESENT attendance records
     * 3. Generates immutable TrainingHistory entries (append-only)
     * 4. Transitions program status to CLOSED
     * 5. Audit logging is automatically invoked by each service
     * 
     * Transaction semantics:
     * - This method runs in a single transaction
     * - If history generation fails, program will NOT be closed (rollback)
     * - Audit logs persist independently (REQUIRES_NEW in AuditService)
     * 
     * @param programId   Program ID to close
     * @param performedBy Who is closing the program
     * @return Closed program with generated history records
     * @throws BusinessRuleException if program is not in CONDUCTED status
     *                               or if no attendance records exist
     */
    public ProgramClosureResult closeTrainingProgram(Long programId, String performedBy) {
        log.info("Starting coordinated program closure for program ID: {} by {}",
                programId, performedBy);

        // Step 1: Validate program status = CONDUCTED
        Program program = programService.findProgramById(programId);

        if (program.getStatus() != ProgramStatus.CONDUCTED) {
            throw new BusinessRuleException(
                    String.format("Cannot close program. Program must be in CONDUCTED status. " +
                            "Current status: %s", program.getStatus()));
        }

        log.debug("Program {} validated as CONDUCTED", program.getProgramCode());

        // Step 2: Fetch attendance records (all statuses for history)
        // Note: We fetch all attendance, not just PRESENT, to maintain complete history
        List<Attendance> allAttendance = attendanceService.getAttendanceByProgram(programId);

        if (allAttendance.isEmpty()) {
            throw new BusinessRuleException(
                    String.format("Cannot close program %s. No attendance records found. " +
                            "At least one attendance record is required.",
                            program.getProgramCode()));
        }

        long presentCount = allAttendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        log.info("Found {} total attendance records ({} PRESENT) for program {}",
                allAttendance.size(), presentCount, program.getProgramCode());

        // Step 3: Generate immutable TrainingHistory entries (append-only)
        // This will create history for ALL attendance records, not just PRESENT
        // The TrainingHistoryService enforces CLOSED status check and audit logging
        List<TrainingHistory> historyRecords = trainingHistoryService
                .generateHistoryForProgram(programId, performedBy);

        log.info("Generated {} training history records for program {}",
                historyRecords.size(), program.getProgramCode());

        // Step 4: Transition program status to CLOSED
        // ProgramService will validate state transition and log audit
        Program closedProgram = programService.closeProgram(programId, performedBy);

        log.info("Successfully closed program {} with {} history records",
                closedProgram.getProgramCode(), historyRecords.size());

        // Step 5: Audit logging
        // Audit logging is automatically invoked by:
        // - TrainingHistoryService.generateHistoryForProgram() ->
        // logHistoryGeneration()
        // - ProgramService.closeProgram() -> logProgramStateTransition()
        // Both use REQUIRES_NEW propagation for independent persistence

        return new ProgramClosureResult(
                closedProgram,
                historyRecords,
                allAttendance.size(),
                presentCount);
    }

    /**
     * Result object for program closure operation.
     * 
     * Provides comprehensive information about the closure process.
     */
    public record ProgramClosureResult(
            Program closedProgram,
            List<TrainingHistory> generatedHistory,
            long totalAttendanceRecords,
            long presentAttendanceCount) {
        /**
         * Get summary of the closure operation.
         */
        public String getSummary() {
            return String.format(
                    "Program '%s' closed successfully. " +
                            "Generated %d history records from %d attendance records (%d present).",
                    closedProgram.getProgramCode(),
                    generatedHistory.size(),
                    totalAttendanceRecords,
                    presentAttendanceCount);
        }
    }

    /**
     * Get program closure statistics.
     * 
     * This method provides insights into what would happen if a program
     * were to be closed, without actually closing it.
     * 
     * @param programId Program ID
     * @return Statistics about potential closure
     */
    @Transactional(readOnly = true)
    public ProgramClosurePreview previewProgramClosure(Long programId) {
        log.debug("Previewing closure for program ID: {}", programId);

        Program program = programService.findProgramById(programId);
        List<Attendance> attendance = attendanceService.getAttendanceByProgram(programId);

        long presentCount = attendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();
        long absentCount = attendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();
        long partialCount = attendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PARTIAL)
                .count();
        long onLeaveCount = attendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE)
                .count();

        boolean canClose = program.getStatus() == ProgramStatus.CONDUCTED
                && !attendance.isEmpty();

        return new ProgramClosurePreview(
                program.getProgramCode(),
                program.getStatus(),
                canClose,
                attendance.size(),
                presentCount,
                absentCount,
                partialCount,
                onLeaveCount);
    }

    /**
     * Preview result for program closure.
     */
    public record ProgramClosurePreview(
            String programCode,
            ProgramStatus currentStatus,
            boolean canClose,
            long totalAttendance,
            long presentCount,
            long absentCount,
            long partialCount,
            long onLeaveCount) {
        /**
         * Get reason why program cannot be closed (if applicable).
         */
        public String getCannotCloseReason() {
            if (canClose) {
                return null;
            }
            if (currentStatus != ProgramStatus.CONDUCTED) {
                return String.format("Program status is %s, must be CONDUCTED", currentStatus);
            }
            if (totalAttendance == 0) {
                return "No attendance records found";
            }
            return "Unknown reason";
        }
    }
}
