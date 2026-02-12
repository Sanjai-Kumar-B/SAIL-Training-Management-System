import React from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
    LayoutDashboard,
    Users,
    BookOpen,
    Calendar,
    FileText,
    BarChart3,
    Bell,
    Settings,
    LogOut,
    Shield,
    History,
    Database,
    GraduationCap,
    Menu,
    X,
    ClipboardList,
    Landmark
} from 'lucide-react';
import Logo from './Logo';
import { useAuth } from '../contexts/AuthContext';

const Sidebar = () => {
    const { hasAnyRole } = useAuth();

    return (
        <aside className="sidebar">
            <div className="sidebar-header">
                <Logo size="md" variant="full" />
            </div>
            <nav className="sidebar-nav">
                <NavLink to="/" end className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <LayoutDashboard size={20} /> Dashboard
                </NavLink>
                <NavLink to="/employees" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <Users size={20} /> Employees
                </NavLink>
                <NavLink to="/programmes" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <BookOpen size={20} /> Programs
                </NavLink>
                <NavLink to="/other-events" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <ClipboardList size={20} /> Other Events
                </NavLink>
                <NavLink to="/schedule" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <Calendar size={20} /> Training Calendar
                </NavLink>
                <NavLink to="/skill-matrix" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <BarChart3 size={20} /> Skill Matrix
                </NavLink>
                <NavLink to="/epath-shala" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <GraduationCap size={20} /> E-Path shala
                </NavLink>
                <NavLink to="/reports" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <FileText size={20} /> Reports
                </NavLink>
                <NavLink to="/governance" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                    <Landmark size={20} /> Governance
                </NavLink>


                {/* Admin-only navigation items */}
                {hasAnyRole(['Admin', 'Training Manager']) && (
                    <>
                        <div style={{
                            height: '1px',
                            background: 'var(--gray-200)',
                            margin: '0.5rem 0'
                        }}></div>
                        <NavLink to="/audit" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                            <History size={20} /> Audit Trail
                        </NavLink>
                    </>
                )}

                {hasAnyRole(['Admin']) && (
                    <>
                        <NavLink to="/users" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                            <Shield size={20} /> User Management
                        </NavLink>
                        <NavLink to="/database" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                            <Database size={20} /> Database Settings
                        </NavLink>
                    </>
                )}
            </nav>
            <div className="sidebar-footer">
                <p className="sidebar-footer-text">
                    © 2026 Steel Authority of India Limited
                </p>
            </div>
        </aside>
    );
};

const Topbar = () => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = async () => {
        await logout();
        navigate('/login');
    };

    const getInitials = (name) => {
        if (!name) return 'U';
        const parts = name.split(' ');
        if (parts.length >= 2) {
            return (parts[0][0] + parts[1][0]).toUpperCase();
        }
        return name.substring(0, 2).toUpperCase();
    };

    return (
        <header className="topbar">
            <div>
                <h1 className="topbar-title">Training Management System</h1>
            </div>
            <div className="topbar-actions">
                <button className="btn btn-ghost" style={{ padding: '0.5rem' }}>
                    <Bell size={20} />
                </button>
                <button className="btn btn-ghost" style={{ padding: '0.5rem' }}>
                    <Settings size={20} />
                </button>
                <div className="user-menu">
                    <div className="user-avatar">{getInitials(user?.FullName)}</div>
                    <div className="user-info">
                        <span className="user-name">{user?.FullName || 'User'}</span>
                        <span className="user-role">{user?.Role || 'Viewer'}</span>
                    </div>
                </div>
                <button
                    className="btn btn-ghost"
                    onClick={handleLogout}
                    title="Logout"
                    style={{ padding: '0.5rem', marginLeft: '0.5rem' }}
                >
                    <LogOut size={20} />
                </button>
            </div>
        </header>
    );
};

const Layout = () => {
    return (
        <div className="flex">
            <Sidebar />
            <main className="main-content w-full">
                <Topbar />
                <div className="page-content">
                    <Outlet />
                </div>
            </main>
        </div>
    );
};

export default Layout;
