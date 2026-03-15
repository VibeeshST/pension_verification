import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const CITIZEN_LINKS = [
  { to: '/citizen', end: true, label: 'Dashboard' },
  { to: '/citizen/eligibility', end: false, label: 'Check Eligibility' },
  { to: '/citizen/requests', end: false, label: 'My Requests' },
  { to: '/citizen/duplicates', end: false, label: 'Duplicates' },
  { to: '/citizen/queries', end: false, label: 'My Queries' },
  { to: '/citizen/notifications', end: false, label: 'Notifications' },
];

const OFFICIAL_LINKS = [
  { to: '/official', end: true, label: 'Dashboard' },
  { to: '/official/requests', end: false, label: 'Pending Requests' },
  { to: '/official/duplicates', end: false, label: 'Duplicates' },
  { to: '/official/queries', end: false, label: 'Queries' },
];

const ADMIN_LINKS = [
  { to: '/admin', end: true, label: 'Dashboard' },
  { to: '/admin/schemes', end: false, label: 'Schemes' },
];

function getLinks(role) {
  if (role === 'CITIZEN') return CITIZEN_LINKS;
  if (role === 'OFFICIAL') return OFFICIAL_LINKS;
  if (role === 'ADMIN') return ADMIN_LINKS;
  return [];
}

export default function RoleLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const links = getLinks(user?.role) || [];

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <div className="role-layout">
      <aside className="sidebar">
        <div className="sidebar-header">
          <span className="sidebar-role">{user?.role}</span>
          <span className="sidebar-name">{user?.name}</span>
        </div>
        <nav className="sidebar-nav">
          {links.map(({ to, end, label }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              className={({ isActive }) => 'sidebar-link' + (isActive ? ' active' : '')}
            >
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <button type="button" className="btn-logout" onClick={handleLogout}>
            Sign out
          </button>
        </div>
      </aside>
      <div className="role-content">
        <Outlet />
      </div>
    </div>
  );
}
