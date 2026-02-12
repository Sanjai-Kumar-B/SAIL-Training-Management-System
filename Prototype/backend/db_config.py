import json
import os
from typing import Dict, Optional

CONFIG_FILE = os.path.join(os.path.dirname(__file__), 'db_config.json')

class DatabaseConfig:
    """Manages database configuration for SQLite and MySQL"""
    
    def __init__(self):
        self.config = self.load_config()
    
    def load_config(self) -> Dict:
        """Load configuration from file or return defaults"""
        if os.path.exists(CONFIG_FILE):
            try:
                with open(CONFIG_FILE, 'r') as f:
                    return json.load(f)
            except Exception as e:
                print(f"Error loading config: {e}")
                return self.get_default_config()
        return self.get_default_config()
    
    def get_default_config(self) -> Dict:
        """Return default configuration"""
        return {
            'active_db': 'sqlite',  # 'sqlite' or 'mysql'
            'sqlite': {
                'path': os.path.join(os.path.dirname(__file__), 'sail.db')
            },
            'mysql': {
                'host': '',
                'port': 3306,
                'database': '',
                'username': '',
                'password': '',
                'enabled': False
            }
        }
    
    def save_config(self, config: Dict) -> bool:
        """Save configuration to file"""
        try:
            with open(CONFIG_FILE, 'w') as f:
                json.dump(config, f, indent=2)
            self.config = config
            return True
        except Exception as e:
            print(f"Error saving config: {e}")
            return False
    
    def get_config(self) -> Dict:
        """Get current configuration"""
        return self.config
    
    def get_masked_config(self) -> Dict:
        """Get configuration with password masked"""
        config = self.config.copy()
        if 'mysql' in config and 'password' in config['mysql']:
            config['mysql'] = config['mysql'].copy()
            config['mysql']['password'] = '****' if config['mysql']['password'] else ''
        return config
    
    def update_mysql_config(self, host: str, port: int, database: str, 
                           username: str, password: str) -> bool:
        """Update MySQL configuration"""
        self.config['mysql'] = {
            'host': host,
            'port': port,
            'database': database,
            'username': username,
            'password': password,
            'enabled': True
        }
        return self.save_config(self.config)
    
    def set_active_db(self, db_type: str) -> bool:
        """Set active database type"""
        if db_type not in ['sqlite', 'mysql']:
            return False
        self.config['active_db'] = db_type
        return self.save_config(self.config)
    
    def get_active_db(self) -> str:
        """Get active database type"""
        return self.config.get('active_db', 'sqlite')
    
    def is_mysql_configured(self) -> bool:
        """Check if MySQL is configured"""
        mysql_config = self.config.get('mysql', {})
        return (mysql_config.get('enabled', False) and 
                bool(mysql_config.get('host')) and 
                bool(mysql_config.get('database')) and 
                bool(mysql_config.get('username')))

# Global instance
db_config = DatabaseConfig()
