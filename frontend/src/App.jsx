import { BrowserRouter, Routes, Route, Navigate, Link, useNavigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import RoleLayout from './components/RoleLayout';

import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';

import CitizenDashboard from './pages/citizen/CitizenDashboard';
import EligibilityPage from './pages/citizen/EligibilityPage';
import RequestsPage from './pages/citizen/RequestsPage';
import CitizenDuplicatesPage from './pages/citizen/DuplicatesPage';
import QueriesPage from './pages/citizen/QueriesPage';
import NotificationsPage from './pages/citizen/NotificationsPage';

import OfficialDashboard from './pages/official/OfficialDashboard';
import OfficialRequestsPage from './pages/official/RequestsPage';
import OfficialDuplicatesPage from './pages/official/DuplicatesPage';
import OfficialQueriesPage from './pages/official/QueriesPage';

import AdminDashboard from './pages/admin/AdminDashboard';
import SchemesPage from './pages/admin/SchemesPage';

import './App.css';

function AppHeader() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="app-header">
      <div className="tricolor-bar" aria-hidden="true" />
      <div className="header-inner">
        <Link to="/" className="logo">Pension Verification</Link>
        <nav>
          {user ? (
            <>
              <Link to={user.role === 'CITIZEN' ? '/citizen' : user.role === 'OFFICIAL' ? '/official' : '/admin'}>
                Dashboard
              </Link>
              <button type="button" className="btn-header-logout" onClick={handleLogout}>
                Sign out
              </button>
            </>
          ) : (
            <>
              <Link to="/">Home</Link>
              <Link to="/login">Login</Link>
              <Link to="/register" className="cta">Register</Link>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AppHeader />
      <main className="app-main">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route path="/citizen" element={<ProtectedRoute allowedRoles={['CITIZEN']}><RoleLayout /></ProtectedRoute>}>
            <Route index element={<CitizenDashboard />} />
            <Route path="eligibility" element={<EligibilityPage />} />
            <Route path="requests" element={<RequestsPage />} />
            <Route path="duplicates" element={<CitizenDuplicatesPage />} />
            <Route path="queries" element={<QueriesPage />} />
            <Route path="notifications" element={<NotificationsPage />} />
          </Route>

          <Route path="/official" element={<ProtectedRoute allowedRoles={['OFFICIAL']}><RoleLayout /></ProtectedRoute>}>
            <Route index element={<OfficialDashboard />} />
            <Route path="requests" element={<OfficialRequestsPage />} />
            <Route path="duplicates" element={<OfficialDuplicatesPage />} />
            <Route path="queries" element={<OfficialQueriesPage />} />
          </Route>

          <Route path="/admin" element={<ProtectedRoute allowedRoles={['ADMIN']}><RoleLayout /></ProtectedRoute>}>
            <Route index element={<AdminDashboard />} />
            <Route path="schemes" element={<SchemesPage />} />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <footer className="app-footer">
        <div className="footer-inner">
          <p>National Pension Verification System · Government of India</p>
        </div>
      </footer>
    </BrowserRouter>
  );
}

export default App;
