import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { TasksApi, UsersApi } from '../api';
import { errMsg } from '../api/http';
import { useAuth } from '../context/AuthContext';
import AttendanceCard from '../components/AttendanceCard';
import LeaveApprovals from '../components/LeaveApprovals';
import TaskForm from '../components/TaskForm';
import TaskList from '../components/TaskList';
import { Alert } from '../components/ui';

/** One page, three views: what you see depends on your role. */
export default function Dashboard() {
  const { user } = useAuth();
  const isAdmin = user.role === 'ADMIN';
  const isManager = user.role === 'MANAGER';
  const canAssign = isAdmin || isManager;

  const [tasks, setTasks] = useState([]);
  const [headcount, setHeadcount] = useState(null);
  const [error, setError] = useState('');

  const load = useCallback(() => TasksApi.list().then(setTasks).catch((e) => setError(errMsg(e))), []);
  useEffect(() => { load(); }, [load]);
  useEffect(() => {
    if (isAdmin) UsersApi.list().then((u) => setHeadcount({ total: u.length, active: u.filter((x) => x.active).length })).catch(() => {});
  }, [isAdmin]);

  const open = tasks.filter((t) => t.status !== 'DONE');
  const overdue = tasks.filter((t) => t.overdue);
  const listTitle = isAdmin ? 'All tasks' : isManager ? 'Tasks you assigned' : 'Your tasks';

  return (
    <>
      <header className="page-head">
        <h1>{isAdmin ? 'Company overview' : isManager ? 'Your team' : `Hello, ${user.fullName.split(' ')[0]}`}</h1>
        <p className="muted">
          {open.length} open task{open.length === 1 ? '' : 's'}
          {overdue.length > 0 && <> · <span className="overdue">{overdue.length} overdue</span></>}
          {isAdmin && headcount && <> · {headcount.active} active of {headcount.total} people · <Link to="/employees">Manage employees</Link></>}
        </p>
      </header>
      <Alert>{error}</Alert>

      <div className="cols">
        <AttendanceCard />
        {canAssign ? <LeaveApprovals /> : (
          <section className="panel">
            <h2>Time off</h2>
            <p>Request leave and follow its approval.</p>
            <Link className="btn" to="/leaves">Go to leave</Link>
          </section>
        )}
      </div>

      {canAssign && <TaskForm onCreated={load} />}
      <TaskList title={listTitle} tasks={tasks} showAssignee={canAssign} />
    </>
  );
}
