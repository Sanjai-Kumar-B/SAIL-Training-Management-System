package com.psu.training.attendance.domain;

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
 * Attendance entity linking employees to training programs.
 * 
 * Business rules:
 * - Attendance can only be recorded when program status is CONDUCTED
 * - Each employee can have only one attendance record per program
 */
@Entity
@Table(name = "attendance", uniqueConstraints = {
        @UniqueConstraint(name = "uk_program_employee", columnNames = { "programId", "employeeId" })
}, indexes = {
        @Index(name = "idx_program", columnList = "programId"),
        @Index(name = "idx_employee", columnList = "employeeId"),
        @Index(name = "idx_attendance_date", columnList = "attendanceDate")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Program ID (foreign key reference)
     */
    @NotNull(message = "Program ID is required")
    @Column(nullable = false)
    private Long programId;

    /**
     * Employee ID (from employee snapshot)
     */
    @NotBlank(message = "Employee ID is required")
    @Column(nullable = false, length = 50)
    private String employeeId;

    /**
     * Employee name (denormalized for reporting)
     */
    @Column(length = 200)
    private String employeeName;

    /**
     * Date of attendance
     */
    @NotNull(message = "Attendance date is required")
    @Column(nullable = false)
    private LocalDate attendanceDate;

    /**
     * Attendance status
     */
    @NotNull(message = "Attendance status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttendanceStatus status;

    /**
     * Additional remarks
     */
    @Column(columnDefinition = "TEXT")
    private String remarks;

    /**
     * Who recorded this attendance
     */
    @NotBlank(message = "Recorded by is required")
    @Column(nullable = false, updatable = false, length = 100)
    private String recordedBy;

    /**
     * When this attendance was recorded
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    /**
     * Who last modified this attendance
     */
    @Column(length = 100)
    private String lastModifiedBy;

    /**
     * When this attendance was last modified
     */
    private LocalDateTime lastModifiedAt;

    @PrePersist
    protected void onCreate() {
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        lastModifiedAt = LocalDateTime.now();
    }
}
