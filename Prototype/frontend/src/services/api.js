const API_URL = 'http://localhost:5000/api';

const handleResponse = async (response) => {
    if (!response.ok) {
        const error = await response.json().catch(() => ({ error: 'Something went wrong' }));
        throw new Error(error.error || response.statusText);
    }
    return response.json();
};

export const api = {
    // Employees
    getEmployees: () => fetch(`${API_URL}/employees/`).then(handleResponse),
    getEmployee: (id) => fetch(`${API_URL}/employees/${id}`).then(handleResponse),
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

    exportEmployeePDF: (id) => window.open(`${API_URL}/reports/employee/${id}/pdf`),
};
