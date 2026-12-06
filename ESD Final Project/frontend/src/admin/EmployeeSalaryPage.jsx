import { useState } from 'react';
import { Link, useParams } from 'react-router';
import { useAuth } from '../auth/AuthContext.jsx';
import SalaryHistoryView from '../salary/SalaryHistoryView.jsx';
import { useSalaryData, useSlipDownload } from '../salary/useSalaryData.js';
import SalaryForm from './SalaryForm.jsx';

/** Admin: one employee's salary history, with add / edit / delete. */
export default function EmployeeSalaryPage() {
  const { employeeId } = useParams();
  const { user, api } = useAuth();
  const data = useSalaryData(
    `/api/admin/employees/${employeeId}/salary-summary`,
    `/api/admin/employees/${employeeId}/salaries`,
  );
  const { downloadSlip, downloadingId, downloadError } = useSlipDownload();
  const [editing, setEditing] = useState(null); // null | 'new' | salary row
  const [message, setMessage] = useState(null);
  const [actionError, setActionError] = useState(null);

  const employee = data.summary?.employee;
  const isSelf = employee && employee.employeeId === user.employeeId;

  if (data.status === 'error' && data.error?.status === 404) {
    return (
      <section className="card center">
        <h1>Employee not found</h1>
        <p className="muted">{data.error.message}</p>
        <Link className="btn" to="/admin/employees">
          Back to employees
        </Link>
      </section>
    );
  }

  async function onDelete(row) {
    if (!window.confirm(`Delete the ${row.monthLabel} salary record? This cannot be undone.`)) return;
    setMessage(null);
    setActionError(null);
    try {
      await api(`/api/admin/salaries/${row.id}`, { method: 'DELETE' });
      setMessage(`Deleted the ${row.monthLabel} record.`);
      data.reload();
    } catch (err) {
      if (err.status !== 401) setActionError(err.message);
    }
  }

  function onSaved(saved) {
    setMessage(`${editing === 'new' ? 'Recorded' : 'Updated'} salary for ${saved.monthLabel}.`);
    setActionError(null);
    setEditing(null);
    data.reload();
  }

  return (
    <section>
      <p>
        <Link to="/admin/employees">← All employees</Link>
      </p>
      <div className="page-head">
        <div>
          <h1>{employee ? employee.fullName : 'Employee'}</h1>
          {employee && (
            <p className="muted">
              {employee.title || 'Employee'} · {employee.department || 'No department'} · {employee.email} · ID{' '}
              {employee.employeeId}
            </p>
          )}
        </div>
        {employee && !isSelf && editing === null && (
          <button
            type="button"
            className="btn"
            onClick={() => {
              setMessage(null);
              setEditing('new');
            }}
          >
            + Record salary
          </button>
        )}
      </div>

      {isSelf && <p className="notice">This is your own record. You can view it, but you cannot change your own salary.</p>}
      {message && <p className="success">{message}</p>}
      {actionError && (
        <p className="error" role="alert">
          {actionError}
        </p>
      )}

      {editing !== null && (
        <SalaryForm
          key={editing === 'new' ? 'new' : editing.id}
          employeeId={employeeId}
          salary={editing === 'new' ? null : editing}
          onSaved={onSaved}
          onCancel={() => setEditing(null)}
        />
      )}

      <SalaryHistoryView
        {...data}
        onRetry={data.reload}
        onDownload={(id) => downloadSlip(`/api/admin/salaries/${id}/slip`, id)}
        downloadingId={downloadingId}
        downloadError={downloadError}
        renderActions={
          isSelf
            ? null
            : (row) => (
                <>
                  <button
                    type="button"
                    className="btn btn-small btn-ghost"
                    onClick={() => {
                      setMessage(null);
                      setEditing(row);
                    }}
                  >
                    Edit
                  </button>
                  <button type="button" className="btn btn-small btn-danger" onClick={() => onDelete(row)}>
                    Delete
                  </button>
                </>
              )
        }
      />
    </section>
  );
}
