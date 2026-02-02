package com.psu.training.migration;

import com.psu.training.history.domain.TrainingHistory;
import com.psu.training.history.TrainingHistoryService;
import com.psu.training.migration.converter.TrnRecordConverter;
import com.psu.training.migration.model.MigrationSummary;
import com.psu.training.migration.model.TrnRecord;
import com.psu.training.migration.validator.TrnRecordValidator;
import com.psu.training.program.domain.Program;
import com.psu.training.program.ProgramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for migrating FoxPro TRN records to TrainingHistory.
 * 
 * This is a READ-ONLY migration utility:
 * - INSERT ONLY via TrainingHistoryService (service-layer enforcement)
 * - No direct repository access
 * - No updates, no deletes
 * - No writes to Program or Employee tables
 * - Preserves append-only behavior
 * - Audit logging via service layer
 * 
 * Migration flow:
 * 1. Build PROGCODE → Program ID mapping
 * 2. Read TRN records from source (CSV/Excel)
 * 3. Validate each record
 * 4. Convert to TrainingHistory (with programId resolution)
 * 5. Insert via TrainingHistoryService.createFromMigration()
 * 6. Generate summary report
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TrnMigrationService {

    private final TrainingHistoryService trainingHistoryService;
    private final ProgramService programService;
    private final TrnRecordValidator validator;
    private final TrnRecordConverter converter;

    /**
     * Migrate TRN records to TrainingHistory.
     * 
     * @param trnRecords  List of TRN records to migrate
     * @param performedBy Who is performing the migration
     * @return Migration summary with statistics
     */
    public MigrationSummary migrateRecords(List<TrnRecord> trnRecords, String performedBy) {
        log.info("Starting TRN migration for {} records by {}", trnRecords.size(), performedBy);

        // Build PROGCODE → Program ID mapping
        Map<String, Long> programCodeMap = buildProgramCodeMap();
        log.info("Loaded {} program codes for mapping", programCodeMap.size());

        MigrationSummary summary = MigrationSummary.builder()
                .totalRowsRead(trnRecords.size())
                .build();

        int rowNumber = 0;
        for (TrnRecord trnRecord : trnRecords) {
            rowNumber++;

            try {
                // Validate record
                List<String> validationErrors = validator.validate(trnRecord);
                if (!validationErrors.isEmpty()) {
                    for (String error : validationErrors) {
                        summary.addValidationError(rowNumber, error);
                    }
                    summary.addSkippedRecord(
                            rowNumber,
                            trnRecord.getSpNo(),
                            trnRecord.getProgCode(),
                            "Validation failed: " + String.join(", ", validationErrors));
                    continue;
                }

                // Convert to TrainingHistory (with programId resolution)
                TrainingHistory history = converter.convert(trnRecord, programCodeMap, performedBy);

                // Check if conversion failed due to missing programCode
                if (history == null) {
                    summary.addSkippedRecord(
                            rowNumber,
                            trnRecord.getSpNo(),
                            trnRecord.getProgCode(),
                            "Program code not found: " + trnRecord.getProgCode());
                    continue;
                }

                // Insert via service layer (enforces audit logging)
                trainingHistoryService.createFromMigration(history, performedBy);
                summary.setRowsInserted(summary.getRowsInserted() + 1);

                if (rowNumber % 100 == 0) {
                    log.info("Processed {} records...", rowNumber);
                }

            } catch (Exception e) {
                log.error("Error processing row {}: {}", rowNumber, e.getMessage(), e);
                summary.addSkippedRecord(
                        rowNumber,
                        trnRecord.getSpNo(),
                        trnRecord.getProgCode(),
                        "Exception: " + e.getMessage());
            }
        }

        log.info("Migration completed. Inserted: {}, Skipped: {}",
                summary.getRowsInserted(), summary.getRowsSkipped());

        return summary;
    }

    /**
     * Dry run migration (validation only, no inserts).
     * 
     * @param trnRecords List of TRN records to validate
     * @return Migration summary with validation results
     */
    public MigrationSummary dryRun(List<TrnRecord> trnRecords) {
        log.info("Starting TRN migration DRY RUN for {} records", trnRecords.size());

        // Build PROGCODE → Program ID mapping
        Map<String, Long> programCodeMap = buildProgramCodeMap();
        log.info("Loaded {} program codes for mapping", programCodeMap.size());

        MigrationSummary summary = MigrationSummary.builder()
                .totalRowsRead(trnRecords.size())
                .build();

        int rowNumber = 0;
        for (TrnRecord trnRecord : trnRecords) {
            rowNumber++;

            // Track missing SPNO (hard ERROR)
            if (isBlank(trnRecord.getSpNo())) {
                summary.addMissingSpno(rowNumber);
            }

            // Track missing TODT (soft ERROR/WARNING)
            if (isBlank(trnRecord.getToDt())) {
                summary.addMissingTodt(rowNumber);
            }

            // Track missing employee name (before validation)
            if (isBlank(trnRecord.getNam())) {
                summary.addMissingEmployeeName(rowNumber);
            }

            // Validate record
            List<String> validationErrors = validator.validate(trnRecord);
            if (!validationErrors.isEmpty()) {
                for (String error : validationErrors) {
                    summary.addValidationError(rowNumber, error);
                }
                summary.addSkippedRecord(
                        rowNumber,
                        trnRecord.getSpNo(),
                        trnRecord.getProgCode(),
                        "Validation failed: " + String.join(", ", validationErrors));
                continue;
            }

            // Check if programCode exists
            if (!programCodeMap.containsKey(trnRecord.getProgCode())) {
                summary.addSkippedRecord(
                        rowNumber,
                        trnRecord.getSpNo(),
                        trnRecord.getProgCode(),
                        "Program code not found: " + trnRecord.getProgCode());
                continue;
            }

            // Would be inserted
            summary.setRowsInserted(summary.getRowsInserted() + 1);
        }

        log.info("DRY RUN completed. Would insert: {}, Would skip: {}",
                summary.getRowsInserted(), summary.getRowsSkipped());

        return summary;
    }

    /**
     * Build mapping of PROGCODE → Program ID.
     * Uses ProgramService to maintain service-layer enforcement.
     * 
     * @return Map where key = programCode, value = programId
     */
    private Map<String, Long> buildProgramCodeMap() {
        // Use service layer instead of direct repository access
        List<Program> allPrograms = programService.findAll();

        return allPrograms.stream()
                .collect(Collectors.toMap(
                        Program::getProgramCode,
                        Program::getId,
                        (existing, replacement) -> {
                            log.warn("Duplicate program code found: {}. Using first occurrence.", existing);
                            return existing;
                        }));
    }

    /**
     * Check if string is blank (null or empty after trimming).
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
