import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { Tabs } from 'expo-router';
import type { BottomTabBarProps } from '@react-navigation/bottom-tabs';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { BookOpen, Clock, Settings } from 'lucide-react-native';
import { useTheme } from '../../src/design-system/ThemeContext';
import { fonts, radius, spacing } from '../../src/design-system/tokens';

const TAB_META: Record<string, { label: string; Icon: typeof Clock }> = {
  index: { label: 'নামাজ', Icon: Clock },
  learn: { label: 'শিখুন', Icon: BookOpen },
  settings: { label: 'সেটিংস', Icon: Settings },
};

/**
 * Calm Material 3 Expressive 3-Tab Bottom Bar:
 * Active indicator pill behind icon + always-visible >= 14px Bangla label.
 */
function SanctuaryTabBar({ state, navigation }: BottomTabBarProps) {
  const { colors, fs } = useTheme();
  const insets = useSafeAreaInsets();

  return (
    <View
      style={[
        styles.barOuter,
        {
          backgroundColor: colors.navSurface,
          borderTopColor: colors.hairline,
          paddingBottom: Math.max(insets.bottom, 10),
        },
      ]}
    >
      <View style={styles.barInner}>
        {state.routes.map((route, idx) => {
          const meta = TAB_META[route.name];
          if (!meta) return null;
          const focused = state.index === idx;
          const { label, Icon } = meta;

          return (
            <Pressable
              key={route.key}
              onPress={() => {
                const evt = navigation.emit({
                  type: 'tabPress',
                  target: route.key,
                  canPreventDefault: true,
                });
                if (!focused && !evt.defaultPrevented) {
                  navigation.navigate(route.name);
                }
              }}
              accessibilityRole="tab"
              accessibilityState={{ selected: focused }}
              accessibilityLabel={label}
              style={styles.tabBtn}
            >
              <View
                style={[
                  styles.indicator,
                  focused && { backgroundColor: colors.navIndicator, width: 64 },
                ]}
              >
                <Icon
                  size={21}
                  strokeWidth={focused ? 2 : 1.75}
                  color={focused ? colors.onSurface : colors.mutedText}
                />
              </View>
              <Text
                style={[
                  styles.label,
                  {
                    color: focused ? colors.onSurface : colors.mutedText,
                    fontFamily: focused ? fonts.bnBold : fonts.bnSemiBold,
                    fontSize: fs(14),
                    lineHeight: Math.round(fs(14) * 1.35),
                  },
                ]}
              >
                {label}
              </Text>
            </Pressable>
          );
        })}
      </View>
    </View>
  );
}

export default function TabsLayout() {
  return (
    <Tabs
      tabBar={(props) => <SanctuaryTabBar {...props} />}
      screenOptions={{ headerShown: false }}
    >
      <Tabs.Screen name="index" />
      <Tabs.Screen name="learn" />
      <Tabs.Screen name="settings" />
    </Tabs>
  );
}

const styles = StyleSheet.create({
  barOuter: {
    borderTopWidth: 1,
    paddingTop: spacing.sm,
  },
  barInner: {
    flexDirection: 'row',
    maxWidth: 560,
    width: '100%',
    alignSelf: 'center',
    paddingHorizontal: spacing.md,
  },
  tabBtn: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 4,
    minHeight: 54,
  },
  indicator: {
    width: 52,
    height: 32,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  label: {
    includeFontPadding: true,
  },
});
