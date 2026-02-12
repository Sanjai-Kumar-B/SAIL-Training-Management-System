import sqlite3
import os

def migrate():
    db_path = os.path.join('backend', 'sail.db')
    if not os.path.exists(db_path):
        print(f"Database not found at {db_path}")
        return

    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()

    try:
        # Check current columns
        cursor.execute("PRAGMA table_info(TrainingProgrammes)")
        columns = [column[1] for column in cursor.fetchall()]
        
        new_cols = [
            ('InternalEmpID', 'TEXT'),
            ('ExternalName', 'TEXT'),
            ('ExternalPhone', 'TEXT'),
            ('ExternalLocation', 'TEXT')
        ]

        for col_name, col_type in new_cols:
            if col_name not in columns:
                print(f"Adding {col_name} column...")
                cursor.execute(f"ALTER TABLE TrainingProgrammes ADD COLUMN {col_name} {col_type}")
                print(f"{col_name} column added.")
            else:
                print(f"{col_name} column already exists.")

        conn.commit()
        print("Migration completed successfully.")

    except Exception as e:
        print(f"Error during migration: {e}")
        conn.rollback()
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
