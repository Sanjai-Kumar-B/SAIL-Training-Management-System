import React, { useState, useEffect } from 'react';
import { Settings, Shield, History, ChevronRight, CheckCircle2, AlertCircle, Clock, Info } from 'lucide-react';
import api from '../services/api';

const ProgramLifecycleControl = ({ programId }) => {
    const [lifecycle, setLifecycle] = useState(null);
    const [history, setHistory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [transitioning, setTransitioning] = useState(false);
    const [error, setError] = useState(null);
    const [remark, setRemark] = useState('');
    const [selectedStatus, setSelectedStatus] = useState('');

    useEffect(() => {
        if (programId) {
            fetchLifecycle();
        }
    }, [programId]);

    const fetchLifecycle = async () => {
        try {
            setLoading(true);
            const [data, historyData] = await Promise.all([
                api.getProgramLifecycle(programId),
                api.getProgramTransitionHistory(programId)
            ]);
            setLifecycle(data);
            setHistory(historyData);
            setError(null);
        } catch (err) {
            console.error('Error fetching lifecycle:', err);
            setError('Failed to load lifecycle data. It might not be initialized.');
        } finally {
            setLoading(false);
        }
    };

    const handleInitialize = async () => {
        try {
            setTransitioning(true);
            await api.initializeProgramLifecycle(programId, {
                plannedStartDate: new Date().toISOString().split('T')[0],
                plannedParticipants: 0,
                createdBy: 'SYSTEM'
            });
            fetchLifecycle();
        } catch (err) {
            setError(err.message || 'Failed to initialize lifecycle');
        } finally {
            setTransitioning(false);
        }
    };

    const handleTransition = async () => {
        if (!selectedStatus) return;

        try {
            setTransitioning(true);
            await api.transitionProgramStatus(programId, {
                newStatus: selectedStatus,
                remarks: remark,
                performedBy: 'ADMIN' // Should be from auth context
            });
            setRemark('');
            setSelectedStatus('');
            fetchLifecycle();
        } catch (err) {
            setError(err.message || 'Transition failed');
        } finally {
            setTransitioning(false);
        }
    };

    const getStatusColor = (status) => {
        const colors = {
            'DRAFT': 'var(--gray-500)',
            'SCHEDULED': 'var(--primary)',
            'NOMINATION_OPEN': 'var(--info)',
            'READY_TO_START': 'var(--success)',
            'IN_PROGRESS': 'var(--warning)',
            'COMPLETED': 'var(--success)',
            'CLOSED': 'var(--gray-600)',
            'CANCELLED': 'var(--danger)'
        };
        return colors[status] || 'var(--gray-500)';
    };

    if (loading) return <div className="p-4 text-center">Loading lifecycle...</div>;

    if (error && !lifecycle) {
        return (
            <div className="card p-4 border-dashed">
                <div className="text-center">
                    <Shield size={32} className="mx-auto mb-2 text-gray-400" />
                    <p className="text-gray-600 mb-4">{error}</p>
                    <button className="btn btn-primary btn-sm" onClick={handleInitialize} disabled={transitioning}>
                        Initialize Governance Lifecycle
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="lifecycle-control card p-4">
            <div className="flex items-center justify-between mb-4">
                <div className="flex items-center gap-2">
                    <Shield size={20} className="text-primary" />
                    <h3 className="font-bold">Governance Lifecycle</h3>
                </div>
                <div
                    className="status-badge"
                    style={{
                        background: `${getStatusColor(lifecycle.currentStatus)}15`,
                        color: getStatusColor(lifecycle.currentStatus),
                        padding: '4px 12px',
                        borderRadius: '20px',
                        fontSize: '0.8rem',
                        fontWeight: 'bold',
                        border: `1px solid ${getStatusColor(lifecycle.currentStatus)}30`
                    }}
                >
                    {lifecycle.currentStatus.replace('_', ' ')}
                </div>
            </div>

            {/* Quick Metrics */}
            <div className="grid grid-cols-4 gap-2 mb-4">
                <div className="p-2 bg-gray-50 rounded text-center">
                    <div className="text-xs text-gray-500">Nomination</div>
                    <div className="font-bold">{lifecycle.nominationCount}</div>
                </div>
                <div className="p-2 bg-gray-50 rounded text-center">
                    <div className="text-xs text-gray-500">Attendance</div>
                    <div className="font-bold">{lifecycle.attendanceCount}</div>
                </div>
                <div className="p-2 bg-gray-50 rounded text-center">
                    <div className="text-xs text-gray-500">Feedback</div>
                    <div className="font-bold">{lifecycle.feedbackCount}</div>
                </div>
                <div className="p-2 bg-gray-50 rounded text-center">
                    <div className="text-xs text-gray-500">Effectiveness</div>
                    <div className="font-bold">{lifecycle.effectivenessCount}</div>
                </div>
            </div>

            {/* Transition Control */}
            <div className="transition-panel bg-gray-50 p-3 rounded-lg border mb-4">
                <h4 className="text-sm font-bold mb-2 flex items-center gap-1">
                    <Settings size={14} /> Update Status
                </h4>
                <div className="flex flex-col gap-2">
                    <select
                        className="form-control text-sm"
                        value={selectedStatus}
                        onChange={(e) => setSelectedStatus(e.target.value)}
                    >
                        <option value="">Select Next Status...</option>
                        {/* We could manually define valid transitions or filter based on business rules */}
                        <option value="SCHEDULED">SCHEDULED</option>
                        <option value="NOMINATION_OPEN">NOMINATION OPEN</option>
                        <option value="READY_TO_START">READY TO START</option>
                        <option value="IN_PROGRESS">IN PROGRESS</option>
                        <option value="COMPLETED">COMPLETED</option>
                        <option value="CANCELLED">CANCELLED</option>
                        <option value="CLOSED">CLOSED</option>
                    </select>
                    <textarea
                        className="form-control text-sm"
                        placeholder="Reason for change..."
                        rows="2"
                        value={remark}
                        onChange={(e) => setRemark(e.target.value)}
                    ></textarea>
                    <button
                        className="btn btn-primary btn-sm"
                        disabled={!selectedStatus || transitioning}
                        onClick={handleTransition}
                    >
                        {transitioning ? 'Updating...' : 'Apply Transition'}
                    </button>
                </div>
            </div>

            {/* History Toggle */}
            <div className="history-section">
                <h4 className="text-sm font-bold mb-2 flex items-center gap-1">
                    <History size={14} /> Transition History
                </h4>
                <div className="space-y-2 max-h-40 overflow-y-auto pr-2">
                    {history.length === 0 ? (
                        <p className="text-xs text-gray-400 italic">No history yet</p>
                    ) : (
                        history.map((h, i) => (
                            <div key={i} className="history-item flex gap-2 border-l-2 border-primary pl-2 pb-2">
                                <div className="flex-1">
                                    <div className="flex justify-between items-center">
                                        <span className="text-xs font-bold text-gray-700">
                                            {h.fromStatus || 'START'} → {h.toStatus}
                                        </span>
                                        <span className="text-[10px] text-gray-400">
                                            {new Date(h.transitionDate).toLocaleDateString()}
                                        </span>
                                    </div>
                                    <p className="text-[11px] text-gray-600 italic">"{h.remarks || 'No remarks'}"</p>
                                    <div className="text-[10px] text-gray-400">By: {h.performedBy}</div>
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </div>
        </div>
    );
};

export default ProgramLifecycleControl;
