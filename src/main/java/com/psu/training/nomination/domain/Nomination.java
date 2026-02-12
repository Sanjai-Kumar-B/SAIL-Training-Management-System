package com.psu.training.nomination.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Nomination entity for training programs.
 * 
 * Business rules:
 * - One nomination per employee per schedule (unique constraint)
 * - Nomination must exist before attendance can be recorded
 * - No foreign keys - logical references only
 */
@Entity
@Table(name = "nominations", uniqueConstraints = {
        @UniqueConstraint(name = "uk_schedule_employee", columnNames = { "scheduleid", "employeeid" })
}, indexes = {
        @Index(name = "idx_schedule", columnList = "scheduleid"),
        @Index(name = "idx_program", columnList = "programid"),
        @Index(name = "idx_employee", columnList = "employeeid"),
        @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Nomination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========== Program/Schedule Information ==========

    /**
     * Program ID (logical reference, NO FK)
     */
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

    /**
     * Schedule ID (logical reference, NO FK)
     */
    @Column(name = "scheduleid")
    private Long scheduleId;

    // ========== Employee Information ==========

    /**
     * Employee ID (logical reference, NO FK)
     */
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

    /**
     * Designation (denormalized snapshot)
     */
    @Column(name = "designation", length = 100)
    private String designation;

    // ========== Nomination Details ==========

    /**
     * Nomination status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NominationStatus status;

    /**
     * Nomination date
     */
    @Column(name = "nomination_date", nullable = false)
    private LocalDate nominationDate;

    /**
     * Nominated by (supervisor/admin)
     */
    @Column(name = "nominated_by", nullable = false, length = 100)
    private String nominatedBy;

    /**
     * Remarks/justification
     */
    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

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
