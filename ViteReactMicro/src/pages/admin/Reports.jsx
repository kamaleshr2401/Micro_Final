import { useState, useEffect } from 'react';
import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';
import api from '../../api/axios';
import { toast } from 'react-toastify';

// Ward heatmap color scale (logic unchanged)
function heatColor(value, max) {
  if (max === 0) return '#e9ecef';
  const ratio = value / max;
  if (ratio === 0) return '#d4edda';
  if (ratio < 0.33) return '#b8ddb8';
  if (ratio < 0.55) return '#fff3cd';
  if (ratio < 0.75) return '#ffc107';
  if (ratio < 0.9) return '#fd7e14';
  return '#dc3545';
}

export default function Reports() {
  const today = new Date().toISOString().split('T')[0];
  const firstDay = new Date(
    new Date().getFullYear(),
    0,
    1
  ).toISOString().split('T')[0];

  const [filters, setFilters] = useState({
    wardId: '',
    status: '',
    startDate: firstDay,
    endDate: today
  });

  const [wards, setWards] = useState([]);
  const [heatmap, setHeatmap] = useState([]);
  const [downloading, setDownloading] = useState(false);
  const [loadingHeat, setLoadingHeat] = useState(true);

  useEffect(() => {
    api
      .get('/api/public/wards')
      .then((r) => setWards(r.data.data || r.data))
      .catch(() => {});
  }, []);

  useEffect(() => {
    api
      .get('/api/admin/report/heatmap')
      .then((r) => setHeatmap(r.data))
      .catch(() => toast.error('Failed to load heatmap'))
      .finally(() => setLoadingHeat(false));
  }, []);

  const set = (k) => (e) => setFilters({ ...filters, [k]: e.target.value });

  const handleDownload = async () => {
    if (!filters.startDate || !filters.endDate) {
      toast.warning('Please select start and end dates');
      return;
    }

    setDownloading(true);
    try {
      const params = new URLSearchParams({
        startDate: filters.startDate,
        endDate: filters.endDate,
        ...(filters.wardId && { wardId: filters.wardId }),
        ...(filters.status && { status: filters.status })
      });

      const res = await api.get(`/api/admin/report/csv?${params}`, {
        responseType: 'blob'
      });

      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute(
        'download',
        `issues-report-${filters.startDate}-to-${filters.endDate}.csv`
      );
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);

      toast.success('CSV downloaded!');
    } catch {
      toast.error('Failed to generate report');
    } finally {
      setDownloading(false);
    }
  };

  const maxTotal = Math.max(
    ...heatmap.map((w) => Number(w.total) || 0),
    1
  );

  return (
    <>
      {/* ─── Embedded CSS ───────────────────────────────────── */}
      <style>{`
        :root {
          --blue: #27235c;
          --purple: #97247e;
          --red: #e01950;
        }

        .reports-bg {
          background: #f8f9fa;
          min-height: calc(100vh - 56px);
        }

        .page-title {
          font-weight: 700;
          color: var(--blue);
          margin-bottom: 1.5rem;
        }

        .card-custom {
          border-radius: 16px;
          box-shadow: 0 12px 28px rgba(0,0,0,0.12);
        }

        .btn-download {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          font-weight: 600;
          border: none;
        }

        .btn-download:hover { opacity: 0.95; }

        .legend-box {
          width: 16px;
          height: 16px;
          border-radius: 4px;
          border: 1px solid #ccc;
        }

        .heat-box {
          border-radius: 10px;
          padding: 12px 14px;
          min-width: 140px;
          border: 1px solid rgba(0,0,0,0.08);
          box-shadow: 0 2px 6px rgba(0,0,0,0.08);
        }

        .table thead th {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          border: none;
        }
      `}</style>

      <Navbar />
      <div className="d-flex">
        <Sidebar />

        <div className="flex-grow-1 p-4 reports-bg">
          <h4 className="page-title">Reports & Analytics</h4>

          {/* CSV DOWNLOAD */}
          <div className="card card-custom p-4 mb-4">
            <h5 className="mb-3"> Download CSV Report</h5>

            <div className="row g-3">
              <div className="col-md-3">
                <label className="form-label fw-semibold">
                  Start Date *
                </label>
                <input
                  type="date"
                  className="form-control"
                  value={filters.startDate}
                  onChange={set('startDate')}
                />
              </div>

              <div className="col-md-3">
                <label className="form-label fw-semibold">
                  End Date *
                </label>
                <input
                  type="date"
                  className="form-control"
                  value={filters.endDate}
                  onChange={set('endDate')}
                />
              </div>

              <div className="col-md-3">
                <label className="form-label fw-semibold">Ward</label>
                <select
                  className="form-select"
                  value={filters.wardId}
                  onChange={set('wardId')}
                >
                  <option value="">All Wards</option>
                  {wards.map((w) => (
                    <option key={w.id} value={w.id}>
                      {w.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="col-md-3">
                <label className="form-label fw-semibold">Status</label>
                <select
                  className="form-select"
                  value={filters.status}
                  onChange={set('status')}
                >
                  <option value="">All Statuses</option>
                  <option value="OPEN">Open</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="RESOLVED">Resolved</option>
                  <option value="CLOSED">Closed</option>
                  <option value="REJECTED">Rejected</option>
                </select>
              </div>
            </div>

            <div className="mt-3 d-flex align-items-center gap-3">
              <button
                className="btn btn-download"
                onClick={handleDownload}
                disabled={downloading}
              >
                {downloading ? ' Generating...' : ' Download CSV'}
              </button>

              <span className="text-muted small">
                Includes issue details, ward, engineer, citizen,
                dates & resolution time
              </span>
            </div>
          </div>

          {/* HEATMAP */}
          <div className="card card-custom p-4">
            <h5>🗺️ Ward-wise Issue Heatmap</h5>
            <p className="text-muted small">
              Color intensity shows total issues per ward
            </p>

            {/* Legend */}
            <div className="d-flex gap-3 mb-3 flex-wrap">
              {[
                ['#d4edda', 'No issues'],
                ['#fff3cd', 'Low'],
                ['#ffc107', 'Moderate'],
                ['#fd7e14', 'High'],
                ['#dc3545', 'Critical']
              ].map(([color, label]) => (
                <span key={label} className="d-flex align-items-center gap-1">
                  <span className="legend-box" style={{ background: color }} />
                  <small>{label}</small>
                </span>
              ))}
            </div>

            {loadingHeat ? (
              <p className="text-muted">Loading heatmap...</p>
            ) : (
              <>
                {/* Heat Blocks */}
                <div className="d-flex flex-wrap gap-2 mb-4">
                  {heatmap.map((w) => (
                    <div
                      key={w.wardId}
                      className="heat-box"
                      style={{
                        background: heatColor(
                          Number(w.total),
                          maxTotal
                        )
                      }}
                      title={`${w.wardName} | Total: ${w.total}`}
                    >
                      <div className="fw-semibold">{w.wardName}</div>
                      <div className="text-muted small">{w.district}</div>
                      <div className="mt-1">
                        <strong>{w.total}</strong> total
                      </div>
                      <div className="small text-success">
                        {w.resolved} resolved
                      </div>
                      <div className="small text-danger">
                        {w.open} open
                      </div>
                    </div>
                  ))}
                </div>

                {/* Summary Table */}
                <h6 className="mb-2">Ward-wise Summary</h6>
                <div className="table-responsive">
                  <table className="table table-sm table-hover">
                    <thead>
                      <tr>
                        <th>Ward</th>
                        <th>District</th>
                        <th>Total</th>
                        <th>Open</th>
                        <th>In Progress</th>
                        <th>Resolved</th>
                        <th>Resolution %</th>
                      </tr>
                    </thead>
                    <tbody>
                      {heatmap.map((w) => {
                        const total = Number(w.total) || 0;
                        const resolved = Number(w.resolved) || 0;
                        const pct =
                          total > 0
                            ? Math.round((resolved / total) * 100)
                            : 0;

                        return (
                          <tr key={w.wardId}>
                            <td>{w.wardName}</td>
                            <td>{w.district}</td>
                            <td><strong>{total}</strong></td>
                            <td className="text-danger">{w.open}</td>
                            <td className="text-warning">{w.inProgress}</td>
                            <td className="text-success">{resolved}</td>
                            <td>
                              <div className="progress" style={{ height: 8 }}>
                                <div
                                  className="progress-bar bg-success"
                                  style={{ width: `${pct}%` }}
                                />
                              </div>
                              <small>{pct}%</small>
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              </>
            )}
          </div>
        </div>
      </div>
    </>
  );
}