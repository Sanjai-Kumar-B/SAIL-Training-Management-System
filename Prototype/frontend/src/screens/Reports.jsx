import React, { useState } from 'react';
import { FileText, Download, Eye, X, Loader2 } from 'lucide-react';
import { api } from '../services/api';

const Reports = () => {
    const [viewingReport, setViewingReport] = useState(null);
    const [reportData, setReportData] = useState([]);
    const [loading, setLoading] = useState(false);

    const reportTypes = [
        { key: 'sc_st', title: 'Category Wise Report', desc: 'Breakdown of trainings for SC/ST employees.' },
        { key: 'annual', title: 'Annual Training Report', desc: 'Summary of all trainings conducted in the financial year.' },
        { key: 'department', title: 'Department-wise Analysis', desc: 'Training man-days and coverage by department.' },
        { key: 'feedback', title: 'Feedback Summary', desc: 'Aggregated feedback scores for faculty and content.' },
    ];

    const handleViewReport = async (report) => {
        setViewingReport(report);
        setLoading(true);
        try {
            const data = await api.getReportData(report.key);
            setReportData(data);
        } catch (error) {
            console.error("Failed to load report data", error);
            alert("Failed to load report details");
        } finally {
            setLoading(false);
        }
    };

    const renderTable = () => {
        if (reportData.length === 0) return <p className="text-center py-8 text-gray-500">No data found for this report.</p>;

        const columns = Object.keys(reportData[0]);
        return (
            <div className="overflow-x-auto" style={{ maxHeight: 'calc(90vh - 200px)', overflowY: 'auto' }}>
                <table style={{ minWidth: '100%', borderCollapse: 'separate', borderSpacing: 0 }}>
                    <thead style={{ position: 'sticky', top: 0, zIndex: 1, background: 'var(--gray-50)' }}>
                        <tr>
                            {columns.map(col => <th key={col} style={{ borderBottom: '1px solid var(--gray-200)', whiteSpace: 'nowrap' }}>{col}</th>)}
                        </tr>
                    </thead>
                    <tbody>
                        {reportData.map((row, i) => (
                            <tr key={i}>
                                {columns.map(col => <td key={col}>{row[col]}</td>)}
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        );
    };

    return (
        <div>
            <div className="flex justify-between items-center mb-6">
                <h1>Reports & Analytics</h1>
                <div className="flex gap-2">
                    <button
                        className="btn btn-outline flex items-center gap-2"
                        onClick={() => window.print()}
                    >
                        <Download size={20} /> Print Page
                    </button>
                    <button
                        className="btn btn-primary flex items-center gap-2"
                        onClick={() => api.downloadAllReports()}
                    >
                        <Download size={20} /> Download All (ZIP)
                    </button>
                </div>
            </div>
            <div className="grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '1.5rem' }}>
                {reportTypes.map((report) => (
                    <div key={report.key} className="card">
                        <div className="flex items-start justify-between mb-4">
                            <div className="p-3 bg-blue-900/10 rounded-lg text-blue-900">
                                <FileText size={24} />
                            </div>
                        </div>
                        <h3 className="mb-2">{report.title}</h3>
                        <p className="mb-6 text-sm">{report.desc}</p>
                        <div className="flex gap-2">
                            <button
                                className="btn btn-outline flex-1 flex justify-center gap-2"
                                onClick={() => handleViewReport(report)}
                            >
                                <Eye size={16} /> View
                            </button>
                            <button
                                className="btn btn-primary flex-1 flex justify-center gap-2"
                                onClick={() => api.downloadReport(report.key)}
                            >
                                <Download size={16} /> PDF
                            </button>
                        </div>
                    </div>
                ))}
            </div>

            {/* Report Details Modal */}
            {viewingReport && (
                <div style={{
                    position: 'fixed',
                    inset: 0,
                    background: 'rgba(0,0,0,0.5)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    zIndex: 1000,
                    backdropFilter: 'blur(4px)',
                    padding: '1rem'
                }}>
                    <div className="card" style={{
                        width: 'min(1200px, 95vw)',
                        maxHeight: '90vh',
                        display: 'flex',
                        flexDirection: 'column',
                        padding: 0,
                        overflow: 'hidden'
                    }}>
                        <div className="p-6 border-bottom flex justify-between items-center bg-gray-50">
                            <div>
                                <h2 className="mb-0">{viewingReport.title} Details</h2>
                                <p className="mb-0 text-sm">{viewingReport.desc}</p>
                            </div>
                            <button
                                className="btn btn-ghost"
                                onClick={() => setViewingReport(null)}
                                style={{ padding: '0.5rem' }}
                            >
                                <X size={24} />
                            </button>
                        </div>
                        <div className="p-6" style={{ overflowY: 'auto', flex: 1 }}>
                            {loading ? (
                                <div className="flex flex-col items-center justify-center py-12">
                                    <Loader2 className="animate-spin mb-4" size={40} />
                                    <p>Loading report details...</p>
                                </div>
                            ) : renderTable()}
                        </div>
                        <div className="p-4 border-top bg-gray-50 flex justify-end gap-3">
                            <button className="btn btn-outline" onClick={() => setViewingReport(null)}>
                                Close
                            </button>
                            <button
                                className="btn btn-primary flex items-center gap-2"
                                onClick={() => api.downloadReport(viewingReport.key)}
                            >
                                <Download size={18} /> Download PDF
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Reports;
