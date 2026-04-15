import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';

import { toast } from 'react-toastify';
import api from '../../api/axios';

/* ─── Validation Config ───────────────────────────── */
const allowedTLDs = ['com', 'in'];

export default function CreateEngineer() {
  const [form, setForm] = useState({
    name: '',
    email: '',
    phone: '',
    address: '',
    wardId: ''
  });

  const [errors, setErrors] = useState({});
  const [wards, setWards] = useState([]);
  const [loadingWards, setLoadingWards] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const navigate = useNavigate();

  /* ─── Load Wards ───────────────────────────── */
  useEffect(() => {
    api
      .get('/api/public/wards')
      .then(r => setWards(r.data.data || r.data))
      .catch(() => toast.error('Failed to load wards'))
      .finally(() => setLoadingWards(false));
  }, []);

  /* ─── Validation Rules ───────────────────────── */
  const validate = (data = form) => {
    const e = {};

    // Name
    if (!data.name.trim()) {
      e.name = 'Name is required.';
    } else if (data.name.trim().length < 3) {
      e.name = 'Name must be at least 3 characters.';
    } else if (!/^[a-zA-Z\s]+$/.test(data.name.trim())) {
      e.name = 'Name must contain only letters and spaces.';
    }

    // Email
    const emailLower = data.email.trim().toLowerCase();
    const emailDomain = emailLower.split('@')[1];
    const emailTLD = emailDomain?.split('.').pop();

    if (!data.email.trim()) {
      e.email = 'Email is required.';
    } else if (
      !/^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$/.test(data.email)
    ) {
      e.email = 'Enter a valid email address.';
    } else if (!allowedTLDs.includes(emailTLD)) {
      e.email = 'Only .com or .in email addresses are allowed.';
    }

    // Phone
    if (data.phone.trim() && !/^[6-9][0-9]{9}$/.test(data.phone.trim())) {
      e.phone = 'Enter a valid 10-digit phone number.';
    }

    // Address
    if (data.address.trim() && data.address.trim().length < 10) {
      e.address = 'Address must be at least 10 characters.';
    }

    // Ward
    if (!data.wardId) {
      e.wardId = 'Please select a ward.';
    }

    return e;
  };

  /* ─── Live Field Update ───────────────────────── */
  const set = key => e => {
    const value = e.target.value;
    const updated = { ...form, [key]: value };
    setForm(updated);

    const validationErrors = validate(updated);
    setErrors(prev => ({
      ...prev,
      [key]: validationErrors[key] || ''
    }));
  };

  /* ─── Submit ───────────────────────────── */
  const handleSubmit = async e => {
    e.preventDefault();

    const validationErrors = validate();
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      toast.error('Please fix the errors before submitting.');
      return;
    }

    setSubmitting(true);
    try {
      await api.post('/api/users/engineer', {
        ...form,
        wardId: Number(form.wardId)
      });

      toast.success('Engineer created! Credentials sent to email.');
      navigate('/municipality/dashboard');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to create engineer');
    } finally {
      setSubmitting(false);
    }
  };

  /* ─── Styling Helpers ───────────────────────── */
  const fieldClass = k =>
    `form-control ${errors[k] ? 'is-invalid' : form[k] ? 'is-valid' : ''}`;

  const selectClass = k =>
    `form-select ${errors[k] ? 'is-invalid' : form[k] ? 'is-valid' : ''}`;

  return (
    <>
      <Navbar />

      <div className="d-flex">
        <Sidebar />

        <div className="flex-grow-1 p-4 bg-light">
          <h4 className="fw-bold mb-4">Create Engineer</h4>

          <div className="card p-4 shadow-sm" style={{ maxWidth: 520 }}>
            <form onSubmit={handleSubmit} noValidate>
              {/* Name */}
              <div className="mb-3">
                <label className="form-label">
                  Name <span className="text-danger">*</span>
                </label>
                <input
                  className={fieldClass('name')}
                  value={form.name}
                  onChange={set('name')}
                  placeholder="Full name"
                />
                {errors.name && (
                  <div className="invalid-feedback">{errors.name}</div>
                )}
              </div>

              {/* Email */}
              <div className="mb-3">
                <label className="form-label">
                  Email <span className="text-danger">*</span>
                </label>
                <input
                  type="email"
                  className={fieldClass('email')}
                  value={form.email}
                  onChange={set('email')}
                  placeholder="engineer@example.com"
                />
                {errors.email && (
                  <div className="invalid-feedback">{errors.email}</div>
                )}
              </div>

              {/* Phone */}
              <div className="mb-3">
                <label className="form-label">Phone</label>
                <input
                  className={fieldClass('phone')}
                  value={form.phone}
                  onChange={set('phone')}
                  maxLength={10}
                />
                {errors.phone && (
                  <div className="invalid-feedback">{errors.phone}</div>
                )}
              </div>

              {/* Address */}
              <div className="mb-3">
                <label className="form-label">Address</label>
                <input
                  className={fieldClass('address')}
                  value={form.address}
                  onChange={set('address')}
                />
                {errors.address && (
                  <div className="invalid-feedback">{errors.address}</div>
                )}
              </div>

              {/* Ward */}
              <div className="mb-4">
                <label className="form-label">
                  Ward <span className="text-danger">*</span>
                </label>

                {loadingWards ? (
                  <div className="text-muted small">Loading wards...</div>
                ) : (
                  <select
                    className={selectClass('wardId')}
                    value={form.wardId}
                    onChange={set('wardId')}
                  >
                    <option value="">-- Select Ward --</option>
                    {wards.map(w => (
                      <option key={w.id} value={w.id}>
                        {w.name}
                      </option>
                    ))}
                  </select>
                )}

                {errors.wardId && (
                  <div className="invalid-feedback d-block">
                    {errors.wardId}
                  </div>
                )}
              </div>

              <button
  type="submit"
  className="btn w-100"
  disabled={submitting || loadingWards}
  style={{
    background: 'linear-gradient(90deg, #27235c, #97247e)',
    color: '#fff',
    border: 'none',
    opacity: submitting || loadingWards ? 0.6 : 1
  }}
>
  {submitting ? 'Creating...' : 'Create & Send Credentials'}
</button>
            </form>
          </div>
        </div>
      </div>
    </>
  );
}