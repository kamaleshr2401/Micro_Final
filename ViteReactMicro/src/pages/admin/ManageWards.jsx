import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';
import {
  getWardsApi,
  createWardApi,
  deleteWardApi
} from '../../api/services';
import { toast } from 'react-toastify';

export default function ManageWards() {
  const [wards, setWards] = useState([]);
  const [name, setName] = useState('');

  const load = () =>
    getWardsApi()
      .then((r) => setWards(r.data.data))
      .catch(() => {});

  useEffect(() => {
    load();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await createWardApi({ name });
      toast.success('Ward created!');
      setName('');
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this ward?')) return;
    try {
      await deleteWardApi(id);
      toast.success('Deleted');
      load();
    } catch {
      toast.error('Delete failed');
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
          margin-bottom: 1.5rem;
        }

        .form-card {
          background: #fff;
          border-radius: 14px;
          padding: 1.25rem;
          box-shadow: 0 10px 25px rgba(0, 0, 0, 0.12);
          margin-bottom: 2rem;
        }

        .btn-create {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          font-weight: 600;
          border: none;
        }

        .btn-create:hover {
          opacity: 0.95;
        }

        .table thead th {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          border: none;
          font-weight: 600;
        }

        .table tbody tr:hover {
          background: rgba(39, 35, 92, 0.06);
        }

        .btn-delete {
          background: var(--red);
          color: #fff;
          border: none;
        }

        .btn-delete:hover {
          opacity: 0.9;
        }
      `}</style>

      {/* ─── Layout ────────────────────────────────────────── */}
      <Navbar />

      <div className="d-flex">
        <Sidebar />

        <div className="flex-grow-1 p-4 page-bg">
          <h4 className="page-title">Manage Wards</h4>

          {/* Create Ward */}
          <div className="form-card">
            <form
              onSubmit={handleCreate}
              className="d-flex align-items-end gap-3"
            >
              <div>
                <label className="form-label fw-semibold">
                  Ward Id
                </label>
                <input
                  className="form-control"
                  style={{ minWidth: 280 }}
                  placeholder="Ward Id"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                />
              </div>

              <button className="btn btn-create">
                Create
              </button>
            </form>
          </div>

          {/* Wards Table */}
          <div className="card shadow-sm">
            <div className="table-responsive">
              <table className="table table-hover mb-0">
                <thead>
                  <tr>
                    <th style={{ width: 70 }}>#</th>
                    <th>Ward Name</th>
                    <th style={{ width: 120 }}>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {wards.map((w, i) => (
                    <tr key={w.id}>
                      <td>{i + 1}</td>
                      <td>{w.name}</td>
                      <td>
                        <button
                          className="btn btn-delete btn-sm"
                          onClick={() => handleDelete(w.id)}
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))}

                  {wards.length === 0 && (
                    <tr>
                      <td
                        colSpan={3}
                        className="text-center text-muted py-4"
                      >
                        No wards yet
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