import React, { useState, useEffect } from 'react';
import { Shield, Plus, Edit2, Trash2, CheckCircle, XCircle, AlertCircle } from 'lucide-react';
import { useAuth } from '../contexts/AuthContext';

const UserManagement = () => {
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showModal, setShowModal] = useState(false);
    const [editingUser, setEditingUser] = useState(null);
    const [formData, setFormData] = useState({
        Username: '',
        FullName: '',
        Email: '',
        Role: 'Viewer',
        Password: ''
    });
    const [error, setError] = useState('');
    const { token } = useAuth();

    const roles = ['Admin', 'Training Manager', 'HR', 'Viewer'];

    useEffect(() => {
        loadUsers();
    }, []);

    const loadUsers = async () => {
        try {
            const response = await fetch('http://localhost:5000/api/auth/users', {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
            const data = await response.json();
            setUsers(data);
        } catch (err) {
            console.error('Failed to load users:', err);
        } finally {
            setLoading(false);
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        try {
            const url = editingUser
                ? `http://localhost:5000/api/auth/users/${editingUser.UserID}`
                : 'http://localhost:5000/api/auth/users';

            const method = editingUser ? 'PUT' : 'POST';

            const response = await fetch(url, {
                method,
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify(formData)
            });

            const data = await response.json();

            if (response.ok) {
                setShowModal(false);
                setEditingUser(null);
                setFormData({ Username: '', FullName: '', Email: '', Role: 'Viewer', Password: '' });
                loadUsers();
            } else {
                setError(data.error || 'Operation failed');
            }
        } catch (err) {
            setError('Failed to save user');
        }
    };

    const handleEdit = (user) => {
        setEditingUser(user);
        setFormData({
            Username: user.Username,
            FullName: user.FullName,
            Email: user.Email,
            Role: user.Role,
            Password: ''
        });
        setShowModal(true);
    };

    const handleDelete = async (userId) => {
        if (!confirm('Are you sure you want to deactivate this user?')) return;

        try {
            const response = await fetch(`http://localhost:5000/api/auth/users/${userId}`, {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });

            if (response.ok) {
                loadUsers();
            }
        } catch (err) {
            console.error('Failed to delete user:', err);
        }
    };

    const getRoleBadgeColor = (role) => {
        switch (role) {
            case 'Admin': return 'var(--error)';
            case 'Training Manager': return 'var(--sail-blue)';
            case 'HR': return 'var(--info)';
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
                    <h1 className="page-title">User Management</h1>
                    <p className="page-description">Manage system users and their access permissions</p>
                </div>
            </div>

            <div className="action-strip" style={{ marginBottom: 0 }}>
                <div></div>
                <button
                    className="btn btn-primary"
                    onClick={() => {
                        setEditingUser(null);
                        setFormData({ Username: '', FullName: '', Email: '', Role: 'Viewer', Password: '' });
                        setShowModal(true);
                    }}
                >
                    <Plus size={18} />
                    Add New User
                </button>
            </div>

            <div className="card" style={{
                padding: 0,
                overflow: 'hidden',
                flex: 1,
                display: 'flex',
                flexDirection: 'column',
                borderBottom: 'none'
            }}>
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
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Username</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Full Name</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Email</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Role</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Status</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Last Login</th>
                                    <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {users.map(user => (
                                    <tr key={user.UserID}>
                                        <td style={{ fontWeight: 500 }}>{user.Username}</td>
                                        <td>{user.FullName}</td>
                                        <td>{user.Email}</td>
                                        <td>
                                            <span style={{
                                                padding: '0.25rem 0.75rem',
                                                borderRadius: '9999px',
                                                fontSize: '0.75rem',
                                                fontWeight: 600,
                                                background: `${getRoleBadgeColor(user.Role)}15`,
                                                color: getRoleBadgeColor(user.Role)
                                            }}>
                                                {user.Role}
                                            </span>
                                        </td>
                                        <td>
                                            {user.IsActive ? (
                                                <span style={{ color: 'var(--success)', display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                                                    <CheckCircle size={16} /> Active
                                                </span>
                                            ) : (
                                                <span style={{ color: 'var(--error)', display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                                                    <XCircle size={16} /> Inactive
                                                </span>
                                            )}
                                        </td>
                                        <td style={{ fontSize: '0.8125rem', color: 'var(--gray-600)' }}>
                                            {user.LastLogin ? new Date(user.LastLogin).toLocaleString() : 'Never'}
                                        </td>
                                        <td>
                                            <div style={{ display: 'flex', gap: '0.5rem' }}>
                                                <button
                                                    className="btn btn-ghost btn-sm"
                                                    onClick={() => handleEdit(user)}
                                                >
                                                    <Edit2 size={16} />
                                                </button>
                                                <button
                                                    className="btn btn-ghost btn-sm"
                                                    onClick={() => handleDelete(user.UserID)}
                                                    style={{ color: 'var(--error)' }}
                                                >
                                                    <Trash2 size={16} />
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    )}
                </div>
            </div>

            {/* Modal */}
            {showModal && (
                <div style={{
                    position: 'fixed',
                    top: 0,
                    left: 0,
                    right: 0,
                    bottom: 0,
                    background: 'rgba(0, 0, 0, 0.5)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    zIndex: 1000
                }}>
                    <div className="card" style={{
                        width: '100%',
                        maxWidth: '500px',
                        margin: '1rem'
                    }}>
                        <div className="card-header">
                            <h3 className="card-title">
                                {editingUser ? 'Edit User' : 'Add New User'}
                            </h3>
                            <button
                                className="btn btn-ghost btn-sm"
                                onClick={() => {
                                    setShowModal(false);
                                    setEditingUser(null);
                                    setError('');
                                }}
                            >
                                ×
                            </button>
                        </div>

                        {error && (
                            <div style={{
                                background: 'var(--error-light)',
                                border: '1px solid var(--error)',
                                borderRadius: 'var(--radius)',
                                padding: '0.75rem',
                                marginBottom: '1rem',
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.5rem'
                            }}>
                                <AlertCircle size={18} color="var(--error)" />
                                <span style={{ color: 'var(--error)', fontSize: '0.875rem' }}>{error}</span>
                            </div>
                        )}

                        <form onSubmit={handleSubmit}>
                            <div className="form-group">
                                <label>Username</label>
                                <input
                                    type="text"
                                    value={formData.Username}
                                    onChange={(e) => setFormData({ ...formData, Username: e.target.value })}
                                    required
                                    disabled={!!editingUser}
                                />
                            </div>

                            <div className="form-group">
                                <label>Full Name</label>
                                <input
                                    type="text"
                                    value={formData.FullName}
                                    onChange={(e) => setFormData({ ...formData, FullName: e.target.value })}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label>Email</label>
                                <input
                                    type="email"
                                    value={formData.Email}
                                    onChange={(e) => setFormData({ ...formData, Email: e.target.value })}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label>Role</label>
                                <select
                                    value={formData.Role}
                                    onChange={(e) => setFormData({ ...formData, Role: e.target.value })}
                                    required
                                >
                                    {roles.map(role => (
                                        <option key={role} value={role}>{role}</option>
                                    ))}
                                </select>
                            </div>

                            <div className="form-group">
                                <label>
                                    {editingUser ? 'New Password (leave blank to keep current)' : 'Password'}
                                </label>
                                <input
                                    type="password"
                                    value={formData.Password}
                                    onChange={(e) => setFormData({ ...formData, Password: e.target.value })}
                                    required={!editingUser}
                                    placeholder={editingUser ? 'Leave blank to keep current password' : ''}
                                />
                            </div>

                            <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
                                <button
                                    type="button"
                                    className="btn btn-ghost"
                                    onClick={() => {
                                        setShowModal(false);
                                        setEditingUser(null);
                                        setError('');
                                    }}
                                >
                                    Cancel
                                </button>
                                <button type="submit" className="btn btn-primary">
                                    {editingUser ? 'Update User' : 'Create User'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default UserManagement;
