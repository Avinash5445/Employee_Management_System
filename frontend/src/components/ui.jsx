import { label } from '../utils';

export const Badge = ({ value, children }) => <span className={`badge b-${value}`}>{children ?? label(value)}</span>;

export const Alert = ({ kind = 'error', children }) =>
  children ? <div className={`alert ${kind}`} role={kind === 'error' ? 'alert' : 'status'}>{children}</div> : null;

export const Empty = ({ children }) => <p className="empty">{children}</p>;
