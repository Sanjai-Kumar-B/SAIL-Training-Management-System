import React, { useState, useRef } from 'react';
import { Upload, X, FileText, CheckCircle, AlertCircle, Loader2 } from 'lucide-react';
import { API_URL } from '../services/api';

const ImportModal = ({ isOpen, onClose, type, onImportSuccess, initialFile }) => {
    const [file, setFile] = useState(initialFile || null);
    const [status, setStatus] = useState('idle'); // idle, uploading, success, error
    const [result, setResult] = useState(null);
    const fileInputRef = useRef(null);

    useEffect(() => {
        if (initialFile) {
            setFile(initialFile);
        }
    }, [initialFile]);

    const baseUrl = API_URL.replace('/api', '');

    if (!isOpen) return null;

    const handleFileChange = (e) => {
        const selectedFile = e.target.files[0];
        if (selectedFile) {
            setFile(selectedFile);
            setStatus('idle');
            setResult(null);
        }
    };

    const handleUpload = async () => {
        if (!file) return;

        setStatus('uploading');
        const formData = new FormData();
        formData.append('file', file);

        try {
            const endpoint = type === 'employees' ? '/api/import/employees' : '/api/import/programmes';
            // Ensure endpoint does not have double slash if API_URL ends with slash, but here API_URL includes /api
            // The existing code appended /api/import... to localhost:8080.
            // API_URL is localhost:8080/api.
            // So we need to be careful. The original code was `http://localhost:8080${endpoint}` where endpoint was `/api/import/employees`.
            // Currently API_URL = .../api.
            // If endpoint starts with /api/..., using `${API_URL}${endpoint}` would result in .../api/api/...
            // The endpoints in ImportModal are `/api/import/employees`.
            // So we should construct URL relative to root or strip /api from endpoint.
            // Actually, best is to use the full URL from constant if it matches prefix.
            // Let's check api.js: API_URL = 'http://localhost:8080/api'.
            // ImportModal uses: '/api/import/employees'.
            // So we need `http://localhost:8080/api/import/employees`.
            // This matches API_URL + '/import/employees'.
            // So we should replace `/api` in endpoint with nothing if using API_URL.

            const url = endpoint.replace('/api', '');
            const response = await fetch(`${API_URL}${url}`, {
                method: 'POST',
                body: formData,
            });

            const data = await response.json();

            if (response.ok) {
                setStatus('success');
                setResult(data);
                if (onImportSuccess) onImportSuccess();
            } else {
                setStatus('error');
                setResult(data.error || 'Failed to import data');
            }
        } catch (error) {
            setStatus('error');
            setResult('Network error or server unreachable');
        }
    };

    return (
        <div style={{
            position: 'fixed',
            inset: 0,
            background: 'rgba(0,0,0,0.5)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            zIndex: 1000,
            backdropFilter: 'blur(4px)'
        }}>
            <div className="card" style={{ width: 'min(500px, 95vw)', padding: '2rem', position: 'relative' }}>
                <button
                    onClick={onClose}
                    style={{ position: 'absolute', top: '1rem', right: '1rem', border: 'none', background: 'none', cursor: 'pointer', color: 'var(--gray-500)' }}
                >
                    <X size={24} />
                </button>

                <h2 className="mb-6">Import {type === 'employees' ? 'Employees' : 'Programs'}</h2>

                <div
                    style={{
                        border: '1.5px solid var(--gray-200)',
                        borderRadius: '8px',
                        padding: '1.5rem',
                        backgroundColor: 'var(--gray-50)',
                        marginBottom: '1.5rem'
                    }}
                >
                    <input
                        type="file"
                        ref={fileInputRef}
                        onChange={handleFileChange}
                        style={{ display: 'none' }}
                        accept=".xlsx,.xls,.csv"
                    />

                    {file ? (
                        <div className="flex items-center gap-4">
                            <div style={{
                                width: '48px',
                                height: '48px',
                                backgroundColor: 'var(--sail-blue-light)',
                                color: 'white',
                                borderRadius: '8px',
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center'
                            }}>
                                <FileText size={24} />
                            </div>
                            <div style={{ flex: 1, minWidth: 0 }}>
                                <p style={{ fontWeight: 600, color: 'var(--gray-900)', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                                    {file.name}
                                </p>
                                <p style={{ fontSize: '0.75rem', color: 'var(--gray-500)' }}>
                                    {(file.size / 1024).toFixed(2)} KB
                                </p>
                            </div>
                            <button
                                className="btn btn-ghost btn-sm"
                                onClick={() => fileInputRef.current.click()}
                                style={{ color: 'var(--sail-blue)' }}
                            >
                                Change
                            </button>
                        </div>
                    ) : (
                        <div className="flex flex-col items-center py-4">
                            <button
                                className="btn btn-outline"
                                onClick={() => fileInputRef.current.click()}
                            >
                                <Upload size={18} /> Select File
                            </button>
                            <p style={{ fontSize: '0.75rem', color: 'var(--gray-500)', marginTop: '0.75rem' }}>
                                Support .xlsx, .xls, .csv
                            </p>
                        </div>
                    )}
                </div>

                {status === 'success' && (
                    <div style={{ marginBottom: '1.5rem', padding: '1rem', backgroundColor: '#ECFDF5', color: '#065F46', borderRadius: '8px', display: 'flex', gap: '0.75rem' }}>
                        <CheckCircle size={20} />
                        <div>
                            <p style={{ fontWeight: 600 }}>{result.message}</p>
                            {result.errors && result.errors.length > 0 && (
                                <details style={{ marginTop: '0.5rem', fontSize: '0.875rem' }}>
                                    <summary>View {result.errors.length} errors</summary>
                                    <ul style={{ marginTop: '0.25rem', paddingLeft: '1.25rem' }}>
                                        {result.errors.map((err, i) => <li key={i}>{err}</li>)}
                                    </ul>
                                </details>
                            )}
                        </div>
                    </div>
                )}

                {status === 'error' && (
                    <div style={{ marginBottom: '1.5rem', padding: '1rem', backgroundColor: '#FEF2F2', color: '#991B1B', borderRadius: '8px', display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
                        <AlertCircle size={20} />
                        <p style={{ fontWeight: 600 }}>{result}</p>
                    </div>
                )}

                <div className="flex gap-4">
                    <button className="btn btn-outline flex-1" onClick={onClose} disabled={status === 'uploading'}>
                        Cancel
                    </button>
                    <button
                        className="btn btn-primary flex-1 flex items-center justify-center gap-2"
                        onClick={handleUpload}
                        disabled={!file || status === 'uploading' || status === 'success'}
                    >
                        {status === 'uploading' ? (
                            <>
                                <Loader2 size={18} className="animate-spin" />
                                Processing...
                            </>
                        ) : 'Start Import'}
                    </button>
                </div>

                <p style={{ marginTop: '1.5rem', textAlign: 'center', fontSize: '0.75rem', color: 'var(--gray-500)' }}>
                    Download templates:
                    <a href={`${baseUrl}/excel_imports/employee_template.xlsx`} style={{ margin: '0 4px', color: 'var(--primary-600)' }}>Employees</a> |
                    <a href={`${baseUrl}/excel_imports/program_template.xlsx`} style={{ margin: '0 4px', color: 'var(--primary-600)' }}>Programs</a>
                </p>
            </div>
        </div>
    );
};

export default ImportModal;
