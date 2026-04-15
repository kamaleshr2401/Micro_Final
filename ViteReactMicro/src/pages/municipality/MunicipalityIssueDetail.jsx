import { useEffect, useState } from 'react';

import { useParams, useNavigate } from 'react-router-dom';

import Navbar from '../../components/Navbar';

import Sidebar from '../../components/Sidebar';

import { getIssueByIdApi, getIssueHistoryApi } from '../../api/services';
 
const BASE_URL = 'http://localhost:8080';
 
const statusColor = {

  REPORTED:    'secondary',

  ASSIGNED:    'primary',

  IN_PROGRESS: 'warning',

  RESOLVED:    'success',

  CLOSED:      'dark',

  REJECTED:    'danger',

  SENT_BACK:   'info'

  // ❌ ESCALATED removed

};
 
function PhotoGrid({ title, urls, emptyMsg }) {

  if (!urls || urls.length === 0) {

    return emptyMsg ? <p className="text-muted small mb-2">{emptyMsg}</p> : null;

  }

  return (
<div className="mb-4">
<h6 className="fw-semibold mb-2">{title}</h6>
<div className="d-flex flex-wrap gap-3">

        {urls.map((url, idx) => (
<a key={idx} href={`${BASE_URL}${url}`} target="_blank" rel="noreferrer">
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
 
export default function MunicipalityIssueDetail() {

  const { id }   = useParams();

  const navigate = useNavigate();
 
  const [issue,   setIssue]   = useState(null);

  const [history, setHistory] = useState([]);
 
  useEffect(() => {

    getIssueByIdApi(id)

      .then(r => setIssue(r.data.data))

      .catch(() => {});

    getIssueHistoryApi(id)

      .then(r => setHistory(r.data.data || []))

      .catch(() => {});

  }, [id]);
 
  if (!issue) return <div className="p-4">Loading...</div>;
 
  return (
<>
<style>{`

        :root { --blue: #27235c; --purple: #97247e; --red: #e01950; }

        .page-bg { background: #f8f9fa; min-height: calc(100vh - 56px); }

        .page-title { font-weight: 700; color: var(--blue); }

        .info-card {

          background: #ffffff; border-radius: 16px;

          padding: 1.5rem; box-shadow: 0 12px 28px rgba(0,0,0,0.12);

        }

        .issue-photo {

          width: 220px; height: 160px; object-fit: cover;

          border-radius: 10px; border: 1px solid #dee2e6;

          box-shadow: 0 4px 10px rgba(0,0,0,0.12); cursor: pointer;

        }

        .timeline-title { font-weight: 700; color: var(--blue); margin-top: 2rem; }

        .list-group-item {

          border-radius: 10px; margin-bottom: 8px; border: 1px solid #e5e7eb;

        }

        .btn-primary-gradient {

          background: linear-gradient(135deg, var(--blue), var(--purple));

          color: #fff; font-weight: 600; border: none;

        }

        .btn-primary-gradient:hover { opacity: 0.95; }

      `}</style>
 
      <Navbar />
 
      <div className="d-flex">
<Sidebar />
 
        <div className="flex-grow-1 p-4 page-bg">
 
          {/* Header */}
<div className="d-flex justify-content-between align-items-center mb-3">
<div>
<h4 className="page-title mb-1">{issue.title}</h4>
<span className={`badge bg-${statusColor[issue.status] || 'secondary'}`}>

                {issue.status}
</span>
</div>
 
            <div className="d-flex gap-2">

              {/* ❌ ESCALATED removed from assign condition */}

              {['REPORTED', 'ASSIGNED'].includes(issue.status) && (
<button

                  className="btn btn-primary-gradient"

                  onClick={() => navigate(`/municipality/issues/${id}/assign`)}
>

                  Assign Engineer
</button>

              )}
<button

                className="btn btn-outline-secondary"

                onClick={() => navigate('/municipality/dashboard')}
>

                ← Back
</button>
</div>
</div>
 
          {/* Issue Info */}
<div className="info-card mb-4">
<div className="row">
<div className="col-md-6">
<p><strong>Description:</strong> {issue.description}</p>
<p><strong>Category:</strong> {issue.categoryName}</p>
<p><strong>Location:</strong> {issue.address || `${issue.latitude}, ${issue.longitude}`}</p>
<p><strong>Ward:</strong> {issue.wardName}</p>
</div>
<div className="col-md-6">
<p><strong>Citizen:</strong> {issue.citizenName}</p>
<p><strong>Engineer:</strong> {issue.engineerName || 'Not assigned'}</p>
<p><strong>Reported On:</strong> {new Date(issue.createdAt).toLocaleString()}</p>

                {issue.closedAt && (
<p><strong>Closed On:</strong> {new Date(issue.closedAt).toLocaleString()}</p>

                )}
</div>
</div>
</div>
 
          {/* Photos */}

          {(issue.reportPhotoUrls?.length > 0 || issue.resolutionPhotoUrls?.length > 0) && (
<div className="info-card mb-4">
<h5 className="mb-3">📷 Photos</h5>
<PhotoGrid

                title="Report Photos (by Citizen)"

                urls={issue.reportPhotoUrls}

                emptyMsg="No report photos submitted by citizen."

              />
<PhotoGrid

                title="Resolution Photos (by Engineer)"

                urls={issue.resolutionPhotoUrls}

                emptyMsg="No resolution photos uploaded yet."

              />
</div>

          )}
 
          {/* Timeline */}
<h5 className="timeline-title">Status Timeline</h5>
<ul className="list-group">

            {history.map((h, i) => (
<li key={i} className="list-group-item">
<strong>{h.previousStatus || 'NEW'} → {h.newStatus}</strong>
<div className="text-muted small mt-1">

                  by {h.changedByName} on {new Date(h.changedAt).toLocaleString()}
</div>

                {h.remarks && (
<p className="mb-0 mt-1 text-secondary small">"{h.remarks}"</p>

                )}
</li>

            ))}

            {history.length === 0 && (
<li className="list-group-item text-muted">No history yet</li>

            )}
</ul>
</div>
</div>
</>

  );

}
 