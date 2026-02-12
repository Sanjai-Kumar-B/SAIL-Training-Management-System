import mysql.connector
from mysql.connector import Error
from typing import Dict, List, Optional, Tuple

class MySQLConnector:
    """Handles MySQL database connections and operations"""
    
    def __init__(self, host: str, port: int, database: str, username: str, password: str):
        self.host = host
        self.port = port
        self.database = database
        self.username = username
        self.password = password
        self.connection = None
    
    def connect(self) -> Tuple[bool, str]:
        """
        Establish connection to MySQL database
        Returns: (success: bool, message: str)
        """
        try:
            self.connection = mysql.connector.connect(
                host=self.host,
                port=self.port,
                database=self.database,
                user=self.username,
                password=self.password,
                connect_timeout=10
            )
            
            if self.connection.is_connected():
                db_info = self.connection.get_server_info()
                return True, f"Successfully connected to MySQL Server version {db_info}"
            else:
                return False, "Failed to connect to MySQL"
                
        except Error as e:
            return False, f"MySQL Connection Error: {str(e)}"
        except Exception as e:
            return False, f"Unexpected error: {str(e)}"
    
    def test_connection(self) -> Tuple[bool, str]:
        """
        Test database connection without keeping it open
        Returns: (success: bool, message: str)
        """
        success, message = self.connect()
        if success:
            self.close()
        return success, message
    
    def close(self):
        """Close database connection"""
        if self.connection and self.connection.is_connected():
            self.connection.close()
    
    def validate_schema(self) -> Tuple[bool, str, List[str]]:
        """
        Validate that MySQL database has required tables
        Returns: (valid: bool, message: str, missing_tables: List[str])
        """
        required_tables = ['Employees', 'TrainingProgrammes', 'TrainingSchedules', 'TrainingParticipation']
        
        success, message = self.connect()
        if not success:
            return False, message, required_tables
        
        try:
            cursor = self.connection.cursor()
            cursor.execute("SHOW TABLES")
            existing_tables = [table[0] for table in cursor.fetchall()]
            cursor.close()
            
            missing_tables = [table for table in required_tables if table not in existing_tables]
            
            if missing_tables:
                return False, f"Missing required tables: {', '.join(missing_tables)}", missing_tables
            else:
                return True, "Schema validation successful", []
                
        except Error as e:
            return False, f"Schema validation error: {str(e)}", required_tables
        finally:
            self.close()
    
    def execute_query(self, query: str, params: Optional[tuple] = None) -> Tuple[bool, Optional[List], str]:
        """
        Execute a SELECT query and return results
        Returns: (success: bool, results: List or None, message: str)
        """
        success, message = self.connect()
        if not success:
            return False, None, message
        
        try:
            cursor = self.connection.cursor(dictionary=True)
            if params:
                cursor.execute(query, params)
            else:
                cursor.execute(query)
            
            results = cursor.fetchall()
            cursor.close()
            return True, results, "Query executed successfully"
            
        except Error as e:
            return False, None, f"Query execution error: {str(e)}"
        finally:
            self.close()
    
    def get_table_data(self, table_name: str) -> Tuple[bool, Optional[List], str]:
        """
        Get all data from a specific table
        Returns: (success: bool, data: List or None, message: str)
        """
        query = f"SELECT * FROM {table_name}"
        return self.execute_query(query)
    
    def get_table_count(self, table_name: str) -> Tuple[bool, int, str]:
        """
        Get row count for a table
        Returns: (success: bool, count: int, message: str)
        """
        query = f"SELECT COUNT(*) as count FROM {table_name}"
        success, results, message = self.execute_query(query)
        
        if success and results:
            return True, results[0]['count'], message
        else:
            return False, 0, message
    
    def get_all_tables_data(self) -> Dict[str, List]:
        """
        Get data from all required tables
        Returns: Dictionary with table names as keys and data as values
        """
        tables = ['Employees', 'TrainingProgrammes', 'TrainingSchedules', 'TrainingParticipation']
        data = {}
        
        for table in tables:
            success, table_data, message = self.get_table_data(table)
            if success:
                data[table] = table_data
            else:
                print(f"Error fetching {table}: {message}")
                data[table] = []
        
        return data

def create_mysql_connector(config: Dict) -> Optional[MySQLConnector]:
    """
    Factory function to create MySQLConnector from config
    """
    try:
        return MySQLConnector(
            host=config.get('host', ''),
            port=config.get('port', 3306),
            database=config.get('database', ''),
            username=config.get('username', ''),
            password=config.get('password', '')
        )
    except Exception as e:
        print(f"Error creating MySQL connector: {e}")
        return None
