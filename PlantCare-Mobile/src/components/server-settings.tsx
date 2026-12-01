import React, { useEffect, useState } from 'react';
import { StyleSheet, Text, TextInput, View } from 'react-native';

import { Badge, Button, Card } from '@/components/ui';
import { colors, radius, space, type } from '@/constants/theme';
import { api, detectedServer, getServer, setServer } from '@/lib/api';

/** Lets the user see / change the PlantCare server address and test it. Works before login. */
export function ServerSettingsCard() {
  const [server, setServerText] = useState('');
  const [test, setTest] = useState<{ ok: boolean; msg: string } | null>(null);
  const [busy, setBusy] = useState(false);
  const detected = detectedServer();

  useEffect(() => { getServer().then(setServerText); }, []);

  async function saveAndTest(value = server) {
    setBusy(true); setTest(null);
    try {
      const s = await setServer(value);
      setServerText(s);
      const ms = await api.ping();
      const now = await getServer(); // may have switched to the PC's current address automatically
      setServerText(now);
      setTest({ ok: true, msg: `Connected to ${now} (${ms} ms)` });
    } catch (e: any) {
      setTest({ ok: false, msg: e?.message ?? 'Connection failed' });
    } finally {
      setBusy(false);
    }
  }

  return (
    <Card>
      <Text style={type.subtitle}>Server connection</Text>
      <Text style={[type.small, { marginTop: 4 }]}>
        {"Your PC's Wi-Fi address with port 8080 (phone and PC on the same Wi-Fi). Do not use localhost. The address changes when the PC joins another Wi-Fi."}
      </Text>
      <TextInput value={server} onChangeText={setServerText} autoCapitalize="none" autoCorrect={false} keyboardType="url"
        placeholder="http://192.168.1.10:8080" style={s.input} accessibilityLabel="Server address" placeholderTextColor="#9AA79F" />
      <Button title="Save & test connection" icon="wifi" onPress={() => saveAndTest()} loading={busy} variant="secondary" />
      {!!detected && detected !== server && (
        <View style={{ marginTop: space.md }}>
          <Button title={`Use this PC: ${detected.replace('http://', '')}`} icon="desktop-outline" variant="ghost"
            onPress={() => saveAndTest(detected)} disabled={busy} />
        </View>
      )}
      {test && <View style={{ marginTop: space.md }}><Badge label={test.msg} tone={test.ok ? 'green' : 'red'} icon={test.ok ? 'checkmark-circle' : 'close-circle'} /></View>}
    </Card>
  );
}

const s = StyleSheet.create({
  input: { backgroundColor: colors.cream, borderRadius: radius.md, borderWidth: 1.5, borderColor: colors.border, paddingHorizontal: 14, minHeight: 50, fontSize: 15, color: colors.text, marginVertical: space.md },
});
