import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import { router } from 'expo-router';
import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { Logo } from '@/components/logo';
import { Button, FadeIn } from '@/components/ui';
import { colors, space } from '@/constants/theme';

const FEATURES: { icon: React.ComponentProps<typeof Ionicons>['name']; text: string }[] = [
  { icon: 'scan', text: 'Identify plants & flowers from a photo' },
  { icon: 'medkit', text: 'Detect leaf diseases with on-PC AI' },
  { icon: 'language', text: 'Advice in English and Urdu' },
];

export default function Welcome() {
  return (
    <LinearGradient colors={[colors.forest, colors.primary, colors.leaf]} style={{ flex: 1 }} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }}>
      <SafeAreaView style={{ flex: 1, padding: space.xl, justifyContent: 'space-between' }}>
        <FadeIn style={{ marginTop: 48 }}>
          <Logo size={84} framed />
          <Text style={s.brand}>PlantCare</Text>
          <Text style={s.tag}>Your pocket plant doctor. Scan a leaf or flower and get a clear diagnosis with care tips.</Text>
          <View style={{ marginTop: space.xxl, gap: 14 }}>
            {FEATURES.map((f, i) => (
              <FadeIn key={f.text} delay={150 + i * 120} style={s.feature}>
                <View style={s.featureIcon}><Ionicons name={f.icon} size={18} color={colors.white} /></View>
                <Text style={s.featureText}>{f.text}</Text>
              </FadeIn>
            ))}
          </View>
        </FadeIn>
        <FadeIn delay={500} style={{ gap: space.md }}>
          <Button title="Create an account" icon="person-add" onPress={() => router.push('/(auth)/signup')}
            style={{ backgroundColor: colors.cream, borderColor: colors.cream }} variant="secondary" />
          <Button title="I already have an account" icon="log-in-outline" onPress={() => router.push('/(auth)/login')} variant="light" />
          <Text style={[s.footnote, { textDecorationLine: 'underline' }]} onPress={() => router.push('/server')} accessibilityRole="button">Server settings</Text>
          <Text style={s.footnote}>ہرا بھرا رکھیں — Keep it green</Text>
        </FadeIn>
      </SafeAreaView>
    </LinearGradient>
  );
}

const s = StyleSheet.create({
  brand: { fontSize: 40, fontWeight: '900', color: colors.white, marginTop: space.lg, letterSpacing: -1 },
  tag: { fontSize: 17, color: 'rgba(255,255,255,0.88)', marginTop: space.sm, lineHeight: 25 },
  feature: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  featureIcon: { width: 34, height: 34, borderRadius: 17, backgroundColor: 'rgba(255,255,255,0.18)', alignItems: 'center', justifyContent: 'center' },
  featureText: { color: colors.white, fontSize: 15, fontWeight: '600', flex: 1 },
  footnote: { textAlign: 'center', color: 'rgba(255,255,255,0.7)', fontSize: 13, marginTop: 4 },
});
