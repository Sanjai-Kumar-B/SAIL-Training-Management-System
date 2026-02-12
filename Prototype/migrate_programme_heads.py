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
        
        # Rename TrainingType to MainHead if it exists and MainHead doesn't
        if 'TrainingType' in columns and 'MainHead' not in columns:
            print("Renaming TrainingType to MainHead...")
            # SQLite 3.25.0+ supports RENAME COLUMN
            try:
                cursor.execute("ALTER TABLE TrainingProgrammes RENAME COLUMN TrainingType TO MainHead")
                print("Rename successful.")
            except sqlite3.OperationalError:
                print("RENAME COLUMN not supported, using alternative method...")
                # Alternative: Add new column, copy data, (optionally) drop old if supported or just leave it
                cursor.execute("ALTER TABLE TrainingProgrammes ADD COLUMN MainHead TEXT")
                cursor.execute("UPDATE TrainingProgrammes SET MainHead = TrainingType")
                print("MainHead added and data migrated from TrainingType.")

        # Add SubHead if it doesn't exist
        if 'SubHead' not in columns:
            print("Adding SubHead column...")
            cursor.execute("ALTER TABLE TrainingProgrammes ADD COLUMN SubHead TEXT")
            print("SubHead added.")

        conn.commit()
        print("Migration completed successfully.")

    except Exception as e:
        print(f"Error during migration: {e}")
        conn.rollback()
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
