import sqlite3
import os

def migrate():
    db_path = os.path.join('backend', 'sail.db')
    if not os.path.exists(db_path):
        print(f"Database not found at {db_path}")
        return

    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()

    try:
        # Check current columns
        cursor.execute("PRAGMA table_info(TrainingProgrammes)")
        columns = [column[1] for column in cursor.fetchall()]
        
        # Add TrainingCategory if it doesn't exist
        if 'TrainingCategory' not in columns:
            print("Adding TrainingCategory column...")
            cursor.execute("ALTER TABLE TrainingProgrammes ADD COLUMN TrainingCategory TEXT DEFAULT 'Inhouse'")
            print("TrainingCategory added.")

        # Note: We don't drop columns in SQLite easily without recreating the table. 
        # We will just stop using Faculty and Category in the code.

        conn.commit()
        print("Migration completed successfully.")

    except Exception as e:
        print(f"Error during migration: {e}")
        conn.rollback()
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
