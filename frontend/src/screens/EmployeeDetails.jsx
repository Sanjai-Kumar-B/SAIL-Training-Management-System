import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { User, Mail, Phone, MapPin, Calendar, Briefcase, Award, ArrowLeft, Edit, Trash2 } from 'lucide-react';
import { api } from '../services/api';

const EmployeeDetails = () => {
    const { employeeNumber } = useParams();  // Changed from 'id' to 'employeeNumber'
    const navigate = useNavigate();
    const [profile, setProfile] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        fetchEmployeeProfile();
    }, [employeeNumber]);

    const fetchEmployeeProfile = async () => {
        try {
            setLoading(true);
            const data = await api.getEmployeeProfile(employeeNumber);
            setProfile(data);
        } catch (err) {
            console.error(err);
            setError('Failed to load employee profile');
        } finally {
            setLoading(false);
        }
    };

    // Helper to format NULL values
    const formatValue = (value) => value || 'N/A';

    // Helper to format dates
    const formatDate = (dateString) => {
        if (!dateString) return 'N/A';
        return new Date(dateString).toLocaleDateString('en-IN', {
            day: '2-digit',
            month: 'short',
            year: 'numeric'
        });
    };

    if (loading) return (
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '400px' }}>
            <div className="spinner"></div>
        </div>
    );

    if (error || !profile) return (
        <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
            <p style={{ color: 'var(--gray-500)' }}>{error || 'Employee not found'}</p>
            <button className="btn btn-outline" onClick={() => navigate('/employees')}>
                <ArrowLeft size={18} /> Back to Employees
            </button>
        </div>
    );

    return (
        <div className="p-6 pb-20">
            <div className="page-header" style={{ marginBottom: '2rem', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                <div className="flex items-center gap-4">
                    <button className="btn btn-ghost" onClick={() => navigate('/employees')} style={{
                        padding: '0.5rem',
                        background: 'white',
                        border: '1px solid var(--gray-300)',
                        borderRadius: 'var(--radius)'
                    }}>
                        <ArrowLeft size={20} />
                    </button>
                    <div>
                        <h1 className="page-title" style={{ fontSize: '1.75rem', marginBottom: '0.25rem' }}>
                            {formatValue(profile.employeeName)}
                        </h1>
                        <p className="page-description" style={{ fontSize: '0.9375rem', color: 'var(--gray-600)' }}>
                            <span style={{ fontWeight: 600 }}>Employee Number:</span> {profile.employeeNumber}
                        </p>
                    </div>
                </div>

                <div style={{ display: 'flex', gap: '0.75rem' }}>
                    <button className="btn btn-outline" onClick={() => api.exportEmployeePDF(employeeNumber)} style={{ padding: '0.5rem 1.25rem' }}>
                        <Briefcase size={16} />
                        <span>Export PDF</span>
                    </button>
                    <button className="btn btn-primary" style={{ padding: '0.5rem 1.25rem' }}>
                        <Edit size={16} />
                        <span>Edit Details</span>
                    </button>
                </div>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
                {/* Training Summary Cards */}
                <div style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(3, 1fr)',
                    gap: '1.5rem'
                }}>
                    <div className="card" style={{ padding: '1.5rem', textAlign: 'center' }}>
                        <Award size={32} style={{ color: 'var(--sail-blue)', margin: '0 auto 0.75rem' }} />
                        <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--gray-900)' }}>
                            {profile.totalTrainings || 0}
                        </div>
                        <div style={{ fontSize: '0.875rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>
                            Total Trainings
                        </div>
                    </div>
                    <div className="card" style={{ padding: '1.5rem', textAlign: 'center' }}>
                        <Award size={32} style={{ color: 'var(--success)', margin: '0 auto 0.75rem' }} />
                        <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--gray-900)' }}>
                            {profile.trainingsThisYear || 0}
                        </div>
                        <div style={{ fontSize: '0.875rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>
                            This Year
                        </div>
                    </div>
                    <div className="card" style={{ padding: '1.5rem', textAlign: 'center' }}>
                        <Award size={32} style={{ color: 'var(--warning)', margin: '0 auto 0.75rem' }} />
                        <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--gray-900)' }}>
                            {profile.totalTrainingHours || 0}h
                        </div>
                        <div style={{ fontSize: '0.875rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>
                            Total Hours
                        </div>
                    </div>
                </div>

                {/* Employee Information Section */}
                <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
                    <div style={{
                        background: 'var(--sail-blue)',
                        color: 'white',
                        padding: '1rem 1.5rem',
                        fontSize: '1rem',
                        fontWeight: 600,
                        borderBottom: '3px solid var(--sail-blue-dark)'
                    }}>
                        EMPLOYEE PERSONAL & PROFESSIONAL DETAILS
                    </div>
                    <div style={{ padding: '1.5rem' }}>
                        <div style={{
                            display: 'grid',
                            gridTemplateColumns: 'repeat(4, 1fr)',
                            gap: '0',
                            border: '1px solid var(--gray-200)',
                            borderRadius: 'var(--radius-sm)'
                        }}>
                            {[
                                { label: 'Full Name', value: profile.employeeName },
                                { label: 'Employee No.', value: profile.employeeNumber },
                                { label: 'Designation', value: profile.designation },
                                { label: 'Department', value: profile.department },
                                { label: 'Grade', value: profile.grade },
                                { label: 'Category', value: profile.category },
                                { label: 'Status', value: profile.status, status: true },
                                { label: 'Date of Joining', value: formatDate(profile.dateOfJoining) },
                                { label: 'Email', value: profile.email },
                                { label: 'Phone', value: profile.phone },
                                { label: 'Location', value: profile.location },
                                { label: 'Last Updated', value: formatDate(new Date()) }
                            ].map((item, idx) => (
                                <div key={idx} style={{
                                    padding: '0.75rem 1rem',
                                    borderBottom: idx < 8 ? '1px solid var(--gray-200)' : 'none',
                                    borderRight: (idx + 1) % 4 !== 0 ? '1px solid var(--gray-200)' : 'none',
                                    background: (Math.floor(idx / 4) % 2 === 0) ? 'var(--gray-50)' : 'white'
                                }}>
                                    <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase', marginBottom: '0.25rem' }}>
                                        {item.label}
                                    </div>
                                    <div style={{
                                        fontWeight: 600,
                                        fontSize: '0.9375rem',
                                        color: item.status ? (item.value === 'ACTIVE' ? 'var(--success)' : 'var(--warning)') : 'var(--gray-900)'
                                    }}>
                                        {formatValue(item.value)}
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>

                {/* Training History Section */}
                <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
                    <div style={{
                        background: 'var(--sail-blue)',
                        color: 'white',
                        padding: '1rem 1.5rem',
                        fontSize: '1rem',
                        fontWeight: 600,
                        borderBottom: '3px solid var(--sail-blue-dark)'
                    }}>
                        RECORD OF TRAINING PARTICIPATION
                    </div>
                    <div style={{ padding: '0' }}>
                        <table style={{ width: '100%', borderCollapse: 'collapse', marginBottom: '0' }}>
                            <thead>
                                <tr style={{ background: 'var(--gray-100)', borderBottom: '2px solid var(--gray-200)' }}>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>TYPE</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>PROGRAM CODE</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>PROGRAM TITLE</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>CATEGORY</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>COMPLETION DATE</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>DURATION</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>STATUS</th>
                                </tr>
                            </thead>
                            <tbody>
                                {profile.trainingHistory && profile.trainingHistory.length > 0 ? (
                                    profile.trainingHistory.map((training, idx) => (
                                        <tr key={training.id} style={{
                                            borderBottom: '1px solid var(--gray-100)',
                                            background: training.isLegacyRecord ? '#FFFBEB' : 'white'
                                        }}>
                                            <td style={{ padding: '1rem' }}>
                                                {training.isLegacyRecord && (
                                                    <span style={{
                                                        display: 'inline-block',
                                                        padding: '0.25rem 0.75rem',
                                                        background: '#FCD34D',
                                                        color: '#78350F',
                                                        borderRadius: '4px',
                                                        fontSize: '0.75rem',
                                                        fontWeight: 700,
                                                        letterSpacing: '0.5px'
                                                    }}>
                                                        LEGACY
                                                    </span>
                                                )}
                                            </td>
                                            <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-900)' }}>
                                                {formatValue(training.programCode)}
                                            </td>
                                            <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-900)', fontWeight: 600 }}>
                                                {formatValue(training.programTitle)}
                                            </td>
                                            <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-600)' }}>
                                                {formatValue(training.programCategory)}
                                            </td>
                                            <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-600)' }}>
                                                {formatDate(training.completionDate)}
                                            </td>
                                            <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-600)' }}>
                                                {training.durationHours ? `${training.durationHours}h` : 'N/A'}
                                            </td>
                                            <td style={{ padding: '1rem' }}>
                                                <span style={{
                                                    display: 'inline-block',
                                                    padding: '0.25rem 0.75rem',
                                                    background: training.attendanceStatus === 'PRESENT' ? '#D1FAE5' : '#FEE2E2',
                                                    color: training.attendanceStatus === 'PRESENT' ? '#065F46' : '#991B1B',
                                                    borderRadius: '4px',
                                                    fontSize: '0.75rem',
                                                    fontWeight: 600
                                                }}>
                                                    {formatValue(training.attendanceStatus)}
                                                </span>
                                            </td>
                                        </tr>
                                    ))
                                ) : (
                                    <tr style={{ borderBottom: '1px solid var(--gray-100)' }}>
                                        <td colSpan="7" style={{ padding: '3rem', textAlign: 'center', color: 'var(--gray-500)', fontSize: '0.875rem' }}>
                                            No training records found for this employee.
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            {/* Footer / Certification */}
            <div style={{
                marginTop: '1.5rem',
                padding: '1rem',
                background: '#F8FAFC',
                border: '1px solid var(--gray-200)',
                borderRadius: 'var(--radius)',
                fontSize: '0.8125rem',
                color: 'var(--gray-600)',
                textAlign: 'center'
            }}>
                This is a system-generated record from the SAIL Training Management Portal.
                Data accurate as of {new Date().toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })}.
                {profile.trainingHistory && profile.trainingHistory.some(t => t.isLegacyRecord) && (
                    <span style={{ display: 'block', marginTop: '0.5rem', fontStyle: 'italic' }}>
                        Records marked as LEGACY are historical data migrated from the previous system and are read-only.
                    </span>
                )}
            </div>
        </div>
    );
};

export default EmployeeDetails;
