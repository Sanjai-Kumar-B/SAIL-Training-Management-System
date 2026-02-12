import sqlite3
import os
from database import get_db_connection

# --- Employee Models ---
def get_all_employees():
    conn = get_db_connection()
    employees = conn.execute('SELECT * FROM Employees ORDER BY FullName').fetchall()
    conn.close()
    return [dict(ix) for ix in employees]

def get_employee(emp_id):
    conn = get_db_connection()
    emp = conn.execute('SELECT * FROM Employees WHERE EmployeeID = ?', (emp_id,)).fetchone()
    conn.close()
    return dict(emp) if emp else None

def create_employee(data):
    conn = get_db_connection()
    try:
        def to_up(val):
            if isinstance(val, str):
                return val.strip().upper()
            return val

        conn.execute('''
            INSERT INTO Employees (EmployeeNumber, FullName, Gender, Designation, IsExecutive, Category, DateOfJoining, Department, Status, Staff, Grade)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ''', (
            to_up(data.get('EmployeeNumber')),
            to_up(data['FullName']),
            to_up(data.get('Gender')),
            to_up(data.get('Designation')),
            data['IsExecutive'],
            to_up(data.get('Category')),
            data['DateOfJoining'],
            to_up(data['Department']),
            to_up(data.get('Status', 'ACTIVE')),
            to_up(data.get('Staff', 'WORK')),
            to_up(data.get('Grade'))
        ))
        conn.commit()
    except sqlite3.IntegrityError as e:
        conn.close()
        raise e
    conn.close()

# --- Training Programme Models ---
def get_all_programmes():
    conn = get_db_connection()
    progs = conn.execute('SELECT * FROM TrainingProgrammes ORDER BY ProgrammeTitle').fetchall()
    conn.close()
    return [dict(ix) for ix in progs]

def update_programme(prog_id, data):
    conn = get_db_connection()
    cursor = conn.cursor()
    
    try:
        def to_up(val):
            if isinstance(val, str):
                return val.strip().upper()
            return val

        cursor.execute('''
            UPDATE TrainingProgrammes SET
                ProgrammeTitle = ?, Code = ?, Description = ?, DurationDays = ?,
                MainHead = ?, SubHead = ?, State = ?, TrainingDate = ?, EndDate = ?,
                Location = ?, ModeOfTarget = ?, MTICode = ?, Subject = ?, ManDays = ?,
                OrganizerName = ?, OrganizerMobile = ?, OrganizerEmail = ?, Confirm = ?, Country = ?,
                FinancialAmount = ?
            WHERE ProgrammeID = ?
        ''', (
            to_up(data.get('ProgrammeTitle')),
            to_up(data.get('Code')),
            to_up(data.get('Description')),
            data.get('DurationDays'),
            to_up(data.get('MainHead')),
            to_up(data.get('SubHead')),
            to_up(data.get('State')),
            data.get('TrainingDate'),
            data.get('EndDate'),
            to_up(data.get('Location')),
            to_up(data.get('ModeOfTarget')),
            to_up(data.get('MTICode')),
            to_up(data.get('Subject')),
            data.get('ManDays'),
            to_up(data.get('OrganizerName')),
            to_up(data.get('OrganizerMobile')),
            to_up(data.get('OrganizerEmail')),
            to_up(data.get('Confirm')),
            to_up(data.get('Country')),
            data.get('FinancialAmount', 0),
            prog_id
        ))
        conn.commit()
    except Exception as e:
        conn.rollback()
        raise e
    finally:
        conn.close()

def create_programme(data):
    conn = get_db_connection()
    cursor = conn.cursor()
    
    try:
        def to_up(val):
            if isinstance(val, str):
                return val.strip().upper()
            return val

        # Extract the first faculty for legacy fields (backward compatibility)
        faculty_list = data.get('Faculty', [])
        first_faculty = faculty_list[0] if faculty_list else {}
        
        # Prepare legacy values based on first faculty
        faculty_vendor = to_up(first_faculty.get('Vendor', 'INTERNAL'))
        internal_emp_id = to_up(first_faculty.get('InternalEmpID')) if faculty_vendor == 'INTERNAL' else None
        external_name = to_up(first_faculty.get('ExternalName')) if faculty_vendor == 'EXTERNAL' else None
        external_phone = to_up(first_faculty.get('ExternalPhone')) if faculty_vendor == 'EXTERNAL' else None
        external_location = to_up(first_faculty.get('ExternalLocation')) if faculty_vendor == 'EXTERNAL' else None
        faculty_name = to_up(first_faculty.get('FacultyName')) # Additional name field if needed
        faculty_duration = to_up(first_faculty.get('FacultyDuration'))

        cursor.execute('''
            INSERT INTO TrainingProgrammes (
                ProgrammeTitle, Code, Description, DurationDays, MainHead, SubHead, 
                FacultyVendor, ProgramType, State, TrainingDate, EndDate, Location,
                InternalEmpID, ExternalName, ExternalPhone, ExternalLocation,
                ModeOfTarget, MTICode, Subject,
                ManDays, OrganizerName, OrganizerMobile, OrganizerEmail, Confirm,
                FacultyName, FacultyDuration, Country, FinancialAmount
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ''', (
            to_up(data['ProgrammeTitle']),
            to_up(data.get('Code')),
            to_up(data.get('Description')),
            data['DurationDays'],
            to_up(data.get('MainHead')),
            to_up(data.get('SubHead')),
            faculty_vendor,
            to_up(data.get('ProgramType', '')),
            to_up(data.get('State')),
            data.get('TrainingDate'),
            data.get('EndDate'),
            to_up(data.get('Location')),
            internal_emp_id,
            external_name,
            external_phone,
            external_location,
            to_up(data.get('ModeOfTarget')),
            to_up(data.get('MTICode')),
            to_up(data.get('Subject')),
            data.get('ManDays'),
            to_up(data.get('OrganizerName')),
            to_up(data.get('OrganizerMobile')),
            to_up(data.get('OrganizerEmail')),
            to_up(data.get('Confirm')),
            faculty_name,
            faculty_duration,
            to_up(data.get('Country')),
            data.get('FinancialAmount', 0)
        ))
        
        programme_id = cursor.lastrowid
        
        # Insert all faculty members into ProgrammeFaculty table
        for index, faculty in enumerate(faculty_list):
            # Determine name to store based on vendor type
            if to_up(faculty.get('Vendor')) == 'INTERNAL':
                # Using 'FacultyName' from data if available, else InternalEmpID
                f_name = to_up(faculty.get('FacultyName')) or to_up(faculty.get('InternalEmpID'))
            else:
                f_name = to_up(faculty.get('ExternalName'))
                
            cursor.execute('''
                INSERT INTO ProgrammeFaculty (ProgrammeID, FacultyName, FacultyDuration, FacultyOrder, Email)
                VALUES (?, ?, ?, ?, ?)
            ''', (
                programme_id,
                f_name,
                to_up(faculty.get('FacultyDuration', '')),
                index,
                to_up(faculty.get('Email', ''))
            ))
            
        conn.commit()
    except Exception as e:
        conn.rollback()
        raise e
    finally:
        conn.close()

def delete_programme(prog_id):
    conn = get_db_connection()
    try:
        # Delete from all related tables
        conn.execute('DELETE FROM ProgrammeFaculty WHERE ProgrammeID = ?', (prog_id,))
        conn.execute('DELETE FROM ProgrammeParticipants WHERE ProgrammeID = ?', (prog_id,))
        conn.execute('DELETE FROM MonthlyAttendance WHERE ProgrammeID = ?', (prog_id,))
        
        # Find related schedules to delete their participation records
        schedules = conn.execute('SELECT ScheduleID FROM TrainingSchedules WHERE ProgrammeID = ?', (prog_id,)).fetchall()
        for schedule in schedules:
            conn.execute('DELETE FROM TrainingParticipation WHERE ScheduleID = ?', (schedule['ScheduleID'],))
        
        conn.execute('DELETE FROM TrainingSchedules WHERE ProgrammeID = ?', (prog_id,))
        conn.execute('DELETE FROM TrainingProgrammes WHERE ProgrammeID = ?', (prog_id,))
        
        conn.commit()
    except Exception as e:
        conn.rollback()
        raise e
    finally:
        conn.close()

# --- Schedule Models ---
def create_schedule(data):
    conn = get_db_connection()
    conn.execute('''
        INSERT INTO TrainingSchedules (ProgrammeID, StartDate, EndDate, Location)
        VALUES (?, ?, ?, ?)
    ''', (
        data['ProgrammeID'],
        data['StartDate'],
        data['EndDate'],
        data.get('Location')
    ))
    conn.commit()
    conn.close()

def get_schedules_with_details():
    conn = get_db_connection()
    query = '''
        SELECT s.*, p.ProgrammeTitle, p.Code, p.DurationDays, p.MainHead
        FROM TrainingSchedules s
        JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
        ORDER BY s.StartDate DESC
    '''
    schedules = conn.execute(query).fetchall()
    conn.close()
    return [dict(ix) for ix in schedules]

# --- Participation Models ---
def get_participation(schedule_id):
    conn = get_db_connection()
    query = '''
        SELECT p.*, e.FullName, e.EmployeeNumber, e.Department
        FROM TrainingParticipation p
        JOIN Employees e ON p.EmployeeID = e.EmployeeID
        WHERE p.ScheduleID = ?
    '''
    parts = conn.execute(query, (schedule_id,)).fetchall()
    conn.close()
    return [dict(ix) for ix in parts]

def add_participant(schedule_id, employee_id):
    conn = get_db_connection()
    try:
        conn.execute('''
            INSERT INTO TrainingParticipation (ScheduleID, EmployeeID, Status)
            VALUES (?, ?, 'Scheduled')
        ''', (schedule_id, employee_id))
        conn.commit()
    except sqlite3.IntegrityError:
        conn.close()
        raise ValueError("Employee already added to this schedule")
    conn.close()

# --- Faculty Management Models ---
def get_programme_faculty(programme_id):
    """Get all faculty members for a specific programme"""
    conn = get_db_connection()
    faculty = conn.execute('''
        SELECT * FROM ProgrammeFaculty 
        WHERE ProgrammeID = ? 
        ORDER BY FacultyOrder, FacultyID
    ''', (programme_id,)).fetchall()
    conn.close()
    return [dict(f) for f in faculty]

def add_programme_faculty(programme_id, faculty_data):
    """Add a faculty member to a programme"""
    conn = get_db_connection()
    conn.execute('''
        INSERT INTO ProgrammeFaculty (ProgrammeID, FacultyName, FacultyDuration, FacultyOrder, Email)
        VALUES (?, ?, ?, ?, ?)
    ''', (
        programme_id,
        faculty_data['FacultyName'],
        faculty_data.get('FacultyDuration', ''),
        faculty_data.get('FacultyOrder', 0),
        faculty_data.get('Email', '')
    ))
    conn.commit()
    faculty_id = conn.execute('SELECT last_insert_rowid()').fetchone()[0]
    conn.close()
    return faculty_id

def delete_programme_faculty(faculty_id):
    """Delete a faculty member"""
    conn = get_db_connection()
    conn.execute('DELETE FROM ProgrammeFaculty WHERE FacultyID = ?', (faculty_id,))
    conn.commit()
    conn.close()

def update_programme_faculty(faculty_id, faculty_data):
    """Update a faculty member's details"""
    conn = get_db_connection()
    conn.execute('''
        UPDATE ProgrammeFaculty 
        SET FacultyName = ?, FacultyDuration = ?, FacultyOrder = ?, Email = ?
        WHERE FacultyID = ?
    ''', (
        faculty_data['FacultyName'],
        faculty_data.get('FacultyDuration', ''),
        faculty_data.get('FacultyOrder', 0),
        faculty_data.get('Email', ''),
        faculty_id
    ))
    conn.commit()
    conn.close()


# --- Direct Programme Participation Models ---
def get_programme(prog_id):
    conn = get_db_connection()
    prog = conn.execute('SELECT * FROM TrainingProgrammes WHERE ProgrammeID = ?', (prog_id,)).fetchone()
    conn.close()
    if prog:
        prog_dict = dict(prog)
        # Fetch faculty details
        prog_dict['Faculty'] = get_programme_faculty(prog_id)
        return prog_dict
    return None

def get_programme_participants(prog_id):
    conn = get_db_connection()
    query = '''
        SELECT p.*, e.FullName, e.EmployeeNumber, e.Department, e.Designation
        FROM ProgrammeParticipants p
        JOIN Employees e ON p.EmployeeID = e.EmployeeID
        WHERE p.ProgrammeID = ?
        ORDER BY e.EmployeeNumber
    '''
    parts = conn.execute(query, (prog_id,)).fetchall()
    conn.close()
    return [dict(ix) for ix in parts]

def add_programme_participant(prog_id, emp_number):
    conn = get_db_connection()
    try:
        # Find employee first
        emp = conn.execute('SELECT EmployeeID FROM Employees WHERE EmployeeNumber = ?', (emp_number,)).fetchone()
        if not emp:
            raise ValueError(f"Employee with Number {emp_number} not found")
        
        emp_id = emp['EmployeeID']
        
        conn.execute('''
            INSERT INTO ProgrammeParticipants (ProgrammeID, EmployeeID)
            VALUES (?, ?)
        ''', (prog_id, emp_id))
        conn.commit()
        return True
    except sqlite3.IntegrityError:
        conn.close()
        raise ValueError("Employee already added to this program")
    except Exception as e:
        conn.close()
        raise e
    conn.close()

def remove_programme_participant(prog_id, emp_id):
    conn = get_db_connection()
    conn.execute('DELETE FROM ProgrammeParticipants WHERE ProgrammeID = ? AND EmployeeID = ?', (prog_id, emp_id))
    conn.commit()
    conn.close()

def get_dashboard_metrics(start_date=None, end_date=None):
    conn = get_db_connection()
    cursor = conn.cursor()
    try:
        # Base filter for TrainingProgrammes
        prog_filter = ""
        prog_params = []
        if start_date and end_date:
            prog_filter = " WHERE TrainingDate BETWEEN ? AND ?"
            prog_params = [start_date, end_date]
        elif start_date:
            prog_filter = " WHERE TrainingDate >= ?"
            prog_params = [start_date]
        elif end_date:
            prog_filter = " WHERE TrainingDate <= ?"
            prog_params = [end_date]

        # Total Employees (Current Total)
        total_employees = cursor.execute('SELECT COUNT(*) FROM Employees').fetchone()[0]
        
        # Total Events (Programmes)
        total_events = cursor.execute('SELECT COUNT(*) FROM TrainingProgrammes' + prog_filter, prog_params).fetchone()[0]
        
        # Total Financials
        total_financials = cursor.execute('SELECT SUM(FinancialAmount) FROM TrainingProgrammes' + prog_filter, prog_params).fetchone()[0] or 0
        
        # Unique Participants (Across all training types within range)
        # For MonthlyAttendance, we map start_date/end_date to Month/Year if provided
        ma_filter = ""
        ma_params = []
        if start_date and end_date:
            start_y, start_m = map(int, start_date.split('-')[:2])
            end_y, end_m = map(int, end_date.split('-')[:2])
            ma_filter = " WHERE (Year > ? OR (Year = ? AND Month >= ?)) AND (Year < ? OR (Year = ? AND Month <= ?))"
            ma_params = [start_y, start_y, start_m, end_y, end_y, end_m]

        unique_participants_query = f'''
            SELECT COUNT(DISTINCT EmployeeID) FROM (
                SELECT EmployeeID FROM ProgrammeParticipants pp
                JOIN TrainingProgrammes tp ON pp.ProgrammeID = tp.ProgrammeID
                {prog_filter}
                UNION
                SELECT EmployeeID FROM TrainingParticipation tp_part
                JOIN TrainingSchedules ts ON tp_part.ScheduleID = ts.ScheduleID
                JOIN TrainingProgrammes tp ON ts.ProgrammeID = tp.ProgrammeID
                {prog_filter.replace('TrainingDate', 'tp.TrainingDate')}
                UNION
                SELECT EmployeeID FROM MonthlyAttendance
                {ma_filter}
            )
        '''
        
        all_params = prog_params + prog_params + ma_params
        unique_participants = cursor.execute(unique_participants_query, all_params).fetchone()[0]
        
        # QMS/EMS/OHSMS counts
        qms_filter = " WHERE ProgramType = 'QMS'" + prog_filter.replace(" WHERE ", " AND ") if prog_filter else " WHERE ProgramType = 'QMS'"
        ems_filter = " WHERE ProgramType = 'EMS'" + prog_filter.replace(" WHERE ", " AND ") if prog_filter else " WHERE ProgramType = 'EMS'"
        ohsms_filter = " WHERE ProgramType = 'OHSMS'" + prog_filter.replace(" WHERE ", " AND ") if prog_filter else " WHERE ProgramType = 'OHSMS'"
        
        qms_count = cursor.execute("SELECT COUNT(*) FROM TrainingProgrammes" + qms_filter, prog_params).fetchone()[0]
        ems_count = cursor.execute("SELECT COUNT(*) FROM TrainingProgrammes" + ems_filter, prog_params).fetchone()[0]
        ohsms_count = cursor.execute("SELECT COUNT(*) FROM TrainingProgrammes" + ohsms_filter, prog_params).fetchone()[0]

        coverage_percent = (unique_participants / total_employees * 100) if total_employees > 0 else 0
        
        return {
            "totalEmployees": total_employees,
            "totalEvents": total_events,
            "totalFinancials": total_financials,
            "uniqueParticipants": unique_participants,
            "coveragePercent": round(coverage_percent, 2),
            "qmsCount": qms_count,
            "emsCount": ems_count,
            "ohsmsCount": ohsms_count
        }
    except Exception as e:
        raise e
    finally:
        conn.close()

# --- Skill Matrix Models ---

def create_skill_matrix_entry(filename, category):
    conn = get_db_connection()
    import datetime
    conn.execute('''
        INSERT INTO SkillMatrix (FileName, Category, UploadDate, Status)
        VALUES (?, ?, ?, ?)
    ''', (
        filename,
        category,
        datetime.datetime.now().strftime('%Y-%m-%d'),
        'Processed'
    ))
    conn.commit()
    conn.close()

def get_skill_matrix_entries():
    conn = get_db_connection()
    entries = conn.execute('SELECT * FROM SkillMatrix ORDER BY UploadDate DESC').fetchall()
    conn.close()
    return [dict(e) for e in entries]
