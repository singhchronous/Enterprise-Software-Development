const inr = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', minimumFractionDigits: 2 });
const dateFmt = new Intl.DateTimeFormat('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });

/** 107200 -> "₹1,07,200.00" */
export function money(value) {
  if (value === null || value === undefined || value === '') return '-';
  return inr.format(Number(value));
}

/** "2026-11-30" -> "30 Nov 2026" (parsed as a local date, not UTC) */
export function date(iso) {
  if (!iso) return '-';
  const [y, m, d] = iso.split('-').map(Number);
  return dateFmt.format(new Date(y, m - 1, d));
}
