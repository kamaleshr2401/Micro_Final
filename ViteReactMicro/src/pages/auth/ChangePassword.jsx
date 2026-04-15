import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { changePasswordApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { toast } from 'react-toastify';

const roleRoutes = {
  ADMIN: '/admin/dashboard',
  MUNICIPALITY: '/municipality/dashboard',
  ENGINEER: '/engineer/dashboard',
  CITIZEN: '/citizen/dashboard'
};

export default function ChangePassword() {
  const [form, setForm] = useState({
    currentPassword: '',
    newPassword: ''
  });

  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      await changePasswordApi(form);
      toast.success('Password changed! Please login again.');
      logout();
      navigate('/login');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to change password');
    }
  };

  return (
    <>
      {/* ─── Embedded CSS ─────────────────────────────────────── */}
      <style>{`
        :root {
          --blue: #27235c;
          --purple: #97247e;
          --red: #e01950;
          --white: #ffffff;
        }

        .change-bg {
          min-height: 100vh;
          background: linear-gradient(135deg, var(--blue), var(--purple));
        }

        .change-card {
          background: var(--white);
          border-radius: 18px;
          padding: 2.5rem;
          width: 100%;
          max-width: 420px;
          box-shadow: 0 20px 45px rgba(0, 0, 0, 0.25);
        }

        .change-title {
          color: var(--blue);
          font-weight: 700;
        }

        .change-subtitle {
          font-size: 0.85rem;
        }

        .form-label {
          font-weight: 600;
          color: var(--blue);
        }

        .form-control {
          border-radius: 10px;
          padding: 0.65rem 0.75rem;
        }

        .form-control:focus {
          border-color: var(--purple);
          box-shadow: 0 0 0 0.2rem rgba(151, 36, 126, 0.25);
        }

        .btn-change {
          background: linear-gradient(135deg, var(--purple), var(--red));
          color: #fff;
          font-weight: 600;
          border: none;
          border-radius: 12px;
          padding: 0.65rem;
        }

        .btn-change:hover {
          opacity: 0.95;
        }
      `}</style>

      {/* ─── JSX ──────────────────────────────────────────────── */}
      <div className="change-bg d-flex align-items-center justify-content-center">
        <div className="change-card">
          <h4 className="text-center mb-2 change-title">
            Change Password
          </h4>

          <p className="text-muted text-center change-subtitle mb-4">
            First login detected. Please set a new password.
          </p>

          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label className="form-label">
                Current / Temporary Password
              </label>
              <input
                type="password"
                className="form-control"
                value={form.currentPassword}
                onChange={(e) =>
                  setForm({ ...form, currentPassword: e.target.value })
                }
                required
              />
            </div>

            <div className="mb-4">
              <label className="form-label">New Password</label>
              <input
                type="password"
                className="form-control"
                value={form.newPassword}
                onChange={(e) =>
                  setForm({ ...form, newPassword: e.target.value })
                }
                required
              />
            </div>

            <button type="submit" className="btn btn-change w-100">
              Update Password
            </button>
          </form>
        </div>
      </div>
    </>
  );
}