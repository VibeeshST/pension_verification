import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function NotificationsPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/citizen/notifications').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  }, []);

  const markRead = (id) => {
    api.patch(`/citizen/notifications/${id}/read`).then(() => setList((prev) => prev.map((n) => (n.id === id ? { ...n, readAt: new Date().toISOString() } : n)))).catch(() => {});
  };

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">Notifications</h1>
      <p className="page-description">Approvals, rejections, and duplicate alerts.</p>
      <div className="card">
        {list.length === 0 ? (
          <p className="page-description">No notifications.</p>
        ) : (
          <ul className="result-list">
            {list.map((n) => (
              <li key={n.id} style={{ opacity: n.readAt ? 0.8 : 1 }}>
                <div><strong>{n.type}</strong> {!n.readAt && <button type="button" className="btn btn-secondary btn-sm" style={{ marginLeft: '0.5rem' }} onClick={() => markRead(n.id)}>Mark read</button>}</div>
                <p className="reason">{n.message}</p>
                <small>{n.createdAt ? new Date(n.createdAt).toLocaleString() : ''}</small>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
