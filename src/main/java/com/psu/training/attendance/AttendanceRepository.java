package com.psu.training.attendance;

import com.psu.training.attendance.domain.Attendance;
import com.psu.training.attendance.domain.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Attendance entity.
 * 
 * Package-private to enforce access through AttendanceService only.
 * This ensures attendance can only be recorded for CONDUCTED programs.
 */
interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    /**
     * Find attendance record for a specific employee in a program.
     */
    Optional<Attendance> findByProgramIdAndEmployeeId(Long programId, String employeeId);

    /**
     * Find all attendance records for a program.
     */
    List<Attendance> findByProgramIdOrderByEmployeeName(Long programId);

    /**
     * Find all attendance records for an employee.
     */
    List<Attendance> findByEmployeeIdOrderByAttendanceDateDesc(String employeeId);

    /**
     * Find attendance records by status for a program.
     */
    @Query("SELECT a FROM Attendance a WHERE a.programId = :programId " +
            "AND a.status = :status ORDER BY a.employeeName")
    List<Attendance> findByProgramIdAndStatus(
            @Param("programId") Long programId,
            @Param("status") AttendanceStatus status);

    /**
     * Count attendance by status for a program.
     */
    long countByProgramIdAndStatus(Long programId, AttendanceStatus status);

    /**
     * Find attendance records within a date range.
     */
    @Query("SELECT a FROM Attendance a WHERE a.attendanceDate BETWEEN :startDate AND :endDate " +
            "ORDER BY a.attendanceDate DESC, a.employeeName")
    List<Attendance> findByAttendanceDateBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Check if attendance exists for an employee in a program.
     */
    boolean existsByProgramIdAndEmployeeId(Long programId, String employeeId);

    /**
     * Count total attendance records for a program.
     */
    long countByProgramId(Long programId);
}
