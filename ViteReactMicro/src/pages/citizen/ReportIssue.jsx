import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';

import Navbar from '../../components/Navbar';
import Sidebar from '../../components/Sidebar';

import {
  getCategoriesApi,
  reportIssueApi,
  uploadPhotoApi
} from '../../api/services';

import { toast } from 'react-toastify';

export default function ReportIssue() {
  const [cats, setCats] = useState([]);
  const [photo, setPhoto] = useState(null);
  const [loading, setLoading] = useState(false);

  const [form, setForm] = useState({
    title: '',
    description: '',
    categoryId: '',
    latitude: '',
    longitude: '',
    address: ''
  });

  const navigate = useNavigate();

  // Correct functional update (UNCHANGED logic)
  const set = (k) => (e) => {
    const val = e.target.value;
    setForm((prev) => ({ ...prev, [k]: val }));
  };

  useEffect(() => {
    getCategoriesApi()
      .then((r) => setCats(r.data.data || []))
      .catch(() => {});

    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) =>
          setForm((f) => ({
            ...f,
            latitude: pos.coords.latitude.toString(),
            longitude: pos.coords.longitude.toString()
          })),
        () =>
          toast.warn(
            'Location not detected. Enter coordinates manually.'
          )
      );
    }
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const payload = {
        ...form,
        categoryId: Number(form.categoryId),
        latitude: parseFloat(form.latitude),
        longitude: parseFloat(form.longitude)
      };

      const res = await reportIssueApi(payload);
      const issueId = res.data.data.id;

      if (photo) {
        const fd = new FormData();
        fd.append('file', photo);
        fd.append('photoType', 'REPORT');
        await uploadPhotoApi(issueId, fd);
      }

      toast.success('Issue reported successfully!');
      navigate('/citizen/issues');
    } catch (err) {
      toast.error(
        err.response?.data?.message || 'Failed to report issue'
      );
    } finally {
      setLoading(false);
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
          background: #ffffff;
          border-radius: 18px;
          padding: 2rem;
          max-width: 720px;
          box-shadow: 0 14px 34px rgba(0, 0, 0, 0.14);
        }

        .form-label {
          font-weight: 600;
          color: var(--blue);
        }

        .btn-submit {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          color: #fff;
          font-weight: 600;
          border: none;
        }

        .btn-submit:hover {
          opacity: 0.95;
        }
      `}</style>

      {/* ─── Layout ────────────────────────────────────────── */}
      <Navbar />

      <div className="d-flex">
        <Sidebar />

        <div className="flex-grow-1 p-4 page-bg">
          <h4 className="page-title">Report a New Issue</h4>

          <div className="form-card">
            <form onSubmit={handleSubmit} noValidate>
              {/* Title */}
              <div className="mb-3">
                <label className="form-label">Issue Title *</label>
                <input
                  className="form-control"
                  value={form.title}
                  onChange={set('title')}
                  required
                  placeholder="e.g. Large pothole near bus stop"
                />
              </div>

              {/* Description */}
              <div className="mb-3">
                <label className="form-label">Description *</label>
                <textarea
                  className="form-control"
                  rows={3}
                  value={form.description}
                  onChange={set('description')}
                  required
                />
              </div>

              {/* Category */}
              <div className="mb-3">
                <label className="form-label">Category *</label>
                <select
                  className="form-select"
                  value={form.categoryId}
                  onChange={set('categoryId')}
                  required
                >
                  <option value="">-- Select Category --</option>
                  {cats.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>

              {/* Coordinates */}
              <div className="row g-3 mb-3">
                <div className="col-md-6">
                  <label className="form-label">Latitude *</label>
                  <input
                    className="form-control"
                    value={form.latitude}
                    onChange={set('latitude')}
                    required
                    placeholder="Auto-detected"
                  />
                </div>
                <div className="col-md-6">
                  <label className="form-label">Longitude *</label>
                  <input
                    className="form-control"
                    value={form.longitude}
                    onChange={set('longitude')}
                    required
                    placeholder="Auto-detected"
                  />
                </div>
              </div>

              {/* Address */}
              <div className="mb-3">
                <label className="form-label">Address</label>
                <input
                  className="form-control"
                  value={form.address}
                  onChange={set('address')}
                  placeholder="Street address of the issue"
                />
              </div>

              {/* Photo */}
              <div className="mb-4">
                <label className="form-label">
                  Upload Photo (optional)
                </label>
                <input
                  type="file"
                  className="form-control"
                  accept="image/*"
                  onChange={(e) => setPhoto(e.target.files[0])}
                />
              </div>

              {/* Submit */}
              <button
                type="submit"
                className="btn btn-submit w-100"
                disabled={loading}
              >
                {loading ? 'Submitting...' : 'Submit Issue'}
              </button>
            </form>
          </div>
        </div>
      </div>
    </>
  );
}
