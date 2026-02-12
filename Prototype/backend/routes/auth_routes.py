"""
Authentication Routes
Handles login, logout, and user management endpoints
"""

from flask import Blueprint, request, jsonify
from auth import AuthService, token_required, role_required, get_current_user
from user_models import (
    authenticate_user, get_all_users, get_user_by_id,
    create_user, update_user, delete_user, create_session,
    invalidate_session, ROLE_ADMIN
)
from datetime import datetime, timedelta

auth_bp = Blueprint('auth', __name__)

@auth_bp.route('/login', methods=['POST'])
def login():
    """User login endpoint"""
    data = request.get_json()
    
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({'error': 'Username and password are required'}), 400
    
    # Authenticate user
    user = authenticate_user(data['username'], data['password'])
    
    if not user:
        return jsonify({'error': 'Invalid username or password'}), 401
    
    # Generate JWT token
    token = AuthService.generate_token(
        user['UserID'],
        user['Username'],
        user['Role']
    )
    
    # Create session record
    ip_address = request.remote_addr
    user_agent = request.headers.get('User-Agent')
    expires_at = (datetime.utcnow() + timedelta(hours=24)).isoformat()
    
    create_session(user['UserID'], token, ip_address, user_agent, expires_at)
    
    return jsonify({
        'token': token,
        'user': user,
        'message': 'Login successful'
    }), 200

@auth_bp.route('/logout', methods=['POST'])
@token_required
def logout():
    """User logout endpoint"""
    # Get token from header
    auth_header = request.headers.get('Authorization')
    token = auth_header.split(' ')[1] if auth_header else None
    
    if token:
        invalidate_session(token)
    
    return jsonify({'message': 'Logout successful'}), 200

@auth_bp.route('/me', methods=['GET'])
@token_required
def get_current_user_info():
    """Get current authenticated user's information"""
    current_user = get_current_user()
    user = get_user_by_id(current_user['user_id'])
    
    if not user:
        return jsonify({'error': 'User not found'}), 404
    
    return jsonify(user), 200

@auth_bp.route('/users', methods=['GET'])
@role_required([ROLE_ADMIN])
def list_users():
    """Get all users (Admin only)"""
    users = get_all_users()
    return jsonify(users), 200

@auth_bp.route('/users/<int:user_id>', methods=['GET'])
@token_required
def get_user(user_id):
    """Get user by ID"""
    current_user = get_current_user()
    
    # Users can view their own profile, admins can view any profile
    if current_user['user_id'] != user_id and current_user['role'] != ROLE_ADMIN:
        return jsonify({'error': 'Insufficient permissions'}), 403
    
    user = get_user_by_id(user_id)
    
    if not user:
        return jsonify({'error': 'User not found'}), 404
    
    return jsonify(user), 200

@auth_bp.route('/users', methods=['POST'])
@role_required([ROLE_ADMIN])
def create_new_user():
    """Create a new user (Admin only)"""
    data = request.get_json()
    
    # Validate required fields
    required_fields = ['Username', 'FullName', 'Email', 'Role']
    for field in required_fields:
        if field not in data:
            return jsonify({'error': f'{field} is required'}), 400
    
    try:
        current_user = get_current_user()
        user_id = create_user(data, current_user['user_id'])
        return jsonify({
            'message': 'User created successfully',
            'user_id': user_id
        }), 201
    except ValueError as e:
        return jsonify({'error': str(e)}), 400
    except Exception as e:
        return jsonify({'error': 'Failed to create user'}), 500

@auth_bp.route('/users/<int:user_id>', methods=['PUT'])
@role_required([ROLE_ADMIN])
def update_user_info(user_id):
    """Update user information (Admin only)"""
    data = request.get_json()
    
    try:
        update_user(user_id, data)
        return jsonify({'message': 'User updated successfully'}), 200
    except ValueError as e:
        return jsonify({'error': str(e)}), 400
    except Exception as e:
        return jsonify({'error': 'Failed to update user'}), 500

@auth_bp.route('/users/<int:user_id>', methods=['DELETE'])
@role_required([ROLE_ADMIN])
def delete_user_account(user_id):
    """Delete (deactivate) a user (Admin only)"""
    current_user = get_current_user()
    
    # Prevent self-deletion
    if current_user['user_id'] == user_id:
        return jsonify({'error': 'Cannot delete your own account'}), 400
    
    try:
        delete_user(user_id)
        return jsonify({'message': 'User deactivated successfully'}), 200
    except Exception as e:
        return jsonify({'error': 'Failed to delete user'}), 500

@auth_bp.route('/change-password', methods=['POST'])
@token_required
def change_password():
    """Change user's own password"""
    data = request.get_json()
    current_user = get_current_user()
    
    if not data.get('currentPassword') or not data.get('newPassword'):
        return jsonify({'error': 'Current password and new password are required'}), 400
    
    # Verify current password
    from user_models import get_user_by_id
    user = get_user_by_id(current_user['user_id'])
    
    # Re-authenticate to verify current password
    from user_models import get_user_by_username
    user_with_hash = get_user_by_username(current_user['username'])
    
    if not AuthService.verify_password(data['currentPassword'], user_with_hash['PasswordHash']):
        return jsonify({'error': 'Current password is incorrect'}), 401
    
    # Update password
    try:
        update_user(current_user['user_id'], {'Password': data['newPassword']})
        return jsonify({'message': 'Password changed successfully'}), 200
    except Exception as e:
        return jsonify({'error': 'Failed to change password'}), 500
