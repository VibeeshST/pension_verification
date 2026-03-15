import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function OfficialQueriesPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [respondId, setRespondId] = useState(null);
  const [responseText, setResponseText] = useState('');

  useEffect(() => {
    api.get('/official/queries').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  }, []);

  const submitResponse = async (id) => {
    try {
      await api.post(`/official/queries/${id}/respond`, { responseText: responseText.trim() });
      setRespondId(null);
      setResponseText('');
      const { data } = await api.get('/official/queries');
      setList(data);
    } catch (err) {
      alert(err.response?.data?.error || 'Failed');
    }
  };

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">Queries</h1>
      <p className="page-description">Respond to citizen queries.</p>
      <div className="card">
        {list.length === 0 ? (
          <p className="page-description">No open queries.</p>
        ) : (
          <ul className="result-list">
            {list.map((q) => (
              <li key={q.id}>
                <div><strong>{q.subject}</strong> <span className="badge">{q.status}</span></div>
                <p className="reason">{q.message}</p>
                {respondId === q.id ? (
                  <div style={{ marginTop: '0.5rem' }}>
                    <textarea value={responseText} onChange={(e) => setResponseText(e.target.value)} placeholder="Your response" rows={3} style={{ width: '100%', marginBottom: '0.5rem', padding: '0.5rem', fontFamily: 'inherit' }} />
                    <button type="button" className="btn btn-primary btn-sm" onClick={() => submitResponse(q.id)}>Send response</button>
                    <button type="button" className="btn btn-secondary btn-sm" style={{ marginLeft: '0.5rem' }} onClick={() => { setRespondId(null); setResponseText(''); }}>Cancel</button>
                  </div>
                ) : (
                  <button type="button" className="btn btn-primary btn-sm" style={{ marginTop: '0.5rem' }} onClick={() => setRespondId(q.id)}>Respond</button>
                )}
                <small style={{ display: 'block', marginTop: '0.5rem' }}>{q.createdAt ? new Date(q.createdAt).toLocaleString() : ''}</small>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
