import sqlite3
import os

DB_PATH = os.path.join('backend', 'sail.db')

def migrate():
    print(f"Connecting to database at {DB_PATH}...")
    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()
    
    try:
        print("Adding 'Gender' column to 'Employees' table...")
        cursor.execute("ALTER TABLE Employees ADD COLUMN Gender TEXT")
        conn.commit()
        print("Migration successful: 'Gender' column added.")
    except sqlite3.OperationalError as e:
        if "duplicate column name" in str(e).lower():
            print("Migration skipped: 'Gender' column already exists.")
        else:
            print(f"Migration failed: {e}")
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
