import { useState } from 'react';
import { UsersApi } from '../api';
import { errMsg } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alert } from '../components/ui';
import { fmtDate } from '../utils';

export default function Profile() {
  const { user, refresh } = useAuth();
  const [form, setForm] = useState({ fullName: user.fullName, phone: user.phone || '', newPassword: '' });
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setOk('');
    try {
      await UsersApi.updateMe({ fullName: form.fullName, phone: form.phone, newPassword: form.newPassword || undefined });
      await refresh();
      setForm({ ...form, newPassword: '' });
      setOk('Profile saved.');
    } catch (err) { setError(errMsg(err)); }
  };

  return (
    <>
      <header className="page-head"><h1>My profile</h1></header>
      <section className="panel">
        <dl className="meta">
          <dt>Email</dt><dd>{user.email}</dd>
          <dt>Role</dt><dd>{user.role.toLowerCase()}</dd>
          <dt>Department</dt><dd>{user.department || '—'}</dd>
          <dt>Designation</dt><dd>{user.designation || '—'}</dd>
          <dt>Manager</dt><dd>{user.managerName || '—'}</dd>
          <dt>Joined</dt><dd>{fmtDate(user.joinedOn)}</dd>
        </dl>
      </section>
      <section className="panel">
        <h2>Update details</h2>
        <form className="form" onSubmit={submit}>
          <label>Full name<input required value={form.fullName} onChange={set('fullName')} /></label>
          <label>Phone<input value={form.phone} onChange={set('phone')} /></label>
          <label>New password (leave blank to keep)<input type="password" minLength={8} autoComplete="new-password" value={form.newPassword} onChange={set('newPassword')} /></label>
          <Alert>{error}</Alert><Alert kind="ok">{ok}</Alert>
          <div><button className="btn">Save changes</button></div>
        </form>
      </section>
    </>
  );
}
