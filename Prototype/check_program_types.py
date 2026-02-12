import sqlite3
import os

DB_PATH = os.path.join('backend', 'sail.db')

def check_data():
    if not os.path.exists(DB_PATH):
        print(f"Database not found at {DB_PATH}")
        return

    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    
    print("Checking TrainingProgrammes Table...")
    try:
        rows = conn.execute('SELECT ProgramType, COUNT(*) as count FROM TrainingProgrammes GROUP BY ProgramType').fetchall()
        for row in rows:
            print(f"ProgramType: {row['ProgramType'] or 'None'}, Count: {row['count']}")
    except Exception as e:
        print(f"Error: {e}")
    finally:
        conn.close()

if __name__ == "__main__":
    check_data()
