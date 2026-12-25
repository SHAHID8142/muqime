import { View, Text, StyleSheet, useColorScheme } from 'react-native';
import { light, dark } from '../src/theme/tokens';

// Placeholder shell — Prayer Times screen is the next small chunk.
export default function Home() {
  const t = useColorScheme() === 'dark' ? dark : light;
  return (
    <View style={[styles.root, { backgroundColor: t.surface }]}>
      <Text style={[styles.title, { color: t.ink }]}>মুকিমে</Text>
      <Text style={[styles.body, { color: t.secondary }]}>নামাজের সময় — শীঘ্রই আসছে</Text>
    </View>
  );
}
const styles = StyleSheet.create({
  root: { flex: 1, alignItems: 'center', justifyContent: 'center', gap: 8, padding: 24 },
  title: { fontSize: 28, fontWeight: '700', lineHeight: 42 },
  body: { fontSize: 16, lineHeight: 28 },
});
