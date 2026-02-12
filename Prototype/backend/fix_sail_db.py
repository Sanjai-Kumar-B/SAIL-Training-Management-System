import sqlite3
import os

db_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'sail.db')
print(f"Checking DB at: {db_path}")

try:
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()
    
    print("\n--- All Tables ---")
    cursor.execute("SELECT name FROM sqlite_master WHERE type='table'")
    tables = cursor.fetchall()
    table_names = [t[0] for t in tables]
    for t in table_names:
        print(f"- {t}")
        
    # Check needed tables
    missing = []
    for needed in ['ProgrammeParticipants', 'ProgrammeFaculty', 'TrainingProgrammes']:
        if needed not in table_names:
            missing.append(needed)
            
    if missing:
        print(f"\nMISSING TABLES: {missing}")
        
        # Create if missing
        if 'ProgrammeParticipants' in missing:
            print("Creating ProgrammeParticipants...")
            conn.execute('''
                CREATE TABLE ProgrammeParticipants (
                    ParticipantID INTEGER PRIMARY KEY AUTOINCREMENT,
                    ProgrammeID INTEGER NOT NULL,
                    EmployeeID INTEGER NOT NULL,
                    Status TEXT DEFAULT 'Enrolled',
                    CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID),
                    FOREIGN KEY (EmployeeID) REFERENCES Employees(EmployeeID),
                    UNIQUE(ProgrammeID, EmployeeID)
                )
            ''')
            
        if 'ProgrammeFaculty' in missing:
            print("Creating ProgrammeFaculty...")
            conn.execute('''
                CREATE TABLE ProgrammeFaculty (
                    FacultyID INTEGER PRIMARY KEY AUTOINCREMENT,
                    ProgrammeID INTEGER NOT NULL,
                    FacultyName TEXT NOT NULL,
                    FacultyDuration TEXT,
                    FacultyOrder INTEGER DEFAULT 0,
                    Email TEXT,
                    FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID) ON DELETE CASCADE
                )
            ''')
        
        conn.commit()
        print("Tables created.")
        
    conn.close()
except Exception as e:
    print(f"Error: {e}")
