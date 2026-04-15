import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';

import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';
import { getIssueByIdApi, getIssueHistoryApi } from '../../api/services';

const BASE_URL = 'http://localhost:8080';

const statusColor = {
  REPORTED: 'secondary',
  ASSIGNED: 'primary',
  IN_PROGRESS: 'warning',
  RESOLVED: 'success',
  CLOSED: 'dark',
  ESCALATED: 'danger',
  REJECTED: 'danger',
  SENT_BACK: 'info'
};

/* ─── Reusable Photo Grid ────────────────────────────── */
function PhotoGrid({ title, urls }) {
  if (!urls || urls.length === 0) return null;

  return (
    <div className="mb-4">
      <h6 className="fw-semibold mb-2">{title}</h6>
      <div className="d-flex flex-wrap gap-3">
        {urls.map((url, idx) => (
          <a
            key={idx}
            href={`${BASE_URL}${url}`}
            target="_blank"
            rel="noreferrer"
          >
            <img
              src={`${BASE_URL}${url}`}
              alt={`${title}-${idx + 1}`}
              className="issue-photo"
            />
          </a>
        ))}
      </div>
    </div>
  );
}

export default function IssueDetail() {
  const { id } = useParams();
  const [issue, setIssue] = useState(null);
  const [history, setHistory] = useState([]);

  useEffect(() => {
    getIssueByIdApi(id)
      .then((r) => setIssue(r.data.data))
      .catch(() => {});

    getIssueHistoryApi(id)
      .then((r) => setHistory(r.data.data || []))
      .catch(() => {});
  }, [id]);

  if (!issue) {
    return <div className="p-4">Loading...</div>;
  }

  return (
    <>
      {/* ─── Embedded CSS ───────────────────────────────── */}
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

        .info-card {
          background: #fff;
          border-radius: 16px;
          padding: 1.5rem;
          box-shadow: 0 12px 28px rgba(0,0,0,0.12);
        }

        .issue-photo {
          width: 200px;
          height: 150px;
          object-fit: cover;
          border-radius: 10px;
          border: 1px solid #dee2e6;
          box-shadow: 0 4px 10px rgba(0,0,0,0.12);
          cursor: pointer;
        }

        .timeline-title {
          font-weight: 700;
          color: var(--blue);
          margin-top: 2rem;
        }

        .list-group-item {
          border-radius: 10px;
          margin-bottom: 8px;
          border: 1px solid #e5e7eb;
        }
      `}</style>

      {/* ─── Layout ─────────────────────────────────────── */}
      <Navbar />

      <div className="d-flex">
        <Sidebar />

        <div className="flex-grow-1 p-4 page-bg">
          {/* Header */}
          <div className="mb-3">
            <h4 className="page-title mb-1">{issue.title}</h4>
            <span
              className={`badge bg-${statusColor[issue.status] || 'secondary'}`}
            >
              {issue.status}
            </span>
          </div>

          {/* Issue Information */}
          <div className="info-card mb-4">
            <p><strong>Description:</strong> {issue.description}</p>
            <p><strong>Category:</strong> {issue.categoryName}</p>
            <p>
              <strong>Location:</strong>{' '}
              {issue.address ||
                `${issue.latitude}, ${issue.longitude}`}
            </p>
            <p>
              <strong>Reported On:</strong>{' '}
              {new Date(issue.createdAt).toLocaleString()}
            </p>

            {issue.engineerName && (
              <p>
                <strong>Assigned Engineer:</strong>{' '}
                {issue.engineerName}
              </p>
            )}

            {issue.closedAt && (
              <p>
                <strong>Closed On:</strong>{' '}
                {new Date(issue.closedAt).toLocaleString()}
              </p>
            )}
          </div>

          {/* Photos */}
          {(issue.reportPhotoUrls?.length > 0 ||
            issue.resolutionPhotoUrls?.length > 0) && (
            <div className="info-card mb-4">
              <h5 className="mb-3">📷 Photos</h5>

              <PhotoGrid
                title=" Your Report Photos"
                urls={issue.reportPhotoUrls}
              />

              {issue.resolutionPhotoUrls?.length > 0 && (
                <>
                  <PhotoGrid
                    title="✅ Resolution Photos (by Engineer)"
                    urls={issue.resolutionPhotoUrls}
                  />
                  <p className="text-muted small mb-0">
                    These photos were uploaded by the engineer as proof
                    of resolution.
                  </p>
                </>
              )}
            </div>
          )}

          {/* Timeline */}
          <h5 className="timeline-title">Status Timeline</h5>
          <ul className="list-group">
            {history.map((h, i) => (
              <li key={i} className="list-group-item">
                <strong>
                  {h.previousStatus || 'NEW'} → {h.newStatus}
                </strong>
                <div className="text-muted small mt-1">
                  by {h.changedByName} on{' '}
                  {new Date(h.changedAt).toLocaleString()}
                </div>
                {h.remarks && (
                  <p className="mb-0 mt-1 text-secondary small">
                    “{h.remarks}”
                  </p>
                )}
              </li>
            ))}

            {history.length === 0 && (
              <li className="list-group-item text-muted">
                No history yet
              </li>
            )}
          </ul>
        </div>
      </div>
    </>
  );
}