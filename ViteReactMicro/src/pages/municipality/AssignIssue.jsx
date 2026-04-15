import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';

import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';

import {
  getIssueByIdApi,
  getMuniEngineersApi,
  assignIssueApi
} from '../../api/services';

import { toast } from 'react-toastify';

export default function AssignIssue() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [issue, setIssue] = useState(null);
  const [engineers, setEngineers] = useState([]);
  const [form, setForm] = useState({
    engineerId: '',
    remarks: ''
  });

  useEffect(() => {
    getIssueByIdApi(id)
      .then((r) => setIssue(r.data.data))
      .catch(() => {});

    getMuniEngineersApi()
      .then((r) => setEngineers(r.data.data || []))
      .catch(() => {});
  }, [id]);

  const handleAssign = async (e) => {
    e.preventDefault();
    try {
      await assignIssueApi(id, {
        engineerId: Number(form.engineerId),
        remarks: form.remarks
      });

      toast.success('Engineer assigned! Email notification sent.');
      navigate('/municipality/dashboard');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Assignment failed');
    }
  };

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
          margin-bottom: 1rem;
        }

        .info-alert {
          background: rgba(39, 35, 92, 0.08);
          border-left: 4px solid var(--blue);
        }

        .form-card {
          background: #fff;
          border-radius: 16px;
          padding: 1.75rem;
          max-width: 520px;
          box-shadow: 0 12px 28px rgba(0,0,0,0.12);
        }

        .form-label {
          font-weight: 600;
          color: var(--blue);
        }

        .btn-assign {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          font-weight: 600;
          border: none;
        }

        .btn-assign:hover {
          opacity: 0.95;
        }
      `}</style>

      {/* ─── Layout ────────────────────────────────────────── */}
      <Navbar />

      <div className="d-flex">
        <Sidebar />

        <div className="flex-grow-1 p-4 page-bg">
          <h4 className="page-title">Assign Engineer to Issue</h4>

          {/* Issue Summary */}
          {issue && (
            <div className="alert info-alert mb-4">
              <strong>Issue #{issue.id}:</strong> {issue.title}{' '}
              <span className="badge bg-secondary ms-2">
                {issue.status}
              </span>
            </div>
          )}

          {/* Assignment Form */}
          <div className="form-card">
            <form onSubmit={handleAssign}>
              <div className="mb-3">
                <label className="form-label">
                  Select Engineer *
                </label>
                <select
                  className="form-select"
                  value={form.engineerId}
                  onChange={(e) =>
                    setForm({ ...form, engineerId: e.target.value })
                  }
                  required
                >
                  <option value="">-- Select Engineer --</option>
                  {engineers.map((eng) => (
                    <option key={eng.id} value={eng.id}>
                      {eng.name} — {eng.email}
                    </option>
                  ))}
                </select>
              </div>

              <div className="mb-4">
                <label className="form-label">Remarks</label>
                <textarea
                  className="form-control"
                  rows={3}
                  value={form.remarks}
                  onChange={(e) =>
                    setForm({ ...form, remarks: e.target.value })
                  }
                  placeholder="Instructions for the engineer..."
                />
              </div>

              <div className="d-flex gap-2">
                <button type="submit" className="btn btn-assign">
                  Assign & Notify
                </button>

                <button
                  type="button"
                  className="btn btn-outline-secondary"
                  onClick={() =>
                    navigate('/municipality/dashboard')
                  }
                >
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </>
  );
}