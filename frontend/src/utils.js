const CURRENCY = import.meta.env.VITE_CURRENCY || 'INR';

export const fmtDate = (d) => (d ? new Date(`${d}T00:00:00`).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' }) : '—');
export const fmtTime = (iso) => (iso ? new Date(iso).toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' }) : '—');
export const fmtDateTime = (iso) => (iso ? new Date(iso).toLocaleString(undefined, { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' }) : '—');
export const money = (n) => new Intl.NumberFormat(undefined, { style: 'currency', currency: CURRENCY }).format(Number(n || 0));
export const label = (s) => (s ? s.replace('_', ' ').toLowerCase().replace(/^\w/, (c) => c.toUpperCase()) : '');
export const currentMonth = () => new Date().toISOString().slice(0, 7);
