package com.psu.training.api.controller;

import com.psu.training.attendance.domain.Attendance;
import com.psu.training.attendance.domain.AttendanceStatus;
import com.psu.training.attendance.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for attendance management.
 * 
 * This controller is THIN - it only handles HTTP concerns and delegates
 * all business logic to AttendanceService.
 * 
 * Endpoints:
 * - POST /api/attendance - Record attendance
 * - PUT /api/attendance/{id} - Update attendance
 * - DELETE /api/attendance/{id} - Delete attendance
 * - GET /api/attendance/program/{programId} - View attendance by program
 */
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Slf4j
public class AttendanceController {

        private final AttendanceService attendanceService;

        /**
         * Record attendance for an employee in a program.
         */
        @PostMapping
        @PreAuthorize("hasAnyRole('TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<Attendance> recordAttendance(
                        @RequestBody AttendanceRequest request) {
                log.info("API: Recording attendance for employee {} in program {}",
                                request.employeeId(), request.programId());

                Attendance attendance = Attendance.builder()
                                .programId(request.programId())
                                .employeeId(request.employeeId())
                                .name(request.name())
                                .status(request.status())
                                .attendanceDate(request.attendanceDate())
                                .remarks(request.remarks())
                                .recordedBy(request.recordedBy())
                                .build();

                Attendance recorded = attendanceService.recordAttendance(attendance);
                return ResponseEntity.status(HttpStatus.CREATED).body(recorded);
        }

        /**
         * Update existing attendance record.
         */
        @PutMapping("/{id}")
        @PreAuthorize("hasAnyRole('TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<Attendance> updateAttendance(
                        @PathVariable Long id,
                        @RequestBody AttendanceUpdateRequest request) {
                log.info("API: Updating attendance {}", id);

                Attendance updatedData = Attendance.builder()
                                .status(request.status())
                                .attendanceDate(request.attendanceDate())
                                .remarks(request.remarks())
                                .build();

                Attendance updated = attendanceService.updateAttendance(
                                id, updatedData, request.modifiedBy());

                return ResponseEntity.ok(updated);
        }

        /**
         * Delete attendance record.
         */
        @DeleteMapping("/{id}")
        @PreAuthorize("hasRole('ADMIN')") // Hard delete attendance is admin only
        public ResponseEntity<Void> deleteAttendance(@PathVariable Long id) {
                log.info("API: Deleting attendance {}", id);
                attendanceService.deleteAttendance(id);
                return ResponseEntity.noContent().build();
        }

        /**
         * View all attendance records for a program.
         */
        @GetMapping("/program/{programId}")
        public ResponseEntity<List<Attendance>> viewAttendanceByProgram(
                        @PathVariable Long programId) {
                log.debug("API: Fetching attendance for program {}", programId);
                List<Attendance> attendance = attendanceService.getAttendanceByProgram(programId);
                return ResponseEntity.ok(attendance);
        }

        /**
         * Get attendance statistics for a program.
         */
        @GetMapping("/program/{programId}/stats")
        public ResponseEntity<AttendanceService.AttendanceStats> getAttendanceStats(
                        @PathVariable Long programId) {
                log.debug("API: Fetching attendance stats for program {}", programId);
                AttendanceService.AttendanceStats stats = attendanceService.getAttendanceStats(programId);
                return ResponseEntity.ok(stats);
        }

        // Request records
        public record AttendanceRequest(
                        Long programId,
                        String employeeId,
                        String name,
                        AttendanceStatus status,
                        LocalDate attendanceDate,
                        String remarks,
                        String recordedBy) {
        }

        public record AttendanceUpdateRequest(
                        AttendanceStatus status,
                        LocalDate attendanceDate,
                        String remarks,
                        String modifiedBy) {
        }
}
