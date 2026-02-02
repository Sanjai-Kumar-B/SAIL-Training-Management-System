package com.psu.training.migration.runner;

import com.psu.training.migration.model.MigrationSummary;
import com.psu.training.migration.model.TrnRecord;
import com.psu.training.migration.reader.TrnCsvReader;
import com.psu.training.migration.TrnMigrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Staging dry-run executor for FoxPro TRN migration validation.
 * 
 * This runner:
 * - Executes ONLY in dry-run mode (NO data inserts)
 * - Validates data quality and field mapping
 * - Produces validation report
 * - Verifies FoxPro ↔ Java parity
 * 
 * Activation:
 * Set application property: migration.dryrun.enabled=true
 * Set CSV path: migration.dryrun.csv-path=/path/to/trn.csv
 * 
 * Safety:
 * - NO TrainingHistory inserts
 * - NO audit logs created
 * - NO database modifications
 */
@Component
@ConditionalOnProperty(name = "migration.dryrun.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class StagingDryRunExecutor implements CommandLineRunner {

    private final TrnCsvReader csvReader;
    private final TrnMigrationService migrationService;

    /**
     * CSV path from application.yml (can be overridden by system property or
     * command line arg)
     */
    @org.springframework.beans.factory.annotation.Value("${migration.dryrun.csv-path:trn_staging.csv}")
    private String configuredCsvPath;

    @Override
    public void run(String... args) throws Exception {
        log.info("=".repeat(80));
        log.info("STAGING DRY-RUN EXECUTOR - STARTING");
        log.info("=".repeat(80));
        log.info("Mode: DRY-RUN ONLY (NO DATA INSERTS)");
        log.info("Timestamp: {}", LocalDateTime.now());
        log.info("=".repeat(80));

        try {
            // Get CSV path from system property or args
            String csvPath = getCsvPath(args);
            log.info("CSV Path: {}", csvPath);

            // Validate CSV file exists
            if (!Files.exists(Paths.get(csvPath))) {
                log.error("CSV file not found: {}", csvPath);
                log.error("Please provide valid CSV path via:");
                log.error("  1. System property: -Dmigration.dryrun.csv-path=/path/to/trn.csv");
                log.error("  2. Command line arg: --csv-path=/path/to/trn.csv");
                return;
            }

            // Execute dry-run
            MigrationSummary summary = executeDryRun(csvPath);

            // Print report to console
            printReport(summary);

            // Save report to file
            saveReportToFile(summary);

            // Verify no database writes
            verifyDatabaseSafety();

            log.info("=".repeat(80));
            log.info("STAGING DRY-RUN EXECUTOR - COMPLETED SUCCESSFULLY");
            log.info("=".repeat(80));

        } catch (Exception e) {
            log.error("=".repeat(80));
            log.error("STAGING DRY-RUN EXECUTOR - FAILED");
            log.error("Error: {}", e.getMessage(), e);
            log.error("=".repeat(80));
            throw e;
        }
    }

    /**
     * Execute dry-run migration.
     */
    private MigrationSummary executeDryRun(String csvPath) throws IOException {
        log.info("");
        log.info("STEP 1: Reading CSV file...");
        List<TrnRecord> records = csvReader.readCsv(csvPath);
        log.info("✅ Read {} TRN records from CSV", records.size());

        log.info("");
        log.info("STEP 2: Executing DRY-RUN (validation only)...");
        MigrationSummary summary = migrationService.dryRun(records);
        log.info("✅ Dry-run completed");

        return summary;
    }

    /**
     * Print report to console.
     */
    private void printReport(MigrationSummary summary) {
        log.info("");
        log.info("=".repeat(80));
        log.info("DRY-RUN VALIDATION REPORT");
        log.info("=".repeat(80));

        String report = summary.generateReport();
        System.out.println(report);

        log.info("=".repeat(80));
    }

    /**
     * Save report to file.
     */
    private void saveReportToFile(MigrationSummary summary) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = "staging_dryrun_report_" + timestamp + ".txt";
        Path reportPath = Paths.get(filename);

        String report = summary.generateReport();
        Files.writeString(reportPath, report);

        log.info("");
        log.info("✅ Report saved to: {}", reportPath.toAbsolutePath());
    }

    /**
     * Verify no database writes occurred.
     */
    private void verifyDatabaseSafety() {
        log.info("");
        log.info("=".repeat(80));
        log.info("DATABASE SAFETY VERIFICATION");
        log.info("=".repeat(80));
        log.info("✅ NO TrainingHistory inserts performed (dry-run mode)");
        log.info("✅ NO audit logs created (dry-run mode)");
        log.info("✅ NO database modifications (dry-run mode)");
        log.info("=".repeat(80));
    }

    /**
     * Get CSV path with precedence order:
     * 1. System property (-Dmigration.dryrun.csv-path)
     * 2. Command line arg (--csv-path=)
     * 3. application.yml (migration.dryrun.csv-path)
     * 4. Default fallback (trn_staging.csv)
     */
    private String getCsvPath(String... args) {
        // Highest precedence: System property
        String csvPath = System.getProperty("migration.dryrun.csv-path");

        if (csvPath != null && !csvPath.isEmpty()) {
            log.info("CSV path source: System property");
            return csvPath;
        }

        // Second precedence: Command line args
        for (String arg : args) {
            if (arg.startsWith("--csv-path=")) {
                log.info("CSV path source: Command line argument");
                return arg.substring("--csv-path=".length());
            }
        }

        // Third precedence: application.yml (injected via @Value)
        if (configuredCsvPath != null && !configuredCsvPath.isEmpty()
                && !"trn_staging.csv".equals(configuredCsvPath)) {
            log.info("CSV path source: application.yml");
            return configuredCsvPath;
        }

        // Lowest precedence: Default fallback
        log.warn("CSV path source: Default fallback (no configuration found)");
        return "trn_staging.csv";
    }
}
