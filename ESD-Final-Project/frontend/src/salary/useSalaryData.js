import { useEffect, useState } from 'react';
import { useAuth } from '../auth/AuthContext.jsx';

/**
 * Loads a salary summary and history together.
 * Faculty: /api/me/...; admin: /api/admin/employees/{id}/...
 * year === '' means all years.
 */
export function useSalaryData(summaryPath, historyPath) {
  const { api } = useAuth();
  const [summary, setSummary] = useState(null);
  const [rows, setRows] = useState([]);
  const [year, setYear] = useState('');
  const [status, setStatus] = useState('loading'); // loading | ready | error
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let ignore = false;
    setStatus('loading');
    setError(null);
    const query = year ? `?year=${encodeURIComponent(year)}` : '';
    Promise.all([api(summaryPath), api(historyPath + query)])
      .then(([s, h]) => {
        if (ignore) return;
        setSummary(s);
        setRows(h);
        setStatus('ready');
      })
      .catch((err) => {
        if (ignore || err.status === 401) return; // 401 already sends the user to login
        setError(err);
        setStatus('error');
      });
    return () => {
      ignore = true;
    };
  }, [api, summaryPath, historyPath, year, reloadKey]);

  return { summary, rows, year, setYear, status, error, reload: () => setReloadKey((k) => k + 1) };
}

/** Downloads a slip PDF and saves it with the server's file name. */
export function useSlipDownload() {
  const { download } = useAuth();
  const [downloadingId, setDownloadingId] = useState(null);
  const [downloadError, setDownloadError] = useState(null);

  async function downloadSlip(path, id) {
    setDownloadError(null);
    setDownloadingId(id);
    try {
      const { blob, fileName } = await download(path);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = fileName;
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
    } catch (err) {
      if (err.status !== 401) setDownloadError(err.message);
    } finally {
      setDownloadingId(null);
    }
  }

  return { downloadSlip, downloadingId, downloadError };
}
