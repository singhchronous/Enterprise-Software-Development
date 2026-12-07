// Every call to the backend goes through this file.

export const API_BASE = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, '');

/** A non-2xx answer from the API, carrying the backend's ApiError fields. */
export class ApiError extends Error {
  constructor(status, message, fieldErrors = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

/** The server could not be reached at all. */
export class NetworkError extends Error {
  constructor() {
    super("Can't reach the server. Check that the backend is running and try again.");
    this.name = 'NetworkError';
  }
}

async function send(path, { method = 'GET', body, token, onUnauthorized } = {}) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(API_BASE + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new NetworkError();
  }

  if (!res.ok) {
    let data = null;
    try {
      data = await res.json();
    } catch {
      // not JSON (e.g. a proxy error page)
    }
    const err = new ApiError(res.status, data?.message || `Request failed (${res.status})`, data?.fieldErrors || null);
    // A token that was sent but rejected means the session is over.
    if (res.status === 401 && token && onUnauthorized) onUnauthorized();
    throw err;
  }
  return res;
}

/** JSON request. Returns parsed JSON, or null for 204 No Content. */
export async function apiFetch(path, options) {
  const res = await send(path, options);
  if (res.status === 204) return null;
  return res.json();
}

/** File download (salary slip). Returns { blob, fileName }. */
export async function apiDownload(path, options) {
  const res = await send(path, options);
  const disposition = res.headers.get('Content-Disposition') || '';
  const match = disposition.match(/filename="?([^";]+)"?/i);
  return { blob: await res.blob(), fileName: match ? match[1] : 'download.pdf' };
}
