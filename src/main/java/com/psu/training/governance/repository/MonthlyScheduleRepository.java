package com.psu.training.governance.repository;

import com.psu.training.governance.domain.MonthlySchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for monthly schedule tracking.
 */
@Repository
public interface MonthlyScheduleRepository extends JpaRepository<MonthlySchedule, Long> {

    /**
     * Find schedule by year and month.
     */
    Optional<MonthlySchedule> findByScheduleYearAndScheduleMonth(Integer year, Integer month);

    /**
     * Check if schedule exists for year and month.
     */
    boolean existsByScheduleYearAndScheduleMonth(Integer year, Integer month);

    /**
     * Find all schedules for a year.
     */
    @Query("SELECT s FROM MonthlySchedule s WHERE s.scheduleYear = :year ORDER BY s.scheduleMonth")
    List<MonthlySchedule> findByYear(@Param("year") Integer year);

    /**
     * Find schedules within year range.
     */
    @Query("SELECT s FROM MonthlySchedule s WHERE s.scheduleYear BETWEEN :startYear AND :endYear ORDER BY s.scheduleYear, s.scheduleMonth")
    List<MonthlySchedule> findByYearRange(@Param("startYear") Integer startYear,
            @Param("endYear") Integer endYear);

    /**
     * Find all schedules ordered by year and month descending.
     */
    @Query("SELECT s FROM MonthlySchedule s ORDER BY s.scheduleYear DESC, s.scheduleMonth DESC")
    List<MonthlySchedule> findAllOrderByYearMonthDesc();
}
