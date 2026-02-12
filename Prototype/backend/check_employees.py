import sqlite3
import os

db_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'sail.db')
try:
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()
    print("--- Employees Sample ---")
    cursor.execute("SELECT EmployeeID, EmployeeNumber, FullName FROM Employees LIMIT 5")
    rows = cursor.fetchall()
    for r in rows:
        print(r)
    conn.close()
except Exception as e:
    print(f"Error: {e}")
