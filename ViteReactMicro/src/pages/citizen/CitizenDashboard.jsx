import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';

import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';
import { getMyIssuesApi } from '../../api/services';

const statusColor = {
  REPORTED: 'secondary',
  ASSIGNED: 'primary',
  IN_PROGRESS: 'warning',
  RESOLVED: 'success',
  CLOSED: 'dark',
  ESCALATED: 'danger',
  REJECTED: 'danger'
};

export default function CitizenDashboard() {
  const [issues, setIssues] = useState([]);

  useEffect(() => {
    getMyIssuesApi()
      .then(r => setIssues(r.data.data || []))
      .catch(() => {});
  }, []);

  const count = (status) =>
    issues.filter(i => i.status === status).length;

  return (
    <>
      {/* ─── Embedded CSS ───────────────────────────────────── */}
      <style>{`
        :root {
          --blue: #27235c;
          --purple: #97247e;
          --red: #e01950;
        }

        .page-bg {
          background: #f8f9fa;
          min-height: calc(100vh - 56px);
        }

        .page-title {
          font-weight: 700;
          color: var(--blue);
          margin-bottom: 1.5rem;
        }

        .stat-card {
          border-radius: 16px;
          padding: 1.5rem;
          box-shadow: 0 12px 28px rgba(0, 0, 0, 0.12);
          transition: transform 0.15s ease, box-shadow 0.15s ease;
        }

        .stat-card:hover {
          transform: translateY(-3px);
          box-shadow: 0 18px 36px rgba(0, 0, 0, 0.18);
        }

        .btn-report {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          font-weight: 600;
          border: none;
        }

        .btn-report:hover {
          opacity: 0.95;
        }

        .table thead th {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          border: none;
        }

        .table tbody tr:hover {
          background: rgba(39, 35, 92, 0.06);
        }
      `}</style>

      {/* ─── Layout ────────────────────────────────────────── */}
      <Navbar />

      <div className="d-flex">
        <Sidebar />

        <div className="flex-grow-1 p-4 page-bg">
          <h4 className="page-title">My Issue Dashboard</h4>

          {/* KPI Cards */}
          <div className="row g-4 mb-4">
            {[
              ['Total Issues', issues.length, 'dark'],
              ['Reported', count('REPORTED'), 'secondary'],
              ['In Progress', count('IN_PROGRESS'), 'warning'],
              ['Resolved', count('RESOLVED'), 'success']
            ].map(([label, value, color]) => (
              <div className="col-xl-3 col-md-6" key={label}>
                <div className={`stat-card text-white bg-${color} text-center`}>
                  <h2 className="fw-bold">{value}</h2>
                  <p className="mb-0">{label}</p>
                </div>
              </div>
            ))}
          </div>

          {/* Header */}
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h5 className="fw-semibold mb-0">Recent Issues</h5>
            <Link to="/citizen/report" className="btn btn-report btn-sm">
              + Report New Issue
            </Link>
          </div>

          {/* Issues Table */}
          <div className="card shadow-sm">
            <div className="table-responsive">
              <table className="table table-hover mb-0">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Title</th>
                    <th>Category</th>
                    <th>Status</th>
                    <th>Date</th>
                    <th>Detail</th>
                  </tr>
                </thead>
                <tbody>
                  {issues.slice(0, 10).map((iss, i) => (
                    <tr key={iss.id}>
                      <td>{i + 1}</td>
                      <td>{iss.title}</td>
                      <td>{iss.categoryName || '—'}</td>
                      <td>
                        <span
                          className={`badge bg-${statusColor[iss.status] || 'secondary'}`}
                        >
                          {iss.status}
                        </span>
                      </td>
                      <td>
                        {iss.createdAt
                          ? new Date(iss.createdAt).toLocaleDateString()
                          : '—'}
                      </td>
                      <td>
                        <Link
                          to={`/citizen/issues/${iss.id}`}
                          className="btn btn-outline-dark btn-sm"
                        >
                          View
                        </Link>
                      </td>
                    </tr>
                  ))}

                  {issues.length === 0 && (
                    <tr>
                      <td colSpan={6} className="text-center text-muted py-4">
                        No issues reported yet
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>

        </div>
      </div>
    </>
  );
}