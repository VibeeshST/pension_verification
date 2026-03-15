import { Link } from 'react-router-dom';

export default function Home() {
  return (
    <div className="page-home">
      <div className="hero">
        <h1>National Pension Verification System</h1>
        <p className="tagline">Check eligibility, request enrolment, and manage pension schemes in one place.</p>
      </div>
      <div className="actions">
        <Link to="/login" className="btn btn-primary">Sign in</Link>
        <Link to="/register" className="btn btn-secondary">Create account</Link>
      </div>
    </div>
  );
}
