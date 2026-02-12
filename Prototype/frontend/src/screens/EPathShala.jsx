import React, { useState, useEffect } from 'react';
import { GraduationCap, BookOpen, Clock, Calendar, BadgeIndianRupee, Search, Plus, X, Users, UserPlus, Trash2, Download } from 'lucide-react';
import { api } from '../services/api';

const EPathShala = () => {
    const [searchTerm, setSearchTerm] = useState('');
    const [empSearchTerm, setEmpSearchTerm] = useState('');
    const [showForm, setShowForm] = useState(false);
    const [showParticipantModal, setShowParticipantModal] = useState(false);
    const [selectedCourse, setSelectedCourse] = useState(null);
    const [employees, setEmployees] = useState([]);
    const [courses, setCourses] = useState([
        {
            id: 1,
            courseName: 'Advanced Project Management',
            provider: 'Coursera / PMI',
            duration: '40 Hours',
            certDate: '2024-01-15',
            feeReimbursed: 'Yes (₹12,000)',
            participants: []
        },
        {
            id: 2,
            courseName: 'Industrial Safety Standards',
            provider: 'Swayam / IIT Kharagpur',
            duration: '12 Weeks',
            certDate: '2023-11-20',
            feeReimbursed: 'No',
            participants: []
        }
    ]);

    const [newCourse, setNewCourse] = useState({
        courseName: '',
        provider: '',
        duration: '',
        certDate: '',
        feeReimbursed: 'No'
    });

    useEffect(() => {
        const loadEmployees = async () => {
            try {
                const data = await api.getEmployees();
                setEmployees(data);
            } catch (error) {
                console.error('Error loading employees:', error);
            }
        };
        loadEmployees();
    }, []);

    const handleAddCourse = (e) => {
        e.preventDefault();
        const entry = {
            ...newCourse,
            id: Date.now(),
            participants: []
        };
        setCourses([entry, ...courses]);
        setNewCourse({
            courseName: '',
            provider: '',
            duration: '',
            certDate: '',
            feeReimbursed: 'No'
        });
        setShowForm(false);
    };

    const handleAddParticipant = (emp) => {
        if (!selectedCourse) return;

        const isAlreadyAdded = selectedCourse.participants.some(p => p.EmployeeID === emp.EmployeeID);
        if (isAlreadyAdded) {
            alert('This employee is already a participant.');
            return;
        }

        const updatedCourses = courses.map(c => {
            if (c.id === selectedCourse.id) {
                const updatedParticipants = [...c.participants, emp];
                const updatedCourse = { ...c, participants: updatedParticipants };
                setSelectedCourse(updatedCourse);
                return updatedCourse;
            }
            return c;
        });
        setCourses(updatedCourses);
    };

    const handleRemoveParticipant = (empID) => {
        const updatedCourses = courses.map(c => {
            if (c.id === selectedCourse.id) {
                const updatedParticipants = c.participants.filter(p => p.EmployeeID !== empID);
                const updatedCourse = { ...c, participants: updatedParticipants };
                setSelectedCourse(updatedCourse);
                return updatedCourse;
            }
            return c;
        });
        setCourses(updatedCourses);
    };

    const filteredCourses = courses.filter(course =>
        course.courseName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        course.provider.toLowerCase().includes(searchTerm.toLowerCase())
    );

    const filteredEmployees = employees.filter(emp => (
        emp.FullName?.toLowerCase().includes(empSearchTerm.toLowerCase()) ||
        emp.EmployeeID?.toString().includes(empSearchTerm) ||
        emp.Department?.toLowerCase().includes(empSearchTerm.toLowerCase()) ||
        emp.Designation?.toLowerCase().includes(empSearchTerm.toLowerCase())
    ));

    return (
        <div className="p-6 pb-20">
            <div className="page-header" style={{ marginBottom: '1.5rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', width: '100%' }}>
                    <div>
                        <h1 className="page-title">E-Path shala</h1>
                        <p className="page-description">Education Path & Learning Management</p>
                    </div>
                    <div className="flex gap-2">
                        <div style={{ position: 'relative' }}>
                            <Search size={18} style={{ position: 'absolute', left: '10px', top: '50%', transform: 'translateY(-50%)', color: 'var(--gray-400)' }} />
                            <input
                                type="text"
                                placeholder="Search courses..."
                                style={{ paddingLeft: '36px', width: '250px' }}
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                            />
                        </div>
                        <button className="btn btn-primary" onClick={() => setShowForm(true)}>
                            <Plus size={18} /> Add New
                        </button>
                    </div>
                </div>
            </div>

            <div className="grid" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(380px, 1fr))', gap: '1.5rem' }}>
                {filteredCourses.map((course) => (
                    <div key={course.id} className="card hover:shadow-md transition-all" style={{ padding: '1.5rem' }}>
                        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
                            <div>
                                <label style={{ display: 'block', fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase', marginBottom: '0.25rem' }}>1. Name of the Course</label>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 600, color: 'var(--sail-blue)', fontSize: '1.1rem' }}>
                                    <BookOpen size={18} />
                                    {course.courseName}
                                </div>
                            </div>

                            <div>
                                <label style={{ display: 'block', fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase', marginBottom: '0.25rem' }}>2. Online Course provider / Institute</label>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--gray-800)' }}>
                                    <GraduationCap size={18} className="text-gray-400" />
                                    {course.provider}
                                </div>
                            </div>

                            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                                <div>
                                    <label style={{ display: 'block', fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase', marginBottom: '0.25rem' }}>3. Course Duration</label>
                                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--gray-800)' }}>
                                        <Clock size={16} className="text-gray-400" />
                                        {course.duration}
                                    </div>
                                </div>
                                <div>
                                    <label style={{ display: 'block', fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase', marginBottom: '0.25rem' }}>4. Certification Date</label>
                                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--gray-800)' }}>
                                        <Calendar size={16} className="text-gray-400" />
                                        {course.certDate}
                                    </div>
                                </div>
                            </div>

                            <div style={{ marginTop: '0.5rem', paddingTop: '1rem', borderTop: '1px solid var(--gray-100)', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end' }}>
                                <div>
                                    <label style={{ display: 'block', fontSize: '0.75rem', fontWeight: 600, color: 'var(--gray-500)', textTransform: 'uppercase', marginBottom: '0.25rem' }}>Fee Reimbursed</label>
                                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                                        <BadgeIndianRupee size={18} style={{ color: course.feeReimbursed?.startsWith('Yes') ? 'var(--success)' : 'var(--warning)' }} />
                                        <span style={{ fontWeight: 600, color: 'var(--gray-900)' }}>{course.feeReimbursed}</span>
                                    </div>
                                </div>
                                <button className="btn btn-outline btn-sm flex items-center gap-2" onClick={() => {
                                    setSelectedCourse(course);
                                    setShowParticipantModal(true);
                                }}>
                                    <Users size={16} /> All Participants ({course.participants.length})
                                </button>
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            {showForm && (
                <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100, backdropFilter: 'blur(4px)' }}>
                    <div className="card" style={{ width: 'min(500px, 95vw)', padding: '2rem' }}>
                        <div className="flex justify-between items-center mb-6">
                            <h2 style={{ margin: 0 }}>Add New Course Detail</h2>
                            <button className="btn btn-ghost" onClick={() => setShowForm(false)}><X size={20} /></button>
                        </div>
                        <form onSubmit={handleAddCourse}>
                            <div className="mb-4">
                                <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>1. Name of the Course</label>
                                <input
                                    required
                                    style={{ width: '100%' }}
                                    value={newCourse.courseName}
                                    onChange={e => setNewCourse({ ...newCourse, courseName: e.target.value })}
                                    placeholder="Enter course name"
                                />
                            </div>

                            <div className="mb-4">
                                <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>2. Online Course provider / Institute</label>
                                <input
                                    required
                                    style={{ width: '100%' }}
                                    value={newCourse.provider}
                                    onChange={e => setNewCourse({ ...newCourse, provider: e.target.value })}
                                    placeholder="e.g. Coursera, NPTEL, IIT"
                                />
                            </div>

                            <div className="flex gap-4 mb-4">
                                <div style={{ flex: 1 }}>
                                    <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>3. Course Duration</label>
                                    <input
                                        required
                                        style={{ width: '100%' }}
                                        value={newCourse.duration}
                                        onChange={e => setNewCourse({ ...newCourse, duration: e.target.value })}
                                        placeholder="e.g. 40 Hours"
                                    />
                                </div>
                                <div style={{ flex: 1 }}>
                                    <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>4. Certification Date</label>
                                    <input
                                        required
                                        type="date"
                                        style={{ width: '100%' }}
                                        value={newCourse.certDate}
                                        onChange={e => setNewCourse({ ...newCourse, certDate: e.target.value })}
                                    />
                                </div>
                            </div>

                            <div className="mb-6">
                                <label style={{ display: 'block', marginBottom: '0.5rem', fontWeight: 500 }}>Fee Reimbursed</label>
                                <select
                                    style={{ width: '100%' }}
                                    value={newCourse.feeReimbursed}
                                    onChange={e => setNewCourse({ ...newCourse, feeReimbursed: e.target.value })}
                                >
                                    <option value="No">No</option>
                                    <option value="Yes">Yes</option>
                                    <option value="Processing">Processing</option>
                                </select>
                            </div>

                            <div className="flex gap-4">
                                <button type="button" className="btn btn-outline flex-1" onClick={() => setShowForm(false)}>Cancel</button>
                                <button type="submit" className="btn btn-primary flex-1">Save Details</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {showParticipantModal && selectedCourse && (
                <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100, backdropFilter: 'blur(4px)' }}>
                    <div className="card" style={{ width: 'min(1300px, 98vw)', maxHeight: '90vh', display: 'flex', flexDirection: 'column', padding: 0, overflow: 'hidden' }}>
                        <div className="flex justify-between items-center p-6 border-b border-gray-100">
                            <div>
                                <h2 style={{ margin: 0 }}>All Participants Management</h2>
                                <p style={{ fontSize: '0.875rem', color: 'var(--gray-500)', margin: 0 }}>Course: {selectedCourse.courseName}</p>
                            </div>
                            <div className="flex gap-2">
                                <button className="btn btn-outline btn-sm flex items-center gap-2">
                                    <Download size={16} /> Export List
                                </button>
                                <button className="btn btn-ghost" onClick={() => setShowParticipantModal(false)}><X size={20} /></button>
                            </div>
                        </div>

                        <div style={{ display: 'grid', gridTemplateColumns: 'minmax(0, 1.2fr) minmax(0, 1fr)', flex: 1, overflow: 'hidden' }}>
                            <div className="p-6 bg-gray-50 flex flex-col border-r border-gray-100" style={{ overflow: 'hidden' }}>
                                <div className="flex justify-between items-center mb-4">
                                    <h3 style={{ fontSize: '1rem', margin: 0 }}>Search & Add Employees</h3>
                                    <div style={{ position: 'relative', width: '250px' }}>
                                        <Search size={14} style={{ position: 'absolute', left: '8px', top: '50%', transform: 'translateY(-50%)', color: 'var(--gray-400)' }} />
                                        <input
                                            type="text"
                                            placeholder="Search Name, SP.NO, Desig, or Dept..."
                                            style={{ paddingLeft: '28px', fontSize: '0.75rem', width: '100%', paddingTop: '0.4rem', paddingBottom: '0.4rem', background: 'white' }}
                                            value={empSearchTerm}
                                            onChange={(e) => setEmpSearchTerm(e.target.value)}
                                        />
                                    </div>
                                </div>
                                <div style={{ overflowY: 'auto', flex: 1 }}>
                                    <table className="w-full text-xs" style={{ borderCollapse: 'separate', borderSpacing: 0 }}>
                                        <thead style={{ position: 'sticky', top: 0, background: 'var(--gray-50)', zIndex: 5 }}>
                                            <tr>
                                                <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)', width: '60px' }}>SP.NO</th>
                                                <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)' }}>Name</th>
                                                <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)' }}>Designation</th>
                                                <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)' }}>Dept</th>
                                                <th style={{ textAlign: 'center', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)' }}>Action</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            {filteredEmployees.slice(0, 100).map((emp) => {
                                                const isAlreadyAdded = selectedCourse.participants.some(p => p.EmployeeID === emp.EmployeeID);
                                                return (
                                                    <tr key={emp.EmployeeID} className="hover:bg-white transition-colors">
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-100)', fontWeight: 600 }}>{emp.EmployeeID}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-100)' }}>{emp.FullName}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-100)' }}>{emp.Designation}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-100)' }}>{emp.Department}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-100)', textAlign: 'center' }}>
                                                            <button
                                                                className={`btn btn-sm p-1 ${isAlreadyAdded ? 'text-gray-300 cursor-not-allowed' : 'text-blue-600 hover:bg-blue-50'}`}
                                                                disabled={isAlreadyAdded}
                                                                onClick={() => handleAddParticipant(emp)}
                                                                title={isAlreadyAdded ? "Already added" : "Add to course"}
                                                            >
                                                                <UserPlus size={18} />
                                                            </button>
                                                        </td>
                                                    </tr>
                                                );
                                            })}
                                        </tbody>
                                    </table>
                                </div>
                            </div>

                            <div className="p-6 flex flex-col" style={{ overflow: 'hidden' }}>
                                <div className="flex justify-between items-center mb-4">
                                    <h3 style={{ fontSize: '1rem', margin: 0 }}>Selected Participants List ({selectedCourse.participants.length})</h3>
                                </div>
                                <div style={{ overflowY: 'auto', flex: 1 }}>
                                    {selectedCourse.participants.length === 0 ? (
                                        <div style={{ textAlign: 'center', padding: '4rem 0', color: 'var(--gray-400)' }}>
                                            <Users size={48} style={{ margin: '0 auto 1rem', opacity: 0.1 }} />
                                            <p>No participants added yet.</p>
                                        </div>
                                    ) : (
                                        <table className="w-full text-xs" style={{ borderCollapse: 'separate', borderSpacing: 0 }}>
                                            <thead style={{ position: 'sticky', top: 0, background: 'white', zIndex: 5 }}>
                                                <tr>
                                                    <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)', width: '40px' }}>Sl No.</th>
                                                    <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)', width: '60px' }}>SP.NO</th>
                                                    <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)' }}>Name</th>
                                                    <th style={{ textAlign: 'left', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)' }}>Designation</th>
                                                    <th style={{ textAlign: 'center', padding: '0.5rem', borderBottom: '1px solid var(--gray-200)', color: 'var(--gray-500)' }}>Action</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                {selectedCourse.participants.map((p, idx) => (
                                                    <tr key={p.EmployeeID} className="hover:bg-gray-50 transition-colors">
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-50)' }}>{idx + 1}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-50)', fontWeight: 600, color: 'var(--blue-600)' }}>{p.EmployeeID}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-50)' }}>{p.FullName}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-50)' }}>{p.Designation}</td>
                                                        <td style={{ padding: '0.5rem', borderBottom: '1px solid var(--gray-50)', textAlign: 'center' }}>
                                                            <button className="btn btn-ghost btn-sm text-red-500 p-1" title="Remove" onClick={() => handleRemoveParticipant(p.EmployeeID)}>
                                                                <Trash2 size={16} />
                                                            </button>
                                                        </td>
                                                    </tr>
                                                ))}
                                            </tbody>
                                        </table>
                                    )}
                                </div>
                            </div>
                        </div>

                        <div className="p-4 border-t border-gray-100 flex justify-end gap-3">
                            <button className="btn btn-outline" onClick={() => setShowParticipantModal(false)}>Close</button>
                            <button className="btn btn-primary" onClick={() => setShowParticipantModal(false)}>Save Changes</button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default EPathShala;
