"""
User and Authentication Models
Handles user management, roles, and sessions
"""

import sqlite3
from datetime import datetime
from database import get_db_connection
from auth import AuthService

# User Roles
ROLE_ADMIN = 'Admin'
ROLE_TRAINING_MANAGER = 'Training Manager'
ROLE_HR = 'HR'
ROLE_VIEWER = 'Viewer'

VALID_ROLES = [ROLE_ADMIN, ROLE_TRAINING_MANAGER, ROLE_HR, ROLE_VIEWER]

def init_user_tables():
    """Initialize user-related database tables"""
    conn = get_db_connection()
    
    # Users table
    conn.execute('''
        CREATE TABLE IF NOT EXISTS Users (
            UserID INTEGER PRIMARY KEY AUTOINCREMENT,
            Username TEXT UNIQUE NOT NULL,
            PasswordHash TEXT NOT NULL,
            FullName TEXT NOT NULL,
            Email TEXT UNIQUE NOT NULL,
            Role TEXT NOT NULL,
            IsActive INTEGER DEFAULT 1,
            CreatedAt TEXT DEFAULT CURRENT_TIMESTAMP,
            LastLogin TEXT,
            CreatedBy INTEGER,
            FOREIGN KEY (CreatedBy) REFERENCES Users(UserID)
        )
    ''')
    
    # Sessions table for tracking active sessions
    conn.execute('''
        CREATE TABLE IF NOT EXISTS UserSessions (
            SessionID INTEGER PRIMARY KEY AUTOINCREMENT,
            UserID INTEGER NOT NULL,
            Token TEXT NOT NULL,
            IPAddress TEXT,
            UserAgent TEXT,
            CreatedAt TEXT DEFAULT CURRENT_TIMESTAMP,
            ExpiresAt TEXT NOT NULL,
            IsActive INTEGER DEFAULT 1,
            FOREIGN KEY (UserID) REFERENCES Users(UserID)
        )
    ''')
    
    conn.commit()
    conn.close()

def create_default_admin():
    """Create default admin user if no users exist"""
    conn = get_db_connection()
    
    # Check if any users exist
    count = conn.execute('SELECT COUNT(*) as count FROM Users').fetchone()
    
    if count['count'] == 0:
        # Create default admin
        hashed_password = AuthService.hash_password('admin123')
        conn.execute('''
            INSERT INTO Users (Username, PasswordHash, FullName, Email, Role, IsActive)
            VALUES (?, ?, ?, ?, ?, 1)
        ''', ('admin', hashed_password, 'System Administrator', 'admin@sail.in', ROLE_ADMIN))
        conn.commit()
        print("Default admin user created: username='admin', password='admin123'")
    
    conn.close()

def get_all_users():
    """Get all users (excluding password hashes)"""
    conn = get_db_connection()
    users = conn.execute('''
        SELECT UserID, Username, FullName, Email, Role, IsActive, CreatedAt, LastLogin
        FROM Users
        ORDER BY FullName
    ''').fetchall()
    conn.close()
    return [dict(user) for user in users]

def get_user_by_id(user_id):
    """Get user by ID (excluding password hash)"""
    conn = get_db_connection()
    user = conn.execute('''
        SELECT UserID, Username, FullName, Email, Role, IsActive, CreatedAt, LastLogin
        FROM Users
        WHERE UserID = ?
    ''', (user_id,)).fetchone()
    conn.close()
    return dict(user) if user else None

def get_user_by_username(username):
    """Get user by username (including password hash for authentication)"""
    conn = get_db_connection()
    user = conn.execute('''
        SELECT UserID, Username, PasswordHash, FullName, Email, Role, IsActive
        FROM Users
        WHERE Username = ?
    ''', (username,)).fetchone()
    conn.close()
    return dict(user) if user else None

def create_user(data, created_by_user_id=None):
    """Create a new user"""
    conn = get_db_connection()
    
    # Validate role
    role = data.get('Role', ROLE_VIEWER)
    if role not in VALID_ROLES:
        raise ValueError(f"Invalid role. Must be one of: {', '.join(VALID_ROLES)}")
    
    # Hash password
    password = data.get('Password', 'password123')
    hashed_password = AuthService.hash_password(password)
    
    try:
        conn.execute('''
            INSERT INTO Users (Username, PasswordHash, FullName, Email, Role, IsActive, CreatedBy)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        ''', (
            data['Username'],
            hashed_password,
            data['FullName'],
            data['Email'],
            role,
            data.get('IsActive', 1),
            created_by_user_id
        ))
        conn.commit()
        user_id = conn.execute('SELECT last_insert_rowid()').fetchone()[0]
        conn.close()
        return user_id
    except sqlite3.IntegrityError as e:
        conn.close()
        if 'Username' in str(e):
            raise ValueError("Username already exists")
        elif 'Email' in str(e):
            raise ValueError("Email already exists")
        else:
            raise e

def update_user(user_id, data):
    """Update user information"""
    conn = get_db_connection()
    
    # Build update query dynamically based on provided fields
    update_fields = []
    values = []
    
    if 'FullName' in data:
        update_fields.append('FullName = ?')
        values.append(data['FullName'])
    
    if 'Email' in data:
        update_fields.append('Email = ?')
        values.append(data['Email'])
    
    if 'Role' in data:
        if data['Role'] not in VALID_ROLES:
            raise ValueError(f"Invalid role. Must be one of: {', '.join(VALID_ROLES)}")
        update_fields.append('Role = ?')
        values.append(data['Role'])
    
    if 'IsActive' in data:
        update_fields.append('IsActive = ?')
        values.append(data['IsActive'])
    
    if 'Password' in data:
        hashed_password = AuthService.hash_password(data['Password'])
        update_fields.append('PasswordHash = ?')
        values.append(hashed_password)
    
    if not update_fields:
        conn.close()
        return
    
    values.append(user_id)
    query = f"UPDATE Users SET {', '.join(update_fields)} WHERE UserID = ?"
    
    conn.execute(query, values)
    conn.commit()
    conn.close()

def update_last_login(user_id):
    """Update user's last login timestamp"""
    conn = get_db_connection()
    conn.execute('''
        UPDATE Users
        SET LastLogin = CURRENT_TIMESTAMP
        WHERE UserID = ?
    ''', (user_id,))
    conn.commit()
    conn.close()

def authenticate_user(username, password):
    """Authenticate a user and return user info if successful"""
    user = get_user_by_username(username)
    
    if not user:
        return None
    
    if not user['IsActive']:
        return None
    
    # Verify password
    if not AuthService.verify_password(password, user['PasswordHash']):
        return None
    
    # Update last login
    update_last_login(user['UserID'])
    
    # Return user info without password hash
    return {
        'UserID': user['UserID'],
        'Username': user['Username'],
        'FullName': user['FullName'],
        'Email': user['Email'],
        'Role': user['Role']
    }

def delete_user(user_id):
    """Soft delete a user (set IsActive to 0)"""
    conn = get_db_connection()
    conn.execute('UPDATE Users SET IsActive = 0 WHERE UserID = ?', (user_id,))
    conn.commit()
    conn.close()

def create_session(user_id, token, ip_address=None, user_agent=None, expires_at=None):
    """Create a new user session"""
    conn = get_db_connection()
    conn.execute('''
        INSERT INTO UserSessions (UserID, Token, IPAddress, UserAgent, ExpiresAt)
        VALUES (?, ?, ?, ?, ?)
    ''', (user_id, token, ip_address, user_agent, expires_at))
    conn.commit()
    conn.close()

def invalidate_session(token):
    """Invalidate a session (logout)"""
    conn = get_db_connection()
    conn.execute('''
        UPDATE UserSessions
        SET IsActive = 0
        WHERE Token = ?
    ''', (token,))
    conn.commit()
    conn.close()
