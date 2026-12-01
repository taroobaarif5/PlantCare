import { Ionicons } from '@expo/vector-icons';
import { router, useFocusEffect } from 'expo-router';
import React, { useCallback, useState } from 'react';
import { ActivityIndicator, FlatList, RefreshControl, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { Button, Card, EmptyState, ErrorBanner, FadeIn, IconCircle } from '@/components/ui';
import { colors, space, type } from '@/constants/theme';
import { api, ScanRecord } from '@/lib/api';
import { useAuth } from '@/lib/auth';
import { formatDate, statusOf } from '@/lib/format';
import { historyCache } from '@/lib/history-cache';

export default function History() {
  const { user } = useAuth();
  const [items, setItems] = useState<ScanRecord[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [refreshing, setRefreshing] = useState(false);

  const load = useCallback(async () => {
    if (!user) return;
    setError(null);
    try {
      const list = await api.scans(user.id);
      historyCache.set(list);
      setItems(list);
    } catch (e: any) {
      setError(e?.message ?? 'Could not load history.');
      setItems((prev) => prev ?? []);
    }
  }, [user]);

  useFocusEffect(useCallback(() => { load(); }, [load]));

  return (
    <SafeAreaView style={{ flex: 1, backgroundColor: colors.cream }} edges={['top', 'left', 'right']}>
      <View style={{ paddingHorizontal: space.lg, paddingTop: space.md, paddingBottom: space.sm }}>
        <Text style={type.hero} accessibilityRole="header">Scan History</Text>
        <Text style={[type.small, { fontSize: 15, marginTop: 4 }]}>Every diagnosis is saved to your PlantCare account.</Text>
        {error && <View style={{ marginTop: space.md }}><ErrorBanner message={error} onRetry={load} /></View>}
      </View>
      {items === null ? (
        <ActivityIndicator color={colors.primary} size="large" style={{ marginTop: 60 }} />
      ) : (
        <FlatList
          data={items}
          keyExtractor={(i) => String(i.id)}
          contentContainerStyle={{ padding: space.lg, paddingTop: space.sm, gap: space.md, flexGrow: 1 }}
          refreshControl={<RefreshControl refreshing={refreshing} tintColor={colors.primary}
            onRefresh={async () => { setRefreshing(true); await load(); setRefreshing(false); }} />}
          ListEmptyComponent={!error ? (
            <EmptyState icon="time" title="No scans yet" text="Your plant diagnoses will appear here after your first scan."
              action={<Button title="Scan a plant" icon="scan" onPress={() => router.push('/(tabs)/scan')} />} />
          ) : undefined}
          renderItem={({ item, index }) => {
            const st = statusOf(item.problemEn);
            return (
              <FadeIn delay={Math.min(index, 8) * 50}>
                <Card onPress={() => router.push({ pathname: '/scan-detail/[id]', params: { id: String(item.id) } })}
                  accessibilityLabel={`${item.plantSpecies}: ${item.problemEn}`} style={s.row}>
                  <IconCircle name={st.icon} color={st.color} bg={st.bg} />
                  <View style={{ flex: 1 }}>
                    <Text style={type.subtitle} numberOfLines={1}>{item.plantSpecies}</Text>
                    <Text style={[type.small, { color: st.color, fontWeight: '700' }]} numberOfLines={1}>{item.problemEn}</Text>
                    <Text style={type.small}>{formatDate(item.scannedAt)}</Text>
                  </View>
                  <Ionicons name="chevron-forward" size={20} color={colors.textMuted} />
                </Card>
              </FadeIn>
            );
          }}
        />
      )}
    </SafeAreaView>
  );
}

const s = StyleSheet.create({ row: { flexDirection: 'row', alignItems: 'center', gap: space.md, padding: space.md } });
