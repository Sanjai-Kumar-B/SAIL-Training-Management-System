# PSU Training Management System

A backend-first, domain-driven Java application for managing PSU training programs with strict business rules enforcement.

## Overview

This system manages the complete lifecycle of training programs from creation to completion, with comprehensive tracking of employee participation and training history.

## Technology Stack

- **Java**: 17+
- **Framework**: Spring Boot 3.2.1
- **Database**: H2 (development), PostgreSQL/MySQL (production-ready)
- **Build Tool**: Maven
- **ORM**: Spring Data JPA
- **Validation**: Jakarta Validation

## Architecture

The application follows a **domain-driven design** with five core modules:

### 1. Employee Module (`com.psu.training.employee`)
- **Purpose**: Monthly snapshot-based HR employee data management
- **Key Features**:
  - Tracks employee state at specific months
  - Maintains historical employee data without modification
  - One snapshot per employee per month

### 2. Program Module (`com.psu.training.program`)
- **Purpose**: Training program lifecycle management
- **Key Features**:
  - Strict state machine: CREATED → SCHEDULED → CONDUCTED → CLOSED
  - No backward state transitions
  - State-specific validations

### 3. Attendance Module (`com.psu.training.attendance`)
- **Purpose**: Program attendance entry and tracking
- **Key Features**:
  - Attendance recording only for CONDUCTED programs
  - One attendance record per employee per program
  - Attendance statistics and reporting

### 4. History Module (`com.psu.training.history`)
- **Purpose**: Append-only immutable training history
- **Key Features**:
  - Generated only when program is CLOSED
  - Completely immutable (no updates/deletes)
  - Permanent training completion records

### 5. Audit Module (`com.psu.training.audit`)
- **Purpose**: Comprehensive audit logging
- **Key Features**:
  - Tracks who did what, when
  - Records all state transitions and changes
  - Independent transaction management

## Business Rules

The system enforces critical business rules at the service layer:

1. **Training History is Append-Only**
   - No updates or deletes allowed
   - Generated only for CLOSED programs

2. **Program Lifecycle**
   - States: CREATED → SCHEDULED → CONDUCTED → CLOSED
   - No backward transitions
   - Each transition validated

3. **Attendance Constraints**
   - Can only be recorded when program status is CONDUCTED
   - One record per employee per program

4. **Service Layer Enforcement**
   - All repositories are package-private
   - Business logic enforced in services
   - No direct database access

## Project Structure

```
src/main/java/com/psu/training/
├── TrainingManagementApplication.java
├── common/
│   └── exception/
│       ├── BusinessRuleException.java
│       └── InvalidStateTransitionException.java
├── employee/
│   ├── domain/
│   │   └── Employee.java
│   ├── repository/
│   │   └── EmployeeRepository.java
│   └── service/
│       └── EmployeeService.java
├── program/
│   ├── domain/
│   │   ├── Program.java
│   │   └── ProgramStatus.java
│   ├── repository/
│   │   └── ProgramRepository.java
│   └── service/
│       └── ProgramService.java
├── attendance/
│   ├── domain/
│   │   ├── Attendance.java
│   │   └── AttendanceStatus.java
│   ├── repository/
│   │   └── AttendanceRepository.java
│   └── service/
│       └── AttendanceService.java
├── history/
│   ├── domain/
│   │   └── TrainingHistory.java
│   ├── repository/
│   │   └── TrainingHistoryRepository.java
│   └── service/
│       └── TrainingHistoryService.java
└── audit/
    ├── domain/
    │   ├── AuditLog.java
    │   └── AuditAction.java
    ├── repository/
    │   └── AuditLogRepository.java
    └── service/
        └── AuditService.java
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build the Project
```bash
cd d:\Projects\SAIL_JAVA
mvn clean install
```

### Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access H2 Console
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:trainingdb`
- Username: `sa`
- Password: (leave empty)

## Configuration

Configuration is in `src/main/resources/application.yml`:

- **Database**: H2 in-memory (development)
- **JPA**: Auto-create schema on startup
- **Logging**: DEBUG level for application code

## Next Steps

This is a **backend-first** implementation. Controllers are intentionally excluded. To add REST API:

1. Create controller package for each module
2. Add DTOs for request/response
3. Implement REST endpoints
4. Add API documentation (Swagger/OpenAPI)
5. Add security (Spring Security)

## Key Design Decisions

1. **Package-Private Repositories**: Enforces service layer access
2. **Immutable History**: Uses Lombok `@Getter` only, no setters
3. **State Machine**: Enforced in `ProgramStatus` enum
4. **Audit Propagation**: Uses `REQUIRES_NEW` to persist logs independently
5. **Snapshot Pattern**: Employee data maintains historical accuracy

## License

Internal PSU project - All rights reserved
