package com.psu.training.governance.api.controller;

import com.psu.training.governance.domain.MonthlySchedule;
import com.psu.training.governance.dto.MonthlyAdherenceMetrics;
import com.psu.training.governance.service.GovernanceMetricsService;
import com.psu.training.governance.service.MonthlyScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for monthly schedules.
 */
@RestController
@RequestMapping("/api/governance/schedules")
@RequiredArgsConstructor
@Slf4j
public class MonthlyScheduleController {

    private final MonthlyScheduleService scheduleService;
    private final GovernanceMetricsService metricsService;

    /**
     * Create monthly schedule.
     * 
     * POST /api/governance/schedules
     */
    @PostMapping
    public ResponseEntity<MonthlySchedule> createSchedule(@RequestBody ScheduleRequest request) {
        log.info("API: Creating schedule for {}-{}", request.year(), request.month());

        MonthlySchedule schedule = scheduleService.createSchedule(
                request.year(),
                request.month(),
                request.plannedProgramsCount(),
                request.scheduleNotes(),
                request.createdBy());

        return ResponseEntity.status(HttpStatus.CREATED).body(schedule);
    }

    /**
     * Get schedule by year and month.
     * 
     * GET /api/governance/schedules/{year}/{month}
     */
    @GetMapping("/{year}/{month}")
    public ResponseEntity<MonthlySchedule> getSchedule(
            @PathVariable Integer year,
            @PathVariable Integer month) {

        log.debug("API: Fetching schedule for {}-{}", year, month);

        MonthlySchedule schedule = scheduleService.getScheduleByYearMonth(year, month);
        return ResponseEntity.ok(schedule);
    }

    /**
     * Update schedule.
     * 
     * PUT /api/governance/schedules/{year}/{month}
     */
    @PutMapping("/{year}/{month}")
    public ResponseEntity<MonthlySchedule> updateSchedule(
            @PathVariable Integer year,
            @PathVariable Integer month,
            @RequestBody UpdateScheduleRequest request) {

        log.info("API: Updating schedule for {}-{}", year, month);

        MonthlySchedule schedule = scheduleService.updateSchedule(
                year,
                month,
                request.plannedProgramsCount(),
                request.actualProgramsCount(),
                request.rescheduledProgramsCount(),
                request.cancelledProgramsCount(),
                request.scheduleNotes(),
                request.updatedBy());

        return ResponseEntity.ok(schedule);
    }

    /**
     * Get all schedules for a year.
     * 
     * GET /api/governance/schedules/{year}
     */
    @GetMapping("/{year}")
    public ResponseEntity<List<MonthlySchedule>> getSchedulesByYear(@PathVariable Integer year) {
        log.debug("API: Fetching schedules for year {}", year);

        List<MonthlySchedule> schedules = scheduleService.getSchedulesByYear(year);
        return ResponseEntity.ok(schedules);
    }

    /**
     * Get all schedules.
     * 
     * GET /api/governance/schedules
     */
    @GetMapping
    public ResponseEntity<List<MonthlySchedule>> getAllSchedules() {
        log.debug("API: Fetching all schedules");

        List<MonthlySchedule> schedules = scheduleService.getAllSchedules();
        return ResponseEntity.ok(schedules);
    }

    /**
     * Get monthly adherence metrics.
     * 
     * GET /api/governance/schedules/{year}/{month}/adherence
     */
    @GetMapping("/{year}/{month}/adherence")
    public ResponseEntity<MonthlyAdherenceMetrics> getAdherence(
            @PathVariable Integer year,
            @PathVariable Integer month) {

        log.debug("API: Calculating adherence for {}-{}", year, month);

        MonthlyAdherenceMetrics metrics = metricsService.calculateMonthlyAdherence(year, month);
        return ResponseEntity.ok(metrics);
    }

    /**
     * Request DTOs
     */
    public record ScheduleRequest(
            Integer year,
            Integer month,
            Integer plannedProgramsCount,
            String scheduleNotes,
            String createdBy) {
    }

    public record UpdateScheduleRequest(
            Integer plannedProgramsCount,
            Integer actualProgramsCount,
            Integer rescheduledProgramsCount,
            Integer cancelledProgramsCount,
            String scheduleNotes,
            String updatedBy) {
    }
}
