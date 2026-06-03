'use client';

import { createApiClient, type ApiClient } from '@garden/api-client';
import type { AuthResponse, LoginRequest, RegisterRequest, UserResponse } from '@garden/types';
import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
  type ReactNode,
} from 'react';
import { API_URL, STORAGE_KEYS } from './config';

interface AuthContextValue {
  user: UserResponse | null;
  loading: boolean;
  api: ApiClient;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const tokenRef = useRef<string | null>(null);

  const logout = useCallback(() => {
    tokenRef.current = null;
    setUser(null);
    if (typeof window !== 'undefined') {
      localStorage.removeItem(STORAGE_KEYS.token);
      localStorage.removeItem(STORAGE_KEYS.refresh);
      localStorage.removeItem(STORAGE_KEYS.user);
    }
  }, []);

  // Cliente estável: lê o token sempre do ref (sempre atualizado).
  const api = useMemo(
    () =>
      createApiClient({
        baseUrl: API_URL,
        getToken: () => tokenRef.current,
        onUnauthorized: () => logout(),
      }),
    [logout],
  );

  // Restaura sessão do localStorage no primeiro render.
  useEffect(() => {
    const token = localStorage.getItem(STORAGE_KEYS.token);
    const rawUser = localStorage.getItem(STORAGE_KEYS.user);
    if (token && rawUser) {
      tokenRef.current = token;
      try {
        setUser(JSON.parse(rawUser) as UserResponse);
      } catch {
        logout();
      }
    }
    setLoading(false);
  }, [logout]);

  const persist = useCallback((res: AuthResponse) => {
    tokenRef.current = res.accessToken;
    setUser(res.user);
    localStorage.setItem(STORAGE_KEYS.token, res.accessToken);
    localStorage.setItem(STORAGE_KEYS.refresh, res.refreshToken);
    localStorage.setItem(STORAGE_KEYS.user, JSON.stringify(res.user));
  }, []);

  const login = useCallback(
    async (data: LoginRequest) => {
      persist(await api.auth.login(data));
    },
    [api, persist],
  );

  const register = useCallback(
    async (data: RegisterRequest) => {
      persist(await api.auth.register(data));
    },
    [api, persist],
  );

  const value: AuthContextValue = { user, loading, api, login, register, logout };
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth deve ser usado dentro de <AuthProvider>');
  }
  return ctx;
}
