import React, { useState, useEffect } from 'react';
import { Target, Calendar, Save, Plus, ChevronRight, ChevronDown, CheckCircle2, AlertCircle, Clock } from 'lucide-react';
import api from '../services/api';
import '../styles/GovernanceDashboard.css';

const TargetManagement = () => {
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [success, setSuccess] = useState(null);

    // Annual Target state
    const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
    const [annualTarget, setAnnualTarget] = useState({
        targetEvents: 0,
        targetParticipants: 0,
        targetTrainingHours: 0,
        remarks: ''
    });

    // Monthly Schedule state
    const [selectedMonth, setSelectedMonth] = useState(new Date().getMonth() + 1);
    const [monthlySchedule, setMonthlySchedule] = useState({
        plannedPrograms: 0,
        remarks: ''
    });

    // Adherence data
    const [adherence, setAdherence] = useState(null);

    useEffect(() => {
        fetchAnnualTarget();
        fetchMonthlySchedule();
    }, [selectedYear, selectedMonth]);

    const fetchAnnualTarget = async () => {
        try {
            setLoading(true);
            const target = await api.getAnnualTarget(selectedYear);
            if (target) {
                setAnnualTarget(target);
            } else {
                setAnnualTarget({
                    targetEvents: 0,
                    targetParticipants: 0,
                    targetTrainingHours: 0,
                    remarks: ''
                });
            }
        } catch (err) {
            console.error('Error fetching annual target:', err);
            // Don't set error here as it might just be 404
        } finally {
            setLoading(false);
        }
    };

    const fetchMonthlySchedule = async () => {
        try {
            const schedule = await api.getMonthlySchedule(selectedYear, selectedMonth);
            if (schedule) {
                setMonthlySchedule(schedule);
                const adherenceData = await api.getMonthlyAdherence(selectedYear, selectedMonth);
                setAdherence(adherenceData);
            } else {
                setMonthlySchedule({
                    plannedPrograms: 0,
                    remarks: ''
                });
                setAdherence(null);
            }
        } catch (err) {
            console.error('Error fetching monthly schedule:', err);
        }
    };

    const handleSaveAnnualTarget = async () => {
        try {
            setLoading(true);
            setError(null);
            setSuccess(null);

            const data = {
                ...annualTarget,
                year: selectedYear
            };

            await api.setAnnualTarget(data);
            setSuccess(`Annual targets for ${selectedYear} saved successfully.`);
            fetchAnnualTarget();
        } catch (err) {
            setError(err.message || 'Failed to save annual targets');
        } finally {
            setLoading(false);
        }
    };

    const handleSaveMonthlySchedule = async () => {
        try {
            setLoading(true);
            setError(null);
            setSuccess(null);

            const data = {
                ...monthlySchedule,
                year: selectedYear,
                month: selectedMonth
            };

            await api.createMonthlySchedule(data);
            setSuccess(`Monthly schedule for ${selectedYear}-${selectedMonth} saved successfully.`);
            fetchMonthlySchedule();
        } catch (err) {
            setError(err.message || 'Failed to save monthly schedule');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="governance-dashboard">
            <div className="dashboard-header">
                <div>
                    <h1>Target Management</h1>
                    <p>Manage annual training targets and monthly schedules</p>
                </div>
            </div>

            {error && (
                <div className="alert alert-danger" style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '20px' }}>
                    <AlertCircle size={20} />
                    <span>{error}</span>
                </div>
            )}

            {success && (
                <div className="alert alert-success" style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '20px' }}>
                    <CheckCircle2 size={20} />
                    <span>{success}</span>
                </div>
            )}

            <div className="metrics-grid" style={{ gridTemplateColumns: '1fr 1fr' }}>
                {/* Annual Target Management */}
                <div className="dashboard-section card" style={{ padding: '20px' }}>
                    <div className="section-header" style={{ marginBottom: '20px' }}>
                        <Target size={24} />
                        <h2>Annual Targets</h2>
                    </div>

                    <div className="form-group" style={{ marginBottom: '15px' }}>
                        <label>Select Year</label>
                        <select
                            className="form-control"
                            value={selectedYear}
                            onChange={(e) => setSelectedYear(parseInt(e.target.value))}
                        >
                            {[...Array(5)].map((_, i) => {
                                const y = new Date().getFullYear() - 1 + i;
                                return <option key={y} value={y}>{y}</option>;
                            })}
                        </select>
                    </div>

                    <div className="form-row" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '15px' }}>
                        <div className="form-group">
                            <label>Target Events</label>
                            <input
                                type="number"
                                className="form-control"
                                value={annualTarget.targetEvents}
                                onChange={(e) => setAnnualTarget({ ...annualTarget, targetEvents: parseInt(e.target.value) })}
                            />
                        </div>
                        <div className="form-group">
                            <label>Target Participants</label>
                            <input
                                type="number"
                                className="form-control"
                                value={annualTarget.targetParticipants}
                                onChange={(e) => setAnnualTarget({ ...annualTarget, targetParticipants: parseInt(e.target.value) })}
                            />
                        </div>
                    </div>

                    <div className="form-group" style={{ marginTop: '15px' }}>
                        <label>Target Training Hours</label>
                        <input
                            type="number"
                            className="form-control"
                            value={annualTarget.targetTrainingHours}
                            onChange={(e) => setAnnualTarget({ ...annualTarget, targetTrainingHours: parseInt(e.target.value) })}
                        />
                    </div>

                    <div className="form-group" style={{ marginTop: '15px' }}>
                        <label>Remarks</label>
                        <textarea
                            className="form-control"
                            rows="2"
                            value={annualTarget.remarks || ''}
                            onChange={(e) => setAnnualTarget({ ...annualTarget, remarks: e.target.value })}
                        ></textarea>
                    </div>

                    <button
                        className="btn btn-primary"
                        style={{ marginTop: '20px', width: '100%', display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '8px' }}
                        onClick={handleSaveAnnualTarget}
                        disabled={loading}
                    >
                        <Save size={18} />
                        {loading ? 'Saving...' : 'Save Annual Targets'}
                    </button>
                </div>

                {/* Monthly Schedule Management */}
                <div className="dashboard-section card" style={{ padding: '20px' }}>
                    <div className="section-header" style={{ marginBottom: '20px' }}>
                        <Calendar size={24} />
                        <h2>Monthly Schedule</h2>
                    </div>

                    <div className="form-row" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '15px', marginBottom: '15px' }}>
                        <div className="form-group">
                            <label>Select Month</label>
                            <select
                                className="form-control"
                                value={selectedMonth}
                                onChange={(e) => setSelectedMonth(parseInt(e.target.value))}
                            >
                                {[
                                    'January', 'February', 'March', 'April', 'May', 'June',
                                    'July', 'August', 'September', 'October', 'November', 'December'
                                ].map((m, i) => (
                                    <option key={i + 1} value={i + 1}>{m}</option>
                                ))}
                            </select>
                        </div>
                        <div className="form-group">
                            <label>Planned Programs</label>
                            <input
                                type="number"
                                className="form-control"
                                value={monthlySchedule.plannedPrograms}
                                onChange={(e) => setMonthlySchedule({ ...monthlySchedule, plannedPrograms: parseInt(e.target.value) })}
                            />
                        </div>
                    </div>

                    <div className="form-group">
                        <label>Remarks</label>
                        <textarea
                            className="form-control"
                            rows="2"
                            value={monthlySchedule.remarks || ''}
                            onChange={(e) => setMonthlySchedule({ ...monthlySchedule, remarks: e.target.value })}
                        ></textarea>
                    </div>

                    <button
                        className="btn btn-secondary"
                        style={{ marginTop: '20px', width: '100%', display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '8px' }}
                        onClick={handleSaveMonthlySchedule}
                        disabled={loading}
                    >
                        <Save size={18} />
                        {loading ? 'Saving...' : 'Save Monthly Schedule'}
                    </button>

                    {adherence && (
                        <div className="adherence-preview" style={{ marginTop: '25px', padding: '15px', background: 'var(--gray-50)', borderRadius: '8px' }}>
                            <h4 style={{ marginBottom: '10px' }}>Current Adherence</h4>
                            <div className="adherence-stats" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px' }}>
                                <div className="stat-item">
                                    <span style={{ fontSize: '0.8rem', color: 'var(--gray-600)' }}>Actual:</span>
                                    <span style={{ fontWeight: 'bold', marginLeft: '5px' }}>{adherence.actualPrograms}</span>
                                </div>
                                <div className="stat-item">
                                    <span style={{ fontSize: '0.8rem', color: 'var(--gray-600)' }}>On Schedule:</span>
                                    <span style={{ fontWeight: 'bold', marginLeft: '5px' }}>{adherence.onSchedulePrograms}</span>
                                </div>
                                <div className="stat-item">
                                    <span style={{ fontSize: '0.8rem', color: 'var(--gray-600)' }}>Compliance:</span>
                                    <span style={{ fontWeight: 'bold', marginLeft: '5px', color: 'var(--primary)' }}>{adherence.adherencePercentage.toFixed(1)}%</span>
                                </div>
                            </div>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default TargetManagement;
