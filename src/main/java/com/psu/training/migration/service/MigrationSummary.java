package com.psu.training.migration.service;

import lombok.Data;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Summary of migration execution.
 */
@Data
public class MigrationSummary {

    private int totalRecords;
    private int migratedCount = 0;
    private int failedCount = 0;

    private String migrationMode;
    private String sourceFile;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long durationSeconds;

    private List<FailedRecord> failedRecords = new ArrayList<>();

    public void incrementMigratedCount() {
        migratedCount++;
    }

    public void addFailedRecord(int rowNumber, String employeeId, String error) {
        failedRecords.add(new FailedRecord(rowNumber, employeeId, error));
        failedCount++;
    }

    public void calculateStatistics() {
        if (startTime != null && endTime != null) {
            durationSeconds = Duration.between(startTime, endTime).getSeconds();
        }
    }

    public double getSuccessRate() {
        if (totalRecords == 0)
            return 0.0;
        return (migratedCount * 100.0) / totalRecords;
    }

    @Data
    public static class FailedRecord {
        private final int rowNumber;
        private final String employeeId;
        private final String error;
    }

    /**
     * Generate detailed migration report.
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n");
        report.append("=".repeat(80)).append("\n");
        report.append("                    LEGACY MIGRATION SUMMARY\n");
        report.append("=".repeat(80)).append("\n\n");

        report.append("Migration Mode: ").append(migrationMode).append("\n");
        report.append("Source File: ").append(sourceFile).append("\n");
        report.append("Start Time: ").append(startTime).append("\n");
        report.append("End Time: ").append(endTime).append("\n");
        report.append("Duration: ").append(durationSeconds).append(" seconds\n\n");

        report.append("-".repeat(80)).append("\n");
        report.append("STATISTICS\n");
        report.append("-".repeat(80)).append("\n");
        report.append("Total Records: ").append(totalRecords).append("\n");
        report.append("Migrated Successfully: ").append(migratedCount).append(" (")
                .append(String.format("%.2f%%", getSuccessRate())).append(")\n");
        report.append("Failed: ").append(failedCount).append("\n\n");

        if (failedCount == 0) {
            report.append("✅ ALL RECORDS MIGRATED SUCCESSFULLY!\n\n");
        } else {
            report.append("⚠️  SOME RECORDS FAILED TO MIGRATE\n\n");

            report.append("-".repeat(80)).append("\n");
            report.append("FAILED RECORDS\n");
            report.append("-".repeat(80)).append("\n");
            for (FailedRecord record : failedRecords) {
                report.append("Row ").append(record.getRowNumber())
                        .append(" (Employee: ").append(record.getEmployeeId() != null ? record.getEmployeeId() : "NULL")
                        .append("): ").append(record.getError()).append("\n");
            }
            report.append("\n");
        }

        report.append("=".repeat(80)).append("\n");

        return report.toString();
    }
}
