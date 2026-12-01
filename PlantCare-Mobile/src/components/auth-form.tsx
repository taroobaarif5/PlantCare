import { Ionicons } from '@expo/vector-icons';
import { router } from 'expo-router';
import React, { useState } from 'react';
import { KeyboardAvoidingView, Platform, Pressable, StyleSheet, Text, TextInput, TextInputProps, View } from 'react-native';

import { Logo } from '@/components/logo';
import { Button, ErrorBanner, FadeIn, IconName, Screen } from '@/components/ui';
import { colors, radius, space, type } from '@/constants/theme';

export function Field({ label, icon, secure, error, ...props }: TextInputProps & { label: string; icon: IconName; secure?: boolean; error?: string }) {
  const [hidden, setHidden] = useState(!!secure);
  const [focused, setFocused] = useState(false);
  return (
    <View style={{ gap: 6 }}>
      <Text style={s.label}>{label}</Text>
      <View style={[s.inputWrap, focused && { borderColor: colors.leaf }, !!error && { borderColor: colors.danger }]}>
        <Ionicons name={icon} size={19} color={focused ? colors.primary : colors.textMuted} />
        <TextInput {...props} style={s.input} placeholderTextColor="#9AA79F" secureTextEntry={hidden}
          onFocus={() => setFocused(true)} onBlur={() => setFocused(false)} accessibilityLabel={label} />
        {secure && (
          <Pressable onPress={() => setHidden(!hidden)} hitSlop={10} accessibilityRole="button" accessibilityLabel={hidden ? 'Show password' : 'Hide password'}>
            <Ionicons name={hidden ? 'eye-outline' : 'eye-off-outline'} size={20} color={colors.textMuted} />
          </Pressable>
        )}
      </View>
      {!!error && <Text style={s.fieldError}>{error}</Text>}
    </View>
  );
}

export function AuthShell({ title, subtitle, children, error, footer }: {
  title: string; subtitle: string; children: React.ReactNode; error?: string | null; footer: React.ReactNode;
}) {
  return (
    <KeyboardAvoidingView style={{ flex: 1 }} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <Screen>
        <Pressable onPress={() => (router.canGoBack() ? router.back() : router.replace('/welcome'))} style={s.back} hitSlop={10}
          accessibilityRole="button" accessibilityLabel="Back">
          <Ionicons name="chevron-back" size={22} color={colors.forest} />
        </Pressable>
        <FadeIn>
          <Logo size={60} />
          <Text style={[type.hero, { marginTop: space.lg }]}>{title}</Text>
          <Text style={[type.small, { fontSize: 15, marginTop: 6 }]}>{subtitle}</Text>
        </FadeIn>
        <FadeIn delay={120} style={{ marginTop: space.xxl, gap: space.lg }}>
          {!!error && <ErrorBanner message={error} />}
          {children}
        </FadeIn>
        <View style={{ marginTop: space.xl, alignItems: 'center' }}>{footer}</View>
      </Screen>
    </KeyboardAvoidingView>
  );
}

export { Button };

export const s = StyleSheet.create({
  back: { width: 40, height: 40, borderRadius: 20, backgroundColor: colors.white, alignItems: 'center', justifyContent: 'center', marginBottom: space.lg },
  label: { fontSize: 14, fontWeight: '700', color: colors.forest },
  inputWrap: { flexDirection: 'row', alignItems: 'center', gap: 10, backgroundColor: colors.white, borderRadius: radius.md, borderWidth: 1.5, borderColor: colors.border, paddingHorizontal: 14, minHeight: 54 },
  input: { flex: 1, fontSize: 16, color: colors.text, paddingVertical: 12 },
  fieldError: { color: colors.danger, fontSize: 13 },
  link: { color: colors.primary, fontWeight: '800' },
});
