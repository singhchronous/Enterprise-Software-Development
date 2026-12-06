import { useState } from 'react';
import { date, money } from './format.js';

/**
 * Summary cards, "download slip of a month" picker, year filter and the
 * history table. Shared by the faculty page and the admin's employee page;
 * the admin passes renderActions to add Edit / Delete buttons per row.
 */
export default function SalaryHistoryView({
  summary,
  rows,
  year,
  setYear,
  status,
  error,
  onRetry,
  onDownload,
  downloadingId,
  downloadError,
  renderActions,
}) {
  const [slipId, setSlipId] = useState('');

  if (status === 'loading' && !summary) return <p className="muted">Loading salary details…</p>;
  if (status === 'error' && !summary) {
    return (
      <div className="card">
        <p className="error">{error?.message || 'Could not load salary details.'}</p>
        <button type="button" className="btn" onClick={onRetry}>
          Try again
        </button>
      </div>
    );
  }
  if (!summary) return null;

  const current = summary.currentSalary;

  return (
    <>
      <div className="stats">
        <div className="stat">
          <span className="stat-label">Current monthly net pay</span>
          <span className="stat-value">{current ? money(current.netPay) : '-'}</span>
          <span className="stat-note">{current ? `as of ${current.monthLabel}` : 'No salary paid yet'}</span>
        </div>
        <div className="stat">
          <span className="stat-label">Current gross pay</span>
          <span className="stat-value">{current ? money(current.grossPay) : '-'}</span>
          <span className="stat-note">
            {current ? `Basic ${money(current.basicPay)} + allowances ${money(current.allowances)}` : ''}
          </span>
        </div>
        <div className="stat">
          <span className="stat-label">Paid in {summary.currentYear}</span>
          <span className="stat-value">{money(summary.paidThisYear)}</span>
          <span className="stat-note">net, by payment date</span>
        </div>
        <div className="stat">
          <span className="stat-label">Disbursements</span>
          <span className="stat-value">{summary.disbursementCount}</span>
          <span className="stat-note">total {money(summary.paidAllTime)}</span>
        </div>
      </div>

      <div className="toolbar">
        <label>
          Year{' '}
          <select value={year} onChange={(e) => setYear(e.target.value)}>
            <option value="">All years</option>
            {summary.years.map((y) => (
              <option key={y} value={y}>
                {y}
              </option>
            ))}
          </select>
        </label>

        <form
          className="slip-picker"
          onSubmit={(e) => {
            e.preventDefault();
            if (slipId) onDownload(Number(slipId));
          }}
        >
          <label>
            Salary slip for{' '}
            <select value={slipId} onChange={(e) => setSlipId(e.target.value)}>
              <option value="">Choose a month</option>
              {rows.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.monthLabel}
                </option>
              ))}
            </select>
          </label>
          <button type="submit" className="btn" disabled={!slipId || downloadingId !== null}>
            Download PDF
          </button>
        </form>
      </div>

      {downloadError && (
        <p className="error" role="alert">
          {downloadError}
        </p>
      )}
      {status === 'error' && <p className="error">{error?.message}</p>}

      {rows.length === 0 ? (
        <div className="card center">
          <p className="muted">{year ? `No salary disbursements in ${year}.` : 'No salary disbursements yet.'}</p>
        </div>
      ) : (
        <div className="table-wrap">
          <table className={status === 'loading' ? 'loading' : ''}>
            <thead>
              <tr>
                <th>Month</th>
                <th>Paid on</th>
                <th className="num">Basic</th>
                <th className="num">Allowances</th>
                <th className="num">Gross</th>
                <th className="num">Deductions</th>
                <th className="num">Net pay</th>
                <th>Remarks</th>
                <th>Slip</th>
                {renderActions && <th>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.monthLabel}</td>
                  <td>{date(r.paymentDate)}</td>
                  <td className="num">{money(r.basicPay)}</td>
                  <td className="num">{money(r.allowances)}</td>
                  <td className="num">{money(r.grossPay)}</td>
                  <td className="num">{money(r.deductions)}</td>
                  <td className="num strong">{money(r.netPay)}</td>
                  <td className="muted">{r.description || '-'}</td>
                  <td>
                    <button
                      type="button"
                      className="btn btn-small"
                      onClick={() => onDownload(r.id)}
                      disabled={downloadingId !== null}
                    >
                      {downloadingId === r.id ? 'Preparing…' : 'PDF'}
                    </button>
                  </td>
                  {renderActions && <td className="actions">{renderActions(r)}</td>}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
