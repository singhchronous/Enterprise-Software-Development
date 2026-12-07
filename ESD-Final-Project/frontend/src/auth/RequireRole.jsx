import { Link, Navigate, Outlet, useLocation } from 'react-router';
import { useAuth } from './AuthContext.jsx';

/** Like RequireAuth, and the user must also have the given role. */
export default function RequireRole({ role, children }) {
  const { user } = useAuth();
  const location = useLocation();
  if (!user) return <Navigate to="/login" replace state={{ from: location }} />;
  if (user.role !== role) {
    return (
      <section className="card center">
        <h1>Access denied</h1>
        <p className="muted">This page is only for {role.toLowerCase()} users.</p>
        <Link className="btn" to="/">Go to my page</Link>
      </section>
    );
  }
  return children ?? <Outlet />;
}
