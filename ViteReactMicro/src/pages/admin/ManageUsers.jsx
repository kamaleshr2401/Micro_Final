import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';
import {
  getAllUsersApi,
  getWardsApi,
  createMuniApi,
  createEngApi,
  deactivateUserApi
} from '../../api/services';
import { toast } from 'react-toastify';
 
const initForm   = { name: '', email: '', phone: '', address: '', wardId: '' };
const initErrors = { email: '', phone: '', address: '' };
 
const allowedTLDs = ['com', 'in'];
 
export default function ManageUsers() {
  const [users,  setUsers]  = useState([]);
  const [wards,  setWards]  = useState([]);
  const [form,   setForm]   = useState(initForm);
  const [errors, setErrors] = useState(initErrors);
  const [role,   setRole]   = useState('MUNICIPALITY');
 
  /* ─── Load Data ───────────────────────────── */
  const load = () => {
    getAllUsersApi().then(r => setUsers(r.data.data)).catch(() => {});
    getWardsApi().then(r => setWards(r.data.data)).catch(() => {});
  };
 
  useEffect(() => { load(); }, []);
 
  /* ─── Per-field Validation ───────────────── */
  const validateField = (key, value) => {
    switch (key) {
      case 'email': {
        const lower  = value.trim().toLowerCase();
        const domain = lower.split('@')[1];
        const tld    = domain?.split('.').pop();
 
        if (!value.trim())
          return 'Email is required.';
        if (!/^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$/.test(value.trim()))
          return 'Enter a valid email address.';
        if (!allowedTLDs.includes(tld))
          return 'Only .com or .in email addresses are allowed.';
        return '';
      }
      case 'phone':
        if (value && !/^[6-9][0-9]{9}$/.test(value))
          return 'Enter a valid 10-digit phone number.';
        return '';
      case 'address':
        if (value && value.trim().length < 10)
          return 'Address must be at least 10 characters.';
        return '';
      default:
        return '';
    }
  };
 
  /* ─── Live Field Update ──────────────────── */
  const set = (k) => (e) => {
    const value = e.target.value;
    setForm(prev => ({ ...prev, [k]: value }));
 
    if (k in initErrors) {
      setErrors(prev => ({ ...prev, [k]: validateField(k, value) }));
    }
  };
 
  /* ─── Full-form Toast Validation ─────────── */
  const validate = () => {
    if (!form.name.trim())
      return toast.error('Name is required.'), false;
    if (form.name.trim().length < 3)
      return toast.error('Name must be at least 3 characters.'), false;
    if (!/^[a-zA-Z\s]+$/.test(form.name.trim()))
      return toast.error('Name must contain only letters and spaces.'), false;
 
    const emailError = validateField('email', form.email);
    if (emailError) return toast.error(emailError), false;
 
    const phoneError = validateField('phone', form.phone);
    if (phoneError) return toast.error(phoneError), false;
 
    const addressError = validateField('address', form.address);
    if (addressError) return toast.error(addressError), false;
 
    return true;
  };
 
  /* ─── Submit ──────────────────────────────── */
  const handleCreate = async (e) => {
    e.preventDefault();
 
    // Show inline errors on all three fields before toast check
    const emailErr   = validateField('email',   form.email);
    const phoneErr   = validateField('phone',   form.phone);
    const addressErr = validateField('address', form.address);
    setErrors({ email: emailErr, phone: phoneErr, address: addressErr });
 
    if (!validate()) return;
 
    try {
      const payload = {
        ...form,
        wardId: form.wardId ? Number(form.wardId) : null
      };
      role === 'MUNICIPALITY'
        ? await createMuniApi(payload)
        : await createEngApi(payload);
 
      toast.success(`${role} created! Credentials emailed.`);
      setForm(initForm);
      setErrors(initErrors);
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed');
    }
  };
 
  /* ─── Deactivate ─────────────────────────── */
  const handleDeactivate = async (id) => {
    try {
      await deactivateUserApi(id);
      toast.success('User deactivated');
      load();
    } catch {
      toast.error('Failed');
    }
  };
 
  const roleBadge = {
    ADMIN: 'danger', MUNICIPALITY: 'warning',
    ENGINEER: 'success', CITIZEN: 'primary'
  };
 
  return (
    <>
      {/* ─── Embedded CSS ─────────────────────────────────── */}
      <style>{`
        :root { --blue: #27235c; --purple: #97247e; --red: #e01950; }
        .page-bg { background: #f8f9fa; min-height: calc(100vh - 56px); }
        .page-title { font-weight: 700; color: var(--blue); margin-bottom: 1.5rem; }
        .form-card { background: #fff; border-radius: 16px; padding: 1.5rem;
          box-shadow: 0 12px 28px rgba(0,0,0,0.12); margin-bottom: 2rem; }
        .form-card h6 { color: var(--purple); font-weight: 700; margin-bottom: 1rem; }
        .btn-create { background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff; font-weight: 600; border: none; }
        .btn-create:hover { opacity: 0.95; }
        .table thead th { background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff; border: none; }
        .table tbody tr:hover { background: rgba(39,35,92,0.06); }
      `}</style>
 
      {/* ─── Layout ───────────────────────────────────────── */}
      <Navbar />
      <div className="d-flex">
        <Sidebar />
 
        <div className="flex-grow-1 p-4 page-bg">
          <h4 className="page-title">Manage Users</h4>
 
          {/* ─── Create User Card ─────────────────────────── */}
          <div className="form-card">
            <h6>Create {role}</h6>
 
            <select
              className="form-select w-auto mb-3"
              value={role}
              onChange={(e) => setRole(e.target.value)}
            >
              <option value="MUNICIPALITY">Municipality</option>
              <option value="ENGINEER">Engineer</option>
            </select>
 
            <form onSubmit={handleCreate} noValidate className="row g-3">
 
              {/* Name */}
              <div className="col-md-3">
                <input
                  className="form-control"
                  placeholder="Name"
                  value={form.name}
                  onChange={set('name')}
                  required
                />
              </div>
 
              {/* Email */}
              <div className="col-md-3">
                <input
                  type="email"
                  className={`form-control ${
                    errors.email
                      ? 'is-invalid'
                      : form.email && !errors.email
                      ? 'is-valid'
                      : ''
                  }`}
                  placeholder="Email"
                  value={form.email}
                  onChange={set('email')}
                  required
                />
                {errors.email && (
                  <div className="invalid-feedback">{errors.email}</div>
                )}
              </div>
 
              {/* Phone */}
              <div className="col-md-3">
                <input
                  className={`form-control ${
                    errors.phone
                      ? 'is-invalid'
                      : form.phone && !errors.phone
                      ? 'is-valid'
                      : ''
                  }`}
                  placeholder="Phone"
                  value={form.phone}
                  onChange={set('phone')}
                  maxLength={10}
                />
                {errors.phone && (
                  <div className="invalid-feedback">{errors.phone}</div>
                )}
              </div>
 
              {/* Address */}
              <div className="col-md-3">
                <input
                  className={`form-control ${
                    errors.address
                      ? 'is-invalid'
                      : form.address && !errors.address
                      ? 'is-valid'
                      : ''
                  }`}
                  placeholder="Address"
                  value={form.address}
                  onChange={set('address')}
                />
                {errors.address && (
                  <div className="invalid-feedback">{errors.address}</div>
                )}
              </div>
 
              {/* Ward */}
              <div className="col-md-3">
                <select
                  className="form-select"
                  value={form.wardId}
                  onChange={set('wardId')}
                >
                  <option value="">-- Select Ward --</option>
                  {wards.map((w) => (
                    <option key={w.id} value={w.id}>{w.name}</option>
                  ))}
                </select>
              </div>
 
              {/* Submit */}
              <div className="col-md-2">
                <button className="btn btn-create w-100">
                  Create & Email
                </button>
              </div>
 
            </form>
          </div>
 
          {/* ─── Users Table ──────────────────────────────── */}
          <div className="card shadow-sm">
            <div className="table-responsive">
              <table className="table table-hover mb-0">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Ward</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((u, i) => (
                    <tr key={u.id}>
                      <td>{i + 1}</td>
                      <td>{u.name}</td>
                      <td>{u.email}</td>
                      <td>
                        <span className={`badge bg-${roleBadge[u.role]}`}>
                          {u.role}
                        </span>
                      </td>
                      <td>{u.wardName || '—'}</td>
                      <td>
                        <span className={`badge ${
                          u.status === 'ACTIVE' ? 'bg-success' : 'bg-secondary'
                        }`}>
                          {u.status}
                        </span>
                      </td>
                      <td>
                        {u.status === 'ACTIVE' && u.role !== 'ADMIN' && (
                          <button
                            className="btn btn-warning btn-sm"
                            onClick={() => handleDeactivate(u.id)}
                          >
                            Deactivate
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
 
        </div>
      </div>
    </>
  );
}
 