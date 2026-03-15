import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * Protects routes that require login.
 * allowedRoles: array of roles that can access (e.g. ['CITIZEN', 'OFFICIAL']). Omit or [] = any logged-in user.
 */
export default function ProtectedRoute({ children, allowedRoles = [] }) {
  const { user } = useAuth();
  const location = useLocation();

  if (!user) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  const roles = Array.isArray(allowedRoles) ? allowedRoles : [];
  if (roles.length > 0 && !roles.includes(user.role)) {
    // Wrong role: send to this role's home
    const roleHome = { CITIZEN: '/citizen', OFFICIAL: '/official', ADMIN: '/admin' }[user.role] || '/';
    return <Navigate to={roleHome} replace />;
  }

  return children;
}
