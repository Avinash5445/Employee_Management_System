import axios from 'axios';

export const TOKEN_KEY = 'ems.token';
export const USER_KEY = 'ems.user';

const http = axios.create({
  baseURL: (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, ''),
  timeout: 20000,
});

// Attach the JWT to every outgoing request.
http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// An expired/invalid token anywhere (except the login call itself) logs the user out.
http.interceptors.response.use(
  (res) => res,
  (err) => {
    const isAuthCall = err.config?.url?.includes('/api/auth/');
    if (err.response?.status === 401 && !isAuthCall) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      window.dispatchEvent(new Event('ems:unauthorized'));
    }
    return Promise.reject(err);
  }
);

/** Turn any axios error into a readable message. */
export function errMsg(e) {
  const d = e.response?.data;
  if (d?.fieldErrors) return Object.values(d.fieldErrors).join('. ');
  if (d?.message) return d.message;
  if (e.code === 'ERR_NETWORK') return 'Cannot reach the server. Check your connection or the API URL.';
  return e.message || 'Something went wrong';
}

export default http;
