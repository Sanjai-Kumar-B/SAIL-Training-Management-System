import React, { useState, useEffect } from 'react';
import { BarChart3, Users, Target, BookOpen, Upload, FileText, Calendar, Eye } from 'lucide-react';
import { api } from '../services/api';
import ImportModal from '../components/ImportModal';

const SkillMatrix = () => {
    const [showImportModal, setShowImportModal] = useState(false);
    const [uploadedFiles, setUploadedFiles] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchEntries();
    }, []);

    const fetchEntries = async () => {
        try {
            setLoading(true);
            const response = await fetch('/api/import/skill-matrix/entries');
            const data = await response.json();
            setUploadedFiles(data);
        } catch (err) {
            console.error(err);
        } finally {
            setLoading(false);
        }
    };


    return (
        <div style={{
            height: 'calc(100vh - var(--header-height) - 4rem)',
            display: 'flex',
            flexDirection: 'column',
            gap: '1rem'
        }}>
            <div className="flex justify-between items-center" style={{ marginBottom: 0 }}>
                <h1>Skill Matrix</h1>
                <div className="flex gap-2">
                    <button className="btn btn-outline" onClick={() => setShowImportModal(true)}>
                        <Upload size={18} /> Upload Skill Matrix
                    </button>
                    <button className="btn btn-primary">Export</button>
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
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>File Name</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Category</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Upload Date</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Status</th>
                                <th style={{ whiteSpace: 'nowrap', borderBottom: '1px solid var(--gray-200)' }}>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            {uploadedFiles.map((file, index) => (
                                <tr key={file.FileID} className="hover:bg-gray-50 transition-colors">
                                    <td>{index + 1}</td>
                                    <td style={{ fontWeight: 500 }}>
                                        <div className="flex items-center gap-2">
                                            <FileText size={16} className="text-blue-600" />
                                            {file.FileName}
                                        </div>
                                    </td>
                                    <td>
                                        <span className="badge badge-info">{file.Category}</span>
                                    </td>
                                    <td>
                                        <div style={{ fontSize: '0.875rem' }} className="flex items-center gap-2">
                                            <Calendar size={14} className="text-gray-400" />
                                            {file.UploadDate}
                                        </div>
                                    </td>
                                    <td>
                                        <span className={`badge ${file.Status === 'Processed' ? 'badge-success' : 'badge-warning'}`}>
                                            {file.Status}
                                        </span>
                                    </td>
                                    <td>
                                        <button className="btn btn-ghost btn-sm flex items-center gap-1" onClick={() => alert(`Viewing ${file.name}`)}>
                                            <Eye size={14} /> View
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            {uploadedFiles.length === 0 && (
                                <tr>
                                    <td colSpan="6" style={{ textAlign: 'center', padding: '4rem 0', color: 'var(--gray-500)' }}>
                                        <Upload size={48} style={{ margin: '0 auto 1rem', opacity: 0.3 }} />
                                        <p>No files uploaded yet.</p>
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>

            {showImportModal && (
                <ImportModal
                    isOpen={showImportModal}
                    onClose={() => setShowImportModal(false)}
                    type="skill-matrix"
                    onImportSuccess={fetchEntries}
                />
            )}
        </div>
    );
};

export default SkillMatrix;
