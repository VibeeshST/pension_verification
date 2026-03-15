import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/admin/dashboard').then(({ data }) => setStats(data)).catch(() => setStats(null)).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;
  if (!stats) return <div className="page-inner"><p>Could not load dashboard.</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">Admin dashboard</h1>
      <p className="page-description">Overview of the system.</p>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))', gap: '1rem', marginTop: '1.5rem' }}>
        <div className="card" style={{ padding: '1.25rem' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--text)' }}>{stats.citizens}</div>
          <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>Citizens</div>
        </div>
        <div className="card" style={{ padding: '1.25rem' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--text)' }}>{stats.officials}</div>
          <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>Officials</div>
        </div>
        <div className="card" style={{ padding: '1.25rem' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--text)' }}>{stats.schemes}</div>
          <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>Schemes</div>
        </div>
        <div className="card" style={{ padding: '1.25rem' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--text)' }}>{stats.pendingRequests}</div>
          <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>Pending requests</div>
        </div>
      </div>
    </div>
  );
}
