import { useEffect, useState, useRef, useCallback } from 'react';

import { useParams, useNavigate } from 'react-router-dom';

import Navbar from '../../components/Navbar';

import Sidebar from '../../components/Sidebar';

import {

  getIssueByIdApi,

  getIssueHistoryApi,

  startWorkApi,

  resolveIssueApi,

  uploadResolutionPhotoApi

} from '../../api/services';

import { toast } from 'react-toastify';
 
const BASE_URL = 'http://localhost:8080';
 
const statusColor = {

  REPORTED:    'secondary',

  ASSIGNED:    'primary',

  IN_PROGRESS: 'warning',

  RESOLVED:    'success',

  CLOSED:      'dark',

  REJECTED:    'danger',

  SENT_BACK:   'info'

};
 
function PhotoGrid({ title, urls, emptyMsg }) {

  if (!urls || urls.length === 0) {

    return emptyMsg ? <p className="text-muted small">{emptyMsg}</p> : null;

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
 
export default function ResolveIssue() {

  const { id }   = useParams();

  const navigate = useNavigate();
 
  const [issue,          setIssue]          = useState(null);

  const [history,        setHistory]        = useState([]);

  const [remarks,        setRemarks]        = useState('');

  const [loading,        setLoading]        = useState(false);

  const [resolutionFile, setResolutionFile] = useState(null);

  const [uploadingPhoto, setUploadingPhoto] = useState(false);

  const resolutionFileRef = useRef(null);
 
  // ✅ useCallback fixes react-hooks/exhaustive-deps warning

  const loadIssue = useCallback(() => {

    getIssueByIdApi(id).then((r) => setIssue(r.data.data)).catch(() => {});

    getIssueHistoryApi(id).then((r) => setHistory(r.data.data || [])).catch(() => {});

  }, [id]);
 
  useEffect(() => {

    loadIssue();

  }, [loadIssue]); // ✅ no warning now
 
  const handleStartWork = async () => {

    setLoading(true);

    try {

      await startWorkApi(id, { remarks: 'Engineer started work' });

      toast.success('Status updated to In Progress');

      loadIssue();

    } catch (err) {

      toast.error(err.response?.data?.message || 'Failed');

    } finally {

      setLoading(false);

    }

  };
 
  const handleResolve = async () => {

    if (!remarks.trim()) {

      toast.warning('Please enter resolution remarks');

      return;

    }

    setLoading(true);

    try {

      await resolveIssueApi(id, { remarks });

      toast.success('Issue marked as Resolved');

      loadIssue();

    } catch (err) {

      toast.error(err.response?.data?.message || 'Failed');

    } finally {

      setLoading(false);

    }

  };
 
  const handleUploadResolutionPhoto = async () => {

    if (!resolutionFile) { toast.warning('Please select a photo first'); return; }

    const fd = new FormData();

    fd.append('file', resolutionFile);

    setUploadingPhoto(true);

    try {

      await uploadResolutionPhotoApi(id, fd);

      toast.success('Resolution photo uploaded');

      setResolutionFile(null);

      if (resolutionFileRef.current) resolutionFileRef.current.value = '';

      loadIssue();

    } catch (err) {

      toast.error(err.response?.data?.message || 'Upload failed');

    } finally {

      setUploadingPhoto(false);

    }

  };
 
  if (!issue) return <div className="p-4">Loading...</div>;
 
  return (
<>
<style>{`

        :root { --blue: #27235c; --purple: #97247e; --red: #e01950; }

        .page-bg { background: #f8f9fa; min-height: calc(100vh - 56px); }

        .page-title { font-weight: 700; color: var(--blue); }

        .info-card {

          background: #fff; border-radius: 16px;

          padding: 1.5rem; box-shadow: 0 12px 28px rgba(0,0,0,0.12);

        }

        .issue-photo {

          width: 220px; height: 160px; object-fit: cover;

          border-radius: 10px; border: 1px solid #dee2e6;

          box-shadow: 0 4px 10px rgba(0,0,0,0.12);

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
<button

              className="btn btn-outline-secondary"

              onClick={() => navigate('/engineer/dashboard')}
>

              ← Back
</button>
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
<p><strong>Reported On:</strong> {new Date(issue.createdAt).toLocaleString()}</p>

                {issue.closedAt && (
<p><strong>Closed On:</strong> {new Date(issue.closedAt).toLocaleString()}</p>

                )}
</div>
</div>
</div>
 
          {/* Photos */}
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

            {issue.status === 'IN_PROGRESS' && (
<div className="pt-3 border-top">
<h6 className="fw-semibold mb-2">Upload Resolution Photo</h6>
<div className="d-flex gap-2 flex-wrap">
<input

                    ref={resolutionFileRef}

                    type="file"

                    accept="image/*"

                    className="form-control"

                    style={{ maxWidth: 300 }}

                    onChange={(e) => setResolutionFile(e.target.files[0] || null)}

                  />
<button

                    className="btn btn-outline-primary"

                    onClick={handleUploadResolutionPhoto}

                    disabled={uploadingPhoto || !resolutionFile}
>

                    {uploadingPhoto ? 'Uploading...' : '📤 Upload'}
</button>
</div>
</div>

            )}
</div>
 
          {/* Actions */}
<div className="info-card mb-4">
<h5>Actions</h5>
 
            {issue.status === 'ASSIGNED' && (
<button

                className="btn btn-primary-gradient"

                onClick={handleStartWork}

                disabled={loading}
>

                ✅ Accept & Start Work
</button>

            )}
 
            {issue.status === 'IN_PROGRESS' && (
<>
<div className="mb-3">
<label className="form-label fw-semibold">

                    Resolution Remarks *
</label>
<textarea

                    className="form-control"

                    rows={3}

                    value={remarks}

                    onChange={(e) => setRemarks(e.target.value)}

                  />
</div>
<button

                  className="btn btn-success"

                  onClick={handleResolve}

                  disabled={loading}
>

                  ✅ Mark as Resolved
</button>
</>

            )}
 
            {['RESOLVED', 'CLOSED', 'REJECTED'].includes(issue.status) && (
<p className="text-muted mb-0 mt-2">

                This issue is <strong>{issue.status}</strong> — no further actions available.
</p>

            )}
</div>
 
          {/* Timeline */}
<h5>Status Timeline</h5>
<ul className="list-group">

            {history.map((h, i) => (
<li key={i} className="list-group-item">
<strong>{h.previousStatus || 'NEW'} → {h.newStatus}</strong>
<div className="text-muted small">

                  by {h.changedByName} on {new Date(h.changedAt).toLocaleString()}
</div>

                {h.remarks && (
<p className="mb-0 text-secondary small">"{h.remarks}"</p>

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
 