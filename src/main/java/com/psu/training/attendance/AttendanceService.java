package com.psu.training.attendance;

import com.psu.training.attendance.domain.Attendance;
import com.psu.training.attendance.domain.AttendanceStatus;
// Removed redundant import
import com.psu.training.audit.domain.AuditAction;
import com.psu.training.audit.AuditService;
import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.program.domain.Program;
import com.psu.training.program.domain.ProgramStatus;
import com.psu.training.program.ProgramService;
import com.psu.training.nomination.NominationService; // Added import
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing attendance records.
 * 
 * This service enforces critical business rules:
 * - Attendance can only be recorded when program status is CONDUCTED
 * - Each employee can have only one attendance record per program
 * - Attendance updates are allowed only for CONDUCTED programs
 * - Employee MUST be nominated for the program (Strict Gating)
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final ProgramService programService;
    private final AuditService auditService;
    private final com.psu.training.governance.service.ProgramLifecycleService lifecycleService;
    private final NominationService nominationService;

    /**
     * Record attendance for an employee in a program.
     * 
     * @param attendance Attendance data
     * @return Created attendance record
     * @throws BusinessRuleException if program is not in CONDUCTED status or
     *                               attendance already exists
     */
    public Attendance recordAttendance(Attendance attendance) {
        log.info("Recording attendance for employee {} in program {}",
                attendance.getEmployeeId(), attendance.getProgramId());

        // Business rule: Validate program is in CONDUCTED status
        validateProgramIsConducted(attendance.getProgramId());

        // Business rule: Employee must be nominated for the program
        if (!nominationService.isEmployeeNominated(attendance.getProgramId(), attendance.getEmployeeId())) {
            throw new BusinessRuleException(
                    String.format("Employee %s is not nominated for program %d. Attendance cannot be recorded.",
                            attendance.getEmployeeId(), attendance.getProgramId()));
        }

        // Business rule: One attendance record per employee per program
        if (attendanceRepository.existsByProgramIdAndEmployeeId(
                attendance.getProgramId(), attendance.getEmployeeId())) {
            throw new BusinessRuleException(
                    String.format("Attendance already recorded for employee %s in program %d",
                            attendance.getEmployeeId(), attendance.getProgramId()));
        }

        Attendance savedAttendance = attendanceRepository.save(attendance);

        // Update governance metrics
        lifecycleService.updateMetrics(savedAttendance.getProgramId(), null,
                (int) attendanceRepository.countByProgramId(savedAttendance.getProgramId()), null, null, null, null);

        // Audit the attendance record creation

        auditService.logAttendanceAction(
                savedAttendance.getId(),
                savedAttendance.getProgramId(),
                savedAttendance.getEmployeeId(),
                AuditAction.CREATE,
                savedAttendance.getRecordedBy());

        return savedAttendance;
    }

    /**
     * Update existing attendance record.
     * 
     * @param attendanceId      Attendance ID
     * @param updatedAttendance Updated attendance data
     * @param modifiedBy        Who is updating the attendance
     * @return Updated attendance record
     * @throws BusinessRuleException if attendance not found or program is not
     *                               CONDUCTED
     */
    public Attendance updateAttendance(Long attendanceId, Attendance updatedAttendance,
            String modifiedBy) {
        if (attendanceId == null) {
            throw new IllegalArgumentException("Attendance ID cannot be null");
        }
        log.info("Updating attendance ID: {}", attendanceId);

        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new BusinessRuleException(
                        String.format("Attendance record with ID %d not found", attendanceId)));

        // Business rule: Can only update attendance for CONDUCTED programs
        validateProgramIsConducted(attendance.getProgramId());

        // Update allowed fields
        attendance.setStatus(updatedAttendance.getStatus());
        attendance.setRemarks(updatedAttendance.getRemarks());
        attendance.setAttendanceDate(updatedAttendance.getAttendanceDate());
        attendance.setLastModifiedBy(modifiedBy);

        Attendance savedAttendance = attendanceRepository.save(attendance);
        if (savedAttendance == null) {
            throw new RuntimeException("Failed to save attendance");
        }

        // Audit the attendance update
        auditService.logAttendanceAction(
                savedAttendance.getId(),
                savedAttendance.getProgramId(),
                savedAttendance.getEmployeeId(),
                AuditAction.UPDATE,
                modifiedBy);

        return savedAttendance;
    }

    /**
     * Find attendance record for a specific employee in a program.
     * 
     * @param programId  Program ID
     * @param employeeId Employee ID
     * @return Attendance record if found
     */
    @Transactional(readOnly = true)
    public Optional<Attendance> findByProgramAndEmployee(Long programId, String employeeId) {
        return attendanceRepository.findByProgramIdAndEmployeeId(programId, employeeId);
    }

    /**
     * Get all attendance records for a program.
     * 
     * @param programId Program ID
     * @return List of attendance records
     */
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByProgram(Long programId) {
        log.debug("Retrieving attendance for program {}", programId);
        return attendanceRepository.findByProgramIdOrderByName(programId);
    }

    /**
     * Get all attendance records for an employee.
     * 
     * @param employeeId Employee ID
     * @return List of attendance records
     */
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByEmployee(String employeeId) {
        log.debug("Retrieving attendance for employee {}", employeeId);
        return attendanceRepository.findByEmployeeIdOrderByAttendanceDateDesc(employeeId);
    }

    /**
     * Get attendance records by status for a program.
     * 
     * @param programId Program ID
     * @param status    Attendance status
     * @return List of attendance records
     */
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByProgramAndStatus(Long programId, AttendanceStatus status) {
        return attendanceRepository.findByProgramIdAndStatus(programId, status);
    }

    /**
     * Get attendance statistics for a program.
     * 
     * @param programId Program ID
     * @return Attendance statistics
     */
    @Transactional(readOnly = true)
    public AttendanceStats getAttendanceStats(Long programId) {
        long total = attendanceRepository.countByProgramId(programId);
        long present = attendanceRepository.countByProgramIdAndStatus(programId, AttendanceStatus.PRESENT);
        long absent = attendanceRepository.countByProgramIdAndStatus(programId, AttendanceStatus.ABSENT);
        long partial = attendanceRepository.countByProgramIdAndStatus(programId, AttendanceStatus.PARTIAL);
        long onLeave = attendanceRepository.countByProgramIdAndStatus(programId, AttendanceStatus.ON_LEAVE);

        return new AttendanceStats(total, present, absent, partial, onLeave);
    }

    /**
     * Find attendance records within a date range.
     * 
     * @param startDate Start date
     * @param endDate   End date
     * @return List of attendance records
     */
    @Transactional(readOnly = true)
    public List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByAttendanceDateBetween(startDate, endDate);
    }

    /**
     * Delete attendance record (only for CONDUCTED programs).
     * 
     * @param attendanceId Attendance ID
     * @throws BusinessRuleException if program is not CONDUCTED
     */
    public void deleteAttendance(Long attendanceId) {
        log.info("Deleting attendance ID: {}", attendanceId);

        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new BusinessRuleException(
                        String.format("Attendance record with ID %d not found", attendanceId)));

        // Business rule: Can only delete attendance for CONDUCTED programs
        validateProgramIsConducted(attendance.getProgramId());

        // Audit the deletion before removing
        auditService.logAttendanceAction(
                attendance.getId(),
                attendance.getProgramId(),
                attendance.getEmployeeId(),
                AuditAction.DELETE,
                "SYSTEM" // No user context for delete, using SYSTEM
        );

        attendanceRepository.delete(attendance);

        // Update governance metrics
        lifecycleService.updateMetrics(attendance.getProgramId(), null,
                (int) attendanceRepository.countByProgramId(attendance.getProgramId()), null, null, null, null);
    }

    /**
     * Validate that a program is in CONDUCTED status.
     * 
     * @param programId Program ID
     * @throws BusinessRuleException if program is not in CONDUCTED status
     */
    private void validateProgramIsConducted(Long programId) {
        Program program = programService.findProgramById(programId);

        if (program.getStatus() != ProgramStatus.CONDUCTED) {
            throw new BusinessRuleException(
                    String.format("Attendance can only be recorded for programs in CONDUCTED status. " +
                            "Current status: %s", program.getStatus()));
        }
    }

    /**
     * Simple record for attendance statistics.
     */
    public record AttendanceStats(
            long total,
            long present,
            long absent,
            long partial,
            long onLeave) {
    }
}
