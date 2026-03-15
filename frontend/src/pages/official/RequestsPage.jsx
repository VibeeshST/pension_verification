import { useState, useEffect } from 'react';
import api from '../../api/client';

export default function OfficialRequestsPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [acting, setActing] = useState(null);
  const [notes, setNotes] = useState('');

  const load = () => api.get('/official/requests').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const approve = async (id) => {
    setActing(id);
    try {
      await api.post(`/official/requests/${id}/approve`, notes ? { notes } : {});
      setNotes('');
      load();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed');
    } finally {
      setActing(null);
    }
  };

  const reject = async (id) => {
    setActing(id);
    try {
      await api.post(`/official/requests/${id}/reject`, notes ? { notes } : {});
      setNotes('');
      load();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed');
    } finally {
      setActing(null);
    }
  };

  const flagDuplicate = async (id) => {
    setActing(id);
    try {
      await api.post(`/official/requests/${id}/flag-duplicate`, notes ? { notes } : {});
      setNotes('');
      load();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed');
    } finally {
      setActing(null);
    }
  };

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">Pending requests</h1>
      <p className="page-description">Approve, reject, or flag as duplicate.</p>
      <div className="card">
        <div className="field">
          <label>Notes (optional, for next action)</label>
          <input value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Notes" />
        </div>
        {list.length === 0 ? (
          <p className="page-description">No pending requests.</p>
        ) : (
          <table className="table-wrap" style={{ marginTop: '1rem' }}>
            <thead>
              <tr>
                <th>Citizen</th>
                <th>Scheme</th>
                <th>Date</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {list.map((r) => (
                <tr key={r.id}>
                  <td>{r.citizenName || '—'}</td>
                  <td>{r.schemeName}</td>
                  <td>{r.createdAt ? new Date(r.createdAt).toLocaleDateString() : '—'}</td>
                  <td>
                    <button type="button" className="btn btn-primary btn-sm" disabled={acting === r.id} onClick={() => approve(r.id)}>Approve</button>
                    <button type="button" className="btn btn-secondary btn-sm" style={{ marginLeft: '0.25rem' }} disabled={acting === r.id} onClick={() => reject(r.id)}>Reject</button>
                    <button type="button" className="btn btn-secondary btn-sm" style={{ marginLeft: '0.25rem' }} disabled={acting === r.id} onClick={() => flagDuplicate(r.id)}>Flag duplicate</button>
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
