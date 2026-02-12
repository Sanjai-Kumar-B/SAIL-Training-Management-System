import sqlite3
import os

def migrate():
    db_path = os.path.abspath(os.path.join(os.path.dirname(__file__), 'backend', 'sail.db'))
    print(f"Connecting to {db_path}")
    conn = sqlite3.connect(db_path)
    c = conn.cursor()
    
    # Check if table exists first
    try:
        cursor = c.execute("SELECT name FROM sqlite_master WHERE type='table' AND name='TrainingProgrammes'")
        if not cursor.fetchone():
            print("Table TrainingProgrammes not found. Something is wrong.")
            return
            
        columns = [row[1] for row in c.execute('PRAGMA table_info(TrainingProgrammes)').fetchall()]
        print('Existing columns:', columns)
        
        if 'TrainingDate' not in columns:
            c.execute('ALTER TABLE TrainingProgrammes ADD COLUMN TrainingDate TEXT')
            print('Added TrainingDate')
            
        if 'Location' not in columns:
            c.execute('ALTER TABLE TrainingProgrammes ADD COLUMN Location TEXT')
            print('Added Location')
            
        conn.commit()
        print('Migration complete')
    except Exception as e:
        print(f"Error: {e}")
    finally:
        conn.close()

if __name__ == '__main__':
    migrate()
