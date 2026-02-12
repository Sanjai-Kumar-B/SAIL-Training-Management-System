from flask import Blueprint, request, jsonify
from models_monthly import (
    get_monthly_attendance,
    add_monthly_attendance,
    update_attendance_status,
    delete_attendance,
    get_monthly_report,
    get_monthly_summary,
    get_employees_not_in_attendance
)

bp = Blueprint('monthly_attendance', __name__, url_prefix='/api/monthly-attendance')

@bp.route('/', methods=['GET'])
def list_monthly_attendance():
    """
    Get monthly attendance records
    Query params: month, year, programme_id (optional)
    """
    try:
        month = request.args.get('month', type=int)
        year = request.args.get('year', type=int)
        programme_id = request.args.get('programme_id', type=int)
        
        if not month or not year:
            return jsonify({'error': 'month and year are required'}), 400
        
        if month < 1 or month > 12:
            return jsonify({'error': 'month must be between 1 and 12'}), 400
        
        attendance = get_monthly_attendance(month, year, programme_id)
        return jsonify(attendance), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@bp.route('/', methods=['POST'])
def add_attendance():
    """
    Add employees to monthly attendance
    Body: { month, year, programme_id, employee_ids: [] }
    """
    try:
        data = request.get_json()
        
        month = data.get('month')
        year = data.get('year')
        programme_id = data.get('programme_id')
        employee_ids = data.get('employee_ids', [])
        
        # Validation
        if not all([month, year, programme_id]):
            return jsonify({'error': 'month, year, and programme_id are required'}), 400
        
        if not employee_ids or not isinstance(employee_ids, list):
            return jsonify({'error': 'employee_ids must be a non-empty array'}), 400
        
        if month < 1 or month > 12:
            return jsonify({'error': 'month must be between 1 and 12'}), 400
        
        # Add attendance
        success_count, errors = add_monthly_attendance(month, year, programme_id, employee_ids)
        
        return jsonify({
            'success': True,
            'added': success_count,
            'total': len(employee_ids),
            'errors': errors
        }), 201
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@bp.route('/<int:attendance_id>', methods=['PUT'])
def update_attendance(attendance_id):
    """
    Update attendance status and remarks
    Body: { status, remarks (optional) }
    """
    try:
        data = request.get_json()
        status = data.get('status')
        remarks = data.get('remarks')
        
        if not status:
            return jsonify({'error': 'status is required'}), 400
        
        if status not in ['Completed', 'In-Progress', 'Absent']:
            return jsonify({'error': 'status must be Completed, In-Progress, or Absent'}), 400
        
        success = update_attendance_status(attendance_id, status, remarks)
        
        if success:
            return jsonify({'success': True, 'message': 'Attendance updated'}), 200
        else:
            return jsonify({'error': 'Failed to update attendance'}), 500
            
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@bp.route('/<int:attendance_id>', methods=['DELETE'])
def remove_attendance(attendance_id):
    """
    Delete an attendance record
    """
    try:
        success = delete_attendance(attendance_id)
        
        if success:
            return jsonify({'success': True, 'message': 'Attendance deleted'}), 200
        else:
            return jsonify({'error': 'Failed to delete attendance'}), 500
            
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@bp.route('/report', methods=['GET'])
def generate_report():
    """
    Generate comprehensive monthly report
    Query params: month, year
    """
    try:
        month = request.args.get('month', type=int)
        year = request.args.get('year', type=int)
        
        if not month or not year:
            return jsonify({'error': 'month and year are required'}), 400
        
        if month < 1 or month > 12:
            return jsonify({'error': 'month must be between 1 and 12'}), 400
        
        report = get_monthly_report(month, year)
        return jsonify(report), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@bp.route('/summary', methods=['GET'])
def get_summary():
    """
    Get summary statistics for a month
    Query params: month, year
    """
    try:
        month = request.args.get('month', type=int)
        year = request.args.get('year', type=int)
        
        if not month or not year:
            return jsonify({'error': 'month and year are required'}), 400
        
        if month < 1 or month > 12:
            return jsonify({'error': 'month must be between 1 and 12'}), 400
        
        summary = get_monthly_summary(month, year)
        return jsonify(summary), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500


@bp.route('/available-employees', methods=['GET'])
def get_available_employees():
    """
    Get employees not yet added to a program for the month
    Query params: month, year, programme_id
    """
    try:
        month = request.args.get('month', type=int)
        year = request.args.get('year', type=int)
        programme_id = request.args.get('programme_id', type=int)
        
        if not all([month, year, programme_id]):
            return jsonify({'error': 'month, year, and programme_id are required'}), 400
        
        if month < 1 or month > 12:
            return jsonify({'error': 'month must be between 1 and 12'}), 400
        
        employees = get_employees_not_in_attendance(month, year, programme_id)
        return jsonify(employees), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 500
