from flask import Blueprint, request, jsonify
import os
from werkzeug.utils import secure_filename
from utils.import_utils import import_employees_from_excel, import_programmes_from_excel

bp = Blueprint('import', __name__, url_prefix='/api/import')

UPLOAD_FOLDER = 'excel_imports'
ALLOWED_EXTENSIONS = {'xlsx', 'xls', 'csv'}

def allowed_file(filename):
    return '.' in filename and filename.rsplit('.', 1)[1].lower() in ALLOWED_EXTENSIONS

@bp.route('/employees', methods=['POST'])
def import_employees():
    if 'file' not in request.files:
        return jsonify({"error": "No file part"}), 400
    
    file = request.files['file']
    if file.filename == '':
        return jsonify({"error": "No selected file"}), 400
    
    if file and allowed_file(file.filename):
        filename = secure_filename(file.filename)
        file_path = os.path.join(UPLOAD_FOLDER, filename)
        file.save(file_path)
        
        try:
            count, errors = import_employees_from_excel(file_path)
            return jsonify({
                "message": f"Successfully imported {count} employees",
                "errors": errors
            }), 200
        except Exception as e:
            return jsonify({"error": str(e)}), 500
    
    return jsonify({"error": "Invalid file format"}), 400

@bp.route('/programmes', methods=['POST'])
def import_programmes():
    if 'file' not in request.files:
        return jsonify({"error": "No file part"}), 400
    
    file = request.files['file']
    if file.filename == '':
        return jsonify({"error": "No selected file"}), 400
    
    if file and allowed_file(file.filename):
        filename = secure_filename(file.filename)
        file_path = os.path.join(UPLOAD_FOLDER, filename)
        file.save(file_path)
        
        try:
            count, errors = import_programmes_from_excel(file_path)
            return jsonify({
                "message": f"Successfully imported {count} programmes",
                "errors": errors
            }), 200
        except Exception as e:
            return jsonify({"error": str(e)}), 500
            
    return jsonify({"error": "Invalid file format"}), 400

@bp.route('/schedules', methods=['POST'])
def import_schedules():
    if 'file' not in request.files:
        return jsonify({"error": "No file part"}), 400
    
    file = request.files['file']
    if file.filename == '':
        return jsonify({"error": "No selected file"}), 400
    
    if file and allowed_file(file.filename):
        filename = secure_filename(file.filename)
        file_path = os.path.join(UPLOAD_FOLDER, filename)
        file.save(file_path)
        
        try:
            from utils.import_utils import import_schedules_from_excel
            count, errors = import_schedules_from_excel(file_path)
            return jsonify({
                "message": f"Successfully imported {count} schedules",
                "errors": errors
            }), 200
        except Exception as e:
            return jsonify({"error": str(e)}), 500
    
    return jsonify({"error": "Invalid file format"}), 400

@bp.route('/participation', methods=['POST'])
def import_participation():
    if 'file' not in request.files:
        return jsonify({"error": "No file part"}), 400
    
    file = request.files['file']
    if file.filename == '':
        return jsonify({"error": "No selected file"}), 400
    
    if file and allowed_file(file.filename):
        filename = secure_filename(file.filename)
        file_path = os.path.join(UPLOAD_FOLDER, filename)
        file.save(file_path)
        
        try:
            from utils.import_utils import import_participation_from_excel
            count, errors = import_participation_from_excel(file_path)
            return jsonify({
                "message": f"Successfully imported {count} participants",
                "errors": errors
            }), 200
        except Exception as e:
            return jsonify({"error": str(e)}), 500
            
    return jsonify({"error": "Invalid file format"}), 400

@bp.route('/skill-matrix', methods=['POST'])
def import_skill_matrix():
    if 'file' not in request.files:
        return jsonify({"error": "No file part"}), 400
    
    file = request.files['file']
    if file.filename == '':
        return jsonify({"error": "No selected file"}), 400
    
    if file and allowed_file(file.filename):
        filename = secure_filename(file.filename)
        file_path = os.path.join(UPLOAD_FOLDER, filename)
        file.save(file_path)
        
        try:
            from models import create_skill_matrix_entry
            create_skill_matrix_entry(filename, "Skill Matrix")
            return jsonify({
                "message": f"Successfully uploaded {filename} to Skill Matrix",
                "file": filename
            }), 200
        except Exception as e:
            return jsonify({"error": str(e)}), 500
            
    return jsonify({"error": "Invalid file format"}), 400

@bp.route('/skill-matrix/entries', methods=['GET'])
def get_skill_matrix_entries():
    try:
        from models import get_skill_matrix_entries
        entries = get_skill_matrix_entries()
        return jsonify(entries), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500
