import sqlite3
from typing import List, Dict, Optional, Tuple
from database import get_db_connection

# --- Monthly Attendance Models ---

def get_monthly_attendance(month: int, year: int, programme_id: Optional[int] = None) -> List[Dict]:
    """
    Get monthly attendance records for a specific month/year
    Optionally filter by programme_id
    """
    conn = get_db_connection()
    
    if programme_id:
        query = '''
            SELECT ma.*, e.EmployeeNumber, e.FullName, e.Department, e.Designation,
                   e.IsExecutive, e.Category, p.ProgrammeTitle, p.Code, p.DurationDays
            FROM MonthlyAttendance ma
            JOIN Employees e ON ma.EmployeeID = e.EmployeeID
            JOIN TrainingProgrammes p ON ma.ProgrammeID = p.ProgrammeID
            WHERE ma.Month = ? AND ma.Year = ? AND ma.ProgrammeID = ?
            ORDER BY e.FullName
        '''
        attendance = conn.execute(query, (month, year, programme_id)).fetchall()
    else:
        query = '''
            SELECT ma.*, e.EmployeeNumber, e.FullName, e.Department, e.Designation,
                   e.IsExecutive, e.Category, p.ProgrammeTitle, p.Code, p.DurationDays
            FROM MonthlyAttendance ma
            JOIN Employees e ON ma.EmployeeID = e.EmployeeID
            JOIN TrainingProgrammes p ON ma.ProgrammeID = p.ProgrammeID
            WHERE ma.Month = ? AND ma.Year = ?
            ORDER BY p.ProgrammeTitle, e.FullName
        '''
        attendance = conn.execute(query, (month, year)).fetchall()
    
    conn.close()
    return [dict(row) for row in attendance]


def add_monthly_attendance(month: int, year: int, programme_id: int, employee_ids: List[int]) -> Tuple[int, List[str]]:
    """
    Add multiple employees to monthly attendance
    Returns: (success_count, error_messages)
    """
    conn = get_db_connection()
    success_count = 0
    errors = []
    
    for emp_id in employee_ids:
        try:
            conn.execute('''
                INSERT INTO MonthlyAttendance (Month, Year, ProgrammeID, EmployeeID, Status)
                VALUES (?, ?, ?, ?, 'Completed')
            ''', (month, year, programme_id, emp_id))
            success_count += 1
        except sqlite3.IntegrityError as e:
            # Employee already added for this month/program
            errors.append(f"Employee ID {emp_id}: Already added")
        except Exception as e:
            errors.append(f"Employee ID {emp_id}: {str(e)}")
    
    conn.commit()
    conn.close()
    return success_count, errors


def update_attendance_status(attendance_id: int, status: str, remarks: Optional[str] = None) -> bool:
    """
    Update attendance status and remarks
    """
    conn = get_db_connection()
    
    try:
        if remarks:
            conn.execute('''
                UPDATE MonthlyAttendance
                SET Status = ?, Remarks = ?
                WHERE AttendanceID = ?
            ''', (status, remarks, attendance_id))
        else:
            conn.execute('''
                UPDATE MonthlyAttendance
                SET Status = ?
                WHERE AttendanceID = ?
            ''', (status, attendance_id))
        
        conn.commit()
        conn.close()
        return True
    except Exception as e:
        conn.close()
        print(f"Error updating attendance: {e}")
        return False


def delete_attendance(attendance_id: int) -> bool:
    """
    Delete an attendance record
    """
    conn = get_db_connection()
    
    try:
        conn.execute('DELETE FROM MonthlyAttendance WHERE AttendanceID = ?', (attendance_id,))
        conn.commit()
        conn.close()
        return True
    except Exception as e:
        conn.close()
        print(f"Error deleting attendance: {e}")
        return False


def get_monthly_report(month: int, year: int) -> Dict:
    """
    Generate comprehensive monthly report
    """
    conn = get_db_connection()
    
    # Program-wise breakdown
    program_query = '''
        SELECT 
            p.ProgrammeID,
            p.ProgrammeTitle,
            p.Code,
            p.DurationDays,
            p.TrainingType,
            COUNT(ma.EmployeeID) as TotalEmployees,
            SUM(CASE WHEN e.IsExecutive = 1 THEN 1 ELSE 0 END) as ExecutiveCount,
            SUM(CASE WHEN e.IsExecutive = 0 THEN 1 ELSE 0 END) as NonExecutiveCount,
            SUM(CASE WHEN e.Category IN ('SC', 'ST') THEN 1 ELSE 0 END) as SCSTCount,
            SUM(CASE WHEN ma.Status = 'Completed' THEN 1 ELSE 0 END) as CompletedCount,
            SUM(CASE WHEN ma.Status = 'In-Progress' THEN 1 ELSE 0 END) as InProgressCount,
            SUM(CASE WHEN ma.Status = 'Absent' THEN 1 ELSE 0 END) as AbsentCount
        FROM MonthlyAttendance ma
        JOIN TrainingProgrammes p ON ma.ProgrammeID = p.ProgrammeID
        JOIN Employees e ON ma.EmployeeID = e.EmployeeID
        WHERE ma.Month = ? AND ma.Year = ?
        GROUP BY p.ProgrammeID
        ORDER BY p.ProgrammeTitle
    '''
    programs = conn.execute(program_query, (month, year)).fetchall()
    
    # Employee-wise breakdown
    employee_query = '''
        SELECT 
            e.EmployeeID,
            e.EmployeeNumber,
            e.FullName,
            e.Department,
            e.Designation,
            e.IsExecutive,
            e.Category,
            COUNT(ma.ProgrammeID) as ProgramsAttended,
            GROUP_CONCAT(p.ProgrammeTitle, ', ') as ProgramNames,
            SUM(p.DurationDays) as TotalTrainingDays
        FROM MonthlyAttendance ma
        JOIN Employees e ON ma.EmployeeID = e.EmployeeID
        JOIN TrainingProgrammes p ON ma.ProgrammeID = p.ProgrammeID
        WHERE ma.Month = ? AND ma.Year = ? AND ma.Status = 'Completed'
        GROUP BY e.EmployeeID
        ORDER BY e.FullName
    '''
    employees = conn.execute(employee_query, (month, year)).fetchall()
    
    # Summary statistics
    summary_query = '''
        SELECT 
            COUNT(DISTINCT ma.ProgrammeID) as TotalPrograms,
            COUNT(DISTINCT ma.EmployeeID) as TotalEmployees,
            COUNT(*) as TotalAttendanceRecords,
            SUM(CASE WHEN ma.Status = 'Completed' THEN 1 ELSE 0 END) as CompletedCount,
            SUM(CASE WHEN e.IsExecutive = 1 THEN 1 ELSE 0 END) as ExecutiveCount,
            SUM(CASE WHEN e.IsExecutive = 0 THEN 1 ELSE 0 END) as NonExecutiveCount,
            SUM(CASE WHEN e.Category IN ('SC', 'ST') THEN 1 ELSE 0 END) as SCSTCount
        FROM MonthlyAttendance ma
        JOIN Employees e ON ma.EmployeeID = e.EmployeeID
        WHERE ma.Month = ? AND ma.Year = ?
    '''
    summary = conn.execute(summary_query, (month, year)).fetchone()
    
    # Department-wise breakdown
    dept_query = '''
        SELECT 
            e.Department,
            COUNT(DISTINCT ma.EmployeeID) as EmployeeCount,
            COUNT(DISTINCT ma.ProgrammeID) as ProgramCount
        FROM MonthlyAttendance ma
        JOIN Employees e ON ma.EmployeeID = e.EmployeeID
        WHERE ma.Month = ? AND ma.Year = ?
        GROUP BY e.Department
        ORDER BY EmployeeCount DESC
    '''
    departments = conn.execute(dept_query, (month, year)).fetchall()
    
    conn.close()
    
    return {
        'month': month,
        'year': year,
        'summary': dict(summary) if summary else {},
        'programs': [dict(row) for row in programs],
        'employees': [dict(row) for row in employees],
        'departments': [dict(row) for row in departments]
    }


def get_monthly_summary(month: int, year: int) -> Dict:
    """
    Get summary statistics for a month
    """
    conn = get_db_connection()
    
    query = '''
        SELECT 
            COUNT(DISTINCT ma.ProgrammeID) as TotalPrograms,
            COUNT(DISTINCT ma.EmployeeID) as TotalEmployees,
            COUNT(*) as TotalRecords,
            SUM(CASE WHEN ma.Status = 'Completed' THEN 1 ELSE 0 END) as Completed,
            SUM(CASE WHEN ma.Status = 'In-Progress' THEN 1 ELSE 0 END) as InProgress,
            SUM(CASE WHEN ma.Status = 'Absent' THEN 1 ELSE 0 END) as Absent,
            SUM(CASE WHEN e.IsExecutive = 1 THEN 1 ELSE 0 END) as Executive,
            SUM(CASE WHEN e.IsExecutive = 0 THEN 1 ELSE 0 END) as NonExecutive,
            SUM(CASE WHEN e.Category IN ('SC', 'ST') THEN 1 ELSE 0 END) as SCST
        FROM MonthlyAttendance ma
        JOIN Employees e ON ma.EmployeeID = e.EmployeeID
        WHERE ma.Month = ? AND ma.Year = ?
    '''
    
    result = conn.execute(query, (month, year)).fetchone()
    conn.close()
    
    return dict(result) if result else {}


def get_employees_not_in_attendance(month: int, year: int, programme_id: int) -> List[Dict]:
    """
    Get list of employees NOT already added to a specific program for the month
    Useful for showing available employees to add
    """
    conn = get_db_connection()
    
    query = '''
        SELECT e.EmployeeID, e.EmployeeNumber, e.FullName, e.Department, e.Designation
        FROM Employees e
        WHERE e.EmployeeID NOT IN (
            SELECT EmployeeID 
            FROM MonthlyAttendance 
            WHERE Month = ? AND Year = ? AND ProgrammeID = ?
        )
        ORDER BY e.FullName
    '''
    
    employees = conn.execute(query, (month, year, programme_id)).fetchall()
    conn.close()
    
    return [dict(row) for row in employees]
