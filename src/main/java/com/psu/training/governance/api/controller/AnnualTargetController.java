package com.psu.training.governance.api.controller;

import com.psu.training.governance.domain.AnnualTrainingTarget;
import com.psu.training.governance.dto.AnnualTargetMetrics;
import com.psu.training.governance.service.AnnualTargetService;
import com.psu.training.governance.service.GovernanceMetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for annual training targets.
 */
@RestController
@RequestMapping("/api/governance/targets")
@RequiredArgsConstructor
@Slf4j
public class AnnualTargetController {

    private final AnnualTargetService targetService;
    private final GovernanceMetricsService metricsService;

    /**
     * Set annual target.
     * 
     * POST /api/governance/targets
     */
    @PostMapping
    public ResponseEntity<AnnualTrainingTarget> setTarget(@RequestBody TargetRequest request) {
        log.info("API: Setting annual target for year {}", request.targetYear());

        AnnualTrainingTarget target = targetService.setTarget(
                request.targetYear(),
                request.targetEvents(),
                request.targetParticipants(),
                request.targetTrainingHours(),
                request.setBy(),
                request.remarks());

        return ResponseEntity.status(HttpStatus.CREATED).body(target);
    }

    /**
     * Get target by year.
     * 
     * GET /api/governance/targets/{year}
     */
    @GetMapping("/{year}")
    public ResponseEntity<AnnualTrainingTarget> getTarget(@PathVariable Integer year) {
        log.debug("API: Fetching target for year {}", year);

        AnnualTrainingTarget target = targetService.getTargetByYear(year);
        return ResponseEntity.ok(target);
    }

    /**
     * Update target.
     * 
     * PUT /api/governance/targets/{year}
     */
    @PutMapping("/{year}")
    public ResponseEntity<AnnualTrainingTarget> updateTarget(
            @PathVariable Integer year,
            @RequestBody TargetRequest request) {

        log.info("API: Updating target for year {}", year);

        AnnualTrainingTarget target = targetService.updateTarget(
                year,
                request.targetEvents(),
                request.targetParticipants(),
                request.targetTrainingHours(),
                request.updatedBy(),
                request.remarks());

        return ResponseEntity.ok(target);
    }

    /**
     * Get all targets.
     * 
     * GET /api/governance/targets
     */
    @GetMapping
    public ResponseEntity<List<AnnualTrainingTarget>> getAllTargets() {
        log.debug("API: Fetching all targets");

        List<AnnualTrainingTarget> targets = targetService.getAllTargets();
        return ResponseEntity.ok(targets);
    }

    /**
     * Get target achievement metrics.
     * 
     * GET /api/governance/targets/{year}/achievement
     */
    @GetMapping("/{year}/achievement")
    public ResponseEntity<AnnualTargetMetrics> getAchievement(@PathVariable Integer year) {
        log.debug("API: Calculating achievement for year {}", year);

        AnnualTargetMetrics metrics = metricsService.calculateAnnualMetrics(year);
        return ResponseEntity.ok(metrics);
    }

    /**
     * Request DTO for target creation/update.
     */
    public record TargetRequest(
            Integer targetYear,
            Integer targetEvents,
            Integer targetParticipants,
            Integer targetTrainingHours,
            String setBy,
            String updatedBy,
            String remarks) {
    }
}
