import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { useAuth } from '../auth/AuthContext.jsx';

/** Admin: list and search employees, then open one to manage salary. */
export default function EmployeesPage() {
  const { api } = useAuth();
  const [input, setInput] = useState('');
  const [search, setSearch] = useState('');
  const [employees, setEmployees] = useState([]);
  const [status, setStatus] = useState('loading');
  const [error, setError] = useState(null);

  useEffect(() => {
    let ignore = false;
    setStatus('loading');
    api(`/api/admin/employees${search ? `?search=${encodeURIComponent(search)}` : ''}`)
      .then((list) => {
        if (ignore) return;
        setEmployees(list);
        setStatus('ready');
      })
      .catch((err) => {
        if (ignore || err.status === 401) return;
        setError(err);
        setStatus('error');
      });
    return () => {
      ignore = true;
    };
  }, [api, search]);

  return (
    <section>
      <div className="page-head">
        <div>
          <h1>Manage salaries</h1>
          <p className="muted">Choose an employee to view their salary history and record disbursements.</p>
        </div>
      </div>

      <form
        className="toolbar"
        onSubmit={(e) => {
          e.preventDefault();
          setSearch(input.trim());
        }}
      >
        <input
          type="search"
          placeholder="Search name, email, title or department"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          aria-label="Search employees"
          maxLength={100}
        />
        <button type="submit" className="btn">
          Search
        </button>
        {search && (
          <button
            type="button"
            className="btn btn-ghost"
            onClick={() => {
              setInput('');
              setSearch('');
            }}
          >
            Clear
          </button>
        )}
      </form>

      {status === 'loading' && <p className="muted">Loading employees…</p>}
      {status === 'error' && <p className="error">{error.message}</p>}
      {status === 'ready' && employees.length === 0 && (
        <div className="card center">
          <p className="muted">No employees match “{search}”.</p>
        </div>
      )}
      {status === 'ready' && employees.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Title</th>
                <th>Department</th>
                <th>Role</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {employees.map((e) => (
                <tr key={e.employeeId}>
                  <td>{e.employeeId}</td>
                  <td>{e.fullName}</td>
                  <td>{e.email}</td>
                  <td>{e.title || '-'}</td>
                  <td>{e.department || '-'}</td>
                  <td>
                    <span className={`badge badge-${e.role.toLowerCase()}`}>{e.role}</span>
                  </td>
                  <td>
                    <Link className="btn btn-small" to={`/admin/employees/${e.employeeId}`}>
                      Salary
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
