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
        # Check if Status column already exists
        cursor.execute("PRAGMA table_info(Employees)")
        columns = [column[1] for column in cursor.fetchall()]
        
        if 'Status' not in columns:
            print("Adding Status column to Employees table...")
            cursor.execute("ALTER TABLE Employees ADD COLUMN Status TEXT DEFAULT 'Active'")
            conn.commit()
            print("Migration successful.")
        else:
            print("Status column already exists.")

    except Exception as e:
        print(f"Error during migration: {e}")
        conn.rollback()
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
