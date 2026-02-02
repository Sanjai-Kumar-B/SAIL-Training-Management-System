# Staging Dry-Run Execution Guide

## Quick Start

### 1. Enable Dry-Run Mode

Add to `application.properties`:
```properties
# Enable staging dry-run executor
migration.dryrun.enabled=true

# CSV file path (optional, can be passed via command line)
migration.dryrun.csv-path=D:/data/trn_staging.csv
```

### 2. Prepare CSV File

Ensure CSV file matches TRN.xlsx structure (28 columns):
```csv
MODEOFTRG,EMP,SPNO,PROGCODE,MTICODE,PROGNAME,FROMDT,TODT,DURATION,PLACE,P_CODE,NOTE,RTRG,EMS,QMS,SAS,OSA,MONTH,GRD,SCT,OBC,STATUS,NAM,DES,DEP,FDBACK_REC,EFF_SEND,EFF_RCVD
OFFLINE,EMP001,SP001,PROG001,MTI001,Safety Training,2024-01-15,2024-01-17,16,Mumbai,SAF,Good,N,Y,N,N,N,202401,E5,N,N,Active,John Doe,Engineer,Production,Y,Y,N
```

### 3. Run Application

**Option A: Using application.properties**
```bash
mvn spring-boot:run
```

**Option B: Using command line argument**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--csv-path=D:/data/trn_staging.csv"
```

**Option C: Using system property**
```bash
mvn spring-boot:run -Dmigration.dryrun.csv-path=D:/data/trn_staging.csv
```

### 4. Review Output

**Console Output**:
```
================================================================================
STAGING DRY-RUN EXECUTOR - STARTING
================================================================================
Mode: DRY-RUN ONLY (NO DATA INSERTS)
Timestamp: 2026-01-29T22:38:44
================================================================================
CSV Path: D:/data/trn_staging.csv

STEP 1: Reading CSV file...
✅ Read 1250 TRN records from CSV

STEP 2: Executing DRY-RUN (validation only)...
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
...

================================================================================
DATABASE SAFETY VERIFICATION
================================================================================
✅ NO TrainingHistory inserts performed (dry-run mode)
✅ NO audit logs created (dry-run mode)
✅ NO database modifications (dry-run mode)
================================================================================

✅ Report saved to: D:\Projects\SAIL_JAVA\staging_dryrun_report_20260129_223844.txt

================================================================================
STAGING DRY-RUN EXECUTOR - COMPLETED SUCCESSFULLY
================================================================================
```

**Report File**: `staging_dryrun_report_<timestamp>.txt`

---

## Post-Execution Verification

### 1. Verify Database Safety

**Check TrainingHistory table**:
```sql
SELECT COUNT(*) FROM training_history;
-- Count should be UNCHANGED from before dry-run
```

**Check Audit table**:
```sql
SELECT COUNT(*) FROM audit_log WHERE action = 'MIGRATION_INSERT';
-- Count should be 0 (no new migration audit logs)
```

### 2. Review Skip Reasons

**Common skip reasons**:
- `Program code not found: <PROGCODE>` - Program doesn't exist in staging DB
- `Validation failed: Missing employee name (NAM)` - Data quality issue
- `Validation failed: Missing completion date (TODT)` - Data quality issue

### 3. Validate Success Rate

**Acceptance criteria**: Success rate ≥ 95%

If success rate < 95%:
1. Review skip reasons
2. Fix data quality issues in CSV
3. Create missing programs in staging DB
4. Re-run dry-run

---

## Troubleshooting

### Issue: CSV file not found

**Error**:
```
CSV file not found: trn_staging.csv
```

**Solution**:
- Provide full absolute path
- Check file exists at specified location
- Verify file permissions

### Issue: Missing program codes

**Error**:
```
Row 45: Employee=SP045, Program=PROG999, Reason=Program code not found: PROG999
```

**Solution**:
1. Identify all missing program codes from report
2. Create programs in staging database:
```sql
INSERT INTO program (program_code, title, category, status, created_by)
VALUES ('PROG999', 'Safety Training', 'SAF', 'CLOSED', 'MIGRATION');
```
3. Re-run dry-run

### Issue: Validation errors

**Error**:
```
Row 123: Employee=SP123, Program=PROG123, Reason=Validation failed: Missing employee name (NAM)
```

**Solution**:
- Fix data quality issues in source CSV
- Ensure all mandatory fields populated:
  - SPNO (employee number)
  - PROGCODE (program code)
  - NAM (employee name)
  - PROGNAME (program name)
  - TODT (completion date)

---

## Disabling Dry-Run Mode

To disable dry-run executor (for normal application startup):

**application.properties**:
```properties
# Disable staging dry-run executor
migration.dryrun.enabled=false
```

Or remove the property entirely.

---

## Safety Features

✅ **Conditional Activation**: Only runs when `migration.dryrun.enabled=true`  
✅ **Read-Only**: Calls `dryRun()` only, never `migrateRecords()`  
✅ **No Database Writes**: No inserts, updates, or deletes  
✅ **No Audit Logs**: No audit trail created  
✅ **Timestamped Reports**: Each run creates unique report file  
✅ **Detailed Logging**: Complete execution trace in console  

---

## Next Steps

After successful dry-run (success rate ≥ 95%):

1. Review and approve skip reasons
2. Resolve missing program codes
3. Fix data quality issues
4. Get stakeholder sign-off
5. Proceed to actual migration (set `migration.dryrun.enabled=false` and use `migrateRecords()`)
