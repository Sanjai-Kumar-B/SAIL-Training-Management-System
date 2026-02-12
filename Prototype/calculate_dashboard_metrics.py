import sqlite3
import os

DB_PATH = os.path.join('backend', 'sail.db')

def get_stats():
    if not os.path.exists(DB_PATH):
        return {"error": "DB not found"}
    
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cursor = conn.cursor()
    
    try:
        # Total Employees
        total_employees = cursor.execute('SELECT COUNT(*) FROM Employees').fetchone()[0]
        
        # Unique Participants (Across all training types)
        # Combined from ProgrammeParticipants and TrainingParticipation (legacy)
        unique_participants = cursor.execute('''
            SELECT COUNT(DISTINCT EmployeeID) FROM (
                SELECT EmployeeID FROM ProgrammeParticipants
                UNION
                SELECT EmployeeID FROM TrainingParticipation
                UNION
                SELECT EmployeeID FROM MonthlyAttendance
            )
        ''').fetchone()[0]
        
        # Total Events (Programmes)
        total_events = cursor.execute('SELECT COUNT(*) FROM TrainingProgrammes').fetchone()[0]
        
        return {
            "total_employees": total_employees,
            "unique_participants": unique_participants,
            "total_events": total_events
        }
    except Exception as e:
        return {"error": str(e)}
    finally:
        conn.close()

if __name__ == "__main__":
    print(get_stats())
