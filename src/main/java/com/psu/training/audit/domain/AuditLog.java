package com.psu.training.audit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Audit Log entity for tracking all system operations.
 * 
 * Records who did what, when, and what changed.
 * This provides complete audit trail for compliance and debugging.
 */
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_entity_type_id", columnList = "entityType,entityId"),
        @Index(name = "idx_performed_by", columnList = "performedBy"),
        @Index(name = "idx_performed_at", columnList = "performedAt"),
        @Index(name = "idx_action", columnList = "action")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Type of entity being audited (e.g., Program, Employee, Attendance)
     */
    @NotBlank(message = "Entity type is required")
    @Column(nullable = false, length = 100)
    private String entityType;

    /**
     * ID of the entity being audited
     */
    @NotBlank(message = "Entity ID is required")
    @Column(nullable = false, length = 100)
    private String entityId;

    /**
     * Action performed
     */
    @NotNull(message = "Action is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AuditAction action;

    /**
     * Who performed the action
     */
    @NotBlank(message = "Performed by is required")
    @Column(nullable = false, length = 100)
    private String performedBy;

    /**
     * When the action was performed
     */
    @NotNull(message = "Performed at is required")
    @Column(nullable = false)
    private LocalDateTime performedAt;

    /**
     * Old value (JSON or text representation)
     */
    @Column(columnDefinition = "TEXT")
    private String oldValue;

    /**
     * New value (JSON or text representation)
     */
    @Column(columnDefinition = "TEXT")
    private String newValue;

    /**
     * Additional remarks or context
     */
    @Column(columnDefinition = "TEXT")
    private String remarks;

    /**
     * IP address or source of the action (optional)
     */
    @Column(length = 100)
    private String source;

    @PrePersist
    protected void onCreate() {
        if (performedAt == null) {
            performedAt = LocalDateTime.now();
        }
    }
}
