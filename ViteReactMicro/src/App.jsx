import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';

import { ToastContainer } from 'react-toastify';

import { AuthProvider } from './context/AuthContext';

import PrivateRoute from './components/PrivateRoute';

// Auth

import Login from './pages/auth/Login';

import Register from './pages/auth/Register';

import ChangePassword from './pages/auth/ChangePassword';

// Admin

import AdminDashboard from './pages/admin/AdminDashboard';

import ManageWards from './pages/admin/ManageWards';

import ManageCategories from './pages/admin/ManageCategories';

import ManageUsers from './pages/admin/ManageUsers';

// Citizen

import CitizenDashboard from './pages/citizen/CitizenDashboard';

import ReportIssue from './pages/citizen/ReportIssue';

import MyIssues from './pages/citizen/MyIssues';

import IssueDetail from './pages/citizen/IssueDetail';

// Municipality

import MunicipalityDashboard from './pages/municipality/MunicipalityDashboard';

import MunicipalityIssueDetail from './pages/municipality/MunicipalityIssueDetail';

import AssignIssue from './pages/municipality/AssignIssue';

import CreateEngineer from './pages/municipality/CreateEngineer';

import Reports from './pages/admin/Reports';  // ✅ moved to municipality folder

// Engineer

import EngineerDashboard from './pages/engineer/EngineerDashboard';

import ResolveIssue from './pages/engineer/ResolveIssue';

const Wrap = ({ roles, comp: C }) => (
  <PrivateRoute allowedRoles={roles}><C /></PrivateRoute>

);

export default function App() {

  return (
    <AuthProvider>
      <BrowserRouter>
        <ToastContainer position="top-right" autoClose={3000} />
        <Routes>
          <Route path="/" element={<Navigate to="/login" />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/change-password" element={
            <Wrap roles={['ADMIN', 'MUNICIPALITY', 'ENGINEER', 'CITIZEN']}

              comp={ChangePassword} />}

          />

          {/* ── ADMIN ── */}
          <Route path="/admin/dashboard"

            element={<Wrap roles={['ADMIN']} comp={AdminDashboard} />} />
          <Route path="/admin/wards"

            element={<Wrap roles={['ADMIN']} comp={ManageWards} />} />
          <Route path="/admin/categories"

            element={<Wrap roles={['ADMIN']} comp={ManageCategories} />} />
          <Route path="/admin/users"

            element={<Wrap roles={['ADMIN']} comp={ManageUsers} />} />

          {/* ── MUNICIPALITY ── */}
          <Route path="/municipality/dashboard"

            element={<Wrap roles={['MUNICIPALITY']} comp={MunicipalityDashboard} />} />
          <Route path="/municipality/issues/:id"

            element={<Wrap roles={['MUNICIPALITY']} comp={MunicipalityIssueDetail} />} />
          <Route path="/municipality/issues/:id/assign"

            element={<Wrap roles={['MUNICIPALITY']} comp={AssignIssue} />} />
          <Route path="/municipality/create-engineer"

            element={<Wrap roles={['MUNICIPALITY']} comp={CreateEngineer} />} />

          {/* ✅ Reports — protected, only MUNICIPALITY role */}
          <Route path="/municipality/reports"

            element={<Wrap roles={['ADMIN']} comp={Reports} />} />

          {/* ── CITIZEN ── */}
          <Route path="/citizen/dashboard"

            element={<Wrap roles={['CITIZEN']} comp={CitizenDashboard} />} />
          <Route path="/citizen/report"

            element={<Wrap roles={['CITIZEN']} comp={ReportIssue} />} />
          <Route path="/citizen/issues"

            element={<Wrap roles={['CITIZEN']} comp={MyIssues} />} />
          <Route path="/citizen/issues/:id"

            element={<Wrap roles={['CITIZEN']} comp={IssueDetail} />} />

          {/* ── ENGINEER ── */}
          <Route path="/engineer/dashboard"

            element={<Wrap roles={['ENGINEER']} comp={EngineerDashboard} />} />
          <Route path="/engineer/issues/:id"

            element={<Wrap roles={['ENGINEER']} comp={ResolveIssue} />} />

          <Route path="*" element={<Navigate to="/login" />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>

  );

}
