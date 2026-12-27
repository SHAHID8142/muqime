import React from 'react';
import { Image, ImageSourcePropType, Platform, Pressable, StyleSheet, Text, View } from 'react-native';
import { Sunrise } from 'lucide-react-native';
import { useTheme } from '../../../design-system/ThemeContext';
import { m3Ripple, triggerSelectionHaptic } from '../../../design-system/nativeFeedback';
import { fonts, radius, spacing } from '../../../design-system/tokens';
import { illustration } from '../../../../assets/illustrations/registry';
import { formatOffsetBadge, toBanglaDigits } from '../prayerFormat';
import { AlarmPrayerKey, TimeMode } from '../usePrayerTimesStore';

export interface PrayerRowItem {
  key: AlarmPrayerKey;
  nameBn: string;
  assetKey: string;
  formattedTime: string;
  isNext: boolean;
  enabled: boolean;
  timeMode: TimeMode;
  offsetMinutes: number;
  reminderBeforeMinutes: number;
  label: string;
}

interface PrayerRowListProps {
  rows: PrayerRowItem[];
  sunriseFormatted: string;
  onTogglePrayer: (key: AlarmPrayerKey) => void;
  onPressRow: (key: AlarmPrayerKey) => void;
}

export function PrayerRowList({
  rows,
  sunriseFormatted,
  onTogglePrayer,
  onPressRow,
}: PrayerRowListProps) {
  const { colors, isDark, fs } = useTheme();

  return (
    <View
      style={[
        styles.group,
        { backgroundColor: colors.surfaceCard },
        !isDark && styles.lightShadow,
        isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
      ]}
    >
      {rows.map((row, idx) => {
        const img = illustration(row.assetKey) as ImageSourcePropType | null;
        const badgeTag =
          row.timeMode === 'manual' ? 'ম্যানুয়াল' : formatOffsetBadge(row.offsetMinutes);
        const isLast = idx === rows.length - 1;
        const subParts: string[] = [row.formattedTime];
        if (row.reminderBeforeMinutes > 0 && row.enabled) {
          subParts.push(`${toBanglaDigits(row.reminderBeforeMinutes)} মি আগে`);
        }
        if (row.label.trim()) {
          subParts.push(row.label.trim());
        }
        if (!row.enabled) {
          subParts.push('নীরব');
        }

        return (
          <React.Fragment key={row.key}>
            <Pressable
              onPress={() => {
                triggerSelectionHaptic();
                onPressRow(row.key);
              }}
              android_ripple={m3Ripple(colors.rowPress)}
              accessibilityRole="button"
              accessibilityLabel={`${row.nameBn}, ${row.formattedTime}, সময় সমন্বয় করতে ট্যাপ করুন`}
              style={({ pressed }) => [
                styles.row,
                !isLast && { borderBottomWidth: 1, borderBottomColor: colors.hairline },
                row.isNext && {
                  backgroundColor: isDark
                    ? 'rgba(168, 234, 59, 0.08)'
                    : 'rgba(168, 234, 59, 0.14)',
                },
                !row.enabled && !row.isNext && styles.rowMuted,
                pressed && { backgroundColor: colors.surfaceRecessed },
              ]}
            >
              {row.isNext && (
                <View
                  style={[
                    styles.nextAccentBar,
                    { backgroundColor: isDark ? colors.primary : colors.brandPine },
                  ]}
                />
              )}
              {img ? (
                <Image source={img} style={styles.rowImg} resizeMode="contain" accessibilityIgnoresInvertColors />
              ) : (
                <View style={[styles.rowImg, { backgroundColor: colors.surfaceRecessed, borderRadius: 12 }]} />
              )}

              <View style={styles.meta}>
                <View style={styles.nameRow}>
                  <Text
                    style={[
                      styles.nameText,
                      { color: colors.onSurface, fontSize: fs(16.5), lineHeight: Math.round(fs(16.5) * 1.45) },
                    ]}
                  >
                    {row.nameBn}
                  </Text>
                  {row.isNext && (
                    <View style={[styles.nextPill, { backgroundColor: colors.brandPine }]}>
                      <Text
                        style={[
                          styles.pillText,
                          { color: colors.onBrandPine, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.35) },
                        ]}
                      >
                        পরবর্তী
                      </Text>
                    </View>
                  )}
                  {badgeTag && (
                    <View style={[styles.offsetPill, { backgroundColor: colors.surfaceRecessed }]}>
                      <Text
                        style={[
                          styles.offsetText,
                          { color: colors.mutedText, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.35) },
                        ]}
                      >
                        {badgeTag}
                      </Text>
                    </View>
                  )}
                </View>

                <Text
                  numberOfLines={1}
                  style={[
                    styles.timeText,
                    { color: colors.secondaryText, fontSize: fs(15), lineHeight: Math.round(fs(15) * 1.5) },
                  ]}
                >
                  {subParts.join(' · ')}
                </Text>
              </View>

              <Pressable
                onPress={(e) => {
                  e.stopPropagation?.();
                  onTogglePrayer(row.key);
                }}
                hitSlop={8}
                accessibilityRole="switch"
                accessibilityState={{ checked: row.enabled }}
                accessibilityLabel={`${row.nameBn} নোটিফিকেশন`}
                style={[
                  styles.switchTrack,
                  { backgroundColor: row.enabled ? colors.switchOnBg : colors.track },
                ]}
              >
                <View
                  style={[
                    styles.switchKnob,
                    {
                      backgroundColor: row.enabled ? colors.knobOn : colors.knobOff,
                      alignSelf: row.enabled ? 'flex-end' : 'flex-start',
                    },
                  ]}
                />
              </Pressable>
            </Pressable>

            {/* Noticeable Sunrise Row right after Fajr (Fajr ends & prayer prohibited at sunrise) */}
            {row.key === 'fajr' && (
              <View
                style={[
                  styles.sunriseRow,
                  {
                    backgroundColor: isDark
                      ? 'rgba(232, 197, 123, 0.08)'
                      : 'rgba(255, 241, 222, 0.55)',
                    borderBottomWidth: 1,
                    borderBottomColor: colors.hairline,
                  },
                ]}
                accessible
                accessibilityLabel={`সূর্যোদয় ${sunriseFormatted}, ফজরের ওয়াক্ত শেষ, এই সময়ে নামাজ পড়া যায় না`}
              >
                <View style={styles.sunriseIconWrap}>
                  {illustration('sunrise_clay') ? (
                    <Image
                      source={illustration('sunrise_clay') as ImageSourcePropType}
                      style={styles.sunriseImg}
                      resizeMode="contain"
                      accessibilityIgnoresInvertColors
                    />
                  ) : (
                    <Sunrise size={22} strokeWidth={1.75} color={colors.onBadgeWajib} />
                  )}
                </View>

                <View style={styles.meta}>
                  <View style={styles.nameRow}>
                    <Text
                      style={[
                        styles.sunriseTitle,
                        { color: colors.onSurface, fontSize: fs(15.5), lineHeight: Math.round(fs(15.5) * 1.4) },
                      ]}
                    >
                      সূর্যোদয় · {sunriseFormatted}
                    </Text>
                    <View style={[styles.prohibitedPill, { backgroundColor: colors.badgePeach }]}>
                      <Text
                        style={[
                          styles.pillText,
                          { color: colors.onBadgePeach, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.35) },
                        ]}
                      >
                        নিষিদ্ধ সময়
                      </Text>
                    </View>
                  </View>
                  <Text
                    style={[
                      styles.sunriseSub,
                      { color: colors.onBadgeWajib, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.5) },
                    ]}
                  >
                    ফজরের ওয়াক্ত শেষ · এই সময়ে নামাজ পড়া যায় না
                  </Text>
                </View>
              </View>
            )}
          </React.Fragment>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  group: {
    borderRadius: radius.card,
    overflow: 'hidden',
  },
  lightShadow: Platform.select({
    web: {
      boxShadow: '0 1px 2px rgba(18, 53, 36, 0.04), 0 6px 20px rgba(18, 53, 36, 0.05)',
    },
    default: {
      elevation: 1,
      shadowColor: '#123524',
      shadowOpacity: 0.05,
      shadowRadius: 16,
      shadowOffset: { width: 0, height: 4 },
    },
  }) as object,
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    paddingVertical: spacing.base,
    paddingHorizontal: spacing.base,
    minHeight: 72,
    position: 'relative',
  },
  nextAccentBar: {
    position: 'absolute',
    left: 0,
    top: 12,
    bottom: 12,
    width: 3.5,
    borderTopRightRadius: 4,
    borderBottomRightRadius: 4,
  },
  rowMuted: {
    opacity: 0.65,
  },
  rowImg: {
    width: 46,
    height: 46,
  },
  meta: {
    flex: 1,
    minWidth: 0,
  },
  nameRow: {
    flexDirection: 'row',
    alignItems: 'center',
    flexWrap: 'wrap',
    gap: spacing.sm,
  },
  nameText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  nextPill: {
    borderRadius: radius.pill,
    paddingHorizontal: 10,
    paddingVertical: 2,
  },
  pillText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  offsetPill: {
    borderRadius: radius.pill,
    paddingHorizontal: 10,
    paddingVertical: 2,
  },
  offsetText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  timeText: {
    fontFamily: fonts.bnRegular,
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
    marginTop: 2,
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
  sunriseRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    paddingVertical: spacing.md,
    paddingHorizontal: spacing.base,
  },
  sunriseIconWrap: {
    width: 46,
    alignItems: 'center',
    justifyContent: 'center',
  },
  sunriseImg: {
    width: 42,
    height: 42,
  },
  prohibitedPill: {
    borderRadius: radius.pill,
    paddingHorizontal: 10,
    paddingVertical: 2,
  },
  sunriseTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  sunriseSub: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
    marginTop: 2,
  },
});
