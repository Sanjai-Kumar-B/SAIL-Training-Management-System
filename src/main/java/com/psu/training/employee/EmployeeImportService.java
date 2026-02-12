package com.psu.training.employee;

import com.psu.training.audit.AuditService;
import com.psu.training.audit.domain.AuditAction;
import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.employee.domain.Employee;
import com.psu.training.employee.dto.EmployeeImportSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;

/**
 * Service for importing employees from Excel files.
 * 
 * Implements STRICT validation and duplicate detection.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeImportService {

    private final EmployeeRepository employeeRepository;
    private final AuditService auditService;

    // Excel column indices (0-based) for real HR Excel (Employee.xlsx)
    private static final int COL_EMPLOYEE_NUMBER = 1; // SPNO
    private static final int COL_EMPLOYEE_NAME = 2; // NAM
    private static final int COL_DESIGNATION = 3; // DES
    private static final int COL_GRADE = 5; // GRD
    private static final int COL_DEPARTMENT = 7; // DEP
    private static final int COL_CATEGORY = 21; // EXS (Executive/Non-Executive)
    private static final int COL_STATUS = 45; // STATUS (at the end)
    private static final int COL_DATE_OF_JOINING = 6; // DOE
    private static final int COL_EMAIL = 99; // Not present in real file, use dummy or skip
    private static final int COL_PHONE = 99; // Not present in real file, use dummy or skip
    private static final int COL_LOCATION = 44; // MIN (Mines/Local?)

    /**
     * Import employees from Excel file.
     * 
     * @param file       Excel file
     * @param uploadedBy Who is uploading
     * @return Import summary
     */
    @Transactional
    public EmployeeImportSummary importFromExcel(MultipartFile file, String uploadedBy) {
        log.info("Starting employee import from file: {}", file.getOriginalFilename());

        EmployeeImportSummary summary = EmployeeImportSummary.builder()
                .errors(new ArrayList<>())
                .importedEmployeeNumbers(new ArrayList<>())
                .duplicateEmployeeNumbers(new ArrayList<>())
                .build();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0); // First sheet

            int totalRows = sheet.getLastRowNum();
            summary.setTotalRows(totalRows);

            log.info("Processing {} rows from Excel", totalRows);

            // Skip header row (row 0)
            for (int rowIndex = 1; rowIndex <= totalRows; rowIndex++) {
                Row row = sheet.getRow(rowIndex);

                if (row == null || isEmptyRow(row)) {
                    summary.setSkippedRows(summary.getSkippedRows() + 1);
                    continue;
                }

                try {
                    // Current month for initial master import
                    YearMonth snapshotMonth = YearMonth.now();

                    // Parse employee from row
                    Employee employee = parseEmployee(row, uploadedBy, snapshotMonth);

                    // Validate employee
                    String validationError = validateEmployee(employee);
                    if (validationError != null) {
                        summary.addError(rowIndex + 1, validationError);
                        summary.incrementFailure();
                        continue;
                    }

                    // Check for duplicates in database for the target month
                    if (employeeRepository.existsByEmployeeIdAndMonth(employee.getEmployeeId(), snapshotMonth)) {
                        summary.addDuplicate(employee.getEmployeeId());
                        summary.addError(rowIndex + 1,
                                String.format("Duplicate employee snapshot for month %s: %s",
                                        snapshotMonth, employee.getEmployeeId()));
                        continue;
                    }

                    // Save employee
                    Employee saved = employeeRepository.save(employee);
                    summary.addImportedEmployee(saved.getEmployeeId());

                    log.debug("Imported employee: {}", saved.getEmployeeId());

                } catch (Exception e) {
                    log.error("Error processing row {}: {}", rowIndex + 1, e.getMessage());
                    summary.addError(rowIndex + 1, "Error: " + e.getMessage());
                    summary.incrementFailure();
                }
            }

            // Audit the import
            auditService.logAction(
                    "Employee",
                    "BULK_IMPORT",
                    AuditAction.CREATE,
                    uploadedBy,
                    null,
                    "Excel import completed",
                    String.format("Imported %d employees, %d failures, %d duplicates",
                            summary.getSuccessCount(), summary.getFailureCount(), summary.getDuplicateCount()));

            log.info("Import completed: {} success, {} failures, {} duplicates",
                    summary.getSuccessCount(), summary.getFailureCount(), summary.getDuplicateCount());

        } catch (IOException e) {
            log.error("Error reading Excel file: {}", e.getMessage());
            throw new BusinessRuleException("Failed to read Excel file: " + e.getMessage());
        }

        return summary;
    }

    /**
     * Parse employee from Excel row.
     */
    private Employee parseEmployee(Row row, String createdBy, YearMonth snapshotMonth) {
        return Employee.builder()
                .employeeId(getCellValueAsString(row, COL_EMPLOYEE_NUMBER))
                .name(getCellValueAsString(row, COL_EMPLOYEE_NAME))
                .designation(getCellValueAsString(row, COL_DESIGNATION))
                .grade(getCellValueAsString(row, COL_GRADE))
                .department(getCellValueAsString(row, COL_DEPARTMENT))
                .category(getCellValueAsString(row, COL_CATEGORY))
                .status(getCellValueAsString(row, COL_STATUS, "ACTIVE"))
                .dateOfJoining(getCellValueAsDate(row, COL_DATE_OF_JOINING))
                .email(getCellValueAsString(row, COL_EMAIL))
                .phone(getCellValueAsString(row, COL_PHONE))
                .location(getCellValueAsString(row, COL_LOCATION))
                .snapshotMonth(snapshotMonth)
                .createdBy(createdBy)
                .build();
    }

    /**
     * Validate employee data.
     */
    private String validateEmployee(Employee employee) {
        // Required fields
        if (employee.getEmployeeId() == null || employee.getEmployeeId().trim().isEmpty()) {
            return "Employee Number is required";
        }
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            return "Employee Name is required";
        }

        // Length validations
        if (employee.getEmployeeId().length() > 50) {
            return "Employee Number exceeds maximum length (50)";
        }
        if (employee.getName().length() > 255) {
            return "Employee Name exceeds maximum length (255)";
        }
        if (employee.getDesignation() != null && employee.getDesignation().length() > 255) {
            return "Designation exceeds maximum length (255)";
        }
        if (employee.getGrade() != null && employee.getGrade().length() > 50) {
            return "Grade exceeds maximum length (50)";
        }
        if (employee.getDepartment() != null && employee.getDepartment().length() > 255) {
            return "Department exceeds maximum length (255)";
        }
        if (employee.getCategory() != null && employee.getCategory().length() > 100) {
            return "Category exceeds maximum length (100)";
        }
        if (employee.getEmail() != null && employee.getEmail().length() > 255) {
            return "Email exceeds maximum length (255)";
        }
        if (employee.getPhone() != null && employee.getPhone().length() > 20) {
            return "Phone exceeds maximum length (20)";
        }

        // Email format validation (basic)
        if (employee.getEmail() != null && !employee.getEmail().isEmpty()) {
            if (!employee.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return "Invalid email format";
            }
        }

        return null; // Valid
    }

    /**
     * Get cell value as string.
     */
    private String getCellValueAsString(Row row, int columnIndex) {
        return getCellValueAsString(row, columnIndex, null);
    }

    /**
     * Get cell value as string with default.
     */
    private String getCellValueAsString(Row row, int columnIndex, String defaultValue) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return defaultValue;
        }

        switch (cell.getCellType()) {
            case STRING:
                String value = cell.getStringCellValue();
                return value != null && !value.trim().isEmpty() ? value.trim() : defaultValue;
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return defaultValue;
        }
    }

    /**
     * Get cell value as LocalDate.
     */
    private LocalDate getCellValueAsDate(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return null;
        }

        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                Date date = cell.getDateCellValue();
                return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }
        } catch (Exception e) {
            log.warn("Error parsing date from cell: {}", e.getMessage());
        }

        return null;
    }

    /**
     * Check if row is empty.
     */
    private boolean isEmptyRow(Row row) {
        for (int i = 0; i < 12; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
}
