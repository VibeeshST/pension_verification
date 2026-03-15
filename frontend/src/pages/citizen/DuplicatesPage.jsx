import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function DuplicatesPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [respondId, setRespondId] = useState(null);
  const [responseText, setResponseText] = useState('');

  useEffect(() => {
    api.get('/citizen/duplicates').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  }, []);

  const submitResponse = async (id) => {
    if (!responseText.trim()) return;
    try {
      await api.patch(`/citizen/duplicates/${id}/respond`, { response: responseText });
      setRespondId(null);
      setResponseText('');
      const { data } = await api.get('/citizen/duplicates');
      setList(data);
    } catch (err) {
      alert(err.response?.data?.error || 'Failed');
    }
  };

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">Duplicate reports</h1>
      <p className="page-description">If an official flagged a possible duplicate, you can respond here.</p>
      <div className="card">
        {list.length === 0 ? (
          <p className="page-description">No duplicate reports.</p>
        ) : (
          <ul className="result-list">
            {list.map((d) => (
              <li key={d.id}>
                <div><strong>{d.schemeName}</strong> <span className="badge">{d.status}</span></div>
                <p className="reason">Sources: {d.fragmentSources || '—'}</p>
                {d.responseByCitizen && <p><strong>Your response:</strong> {d.responseByCitizen}</p>}
                {d.status === 'PENDING_CITIZEN_RESPONSE' && (
                  <div style={{ marginTop: '0.5rem' }}>
                    {respondId === d.id ? (
                      <>
                        <textarea value={responseText} onChange={(e) => setResponseText(e.target.value)} placeholder="Your response" rows={2} style={{ width: '100%', marginBottom: '0.5rem', padding: '0.5rem', fontFamily: 'inherit' }} />
                        <button type="button" className="btn btn-primary btn-sm" onClick={() => submitResponse(d.id)}>Submit</button>
                        <button type="button" className="btn btn-secondary btn-sm" style={{ marginLeft: '0.5rem' }} onClick={() => { setRespondId(null); setResponseText(''); }}>Cancel</button>
                      </>
                    ) : (
                      <button type="button" className="btn btn-primary btn-sm" onClick={() => setRespondId(d.id)}>Respond</button>
                    )}
                  </div>
                )}
                <small>{d.createdAt ? new Date(d.createdAt).toLocaleString() : ''}</small>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
