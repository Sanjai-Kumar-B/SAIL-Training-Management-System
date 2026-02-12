package com.psu.training.feedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Feedback entity for training program feedback.
 * 
 * Business rules:
 * - Feedback can only be submitted if attendance exists
 * - One feedback per employee per program
 * - LIVE data only (no legacy feedback)
 */
@Entity
@Table(name = "feedback", uniqueConstraints = {
        @UniqueConstraint(name = "uk_program_employee_feedback", columnNames = { "programid", "employeeid" })
}, indexes = {
        @Index(name = "idx_feedback_program", columnList = "programid"),
        @Index(name = "idx_feedback_employee", columnList = "employeeid"),
        @Index(name = "idx_feedback_status", columnList = "status"),
        @Index(name = "idx_feedback_rating", columnList = "overall_rating")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========== Program Information (NO FK, denormalized) ==========

    /**
     * Program ID (logical reference, NO FK)
     */
    @NotNull(message = "Program ID is required")
    @Column(name = "programid", nullable = false)
    private Long programId;

    /**
     * Program code (denormalized)
     */
    @Column(name = "programCode", length = 50)
    private String programCode;

    /**
     * Program title (denormalized)
     */
    @Column(name = "programTitle", length = 200)
    private String programTitle;

    // ========== Employee Information (NO FK, denormalized) ==========

    /**
     * Employee ID (logical reference, NO FK)
     */
    @NotBlank(message = "Employee ID is required")
    @Column(name = "employeeid", nullable = false, length = 50)
    private String employeeId;

    /**
     * Employee name (denormalized snapshot)
     */
    @Column(name = "name", length = 200)
    private String name;

    /**
     * Department (denormalized snapshot)
     */
    @Column(name = "department", length = 100)
    private String department;

    // ========== Feedback Ratings (1-5 scale) ==========

    /**
     * Overall rating (1-5 scale, REQUIRED)
     */
    @NotNull(message = "Overall rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(name = "overall_rating", nullable = false)
    private Integer overallRating;

    /**
     * Content quality rating (1-5, optional)
     */
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(name = "contentRating")
    private Integer contentRating;

    /**
     * Trainer effectiveness rating (1-5, optional)
     */
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(name = "trainerRating")
    private Integer trainerRating;

    /**
     * Facilities rating (1-5, optional)
     */
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(name = "facilitiesRating")
    private Integer facilitiesRating;

    /**
     * Relevance to job rating (1-5, optional)
     */
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(name = "relevanceRating")
    private Integer relevanceRating;

    // ========== Feedback Comments ==========

    /**
     * General comments/suggestions
     */
    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    /**
     * What was most useful
     */
    @Column(name = "mostUseful", columnDefinition = "TEXT")
    private String mostUseful;

    /**
     * Suggestions for improvement
     */
    @Column(name = "suggestions", columnDefinition = "TEXT")
    private String suggestions;

    // ========== Status & Submission ==========

    /**
     * Feedback status
     */
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FeedbackStatus status;

    /**
     * Submission timestamp
     */
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
