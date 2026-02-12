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
        # Check if Staff and Grade columns already exist
        cursor.execute("PRAGMA table_info(Employees)")
        columns = [column[1] for column in cursor.fetchall()]
        
        if 'Staff' not in columns:
            print("Adding Staff column to Employees table...")
            cursor.execute("ALTER TABLE Employees ADD COLUMN Staff TEXT DEFAULT 'Technical'")
            conn.commit()
            print("Staff column added.")
        else:
            print("Staff column already exists.")

        if 'Grade' not in columns:
            print("Adding Grade column to Employees table...")
            cursor.execute("ALTER TABLE Employees ADD COLUMN Grade TEXT")
            conn.commit()
            print("Grade column added.")
        else:
            print("Grade column already exists.")

        print("Migration successful.")

    except Exception as e:
        print(f"Error during migration: {e}")
        conn.rollback()
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
