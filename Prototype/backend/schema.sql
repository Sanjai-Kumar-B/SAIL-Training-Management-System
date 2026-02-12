-- SQLite Schema
DROP TABLE IF EXISTS TrainingParticipation;
DROP TABLE IF EXISTS TrainingSchedules;
DROP TABLE IF EXISTS TrainingProgrammes;
DROP TABLE IF EXISTS Employees;

CREATE TABLE Employees (
    EmployeeID INTEGER PRIMARY KEY AUTOINCREMENT,
    EmployeeNumber TEXT UNIQUE, -- Added for visual ID
    FullName TEXT NOT NULL,
    Designation TEXT,
    IsExecutive INTEGER NOT NULL DEFAULT 0, -- 0: Non-Exec, 1: Executive
    Category TEXT, -- SC, ST, GENERAL, OBC
    DateOfJoining TEXT, -- YYYY-MM-DD
    Department TEXT,
    Status TEXT DEFAULT 'Active',
    Staff TEXT DEFAULT 'Technical',
    Grade TEXT,
    Gender TEXT,
    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE TrainingProgrammes (
    ProgrammeID INTEGER PRIMARY KEY AUTOINCREMENT,
    ProgrammeTitle TEXT NOT NULL,
    Code TEXT, -- Added for internal training code
    Description TEXT,
    DurationDays INTEGER,
    MainHead TEXT, -- Renamed from TrainingType
    SubHead TEXT, -- Added
    FacultyVendor TEXT, -- Internal, External
    ProgramType TEXT, -- OMS, EMS, OHMS, SAS
    InternalEmpID TEXT, -- Spno
    ExternalName TEXT,
    ExternalPhone TEXT,
    ExternalLocation TEXT,
    State TEXT, -- Added: State name
    TrainingDate TEXT, -- New: Date of training
    EndDate TEXT, -- New: End date of training
    Location TEXT, -- New: Location of training
    ModeOfTarget TEXT, -- New: Mode of target
    MTICode TEXT, -- New: MTI Code
    Subject TEXT, -- New: Subject
    ManDays INTEGER, -- New: Total man days
    OrganizerName TEXT, -- New: Organizer name
    OrganizerMobile TEXT, -- New: Organizer mobile
    OrganizerEmail TEXT, -- New: Organizer email
    Confirm TEXT, -- New: Yes/No
    FacultyName TEXT, -- New: Faculty Name
    FacultyDuration TEXT, -- New: Faculty Duration
    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE TrainingSchedules (
    ScheduleID INTEGER PRIMARY KEY AUTOINCREMENT,
    ProgrammeID INTEGER NOT NULL,
    StartDate TEXT NOT NULL,
    EndDate TEXT NOT NULL,
    Location TEXT,
    FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID)
);

CREATE TABLE TrainingParticipation (
    ParticipationID INTEGER PRIMARY KEY AUTOINCREMENT,
    ScheduleID INTEGER NOT NULL,
    EmployeeID INTEGER NOT NULL,
    Status TEXT DEFAULT 'Completed', -- Completed, Absent
    Mandays INTEGER DEFAULT 0, -- Calculated as DurationDays * 1 usually, but might vary
    FOREIGN KEY (ScheduleID) REFERENCES TrainingSchedules(ScheduleID),
    FOREIGN KEY (EmployeeID) REFERENCES Employees(EmployeeID),
    UNIQUE(ScheduleID, EmployeeID)
);

-- Monthly Attendance Table for tracking training attendance by month
CREATE TABLE MonthlyAttendance (
    AttendanceID INTEGER PRIMARY KEY AUTOINCREMENT,
    Month INTEGER NOT NULL, -- 1-12
    Year INTEGER NOT NULL, -- e.g., 2026
    ProgrammeID INTEGER NOT NULL,
    EmployeeID INTEGER NOT NULL,
    Status TEXT DEFAULT 'Completed', -- Completed, In-Progress, Absent
    Remarks TEXT,
    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID),
    FOREIGN KEY (EmployeeID) REFERENCES Employees(EmployeeID),
    UNIQUE(Month, Year, ProgrammeID, EmployeeID) -- Prevent duplicate entries
);

-- Index for faster monthly queries
CREATE INDEX idx_monthly_attendance ON MonthlyAttendance(Month, Year, ProgrammeID);

-- Participants directly linked to a Programme (for when Programme acts as the Schedule)
CREATE TABLE ProgrammeParticipants (
    ParticipantID INTEGER PRIMARY KEY AUTOINCREMENT,
    ProgrammeID INTEGER NOT NULL,
    EmployeeID INTEGER NOT NULL,
    Status TEXT DEFAULT 'Enrolled',
    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID),
    FOREIGN KEY (EmployeeID) REFERENCES Employees(EmployeeID),
    UNIQUE(ProgrammeID, EmployeeID)
);

CREATE TABLE ProgrammeFaculty (
    FacultyID INTEGER PRIMARY KEY AUTOINCREMENT,
    ProgrammeID INTEGER NOT NULL,
    FacultyName TEXT NOT NULL,
    FacultyDuration TEXT,
    FacultyOrder INTEGER DEFAULT 0,
    Email TEXT,
    FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID) ON DELETE CASCADE
);

