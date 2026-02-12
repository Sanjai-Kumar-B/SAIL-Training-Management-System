import React, { useState, useEffect } from 'react';
import { Users, UserPlus, UserMinus, CheckCircle, XCircle, Clock, AlertCircle } from 'lucide-react';
import { api } from '../services/api';

const NominationManagement = () => {
    const [programs, setPrograms] = useState([]);
    const [selectedProgram, setSelectedProgram] = useState(null);
    const [schedules, setSchedules] = useState([]);
    const [selectedSchedule, setSelectedSchedule] = useState(null);
    const [allEmployees, setAllEmployees] = useState([]);
    const [nominations, setNominations] = useState([]);
    const [stats, setStats] = useState(null);
    const [loading, setLoading] = useState(false);
    const [searchTerm, setSearchTerm] = useState('');
    const [selectedEmployees, setSelectedEmployees] = useState([]);

    // Fetch programs on mount
    useEffect(() => {
        fetchPrograms();
        fetchEmployees();
    }, []);

    // Fetch schedules when program changes
    useEffect(() => {
        if (selectedProgram) {
            fetchSchedules();
        }
    }, [selectedProgram]);

    // Fetch nominations when schedule changes
    useEffect(() => {
        if (selectedSchedule) {
            fetchNominations();
            fetchStats();
        }
    }, [selectedSchedule]);

    const fetchPrograms = async () => {
        try {
            const data = await api.getProgrammes();
            setPrograms(data);
        } catch (err) {
            console.error('Failed to fetch programs:', err);
        }
    };

    const fetchSchedules = async () => {
        try {
            // For now, using program ID as schedule ID
            // In a real implementation, you'd fetch actual schedules
            setSchedules([{ id: selectedProgram.id, name: 'Default Schedule' }]);
        } catch (err) {
            console.error('Failed to fetch schedules:', err);
        }
    };

    const fetchEmployees = async () => {
        try {
            const data = await api.getEmployees();
            setAllEmployees(data);
        } catch (err) {
            console.error('Failed to fetch employees:', err);
        }
    };

    const fetchNominations = async () => {
        if (!selectedSchedule) return;

        try {
            setLoading(true);
            const data = await api.getScheduleNominations(selectedSchedule.id);
            setNominations(data);
        } catch (err) {
            console.error('Failed to fetch nominations:', err);
        } finally {
            setLoading(false);
        }
    };

    const fetchStats = async () => {
        if (!selectedSchedule) return;

        try {
            const statsData = await api.getNominationStats(selectedSchedule.id);
            setStats(statsData);
        } catch (err) {
            console.error('Failed to fetch stats:', err);
        }
    };

    const handleProgramChange = (e) => {
        const programId = parseInt(e.target.value);
        const program = programs.find(p => p.id === programId);
        setSelectedProgram(program);
        setSelectedSchedule(null);
        setNominations([]);
        setStats(null);
    };

    const handleScheduleChange = (e) => {
        const scheduleId = parseInt(e.target.value);
        const schedule = schedules.find(s => s.id === scheduleId);
        setSelectedSchedule(schedule);
    };

    const isEmployeeNominated = (employeeNumber) => {
        return nominations.some(n => n.employeeNumber === employeeNumber);
    };

    const handleNominate = async (employee) => {
        if (!selectedProgram || !selectedSchedule) return;

        try {
            await api.nominateEmployee({
                programId: selectedProgram.id,
                programCode: selectedProgram.ProgramCode,
                programTitle: selectedProgram.ProgramTitle,
                scheduleId: selectedSchedule.id,
                employeeNumber: employee.EmployeeNumber,
                nominatedBy: 'admin', // TODO: Get from auth context
                remarks: null
            });

            await fetchNominations();
            await fetchStats();
        } catch (err) {
            console.error('Failed to nominate employee:', err);
            alert('Failed to nominate employee: ' + err.message);
        }
    };

    const handleRemoveNomination = async (nomination) => {
        if (!window.confirm(`Remove nomination for ${nomination.employeeName}?`)) return;

        try {
            await api.removeNomination(nomination.id, 'admin'); // TODO: Get from auth context
            await fetchNominations();
            await fetchStats();
        } catch (err) {
            console.error('Failed to remove nomination:', err);
            alert('Failed to remove nomination: ' + err.message);
        }
    };

    const handleBulkNominate = async () => {
        if (!selectedProgram || !selectedSchedule || selectedEmployees.length === 0) return;
        if (!window.confirm(`Nominate ${selectedEmployees.length} employees?`)) return;

        try {
            setLoading(true);
            await api.bulkNominate({
                programId: selectedProgram.id,
                programCode: selectedProgram.ProgramCode,
                programTitle: selectedProgram.ProgramTitle,
                scheduleId: selectedSchedule.id,
                employeeNumbers: selectedEmployees,
                nominatedBy: 'admin', // TODO: Get from auth context
                remarks: 'Bulk nomination'
            });

            setSelectedEmployees([]);
            await fetchNominations();
            await fetchStats();
        } catch (err) {
            console.error('Bulk nomination failed:', err);
            alert('Failed to perform bulk nomination');
        } finally {
            setLoading(false);
        }
    };

    const toggleEmployeeSelection = (employeeNumber) => {
        setSelectedEmployees(prev =>
            prev.includes(employeeNumber)
                ? prev.filter(e => e !== employeeNumber)
                : [...prev, employeeNumber]
        );
    };

    const availableEmployees = allEmployees.filter(emp =>
        !isEmployeeNominated(emp.EmployeeNumber) &&
        (emp.FullName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
            emp.EmployeeNumber?.toLowerCase().includes(searchTerm.toLowerCase()) ||
            emp.Department?.toLowerCase().includes(searchTerm.toLowerCase()))
    );

    const getStatusColor = (status) => {
        switch (status) {
            case 'NOMINATED': return { bg: '#FEF3C7', text: '#92400E', icon: Clock };
            case 'CONFIRMED': return { bg: '#D1FAE5', text: '#065F46', icon: CheckCircle };
            case 'CANCELLED': return { bg: '#FEE2E2', text: '#991B1B', icon: XCircle };
            case 'WITHDRAWN': return { bg: '#E0E7FF', text: '#3730A3', icon: AlertCircle };
            default: return { bg: '#F3F4F6', text: '#6B7280', icon: Users };
        }
    };

    return (
        <div className="p-6 pb-20">
            {/* Header */}
            <div className="page-header" style={{ marginBottom: '2rem' }}>
                <div>
                    <h1 className="page-title">Nomination Management</h1>
                    <p className="page-description">Nominate employees for training programs</p>
                </div>
            </div>

            {/* Program & Schedule Selection */}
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
                            Select Schedule *
                        </label>
                        <select
                            value={selectedSchedule?.id || ''}
                            onChange={handleScheduleChange}
                            disabled={!selectedProgram}
                            style={{
                                width: '100%',
                                padding: '0.625rem',
                                border: '1px solid var(--gray-300)',
                                borderRadius: 'var(--radius)',
                                fontSize: '0.875rem',
                                opacity: !selectedProgram ? 0.5 : 1
                            }}
                        >
                            <option value="">-- Select a schedule --</option>
                            {schedules.map(schedule => (
                                <option key={schedule.id} value={schedule.id}>
                                    {schedule.name}
                                </option>
                            ))}
                        </select>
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
                        <Clock size={24} style={{ color: '#D97706', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#D97706' }}>{stats.nominated}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Nominated</div>
                    </div>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <CheckCircle size={24} style={{ color: 'var(--success)', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--success)' }}>{stats.confirmed}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Confirmed</div>
                    </div>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <XCircle size={24} style={{ color: '#DC2626', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#DC2626' }}>{stats.cancelled}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Cancelled</div>
                    </div>
                    <div className="card" style={{ padding: '1rem', textAlign: 'center' }}>
                        <AlertCircle size={24} style={{ color: '#6366F1', margin: '0 auto 0.5rem' }} />
                        <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#6366F1' }}>{stats.withdrawn}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>Withdrawn</div>
                    </div>
                </div>
            )}

            {/* Two-Column Layout */}
            {selectedSchedule && (
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
                    {/* Available Employees */}
                    <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
                        <div style={{
                            background: 'var(--gray-100)',
                            padding: '1rem 1.5rem',
                            borderBottom: '2px solid var(--gray-200)',
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center'
                        }}>
                            <span style={{ fontWeight: 600, fontSize: '0.9375rem' }}>
                                AVAILABLE EMPLOYEES ({availableEmployees.length})
                            </span>
                            {selectedEmployees.length > 0 && (
                                <button
                                    onClick={handleBulkNominate}
                                    style={{
                                        padding: '0.5rem 1rem',
                                        background: 'var(--sail-blue)',
                                        color: 'white',
                                        border: 'none',
                                        borderRadius: 'var(--radius)',
                                        fontSize: '0.875rem',
                                        cursor: 'pointer',
                                        display: 'flex',
                                        alignItems: 'center',
                                        gap: '0.5rem'
                                    }}
                                >
                                    <UserPlus size={16} />
                                    Nominate Selected ({selectedEmployees.length})
                                </button>
                            )}
                        </div>
                        <div style={{ maxHeight: '500px', overflowY: 'auto', padding: '1rem' }}>
                            {availableEmployees.length > 0 ? (
                                availableEmployees.map(employee => (
                                    <div
                                        key={employee.EmployeeNumber}
                                        style={{
                                            padding: '1rem',
                                            border: '1px solid var(--gray-200)',
                                            borderRadius: 'var(--radius)',
                                            marginBottom: '0.75rem',
                                            display: 'flex',
                                            justifyContent: 'space-between',
                                            alignItems: 'center',
                                            background: selectedEmployees.includes(employee.EmployeeNumber) ? '#EFF6FF' : 'white'
                                        }}
                                    >
                                        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', flex: 1 }}>
                                            <input
                                                type="checkbox"
                                                checked={selectedEmployees.includes(employee.EmployeeNumber)}
                                                onChange={() => toggleEmployeeSelection(employee.EmployeeNumber)}
                                                style={{ width: '18px', height: '18px', cursor: 'pointer' }}
                                            />
                                            <div>
                                                <div style={{ fontWeight: 600, fontSize: '0.875rem', color: 'var(--gray-900)' }}>
                                                    {employee.FullName}
                                                </div>
                                                <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>
                                                    {employee.EmployeeNumber} • {employee.Department || 'N/A'}
                                                </div>
                                            </div>
                                        </div>
                                        <button
                                            onClick={() => handleNominate(employee)}
                                            style={{
                                                padding: '0.5rem 0.75rem',
                                                background: 'var(--sail-blue)',
                                                color: 'white',
                                                border: 'none',
                                                borderRadius: 'var(--radius)',
                                                fontSize: '0.75rem',
                                                cursor: 'pointer',
                                                display: 'flex',
                                                alignItems: 'center',
                                                gap: '0.25rem'
                                            }}
                                        >
                                            <UserPlus size={14} />
                                            Nominate
                                        </button>
                                    </div>
                                ))
                            ) : (
                                <div style={{ textAlign: 'center', padding: '3rem', color: 'var(--gray-500)', fontSize: '0.875rem' }}>
                                    {searchTerm ? 'No employees found matching your search' : 'All employees have been nominated'}
                                </div>
                            )}
                        </div>
                    </div>

                    {/* Nominated Employees */}
                    <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
                        <div style={{
                            background: 'var(--sail-blue)',
                            color: 'white',
                            padding: '1rem 1.5rem',
                            borderBottom: '3px solid var(--sail-blue-dark)'
                        }}>
                            <span style={{ fontWeight: 600, fontSize: '0.9375rem' }}>
                                NOMINATED EMPLOYEES ({nominations.length})
                            </span>
                        </div>
                        <div style={{ maxHeight: '500px', overflowY: 'auto', padding: '1rem' }}>
                            {nominations.length > 0 ? (
                                nominations.map(nomination => {
                                    const statusConfig = getStatusColor(nomination.status);
                                    const StatusIcon = statusConfig.icon;

                                    return (
                                        <div
                                            key={nomination.id}
                                            style={{
                                                padding: '1rem',
                                                border: '1px solid var(--gray-200)',
                                                borderRadius: 'var(--radius)',
                                                marginBottom: '0.75rem',
                                                background: 'white'
                                            }}
                                        >
                                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.5rem' }}>
                                                <div>
                                                    <div style={{ fontWeight: 600, fontSize: '0.875rem', color: 'var(--gray-900)' }}>
                                                        {nomination.employeeName}
                                                    </div>
                                                    <div style={{ fontSize: '0.75rem', color: 'var(--gray-600)', marginTop: '0.25rem' }}>
                                                        {nomination.employeeNumber} • {nomination.department || 'N/A'}
                                                    </div>
                                                </div>
                                                <div style={{
                                                    padding: '0.25rem 0.75rem',
                                                    background: statusConfig.bg,
                                                    color: statusConfig.text,
                                                    borderRadius: 'var(--radius)',
                                                    fontSize: '0.75rem',
                                                    fontWeight: 600,
                                                    display: 'flex',
                                                    alignItems: 'center',
                                                    gap: '0.25rem'
                                                }}>
                                                    <StatusIcon size={12} />
                                                    {nomination.status}
                                                </div>
                                            </div>
                                            <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.75rem' }}>
                                                <button
                                                    onClick={() => handleRemoveNomination(nomination)}
                                                    style={{
                                                        padding: '0.5rem 0.75rem',
                                                        background: '#FEE2E2',
                                                        color: '#991B1B',
                                                        border: '1px solid #FCA5A5',
                                                        borderRadius: 'var(--radius)',
                                                        fontSize: '0.75rem',
                                                        cursor: 'pointer',
                                                        display: 'flex',
                                                        alignItems: 'center',
                                                        gap: '0.25rem'
                                                    }}
                                                >
                                                    <UserMinus size={14} />
                                                    Remove
                                                </button>
                                            </div>
                                        </div>
                                    );
                                })
                            ) : (
                                <div style={{ textAlign: 'center', padding: '3rem', color: 'var(--gray-500)', fontSize: '0.875rem' }}>
                                    No employees nominated yet
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            )}

            {loading && (
                <div style={{
                    position: 'fixed',
                    top: 0,
                    left: 0,
                    right: 0,
                    bottom: 0,
                    background: 'rgba(0,0,0,0.3)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    zIndex: 9999
                }}>
                    <div className="spinner"></div>
                </div>
            )}
        </div>
    );
};

export default NominationManagement;
