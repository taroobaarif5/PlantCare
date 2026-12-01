import { Ionicons } from '@expo/vector-icons';
import React, { useEffect, useState } from 'react';
import { ActivityIndicator, LayoutAnimation, Pressable, StyleSheet, Text, View } from 'react-native';

import { BulletList, Card, ErrorBanner, FadeIn, IconCircle, IconName, LangToggle, Screen } from '@/components/ui';
import { colors, space, type } from '@/constants/theme';
import { api, asList, TroubleshootItem } from '@/lib/api';

const BASICS: { icon: IconName; en: string; ur: string; bodyEn: string; bodyUr: string }[] = [
  { icon: 'water', en: 'Watering', ur: 'پانی', bodyEn: 'Water deeply, then let the top 2-3 cm of soil dry. Morning watering at the roots keeps leaves dry and fungus away.',
    bodyUr: 'اچھی طرح پانی دیں، پھر اوپر کی 2-3 سینٹی میٹر مٹی سوکھنے دیں۔ صبح جڑوں میں پانی دینے سے پتے خشک رہتے ہیں اور پھپھوندی نہیں لگتی۔' },
  { icon: 'sunny', en: 'Sunlight', ur: 'دھوپ', bodyEn: 'Vegetables and flowers: 6+ hours of sun. Houseplants: bright, indirect light away from hot afternoon glass.',
    bodyUr: 'سبزیاں اور پھول: 6 گھنٹے سے زیادہ دھوپ۔ گھریلو پودے: تیز مگر بالواسطہ روشنی، دوپہر کی گرم دھوپ سے بچائیں۔' },
  { icon: 'nutrition', en: 'Feeding', ur: 'کھاد', bodyEn: 'Add compost each season and a balanced fertilizer monthly while plants are growing. Never fertilize dry soil.',
    bodyUr: 'ہر موسم میں کمپوسٹ ڈالیں اور بڑھوتری کے دوران مہینے میں ایک بار متوازن کھاد دیں۔ خشک مٹی میں کھاد نہ ڈالیں۔' },
  { icon: 'bug', en: 'Pests', ur: 'کیڑے', bodyEn: 'Check under leaves weekly. Neem oil (5 ml + a few drops of soap per litre of water) is a safe first treatment.',
    bodyUr: 'ہر ہفتے پتوں کے نیچے دیکھیں۔ نیم کا تیل (ایک لیٹر پانی میں 5 ملی لیٹر + چند قطرے صابن) پہلا محفوظ علاج ہے۔' },
];

export default function Tips() {
  const [urdu, setUrdu] = useState(false);
  const [items, setItems] = useState<TroubleshootItem[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [open, setOpen] = useState<string | null>(null);

  async function load() {
    setError(null);
    try { setItems(await api.troubleshoot()); } catch (e: any) { setError(e?.message ?? 'Could not load tips.'); setItems([]); }
  }
  useEffect(() => {
    let alive = true;
    api.troubleshoot()
      .then((r) => { if (alive) setItems(r); })
      .catch((e: any) => { if (alive) { setError(e?.message ?? 'Could not load tips.'); setItems([]); } });
    return () => { alive = false; };
  }, []);

  const L = (en: string, ur: string) => (urdu ? ur : en);
  const right = urdu ? { textAlign: 'right' as const } : null;

  return (
    <Screen>
      <View style={s.head}>
        <View style={{ flex: 1 }}>
          <Text style={type.hero} accessibilityRole="header">{L('Care Tips', 'دیکھ بھال')}</Text>
          <Text style={[type.small, { fontSize: 15, marginTop: 4 }]}>{L('Simple habits that keep plants healthy.', 'آسان عادتیں جو پودوں کو صحت مند رکھتی ہیں۔')}</Text>
        </View>
        <LangToggle urdu={urdu} onChange={setUrdu} />
      </View>

      <View style={s.grid}>
        {BASICS.map((b, i) => (
          <FadeIn key={b.en} delay={i * 60} style={s.gridItem}>
            <Card style={{ minHeight: 170 }}>
              <IconCircle name={b.icon} size={40} />
              <Text style={[type.subtitle, { marginTop: space.sm }, right]}>{L(b.en, b.ur)}</Text>
              <Text style={[urdu ? type.urdu : type.small, urdu ? { fontSize: 15, lineHeight: 28 } : { color: colors.text }]}>{L(b.bodyEn, b.bodyUr)}</Text>
            </Card>
          </FadeIn>
        ))}
      </View>

      <Text style={[type.title, { marginTop: space.xl, marginBottom: space.md }, right]}>{L('Common problems', 'عام مسائل')}</Text>
      {error && <ErrorBanner message={error} onRetry={load} />}
      {items === null && <ActivityIndicator color={colors.primary} style={{ marginTop: space.lg }} />}
      {items?.map((t, i) => {
        const expanded = open === t.id;
        return (
          <FadeIn key={t.id} delay={i * 60}>
            <Card style={{ marginBottom: space.md }}>
              <Pressable onPress={() => { LayoutAnimation.easeInEaseOut(); setOpen(expanded ? null : t.id); }}
                accessibilityRole="button" accessibilityState={{ expanded }} style={[s.qHead, urdu && { flexDirection: 'row-reverse' }]}>
                <View style={{ flex: 1 }}>
                  <Text style={[type.subtitle, right]}>{L(t.titleEn, t.titleUr)}</Text>
                  <Text style={[type.small, right]}>{t.category}</Text>
                </View>
                <Ionicons name={expanded ? 'chevron-up' : 'chevron-down'} size={20} color={colors.textMuted} />
              </Pressable>
              {expanded && (
                <View style={{ marginTop: space.md, gap: space.md }}>
                  <Text style={urdu ? type.urdu : type.body}>{L(t.summaryEn, t.summaryUr)}</Text>
                  {[[L('Causes', 'وجوہات'), urdu ? t.causesUr : t.causesEn], [L('What to do', 'کیا کریں'), urdu ? t.remediesUr : t.remediesEn],
                    [L('Prevention', 'احتیاط'), urdu ? t.preventionUr : t.preventionEn]].map(([title, list]) => (
                    <View key={String(title)}>
                      <Text style={[type.small, { fontWeight: '800', color: colors.forest, marginBottom: 6 }, right]}>{title as string}</Text>
                      <BulletList items={asList(list as any)} urdu={urdu} />
                    </View>
                  ))}
                </View>
              )}
            </Card>
          </FadeIn>
        );
      })}
    </Screen>
  );
}

const s = StyleSheet.create({
  head: { flexDirection: 'row', alignItems: 'flex-start', gap: space.md, marginBottom: space.lg },
  grid: { flexDirection: 'row', flexWrap: 'wrap', gap: space.md },
  gridItem: { width: '47.8%', flexGrow: 1 },
  qHead: { flexDirection: 'row', alignItems: 'center', gap: space.md },
});
