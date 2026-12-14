import { useEffect, useState } from 'react';
import { TasksApi, UsersApi } from '../api';
import { errMsg } from '../api/http';
import { Alert } from './ui';

const blank = { title: '', description: '', priority: 'MEDIUM', dueDate: '', assignedToId: '' };

export default function TaskForm({ onCreated }) {
  const [employees, setEmployees] = useState([]);
  const [form, setForm] = useState(blank);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => { UsersApi.list('EMPLOYEE').then(setEmployees).catch((e) => setError(errMsg(e))); }, []);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true); setError('');
    try {
      await TasksApi.create({ ...form, assignedToId: Number(form.assignedToId) });
      setForm(blank);
      onCreated?.();
    } catch (err) { setError(errMsg(err)); } finally { setBusy(false); }
  };

  return (
    <section className="panel">
      <h2>Assign a task</h2>
      <form onSubmit={submit} className="form grid-form">
        <label className="wide">Title<input required maxLength={200} value={form.title} onChange={set('title')} /></label>
        <label className="wide">Details<textarea rows={3} value={form.description} onChange={set('description')} /></label>
        <label>Assign to
          <select required value={form.assignedToId} onChange={set('assignedToId')}>
            <option value="">Choose an employee</option>
            {employees.map((u) => <option key={u.id} value={u.id}>{u.fullName}</option>)}
          </select>
        </label>
        <label>Due date<input required type="date" value={form.dueDate} onChange={set('dueDate')} /></label>
        <label>Priority
          <select value={form.priority} onChange={set('priority')}>
            <option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option>
          </select>
        </label>
        <div className="wide"><button className="btn" disabled={busy}>{busy ? 'Assigning…' : 'Assign task'}</button></div>
      </form>
      <Alert>{error}</Alert>
    </section>
  );
}
