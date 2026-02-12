"""
Audit Trail System
Tracks all data changes for compliance and security
"""

import sqlite3
from datetime import datetime
from database import get_db_connection
from functools import wraps
from flask import request
import json

def init_audit_tables():
    """Initialize audit trail database tables"""
    conn = get_db_connection()
    
    # Audit log table
    conn.execute('''
        CREATE TABLE IF NOT EXISTS AuditLog (
            AuditID INTEGER PRIMARY KEY AUTOINCREMENT,
            UserID INTEGER,
            Username TEXT,
            Action TEXT NOT NULL,
            TableName TEXT NOT NULL,
            RecordID INTEGER,
            OldValue TEXT,
            NewValue TEXT,
            IPAddress TEXT,
            UserAgent TEXT,
            Timestamp TEXT DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (UserID) REFERENCES Users(UserID)
        )
    ''')
    
    # Index for faster queries
    conn.execute('''
        CREATE INDEX IF NOT EXISTS idx_audit_timestamp 
        ON AuditLog(Timestamp DESC)
    ''')
    
    conn.execute('''
        CREATE INDEX IF NOT EXISTS idx_audit_user 
        ON AuditLog(UserID)
    ''')
    
    conn.execute('''
        CREATE INDEX IF NOT EXISTS idx_audit_table 
        ON AuditLog(TableName)
    ''')
    
    conn.commit()
    conn.close()

def log_audit(user_id, username, action, table_name, record_id=None, 
              old_value=None, new_value=None, ip_address=None, user_agent=None):
    """
    Log an audit trail entry
    
    Args:
        user_id: ID of the user performing the action
        username: Username of the user
        action: Action performed (CREATE, UPDATE, DELETE, VIEW, etc.)
        table_name: Name of the table affected
        record_id: ID of the record affected
        old_value: Previous value (for updates/deletes)
        new_value: New value (for creates/updates)
        ip_address: IP address of the user
        user_agent: User agent string
    """
    conn = get_db_connection()
    
    # Convert values to JSON strings if they are dicts
    if isinstance(old_value, dict):
        old_value = json.dumps(old_value)
    if isinstance(new_value, dict):
        new_value = json.dumps(new_value)
    
    conn.execute('''
        INSERT INTO AuditLog (UserID, Username, Action, TableName, RecordID, 
                             OldValue, NewValue, IPAddress, UserAgent)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
    ''', (user_id, username, action, table_name, record_id, 
          old_value, new_value, ip_address, user_agent))
    
    conn.commit()
    conn.close()

def get_audit_logs(filters=None, limit=100, offset=0):
    """
    Retrieve audit logs with optional filtering
    
    Args:
        filters: Dict with optional keys: user_id, table_name, action, 
                start_date, end_date
        limit: Maximum number of records to return
        offset: Number of records to skip
    
    Returns:
        List of audit log entries
    """
    conn = get_db_connection()
    
    query = 'SELECT * FROM AuditLog WHERE 1=1'
    params = []
    
    if filters:
        if 'user_id' in filters:
            query += ' AND UserID = ?'
            params.append(filters['user_id'])
        
        if 'table_name' in filters:
            query += ' AND TableName = ?'
            params.append(filters['table_name'])
        
        if 'action' in filters:
            query += ' AND Action = ?'
            params.append(filters['action'])
        
        if 'start_date' in filters:
            query += ' AND Timestamp >= ?'
            params.append(filters['start_date'])
        
        if 'end_date' in filters:
            query += ' AND Timestamp <= ?'
            params.append(filters['end_date'])
        
        if 'record_id' in filters:
            query += ' AND RecordID = ?'
            params.append(filters['record_id'])
    
    query += ' ORDER BY Timestamp DESC LIMIT ? OFFSET ?'
    params.extend([limit, offset])
    
    logs = conn.execute(query, params).fetchall()
    conn.close()
    
    return [dict(log) for log in logs]

def get_audit_count(filters=None):
    """Get total count of audit logs matching filters"""
    conn = get_db_connection()
    
    query = 'SELECT COUNT(*) as count FROM AuditLog WHERE 1=1'
    params = []
    
    if filters:
        if 'user_id' in filters:
            query += ' AND UserID = ?'
            params.append(filters['user_id'])
        
        if 'table_name' in filters:
            query += ' AND TableName = ?'
            params.append(filters['table_name'])
        
        if 'action' in filters:
            query += ' AND Action = ?'
            params.append(filters['action'])
        
        if 'start_date' in filters:
            query += ' AND Timestamp >= ?'
            params.append(filters['start_date'])
        
        if 'end_date' in filters:
            query += ' AND Timestamp <= ?'
            params.append(filters['end_date'])
    
    result = conn.execute(query, params).fetchone()
    conn.close()
    
    return result['count'] if result else 0

def audit_decorator(action, table_name):
    """
    Decorator to automatically log audit trail for route functions
    
    Usage:
        @audit_decorator('CREATE', 'Employees')
        def create_employee():
            ...
    """
    def decorator(f):
        @wraps(f)
        def decorated_function(*args, **kwargs):
            # Get user info from request context (set by auth middleware)
            user = getattr(request, 'current_user', None)
            
            # Execute the function
            result = f(*args, **kwargs)
            
            # Log the audit trail
            if user:
                log_audit(
                    user_id=user.get('user_id'),
                    username=user.get('username'),
                    action=action,
                    table_name=table_name,
                    ip_address=request.remote_addr,
                    user_agent=request.headers.get('User-Agent')
                )
            
            return result
        
        return decorated_function
    return decorator

def get_record_history(table_name, record_id):
    """Get complete audit history for a specific record"""
    conn = get_db_connection()
    
    logs = conn.execute('''
        SELECT * FROM AuditLog
        WHERE TableName = ? AND RecordID = ?
        ORDER BY Timestamp DESC
    ''', (table_name, record_id)).fetchall()
    
    conn.close()
    
    return [dict(log) for log in logs]

def export_audit_logs(filters=None, format='csv'):
    """
    Export audit logs to CSV or JSON
    
    Args:
        filters: Optional filters
        format: 'csv' or 'json'
    
    Returns:
        String content of the export
    """
    logs = get_audit_logs(filters, limit=10000)
    
    if format == 'json':
        return json.dumps(logs, indent=2)
    
    elif format == 'csv':
        import csv
        import io
        
        output = io.StringIO()
        if logs:
            fieldnames = logs[0].keys()
            writer = csv.DictWriter(output, fieldnames=fieldnames)
            writer.writeheader()
            writer.writerows(logs)
        
        return output.getvalue()
    
    return None
