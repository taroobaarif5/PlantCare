// Session state. Only the user's id / name / email are stored on the phone (never the password).
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';

import { api, User } from './api';

const USER_KEY = 'plantcare.user';

interface AuthState {
  user: User | null;
  ready: boolean;
  login: (email: string, password: string) => Promise<User>;
  register: (fullName: string, email: string, password: string, confirm: string) => Promise<User>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    AsyncStorage.getItem(USER_KEY)
      .then((raw) => raw && setUser(JSON.parse(raw)))
      .catch(() => {})
      .finally(() => setReady(true));
  }, []);

  const persist = useCallback(async (u: User) => {
    setUser(u);
    try { await AsyncStorage.setItem(USER_KEY, JSON.stringify(u)); } catch {}
    return u;
  }, []);

  const value = useMemo<AuthState>(() => ({
    user,
    ready,
    login: async (email, password) => persist(await api.login(email.trim(), password)),
    register: async (fullName, email, password, confirm) =>
      persist(await api.register(fullName.trim(), email.trim(), password, confirm)),
    logout: async () => {
      setUser(null);
      try { await AsyncStorage.removeItem(USER_KEY); } catch {}
    },
  }), [user, ready, persist]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}

export function firstName(u: User | null): string {
  return (u?.fullName || 'Plant Lover').trim().split(/\s+/)[0];
}
