import { createApiClient, type ApiClient } from '@garden/api-client';
import type { AuthResponse, LoginRequest, RegisterRequest, UserResponse } from '@garden/types';
import * as SecureStore from 'expo-secure-store';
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
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const tokenRef = useRef<string | null>(null);

  const logout = useCallback(async () => {
    tokenRef.current = null;
    setUser(null);
    await Promise.all([
      SecureStore.deleteItemAsync(STORAGE_KEYS.token),
      SecureStore.deleteItemAsync(STORAGE_KEYS.refresh),
      SecureStore.deleteItemAsync(STORAGE_KEYS.user),
    ]);
  }, []);

  const api = useMemo(
    () =>
      createApiClient({
        baseUrl: API_URL,
        getToken: () => tokenRef.current,
        onUnauthorized: () => {
          void logout();
        },
      }),
    [logout],
  );

  useEffect(() => {
    (async () => {
      try {
        const [token, rawUser] = await Promise.all([
          SecureStore.getItemAsync(STORAGE_KEYS.token),
          SecureStore.getItemAsync(STORAGE_KEYS.user),
        ]);
        if (token && rawUser) {
          tokenRef.current = token;
          setUser(JSON.parse(rawUser) as UserResponse);
        }
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const persist = useCallback(async (res: AuthResponse) => {
    tokenRef.current = res.accessToken;
    setUser(res.user);
    await Promise.all([
      SecureStore.setItemAsync(STORAGE_KEYS.token, res.accessToken),
      SecureStore.setItemAsync(STORAGE_KEYS.refresh, res.refreshToken),
      SecureStore.setItemAsync(STORAGE_KEYS.user, JSON.stringify(res.user)),
    ]);
  }, []);

  const login = useCallback(
    async (data: LoginRequest) => {
      await persist(await api.auth.login(data));
    },
    [api, persist],
  );

  const register = useCallback(
    async (data: RegisterRequest) => {
      await persist(await api.auth.register(data));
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
