package com.psu.training.governance.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Annual target achievement metrics DTO.
 */
@Data
@Builder
public class AnnualTargetMetrics {

    private Integer year;

    // Event metrics
    private Integer targetEvents;
    private Integer actualEvents;
    private Double eventAchievementPercentage;

    // Participant metrics
    private Integer targetParticipants;
    private Integer actualParticipants;
    private Double participantAchievementPercentage;

    // Training hours metrics (optional)
    private Integer targetTrainingHours;
    private Integer actualTrainingHours;
    private Double hoursAchievementPercentage;

    // Status
    private String status; // "ON_TRACK", "AT_RISK", "EXCEEDED"
}
