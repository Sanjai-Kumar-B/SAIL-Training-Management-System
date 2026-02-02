# Staging Dry-Run Execution - Quick Guide

## You Have CSV File Ready ✅

Since you already have the CSV file, follow these simple steps:

---

## Step 1: Update CSV Path

Edit `run_dryrun.bat` and set your CSV file path:

```batch
set CSV_FILE=D:\data\trn_staging.csv
```

Or provide path when running:
```bash
run_dryrun.bat "D:\path\to\your\trn.csv"
```

---

## Step 2: Run Dry-Run

**Option A: Using batch script**
```bash
cd d:\Projects\SAIL_JAVA
run_dryrun.bat
```

**Option B: Using Maven directly**
```bash
cd d:\Projects\SAIL_JAVA
mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Dmigration.dryrun.enabled=true -Dmigration.dryrun.csv-path=D:/data/trn_staging.csv"
```

**Option C: Using application.properties**

Add to `src/main/resources/application.properties`:
```properties
migration.dryrun.enabled=true
migration.dryrun.csv-path=D:/data/trn_staging.csv
```

Then run:
```bash
mvnw spring-boot:run
```

---

## Step 3: Review Output

### Console Output
```
================================================================================
STAGING DRY-RUN EXECUTOR - STARTING
================================================================================
Mode: DRY-RUN ONLY (NO DATA INSERTS)
Timestamp: 2026-01-30T15:30:33
================================================================================
CSV Path: D:/data/trn_staging.csv

STEP 1: Reading CSV file...
✅ Read 1250 TRN records from CSV

STEP 2: Executing DRY-RUN (validation only)...
INFO  TrnMigrationService - Starting TRN migration DRY RUN for 1250 records
INFO  TrnMigrationService - Loaded 250 program codes for mapping
INFO  TrnMigrationService - DRY RUN completed. Would insert: 1200, Would skip: 50
✅ Dry-run completed

================================================================================
DRY-RUN VALIDATION REPORT
================================================================================

=== FoxPro TRN Migration Summary ===

Total Rows Read:    1250
Rows Inserted:      1200
Rows Skipped:       50
Success Rate:       96.00%

=== Skipped Records ===
Row 45: Employee=SP045, Program=PROG999, Reason=Program code not found: PROG999

================================================================================
DATABASE SAFETY VERIFICATION
================================================================================
✅ NO TrainingHistory inserts performed (dry-run mode)
✅ NO audit logs created (dry-run mode)
✅ NO database modifications (dry-run mode)
================================================================================

✅ Report saved to: staging_dryrun_report_20260130_153033.txt

================================================================================
STAGING DRY-RUN EXECUTOR - COMPLETED SUCCESSFULLY
================================================================================
```

### Report File
- **Location**: `staging_dryrun_report_<timestamp>.txt`
- **Content**: Full validation report with skip reasons

---

## Step 4: Verify Database Safety

Run these SQL queries to confirm no changes:

```sql
-- Should be unchanged from before dry-run
SELECT COUNT(*) FROM training_history;

-- Should be 0 (no migration audit logs)
SELECT COUNT(*) FROM audit_log WHERE action = 'MIGRATION_INSERT';
```

---

## Acceptance Criteria

✅ **Success Rate**: ≥ 95%  
✅ **Database Writes**: 0  
✅ **Audit Logs**: 0  
✅ **Exceptions**: 0  

---

## Troubleshooting

### CSV file not found
**Error**: `CSV file not found: D:\data\trn_staging.csv`

**Solution**: Update the path in `run_dryrun.bat` or provide correct path

### Low success rate
**Issue**: Success rate < 95%

**Solution**:
1. Review skip reasons in report
2. Check for missing program codes
3. Fix data quality issues
4. Re-run dry-run

### Missing program codes
**Error**: `Program code not found: PROG999`

**Solution**: Create missing programs in staging database:
```sql
INSERT INTO program (program_code, title, category, status, created_by)
VALUES ('PROG999', 'Program Name', 'CATEGORY', 'CLOSED', 'MIGRATION');
```

---

## What Happens During Dry-Run?

1. ✅ Reads CSV file
2. ✅ Builds program code mapping
3. ✅ Validates each record
4. ✅ Checks program codes exist
5. ✅ Generates summary report
6. ❌ **NO database inserts**
7. ❌ **NO audit logs**
8. ❌ **NO data modifications**

---

## Next Steps After Successful Dry-Run

If success rate ≥ 95%:

1. ✅ Review and approve skip reasons
2. ✅ Resolve missing program codes (if any)
3. ✅ Get stakeholder sign-off
4. ✅ Schedule production migration

---

## Files

- **Execution Script**: `run_dryrun.bat`
- **Executor Component**: `StagingDryRunExecutor.java`
- **CSV Reader**: `TrnCsvReader.java`
- **Migration Service**: `TrnMigrationService.java`

---

## Safety Guarantees

✅ **Conditional Execution**: Only runs when `migration.dryrun.enabled=true`  
✅ **Read-Only**: Calls `dryRun()` only, never `migrateRecords()`  
✅ **No Database Writes**: Zero inserts, updates, or deletes  
✅ **No Audit Logs**: No `MIGRATION_INSERT` actions  
✅ **Timestamped Reports**: Unique report per execution  

---

## Quick Reference

**Run dry-run**:
```bash
run_dryrun.bat
```

**Check database unchanged**:
```sql
SELECT COUNT(*) FROM training_history;
SELECT COUNT(*) FROM audit_log WHERE action = 'MIGRATION_INSERT';
```

**Review report**:
```bash
type staging_dryrun_report_*.txt
```

---

**Status**: ✅ **READY TO EXECUTE** - CSV file ready, dry-run configured.
