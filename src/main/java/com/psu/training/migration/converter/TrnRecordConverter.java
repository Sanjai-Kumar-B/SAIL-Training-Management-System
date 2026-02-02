package com.psu.training.migration.converter;

import com.psu.training.history.domain.TrainingHistory;
import com.psu.training.migration.model.TrnRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Converter for transforming FoxPro TRN records to TrainingHistory entities.
 * 
 * Handles:
 * - Date parsing
 * - Y/N to Boolean conversion
 * - Category flag consolidation (SCT/OBC → single category)
 * - Field mapping per approved schema
 */
@Component
@Slf4j
public class TrnRecordConverter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Fallback value for missing employee names in dry-run mode.
     */
    @org.springframework.beans.factory.annotation.Value("${migration.dryrun.missing-name-fallback:UNKNOWN}")
    private String missingNameFallback;

    /**
     * Convert TrnRecord to TrainingHistory entity.
     * 
     * @param trnRecord      Source FoxPro record
     * @param programCodeMap Map of PROGCODE → Program ID
     * @param generatedBy    Who is performing the migration
     * @return TrainingHistory entity ready for persistence, or null if programCode
     *         not found
     */
    public TrainingHistory convert(TrnRecord trnRecord, java.util.Map<String, Long> programCodeMap,
            String generatedBy) {
        // Resolve programId from PROGCODE
        Long programId = programCodeMap.get(trnRecord.getProgCode());

        if (programId == null) {
            log.warn("Program code not found in mapping: {}. Record will be skipped.", trnRecord.getProgCode());
            return null;
        }

        return TrainingHistory.builder()
                // Employee snapshot
                .employeeId(trnRecord.getSpNo())
                .employeeName(getEmployeeName(trnRecord.getNam()))
                .designation(trnRecord.getDes())
                .department(trnRecord.getDep())
                .grade(trnRecord.getGrd())
                .employmentStatus(trnRecord.getStatus())
                .category(consolidateCategory(trnRecord.getSct(), trnRecord.getObc()))

                // Program snapshot (resolved from PROGCODE mapping)
                .programId(programId)
                .programCode(trnRecord.getProgCode())
                .programTitle(trnRecord.getProgName())
                .programCategory(trnRecord.getPCode())
                .durationHours(parseDuration(trnRecord.getDuration()))
                .venue(trnRecord.getPlace())
                .mode(trnRecord.getModeOfTrg())
                .instituteCode(trnRecord.getMtiCode())

                // Dates
                .completionDate(parseDate(trnRecord.getToDt()))

                // Attendance status (not in TRN, default to PRESENT)
                .attendanceStatus("PRESENT")

                // Compliance flags
                .isRetraining(convertYesNo(trnRecord.getRtrg()))
                .isEmsRelated(convertYesNo(trnRecord.getEms()))
                .isQmsRelated(convertYesNo(trnRecord.getQms()))
                .isSasRelated(convertYesNo(trnRecord.getSas()))
                .isOsaRelated(convertYesNo(trnRecord.getOsa()))

                // Feedback & effectiveness
                .feedbackReceived(convertYesNo(trnRecord.getFdbackRec()))
                .effectivenessSent(convertYesNo(trnRecord.getEffSend()))
                .effectivenessReceived(convertYesNo(trnRecord.getEffRcvd()))

                // Metadata
                .remarks(trnRecord.getNote())
                .generatedBy(generatedBy)
                .generatedDate(LocalDateTime.now())

                .build();
    }

    /**
     * Get employee name with fallback for missing values.
     * 
     * @param nam Original NAM value from FoxPro
     * @return Employee name or fallback if blank
     */
    private String getEmployeeName(String nam) {
        if (nam == null || nam.trim().isEmpty()) {
            log.debug("Using fallback employee name: {}", missingNameFallback);
            return missingNameFallback;
        }
        return nam.trim();
    }

    /**
     * Consolidate SCT/OBC flags into single category field.
     * 
     * Logic:
     * - If SCT = 'Y' → "SC"
     * - Else if OBC = 'Y' → "OBC"
     * - Else → "GEN"
     */
    private String consolidateCategory(String sct, String obc) {
        if ("Y".equalsIgnoreCase(sct)) {
            return "SC";
        } else if ("Y".equalsIgnoreCase(obc)) {
            return "OBC";
        } else {
            return "GEN";
        }
    }

    /**
     * Convert FoxPro Y/N to Boolean.
     * 
     * @param value Y/N string
     * @return true if 'Y', false otherwise
     */
    private Boolean convertYesNo(String value) {
        if (value == null) {
            return false;
        }
        return "Y".equalsIgnoreCase(value.trim());
    }

    /**
     * Parse date string to LocalDate.
     * 
     * @param dateStr Date string (expected format: yyyy-MM-dd)
     * @return LocalDate or null if parsing fails
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("Failed to parse date: {}", dateStr);
            return null;
        }
    }

    /**
     * Parse duration to integer hours.
     * 
     * @param durationStr Duration string
     * @return Duration in hours, or null if parsing fails
     */
    private Integer parseDuration(String durationStr) {
        if (durationStr == null || durationStr.trim().isEmpty()) {
            return null;
        }

        try {
            return Integer.parseInt(durationStr.trim());
        } catch (NumberFormatException e) {
            log.warn("Failed to parse duration: {}", durationStr);
            return null;
        }
    }
}
