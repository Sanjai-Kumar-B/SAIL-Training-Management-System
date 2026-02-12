package com.psu.training.governance.repository;

import com.psu.training.governance.domain.ProgramLifecycle;
import com.psu.training.governance.domain.ProgramStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository for program lifecycle management.
 */
@Repository
public interface ProgramLifecycleRepository extends JpaRepository<ProgramLifecycle, Long> {

        /**
         * Find lifecycle by program ID.
         */
        Optional<ProgramLifecycle> findByProgramId(Long programId);

        /**
         * Check if lifecycle exists for program.
         */
        boolean existsByProgramId(Long programId);

        /**
         * Find all lifecycles by current status.
         */
        List<ProgramLifecycle> findByCurrentStatus(ProgramStatus status);

        /**
         * Find all lifecycles by multiple statuses.
         */
        List<ProgramLifecycle> findByCurrentStatusIn(Set<ProgramStatus> statuses);

        /**
         * Count programs by status.
         */
        long countByCurrentStatus(ProgramStatus status);

        /**
         * Count programs by multiple statuses.
         */
        long countByCurrentStatusIn(Set<ProgramStatus> statuses);

        /**
         * Find programs scheduled in date range.
         */
        @Query("SELECT p FROM ProgramLifecycle p WHERE p.plannedStartDate BETWEEN :startDate AND :endDate")
        List<ProgramLifecycle> findByPlannedDateRange(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * Find programs actually executed in date range.
         */
        @Query("SELECT p FROM ProgramLifecycle p WHERE p.actualStartDate BETWEEN :startDate AND :endDate")
        List<ProgramLifecycle> findByActualDateRange(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * Count programs by year and status (based on actual start date).
         */
        @Query("SELECT COUNT(p) FROM ProgramLifecycle p WHERE YEAR(p.actualStartDate) = :year AND p.currentStatus IN :statuses")
        long countByYearAndStatusIn(@Param("year") Integer year, @Param("statuses") Set<ProgramStatus> statuses);

        /**
         * Sum participants by year.
         */
        @Query("SELECT COALESCE(SUM(p.actualParticipants), 0) FROM ProgramLifecycle p WHERE YEAR(p.actualStartDate) = :year")
        long sumParticipantsByYear(@Param("year") Integer year);

        /**
         * Sum training hours by year.
         */
        @Query("SELECT COALESCE(SUM(p.actualDurationHours), 0) FROM ProgramLifecycle p WHERE YEAR(p.actualStartDate) = :year")
        long sumTrainingHoursByYear(@Param("year") Integer year);

        /**
         * Count programs by year, month, and on-schedule flag.
         */
        @Query("SELECT COUNT(p) FROM ProgramLifecycle p WHERE YEAR(p.actualStartDate) = :year AND MONTH(p.actualStartDate) = :month AND p.isOnSchedule = :onSchedule")
        long countByYearMonthAndOnSchedule(@Param("year") Integer year,
                        @Param("month") Integer month,
                        @Param("onSchedule") Boolean onSchedule);

        /**
         * Count rescheduled programs by year and month.
         */
        @Query("SELECT COUNT(p) FROM ProgramLifecycle p WHERE YEAR(p.plannedStartDate) = :year AND MONTH(p.plannedStartDate) = :month AND p.isRescheduled = :rescheduled")
        long countByYearMonthAndRescheduled(@Param("year") Integer year,
                        @Param("month") Integer month,
                        @Param("rescheduled") Boolean rescheduled);

        /**
         * Count cancelled programs by year and month.
         */
        @Query("SELECT COUNT(p) FROM ProgramLifecycle p WHERE YEAR(p.plannedStartDate) = :year AND MONTH(p.plannedStartDate) = :month AND p.isCancelled = :cancelled")
        long countByYearMonthAndCancelled(@Param("year") Integer year,
                        @Param("month") Integer month,
                        @Param("cancelled") Boolean cancelled);

        /**
         * Find programs pending effectiveness review (2+ months after completion).
         */
        @Query("SELECT p FROM ProgramLifecycle p WHERE p.currentStatus = :status AND p.actualEndDate < :cutoffDate")
        List<ProgramLifecycle> findPendingEffectivenessReview(@Param("status") ProgramStatus status,
                        @Param("cutoffDate") LocalDate cutoffDate);

        /**
         * Find programs by year and status.
         */
        @Query("SELECT p FROM ProgramLifecycle p WHERE YEAR(p.actualStartDate) = :year AND p.currentStatus IN :statuses")
        List<ProgramLifecycle> findByYearAndStatusIn(@Param("year") Integer year,
                        @Param("statuses") Set<ProgramStatus> statuses);
}
