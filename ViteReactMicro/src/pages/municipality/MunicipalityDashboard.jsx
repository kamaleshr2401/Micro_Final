import { useEffect, useState } from 'react';

import { useNavigate } from 'react-router-dom';
 
import Navbar from '../../components/Navbar';

import Sidebar from '../../components/Sidebar';
 
import {

  getMuniIssuesApi,

  sendBackIssueApi

  // ❌ escalateIssueApi REMOVED

} from '../../api/services';
 
import { toast } from 'react-toastify';
 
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
 
export default function MunicipalityDashboard() {

  const [issues, setIssues] = useState([]);

  const navigate = useNavigate();
 
  const load = () =>

    getMuniIssuesApi()

      .then(r => setIssues(r.data.data || []))

      .catch(() => {});
 
  useEffect(() => {

    load();

  }, []);
 
  // ❌ handleEscalate REMOVED
 
  const handleSendBack = async id => {

    const reason = window.prompt('Reason for sending back:');

    if (!reason) return;
 
    try {

      await sendBackIssueApi(id, { remarks: reason });

      toast.success('Sent back for rework');

      load();

    } catch {

      toast.error('Failed');

    }

  };
 
  const count = s => issues.filter(i => i.status === s).length;
 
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

          border-radius: 14px;

          padding: 1rem;

          box-shadow: 0 10px 24px rgba(0,0,0,0.12);

          transition: transform 0.15s ease, box-shadow 0.15s ease;

        }
 
        .stat-card:hover {

          transform: translateY(-2px);

          box-shadow: 0 14px 30px rgba(0,0,0,0.18);

        }
 
        .table thead th {

          background: linear-gradient(135deg, var(--blue), var(--purple));

          color: #fff;

          border: none;

        }
 
        .table tbody tr:hover {

          background: rgba(39, 35, 92, 0.06);

        }
 
        .btn-view {

          background: linear-gradient(135deg, var(--blue), var(--purple));

          color: #fff;

          border: none;

          font-weight: 600;

        }
 
        .btn-view:hover { opacity: 0.95; }

      `}</style>
 
      {/* ─── Layout ────────────────────────────────────────── */}
<Navbar />
 
      <div className="d-flex">
<Sidebar />
 
        <div className="flex-grow-1 p-4 page-bg">
<h4 className="page-title">Municipality Dashboard</h4>
 
          {/* ─── Stats Cards ─────────────────────────────── */}
<div className="row g-4 mb-4">

            {[

              ['Total',       issues.length,          'dark'],

              ['Reported',    count('REPORTED'),       'secondary'],

              ['Assigned',    count('ASSIGNED'),       'primary'],

              ['In Progress', count('IN_PROGRESS'),    'warning'],

              ['Resolved',    count('RESOLVED'),       'success'],

              ['Closed',      count('CLOSED'),         'dark']

              // ❌ Escalated stat card REMOVED

            ].map(([label, value, color]) => (
<div className="col-xl-2 col-md-4 col-sm-6" key={label}>
<div className={`stat-card text-white bg-${color} text-center`}>
<h3 className="fw-bold mb-0">{value}</h3>
<small>{label}</small>
</div>
</div>

            ))}
</div>
 
          {/* ─── Issues Table ────────────────────────────── */}
<div className="card shadow-sm">
<div className="table-responsive">
<table className="table table-hover table-sm mb-0">
<thead>
<tr>
<th>#</th>
<th>Title</th>
<th>Category</th>
<th>Status</th>
<th>Citizen</th>
<th>Actions</th>
</tr>
</thead>
<tbody>

                  {issues.map((iss, i) => (
<tr key={iss.id}>
<td>{i + 1}</td>
<td>{iss.title}</td>
<td>{iss.categoryName || '—'}</td>
<td>
<span className={`badge bg-${statusColor[iss.status] || 'secondary'}`}>

                          {iss.status}
</span>
</td>
<td>{iss.citizenName || '—'}</td>
<td className="d-flex gap-1 flex-wrap">
 
                        {/* View */}
<button

                          className="btn btn-view btn-sm"

                          onClick={() => navigate(`/municipality/issues/${iss.id}`)}
>

                          View
</button>
 
                        {/* Assign — ❌ removed ESCALATED from condition */}

                        {['REPORTED', 'ASSIGNED'].includes(iss.status) && (
<button

                            className="btn btn-primary btn-sm"

                            onClick={() =>

                              navigate(`/municipality/issues/${iss.id}/assign`)

                            }
>

                            Assign
</button>

                        )}
 
                        {/* ❌ Escalate button REMOVED */}
 
                        {/* Send Back */}

                        {iss.status === 'RESOLVED' && (
<button

                            className="btn btn-secondary btn-sm"

                            onClick={() => handleSendBack(iss.id)}
>

                            Send Back
</button>

                        )}
 
                      </td>
</tr>

                  ))}
 
                  {issues.length === 0 && (
<tr>
<td colSpan={6} className="text-center text-muted py-4">

                        No issues in your ward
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
 