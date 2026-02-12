# Employee Excel Import - Testing Guide

## Overview
This guide provides instructions for testing the Employee Excel Import functionality.

## API Endpoint

**POST** `/api/employees/import`

**Parameters**:
- `file` (multipart/form-data) - Excel file (.xlsx or .xls)
- `uploadedBy` (form parameter) - Username of uploader

**Response**: `EmployeeImportSummary`

## Sample Excel Format

### Column Headers (Row 1)
| A | B | C | D | E | F | G | H | I | J | K | L |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Employee Number | Employee Name | Designation | Grade | Department | Category | Status | Date of Joining | Date of Leaving | Email | Phone | Location |

### Sample Data (Rows 2+)
| Employee Number | Employee Name | Designation | Grade | Department | Category | Status | Date of Joining | Date of Leaving | Email | Phone | Location |
|-----------------|---------------|-------------|-------|------------|----------|--------|-----------------|-----------------|-------|-------|----------|
| EMP001 | John Doe | Senior Engineer | E3 | Engineering | Executive | ACTIVE | 2020-01-15 | | john.doe@sail.com | 9876543210 | Bhilai |
| EMP002 | Jane Smith | Manager | M2 | HR | Executive | ACTIVE | 2019-06-01 | | jane.smith@sail.com | 9876543211 | Rourkela |
| EMP003 | Bob Johnson | Technician | T1 | Operations | Non-Executive | ACTIVE | 2021-03-10 | | bob.johnson@sail.com | 9876543212 | Durgapur |

## Test Cases

### Test 1: Valid Import
**File**: Create Excel with 3 valid employees
**Expected**: 
- `successCount`: 3
- `failureCount`: 0
- `duplicateCount`: 0
- `errors`: []

### Test 2: Duplicate Detection
**File**: Create Excel with duplicate employee numbers
**Expected**:
- Duplicates detected and reported
- `duplicateCount` > 0
- Error messages include row numbers

### Test 3: Missing Required Fields
**File**: Create Excel with missing Employee Number or Name
**Expected**:
- Validation errors reported
- `failureCount` > 0
- Error messages: "Employee Number is required" or "Employee Name is required"

### Test 4: Invalid Data
**File**: Create Excel with:
- Employee Number > 50 characters
- Invalid email format
- Invalid date format

**Expected**:
- Validation errors for each issue
- Specific error messages with row numbers

### Test 5: Empty File
**File**: Empty Excel or no data rows
**Expected**:
- `totalRows`: 0
- `successCount`: 0

## cURL Test Commands

### Test 1: Import Valid Employees
```bash
curl -X POST http://localhost:8080/api/employees/import \
  -F "file=@sample_employees.xlsx" \
  -F "uploadedBy=admin"
```

### Test 2: Get Template Instructions
```bash
curl -X GET http://localhost:8080/api/employees/import/template
```

## Expected Response Format

```json
{
  "totalRows": 3,
  "successCount": 3,
  "failureCount": 0,
  "duplicateCount": 0,
  "skippedRows": 0,
  "errors": [],
  "importedEmployeeNumbers": ["EMP001", "EMP002", "EMP003"],
  "duplicateEmployeeNumbers": [],
  "success": true
}
```

## Error Response Example

```json
{
  "totalRows": 5,
  "successCount": 2,
  "failureCount": 2,
  "duplicateCount": 1,
  "skippedRows": 0,
  "errors": [
    "Row 3: Employee Number is required",
    "Row 4: Invalid email format",
    "Row 5: Duplicate employee number: EMP001"
  ],
  "importedEmployeeNumbers": ["EMP001", "EMP002"],
  "duplicateEmployeeNumbers": ["EMP001"],
  "success": false
}
```

## Validation Rules

### Required Fields
- ✅ Employee Number
- ✅ Employee Name

### Length Limits
- Employee Number: max 50 characters
- Employee Name: max 255 characters
- Designation: max 255 characters
- Grade: max 50 characters
- Department: max 255 characters
- Category: max 100 characters
- Email: max 255 characters
- Phone: max 20 characters
- Location: max 255 characters

### Format Validations
- Email: Must match email pattern (basic validation)
- Date of Joining/Leaving: Must be valid date format
- Status: Defaults to "ACTIVE" if not provided

### Business Rules
- Employee Number must be unique (checked against database)
- `isLegacyRecord` is always set to FALSE
- `dataSource` is always set to "HR_EXCEL"
- Empty rows are skipped

## Creating Test Excel File

### Option 1: Manual Creation
1. Open Microsoft Excel or Google Sheets
2. Create headers in Row 1 (as shown above)
3. Add sample data in rows 2+
4. Save as `.xlsx` format

### Option 2: Programmatic Creation
Use Apache POI to create test file (see test class)

## Troubleshooting

### Issue: "Invalid file type"
**Solution**: Ensure file has `.xlsx` or `.xls` extension

### Issue: "File is empty"
**Solution**: Ensure Excel file has data rows (not just headers)

### Issue: "Error reading Excel file"
**Solution**: 
- Check file is not corrupted
- Ensure file is proper Excel format
- Check file is not password protected

### Issue: Dates not parsing correctly
**Solution**: 
- Use Excel date format (not text)
- Ensure dates are in cells formatted as Date type

## Next Steps After Testing

1. ✅ Verify all test cases pass
2. ✅ Check H2 database for imported records
3. ✅ Verify audit trail is created
4. ✅ Test with large file (1000+ rows)
5. ✅ Integrate with frontend upload component
