import { Stack } from 'expo-router';
import { useColorScheme } from 'react-native';
import { light, dark } from '../src/theme/tokens';

// Theme: first launch follows device system; manual override persists
// (settings storage lands with the Settings screen chunk).
export default function RootLayout() {
  const scheme = useColorScheme();
  const t = scheme === 'dark' ? dark : light;
  return (
    <Stack screenOptions={{ headerShown: false, contentStyle: { backgroundColor: t.surface } }} />
  );
}
