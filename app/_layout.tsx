import React from 'react';
import { Stack } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider } from 'react-native-safe-area-context';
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
