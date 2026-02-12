package com.psu.training.nomination.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Department Nominee entity.
 * 
 * Represents a temporary staging record for a nominee within a department
 * request.
 */
@Entity
@Table(name = "department_nominees", indexes = {
        @Index(name = "idx_nominee_request", columnList = "requestId"),
        @Index(name = "idx_nominee_employee", columnList = "employeeId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentNominee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Request ID (logical reference)
     */
    @Column(name = "requestId", nullable = false)
    private Long requestId;

    /**
     * Employee ID being nominated
     */
    @Column(nullable = false, length = 50)
    private String employeeId;

    /**
     * Nominee status
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NomineeStatus status;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = NomineeStatus.DRAFT;
        }
    }
}
