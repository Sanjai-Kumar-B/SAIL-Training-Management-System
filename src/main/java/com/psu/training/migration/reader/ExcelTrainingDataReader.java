package com.psu.training.migration.reader;

import com.psu.training.migration.dto.LegacyTrainingRecordDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel reader for legacy training data.
 * Reads .xlsx files using Apache POI.
 * ALL fields are optional - NULL values are acceptable.
 */
@Component
@Slf4j
public class ExcelTrainingDataReader {

    /**
     * Read legacy training records from Excel file.
     * 
     * @param filePath Absolute path to Excel file
     * @return List of legacy training records
     * @throws IOException if file cannot be read
     */
    public List<LegacyTrainingRecordDTO> readExcelFile(String filePath) throws IOException {
        log.info("Reading Excel file: {}", filePath);

        List<LegacyTrainingRecordDTO> records = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = new XSSFWorkbook(fis)) {

            // Read first sheet
            Sheet sheet = workbook.getSheetAt(0);
            log.info("Reading sheet: {}", sheet.getSheetName());
            log.info("Total rows in sheet: {}", sheet.getLastRowNum() + 1);

            // Skip header row (row 0)
            int rowNumber = 0;
            for (Row row : sheet) {
                if (rowNumber == 0) {
                    // Log header for reference
                    logHeaderRow(row);
                    rowNumber++;
                    continue;
                }

                // Skip empty rows
                if (isRowEmpty(row)) {
                    log.debug("Skipping empty row: {}", rowNumber);
                    rowNumber++;
                    continue;
                }

                // Map row to DTO
                LegacyTrainingRecordDTO dto = mapRowToDTO(row, rowNumber, filePath);
                records.add(dto);

                rowNumber++;

                if (rowNumber % 1000 == 0) {
                    log.info("Read {} rows from Excel", rowNumber);
                }
            }

            log.info("Successfully read {} records from Excel file", records.size());
        }

        return records;
    }

    /**
     * Map Excel row to LegacyTrainingRecordDTO.
     * ALL fields are optional - NULL values are acceptable.
     */
    private LegacyTrainingRecordDTO mapRowToDTO(Row row, int rowNumber, String sourceFile) {
        return LegacyTrainingRecordDTO.builder()
                // Employee Information
                .emp(getCellValueAsString(row, 0)) // Column A: EMP
                .spno(getCellValueAsString(row, 1)) // Column B: SPNO
                .name(getCellValueAsString(row, 2)) // Column C: NAM
                .designation(getCellValueAsString(row, 3)) // Column D: DES
                .grade(getCellValueAsString(row, 4)) // Column E: GRD
                .department(getCellValueAsString(row, 5)) // Column F: DEPT

                // Program Information
                .programCode(getCellValueAsString(row, 6)) // Column G: PROGCODE
                .programName(getCellValueAsString(row, 7)) // Column H: PROGNAME
                .modeOfTraining(getCellValueAsString(row, 8)) // Column I: MODEOFTRG
                .place(getCellValueAsString(row, 9)) // Column J: PLACE

                // Training Dates
                .fromDate(getCellValueAsDate(row, 10)) // Column K: FROMDT
                .toDate(getCellValueAsDate(row, 11)) // Column L: TODT
                .duration(getCellValueAsString(row, 12)) // Column M: DURATION

                // Feedback & Effectiveness
                .mtiCode(getCellValueAsString(row, 13)) // Column N: MTICODE
                .feedbackReceived(getCellValueAsString(row, 14)) // Column O: FDBACK_REC
                .effectivenessSent(getCellValueAsString(row, 15)) // Column P: EFF_SEND
                .effectivenessReceived(getCellValueAsString(row, 16)) // Column Q: EFF_RCVD

                // Category Flags
                .sct(getCellValueAsString(row, 17)) // Column R: SCT
                .obc(getCellValueAsString(row, 18)) // Column S: OBC
                .status(getCellValueAsString(row, 19)) // Column T: STATUS

                // Program Type Flags
                .refresherTraining(getCellValueAsString(row, 20)) // Column U: RTRG
                .ems(getCellValueAsString(row, 21)) // Column V: EMS
                .qms(getCellValueAsString(row, 22)) // Column W: QMS
                .sas(getCellValueAsString(row, 23)) // Column X: SAS
                .osa(getCellValueAsString(row, 24)) // Column Y: OSA

                // Additional Fields
                .month(getCellValueAsString(row, 25)) // Column Z: MONTH
                .notes(getCellValueAsString(row, 26)) // Column AA: NOTES

                // Source Tracking
                .sourceFile(sourceFile)
                .sourceRowNumber(rowNumber)
                .build();
    }

    /**
     * Get cell value as String.
     * Returns NULL if cell is empty or null.
     */
    private String getCellValueAsString(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return null;
        }

        try {
            switch (cell.getCellType()) {
                case STRING:
                    String value = cell.getStringCellValue();
                    return (value == null || value.trim().isEmpty()) ? null : value.trim();

                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        // If it's a date formatted as number, convert to string
                        Date date = cell.getDateCellValue();
                        return date != null ? date.toString() : null;
                    } else {
                        // Convert number to string
                        double numValue = cell.getNumericCellValue();
                        // Check if it's a whole number
                        if (numValue == (long) numValue) {
                            return String.valueOf((long) numValue);
                        } else {
                            return String.valueOf(numValue);
                        }
                    }

                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());

                case FORMULA:
                    // Try to get cached formula result
                    try {
                        return cell.getStringCellValue();
                    } catch (Exception e) {
                        return String.valueOf(cell.getNumericCellValue());
                    }

                case BLANK:
                default:
                    return null;
            }
        } catch (Exception e) {
            log.warn("Error reading cell at column {}: {}", columnIndex, e.getMessage());
            return null;
        }
    }

    /**
     * Get cell value as LocalDate.
     * Returns NULL if cell is empty or not a date.
     */
    private LocalDate getCellValueAsDate(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return null;
        }

        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                Date date = cell.getDateCellValue();
                if (date != null) {
                    return date.toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();
                }
            } else if (cell.getCellType() == CellType.STRING) {
                // Try to parse string as date (if needed)
                String dateStr = cell.getStringCellValue();
                if (dateStr != null && !dateStr.trim().isEmpty()) {
                    // Add custom date parsing logic here if needed
                    log.debug("Date string found but not parsed: {}", dateStr);
                }
            }
        } catch (Exception e) {
            log.warn("Error reading date cell at column {}: {}", columnIndex, e.getMessage());
        }

        return null;
    }

    /**
     * Check if row is empty (all cells are null or blank).
     */
    private boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }

        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellValueAsString(row, i);
                if (value != null && !value.trim().isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Log header row for reference.
     */
    private void logHeaderRow(Row headerRow) {
        StringBuilder header = new StringBuilder("Excel Header: ");
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null) {
                header.append(cell.getStringCellValue()).append(" | ");
            }
        }
        log.info(header.toString());
    }
}
