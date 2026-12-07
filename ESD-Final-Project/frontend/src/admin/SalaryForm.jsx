import { useState } from 'react';
import { useAuth } from '../auth/AuthContext.jsx';
import { money } from '../salary/format.js';

const EMPTY = { salaryMonth: '', paymentDate: '', basicPay: '', allowances: '0', deductions: '0', description: '' };

function toForm(salary) {
  if (!salary) return EMPTY;
  return {
    salaryMonth: salary.salaryMonth,
    paymentDate: salary.paymentDate,
    basicPay: String(salary.basicPay),
    allowances: String(salary.allowances),
    deductions: String(salary.deductions),
    description: salary.description || '',
  };
}

/**
 * Add or edit one salary disbursement.
 * The browser only checks that fields are filled in; the business rules
 * (future month, payment before month, deductions > gross, duplicate month)
 * are the backend's, and its field errors are shown next to each field.
 */
export default function SalaryForm({ employeeId, salary, onSaved, onCancel }) {
  const { api } = useAuth();
  const [form, setForm] = useState(() => toForm(salary));
  const [fieldErrors, setFieldErrors] = useState({});
  const [formError, setFormError] = useState(null);
  const [saving, setSaving] = useState(false);
  const editing = Boolean(salary);

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
    setFieldErrors((fe) => ({ ...fe, [field]: undefined }));
  }

  const num = (v) => (v === '' || Number.isNaN(Number(v)) ? null : Number(v));
  const gross = (num(form.basicPay) ?? 0) + (num(form.allowances) ?? 0);
  const net = gross - (num(form.deductions) ?? 0);

  function clientCheck() {
    const errs = {};
    if (!form.salaryMonth) errs.salaryMonth = 'Salary month is required';
    if (!form.paymentDate) errs.paymentDate = 'Payment date is required';
    for (const f of ['basicPay', 'allowances', 'deductions']) {
      if (form[f] === '') errs[f] = 'Required (use 0 for none)';
      else if (num(form[f]) === null) errs[f] = 'Must be a number';
    }
    return errs;
  }

  async function onSubmit(e) {
    e.preventDefault();
    setFormError(null);
    const errs = clientCheck();
    setFieldErrors(errs);
    if (Object.keys(errs).length) return;

    const body = {
      salaryMonth: form.salaryMonth,
      paymentDate: form.paymentDate,
      basicPay: num(form.basicPay),
      allowances: num(form.allowances),
      deductions: num(form.deductions),
      description: form.description,
    };

    setSaving(true);
    try {
      const saved = editing
        ? await api(`/api/admin/salaries/${salary.id}`, { method: 'PUT', body })
        : await api(`/api/admin/employees/${employeeId}/salaries`, { method: 'POST', body });
      onSaved(saved);
    } catch (err) {
      if (err.status === 401) return;
      setFieldErrors(err.fieldErrors || {});
      setFormError(err.fieldErrors ? 'Please fix the highlighted fields.' : err.message);
    } finally {
      setSaving(false);
    }
  }

  const field = (name, label, props) => (
    <label className={`field ${fieldErrors[name] ? 'has-error' : ''}`}>
      <span>{label}</span>
      <input value={form[name]} onChange={(e) => update(name, e.target.value)} {...props} />
      {fieldErrors[name] && <small className="error">{fieldErrors[name]}</small>}
    </label>
  );

  return (
    <form className="card salary-form" onSubmit={onSubmit} noValidate>
      <h2>{editing ? `Edit ${salary.monthLabel}` : 'Record a salary disbursement'}</h2>
      {formError && (
        <p className="error" role="alert">
          {formError}
        </p>
      )}
      <div className="grid">
        {field('salaryMonth', 'Salary month', { type: 'month' })}
        {field('paymentDate', 'Payment date', { type: 'date' })}
        {field('basicPay', 'Basic pay (₹)', { type: 'number', step: '0.01', inputMode: 'decimal' })}
        {field('allowances', 'Allowances (₹)', { type: 'number', step: '0.01', inputMode: 'decimal' })}
        {field('deductions', 'Deductions (₹)', { type: 'number', step: '0.01', inputMode: 'decimal' })}
        {field('description', 'Remarks', { type: 'text', maxLength: 300, placeholder: 'e.g. Monthly salary' })}
      </div>
      <p className="muted">
        Gross {money(gross)} · Net pay <strong>{money(net)}</strong> (computed by the server on save)
      </p>
      <div className="form-actions">
        <button type="submit" className="btn" disabled={saving}>
          {saving ? 'Saving…' : editing ? 'Save changes' : 'Record salary'}
        </button>
        <button type="button" className="btn btn-ghost" onClick={onCancel} disabled={saving}>
          Cancel
        </button>
      </div>
    </form>
  );
}
