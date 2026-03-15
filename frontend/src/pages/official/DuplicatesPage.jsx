import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function OfficialDuplicatesPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/official/duplicates').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  }, []);

  const markNotified = (id) => {
    api.patch(`/official/duplicates/${id}/notified`).then(() => setList((prev) => prev.filter((d) => d.id !== id))).catch(() => {});
  };

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">Duplicates</h1>
      <p className="page-description">Review duplicate reports. Citizen is notified when you flag a request; mark as notified when done.</p>
      <div className="card table-wrap">
        {list.length === 0 ? (
          <p className="page-description">No pending duplicate reports.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Citizen</th>
                <th>Scheme</th>
                <th>Sources</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {list.map((d) => (
                <tr key={d.id}>
                  <td>{d.userName}</td>
                  <td>{d.schemeName}</td>
                  <td>{d.fragmentSources || '—'}</td>
                  <td><span className="badge">{d.status}</span></td>
                  <td>
                    <button type="button" className="btn btn-primary btn-sm" onClick={() => markNotified(d.id)}>Mark notified</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
