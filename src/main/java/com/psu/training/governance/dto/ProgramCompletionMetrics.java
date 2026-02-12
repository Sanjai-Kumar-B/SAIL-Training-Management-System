package com.psu.training.governance.dto;

import com.psu.training.governance.domain.ProgramStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Program completion metrics DTO.
 */
@Data
@Builder
public class ProgramCompletionMetrics {

    private Long programId;
    private ProgramStatus currentStatus;

    // Participant metrics
    private Integer plannedParticipants;
    private Integer actualParticipants;
    private Integer nominationCount;
    private Integer attendanceCount;
    private BigDecimal attendancePercentage;

    // Feedback metrics
    private Integer feedbackCount;
    private BigDecimal feedbackResponseRate;
    private BigDecimal averageFeedbackRating;

    // Effectiveness metrics
    private Integer effectivenessCount;

    // Schedule metrics
    private Boolean isOnSchedule;
    private Boolean isRescheduled;
    private Integer rescheduledCount;

    // Completion percentage (0-100)
    private Double completionPercentage;
}
