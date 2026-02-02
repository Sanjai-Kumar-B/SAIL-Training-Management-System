# Safe Staging Dry-Run Execution Guide

## Quick Start (Automated)

### Prerequisites
1. Python 3.x installed with pandas library
2. TRN.xlsx file available
3. Maven installed
4. Staging database running

### Install Python Dependencies
```bash
pip install pandas openpyxl
```

### Execute Automated Script

**Update paths in script first**:
Edit `scripts\run_staging_dryrun.bat`:
```batch
set EXCEL_FILE=D:\data\TRN.xlsx
set CSV_FILE=D:\data\trn_staging.csv
```

**Run**:
```bash
cd d:\Projects\SAIL_JAVA
scripts\run_staging_dryrun.bat
```

This will:
1. ✅ Convert TRN.xlsx → trn_staging.csv
2. ✅ Run dry-run validation
3. ✅ Generate report
4. ✅ Verify no database writes

---

## Manual Execution (Step-by-Step)

### Step 1: Convert Excel to CSV

**Option A: Using Python Script**
```bash
python scripts\excel_to_csv_converter.py D:\data\TRN.xlsx D:\data\trn_staging.csv
```

**Option B: Using Excel (Manual)**
1. Open TRN.xlsx in Excel
2. File → Save As
3. Format: CSV (Comma delimited) (*.csv)
4. Encoding: UTF-8
5. Save as: trn_staging.csv

**Verify CSV**:
- Open in text editor
- Check header row matches:
```
MODEOFTRG,EMP,SPNO,PROGCODE,MTICODE,PROGNAME,FROMDT,TODT,DURATION,PLACE,P_CODE,NOTE,RTRG,EMS,QMS,SAS,OSA,MONTH,GRD,SCT,OBC,STATUS,NAM,DES,DEP,FDBACK_REC,EFF_SEND,EFF_RCVD
```
- Verify row count matches Excel

---

### Step 2: Configure Dry-Run

**application.properties**:
```properties
# Enable dry-run mode
migration.dryrun.enabled=true

# CSV file path
migration.dryrun.csv-path=D:/data/trn_staging.csv
```

---

### Step 3: Run Dry-Run

```bash
cd d:\Projects\SAIL_JAVA
mvnw spring-boot:run
```

**Or with command line args**:
```bash
mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Dmigration.dryrun.enabled=true -Dmigration.dryrun.csv-path=D:/data/trn_staging.csv"
```

---

### Step 4: Review Output

**Console Output**:
```
================================================================================
STAGING DRY-RUN EXECUTOR - STARTING
================================================================================
Mode: DRY-RUN ONLY (NO DATA INSERTS)
...

=== FoxPro TRN Migration Summary ===

Total Rows Read:    1250
Rows Inserted:      1200
Rows Skipped:       50
Success Rate:       96.00%

...

✅ Report saved to: staging_dryrun_report_20260130_152406.txt
================================================================================
```

**Report File**: `staging_dryrun_report_<timestamp>.txt`

---

## Post-Execution Verification

### Database Safety Checks

**1. Check TrainingHistory table**:
```sql
-- Get count before dry-run
SELECT COUNT(*) FROM training_history;

-- Get count after dry-run (should be SAME)
SELECT COUNT(*) FROM training_history;
```

**2. Check Audit logs**:
```sql
-- Should return 0
SELECT COUNT(*) FROM audit_log 
WHERE action = 'MIGRATION_INSERT';
```

**3. Review logs**:
- No exceptions in console
- No transaction rollbacks
- All validations passed

---

## Expected Results

### Success Criteria ✅

| Metric | Expected | Actual |
|--------|----------|--------|
| Success Rate | ≥ 95% | ___ % |
| Database Writes | 0 | ___ |
| Audit Logs | 0 | ___ |
| Exceptions | 0 | ___ |

### Sample Report

```
=== FoxPro TRN Migration Summary ===

Total Rows Read:    1250
Rows Inserted:      1200
Rows Skipped:       50
Success Rate:       96.00%

=== Skipped Records ===
Row 45: Employee=SP045, Program=PROG999, Reason=Program code not found: PROG999
Row 123: Employee=SP123, Program=PROG888, Reason=Validation failed: Missing employee name (NAM)

=== Validation Errors ===
Row 123: Missing employee name (NAM)
```

---

## Troubleshooting

### Issue: Python pandas not found

**Error**: `ModuleNotFoundError: No module named 'pandas'`

**Solution**:
```bash
pip install pandas openpyxl
```

---

### Issue: Excel file not found

**Error**: `Excel file not found: D:\data\TRN.xlsx`

**Solution**:
- Verify file path is correct
- Update path in script or command line
- Check file permissions

---

### Issue: CSV conversion fails

**Error**: Date format issues or encoding problems

**Solution**:
- Use manual Excel conversion (Save As → CSV UTF-8)
- Verify dates are in yyyy-MM-dd format
- Check for special characters

---

### Issue: Low success rate

**Symptom**: Success rate < 95%

**Solution**:
1. Review skip reasons in report
2. Check for missing program codes:
```sql
SELECT DISTINCT program_code FROM program;
```
3. Create missing programs or fix CSV data
4. Re-run dry-run

---

## Safety Guarantees

✅ **NO Database Writes**
- Dry-run mode only validates
- No `save()` calls executed
- No transactions committed

✅ **NO Audit Logs**
- `createFromMigration()` not called
- No `MIGRATION_INSERT` actions
- Audit table unchanged

✅ **NO Schema Changes**
- Entities unchanged
- Tables unchanged
- Constraints unchanged

✅ **Conditional Execution**
- Only runs when `migration.dryrun.enabled=true`
- Safe to leave in codebase

---

## Next Steps

### If Success Rate ≥ 95%

1. ✅ Review and document skip reasons
2. ✅ Resolve missing program codes
3. ✅ Get stakeholder approval
4. ✅ Schedule production migration

### If Success Rate < 95%

1. ❌ Analyze skip reasons
2. ❌ Fix data quality issues
3. ❌ Create missing programs
4. ❌ Re-run dry-run
5. ❌ Repeat until ≥ 95%

---

## Disabling Dry-Run

**For normal application startup**:

```properties
# Disable dry-run
migration.dryrun.enabled=false
```

Or remove the property.

---

## Files Created

| File | Purpose |
|------|---------|
| `scripts/excel_to_csv_converter.py` | Excel → CSV conversion |
| `scripts/run_staging_dryrun.bat` | Automated execution script |
| `trn_staging.csv` | Converted CSV file |
| `staging_dryrun_report_*.txt` | Validation report |

---

## Summary

**Execution Mode**: DRY-RUN ONLY  
**Database Writes**: ZERO  
**Audit Logs**: ZERO  
**Schema Changes**: ZERO  

**Status**: ✅ **SAFE TO EXECUTE** - Complete dry-run workflow with zero database impact.
