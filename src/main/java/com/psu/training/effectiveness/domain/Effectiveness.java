package com.psu.training.effectiveness.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Effectiveness Evaluation Entity
 * 
 * Measures post-training impact on employee performance.
 * Strictly gated by feedback submission.
 * 
 * Design Principles:
 * - No foreign keys (logical references only)
 * - Denormalized snapshots for data integrity
 * - One effectiveness per employee per program
 * - Maps to legacy EFF_SEND and EFF_RCVD
 * 
 * Training Lifecycle: Nomination → Attendance → Feedback → Effectiveness
 */
@Entity
@Table(name = "effectiveness", uniqueConstraints = @UniqueConstraint(name = "uk_effectiveness_program_employee", columnNames = {
        "program_id", "employee_id" }), indexes = {
                @Index(name = "idx_eff_program", columnList = "program_id"),
                @Index(name = "idx_eff_employee", columnList = "employee_id"),
                @Index(name = "idx_eff_status", columnList = "status"),
                @Index(name = "idx_eff_sent_date", columnList = "sent_date"),
                @Index(name = "idx_eff_received_date", columnList = "received_date")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Effectiveness {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========== Logical References (No Foreign Keys) ==========

    @Column(name = "program_id", nullable = false)
    private Long programId;

    @Column(name = "employee_id", nullable = false, length = 50)
    private String employeeId;

    // ========== Denormalized Program Snapshot ==========

    @Column(name = "program_code", nullable = false, length = 50)
    private String programCode;

    @Column(name = "program_title", nullable = false, length = 500)
    private String programTitle;

    // ========== Denormalized Employee Snapshot ==========

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String department;

    @Column(length = 100)
    private String designation;

    // ========== Status & Lifecycle ==========

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EffectivenessStatus status;

    /**
     * Date when effectiveness form was sent
     * Maps to legacy EFF_SEND
     */
    @Column(name = "sent_date")
    private LocalDate sentDate;

    /**
     * Date when effectiveness response was received
     * Maps to legacy EFF_RCVD
     */
    @Column(name = "received_date")
    private LocalDate receivedDate;

    // ========== Evaluation Metrics (1-5 scale) ==========

    /**
     * On-the-job application of training (1-5)
     */
    @Column(name = "application_rating")
    private Integer applicationRating;

    /**
     * Knowledge retention (1-5)
     */
    @Column(name = "retention_rating")
    private Integer retentionRating;

    /**
     * Performance improvement (1-5)
     */
    @Column(name = "performance_rating")
    private Integer performanceRating;

    /**
     * Behavioral change (1-5)
     */
    @Column(name = "behavioral_rating")
    private Integer behavioralRating;

    /**
     * Overall effectiveness (1-5)
     * Required when status = RECEIVED
     */
    @Column(name = "overall_rating")
    private Integer overallRating;

    // ========== Qualitative Feedback ==========

    /**
     * Skills applied on the job
     */
    @Column(name = "skills_applied", columnDefinition = "TEXT")
    private String skillsApplied;

    /**
     * Impact on performance
     */
    @Column(name = "performance_impact", columnDefinition = "TEXT")
    private String performanceImpact;

    /**
     * Challenges faced in applying training
     */
    @Column(columnDefinition = "TEXT")
    private String challenges;

    /**
     * Recommendations for improvement
     */
    @Column(columnDefinition = "TEXT")
    private String recommendations;

    /**
     * Supervisor's comments (if applicable)
     */
    @Column(name = "supervisor_comments", columnDefinition = "TEXT")
    private String supervisorComments;

    // ========== Evaluator Information ==========

    /**
     * Employee number of evaluator
     */
    @Column(name = "evaluator_number", length = 50)
    private String evaluatorNumber;

    /**
     * Name of evaluator
     */
    @Column(name = "evaluator_name", length = 200)
    private String evaluatorName;

    /**
     * Type of evaluator: SELF, SUPERVISOR, PEER
     */
    @Column(name = "evaluator_type", length = 20)
    private String evaluatorType;

    // ========== Audit Fields ==========

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, length = 50)
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false, length = 50)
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
