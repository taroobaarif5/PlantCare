import { Ionicons } from '@expo/vector-icons';
import { router, useLocalSearchParams } from 'expo-router';
import React, { useState } from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';

import { BulletList, Button, Card, EmptyState, FadeIn, LangToggle, Screen } from '@/components/ui';
import { colors, radius, space, type } from '@/constants/theme';
import { asList } from '@/lib/api';
import { formatDate, statusOf } from '@/lib/format';
import { historyCache } from '@/lib/history-cache';

export default function ScanDetail() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const item = historyCache.find(Number(id));
  const [urdu, setUrdu] = useState(false);

  if (!item) {
    return (
      <Screen>
        <EmptyState icon="document" title="Scan not found" text="Open it again from your scan history."
          action={<Button title="Back to history" icon="time" onPress={() => router.replace('/(tabs)/history')} />} />
      </Screen>
    );
  }
  const st = statusOf(item.problemEn);
  const txt = urdu ? type.urdu : type.body;
  return (
    <Screen>
      <View style={s.top}>
        <Pressable onPress={() => (router.canGoBack() ? router.back() : router.replace('/(tabs)/history'))} style={s.back}
          accessibilityRole="button" accessibilityLabel="Back"><Ionicons name="chevron-back" size={22} color={colors.forest} /></Pressable>
        <LangToggle urdu={urdu} onChange={setUrdu} />
      </View>
      <FadeIn>
        <View style={[s.hero, { backgroundColor: st.bg }]}>
          <Ionicons name={st.icon} size={34} color={st.color} />
          <Text style={[type.title, { marginTop: space.sm }]}>{item.plantSpecies}</Text>
          <Text style={[urdu ? type.urdu : type.subtitle, { color: st.color }]}>{urdu ? item.problemUr : item.problemEn}</Text>
          <Text style={[type.small, { marginTop: 6 }]}>{formatDate(item.scannedAt)}</Text>
        </View>
      </FadeIn>
      <FadeIn delay={80}>
        <Card style={{ marginTop: space.md }}>
          <Text style={[type.subtitle, { marginBottom: space.sm }, urdu && { textAlign: 'right' }]}>{urdu ? 'تشخیص' : 'Diagnosis'}</Text>
          <BulletList items={asList(urdu ? item.diagnosisUr : item.diagnosisEn)} urdu={urdu} />
        </Card>
      </FadeIn>
      <FadeIn delay={140}>
        <Card style={{ marginTop: space.md }}>
          <Text style={[type.subtitle, { marginBottom: space.sm }, urdu && { textAlign: 'right' }]}>{urdu ? 'علاج اور نسخے' : 'Treatment & remedies'}</Text>
          {asList(urdu ? item.remedyUr : item.remedyEn).length
            ? <BulletList items={asList(urdu ? item.remedyUr : item.remedyEn)} urdu={urdu} />
            : <Text style={txt}>{urdu ? 'کوئی علاج درکار نہیں۔' : 'No treatment needed.'}</Text>}
        </Card>
      </FadeIn>
    </Screen>
  );
}

const s = StyleSheet.create({
  top: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: space.md },
  back: { width: 40, height: 40, borderRadius: 20, backgroundColor: colors.white, alignItems: 'center', justifyContent: 'center' },
  hero: { borderRadius: radius.lg, padding: space.xl },
});
