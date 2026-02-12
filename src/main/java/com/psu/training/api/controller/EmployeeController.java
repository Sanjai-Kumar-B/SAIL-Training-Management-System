package com.psu.training.api.controller;

import com.psu.training.employee.domain.Employee;
import com.psu.training.employee.EmployeeService;
import com.psu.training.employee.EmployeeProfileService;
import com.psu.training.employee.dto.EmployeeProfileDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

/**
 * REST controller for employee snapshot management.
 * 
 * This controller is THIN - it only handles HTTP concerns and delegates
 * all business logic to EmployeeService.
 * 
 * Endpoints:
 * - POST /api/employees/snapshots - Upload employee snapshot
 * - GET /api/employees/{employeeId}/snapshots - View all snapshots for employee
 * - GET /api/employees/{employeeId}/snapshots/{month} - View specific month
 * snapshot
 */
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {

        private final EmployeeService employeeService;
        private final EmployeeProfileService employeeProfileService;

        /**
         * Upload/create employee snapshot for a specific month.
         */
        @PostMapping("/snapshots")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<Employee> uploadEmployeeSnapshot(
                        @RequestBody EmployeeSnapshotRequest request) {
                log.info("API: Creating employee snapshot for {} in month {}",
                                request.employeeId(), request.snapshotMonth());

                Employee employee = Employee.builder()
                                .employeeId(request.employeeId())
                                .name(request.name())
                                .department(request.department())
                                .designation(request.designation())
                                .email(request.email())
                                .phone(request.phoneNumber())
                                .dateOfJoining(request.dateOfJoining())
                                .status(request.employmentStatus())
                                .snapshotMonth(request.snapshotMonth())
                                .createdBy(request.createdBy())
                                .build();

                Employee created = employeeService.createSnapshot(employee);
                return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }

        /**
         * List all employees for the current month.
         * This is used by the frontend to display the employee master list.
         */
        @GetMapping
        @PreAuthorize("hasAnyRole('VIEWER', 'TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<List<Employee>> listEmployees() {
                log.debug("API: Fetching all employees for current month");
                YearMonth currentMonth = YearMonth.now();
                List<Employee> employees = employeeService.findActiveEmployeesByMonth(currentMonth);
                return ResponseEntity.ok(employees);
        }

        /**
         * View all snapshots for an employee across all months.
         */
        @GetMapping("/{employeeId}/snapshots")
        @PreAuthorize("hasAnyRole('VIEWER', 'TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<List<Employee>> viewSnapshots(
                        @PathVariable String employeeId) {
                log.debug("API: Fetching all snapshots for employee {}", employeeId);
                List<Employee> snapshots = employeeService.findEmployeeHistory(employeeId);
                return ResponseEntity.ok(snapshots);
        }

        /**
         * View employee snapshot for a specific month.
         */
        @GetMapping("/{employeeId}/snapshots/{month}")
        @PreAuthorize("hasAnyRole('VIEWER', 'TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<Employee> viewSnapshotByMonth(
                        @PathVariable String employeeId,
                        @PathVariable String month) {
                log.debug("API: Fetching snapshot for employee {} in month {}", employeeId, month);

                YearMonth yearMonth = YearMonth.parse(month);
                Employee snapshot = employeeService.findByEmployeeIdAndMonth(employeeId, yearMonth)
                                .orElseThrow(() -> new RuntimeException(
                                                String.format("Snapshot not found for employee %s in month %s",
                                                                employeeId, month)));

                return ResponseEntity.ok(snapshot);
        }

        /**
         * Get employee profile with training history.
         */
        @GetMapping("/{employeeId}/profile")
        @PreAuthorize("hasAnyRole('VIEWER', 'TRAINING_MANAGER', 'ADMIN')")
        public ResponseEntity<EmployeeProfileDTO> getEmployeeProfile(
                        @PathVariable String employeeId) {
                log.info("API: Fetching profile for employee {}", employeeId);
                EmployeeProfileDTO profile = employeeProfileService.getEmployeeProfile(employeeId);
                return ResponseEntity.ok(profile);
        }

        /**
         * Get active employees for a specific month.
         */
        @GetMapping("/active/{month}")
        public ResponseEntity<List<Employee>> getActiveEmployees(
                        @PathVariable String month) {
                log.debug("API: Fetching active employees for month {}", month);

                YearMonth yearMonth = YearMonth.parse(month);
                List<Employee> activeEmployees = employeeService.findActiveEmployeesByMonth(yearMonth);

                return ResponseEntity.ok(activeEmployees);
        }

        // Request record
        public record EmployeeSnapshotRequest(
                        String employeeId,
                        String name,
                        String department,
                        String designation,
                        String email,
                        String phoneNumber,
                        java.time.LocalDate dateOfJoining,
                        String employmentStatus,
                        YearMonth snapshotMonth,
                        String createdBy) {
        }
}
