import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, UserPlus, Trash2, Users, Edit2, Save, X, Plus, Upload } from 'lucide-react';
import { api } from '../services/api';
import ImportModal from '../components/ImportModal';
import ProgramLifecycleControl from './ProgramLifecycleControl';

const ProgramDetails = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [program, setProgram] = useState(null);
    const [editedProgram, setEditedProgram] = useState(null);
    const [isEditing, setIsEditing] = useState(false);
    const [participants, setParticipants] = useState([]);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [empNumber, setEmpNumber] = useState('');
    const [adding, setAdding] = useState(false);
    const [error, setError] = useState('');
    const [showImportModal, setShowImportModal] = useState(false);

    useEffect(() => {
        fetchData();
    }, [id]);

    const fetchData = async () => {
        try {
            setLoading(true);
            const [progData, partsData] = await Promise.all([
                api.getProgramme(id),
                api.getProgrammeParticipants(id)
            ]);
            setProgram(progData);
            setEditedProgram(progData);
            setParticipants(partsData);
        } catch (err) {
            console.error(err);
            setError('Failed to load program details');
        } finally {
            setLoading(false);
        }
    };

    const handleEdit = () => {
        setIsEditing(true);
        setEditedProgram({ ...program, Faculty: program.Faculty || [] });
    };

    const handleCancel = () => {
        setIsEditing(false);
        setEditedProgram({ ...program });
    };

    const handleSave = async () => {
        try {
            setSaving(true);
            await api.updateProgramme(id, editedProgram);
            setProgram(editedProgram);
            setIsEditing(false);
            alert('Program updated successfully!');
        } catch (err) {
            console.error(err);
            alert('Failed to update program: ' + (err.message || 'Unknown error'));
        } finally {
            setSaving(false);
        }
    };

    const handleFieldChange = (field, value) => {
        const normalizedValue = typeof value === 'string' ? value.toUpperCase() : value;
        setEditedProgram(prev => ({ ...prev, [field]: normalizedValue }));
    };

    const handleFacultyChange = (index, field, value) => {
        const newFaculty = [...(editedProgram.Faculty || [])];
        const normalizedValue = typeof value === 'string' ? value.toUpperCase() : value;
        newFaculty[index] = { ...newFaculty[index], [field]: normalizedValue };
        setEditedProgram(prev => ({ ...prev, Faculty: newFaculty }));
    };

    const addFaculty = () => {
        const newFaculty = [...(editedProgram.Faculty || []), {
            FacultyName: '',
            FacultyDuration: '',
            Email: ''
        }];
        setEditedProgram(prev => ({ ...prev, Faculty: newFaculty }));
    };

    const removeFaculty = (index) => {
        const newFaculty = (editedProgram.Faculty || []).filter((_, i) => i !== index);
        setEditedProgram(prev => ({ ...prev, Faculty: newFaculty }));
    };

    const handleAddParticipant = async (e) => {
        e.preventDefault();
        if (!empNumber.trim()) return;

        try {
            setAdding(true);
            setError('');
            await api.addProgrammeParticipant(id, empNumber);
            setEmpNumber('');
            const parts = await api.getProgrammeParticipants(id);
            setParticipants(parts);
        } catch (err) {
            setError(err.message || 'Failed to add participant');
        } finally {
            setAdding(false);
        }
    };

    const handleRemoveParticipant = async (empId) => {
        if (!window.confirm('Are you sure you want to remove this participant?')) return;
        try {
            await api.removeProgrammeParticipant(id, empId);
            setParticipants(prev => prev.filter(p => p.EmployeeID !== empId));
        } catch (err) {
            console.error(err);
            alert('Failed to remove participant');
        }
    };

    if (loading) {
        return (
            <div className="flex justify-center items-center h-screen">
                <div className="spinner"></div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="p-8 text-red-600">
                <h2 className="text-xl font-bold mb-2">Error Loading Program</h2>
                <p>{error}</p>
                <button
                    onClick={() => navigate('/programmes')}
                    className="btn btn-outline mt-4"
                >
                    Back to Programs
                </button>
            </div>
        );
    }

    if (!program) {
        return <div className="p-8">Program not found (ID: {id})</div>;
    }

    const displayData = isEditing ? editedProgram : program;

    return (
        <div className="max-w-6xl mx-auto p-6">
            <button
                onClick={() => navigate('/programmes')}
                className="btn btn-ghost mb-6 flex items-center gap-2"
            >
                <ArrowLeft size={18} /> Back to Programs
            </button>

            <div className="flex justify-between items-center mb-6">
                <h1 className="text-2xl font-bold text-gray-900">Program Details</h1>
                <div className="flex gap-2">
                    {!isEditing ? (
                        <button
                            onClick={handleEdit}
                            className="btn btn-primary flex items-center gap-2"
                        >
                            <Edit2 size={18} /> Edit
                        </button>
                    ) : (
                        <>
                            <button
                                onClick={handleCancel}
                                className="btn btn-outline flex items-center gap-2"
                                disabled={saving}
                            >
                                <X size={18} /> Cancel
                            </button>
                            <button
                                onClick={handleSave}
                                className="btn btn-primary flex items-center gap-2"
                                disabled={saving}
                            >
                                <Save size={18} /> {saving ? 'Saving...' : 'Save'}
                            </button>
                        </>
                    )}
                </div>
            </div>

            <div className="flex gap-6 mb-8">
                <div className="flex-1">
                    <div className="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden">
                        <table className="w-full text-sm text-left">
                            <tbody>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700 w-1/3">Program Name</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <input
                                                type="text"
                                                value={displayData.ProgrammeTitle}
                                                onChange={(e) => handleFieldChange('ProgrammeTitle', e.target.value)}
                                                className="w-full px-2 py-1 border border-gray-300 rounded"
                                                style={{ textTransform: 'uppercase' }}
                                            />
                                        ) : displayData.ProgrammeTitle}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Program ID</th>
                                    <td className="py-3 px-6 text-gray-600">{displayData.ProgrammeID}</td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Mode of Program</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <select
                                                value={displayData.Code}
                                                onChange={(e) => handleFieldChange('Code', e.target.value)}
                                                className="px-2 py-1 border border-gray-300 rounded"
                                            >
                                                <option value="INHOUSE">INHOUSE</option>
                                                <option value="SPONSOR">SPONSOR</option>
                                                <option value="FOREIGN">FOREIGN</option>
                                            </select>
                                        ) : (
                                            <>
                                                <span className={`badge ${displayData.Code === 'Inhouse' ? 'badge-primary' : 'badge-secondary'}`}>
                                                    {displayData.Code}
                                                </span>
                                                {displayData.PCode && <span className="ml-2 text-gray-500">(Program Code: {displayData.PCode})</span>}
                                            </>
                                        )}
                                    </td>
                                </tr>
                                {displayData.MTICode && (
                                    <tr className="border-b">
                                        <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">MTI Code</th>
                                        <td className="py-3 px-6">
                                            {isEditing ? (
                                                <input
                                                    type="text"
                                                    value={displayData.MTICode}
                                                    onChange={(e) => handleFieldChange('MTICode', e.target.value)}
                                                    className="w-full px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                            ) : displayData.MTICode}
                                        </td>
                                    </tr>
                                )}
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Category</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <div className="flex gap-2">
                                                <input
                                                    type="text"
                                                    value={displayData.MainHead}
                                                    onChange={(e) => handleFieldChange('MainHead', e.target.value)}
                                                    placeholder="Main Head"
                                                    className="flex-1 px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                                <input
                                                    type="text"
                                                    value={displayData.SubHead || ''}
                                                    onChange={(e) => handleFieldChange('SubHead', e.target.value)}
                                                    placeholder="Sub Head"
                                                    className="flex-1 px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                            </div>
                                        ) : `${displayData.MainHead} ${displayData.SubHead ? `• ${displayData.SubHead}` : ''}`}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Mode of Training</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <select
                                                value={displayData.ModeOfTarget || ''}
                                                onChange={(e) => handleFieldChange('ModeOfTarget', e.target.value)}
                                                className="px-2 py-1 border border-gray-300 rounded"
                                            >
                                                <option value="">SELECT MODE</option>
                                                <option value="ONLINE">ONLINE</option>
                                                <option value="OFFLINE">OFFLINE</option>
                                            </select>
                                        ) : (displayData.ModeOfTarget || '-')}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Dates</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <div className="flex gap-2">
                                                <input
                                                    type="date"
                                                    value={displayData.TrainingDate}
                                                    onChange={(e) => handleFieldChange('TrainingDate', e.target.value)}
                                                    className="px-2 py-1 border border-gray-300 rounded"
                                                />
                                                <span>to</span>
                                                <input
                                                    type="date"
                                                    value={displayData.EndDate || ''}
                                                    onChange={(e) => handleFieldChange('EndDate', e.target.value)}
                                                    className="px-2 py-1 border border-gray-300 rounded"
                                                />
                                            </div>
                                        ) : `${displayData.TrainingDate} ${displayData.EndDate ? `to ${displayData.EndDate}` : ''}`}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Duration</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <div className="flex gap-2">
                                                <input
                                                    type="number"
                                                    value={displayData.DurationDays}
                                                    onChange={(e) => handleFieldChange('DurationDays', e.target.value)}
                                                    className="w-24 px-2 py-1 border border-gray-300 rounded"
                                                />
                                                <span>Days</span>
                                                <input
                                                    type="number"
                                                    value={displayData.ManDays || ''}
                                                    onChange={(e) => handleFieldChange('ManDays', e.target.value)}
                                                    placeholder="Man Days"
                                                    className="w-24 px-2 py-1 border border-gray-300 rounded"
                                                />
                                            </div>
                                        ) : `${displayData.DurationDays} Days ${displayData.ManDays ? `(${displayData.ManDays} Man Days)` : ''}`}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Location</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <div className="flex gap-2">
                                                <input
                                                    type="text"
                                                    value={displayData.Location || ''}
                                                    onChange={(e) => handleFieldChange('Location', e.target.value)}
                                                    placeholder="Location"
                                                    className="flex-1 px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                                <input
                                                    type="text"
                                                    value={displayData.State || ''}
                                                    onChange={(e) => handleFieldChange('State', e.target.value)}
                                                    placeholder="State"
                                                    className="flex-1 px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                                <input
                                                    type="text"
                                                    value={displayData.Country || ''}
                                                    onChange={(e) => handleFieldChange('Country', e.target.value)}
                                                    placeholder="Country"
                                                    className="flex-1 px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                            </div>
                                        ) : (
                                            <>
                                                {displayData.Location || 'Not specified'}
                                                {displayData.State && `, ${displayData.State}`}
                                                {displayData.Country && `, ${displayData.Country}`}
                                            </>
                                        )}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Subject</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <input
                                                type="text"
                                                value={displayData.Subject || ''}
                                                onChange={(e) => handleFieldChange('Subject', e.target.value)}
                                                className="w-full px-2 py-1 border border-gray-300 rounded"
                                                style={{ textTransform: 'uppercase' }}
                                            />
                                        ) : (displayData.Subject || '-')}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Description</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <textarea
                                                value={displayData.Description || ''}
                                                onChange={(e) => handleFieldChange('Description', e.target.value)}
                                                rows="3"
                                                className="w-full px-2 py-1 border border-gray-300 rounded"
                                                style={{ textTransform: 'uppercase' }}
                                            />
                                        ) : (displayData.Description || '-')}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Faculty</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <div className="space-y-3">
                                                {(displayData.Faculty || []).map((fac, idx) => (
                                                    <div key={idx} className="border rounded p-3 bg-gray-50">
                                                        <div className="flex justify-between items-start mb-2">
                                                            <span className="font-medium text-sm">Faculty {idx + 1}</span>
                                                            {(displayData.Faculty || []).length > 1 && (
                                                                <button
                                                                    type="button"
                                                                    onClick={() => removeFaculty(idx)}
                                                                    className="text-red-600 hover:text-red-800 text-sm"
                                                                >
                                                                    Remove
                                                                </button>
                                                            )}
                                                        </div>
                                                        <div className="space-y-2">
                                                            <input
                                                                type="text"
                                                                value={fac.FacultyName || ''}
                                                                onChange={(e) => handleFacultyChange(idx, 'FacultyName', e.target.value)}
                                                                placeholder="Faculty Name"
                                                                className="w-full px-2 py-1 border border-gray-300 rounded text-sm"
                                                                style={{ textTransform: 'uppercase' }}
                                                            />
                                                            <input
                                                                type="text"
                                                                value={fac.FacultyDuration || ''}
                                                                onChange={(e) => handleFacultyChange(idx, 'FacultyDuration', e.target.value)}
                                                                placeholder="Duration"
                                                                className="w-full px-2 py-1 border border-gray-300 rounded text-sm"
                                                                style={{ textTransform: 'uppercase' }}
                                                            />
                                                            <input
                                                                type="email"
                                                                value={fac.Email || ''}
                                                                onChange={(e) => handleFacultyChange(idx, 'Email', e.target.value)}
                                                                placeholder="Email"
                                                                className="w-full px-2 py-1 border border-gray-300 rounded text-sm"
                                                            />
                                                        </div>
                                                    </div>
                                                ))}
                                                <button
                                                    type="button"
                                                    onClick={addFaculty}
                                                    className="btn btn-outline btn-sm flex items-center gap-2"
                                                >
                                                    <Plus size={16} /> Add Faculty
                                                </button>
                                            </div>
                                        ) : (
                                            displayData.Faculty && displayData.Faculty.length > 0 ? (
                                                <ul className="list-disc pl-4 space-y-1">
                                                    {displayData.Faculty.map((fac, idx) => (
                                                        <li key={idx}>
                                                            <span className="font-medium">{fac.FacultyName || 'Unknown'}</span>
                                                            {fac.FacultyDuration && <span className="text-gray-500 text-xs ml-2">({fac.FacultyDuration})</span>}
                                                            {fac.Email && <span className="text-gray-500 text-xs ml-2">- {fac.Email}</span>}
                                                        </li>
                                                    ))}
                                                </ul>
                                            ) : (
                                                <span className="text-gray-500 italic">No faculty assigned</span>
                                            )
                                        )}
                                    </td>
                                </tr>
                                <tr className="border-b">
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Organizer</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <div className="space-y-2">
                                                <input
                                                    type="text"
                                                    value={displayData.OrganizerName || ''}
                                                    onChange={(e) => handleFieldChange('OrganizerName', e.target.value)}
                                                    placeholder="Name"
                                                    className="w-full px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                                <input
                                                    type="text"
                                                    value={displayData.OrganizerMobile || ''}
                                                    onChange={(e) => handleFieldChange('OrganizerMobile', e.target.value)}
                                                    placeholder="Mobile"
                                                    className="w-full px-2 py-1 border border-gray-300 rounded"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                                <input
                                                    type="email"
                                                    value={displayData.OrganizerEmail || ''}
                                                    onChange={(e) => handleFieldChange('OrganizerEmail', e.target.value)}
                                                    placeholder="Email"
                                                    className="w-full px-2 py-1 border border-gray-300 rounded"
                                                />
                                            </div>
                                        ) : (
                                            <div>
                                                <div>{displayData.OrganizerName || 'N/A'}</div>
                                                {displayData.OrganizerMobile && <div className="text-sm text-gray-500">Ph: {displayData.OrganizerMobile}</div>}
                                                {displayData.OrganizerEmail && <div className="text-sm text-gray-500">Email: {displayData.OrganizerEmail}</div>}
                                            </div>
                                        )}
                                    </td>
                                </tr>
                                <tr>
                                    <th className="py-3 px-6 bg-gray-50 font-medium text-gray-700">Confirmation Status</th>
                                    <td className="py-3 px-6">
                                        {isEditing ? (
                                            <select
                                                value={displayData.Confirm || ''}
                                                onChange={(e) => handleFieldChange('Confirm', e.target.value)}
                                                className="px-2 py-1 border border-gray-300 rounded"
                                            >
                                                <option value="">PENDING</option>
                                                <option value="YES">YES</option>
                                                <option value="NO">NO</option>
                                            </select>
                                        ) : (
                                            <span className={`badge ${displayData.Confirm === 'Yes' ? 'badge-success' : 'badge-warning'}`}>
                                                {displayData.Confirm || 'Pending'}
                                            </span>
                                        )}
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
                {!isEditing && (
                    <div className="w-80">
                        <ProgramLifecycleControl programId={id} />
                    </div>
                )}
            </div>

            {/* Participants Section */}
            <div className="bg-white rounded-lg shadow-sm border border-gray-200">
                <div className="p-6 border-b border-gray-200 flex justify-between items-center">
                    <div className="flex items-center gap-3">
                        <Users className="text-primary" size={24} />
                        <h2 className="text-lg font-semibold">Participants</h2>
                        <span className="badge badge-secondary">{participants.length} Enrolled</span>
                    </div>
                    <button
                        className="btn btn-outline btn-sm flex items-center gap-2"
                        onClick={() => setShowImportModal(true)}
                    >
                        <Upload size={16} /> Import from Excel
                    </button>
                </div>

                <div className="p-6">
                    <div className="mb-8 bg-gray-50 p-4 rounded-lg flex items-end gap-4">
                        <div className="flex-1">
                            <label className="block text-sm font-medium text-gray-700 mb-1">Add Employee</label>
                            <input
                                type="text"
                                value={empNumber}
                                onChange={(e) => setEmpNumber(e.target.value.toUpperCase())}
                                placeholder="Enter Employee Number (e.g., E123)"
                                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                                style={{ textTransform: 'uppercase' }}
                            />
                        </div>
                        <button
                            onClick={handleAddParticipant}
                            disabled={adding || !empNumber}
                            className="btn btn-primary flex items-center gap-2"
                        >
                            <UserPlus size={18} />
                            {adding ? 'Adding...' : 'Add Participant'}
                        </button>
                    </div>

                    {error && (
                        <div className="mb-4 p-3 bg-red-50 text-red-700 rounded-md text-sm border border-red-200">
                            {error}
                        </div>
                    )}

                    <div className="overflow-x-auto">
                        <table className="w-full">
                            <thead>
                                <tr className="border-b border-gray-200">
                                    <th className="text-left py-3 px-4 font-medium text-gray-600">Sl. No</th>
                                    <th className="text-left py-3 px-4 font-medium text-gray-600">Emp Number</th>
                                    <th className="text-left py-3 px-4 font-medium text-gray-600">Name</th>
                                    <th className="text-left py-3 px-4 font-medium text-gray-600">Department</th>
                                    <th className="text-left py-3 px-4 font-medium text-gray-600">Designation</th>
                                    <th className="text-right py-3 px-4 font-medium text-gray-600">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {participants.length === 0 ? (
                                    <tr>
                                        <td colSpan="6" className="text-center py-8 text-gray-500">
                                            No participants added yet.
                                        </td>
                                    </tr>
                                ) : (
                                    participants.map((p, index) => (
                                        <tr key={p.EmployeeID} className="border-b border-gray-100 hover:bg-gray-50">
                                            <td className="py-3 px-4">{index + 1}</td>
                                            <td className="py-3 px-4 font-medium text-gray-900">{p.EmployeeNumber}</td>
                                            <td className="py-3 px-4">{p.FullName}</td>
                                            <td className="py-3 px-4">
                                                <span className="badge badge-outline">{p.Department}</span>
                                            </td>
                                            <td className="py-3 px-4 text-gray-600">{p.Designation}</td>
                                            <td className="py-3 px-4 text-right">
                                                <button
                                                    onClick={() => handleRemoveParticipant(p.EmployeeID)}
                                                    className="p-1 text-red-600 hover:bg-red-50 rounded"
                                                    title="Remove"
                                                >
                                                    <Trash2 size={16} />
                                                </button>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
            {showImportModal && (
                <ImportModal
                    isOpen={showImportModal}
                    onClose={() => setShowImportModal(false)}
                    type="participation"
                    onImportSuccess={() => api.getProgrammeParticipants(id).then(setParticipants)}
                />
            )}
        </div>
    );
};

export default ProgramDetails;
