import React, { useState, useEffect } from 'react';
import { Users, Calendar, CheckCircle, XCircle, Clock, AlertCircle } from 'lucide-react';
import { api } from '../services/api';

const AttendanceManagement = () => {
    const [programs, setPrograms] = useState([]);
    const [selectedProgram, setSelectedProgram] = useState(null);
    const [attendanceDate, setAttendanceDate] = useState(new Date().toISOString().split('T')[0]);
    const [employees, setEmployees] = useState([]);
    const [attendance, setAttendance] = useState([]);
    const [stats, setStats] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');

    // Fetch programs on mount
    useEffect(() => {
        fetchPrograms();
    }, []);

    // Fetch attendance when program changes
    useEffect(() => {
        if (selectedProgram) {
            fetchProgramAttendance();
            fetchAttendanceStats();
        }
    }, [selectedProgram]);

    const fetchPrograms = async () => {
        try {
            const data = await api.getProgrammes();
            setPrograms(data);
        } catch (err) {
            console.error('Failed to fetch programs:', err);
            setError('Failed to load programs');
        }
    };

    const fetchProgramAttendance = async () => {
        if (!selectedProgram) return;

        try {
            setLoading(true);
            const data = await api.getProgramAttendance(selectedProgram.id);
            setAttendance(data);

            // Get all employees for the program (you may need to adjust this based on your API)
            const allEmployees = await api.getEmployees();
            setEmployees(allEmployees);
        } catch (err) {
            console.error('Failed to fetch attendance:', err);
            setError('Failed to load attendance data');
        } finally {
            setLoading(false);
        }
    };

    const fetchAttendanceStats = async () => {
        if (!selectedProgram) return;

        try {
            const statsData = await api.getAttendanceStats(selectedProgram.id);
            setStats(statsData);
        } catch (err) {
            console.error('Failed to fetch stats:', err);
        }
    };

    const handleProgramChange = (e) => {
        const programId = parseInt(e.target.value);
        const program = programs.find(p => p.id === programId);
        setSelectedProgram(program);
        setAttendance([]);
        setStats(null);
    };

    const getEmployeeAttendance = (employeeId) => {
        return attendance.find(a => a.employeeId === employeeId);
    };

    const handleAttendanceToggle = async (employee, status) => {
        if (!selectedProgram) return;

        const existingAttendance = getEmployeeAttendance(employee.EmployeeNumber);

        try {
            if (existingAttendance) {
                // Update existing attendance
                await api.updateAttendance(existingAttendance.id, {
                    status: status,
                    attendanceDate: attendanceDate,
                    remarks: null,
                    modifiedBy: 'admin' // TODO: Get from auth context
                });
            } else {
                // Create new attendance
                await api.recordAttendance({
                    programId: selectedProgram.id,
                    employeeId: employee.EmployeeNumber,
                    employeeName: employee.FullName,
                    status: status,
                    attendanceDate: attendanceDate,
                    remarks: null,
                    recordedBy: 'admin' // TODO: Get from auth context
                });
            }

            // Refresh attendance data
            await fetchProgramAttendance();
            await fetchAttendanceStats();
        } catch (err) {
            console.error('Failed to update attendance:', err);
            alert('Failed to update attendance: ' + err.message);
        }
    };

    const handleBulkAction = async (status) => {
        if (!selectedProgram || !window.confirm(`Mark all employees as ${status}?`)) return;

        try {
            setLoading(true);
            for (const employee of filteredEmployees) {
                await handleAttendanceToggle(employee, status);
            }
        } catch (err) {
            console.error('Bulk action failed:', err);
            alert('Failed to perform bulk action');
        } finally {
            setLoading(false);
        }
    };

    const filteredEmployees = employees.filter(emp =>
        emp.FullName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        emp.EmployeeNumber?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        emp.Department?.toLowerCase().includes(searchTerm.toLowerCase())
    );

    const getStatusColor = (status) => {
        switch (status) {
            case 'PRESENT': return { bg: '#D1FAE5', text: '#065F46', icon: CheckCircle };
            case 'ABSENT': return { bg: '#FEE2E2', text: '#991B1B', icon: XCircle };
            case 'PARTIAL': return { bg: '#FEF3C7', text: '#92400E', icon: Clock };
            case 'ON_LEAVE': return { bg: '#E0E7FF', text: '#3730A3', icon: AlertCircle };
            default: return { bg: '#F3F4F6', text: '#6B7280', icon: Users };
        }
    };

    return (
        <div className="p-6 pb-20">
            {/* Header */}
            <div className="page-header" style={{ marginBottom: '2rem' }}>
                <div>
                    <h1 className="page-title">Attendance Management</h1>
                    <p className="page-description">Mark and manage employee attendance for training programs</p>
                </div>
            </div>

            {/* Program Selection & Date */}
            <div className="card" style={{ marginBottom: '2rem', padding: '1.5rem' }}>
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1.5rem' }}>
                    <div>
                        <label style={{ display: 'block', fontSize: '0.875rem', fontWeight: 600, color: 'var(--gray-700)', marginBottom: '0.5rem' }}>
                            Select Program *
                        </label>
                        <select
                            value={selectedProgram?.id || ''}
                            onChange={handleProgramChange}
                            style={{
                                width: '100%',
                                padding: '0.625rem',
                                border: '1px solid var(--gray-300)',
                                borderRadius: 'var(--radius)',
                                fontSize: '0.875rem'
                            }}
                        >
                            <option value="">-- Select a program --</option>
                            {programs.map(program => (
                                <option key={program.id} value={program.id}>
                                    {program.ProgramCode} - {program.ProgramTitle}
                                </option>
                            ))}
                        </select>
                    </div>

                    <div>
                        <label style={{ display: 'block', fontSize: '0.875rem', fontWeight: 600, color: 'var(--gray-700)', marginBottom: '0.5rem' }}>
                            Attendance Date *
                        </label>
                        <input
                            type="date"
                            value={attendanceDate}
                            onChange={(e) => setAttendanceDate(e.target.value)}
                            style={{
                                width: '100%',
                                padding: '0.625rem',
                                border: '1px solid var(--gray-300)',
                                borderRadius: 'var(--radius)',
                                fontSize: '0.875rem'
                            }}
                        />
                    </div>

                    <div>
                        <label style={{ display: 'block', fontSize: '0.875rem', fontWeight: 600, color: 'var(--gray-700)', marginBottom: '0.5rem' }}>
                            Search Employees
                        </label>
                        <input
                            type="text"
                            placeholder="Search by name, ID, or department..."
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            style={{
                                width: '100%',
                                padding: '0.625rem',
                                border: '1px solid var(--gray-300)',
                                borderRadius: 'var(--radius)',
                                fontSize: '0.875rem'
                            }}
                        />
                    </div>
                </div>
            </div>

            {/* Statistics Summary */}
            {stats && (
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: '1rem', marginBottom: '2rem' }}>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <Users size={24} style={{ color: 'var(--gray-600)', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--gray-900)' }}>{stats.total}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Total</div>
                    </div>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <CheckCircle size={24} style={{ color: 'var(--success)', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--success)' }}>{stats.present}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Present</div>
                    </div>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <XCircle size={24} style={{ color: '#DC2626', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#DC2626' }}>{stats.absent}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Absent</div>
                    </div>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <Clock size={24} style={{ color: '#D97706', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#D97706' }}>{stats.partial}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Partial</div>
                    </div>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <AlertCircle size={24} style={{ color: '#6366F1', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#6366F1' }}>{stats.onLeave}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>On Leave</div>
                    </div>
                </div>
            )}

            {/* Employee Attendance Table */}
            {selectedProgram && (
                <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
                    <div style={{
                        background: 'var(--sail-blue)',
                        color: 'white',
                        padding: '1rem 1.5rem',
                        fontSize: '1rem',
                        fontWeight: 600,
                        borderBottom: '3px solid var(--sail-blue-dark)',
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center'
                    }}>
                        <span>EMPLOYEE ATTENDANCE - {selectedProgram.ProgramTitle}</span>
                        <div style={{ display: 'flex', gap: '0.5rem' }}>
                            <button
                                onClick={() => handleBulkAction('PRESENT')}
                                style={{
                                    padding: '0.5rem 1rem',
                                    background: '#10B981',
                                    color: 'white',
                                    border: 'none',
                                    borderRadius: 'var(--radius)',
                                    fontSize: '0.875rem',
                                    cursor: 'pointer'
                                }}
                            >
                                Mark All Present
                            </button>
                            <button
                                onClick={() => handleBulkAction('ABSENT')}
                                style={{
                                    padding: '0.5rem 1rem',
                                    background: '#EF4444',
                                    color: 'white',
                                    border: 'none',
                                    borderRadius: 'var(--radius)',
                                    fontSize: '0.875rem',
                                    cursor: 'pointer'
                                }}
                            >
                                Mark All Absent
                            </button>
                        </div>
                    </div>

                    {loading ? (
                        <div style={{ padding: '3rem', textAlign: 'center' }}>
                            <div className="spinner"></div>
                        </div>
                    ) : (
                        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                            <thead>
                                <tr style={{ background: 'var(--gray-100)', borderBottom: '2px solid var(--gray-200)' }}>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>EMPLOYEE NO.</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>NAME</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>DEPARTMENT</th>
                                    <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>DESIGNATION</th>
                                    <th style={{ padding: '1rem', textAlign: 'center', fontSize: '0.8125rem', color: 'var(--gray-600)' }}>ATTENDANCE STATUS</th>
                                </tr>
                            </thead>
                            <tbody>
                                {filteredEmployees.length > 0 ? (
                                    filteredEmployees.map((employee, idx) => {
                                        const empAttendance = getEmployeeAttendance(employee.EmployeeNumber);
                                        const currentStatus = empAttendance?.status;

                                        return (
                                            <tr key={employee.EmployeeNumber} style={{ borderBottom: '1px solid var(--gray-100)' }}>
                                                <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-900)', fontWeight: 600 }}>
                                                    {employee.EmployeeNumber}
                                                </td>
                                                <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-900)' }}>
                                                    {employee.FullName}
                                                </td>
                                                <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-600)' }}>
                                                    {employee.Department || 'N/A'}
                                                </td>
                                                <td style={{ padding: '1rem', fontSize: '0.875rem', color: 'var(--gray-600)' }}>
                                                    {employee.Designation || 'N/A'}
                                                </td>
                                                <td style={{ padding: '1rem' }}>
                                                    <div style={{ display: 'flex', gap: '0.5rem', justifyContent: 'center' }}>
                                                        {['PRESENT', 'ABSENT', 'PARTIAL', 'ON_LEAVE'].map(status => {
                                                            const statusConfig = getStatusColor(status);
                                                            const Icon = statusConfig.icon;
                                                            const isActive = currentStatus === status;

                                                            return (
                                                                <button
                                                                    key={status}
                                                                    onClick={() => handleAttendanceToggle(employee, status)}
                                                                    style={{
                                                                        padding: '0.5rem 0.75rem',
                                                                        background: isActive ? statusConfig.bg : 'white',
                                                                        color: isActive ? statusConfig.text : 'var(--gray-600)',
                                                                        border: `1px solid ${isActive ? statusConfig.text : 'var(--gray-300)'}`,
                                                                        borderRadius: 'var(--radius)',
                                                                        fontSize: '0.75rem',
                                                                        fontWeight: isActive ? 700 : 500,
                                                                        cursor: 'pointer',
                                                                        display: 'flex',
                                                                        alignItems: 'center',
                                                                        gap: '0.25rem',
                                                                        transition: 'all 0.2s'
                                                                    }}
                                                                    title={status.replace('_', ' ')}
                                                                >
                                                                    <Icon size={14} />
                                                                    {status === 'ON_LEAVE' ? 'LEAVE' : status}
                                                                </button>
                                                            );
                                                        })}
                                                    </div>
                                                </td>
                                            </tr>
                                        );
                                    })
                                ) : (
                                    <tr>
                                        <td colSpan="5" style={{ padding: '3rem', textAlign: 'center', color: 'var(--gray-500)', fontSize: '0.875rem' }}>
                                            {selectedProgram ? 'No employees found' : 'Please select a program to view employees'}
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    )}
                </div>
            )}

            {error && (
                <div style={{
                    marginTop: '1rem',
                    padding: '1rem',
                    background: '#FEE2E2',
                    border: '1px solid #FCA5A5',
                    borderRadius: 'var(--radius)',
                    color: '#991B1B',
                    fontSize: '0.875rem'
                }}>
                    {error}
                </div>
            )}
        </div>
    );
};

export default AttendanceManagement;
