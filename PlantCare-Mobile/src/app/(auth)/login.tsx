import { router } from 'expo-router';
import React, { useState } from 'react';
import { Text } from 'react-native';

import { AuthShell, Button, Field, s } from '@/components/auth-form';
import { useAuth } from '@/lib/auth';

export default function Login() {
  const { login } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [touched, setTouched] = useState(false);

  const validEmail = email.trim().length <= 254 && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
  const emailErr = (touched || email.length > 0) && !validEmail ? 'Enter a valid email address' : undefined;
  const passErr = (touched || password.length > 0) && (!password || !password.trim() || password.length > 256) ? 'Enter your password (maximum 256 characters)' : undefined;

  async function submit() {
    setTouched(true);
    if (!validEmail || !password || !password.trim() || password.length > 256) return;
    setBusy(true); setError(null);
    try {
      await login(email, password);
      router.replace('/(tabs)');
    } catch (e: any) {
      setError(e?.message ?? 'Login failed. Please try again.');
    } finally {
      setBusy(false);
    }
  }

  return (
    <AuthShell title="Welcome back" subtitle="Log in to scan your plants and see your history." error={error}
      footer={<>
        <Text style={{ fontSize: 15 }}>New to PlantCare? <Text style={s.link} onPress={() => router.replace('/(auth)/signup')}>Create an account</Text></Text>
        <Text style={[s.link, { marginTop: 18, fontSize: 14 }]} onPress={() => router.push('/server')} accessibilityRole="button">Server settings</Text>
      </>}>
      <Field label="Email" icon="mail-outline" value={email} onChangeText={setEmail} placeholder="you@example.com"
        maxLength={254} autoCapitalize="none" keyboardType="email-address" autoComplete="email" error={emailErr} returnKeyType="next" />
      <Field label="Password" icon="lock-closed-outline" value={password} onChangeText={setPassword} placeholder="Your password" maxLength={256}
        secure autoComplete="password" error={passErr} returnKeyType="go" onSubmitEditing={submit} />
      <Button title="Log in" icon="log-in-outline" onPress={submit} loading={busy} style={{ marginTop: 4 }} />
    </AuthShell>
  );
}
