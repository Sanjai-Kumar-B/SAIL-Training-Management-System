import sqlite3
import os

DB_PATH = os.path.join('backend', 'sail.db')

def migrate():
    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()
    
    # Check current columns
    cursor.execute("PRAGMA table_info(TrainingProgrammes)")
    columns = [col[1] for col in cursor.fetchall()]
    
    new_columns = [
        ('ManDays', 'INTEGER'),
        ('OrganizerName', 'TEXT'),
        ('OrganizerMobile', 'TEXT'),
        ('OrganizerEmail', 'TEXT')
    ]
    
    for col_name, col_type in new_columns:
        if col_name not in columns:
            print(f"Adding column {col_name}...")
            cursor.execute(f"ALTER TABLE TrainingProgrammes ADD COLUMN {col_name} {col_type}")
        else:
            print(f"Column {col_name} already exists.")
            
    conn.commit()
    conn.close()
    print("Migration complete.")

if __name__ == '__main__':
    migrate()
