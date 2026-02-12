import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

const ProtectedRoute = ({ children, requiredRoles = [] }) => {
    const { isAuthenticated, hasAnyRole, loading } = useAuth();

    if (loading) {
        return (
            <div style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                minHeight: '100vh',
                background: 'var(--gray-50)'
            }}>
                <div className="spinner"></div>
            </div>
        );
    }

    if (!isAuthenticated()) {
        return <Navigate to="/login" replace />;
    }

    if (requiredRoles.length > 0 && !hasAnyRole(requiredRoles)) {
        return (
            <div style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                minHeight: '100vh',
                background: 'var(--gray-50)',
                padding: '2rem'
            }}>
                <div className="card" style={{ maxWidth: '500px', textAlign: 'center' }}>
                    <h2 style={{ color: 'var(--error)', marginBottom: '1rem' }}>
                        Access Denied
                    </h2>
                    <p style={{ color: 'var(--gray-600)' }}>
                        You do not have permission to access this page.
                    </p>
                </div>
            </div>
        );
    }

    return children;
};

export default ProtectedRoute;
