package com.psu.training.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Employee Profile with Training History.
 * Combines employee master data with their training records.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeProfileDTO {

    // Employee Master Data
    private String employeeId;
    private String name;
    private String designation;
    private String grade;
    private String department;
    private String category;
    private String status;
    private LocalDate dateOfJoining;
    private String email;
    private String phone;
    private String location;

    // Training History Summary
    private int totalTrainings;
    private int trainingsThisYear;
    private double totalTrainingHours;

    // Training History Records
    private List<TrainingRecordDTO> trainingHistory;

    /**
     * DTO for individual training records.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TrainingRecordDTO {
        private Long id;
        private String programCode;
        private String programTitle;
        private String programCategory;
        private LocalDate completionDate;
        private Double durationHours;
        private String attendanceStatus;
        private String trainer;
        private String venue;
        private String remarks;
        private Boolean isLegacyRecord; // Mark legacy vs live records
    }
}
