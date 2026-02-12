import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Target, TrendingUp, Calendar, AlertCircle, CheckCircle2, Clock, Settings } from 'lucide-react';
import api from '../services/api';
import '../styles/GovernanceDashboard.css';

const GovernanceDashboard = () => {
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
    const [selectedMonth, setSelectedMonth] = useState(new Date().getMonth() + 1);
    const [dashboardData, setDashboardData] = useState(null);

    useEffect(() => {
        fetchDashboardData();
    }, [selectedYear, selectedMonth]);

    const fetchDashboardData = async () => {
        try {
            setLoading(true);
            setError(null);
            const data = await api.getGovernanceDashboardOverview(selectedYear, selectedMonth);
            setDashboardData(data);
        } catch (err) {
            setError(err.message || 'Failed to load dashboard data');
            console.error('Dashboard error:', err);
        } finally {
            setLoading(false);
        }
    };

    const getStatusColor = (status) => {
        switch (status) {
            case 'EXCEEDED':
            case 'ON_TRACK':
            case 'GOOD':
                return 'var(--success)';
            case 'WARNING':
                return 'var(--warning)';
            case 'AT_RISK':
            case 'CRITICAL':
                return 'var(--danger)';
            default:
                return 'var(--gray-500)';
        }
    };

    const getStatusIcon = (status) => {
        switch (status) {
            case 'EXCEEDED':
            case 'ON_TRACK':
            case 'GOOD':
                return <CheckCircle2 size={20} />;
            case 'WARNING':
                return <Clock size={20} />;
            case 'AT_RISK':
            case 'CRITICAL':
                return <AlertCircle size={20} />;
            default:
                return null;
        }
    };

    const renderMetricCard = (title, value, target, percentage, status, icon) => (
        <div className="metric-card">
            <div className="metric-header">
                <div className="metric-icon" style={{ background: `${getStatusColor(status)}15`, color: getStatusColor(status) }}>
                    {icon}
                </div>
                <div className="metric-title">{title}</div>
            </div>
            <div className="metric-body">
                <div className="metric-value">{value}</div>
                {target && <div className="metric-target">Target: {target}</div>}
                {percentage !== undefined && (
                    <div className="metric-progress">
                        <div className="progress-bar">
                            <div
                                className="progress-fill"
                                style={{
                                    width: `${Math.min(percentage, 100)}%`,
                                    background: getStatusColor(status)
                                }}
                            />
                        </div>
                        <div className="progress-text">{percentage.toFixed(1)}%</div>
                    </div>
                )}
                {status && (
                    <div className="metric-status" style={{ color: getStatusColor(status) }}>
                        {getStatusIcon(status)}
                        <span>{status.replace('_', ' ')}</span>
                    </div>
                )}
            </div>
        </div>
    );

    if (loading) {
        return (
            <div className="loading-container">
                <div className="spinner"></div>
                <p>Loading governance dashboard...</p>
            </div>
        );
    }

    if (error) {
        return (
            <div className="error-container">
                <AlertCircle size={48} />
                <h3>Error Loading Dashboard</h3>
                <p>{error}</p>
                <button className="btn btn-primary" onClick={fetchDashboardData}>
                    Retry
                </button>
            </div>
        );
    }

    const { annualMetrics, monthlyMetrics } = dashboardData || {};

    return (
        <div className="governance-dashboard">
            <div className="dashboard-header">
                <div>
                    <h1>Governance Dashboard</h1>
                    <p>Training program governance metrics and compliance tracking</p>
                </div>
                <div className="dashboard-filters">
                    <Link to="/governance/targets" className="btn btn-outline flex items-center gap-2" style={{ marginRight: '10px' }}>
                        <Settings size={18} /> Manage Targets
                    </Link>
                    <select
                        value={selectedYear}
                        onChange={(e) => setSelectedYear(parseInt(e.target.value))}
                        className="form-select"
                    >
                        {[...Array(5)].map((_, i) => {
                            const year = new Date().getFullYear() - 2 + i;
                            return <option key={year} value={year}>{year}</option>;
                        })}
                    </select>
                    <select
                        value={selectedMonth}
                        onChange={(e) => setSelectedMonth(parseInt(e.target.value))}
                        className="form-select"
                    >
                        {[
                            'January', 'February', 'March', 'April', 'May', 'June',
                            'July', 'August', 'September', 'October', 'November', 'December'
                        ].map((month, index) => (
                            <option key={index + 1} value={index + 1}>{month}</option>
                        ))}
                    </select>
                </div>
            </div>

            {/* Annual Targets Section */}
            {annualMetrics && (
                <div className="dashboard-section">
                    <div className="section-header">
                        <Target size={24} />
                        <h2>Annual Targets {selectedYear}</h2>
                    </div>
                    <div className="metrics-grid">
                        {renderMetricCard(
                            'Training Events',
                            annualMetrics.actualEvents,
                            annualMetrics.targetEvents,
                            annualMetrics.eventAchievementPercentage,
                            annualMetrics.status,
                            <TrendingUp size={24} />
                        )}
                        {renderMetricCard(
                            'Participants Trained',
                            annualMetrics.actualParticipants,
                            annualMetrics.targetParticipants,
                            annualMetrics.participantAchievementPercentage,
                            annualMetrics.status,
                            <TrendingUp size={24} />
                        )}
                        {annualMetrics.targetTrainingHours && renderMetricCard(
                            'Training Hours',
                            annualMetrics.actualTrainingHours,
                            annualMetrics.targetTrainingHours,
                            annualMetrics.hoursAchievementPercentage,
                            annualMetrics.status,
                            <Clock size={24} />
                        )}
                    </div>
                </div>
            )}

            {/* Monthly Adherence Section */}
            {monthlyMetrics && (
                <div className="dashboard-section">
                    <div className="section-header">
                        <Calendar size={24} />
                        <h2>Monthly Schedule Adherence</h2>
                    </div>
                    <div className="metrics-grid">
                        {renderMetricCard(
                            'Programs Completed',
                            monthlyMetrics.actualPrograms,
                            monthlyMetrics.plannedPrograms,
                            monthlyMetrics.completionRate,
                            monthlyMetrics.status,
                            <CheckCircle2 size={24} />
                        )}
                        {renderMetricCard(
                            'On-Schedule Programs',
                            monthlyMetrics.onSchedulePrograms,
                            monthlyMetrics.plannedPrograms,
                            monthlyMetrics.adherencePercentage,
                            monthlyMetrics.status,
                            <Calendar size={24} />
                        )}
                        <div className="metric-card">
                            <div className="metric-header">
                                <div className="metric-title">Schedule Changes</div>
                            </div>
                            <div className="metric-body">
                                <div className="schedule-changes">
                                    <div className="change-item">
                                        <span className="change-label">Rescheduled:</span>
                                        <span className="change-value">{monthlyMetrics.rescheduledPrograms}</span>
                                    </div>
                                    <div className="change-item">
                                        <span className="change-label">Cancelled:</span>
                                        <span className="change-value">{monthlyMetrics.cancelledPrograms}</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {/* Quick Stats */}
            <div className="dashboard-section">
                <div className="section-header">
                    <h2>Quick Statistics</h2>
                </div>
                <div className="stats-grid">
                    <div className="stat-card">
                        <div className="stat-label">Overall Achievement</div>
                        <div className="stat-value" style={{ color: getStatusColor(annualMetrics?.status) }}>
                            {annualMetrics && (
                                ((annualMetrics.eventAchievementPercentage + annualMetrics.participantAchievementPercentage) / 2).toFixed(1)
                            )}%
                        </div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-label">Schedule Adherence</div>
                        <div className="stat-value" style={{ color: getStatusColor(monthlyMetrics?.status) }}>
                            {monthlyMetrics?.adherencePercentage?.toFixed(1)}%
                        </div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-label">Completion Rate</div>
                        <div className="stat-value">
                            {monthlyMetrics?.completionRate?.toFixed(1)}%
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default GovernanceDashboard;
