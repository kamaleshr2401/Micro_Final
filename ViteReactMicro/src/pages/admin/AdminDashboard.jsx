import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';
import { getAllUsersApi } from '../../api/services';

export default function AdminDashboard() {
  const [users, setUsers] = useState([]);

  useEffect(() => {
    getAllUsersApi()
      .then(r => setUsers(r.data.data))
      .catch(() => {});
  }, []);

  const count = role => users.filter(u => u.role === role).length;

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

        .dashboard-container {
          background: #f8f9fa;
          min-height: calc(100vh - 56px);
        }

        .dashboard-title {
          font-weight: 700;
          color: var(--blue);
        }

        .stat-card {
          border-radius: 16px;
          padding: 1.5rem;
          box-shadow: 0 12px 25px rgba(0, 0, 0, 0.12);
          transition: transform 0.15s ease, box-shadow 0.15s ease;
        }

        .stat-card:hover {
          transform: translateY(-3px);
          box-shadow: 0 18px 35px rgba(0, 0, 0, 0.18);
        }

        .stat-value {
          font-size: 2.2rem;
          font-weight: 700;
          margin-bottom: 0.25rem;
        }

        .stat-label {
          font-size: 0.9rem;
          opacity: 0.95;
        }

        .bg-theme-primary {
          background: linear-gradient(135deg, var(--blue), var(--purple));
        }

        .bg-theme-warning {
          background: linear-gradient(135deg, #f0ad4e, #ec971f);
        }

        .bg-theme-success {
          background: linear-gradient(135deg, #198754, #28a745);
        }

        .bg-theme-info {
          background: linear-gradient(135deg, #0dcaf0, #0bbcd6);
        }
      `}</style>

      {/* ─── Layout ────────────────────────────────────────── */}
      <div>
        <Navbar />

        <div className="d-flex">
          <Sidebar />

          <div className="flex-grow-1 p-4 dashboard-container">
            <h4 className="mb-4 dashboard-title">
              Admin Dashboard
            </h4>

            <div className="row g-4">
              {[
                ['Total Users', users.length, 'primary'],
                ['Municipality', count('MUNICIPALITY'), 'warning'],
                ['Engineers', count('ENGINEER'), 'success'],
                ['Citizens', count('CITIZEN'), 'info']
              ].map(([label, val, color]) => (
                <div className="col-xl-3 col-md-6" key={label}>
                  <div
                    className={`stat-card text-white text-center bg-theme-${color}`}
                  >
                    <div className="stat-value">{val}</div>
                    <div className="stat-label">{label}</div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </>
  );
}