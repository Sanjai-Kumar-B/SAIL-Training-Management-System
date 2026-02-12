import sqlite3
import os

DB_PATH = r'c:\Sail\SAIL_Project\backend\sail.db'

def migrate():
    if not os.path.exists(DB_PATH):
        print(f"Database not found at {DB_PATH}")
        return

    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()

    try:
        print("Checking for Category column in TrainingProgrammes...")
        cursor.execute("ALTER TABLE TrainingProgrammes ADD COLUMN Category TEXT")
        print("Added Category column.")
    except sqlite3.OperationalError:
        print("Category column already exists or table not found.")

    try:
        print("Checking for State column in TrainingProgrammes...")
        cursor.execute("ALTER TABLE TrainingProgrammes ADD COLUMN State TEXT")
        print("Added State column.")
    except sqlite3.OperationalError:
        print("State column already exists or table not found.")

    conn.commit()
    conn.close()
    print("Migration complete!")

if __name__ == '__main__':
    migrate()
