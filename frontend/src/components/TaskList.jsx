import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Badge, Empty } from './ui';
import { fmtDate } from '../utils';

const STATUSES = ['ALL', 'TODO', 'IN_PROGRESS', 'BLOCKED', 'DONE'];

export default function TaskList({ title, tasks, showAssignee = true }) {
  const [filter, setFilter] = useState('ALL');
  const rows = filter === 'ALL' ? tasks : tasks.filter((t) => t.status === filter);

  return (
    <section className="panel">
      <div className="panel-head">
        <h2>{title}</h2>
        <select aria-label="Filter by status" value={filter} onChange={(e) => setFilter(e.target.value)}>
          {STATUSES.map((s) => <option key={s} value={s}>{s === 'ALL' ? 'All statuses' : s.replace('_', ' ').toLowerCase()}</option>)}
        </select>
      </div>
      {rows.length === 0 ? <Empty>No tasks to show.</Empty> : (
        <div className="scroll">
          <table className="table">
            <thead><tr><th>Task</th><th>{showAssignee ? 'Assignee' : 'Assigned by'}</th><th>Status</th><th>Priority</th><th>Due</th><th>Messages</th></tr></thead>
            <tbody>{rows.map((t) => (
              <tr key={t.id}>
                <td><Link to={`/tasks/${t.id}`}>{t.title}</Link></td>
                <td>{showAssignee ? t.assignedToName : t.createdByName}</td>
                <td><Badge value={t.status} /></td>
                <td><Badge value={t.priority} /></td>
                <td className={t.overdue ? 'overdue' : ''}>{fmtDate(t.dueDate)}{t.overdue && ' · overdue'}</td>
                <td>{t.commentCount}</td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      )}
    </section>
  );
}
