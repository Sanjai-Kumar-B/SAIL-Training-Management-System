package com.psu.training.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Employee data transfer.
 * Used for API responses to avoid exposing internal entity structure.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDTO {

    private Long id;
    private String employeeNumber;
    private String employeeName;
    private String designation;
    private String grade;
    private String department;
    private String category;
    private String status;
    private LocalDate dateOfJoining;
    private LocalDate dateOfLeaving;
    private String email;
    private String phone;
    private String location;
    private String dataSource;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
