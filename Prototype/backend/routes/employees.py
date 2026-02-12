from flask import Blueprint, request, jsonify
from models import get_all_employees, create_employee, get_employee

bp = Blueprint('employees', __name__, url_prefix='/api/employees')

@bp.route('/', methods=['GET'])
def list_employees():
    employees = get_all_employees()
    return jsonify(employees)

@bp.route('/', methods=['POST'])
def add_employee():
    data = request.get_json()
    try:
        create_employee(data)
        return jsonify({"message": "Employee created successfully"}), 201
    except Exception as e:
        return jsonify({"error": str(e)}), 400

@bp.route('/<int:emp_id>', methods=['GET'])
def retrieve_employee(emp_id):
    emp = get_employee(emp_id)
    if emp:
        return jsonify(emp)
    return jsonify({"error": "Employee not found"}), 404
