"""
Audit Trail Routes
API endpoints for viewing and exporting audit logs
"""

from flask import Blueprint, request, jsonify, send_file
from auth import token_required, role_required, get_current_user
from audit import get_audit_logs, get_audit_count, get_record_history, export_audit_logs
from user_models import ROLE_ADMIN, ROLE_TRAINING_MANAGER
import io

audit_bp = Blueprint('audit', __name__)

@audit_bp.route('/audit-logs', methods=['GET'])
@role_required([ROLE_ADMIN, ROLE_TRAINING_MANAGER])
def list_audit_logs():
    """Get audit logs with optional filtering"""
    # Get query parameters
    user_id = request.args.get('user_id', type=int)
    table_name = request.args.get('table_name')
    action = request.args.get('action')
    start_date = request.args.get('start_date')
    end_date = request.args.get('end_date')
    record_id = request.args.get('record_id', type=int)
    limit = request.args.get('limit', 100, type=int)
    offset = request.args.get('offset', 0, type=int)
    
    # Build filters
    filters = {}
    if user_id:
        filters['user_id'] = user_id
    if table_name:
        filters['table_name'] = table_name
    if action:
        filters['action'] = action
    if start_date:
        filters['start_date'] = start_date
    if end_date:
        filters['end_date'] = end_date
    if record_id:
        filters['record_id'] = record_id
    
    # Get logs and total count
    logs = get_audit_logs(filters, limit, offset)
    total = get_audit_count(filters)
    
    return jsonify({
        'logs': logs,
        'total': total,
        'limit': limit,
        'offset': offset
    }), 200

@audit_bp.route('/audit-logs/record/<table_name>/<int:record_id>', methods=['GET'])
@token_required
def get_record_audit_history(table_name, record_id):
    """Get complete audit history for a specific record"""
    history = get_record_history(table_name, record_id)
    
    return jsonify({
        'table_name': table_name,
        'record_id': record_id,
        'history': history
    }), 200

@audit_bp.route('/audit-logs/export', methods=['GET'])
@role_required([ROLE_ADMIN])
def export_audit():
    """Export audit logs to CSV or JSON"""
    # Get query parameters
    format_type = request.args.get('format', 'csv')
    user_id = request.args.get('user_id', type=int)
    table_name = request.args.get('table_name')
    action = request.args.get('action')
    start_date = request.args.get('start_date')
    end_date = request.args.get('end_date')
    
    # Build filters
    filters = {}
    if user_id:
        filters['user_id'] = user_id
    if table_name:
        filters['table_name'] = table_name
    if action:
        filters['action'] = action
    if start_date:
        filters['start_date'] = start_date
    if end_date:
        filters['end_date'] = end_date
    
    # Export logs
    content = export_audit_logs(filters, format_type)
    
    if not content:
        return jsonify({'error': 'Invalid format'}), 400
    
    # Create file response
    if format_type == 'csv':
        output = io.BytesIO(content.encode('utf-8'))
        return send_file(
            output,
            mimetype='text/csv',
            as_attachment=True,
            download_name='audit_logs.csv'
        )
    else:  # json
        output = io.BytesIO(content.encode('utf-8'))
        return send_file(
            output,
            mimetype='application/json',
            as_attachment=True,
            download_name='audit_logs.json'
        )

@audit_bp.route('/audit-logs/stats', methods=['GET'])
@role_required([ROLE_ADMIN, ROLE_TRAINING_MANAGER])
def get_audit_stats():
    """Get audit log statistics"""
    from database import get_db_connection
    
    conn = get_db_connection()
    
    # Total logs
    total = conn.execute('SELECT COUNT(*) as count FROM AuditLog').fetchone()['count']
    
    # Logs by action
    by_action = conn.execute('''
        SELECT Action, COUNT(*) as count
        FROM AuditLog
        GROUP BY Action
        ORDER BY count DESC
    ''').fetchall()
    
    # Logs by table
    by_table = conn.execute('''
        SELECT TableName, COUNT(*) as count
        FROM AuditLog
        GROUP BY TableName
        ORDER BY count DESC
    ''').fetchall()
    
    # Logs by user
    by_user = conn.execute('''
        SELECT Username, COUNT(*) as count
        FROM AuditLog
        GROUP BY Username
        ORDER BY count DESC
        LIMIT 10
    ''').fetchall()
    
    # Recent activity (last 24 hours)
    recent = conn.execute('''
        SELECT COUNT(*) as count
        FROM AuditLog
        WHERE Timestamp >= datetime('now', '-1 day')
    ''').fetchone()['count']
    
    conn.close()
    
    return jsonify({
        'total_logs': total,
        'recent_24h': recent,
        'by_action': [dict(row) for row in by_action],
        'by_table': [dict(row) for row in by_table],
        'by_user': [dict(row) for row in by_user]
    }), 200
