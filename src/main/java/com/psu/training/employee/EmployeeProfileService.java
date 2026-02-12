package com.psu.training.employee;

import com.psu.training.employee.domain.Employee;
import com.psu.training.employee.dto.EmployeeProfileDTO;
import com.psu.training.history.TrainingHistoryService;
import com.psu.training.history.domain.TrainingHistory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for employee profile aggregation.
 * 
 * Implements LOGICAL JOIN between:
 * - employees table (LIVE HR master data)
 * - training_history table (LEGACY + LIVE read-only data)
 * 
 * NO database foreign keys - relationship is logical only.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeProfileService {

    private final EmployeeService employeeService;
    private final TrainingHistoryService trainingHistoryService;

    /**
     * Get complete employee profile with training history.
     * 
     * Logical JOIN: employees.employee_number = training_history.employee_id
     * 
     * Works even if:
     * - Employee exists without training history
     * - Training history exists without employee
     * - SPNO is NULL in legacy records
     * 
     * @param employeeNumber Employee number (SPNO)
     * @return Employee profile with training history
     */
    @Transactional(readOnly = true)
    public EmployeeProfileDTO getEmployeeProfile(String employeeId) {
        log.info("Fetching employee profile for: {}", employeeId);

        // Fetch employee from LIVE master data
        Optional<Employee> employeeOpt = employeeService.findByEmployeeId(employeeId);

        if (employeeOpt.isEmpty()) {
            log.warn("Employee {} not found in master data", employeeId);
            throw new RuntimeException(String.format("Employee %s not found", employeeId));
        }

        Employee employee = employeeOpt.get();

        // Fetch training history (LEGACY + LIVE, read-only)
        // Logical JOIN: employeeId = employeeId
        List<TrainingHistory> trainingHistory = trainingHistoryService.getEmployeeHistory(employeeId);

        log.debug("Found {} training records for employee {}", trainingHistory.size(), employeeId);

        // Build profile DTO
        return buildEmployeeProfile(employee, trainingHistory);
    }

    /**
     * Build employee profile DTO from employee and training history.
     */
    private EmployeeProfileDTO buildEmployeeProfile(Employee employee, List<TrainingHistory> trainingHistory) {
        // Convert training history to DTOs
        List<EmployeeProfileDTO.TrainingRecordDTO> trainingRecords = trainingHistory.stream()
                .map(this::convertToTrainingRecordDTO)
                .collect(Collectors.toList());

        // Calculate summary metrics
        int totalTrainings = trainingHistory.size();
        int trainingsThisYear = countTrainingsThisYear(trainingHistory);
        double totalTrainingHours = calculateTotalHours(trainingHistory);

        // Build profile
        return EmployeeProfileDTO.builder()
                // Employee master data (LIVE)
                .employeeId(employee.getEmployeeId())
                .name(employee.getName())
                .designation(employee.getDesignation())
                .grade(employee.getGrade())
                .department(employee.getDepartment())
                .category(employee.getCategory())
                .status(employee.getStatus())
                .dateOfJoining(employee.getDateOfJoining())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .location(employee.getLocation())
                // Training history summary
                .totalTrainings(totalTrainings)
                .trainingsThisYear(trainingsThisYear)
                .totalTrainingHours(totalTrainingHours)
                // Training history records (LEGACY + LIVE, read-only)
                .trainingHistory(trainingRecords)
                .build();
    }

    /**
     * Convert TrainingHistory entity to DTO.
     * Preserves legacy data AS-IS (including NULLs).
     */
    private EmployeeProfileDTO.TrainingRecordDTO convertToTrainingRecordDTO(TrainingHistory history) {
        // Convert Integer durationHours to Double for DTO
        Double durationHoursDouble = history.getDurationHours() != null
                ? history.getDurationHours().doubleValue()
                : null;

        return EmployeeProfileDTO.TrainingRecordDTO.builder()
                .id(history.getId())
                .programCode(history.getProgramCode())
                .programTitle(history.getProgramTitle())
                .programCategory(history.getProgramCategory())
                .completionDate(history.getCompletionDate())
                .durationHours(durationHoursDouble)
                .attendanceStatus(history.getAttendanceStatus())
                .trainer(history.getTrainer())
                .venue(history.getVenue())
                .remarks(history.getRemarks())
                .isLegacyRecord(true) // All training_history records are read-only
                .build();
    }

    /**
     * Count trainings completed this year.
     */
    private int countTrainingsThisYear(List<TrainingHistory> trainingHistory) {
        int currentYear = LocalDate.now().getYear();
        return (int) trainingHistory.stream()
                .filter(th -> th.getCompletionDate() != null)
                .filter(th -> th.getCompletionDate().getYear() == currentYear)
                .count();
    }

    /**
     * Calculate total training hours.
     */
    private double calculateTotalHours(List<TrainingHistory> trainingHistory) {
        return trainingHistory.stream()
                .filter(th -> th.getDurationHours() != null)
                .mapToDouble(TrainingHistory::getDurationHours)
                .sum();
    }

    /**
     * Check if employee has any training history.
     */
    @Transactional(readOnly = true)
    public boolean hasTrainingHistory(String employeeId) {
        long count = trainingHistoryService.countEmployeeTrainings(employeeId);
        return count > 0;
    }
}
