import React from 'react';
import { Image, ImageSourcePropType, Platform, Pressable, StyleSheet, Text, View } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { useTheme } from '../../../design-system/ThemeContext';
import { m3Ripple, triggerSelectionHaptic } from '../../../design-system/nativeFeedback';
import { fonts, radius, spacing } from '../../../design-system/tokens';
import { illustration } from '../../../../assets/illustrations/registry';
import { toBanglaDigits } from '../prayerFormat';

interface JummahCardProps {
  formattedTime: string;
  enabled: boolean;
  reminderBeforeMinutes: number;
  label: string;
  isTodayJummah: boolean;
  onToggle: () => void;
  onPress: () => void;
}

/**
 * Distinct, standalone Jummah (জুমাবার) card — separated visually from the 5 daily rows.
 */
export function JummahCard({
  formattedTime,
  enabled,
  reminderBeforeMinutes,
  label,
  isTodayJummah,
  onToggle,
  onPress,
}: JummahCardProps) {
  const { colors, isDark, fs } = useTheme();
  const art = (illustration('jummah_minbar_clay') ??
    illustration('prayer_hero_clay')) as ImageSourcePropType | null;

  const gradColors: readonly [string, string] = isDark
    ? ['#182E23', '#112119']
    : ['#123524', '#1B4B34'];

  const subParts: string[] = [];
  if (enabled && reminderBeforeMinutes > 0) {
    subParts.push(`${toBanglaDigits(reminderBeforeMinutes)} মি আগে অ্যালার্ট`);
  }
  const cleanLabel = label.trim();
  if (cleanLabel && cleanLabel !== 'জুমাবার') {
    subParts.push(cleanLabel);
  }
  if (!enabled) {
    subParts.push('নীরব');
  }

  return (
    <Pressable
      onPress={() => {
        triggerSelectionHaptic();
        onPress();
      }}
      android_ripple={m3Ripple('rgba(255,255,255,0.16)')}
      accessibilityRole="button"
      accessibilityLabel={`জুমার নামাজ, ${formattedTime}, জুমাবার, সময় সমন্বয় করতে ট্যাপ করুন`}
      style={({ pressed }) => [
        styles.wrapper,
        !isDark && styles.lightShadow,
        isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
        pressed && { opacity: 0.96, transform: [{ scale: 0.99 }] },
      ]}
    >
      <LinearGradient
        colors={[gradColors[0], gradColors[1]]}
        start={{ x: 0, y: 0 }}
        end={{ x: 1, y: 1 }}
        style={styles.card}
      >
        {art ? (
          <Image source={art} style={styles.art} resizeMode="contain" accessibilityIgnoresInvertColors />
        ) : (
          <View style={[styles.art, { backgroundColor: 'rgba(255,255,255,0.1)', borderRadius: 16 }]} />
        )}

        <View style={styles.meta}>
          <View style={styles.titleRow}>
            <Text
              style={[
                styles.title,
                { fontSize: fs(18), lineHeight: Math.round(fs(18) * 1.4) },
              ]}
            >
              জুমার নামাজ
            </Text>
            <View style={[styles.jummahPill, { backgroundColor: colors.primary }]}>
              <Text
                style={[
                  styles.jummahPillText,
                  { color: colors.onPrimary, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.3) },
                ]}
              >
                {isTodayJummah ? 'আজ জুমাবার' : 'জুমাবার'}
              </Text>
            </View>
          </View>

          <Text
            style={[
              styles.time,
              { fontSize: fs(20), lineHeight: Math.round(fs(20) * 1.35) },
            ]}
          >
            {formattedTime}
          </Text>

          {subParts.length > 0 && (
            <Text
              numberOfLines={1}
              style={[
                styles.sub,
                { fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.45) },
              ]}
            >
              {subParts.join(' · ')}
            </Text>
          )}
        </View>

        <Pressable
          onPress={(e) => {
            e.stopPropagation?.();
            onToggle();
          }}
          hitSlop={8}
          accessibilityRole="switch"
          accessibilityState={{ checked: enabled }}
          accessibilityLabel="জুমার নামাজের অ্যালার্ট"
          style={[
            styles.switchTrack,
            { backgroundColor: enabled ? colors.primary : 'rgba(255, 255, 255, 0.22)' },
          ]}
        >
          <View
            style={[
              styles.switchKnob,
              {
                backgroundColor: enabled ? colors.onPrimary : '#DCE5DE',
                alignSelf: enabled ? 'flex-end' : 'flex-start',
              },
            ]}
          />
        </Pressable>
      </LinearGradient>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  wrapper: {
    borderRadius: radius.card,
    overflow: 'hidden',
  },
  lightShadow: Platform.select({
    web: {
      boxShadow: '0 2px 6px rgba(18, 53, 36, 0.12), 0 10px 24px rgba(18, 53, 36, 0.10)',
    },
    default: {
      elevation: 3,
      shadowColor: '#123524',
      shadowOpacity: 0.14,
      shadowRadius: 16,
      shadowOffset: { width: 0, height: 6 },
    },
  }) as object,
  card: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    paddingVertical: spacing.base + 2,
    paddingHorizontal: spacing.base,
  },
  art: {
    width: 58,
    height: 58,
    flexShrink: 0,
  },
  meta: {
    flex: 1,
    minWidth: 0,
    gap: 2,
  },
  titleRow: {
    flexDirection: 'row',
    alignItems: 'center',
    flexWrap: 'wrap',
    gap: spacing.sm,
  },
  title: {
    color: '#F3F7F4',
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  jummahPill: {
    borderRadius: radius.pill,
    paddingHorizontal: 10,
    paddingVertical: 2,
  },
  jummahPillText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  time: {
    color: '#FFFFFF',
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
    marginTop: 2,
  },
  sub: {
    color: '#B8D1C3',
    fontFamily: fonts.bnRegular,
    includeFontPadding: true,
  },
  switchTrack: {
    width: 54,
    height: 32,
    borderRadius: radius.pill,
    padding: 4,
    justifyContent: 'center',
  },
  switchKnob: {
    width: 24,
    height: 24,
    borderRadius: 12,
  },
});
