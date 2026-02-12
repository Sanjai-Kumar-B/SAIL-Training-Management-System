import { API_URL } from './api';

const API_BASE_URL = API_URL;

const databaseService = {
    /**
     * Get current database configuration
     */
    async getConfig() {
        const response = await fetch(`${API_BASE_URL}/database/config`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Failed to fetch configuration');
        }

        return response.json();
    },

    /**
     * Save database configuration
     */
    async saveConfig(config) {
        const response = await fetch(`${API_BASE_URL}/database/config`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(config),
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Failed to save configuration');
        }

        return response.json();
    },

    /**
     * Test database connection
     */
    async testConnection(config) {
        const response = await fetch(`${API_BASE_URL}/database/test`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(config),
        });

        const data = await response.json();
        return data;
    },

    /**
     * Sync data from MySQL to SQLite
     */
    async syncData() {
        const response = await fetch(`${API_BASE_URL}/database/sync`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Failed to sync data');
        }

        return response.json();
    },

    /**
     * Get active database type
     */
    async getActiveDb() {
        const response = await fetch(`${API_BASE_URL}/database/active`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Failed to get active database');
        }

        return response.json();
    },

    /**
     * Set active database type
     */
    async setActiveDb(dbType) {
        const response = await fetch(`${API_BASE_URL}/database/active`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ db_type: dbType }),
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Failed to set active database');
        }

        return response.json();
    },

    /**
     * Get database statistics
     */
    async getStats() {
        const response = await fetch(`${API_BASE_URL}/database/stats`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Failed to get database stats');
        }

        return response.json();
    },
};

export default databaseService;
