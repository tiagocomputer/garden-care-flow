export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080';

export const STORAGE_KEYS = {
  token: 'gcf.token',
  refresh: 'gcf.refresh',
  user: 'gcf.user',
} as const;
