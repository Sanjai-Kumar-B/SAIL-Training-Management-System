import pandas as pd
from models import create_employee, create_programme
from database import get_db_connection
import sqlite3

import sqlite3

SAIL_HEADER_MAP = {
    'EMP': 'EmployeeNumber',
    'NAM': 'FullName',
    'DES': 'Designation',
    'DOE': 'DateOfJoining',
    'DEP': 'Department',
    'SEX': 'Gender',
    'SCT': 'Category',
    'GRD': 'Grade',
    'STATUS': 'Status'
}

def map_sail_row(row):
    """Map a row from SAIL standard export to system schema"""
    data = {}
    for sail_key, sys_key in SAIL_HEADER_MAP.items():
        if sail_key in row:
            val = row[sail_key]
            # Special handling for Gender
            if sys_key == 'Gender':
                val = 'Male' if val == 'M' else 'Female' if val == 'F' else val
            # Special handling for Date (if it's a pandas timestamp)
            if sys_key == 'DateOfJoining' and hasattr(val, 'strftime'):
                val = val.strftime('%Y-%m-%d')
            data[sys_key] = val
    
    # Identify IsExecutive from Grade/GDC
    if 'GRD' in row:
        grade = str(row['GRD'])
        data['IsExecutive'] = 1 if grade.startswith('E') else 0
    elif 'GDC' in row:
        gdc = str(row['GDC'])
        data['IsExecutive'] = 1 if gdc.startswith('E') else 0
        
    return data

def import_employees_from_excel(file_path):
    df = pd.read_excel(file_path)
    count = 0
    errors = []
    
    # Check if this is a SAIL standard export
    is_sail_format = 'EMP' in df.columns and 'NAM' in df.columns
    
    for _, row in df.iterrows():
        try:
            if is_sail_format:
                data = map_sail_row(row)
                # Ensure mandatory defaults
                if 'IsExecutive' not in data: data['IsExecutive'] = 0
                if 'Status' not in data or pd.isna(data['Status']): data['Status'] = 'Active'
                if 'Staff' not in data: data['Staff'] = 'Works'
            else:
                data = {
                    'EmployeeNumber': str(row.get('EmployeeNumber')),
                'FullName': row.get('FullName'),
                'Gender': row.get('Gender'),
                'Designation': row.get('Designation'),
                'IsExecutive': int(row.get('IsExecutive', 0)),
                'Category': row.get('Category'),
                'DateOfJoining': str(row.get('DateOfJoining')),
                'Department': row.get('Department'),
                'Status': row.get('Status', 'Active'),
                'Staff': row.get('Staff', 'Works'),
                'Grade': row.get('Grade')
            }
            create_employee(data)
            count += 1
        except Exception as e:
            errors.append(f"Row {count + 1}: {str(e)}")
            
    return count, errors

def import_programmes_from_excel(file_path):
    df = pd.read_excel(file_path)
    count = 0
    errors = []
    
    for _, row in df.iterrows():
        try:
            data = {
                'ProgrammeTitle': row.get('ProgrammeTitle'),
                'Code': row.get('Code', 'Inhouse'),
                'Description': row.get('Description', ''),
                'DurationDays': float(row.get('DurationDays', 1)),
                'MainHead': row.get('MainHead'),
                'SubHead': row.get('SubHead', ''),
                'Category': row.get('Category', ''),
                'TrainingDate': str(row.get('TrainingDate', '')),
                'EndDate': str(row.get('EndDate', '')),
                'Location': row.get('Location', ''),
                'ModeOfTarget': row.get('ModeOfTarget', 'Physical'),
                'Subject': row.get('Subject', ''),
                'ProgramType': row.get('ProgramType', ''),
                'Faculty': [] # Faculty details would need a more complex structure or separate sheet
            }
            create_programme(data)
            count += 1
        except Exception as e:
            errors.append(f"Row {count + 1}: {str(e)}")
            
    return count, errors

def import_schedules_from_excel(file_path):
    df = pd.read_excel(file_path)
    count = 0
    errors = []
    
    conn = get_db_connection()
    cursor = conn.cursor()
    
    for _, row in df.iterrows():
        try:
            # Find ProgrammeID by title
            prog_title = row.get('ProgrammeTitle')
            prog = cursor.execute('SELECT ProgrammeID FROM TrainingProgrammes WHERE ProgrammeTitle = ?', (prog_title,)).fetchone()
            
            if not prog:
                raise ValueError(f"Programme '{prog_title}' not found")
                
            data = {
                'ProgrammeID': prog['ProgrammeID'],
                'StartDate': str(row.get('StartDate')),
                'EndDate': str(row.get('EndDate')),
                'Location': row.get('Location', '')
            }
            
            from models import create_schedule
            create_schedule(data)
            count += 1
        except Exception as e:
            errors.append(f"Row {count + 1}: {str(e)}")
            
    conn.close()
    return count, errors

def import_participation_from_excel(file_path):
    df = pd.read_excel(file_path)
    count = 0
    errors = []
    
    conn = get_db_connection()
    cursor = conn.cursor()
    
    for _, row in df.iterrows():
        try:
            # Find ProgrammeID by title
            prog_title = row.get('ProgrammeTitle')
            prog = cursor.execute('SELECT ProgrammeID FROM TrainingProgrammes WHERE ProgrammeTitle = ?', (prog_title,)).fetchone()
            
            if not prog:
                raise ValueError(f"Programme '{prog_title}' not found")
            
            # Find EmployeeID by Number
            emp_number = str(row.get('EmployeeNumber'))
            emp = cursor.execute('SELECT EmployeeID FROM Employees WHERE EmployeeNumber = ?', (emp_number,)).fetchone()
            
            if not emp:
                raise ValueError(f"Employee '{emp_number}' not found")
            
            from models import add_programme_participant
            add_programme_participant(prog['ProgrammeID'], emp_number)
            count += 1
        except Exception as e:
            errors.append(f"Row {count + 1}: {str(e)}")
            
    conn.close()
    return count, errors
