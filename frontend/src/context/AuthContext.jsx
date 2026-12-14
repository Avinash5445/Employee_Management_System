import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { AuthApi, UsersApi } from '../api';
import { TOKEN_KEY, USER_KEY } from '../api/http';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const hasToken = !!localStorage.getItem(TOKEN_KEY);
  const [user, setUser] = useState(hasToken ? readStoredUser() : null);
  const [loading, setLoading] = useState(hasToken);

  const clear = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setUser(null);
  }, []);

  const persist = useCallback((u) => {
    localStorage.setItem(USER_KEY, JSON.stringify(u));
    setUser(u);
  }, []);

  // Re-validate the stored token on load so role changes / expiry are picked up.
  useEffect(() => {
    if (!localStorage.getItem(TOKEN_KEY)) {
      setLoading(false);
      return;
    }
    UsersApi.me().then(persist).catch(() => {}).finally(() => setLoading(false));
  }, [persist]);

  useEffect(() => {
    window.addEventListener('ems:unauthorized', clear);
    return () => window.removeEventListener('ems:unauthorized', clear);
  }, [clear]);

  const signIn = useCallback(async (res) => {
    localStorage.setItem(TOKEN_KEY, res.accessToken);
    persist(res.user);
    return res.user;
  }, [persist]);

  const value = useMemo(() => ({
    user,
    loading,
    login: async (email, password) => signIn(await AuthApi.login({ email, password })),
    register: async (fullName, email, password) => signIn(await AuthApi.register({ fullName, email, password })),
    logout: clear,
    refresh: () => UsersApi.me().then(persist),
  }), [user, loading, signIn, clear, persist]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
