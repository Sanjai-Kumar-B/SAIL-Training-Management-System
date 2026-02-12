package com.psu.training.migration.service;

import com.psu.training.history.domain.TrainingHistory;
import com.psu.training.migration.config.MigrationProperties;
import com.psu.training.migration.dto.LegacyTrainingRecordDTO;
import com.psu.training.history.TrainingHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for legacy data migration.
 * In LEGACY mode: Accept all records, store NULL values AS-IS.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LegacyMigrationService {

    private final TrainingHistoryRepository repository;
    private final MigrationProperties migrationProperties;

    /**
     * Migrate legacy training records.
     * In LEGACY mode: Accept all records, store NULL values AS-IS.
     */
    @Transactional
    public MigrationSummary migrate(List<LegacyTrainingRecordDTO> records, String sourceFile) {
        log.info("=== Starting Legacy Migration ===");
        log.info("Migration Mode: {}", migrationProperties.getMode());
        log.info("Total records to migrate: {}", records.size());
        log.info("Source file: {}", sourceFile);

        MigrationSummary summary = new MigrationSummary();
        summary.setTotalRecords(records.size());
        summary.setMigrationMode(migrationProperties.getMode().toString());
        summary.setSourceFile(sourceFile);
        summary.setStartTime(LocalDateTime.now());

        int rowNumber = 0;
        for (LegacyTrainingRecordDTO dto : records) {
            rowNumber++;

            try {
                // Log warnings for missing critical fields (informational only)
                logWarningsForMissingFields(dto, rowNumber);

                // Map DTO to Entity
                TrainingHistory entity = mapToEntity(dto, sourceFile);

                // Save entity (no rejection in LEGACY mode)
                repository.save(entity);
                summary.incrementMigratedCount();

                if (rowNumber % 1000 == 0) {
                    log.info("Migrated {} / {} records", rowNumber, records.size());
                }

            } catch (Exception e) {
                log.error("Row {}: Migration failed - {}", rowNumber, e.getMessage(), e);
                summary.addFailedRecord(rowNumber, dto.getSpno(), e.getMessage());
            }
        }

        summary.setEndTime(LocalDateTime.now());
        summary.calculateStatistics();

        log.info("=== Migration Completed ===");
        log.info("Total: {}, Migrated: {}, Failed: {}",
                summary.getTotalRecords(),
                summary.getMigratedCount(),
                summary.getFailedCount());
        log.info("Success Rate: {}%", String.format("%.2f", summary.getSuccessRate()));

        return summary;
    }

    /**
     * Log warnings for missing fields (LEGACY mode - informational only).
     */
    private void logWarningsForMissingFields(LegacyTrainingRecordDTO dto, int rowNumber) {
        if (migrationProperties.isLegacyMode() && migrationProperties.getLegacy().isLogWarningsOnly()) {

            if (isBlank(dto.getSpno())) {
                log.warn("Row {}: Missing employee number (SPNO) - will store as NULL", rowNumber);
            }

            if (isBlank(dto.getName())) {
                log.warn("Row {}: Missing employee name (NAM) - will store as NULL", rowNumber);
            }

            if (isBlank(dto.getProgramCode())) {
                log.warn("Row {}: Missing program code - will store as NULL", rowNumber);
            }

            if (dto.getToDate() == null) {
                log.warn("Row {}: Missing completion date (TODT) - will store as NULL", rowNumber);
            }
        }
    }

    /**
     * Map DTO to Entity AS-IS (NO transformation, NO normalization).
     */
    private TrainingHistory mapToEntity(LegacyTrainingRecordDTO dto, String sourceFile) {
        TrainingHistory.TrainingHistoryBuilder builder = TrainingHistory.builder()
                // Employee Information (store AS-IS, NULL if missing)
                .employeeCode(dto.getEmp())
                .employeeId(dto.getSpno())
                .name(dto.getName())
                .designation(dto.getDesignation())
                .grade(dto.getGrade())
                .department(dto.getDepartment())

                // Program Information (store AS-IS, NULL if missing)
                .programCode(dto.getProgramCode())
                .programTitle(dto.getProgramName()) // Map programName to programTitle
                .mode(dto.getModeOfTraining()) // Map modeOfTraining to mode
                .venue(dto.getPlace()) // Map place to venue

                // Training Dates (store AS-IS, NULL if missing)
                .fromDate(dto.getFromDate())
                .toDate(dto.getToDate())
                .completionDate(dto.getToDate()) // completionDate is required, use toDate
                .duration(dto.getDuration()) // Store raw value
                .durationHours(0) // Default for required field if needed, or map if possible

                // Feedback & Effectiveness (store AS-IS, NULL if missing)
                .instituteCode(dto.getMtiCode()) // Map mtiCode to instituteCode
                .feedbackReceived("Y".equalsIgnoreCase(dto.getFeedbackReceived()))
                .effectivenessSent("Y".equalsIgnoreCase(dto.getEffectivenessSent()))
                .effectivenessReceived("Y".equalsIgnoreCase(dto.getEffectivenessReceived()))

                // Category Flags (store AS-IS, NULL if missing)
                .category(dto.getSct()) // Mapping SCT flag to category for now
                .employmentStatus(dto.getStatus()) // Mapping status to employmentStatus

                // Additional Fields (store AS-IS, NULL if missing)
                .month(dto.getMonth())
                .notes(dto.getNotes())
                .remarks(dto.getNotes()); // Also map notes to remarks

        // Migration Metadata (MANDATORY for legacy records)
        if (migrationProperties.isLegacyMode()) {
            builder.isLegacyRecord(true)
                    .sourceSystem(migrationProperties.getLegacy().getSourceSystem())
                    .migrationBatchId(migrationProperties.getLegacy().getBatchId())
                    .migrationTimestamp(LocalDateTime.now())
                    .migratedBy(migrationProperties.getLegacy().getMigratedBy())
                    .sourceFile(sourceFile)
                    .sourceRowNumber(dto.getSourceRowNumber());
        } else {
            builder.isLegacyRecord(false);
        }

        return builder.build();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
