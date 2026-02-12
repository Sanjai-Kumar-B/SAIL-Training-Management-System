import sqlite3
import os

db_path = os.path.abspath(os.path.join(os.path.dirname(__file__), 'backend', 'sail.db'))
print(f"Checking database at: {db_path}")

if not os.path.exists(db_path):
    print("Database file does not exist!")
else:
    conn = sqlite3.connect(db_path)
    c = conn.cursor()
    c.execute("SELECT name FROM sqlite_master WHERE type='table'")
    tables = c.fetchall()
    print("Tables in database:", [t[0] for t in tables])
    
    for table in tables:
        t_name = table[0]
        c.execute(f"PRAGMA table_info({t_name})")
        cols = [col[1] for col in c.fetchall()]
        print(f"Columns in {t_name}:", cols)
        
    conn.close()
