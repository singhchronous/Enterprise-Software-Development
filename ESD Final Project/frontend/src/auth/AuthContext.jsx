import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router';
import { apiDownload, apiFetch } from '../api/client.js';

const AuthContext = createContext(null);
const STORAGE_KEY = 'erp-session';

function loadSession() {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

/**
 * Holds the session { token, user }. Only the backend's own token is kept
 * (in sessionStorage: per tab, survives reload). Google's ID token is used
 * once at login and discarded.
 */
export function AuthProvider({ children }) {
  const [session, setSession] = useState(loadSession);
  const [expired, setExpired] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();

  useEffect(() => {
    if (session) sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    else sessionStorage.removeItem(STORAGE_KEY);
  }, [session]);

  const token = session?.token ?? null;

  /** After any login: fetch who we are, then store the session. */
  async function startSession(tokenResponse) {
    const user = await apiFetch('/api/users/me', { token: tokenResponse.accessToken });
    setExpired(false);
    setSession({ token: tokenResponse.accessToken, user });
    return user;
  }

  async function loginWithGoogle(idToken) {
    const tokenResponse = await apiFetch('/api/auth/google', { method: 'POST', body: { idToken } });
    return startSession(tokenResponse);
  }

  async function devLogin(email) {
    const tokenResponse = await apiFetch('/api/auth/dev', { method: 'POST', body: { email } });
    return startSession(tokenResponse);
  }

  async function logout() {
    try {
      if (token) await apiFetch('/api/auth/logout', { method: 'POST', token });
    } catch {
      // the session ends locally even if the server call fails
    }
    setSession(null);
    navigate('/login', { replace: true });
  }

  /** A 401 on a call that carried our token: the token expired or was revoked. */
  const sessionExpired = useCallback(() => {
    setSession(null);
    setExpired(true);
    navigate('/login', { replace: true, state: { from: location } });
  }, [navigate, location]);

  /** Authenticated JSON call. Stable while the token stays the same. */
  const api = useCallback(
    (path, options = {}) => apiFetch(path, { ...options, token, onUnauthorized: sessionExpired }),
    // sessionExpired changes on navigation; the token is what matters here
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [token],
  );

  const download = useCallback(
    (path) => apiDownload(path, { token, onUnauthorized: sessionExpired }),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [token],
  );

  const value = {
    user: session?.user ?? null,
    token,
    expired,
    loginWithGoogle,
    devLogin,
    logout,
    api,
    download,
  };
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside <AuthProvider>');
  return ctx;
}
