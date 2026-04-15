import { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { registerApi, getPublicWardsApi } from '../../api/services';
import { toast } from 'react-toastify';


const allowedTLDs = ['com', 'in'];

export default function Register() {
  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    phone: '',
    address: '',
    wardId: ''
  });

  const [errors, setErrors] = useState({});
  const [wards, setWards] = useState([]);
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  useEffect(() => {
    getPublicWardsApi()
      .then((r) => setWards(r.data.data || []))
      .catch(() => {});
  }, []);

  // ─── Validation Rules ─────────────────────────────────────────────

  const validate = (data = form) => {
    const e = {};

    if (!data.name.trim()) {
      e.name = 'Name is required.';
    } else if (data.name.trim().length < 3) {
      e.name = 'Name must be at least 3 characters.';
    } else if (!/^[a-zA-Z\s]+$/.test(data.name.trim())) {
      e.name = 'Name must contain only letters and spaces.';
    }

    const emailLower = data.email.trim().toLowerCase();
    const emailDomain = emailLower.split('@')[1];
    const emailTLD = emailDomain ? emailDomain.split('.').pop() : '';

    if (!data.email.trim()) {
      e.email = 'Email is required.';
    } else if (
      !/^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$/.test(
        data.email.trim()
      )
    ) {
      e.email = 'Enter a valid email address (e.g. user@gmail.com).';
    } else if (!allowedTLDs.includes(emailTLD)) {
      e.email = 'Only .com or .in email addresses are allowed.';
    }

    if (!data.password) {
      e.password = 'Password is required.';
    } else if (data.password.length < 8) {
      e.password = 'Password must be at least 8 characters.';
    } else if (!/(?=.*[a-z])/.test(data.password)) {
      e.password = 'Password must include at least one lowercase letter.';
    } else if (!/(?=.*[A-Z])/.test(data.password)) {
      e.password = 'Password must include at least one uppercase letter.';
    } else if (!/(?=.*\d)/.test(data.password)) {
      e.password = 'Password must include at least one number.';
    } else if (!/(?=.*[@$!%*?&])/.test(data.password)) {
      e.password =
        'Password must include at least one special character (@$!%*?&).';
    }

    if (data.phone.trim() && !/^[6-9][0-9]{9}$/.test(data.phone.trim())) {
      e.phone = 'Enter a valid 10-digit phone number.';
    }

    if (data.address.trim() && data.address.trim().length < 10) {
      e.address = 'Address must be at least 10 characters.';
    }

    if (!data.wardId) {
      e.wardId = 'Please select your ward.';
    }

    return e;
  };

  // ─── Live Validation ──────────────────────────────────────────────

  const set = (k) => (e) => {
    const val = e.target.value;
    const updated = { ...form, [k]: val };
    setForm(updated);

    const allErrors = validate(updated);
    setErrors((prev) => ({
      ...prev,
      [k]: allErrors[k] || ''
    }));
  };

  // ─── Submit ───────────────────────────────────────────────────────

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validationErrors = validate();

    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      toast.error('Please fix the errors before submitting.');
      return;
    }

    setLoading(true);
    try {
      await registerApi({
        ...form,
        wardId: form.wardId ? Number(form.wardId) : null
      });

      toast.success('Registered successfully! Please login.');
      navigate('/login');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  const fieldClass = (k) =>
    `form-control ${errors[k] ? 'is-invalid' : form[k] ? 'is-valid' : ''}`;

  const selectClass = (k) =>
    `form-select ${errors[k] ? 'is-invalid' : form[k] ? 'is-valid' : ''}`;

  return (
    <>
      {/* ─── Embedded CSS ───────────────────────────────────────── */}
      <style>{`
        :root {
          --blue: #27235c;
          --purple: #97247e;
          --red: #e01950;
          --white: #ffffff;
        }

        .register-bg {
          min-height: 100vh;
          background: linear-gradient(135deg, var(--blue), var(--purple));
        }

        .register-card {
          background: var(--white);
          border-radius: 18px;
          padding: 2.5rem;
          width: 100%;
          max-width: 480px;
          box-shadow: 0 20px 45px rgba(0, 0, 0, 0.25);
        }

        .register-title {
          color: var(--blue);
          font-weight: 700;
        }

        .form-label {
          font-weight: 600;
          color: var(--blue);
        }

        .form-control,
        .form-select {
          border-radius: 10px;
          padding: 0.65rem 0.75rem;
        }

        .form-control:focus,
        .form-select:focus {
          border-color: var(--purple);
          box-shadow: 0 0 0 0.2rem rgba(151, 36, 126, 0.25);
        }

        .is-invalid {
          border-color: var(--red);
        }

        .invalid-feedback {
          color: var(--red);
        }

        .btn-register {
          background: linear-gradient(135deg, var(--purple), var(--red));
          color: #fff;
          font-weight: 600;
          border: none;
          border-radius: 12px;
          padding: 0.65rem;
        }

        .btn-register:hover {
          opacity: 0.95;
        }

        .register-link a {
          color: var(--purple);
          font-weight: 600;
          text-decoration: none;
        }

        .register-link a:hover {
          text-decoration: underline;
        }
      `}</style>

      {/* ─── JSX ────────────────────────────────────────────────── */}
      <div className="register-bg d-flex align-items-center justify-content-center">
        <div className="register-card">
          <h4 className="text-center mb-4 register-title">
            Citizen Registration
          </h4>

          <form onSubmit={handleSubmit} noValidate>
            <div className="mb-3">
              <label className="form-label">
                Name <span className="text-danger">*</span>
              </label>
              <input
                className={fieldClass('name')}
                value={form.name}
                onChange={set('name')}
                placeholder="Enter full name"
              />
              {errors.name && (
                <div className="invalid-feedback">{errors.name}</div>
              )}
            </div>

            <div className="mb-3">
              <label className="form-label">
                Email <span className="text-danger">*</span>
              </label>
              <input
                type="email"
                className={fieldClass('email')}
                value={form.email}
                onChange={set('email')}
                placeholder="example@gmail.com"
              />
              {errors.email && (
                <div className="invalid-feedback">{errors.email}</div>
              )}
            </div>

            <div className="mb-3">
              <label className="form-label">
                Password <span className="text-danger">*</span>
              </label>
              <input
                type="password"
                className={fieldClass('password')}
                value={form.password}
                onChange={set('password')}
                placeholder="Min 8 chars with upper, lower, number & symbol"
              />
              {errors.password && (
                <div className="invalid-feedback">{errors.password}</div>
              )}
              {form.password && !errors.password && (
                <div className="valid-feedback">
                  Password looks strong ✓
                </div>
              )}
            </div>

            <div className="mb-3">
              <label className="form-label">Phone</label>
              <input
                className={fieldClass('phone')}
                value={form.phone}
                onChange={set('phone')}
                maxLength={10}
                placeholder="10-digit mobile number"
              />
              {errors.phone && (
                <div className="invalid-feedback">{errors.phone}</div>
              )}
            </div>

            <div className="mb-3">
              <label className="form-label">Address</label>
              <input
                className={fieldClass('address')}
                value={form.address}
                onChange={set('address')}
                placeholder="Enter your full address"
              />
              {errors.address && (
                <div className="invalid-feedback">{errors.address}</div>
              )}
            </div>

            <div className="mb-4">
              <label className="form-label">
                Ward <span className="text-danger">*</span>
              </label>
              <select
                className={selectClass('wardId')}
                value={form.wardId}
                onChange={set('wardId')}
              >
                <option value="">-- Select Your Ward --</option>
                {wards.map((w) => (
                  <option key={w.id} value={w.id}>
                    {w.name}
                  </option>
                ))}
              </select>
              {errors.wardId && (
                <div className="invalid-feedback">{errors.wardId}</div>
              )}
            </div>

            <button
              type="submit"
              className="btn btn-register w-100"
              disabled={loading}
            >
              {loading ? (
                <>
                  <span className="spinner-border spinner-border-sm me-2" />
                  Registering...
                </>
              ) : (
                'Register'
              )}
            </button>
          </form>

          <p className="text-center mt-4 register-link mb-0">
            Already have an account? <Link to="/login">Login</Link>
          </p>
        </div>
      </div>
    </>
  );
}