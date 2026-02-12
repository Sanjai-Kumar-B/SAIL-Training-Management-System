package com.psu.training.governance.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Audit log of all program state transitions.
 * 
 * Records every status change for:
 * - Compliance and governance reporting
 * - Debugging state machine issues
 * - Analytics on program lifecycle patterns
 * 
 * Immutable - no updates or deletes allowed.
 */
@Entity
@Table(name = "program_state_transitions", indexes = {
        @Index(name = "idx_pst_program", columnList = "program_id"),
        @Index(name = "idx_pst_date", columnList = "transition_date")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramStateTransition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "program_id", nullable = false)
    private Long programId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", nullable = false, length = 50)
    private ProgramStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 50)
    private ProgramStatus toStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "transition_type", length = 50)
    @Builder.Default
    private TransitionType transitionType = TransitionType.NORMAL;

    @Column(name = "transition_date", nullable = false)
    private LocalDateTime transitionDate;

    @Column(name = "transition_by", nullable = false, length = 100)
    private String transitionBy;

    @Column(name = "transition_reason", length = 2000)
    private String transitionReason;

    @Column(name = "is_valid_transition", nullable = false)
    @Builder.Default
    private Boolean isValidTransition = true;

    @Column(name = "validation_errors", length = 500)
    private String validationErrors;

    @PrePersist
    protected void onCreate() {
        if (transitionDate == null) {
            transitionDate = LocalDateTime.now();
        }
    }
}
