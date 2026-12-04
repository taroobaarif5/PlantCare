// Cloud session tokens are stored securely and verified with the backend on startup.
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';

import { api, User, clearSession, onSessionExpired, restoreSession } from './api';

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
    onSessionExpired(() => {
      setUser(null);
      void AsyncStorage.removeItem(USER_KEY).catch(() => {});
    });
    let alive = true;
    // Never trust a cached profile without a valid server session.
    void AsyncStorage.removeItem(USER_KEY).catch(() => {});
    restoreSession().then(u => { if (alive) setUser(u); }).catch(() => {
      // Network failure does not erase the saved token; retry on next launch.
      if (alive) setUser(null);
    }).finally(() => { if (alive) setReady(true); });
    return () => { alive = false; onSessionExpired(null); };
  }, []);

  const persist = useCallback(async (u: User) => {
    setUser(u);
    return u;
  }, []);

  const value = useMemo<AuthState>(() => ({
    user,
    ready,
    login: async (email, password) => persist(await api.login(email.trim(), password)),
    register: async (fullName, email, password, confirm) =>
      persist(await api.register(fullName.trim(), email.trim(), password, confirm)),
    logout: async () => {
      try { await api.logout(); } catch {} finally {
        await clearSession().catch(() => {});
        setUser(null);
        try { await AsyncStorage.removeItem(USER_KEY); } catch {}
      }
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
