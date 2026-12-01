import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import { router, useFocusEffect } from 'expo-router';
import React, { useCallback, useState } from 'react';
import { Pressable, RefreshControl, StyleSheet, Text, useWindowDimensions, View } from 'react-native';

import { Card, FadeIn, IconCircle, IconName, Screen } from '@/components/ui';
import { colors, radius, space, type } from '@/constants/theme';
import { api, Stats } from '@/lib/api';
import { firstName, useAuth } from '@/lib/auth';

const TIPS = [
  'Do the finger test before watering: push a finger 2-3 cm into the soil. If it is still damp, wait.',
  'Water in the morning at the base of the plant, not on the leaves - wet leaves invite fungus.',
  'Remove yellow or spotted leaves early and throw them away (not in compost) to stop disease spreading.',
  'Most flowering plants need 4-6 hours of sun; most houseplants prefer bright, indirect light.',
  'Pots need drainage holes. Standing water at the roots is the #1 houseplant killer.',
];

function greeting() {
  const h = new Date().getHours();
  return h < 12 ? 'Good morning' : h < 17 ? 'Good afternoon' : 'Good evening';
}

export default function Home() {
  const { user } = useAuth();
  const { width } = useWindowDimensions();
  const [stats, setStats] = useState<Stats | null>(null);
  const [refreshing, setRefreshing] = useState(false);
  const tip = TIPS[new Date().getDate() % TIPS.length];
  const twoCol = width >= 340;

  const load = useCallback(async () => {
    if (!user) return;
    try { setStats(await api.stats(user.id)); } catch { /* dashboard still works offline */ }
  }, [user]);

  useFocusEffect(useCallback(() => { load(); }, [load]));

  const actions: { title: string; sub: string; icon: IconName; onPress: () => void; tint: string }[] = [
    { title: 'Scan Plant', sub: 'Use your camera', icon: 'camera', tint: colors.primary, onPress: () => router.push({ pathname: '/(tabs)/scan', params: { action: 'camera', t: Date.now() } }) },
    { title: 'Upload Image', sub: 'From your gallery', icon: 'images', tint: '#6A994E', onPress: () => router.push({ pathname: '/(tabs)/scan', params: { action: 'gallery', t: Date.now() } }) },
    { title: 'Plant Care Tips', sub: 'Fix common problems', icon: 'leaf', tint: '#52796F', onPress: () => router.push('/(tabs)/tips') },
    { title: 'Scan History', sub: `${stats?.totalScans ?? '–'} saved scans`, icon: 'time', tint: '#BC6C25', onPress: () => router.push('/(tabs)/history') },
  ];

  return (
    <Screen refreshControl={<RefreshControl refreshing={refreshing} tintColor={colors.primary}
      onRefresh={async () => { setRefreshing(true); await load(); setRefreshing(false); }} />}>
      <FadeIn>
        <LinearGradient colors={[colors.forest, colors.primary]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={s.hero}>
          <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <View style={{ flex: 1 }}>
              <Text style={s.heroSmall}>{greeting()}</Text>
              <Text style={s.heroTitle} accessibilityRole="header">Hello, {firstName(user)} 🌿</Text>
            </View>
            <Pressable onPress={() => router.push('/about')} style={s.gear} accessibilityRole="button" accessibilityLabel="Settings and about">
              <Ionicons name="settings-outline" size={20} color={colors.white} />
            </Pressable>
          </View>
          <Text style={s.heroText}>How are your plants today? Snap a photo of a leaf or flower and PlantCare will check it for you.</Text>
          <Pressable style={s.heroBtn} onPress={actions[0].onPress} accessibilityRole="button" accessibilityLabel="Start a plant scan">
            <Ionicons name="scan" size={18} color={colors.forest} />
            <Text style={s.heroBtnText}>Start a scan</Text>
          </Pressable>
          <Ionicons name="leaf" size={120} color="rgba(255,255,255,0.08)" style={s.heroLeaf} />
        </LinearGradient>
      </FadeIn>

      <FadeIn delay={100} style={s.statsRow}>
        {[['Scans', stats?.totalScans], ['Activities', stats?.totalActivities]].map(([label, val]) => (
          <View key={String(label)} style={s.stat}>
            <Text style={s.statNum}>{val ?? '–'}</Text>
            <Text style={type.small}>{label as string}</Text>
          </View>
        ))}
      </FadeIn>

      <Text style={[type.title, { marginTop: space.xl, marginBottom: space.md }]}>What would you like to do?</Text>
      <View style={[s.grid, !twoCol && { flexDirection: 'column' }]}>
        {actions.map((a, i) => (
          <FadeIn key={a.title} delay={150 + i * 70} style={twoCol ? s.gridItem : undefined}>
            <Card onPress={a.onPress} accessibilityLabel={a.title} style={{ minHeight: 132 }}>
              <IconCircle name={a.icon} color={colors.white} bg={a.tint} />
              <Text style={[type.subtitle, { marginTop: space.md }]}>{a.title}</Text>
              <Text style={type.small}>{a.sub}</Text>
            </Card>
          </FadeIn>
        ))}
      </View>

      <FadeIn delay={450}>
        <Card onPress={() => router.push('/about')} accessibilityLabel="About PlantCare" style={s.about}>
          <IconCircle name="information" />
          <View style={{ flex: 1 }}>
            <Text style={type.subtitle}>About PlantCare</Text>
            <Text style={type.small}>How the AI works, server settings and your account</Text>
          </View>
          <Ionicons name="chevron-forward" size={20} color={colors.textMuted} />
        </Card>
      </FadeIn>

      <FadeIn delay={520}>
        <View style={s.tip}>
          <Ionicons name="bulb" size={20} color={colors.warning} />
          <View style={{ flex: 1 }}>
            <Text style={[type.subtitle, { fontSize: 15 }]}>Tip of the day</Text>
            <Text style={[type.body, { marginTop: 2 }]}>{tip}</Text>
          </View>
        </View>
      </FadeIn>
    </Screen>
  );
}

const s = StyleSheet.create({
  hero: { borderRadius: radius.xl, padding: space.xl, overflow: 'hidden' },
  heroSmall: { color: 'rgba(255,255,255,0.75)', fontSize: 14, fontWeight: '600' },
  heroTitle: { color: colors.white, fontSize: 27, fontWeight: '900', marginTop: 2 },
  heroText: { color: 'rgba(255,255,255,0.9)', fontSize: 15, lineHeight: 22, marginTop: space.md, maxWidth: 300 },
  heroBtn: { flexDirection: 'row', alignItems: 'center', gap: 8, alignSelf: 'flex-start', backgroundColor: colors.cream, paddingHorizontal: 16, paddingVertical: 11, borderRadius: radius.pill, marginTop: space.lg },
  heroBtnText: { color: colors.forest, fontWeight: '800', fontSize: 15 },
  heroLeaf: { position: 'absolute', right: -18, bottom: -24, transform: [{ rotate: '-20deg' }] },
  gear: { width: 40, height: 40, borderRadius: 20, backgroundColor: 'rgba(255,255,255,0.16)', alignItems: 'center', justifyContent: 'center' },
  statsRow: { flexDirection: 'row', gap: space.md, marginTop: space.lg },
  stat: { flex: 1, backgroundColor: colors.white, borderRadius: radius.md, padding: space.md, alignItems: 'center', borderWidth: 1, borderColor: colors.border },
  statNum: { fontSize: 24, fontWeight: '900', color: colors.forest },
  grid: { flexDirection: 'row', flexWrap: 'wrap', gap: space.md },
  gridItem: { width: '47.8%' },
  about: { flexDirection: 'row', alignItems: 'center', gap: space.md, marginTop: space.md },
  tip: { flexDirection: 'row', gap: 12, backgroundColor: colors.warningSoft, borderRadius: radius.lg, padding: space.lg, marginTop: space.md },
});
