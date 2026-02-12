-- Database Schema for Training Management System

-- 1. Employees Table
CREATE TABLE Employees (
    EmployeeID INT PRIMARY KEY IDENTITY(1,1),
    FullName VARCHAR(100) NOT NULL,
    Designation VARCHAR(50),
    IsExecutive BIT NOT NULL DEFAULT 0, -- 0 for Non-Executive, 1 for Executive
    Category VARCHAR(10), -- 'SC', 'ST', 'OBC', 'GEN', etc.
    DateOfJoining DATE NOT NULL,
    Department VARCHAR(50),
    CreatedAt DATETIME DEFAULT GETDATE()
);

-- 2. TrainingProgrammes Table
CREATE TABLE TrainingProgrammes (
    ProgrammeID INT PRIMARY KEY IDENTITY(1,1),
    ProgrammeTitle VARCHAR(150) NOT NULL,
    Description TEXT,
    DurationDays INT NOT NULL CHECK (DurationDays > 0),
    CreatedAt DATETIME DEFAULT GETDATE()
);

-- 3. TrainingSchedules Table
CREATE TABLE TrainingSchedules (
    ScheduleID INT PRIMARY KEY IDENTITY(1,1),
    ProgrammeID INT NOT NULL,
    StartDate DATE NOT NULL,
    EndDate DATE NOT NULL,
    Location VARCHAR(100),
    CreatedAt DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID)
);

-- 4. TrainingParticipation Table
CREATE TABLE TrainingParticipation (
    ParticipationID INT PRIMARY KEY IDENTITY(1,1),
    ScheduleID INT NOT NULL,
    EmployeeID INT NOT NULL,
    Status VARCHAR(20) DEFAULT 'Completed', -- 'Completed', 'Absent', 'In-Progress'
    CreatedAt DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (ScheduleID) REFERENCES TrainingSchedules(ScheduleID),
    FOREIGN KEY (EmployeeID) REFERENCES Employees(EmployeeID),
    CONSTRAINT UQ_Participation UNIQUE (ScheduleID, EmployeeID) -- Prevent duplicate entries for same schedule
);

-- Indexes for frequent reporting queries
CREATE INDEX IDX_Employees_IsExecutive ON Employees(IsExecutive);
CREATE INDEX IDX_Employees_Category ON Employees(Category);
CREATE INDEX IDX_TrainingSchedules_StartDate ON TrainingSchedules(StartDate);
