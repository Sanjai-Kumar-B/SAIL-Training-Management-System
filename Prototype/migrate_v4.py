import sqlite3
import os

def migrate():
    db_path = os.path.join('backend', 'sail.db')
    if not os.path.exists(db_path):
        db_path = 'sail.db' # Try local if not in backend subfolder
        
    print(f"Connecting to database at: {db_path}")
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()

    try:
        print("Adding 'Confirm' column to 'TrainingProgrammes' table...")
        cursor.execute("ALTER TABLE TrainingProgrammes ADD COLUMN Confirm TEXT")
        print("Column 'Confirm' added successfully.")
    except sqlite3.OperationalError as e:
        if "duplicate column name" in str(e).lower():
            print("Column 'Confirm' already exists.")
        else:
            print(f"Error: {e}")

    conn.commit()
    conn.close()
    print("Migration complete.")

if __name__ == "__main__":
    migrate()
