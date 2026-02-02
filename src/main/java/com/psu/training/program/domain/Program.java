package com.psu.training.program.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Training Program entity.
 * 
 * Represents a training program with strict lifecycle management.
 * Programs follow the state machine: CREATED → SCHEDULED → CONDUCTED → CLOSED
 */
@Entity
@Table(name = "programs", indexes = {
        @Index(name = "idx_program_status", columnList = "status"),
        @Index(name = "idx_scheduled_date", columnList = "scheduledDate"),
        @Index(name = "idx_conducted_date", columnList = "conductedDate")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique program code/identifier
     */
    @NotBlank(message = "Program code is required")
    @Column(nullable = false, unique = true, length = 50)
    private String programCode;

    /**
     * Program title
     */
    @NotBlank(message = "Program title is required")
    @Column(nullable = false, length = 200)
    private String title;

    /**
     * Detailed description
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Current program status
     */
    @NotNull(message = "Program status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProgramStatus status;

    /**
     * Program category/type (e.g., Technical, Soft Skills, Safety)
     */
    @Column(length = 100)
    private String category;

    /**
     * Duration in hours
     */
    private Integer durationHours;

    /**
     * Venue/location
     */
    @Column(length = 200)
    private String venue;

    /**
     * Trainer/instructor name
     */
    @Column(length = 200)
    private String trainer;

    /**
     * Maximum number of participants
     */
    private Integer maxParticipants;

    /**
     * When the program was scheduled (set when status → SCHEDULED)
     */
    private LocalDateTime scheduledDate;

    /**
     * When the program was conducted (set when status → CONDUCTED)
     */
    private LocalDateTime conductedDate;

    /**
     * When the program was closed (set when status → CLOSED)
     */
    private LocalDateTime closedDate;

    /**
     * Who created this program
     */
    @NotBlank(message = "Creator is required")
    @Column(nullable = false, updatable = false, length = 100)
    private String createdBy;

    /**
     * When this program was created
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Who last modified this program
     */
    @Column(length = 100)
    private String lastModifiedBy;

    /**
     * When this program was last modified
     */
    private LocalDateTime lastModifiedAt;

    /**
     * Mode of training (OFFLINE / ONLINE)
     * Maps to FoxPro MODEOFTRG field
     */
    @Column(length = 50)
    private String mode;

    /**
     * Training institute code
     * Maps to FoxPro MTICODE field
     */
    @Column(length = 50)
    private String instituteCode;

    /**
     * Remarks/notes
     */
    @Column(columnDefinition = "TEXT")
    private String remarks;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = ProgramStatus.CREATED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        lastModifiedAt = LocalDateTime.now();
    }
}
