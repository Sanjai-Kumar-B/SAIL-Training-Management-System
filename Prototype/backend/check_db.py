import sqlite3

try:
    conn = sqlite3.connect('C:/Sail/SAIL_Project/backend/database.db')
    cursor = conn.cursor()
    
    print("--- Tables ---")
    cursor.execute("SELECT name FROM sqlite_master WHERE type='table'")
    tables = cursor.fetchall()
    for t in tables:
        print(t[0])
        
    print("\n--- ProgrammeParticipants Columns ---")
    try:
        cursor.execute("PRAGMA table_info(ProgrammeParticipants)")
        cols = cursor.fetchall()
        for c in cols:
            print(c)
    except Exception as e:
        print(e)

    print("\n--- ProgrammeFaculty Columns ---")
    try:
        cursor.execute("PRAGMA table_info(ProgrammeFaculty)")
        cols = cursor.fetchall()
        for c in cols:
            print(c)
    except Exception as e:
        print(e)
        
    conn.close()
except Exception as e:
    print(e)
