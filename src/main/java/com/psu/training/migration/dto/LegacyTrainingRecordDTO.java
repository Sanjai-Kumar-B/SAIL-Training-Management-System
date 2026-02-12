package com.psu.training.migration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Unified DTO for legacy training records from Excel files.
 * ALL fields are nullable to support legacy data AS-IS.
 * NO validation, NO transformation, NO normalization.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LegacyTrainingRecordDTO {

    // Employee Information (ALL NULLABLE)
    private String emp;
    private String spno;
    private String name;
    private String designation;
    private String grade;
    private String department;

    // Program Information (ALL NULLABLE)
    private String programCode;
    private String programName;
    private String modeOfTraining; // Store AS-IS (I/E/O)
    private String place;

    // Training Dates (ALL NULLABLE)
    private LocalDate fromDate;
    private LocalDate toDate;
    private String duration;

    // Feedback & Effectiveness (ALL NULLABLE)
    private String mtiCode;
    private String feedbackReceived; // Store AS-IS (Y/N)
    private String effectivenessSent;
    private String effectivenessReceived;

    // Category Flags (ALL NULLABLE)
    private String sct;
    private String obc;
    private String status;

    // Program Type Flags (ALL NULLABLE)
    private String refresherTraining;
    private String ems;
    private String qms;
    private String sas;
    private String osa;

    // Additional Fields (ALL NULLABLE)
    private String month;
    private String notes;

    // Source Tracking
    private String sourceFile;
    private Integer sourceRowNumber;
}
