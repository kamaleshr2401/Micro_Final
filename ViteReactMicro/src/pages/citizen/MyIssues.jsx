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

export default function MyIssues() {
  const [issues, setIssues] = useState([]);

  useEffect(() => {
    getMyIssuesApi()
      .then((r) => setIssues(r.data.data || []))
      .catch(() => {});
  }, []);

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
          {/* Header */}
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h4 className="page-title mb-0">My Reported Issues</h4>
            <Link to="/citizen/report" className="btn btn-report btn-sm">
              + Report New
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
                    <th>Location</th>
                    <th>Date</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {issues.map((iss, i) => (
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
                        {iss.address ||
                          `${iss.latitude}, ${iss.longitude}`}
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
                      <td colSpan={7} className="text-center text-muted py-4">
                        No issues yet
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