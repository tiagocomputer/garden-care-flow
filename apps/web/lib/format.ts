import type { PlantStatus } from '@garden/types';

export function formatDate(value?: string | null): string {
  if (!value) return '—';
  const date = value.length === 10 ? new Date(`${value}T00:00:00`) : new Date(value);
  return date.toLocaleDateString('pt-BR', { day: '2-digit', month: 'short', year: 'numeric' });
}

type Tone = 'ok' | 'info' | 'warn' | 'danger' | 'muted';

function daysUntil(value: string): number {
  const target = new Date(value);
  const startOfTarget = new Date(target.getFullYear(), target.getMonth(), target.getDate());
  const now = new Date();
  const startOfToday = new Date(now.getFullYear(), now.getMonth(), now.getDate());
  return Math.round((startOfTarget.getTime() - startOfToday.getTime()) / 86_400_000);
}

export function wateringBadge(nextWateringAt?: string | null): { label: string; tone: Tone } {
  if (!nextWateringAt) return { label: 'Sem rega agendada', tone: 'muted' };
  const diff = daysUntil(nextWateringAt);
  if (diff < 0) return { label: 'Rega atrasada', tone: 'danger' };
  if (diff === 0) return { label: 'Regar hoje', tone: 'warn' };
  if (diff === 1) return { label: 'Regar amanhã', tone: 'info' };
  return { label: `Regar em ${diff} dias`, tone: 'ok' };
}

const STATUS_LABELS: Record<PlantStatus, string> = {
  SEMEADA: 'Semeada',
  GERMINANDO: 'Germinando',
  EM_CRESCIMENTO: 'Em crescimento',
  PRONTA_COLHEITA: 'Pronta p/ colheita',
  COLHIDA: 'Colhida',
  MORTA: 'Morta',
};

export function statusLabel(status: PlantStatus): string {
  return STATUS_LABELS[status] ?? status;
}
