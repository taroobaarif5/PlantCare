import { Ionicons } from '@expo/vector-icons';
import { Redirect, Tabs } from 'expo-router';
import React from 'react';
import { Platform } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { colors } from '@/constants/theme';
import { useAuth } from '@/lib/auth';

type Icon = React.ComponentProps<typeof Ionicons>['name'];
const TABS: { name: string; title: string; icon: Icon; active: Icon }[] = [
  { name: 'index', title: 'Home', icon: 'home-outline', active: 'home' },
  { name: 'scan', title: 'Scan', icon: 'scan-outline', active: 'scan' },
  { name: 'history', title: 'History', icon: 'time-outline', active: 'time' },
  { name: 'tips', title: 'Care Tips', icon: 'leaf-outline', active: 'leaf' },
];

export default function TabsLayout() {
  const { user, ready } = useAuth();
  const insets = useSafeAreaInsets();
  if (ready && !user) return <Redirect href="/welcome" />;
  return (
    <Tabs screenOptions={{
      headerShown: false,
      tabBarActiveTintColor: colors.primary,
      tabBarInactiveTintColor: '#8A9A8F',
      tabBarLabelStyle: { fontSize: 12, fontWeight: '700', lineHeight: 16 },
      tabBarStyle: {
        backgroundColor: colors.white, borderTopColor: colors.border,
        height: 68 + insets.bottom, paddingBottom: Math.max(insets.bottom, Platform.OS === 'web' ? 10 : 8), paddingTop: 6,
      },
      sceneStyle: { backgroundColor: colors.cream },
    }}>
      {TABS.map((t) => (
        <Tabs.Screen key={t.name} name={t.name} options={{
          title: t.title,
          tabBarIcon: ({ color, focused, size }) => <Ionicons name={focused ? t.active : t.icon} size={size} color={String(color)} />,
        }} />
      ))}
    </Tabs>
  );
}
