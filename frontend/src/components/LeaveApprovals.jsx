import { useCallback, useEffect, useState } from 'react';
import { LeavesApi } from '../api';
import { errMsg } from '../api/http';
import { Alert, Badge, Empty } from './ui';
import { fmtDate } from '../utils';

export default function LeaveApprovals() {
  const [items, setItems] = useState([]);
  const [notes, setNotes] = useState({});
  const [error, setError] = useState('');

  const load = useCallback(() => LeavesApi.pending().then(setItems).catch((e) => setError(errMsg(e))), []);
  useEffect(() => { load(); }, [load]);

  const review = async (id, approved) => {
    setError('');
    try { await LeavesApi.review(id, approved, notes[id]); await load(); } catch (e) { setError(errMsg(e)); }
  };

  return (
    <section className="panel">
      <h2>Leave approvals</h2>
      <Alert>{error}</Alert>
      {items.length === 0 ? <Empty>No pending requests.</Empty> : items.map((l) => (
        <div className="approval" key={l.id}>
          <div>
            <strong>{l.employeeName}</strong> <Badge value={l.type} />
            <div className="muted">{fmtDate(l.startDate)} – {fmtDate(l.endDate)} ({l.days} day{l.days > 1 ? 's' : ''})</div>
            <div>{l.reason}</div>
          </div>
          <div className="row">
            <input placeholder="Note (optional)" value={notes[l.id] || ''} onChange={(e) => setNotes({ ...notes, [l.id]: e.target.value })} />
            <button className="btn" onClick={() => review(l.id, true)}>Approve</button>
            <button className="btn danger" onClick={() => review(l.id, false)}>Reject</button>
          </div>
        </div>
      ))}
    </section>
  );
}
