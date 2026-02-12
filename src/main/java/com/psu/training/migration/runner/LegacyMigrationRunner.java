package com.psu.training.migration.runner;

import com.psu.training.migration.config.MigrationProperties;
import com.psu.training.migration.dto.LegacyTrainingRecordDTO;
import com.psu.training.migration.reader.ExcelTrainingDataReader;
import com.psu.training.migration.service.LegacyMigrationService;
import com.psu.training.migration.service.MigrationSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * Migration runner - executes on application startup if enabled.
 * Reads Excel files and migrates legacy training data.
 */
@Component
@ConditionalOnProperty(name = "migration.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class LegacyMigrationRunner implements CommandLineRunner {

    private final ExcelTrainingDataReader excelReader;
    private final LegacyMigrationService migrationService;
    private final MigrationProperties migrationProperties;

    @Override
    public void run(String... args) throws Exception {
        log.info("\n");
        log.info("=".repeat(80));
        log.info("                    LEGACY MIGRATION STARTED");
        log.info("=".repeat(80));
        log.info("\n");

        // Validate configuration
        if (migrationProperties.getExcelFilePath() == null || migrationProperties.getExcelFilePath().isEmpty()) {
            log.error("ERROR: migration.excelFilePath is not configured in application.yml");
            log.error("Please set migration.excelFilePath to the path of your Excel file");
            return;
        }

        String excelFilePath = migrationProperties.getExcelFilePath();

        // Check if file exists
        File excelFile = new File(excelFilePath);
        if (!excelFile.exists()) {
            log.error("ERROR: Excel file not found: {}", excelFilePath);
            log.error("Please ensure the file exists at the specified path");
            return;
        }

        log.info("Excel file found: {}", excelFilePath);
        log.info("File size: {} bytes", excelFile.length());

        try {
            // Read Excel file
            log.info("Reading Excel file...");
            List<LegacyTrainingRecordDTO> records = excelReader.readExcelFile(excelFilePath);
            log.info("Successfully read {} records from Excel", records.size());

            // Migrate records
            log.info("Starting migration...");
            MigrationSummary summary = migrationService.migrate(records, excelFilePath);

            // Print summary
            log.info(summary.generateReport());

            // Check if migration was successful
            if (summary.getFailedCount() == 0) {
                log.info("✅ MIGRATION COMPLETED SUCCESSFULLY!");
                log.info("All {} records have been migrated to the database", summary.getMigratedCount());
            } else {
                log.warn("⚠️  MIGRATION COMPLETED WITH ERRORS");
                log.warn("Migrated: {}, Failed: {}", summary.getMigratedCount(), summary.getFailedCount());
            }

        } catch (Exception e) {
            log.error("FATAL ERROR during migration: {}", e.getMessage(), e);
            throw e;
        }

        log.info("\n");
        log.info("=".repeat(80));
        log.info("                    LEGACY MIGRATION FINISHED");
        log.info("=".repeat(80));
        log.info("\n");
    }
}
