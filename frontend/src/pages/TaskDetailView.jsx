import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { TasksApi, UsersApi } from '../api';
import { errMsg } from '../api/http';
import { useAuth } from '../context/AuthContext';
import { Alert, Badge, Empty } from '../components/ui';
import { fmtDate, fmtDateTime } from '../utils';

const STATUSES = ['TODO', 'IN_PROGRESS', 'BLOCKED', 'DONE'];

function Thread({ nodes, byParent, me, onReply, onDelete, depth = 0 }) {
  return nodes.map((c) => (
    <div key={c.id} className="thread" style={{ marginLeft: depth > 0 && depth < 4 ? 20 : 0 }}>
      <div className={`bubble ${c.authorId === me.id ? 'mine' : ''}`}>
        <div className="bubble-head">
          <strong>{c.authorName}</strong> <Badge value={c.authorRole} />
          <span className="muted">{fmtDateTime(c.createdAt)}</span>
        </div>
        <p>{c.message}</p>
        <div className="bubble-actions">
          <button className="link-btn" onClick={() => onReply(c)}>Reply</button>
          {(c.authorId === me.id || me.role === 'ADMIN') && !byParent[c.id] && (
            <button className="link-btn danger-text" onClick={() => onDelete(c)}>Delete</button>
          )}
        </div>
      </div>
      {byParent[c.id] && <Thread nodes={byParent[c.id]} byParent={byParent} me={me} onReply={onReply} onDelete={onDelete} depth={depth + 1} />}
    </div>
  ));
}

export default function TaskDetailView() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [task, setTask] = useState(null);
  const [comments, setComments] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [message, setMessage] = useState('');
  const [replyTo, setReplyTo] = useState(null);
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);
  const endRef = useRef(null);
  const lastCount = useRef(0);

  const canManage = task && (user.role === 'ADMIN' || task.createdById === user.id);

  const loadTask = useCallback(() => TasksApi.get(id).then(setTask).catch((e) => setError(errMsg(e))), [id]);
  const loadComments = useCallback(() => TasksApi.comments(id).then(setComments).catch(() => {}), [id]);

  useEffect(() => { loadTask(); loadComments(); }, [loadTask, loadComments]);
  // Light polling so the other party's messages appear without a refresh.
  useEffect(() => {
    const t = setInterval(loadComments, 10000);
    return () => clearInterval(t);
  }, [loadComments]);
  useEffect(() => {
    if (canManage && user.role !== 'EMPLOYEE') UsersApi.list('EMPLOYEE').then(setEmployees).catch(() => {});
  }, [canManage, user.role]);
  useEffect(() => {
    if (comments.length > lastCount.current) endRef.current?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    lastCount.current = comments.length;
  }, [comments]);

  const byParent = useMemo(() => {
    const map = {};
    comments.forEach((c) => { (map[c.parentId ?? 'root'] ||= []).push(c); });
    return map;
  }, [comments]);

  const run = async (fn) => { setError(''); try { await fn(); } catch (e) { setError(errMsg(e)); } };

  const send = (e) => {
    e.preventDefault();
    if (!message.trim()) return;
    setSending(true);
    run(async () => {
      await TasksApi.addComment(id, message.trim(), replyTo?.id);
      setMessage(''); setReplyTo(null);
      await Promise.all([loadComments(), loadTask()]);
    }).finally(() => setSending(false));
  };

  if (!task) return error ? <><Alert>{error}</Alert><Link to="/">Back to dashboard</Link></> : <div className="splash">Loading…</div>;

  return (
    <>
      <Link to="/" className="back">← Dashboard</Link>
      <header className="page-head">
        <h1>{task.title}</h1>
        <div className="row">
          <Badge value={task.status} /> <Badge value={task.priority} />
          <span className={task.overdue ? 'overdue' : 'muted'}>Due {fmtDate(task.dueDate)}{task.overdue && ' · overdue'}</span>
        </div>
      </header>
      <Alert>{error}</Alert>

      <div className="detail">
        <section className="panel">
          <h2>Details</h2>
          <p className="prewrap">{task.description || 'No description provided.'}</p>
          <dl className="meta">
            <dt>Assigned by</dt><dd>{task.createdByName}</dd>
            <dt>Assigned to</dt><dd>{task.assignedToName}</dd>
            <dt>Last update</dt><dd>{fmtDateTime(task.updatedAt)}</dd>
          </dl>
          <label>Progress
            <select value={task.status} onChange={(e) => run(async () => setTask(await TasksApi.setStatus(id, e.target.value)))}>
              {STATUSES.map((s) => <option key={s} value={s}>{s.replace('_', ' ').toLowerCase()}</option>)}
            </select>
          </label>
          {canManage && user.role !== 'EMPLOYEE' && (
            <>
              <label>Reassign
                <select value={task.assignedToId} onChange={(e) => run(async () => setTask(await TasksApi.assign(id, Number(e.target.value))))}>
                  {employees.map((u) => <option key={u.id} value={u.id}>{u.fullName}</option>)}
                  {!employees.some((u) => u.id === task.assignedToId) && <option value={task.assignedToId}>{task.assignedToName}</option>}
                </select>
              </label>
              <button className="btn danger" onClick={() => {
                if (window.confirm('Delete this task and its conversation?')) run(async () => { await TasksApi.remove(id); navigate('/'); });
              }}>Delete task</button>
            </>
          )}
        </section>

        <section className="panel chat">
          <h2>Conversation</h2>
          <div className="stream" aria-live="polite">
            {comments.length === 0
              ? <Empty>No messages yet. Ask a question or share progress to start the conversation.</Empty>
              : <Thread nodes={byParent.root || []} byParent={byParent} me={user} onReply={setReplyTo}
                  onDelete={(c) => run(async () => { await TasksApi.removeComment(id, c.id); await loadComments(); })} />}
            <div ref={endRef} />
          </div>
          <form onSubmit={send} className="composer">
            {replyTo && (
              <div className="replying">Replying to {replyTo.authorName} <button type="button" className="link-btn" onClick={() => setReplyTo(null)}>Cancel</button></div>
            )}
            <textarea rows={3} maxLength={2000} placeholder="Write a message… (Ctrl+Enter to send)" value={message}
              onChange={(e) => setMessage(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) send(e); }} />
            <button className="btn" disabled={sending || !message.trim()}>{sending ? 'Sending…' : 'Send message'}</button>
          </form>
        </section>
      </div>
    </>
  );
}
