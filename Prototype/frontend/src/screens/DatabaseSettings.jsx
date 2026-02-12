import React, { useState, useEffect } from 'react';
import { Database, TestTube, RefreshCw, Save, AlertCircle, CheckCircle, Server } from 'lucide-react';
import databaseService from '../services/databaseService';

function DatabaseSettings() {
    const [config, setConfig] = useState({
        host: '',
        port: 3306,
        database: '',
        username: '',
        password: '',
    });

    const [activeDb, setActiveDb] = useState('sqlite');
    const [testStatus, setTestStatus] = useState(null);
    const [syncStatus, setSyncStatus] = useState(null);
    const [loading, setLoading] = useState(false);
    const [stats, setStats] = useState(null);

    useEffect(() => {
        loadConfig();
        loadActiveDb();
    }, []);

    const loadConfig = async () => {
        try {
            const response = await databaseService.getConfig();
            if (response.success && response.config.mysql) {
                setConfig({
                    host: response.config.mysql.host || '',
                    port: response.config.mysql.port || 3306,
                    database: response.config.mysql.database || '',
                    username: response.config.mysql.username || '',
                    password: '', // Don't populate password for security
                });
            }
        } catch (error) {
            console.error('Error loading config:', error);
        }
    };

    const loadActiveDb = async () => {
        try {
            const response = await databaseService.getActiveDb();
            if (response.success) {
                setActiveDb(response.active_db);
            }
        } catch (error) {
            console.error('Error loading active database:', error);
        }
    };

    const loadStats = async () => {
        try {
            const response = await databaseService.getStats();
            if (response.success) {
                setStats(response.stats);
            }
        } catch (error) {
            console.error('Error loading stats:', error);
            setStats(null);
        }
    };

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setConfig(prev => ({
            ...prev,
            [name]: name === 'port' ? parseInt(value) || 3306 : value
        }));
    };

    const handleTestConnection = async () => {
        setLoading(true);
        setTestStatus(null);

        try {
            const response = await databaseService.testConnection(config);
            setTestStatus(response);

            if (response.success) {
                // Load stats after successful connection
                await loadStats();
            }
        } catch (error) {
            setTestStatus({
                success: false,
                message: error.message
            });
        } finally {
            setLoading(false);
        }
    };

    const handleSaveConfig = async () => {
        setLoading(true);

        try {
            const response = await databaseService.saveConfig(config);
            if (response.success) {
                alert('Configuration saved successfully!');
                await loadConfig();
            }
        } catch (error) {
            alert(`Error saving configuration: ${error.message}`);
        } finally {
            setLoading(false);
        }
    };

    const handleSyncData = async () => {
        if (!confirm('This will sync data from MySQL to SQLite. Continue?')) {
            return;
        }

        setLoading(true);
        setSyncStatus(null);

        try {
            const response = await databaseService.syncData();
            setSyncStatus(response);

            if (response.success) {
                alert('Data synchronized successfully!');
            } else {
                alert(`Sync completed with errors: ${response.message}`);
            }
        } catch (error) {
            setSyncStatus({
                success: false,
                message: error.message
            });
            alert(`Error syncing data: ${error.message}`);
        } finally {
            setLoading(false);
        }
    };

    const handleSetActiveDb = async (dbType) => {
        setLoading(true);

        try {
            const response = await databaseService.setActiveDb(dbType);
            if (response.success) {
                setActiveDb(dbType);
                alert(`Active database set to ${dbType}`);
            }
        } catch (error) {
            alert(`Error setting active database: ${error.message}`);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="page-container">
            <div className="page-header">
                <div className="page-header-content">
                    <Database className="page-icon" size={32} />
                    <div>
                        <h1 className="page-title">Database Settings</h1>
                        <p className="page-subtitle">Configure MySQL database connection and synchronization</p>
                    </div>
                </div>
            </div>

            <div className="content-grid">
                {/* Active Database Selection */}
                <div className="card">
                    <div className="card-header">
                        <Server size={20} />
                        <h2>Active Database</h2>
                    </div>
                    <div className="card-content">
                        <p className="form-help-text" style={{ marginBottom: '1rem' }}>
                            Select which database the application should use as the primary data source.
                        </p>
                        <div style={{ display: 'flex', gap: '1rem' }}>
                            <button
                                className={`btn ${activeDb === 'sqlite' ? 'btn-primary' : 'btn-secondary'}`}
                                onClick={() => handleSetActiveDb('sqlite')}
                                disabled={loading}
                            >
                                SQLite (Local)
                            </button>
                            <button
                                className={`btn ${activeDb === 'mysql' ? 'btn-primary' : 'btn-secondary'}`}
                                onClick={() => handleSetActiveDb('mysql')}
                                disabled={loading}
                            >
                                MySQL (External)
                            </button>
                        </div>
                        <div style={{ marginTop: '1rem', padding: '0.75rem', backgroundColor: '#f0f4f8', borderRadius: '4px' }}>
                            <strong>Current Active Database:</strong> {activeDb.toUpperCase()}
                        </div>
                    </div>
                </div>

                {/* MySQL Configuration */}
                <div className="card">
                    <div className="card-header">
                        <Database size={20} />
                        <h2>MySQL Configuration</h2>
                    </div>
                    <div className="card-content">
                        <form className="form-grid">
                            <div className="form-group">
                                <label className="form-label">Host</label>
                                <input
                                    type="text"
                                    name="host"
                                    className="form-input"
                                    value={config.host}
                                    onChange={handleInputChange}
                                    placeholder="localhost or IP address"
                                />
                            </div>

                            <div className="form-group">
                                <label className="form-label">Port</label>
                                <input
                                    type="number"
                                    name="port"
                                    className="form-input"
                                    value={config.port}
                                    onChange={handleInputChange}
                                    placeholder="3306"
                                />
                            </div>

                            <div className="form-group">
                                <label className="form-label">Database Name</label>
                                <input
                                    type="text"
                                    name="database"
                                    className="form-input"
                                    value={config.database}
                                    onChange={handleInputChange}
                                    placeholder="sail"
                                />
                            </div>

                            <div className="form-group">
                                <label className="form-label">Username</label>
                                <input
                                    type="text"
                                    name="username"
                                    className="form-input"
                                    value={config.username}
                                    onChange={handleInputChange}
                                    placeholder="root"
                                />
                            </div>

                            <div className="form-group">
                                <label className="form-label">Password</label>
                                <input
                                    type="password"
                                    name="password"
                                    className="form-input"
                                    value={config.password}
                                    onChange={handleInputChange}
                                    placeholder="Enter password"
                                />
                            </div>
                        </form>

                        <div className="button-group" style={{ marginTop: '1.5rem' }}>
                            <button
                                className="btn btn-secondary"
                                onClick={handleTestConnection}
                                disabled={loading}
                            >
                                <TestTube size={18} />
                                Test Connection
                            </button>
                            <button
                                className="btn btn-primary"
                                onClick={handleSaveConfig}
                                disabled={loading}
                            >
                                <Save size={18} />
                                Save Configuration
                            </button>
                        </div>

                        {/* Test Status */}
                        {testStatus && (
                            <div className={`alert ${testStatus.success ? 'alert-success' : 'alert-error'}`} style={{ marginTop: '1rem' }}>
                                {testStatus.success ? (
                                    <CheckCircle size={18} />
                                ) : (
                                    <AlertCircle size={18} />
                                )}
                                <div>
                                    <strong>{testStatus.message}</strong>
                                    {testStatus.details && <p style={{ margin: '0.25rem 0 0 0', fontSize: '0.875rem' }}>{testStatus.details}</p>}
                                    {testStatus.missing_tables && testStatus.missing_tables.length > 0 && (
                                        <p style={{ margin: '0.25rem 0 0 0', fontSize: '0.875rem' }}>
                                            Missing tables: {testStatus.missing_tables.join(', ')}
                                        </p>
                                    )}
                                </div>
                            </div>
                        )}
                    </div>
                </div>

                {/* Database Statistics */}
                {stats && (
                    <div className="card">
                        <div className="card-header">
                            <Database size={20} />
                            <h2>MySQL Database Statistics</h2>
                        </div>
                        <div className="card-content">
                            <table className="data-table" style={{ width: '100%', borderCollapse: 'separate', borderSpacing: 0 }}>
                                <thead style={{ position: 'sticky', top: 0, zIndex: 1, background: 'var(--gray-50)' }}>
                                    <tr>
                                        <th style={{ borderBottom: '1px solid var(--gray-200)' }}>Table</th>
                                        <th style={{ borderBottom: '1px solid var(--gray-200)' }}>Record Count</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td>Employees</td>
                                        <td>{stats.Employees || 0}</td>
                                    </tr>
                                    <tr>
                                        <td>Training Programmes</td>
                                        <td>{stats.TrainingProgrammes || 0}</td>
                                    </tr>
                                    <tr>
                                        <td>Training Schedules</td>
                                        <td>{stats.TrainingSchedules || 0}</td>
                                    </tr>
                                    <tr>
                                        <td>Training Participation</td>
                                        <td>{stats.TrainingParticipation || 0}</td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                )}

                {/* Data Synchronization */}
                <div className="card">
                    <div className="card-header">
                        <RefreshCw size={20} />
                        <h2>Data Synchronization</h2>
                    </div>
                    <div className="card-content">
                        <p className="form-help-text" style={{ marginBottom: '1rem' }}>
                            Sync data from MySQL database to local SQLite database. This is a one-way sync from MySQL to SQLite.
                        </p>

                        <button
                            className="btn btn-primary"
                            onClick={handleSyncData}
                            disabled={loading}
                        >
                            <RefreshCw size={18} />
                            Sync Data from MySQL
                        </button>

                        {/* Sync Status */}
                        {syncStatus && (
                            <div className={`alert ${syncStatus.success ? 'alert-success' : 'alert-error'}`} style={{ marginTop: '1rem' }}>
                                {syncStatus.success ? (
                                    <CheckCircle size={18} />
                                ) : (
                                    <AlertCircle size={18} />
                                )}
                                <div>
                                    <strong>{syncStatus.message}</strong>
                                    {syncStatus.stats && (
                                        <div style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>
                                            <p>Employees: {syncStatus.stats.employees}</p>
                                            <p>Programmes: {syncStatus.stats.programmes}</p>
                                            <p>Schedules: {syncStatus.stats.schedules}</p>
                                            <p>Participation: {syncStatus.stats.participation}</p>
                                        </div>
                                    )}
                                    {syncStatus.errors && syncStatus.errors.length > 0 && (
                                        <div style={{ marginTop: '0.5rem', fontSize: '0.875rem', color: '#d32f2f' }}>
                                            <strong>Errors:</strong>
                                            <ul style={{ margin: '0.25rem 0 0 1.5rem', padding: 0 }}>
                                                {syncStatus.errors.map((error, idx) => (
                                                    <li key={idx}>{error}</li>
                                                ))}
                                            </ul>
                                        </div>
                                    )}
                                </div>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}

export default DatabaseSettings;
