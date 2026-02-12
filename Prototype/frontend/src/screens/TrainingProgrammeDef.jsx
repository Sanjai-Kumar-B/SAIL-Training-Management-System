import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Plus, Search, BookOpen, Clock, User, Trash2, Upload } from 'lucide-react';
import { api } from '../services/api';
import ImportModal from '../components/ImportModal';

const TrainingProgrammeDef = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const [programmes, setProgrammes] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showModal, setShowModal] = useState(false);
    const [showImportModal, setShowImportModal] = useState(false);
    const [activeSection, setActiveSection] = useState('Program Details');
    const [showFilters, setShowFilters] = useState(false);
    const [showExportMenu, setShowExportMenu] = useState(false);
    const [filters, setFilters] = useState({
        mode: '',
        category: '',
        location: '',
        subject: '',
        compliance: '',
        financials: false
    });
    const [pressTimer, setPressTimer] = useState(null);
    const [selectedProgramId, setSelectedProgramId] = useState(null);
    const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
    const [formData, setFormData] = useState({
        ProgrammeTitle: '',
        Code: 'INHOUSE',
        Description: '',
        DurationDays: 1,
        MainHead: 'NEW ENTRANTS',
        SubHead: '',
        FacultyVendor: 'INTERNAL',
        InternalEmpID: '',
        ExternalName: '',
        ExternalPhone: '',
        ExternalLocation: '',
        State: '',
        Country: '',
        TrainingDate: '',
        EndDate: '',
        Location: '',
        ModeOfTarget: '',
        MTICode: '',
        PCode: '',
        Subject: '',
        ManDays: '',
        OrganizerName: '',
        OrganizerMobile: '',
        OrganizerEmail: '',
        Confirm: '',
        ProgramType: '',
        FinancialAmount: '',
        Faculty: [{
            Vendor: 'INTERNAL',
            InternalEmpID: '',
            ExternalName: '',
            ExternalPhone: '',
            ExternalLocation: '',
            FacultyName: '',
            FacultyDuration: '',
            Email: ''
        }]
    });

    useEffect(() => {
        const compliance = searchParams.get('compliance');
        const filterType = searchParams.get('filter');

        if (compliance) {
            setFilters(prev => ({ ...prev, compliance }));
        }
        if (filterType === 'financials') {
            setFilters(prev => ({ ...prev, financials: true }));
        }

        fetchProgrammes();
    }, [searchParams]);

    const fetchProgrammes = async () => {
        try {
            setLoading(true);
            const data = await api.getProgrammes();
            setProgrammes(data);
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    // Auto-calculate duration when dates change
    useEffect(() => {
        if (formData.TrainingDate && formData.EndDate) {
            const start = new Date(formData.TrainingDate);
            const end = new Date(formData.EndDate);

            // Check validity
            if (!isNaN(start.getTime()) && !isNaN(end.getTime())) {
                const diffTime = Math.abs(end - start);
                const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;

                // Update only if different to avoid potential loops (though with primitive check it's unlikely with separate number)
                // Also ensure positive duration
                if (diffDays > 0 && diffDays !== formData.DurationDays) {
                    setFormData(prev => ({ ...prev, DurationDays: diffDays }));
                }
            }
        }
    }, [formData.TrainingDate, formData.EndDate]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!validateAll()) {
            alert('Please fill all required fields in all sections.');
            return;
        }
        try {
            await api.createProgramme(formData);
            setShowModal(false);
            setFormData({
                ProgrammeTitle: '',
                Modeofprogram: 'INHOUSE',
                Description: '',
                DurationDays: 1,
                MainHead: 'NEW ENTRANTS',
                SubHead: '',
                FacultyVendor: 'INTERNAL',
                InternalEmpID: '',
                ExternalName: '',
                ExternalPhone: '',
                ExternalLocation: '',
                State: '',
                Country: '',
                TrainingDate: '',
                EndDate: '',
                Location: '',
                ModeOfTarget: '',
                MTICode: '',
                PCode: '',
                Subject: '',
                ManDays: '',
                OrganizerName: '',
                OrganizerMobile: '',
                OrganizerEmail: '',
                Confirm: '',
                ProgramType: '',
                FinancialAmount: '',
                Faculty: [{
                    Vendor: 'INTERNAL',
                    InternalEmpID: '',
                    ExternalName: '',
                    ExternalPhone: '',
                    ExternalLocation: '',
                    FacultyName: '',
                    FacultyDuration: '',
                    Email: ''
                }]
            });
            fetchProgrammes();
        } catch (error) {
            console.error(error);
            alert('Failed to create programme');
        }
    };

    const handleInputChange = (e) => {
        const { name, value, type } = e.target;
        const normalizedValue = type === 'text' || e.target.tagName === 'TEXTAREA' ? value.toUpperCase() : value;
        setFormData(prev => ({ ...prev, [name]: normalizedValue }));
    };

    const handleCheckboxChange = (e) => {
        const { value, checked } = e.target;
        const upValue = value.toUpperCase();
        setFormData(prev => {
            const currentSubjects = prev.Subject ? prev.Subject.split(', ').filter(s => s) : [];
            if (checked) {
                return { ...prev, Subject: [...currentSubjects, upValue].join(', ') };
            } else {
                return { ...prev, Subject: currentSubjects.filter(s => s !== upValue).join(', ') };
            }
        });
    };

    const handleFacultyChange = (index, field, value) => {
        const newFaculty = [...formData.Faculty];
        const normalizedValue = typeof value === 'string' ? value.toUpperCase() : value;
        newFaculty[index] = { ...newFaculty[index], [field]: normalizedValue };
        setFormData(prev => ({ ...prev, Faculty: newFaculty }));
    };

    const addFaculty = () => {
        setFormData(prev => ({
            ...prev,
            Faculty: [...prev.Faculty, {
                Vendor: 'Internal',
                InternalEmpID: '',
                ExternalName: '',
                ExternalPhone: '',
                ExternalLocation: '',
                FacultyName: '',
                FacultyDuration: '',
                Email: ''
            }]
        }));
    };

    const removeFaculty = (index) => {
        if (formData.Faculty.length === 1) return;
        const newFaculty = formData.Faculty.filter((_, i) => i !== index);
        setFormData(prev => ({ ...prev, Faculty: newFaculty }));
    };

    const sections = formData.Code === 'INHOUSE'
        ? ['Program Details', 'Faculty Details', 'Venue']
        : ['Program Details', 'Venue'];

    const validateAll = () => {
        // Validate Program Details
        if (!formData.Code || !formData.ProgrammeTitle || !formData.DurationDays || !formData.MainHead) {
            setActiveSection('Program Details');
            return false;
        }

        // Validate Faculty Details
        if (formData.Code === 'INHOUSE') {
            const isFacultyValid = formData.Faculty.every(f =>
                f.Vendor &&
                (f.Vendor === 'INTERNAL' ? f.InternalEmpID : (f.ExternalName && f.ExternalPhone))
            );
            if (!isFacultyValid) {
                setActiveSection('Faculty Details');
                return false;
            }
        }

        // Validate Venue
        if (!formData.ModeOfTarget) {
            setActiveSection('Venue');
            return false;
        }
        if (formData.Code === 'SPONSOR' && !formData.State) {
            setActiveSection('Venue');
            return false;
        }
        if (formData.Code === 'FOREIGN' && !formData.Country) {
            setActiveSection('Venue');
            return false;
        }

        return true;
    };

    const canProceedToNext = () => {
        if (activeSection === 'Program Details') {
            return formData.Code && formData.ProgrammeTitle && formData.DurationDays && formData.MainHead;
        }
        if (activeSection === 'Faculty Details') {
            return formData.Faculty.every(f =>
                f.Vendor &&
                (f.Vendor === 'INTERNAL' ? f.InternalEmpID : (f.ExternalName && f.ExternalPhone))
            );
        }
        if (activeSection === 'Venue') {
            return formData.ModeOfTarget;
        }
        return true;
    };

    const handleNext = () => {
        if (!canProceedToNext()) {
            alert('Please fill all required fields before proceeding.');
            return;
        }
        const currentIndex = sections.indexOf(activeSection);
        if (currentIndex < sections.length - 1) {
            setActiveSection(sections[currentIndex + 1]);
        }
    };

    const handlePrevious = () => {
        const currentIndex = sections.indexOf(activeSection);
        if (currentIndex > 0) {
            setActiveSection(sections[currentIndex - 1]);
        }
    };

    // Get unique values for filters
    const getUniqueValues = (field) => {
        const values = new Set();
        programmes.forEach(prog => {
            if (field === 'mode') values.add(prog.Code);
            else if (field === 'category') values.add(prog.MainHead);
            else if (field === 'location' && prog.Location) values.add(prog.Location);
            else if (field === 'subject' && prog.Subject) {
                prog.Subject.split(', ').forEach(s => values.add(s.trim()));
            }
        });
        return Array.from(values).sort();
    };

    // Filter programmes
    const filteredProgrammes = programmes.filter(prog => {
        if (filters.mode && prog.Code !== filters.mode) return false;
        if (filters.category && prog.MainHead !== filters.category) return false;
        if (filters.location && prog.Location !== filters.location) return false;
        if (filters.subject && !prog.Subject?.includes(filters.subject)) return false;
        if (filters.compliance && prog.ProgramType !== filters.compliance) return false;
        if (filters.financials && (prog.FinancialAmount || 0) <= 0) return false;
        return true;
    });

    // Export to CSV
    const handleExportCSV = () => {
        const headers = ['Sl No.', 'Mode', 'Program Title', 'Category', 'Duration', 'Dates', 'Location', 'Subject', 'Faculty'];
        const rows = filteredProgrammes.map((prog, index) => [
            index + 1,
            prog.Code,
            prog.ProgrammeTitle,
            `${prog.MainHead} ${prog.SubHead ? `- ${prog.SubHead}` : ''}`,
            `${prog.DurationDays} ${prog.DurationDays === 1 ? 'Day' : 'Days'}`,
            `${prog.TrainingDate || '-'}${prog.EndDate ? ` to ${prog.EndDate}` : ''}`,
            prog.Location || '-',
            prog.Subject || '-',
            prog.FacultyVendor || (prog.Faculty && prog.Faculty[0]?.Vendor) || 'Internal'
        ]);

        const csvContent = [
            headers.join(','),
            ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
        ].join('\n');

        const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
        const link = document.createElement('a');
        const url = URL.createObjectURL(blob);
        link.setAttribute('href', url);
        link.setAttribute('download', `programs_${new Date().toISOString().split('T')[0]}.csv`);
        link.style.visibility = 'hidden';
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setShowExportMenu(false);
    };

    // Export to Excel (using HTML table format that Excel can open)
    const handleExportExcel = () => {
        const headers = ['Sl No.', 'Mode', 'Program Title', 'Category', 'Duration', 'Dates', 'Location', 'Subject', 'Faculty'];
        const rows = filteredProgrammes.map((prog, index) => [
            index + 1,
            prog.Code,
            prog.ProgrammeTitle,
            `${prog.MainHead} ${prog.SubHead ? `- ${prog.SubHead}` : ''}`,
            `${prog.DurationDays} ${prog.DurationDays === 1 ? 'Day' : 'Days'}`,
            `${prog.TrainingDate || '-'}${prog.EndDate ? ` to ${prog.EndDate}` : ''}`,
            prog.Location || '-',
            prog.Subject || '-',
            prog.FacultyVendor || (prog.Faculty && prog.Faculty[0]?.Vendor) || 'Internal'
        ]);

        let excelContent = '<html><head><meta charset="utf-8"></head><body><table border="1">';
        excelContent += '<tr>' + headers.map(h => `<th>${h}</th>`).join('') + '</tr>';
        rows.forEach(row => {
            excelContent += '<tr>' + row.map(cell => `<td>${cell}</td>`).join('') + '</tr>';
        });
        excelContent += '</table></body></html>';

        const blob = new Blob([excelContent], { type: 'application/vnd.ms-excel' });
        const link = document.createElement('a');
        const url = URL.createObjectURL(blob);
        link.setAttribute('href', url);
        link.setAttribute('download', `programs_${new Date().toISOString().split('T')[0]}.xls`);
        link.style.visibility = 'hidden';
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setShowExportMenu(false);
    };

    // Export to PDF (basic implementation using print)
    const handleExportPDF = () => {
        const printWindow = window.open('', '_blank');
        const headers = ['Sl No.', 'Mode', 'Program Title', 'Category', 'Duration', 'Dates', 'Location', 'Subject', 'Faculty'];
        const rows = filteredProgrammes.map((prog, index) => [
            index + 1,
            prog.Code,
            prog.ProgrammeTitle,
            `${prog.MainHead} ${prog.SubHead ? `- ${prog.SubHead}` : ''}`,
            `${prog.DurationDays} ${prog.DurationDays === 1 ? 'Day' : 'Days'}`,
            `${prog.TrainingDate || '-'}${prog.EndDate ? ` to ${prog.EndDate}` : ''}`,
            prog.Location || '-',
            prog.Subject || '-',
            prog.FacultyVendor || (prog.Faculty && prog.Faculty[0]?.Vendor) || 'Internal'
        ]);

        let htmlContent = `
            <html>
            <head>
                <title>Programs Export</title>
                <style>
                    body { font-family: Arial, sans-serif; padding: 20px; }
                    h1 { color: #333; }
                    table { width: 100%; border-collapse: collapse; margin-top: 20px; }
                    th, td { border: 1px solid #ddd; padding: 8px; text-align: left; font-size: 12px; }
                    th { background-color: #f4f4f4; font-weight: bold; }
                    @media print {
                        body { margin: 0; }
                    }
                </style>
            </head>
            <body>
                <h1>Training Programs</h1>
                <p>Generated on: ${new Date().toLocaleDateString()}</p>
                <table>
                    <thead>
                        <tr>${headers.map(h => `<th>${h}</th>`).join('')}</tr>
                    </thead>
                    <tbody>
                        ${rows.map(row => `<tr>${row.map(cell => `<td>${cell}</td>`).join('')}</tr>`).join('')}
                    </tbody>
                </table>
            </body>
            </html>
        `;

        printWindow.document.write(htmlContent);
        printWindow.document.close();
        setTimeout(() => {
            printWindow.print();
        }, 250);
        setShowExportMenu(false);
    };

    const clearFilters = () => {
        setFilters({ mode: '', category: '', location: '', subject: '' });
    };

    const handleLongPress = (id) => {
        setSelectedProgramId(id);
        setShowDeleteConfirm(true);
    };

    const handleTouchStart = (id) => {
        const timer = setTimeout(() => handleLongPress(id), 800); // 800ms for long press
        setPressTimer(timer);
    };

    const handleTouchEnd = () => {
        if (pressTimer) {
            clearTimeout(pressTimer);
            setPressTimer(null);
        }
    };

    const handleDeleteProgram = async () => {
        if (!selectedProgramId) return;
        try {
            await api.deleteProgramme(selectedProgramId);
            setShowDeleteConfirm(false);
            setSelectedProgramId(null);
            fetchProgrammes();
        } catch (error) {
            console.error(error);
            alert('Failed to delete program');
        }
    };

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
            <div className="page-header" style={{ flexDirection: 'column', alignItems: 'stretch', marginBottom: 0, flex: '0 0 auto' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <h1 className="page-title" style={{ margin: 0 }}>Programs</h1>
                    <div className="flex gap-2">
                        <button className="btn btn-outline" onClick={() => setShowFilters(!showFilters)}>
                            <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"></polygon>
                            </svg>
                            Filter
                        </button>
                        <div style={{ position: 'relative' }}>
                            <button
                                className="btn btn-outline"
                                onClick={() => setShowExportMenu(!showExportMenu)}
                                title="Export filtered programs"
                            >
                                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                    <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
                                    <polyline points="7 10 12 15 17 10"></polyline>
                                    <line x1="12" y1="15" x2="12" y2="3"></line>
                                </svg>
                                Export
                                <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" style={{ marginLeft: '4px' }}>
                                    <polyline points="6 9 12 15 18 9"></polyline>
                                </svg>
                            </button>
                            {showExportMenu && (
                                <div style={{
                                    position: 'absolute',
                                    top: '100%',
                                    right: 0,
                                    marginTop: '4px',
                                    backgroundColor: 'white',
                                    border: '1px solid var(--gray-200)',
                                    borderRadius: '8px',
                                    boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)',
                                    zIndex: 1000,
                                    minWidth: '160px',
                                    overflow: 'hidden'
                                }}>
                                    <button
                                        onClick={handleExportCSV}
                                        style={{
                                            width: '100%',
                                            padding: '10px 16px',
                                            border: 'none',
                                            background: 'white',
                                            textAlign: 'left',
                                            cursor: 'pointer',
                                            fontSize: '14px',
                                            display: 'flex',
                                            alignItems: 'center',
                                            gap: '10px'
                                        }}
                                        onMouseEnter={(e) => e.target.style.backgroundColor = 'var(--gray-50)'}
                                        onMouseLeave={(e) => e.target.style.backgroundColor = 'white'}
                                    >
                                        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                                            <polyline points="14 2 14 8 20 8"></polyline>
                                            <line x1="8" y1="13" x2="16" y2="13"></line>
                                            <line x1="8" y1="17" x2="16" y2="17"></line>
                                        </svg>
                                        <span>CSV</span>
                                    </button>
                                    <button
                                        onClick={handleExportExcel}
                                        style={{
                                            width: '100%',
                                            padding: '10px 16px',
                                            border: 'none',
                                            background: 'white',
                                            textAlign: 'left',
                                            cursor: 'pointer',
                                            fontSize: '14px',
                                            display: 'flex',
                                            alignItems: 'center',
                                            gap: '10px',
                                            borderTop: '1px solid var(--gray-100)'
                                        }}
                                        onMouseEnter={(e) => e.target.style.backgroundColor = 'var(--gray-50)'}
                                        onMouseLeave={(e) => e.target.style.backgroundColor = 'white'}
                                    >
                                        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#217346" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                                            <polyline points="14 2 14 8 20 8"></polyline>
                                            <rect x="8" y="12" width="8" height="6"></rect>
                                        </svg>
                                        <span>Excel</span>
                                    </button>
                                    <button
                                        onClick={handleExportPDF}
                                        style={{
                                            width: '100%',
                                            padding: '10px 16px',
                                            border: 'none',
                                            background: 'white',
                                            textAlign: 'left',
                                            cursor: 'pointer',
                                            fontSize: '14px',
                                            display: 'flex',
                                            alignItems: 'center',
                                            gap: '10px',
                                            borderTop: '1px solid var(--gray-100)'
                                        }}
                                        onMouseEnter={(e) => e.target.style.backgroundColor = 'var(--gray-50)'}
                                        onMouseLeave={(e) => e.target.style.backgroundColor = 'white'}
                                    >
                                        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#DC3545" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                                            <polyline points="14 2 14 8 20 8"></polyline>
                                            <path d="M9 15h6"></path>
                                            <path d="M9 18h6"></path>
                                        </svg>
                                        <span>PDF</span>
                                    </button>
                                </div>
                            )}
                        </div>
                        <button className="btn btn-outline" onClick={() => setShowImportModal(true)}>
                            <Upload size={18} /> Import
                        </button>
                        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
                            <Plus size={18} /> New Program
                        </button>
                    </div>
                </div>
                <p className="page-description" style={{ margin: '0.5rem 0 0 0' }}>Define and manage program catalog</p>
            </div>

            {/* Filters */}
            {showFilters && (
                <div className="card mb-4" style={{ padding: '1rem' }}>
                    <div className="flex gap-4 items-end flex-wrap">
                        <div style={{ flex: '1 1 200px' }}>
                            <label style={{ display: 'block', marginBottom: '0.5rem', fontSize: '0.875rem', fontWeight: 500 }}>Mode</label>
                            <select
                                value={filters.mode}
                                onChange={(e) => setFilters(prev => ({ ...prev, mode: e.target.value }))}
                                style={{ width: '100%' }}
                            >
                                <option value="">All Modes</option>
                                {getUniqueValues('mode').map(val => (
                                    <option key={val} value={val}>{val}</option>
                                ))}
                            </select>
                        </div>
                        <div style={{ flex: '1 1 200px' }}>
                            <label style={{ display: 'block', marginBottom: '0.5rem', fontSize: '0.875rem', fontWeight: 500 }}>Category</label>
                            <select
                                value={filters.category}
                                onChange={(e) => setFilters(prev => ({ ...prev, category: e.target.value }))}
                                style={{ width: '100%' }}
                            >
                                <option value="">All Categories</option>
                                {getUniqueValues('category').map(val => (
                                    <option key={val} value={val}>{val}</option>
                                ))}
                            </select>
                        </div>
                        <div style={{ flex: '1 1 200px' }}>
                            <label style={{ display: 'block', marginBottom: '0.5rem', fontSize: '0.875rem', fontWeight: 500 }}>Location</label>
                            <select
                                value={filters.location}
                                onChange={(e) => setFilters(prev => ({ ...prev, location: e.target.value }))}
                                style={{ width: '100%' }}
                            >
                                <option value="">All Locations</option>
                                {getUniqueValues('location').map(val => (
                                    <option key={val} value={val}>{val}</option>
                                ))}
                            </select>
                        </div>
                        <div style={{ flex: '1 1 200px' }}>
                            <label style={{ display: 'block', marginBottom: '0.5rem', fontSize: '0.875rem', fontWeight: 500 }}>Subject</label>
                            <select
                                value={filters.subject}
                                onChange={(e) => setFilters(prev => ({ ...prev, subject: e.target.value }))}
                                style={{ width: '100%' }}
                            >
                                <option value="">All Subjects</option>
                                {getUniqueValues('subject').map(val => (
                                    <option key={val} value={val}>{val}</option>
                                ))}
                            </select>
                        </div>
                        <button className="btn btn-outline" onClick={clearFilters}>
                            Clear Filters
                        </button>
                    </div>
                    <div style={{ marginTop: '0.75rem', fontSize: '0.875rem', color: 'var(--gray-600)' }}>
                        Showing {filteredProgrammes.length} of {programmes.length} programs
                    </div>
                </div>
            )}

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
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Mode</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Program Title</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Category</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Duration</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Dates</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Location</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Subject</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Faculty</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filteredProgrammes.map((prog, index) => (
                                <tr
                                    key={prog.ProgrammeID}
                                    onClick={() => !pressTimer && navigate(`/programmes/${prog.ProgrammeID}`)}
                                    onMouseDown={() => handleTouchStart(prog.ProgrammeID)}
                                    onMouseUp={handleTouchEnd}
                                    onMouseLeave={handleTouchEnd}
                                    onTouchStart={() => handleTouchStart(prog.ProgrammeID)}
                                    onTouchEnd={handleTouchEnd}
                                    style={{ cursor: 'pointer', userSelect: 'none' }}
                                    className="hover:bg-gray-50 transition-colors"
                                >
                                    <td style={{ whiteSpace: 'nowrap' }}>{index + 1}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <span className="badge badge-primary">{prog.Code}</span>
                                    </td>
                                    <td style={{ fontWeight: 500, whiteSpace: 'nowrap' }}>{prog.ProgrammeTitle}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <span className="badge badge-info">
                                            {prog.MainHead} {prog.SubHead ? `- ${prog.SubHead}` : ''}
                                        </span>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <span className="badge badge-success">
                                            {prog.DurationDays} {prog.DurationDays === 1 ? 'Day' : 'Days'}
                                        </span>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <div style={{ fontSize: '0.8125rem' }}>
                                            {prog.TrainingDate || '-'}
                                            {prog.EndDate ? <div style={{ color: 'var(--gray-500)' }}>to {prog.EndDate}</div> : ''}
                                        </div>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>{prog.Location || '-'}</td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <div className="flex gap-1" style={{ flexWrap: 'nowrap' }}>
                                            {prog.Subject?.split(', ').map((subj, i) => (
                                                <span key={i} className="badge badge-secondary" style={{ fontSize: '10px', whiteSpace: 'nowrap' }}>
                                                    {subj}
                                                </span>
                                            ))}
                                        </div>
                                    </td>
                                    <td style={{ whiteSpace: 'nowrap' }}>
                                        <div className="flex items-center gap-2">
                                            <User size={14} style={{ color: 'var(--gray-400)' }} />
                                            <span>{prog.FacultyVendor || (prog.Faculty && prog.Faculty[0]?.Vendor) || 'Internal'}</span>
                                        </div>
                                    </td>
                                </tr>
                            ))}
                            {filteredProgrammes.length === 0 && (
                                <tr>
                                    <td colSpan="9" style={{ textAlign: 'center', padding: '4rem 0', color: 'var(--gray-500)' }}>
                                        <BookOpen size={48} style={{ margin: '0 auto 1rem', opacity: 0.3 }} />
                                        <p>{programmes.length === 0 ? 'No programs defined yet.' : 'No programs match the selected filters.'}</p>
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>

            {/* Delete Confirmation Modal */}
            {showDeleteConfirm && (
                <div style={{
                    position: 'fixed',
                    inset: 0,
                    background: 'rgba(0,0,0,0.5)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    zIndex: 100,
                    backdropFilter: 'blur(4px)'
                }}>
                    <div className="card" style={{ width: 'min(400px, 90vw)', padding: '2rem' }}>
                        <div className="text-center">
                            <div style={{
                                width: '64px',
                                height: '64px',
                                backgroundColor: '#FEE2E2',
                                color: '#DC2626',
                                borderRadius: '50%',
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                margin: '0 auto 1.5rem'
                            }}>
                                <Trash2 size={32} />
                            </div>
                            <h3 className="mb-2">Delete Program?</h3>
                            <p className="mb-6 text-gray-500">Are you sure you want to delete this program? This action cannot be undone and will remove all associated data.</p>
                            <div className="flex gap-4">
                                <button className="btn btn-outline flex-1" onClick={() => setShowDeleteConfirm(false)}>
                                    Cancel
                                </button>
                                <button className="btn flex-1" style={{ backgroundColor: '#DC2626', color: 'white' }} onClick={handleDeleteProgram}>
                                    Delete
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}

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
                    <div className="card" style={{
                        width: 'min(800px, 95vw)',
                        height: '800px',
                        maxHeight: '90vh',
                        display: 'flex',
                        flexDirection: 'column',
                        padding: 0,
                        overflow: 'hidden'
                    }}>
                        <div style={{ padding: '2rem', borderBottom: '1px solid var(--gray-200)' }}>
                            <div className="flex justify-between items-center">
                                <h2 style={{ margin: 0 }}>New Program</h2>
                                <button
                                    className="btn btn-ghost"
                                    onClick={() => setShowModal(false)}
                                    style={{ padding: '0.5rem' }}
                                >
                                    ✕
                                </button>
                            </div>
                        </div>
                        <div style={{ flex: 1, overflowY: 'auto', padding: '2rem' }}>
                            <div className="flex gap-2 mb-6">
                                {sections.map(section => (
                                    <button
                                        key={section}
                                        type="button"
                                        className={`btn ${activeSection === section ? 'btn-primary' : 'btn-outline'}`}
                                        onClick={() => setActiveSection(section)}
                                        style={{ flex: 1, fontSize: '0.875rem' }}
                                    >
                                        {section}
                                    </button>
                                ))}
                            </div>

                            <form onSubmit={handleSubmit}>
                                {activeSection === 'Program Details' && (
                                    <>
                                        <div className="flex gap-4">
                                            <div className="w-full">
                                                <label>Mode of Program *</label>
                                                <select
                                                    required
                                                    name="Code"
                                                    value={formData.Code}
                                                    onChange={handleInputChange}
                                                >
                                                    <option value="INHOUSE">INHOUSE</option>
                                                    <option value="SPONSOR">SPONSOR</option>
                                                    <option value="FOREIGN">FOREIGN</option>
                                                </select>
                                            </div>
                                            {(formData.Code === 'SPONSOR' || formData.Code === 'FOREIGN') && (
                                                <div className="w-full">
                                                    <label>MTI Code</label>
                                                    <input
                                                        name="MTICode"
                                                        value={formData.MTICode}
                                                        onChange={handleInputChange}
                                                        placeholder="Enter MTI code"
                                                        style={{ textTransform: 'uppercase' }}
                                                    />
                                                </div>
                                            )}
                                            {formData.Code === 'INHOUSE' && (
                                                <div className="w-full">
                                                    <label>Program Code</label>
                                                    <input
                                                        name="PCode"
                                                        value={formData.PCode}
                                                        onChange={handleInputChange}
                                                        placeholder="Enter Program Code"
                                                        style={{ textTransform: 'uppercase' }}
                                                    />
                                                </div>
                                            )}
                                        </div>

                                        <div className="flex gap-4">
                                            <div className="w-full">
                                                <label>Program Name *</label>
                                                <input
                                                    required
                                                    name="ProgrammeTitle"
                                                    value={formData.ProgrammeTitle}
                                                    onChange={handleInputChange}
                                                    placeholder="Enter programme name"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                            </div>
                                            <div className="w-full">
                                                <label>Start Date</label>
                                                <input
                                                    type="date"
                                                    name="TrainingDate"
                                                    value={formData.TrainingDate}
                                                    onChange={handleInputChange}
                                                />
                                            </div>
                                            <div className="w-full">
                                                <label>End Date</label>
                                                <input
                                                    type="date"
                                                    name="EndDate"
                                                    value={formData.EndDate}
                                                    onChange={handleInputChange}
                                                />
                                            </div>
                                        </div>

                                        <div className="flex gap-4">
                                            <div className="w-full">
                                                <label>Duration (Days) *</label>
                                                <input
                                                    required
                                                    type="number"
                                                    name="DurationDays"
                                                    value={formData.DurationDays}
                                                    onChange={handleInputChange}
                                                    min="0.5"
                                                    step="0.5"
                                                />
                                            </div>
                                            <div className="w-full">
                                                <label>Place</label>
                                                <select
                                                    value={['BOARD ROOM', 'CONFERENCE ROOM', 'LECTURE ROOM'].includes(formData.Location) ? formData.Location : (formData.Location ? 'OTHERS' : '')}
                                                    onChange={(e) => {
                                                        const val = e.target.value;
                                                        if (val !== 'OTHERS') {
                                                            handleInputChange({ target: { name: 'Location', value: val } });
                                                        } else {
                                                            handleInputChange({ target: { name: 'Location', value: '' } });
                                                        }
                                                    }}
                                                >
                                                    <option value="">SELECT PLACE</option>
                                                    <option value="BOARD ROOM">BOARD ROOM</option>
                                                    <option value="CONFERENCE ROOM">CONFERENCE ROOM</option>
                                                    <option value="LECTURE ROOM">LECTURE ROOM</option>
                                                    <option value="OTHERS">OTHERS</option>
                                                </select>
                                                {['BOARD ROOM', 'CONFERENCE ROOM', 'LECTURE ROOM'].includes(formData.Location) === false && (formData.Location || ['BOARD ROOM', 'CONFERENCE ROOM', 'LECTURE ROOM'].includes(formData.Location) === false) && (
                                                    <input
                                                        style={{ marginTop: '0.5rem', textTransform: 'uppercase' }}
                                                        name="Location"
                                                        value={formData.Location}
                                                        onChange={handleInputChange}
                                                        placeholder="Enter custom location"
                                                    />
                                                )}
                                            </div>
                                        </div>

                                        <div className="flex gap-4">
                                            <div className="w-full">
                                                <label>Main Head *</label>
                                                <select name="MainHead" value={formData.MainHead} onChange={handleInputChange}>
                                                    <option value="NEW ENTRANTS">NEW ENTRANTS</option>
                                                    <option value="COMPETENCY ENHANCEMENT / TECHNICAL TRAINING">COMPETENCY ENHANCEMENT / TECHNICAL TRAINING</option>
                                                    <option value="MANAGERIAL / FUNCTIONAL TRAINING">MANAGERIAL / FUNCTIONAL TRAINING</option>
                                                    <option value="SPECIFIC AREAS">SPECIFIC AREAS</option>
                                                    <option value="OTHER AREAS">OTHER AREAS</option>
                                                </select>
                                            </div>
                                            <div className="w-full">
                                                <label>Compliance System</label>
                                                <select name="ProgramType" value={formData.ProgramType} onChange={handleInputChange}>
                                                    <option value="">None</option>
                                                    <option value="QMS">QMS (ISO 9001)</option>
                                                    <option value="EMS">EMS (ISO 14001)</option>
                                                    <option value="OHSMS">OHSMS (ISO 45001)</option>
                                                </select>
                                            </div>
                                            <div className="w-full">
                                                <label>Financial Amount (₹)</label>
                                                <input
                                                    type="number"
                                                    name="FinancialAmount"
                                                    value={formData.FinancialAmount}
                                                    onChange={handleInputChange}
                                                    placeholder="Enter budget/cost"
                                                    min="0"
                                                />
                                            </div>
                                            <div className="w-full">
                                                <label>Sub Head</label>
                                                <input
                                                    name="SubHead"
                                                    value={formData.SubHead}
                                                    onChange={handleInputChange}
                                                    placeholder="e.g., MECHANICAL, HR"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                            </div>
                                        </div>

                                        {formData.Code === 'INHOUSE' && (
                                            <div className="flex gap-4" style={{ background: 'var(--gray-50)', padding: '0.75rem', borderRadius: '0.5rem', border: '1px solid var(--gray-200)', marginTop: '1.5rem' }}>
                                                {['QMS', 'EMS', 'OHSMS'].map(subj => (
                                                    <label key={subj} className="flex items-center gap-2" style={{ cursor: 'pointer', fontSize: '0.875rem' }}>
                                                        <input
                                                            type="checkbox"
                                                            name="Subject"
                                                            value={subj}
                                                            checked={formData.Subject.split(', ').includes(subj)}
                                                            onChange={handleCheckboxChange}
                                                            style={{ width: 'auto' }}
                                                        />
                                                        {subj}
                                                    </label>
                                                ))}
                                            </div>
                                        )}

                                        <div className="form-group">
                                            <label>Program Description</label>
                                            <textarea
                                                name="Description"
                                                value={formData.Description}
                                                onChange={handleInputChange}
                                                rows="3"
                                                placeholder="Brief description of the program"
                                                style={{ textTransform: 'uppercase' }}
                                            />
                                        </div>

                                        {formData.Code !== 'INHOUSE' && (
                                            <>
                                                <div className="flex gap-4">
                                                    <div className="w-full">
                                                        <label>Man Days</label>
                                                        <input
                                                            type="number"
                                                            name="ManDays"
                                                            value={formData.ManDays}
                                                            onChange={handleInputChange}
                                                            placeholder="Total man days"
                                                            min="0.5"
                                                            step="0.5"
                                                        />
                                                    </div>
                                                    <div className="w-full">
                                                        <label>Organizer Name</label>
                                                        <input
                                                            name="OrganizerName"
                                                            value={formData.OrganizerName}
                                                            onChange={handleInputChange}
                                                            placeholder="Enter organizer name"
                                                            style={{ textTransform: 'uppercase' }}
                                                        />
                                                    </div>
                                                </div>
                                                <div className="flex gap-4">
                                                    <div className="w-full">
                                                        <label>Organizer Mobile</label>
                                                        <input
                                                            name="OrganizerMobile"
                                                            value={formData.OrganizerMobile}
                                                            onChange={handleInputChange}
                                                            placeholder="Enter mobile number"
                                                        />
                                                    </div>
                                                    <div className="w-full">
                                                        <label>Organizer Email</label>
                                                        <input
                                                            type="email"
                                                            name="OrganizerEmail"
                                                            value={formData.OrganizerEmail}
                                                            onChange={handleInputChange}
                                                            placeholder="Enter email address"
                                                        />
                                                    </div>
                                                </div>
                                            </>
                                        )}
                                    </>
                                )}

                                {activeSection === 'Faculty Details' && (
                                    <>
                                        {formData.Faculty.map((faculty, index) => (
                                            <div key={index} style={{
                                                marginBottom: '2rem',
                                                padding: '1.5rem',
                                                background: 'var(--gray-50)',
                                                borderRadius: '0.5rem',
                                                border: '1px solid var(--gray-200)'
                                            }}>
                                                <div className="flex justify-between items-center mb-4">
                                                    <h4 style={{ margin: 0, fontSize: '0.875rem', fontWeight: 600, color: 'var(--gray-700)' }}>
                                                        Faculty #{index + 1}
                                                    </h4>
                                                    {formData.Faculty.length > 1 && (
                                                        <button
                                                            type="button"
                                                            onClick={() => removeFaculty(index)}
                                                            style={{ color: '#dc2626', fontSize: '0.875rem' }}
                                                            className="btn btn-ghost"
                                                        >
                                                            Remove
                                                        </button>
                                                    )}
                                                </div>

                                                <div className="flex gap-4">
                                                    <div className="w-full">
                                                        <label>Faculty / Vendor *</label>
                                                        <select
                                                            value={faculty.Vendor}
                                                            onChange={(e) => handleFacultyChange(index, 'Vendor', e.target.value)}
                                                        >
                                                            <option value="INTERNAL">INTERNAL</option>
                                                            <option value="EXTERNAL">EXTERNAL</option>
                                                        </select>
                                                    </div>
                                                    {faculty.Vendor === 'INTERNAL' && (
                                                        <div className="w-full">
                                                            <label>Faculty Name</label>
                                                            <input
                                                                value={faculty.FacultyName}
                                                                onChange={(e) => handleFacultyChange(index, 'FacultyName', e.target.value)}
                                                                placeholder="Enter faculty name"
                                                                style={{ textTransform: 'uppercase' }}
                                                            />
                                                        </div>
                                                    )}
                                                </div>

                                                <div className="form-group">
                                                    <label>Duration</label>
                                                    <input
                                                        value={faculty.FacultyDuration}
                                                        onChange={(e) => handleFacultyChange(index, 'FacultyDuration', e.target.value)}
                                                        placeholder="Enter duration"
                                                        style={{ textTransform: 'uppercase' }}
                                                    />
                                                </div>

                                                {faculty.Vendor === 'INTERNAL' ? (
                                                    <div className="form-group">
                                                        <label>Spno (Employee ID) *</label>
                                                        <input
                                                            required
                                                            value={faculty.InternalEmpID}
                                                            onChange={(e) => handleFacultyChange(index, 'InternalEmpID', e.target.value)}
                                                            placeholder="Enter employee ID"
                                                            style={{ textTransform: 'uppercase' }}
                                                        />
                                                    </div>
                                                ) : (
                                                    <>
                                                        <div className="flex gap-4">
                                                            <div className="w-full">
                                                                <label>Name *</label>
                                                                <input
                                                                    required
                                                                    value={faculty.ExternalName}
                                                                    onChange={(e) => handleFacultyChange(index, 'ExternalName', e.target.value)}
                                                                    placeholder="Enter faculty name"
                                                                    style={{ textTransform: 'uppercase' }}
                                                                />
                                                            </div>
                                                            <div className="w-full">
                                                                <label>Phone Number *</label>
                                                                <input
                                                                    required
                                                                    value={faculty.ExternalPhone}
                                                                    onChange={(e) => handleFacultyChange(index, 'ExternalPhone', e.target.value)}
                                                                    placeholder="Enter phone number"
                                                                    style={{ textTransform: 'uppercase' }}
                                                                />
                                                            </div>
                                                        </div>
                                                        <div className="flex gap-4">
                                                            <div className="w-full">
                                                                <label>Faculty Location *</label>
                                                                <input
                                                                    required
                                                                    value={faculty.ExternalLocation}
                                                                    onChange={(e) => handleFacultyChange(index, 'ExternalLocation', e.target.value)}
                                                                    placeholder="Enter faculty location"
                                                                    style={{ textTransform: 'uppercase' }}
                                                                />
                                                            </div>
                                                            <div className="w-full">
                                                                <label>Email *</label>
                                                                <input
                                                                    type="email"
                                                                    required
                                                                    value={faculty.Email}
                                                                    onChange={(e) => handleFacultyChange(index, 'Email', e.target.value)}
                                                                    placeholder="Enter email address"
                                                                />
                                                            </div>
                                                        </div>
                                                    </>
                                                )}
                                            </div>
                                        ))}

                                        <button
                                            type="button"
                                            className="btn btn-outline w-full"
                                            onClick={addFaculty}
                                            style={{ dashed: true, borderStyle: 'dashed' }}
                                        >
                                            <Plus size={16} /> Add Another Faculty
                                        </button>
                                    </>
                                )}

                                {activeSection === 'Venue' && (
                                    <>
                                        <div className="form-group">
                                            <label>Mode of Training</label>
                                            <select
                                                name="ModeOfTarget"
                                                value={formData.ModeOfTarget}
                                                onChange={handleInputChange}
                                            >
                                                <option value="">Select Mode</option>
                                                <option value="ONLINE">ONLINE</option>
                                                <option value="OFFLINE">OFFLINE</option>
                                            </select>
                                        </div>
                                        {formData.Code === 'Inhouse' && (
                                            <div className="form-group">
                                                <label>Confirm</label>
                                                <select
                                                    name="Confirm"
                                                    value={formData.Confirm}
                                                    onChange={handleInputChange}
                                                >
                                                    <option value="">Select Option</option>
                                                    <option value="YES">YES</option>
                                                    <option value="NO">NO</option>
                                                </select>
                                            </div>
                                        )}

                                        {formData.Code === 'SPONSOR' && (
                                            <div className="form-group">
                                                <label>State</label>
                                                <input
                                                    name="State"
                                                    value={formData.State}
                                                    onChange={handleInputChange}
                                                    placeholder="e.g., JHARKHAND"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                            </div>
                                        )}

                                        {formData.Code === 'FOREIGN' && (
                                            <div className="form-group">
                                                <label>Country</label>
                                                <input
                                                    name="Country"
                                                    value={formData.Country}
                                                    onChange={handleInputChange}
                                                    placeholder="e.g., INDIA"
                                                    style={{ textTransform: 'uppercase' }}
                                                />
                                            </div>
                                        )}
                                    </>
                                )}

                                <div className="flex gap-4" style={{ marginTop: '2rem', justifyContent: 'space-between' }}>
                                    {sections.indexOf(activeSection) !== 0 && (
                                        <button
                                            type="button"
                                            className="btn btn-outline"
                                            onClick={handlePrevious}
                                            style={{ minWidth: '120px' }}
                                        >
                                            Previous
                                        </button>
                                    )}

                                    <button
                                        type="button"
                                        className="btn btn-outline"
                                        onClick={() => setShowModal(false)}
                                    >
                                        Cancel
                                    </button>

                                    {activeSection === 'Venue' ? (
                                        <button type="submit" className="btn btn-primary" style={{ minWidth: '120px' }}>
                                            <Plus size={18} />
                                            Create Program
                                        </button>
                                    ) : (
                                        <button
                                            type="button"
                                            className="btn btn-primary"
                                            onClick={handleNext}
                                            style={{ minWidth: '120px' }}
                                        >
                                            Next
                                        </button>
                                    )}
                                </div>
                            </form>
                        </div>
                    </div>
                </div >
            )
            }
            {
                showImportModal && (
                    <ImportModal
                        isOpen={showImportModal}
                        onClose={() => setShowImportModal(false)}
                        type="programmes"
                        onImportSuccess={fetchProgrammes}
                    />
                )
            }
        </div >
    );
};

export default TrainingProgrammeDef;

