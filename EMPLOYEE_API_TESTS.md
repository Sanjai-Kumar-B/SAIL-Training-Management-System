### Employee API Test Script

This script contains curl commands to test the Employee Master API endpoints.

## Prerequisites
- Backend application running on `http://localhost:8080`
- H2 database initialized

## Test 1: Create Employee
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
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
    "dataSource": "HR_EXCEL",
    "createdBy": "admin"
  }'
```

## Test 2: Get All Employees
```bash
curl -X GET http://localhost:8080/api/employees
```

## Test 3: Get Employee by Number
```bash
curl -X GET http://localhost:8080/api/employees/EMP001
```

## Test 4: Get Active Employees
```bash
curl -X GET http://localhost:8080/api/employees/active
```

## Test 5: Search Employees by Name
```bash
curl -X GET "http://localhost:8080/api/employees/search?name=John"
```

## Test 6: Update Employee
```bash
curl -X PUT http://localhost:8080/api/employees/EMP001 \
  -H "Content-Type: application/json" \
  -d '{
    "employeeName": "John Doe Updated",
    "designation": "Lead Engineer",
    "grade": "E4",
    "department": "Engineering",
    "category": "Executive",
    "status": "ACTIVE",
    "dateOfJoining": "2020-01-15",
    "email": "john.doe@sail.com",
    "phone": "9876543210",
    "location": "Bhilai",
    "updatedBy": "admin"
  }'
```

## Test 7: Delete Employee (Soft Delete)
```bash
curl -X DELETE "http://localhost:8080/api/employees/EMP001?deletedBy=admin"
```

## Test 8: Create Duplicate Employee (Should Fail)
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "employeeNumber": "EMP001",
    "employeeName": "Jane Doe",
    "designation": "Engineer",
    "grade": "E2",
    "department": "Engineering",
    "category": "Executive",
    "status": "ACTIVE",
    "dateOfJoining": "2021-03-01",
    "email": "jane.doe@sail.com",
    "phone": "9876543211",
    "location": "Bhilai",
    "dataSource": "HR_EXCEL",
    "createdBy": "admin"
  }'
```

## Expected Results

### Test 1 (Create):
- Status: 201 Created
- Response contains employee data with generated ID
- `isLegacyRecord` should be `false`
- `dataSource` should be `HR_EXCEL`

### Test 2 (Get All):
- Status: 200 OK
- Response contains array of employees

### Test 3 (Get by Number):
- Status: 200 OK
- Response contains employee EMP001

### Test 4 (Get Active):
- Status: 200 OK
- Response contains only ACTIVE employees

### Test 5 (Search):
- Status: 200 OK
- Response contains employees matching "John"

### Test 6 (Update):
- Status: 200 OK
- Response contains updated employee data
- `updatedAt` should be newer than `createdAt`

### Test 7 (Delete):
- Status: 204 No Content
- Employee status should be set to INACTIVE

### Test 8 (Duplicate):
- Status: 400 Bad Request or 500 Internal Server Error
- Error message: "Employee with number EMP001 already exists"
