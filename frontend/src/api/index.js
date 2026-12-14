import http from './http';

const data = (r) => r.data;

export const AuthApi = {
  login: (body) => http.post('/api/auth/login', body).then(data),
  register: (body) => http.post('/api/auth/register', body).then(data),
};

export const UsersApi = {
  me: () => http.get('/api/users/me').then(data),
  updateMe: (body) => http.put('/api/users/me', body).then(data),
  list: (role) => http.get('/api/users', { params: role ? { role } : {} }).then(data),
  create: (body) => http.post('/api/users', body).then(data),
  update: (id, body) => http.put(`/api/users/${id}`, body).then(data),
  deactivate: (id) => http.delete(`/api/users/${id}`),
};

export const AttendanceApi = {
  today: () => http.get('/api/attendance/today').then((r) => r.data || null),
  mine: () => http.get('/api/attendance/me').then(data),
  team: () => http.get('/api/attendance/team').then(data),
  clockIn: () => http.post('/api/attendance/clock-in').then(data),
  clockOut: () => http.post('/api/attendance/clock-out').then(data),
};

export const LeavesApi = {
  apply: (body) => http.post('/api/leaves', body).then(data),
  mine: () => http.get('/api/leaves/me').then(data),
  pending: () => http.get('/api/leaves/pending').then(data),
  review: (id, approved, comment) => http.patch(`/api/leaves/${id}/review`, { approved, comment }).then(data),
};

export const TasksApi = {
  list: () => http.get('/api/tasks').then(data),
  get: (id) => http.get(`/api/tasks/${id}`).then(data),
  create: (body) => http.post('/api/tasks', body).then(data),
  assign: (id, assignedToId) => http.patch(`/api/tasks/${id}/assign`, { assignedToId }).then(data),
  setStatus: (id, status) => http.patch(`/api/tasks/${id}/status`, { status }).then(data),
  remove: (id) => http.delete(`/api/tasks/${id}`),
  comments: (id) => http.get(`/api/tasks/${id}/comments`).then(data),
  addComment: (id, message, parentId) => http.post(`/api/tasks/${id}/comments`, { message, parentId }).then(data),
  removeComment: (id, commentId) => http.delete(`/api/tasks/${id}/comments/${commentId}`),
};

export const PayrollApi = {
  mine: (month) => http.get('/api/payroll/me', { params: { month } }).then(data),
  pdf: (month) => http.get('/api/payroll/me/payslip.pdf', { params: { month }, responseType: 'blob' }).then(data),
};
