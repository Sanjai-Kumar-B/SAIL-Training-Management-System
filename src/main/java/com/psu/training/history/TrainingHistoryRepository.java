package com.psu.training.history;

import com.psu.training.history.domain.TrainingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for TrainingHistory entity.
 * 
 * Package-private to enforce access through TrainingHistoryService only.
 * 
 * CRITICAL: This repository provides ONLY save and find methods.
 * NO update or delete methods are exposed to enforce append-only behavior.
 */
public interface TrainingHistoryRepository extends JpaRepository<TrainingHistory, Long> {

        /**
         * Find all training history for an employee.
         */
        List<TrainingHistory> findByEmployeeIdOrderByCompletionDateDesc(String employeeId);

        /**
         * Find all training history for a program.
         */
        List<TrainingHistory> findByProgramIdOrderByName(Long programId);

        /**
         * Find training history by employee and program.
         */
        @Query("SELECT th FROM TrainingHistory th WHERE th.employeeId = :employeeId " +
                        "AND th.programId = :programId")
        List<TrainingHistory> findByEmployeeIdAndProgramId(
                        @Param("employeeId") String employeeId,
                        @Param("programId") Long programId);

        /**
         * Find training history within a date range.
         */
        @Query("SELECT th FROM TrainingHistory th WHERE th.completionDate BETWEEN :startDate AND :endDate " +
                        "ORDER BY th.completionDate DESC, th.name")
        List<TrainingHistory> findByCompletionDateBetween(
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * Find training history by category.
         */
        List<TrainingHistory> findByProgramCategoryOrderByCompletionDateDesc(String category);

        /**
         * Find training history by department.
         */
        List<TrainingHistory> findByDepartmentOrderByCompletionDateDesc(String department);

        /**
         * Count training completions for an employee.
         */
        long countByEmployeeId(String employeeId);

        /**
         * Count training completions for a program.
         */
        long countByProgramId(Long programId);

        /**
         * Check if history exists for an employee in a program.
         */
        boolean existsByEmployeeIdAndProgramId(String employeeId, Long programId);

        /**
         * Find all legacy records.
         */
        List<TrainingHistory> findByIsLegacyRecordTrue();

        /**
         * Find all live records.
         */
        List<TrainingHistory> findByIsLegacyRecordFalse();

        /**
         * Find records by migration batch ID.
         */
        List<TrainingHistory> findByMigrationBatchId(String batchId);

        /**
         * Count legacy records.
         */
        long countByIsLegacyRecordTrue();

        /**
         * Count live records.
         */
        long countByIsLegacyRecordFalse();

        // NOTE: NO delete, deleteById, or custom update methods
        // This enforces the append-only nature of training history
}
