import sqlite3
from typing import Dict, List, Tuple
from database import get_db_connection
from mysql_connector import MySQLConnector

class DatabaseSync:
    """Handles data synchronization between MySQL and SQLite"""
    
    def __init__(self, mysql_connector: MySQLConnector):
        self.mysql_connector = mysql_connector
        self.sync_log = []
    
    def log(self, message: str):
        """Add message to sync log"""
        self.sync_log.append(message)
        print(f"[SYNC] {message}")
    
    def clear_log(self):
        """Clear sync log"""
        self.sync_log = []
    
    def get_log(self) -> List[str]:
        """Get sync log"""
        return self.sync_log
    
    def sync_employees(self) -> Tuple[bool, int, str]:
        """
        Sync employees from MySQL to SQLite
        Returns: (success: bool, count: int, message: str)
        """
        self.log("Starting employee sync...")
        
        # Get data from MySQL
        success, mysql_data, message = self.mysql_connector.get_table_data('Employees')
        if not success:
            self.log(f"Failed to fetch employees from MySQL: {message}")
            return False, 0, message
        
        if not mysql_data:
            self.log("No employees found in MySQL")
            return True, 0, "No employees to sync"
        
        # Insert into SQLite
        conn = get_db_connection()
        cursor = conn.cursor()
        
        synced_count = 0
        skipped_count = 0
        
        for emp in mysql_data:
            try:
                # Check if employee already exists
                existing = cursor.execute(
                    'SELECT EmployeeID FROM Employees WHERE EmployeeNumber = ?',
                    (emp.get('EmployeeNumber'),)
                ).fetchone()
                
                if existing:
                    # Update existing employee
                    cursor.execute('''
                        UPDATE Employees 
                        SET FullName = ?, Designation = ?, IsExecutive = ?, 
                            Category = ?, DateOfJoining = ?, Department = ?
                        WHERE EmployeeNumber = ?
                    ''', (
                        emp.get('FullName'),
                        emp.get('Designation'),
                        emp.get('IsExecutive', 0),
                        emp.get('Category'),
                        emp.get('DateOfJoining'),
                        emp.get('Department'),
                        emp.get('EmployeeNumber')
                    ))
                    synced_count += 1
                else:
                    # Insert new employee
                    cursor.execute('''
                        INSERT INTO Employees 
                        (EmployeeNumber, FullName, Designation, IsExecutive, Category, DateOfJoining, Department)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                    ''', (
                        emp.get('EmployeeNumber'),
                        emp.get('FullName'),
                        emp.get('Designation'),
                        emp.get('IsExecutive', 0),
                        emp.get('Category'),
                        emp.get('DateOfJoining'),
                        emp.get('Department')
                    ))
                    synced_count += 1
                    
            except sqlite3.IntegrityError as e:
                self.log(f"Skipped employee {emp.get('FullName')}: {str(e)}")
                skipped_count += 1
                continue
        
        conn.commit()
        conn.close()
        
        message = f"Synced {synced_count} employees, skipped {skipped_count}"
        self.log(message)
        return True, synced_count, message
    
    def sync_programmes(self) -> Tuple[bool, int, str]:
        """
        Sync training programmes from MySQL to SQLite
        Returns: (success: bool, count: int, message: str)
        """
        self.log("Starting training programmes sync...")
        
        success, mysql_data, message = self.mysql_connector.get_table_data('TrainingProgrammes')
        if not success:
            self.log(f"Failed to fetch programmes from MySQL: {message}")
            return False, 0, message
        
        if not mysql_data:
            self.log("No programmes found in MySQL")
            return True, 0, "No programmes to sync"
        
        conn = get_db_connection()
        cursor = conn.cursor()
        
        synced_count = 0
        skipped_count = 0
        
        for prog in mysql_data:
            try:
                # Check if programme already exists by Code
                existing = cursor.execute(
                    'SELECT ProgrammeID FROM TrainingProgrammes WHERE Code = ?',
                    (prog.get('Code'),)
                ).fetchone()
                
                if existing:
                    # Update existing programme
                    cursor.execute('''
                        UPDATE TrainingProgrammes 
                        SET ProgrammeTitle = ?, Description = ?, DurationDays = ?, 
                            TrainingType = ?, Faculty = ?
                        WHERE Code = ?
                    ''', (
                        prog.get('ProgrammeTitle'),
                        prog.get('Description'),
                        prog.get('DurationDays'),
                        prog.get('TrainingType'),
                        prog.get('Faculty'),
                        prog.get('Code')
                    ))
                    synced_count += 1
                else:
                    # Insert new programme
                    cursor.execute('''
                        INSERT INTO TrainingProgrammes 
                        (ProgrammeTitle, Code, Description, DurationDays, TrainingType, Faculty)
                        VALUES (?, ?, ?, ?, ?, ?)
                    ''', (
                        prog.get('ProgrammeTitle'),
                        prog.get('Code'),
                        prog.get('Description'),
                        prog.get('DurationDays'),
                        prog.get('TrainingType'),
                        prog.get('Faculty')
                    ))
                    synced_count += 1
                    
            except sqlite3.IntegrityError as e:
                self.log(f"Skipped programme {prog.get('ProgrammeTitle')}: {str(e)}")
                skipped_count += 1
                continue
        
        conn.commit()
        conn.close()
        
        message = f"Synced {synced_count} programmes, skipped {skipped_count}"
        self.log(message)
        return True, synced_count, message
    
    def sync_schedules(self) -> Tuple[bool, int, str]:
        """
        Sync training schedules from MySQL to SQLite
        Returns: (success: bool, count: int, message: str)
        """
        self.log("Starting training schedules sync...")
        
        success, mysql_data, message = self.mysql_connector.get_table_data('TrainingSchedules')
        if not success:
            self.log(f"Failed to fetch schedules from MySQL: {message}")
            return False, 0, message
        
        if not mysql_data:
            self.log("No schedules found in MySQL")
            return True, 0, "No schedules to sync"
        
        conn = get_db_connection()
        cursor = conn.cursor()
        
        synced_count = 0
        skipped_count = 0
        
        for schedule in mysql_data:
            try:
                # Map MySQL ProgrammeID to SQLite ProgrammeID
                # This assumes programmes have already been synced
                mysql_prog_id = schedule.get('ProgrammeID')
                
                # For now, we'll use the same ID (this may need adjustment based on your schema)
                cursor.execute('''
                    INSERT OR REPLACE INTO TrainingSchedules 
                    (ProgrammeID, StartDate, EndDate, Location)
                    VALUES (?, ?, ?, ?)
                ''', (
                    mysql_prog_id,
                    schedule.get('StartDate'),
                    schedule.get('EndDate'),
                    schedule.get('Location')
                ))
                synced_count += 1
                    
            except sqlite3.IntegrityError as e:
                self.log(f"Skipped schedule: {str(e)}")
                skipped_count += 1
                continue
        
        conn.commit()
        conn.close()
        
        message = f"Synced {synced_count} schedules, skipped {skipped_count}"
        self.log(message)
        return True, synced_count, message
    
    def sync_participation(self) -> Tuple[bool, int, str]:
        """
        Sync training participation from MySQL to SQLite
        Returns: (success: bool, count: int, message: str)
        """
        self.log("Starting participation sync...")
        
        success, mysql_data, message = self.mysql_connector.get_table_data('TrainingParticipation')
        if not success:
            self.log(f"Failed to fetch participation from MySQL: {message}")
            return False, 0, message
        
        if not mysql_data:
            self.log("No participation records found in MySQL")
            return True, 0, "No participation to sync"
        
        conn = get_db_connection()
        cursor = conn.cursor()
        
        synced_count = 0
        skipped_count = 0
        
        for part in mysql_data:
            try:
                cursor.execute('''
                    INSERT OR REPLACE INTO TrainingParticipation 
                    (ScheduleID, EmployeeID, Status)
                    VALUES (?, ?, ?)
                ''', (
                    part.get('ScheduleID'),
                    part.get('EmployeeID'),
                    part.get('Status', 'Completed')
                ))
                synced_count += 1
                    
            except sqlite3.IntegrityError as e:
                self.log(f"Skipped participation record: {str(e)}")
                skipped_count += 1
                continue
        
        conn.commit()
        conn.close()
        
        message = f"Synced {synced_count} participation records, skipped {skipped_count}"
        self.log(message)
        return True, synced_count, message
    
    def sync_all(self) -> Tuple[bool, Dict, str]:
        """
        Sync all data from MySQL to SQLite
        Returns: (success: bool, stats: Dict, message: str)
        """
        self.clear_log()
        self.log("Starting full database sync...")
        
        stats = {
            'employees': 0,
            'programmes': 0,
            'schedules': 0,
            'participation': 0,
            'errors': []
        }
        
        # Sync in order of dependencies
        success, count, msg = self.sync_employees()
        stats['employees'] = count
        if not success:
            stats['errors'].append(f"Employees: {msg}")
        
        success, count, msg = self.sync_programmes()
        stats['programmes'] = count
        if not success:
            stats['errors'].append(f"Programmes: {msg}")
        
        success, count, msg = self.sync_schedules()
        stats['schedules'] = count
        if not success:
            stats['errors'].append(f"Schedules: {msg}")
        
        success, count, msg = self.sync_participation()
        stats['participation'] = count
        if not success:
            stats['errors'].append(f"Participation: {msg}")
        
        total_synced = sum([stats['employees'], stats['programmes'], 
                           stats['schedules'], stats['participation']])
        
        if stats['errors']:
            message = f"Sync completed with errors. Total records: {total_synced}"
            self.log(message)
            return False, stats, message
        else:
            message = f"Sync completed successfully. Total records: {total_synced}"
            self.log(message)
            return True, stats, message
