from flask import Blueprint, request, jsonify
from models import (
    get_all_programmes, create_programme, update_programme, create_schedule, get_schedules_with_details,
    get_programme, get_programme_participants, add_programme_participant, remove_programme_participant,
    delete_programme, get_dashboard_metrics
)

bp = Blueprint('trainings', __name__, url_prefix='/api/trainings')

@bp.route('/programmes', methods=['GET'])
def list_programmes():
    return jsonify(get_all_programmes())

@bp.route('/programmes', methods=['POST'])
def add_programme():
    data = request.get_json()
    try:
        create_programme(data)
        return jsonify({"message": "Training Programme added"}), 201
    except Exception as e:
        return jsonify({"error": str(e)}), 400

@bp.route('/programmes/<int:prog_id>', methods=['GET'])
def get_programme_details(prog_id):
    prog = get_programme(prog_id)
    if prog:
        return jsonify(prog)
    return jsonify({"error": "Programme not found"}), 404

@bp.route('/programmes/<int:prog_id>', methods=['PUT'])
def update_programme_details(prog_id):
    data = request.get_json()
    try:
        update_programme(prog_id, data)
        return jsonify({"message": "Programme updated successfully"}), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 400

@bp.route('/programmes/<int:prog_id>/participants', methods=['GET'])
def list_participants(prog_id):
    return jsonify(get_programme_participants(prog_id))

@bp.route('/programmes/<int:prog_id>/participants', methods=['POST'])
def add_participant(prog_id):
    data = request.get_json()
    emp_number = data.get('EmployeeNumber')
    if not emp_number:
        return jsonify({"error": "EmployeeNumber is required"}), 400
    try:
        add_programme_participant(prog_id, emp_number)
        return jsonify({"message": "Participant added"}), 201
    except ValueError as e:
        return jsonify({"error": str(e)}), 400
    except Exception as e:
        return jsonify({"error": str(e)}), 500

@bp.route('/programmes/<int:prog_id>/participants/<int:emp_id>', methods=['DELETE'])
def remove_participant(prog_id, emp_id):
    try:
        remove_programme_participant(prog_id, emp_id)
        return jsonify({"message": "Participant removed"}), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500

@bp.route('/schedules', methods=['GET'])
def list_schedules():
    return jsonify(get_schedules_with_details())

@bp.route('/schedules', methods=['POST'])
def add_schedule():
    data = request.get_json()
    try:
        create_schedule(data)
        return jsonify({"message": "Schedule created"}), 201
    except Exception as e:
        return jsonify({"error": str(e)}), 400
@bp.route('/programmes/<int:prog_id>', methods=['DELETE'])
def remove_programme(prog_id):
    try:
        delete_programme(prog_id)
        return jsonify({"message": "Programme deleted successfully"}), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500
@bp.route('/metrics', methods=['GET'])
def get_metrics():
    start_date = request.args.get('start_date')
    end_date = request.args.get('end_date')
    try:
        metrics = get_dashboard_metrics(start_date, end_date)
        return jsonify(metrics), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500
