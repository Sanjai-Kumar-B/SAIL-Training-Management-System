package com.psu.training.governance.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Program lifecycle state machine and governance metrics.
 * 
 * Tracks:
 * - Current and previous program status
 * - Planned vs actual dates, participants, duration
 * - Derived metrics (nomination, attendance, feedback, effectiveness counts)
 * - Governance flags (on schedule, rescheduled, cancelled)
 * 
 * Design:
 * - Logical reference to program (NO foreign key)
 * - Derived metrics stored for dashboard performance
 * - Updated via domain events from operational modules
 * - Complete audit trail of status changes
 */
@Entity
@Table(name = "program_lifecycle", indexes = {
        @Index(name = "idx_pl_program", columnList = "program_id"),
        @Index(name = "idx_pl_status", columnList = "current_status"),
        @Index(name = "idx_pl_dates", columnList = "actual_start_date, actual_end_date")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramLifecycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Logical reference to training program (NO foreign key)
    @Column(name = "program_id", nullable = false, unique = true)
    private Long programId;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_status", nullable = false, length = 50)
    private ProgramStatus currentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 50)
    private ProgramStatus previousStatus;

    // Planned vs Actual tracking
    @Column(name = "planned_start_date")
    private LocalDate plannedStartDate;

    @Column(name = "planned_end_date")
    private LocalDate plannedEndDate;

    @Column(name = "actual_start_date")
    private LocalDate actualStartDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;

    @Column(name = "planned_participants")
    private Integer plannedParticipants;

    @Column(name = "actual_participants")
    private Integer actualParticipants;

    @Column(name = "planned_duration_hours")
    private Integer plannedDurationHours;

    @Column(name = "actual_duration_hours")
    private Integer actualDurationHours;

    // Governance flags
    @Column(name = "is_on_schedule", nullable = false)
    @Builder.Default
    private Boolean isOnSchedule = true;

    @Column(name = "is_rescheduled", nullable = false)
    @Builder.Default
    private Boolean isRescheduled = false;

    @Column(name = "rescheduled_count")
    @Builder.Default
    private Integer rescheduledCount = 0;

    @Column(name = "is_cancelled", nullable = false)
    @Builder.Default
    private Boolean isCancelled = false;

    @Column(name = "cancellation_reason", length = 2000)
    private String cancellationReason;

    // Derived metrics (updated via domain events)
    @Column(name = "nomination_count")
    @Builder.Default
    private Integer nominationCount = 0;

    @Column(name = "attendance_count")
    @Builder.Default
    private Integer attendanceCount = 0;

    @Column(name = "feedback_count")
    @Builder.Default
    private Integer feedbackCount = 0;

    @Column(name = "effectiveness_count")
    @Builder.Default
    private Integer effectivenessCount = 0;

    @Column(name = "average_feedback_rating", precision = 3, scale = 2)
    private BigDecimal averageFeedbackRating;

    @Column(name = "average_effectiveness_rating", precision = 3, scale = 2)
    private BigDecimal averageEffectivenessRating;

    @Column(name = "attendance_percentage", precision = 5, scale = 2)
    private BigDecimal attendancePercentage;

    @Column(name = "feedback_response_rate", precision = 5, scale = 2)
    private BigDecimal feedbackResponseRate;

    // Audit fields
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    @Column(name = "last_modified_by", length = 100)
    private String lastModifiedBy;

    @Column(name = "status_changed_date")
    private LocalDateTime statusChangedDate;

    @Column(name = "status_changed_by", length = 100)
    private String statusChangedBy;

    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
        if (currentStatus == null) {
            currentStatus = ProgramStatus.DRAFT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        lastModifiedDate = LocalDateTime.now();
    }
}
