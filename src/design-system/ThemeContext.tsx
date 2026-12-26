import React, { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { useColorScheme } from 'react-native';
import {
  ColorPalette,
  darkPalette,
  lightPalette,
  scaledFont,
  TextSize,
  ThemeMode,
} from './tokens';
import { storage } from '../core/storage/storage';

const PREFS_KEY = 'muqime:ui-prefs:v1';

interface UiPrefs {
  themeMode: ThemeMode;
  textSize: TextSize;
}

interface ThemeContextValue {
  themeMode: ThemeMode;
  resolvedTheme: 'light' | 'dark';
  isDark: boolean;
  colors: ColorPalette;
  textSize: TextSize;
  fs: (base: number) => number;
  setThemeMode: (mode: ThemeMode) => void;
  setTextSize: (size: TextSize) => void;
}

const ThemeContext = createContext<ThemeContextValue | null>(null);

export function ThemeProvider({ children }: { children: React.ReactNode }) {
  const systemScheme = useColorScheme();
  const [themeMode, setThemeModeState] = useState<ThemeMode>('system');
  const [textSize, setTextSizeState] = useState<TextSize>('default');

  useEffect(() => {
    let active = true;
    storage.getItem(PREFS_KEY).then((raw) => {
      if (!active || !raw) return;
      try {
        const parsed = JSON.parse(raw) as Partial<UiPrefs>;
        if (parsed.themeMode === 'system' || parsed.themeMode === 'light' || parsed.themeMode === 'dark') {
          setThemeModeState(parsed.themeMode);
        }
        if (parsed.textSize === 'default' || parsed.textSize === 'larger' || parsed.textSize === 'largest') {
          setTextSizeState(parsed.textSize);
        }
      } catch {
        // Ignore corrupt stored prefs; defaults stay active.
      }
    });
    return () => {
      active = false;
    };
  }, []);

  const persist = (next: UiPrefs) => {
    storage.setItem(PREFS_KEY, JSON.stringify(next)).catch(() => {
      // Non-fatal: in-memory state stays updated.
    });
  };

  const setThemeMode = (mode: ThemeMode) => {
    setThemeModeState(mode);
    persist({ themeMode: mode, textSize });
  };

  const setTextSize = (size: TextSize) => {
    setTextSizeState(size);
    persist({ themeMode, textSize: size });
  };

  const resolvedTheme: 'light' | 'dark' =
    themeMode === 'system' ? (systemScheme === 'dark' ? 'dark' : 'light') : themeMode;

  const value = useMemo<ThemeContextValue>(
    () => ({
      themeMode,
      resolvedTheme,
      isDark: resolvedTheme === 'dark',
      colors: resolvedTheme === 'dark' ? darkPalette : lightPalette,
      textSize,
      fs: (base: number) => scaledFont(base, textSize),
      setThemeMode,
      setTextSize,
    }),
    [themeMode, resolvedTheme, textSize]
  );

  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>;
}

export function useTheme(): ThemeContextValue {
  const ctx = useContext(ThemeContext);
  if (!ctx) throw new Error('useTheme must be used inside ThemeProvider');
  return ctx;
}
