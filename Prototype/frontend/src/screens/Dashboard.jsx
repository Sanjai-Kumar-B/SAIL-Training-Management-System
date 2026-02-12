import React, { useEffect, useState } from 'react';
import { Users, BookOpen, CheckCircle, Clock, ShieldCheck, Leaf, HardHat, Filter, Calendar } from 'lucide-react';
import { api } from '../services/api';

const Dashboard = () => {
    const [stats, setStats] = useState({
        employees: 0,
        programmes: 0,
        activeTrainings: 0,
        upcomingTrainings: 0,
        qmsCount: 0,
        emsCount: 0,
        ohsmsCount: 0,
        totalEvents: 0,
        totalFinancials: 0,
        coveragePercent: 0,
        totalEmployees: 0,
        uniqueParticipants: 0
    });

    const [period, setPeriod] = useState('all');
    const [customMonth, setCustomMonth] = useState(new Date().toISOString().slice(0, 7)); // YYYY-MM
    const [customYear, setCustomYear] = useState(new Date().getFullYear());

    const getDatesForPeriod = (p) => {
        const today = new Date();
        let start = '';
        let end = today.toISOString().split('T')[0];

        if (p === 'month') {
            const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
            start = firstDay.toISOString().split('T')[0];
        } else if (p === 'last3') {
            const threeMonthsAgo = new Date();
            threeMonthsAgo.setMonth(today.getMonth() - 3);
            start = threeMonthsAgo.toISOString().split('T')[0];
        } else if (p === 'last6') {
            const sixMonthsAgo = new Date();
            sixMonthsAgo.setMonth(today.getMonth() - 6);
            start = sixMonthsAgo.toISOString().split('T')[0];
        } else if (p === 'custom-month') {
            start = `${customMonth}-01`;
            const [y, m] = customMonth.split('-').map(Number);
            const lastDay = new Date(y, m, 0);
            end = lastDay.toISOString().split('T')[0];
        } else if (p === 'custom-year') {
            start = `${customYear}-01-01`;
            end = `${customYear}-12-31`;
        }
        return { start, end };
    };

    useEffect(() => {
        const fetchStats = async () => {
            try {
                const { start, end } = getDatesForPeriod(period);
                const metrics = await api.getDashboardMetrics(start, end);
                setStats({
                    employees: metrics.totalEmployees,
                    programmes: metrics.totalEvents,
                    activeTrainings: 2,
                    upcomingTrainings: 5,
                    qmsCount: metrics.qmsCount,
                    emsCount: metrics.emsCount,
                    ohsmsCount: metrics.ohsmsCount,
                    totalEvents: metrics.totalEvents,
                    totalFinancials: metrics.totalFinancials,
                    coveragePercent: metrics.coveragePercent,
                    totalEmployees: metrics.totalEmployees,
                    uniqueParticipants: metrics.uniqueParticipants
                });
            } catch (error) {
                console.error("Failed to load dashboard stats", error);
            }
        };
        fetchStats();
    }, [period, customMonth, customYear]);

    return (
        <div className="p-6 pb-20">
            <div className="page-header" style={{ marginBottom: '1.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <div>
                    <h1 className="page-title" style={{ fontSize: '1.75rem', marginBottom: '0.25rem' }}>Dashboard Overview</h1>
                    <p className="page-description">Welcome to SAIL Training Management System</p>
                </div>

                <div style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: '0.75rem',
                    background: 'white',
                    padding: '0.5rem 1rem',
                    borderRadius: 'var(--radius)',
                    border: '1px solid var(--gray-300)',
                    boxShadow: 'var(--shadow-sm)'
                }}>
                    <Filter size={16} color="var(--gray-500)" />
                    <span style={{ fontSize: '0.875rem', fontWeight: 500, color: 'var(--gray-600)' }}>Period:</span>
                    <select
                        value={period}
                        onChange={(e) => setPeriod(e.target.value)}
                        style={{
                            border: 'none',
                            fontSize: '0.875rem',
                            fontWeight: 600,
                            color: 'var(--sail-blue)',
                            cursor: 'pointer',
                            outline: 'none',
                            background: 'transparent',
                            paddingRight: '0.5rem'
                        }}
                    >
                        <option value="all">Overall (All Time)</option>
                        <option value="month">Current Month</option>
                        <option value="last3">Last 3 Months</option>
                        <option value="last6">Last 6 Months</option>
                        <option value="custom-month">Specific Month...</option>
                        <option value="custom-year">Specific Year...</option>
                    </select>

                    {period === 'custom-month' && (
                        <input
                            type="month"
                            value={customMonth}
                            onChange={(e) => setCustomMonth(e.target.value)}
                            style={{
                                border: '1px solid var(--gray-300)',
                                borderRadius: '4px',
                                padding: '0.25rem 0.5rem',
                                fontSize: '0.875rem',
                                outline: 'none'
                            }}
                        />
                    )}

                    {period === 'custom-year' && (
                        <input
                            type="number"
                            min="2000"
                            max="2100"
                            value={customYear}
                            onChange={(e) => setCustomYear(e.target.value)}
                            style={{
                                border: '1px solid var(--gray-300)',
                                borderRadius: '4px',
                                padding: '0.25rem 0.5rem',
                                fontSize: '0.875rem',
                                outline: 'none',
                                width: '80px'
                            }}
                        />
                    )}
                </div>
            </div>

            {/* Statistics Grid - Government Style */}
            <div style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(4, 1fr)',
                gap: '1rem',
                marginBottom: '1.5rem'
            }}>
                <div className="stat-card" style={{ cursor: 'pointer' }} onClick={() => window.open('/employees', '_blank')}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.75rem' }}>
                        <div style={{
                            width: 40,
                            height: 40,
                            background: 'var(--sail-blue)',
                            borderRadius: 'var(--radius)',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: 'white'
                        }}>
                            <Users size={20} />
                        </div>
                    </div>
                    <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-600)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.5rem' }}>
                        TOTAL EMPLOYEES
                    </div>
                    <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--sail-blue)', lineHeight: 1, marginBottom: '0.5rem' }}>
                        {stats.employees}
                    </div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--success)', fontWeight: 500 }}>
                        ↑ 12% from last month
                    </div>
                </div>

                <div className="stat-card" style={{ cursor: 'pointer' }} onClick={() => window.open('/programmes', '_blank')}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.75rem' }}>
                        <div style={{
                            width: 40,
                            height: 40,
                            background: 'var(--sail-blue)',
                            borderRadius: 'var(--radius)',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: 'white'
                        }}>
                            <BookOpen size={20} />
                        </div>
                    </div>
                    <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-600)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.5rem' }}>
                        TRAINING PROGRAMMES
                    </div>
                    <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--sail-blue)', lineHeight: 1, marginBottom: '0.5rem' }}>
                        {stats.programmes}
                    </div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--success)', fontWeight: 500 }}>
                        + 3 new programmes
                    </div>
                </div>

                <div className="stat-card" style={{ cursor: 'pointer' }} onClick={() => window.open('/schedule', '_blank')}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.75rem' }}>
                        <div style={{
                            width: 40,
                            height: 40,
                            background: 'var(--sail-blue)',
                            borderRadius: 'var(--radius)',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: 'white'
                        }}>
                            <Clock size={20} />
                        </div>
                    </div>
                    <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-600)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.5rem' }}>
                        ACTIVE TRAININGS
                    </div>
                    <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--sail-blue)', lineHeight: 1, marginBottom: '0.5rem' }}>
                        {stats.activeTrainings}
                    </div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--warning)', fontWeight: 500 }}>
                        2 in progress
                    </div>
                </div>

                <div className="stat-card" style={{ cursor: 'pointer' }} onClick={() => window.open('/reports', '_blank')}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.75rem' }}>
                        <div style={{
                            width: 40,
                            height: 40,
                            background: 'var(--sail-blue)',
                            borderRadius: 'var(--radius)',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: 'white'
                        }}>
                            <CheckCircle size={20} />
                        </div>
                    </div>
                    <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-600)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.5rem' }}>
                        COMPLETED (YTD)
                    </div>
                    <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--sail-blue)', lineHeight: 1, marginBottom: '0.5rem' }}>
                        128
                    </div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--success)', fontWeight: 500 }}>
                        ↑ 18% vs last year
                    </div>
                </div>
            </div>

            {/* Advanced Metrics Grid */}
            <div style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(3, 1fr)',
                gap: '1rem',
                marginBottom: '1.5rem'
            }}>
                <div className="stat-card" style={{ borderLeft: '4px solid #8B5CF6', cursor: 'pointer' }} onClick={() => window.open('/reports', '_blank')}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                        <div style={{
                            width: 36,
                            height: 36,
                            background: '#EDE9FE',
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: '#8B5CF6'
                        }}>
                            <Users size={20} />
                        </div>
                        <div>
                            <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase' }}>Employee Coverage</div>
                            <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--gray-900)' }}>{stats.coveragePercent}%</div>
                            <div style={{ fontSize: '0.7rem', color: 'var(--gray-500)' }}>{stats.uniqueParticipants} / {stats.totalEmployees} Employees</div>
                        </div>
                    </div>
                </div>

                <div className="stat-card" style={{ borderLeft: '4px solid #EC4899', cursor: 'pointer' }} onClick={() => window.open('/programmes', '_blank')}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                        <div style={{
                            width: 36,
                            height: 36,
                            background: '#FCE7F3',
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: '#EC4899'
                        }}>
                            <BookOpen size={20} />
                        </div>
                        <div>
                            <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase' }}>No. of Events</div>
                            <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--gray-900)' }}>{stats.totalEvents}</div>
                            <div style={{ fontSize: '0.7rem', color: 'var(--gray-500)' }}>Total Training Programmes</div>
                        </div>
                    </div>
                </div>

                <div className="stat-card" style={{ borderLeft: '4px solid #059669', cursor: 'pointer' }} onClick={() => window.open('/programmes?filter=financials', '_blank')}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                        <div style={{
                            width: 36,
                            height: 36,
                            background: '#D1FAE5',
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: '#059669',
                            fontWeight: 'bold',
                            fontSize: '1.2rem'
                        }}>
                            ₹
                        </div>
                        <div>
                            <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase' }}>Financial Count</div>
                            <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--gray-900)' }}>
                                {new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(stats.totalFinancials)}
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            {/* Compliance Systems Grid */}
            <div style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(3, 1fr)',
                gap: '1rem',
                marginBottom: '1.5rem'
            }}>
                <div className="stat-card" style={{ borderLeft: '4px solid #10B981', cursor: 'pointer' }} onClick={() => window.open('/programmes?compliance=QMS', '_blank')}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                        <div style={{
                            width: 36,
                            height: 36,
                            background: '#D1FAE5',
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: '#10B981'
                        }}>
                            <ShieldCheck size={20} />
                        </div>
                        <div>
                            <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase' }}>QMS (Quality)</div>
                            <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--gray-900)' }}>{stats.qmsCount}</div>
                        </div>
                    </div>
                </div>

                <div className="stat-card" style={{ borderLeft: '4px solid #3B82F6', cursor: 'pointer' }} onClick={() => window.open('/programmes?compliance=EMS', '_blank')}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                        <div style={{
                            width: 36,
                            height: 36,
                            background: '#DBEAFE',
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: '#3B82F6'
                        }}>
                            <Leaf size={20} />
                        </div>
                        <div>
                            <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase' }}>EMS (Environment)</div>
                            <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--gray-900)' }}>{stats.emsCount}</div>
                        </div>
                    </div>
                </div>

                <div className="stat-card" style={{ borderLeft: '4px solid #F59E0B', cursor: 'pointer' }} onClick={() => window.open('/programmes?compliance=OHSMS', '_blank')}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                        <div style={{
                            width: 36,
                            height: 36,
                            background: '#FEF3C7',
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            color: '#F59E0B'
                        }}>
                            <HardHat size={20} />
                        </div>
                        <div>
                            <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase' }}>OHSMS (Safety)</div>
                            <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--gray-900)' }}>{stats.ohsmsCount}</div>
                        </div>
                    </div>
                </div>
            </div>

            {/* Performance Metrics Table - Government Style */}
            <div className="card" style={{ marginBottom: '1.5rem', padding: 0, overflow: 'hidden' }}>
                <div style={{
                    background: 'var(--sail-blue)',
                    color: 'white',
                    padding: '0.875rem 1.25rem',
                    borderBottom: '2px solid var(--sail-blue-dark)',
                    fontWeight: 600,
                    fontSize: '0.9375rem'
                }}>
                    PERFORMANCE METRICS
                </div>
                <table style={{ marginBottom: 0 }}>
                    <thead>
                        <tr style={{ background: 'var(--gray-100)' }}>
                            <th style={{ padding: '0.875rem 1.25rem' }}>Metric</th>
                            <th style={{ padding: '0.875rem 1.25rem' }}>Current Value</th>
                            <th style={{ padding: '0.875rem 1.25rem' }}>Target</th>
                            <th style={{ padding: '0.875rem 1.25rem' }}>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td style={{ padding: '0.875rem 1.25rem', fontWeight: 500 }}>Training Completion Rate</td>
                            <td style={{ padding: '0.875rem 1.25rem', fontSize: '1.125rem', fontWeight: 600, color: 'var(--sail-blue)' }}>87%</td>
                            <td style={{ padding: '0.875rem 1.25rem' }}>85%</td>
                            <td style={{ padding: '0.875rem 1.25rem' }}>
                                <span style={{
                                    background: 'var(--success-light)',
                                    color: 'var(--success)',
                                    padding: '0.25rem 0.75rem',
                                    borderRadius: 'var(--radius-sm)',
                                    fontSize: '0.75rem',
                                    fontWeight: 600,
                                    textTransform: 'uppercase'
                                }}>
                                    ON TRACK
                                </span>
                            </td>
                        </tr>
                        <tr>
                            <td style={{ padding: '0.875rem 1.25rem', fontWeight: 500 }}>Upcoming Sessions (30 days)</td>
                            <td style={{ padding: '0.875rem 1.25rem', fontSize: '1.125rem', fontWeight: 600, color: 'var(--sail-blue)' }}>{stats.upcomingTrainings}</td>
                            <td style={{ padding: '0.875rem 1.25rem' }}>4</td>
                            <td style={{ padding: '0.875rem 1.25rem' }}>
                                <span style={{
                                    background: 'var(--success-light)',
                                    color: 'var(--success)',
                                    padding: '0.25rem 0.75rem',
                                    borderRadius: 'var(--radius-sm)',
                                    fontSize: '0.75rem',
                                    fontWeight: 600,
                                    textTransform: 'uppercase'
                                }}>
                                    AHEAD
                                </span>
                            </td>
                        </tr>
                        <tr>
                            <td style={{ padding: '0.875rem 1.25rem', fontWeight: 500 }}>Annual Target Achievement</td>
                            <td style={{ padding: '0.875rem 1.25rem', fontSize: '1.125rem', fontWeight: 600, color: 'var(--sail-blue)' }}>64%</td>
                            <td style={{ padding: '0.875rem 1.25rem' }}>60%</td>
                            <td style={{ padding: '0.875rem 1.25rem' }}>
                                <span style={{
                                    background: 'var(--success-light)',
                                    color: 'var(--success)',
                                    padding: '0.25rem 0.75rem',
                                    borderRadius: 'var(--radius-sm)',
                                    fontSize: '0.75rem',
                                    fontWeight: 600,
                                    textTransform: 'uppercase'
                                }}>
                                    ON TRACK
                                </span>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            {/* Two Column Layout */}
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
                {/* Recent Activity */}
                <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
                    <div style={{
                        background: 'var(--sail-blue)',
                        color: 'white',
                        padding: '0.875rem 1.25rem',
                        borderBottom: '2px solid var(--sail-blue-dark)',
                        fontWeight: 600,
                        fontSize: '0.9375rem'
                    }}>
                        RECENT ACTIVITY
                    </div>
                    <div style={{ padding: '1.25rem' }}>
                        <table style={{ marginBottom: 0, width: '100%' }}>
                            <tbody>
                                <tr style={{ borderBottom: '1px solid var(--gray-200)' }}>
                                    <td style={{ padding: '0.75rem 0', borderBottom: 'none' }}>
                                        <div style={{ fontWeight: 500, color: 'var(--gray-900)', marginBottom: '0.25rem' }}>
                                            New employee registered
                                        </div>
                                        <div style={{ fontSize: '0.8125rem', color: 'var(--gray-600)' }}>
                                            John Doe added to Employee Master
                                        </div>
                                    </td>
                                    <td style={{ padding: '0.75rem 0', textAlign: 'right', fontSize: '0.75rem', color: 'var(--gray-500)', borderBottom: 'none' }}>
                                        2 hours ago
                                    </td>
                                </tr>
                                <tr style={{ borderBottom: '1px solid var(--gray-200)' }}>
                                    <td style={{ padding: '0.75rem 0', borderBottom: 'none' }}>
                                        <div style={{ fontWeight: 500, color: 'var(--gray-900)', marginBottom: '0.25rem' }}>
                                            Training scheduled
                                        </div>
                                        <div style={{ fontSize: '0.8125rem', color: 'var(--gray-600)' }}>
                                            "Safety Basics" scheduled for next week
                                        </div>
                                    </td>
                                    <td style={{ padding: '0.75rem 0', textAlign: 'right', fontSize: '0.75rem', color: 'var(--gray-500)', borderBottom: 'none' }}>
                                        5 hours ago
                                    </td>
                                </tr>
                                <tr>
                                    <td style={{ padding: '0.75rem 0', borderBottom: 'none' }}>
                                        <div style={{ fontWeight: 500, color: 'var(--gray-900)', marginBottom: '0.25rem' }}>
                                            Report generated
                                        </div>
                                        <div style={{ fontSize: '0.8125rem', color: 'var(--gray-600)' }}>
                                            Monthly training report is ready
                                        </div>
                                    </td>
                                    <td style={{ padding: '0.75rem 0', textAlign: 'right', fontSize: '0.75rem', color: 'var(--gray-500)', borderBottom: 'none' }}>
                                        1 day ago
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>

                {/* Quick Actions */}
                <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
                    <div style={{
                        background: 'var(--sail-blue)',
                        color: 'white',
                        padding: '0.875rem 1.25rem',
                        borderBottom: '2px solid var(--sail-blue-dark)',
                        fontWeight: 600,
                        fontSize: '0.9375rem'
                    }}>
                        QUICK ACTIONS
                    </div>
                    <div style={{ padding: '1.25rem', display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                        <button className="btn btn-primary w-full" style={{ justifyContent: 'flex-start', padding: '0.75rem 1rem' }}>
                            <Users size={18} />
                            <span>Add New Employee</span>
                        </button>
                        <button className="btn btn-primary w-full" style={{ justifyContent: 'flex-start', padding: '0.75rem 1rem' }}>
                            <BookOpen size={18} />
                            <span>Create Training Programme</span>
                        </button>
                        <button className="btn btn-outline w-full" style={{ justifyContent: 'flex-start', padding: '0.75rem 1rem' }}>
                            <Clock size={18} />
                            <span>Schedule Training Session</span>
                        </button>
                        <button className="btn btn-outline w-full" style={{ justifyContent: 'flex-start', padding: '0.75rem 1rem' }}>
                            <CheckCircle size={18} />
                            <span>Generate Monthly Report</span>
                        </button>
                    </div>
                </div>
            </div>

            {/* Footer Note */}
            <div style={{
                marginTop: '1.5rem',
                padding: '0.75rem 1rem',
                background: 'var(--gray-100)',
                border: '1px solid var(--gray-300)',
                borderRadius: 'var(--radius)',
                fontSize: '0.8125rem',
                color: 'var(--gray-600)'
            }}>
                <strong>Note:</strong> Data updated as of {new Date().toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })} |
                For queries, contact Training Department at training@sail.in
            </div>
        </div>
    );
};

export default Dashboard;
