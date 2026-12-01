import { Ionicons } from '@expo/vector-icons';
import React from 'react';
import {
  ActivityIndicator, Pressable, ScrollView, StyleProp, StyleSheet, Text, View, ViewStyle,
} from 'react-native';
import Animated, { FadeInDown } from 'react-native-reanimated';
import { SafeAreaView } from 'react-native-safe-area-context';

import { colors, radius, shadow, space, type } from '@/constants/theme';

export type IconName = React.ComponentProps<typeof Ionicons>['name'];

export function Screen({ children, scroll = true, refreshControl, padded = true }: {
  children: React.ReactNode; scroll?: boolean; refreshControl?: React.ReactElement<any>; padded?: boolean;
}) {
  const inner = padded ? styles.padded : undefined;
  return (
    <SafeAreaView style={styles.screen} edges={['top', 'left', 'right']}>
      {scroll ? (
        <ScrollView contentContainerStyle={[inner, { paddingBottom: 40 }]} refreshControl={refreshControl}
          keyboardShouldPersistTaps="handled" showsVerticalScrollIndicator={false}>
          {children}
        </ScrollView>
      ) : (
        <View style={[{ flex: 1 }, inner]}>{children}</View>
      )}
    </SafeAreaView>
  );
}

export function FadeIn({ children, delay = 0, style }: { children: React.ReactNode; delay?: number; style?: StyleProp<ViewStyle> }) {
  return <Animated.View entering={FadeInDown.delay(delay).duration(380)} style={style}>{children}</Animated.View>;
}

export function Card({ children, style, onPress, accessibilityLabel }: {
  children: React.ReactNode; style?: StyleProp<ViewStyle>; onPress?: () => void; accessibilityLabel?: string;
}) {
  if (!onPress) return <View style={[styles.card, style]}>{children}</View>;
  return (
    <Pressable onPress={onPress} accessibilityRole="button" accessibilityLabel={accessibilityLabel}
      style={({ pressed }) => [styles.card, style, pressed && { opacity: 0.88, transform: [{ scale: 0.985 }] }]}>
      {children}
    </Pressable>
  );
}

export function Button({ title, onPress, icon, variant = 'primary', loading, disabled, style }: {
  title: string; onPress: () => void; icon?: IconName; variant?: 'primary' | 'secondary' | 'ghost' | 'danger' | 'light';
  loading?: boolean; disabled?: boolean; style?: StyleProp<ViewStyle>;
}) {
  const v = {
    primary: { bg: colors.primary, fg: colors.white, border: colors.primary },
    secondary: { bg: colors.mintSoft, fg: colors.forest, border: colors.mintSoft },
    ghost: { bg: 'transparent', fg: colors.primary, border: colors.border },
    danger: { bg: colors.dangerSoft, fg: colors.danger, border: colors.dangerSoft },
    light: { bg: 'rgba(255,255,255,0.12)', fg: colors.white, border: 'rgba(255,255,255,0.7)' },
  }[variant];
  const off = disabled || loading;
  return (
    <Pressable onPress={onPress} disabled={off} accessibilityRole="button" accessibilityLabel={title}
      style={({ pressed }) => [styles.button, { backgroundColor: v.bg, borderColor: v.border, opacity: off ? 0.6 : pressed ? 0.85 : 1 }, style]}>
      {loading ? <ActivityIndicator color={v.fg} /> : (
        <>
          {icon && <Ionicons name={icon} size={19} color={v.fg} style={{ marginRight: 8 }} />}
          <Text style={[styles.buttonText, { color: v.fg }]}>{title}</Text>
        </>
      )}
    </Pressable>
  );
}

export function Badge({ label, tone = 'green', icon }: { label: string; tone?: 'green' | 'red' | 'amber' | 'blue' | 'grey'; icon?: IconName }) {
  const t = {
    green: [colors.mintSoft, colors.forest], red: [colors.dangerSoft, colors.danger], amber: [colors.warningSoft, colors.warning],
    blue: [colors.infoSoft, colors.info], grey: [colors.creamDeep, colors.textMuted],
  }[tone];
  return (
    <View style={[styles.badge, { backgroundColor: t[0] }]}>
      {icon && <Ionicons name={icon} size={13} color={t[1]} style={{ marginRight: 4 }} />}
      <Text style={[styles.badgeText, { color: t[1] }]}>{label}</Text>
    </View>
  );
}

export function IconCircle({ name, size = 44, color = colors.primary, bg = colors.mintSoft }: { name: IconName; size?: number; color?: string; bg?: string }) {
  return (
    <View style={{ width: size, height: size, borderRadius: size / 2, backgroundColor: bg, alignItems: 'center', justifyContent: 'center' }}>
      <Ionicons name={name} size={size * 0.5} color={color} />
    </View>
  );
}

export function ErrorBanner({ message, onRetry }: { message: string; onRetry?: () => void }) {
  return (
    <View style={styles.error} accessibilityRole="alert">
      <Ionicons name="alert-circle" size={20} color={colors.danger} />
      <Text style={styles.errorText}>{message}</Text>
      {onRetry && <Text style={styles.retry} onPress={onRetry} accessibilityRole="button">Retry</Text>}
    </View>
  );
}

export function EmptyState({ icon, title, text, action }: { icon: IconName; title: string; text: string; action?: React.ReactNode }) {
  return (
    <View style={styles.empty}>
      <IconCircle name={icon} size={72} />
      <Text style={[type.subtitle, { marginTop: space.lg, textAlign: 'center' }]}>{title}</Text>
      <Text style={[type.small, { textAlign: 'center', marginTop: 6, maxWidth: 280 }]}>{text}</Text>
      {action && <View style={{ marginTop: space.lg, alignSelf: 'stretch' }}>{action}</View>}
    </View>
  );
}

export function LangToggle({ urdu, onChange }: { urdu: boolean; onChange: (u: boolean) => void }) {
  return (
    <View style={styles.toggle} accessibilityRole="tablist">
      {[['English', false], ['اردو', true]].map(([label, val]) => (
        <Pressable key={String(label)} onPress={() => onChange(val as boolean)} accessibilityRole="tab"
          accessibilityState={{ selected: urdu === val }} style={[styles.toggleItem, urdu === val && styles.toggleActive]}>
          <Text style={[styles.toggleText, urdu === val && { color: colors.white }]}>{label as string}</Text>
        </Pressable>
      ))}
    </View>
  );
}

export function BulletList({ items, urdu }: { items: string[]; urdu?: boolean }) {
  return (
    <View style={{ gap: 8 }}>
      {items.map((t, i) => (
        <View key={i} style={{ flexDirection: urdu ? 'row-reverse' : 'row', gap: 8 }}>
          <View style={styles.dot} />
          <Text style={[urdu ? type.urdu : type.body, { flex: 1 }]}>{t}</Text>
        </View>
      ))}
    </View>
  );
}

export const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.cream },
  padded: { paddingHorizontal: space.lg, paddingTop: space.md },
  card: { backgroundColor: colors.white, borderRadius: radius.lg, padding: space.lg, ...shadow },
  button: { minHeight: 52, borderRadius: radius.md, borderWidth: 1, paddingHorizontal: space.lg, flexDirection: 'row', alignItems: 'center', justifyContent: 'center' },
  buttonText: { fontSize: 16, fontWeight: '700' },
  badge: { flexDirection: 'row', alignItems: 'center', alignSelf: 'flex-start', paddingHorizontal: 10, paddingVertical: 5, borderRadius: radius.pill },
  badgeText: { fontSize: 12, fontWeight: '700' },
  error: { flexDirection: 'row', alignItems: 'center', gap: 10, backgroundColor: colors.dangerSoft, borderRadius: radius.md, padding: space.md },
  errorText: { flex: 1, color: colors.danger, fontSize: 14, lineHeight: 20 },
  retry: { color: colors.danger, fontWeight: '800', paddingHorizontal: 6 },
  empty: { alignItems: 'center', paddingVertical: 48, paddingHorizontal: space.xl },
  toggle: { flexDirection: 'row', backgroundColor: colors.creamDeep, borderRadius: radius.pill, padding: 4 },
  toggleItem: { paddingHorizontal: 16, paddingVertical: 7, borderRadius: radius.pill },
  toggleActive: { backgroundColor: colors.primary },
  toggleText: { fontWeight: '700', color: colors.forest, fontSize: 14 },
  dot: { width: 7, height: 7, borderRadius: 4, backgroundColor: colors.leaf, marginTop: 9 },
});
