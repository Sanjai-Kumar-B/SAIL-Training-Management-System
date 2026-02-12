import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Lock, User, AlertCircle } from 'lucide-react';

const Login = ({ onLogin }) => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setLoading(true);

        try {
            const response = await fetch('http://localhost:5000/api/auth/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ username, password }),
            });

            const data = await response.json();

            if (response.ok) {
                // Store token and user info
                localStorage.setItem('token', data.token);
                localStorage.setItem('user', JSON.stringify(data.user));

                // Call onLogin callback
                if (onLogin) {
                    onLogin(data.user, data.token);
                }

                // Redirect to dashboard
                navigate('/');
            } else {
                setError(data.error || 'Login failed');
            }
        } catch (err) {
            setError('Unable to connect to server. Please try again.');
            console.error('Login error:', err);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div style={{
            minHeight: '100vh',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            background: 'linear-gradient(135deg, var(--sail-blue-dark) 0%, var(--sail-blue) 50%, var(--sail-blue-light) 100%)',
            padding: '2rem'
        }}>
            <div style={{
                background: 'var(--white)',
                borderRadius: 'var(--radius-lg)',
                boxShadow: '0 20px 60px rgba(0, 0, 0, 0.3)',
                width: '100%',
                maxWidth: '450px',
                overflow: 'hidden'
            }}>
                {/* Header */}
                <div style={{
                    background: 'var(--sail-blue)',
                    padding: '2rem',
                    textAlign: 'center',
                    borderBottom: '4px solid var(--sail-accent)'
                }}>
                    <img
                        src="/sail-logo.png"
                        alt="SAIL Logo"
                        style={{
                            height: '60px',
                            marginBottom: '1rem',
                            filter: 'brightness(0) invert(1)'
                        }}
                        onError={(e) => {
                            e.target.style.display = 'none';
                        }}
                    />
                    <h1 style={{
                        color: 'var(--white)',
                        fontSize: '1.5rem',
                        fontWeight: 700,
                        marginBottom: '0.5rem'
                    }}>
                        Training Management System
                    </h1>
                    <p style={{
                        color: 'rgba(255, 255, 255, 0.9)',
                        fontSize: '0.875rem',
                        textTransform: 'uppercase',
                        letterSpacing: '0.1em'
                    }}>
                        Steel Authority of India Limited
                    </p>
                </div>

                {/* Login Form */}
                <div style={{ padding: '2.5rem' }}>
                    <div style={{
                        textAlign: 'center',
                        marginBottom: '2rem'
                    }}>
                        <h2 style={{
                            fontSize: '1.25rem',
                            fontWeight: 600,
                            color: 'var(--gray-900)',
                            marginBottom: '0.5rem'
                        }}>
                            Sign In
                        </h2>
                        <p style={{
                            fontSize: '0.875rem',
                            color: 'var(--gray-600)'
                        }}>
                            Enter your credentials to access the system
                        </p>
                    </div>

                    {error && (
                        <div style={{
                            background: 'var(--error-light)',
                            border: '1px solid var(--error)',
                            borderRadius: 'var(--radius)',
                            padding: '0.875rem',
                            marginBottom: '1.5rem',
                            display: 'flex',
                            alignItems: 'center',
                            gap: '0.75rem'
                        }}>
                            <AlertCircle size={20} color="var(--error)" />
                            <span style={{
                                color: 'var(--error)',
                                fontSize: '0.875rem',
                                fontWeight: 500
                            }}>
                                {error}
                            </span>
                        </div>
                    )}

                    <form onSubmit={handleSubmit}>
                        <div className="form-group">
                            <label htmlFor="username">Username</label>
                            <div style={{ position: 'relative' }}>
                                <User
                                    size={18}
                                    style={{
                                        position: 'absolute',
                                        left: '0.875rem',
                                        top: '50%',
                                        transform: 'translateY(-50%)',
                                        color: 'var(--gray-400)'
                                    }}
                                />
                                <input
                                    id="username"
                                    type="text"
                                    value={username}
                                    onChange={(e) => setUsername(e.target.value)}
                                    placeholder="Enter your username"
                                    required
                                    autoFocus
                                    style={{
                                        paddingLeft: '2.75rem'
                                    }}
                                />
                            </div>
                        </div>

                        <div className="form-group">
                            <label htmlFor="password">Password</label>
                            <div style={{ position: 'relative' }}>
                                <Lock
                                    size={18}
                                    style={{
                                        position: 'absolute',
                                        left: '0.875rem',
                                        top: '50%',
                                        transform: 'translateY(-50%)',
                                        color: 'var(--gray-400)'
                                    }}
                                />
                                <input
                                    id="password"
                                    type="password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    placeholder="Enter your password"
                                    required
                                    style={{
                                        paddingLeft: '2.75rem'
                                    }}
                                />
                            </div>
                        </div>

                        <button
                            type="submit"
                            className="btn btn-primary w-full btn-lg"
                            disabled={loading}
                            style={{
                                marginTop: '1.5rem',
                                fontSize: '1rem',
                                fontWeight: 600
                            }}
                        >
                            {loading ? 'Signing in...' : 'Sign In'}
                        </button>
                    </form>

                    <div style={{
                        marginTop: '2rem',
                        padding: '1rem',
                        background: 'var(--gray-50)',
                        borderRadius: 'var(--radius)',
                        border: '1px solid var(--gray-200)'
                    }}>
                        <p style={{
                            fontSize: '0.75rem',
                            color: 'var(--gray-600)',
                            textAlign: 'center',
                            marginBottom: '0.5rem'
                        }}>
                            <strong>Default Credentials:</strong>
                        </p>
                        <p style={{
                            fontSize: '0.75rem',
                            color: 'var(--gray-600)',
                            textAlign: 'center',
                            fontFamily: 'monospace'
                        }}>
                            Username: <strong>admin</strong> | Password: <strong>admin123</strong>
                        </p>
                    </div>
                </div>

                {/* Footer */}
                <div style={{
                    background: 'var(--gray-50)',
                    padding: '1rem',
                    borderTop: '1px solid var(--gray-200)',
                    textAlign: 'center'
                }}>
                    <p style={{
                        fontSize: '0.75rem',
                        color: 'var(--gray-500)'
                    }}>
                        © 2026 Steel Authority of India Limited. All rights reserved.
                    </p>
                </div>
            </div>
        </div>
    );
};

export default Login;
