import type { Ionicons } from '@expo/vector-icons';
import type React from 'react';

import { colors } from '@/constants/theme';

export function statusOf(problemEn: string): { label: string; color: string; bg: string; icon: React.ComponentProps<typeof Ionicons>['name'] } {
  const p = (problemEn || '').toLowerCase();
  if (p.startsWith('healthy')) return { label: 'Healthy', color: colors.primary, bg: colors.mintSoft, icon: 'checkmark-circle' };
  if (p.includes('uncertain') || p.includes('blurry')) return { label: 'Uncertain', color: colors.textMuted, bg: colors.creamDeep, icon: 'help-circle' };
  if (p.startsWith('possible')) return { label: 'Possible problem', color: colors.warning, bg: colors.warningSoft, icon: 'alert-circle' };
  return { label: 'Problem found', color: colors.danger, bg: colors.dangerSoft, icon: 'warning' };
}

/** Backend timestamps are UTC "yyyy-MM-dd HH:mm:ss"; show them in the phone's local time. */
export function formatDate(s: string) {
  const d = new Date(s.replace(' ', 'T') + (s.endsWith('Z') ? '' : 'Z'));
  return isNaN(d.getTime()) ? s : d.toLocaleString(undefined, { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}
