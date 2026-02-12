import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Plus, Search, Filter, Edit, Trash2, Upload } from 'lucide-react';
import { api } from '../services/api';
import ImportModal from '../components/ImportModal';

const EmployeeMaster = () => {
    const navigate = useNavigate();
    const [employees, setEmployees] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showModal, setShowModal] = useState(false);
    const [showImportModal, setShowImportModal] = useState(false);
    const [searchTerm, setSearchTerm] = useState('');
    const [deptFilter, setDeptFilter] = useState('All Departments');
    const [catFilter, setCatFilter] = useState('All Categories');
    const [statusFilter, setStatusFilter] = useState('All Status');
    const [showFilters, setShowFilters] = useState(false);
    const [selectedFile, setSelectedFile] = useState(null);
    const fileInputRef = React.useRef(null);

    const [formData, setFormData] = useState({
        EmployeeNumber: '',
        FullName: '',
        Gender: 'MALE',
        Designation: '',
        IsExecutive: 0,
        Category: 'UR',
        DateOfJoining: '',
        Department: '',
        Status: 'ACTIVE',
        Staff: 'WORK',
        Grade: ''
    });

    useEffect(() => {
        fetchEmployees();
    }, []);

    const fetchEmployees = async () => {
        try {
            setLoading(true);
            const data = await api.getEmployees();
            setEmployees(data);
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            await api.createEmployee(formData);
            setShowModal(false);
            setFormData({
                EmployeeNumber: '',
                FullName: '',
                Gender: 'MALE',
                Designation: '',
                IsExecutive: 0,
                Category: 'UR',
                DateOfJoining: '',
                Department: '',
                Status: 'ACTIVE',
                Staff: 'WORK',
                Grade: ''
            });
            fetchEmployees();
        } catch (error) {
            console.error(error);
            alert('Failed to create employee');
        }
    };

    const handleInputChange = (e) => {
        const { name, value, type } = e.target;
        // Convert to uppercase for text inputs only
        const isText = type === 'text' || !type || e.target.tagName === 'INPUT' && type !== 'date';
        const finalValue = isText ? value.toUpperCase() : value;
        setFormData(prev => ({ ...prev, [name]: finalValue }));
    };

    const departments = ['All Departments', ...new Set(employees.map(e => e.Department).filter(Boolean))].sort();
    const categories = ['All Categories', 'UR', 'SC', 'ST', 'OBC'];
    const statuses = ['All Status', 'ACTIVE', 'INACTIVE'];

    const handleImportClick = () => {
        fileInputRef.current.click();
    };

    const handleFileSelect = (e) => {
        const file = e.target.files[0];
        if (file) {
            setSelectedFile(file);
            setShowImportModal(true);
            // Reset input so same file can be selected again if needed
            e.target.value = '';
        }
    };

    const filteredEmployees = employees.filter(emp => {
        const matchesSearch = (emp.FullName || '').toLowerCase().includes(searchTerm.toLowerCase()) ||
            (emp.EmployeeNumber || '').toLowerCase().includes(searchTerm.toLowerCase());
        const matchesDept = deptFilter === 'All Departments' || emp.Department === deptFilter;
        const matchesCat = catFilter === 'All Categories' || emp.Category === catFilter;
        const matchesStatus = statusFilter === 'All Status' || emp.Status === statusFilter;

        return matchesSearch && matchesDept && matchesCat && matchesStatus;
    });

    if (loading) {
        return (
            <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '400px' }}>
                <div className="spinner"></div>
            </div>
        );
    }

    return (
        <div style={{
            height: 'calc(100vh - var(--header-height) - 4rem)',
            display: 'flex',
            flexDirection: 'column',
            gap: '1rem'
        }}>
            <div className="page-header flex justify-between items-start" style={{ marginBottom: 0 }}>
                <div>
                    <h1 className="page-title">Employee Master</h1>
                    <p className="page-description">Manage employee records and information</p>
                </div>
                <div className="flex gap-2">
                    <input
                        type="file"
                        ref={fileInputRef}
                        style={{ display: 'none' }}
                        accept=".xlsx,.xls,.csv"
                        onChange={handleFileSelect}
                    />
                    <button className="btn btn-outline" onClick={handleImportClick}>
                        <Upload size={18} /> Import
                    </button>
                    <button className="btn btn-primary" onClick={() => setShowModal(true)}>
                        <Plus size={18} /> Add Employee
                    </button>
                </div>
            </div>

            <div className="action-strip">
                <div className="search-box">
                    <Search size={18} className="search-icon" />
                    <input
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                        placeholder="Search by name or employee ID..."
                    />
                </div>
                <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
                    <select
                        value={deptFilter}
                        onChange={(e) => setDeptFilter(e.target.value)}
                        style={{ marginBottom: 0, width: '200px' }}
                    >
                        {departments.map(dept => <option key={dept} value={dept}>{dept}</option>)}
                    </select>

                    {showFilters && (
                        <div className="flex gap-2">
                            <select
                                value={catFilter}
                                onChange={(e) => setCatFilter(e.target.value)}
                                style={{ marginBottom: 0, width: '160px' }}
                            >
                                {categories.map(cat => <option key={cat} value={cat}>{cat}</option>)}
                            </select>
                            <select
                                value={statusFilter}
                                onChange={(e) => setStatusFilter(e.target.value)}
                                style={{ marginBottom: 0, width: '140px' }}
                            >
                                {statuses.map(status => <option key={status} value={status}>{status}</option>)}
                            </select>
                        </div>
                    )}

                    <button
                        className={`btn ${showFilters ? 'btn-primary' : 'btn-ghost'}`}
                        onClick={() => setShowFilters(!showFilters)}
                    >
                        <Filter size={18} /> {showFilters ? 'Hide Filters' : 'More Filters'}
                    </button>

                    {(deptFilter !== 'All Departments' || catFilter !== 'All Categories' || statusFilter !== 'All Status') && (
                        <button
                            className="btn btn-ghost"
                            onClick={() => {
                                setDeptFilter('All Departments');
                                setCatFilter('All Categories');
                                setStatusFilter('All Status');
                            }}
                            style={{ color: 'var(--error)' }}
                        >
                            Reset
                        </button>
                    )}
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
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Employee ID</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Full Name</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Designation</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Department</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Category</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Grade</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Gender</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Status</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filteredEmployees.map((emp) => (
                                <tr
                                    key={emp.EmployeeID}
                                    onClick={() => navigate(`/employees/${emp.EmployeeID}`)}
                                    style={{ cursor: 'pointer' }}
                                    className="hover:bg-gray-50 transition-colors"
                                >
                                    <td style={{ fontWeight: 600, color: 'var(--sail-blue)', whiteSpace: 'nowrap' }}>{emp.EmployeeNumber}</td>
                                    <td style={{ fontWeight: 500, color: 'var(--gray-900)', whiteSpace: 'nowrap' }}>{emp.FullName}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>{emp.Designation}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>{emp.Department}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>{emp.Category}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>{emp.Grade}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>{emp.Gender}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <span className={`badge ${emp.Status === 'Active' ? 'badge-success' : 'badge-warning'}`}>
                                            {emp.Status || 'Active'}
                                        </span>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <button
                                            className="btn btn-ghost btn-sm"
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                navigate(`/employees/${emp.EmployeeID}`);
                                            }}
                                            style={{ color: 'var(--sail-blue)' }}
                                        >
                                            View Details
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            {filteredEmployees.length === 0 && (
                                <tr>
                                    <td colSpan="9" style={{ textAlign: 'center', padding: '3rem', color: 'var(--gray-500)' }}>
                                        No employees found.
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>

            <div style={{
                padding: '1rem 0',
                color: 'var(--gray-600)',
                fontSize: '0.875rem',
                borderTop: '1px solid var(--gray-200)',
                flex: '0 0 auto'
            }}>
                Showing {filteredEmployees.length} of {employees.length} employees
            </div>

            {showModal && (
                <div style={{
                    position: 'fixed',
                    inset: 0,
                    background: 'rgba(0,0,0,0.5)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    zIndex: 50,
                    backdropFilter: 'blur(4px)'
                }}>
                    <div className="card" style={{ width: '550px', maxHeight: '90vh', overflowY: 'auto' }}>
                        <div className="flex justify-between items-center mb-6">
                            <h2 style={{ margin: 0 }}>Add New Employee</h2>
                            <button
                                className="btn btn-ghost"
                                onClick={() => setShowModal(false)}
                                style={{ padding: '0.5rem' }}
                            >
                                ✕
                            </button>
                        </div>
                        <form onSubmit={handleSubmit}>
                            <div className="flex gap-4">
                                <div className="w-full">
                                    <label>Employee ID *</label>
                                    <input
                                        required
                                        name="EmployeeNumber"
                                        value={formData.EmployeeNumber}
                                        onChange={handleInputChange}
                                        placeholder="e.g., EMP001"
                                        style={{ textTransform: 'uppercase' }}
                                    />
                                </div>
                                <div className="w-full">
                                    <label>Full Name *</label>
                                    <input
                                        required
                                        name="FullName"
                                        value={formData.FullName}
                                        onChange={handleInputChange}
                                        placeholder="Enter full name"
                                        style={{ textTransform: 'uppercase' }}
                                    />
                                </div>
                            </div>

                            <div className="flex gap-4">
                                <div className="w-full">
                                    <label>Gender *</label>
                                    <select name="Gender" value={formData.Gender} onChange={handleInputChange}>
                                        <option value="MALE">MALE</option>
                                        <option value="FEMALE">FEMALE</option>
                                        <option value="OTHERS">OTHERS</option>
                                    </select>
                                </div>
                                <div className="w-full">
                                    <label>Designation *</label>
                                    <input
                                        required
                                        name="Designation"
                                        value={formData.Designation}
                                        onChange={handleInputChange}
                                        placeholder="e.g., Manager, Engineer"
                                        style={{ textTransform: 'uppercase' }}
                                    />
                                </div>
                                <div className="w-full">
                                    <label>Department *</label>
                                    <input
                                        required
                                        name="Department"
                                        value={formData.Department}
                                        onChange={handleInputChange}
                                        placeholder="e.g., HR, Production"
                                        style={{ textTransform: 'uppercase' }}
                                    />
                                </div>
                            </div>

                            <div className="flex gap-4">
                                <div className="w-full">
                                    <label>Employee Type *</label>
                                    <select
                                        name="IsExecutive"
                                        value={formData.IsExecutive}
                                        onChange={e => setFormData({ ...formData, IsExecutive: parseInt(e.target.value) })}
                                    >
                                        <option value="0">Non-Executive</option>
                                        <option value="1">Executive</option>
                                    </select>
                                </div>
                                <div className="w-full">
                                    <label>Category *</label>
                                    <select name="Category" value={formData.Category} onChange={handleInputChange}>
                                        <option>UR</option>
                                        <option>SC</option>
                                        <option>ST</option>
                                        <option>OBC</option>
                                    </select>
                                </div>
                                <div className="w-full">
                                    <label>Staff *</label>
                                    <select name="Staff" value={formData.Staff} onChange={handleInputChange}>
                                        <option value="WORK">WORK</option>
                                        <option value="NON-WORK">NON-WORK</option>
                                    </select>
                                </div>
                            </div>

                            <div className="flex gap-4">
                                <div className="w-full">
                                    <label>Grade *</label>
                                    <input
                                        name="Grade"
                                        value={formData.Grade}
                                        onChange={handleInputChange}
                                        placeholder="e.g., E-1, S-1"
                                        style={{ textTransform: 'uppercase' }}
                                    />
                                </div>
                                <div className="w-full">
                                    <label>Date of Joining *</label>
                                    <input
                                        required
                                        type="date"
                                        name="DateOfJoining"
                                        value={formData.DateOfJoining}
                                        onChange={handleInputChange}
                                    />
                                </div>
                            </div>

                            <div className="form-group">
                                <label>Status *</label>
                                <select name="Status" value={formData.Status} onChange={handleInputChange}>
                                    <option value="ACTIVE">ACTIVE</option>
                                    <option value="INACTIVE">INACTIVE</option>
                                </select>
                            </div>

                            <div className="flex gap-4" style={{ marginTop: '2rem' }}>
                                <button
                                    type="button"
                                    className="btn btn-outline w-full"
                                    onClick={() => setShowModal(false)}
                                >
                                    Cancel
                                </button>
                                <button type="submit" className="btn btn-primary w-full">
                                    <Plus size={18} />
                                    Create Employee
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
            {showImportModal && (
                <ImportModal
                    isOpen={showImportModal}
                    onClose={() => {
                        setShowImportModal(false);
                        setSelectedFile(null);
                    }}
                    type="employees"
                    onImportSuccess={fetchEmployees}
                    initialFile={selectedFile}
                />
            )}
        </div>
    );
};

export default EmployeeMaster;

