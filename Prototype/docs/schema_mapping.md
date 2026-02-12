# Data Mapping & Schema Definition

## Overview
Mapping legacy FoxPro `.DBF` structures to new SQL tables.

## Proposed Schema

### Users (System Access)
| Field | Type | FoxPro Ref | Notes |
|-------|------|------------|-------|
| id | INT PK | N/A | Auto-increment |
| username | VARCHAR(50) | USR_NAME | |
| password_hash | VARCHAR(255)| N/A | |
| role | VARCHAR(20) | USR_LVL | e.g. Entry, Admin |

### [Table Name Placeholder]
*To be filled after analyzing screenshots/DBFs*

## Migration Rules
1. **Character Sets**: Ensure conversion from OEM/ANSI to UTF-8.
2. **Dates**: Convert empty dates to NULL or 1900-01-01 based on logic.
3. **Trimming**: Trim whitespace from all CHAR fields.
