// Session state is kept in memory. Reauthenticate after app process restart.
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';

import { api, User, clearSession, onSessionExpired } from './api';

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
    // Older builds stored a user profile without a valid session. Do not restore it.
    AsyncStorage.removeItem(USER_KEY).catch(() => {}).finally(() => setReady(true));
    return () => onSessionExpired(null);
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
        clearSession();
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
