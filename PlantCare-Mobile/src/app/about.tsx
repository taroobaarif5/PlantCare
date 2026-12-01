import { Ionicons } from '@expo/vector-icons';
import Constants from 'expo-constants';
import { router } from 'expo-router';
import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';

import { Logo } from '@/components/logo';
import { ServerSettingsCard } from '@/components/server-settings';
import { Button, Card, FadeIn, IconCircle, Screen } from '@/components/ui';
import { colors, space, type } from '@/constants/theme';
import { useAuth } from '@/lib/auth';

export default function About() {
  const { user, logout } = useAuth();
  return (
    <Screen>
      <Pressable onPress={() => (router.canGoBack() ? router.back() : router.replace('/(tabs)'))} style={s.back}
        accessibilityRole="button" accessibilityLabel="Back"><Ionicons name="chevron-back" size={22} color={colors.forest} /></Pressable>

      <FadeIn style={{ alignItems: 'center', marginBottom: space.lg }}>
        <Logo size={84} />
        <Text style={[type.hero, { marginTop: space.md }]}>PlantCare</Text>
        <Text style={type.small}>Version {Constants.expoConfig?.version ?? '1.0.0'} · Your pocket plant doctor</Text>
      </FadeIn>

      <FadeIn delay={60}>
        <Card>
          <Text style={type.subtitle}>How PlantCare works</Text>
          {[
            ['camera', 'Your photo is resized on the phone and sent to the PlantCare server on your PC.'],
            ['hardware-chip', 'A MobileNetV2 model trained on the PlantVillage (Kaggle) dataset diagnoses 38 crop diseases.'],
            ['eye', 'OpenAI CLIP identifies other plants and flowers and gives a visual health estimate (marked "not confirmed").'],
            ['server', 'Results and history are saved in the PlantCare SQLite database - no paid cloud AI.'],
          ].map(([icon, text]) => (
            <View key={text} style={s.row}>
              <Ionicons name={icon as any} size={18} color={colors.leaf} />
              <Text style={[type.small, { flex: 1, color: colors.text }]}>{text}</Text>
            </View>
          ))}
          <Text style={[type.small, { marginTop: space.md }]}>Photos only show visible symptoms; root and soil problems cannot be detected. For valuable crops, confirm with an agriculture expert.</Text>
        </Card>
      </FadeIn>

      <FadeIn delay={120}>
        <View style={{ marginTop: space.md }}><ServerSettingsCard /></View>
      </FadeIn>

      <FadeIn delay={180}>
        <Card style={[s.account, { marginTop: space.md }]}>
          <IconCircle name="person" />
          <View style={{ flex: 1 }}>
            <Text style={type.subtitle}>{user?.fullName}</Text>
            <Text style={type.small}>{user?.email}</Text>
          </View>
        </Card>
        <Button title="Log out" icon="log-out-outline" variant="danger" style={{ marginTop: space.md }}
          onPress={async () => { await logout(); router.replace('/welcome'); }} />
      </FadeIn>
    </Screen>
  );
}

const s = StyleSheet.create({
  back: { width: 40, height: 40, borderRadius: 20, backgroundColor: colors.white, alignItems: 'center', justifyContent: 'center' },
  row: { flexDirection: 'row', gap: 10, marginTop: 10, alignItems: 'flex-start' },
  account: { flexDirection: 'row', alignItems: 'center', gap: space.md },
});
