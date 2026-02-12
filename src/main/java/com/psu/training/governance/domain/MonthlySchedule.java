package com.psu.training.governance.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Monthly training schedule tracking.
 * 
 * Tracks planned vs actual program execution by month for:
 * - Schedule adherence metrics
 * - Monthly governance reporting
 * - Identifying scheduling patterns
 * 
 * Updated as programs are scheduled, executed, rescheduled, or cancelled.
 */
@Entity
@Table(name = "monthly_schedules", uniqueConstraints = @UniqueConstraint(columnNames = { "schedule_year",
        "schedule_month" }), indexes = {
                @Index(name = "idx_ms_year_month", columnList = "schedule_year, schedule_month")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "schedule_year", nullable = false)
    private Integer scheduleYear;

    @Column(name = "schedule_month", nullable = false)
    private Integer scheduleMonth; // 1-12

    @Column(name = "planned_programs_count", nullable = false)
    private Integer plannedProgramsCount;

    @Column(name = "actual_programs_count")
    @Builder.Default
    private Integer actualProgramsCount = 0;

    @Column(name = "rescheduled_programs_count")
    @Builder.Default
    private Integer rescheduledProgramsCount = 0;

    @Column(name = "cancelled_programs_count")
    @Builder.Default
    private Integer cancelledProgramsCount = 0;

    @Column(name = "schedule_notes", length = 2000)
    private String scheduleNotes;

    // Audit fields
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    @Column(name = "last_modified_by", length = 100)
    private String lastModifiedBy;

    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        lastModifiedDate = LocalDateTime.now();
    }
}
