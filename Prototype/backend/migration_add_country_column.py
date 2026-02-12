
import sqlite3
import os
import sys

# Ensure correct path to database
sys.path.append(os.path.dirname(__file__))
from database import DB_PATH

def migrate():
    """Add Country column to TrainingProgrammes table"""
    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()
    
    try:
        # Check if column already exists
        cursor.execute("PRAGMA table_info(TrainingProgrammes)")
        columns = [info[1] for info in cursor.fetchall()]
        
        if 'Country' not in columns:
            cursor.execute('ALTER TABLE TrainingProgrammes ADD COLUMN Country TEXT')
            print("Added Country column to TrainingProgrammes table")
        else:
            print("Country column already exists")
            
        conn.commit()
        
    except sqlite3.Error as e:
        print(f"Error during migration: {e}")
        conn.rollback()
        raise
    finally:
        conn.close()

if __name__ == '__main__':
    print("Running migration: Add Country to TrainingProgrammes")
    print("=" * 60)
    migrate()
    print("=" * 60)
    print("Migration completed successfully!")
