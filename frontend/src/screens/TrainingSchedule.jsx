import { Plus, Calendar, MapPin, Upload } from 'lucide-react';
import { api } from '../services/api';
import ImportModal from '../components/ImportModal';

const TrainingSchedule = () => {
    const [schedules, setSchedules] = useState([]);
    const [programmes, setProgrammes] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showScheduleModal, setShowScheduleModal] = useState(false);
    const [showImportModal, setShowImportModal] = useState(false);

    // Forms
    const [scheduleForm, setScheduleForm] = useState({
        ProgrammeID: '',
        StartDate: '',
        EndDate: '',
        Location: ''
    });

    useEffect(() => {
        loadInitialData();
    }, []);

    const loadInitialData = async () => {
        try {
            setLoading(true);
            const [scheds, progs] = await Promise.all([
                api.getSchedules().catch(() => []),
                api.getProgrammes()
            ]);
            setSchedules(scheds);
            setProgrammes(progs);
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    const handleScheduleSubmit = async (e) => {
        e.preventDefault();
        try {
            await api.createSchedule(scheduleForm);
            setShowScheduleModal(false);
            loadInitialData(); // Refresh list
        } catch (error) {
            alert('Failed to create schedule');
        }
    };


    if (loading) return (
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '400px' }}>
            <div className="spinner"></div>
        </div>
    );

    return (
        <div style={{
            height: 'calc(100vh - var(--header-height) - 4rem)',
            display: 'flex',
            flexDirection: 'column',
            gap: '1rem'
        }}>
            <div className="page-header" style={{ marginBottom: '1.5rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', width: '100%' }}>
                    <div>
                        <h1 className="page-title">Training Schedule</h1>
                        <p className="page-description">Manage and view upcoming training sessions</p>
                    </div>
                    <div className="flex gap-2">
                        <button className="btn btn-outline" onClick={() => setShowImportModal(true)}>
                            <Upload size={18} /> Import
                        </button>
                        <button className="btn btn-primary" onClick={() => setShowScheduleModal(true)}>
                            <Plus size={18} /> Schedule New
                        </button>
                    </div>
                </div>
            </div>

            <div className="card" style={{
                padding: 0,
                overflow: 'hidden',
                flex: 1,
                display: 'flex',
                flexDirection: 'column',
                borderBottom: 'none'
            }}>
                <div style={{
                    flex: 1,
                    overflow: 'auto',
                    position: 'relative'
                }}>
                    <table style={{ minWidth: '100%', borderCollapse: 'separate', borderSpacing: 0 }}>
                        <thead style={{ position: 'sticky', top: 0, zIndex: 1, backgroundColor: 'var(--gray-50)' }}>
                            <tr>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Sl No.</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Program Title</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Code</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Category</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Dates</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Duration</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Location</th>
                            </tr>
                        </thead>
                        <tbody>
                            {schedules.map((sched, index) => (
                                <tr key={sched.ScheduleID} className="hover:bg-gray-50 transition-colors">
                                    <td style={{ whiteSpace: 'nowrap' }}>{index + 1}</td>
                                    <td style={{ fontWeight: 500, whiteSpace: 'nowrap' }}>{sched.ProgrammeTitle}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <span className="badge badge-info">{sched.Code}</span>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <span className="badge badge-secondary">{sched.MainHead}</span>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <div style={{ fontSize: '0.875rem' }} className="flex items-center gap-2">
                                            <Calendar size={14} className="text-gray-400" />
                                            {sched.StartDate} to {sched.EndDate}
                                        </div>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <span className="badge badge-success">
                                            {sched.DurationDays} {sched.DurationDays === 1 ? 'Day' : 'Days'}
                                        </span>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <div className="flex items-center gap-2">
                                            <MapPin size={14} className="text-gray-400" />
                                            {sched.Location || 'Online'}
                                        </div>
                                    </td>
                                </tr>
                            ))}
                            {schedules.length === 0 && (
                                <tr>
                                    <td colSpan="7" style={{ textAlign: 'center', padding: '4rem 0', color: 'var(--gray-500)' }}>
                                        <Calendar size={48} style={{ margin: '0 auto 1rem', opacity: 0.3 }} />
                                        <p>No scheduled trainings found.</p>
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>

            {/* MODAL: Create Schedule */}
            {showScheduleModal && (
                <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100, backdropFilter: 'blur(4px)' }}>
                    <div className="card" style={{ width: 'min(500px, 95vw)' }}>
                        <div className="flex justify-between items-center mb-6">
                            <h2 style={{ margin: 0 }}>Schedule Training</h2>
                            <button className="btn btn-ghost" onClick={() => setShowScheduleModal(false)}>✕</button>
                        </div>
                        <form onSubmit={handleScheduleSubmit}>
                            <div className="mb-4">
                                <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>Programme</label>
                                <select required style={{ width: '100%' }} onChange={e => setScheduleForm({ ...scheduleForm, ProgrammeID: e.target.value })}>
                                    <option value="">Select Programme...</option>
                                    {programmes.map(p => (
                                        <option key={p.ProgrammeID} value={p.ProgrammeID}>{p.ProgrammeTitle} ({p.DurationDays} days)</option>
                                    ))}
                                </select>
                            </div>

                            <div className="flex gap-4 mb-4">
                                <div style={{ flex: 1 }}>
                                    <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>Start Date</label>
                                    <input required type="date" style={{ width: '100%' }} onChange={e => setScheduleForm({ ...scheduleForm, StartDate: e.target.value })} />
                                </div>
                                <div style={{ flex: 1 }}>
                                    <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>End Date</label>
                                    <input required type="date" style={{ width: '100%' }} onChange={e => setScheduleForm({ ...scheduleForm, EndDate: e.target.value })} />
                                </div>
                            </div>

                            <div className="mb-6">
                                <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>Location</label>
                                <input style={{ width: '100%' }} onChange={e => setScheduleForm({ ...scheduleForm, Location: e.target.value })} placeholder="Room 101 / Online" />
                            </div>

                            <div className="flex gap-4">
                                <button type="button" className="btn btn-outline flex-1" onClick={() => setShowScheduleModal(false)}>Cancel</button>
                                <button type="submit" className="btn btn-primary flex-1">Schedule Session</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
            {showImportModal && (
                <ImportModal
                    isOpen={showImportModal}
                    onClose={() => setShowImportModal(false)}
                    type="schedules"
                    onImportSuccess={loadInitialData}
                />
            )}
        </div>
    );
};

export default TrainingSchedule;
