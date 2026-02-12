package com.psu.training.governance.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Monthly schedule adherence metrics DTO.
 */
@Data
@Builder
public class MonthlyAdherenceMetrics {

    private Integer year;
    private Integer month;

    // Program counts
    private Integer plannedPrograms;
    private Integer onSchedulePrograms;
    private Integer rescheduledPrograms;
    private Integer cancelledPrograms;
    private Integer actualPrograms;

    // Adherence metrics
    private Double adherencePercentage;
    private Double completionRate;

    // Status
    private String status; // "GOOD", "WARNING", "CRITICAL"
}
