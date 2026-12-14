import { useCallback, useEffect, useState } from 'react';
import { UsersApi } from '../api';
import { errMsg } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alert, Badge } from '../components/ui';
import { money } from '../utils';

const blank = { fullName: '', email: '', password: '', role: 'EMPLOYEE', department: '', designation: '', phone: '', salary: '', managerId: '' };

export default function Employees() {
  const { user: me } = useAuth();
  const [users, setUsers] = useState([]);
  const [editing, setEditing] = useState(null); // null = closed, 'new' or a user
  const [form, setForm] = useState(blank);
  const [error, setError] = useState('');

  const load = useCallback(() => UsersApi.list().then(setUsers).catch((e) => setError(errMsg(e))), []);
  useEffect(() => { load(); }, [load]);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const openNew = () => { setEditing('new'); setForm(blank); setError(''); };
  const openEdit = (u) => {
    setEditing(u); setError('');
    setForm({ ...blank, fullName: u.fullName, email: u.email, role: u.role, department: u.department || '', designation: u.designation || '',
      phone: u.phone || '', salary: u.salary ?? '', managerId: u.managerId ?? '', active: u.active });
  };

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    const body = {
      ...form,
      salary: form.salary === '' ? null : Number(form.salary),
      managerId: form.managerId === '' ? null : Number(form.managerId),
    };
    try {
      if (editing === 'new') await UsersApi.create(body);
      else await UsersApi.update(editing.id, { ...body, active: form.active });
      setEditing(null); load();
    } catch (err) { setError(errMsg(err)); }
  };

  const deactivate = async (u) => {
    if (!window.confirm(`Deactivate ${u.fullName}? They will no longer be able to sign in.`)) return;
    try { await UsersApi.deactivate(u.id); load(); } catch (err) { setError(errMsg(err)); }
  };

  const managers = users.filter((u) => u.role !== 'EMPLOYEE' && u.active);

  return (
    <>
      <header className="page-head row spread">
        <h1>Employees</h1>
        <button className="btn" onClick={openNew}>Add employee</button>
      </header>
      <Alert>{error}</Alert>

      {editing && (
        <section className="panel">
          <h2>{editing === 'new' ? 'New employee' : `Edit ${editing.fullName}`}</h2>
          <form className="form grid-form" onSubmit={submit}>
            <label>Full name<input required value={form.fullName} onChange={set('fullName')} /></label>
            <label>Email<input required type="email" disabled={editing !== 'new'} value={form.email} onChange={set('email')} /></label>
            {editing === 'new' && <label>Temporary password<input required type="password" minLength={8} value={form.password} onChange={set('password')} /></label>}
            <label>Role
              <select value={form.role} onChange={set('role')}>
                <option value="EMPLOYEE">Employee</option><option value="MANAGER">Manager</option><option value="ADMIN">Admin</option>
              </select>
            </label>
            <label>Department<input value={form.department} onChange={set('department')} /></label>
            <label>Designation<input value={form.designation} onChange={set('designation')} /></label>
            <label>Phone<input value={form.phone} onChange={set('phone')} /></label>
            <label>Monthly basic salary<input type="number" min="0" step="0.01" value={form.salary} onChange={set('salary')} /></label>
            <label>Reports to
              <select value={form.managerId} onChange={set('managerId')}>
                <option value="">No manager</option>
                {managers.filter((m) => editing === 'new' || m.id !== editing.id).map((m) => <option key={m.id} value={m.id}>{m.fullName}</option>)}
              </select>
            </label>
            {editing !== 'new' && (
              <label className="check"><input type="checkbox" checked={!!form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} /> Active</label>
            )}
            <div className="wide row">
              <button className="btn">Save</button>
              <button type="button" className="btn ghost" onClick={() => setEditing(null)}>Cancel</button>
            </div>
          </form>
        </section>
      )}

      <section className="panel">
        <div className="scroll"><table className="table">
          <thead><tr><th>Name</th><th>Role</th><th>Department</th><th>Manager</th><th>Salary</th><th>Status</th><th /></tr></thead>
          <tbody>{users.map((u) => (
            <tr key={u.id} className={u.active ? '' : 'inactive'}>
              <td>{u.fullName}<div className="muted small">{u.email}</div></td>
              <td><Badge value={u.role} /></td><td>{u.department || '—'}</td><td>{u.managerName || '—'}</td>
              <td className="num">{u.salary != null ? money(u.salary) : '—'}</td><td>{u.active ? 'Active' : 'Inactive'}</td>
              <td className="row">
                <button className="link-btn" onClick={() => openEdit(u)}>Edit</button>
                {u.active && u.id !== me.id && <button className="link-btn danger-text" onClick={() => deactivate(u)}>Deactivate</button>}
              </td>
            </tr>
          ))}</tbody>
        </table></div>
      </section>
    </>
  );
}
