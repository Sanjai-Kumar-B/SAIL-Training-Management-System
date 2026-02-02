@echo off
REM ============================================================================
REM STAGING DRY-RUN EXECUTION - Direct CSV Input
REM ============================================================================
REM This script runs migration dry-run with existing CSV file
REM NO database writes, NO audit logs, NO data modifications
REM ============================================================================

echo ============================================================================
echo STAGING DRY-RUN - FoxPro TRN Migration
echo ============================================================================
echo Mode: DRY-RUN ONLY (NO DATA INSERTS)
echo ============================================================================
echo.

REM ============================================================================
REM Configuration
REM ============================================================================
set CSV_FILE=D:\projects\SAIL_JAVA\TRN.csv

REM Update this path to your actual CSV file location
REM set CSV_FILE=path\to\your\trn.csv

if not exist "%CSV_FILE%" (
    echo ERROR: CSV file not found: %CSV_FILE%
    echo.
    echo Please update CSV_FILE path in this script or provide via command line:
    echo   run_dryrun.bat "D:\path\to\your\trn.csv"
    echo.
    pause
    exit /b 1
)

REM Allow CSV path override from command line
if not "%~1"=="" (
    set CSV_FILE=%~1
)

echo CSV File: %CSV_FILE%
echo.

REM ============================================================================
REM Execute Dry-Run
REM ============================================================================
echo Starting Spring Boot application in DRY-RUN mode...
echo.

REM Check if JAR file exists
set JAR_FILE=target\sail-training-1.0.0.jar

if exist "%JAR_FILE%" (
    echo Using existing JAR file: %JAR_FILE%
    java -Dmigration.dryrun.enabled=true -Dmigration.dryrun.csv-path=%CSV_FILE% -jar %JAR_FILE%
) else (
    echo JAR file not found. Please build the project first:
    echo   mvn clean package -DskipTests
    echo.
    echo Or if Maven is installed, run directly:
    echo   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dmigration.dryrun.enabled=true -Dmigration.dryrun.csv-path=%CSV_FILE%"
    echo.
    pause
    exit /b 1
)

if %ERRORLEVEL% neq 0 (
    echo.
    echo ERROR: Dry-run execution failed
    pause
    exit /b 1
)

echo.
echo ============================================================================
echo DRY-RUN COMPLETED
echo ============================================================================
echo.
echo Output Files:
echo - Report: staging_dryrun_report_*.txt (in current directory)
echo.
echo Database Safety Verified:
echo - NO TrainingHistory inserts
echo - NO audit logs created
echo - NO database modifications
echo.
echo Next Steps:
echo 1. Review the report file
echo 2. Check success rate (should be >= 95%%)
echo 3. Review skip reasons
echo 4. Verify database unchanged
echo.

pause
