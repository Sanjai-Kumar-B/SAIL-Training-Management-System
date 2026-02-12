import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';
import Login from './screens/Login';
import Dashboard from './screens/Dashboard';
import EmployeeMaster from './screens/EmployeeMaster';
import EmployeeDetails from './screens/EmployeeDetails';
import TrainingProgrammeDef from './screens/TrainingProgrammeDef';
import ProgramDetails from './screens/ProgramDetails';
import TrainingSchedule from './screens/TrainingSchedule';
import Reports from './screens/Reports';
import SkillMatrix from './screens/SkillMatrix';
import EPathShala from './screens/EPathShala';
import OtherEvents from './screens/OtherEvents';
import AttendanceManagement from './screens/AttendanceManagement';
import NominationManagement from './screens/NominationManagement';
import FeedbackManagement from './screens/FeedbackManagement';
import UserManagement from './screens/UserManagement';
import AuditTrail from './screens/AuditTrail';
import DatabaseSettings from './screens/DatabaseSettings';
import GovernanceDashboard from './screens/GovernanceDashboard';
import TargetManagement from './screens/TargetManagement';


function AppRoutes() {
  const { login } = useAuth();

  return (
    <Routes>
      <Route path="/login" element={<Login onLogin={login} />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Dashboard />} />
        <Route path="employees" element={<EmployeeMaster />} />
        <Route path="employees/:employeeNumber" element={<EmployeeDetails />} />
        <Route path="programmes" element={<TrainingProgrammeDef />} />
        <Route path="programmes/:id" element={<ProgramDetails />} />
        <Route path="other-events" element={<OtherEvents />} />
        <Route path="attendance" element={<AttendanceManagement />} />
        <Route path="nominations" element={<NominationManagement />} />
        <Route path="feedback" element={<FeedbackManagement />} />
        <Route path="schedule" element={<TrainingSchedule />} />
        <Route path="skill-matrix" element={<SkillMatrix />} />
        <Route path="epath-shala" element={<EPathShala />} />
        <Route path="reports" element={<Reports />} />
        <Route path="governance" element={<GovernanceDashboard />} />
        <Route path="governance/targets" element={<TargetManagement />} />

        <Route
          path="users"
          element={
            <ProtectedRoute requiredRoles={['Admin']}>
              <UserManagement />
            </ProtectedRoute>
          }
        />
        <Route
          path="audit"
          element={
            <ProtectedRoute requiredRoles={['Admin', 'Training Manager']}>
              <AuditTrail />
            </ProtectedRoute>
          }
        />
        <Route
          path="database"
          element={
            <ProtectedRoute requiredRoles={['Admin']}>
              <DatabaseSettings />
            </ProtectedRoute>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
