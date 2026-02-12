package com.psu.training.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for Employee Import Summary.
 * Contains results of Excel import operation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeImportSummary {

    private int totalRows;
    private int successCount;
    private int failureCount;
    private int duplicateCount;
    private int skippedRows;

    @Builder.Default
    private List<String> errors = new ArrayList<>();

    @Builder.Default
    private List<String> importedEmployeeNumbers = new ArrayList<>();

    @Builder.Default
    private List<String> duplicateEmployeeNumbers = new ArrayList<>();

    /**
     * Add an error message.
     */
    public void addError(int rowNumber, String message) {
        errors.add(String.format("Row %d: %s", rowNumber, message));
    }

    /**
     * Add a successfully imported employee number.
     */
    public void addImportedEmployee(String employeeNumber) {
        importedEmployeeNumbers.add(employeeNumber);
        successCount++;
    }

    /**
     * Add a duplicate employee number.
     */
    public void addDuplicate(String employeeNumber) {
        duplicateEmployeeNumbers.add(employeeNumber);
        duplicateCount++;
    }

    /**
     * Increment failure count.
     */
    public void incrementFailure() {
        failureCount++;
    }

    /**
     * Check if import was successful.
     */
    public boolean isSuccess() {
        return failureCount == 0 && duplicateCount == 0;
    }
}
