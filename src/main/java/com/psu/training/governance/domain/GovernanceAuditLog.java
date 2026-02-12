package com.psu.training.governance.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Enterprise-grade audit log for governance transitions.
 * Includes integrity hashes to detect tampering.
 */
@Entity
@Table(name = "governance_audit_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GovernanceAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long auditId;

    @Column(nullable = false)
    private Long programId;

    @Enumerated(EnumType.STRING)
    private ProgramStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgramStatus toStatus;

    @Column(nullable = false)
    private String actorId;

    @Column(nullable = false)
    private LocalDateTime actionTimestamp;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(columnDefinition = "TEXT")
    private String payloadSnapshot; // JSON snapshot of program state

    @Column(length = 64)
    private String integrityHash; // HMAC for non-repudiation

    @Column(length = 45)
    private String ipAddress;
}
