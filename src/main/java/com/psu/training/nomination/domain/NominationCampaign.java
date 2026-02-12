package com.psu.training.nomination.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Nomination Campaign entity.
 * 
 * Represents a campaign to solicit nominations from departments for a specific
 * program.
 */
@Entity
@Table(name = "nomination_campaigns", indexes = {
        @Index(name = "idx_campaign_program", columnList = "programId"),
        @Index(name = "idx_campaign_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NominationCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Program ID (logical reference)
     */
    @Column(nullable = false)
    private Long programId;

    /**
     * Campaign status
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignStatus status;

    /**
     * Deadline for submitting nominations
     */
    @Column(nullable = false)
    private LocalDateTime deadline;

    // ========== Audit Fields ==========

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, length = 100)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = CampaignStatus.DRAFT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
