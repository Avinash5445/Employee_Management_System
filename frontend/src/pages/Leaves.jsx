import { useCallback, useEffect, useState } from 'react';
import { LeavesApi } from '../api';
import { errMsg } from '../api/http';
import { Alert, Badge, Empty } from '../components/ui';
import { fmtDate } from '../utils';

const blank = { type: 'ANNUAL', startDate: '', endDate: '', reason: '' };

export default function Leaves() {
  const [items, setItems] = useState([]);
  const [form, setForm] = useState(blank);
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const load = useCallback(() => LeavesApi.mine().then(setItems).catch((e) => setError(errMsg(e))), []);
  useEffect(() => { load(); }, [load]);

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setOk('');
    try { await LeavesApi.apply(form); setForm(blank); setOk('Leave request sent to your manager.'); load(); } catch (err) { setError(errMsg(err)); }
  };

  return (
    <>
      <header className="page-head"><h1>Leave</h1></header>
      <section className="panel">
        <h2>Request time off</h2>
        <form className="form grid-form" onSubmit={submit}>
          <label>Type
            <select value={form.type} onChange={set('type')}>
              <option value="ANNUAL">Annual</option><option value="SICK">Sick</option>
              <option value="CASUAL">Casual</option><option value="UNPAID">Unpaid</option>
            </select>
          </label>
          <label>From<input required type="date" value={form.startDate} onChange={set('startDate')} /></label>
          <label>To<input required type="date" min={form.startDate} value={form.endDate} onChange={set('endDate')} /></label>
          <label className="wide">Reason<textarea required rows={2} maxLength={500} value={form.reason} onChange={set('reason')} /></label>
          <div className="wide"><button className="btn">Send request</button></div>
        </form>
        <Alert>{error}</Alert><Alert kind="ok">{ok}</Alert>
      </section>
      <section className="panel">
        <h2>Your requests</h2>
        {items.length === 0 ? <Empty>You haven't requested any leave yet.</Empty> : (
          <div className="scroll"><table className="table">
            <thead><tr><th>Type</th><th>Dates</th><th>Days</th><th>Status</th><th>Reviewer note</th></tr></thead>
            <tbody>{items.map((l) => (
              <tr key={l.id}><td><Badge value={l.type} /></td><td>{fmtDate(l.startDate)} – {fmtDate(l.endDate)}</td><td>{l.days}</td>
                <td><Badge value={l.status} /></td><td>{l.reviewComment || (l.reviewedByName ? `by ${l.reviewedByName}` : '—')}</td></tr>
            ))}</tbody>
          </table></div>
        )}
      </section>
    </>
  );
}
