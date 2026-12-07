import { Link, NavLink, Outlet } from 'react-router';
import { useAuth } from '../auth/AuthContext.jsx';
import { API_BASE } from '../api/client.js';

export default function Layout() {
  const { user, logout } = useAuth();

  return (
    <div className="app">
      <header className="topbar">
        <Link to="/" className="brand">
          Academic ERP <span>· Faculty Salary</span>
        </Link>
        {user && (
          <nav aria-label="Main">
            <NavLink to="/salary">My salary</NavLink>
            {user.role === 'ADMIN' && <NavLink to="/admin/employees">Manage salaries</NavLink>}
          </nav>
        )}
        <div className="user-area">
          {user ? (
            <>
              <span className="user-name">{user.fullName}</span>
              <span className={`badge badge-${user.role.toLowerCase()}`}>{user.role}</span>
              <button type="button" className="btn btn-ghost" onClick={logout}>
                Log out
              </button>
            </>
          ) : (
            <Link to="/login">Log in</Link>
          )}
        </div>
      </header>
      <main className="content">
        <Outlet />
      </main>
      <footer className="footer">API: {API_BASE}</footer>
    </div>
  );
}
