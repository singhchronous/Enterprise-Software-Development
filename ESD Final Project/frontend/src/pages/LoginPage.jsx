import { useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router';
import { useAuth } from '../auth/AuthContext.jsx';
import GoogleSignInButton from '../auth/GoogleSignInButton.jsx';

const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;
const DEV_LOGIN = import.meta.env.VITE_DEV_LOGIN === 'true';

export default function LoginPage() {
  const { user, expired, loginWithGoogle, devLogin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const [email, setEmail] = useState('');

  if (user) return <Navigate to="/" replace />;

  async function finish(loginCall) {
    setError(null);
    setBusy(true);
    try {
      await loginCall();
      navigate(location.state?.from?.pathname || '/', { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  function onDevSubmit(e) {
    e.preventDefault();
    if (!email.trim()) {
      setError('Enter an email');
      return;
    }
    finish(() => devLogin(email.trim()));
  }

  return (
    <section className="card login-card">
      <h1>Sign in</h1>
      <p className="muted">
        Faculty can view their salary history and download salary slips. Accounts staff (admin) can manage salary
        records.
      </p>

      {expired && <p className="notice">Your session ended. Please sign in again.</p>}

      {GOOGLE_CLIENT_ID ? (
        <GoogleSignInButton clientId={GOOGLE_CLIENT_ID} onCredential={(cred) => finish(() => loginWithGoogle(cred))} />
      ) : (
        <p className="error">
          Google sign-in is not configured: set VITE_GOOGLE_CLIENT_ID in .env.local and restart the dev server.
        </p>
      )}

      {busy && <p className="muted">Signing in…</p>}
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}

      {DEV_LOGIN && (
        <form className="dev-login" onSubmit={onDevSubmit} noValidate>
          <p className="muted small">Dev login (testing only)</p>
          <input
            type="email"
            placeholder="employee email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            aria-label="Employee email"
          />
          <button type="submit" className="btn" disabled={busy}>
            Log in
          </button>
        </form>
      )}
    </section>
  );
}
