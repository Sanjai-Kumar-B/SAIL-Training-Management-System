from flask import Blueprint, request, jsonify
from models import get_participation, add_participant

bp = Blueprint('participation', __name__, url_prefix='/api/participation')

@bp.route('/<int:schedule_id>', methods=['GET'])
def list_participants(schedule_id):
    return jsonify(get_participation(schedule_id))

@bp.route('/<int:schedule_id>/add', methods=['POST'])
def add_single_participant(schedule_id):
    data = request.get_json()
    emp_id = data.get('employee_id')
    if not emp_id:
        return jsonify({"error": "employee_id required"}), 400
    
    try:
        add_participant(schedule_id, emp_id)
        return jsonify({"message": "Participant added"}), 201
    except ValueError as e:
        return jsonify({"error": str(e)}), 400
    except Exception as e:
        return jsonify({"error": str(e)}), 500
