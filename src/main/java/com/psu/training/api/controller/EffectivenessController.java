package com.psu.training.api.controller;

import com.psu.training.effectiveness.EffectivenessService;
import com.psu.training.effectiveness.EffectivenessService.*;
import com.psu.training.effectiveness.domain.Effectiveness;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Effectiveness Evaluation
 * 
 * Endpoints:
 * - POST /api/effectiveness - Create effectiveness
 * - PUT /api/effectiveness/{id}/send - Send form
 * - PUT /api/effectiveness/{id}/submit - Submit response
 * - GET /api/effectiveness/program/{programId} - View by program
 * - GET /api/effectiveness/employee/{employeeId} - View by employee
 * - GET /api/effectiveness/program/{programId}/stats - View statistics
 * - GET /api/effectiveness/program/{programId}/eligible - View eligible
 * employees
 */
@RestController
@RequestMapping("/api/effectiveness")
@RequiredArgsConstructor
@Slf4j
public class EffectivenessController {

    private final EffectivenessService effectivenessService;

    /**
     * Create effectiveness evaluation
     * 
     * CRITICAL: Validates that feedback is SUBMITTED before allowing creation
     */
    @PostMapping
    public ResponseEntity<Effectiveness> createEffectiveness(
            @RequestBody EffectivenessRequest request,
            @RequestParam String createdBy) {
        log.info("POST /api/effectiveness - Creating effectiveness for program {} and employee {}",
                request.programId(), request.employeeId());

        Effectiveness effectiveness = effectivenessService.createEffectiveness(request, createdBy);
        return ResponseEntity.ok(effectiveness);
    }

    /**
     * Send effectiveness form to employee/supervisor
     * 
     * Transitions status from PENDING to SENT
     */
    @PutMapping("/{id}/send")
    public ResponseEntity<Effectiveness> sendEffectiveness(
            @PathVariable Long id,
            @RequestParam String sentBy) {
        log.info("PUT /api/effectiveness/{}/send - Sending effectiveness form", id);

        Effectiveness effectiveness = effectivenessService.sendEffectiveness(id, sentBy);
        return ResponseEntity.ok(effectiveness);
    }

    /**
     * Submit effectiveness response
     * 
     * Transitions status from SENT to RECEIVED
     */
    @PutMapping("/{id}/submit")
    public ResponseEntity<Effectiveness> submitResponse(
            @PathVariable Long id,
            @RequestBody EffectivenessResponse response,
            @RequestParam String submittedBy) {
        log.info("PUT /api/effectiveness/{}/submit - Submitting effectiveness response", id);

        Effectiveness effectiveness = effectivenessService.submitResponse(id, response, submittedBy);
        return ResponseEntity.ok(effectiveness);
    }

    /**
     * Get all effectiveness evaluations for a program
     */
    @GetMapping("/program/{programId}")
    public ResponseEntity<List<Effectiveness>> getByProgram(@PathVariable Long programId) {
        log.info("GET /api/effectiveness/program/{} - Fetching effectiveness evaluations", programId);

        List<Effectiveness> evaluations = effectivenessService.getByProgram(programId);
        return ResponseEntity.ok(evaluations);
    }

    /**
     * Get all effectiveness evaluations by an employee
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<Effectiveness>> getByEmployee(@PathVariable String employeeId) {
        log.info("GET /api/effectiveness/employee/{} - Fetching effectiveness evaluations", employeeId);

        List<Effectiveness> evaluations = effectivenessService.getByEmployee(employeeId);
        return ResponseEntity.ok(evaluations);
    }

    /**
     * Get effectiveness statistics for a program
     */
    @GetMapping("/program/{programId}/stats")
    public ResponseEntity<EffectivenessStats> getStats(@PathVariable Long programId) {
        log.info("GET /api/effectiveness/program/{}/stats - Fetching statistics", programId);

        EffectivenessStats stats = effectivenessService.getStats(programId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Get eligible employees for effectiveness evaluation
     * 
     * Returns employees who have SUBMITTED feedback but no effectiveness record
     */
    @GetMapping("/program/{programId}/eligible")
    public ResponseEntity<List<EligibleEmployee>> getEligibleEmployees(@PathVariable Long programId) {
        log.info("GET /api/effectiveness/program/{}/eligible - Fetching eligible employees", programId);

        List<EligibleEmployee> employees = effectivenessService.getEligibleEmployees(programId);
        return ResponseEntity.ok(employees);
    }
}
