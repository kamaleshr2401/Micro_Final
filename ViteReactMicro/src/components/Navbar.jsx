import { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { getNotificationsApi, markReadApi } from '../api/services';

const roleBadge = {
  ADMIN: 'danger',
  MUNICIPALITY: 'warning',
  ENGINEER: 'success',
  CITIZEN: 'primary'
};

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const [notifications, setNotifications] = useState([]);
  const [showDrop, setShowDrop] = useState(false);
  const [loading, setLoading] = useState(false);

  const dropRef = useRef(null);
  const unreadCount = notifications.filter(n => !n.isRead).length;

  const fetchNotifications = async () => {
    if (!user) return;
    setLoading(true);
    try {
      const res = await getNotificationsApi();
      const data = res.data?.data || res.data || [];
      setNotifications(data);
    } catch {
      /* silent */
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchNotifications();
    const interval = setInterval(fetchNotifications, 30000);
    return () => clearInterval(interval);
  }, [user]);

  useEffect(() => {
    const handler = e => {
      if (dropRef.current && !dropRef.current.contains(e.target)) {
        setShowDrop(false);
      }
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  const handleMarkRead = async (id, issueId, e) => {
    e.stopPropagation();
    try {
      await markReadApi(id);
      setNotifications(prev =>
        prev.map(n => (n.id === id ? { ...n, isRead: true } : n))
      );
    } catch {}
  };

  const handleMarkAllRead = async () => {
    try {
      const unread = notifications.filter(n => !n.isRead);
      await Promise.all(unread.map(n => markReadApi(n.id)));
      setNotifications(prev => prev.map(n => ({ ...n, isRead: true })));
    } catch {}
  };

  const handleNotifClick = async notif => {
    if (!notif.isRead) {
      try {
        await markReadApi(notif.id);
        setNotifications(prev =>
          prev.map(n => (n.id === notif.id ? { ...n, isRead: true } : n))
        );
      } catch {}
    }
    setShowDrop(false);

    const role = user?.role;
    if (role === 'CITIZEN') navigate(`/citizen/issues/${notif.issueId}`);
    else if (role === 'ENGINEER') navigate(`/engineer/issues/${notif.issueId}`);
    else if (role === 'MUNICIPALITY')
      navigate(`/municipality/issues/${notif.issueId}`);
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const timeAgo = dateStr => {
    const diff = Math.floor((Date.now() - new Date(dateStr)) / 1000);
    if (diff < 60) return `${diff}s ago`;
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return `${Math.floor(diff / 86400)}d ago`;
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

        .custom-navbar {
          background: linear-gradient(135deg, var(--blue), var(--purple));
          position: sticky;
          top: 0;
          z-index: 1050;
        }

        .navbar-brand {
          font-weight: 700;
        }

        .notif-btn {
          min-width: 40px;
        }

        .notif-panel {
          position: absolute;
          right: 0;
          top: 110%;
          width: 360px;
          max-height: 420px;
          overflow-y: auto;
          z-index: 1060;
          border-radius: 12px;
        }

        .notif-item {
          cursor: pointer;
          transition: background 0.15s ease;
        }

        .notif-item.unread {
          background: rgba(39, 35, 92, 0.06);
        }

        .notif-item:hover {
          background: rgba(39, 35, 92, 0.12);
        }

        .notif-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          background: var(--purple);
          flex-shrink: 0;
        }

        .notif-mark {
          font-size: 11px;
          color: var(--purple);
        }

        .notif-header strong {
          font-size: 14px;
          color: var(--blue);
        }

        .notif-footer {
          font-size: 12px;
          color: #6c757d;
        }
      `}</style>

      {/* ─── NAVBAR ───────────────────────────────────────────── */}
      <nav className="navbar navbar-dark px-4 d-flex justify-content-between custom-navbar">
        <span className="navbar-brand">🏙️ Urban Issue Tracker</span>

        {user && (
          <div className="d-flex align-items-center gap-3">
            <span className={`badge bg-${roleBadge[user.role] || 'secondary'}`}>
              {user.role}
            </span>

            <span className="text-white small">
              {user.sub || user.email}
            </span>

            {/* Notifications */}
            <div className="position-relative" ref={dropRef}>
              <button
                className="btn btn-outline-light btn-sm notif-btn position-relative"
                onClick={() => {
                  setShowDrop(v => !v);
                  fetchNotifications();
                }}
                title="Notifications"
              >
                🔔
                {unreadCount > 0 && (
                  <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                    {unreadCount > 99 ? '99+' : unreadCount}
                  </span>
                )}
              </button>

              {showDrop && (
                <div className="notif-panel bg-white shadow border">
                  {/* Header */}
                  <div className="notif-header d-flex justify-content-between align-items-center px-3 py-2 border-bottom">
                    <strong>
                      Notifications
                      {unreadCount > 0 && (
                        <span className="badge bg-danger ms-2">
                          {unreadCount}
                        </span>
                      )}
                    </strong>

                    {unreadCount > 0 && (
                      <button
                        className="btn btn-link btn-sm text-decoration-none p-0"
                        onClick={handleMarkAllRead}
                      >
                        ✅ Mark all read
                      </button>
                    )}
                  </div>

                  {/* Body */}
                  {loading ? (
                    <div className="text-center text-muted py-4">
                      Loading...
                    </div>
                  ) : notifications.length === 0 ? (
                    <div className="text-center text-muted py-4">
                      No notifications yet
                    </div>
                  ) : (
                    notifications.map(n => (
                      <div
                        key={n.id}
                        className={`notif-item px-3 py-2 border-bottom d-flex justify-content-between ${
                          !n.isRead ? 'unread' : ''
                        }`}
                        onClick={() => handleNotifClick(n)}
                      >
                        <div className="flex-grow-1">
                          <div className="d-flex align-items-center gap-2">
                            {!n.isRead && <span className="notif-dot" />}
                            <span style={{ fontSize: 13 }}>
                              {n.message}
                            </span>
                          </div>
                          <div className="mt-1">
                            <small className="text-muted">
                              {timeAgo(n.createdAt)} • Issue #{n.issueId}
                            </small>
                          </div>
                        </div>

                        {!n.isRead && (
                          <button
                            className="btn btn-sm btn-link notif-mark p-0 ms-2"
                            onClick={e =>
                              handleMarkRead(n.id, n.issueId, e)
                            }
                          >
                            Mark read
                          </button>
                        )}
                      </div>
                    ))
                  )}

                  {/* Footer */}
                  {notifications.length > 0 && (
                    <div className="notif-footer text-center py-2">
                      {notifications.length} notification
                      {notifications.length !== 1 && 's'}
                    </div>
                  )}
                </div>
              )}
            </div>

            <button className="btn btn-outline-light btn-sm" onClick={handleLogout}>
              Logout
            </button>
          </div>
        )}
      </nav>
    </>
  );
}