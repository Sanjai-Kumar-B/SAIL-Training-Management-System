package com.psu.training.governance.api.controller;

import com.psu.training.governance.domain.ProgramLifecycle;
import com.psu.training.governance.domain.ProgramStateTransition;
import com.psu.training.governance.domain.ProgramStatus;
import com.psu.training.governance.dto.ProgramCompletionMetrics;
import com.psu.training.governance.service.GovernanceMetricsService;
import com.psu.training.governance.service.ProgramLifecycleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for program lifecycle management.
 */
@RestController
@RequestMapping("/api/governance/lifecycle")
@RequiredArgsConstructor
@Slf4j
public class ProgramLifecycleController {

    private final ProgramLifecycleService lifecycleService;
    private final GovernanceMetricsService metricsService;

    /**
     * Initialize lifecycle for a program.
     * 
     * POST /api/governance/programs/{programId}/lifecycle
     */
    @PostMapping("/{programId}/lifecycle")
    public ResponseEntity<ProgramLifecycle> initializeLifecycle(
            @PathVariable Long programId,
            @RequestBody InitializeRequest request) {

        log.info("API: Initializing lifecycle for program {}", programId);

        ProgramLifecycle lifecycle = lifecycleService.initializeLifecycle(programId, request.createdBy());

        // Update planned details if provided
        if (request.plannedStartDate() != null) {
            lifecycleService.updatePlannedDetails(
                    programId,
                    request.plannedStartDate(),
                    request.plannedEndDate(),
                    request.plannedParticipants(),
                    request.plannedDurationHours(),
                    request.createdBy());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(lifecycle);
    }

    /**
     * Get lifecycle for a program.
     * 
     * GET /api/governance/programs/{programId}/lifecycle
     */
    @GetMapping("/{programId}/lifecycle")
    public ResponseEntity<ProgramLifecycle> getLifecycle(@PathVariable Long programId) {
        log.debug("API: Fetching lifecycle for program {}", programId);

        ProgramLifecycle lifecycle = lifecycleService.getByProgramId(programId);
        return ResponseEntity.ok(lifecycle);
    }

    /**
     * Transition program status.
     * 
     * POST /api/governance/programs/{programId}/transition
     */
    @PostMapping("/{programId}/transition")
    public ResponseEntity<ProgramLifecycle> transitionStatus(
            @PathVariable Long programId,
            @RequestBody TransitionRequest request) {

        log.info("API: Transitioning program {} to status {}", programId, request.newStatus());

        ProgramLifecycle lifecycle = lifecycleService.transitionStatus(
                programId,
                request.newStatus(),
                request.reason(),
                request.transitionBy());

        return ResponseEntity.ok(lifecycle);
    }

    /**
     * Get transition history for a program.
     * 
     * GET /api/governance/programs/{programId}/transitions
     */
    @GetMapping("/{programId}/transitions")
    public ResponseEntity<List<ProgramStateTransition>> getTransitionHistory(@PathVariable Long programId) {
        log.debug("API: Fetching transition history for program {}", programId);

        List<ProgramStateTransition> transitions = lifecycleService.getTransitionHistory(programId);
        return ResponseEntity.ok(transitions);
    }

    /**
     * Update planned details.
     * 
     * PUT /api/governance/programs/{programId}/planned
     */
    @PutMapping("/{programId}/planned")
    public ResponseEntity<ProgramLifecycle> updatePlannedDetails(
            @PathVariable Long programId,
            @RequestBody PlannedDetailsRequest request) {

        log.info("API: Updating planned details for program {}", programId);

        lifecycleService.updatePlannedDetails(
                programId,
                request.plannedStartDate(),
                request.plannedEndDate(),
                request.plannedParticipants(),
                request.plannedDurationHours(),
                request.updatedBy());

        ProgramLifecycle lifecycle = lifecycleService.getByProgramId(programId);
        return ResponseEntity.ok(lifecycle);
    }

    /**
     * Update actual details.
     * 
     * PUT /api/governance/programs/{programId}/actual
     */
    @PutMapping("/{programId}/actual")
    public ResponseEntity<ProgramLifecycle> updateActualDetails(
            @PathVariable Long programId,
            @RequestBody ActualDetailsRequest request) {

        log.info("API: Updating actual details for program {}", programId);

        lifecycleService.updateActualDetails(
                programId,
                request.actualStartDate(),
                request.actualEndDate(),
                request.actualParticipants(),
                request.actualDurationHours(),
                request.updatedBy());

        ProgramLifecycle lifecycle = lifecycleService.getByProgramId(programId);
        return ResponseEntity.ok(lifecycle);
    }

    /**
     * Get program completion metrics.
     * 
     * GET /api/governance/programs/{programId}/metrics
     */
    @GetMapping("/{programId}/metrics")
    public ResponseEntity<ProgramCompletionMetrics> getMetrics(@PathVariable Long programId) {
        log.debug("API: Calculating metrics for program {}", programId);

        ProgramCompletionMetrics metrics = metricsService.calculateProgramCompletionMetrics(programId);
        return ResponseEntity.ok(metrics);
    }

    /**
     * Get programs by status.
     * 
     * GET /api/governance/programs/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProgramLifecycle>> getProgramsByStatus(@PathVariable ProgramStatus status) {
        log.debug("API: Fetching programs with status {}", status);

        List<ProgramLifecycle> programs = lifecycleService.findByStatus(status);
        return ResponseEntity.ok(programs);
    }

    /**
     * Request DTOs
     */
    public record InitializeRequest(
            String createdBy,
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            Integer plannedParticipants,
            Integer plannedDurationHours) {
    }

    public record TransitionRequest(
            ProgramStatus newStatus,
            String reason,
            String transitionBy) {
    }

    public record PlannedDetailsRequest(
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            Integer plannedParticipants,
            Integer plannedDurationHours,
            String updatedBy) {
    }

    public record ActualDetailsRequest(
            LocalDate actualStartDate,
            LocalDate actualEndDate,
            Integer actualParticipants,
            Integer actualDurationHours,
            String updatedBy) {
    }
}
