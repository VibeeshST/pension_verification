import { useState, useEffect } from 'react';
import api from '../../api/client';

const emptyForm = {
  aadhaar: '',
  fullName: '',
  dateOfBirth: '',
  gender: '',
  state: '',
  district: '',
  annualIncome: '',
  employmentStatus: '',
};

export default function EligibilityPage() {
  const [form, setForm] = useState(emptyForm);
  const [results, setResults] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [requesting, setRequesting] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const payload = {
        ...form,
        annualIncome: form.annualIncome ? Number(form.annualIncome) : null,
        dateOfBirth: form.dateOfBirth || null,
      };
      const { data } = await api.post('/citizen/eligibility', payload);
      setResults(data.results);
    } catch (err) {
      setError(err.response?.data?.error || 'Check failed');
    } finally {
      setLoading(false);
    }
  };

  const handleRequest = async (schemeId) => {
    setRequesting(schemeId);
    try {
      await api.post('/citizen/requests', { schemeId });
      setResults((prev) => prev?.map((r) => (r.schemeId === schemeId ? { ...r, requested: true } : r)) || null);
    } catch (err) {
      alert(err.response?.data?.error || 'Request failed');
    } finally {
      setRequesting(null);
    }
  };

  const update = (key, value) => setForm((f) => ({ ...f, [key]: value }));

  return (
    <div className="page-inner">
      <h1 className="page-heading">Check Eligibility</h1>
      <p className="page-description">Submit your details once to see which schemes you are eligible for.</p>

      <div className="card" style={{ marginBottom: '2rem' }}>
        <form onSubmit={handleSubmit} className="form">
          <div className="field">
            <label>Aadhaar</label>
            <input value={form.aadhaar} onChange={(e) => update('aadhaar', e.target.value)} placeholder="Optional" maxLength={12} />
          </div>
          <div className="field">
            <label>Full name *</label>
            <input value={form.fullName} onChange={(e) => update('fullName', e.target.value)} required placeholder="Full name" />
          </div>
          <div className="field">
            <label>Date of birth</label>
            <input type="date" value={form.dateOfBirth} onChange={(e) => update('dateOfBirth', e.target.value)} />
          </div>
          <div className="field">
            <label>Gender</label>
            <select value={form.gender} onChange={(e) => update('gender', e.target.value)}>
              <option value="">—</option>
              <option value="Male">Male</option>
              <option value="Female">Female</option>
              <option value="Other">Other</option>
            </select>
          </div>
          <div className="field">
            <label>State</label>
            <input value={form.state} onChange={(e) => update('state', e.target.value)} placeholder="State" />
          </div>
          <div className="field">
            <label>District</label>
            <input value={form.district} onChange={(e) => update('district', e.target.value)} placeholder="District" />
          </div>
          <div className="field">
            <label>Annual income (₹)</label>
            <input type="number" value={form.annualIncome} onChange={(e) => update('annualIncome', e.target.value)} placeholder="Optional" />
          </div>
          <div className="field">
            <label>Employment status</label>
            <select value={form.employmentStatus} onChange={(e) => update('employmentStatus', e.target.value)}>
              <option value="">—</option>
              <option value="Employed">Employed</option>
              <option value="Unemployed">Unemployed</option>
              <option value="Retired">Retired</option>
              <option value="Self-employed">Self-employed</option>
            </select>
          </div>
          {error && <p className="form-error">{error}</p>}
          <button type="submit" disabled={loading}>{loading ? 'Checking…' : 'Check eligibility'}</button>
        </form>
      </div>

      {results && (
        <div className="card">
          <h2 className="card-title">Results</h2>
          <ul className="result-list">
            {results.map((r) => (
              <li key={r.schemeId} className={r.isEligible ? 'eligible' : 'not-eligible'}>
                <div>
                  <strong>{r.schemeName}</strong>
                  <span className="badge">{r.isEligible ? 'Eligible' : 'Not eligible'}</span>
                </div>
                {r.reason && <p className="reason">{r.reason}</p>}
                {r.isEligible && (
                  <button type="button" className="btn btn-primary btn-sm" disabled={requesting === r.schemeId || r.requested} onClick={() => handleRequest(r.schemeId)}>
                    {r.requested ? 'Requested' : requesting === r.schemeId ? 'Requesting…' : 'Request enrolment'}
                  </button>
                )}
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
