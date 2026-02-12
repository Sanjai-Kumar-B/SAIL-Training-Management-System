import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { User, Mail, Phone, MapPin, Calendar, Briefcase, Award, ArrowLeft, Edit, Trash2 } from 'lucide-react';
import { api } from '../services/api';

const EmployeeDetails = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [employee, setEmployee] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        fetchEmployeeDetails();
    }, [id]);

    const fetchEmployeeDetails = async () => {
        try {
            setLoading(true);
            const data = await api.getEmployee(id);
            setEmployee(data);
        } catch (err) {
            console.error(err);
            setError('Failed to load employee details');
        } finally {
            setLoading(false);
        }
    };

    if (loading) return (
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '400px' }}>
            <div className="spinner"></div>
        </div>
    );

    if (error || !employee) return (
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
                        <h1 className="page-title" style={{ fontSize: '1.75rem', marginBottom: '0.25rem' }}>{employee.FullName}</h1>
                        <p className="page-description" style={{ fontSize: '0.9375rem', color: 'var(--gray-600)' }}>
                            <span style={{ fontWeight: 600 }}>Employee Number:</span> {employee.EmployeeNumber}
                        </p>
                    </div>
                </div>

                <div style={{ display: 'flex', gap: '0.75rem' }}>
                    <button className="btn btn-outline" onClick={() => api.exportEmployeePDF(id)} style={{ padding: '0.5rem 1.25rem' }}>
                        <Briefcase size={16} />
                        <span>Export PDF</span>
                    </button>
                    <button className="btn btn-primary" style={{ padding: '0.5rem 1.25rem' }}>
                        <Edit size={16} />
                        <span>Edit Details</span>
                    </button>
                    <button className="btn btn-ghost" style={{
                        color: '#DC2626',
                        padding: '0.5rem 1.25rem',
                        background: '#FEE2E2',
                        border: '1px solid #FECACA'
                    }}>
                        <Trash2 size={16} />
                        <span>Delete</span>
                    </button>
                </div>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
                {/* Formal Employee Information Section */}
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
                                { label: 'Full Name', value: employee.FullName },
                                { label: 'Employee No.', value: employee.EmployeeNumber },
                                { label: 'Designation', value: employee.Designation },
                                { label: 'Department', value: employee.Department },
                                { label: 'Grade', value: employee.Grade },
                                { label: 'Category', value: employee.Category },
                                { label: 'Gender', value: employee.Gender },
                                { label: 'Date of Joining', value: employee.DateOfJoining },
                                { label: 'Employee Type', value: employee.IsExecutive ? 'Executive' : 'Non-Executive' },
                                { label: 'Staff Class', value: employee.Staff + ' Staff' },
                                { label: 'Current Status', value: employee.Status, status: true },
                                { label: 'Social Category', value: employee.Category }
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
                                        color: item.status ? (item.value === 'Active' ? 'var(--success)' : 'var(--warning)') : 'var(--gray-900)'
                                    }}>
                                        {item.value || 'N/A'}
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>

                {/* Formal Training History Section */}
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
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>S.NO</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>PROGRAMME NAME</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>START DATE</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>END DATE</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>DURATION</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>MODE</th>
                                </tr>
                            </thead>
                            <tbody>
                                {/* Placeholder for actual participation data */}
                                <tr style={{ borderBottom: '1px solid var(--gray-100)' }}>
                                    <td colSpan="6" style={{ padding: '3rem', textAlign: 'center', color: 'var(--gray-500)', fontSize: '0.875rem' }}>
                                        No training records found for this employee.
                                    </td>
                                </tr>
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
            </div>
        </div>
    );
};

export default EmployeeDetails;
