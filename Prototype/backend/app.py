from flask import Flask, jsonify
from flask_cors import CORS
import os
import sqlite3
from database import get_db_connection, DB_PATH

app = Flask(__name__)
CORS(app)

# Initialize database tables for users and audit
def init_app_tables():
    """Initialize all application tables"""
    from user_models import init_user_tables, create_default_admin
    from audit import init_audit_tables
    
    print("Initializing user tables...")
    init_user_tables()
    
    print("Creating default admin user...")
    create_default_admin()
    
    print("Initializing audit tables...")
    init_audit_tables()
    
    print("Database initialization complete!")

@app.route('/')
def index():
    return jsonify({
        "message": "SAIL Training Management System API",
        "version": "2.0",
        "features": ["Authentication", "Audit Trail", "RBAC"]
    })

@app.route('/health')
def health():
    """Health check endpoint"""
    return jsonify({"status": "healthy"}), 200

@app.route('/excel_imports/<path:filename>')
def serve_excel_template(filename):
    """Serve Excel templates"""
    from flask import send_from_directory
    return send_from_directory(os.path.join(os.getcwd(), 'excel_imports'), filename)

# Import and register blueprints
from routes import employees, trainings, participation, reports
from routes.auth_routes import auth_bp
from routes.audit_routes import audit_bp
from routes.database_routes import database_bp
from routes.monthly_attendance import bp as monthly_attendance_bp
from routes.import_routes import bp as import_bp

# Register existing blueprints
app.register_blueprint(employees.bp)
app.register_blueprint(trainings.bp)
app.register_blueprint(participation.bp)
app.register_blueprint(reports.bp)

# Register new blueprints
app.register_blueprint(auth_bp, url_prefix='/api/auth')
app.register_blueprint(audit_bp, url_prefix='/api/audit')
app.register_blueprint(database_bp, url_prefix='/api/database')
app.register_blueprint(import_bp)
app.register_blueprint(monthly_attendance_bp)

if __name__ == '__main__':
    # Check if DB exists, if not initialize
    if not os.path.exists(DB_PATH):
        print("Database not found. Please run initialization.")
    else:
        # Initialize user and audit tables
        init_app_tables()
    
    print("\n" + "="*60)
    print("SAIL Training Management System - Government Edition")
    print("="*60)
    print("Server running on: http://localhost:5000")
    print("Default admin credentials:")
    print("  Username: admin")
    print("  Password: admin123")
    print("  (Please change after first login)")
    print("="*60 + "\n")
    
    app.run(debug=True, port=5000)
