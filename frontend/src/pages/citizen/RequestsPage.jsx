import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function RequestsPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/citizen/requests').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">My Requests</h1>
      <p className="page-description">Your enrolment requests and their status.</p>
      <div className="card table-wrap">
        {list.length === 0 ? (
          <p className="page-description">No requests yet. Check eligibility and request enrolment from the results.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Scheme</th>
                <th>Status</th>
                <th>Date</th>
                <th>Notes</th>
              </tr>
            </thead>
            <tbody>
              {list.map((r) => (
                <tr key={r.id}>
                  <td>{r.schemeName}</td>
                  <td><span className="badge">{r.status}</span></td>
                  <td>{r.createdAt ? new Date(r.createdAt).toLocaleDateString() : '—'}</td>
                  <td>{r.notes || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
