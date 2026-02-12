package com.psu.training.attendance;

import com.psu.training.attendance.domain.Attendance;
import com.psu.training.attendance.domain.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

        /**
         * Find attendance record for a specific employee in a program.
         */
        Optional<Attendance> findByProgramIdAndEmployeeId(Long programId, String employeeId);

        /**
         * Find all attendance records for a program.
         */
        List<Attendance> findByProgramIdOrderByName(Long programId);

        /**
         * Find all attendance records for an employee.
         */
        List<Attendance> findByEmployeeIdOrderByAttendanceDateDesc(String employeeId);

        /**
         * Find attendance records by status for a program.
         */
        @Query("SELECT a FROM Attendance a WHERE a.programId = :programId " +
                        "AND a.status = :status ORDER BY a.name")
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
                        "ORDER BY a.attendanceDate DESC, a.name")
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

        /**
         * Count unique participants attending programs.
         */
        @Query("SELECT COUNT(DISTINCT a.employeeId) FROM Attendance a WHERE a.programId IN :programIds AND a.status = :status")
        long countDistinctByProgramIdInAndStatus(@Param("programIds") List<Long> programIds,
                        @Param("status") AttendanceStatus status);
}
