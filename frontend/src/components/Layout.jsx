import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Badge } from './ui';

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const link = ({ isActive }) => (isActive ? 'active' : undefined);

  return (
    <div className="shell">
      <aside className="rail">
        <div className="brand">EMS</div>
        <nav>
          <NavLink to="/" end className={link}>Dashboard</NavLink>
          <NavLink to="/leaves" className={link}>Leave</NavLink>
          <NavLink to="/payroll" className={link}>Payslips</NavLink>
          {user.role === 'ADMIN' && <NavLink to="/employees" className={link}>Employees</NavLink>}
          <NavLink to="/profile" className={link}>My profile</NavLink>
        </nav>
        <div className="rail-foot">
          <div className="who">{user.fullName}</div>
          <Badge value={user.role} />
          <button className="link-btn" onClick={() => { logout(); navigate('/login'); }}>Sign out</button>
        </div>
      </aside>
      <main className="content"><Outlet /></main>
    </div>
  );
}
