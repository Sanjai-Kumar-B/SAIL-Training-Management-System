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
        
        # Rename TrainingCategory to FacultyVendor if it exists
        if 'TrainingCategory' in columns and 'FacultyVendor' not in columns:
            print("Renaming TrainingCategory to FacultyVendor...")
            # SQLite doesn't support RENAME COLUMN in older versions, but 3.25.0+ does.
            # We'll try the RENAME COLUMN first.
            try:
                cursor.execute("ALTER TABLE TrainingProgrammes RENAME COLUMN TrainingCategory TO FacultyVendor")
                print("Column renamed successfully.")
            except sqlite3.OperationalError:
                print("RENAME COLUMN failed, trying legacy migration method...")
                # Legacy method: Create new table, copy data, drop old table, rename new table
                cursor.execute("PRAGMA foreign_keys=OFF")
                
                # Get existing table definition
                cursor.execute("SELECT sql FROM sqlite_master WHERE type='table' AND name='TrainingProgrammes'")
                create_sql = cursor.fetchone()[0]
                
                # Replace column name in SQL
                new_create_sql = create_sql.replace('TrainingCategory', 'FacultyVendor')
                
                cursor.execute("ALTER TABLE TrainingProgrammes RENAME TO TrainingProgrammes_old")
                cursor.execute(new_create_sql)
                
                # Get column list for copy (excluding the renamed one)
                cursor.execute("PRAGMA table_info(TrainingProgrammes_old)")
                old_cols = [c[1] for c in cursor.fetchall()]
                new_cols = [c.replace('TrainingCategory', 'FacultyVendor') for c in old_cols]
                
                cols_str = ", ".join(old_cols)
                new_cols_str = ", ".join(new_cols)
                
                cursor.execute(f"INSERT INTO TrainingProgrammes ({new_cols_str}) SELECT {cols_str} FROM TrainingProgrammes_old")
                cursor.execute("DROP TABLE TrainingProgrammes_old")
                cursor.execute("PRAGMA foreign_keys=ON")
                print("Legacy migration completed.")

        conn.commit()
        print("Migration completed successfully.")

    except Exception as e:
        print(f"Error during migration: {e}")
        conn.rollback()
    finally:
        conn.close()

if __name__ == "__main__":
    migrate()
