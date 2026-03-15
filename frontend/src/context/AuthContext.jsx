import { createContext, useContext, useState, useEffect } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

const STORAGE_KEY = 'pension_auth';

function getStored() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const data = JSON.parse(raw);
    return data.user || null;
  } catch {
    return null;
  }
}

function setStored(data) {
  try {
    if (data) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify({
        token: data.token,
        user: { id: data.id, email: data.email, name: data.name, role: data.role },
      }));
    } else {
      localStorage.removeItem(STORAGE_KEY);
    }
  } catch {}
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);

  useEffect(() => {
    setUser(getStored());
  }, []);

  const login = async (email, password) => {
    const { data } = await api.post('/auth/login', { email, password });
    setStored(data);
    setUser({ id: data.id, email: data.email, name: data.name, role: data.role });
    return { id: data.id, email: data.email, name: data.name, role: data.role };
  };

  const register = async (name, email, password, role) => {
    const { data } = await api.post('/auth/register', { name, email, password, role });
    setStored(data);
    setUser({ id: data.id, email: data.email, name: data.name, role: data.role });
    return { id: data.id, email: data.email, name: data.name, role: data.role };
  };

  const logout = () => {
    setUser(null);
    setStored(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
