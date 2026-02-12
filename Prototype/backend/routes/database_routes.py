from flask import Blueprint, request, jsonify
from db_config import db_config
from mysql_connector import create_mysql_connector
from db_sync import DatabaseSync

database_bp = Blueprint('database', __name__)

@database_bp.route('/config', methods=['GET'])
def get_config():
    """Get current database configuration (with masked password)"""
    try:
        config = db_config.get_masked_config()
        return jsonify({
            'success': True,
            'config': config
        }), 200
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'Error retrieving configuration: {str(e)}'
        }), 500

@database_bp.route('/config', methods=['POST'])
def save_config():
    """Save database configuration"""
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['host', 'port', 'database', 'username']
        for field in required_fields:
            if field not in data:
                return jsonify({
                    'success': False,
                    'message': f'Missing required field: {field}'
                }), 400
        
        # Update MySQL configuration
        success = db_config.update_mysql_config(
            host=data['host'],
            port=int(data['port']),
            database=data['database'],
            username=data['username'],
            password=data.get('password', '')
        )
        
        if success:
            return jsonify({
                'success': True,
                'message': 'Database configuration saved successfully'
            }), 200
        else:
            return jsonify({
                'success': False,
                'message': 'Failed to save configuration'
            }), 500
            
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'Error saving configuration: {str(e)}'
        }), 500

@database_bp.route('/test', methods=['POST'])
def test_connection():
    """Test database connection"""
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['host', 'port', 'database', 'username']
        for field in required_fields:
            if field not in data:
                return jsonify({
                    'success': False,
                    'message': f'Missing required field: {field}'
                }), 400
        
        # Create MySQL connector
        connector = create_mysql_connector({
            'host': data['host'],
            'port': int(data['port']),
            'database': data['database'],
            'username': data['username'],
            'password': data.get('password', '')
        })
        
        if not connector:
            return jsonify({
                'success': False,
                'message': 'Failed to create database connector'
            }), 500
        
        # Test connection
        success, message = connector.test_connection()
        
        if success:
            # Also validate schema
            valid, schema_msg, missing_tables = connector.validate_schema()
            
            if valid:
                return jsonify({
                    'success': True,
                    'message': 'Connection successful and schema is valid',
                    'details': message
                }), 200
            else:
                return jsonify({
                    'success': False,
                    'message': 'Connection successful but schema validation failed',
                    'details': schema_msg,
                    'missing_tables': missing_tables
                }), 400
        else:
            return jsonify({
                'success': False,
                'message': 'Connection failed',
                'details': message
            }), 400
            
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'Error testing connection: {str(e)}'
        }), 500

@database_bp.route('/sync', methods=['POST'])
def sync_data():
    """Sync data from MySQL to SQLite"""
    try:
        # Check if MySQL is configured
        if not db_config.is_mysql_configured():
            return jsonify({
                'success': False,
                'message': 'MySQL is not configured. Please configure and test connection first.'
            }), 400
        
        # Get MySQL configuration
        mysql_config = db_config.get_config()['mysql']
        
        # Create MySQL connector
        connector = create_mysql_connector(mysql_config)
        
        if not connector:
            return jsonify({
                'success': False,
                'message': 'Failed to create database connector'
            }), 500
        
        # Test connection first
        success, message = connector.test_connection()
        if not success:
            return jsonify({
                'success': False,
                'message': f'Cannot connect to MySQL: {message}'
            }), 400
        
        # Validate schema
        valid, schema_msg, missing_tables = connector.validate_schema()
        if not valid:
            return jsonify({
                'success': False,
                'message': f'Schema validation failed: {schema_msg}',
                'missing_tables': missing_tables
            }), 400
        
        # Perform sync
        sync = DatabaseSync(connector)
        success, stats, sync_message = sync.sync_all()
        
        return jsonify({
            'success': success,
            'message': sync_message,
            'stats': stats,
            'log': sync.get_log()
        }), 200 if success else 500
        
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'Error during sync: {str(e)}'
        }), 500

@database_bp.route('/active', methods=['GET'])
def get_active_db():
    """Get active database type"""
    try:
        active_db = db_config.get_active_db()
        return jsonify({
            'success': True,
            'active_db': active_db
        }), 200
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'Error getting active database: {str(e)}'
        }), 500

@database_bp.route('/active', methods=['POST'])
def set_active_db():
    """Set active database type"""
    try:
        data = request.get_json()
        db_type = data.get('db_type')
        
        if db_type not in ['sqlite', 'mysql']:
            return jsonify({
                'success': False,
                'message': 'Invalid database type. Must be "sqlite" or "mysql"'
            }), 400
        
        # If switching to MySQL, verify it's configured
        if db_type == 'mysql' and not db_config.is_mysql_configured():
            return jsonify({
                'success': False,
                'message': 'MySQL is not configured. Please configure MySQL first.'
            }), 400
        
        success = db_config.set_active_db(db_type)
        
        if success:
            return jsonify({
                'success': True,
                'message': f'Active database set to {db_type}',
                'active_db': db_type
            }), 200
        else:
            return jsonify({
                'success': False,
                'message': 'Failed to set active database'
            }), 500
            
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'Error setting active database: {str(e)}'
        }), 500

@database_bp.route('/stats', methods=['GET'])
def get_database_stats():
    """Get statistics about current MySQL database"""
    try:
        # Check if MySQL is configured
        if not db_config.is_mysql_configured():
            return jsonify({
                'success': False,
                'message': 'MySQL is not configured'
            }), 400
        
        # Get MySQL configuration
        mysql_config = db_config.get_config()['mysql']
        
        # Create MySQL connector
        connector = create_mysql_connector(mysql_config)
        
        if not connector:
            return jsonify({
                'success': False,
                'message': 'Failed to create database connector'
            }), 500
        
        # Get table counts
        stats = {}
        tables = ['Employees', 'TrainingProgrammes', 'TrainingSchedules', 'TrainingParticipation']
        
        for table in tables:
            success, count, message = connector.get_table_count(table)
            if success:
                stats[table] = count
            else:
                stats[table] = 0
        
        return jsonify({
            'success': True,
            'stats': stats
        }), 200
        
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'Error getting database stats: {str(e)}'
        }), 500
