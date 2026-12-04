import { router } from 'expo-router';
import React, { useState } from 'react';
import { Text } from 'react-native';

import { AuthShell, Button, Field, s } from '@/components/auth-form';
import { useAuth } from '@/lib/auth';

export default function Signup() {
  const { register } = useAuth();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [touched, setTouched] = useState(false);

  const errs = {
    name: name.trim().length < 2 || name.trim().length > 30 || !/\p{L}/u.test(name) || /\p{Cc}/u.test(name) ? 'Enter a name with 2–30 characters and at least one letter' : undefined,
    email: email.trim().length > 60 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim()) ? 'Enter a valid email address' : undefined,
    password: password.length !== 8 || !password.trim() ? 'Use exactly 8 characters (not blank)' : undefined,
    confirm: confirm.length !== 8 || confirm !== password ? 'Passwords do not match' : undefined,
  };
  const show = (k: keyof typeof errs) => (touched ? errs[k] : undefined);

  async function submit() {
    setTouched(true);
    if (Object.values(errs).some(Boolean)) return;
    setBusy(true); setError(null);
    try {
      await register(name, email, password, confirm);
      router.replace('/(tabs)');
    } catch (e: any) {
      setError(e?.message ?? 'Sign-up failed. Please try again.');
    } finally {
      setBusy(false);
    }
  }

  return (
    <AuthShell title="Create account" subtitle="Join PlantCare to keep your plants healthy." error={error}
      footer={<>
        <Text style={{ fontSize: 15 }}>Already have an account? <Text style={s.link} onPress={() => router.replace('/(auth)/login')}>Log in</Text></Text>
        <Text style={[s.link, { marginTop: 18, fontSize: 14 }]} onPress={() => router.push('/server')} accessibilityRole="button">Server settings</Text>
      </>}>
      <Field label="Full name" icon="person-outline" value={name} onChangeText={setName} placeholder="e.g. Ayesha Khan"
        maxLength={30} autoCapitalize="words" autoComplete="name" error={show('name')} />
      <Field label="Email" icon="mail-outline" value={email} onChangeText={setEmail} placeholder="you@example.com"
        maxLength={60} autoCapitalize="none" keyboardType="email-address" autoComplete="email" error={show('email')} />
      <Field label="Password" icon="lock-closed-outline" value={password} onChangeText={setPassword} placeholder="Exactly 8 characters" maxLength={8}
        secure autoComplete="new-password" error={show('password')} />
      <Field label="Confirm password" icon="shield-checkmark-outline" value={confirm} onChangeText={setConfirm} placeholder="Repeat password" maxLength={8}
        secure autoComplete="new-password" error={show('confirm')} returnKeyType="go" onSubmitEditing={submit} />
      <Button title="Create account" icon="leaf-outline" onPress={submit} loading={busy} style={{ marginTop: 4 }} />
    </AuthShell>
  );
}
