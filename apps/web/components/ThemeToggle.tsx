'use client';

import { useI18n } from '@/lib/i18n';
import { useTheme } from '@/lib/theme';

export function ThemeToggle() {
  const { theme, toggle } = useTheme();
  const { t } = useI18n();
  const isDark = theme === 'dark';
  return (
    <button
      type="button"
      className="icon-btn"
      onClick={toggle}
      aria-label={`${t.preferences.theme}: ${isDark ? t.preferences.dark : t.preferences.light}`}
      title={isDark ? t.preferences.light : t.preferences.dark}
    >
      <span aria-hidden style={{ fontSize: 16 }}>{isDark ? '☀️' : '🌙'}</span>
    </button>
  );
}
