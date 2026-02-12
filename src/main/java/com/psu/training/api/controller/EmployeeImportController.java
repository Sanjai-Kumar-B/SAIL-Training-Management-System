package com.psu.training.api.controller;

import com.psu.training.employee.EmployeeImportService;
import com.psu.training.employee.dto.EmployeeImportSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for employee Excel import.
 */
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/employees/import")
@RequiredArgsConstructor
@Slf4j
public class EmployeeImportController {

    private final EmployeeImportService employeeImportService;

    /**
     * Import employees from Excel file.
     * 
     * @param file       Excel file
     * @param uploadedBy Who is uploading
     * @return Import summary
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeImportSummary> importEmployees(
            @RequestParam("file") MultipartFile file,
            @RequestParam("uploadedBy") String uploadedBy) {

        log.info("API: Importing employees from file: {}, uploaded by: {}",
                file.getOriginalFilename(), uploadedBy);

        // Validate file
        if (file.isEmpty()) {
            EmployeeImportSummary errorSummary = EmployeeImportSummary.builder()
                    .totalRows(0)
                    .build();
            errorSummary.addError(0, "File is empty");
            return ResponseEntity.badRequest().body(errorSummary);
        }

        // Validate file type
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            EmployeeImportSummary errorSummary = EmployeeImportSummary.builder()
                    .totalRows(0)
                    .build();
            errorSummary.addError(0, "Invalid file type. Please upload an Excel file (.xlsx or .xls)");
            return ResponseEntity.badRequest().body(errorSummary);
        }

        try {
            EmployeeImportSummary summary = employeeImportService.importFromExcel(file, uploadedBy);

            // Return 200 OK even if there are failures (partial success)
            // Frontend can check summary.isSuccess() to determine overall status
            return ResponseEntity.ok(summary);

        } catch (Exception e) {
            log.error("Error importing employees: {}", e.getMessage(), e);
            EmployeeImportSummary errorSummary = EmployeeImportSummary.builder()
                    .totalRows(0)
                    .build();
            errorSummary.addError(0, "Import failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorSummary);
        }
    }

    /**
     * Download sample Excel template.
     * 
     * @return Sample Excel file
     */
    @GetMapping("/import/template")
    public ResponseEntity<String> downloadTemplate() {
        // TODO: Implement template download
        // For now, return instructions
        String instructions = """
                Sample Excel Template Format:

                Column Headers (Row 1):
                - Employee Number (Required)
                - Employee Name (Required)
                - Designation
                - Grade
                - Department
                - Category
                - Status
                - Date of Joining
                - Date of Leaving
                - Email
                - Phone
                - Location

                Example Data (Row 2):
                EMP001, John Doe, Senior Engineer, E3, Engineering, Executive, ACTIVE, 2020-01-15, , john.doe@sail.com, 9876543210, Bhilai
                """;

        return ResponseEntity.ok(instructions);
    }
}
