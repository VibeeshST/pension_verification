import { useState, useEffect } from 'react';
import api from '../../api/client';

const emptyForm = { name: '', description: '', minAge: '', maxIncome: '', category: '', eligibilityRulesJson: '', isActive: true };

export default function SchemesPage() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [saving, setSaving] = useState(false);

  const load = () => api.get('/schemes').then(({ data }) => setList(data)).catch(() => setList([])).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const openAdd = () => {
    setEditingId(null);
    setForm(emptyForm);
  };

  const openEdit = (s) => {
    setEditingId(s.id);
    setForm({
      name: s.name || '',
      description: s.description || '',
      minAge: s.minAge ?? '',
      maxIncome: s.maxIncome ?? '',
      category: s.category || '',
      eligibilityRulesJson: s.eligibilityRulesJson || '',
      isActive: s.isActive !== false,
    });
  };

  const save = async () => {
    const payload = {
      name: form.name,
      description: form.description || null,
      minAge: form.minAge ? Number(form.minAge) : null,
      maxIncome: form.maxIncome ? Number(form.maxIncome) : null,
      category: form.category || null,
      eligibilityRulesJson: form.eligibilityRulesJson || null,
      isActive: !!form.isActive,
    };
    setSaving(true);
    try {
      if (editingId) {
        await api.put(`/schemes/${editingId}`, payload);
      } else {
        await api.post('/schemes', payload);
      }
      setEditingId(null);
      setForm(emptyForm);
      load();
    } catch (err) {
      alert(err.response?.data?.error || 'Save failed');
    } finally {
      setSaving(false);
    }
  };

  const remove = async (id) => {
    if (!window.confirm('Delete this scheme?')) return;
    try {
      await api.delete(`/schemes/${id}`);
      load();
    } catch (err) {
      alert(err.response?.data?.error || 'Delete failed');
    }
  };

  const update = (key, value) => setForm((f) => ({ ...f, [key]: value }));

  if (loading) return <div className="page-inner"><p>Loading…</p></div>;

  return (
    <div className="page-inner">
      <h1 className="page-heading">Schemes</h1>
      <p className="page-description">Add, edit, and manage pension schemes.</p>

      <div className="card" style={{ marginBottom: '2rem' }}>
        <h2 className="card-title">{editingId ? 'Edit scheme' : 'Add scheme'}</h2>
        <div className="form">
          <div className="field">
            <label>Name *</label>
            <input value={form.name} onChange={(e) => update('name', e.target.value)} required placeholder="Scheme name" />
          </div>
          <div className="field">
            <label>Description</label>
            <textarea value={form.description} onChange={(e) => update('description', e.target.value)} placeholder="Description" rows={2} style={{ width: '100%', padding: '0.5rem 0.75rem', fontFamily: 'inherit', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }} />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="field">
              <label>Min age</label>
              <input type="number" value={form.minAge} onChange={(e) => update('minAge', e.target.value)} placeholder="Optional" />
            </div>
            <div className="field">
              <label>Max income (₹)</label>
              <input type="number" value={form.maxIncome} onChange={(e) => update('maxIncome', e.target.value)} placeholder="Optional" />
            </div>
          </div>
          <div className="field">
            <label>Category</label>
            <input value={form.category} onChange={(e) => update('category', e.target.value)} placeholder="e.g. old_age, widow" />
          </div>
          <div className="field">
            <label>Active</label>
            <input type="checkbox" checked={form.isActive} onChange={(e) => update('isActive', e.target.checked)} />
          </div>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button type="button" className="btn btn-primary" onClick={save} disabled={saving || !form.name.trim()}>{saving ? 'Saving…' : editingId ? 'Update' : 'Add scheme'}</button>
            {editingId && <button type="button" className="btn btn-secondary" onClick={openAdd}>Cancel</button>}
          </div>
        </div>
      </div>

      <div className="card table-wrap">
        <h2 className="card-title">All schemes</h2>
        {list.length === 0 ? (
          <p className="page-description">No schemes. Add one above.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Category</th>
                <th>Min age</th>
                <th>Max income</th>
                <th>Active</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {list.map((s) => (
                <tr key={s.id}>
                  <td>{s.name}</td>
                  <td>{s.category || '—'}</td>
                  <td>{s.minAge ?? '—'}</td>
                  <td>{s.maxIncome ?? '—'}</td>
                  <td>{s.isActive ? 'Yes' : 'No'}</td>
                  <td>
                    <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(s)}>Edit</button>
                    <button type="button" className="btn btn-secondary btn-sm" style={{ marginLeft: '0.25rem', color: '#b91c1c' }} onClick={() => remove(s.id)}>Delete</button>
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
