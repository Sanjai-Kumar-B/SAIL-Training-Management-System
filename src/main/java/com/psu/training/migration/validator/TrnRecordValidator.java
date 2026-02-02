package com.psu.training.migration.validator;

import com.psu.training.migration.model.TrnRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Validator for TRN records before conversion to TrainingHistory.
 * 
 * Validates:
 * - Mandatory fields present
 * - Category flags (SCT/OBC) consistency
 * - Data format validity
 * 
 * Dry-run mode support:
 * - Missing employee names can be treated as WARNING (not ERROR)
 * - Controlled via application.yml:
 * migration.dryrun.allow-missing-employee-name
 */
@Component
@Slf4j
public class TrnRecordValidator {

    /**
     * Allow missing employee name in dry-run mode.
     * If true: Missing NAM is WARNING (record proceeds with fallback)
     * If false: Missing NAM is ERROR (record is skipped)
     */
    @org.springframework.beans.factory.annotation.Value("${migration.dryrun.allow-missing-employee-name:false}")
    private boolean allowMissingEmployeeName;

    /**
     * TODT validation configuration.
     * If false: Missing TODT is WARNING (record proceeds with null date)
     * If true: Missing TODT is ERROR (record is skipped)
     */
    @org.springframework.beans.factory.annotation.Value("${migration.dryrun.validation.todt.required:true}")
    private boolean todtRequired;

    @org.springframework.beans.factory.annotation.Value("${migration.dryrun.validation.todt.treat-as-warning:false}")
    private boolean todtTreatAsWarning;

    /**
     * Validate a TRN record.
     * 
     * @param record Record to validate
     * @return List of validation errors (empty if valid)
     */
    public List<String> validate(TrnRecord record) {
        List<String> errors = new ArrayList<>();

        // Mandatory field validation
        if (isBlank(record.getSpNo())) {
            errors.add("Missing employee number (SPNO)");
        }

        if (isBlank(record.getProgCode())) {
            errors.add("Missing program code (PROGCODE)");
        }

        // Employee name validation (dry-run aware)
        if (isBlank(record.getNam())) {
            if (!allowMissingEmployeeName) {
                // Production mode: ERROR (record will be skipped)
                errors.add("Missing employee name (NAM)");
            } else {
                // Dry-run mode: WARNING only (record will proceed with fallback)
                log.warn("Row with missing employee name (NAM) - will use fallback value. " +
                        "Employee ID: {}, Program: {}",
                        record.getSpNo(), record.getProgCode());
            }
        }

        if (isBlank(record.getProgName())) {
            errors.add("Missing program name (PROGNAME)");
        }

        // Category flag validation
        validateCategoryFlags(record, errors);

        // TODT validation (configurable - soft ERROR/WARNING)
        if (isBlank(record.getToDt())) {
            if (todtRequired && !todtTreatAsWarning) {
                // Production mode: HARD ERROR (record skipped)
                errors.add("Missing completion date (TODT)");
            } else if (todtRequired && todtTreatAsWarning) {
                // Dry-run mode: WARNING (record proceeds with null date)
                log.warn("Row with missing completion date (TODT) - will use null value. " +
                        "Employee ID: {}, Program: {}",
                        record.getSpNo(), record.getProgCode());
            }
            // If !todtRequired: No error, no warning (silently allow null)
        }

        return errors;
    }

    /**
     * Validate category flags (SCT/OBC).
     * 
     * Logs warning if multiple flags are 'Y'.
     */
    private void validateCategoryFlags(TrnRecord record, List<String> errors) {
        boolean sctIsY = "Y".equalsIgnoreCase(record.getSct());
        boolean obcIsY = "Y".equalsIgnoreCase(record.getObc());

        if (sctIsY && obcIsY) {
            String warning = String.format(
                    "Multiple category flags set for employee %s in program %s (SCT=Y, OBC=Y). " +
                            "Will use SCT precedence.",
                    record.getSpNo(), record.getProgCode());
            log.warn(warning);
            // Not adding to errors - just logging warning
        }
    }

    /**
     * Check if string is blank.
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Check if record is valid (no validation errors).
     */
    public boolean isValid(TrnRecord record) {
        return validate(record).isEmpty();
    }
}
