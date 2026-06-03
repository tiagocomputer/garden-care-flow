import type { ReactNode } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import type { Tone } from '../lib/format';

export const colors = {
  green900: '#14532d',
  green700: '#15803d',
  green600: '#16a34a',
  green100: '#dcfce7',
  amber600: '#d97706',
  amber100: '#fef3c7',
  red600: '#dc2626',
  red100: '#fee2e2',
  blue600: '#2563eb',
  blue100: '#dbeafe',
  slate900: '#0f172a',
  slate600: '#475569',
  slate400: '#94a3b8',
  slate200: '#e2e8f0',
  slate100: '#f1f5f9',
  slate50: '#f8fafc',
  white: '#ffffff',
};

const TONE_STYLES: Record<Tone, { bg: string; fg: string }> = {
  ok: { bg: colors.green100, fg: colors.green900 },
  info: { bg: colors.blue100, fg: colors.blue600 },
  warn: { bg: colors.amber100, fg: colors.amber600 },
  danger: { bg: colors.red100, fg: colors.red600 },
  muted: { bg: colors.slate100, fg: colors.slate600 },
};

export function Badge({ label, tone }: { label: string; tone: Tone }) {
  const style = TONE_STYLES[tone];
  return (
    <View style={[styles.badge, { backgroundColor: style.bg }]}>
      <Text style={[styles.badgeText, { color: style.fg }]}>{label}</Text>
    </View>
  );
}

export function Card({ children }: { children: ReactNode }) {
  return <View style={styles.card}>{children}</View>;
}

const styles = StyleSheet.create({
  badge: {
    alignSelf: 'flex-start',
    paddingHorizontal: 10,
    paddingVertical: 3,
    borderRadius: 999,
  },
  badgeText: {
    fontSize: 12,
    fontWeight: '700',
  },
  card: {
    backgroundColor: colors.white,
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
    borderWidth: 1,
    borderColor: colors.slate200,
  },
});
