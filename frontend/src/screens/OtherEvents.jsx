import React, { useState } from 'react';
import { Search, Plus, Calendar, Users, ClipboardList, Download, Filter } from 'lucide-react';

const OtherEvents = () => {
    const [searchTerm, setSearchTerm] = useState('');

    // Mock data for initial view
    const [events, setEvents] = useState([
        {
            id: 1,
            programmeName: 'Fire Safety Drill & Awareness Workshop',
            employeeCount: 45,
            programmeDate: '2024-01-20'
        },
        {
            id: 2,
            programmeName: 'Health & Wellness Seminar: Stress Management',
            employeeCount: 120,
            programmeDate: '2024-01-12'
        },
        {
            id: 3,
            programmeName: 'Annual Ethics & Conduct Briefing',
            employeeCount: 250,
            programmeDate: '2023-12-15'
        }
    ]);

    const filteredEvents = events.filter(event =>
        event.programmeName.toLowerCase().includes(searchTerm.toLowerCase())
    );

    return (
        <div style={{
            height: 'calc(100vh - var(--header-height) - 4rem)',
            display: 'flex',
            flexDirection: 'column',
            gap: '1rem'
        }}>
            <div className="page-header" style={{ marginBottom: 0 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', width: '100%' }}>
                    <div>
                        <h1 className="page-title">Other Events</h1>
                        <p className="page-description">Management of miscellaneous training programmes and events</p>
                    </div>
                    <div className="flex gap-2">
                        <div style={{ position: 'relative' }}>
                            <Search size={18} style={{ position: 'absolute', left: '10px', top: '50%', transform: 'translateY(-50%)', color: 'var(--gray-400)' }} />
                            <input
                                type="text"
                                placeholder="Search events..."
                                style={{ paddingLeft: '36px', width: '250px' }}
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                            />
                        </div>
                        <button className="btn btn-outline">
                            <Download size={18} /> Export
                        </button>
                        <button className="btn btn-primary">
                            <Plus size={18} /> Add Event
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
                    <table className="w-full" style={{ borderCollapse: 'separate', borderSpacing: 0 }}>
                        <thead style={{ position: 'sticky', top: 0, zIndex: 1, backgroundColor: 'var(--gray-50)' }}>
                            <tr>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Sl No.</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Name of the Programme</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)', textAlign: 'center' }}>Participated</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Date of Programme</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)', textAlign: 'center' }}>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filteredEvents.length > 0 ? (
                                filteredEvents.map((event, index) => (
                                    <tr key={event.id} className="hover:bg-gray-50 transition-colors">
                                        <td style={{ padding: '1rem', borderBottom: '1px solid var(--gray-100)', color: 'var(--gray-500)' }}>{index + 1}</td>
                                        <td style={{ padding: '1rem', borderBottom: '1px solid var(--gray-100)', fontWeight: 600, color: 'var(--sail-blue)' }}>
                                            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                                                <ClipboardList size={20} className="text-gray-400" />
                                                {event.programmeName}
                                            </div>
                                        </td>
                                        <td style={{ padding: '1rem', borderBottom: '1px solid var(--gray-100)', textAlign: 'center' }}>
                                            <div className="flex items-center justify-center gap-2">
                                                <Users size={16} className="text-gray-400" />
                                                <span className="badge badge-info" style={{ borderRadius: '50px', padding: '2px 12px' }}>{event.employeeCount}</span>
                                            </div>
                                        </td>
                                        <td style={{ padding: '1rem', borderBottom: '1px solid var(--gray-100)' }}>
                                            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--gray-600)' }}>
                                                <Calendar size={16} />
                                                {new Date(event.programmeDate).toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' })}
                                            </div>
                                        </td>
                                        <td style={{ padding: '1rem', borderBottom: '1px solid var(--gray-100)', textAlign: 'center' }}>
                                            <button className="btn btn-ghost btn-sm text-blue-600">View</button>
                                        </td>
                                    </tr>
                                ))
                            ) : (
                                <tr>
                                    <td colSpan="5" style={{ padding: '4rem', textAlign: 'center', color: 'var(--gray-400)' }}>
                                        <ClipboardList size={48} style={{ margin: '0 auto 1rem', opacity: 0.2 }} />
                                        <p>No events found matching your search.</p>
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
};

export default OtherEvents;
