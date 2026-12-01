import { Ionicons } from '@expo/vector-icons';
import { router } from 'expo-router';
import React from 'react';
import { Pressable, StyleSheet, Text } from 'react-native';

import { ServerSettingsCard } from '@/components/server-settings';
import { FadeIn, Screen } from '@/components/ui';
import { colors, space, type } from '@/constants/theme';

/** Server settings, reachable before login (welcome / login screens). */
export default function ServerScreen() {
  return (
    <Screen>
      <Pressable onPress={() => (router.canGoBack() ? router.back() : router.replace('/welcome'))} style={s.back}
        accessibilityRole="button" accessibilityLabel="Back"><Ionicons name="chevron-back" size={22} color={colors.forest} /></Pressable>
      <FadeIn>
        <Text style={type.hero} accessibilityRole="header">Server settings</Text>
        <Text style={[type.small, { fontSize: 15, marginTop: 4, marginBottom: space.lg }]}>
          PlantCare runs on your PC. Enter the PC&apos;s Wi-Fi address so this phone can reach it.
        </Text>
        <ServerSettingsCard />
      </FadeIn>
    </Screen>
  );
}

const s = StyleSheet.create({
  back: { width: 40, height: 40, borderRadius: 20, backgroundColor: colors.white, alignItems: 'center', justifyContent: 'center', marginBottom: space.lg },
});
