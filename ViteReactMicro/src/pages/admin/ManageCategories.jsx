import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';
import {
  getCategoriesApi,
  createCategoryApi,
  deleteCategoryApi
} from '../../api/services';
import { toast } from 'react-toastify';

export default function ManageCategories() {
  const [cats, setCats] = useState([]);
  const [form, setForm] = useState({
    name: '',
    department: '',
    defaultSlaHours: 48
  });

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const load = () =>
    getCategoriesApi()
      .then((r) => setCats(r.data.data))
      .catch(() => {});

  useEffect(() => {
    load();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await createCategoryApi({
        ...form,
        defaultSlaHours: Number(form.defaultSlaHours)
      });
      toast.success('Category created!');
      setForm({ name: '', department: '', defaultSlaHours: 48 });
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete category?')) return;
    try {
      await deleteCategoryApi(id);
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

        .page-container {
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
          margin-bottom: 1.75rem;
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
          border: none;
          color: #fff;
        }

        .btn-delete:hover {
          opacity: 0.9;
        }
      `}</style>

      {/* ─── Layout ────────────────────────────────────────── */}
      <div>
        <Navbar />

        <div className="d-flex">
          <Sidebar />

          <div className="flex-grow-1 p-4 page-container">
            <h4 className="page-title">Manage Categories</h4>

            {/* Create Form */}
            <div className="form-card">
              <form onSubmit={handleCreate} className="row g-3 align-items-end">
                <div className="col-md-4">
                  <label className="form-label fw-semibold">
                    Category Name
                  </label>
                  <input
                    className="form-control"
                    placeholder="Category name"
                    value={form.name}
                    onChange={set('name')}
                    required
                  />
                </div>

                <div className="col-md-4">
                  <label className="form-label fw-semibold">
                    Department
                  </label>
                  <input
                    className="form-control"
                    placeholder="Department"
                    value={form.department}
                    onChange={set('department')}
                    required
                  />
                </div>

                <div className="col-md-2">
                  <label className="form-label fw-semibold">
                    SLA (Hours)
                  </label>
                  <input
                    type="number"
                    className="form-control"
                    value={form.defaultSlaHours}
                    onChange={set('defaultSlaHours')}
                    required
                  />
                </div>

                <div className="col-md-2">
                  <button className="btn btn-create w-100">
                    Create
                  </button>
                </div>
              </form>
            </div>

            {/* Table */}
            <div className="card shadow-sm">
              <div className="table-responsive">
                <table className="table table-hover mb-0">
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Name</th>
                      <th>Department</th>
                      <th>SLA Hours</th>
                      <th style={{ width: 100 }}>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {cats.map((c, i) => (
                      <tr key={c.id}>
                        <td>{i + 1}</td>
                        <td>{c.name}</td>
                        <td>{c.department}</td>
                        <td>{c.defaultSlaHours}</td>
                        <td>
                          <button
                            className="btn btn-delete btn-sm"
                            onClick={() => handleDelete(c.id)}
                          >
                            Delete
                          </button>
                        </td>
                      </tr>
                    ))}

                    {cats.length === 0 && (
                      <tr>
                        <td
                          colSpan={5}
                          className="text-center text-muted py-4"
                        >
                          No categories yet
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}