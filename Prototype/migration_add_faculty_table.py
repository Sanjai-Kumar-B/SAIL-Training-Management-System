"""
Migration script to add ProgrammeFaculty table for storing multiple faculty members per program.
This allows programs to have multiple faculty members instead of just one.
"""

import sqlite3
import os

# Database path
DB_PATH = os.path.join(os.path.dirname(__file__), 'backend', 'sail.db')

def migrate():
    """Create the ProgrammeFaculty table"""
    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()
    
    try:
        # Create ProgrammeFaculty table
        cursor.execute('''
            CREATE TABLE IF NOT EXISTS ProgrammeFaculty (
                FacultyID INTEGER PRIMARY KEY AUTOINCREMENT,
                ProgrammeID INTEGER NOT NULL,
                FacultyName TEXT NOT NULL,
                FacultyDuration TEXT,
                FacultyOrder INTEGER DEFAULT 0,
                CreatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (ProgrammeID) REFERENCES TrainingProgrammes(ProgrammeID) ON DELETE CASCADE
            )
        ''')
        
        # Create index for faster queries
        cursor.execute('''
            CREATE INDEX IF NOT EXISTS idx_programme_faculty 
            ON ProgrammeFaculty(ProgrammeID)
        ''')
        
        conn.commit()
        print("Successfully created ProgrammeFaculty table")
        print("Created index on ProgrammeID")
        
    except sqlite3.Error as e:
        print(f"Error during migration: {e}")
        conn.rollback()
        raise
    finally:
        conn.close()

if __name__ == '__main__':
    print("Running migration: Add ProgrammeFaculty table")
    print("=" * 60)
    migrate()
    print("=" * 60)
    print("Migration completed successfully!")
