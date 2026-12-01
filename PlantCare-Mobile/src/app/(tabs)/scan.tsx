import { Ionicons } from '@expo/vector-icons';
import * as Haptics from 'expo-haptics';
import { Image } from 'expo-image';
import { router, useLocalSearchParams } from 'expo-router';
import React, { useEffect, useRef, useState } from 'react';
import { ActivityIndicator, Platform, StyleSheet, Text, View } from 'react-native';

import { Button, Card, ErrorBanner, FadeIn, IconCircle, Screen } from '@/components/ui';
import { colors, radius, space, type } from '@/constants/theme';
import { api } from '@/lib/api';
import { useAuth } from '@/lib/auth';
import { pickFromGallery, PreparedImage, takePhoto } from '@/lib/image';
import { scanStore } from '@/lib/scan-store';

const STEPS = ['Uploading photo to PlantCare…', 'AI is identifying the plant…', 'Checking leaves for disease…', 'Preparing care advice…'];

export default function Scan() {
  const { user } = useAuth();
  const params = useLocalSearchParams<{ action?: string; t?: string }>();
  const [image, setImage] = useState<PreparedImage | null>(null);
  const [busy, setBusy] = useState(false);
  const [preparing, setPreparing] = useState(false);
  const [step, setStep] = useState(0);
  const [error, setError] = useState<string | null>(null);
  const handled = useRef<string | undefined>(undefined);

  async function choose(source: 'camera' | 'gallery') {
    setError(null);
    setPreparing(true);
    try {
      const img = source === 'camera' ? await takePhoto() : await pickFromGallery();
      if (img) setImage(img);
    } catch (e: any) {
      setError(e?.message ?? 'Could not open the image.');
    } finally {
      setPreparing(false);
    }
  }

  // Dashboard shortcuts ("Scan Plant" / "Upload Image") open the camera or gallery directly.
  useEffect(() => {
    if (params.t && params.t !== handled.current && (params.action === 'camera' || params.action === 'gallery')) {
      handled.current = params.t;
      choose(params.action);
    }
  }, [params.t, params.action]);

  useEffect(() => {
    if (!busy) return;
    const id = setInterval(() => setStep((s) => Math.min(s + 1, STEPS.length - 1)), 2200);
    return () => clearInterval(id);
  }, [busy]);

  async function analyse() {
    if (!image || !user) return;
    setStep(0); setBusy(true); setError(null);
    try {
      const result = await api.scan(user.id, image.base64);
      scanStore.set(result, image.uri);
      if (Platform.OS !== 'web') Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success).catch(() => {});
      router.push('/result');
    } catch (e: any) {
      setError(e?.message ?? 'The diagnosis failed. Please try again.');
    } finally {
      setBusy(false);
    }
  }

  return (
    <Screen>
      <Text style={type.hero} accessibilityRole="header">Plant Scanner</Text>
      <Text style={[type.small, { fontSize: 15, marginTop: 4 }]}>Take a clear photo of one leaf or flower, or upload one from your gallery.</Text>

      <FadeIn style={{ marginTop: space.xl }}>
        {image ? (
          <View style={s.previewWrap}>
            <Image source={{ uri: image.uri }} style={s.preview} contentFit="cover" accessibilityLabel="Selected plant photo" />
            {busy && (
              <View style={s.overlay}>
                <ActivityIndicator color={colors.white} size="large" />
                <Text style={s.overlayText}>{STEPS[step]}</Text>
                <Text style={s.overlaySmall}>The AI runs on your PC - this can take a few seconds.</Text>
              </View>
            )}
          </View>
        ) : (
          <Card style={s.placeholder}>
            {preparing ? <ActivityIndicator color={colors.primary} size="large" /> : <IconCircle name="leaf" size={76} />}
            <Text style={[type.subtitle, { marginTop: space.lg, textAlign: 'center' }]}>{preparing ? 'Preparing photo…' : 'No photo yet'}</Text>
            <Text style={[type.small, { textAlign: 'center', marginTop: 4 }]}>Fill the frame with the affected leaf, in daylight, and keep the phone steady.</Text>
          </Card>
        )}
      </FadeIn>

      {error && <View style={{ marginTop: space.lg }}><ErrorBanner message={error} onRetry={image ? analyse : undefined} /></View>}

      <View style={{ marginTop: space.lg, gap: space.md }}>
        {image && (
          <Button title={busy ? 'Analysing…' : 'Analyse plant'} icon="sparkles" onPress={analyse} loading={busy} />
        )}
        <View style={{ flexDirection: 'row', gap: space.md }}>
          <Button title="Camera" icon="camera" variant={image ? 'secondary' : 'primary'} onPress={() => choose('camera')}
            disabled={busy || preparing} style={{ flex: 1 }} />
          <Button title="Gallery" icon="images" variant="secondary" onPress={() => choose('gallery')}
            disabled={busy || preparing} style={{ flex: 1 }} />
        </View>
      </View>

      <Card style={{ marginTop: space.xl }}>
        <Text style={type.subtitle}>Tips for an accurate result</Text>
        {[
          ['sunny-outline', 'Use natural daylight, avoid strong shadows'],
          ['scan-outline', 'Get close - one leaf or flower should fill the photo'],
          ['hand-left-outline', 'Hold steady; blurry photos are rejected as uncertain'],
          ['nutrition-outline', 'Disease names are most precise for crops like tomato, potato, pepper, apple, grape, corn'],
        ].map(([icon, text]) => (
          <View key={text} style={s.tipRow}>
            <Ionicons name={icon as any} size={18} color={colors.leaf} />
            <Text style={[type.small, { flex: 1, color: colors.text }]}>{text}</Text>
          </View>
        ))}
      </Card>
    </Screen>
  );
}

const s = StyleSheet.create({
  previewWrap: { borderRadius: radius.xl, overflow: 'hidden', backgroundColor: colors.creamDeep },
  preview: { width: '100%', aspectRatio: 4 / 3.4 },
  overlay: { position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, backgroundColor: 'rgba(27,67,50,0.72)', alignItems: 'center', justifyContent: 'center', padding: space.xl },
  overlayText: { color: colors.white, fontSize: 17, fontWeight: '800', marginTop: space.lg, textAlign: 'center' },
  overlaySmall: { color: 'rgba(255,255,255,0.8)', fontSize: 13, marginTop: 6, textAlign: 'center' },
  placeholder: { alignItems: 'center', paddingVertical: 40, borderWidth: 2, borderStyle: 'dashed', borderColor: colors.mint, backgroundColor: '#FCFBF7' },
  tipRow: { flexDirection: 'row', gap: 10, alignItems: 'flex-start', marginTop: 10 },
});
