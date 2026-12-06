import { useAuth } from '../auth/AuthContext.jsx';
import SalaryHistoryView from './SalaryHistoryView.jsx';
import { useSalaryData, useSlipDownload } from './useSalaryData.js';

/** Use case 3.5: the logged-in faculty member's salary, history and slips. */
export default function MySalaryPage() {
  const { user } = useAuth();
  const data = useSalaryData('/api/me/salary-summary', '/api/me/salaries');
  const { downloadSlip, downloadingId, downloadError } = useSlipDownload();

  return (
    <section>
      <div className="page-head">
        <div>
          <h1>My salary</h1>
          <p className="muted">
            {user.fullName} · {user.title || 'Employee'} · {user.department || 'No department'} · Employee ID{' '}
            {user.employeeId}
          </p>
        </div>
      </div>

      <SalaryHistoryView
        {...data}
        onRetry={data.reload}
        onDownload={(id) => downloadSlip(`/api/me/salaries/${id}/slip`, id)}
        downloadingId={downloadingId}
        downloadError={downloadError}
      />
    </section>
  );
}
