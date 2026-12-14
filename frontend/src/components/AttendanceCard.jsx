import { useCallback, useEffect, useState } from 'react';
import { AttendanceApi } from '../api';
import { errMsg } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alert } from './ui';
import { fmtDate, fmtTime } from '../utils';

export default function AttendanceCard() {
  const { user } = useAuth();
  const [today, setToday] = useState(null);
  const [recent, setRecent] = useState([]);
  const [team, setTeam] = useState([]);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const isLead = user.role !== 'EMPLOYEE';

  const load = useCallback(async () => {
    try {
      const [t, r, tm] = await Promise.all([
        AttendanceApi.today(),
        AttendanceApi.mine(),
        isLead ? AttendanceApi.team() : Promise.resolve([]),
      ]);
      setToday(t); setRecent(r.slice(0, 5)); setTeam(tm);
    } catch (e) { setError(errMsg(e)); }
  }, [isLead]);

  useEffect(() => { load(); }, [load]);

  const act = async (fn) => {
    setBusy(true); setError('');
    try { await fn(); await load(); } catch (e) { setError(errMsg(e)); } finally { setBusy(false); }
  };

  const state = !today ? 'Not clocked in' : today.clockOut ? `Done for today · ${today.hoursWorked}h` : `Clocked in at ${fmtTime(today.clockIn)}`;

  return (
    <section className="panel">
      <h2>Attendance</h2>
      <p className="lead">{state}</p>
      <div className="row">
        <button className="btn" disabled={busy || !!today} onClick={() => act(AttendanceApi.clockIn)}>Clock in</button>
        <button className="btn ghost" disabled={busy || !today || !!today?.clockOut} onClick={() => act(AttendanceApi.clockOut)}>Clock out</button>
      </div>
      <Alert>{error}</Alert>
      {recent.length > 0 && (
        <table className="table compact">
          <thead><tr><th>Date</th><th>In</th><th>Out</th><th>Hours</th></tr></thead>
          <tbody>{recent.map((a) => (
            <tr key={a.id}><td>{fmtDate(a.workDate)}</td><td>{fmtTime(a.clockIn)}</td><td>{fmtTime(a.clockOut)}</td><td>{a.hoursWorked ?? '—'}</td></tr>
          ))}</tbody>
        </table>
      )}
      {isLead && (
        <>
          <h3>Team today</h3>
          {team.length === 0 ? <p className="empty">Nobody on your team has clocked in yet.</p> : (
            <ul className="plain">{team.map((a) => (
              <li key={a.id}>{a.userName} <span className="muted">in {fmtTime(a.clockIn)}{a.clockOut ? `, out ${fmtTime(a.clockOut)}` : ''}</span></li>
            ))}</ul>
          )}
        </>
      )}
    </section>
  );
}
