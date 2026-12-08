import { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => {
    try {
      const saved = localStorage.getItem('sm_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [loading, setLoading] = useState(() => Boolean(localStorage.getItem('sm_token')));

  useEffect(() => {
    const token = localStorage.getItem('sm_token');
    if (!token) {
      setLoading(false);
      return;
    }
    authApi
      .me()
      .then((user) => {
        setUsuario(user);
        localStorage.setItem('sm_user', JSON.stringify(user));
      })
      .catch(() => {
        localStorage.removeItem('sm_token');
        localStorage.removeItem('sm_user');
        setUsuario(null);
      })
      .finally(() => setLoading(false));
  }, []);

  async function login(loginInput, senha) {
    const res = await authApi.login(loginInput, senha);
    localStorage.setItem('sm_token', res.token);
    localStorage.setItem('sm_user', JSON.stringify(res.usuario));
    setUsuario(res.usuario);
    return res.usuario;
  }

  function logout() {
    localStorage.removeItem('sm_token');
    localStorage.removeItem('sm_user');
    setUsuario(null);
  }

  return (
    <AuthContext.Provider value={{ usuario, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth deve ser utilizado dentro de AuthProvider');
  return ctx;
}
