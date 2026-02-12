// Use environment variable for API URL in production, default to localhost for dev
export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const handleResponse = async (response) => {
    if (!response.ok) {
        const error = await response.json().catch(() => ({ error: 'Something went wrong' }));
        throw new Error(error.error || response.statusText);
    }
    return response.json();
};

export const api = {
    // Auth
    login: (credentials) => fetch(`${API_URL}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(credentials)
    }).then(handleResponse),
    // Employees
    getEmployees: () => fetch(`${API_URL}/employees/`).then(handleResponse),
    getEmployee: (id) => fetch(`${API_URL}/employees/${id}`).then(handleResponse),

    // Employee Profile (with training history)
    getEmployeeProfile: (employeeNumber) =>
        fetch(`${API_URL}/employees/${employeeNumber}/profile`).then(handleResponse),

    createEmployee: (data) => fetch(`${API_URL}/employees/`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),

    // Training Programmes
    getProgrammes: () => fetch(`${API_URL}/trainings/programmes`).then(handleResponse),
    getDashboardMetrics: (startDate, endDate) => {
        const params = new URLSearchParams();
        if (startDate) params.append('start_date', startDate);
        if (endDate) params.append('end_date', endDate);
        const query = params.toString();
        return fetch(`${API_URL}/trainings/metrics${query ? `?${query}` : ''}`).then(handleResponse);
    },
    createProgramme: (data) => fetch(`${API_URL}/trainings/programmes`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),
    getProgramme: (id) => fetch(`${API_URL}/trainings/programmes/${id}`).then(handleResponse),
    getProgrammeParticipants: (id) => fetch(`${API_URL}/trainings/programmes/${id}/participants`).then(handleResponse),
    addProgrammeParticipant: (id, empNumber) => fetch(`${API_URL}/trainings/programmes/${id}/participants`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ EmployeeNumber: empNumber })
    }).then(handleResponse),
    removeProgrammeParticipant: (id, empId) => fetch(`${API_URL}/trainings/programmes/${id}/participants/${empId}`, {
        method: 'DELETE'
    }).then(handleResponse),
    updateProgramme: (id, data) => fetch(`${API_URL}/trainings/programmes/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),
    deleteProgramme: (id) => fetch(`${API_URL}/trainings/programmes/${id}`, {
        method: 'DELETE'
    }).then(handleResponse),

    // Reports
    downloadReport: (type) => window.open(`${API_URL}/reports/${type}`),
    getReportData: (type) => fetch(`${API_URL}/reports/${type}?format=json`).then(handleResponse),
    downloadAllReports: () => window.open(`${API_URL}/reports/all`),

    // Schedules
    getSchedules: () => fetch(`${API_URL}/trainings/schedules`).then(handleResponse),
    createSchedule: (data) => fetch(`${API_URL}/trainings/schedules`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),

    // Participation
    getParticipation: (scheduleId) => fetch(`${API_URL}/participation/${scheduleId}`).then(handleResponse),
    addParticipant: (scheduleId, employeeId) => fetch(`${API_URL}/participation/${scheduleId}/add`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ employee_id: employeeId })
    }).then(handleResponse),

    // Monthly Attendance
    getMonthlyAttendance: (month, year, programmeId = null) => {
        const params = new URLSearchParams({ month, year });
        if (programmeId) params.append('programme_id', programmeId);
        return fetch(`${API_URL}/monthly-attendance/?${params}`).then(handleResponse);
    },

    addMonthlyAttendance: (month, year, programmeId, employeeIds) => fetch(`${API_URL}/monthly-attendance/`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ month, year, programme_id: programmeId, employee_ids: employeeIds })
    }).then(handleResponse),

    updateAttendanceStatus: (attendanceId, status, remarks = null) => fetch(`${API_URL}/monthly-attendance/${attendanceId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status, remarks })
    }).then(handleResponse),

    deleteAttendance: (attendanceId) => fetch(`${API_URL}/monthly-attendance/${attendanceId}`, {
        method: 'DELETE'
    }).then(handleResponse),

    getMonthlyReport: (month, year) => {
        const params = new URLSearchParams({ month, year });
        return fetch(`${API_URL}/monthly-attendance/report?${params}`).then(handleResponse);
    },

    getMonthlyReportSummary: (month, year) => {
        const params = new URLSearchParams({ month, year });
        return fetch(`${API_URL}/monthly-attendance/summary?${params}`).then(handleResponse);
    },

    getAvailableEmployees: (month, year, programmeId) => {
        const params = new URLSearchParams({ month, year, programme_id: programmeId });
        return fetch(`${API_URL}/monthly-attendance/available-employees?${params}`).then(handleResponse);
    },

    // Attendance Management
    recordAttendance: (data) => fetch(`${API_URL}/attendance`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),

    updateAttendance: (id, data) => fetch(`${API_URL}/attendance/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),

    getProgramAttendance: (programId) =>
        fetch(`${API_URL}/attendance/program/${programId}`).then(handleResponse),

    getAttendanceStats: (programId) =>
        fetch(`${API_URL}/attendance/program/${programId}/stats`).then(handleResponse),

    deleteAttendance: (id) => fetch(`${API_URL}/attendance/${id}`, {
        method: 'DELETE'
    }).then(handleResponse),

    // Nomination Management
    nominateEmployee: (data) => fetch(`${API_URL}/nominations`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),

    bulkNominate: (data) => fetch(`${API_URL}/nominations/bulk`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),

    updateNominationStatus: (id, data) => fetch(`${API_URL}/nominations/${id}/status`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(handleResponse),

    removeNomination: (id, deletedBy) => fetch(`${API_URL}/nominations/${id}?deletedBy=${deletedBy}`, {
        method: 'DELETE'
    }).then(handleResponse),

    getScheduleNominations: (scheduleId) =>
        fetch(`${API_URL}/nominations/schedule/${scheduleId}`).then(handleResponse),

    getNominationStats: (scheduleId) =>
        fetch(`${API_URL}/nominations/schedule/${scheduleId}/stats`).then(handleResponse),

    // ========== Feedback APIs ==========

    /**
     * Submit feedback for a program
     */
    submitFeedback: (feedbackData) => fetch(`${API_URL}/feedback`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(feedbackData)
    }).then(handleResponse),

    /**
     * Get all feedback for a program
     */
    getProgramFeedback: (programId) =>
        fetch(`${API_URL}/feedback/program/${programId}`).then(handleResponse),

    /**
     * Get feedback statistics for a program
     */
    getFeedbackStats: (programId) =>
        fetch(`${API_URL}/feedback/program/${programId}/stats`).then(handleResponse),

    /**
     * Get eligible employees (attended but no feedback)
     */
    getEligibleEmployees: (programId) =>
        fetch(`${API_URL}/feedback/program/${programId}/eligible`).then(handleResponse),

    exportEmployeePDF: (id) => window.open(`${API_URL}/reports/employee/${id}/pdf`),

    // Governance - Annual Targets
    setAnnualTarget: (data) =>
        fetch(`${API_URL}/governance/targets`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    getAnnualTarget: (year) =>
        fetch(`${API_URL}/governance/targets/${year}`).then(handleResponse),

    updateAnnualTarget: (year, data) =>
        fetch(`${API_URL}/governance/targets/${year}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    getAllAnnualTargets: () =>
        fetch(`${API_URL}/governance/targets`).then(handleResponse),

    getTargetAchievement: (year) =>
        fetch(`${API_URL}/governance/targets/${year}/achievement`).then(handleResponse),

    // Governance - Program Lifecycle
    initializeProgramLifecycle: (programId, data) =>
        fetch(`${API_URL}/governance/programs/${programId}/lifecycle`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    getProgramLifecycle: (programId) =>
        fetch(`${API_URL}/governance/programs/${programId}/lifecycle`).then(handleResponse),

    transitionProgramStatus: (programId, data) =>
        fetch(`${API_URL}/governance/programs/${programId}/transition`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    getProgramTransitionHistory: (programId) =>
        fetch(`${API_URL}/governance/programs/${programId}/transitions`).then(handleResponse),

    updateProgramPlannedDetails: (programId, data) =>
        fetch(`${API_URL}/governance/programs/${programId}/planned`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    updateProgramActualDetails: (programId, data) =>
        fetch(`${API_URL}/governance/programs/${programId}/actual`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    getProgramMetrics: (programId) =>
        fetch(`${API_URL}/governance/programs/${programId}/metrics`).then(handleResponse),

    getProgramsByStatus: (status) =>
        fetch(`${API_URL}/governance/programs/status/${status}`).then(handleResponse),

    // Governance - Monthly Schedules
    createMonthlySchedule: (data) =>
        fetch(`${API_URL}/governance/schedules`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    getMonthlySchedule: (year, month) =>
        fetch(`${API_URL}/governance/schedules/${year}/${month}`).then(handleResponse),

    updateMonthlySchedule: (year, month, data) =>
        fetch(`${API_URL}/governance/schedules/${year}/${month}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(handleResponse),

    getSchedulesByYear: (year) =>
        fetch(`${API_URL}/governance/schedules/${year}`).then(handleResponse),

    getAllSchedules: () =>
        fetch(`${API_URL}/governance/schedules`).then(handleResponse),

    getMonthlyAdherence: (year, month) =>
        fetch(`${API_URL}/governance/schedules/${year}/${month}/adherence`).then(handleResponse),

    // Governance - Dashboard
    getGovernanceDashboardOverview: (year, month) => {
        const params = new URLSearchParams();
        if (year) params.append('year', year);
        if (month) params.append('month', month);
        const query = params.toString();
        return fetch(`${API_URL}/governance/dashboard/overview${query ? `?${query}` : ''}`).then(handleResponse);
    },

    getAnnualMetrics: (year) =>
        fetch(`${API_URL}/governance/dashboard/annual/${year}`).then(handleResponse),

    getMonthlyMetrics: (year, month) =>
        fetch(`${API_URL}/governance/dashboard/monthly/${year}/${month}`).then(handleResponse),
};

// Default export for convenience
export default api;

