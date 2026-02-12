# Employee Profile API - Testing Guide

## Overview
This guide provides instructions for testing the Employee Profile endpoint that logically joins employee master data with training history.

## API Endpoint

**GET** `/api/employees/{employeeNumber}/profile`

**Parameters**:
- `employeeNumber` (path parameter) - Employee number (SPNO)

**Response**: `EmployeeProfileDTO`

## Logical JOIN Behavior

The endpoint implements a **LOGICAL JOIN** (not database FK):
```
employees.employee_number = training_history.employee_id
```

**Works correctly when**:
- ✅ Employee exists with training history
- ✅ Employee exists without training history  
- ✅ Training history has NULL employee_id (legacy data)
- ✅ Employee master data is missing but training history exists

## Response Structure

```json
{
  "employeeNumber": "EMP001",
  "employeeName": "John Doe",
  "designation": "Senior Engineer",
  "grade": "E3",
  "department": "Engineering",
  "category": "Executive",
  "status": "ACTIVE",
  "dateOfJoining": "2020-01-15",
  "email": "john.doe@sail.com",
  "phone": "9876543210",
  "location": "Bhilai",
  
  "totalTrainings": 15,
  "trainingsThisYear": 3,
  "totalTrainingHours": 120.0,
  
  "trainingHistory": [
    {
      "id": 1,
      "programCode": "TRG001",
      "programTitle": "Safety Training",
      "programCategory": "Safety",
      "completionDate": "2023-05-15",
      "durationHours": 8.0,
      "attendanceStatus": "PRESENT",
      "trainer": "Dr. Smith",
      "venue": "Training Center",
      "remarks": "Excellent participation",
      "isLegacyRecord": true
    }
  ]
}
```

## Test Cases

### Test 1: Employee with Training History
**Request**:
```bash
curl -X GET http://localhost:8080/api/employees/EMP001/profile
```

**Expected**:
- Status: 200 OK
- Response contains employee master data
- Response contains list of training history records
- `totalTrainings` > 0
- `isLegacyRecord` = true for all training_history records

### Test 2: Employee without Training History
**Request**:
```bash
curl -X GET http://localhost:8080/api/employees/EMP999/profile
```

**Expected**:
- Status: 200 OK
- Response contains employee master data
- `trainingHistory` = [] (empty array)
- `totalTrainings` = 0
- `totalTrainingHours` = 0.0

### Test 3: Non-existent Employee
**Request**:
```bash
curl -X GET http://localhost:8080/api/employees/INVALID/profile
```

**Expected**:
- Status: 500 Internal Server Error (or 404 if error handling added)
- Error message: "Employee INVALID not found"

### Test 4: Verify Legacy Data Untouched
**Steps**:
1. Query training_history table before API call
2. Call profile endpoint
3. Query training_history table after API call
4. Verify NO changes to training_history records

**SQL Verification**:
```sql
-- Check training_history is unchanged
SELECT COUNT(*) FROM training_history;
SELECT * FROM training_history WHERE employee_id = 'EMP001';
```

## Field Mappings

### Employee Master (LIVE)
| DTO Field | Entity Field | Source Table |
|-----------|--------------|--------------|
| employeeNumber | employee_number | employees |
| employeeName | employee_name | employees |
| designation | designation | employees |
| grade | grade | employees |
| department | department | employees |

### Training History (READ-ONLY)
| DTO Field | Entity Field | Source Table | Notes |
|-----------|--------------|--------------|-------|
| programCode | program_code | training_history | |
| programTitle | program_title | training_history | |
| durationHours | duration_hours | training_history | Integer→Double conversion |
| isLegacyRecord | (hardcoded) | - | Always TRUE |

## Summary Metrics Calculation

### totalTrainings
```java
COUNT(training_history records)
```

### trainingsThisYear
```java
COUNT(training_history WHERE YEAR(completion_date) = CURRENT_YEAR)
```

### totalTrainingHours
```java
SUM(duration_hours) WHERE duration_hours IS NOT NULL
```

## Important Notes

### ✅ Zero Impact on Database
- **NO** foreign keys added
- **NO** schema changes
- **NO** updates to training_history
- **NO** deletes from training_history

### ✅ Read-Only Enforcement
- All training_history records marked as `isLegacyRecord: true`
- Frontend should display as read-only
- No update/delete operations allowed

### ✅ NULL Handling
- Legacy data may have NULL values
- All NULLs are preserved AS-IS
- Summary calculations skip NULL values

## Frontend Integration

### Display Employee Profile
```javascript
// Fetch profile
const response = await api.get(`/employees/${employeeNumber}/profile`);
const profile = response.data;

// Display employee master data
console.log(profile.employeeName);
console.log(profile.department);

// Display training summary
console.log(`Total Trainings: ${profile.totalTrainings}`);
console.log(`This Year: ${profile.trainingsThisYear}`);
console.log(`Total Hours: ${profile.totalTrainingHours}`);

// Display training history (READ-ONLY)
profile.trainingHistory.forEach(training => {
  console.log(`${training.programTitle} - ${training.completionDate}`);
  // Show as read-only if training.isLegacyRecord === true
});
```

## Troubleshooting

### Issue: "Employee not found"
**Solution**: Verify employee exists in `employees` table

### Issue: Empty training history
**Solution**: Check if `employee_number` matches `employee_id` in training_history

### Issue: NULL values in response
**Solution**: This is expected for legacy data - preserve AS-IS

### Issue: Type mismatch errors
**Solution**: Verify durationHours conversion (Integer→Double) is working

## Next Steps

1. ✅ Test profile endpoint with Postman/curl
2. ✅ Verify training history retrieval
3. ✅ Test NULL handling
4. ✅ Integrate with frontend
5. ✅ Add error handling for missing employees (404 instead of 500)
