import { useState } from 'react';

import { useNavigate, Link } from 'react-router-dom';

import { jwtDecode } from 'jwt-decode';

import { useAuth } from '../../context/AuthContext';

import { loginApi } from '../../api/services';

import { toast } from 'react-toastify';
 
const roleRoutes = {

  ADMIN:        '/admin/dashboard',

  MUNICIPALITY: '/municipality/dashboard',

  ENGINEER:     '/engineer/dashboard',

  CITIZEN:      '/citizen/dashboard'

};
 
const allowedTLDs = ['com', 'in'];
 
export default function Login() {

  const [form,    setForm]    = useState({ email: '', password: '' });

  const [errors,  setErrors]  = useState({});

  const [loading, setLoading] = useState(false);
 
  const { login } = useAuth();

  const navigate  = useNavigate();
 
  const validate = (data = form) => {

    const e = {};

    const emailLower  = data.email.trim().toLowerCase();

    const emailDomain = emailLower.split('@')[1];

    const emailTLD    = emailDomain ? emailDomain.split('.').pop() : '';
 
    if (!data.email.trim()) {

      e.email = 'Email is required.';

    } else if (

      // ✅ Fixed: removed unnecessary \- escapes

      !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(data.email.trim())

    ) {

      e.email = 'Enter a valid email address (e.g. user@gmail.com).';

    } else if (!allowedTLDs.includes(emailTLD)) {

      e.email = 'Only .com or .in email addresses are allowed.';

    }
 
    if (!data.password) {

      e.password = 'Password is required.';

    } else if (data.password.length < 8) {

      e.password = 'Password must be at least 8 characters.';

    }
 
    return e;

  };
 
  const set = (key) => (e) => {

    const value   = e.target.value;

    const updated = { ...form, [key]: value };

    setForm(updated);

    const allErrors = validate(updated);

    setErrors((prev) => ({ ...prev, [key]: allErrors[key] || '' }));

  };
 
  const handleSubmit = async (e) => {

    e.preventDefault();

    e.stopPropagation();
 
    const validationErrors = validate();

    if (Object.keys(validationErrors).length > 0) {

      setErrors(validationErrors);

      toast.error('Please fix the errors before submitting.');

      return;

    }
 
    setLoading(true);

    try {

      const res  = await loginApi(form);

      const data = res?.data?.data;
 
      if (!data?.token) {

        toast.error('Login failed. No token received.');

        return;

      }
 
      // ✅ decode directly — don't rely on AuthContext return timing

      const decoded = jwtDecode(data.token);
 
      if (!decoded?.role) {

        toast.error('Login failed. Invalid token.');

        return;

      }
 
      if (data.mustChangePassword === true) {

        navigate('/change-password', { replace: true });

        login(data.token);

        return;

      }
 
      const route = roleRoutes[decoded.role];

      if (!route) {

        toast.error('Unknown role: ' + decoded.role);

        return;

      }
 
      // ✅ navigate first, then login — prevents PrivateRoute flash

      navigate(route, { replace: true });

      login(data.token);
 
    } catch (err) {

      // ✅ shows backend message e.g. "Invalid email or password"

      const msg = err.response?.data?.message || 'Login failed. Please try again.';

      toast.error(msg);

    } finally {

      setLoading(false);

    }

  };
 
  const fieldClass = (k) =>

    `form-control ${errors[k] ? 'is-invalid' : form[k] ? 'is-valid' : ''}`;
 
  return (
<>
<style>{`

        :root {

          --blue:   #27235c;

          --purple: #97247e;

          --red:    #e01950;

          --white:  #ffffff;

        }

        .login-bg {

          min-height: 100vh;

          background: linear-gradient(135deg, var(--blue), var(--purple));

        }

        .login-card {

          background: var(--white);

          border-radius: 18px;

          padding: 2.5rem;

          max-width: 420px;

          width: 100%;

          box-shadow: 0 20px 45px rgba(0,0,0,0.25);

        }

        .login-title { color: var(--blue); font-weight: 700; }

        .form-label  { font-weight: 600; color: var(--blue); }

        .form-control { border-radius: 10px; padding: 0.65rem 0.75rem; }

        .form-control:focus {

          border-color: var(--purple);

          box-shadow: 0 0 0 0.2rem rgba(151,36,126,0.25);

        }

        .is-invalid       { border-color: var(--red); }

        .invalid-feedback { color: var(--red); }

        .btn-primary-custom {

          background: linear-gradient(135deg, var(--purple), var(--red));

          color: #fff; font-weight: 600; border: none; border-radius: 12px;

          padding: 0.65rem;

        }

        .btn-primary-custom:hover    { opacity: 0.95; }

        .btn-primary-custom:disabled { opacity: 0.7; cursor: not-allowed; }

        .login-link a { color: var(--purple); font-weight: 600; text-decoration: none; }

        .login-link a:hover { text-decoration: underline; }

      `}</style>
 
      <div className="login-bg d-flex align-items-center justify-content-center">
<div className="login-card">
<h4 className="text-center mb-4 login-title">

            🏙️ Urban Issue Tracker
</h4>
 
          <form onSubmit={handleSubmit} noValidate>
 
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
 
            <div className="mb-4">
<label className="form-label">

                Password <span className="text-danger">*</span>
</label>
<input

                type="password"

                className={fieldClass('password')}

                value={form.password}

                onChange={set('password')}

                placeholder="Enter your password"

              />

              {errors.password && (
<div className="invalid-feedback">{errors.password}</div>

              )}
</div>
 
            <button

              type="submit"

              className="btn btn-primary-custom w-100"

              disabled={loading}>

              {loading ? (
<>
<span className="spinner-border spinner-border-sm me-2" />

                  Logging in...
</>

              ) : 'Login'}
</button>
</form>
 
          <p className="text-center mt-4 login-link mb-0">

            New citizen? <Link to="/register">Register here</Link>
</p>
</div>
</div>
</>

  );

}
 