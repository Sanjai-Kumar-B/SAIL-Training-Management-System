import sqlite3
import os

def update_data():
    db_path = os.path.join('backend', 'sail.db')
    if not os.path.exists(db_path):
        print(f"Database not found at {db_path}")
        return

    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()

    try:
        print("Updating Staff values: Technical -> Work, Non-Technical -> Non-Work...")
        cursor.execute("UPDATE Employees SET Staff = 'Work' WHERE Staff = 'Technical'")
        cursor.execute("UPDATE Employees SET Staff = 'Non-Work' WHERE Staff = 'Non-Technical'")
        conn.commit()
        print("Data update successful.")

    except Exception as e:
        print(f"Error during update: {e}")
        conn.rollback()
    finally:
        conn.close()

if __name__ == "__main__":
    update_data()
