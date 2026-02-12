package com.psu.training.effectiveness;

import com.psu.training.effectiveness.domain.Effectiveness;
import com.psu.training.effectiveness.domain.EffectivenessStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Effectiveness Evaluation
 * 
 * Provides query methods for:
 * - Finding by program/employee
 * - Checking existence and duplicates
 * - Counting by status
 * - Calculating average ratings
 * - Finding eligible employees (feedback submitted, no effectiveness)
 */
@Repository
public interface EffectivenessRepository extends JpaRepository<Effectiveness, Long> {

        /**
         * Find all effectiveness evaluations for a program
         */
        List<Effectiveness> findByProgramId(Long programId);

        /**
         * Find all effectiveness evaluations by an employee
         */
        List<Effectiveness> findByEmployeeId(String employeeId);

        /**
         * Find effectiveness by program and employee
         */
        Optional<Effectiveness> findByProgramIdAndEmployeeId(Long programId, String employeeId);

        /**
         * Check if effectiveness exists for program and employee
         * Used for duplicate prevention
         */
        boolean existsByProgramIdAndEmployeeId(Long programId, String employeeId);

        /**
         * Count effectiveness evaluations by program
         */
        long countByProgramId(Long programId);

        /**
         * Count effectiveness evaluations by program and status
         */
        long countByProgramIdAndStatus(Long programId, EffectivenessStatus status);

        /**
         * Find all effectiveness evaluations by status
         */
        List<Effectiveness> findByStatus(EffectivenessStatus status);

        /**
         * Find overdue sent evaluations (sent but not received within timeframe)
         */
        @Query("SELECT e FROM Effectiveness e WHERE e.status = 'SENT' AND e.sentDate < :cutoffDate")
        List<Effectiveness> findOverdueSent(@Param("cutoffDate") LocalDate cutoffDate);

        /**
         * Calculate average overall rating for a program
         * Only includes RECEIVED and REVIEWED evaluations
         */
        @Query("SELECT AVG(e.overallRating) FROM Effectiveness e " +
                        "WHERE e.programId = :programId AND e.status IN ('RECEIVED', 'REVIEWED') " +
                        "AND e.overallRating IS NOT NULL")
        Double getAverageRatingByProgramId(@Param("programId") Long programId);

        /**
         * Find eligible employees for effectiveness evaluation
         * Criteria:
         * 1. Has SUBMITTED feedback for the program
         * 2. Does NOT have an effectiveness record yet
         * 
         * Returns: employeeId, name, department
         */
        @Query("SELECT f.employeeId, f.name, f.department " +
                        "FROM Feedback f " +
                        "WHERE f.programId = :programId AND f.status = 'SUBMITTED' " +
                        "AND NOT EXISTS (SELECT 1 FROM Effectiveness e " +
                        "WHERE e.programId = f.programId AND e.employeeId = f.employeeId)")
        List<Object[]> findEligibleEmployees(@Param("programId") Long programId);
}
