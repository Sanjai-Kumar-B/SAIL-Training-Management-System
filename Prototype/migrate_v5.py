import sqlite3
import os

def migrate():
    db_path = os.path.join('backend', 'sail.db')
    if not os.path.exists(db_path):
        db_path = 'sail.db'
        
    print(f"Connecting to database at: {db_path}")
    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()

    columns = [
        ('Confirm', 'TEXT'),
        ('FacultyName', 'TEXT'),
        ('FacultyDuration', 'TEXT')
    ]

    for col_name, col_type in columns:
        try:
            print(f"Adding '{col_name}' column...")
            cursor.execute(f"ALTER TABLE TrainingProgrammes ADD COLUMN {col_name} {col_type}")
            print(f"Column '{col_name}' added successfully.")
        except sqlite3.OperationalError as e:
            if "duplicate column name" in str(e).lower():
                print(f"Column '{col_name}' already exists.")
            else:
                print(f"Error adding {col_name}: {e}")

    conn.commit()
    conn.close()
    print("Migration complete.")

if __name__ == "__main__":
    migrate()
