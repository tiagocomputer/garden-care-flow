// Defina EXPO_PUBLIC_API_URL no .env. Em emulador Android use http://10.0.2.2:8080.
export const API_URL = process.env.EXPO_PUBLIC_API_URL ?? 'http://localhost:8080';

export const STORAGE_KEYS = {
  token: 'gcf.token',
  refresh: 'gcf.refresh',
  user: 'gcf.user',
} as const;
