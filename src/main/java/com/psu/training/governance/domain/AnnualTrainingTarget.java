package com.psu.training.governance.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Annual training targets set by MTI (Ministry of Training & Industry).
 * 
 * Stores yearly targets for:
 * - Number of training events to conduct
 * - Number of participants to train
 * - Total training hours (optional)
 * 
 * Business Rules:
 * - One target per year (unique constraint)
 * - Targets can be revised mid-year (tracked via audit fields)
 * - No deletion allowed (soft delete only)
 */
@Entity
@Table(name = "annual_training_targets", uniqueConstraints = @UniqueConstraint(columnNames = "target_year"))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnualTrainingTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "target_year", nullable = false)
    private Integer targetYear;

    @Column(name = "target_events", nullable = false)
    private Integer targetEvents;

    @Column(name = "target_participants", nullable = false)
    private Integer targetParticipants;

    @Column(name = "target_training_hours")
    private Integer targetTrainingHours;

    @Column(name = "set_by", length = 100)
    private String setBy;

    @Column(name = "set_date")
    private LocalDate setDate;

    @Column(length = 1000)
    private String remarks;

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
        if (setDate == null) {
            setDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        lastModifiedDate = LocalDateTime.now();
    }
}
