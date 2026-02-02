package com.psu.training.migration.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Summary report for migration execution.
 * 
 * Tracks:
 * - Total rows processed
 * - Successful inserts
 * - Skipped rows with reasons
 * - Validation errors
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MigrationSummary {

    private int totalRowsRead;
    private int rowsInserted;
    private int rowsSkipped;

    // Missing employee name tracking (dry-run mode)
    private int rowsWithMissingEmployeeName;

    @Builder.Default
    private List<Integer> missingEmployeeNameRows = new ArrayList<>(); // First 10 only

    // Missing SPNO tracking (hard ERROR)
    private int rowsWithMissingSpno;

    @Builder.Default
    private List<Integer> missingSpnoRows = new ArrayList<>(); // First 10 only

    // Missing TODT tracking (soft ERROR/WARNING)
    private int rowsWithMissingTodt;

    @Builder.Default
    private List<Integer> missingTodtRows = new ArrayList<>(); // First 10 only

    @Builder.Default
    private List<SkippedRecord> skippedRecords = new ArrayList<>();

    @Builder.Default
    private List<String> validationErrors = new ArrayList<>();

    /**
     * Add a skipped record with reason.
     */
    public void addSkippedRecord(int rowNumber, String employeeId, String programCode, String reason) {
        skippedRecords.add(new SkippedRecord(rowNumber, employeeId, programCode, reason));
        rowsSkipped++;
    }

    /**
     * Add missing employee name row (dry-run tracking).
     * Stores first 10 row numbers only to avoid memory issues.
     */
    public void addMissingEmployeeName(int rowNumber) {
        rowsWithMissingEmployeeName++;
        if (missingEmployeeNameRows.size() < 10) {
            missingEmployeeNameRows.add(rowNumber);
        }
    }

    /**
     * Add missing SPNO row (hard ERROR tracking).
     * Stores first 10 row numbers only to avoid memory issues.
     */
    public void addMissingSpno(int rowNumber) {
        rowsWithMissingSpno++;
        if (missingSpnoRows.size() < 10) {
            missingSpnoRows.add(rowNumber);
        }
    }

    /**
     * Add missing TODT row (soft ERROR/WARNING tracking).
     * Stores first 10 row numbers only to avoid memory issues.
     */
    public void addMissingTodt(int rowNumber) {
        rowsWithMissingTodt++;
        if (missingTodtRows.size() < 10) {
            missingTodtRows.add(rowNumber);
        }
    }

    /**
     * Add validation error.
     */
    public void addValidationError(int rowNumber, String error) {
        validationErrors.add(String.format("Row %d: %s", rowNumber, error));
    }

    /**
     * Get success rate percentage.
     */
    public double getSuccessRate() {
        if (totalRowsRead == 0) {
            return 0.0;
        }
        return (double) rowsInserted / totalRowsRead * 100.0;
    }

    /**
     * Generate summary report text.
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== FoxPro TRN Migration Summary ===\n\n");
        report.append(String.format("Total Rows Read:    %d\n", totalRowsRead));
        report.append(String.format("Rows Inserted:      %d\n", rowsInserted));
        report.append(String.format("Rows Skipped:       %d\n", rowsSkipped));
        report.append(String.format("Success Rate:       %.2f%%\n\n", getSuccessRate()));

        // HARD ERROR: Missing SPNO (cannot migrate)
        if (rowsWithMissingSpno > 0) {
            report.append("=== HARD ERROR: Missing Employee Number (SPNO) ===\n");
            report.append(String.format("Total rows with missing SPNO: %d (%.2f%%)\n",
                    rowsWithMissingSpno,
                    (double) rowsWithMissingSpno / totalRowsRead * 100.0));

            if (!missingSpnoRows.isEmpty()) {
                report.append("Sample row numbers (first 10): ");
                report.append(missingSpnoRows.stream()
                        .map(String::valueOf)
                        .collect(java.util.stream.Collectors.joining(", ")));
                report.append("\n");
            }

            report.append("⚠️  CRITICAL: These records CANNOT be migrated (no employee ID).\n");
            report.append("Action Required: Obtain employee numbers from HR before migration.\n\n");
        }

        // SOFT ERROR/WARNING: Missing TODT (configurable)
        if (rowsWithMissingTodt > 0) {
            report.append("=== WARNING: Missing Completion Date (TODT) ===\n");
            report.append(String.format("Total rows with missing TODT: %d (%.2f%%)\n",
                    rowsWithMissingTodt,
                    (double) rowsWithMissingTodt / totalRowsRead * 100.0));

            if (!missingTodtRows.isEmpty()) {
                report.append("Sample row numbers (first 10): ");
                report.append(missingTodtRows.stream()
                        .map(String::valueOf)
                        .collect(java.util.stream.Collectors.joining(", ")));
                report.append("\n");
            }

            report.append("Note: These rows can be processed with null completion date.\n");
            report.append("Recommendation: Review with training department for data quality.\n\n");
        }

        // Missing employee name statistics (dry-run mode)
        if (rowsWithMissingEmployeeName > 0) {
            report.append("=== Missing Employee Name (NAM) Statistics ===\n");
            report.append(String.format("Total rows with missing NAM: %d (%.2f%%)\n",
                    rowsWithMissingEmployeeName,
                    (double) rowsWithMissingEmployeeName / totalRowsRead * 100.0));

            if (!missingEmployeeNameRows.isEmpty()) {
                report.append("Sample row numbers (first 10): ");
                report.append(missingEmployeeNameRows.stream()
                        .map(String::valueOf)
                        .collect(java.util.stream.Collectors.joining(", ")));
                report.append("\n");
            }

            report.append("Note: These rows were processed with fallback employee name.\n\n");
        }

        // Migration readiness assessment
        report.append("=== Migration Readiness Assessment ===\n");
        if (rowsWithMissingSpno > 0) {
            report.append("❌ NOT READY: Missing employee numbers must be resolved.\n");
        } else if (rowsSkipped > totalRowsRead * 0.1) { // More than 10% skipped
            report.append("⚠️  REVIEW REQUIRED: High skip rate detected.\n");
        } else {
            report.append("✅ READY: Data quality acceptable for migration.\n");
        }
        report.append("\n");

        if (!skippedRecords.isEmpty()) {
            report.append("=== Skipped Records ===\n");
            for (SkippedRecord skipped : skippedRecords) {
                report.append(String.format("Row %d: Employee=%s, Program=%s, Reason=%s\n",
                        skipped.rowNumber, skipped.employeeId, skipped.programCode, skipped.reason));
            }
            report.append("\n");
        }

        if (!validationErrors.isEmpty()) {
            report.append("=== Validation Errors ===\n");
            for (String error : validationErrors) {
                report.append(error).append("\n");
            }
        }

        return report.toString();
    }

    /**
     * Skipped record details.
     */
    @Data
    @AllArgsConstructor
    public static class SkippedRecord {
        private int rowNumber;
        private String employeeId;
        private String programCode;
        private String reason;
    }
}
