package com.psu.training.nomination.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Department Nomination Request entity.
 * 
 * Represents a request sent to a specific department to nominate employees.
 */
@Entity
@Table(name = "department_nomination_requests", indexes = {
        @Index(name = "idx_request_campaign", columnList = "campaignId"),
        @Index(name = "idx_request_department", columnList = "department"),
        @Index(name = "idx_request_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentNominationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Campaign ID (logical reference)
     */
    @Column(name = "campaignId", nullable = false)
    private Long campaignId;

    /**
     * Target Department
     */
    @Column(nullable = false, length = 100)
    private String department;

    /**
     * Request status
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status;

    /**
     * Admin comments (e.g., rejection reason)
     */
    @Column(columnDefinition = "TEXT")
    private String adminComments;

    // ========== Audit Fields ==========

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "submitted_by", length = 100)
    private String submittedBy;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "responded_by", length = 100)
    private String respondedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = RequestStatus.PENDING;
        }
    }
}
