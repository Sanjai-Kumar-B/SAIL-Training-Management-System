package com.psu.training.api.controller;

import com.psu.training.orchestration.TrainingLifecycleService;
import com.psu.training.program.domain.Program;
import com.psu.training.program.domain.ProgramStatus;
import com.psu.training.program.ProgramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST controller for training program management.
 * 
 * This controller is THIN - it only handles HTTP concerns and delegates
 * all business logic to services.
 * 
 * Endpoints:
 * - POST /api/programs - Create new program
 * - PUT /api/programs/{id}/schedule - Schedule program
 * - PUT /api/programs/{id}/conduct - Mark as conducted
 * - POST /api/programs/{id}/close - Close program (orchestrated)
 * - GET /api/programs/{id}/close-preview - Preview closure
 * - GET /api/programs/{id} - Get program by ID
 * - GET /api/programs/status/{status} - Get programs by status
 */
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/programs")
@RequiredArgsConstructor
@Slf4j
public class ProgramController {

        private final ProgramService programService;
        private final TrainingLifecycleService lifecycleService;

        /**
         * Create a new training program.
         */
        @PostMapping
        @PreAuthorize("hasRole('TRAINING_MANAGER') or hasRole('ADMIN')")
        public ResponseEntity<Program> createProgram(@RequestBody ProgramRequest request) {
                log.info("API: Creating program {}", request.programCode());

                Program program = Program.builder()
                                .programCode(request.programCode())
                                .title(request.title())
                                .description(request.description())
                                .category(request.category())
                                .durationHours(request.durationHours())
                                .venue(request.venue())
                                .trainer(request.trainer())
                                .maxParticipants(request.maxParticipants())
                                .remarks(request.remarks())
                                .createdBy(request.createdBy())
                                .build();

                Program created = programService.createProgram(program);
                return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }

        /**
         * Schedule a program (CREATED → SCHEDULED).
         */
        @PutMapping("/{id}/schedule")
        @PreAuthorize("hasRole('TRAINING_MANAGER') or hasRole('ADMIN')")
        public ResponseEntity<Program> scheduleProgram(
                        @PathVariable Long id,
                        @RequestBody ScheduleRequest request) {
                log.info("API: Scheduling program {}", id);

                Program scheduled = programService.scheduleProgram(
                                id,
                                request.scheduledDate(),
                                request.modifiedBy());

                return ResponseEntity.ok(scheduled);
        }

        /**
         * Mark program as conducted (SCHEDULED → CONDUCTED).
         */
        @PutMapping("/{id}/conduct")
        @PreAuthorize("hasRole('TRAINING_MANAGER') or hasRole('ADMIN')")
        public ResponseEntity<Program> markAsConducted(
                        @PathVariable Long id,
                        @RequestBody ConductRequest request) {
                log.info("API: Marking program {} as conducted", id);

                Program conducted = programService.markAsConducted(
                                id,
                                request.conductedDate(),
                                request.modifiedBy());

                return ResponseEntity.ok(conducted);
        }

        /**
         * Close program with orchestrated workflow (CONDUCTED → CLOSED).
         * Uses TrainingLifecycleService for coordinated closure.
         */
        @PostMapping("/{id}/close")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ProgramClosureResponse> closeProgram(
                        @PathVariable Long id,
                        @RequestBody CloseRequest request) {
                log.info("API: Closing program {} via orchestration", id);

                TrainingLifecycleService.ProgramClosureResult result = lifecycleService.closeTrainingProgram(id,
                                request.performedBy());

                ProgramClosureResponse response = new ProgramClosureResponse(
                                result.closedProgram(),
                                result.generatedHistory().size(),
                                result.totalAttendanceRecords(),
                                result.presentAttendanceCount(),
                                result.getSummary());

                return ResponseEntity.ok(response);
        }

        /**
         * Preview program closure without executing.
         */
        @GetMapping("/{id}/close-preview")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<ProgramClosurePreviewResponse> previewProgramClosure(
                        @PathVariable Long id) {
                log.info("API: Previewing closure for program {}", id);

                TrainingLifecycleService.ProgramClosurePreview preview = lifecycleService.previewProgramClosure(id);

                ProgramClosurePreviewResponse response = new ProgramClosurePreviewResponse(
                                preview.programCode(),
                                preview.currentStatus(),
                                preview.canClose(),
                                preview.totalAttendance(),
                                preview.presentCount(),
                                preview.absentCount(),
                                preview.partialCount(),
                                preview.onLeaveCount(),
                                preview.getCannotCloseReason());

                return ResponseEntity.ok(response);
        }

        /**
         * Get program by ID.
         */
        @GetMapping("/{id}")
        public ResponseEntity<Program> getProgramById(@PathVariable Long id) {
                log.debug("API: Fetching program {}", id);
                Program program = programService.findProgramById(id);
                return ResponseEntity.ok(program);
        }

        /**
         * Get programs by status.
         */
        @GetMapping("/status/{status}")
        public ResponseEntity<List<Program>> getProgramsByStatus(
                        @PathVariable ProgramStatus status) {
                log.debug("API: Fetching programs with status {}", status);
                List<Program> programs = programService.findByStatus(status);
                return ResponseEntity.ok(programs);
        }

        // Request/Response records
        public record ProgramRequest(
                        String programCode,
                        String title,
                        String description,
                        String category,
                        Integer durationHours,
                        String venue,
                        String trainer,
                        Integer maxParticipants,
                        String remarks,
                        String createdBy) {
        }

        public record ScheduleRequest(LocalDateTime scheduledDate, String modifiedBy) {
        }

        public record ConductRequest(LocalDateTime conductedDate, String modifiedBy) {
        }

        public record CloseRequest(String performedBy) {
        }

        public record ProgramClosureResponse(
                        Program closedProgram,
                        int historyRecordsGenerated,
                        long totalAttendanceRecords,
                        long presentAttendanceCount,
                        String summary) {
        }

        public record ProgramClosurePreviewResponse(
                        String programCode,
                        ProgramStatus currentStatus,
                        boolean canClose,
                        long totalAttendance,
                        long presentCount,
                        long absentCount,
                        long partialCount,
                        long onLeaveCount,
                        String cannotCloseReason) {
        }
}
