package com.psu.training.governance.api.controller;

import com.psu.training.governance.dto.AnnualTargetMetrics;
import com.psu.training.governance.dto.MonthlyAdherenceMetrics;
import com.psu.training.governance.dto.ProgramCompletionMetrics;
import com.psu.training.governance.service.GovernanceMetricsService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST controller for governance dashboard.
 */
@RestController
@RequestMapping("/api/governance/dashboard")
@RequiredArgsConstructor
@Slf4j
public class GovernanceDashboardController {

    private final GovernanceMetricsService metricsService;

    /**
     * Get annual metrics.
     * 
     * GET /api/governance/dashboard/annual/{year}
     */
    @GetMapping("/annual/{year}")
    public ResponseEntity<AnnualTargetMetrics> getAnnualMetrics(@PathVariable Integer year) {
        log.debug("API: Fetching annual metrics for {}", year);

        AnnualTargetMetrics metrics = metricsService.calculateAnnualMetrics(year);
        return ResponseEntity.ok(metrics);
    }

    /**
     * Get monthly metrics.
     * 
     * GET /api/governance/dashboard/monthly/{year}/{month}
     */
    @GetMapping("/monthly/{year}/{month}")
    public ResponseEntity<MonthlyAdherenceMetrics> getMonthlyMetrics(
            @PathVariable Integer year,
            @PathVariable Integer month) {

        log.debug("API: Fetching monthly metrics for {}-{}", year, month);

        MonthlyAdherenceMetrics metrics = metricsService.calculateMonthlyAdherence(year, month);
        return ResponseEntity.ok(metrics);
    }

    /**
     * Get program metrics.
     * 
     * GET /api/governance/dashboard/program/{programId}
     */
    @GetMapping("/program/{programId}")
    public ResponseEntity<ProgramCompletionMetrics> getProgramMetrics(@PathVariable Long programId) {
        log.debug("API: Fetching program metrics for {}", programId);

        ProgramCompletionMetrics metrics = metricsService.calculateProgramCompletionMetrics(programId);
        return ResponseEntity.ok(metrics);
    }

    /**
     * Get comprehensive dashboard overview.
     * 
     * GET /api/governance/dashboard/overview
     */
    @GetMapping("/overview")
    public ResponseEntity<DashboardOverview> getOverview(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        // Default to current year/month if not provided
        if (year == null) {
            year = LocalDate.now().getYear();
        }
        if (month == null) {
            month = LocalDate.now().getMonthValue();
        }

        log.debug("API: Fetching dashboard overview for {}-{}", year, month);

        AnnualTargetMetrics annualMetrics = metricsService.calculateAnnualMetrics(year);
        MonthlyAdherenceMetrics monthlyMetrics = metricsService.calculateMonthlyAdherence(year, month);

        DashboardOverview overview = DashboardOverview.builder()
                .year(year)
                .month(month)
                .annualMetrics(annualMetrics)
                .monthlyMetrics(monthlyMetrics)
                .build();

        return ResponseEntity.ok(overview);
    }

    /**
     * Dashboard overview DTO.
     */
    @Data
    @Builder
    public static class DashboardOverview {
        private Integer year;
        private Integer month;
        private AnnualTargetMetrics annualMetrics;
        private MonthlyAdherenceMetrics monthlyMetrics;
    }
}
