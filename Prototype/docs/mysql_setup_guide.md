# MySQL Database Configuration - Quick Start Guide

## Overview

This guide will help you quickly set up and use the MySQL database configuration feature in the SAIL Training Management System.

## Prerequisites

1. **MySQL Server** installed and running
2. **Admin access** to the SAIL application
3. **MySQL database** with the required schema

## Required MySQL Schema

Your MySQL database must have these tables:
- `Employees`
- `TrainingProgrammes`
- `TrainingSchedules`
- `TrainingParticipation`

> **Note**: The application will validate the schema before allowing synchronization.

## Step-by-Step Setup

### Step 1: Access Database Settings

1. Log in to SAIL application as **Admin**
2. Click **Database Settings** in the sidebar menu

### Step 2: Configure MySQL Connection

Fill in the connection details:

```
Host:     localhost (or your MySQL server IP)
Port:     3306 (default MySQL port)
Database: sail (your database name)
Username: root (your MySQL username)
Password: ******** (your MySQL password)
```

### Step 3: Test Connection

1. Click **Test Connection** button
2. Wait for validation
3. Check the result:
   - ✅ **Success**: Connection works and schema is valid
   - ❌ **Error**: Check error message and fix the issue

### Step 4: Save Configuration

If the test is successful:
1. Click **Save Configuration**
2. Configuration is saved for future use

### Step 5: View Database Statistics

After successful connection test, you'll see:
- Number of employees in MySQL
- Number of training programmes
- Number of schedules
- Number of participation records

### Step 6: Synchronize Data

To import data from MySQL to SQLite:

1. Click **Sync Data from MySQL**
2. Confirm the action
3. Wait for sync to complete
4. Review sync statistics:
   - Employees synced
   - Programmes synced
   - Schedules synced
   - Participation records synced

### Step 7: Switch Active Database (Optional)

To use MySQL as the primary database:

1. Click **MySQL (External)** button in Active Database section
2. Confirm the switch
3. Application now uses MySQL for all operations

To switch back to SQLite:
1. Click **SQLite (Local)** button
2. Application uses local database

## Common Issues & Solutions

### Issue: "Connection failed"
**Solutions:**
- Verify MySQL server is running
- Check host and port are correct
- Ensure firewall allows MySQL connections
- Verify username and password

### Issue: "Schema validation failed"
**Solutions:**
- Check that all required tables exist
- Verify table names match exactly (case-sensitive)
- Run the schema creation script on MySQL

### Issue: "Sync completed with errors"
**Solutions:**
- Check sync log for specific errors
- Verify data types match between MySQL and SQLite
- Check for foreign key constraint violations

## Tips

- **Test before saving**: Always test the connection before saving configuration
- **Backup first**: Backup your SQLite database before syncing
- **Check statistics**: Review database statistics before syncing to ensure data is correct
- **Monitor sync log**: Check the sync log for any warnings or errors
- **Start small**: If you have a large database, consider testing with a smaller dataset first

## Security Notes

- Passwords are masked in the UI after saving
- Only Admin users can access database settings
- Configuration is stored locally on the server
- For production, consider using environment variables for credentials

## API Endpoints (for developers)

If you need to integrate programmatically:

```bash
# Get configuration
GET /api/database/config

# Save configuration
POST /api/database/config
{
  "host": "localhost",
  "port": 3306,
  "database": "sail",
  "username": "root",
  "password": "password"
}

# Test connection
POST /api/database/test
{
  "host": "localhost",
  "port": 3306,
  "database": "sail",
  "username": "root",
  "password": "password"
}

# Sync data
POST /api/database/sync

# Get active database
GET /api/database/active

# Set active database
POST /api/database/active
{
  "db_type": "mysql"
}

# Get statistics
GET /api/database/stats
```

## Support

For issues or questions, contact your system administrator or refer to the full walkthrough documentation.
