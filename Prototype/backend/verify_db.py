import sqlite3
import os

db_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'database.db')
print(f"Checking DB at: {db_path}")

if not os.path.exists(db_path):
    print("DATABASE FILE NOT FOUND!")
    exit(1)

try:
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()
    
    print("\n--- All Tables ---")
    cursor.execute("SELECT name FROM sqlite_master WHERE type='table'")
    tables = cursor.fetchall()
    table_names = [t[0] for t in tables]
    for t in table_names:
        print(f"- {t}")

    if 'TrainingProgrammes' in table_names:
        print("\n--- TrainingProgrammes Data Sample ---")
        cursor.execute("SELECT ProgrammeID, ProgrammeTitle FROM TrainingProgrammes LIMIT 3")
        rows = cursor.fetchall()
        for r in rows:
            print(r)
    else:
        print("\nCRITICAL: TrainingProgrammes table MISSING!")

    conn.close()
except Exception as e:
    print(f"Error: {e}")
