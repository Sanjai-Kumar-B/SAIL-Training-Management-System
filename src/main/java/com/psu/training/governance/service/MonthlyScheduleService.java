package com.psu.training.governance.service;

import com.psu.training.governance.domain.MonthlySchedule;
import com.psu.training.governance.repository.MonthlyScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing monthly training schedules.
 * 
 * Responsibilities:
 * - Create and update monthly schedules
 * - Track planned vs actual program counts
 * - Monitor schedule adherence
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MonthlyScheduleService {

    private final MonthlyScheduleRepository scheduleRepository;
    private final AnnualTargetService annualTargetService;

    /**
     * Create monthly schedule.
     * 
     * @param year                 Year
     * @param month                Month (1-12)
     * @param plannedProgramsCount Number of programs planned
     * @param scheduleNotes        Additional notes
     * @param createdBy            Who created the schedule
     * @return Created schedule
     */
    @Transactional
    public MonthlySchedule createSchedule(Integer year,
            Integer month,
            Integer plannedProgramsCount,
            String scheduleNotes,
            String createdBy) {

        log.info("Creating monthly schedule for {}-{}", year, month);

        // Validate month
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        // Check if schedule already exists
        if (scheduleRepository.existsByScheduleYearAndScheduleMonth(year, month)) {
            throw new IllegalStateException("Schedule already exists for " + year + "-" + month);
        }

        if (plannedProgramsCount == null || plannedProgramsCount < 0) {
            throw new IllegalArgumentException("Planned programs count must be >= 0");
        }

        // Validate against Annual Target (Enterprise Hardening)
        validateAgainstAnnualTarget(year, plannedProgramsCount, 0);

        MonthlySchedule schedule = MonthlySchedule.builder()
                .scheduleYear(year)
                .scheduleMonth(month)
                .plannedProgramsCount(plannedProgramsCount)
                .actualProgramsCount(0)
                .rescheduledProgramsCount(0)
                .cancelledProgramsCount(0)
                .scheduleNotes(scheduleNotes)
                .createdDate(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        schedule = scheduleRepository.save(schedule);

        log.info("Monthly schedule created for {}-{}: {} programs planned", year, month, plannedProgramsCount);

        return schedule;
    }

    /**
     * Update monthly schedule.
     * 
     * @param year                     Year
     * @param month                    Month (1-12)
     * @param plannedProgramsCount     Number of programs planned
     * @param actualProgramsCount      Number of programs actually executed
     * @param rescheduledProgramsCount Number of programs rescheduled
     * @param cancelledProgramsCount   Number of programs cancelled
     * @param scheduleNotes            Additional notes
     * @param updatedBy                Who updated the schedule
     * @return Updated schedule
     */
    @Transactional
    public MonthlySchedule updateSchedule(Integer year,
            Integer month,
            Integer plannedProgramsCount,
            Integer actualProgramsCount,
            Integer rescheduledProgramsCount,
            Integer cancelledProgramsCount,
            String scheduleNotes,
            String updatedBy) {

        log.info("Updating monthly schedule for {}-{}", year, month);

        MonthlySchedule schedule = getScheduleByYearMonth(year, month);

        if (plannedProgramsCount != null) {
            validateAgainstAnnualTarget(year, plannedProgramsCount, schedule.getPlannedProgramsCount());
            schedule.setPlannedProgramsCount(plannedProgramsCount);
        }
        if (actualProgramsCount != null) {
            schedule.setActualProgramsCount(actualProgramsCount);
        }
        if (rescheduledProgramsCount != null) {
            schedule.setRescheduledProgramsCount(rescheduledProgramsCount);
        }
        if (cancelledProgramsCount != null) {
            schedule.setCancelledProgramsCount(cancelledProgramsCount);
        }
        if (scheduleNotes != null) {
            schedule.setScheduleNotes(scheduleNotes);
        }

        schedule.setLastModifiedDate(LocalDateTime.now());
        schedule.setLastModifiedBy(updatedBy);

        schedule = scheduleRepository.save(schedule);

        log.info("Monthly schedule updated for {}-{}", year, month);

        return schedule;
    }

    /**
     * Increment actual programs count.
     */
    @Transactional
    public void incrementActualCount(Integer year, Integer month) {
        MonthlySchedule schedule = getScheduleByYearMonth(year, month);
        schedule.setActualProgramsCount(schedule.getActualProgramsCount() + 1);
        scheduleRepository.save(schedule);
    }

    /**
     * Increment rescheduled programs count.
     */
    @Transactional
    public void incrementRescheduledCount(Integer year, Integer month) {
        MonthlySchedule schedule = getScheduleByYearMonth(year, month);
        schedule.setRescheduledProgramsCount(schedule.getRescheduledProgramsCount() + 1);
        scheduleRepository.save(schedule);
    }

    /**
     * Increment cancelled programs count.
     */
    @Transactional
    public void incrementCancelledCount(Integer year, Integer month) {
        MonthlySchedule schedule = getScheduleByYearMonth(year, month);
        schedule.setCancelledProgramsCount(schedule.getCancelledProgramsCount() + 1);
        scheduleRepository.save(schedule);
    }

    /**
     * Get schedule by year and month.
     */
    public MonthlySchedule getScheduleByYearMonth(Integer year, Integer month) {
        return scheduleRepository.findByScheduleYearAndScheduleMonth(year, month)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Schedule not found for " + year + "-" + month));
    }

    /**
     * Find schedule by year and month (optional).
     */
    public Optional<MonthlySchedule> findScheduleByYearMonth(Integer year, Integer month) {
        return scheduleRepository.findByScheduleYearAndScheduleMonth(year, month);
    }

    /**
     * Get all schedules for a year.
     */
    public List<MonthlySchedule> getSchedulesByYear(Integer year) {
        return scheduleRepository.findByYear(year);
    }

    /**
     * Get all schedules ordered by year and month descending.
     */
    public List<MonthlySchedule> getAllSchedules() {
        return scheduleRepository.findAllOrderByYearMonthDesc();
    }

    /**
     * Check if schedule exists for year and month.
     */
    public boolean scheduleExistsForYearMonth(Integer year, Integer month) {
        return scheduleRepository.existsByScheduleYearAndScheduleMonth(year, month);
    }

    /**
     * Validate monthly planned programs against annual target.
     */
    private void validateAgainstAnnualTarget(Integer year, Integer newPlannedCount, Integer oldPlannedCount) {
        annualTargetService.findTargetByYear(year).ifPresent(annualTarget -> {
            List<MonthlySchedule> allSchedules = scheduleRepository.findByYear(year);
            int currentTotalPlanned = allSchedules.stream()
                    .mapToInt(MonthlySchedule::getPlannedProgramsCount)
                    .sum();

            int projectedTotal = currentTotalPlanned - (oldPlannedCount != null ? oldPlannedCount : 0)
                    + newPlannedCount;

            if (projectedTotal > annualTarget.getTargetEvents()) {
                throw new IllegalStateException(String.format(
                        "Total monthly planned programs (%d) would exceed annual target (%d) for year %d",
                        projectedTotal, annualTarget.getTargetEvents(), year));
            }

            if (projectedTotal < currentTotalPlanned) {
                log.warn("Monthly plan reduction: Projected total {} is now further below annual target {}",
                        projectedTotal, annualTarget.getTargetEvents());
            }
        });
    }
}
