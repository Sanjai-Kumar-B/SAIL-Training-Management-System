import sqlite3
import os

DB_PATH = os.path.join('backend', 'sail.db')

def migrate():
    if not os.path.exists(DB_PATH):
        print(f"Database not found at {DB_PATH}")
        return

    conn = sqlite3.connect(DB_PATH)
    try:
        print("Adding FinancialAmount column to TrainingProgrammes...")
        conn.execute('ALTER TABLE TrainingProgrammes ADD COLUMN FinancialAmount REAL DEFAULT 0.0')
        conn.commit()
        print("Migration successful!")
    except sqlite3.OperationalError as e:
        if "duplicate column name" in str(e).lower():
            print("Column already exists. Skipping.")
        else:
            print(f"Migration failed: {e}")
    except Exception as e:
        print(f"An error occurred: {e}")
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
