import React from 'react';
import { Stack } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import {
  useFonts,
  NotoSerifBengali_400Regular,
  NotoSerifBengali_500Medium,
  NotoSerifBengali_600SemiBold,
  NotoSerifBengali_700Bold,
} from '@expo-google-fonts/noto-serif-bengali';
import { ThemeProvider, useTheme } from '../src/design-system/ThemeContext';
import { PrayerTimesProvider } from '../src/features/prayer-times/usePrayerTimesStore';

function RootNavigator() {
  const { colors, isDark } = useTheme();
  return (
    <>
      <StatusBar style={isDark ? 'light' : 'dark'} />
      <Stack
        screenOptions={{
          headerShown: false,
          contentStyle: { backgroundColor: colors.surface },
        }}
      />
    </>
  );
}

export default function RootLayout() {
  useFonts({
    NotoSerifBengali_400Regular,
    NotoSerifBengali_500Medium,
    NotoSerifBengali_600SemiBold,
    NotoSerifBengali_700Bold,
  });

  return (
    <SafeAreaProvider>
      <ThemeProvider>
        <PrayerTimesProvider>
          <RootNavigator />
        </PrayerTimesProvider>
      </ThemeProvider>
    </SafeAreaProvider>
  );
}
