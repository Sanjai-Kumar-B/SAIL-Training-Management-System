package com.psu.training.api.controller;

import com.psu.training.nomination.NominationService;
import com.psu.training.nomination.domain.Nomination;
import com.psu.training.nomination.domain.NominationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for nomination management.
 */
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/nominations")
@RequiredArgsConstructor
@Slf4j
public class NominationController {

        private final NominationService nominationService;

        /**
         * Nominate an employee
         * POST /api/nominations
         */
        @PostMapping
        @PreAuthorize("hasAnyRole('TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<Nomination> nominateEmployee(@RequestBody NominationRequest request) {
                log.info("API: Nominating employee {} for schedule {}",
                                request.employeeNumber(), request.scheduleId());

                Nomination nomination = nominationService.nominateEmployee(
                                request.programId(),
                                request.programCode(),
                                request.programTitle(),
                                request.scheduleId(),
                                request.employeeNumber(),
                                request.nominatedBy(),
                                request.remarks());

                return ResponseEntity.status(HttpStatus.CREATED).body(nomination);
        }

        /**
         * Bulk nominate employees
         * POST /api/nominations/bulk
         */
        @PostMapping("/bulk")
        @PreAuthorize("hasAnyRole('TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<List<Nomination>> bulkNominate(@RequestBody BulkNominationRequest request) {
                log.info("API: Bulk nominating {} employees for schedule {}",
                                request.employeeNumbers().size(), request.scheduleId());

                List<Nomination> nominations = nominationService.bulkNominate(
                                request.programId(),
                                request.programCode(),
                                request.programTitle(),
                                request.scheduleId(),
                                request.employeeNumbers(),
                                request.nominatedBy(),
                                request.remarks());

                return ResponseEntity.status(HttpStatus.CREATED).body(nominations);
        }

        /**
         * Update nomination status
         * PUT /api/nominations/{id}/status
         */
        @PutMapping("/{id}/status")
        @PreAuthorize("hasAnyRole('TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<Nomination> updateStatus(
                        @PathVariable Long id,
                        @RequestBody StatusUpdateRequest request) {
                log.info("API: Updating nomination {} to status {}", id, request.status());

                Nomination nomination = nominationService.updateNominationStatus(
                                id, request.status(), request.updatedBy());

                return ResponseEntity.ok(nomination);
        }

        /**
         * Remove nomination
         * DELETE /api/nominations/{id}
         */
        @DeleteMapping("/{id}")
        @PreAuthorize("hasAnyRole('TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<Void> removeNomination(
                        @PathVariable Long id,
                        @RequestParam String deletedBy) {
                log.info("API: Removing nomination {}", id);
                nominationService.removeNomination(id, deletedBy);
                return ResponseEntity.noContent().build();
        }

        /**
         * Get nominations for a schedule
         * GET /api/nominations/schedule/{scheduleId}
         */
        @GetMapping("/schedule/{scheduleId}")
        public ResponseEntity<List<Nomination>> getScheduleNominations(@PathVariable Long scheduleId) {
                log.debug("API: Fetching nominations for schedule {}", scheduleId);
                List<Nomination> nominations = nominationService.getScheduleNominations(scheduleId);
                return ResponseEntity.ok(nominations);
        }

        /**
         * Get nomination statistics
         * GET /api/nominations/schedule/{scheduleId}/stats
         */
        @GetMapping("/schedule/{scheduleId}/stats")
        public ResponseEntity<NominationService.NominationStats> getNominationStats(
                        @PathVariable Long scheduleId) {
                log.debug("API: Fetching nomination stats for schedule {}", scheduleId);
                NominationService.NominationStats stats = nominationService.getNominationStats(scheduleId);
                return ResponseEntity.ok(stats);
        }

        // Request records
        public record NominationRequest(
                        Long programId,
                        String programCode,
                        String programTitle,
                        Long scheduleId,
                        String employeeNumber,
                        String nominatedBy,
                        String remarks) {
        }

        public record BulkNominationRequest(
                        Long programId,
                        String programCode,
                        String programTitle,
                        Long scheduleId,
                        List<String> employeeNumbers,
                        String nominatedBy,
                        String remarks) {
        }

        public record StatusUpdateRequest(
                        NominationStatus status,
                        String updatedBy) {
        }
}
