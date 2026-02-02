# Running Dry-Run Without Maven

Since Maven is not installed, here are alternative ways to run the dry-run:

## Option 1: Using Your IDE (Recommended)

### IntelliJ IDEA / Eclipse / VS Code

1. **Set environment variables** in Run Configuration:
   ```
   migration.dryrun.enabled=true
   migration.dryrun.csv-path=D:/Projects/SAIL_JAVA/TRN.csv
   ```

2. **Or update** `src/main/resources/application.properties`:
   ```properties
   migration.dryrun.enabled=true
   migration.dryrun.csv-path=D:/Projects/SAIL_JAVA/TRN.csv
   ```

3. **Run the main application class**

4. **Check console output** for dry-run results

5. **Review report file**: `staging_dryrun_report_<timestamp>.txt`

---

## Option 2: Install Maven

**Download Maven**:
- Visit: https://maven.apache.org/download.cgi
- Download Binary zip archive
- Extract to `C:\Program Files\Apache\maven`
- Add to PATH: `C:\Program Files\Apache\maven\bin`

**Then run**:
```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dmigration.dryrun.enabled=true -Dmigration.dryrun.csv-path=D:/Projects/SAIL_JAVA/TRN.csv"
```

---

## Option 3: Build JAR First

If you can get Maven working temporarily:

```bash
mvn clean package -DskipTests
```

Then run:
```bash
java -Dmigration.dryrun.enabled=true -Dmigration.dryrun.csv-path=D:/Projects/SAIL_JAVA/TRN.csv -jar target/sail-training-1.0.0.jar
```

---

## Recommended: Use IDE (Easiest)

Since you have the project open in an IDE:

1. Open `src/main/resources/application.properties`
2. Add these lines:
   ```properties
   migration.dryrun.enabled=true
   migration.dryrun.csv-path=D:/Projects/SAIL_JAVA/TRN.csv
   ```
3. Run the application from your IDE
4. Check console for output
5. Review `staging_dryrun_report_*.txt`

---

## What You'll See

```
================================================================================
STAGING DRY-RUN EXECUTOR - STARTING
================================================================================
Mode: DRY-RUN ONLY (NO DATA INSERTS)
CSV Path: D:/Projects/SAIL_JAVA/TRN.csv

STEP 1: Reading CSV file...
✅ Read X TRN records from CSV

STEP 2: Executing DRY-RUN (validation only)...
✅ Dry-run completed

=== FoxPro TRN Migration Summary ===
Total Rows Read:    X
Rows Inserted:      Y
Rows Skipped:       Z
Success Rate:       XX.XX%

✅ Report saved to: staging_dryrun_report_<timestamp>.txt
================================================================================
```

---

## Safety Confirmed

✅ NO database writes (dry-run mode)  
✅ NO audit logs created  
✅ NO data modifications  

The dry-run will only validate and report - no actual migration occurs.
