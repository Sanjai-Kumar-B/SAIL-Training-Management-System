package com.psu.training.employee.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import com.psu.training.common.converter.YearMonthConverter;

/**
 * Employee entity representing monthly snapshot-based HR employee data.
 * 
 * Each record represents an employee's state at a specific month.
 * This allows tracking of employee changes over time without modifying
 * historical data.
 */
@Entity
@Table(name = "employees", indexes = {
        @Index(name = "idx_employee_snapshot", columnList = "employeeId,snapshotMonth"),
        @Index(name = "idx_snapshot_month", columnList = "snapshotMonth"),
        @Index(name = "idx_department", columnList = "department")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique employee identifier (PSU employee ID)
     */
    @NotBlank(message = "Employee ID is required")
    @Column(nullable = false, length = 50)
    private String employeeId;

    /**
     * Employee full name
     */
    @NotBlank(message = "Employee name is required")
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * Employee designation/position
     */
    @NotBlank(message = "Designation is required")
    @Column(nullable = false, length = 100)
    private String designation;

    /**
     * Department name
     */
    @NotBlank(message = "Department is required")
    @Column(nullable = false, length = 100)
    private String department;

    /**
     * The month for which this snapshot is valid (YYYY-MM format)
     */
   @NotNull(message = "Snapshot month is required")
@Convert(converter = YearMonthConverter.class)
@Column(name = "snapshot_month", nullable = false, length = 7)
private YearMonth snapshotMonth;


    /**
     * Employee status (ACTIVE, ON_LEAVE, RETIRED, etc.)
     */
    @NotBlank(message = "Status is required")
    @Column(nullable = false, length = 50)
    private String status;

    /**
     * Email address
     */
    @Column(length = 100)
    private String email;

    /**
     * Phone number
     */
    @Column(length = 20)
    private String phone;

    /**
     * Date of joining
     */
    private LocalDate dateOfJoining;

    /**
     * Grade/level
     */
    @Column(length = 50)
    private String grade;

    /**
     * Employee category (SC/ST/OBC/GEN)
     */
    @Column(length = 50)
    private String category;

    /**
     * Location/plant
     */
    @Column(length = 100)
    private String location;

    /**
     * Reporting manager's employee ID
     */
    @Column(length = 50)
    private String reportingManagerId;

    /**
     * When this snapshot was created
     */
    @Column(nullable = false, updatable = false)
    private LocalDate createdDate;

    /**
     * Who created this snapshot
     */
    @Column(nullable = false, updatable = false, length = 100)
    private String createdBy;

    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDate.now();
        }
    }
}
