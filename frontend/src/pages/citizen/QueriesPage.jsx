import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function QueriesPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [subject, setSubject] = useState('');
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const load = () => api.get('/citizen/queries').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!subject.trim() || !message.trim()) return;
    setSubmitting(true);
    try {
      await api.post('/citizen/queries', { subject: subject.trim(), message: message.trim() });
      setSubject('');
      setMessage('');
      load();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to submit');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">My Queries</h1>
      <p className="page-description">Raise a query or view responses.</p>

      <div className="card" style={{ marginBottom: '2rem' }}>
        <h2 className="card-title">New query</h2>
        <form onSubmit={handleCreate} className="form">
          <div className="field">
            <label>Subject</label>
            <input value={subject} onChange={(e) => setSubject(e.target.value)} required placeholder="Subject" />
          </div>
          <div className="field">
            <label>Message</label>
            <textarea value={message} onChange={(e) => setMessage(e.target.value)} required placeholder="Your message" rows={4} style={{ width: '100%', resize: 'vertical', padding: '0.5rem 0.75rem', fontFamily: 'inherit', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }} />
          </div>
          <button type="submit" disabled={submitting}>{submitting ? 'Submitting…' : 'Submit query'}</button>
        </form>
      </div>

      <div className="card">
        <h2 className="card-title">Your queries</h2>
        {list.length === 0 ? (
          <p className="page-description">No queries yet.</p>
        ) : (
          <ul className="result-list">
            {list.map((q) => (
              <li key={q.id}>
                <div><strong>{q.subject}</strong> <span className="badge">{q.status}</span></div>
                <p className="reason">{q.message}</p>
                {q.responseText && <p style={{ marginTop: '0.5rem', padding: '0.5rem', background: 'var(--bg)', borderRadius: 'var(--radius-sm)' }}><strong>Response:</strong> {q.responseText}</p>}
                <small>{q.createdAt ? new Date(q.createdAt).toLocaleString() : ''}</small>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
