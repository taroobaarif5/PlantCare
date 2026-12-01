import { Image } from 'expo-image';
import React from 'react';
import { View } from 'react-native';

import { colors } from '@/constants/theme';

const MARK = require('../../assets/images/logo-mark.png');

/** The PlantCare app logo (same artwork as the launcher icon). `framed` adds a cream rim for dark/green backgrounds. */
export function Logo({ size = 64, framed = false }: { size?: number; framed?: boolean }) {
  const img = <Image source={MARK} style={{ width: size, height: size }} contentFit="contain" accessibilityLabel="PlantCare logo" />;
  if (!framed) return img;
  const pad = Math.round(size * 0.06);
  return (
    <View style={{
      alignSelf: 'flex-start', padding: pad, borderRadius: (size + pad * 2) * 0.25, backgroundColor: colors.cream,
      shadowColor: '#000', shadowOpacity: 0.25, shadowRadius: 14, shadowOffset: { width: 0, height: 6 }, elevation: 8,
    }}>
      {img}
    </View>
  );
}
