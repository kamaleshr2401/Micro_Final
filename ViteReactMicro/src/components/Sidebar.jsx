import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const links = {
  ADMIN: [
    { to: '/admin/dashboard', label: ' Dashboard' },
    { to: '/admin/wards', label: ' Wards' },
    { to: '/admin/categories', label: ' Categories' },
    { to: '/admin/users', label: ' Users' },
    { to: '/municipality/reports', label: ' Reports' }
  ],
  CITIZEN: [
    { to: '/citizen/dashboard', label: ' Dashboard' },
    { to: '/citizen/report', label: ' Report Issue' },
    { to: '/citizen/issues', label: ' My Issues' }
  ],
  MUNICIPALITY: [
    { to: '/municipality/dashboard', label: ' Dashboard' },
    { to: '/municipality/create-engineer', label: ' Create Engineer' }
  ],
  ENGINEER: [
    { to: '/engineer/dashboard', label: ' My Issues' }
  ]
};

export default function Sidebar() {
  const { user } = useAuth();
  const items = links[user?.role] || [];

  return (
    <>
      {/* ─── Embedded CSS ───────────────────────────────────── */}
      <style>{`
        :root {
          --blue: #27235c;
          --purple: #97247e;
          --red: #e01950;
          --white: #ffffff;
        }

        .sidebar {
          width: 230px;
          min-height: 100vh;
          background: linear-gradient(
            180deg,
            var(--blue),
            var(--purple)
          );
          padding: 1rem;
        }

        .sidebar-title {
          color: var(--white);
          font-weight: 700;
          font-size: 0.9rem;
          letter-spacing: 0.5px;
          margin-bottom: 1rem;
          text-transform: uppercase;
        }

        .sidebar-link {
          color: #e5e7eb;
          font-weight: 500;
          text-align: left;
          border: none;
          border-radius: 10px;
          padding: 0.6rem 0.75rem;
          margin-bottom: 0.35rem;
          transition: all 0.15s ease-in-out;
          text-decoration:none;
        }

        .sidebar-link:hover {
          background: rgba(255, 255, 255, 0.12);
          color: var(--white);
        }

        .sidebar-link.active {
          background: var(--white);
          color: var(--blue);
          font-weight: 600;
        }
      `}</style>

      {/* ─── Sidebar ────────────────────────────────────────── */}
      <div className="sidebar d-flex flex-column">
        <div className="sidebar-title">
          Navigation
        </div>

        {items.map(({ to, label }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              `sidebar-link ${isActive ? 'active' : ''}`
            }
          >
            {label}
          </NavLink>
        ))}
      </div>
    </>
  );
}