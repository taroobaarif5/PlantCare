import { router } from 'expo-router';
import React, { useState } from 'react';
import { Text } from 'react-native';

import { AuthShell, Button, Field, s } from '@/components/auth-form';
import { useAuth } from '@/lib/auth';

function nameError(value: string) {
 const n=value.trim();
 if(n.length<2||n.length>20)return 'Name must be 2–20 characters.';
 if(!/^[A-Z]/.test(n))return 'First letter must be capital.';
 if(!/^[A-Za-z]+(?:[ '-][A-Za-z]+)*$/.test(n))return 'Use letters, spaces, apostrophes or hyphens only.';
}
function emailError(value: string) {
 const e=value.trim();
 if(e.length>30)return 'Email must not exceed 30 characters.';
 if(!/^[a-z0-9]+(?:[._+-][a-z0-9]+)*@gmail\.com$/i.test(e))return 'Enter a valid Gmail address ending in @gmail.com.';
}
function passwordError(value: string) {
 const errors=[];
 if(value.length<7||value.length>8)errors.push('Use 7–8 characters.');
 if(!/[A-Z]/.test(value: string))errors.push('Add a capital letter.');
 if(!/[a-z]/.test(value: string))errors.push('Add a lowercase letter.');
 if(!/[0-9]/.test(value: string))errors.push('Add a number.');
 if(!/[!@#$%^&*()_+\-=\[\]{}:;,.?~]/.test(value: string))errors.push('Add a special character.');
 if(/\s/.test(value: string))errors.push('Do not use spaces.');
 return errors.length?errors.join(' '):undefined;
}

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
    name: nameError(name),
    email: emailError(email),
    password: passwordError(password),
    confirm: !confirm || confirm !== password ? 'Passwords do not match.' : undefined,
  };
  const values = { name, email, password, confirm };
  const show = (k: keyof typeof errs) => (touched || values[k].length > 0 ? errs[k] : undefined);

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
        maxLength={20} autoCapitalize="none" autoComplete="name" error={show('name')} />
      <Field label="Email" icon="mail-outline" value={email} onChangeText={setEmail} placeholder="you@gmail.com"
        maxLength={30} autoCapitalize="none" keyboardType="email-address" autoComplete="email" error={show('email')} />
      <Field label="Password" icon="lock-closed-outline" value={password} onChangeText={setPassword} placeholder="7–8 characters" maxLength={8}
        secure autoComplete="new-password" error={show('password')} />
      <Field label="Confirm password" icon="shield-checkmark-outline" value={confirm} onChangeText={setConfirm} placeholder="Repeat password" maxLength={8}
        secure autoComplete="new-password" error={show('confirm')} returnKeyType="go" onSubmitEditing={submit} />
      <Button title="Create account" icon="leaf-outline" onPress={submit} loading={busy} style={{ marginTop: 4 }} />
    </AuthShell>
  );
}
