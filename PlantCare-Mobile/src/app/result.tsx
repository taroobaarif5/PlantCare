import { Ionicons } from '@expo/vector-icons';
import { Image } from 'expo-image';
import { router } from 'expo-router';
import React, { useState } from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';

import { Badge, BulletList, Button, Card, EmptyState, FadeIn, IconCircle, IconName, LangToggle, Screen } from '@/components/ui';
import { colors, radius, space, type } from '@/constants/theme';
import type { Diagnosis } from '@/lib/api';
import { scanStore } from '@/lib/scan-store';

const STATUS: Record<Diagnosis['healthStatus'], { en: string; ur: string; tone: 'green' | 'red' | 'amber' | 'grey' | 'blue'; icon: IconName; color: string; bg: string }> = {
  healthy: { en: 'Healthy', ur: 'صحت مند', tone: 'green', icon: 'checkmark-circle', color: colors.primary, bg: colors.mintSoft },
  diseased: { en: 'Diseased', ur: 'بیمار', tone: 'red', icon: 'warning', color: colors.danger, bg: colors.dangerSoft },
  possibly_diseased: { en: 'Possibly diseased', ur: 'ممکنہ طور پر بیمار', tone: 'amber', icon: 'alert-circle', color: colors.warning, bg: colors.warningSoft },
  physical_damage: { en: 'Visible damage', ur: 'ظاہری نقصان', tone: 'amber', icon: 'bandage', color: colors.warning, bg: colors.warningSoft },
  uncertain: { en: 'Uncertain', ur: 'غیر یقینی', tone: 'grey', icon: 'help-circle', color: colors.textMuted, bg: colors.creamDeep },
  unsupported: { en: 'Not a plant', ur: 'پودا نہیں', tone: 'grey', icon: 'close-circle', color: colors.textMuted, bg: colors.creamDeep },
};

function Section({ icon, title, children, tint = colors.primary, urdu }: { icon: IconName; title: string; children: React.ReactNode; tint?: string; urdu?: boolean }) {
  return (
    <FadeIn>
      <Card style={{ marginTop: space.md }}>
        <View style={[s.secHead, urdu && { flexDirection: 'row-reverse' }]}>
          <Ionicons name={icon} size={20} color={tint} />
          <Text style={[type.subtitle, urdu && { fontSize: 18 }]}>{title}</Text>
        </View>
        {children}
      </Card>
    </FadeIn>
  );
}

export default function Result() {
  const latest = scanStore.get();
  const [urdu, setUrdu] = useState(false);

  if (!latest) {
    return (
      <Screen>
        <EmptyState icon="scan" title="No diagnosis yet" text="Scan or upload a plant photo to see its diagnosis here."
          action={<Button title="Go to scanner" icon="scan" onPress={() => router.replace('/(tabs)/scan')} />} />
      </Screen>
    );
  }
  const d = latest.diagnosis;
  const st = STATUS[d.healthStatus] ?? STATUS.uncertain;
  const L = (en: string, ur: string) => (urdu ? ur : en);
  const pick = (en: string[] = [], ur: string[] = []) => (urdu ? ur : en);
  const txt = urdu ? type.urdu : type.body;
  const pct = (v: number | null | undefined) => typeof v === 'number' && Number.isFinite(v) ? `${Math.round(v * 100)}%` : L('Unavailable', 'دستیاب نہیں');
  const isPlant = d.healthStatus !== 'unsupported';
  const isGemini = d.modelEngine === 'gemini';
  const uncertainId = d.speciesValidated === false || /^(unidentified|unknown|uncertain|not a plant)/i.test(d.plantNameEn);
  const identification = isGemini ? (uncertainId ? L('Identification uncertain', 'شناخت غیر یقینی') : `${L('Identified', 'شناخت')} ${pct(d.speciesConfidence)} (${L('AI estimate', 'اندازہ')})`) : `${L('identified', 'شناخت')} ${pct(d.speciesConfidence)}`;

  return (
    <Screen>
      <View style={s.topBar}>
        <Pressable onPress={() => (router.canGoBack() ? router.back() : router.replace('/(tabs)/scan'))} style={s.back}
          accessibilityRole="button" accessibilityLabel="Back"><Ionicons name="chevron-back" size={22} color={colors.forest} /></Pressable>
        <LangToggle urdu={urdu} onChange={setUrdu} />
      </View>

      <FadeIn>
        <View style={s.imageWrap}>
          <Image source={{ uri: latest.imageUri }} style={s.image} contentFit="cover" accessibilityLabel="Scanned plant photo" />
        </View>
      </FadeIn>

      {/* Identification */}
      <FadeIn delay={80}>
        <Card style={{ marginTop: -36, marginHorizontal: space.sm }}>
          <View style={{ flexDirection: urdu ? 'row-reverse' : 'row', alignItems: 'center', gap: space.md }}>
            <IconCircle name={isPlant ? (d.category === 'Flower' ? 'flower' : 'leaf') : 'close'} />
            <View style={{ flex: 1 }}>
              <Text style={[type.title, urdu && { textAlign: 'right' }]}>{L(d.plantNameEn, d.plantNameUr)}</Text>
              {!!d.scientificName && <Text style={[type.small, { fontStyle: 'italic' }, urdu && { textAlign: 'right' }]}>{d.scientificName}</Text>}
              {isPlant && <Text style={[type.small, urdu && { textAlign: 'right' }]}>{L(d.category, d.categoryUr || d.category)} · {identification}</Text>}
            </View>
          </View>
          {d.plantNameEn.startsWith('Unidentified') && d.alternatives?.length > 0 && (
            <Text style={[type.small, { marginTop: space.sm }, urdu && { textAlign: 'right' }]}>
              {L('Possible matches (not confirmed): ', 'ممکنہ مماثلت (غیر یقینی): ')}
              {d.alternatives.map((a) => `${L(a.nameEn, a.nameUr)} ${pct(a.probability)}`).join(', ')}
            </Text>
          )}
        </Card>
      </FadeIn>

      {/* Health status */}
      <FadeIn delay={140}>
        <View style={[s.status, { backgroundColor: st.bg }, urdu && { flexDirection: 'row-reverse' }]}>
          <Ionicons name={st.icon} size={34} color={st.color} />
          <View style={{ flex: 1 }}>
            <Text style={[type.small, { color: st.color, fontWeight: '800' }, urdu && { textAlign: 'right' }]}>{L(st.en, st.ur).toUpperCase()}</Text>
            <Text style={[type.subtitle, { fontSize: 18 }, urdu && { textAlign: 'right' }]}>{isGemini && d.healthStatus === 'healthy' ? L('No visible disease detected', 'کوئی ظاہری بیماری نہیں ملی') : L(d.diseaseNameEn || '', d.diseaseNameUr || '')}</Text>
            <View style={{ flexDirection: urdu ? 'row-reverse' : 'row', gap: 6, marginTop: 8, flexWrap: 'wrap' }}>
              <Badge label={isGemini ? `${L('Confidence', 'اعتماد')} ${pct(d.confidence)}${d.confidence == null ? '' : ` · ${urdu ? ({ high: 'زیادہ', medium: 'درمیانہ', low: 'کم' }[d.confidenceLevel] ?? d.confidenceLevel) : d.confidenceLevel}`} (${L('AI estimate', 'اندازہ')})` : `${L('Confidence', 'اعتماد')} ${pct(d.confidence)} · ${urdu ? ({ high: 'زیادہ', medium: 'درمیانہ', low: 'کم' }[d.confidenceLevel] ?? d.confidenceLevel) : d.confidenceLevel}`} tone={st.tone === 'green' ? 'green' : 'grey'} icon="analytics" />
              {d.diagnosisType === 'trained_model' && <Badge label={L('Trained disease model', 'تربیت یافتہ ماڈل')} tone="blue" icon="ribbon" />}
              {d.diagnosisType === 'visual_estimate' && <Badge label={L('Visual estimate - not confirmed', 'ظاہری اندازہ - تصدیق شدہ نہیں')} tone="amber" icon="eye" />}
            </View>
          </View>
        </View>
      </FadeIn>

      {/* Problem description (+ always-visible Urdu explanation in English mode) */}
      <Section icon="document-text" title={L('What we found', 'تشخیص کی وضاحت')} urdu={urdu}>
        {/* The backend builds the explanation from the first symptoms - only show it when it adds something */}
        {!(pick(d.symptomsEn, d.symptomsUr)[0] && L(d.explanationEn, d.explanationUr).startsWith(pick(d.symptomsEn, d.symptomsUr)[0])) && (
          <Text style={[txt, { marginBottom: space.sm }]}>{L(d.explanationEn, d.explanationUr)}</Text>
        )}
        <BulletList items={pick(d.symptomsEn, d.symptomsUr)} urdu={urdu} />
      </Section>
      {!urdu && isPlant && (
        <Section icon="language" title="اردو وضاحت (Urdu explanation)" urdu>
          <Text style={type.urdu}>{d.diseaseNameUr}</Text>
          <Text style={[type.urdu, { marginTop: 4 }]}>{d.explanationUr}</Text>
        </Section>
      )}

      {pick(d.causesEn, d.causesUr).length > 0 && (
        <Section icon="git-branch" title={L('Possible causes', 'ممکنہ وجوہات')} tint={colors.warning} urdu={urdu}>
          <BulletList items={pick(d.causesEn, d.causesUr)} urdu={urdu} />
        </Section>
      )}
      {pick(d.treatmentEn, d.treatmentUr).length > 0 && (
        <Section icon="medkit" title={L('Treatment', 'علاج')} urdu={urdu}>
          <BulletList items={pick(d.treatmentEn, d.treatmentUr)} urdu={urdu} />
        </Section>
      )}
      {pick(d.homeRemediesEn, d.homeRemediesUr).length > 0 && (
        <Section icon="home" title={L('Home remedies', 'گھریلو نسخے')} tint="#6A994E" urdu={urdu}>
          <BulletList items={pick(d.homeRemediesEn, d.homeRemediesUr)} urdu={urdu} />
        </Section>
      )}
      {pick(d.medicinesEn, d.medicinesUr).length > 0 && (
        <Section icon="flask" title={L('Medicine suggestions', 'دوا کی تجاویز')} tint={colors.info} urdu={urdu}>
          <BulletList items={pick(d.medicinesEn, d.medicinesUr)} urdu={urdu} />
          <Text style={[type.small, { marginTop: space.sm }, urdu && { textAlign: 'right' }]}>
            {L('Always follow the product label and test on one leaf first.', 'ہمیشہ دوا کے لیبل پر عمل کریں اور پہلے ایک پتے پر آزمائیں۔')}
          </Text>
        </Section>
      )}

      {isPlant && (
        <Section icon="water" title={L('Care guide', 'دیکھ بھال')} tint={colors.info} urdu={urdu}>
          {([
            ['water', L('Watering', 'پانی'), L(d.care.wateringEn, d.care.wateringUr)],
            ['sunny', L('Sunlight', 'دھوپ'), L(d.care.sunlightEn, d.care.sunlightUr)],
            ['leaf', L('General care', 'عمومی دیکھ بھال'), L(d.care.generalEn, d.care.generalUr)],
          ] as const).map(([icon, label, value]) => (
            <View key={icon} style={[s.careRow, urdu && { flexDirection: 'row-reverse' }]}>
              <View style={s.careIcon}><Ionicons name={icon} size={18} color={colors.primary} /></View>
              <View style={{ flex: 1 }}>
                <Text style={[type.small, { fontWeight: '800', color: colors.forest }, urdu && { textAlign: 'right' }]}>{label}</Text>
                <Text style={txt}>{value}</Text>
              </View>
            </View>
          ))}
        </Section>
      )}

      {pick(d.preventionEn, d.preventionUr).length > 0 && (
        <Section icon="shield-checkmark" title={L('Prevention', 'احتیاطی تدابیر')} urdu={urdu}>
          <BulletList items={pick(d.preventionEn, d.preventionUr)} urdu={urdu} />
        </Section>
      )}

      <FadeIn>
        <View style={s.note}>
          <Ionicons name="information-circle" size={18} color={colors.textMuted} />
          <Text style={[type.small, { flex: 1 }, urdu && { textAlign: 'right' }]}>{L(d.confidenceNoteEn, d.confidenceNoteUr)}</Text>
        </View>
      </FadeIn>

      <View style={{ flexDirection: 'row', gap: space.md, marginTop: space.lg }}>
        <Button title={L('Scan again', 'دوبارہ اسکین')} icon="scan" onPress={() => router.replace('/(tabs)/scan')} style={{ flex: 1 }} />
        <Button title={L('History', 'ہسٹری')} icon="time" variant="secondary" onPress={() => router.replace('/(tabs)/history')} style={{ flex: 1 }} />
      </View>
    </Screen>
  );
}

const s = StyleSheet.create({
  topBar: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: space.md },
  back: { width: 40, height: 40, borderRadius: 20, backgroundColor: colors.white, alignItems: 'center', justifyContent: 'center' },
  imageWrap: { borderRadius: radius.xl, overflow: 'hidden', backgroundColor: colors.creamDeep },
  image: { width: '100%', aspectRatio: 16 / 11 },
  status: { flexDirection: 'row', gap: space.md, padding: space.lg, borderRadius: radius.lg, marginTop: space.md, alignItems: 'flex-start' },
  secHead: { flexDirection: 'row', alignItems: 'center', gap: 8, marginBottom: space.md },
  careRow: { flexDirection: 'row', gap: space.md, marginTop: space.sm, alignItems: 'flex-start' },
  careIcon: { width: 34, height: 34, borderRadius: 17, backgroundColor: colors.mintSoft, alignItems: 'center', justifyContent: 'center' },
  note: { flexDirection: 'row', gap: 8, padding: space.md, backgroundColor: colors.creamDeep, borderRadius: radius.md, marginTop: space.md },
});
