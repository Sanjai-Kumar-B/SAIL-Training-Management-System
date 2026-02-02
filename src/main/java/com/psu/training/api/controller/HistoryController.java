package com.psu.training.api.controller;

import com.psu.training.history.domain.TrainingHistory;
import com.psu.training.history.TrainingHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for training history (READ-ONLY).
 * 
 * This controller is THIN - it only handles HTTP concerns and delegates
 * all business logic to TrainingHistoryService.
 * 
 * Training history is APPEND-ONLY and IMMUTABLE, so this controller
 * provides only read operations. History is generated automatically
 * when programs are closed.
 * 
 * Endpoints:
 * - GET /api/history/employee/{employeeId} - View history for employee
 * - GET /api/history/program/{programId} - View history for program
 * - GET /api/history/date-range - View history by date range
 * - GET /api/history/category/{category} - View history by category
 * - GET /api/history/department/{department} - View history by department
 */
@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
@Slf4j
public class HistoryController {

    private final TrainingHistoryService historyService;

    /**
     * View training history for an employee.
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<TrainingHistory>> viewEmployeeHistory(
            @PathVariable String employeeId) {
        log.debug("API: Fetching training history for employee {}", employeeId);
        List<TrainingHistory> history = historyService.getEmployeeHistory(employeeId);
        return ResponseEntity.ok(history);
    }

    /**
     * View training history for a program.
     */
    @GetMapping("/program/{programId}")
    public ResponseEntity<List<TrainingHistory>> viewProgramHistory(
            @PathVariable Long programId) {
        log.debug("API: Fetching training history for program {}", programId);
        List<TrainingHistory> history = historyService.getProgramHistory(programId);
        return ResponseEntity.ok(history);
    }

    /**
     * View training history within a date range.
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<TrainingHistory>> viewHistoryByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        log.debug("API: Fetching training history from {} to {}", startDate, endDate);
        List<TrainingHistory> history = historyService.getHistoryByDateRange(startDate, endDate);
        return ResponseEntity.ok(history);
    }

    /**
     * View training history by category.
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<TrainingHistory>> viewHistoryByCategory(
            @PathVariable String category) {
        log.debug("API: Fetching training history for category {}", category);
        List<TrainingHistory> history = historyService.getHistoryByCategory(category);
        return ResponseEntity.ok(history);
    }

    /**
     * View training history by department.
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<List<TrainingHistory>> viewHistoryByDepartment(
            @PathVariable String department) {
        log.debug("API: Fetching training history for department {}", department);
        List<TrainingHistory> history = historyService.getHistoryByDepartment(department);
        return ResponseEntity.ok(history);
    }

    /**
     * Get training count for an employee.
     */
    @GetMapping("/employee/{employeeId}/count")
    public ResponseEntity<Long> getEmployeeTrainingCount(
            @PathVariable String employeeId) {
        log.debug("API: Counting trainings for employee {}", employeeId);
        long count = historyService.countEmployeeTrainings(employeeId);
        return ResponseEntity.ok(count);
    }
}
