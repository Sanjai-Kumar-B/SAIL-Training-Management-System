
import sqlite3
import os

# Database path
# Based on existing structure, sail.db seems to be in the backend root or database folder suitable for connection.
# Let's import DB_PATH from database module instead of hardcoding to ensure consistency.
import sys
sys.path.append(os.path.dirname(__file__))
from database import DB_PATH


def migrate():
    """Add Email column to ProgrammeFaculty table"""
    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()
    
    try:
        # Check if column already exists
        cursor.execute("PRAGMA table_info(ProgrammeFaculty)")
        columns = [info[1] for info in cursor.fetchall()]
        
        if 'Email' not in columns:
            cursor.execute('ALTER TABLE ProgrammeFaculty ADD COLUMN Email TEXT')
            print("Added Email column to ProgrammeFaculty table")
        else:
            print("Email column already exists")
            
        conn.commit()
        
    except sqlite3.Error as e:
        print(f"Error during migration: {e}")
        conn.rollback()
        raise
    finally:
        conn.close()

if __name__ == '__main__':
    print("Running migration: Add Email to ProgrammeFaculty")
    print("=" * 60)
    migrate()
    print("=" * 60)
    print("Migration completed successfully!")
