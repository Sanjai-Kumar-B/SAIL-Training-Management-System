import React, { useState, useEffect } from 'react';
import { History, Download, Filter, Search } from 'lucide-react';
import { useAuth } from '../contexts/AuthContext';

const AuditTrail = () => {
    const [logs, setLogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [filters, setFilters] = useState({
        table_name: '',
        action: '',
        start_date: '',
        end_date: ''
    });
    const [stats, setStats] = useState(null);
    const { token } = useAuth();

    useEffect(() => {
        loadLogs();
        loadStats();
    }, []);

    const loadLogs = async () => {
        setLoading(true);
        try {
            const params = new URLSearchParams();
            if (filters.table_name) params.append('table_name', filters.table_name);
            if (filters.action) params.append('action', filters.action);
            if (filters.start_date) params.append('start_date', filters.start_date);
            if (filters.end_date) params.append('end_date', filters.end_date);

            const response = await fetch(`http://localhost:5000/api/audit/audit-logs?${params}`, {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
            const data = await response.json();
            setLogs(data.logs || []);
        } catch (err) {
            console.error('Failed to load audit logs:', err);
        } finally {
            setLoading(false);
        }
    };

    const loadStats = async () => {
        try {
            const response = await fetch('http://localhost:5000/api/audit/audit-logs/stats', {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
            const data = await response.json();
            setStats(data);
        } catch (err) {
            console.error('Failed to load stats:', err);
        }
    };

    const handleExport = async (format) => {
        try {
            const params = new URLSearchParams({ format });
            if (filters.table_name) params.append('table_name', filters.table_name);
            if (filters.action) params.append('action', filters.action);
            if (filters.start_date) params.append('start_date', filters.start_date);
            if (filters.end_date) params.append('end_date', filters.end_date);

            const response = await fetch(`http://localhost:5000/api/audit/audit-logs/export?${params}`, {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });

            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `audit_logs.${format}`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);
        } catch (err) {
            console.error('Failed to export logs:', err);
        }
    };

    const getActionColor = (action) => {
        switch (action) {
            case 'CREATE': return 'var(--success)';
            case 'UPDATE': return 'var(--info)';
            case 'DELETE': return 'var(--error)';
            default: return 'var(--gray-600)';
        }
    };

    return (
        <div style={{
            height: 'calc(100vh - var(--header-height) - 4rem)',
            display: 'flex',
            flexDirection: 'column',
            gap: '1rem'
        }}>
            <div className="page-header" style={{ marginBottom: 0 }}>
                <div>
                    <h1 className="page-title">Audit Trail</h1>
                    <p className="page-description">Complete system activity log for compliance and security</p>
                </div>
            </div>

            {/* Statistics Cards */}
            {stats && (
                <div className="grid grid-cols-4" style={{ marginBottom: '1.5rem' }}>
                    <div className="stat-card">
                        <div className="stat-title">Total Logs</div>
                        <div className="stat-value">{stats.total_logs}</div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-title">Last 24 Hours</div>
                        <div className="stat-value">{stats.recent_24h}</div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-title">Most Active Table</div>
                        <div className="stat-value" style={{ fontSize: '1.25rem' }}>
                            {stats.by_table[0]?.TableName || 'N/A'}
                        </div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-title">Most Common Action</div>
                        <div className="stat-value" style={{ fontSize: '1.25rem' }}>
                            {stats.by_action[0]?.Action || 'N/A'}
                        </div>
                    </div>
                </div>
            )}

            {/* Filters */}
            <div className="card" style={{ marginBottom: 0 }}>
                <div className="card-header" style={{ marginBottom: '0.5rem', paddingBottom: '0.5rem' }}>
                    <h3 className="card-title" style={{ fontSize: '0.875rem' }}>
                        <Filter size={16} /> Filters
                    </h3>
                </div>
                <div className="grid grid-cols-4" style={{ gap: '0.75rem' }}>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                        <label style={{ fontSize: '0.75rem', marginBottom: '0.25rem' }}>Table Name</label>
                        <select
                            value={filters.table_name}
                            onChange={(e) => setFilters({ ...filters, table_name: e.target.value })}
                        >
                            <option value="">All Tables</option>
                            <option value="Employees">Employees</option>
                            <option value="TrainingProgrammes">Training Programmes</option>
                            <option value="TrainingSchedules">Training Schedules</option>
                            <option value="Users">Users</option>
                        </select>
                    </div>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                        <label>Action</label>
                        <select
                            value={filters.action}
                            onChange={(e) => setFilters({ ...filters, action: e.target.value })}
                        >
                            <option value="">All Actions</option>
                            <option value="CREATE">Create</option>
                            <option value="UPDATE">Update</option>
                            <option value="DELETE">Delete</option>
                            <option value="VIEW">View</option>
                        </select>
                    </div>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                        <label>Start Date</label>
                        <input
                            type="date"
                            value={filters.start_date}
                            onChange={(e) => setFilters({ ...filters, start_date: e.target.value })}
                        />
                    </div>
                    <div className="form-group" style={{ marginBottom: 0 }}>
                        <label>End Date</label>
                        <input
                            type="date"
                            value={filters.end_date}
                            onChange={(e) => setFilters({ ...filters, end_date: e.target.value })}
                        />
                    </div>
                </div>
                <div style={{ display: 'flex', gap: '0.75rem', marginTop: '1rem' }}>
                    <button className="btn btn-primary" onClick={loadLogs}>
                        <Search size={18} /> Apply Filters
                    </button>
                    <button className="btn btn-outline" onClick={() => handleExport('csv')}>
                        <Download size={18} /> Export CSV
                    </button>
                    <button className="btn btn-outline" onClick={() => handleExport('json')}>
                        <Download size={18} /> Export JSON
                    </button>
                </div>
            </div>

            {/* Audit Logs Table */}
            <div className="card" style={{
                padding: 0,
                overflow: 'hidden',
                flex: 1,
                display: 'flex',
                flexDirection: 'column',
                borderBottom: 'none'
            }}>
                <div className="card-header" style={{ padding: '0.75rem 1.25rem', marginBottom: 0 }}>
                    <h3 className="card-title" style={{ fontSize: '0.875rem' }}>
                        <History size={16} /> Audit Logs
                    </h3>
                </div>
                <div style={{
                    flex: 1,
                    overflow: 'auto',
                    position: 'relative'
                }}>
                    {loading ? (
                        <div style={{ textAlign: 'center', padding: '3rem' }}>
                            <div className="spinner" style={{ margin: '0 auto' }}></div>
                        </div>
                    ) : (
                        <table style={{ minWidth: '100%', borderCollapse: 'separate', borderSpacing: 0 }}>
                            <thead style={{ position: 'sticky', top: 0, zIndex: 1, backgroundColor: 'var(--gray-50)' }}>
                                <tr>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Timestamp</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>User</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Action</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Table</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Record ID</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>IP Address</th>
                                </tr>
                            </thead>
                            <tbody>
                                {logs.length === 0 ? (
                                    <tr>
                                        <td colSpan="6" style={{ textAlign: 'center', padding: '2rem', color: 'var(--gray-500)' }}>
                                            No audit logs found
                                        </td>
                                    </tr>
                                ) : (
                                    logs.map(log => (
                                        <tr key={log.AuditID}>
                                            <td style={{ fontSize: '0.8125rem' }}>
                                                {new Date(log.Timestamp).toLocaleString()}
                                            </td>
                                            <td style={{ fontWeight: 500 }}>{log.Username || 'System'}</td>
                                            <td>
                                                <span style={{
                                                    padding: '0.25rem 0.75rem',
                                                    borderRadius: '9999px',
                                                    fontSize: '0.75rem',
                                                    fontWeight: 600,
                                                    background: `${getActionColor(log.Action)}15`,
                                                    color: getActionColor(log.Action)
                                                }}>
                                                    {log.Action}
                                                </span>
                                            </td>
                                            <td>{log.TableName}</td>
                                            <td>{log.RecordID || '-'}</td>
                                            <td style={{ fontSize: '0.8125rem', color: 'var(--gray-600)' }}>
                                                {log.IPAddress || '-'}
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    )}
                </div>
            </div>
        </div>
    );
};

export default AuditTrail;
