import React from 'react';
import { Image, ImageSourcePropType, Platform, Pressable, StyleSheet, Text, View } from 'react-native';
import { useTheme } from '../../../design-system/ThemeContext';
import { fonts, radius, spacing } from '../../../design-system/tokens';
import { illustration } from '../../../../assets/illustrations/registry';
import { toBanglaDigits } from '../prayerFormat';
import { AlarmPrayerKey } from '../usePrayerTimesStore';

interface CelestialArcTimes {
  now: Date;
  fajr: Date;
  sunrise: Date;
  dhuhr: Date;
  asr: Date;
  maghrib: Date;
  isha: Date;
}

interface PrayerHeroCardProps {
  prayerName: string;
  nextKey: AlarmPrayerKey;
  formattedTime: string;
  countdownText: string;
  isManual?: boolean;
  isFriday?: boolean;
  celestial: CelestialArcTimes;
  onPressHero: () => void;
}

const HERO_CLAY_ASSET: Record<AlarmPrayerKey, string> = {
  fajr: 'fajr_dawn_clay',
  dhuhr: 'dhuhr_sun_clay',
  asr: 'asr_afternoon_clay',
  maghrib: 'maghrib_sunset_clay',
  isha: 'isha_night_clay',
  jummah: 'prayer_hero_clay',
};

function shortClockBn(d: Date): string {
  const h12 = d.getHours() % 12 || 12;
  const mins = String(d.getMinutes()).padStart(2, '0');
  return `${toBanglaDigits(h12)}:${toBanglaDigits(mins)}`;
}

function compactRemainBn(target: Date, now: Date): string {
  const totalMins = Math.max(0, Math.round((target.getTime() - now.getTime()) / 60_000));
  if (totalMins === 0) return 'এখনই সময়';
  const h = Math.floor(totalMins / 60);
  const m = totalMins % 60;
  if (h > 0 && m > 0) return `${toBanglaDigits(h)} ঘণ্টা ${toBanglaDigits(m)} মি বাকি`;
  if (h > 0) return `${toBanglaDigits(h)} ঘণ্টা বাকি`;
  return `${toBanglaDigits(m)} মিনিট বাকি`;
}

function resolveCurrentWaqt(
  now: Date,
  t: CelestialArcTimes,
  isFriday?: boolean
): { key: AlarmPrayerKey | 'sunrise'; status: string; endsAt: string; progress: number } {
  const ms = now.getTime();
  const fajr = t.fajr.getTime();
  const sun = t.sunrise.getTime();
  const dhuhr = t.dhuhr.getTime();
  const asr = t.asr.getTime();
  const maghrib = t.maghrib.getTime();
  const isha = t.isha.getTime();
  const day = 86_400_000;

  const pct = (a: number, b: number) =>
    Math.max(0.08, Math.min(1, (ms - a) / Math.max(1, b - a)));

  if (ms >= fajr && ms < sun) {
    return {
      key: 'fajr',
      status: 'এখন ফজরের ওয়াক্ত',
      endsAt: `শেষ ${shortClockBn(t.sunrise)}`,
      progress: pct(fajr, sun),
    };
  }
  if (ms >= sun && ms < dhuhr) {
    return {
      key: 'sunrise',
      status: 'সকালের সময়',
      endsAt: `${isFriday ? 'জুমা' : 'যোহর'} ${shortClockBn(t.dhuhr)}`,
      progress: pct(sun, dhuhr),
    };
  }
  if (ms >= dhuhr && ms < asr) {
    return {
      key: isFriday ? 'jummah' : 'dhuhr',
      status: isFriday ? 'এখন জুমার ওয়াক্ত' : 'এখন যোহরের ওয়াক্ত',
      endsAt: `শেষ ${shortClockBn(t.asr)}`,
      progress: pct(dhuhr, asr),
    };
  }
  if (ms >= asr && ms < maghrib) {
    return {
      key: 'asr',
      status: 'এখন আসরের ওয়াক্ত',
      endsAt: `শেষ ${shortClockBn(t.maghrib)}`,
      progress: pct(asr, maghrib),
    };
  }
  if (ms >= maghrib && ms < isha) {
    return {
      key: 'maghrib',
      status: 'এখন মাগরিবের ওয়াক্ত',
      endsAt: `শেষ ${shortClockBn(t.isha)}`,
      progress: pct(maghrib, isha),
    };
  }
  const start = ms >= isha ? isha : isha - day;
  const end = ms >= isha ? fajr + day : fajr;
  return {
    key: 'isha',
    status: 'এখন এশার ওয়াক্ত',
    endsAt: `ফজর ${shortClockBn(t.fajr)}`,
    progress: pct(start, end),
  };
}

function getNextTargetDate(nextKey: AlarmPrayerKey, t: CelestialArcTimes): Date {
  if (nextKey === 'fajr') return t.fajr;
  if (nextKey === 'dhuhr' || nextKey === 'jummah') return t.dhuhr;
  if (nextKey === 'asr') return t.asr;
  if (nextKey === 'maghrib') return t.maghrib;
  return t.isha;
}

export function PrayerHeroCard({
  prayerName,
  nextKey,
  formattedTime,
  countdownText,
  isManual,
  isFriday,
  celestial,
  onPressHero,
}: PrayerHeroCardProps) {
  const { colors, isDark, fs } = useTheme();
  const { now } = celestial;
  const nowMs = now.getTime();

  const waqt = resolveCurrentWaqt(now, celestial, isFriday);
  const nextTarget = getNextTargetDate(nextKey, celestial);
  const adjustedTarget =
    nextTarget.getTime() > nowMs ? nextTarget : new Date(nextTarget.getTime() + 86_400_000);
  const remainText = compactRemainBn(adjustedTarget, now);

  const claySource = illustration(HERO_CLAY_ASSET[nextKey]) as ImageSourcePropType | null;

  const segments: { key: AlarmPrayerKey; label: string }[] = [
    { key: 'fajr', label: 'ফজর' },
    { key: isFriday ? 'jummah' : 'dhuhr', label: isFriday ? 'জুমা' : 'যোহর' },
    { key: 'asr', label: 'আসর' },
    { key: 'maghrib', label: 'মাগরিব' },
    { key: 'isha', label: 'এশা' },
  ];

  const activeSegIdx = segments.findIndex((s) => s.key === waqt.key);
  const nextSegIdx = segments.findIndex((s) => s.key === nextKey);

  return (
    <Pressable
      onPress={onPressHero}
      accessibilityRole="button"
      accessibilityLabel={`পরবর্তী নামাজ ${prayerName}, ${formattedTime}, ${countdownText}, সময় বদলাতে ট্যাপ করুন`}
      style={({ pressed }) => [
        styles.card,
        { backgroundColor: colors.surfaceCard },
        !isDark && styles.lightShadow,
        isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
        pressed && { opacity: 0.96, transform: [{ scale: 0.992 }] },
      ]}
    >
      {/* 1. Quiet Top Bar: Live Waqt (Left) + End Time (Right) */}
      <View style={[styles.topBar, { borderBottomColor: colors.hairline }]}>
        <View style={styles.liveRow}>
          <View
            style={[
              styles.liveDot,
              { backgroundColor: isDark ? colors.primary : colors.brandPine },
            ]}
          />
          <Text
            numberOfLines={1}
            style={[
              styles.liveText,
              { color: colors.secondaryText, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.4) },
            ]}
          >
            {waqt.status}
          </Text>
        </View>

        <Text
          style={[
            styles.endText,
            { color: colors.mutedText, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.4) },
          ]}
        >
          {waqt.endsAt}
        </Text>
      </View>

      {/* 2. Main Editorial Readout (Left) + Unboxed 3D Clay Sculpture (Right) */}
      <View style={styles.mainRow}>
        <View style={styles.copyCol}>
          <Text
            style={[
              styles.kicker,
              { color: colors.mutedText, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.4) },
            ]}
          >
            {isManual ? 'পরবর্তী নামাজ · ম্যানুয়াল' : 'পরবর্তী নামাজ'}
          </Text>

          <Text
            style={[
              styles.prayerTitle,
              { color: colors.onSurface, fontSize: fs(30), lineHeight: Math.round(fs(30) * 1.25) },
            ]}
          >
            {prayerName}
          </Text>

          <View style={styles.timeLine}>
            <Text
              style={[
                styles.timeText,
                { color: colors.onSurface, fontSize: fs(18), lineHeight: Math.round(fs(18) * 1.35) },
              ]}
            >
              {formattedTime}
            </Text>

            <View style={[styles.remainPill, { backgroundColor: colors.badgeSage }]}>
              <Text
                style={[
                  styles.remainPillText,
                  { color: colors.onBadgeSage, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.35) },
                ]}
              >
                {remainText}
              </Text>
            </View>
          </View>
        </View>

        {claySource ? (
          <Image
            source={claySource}
            style={styles.clayArt}
            resizeMode="contain"
            accessibilityIgnoresInvertColors
          />
        ) : null}
      </View>

      {/* 3. Clean 5-Waqt Proportional Day Progress Bar */}
      <View style={styles.trackerSection}>
        <View style={styles.barRow}>
          {segments.map((seg, idx) => {
            const isPast =
              activeSegIdx >= 0 ? idx < activeSegIdx : nextSegIdx > 0 && idx < nextSegIdx;
            const isCurrent = idx === activeSegIdx;
            return (
              <View key={seg.key} style={styles.segCol}>
                <View style={[styles.segTrack, { backgroundColor: colors.track }]}>
                  {isPast && (
                    <View
                      style={[
                        styles.segFill,
                        { width: '100%', backgroundColor: colors.brandPine },
                      ]}
                    />
                  )}
                  {isCurrent && (
                    <View
                      style={[
                        styles.segFill,
                        {
                          width: `${Math.round(waqt.progress * 100)}%`,
                          backgroundColor: colors.primary,
                        },
                      ]}
                    />
                  )}
                </View>

                <Text
                  numberOfLines={1}
                  style={[
                    styles.segLabel,
                    {
                      fontSize: fs(14),
                      color:
                        idx === nextSegIdx
                          ? colors.onSurface
                          : isCurrent
                            ? colors.secondaryText
                            : colors.mutedText,
                      fontFamily: idx === nextSegIdx ? fonts.bnBold : fonts.bnRegular,
                      fontWeight: idx === nextSegIdx ? '700' : '400',
                    },
                  ]}
                >
                  {seg.label}
                </Text>
              </View>
            );
          })}
        </View>
      </View>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    borderRadius: radius.card,
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.md + 2,
    paddingBottom: spacing.base,
    gap: spacing.base,
  },
  lightShadow: Platform.select({
    web: {
      boxShadow: '0 2px 8px rgba(18, 53, 36, 0.05), 0 12px 28px rgba(18, 53, 36, 0.07)',
    },
    default: {
      elevation: 2,
      shadowColor: '#123524',
      shadowOpacity: 0.07,
      shadowRadius: 18,
      shadowOffset: { width: 0, height: 6 },
    },
  }) as object,
  topBar: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: spacing.sm,
    paddingBottom: spacing.sm + 2,
    borderBottomWidth: 1,
  },
  liveRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 7,
    flexShrink: 1,
  },
  liveDot: {
    width: 7,
    height: 7,
    borderRadius: 4,
  },
  liveText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  endText: {
    fontFamily: fonts.bnRegular,
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
    flexShrink: 0,
  },
  mainRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: spacing.md,
  },
  copyCol: {
    flex: 1,
    minWidth: 0,
    gap: 2,
  },
  kicker: {
    fontFamily: fonts.bnRegular,
    includeFontPadding: true,
  },
  prayerTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
    marginTop: 1,
  },
  timeLine: {
    flexDirection: 'row',
    alignItems: 'center',
    flexWrap: 'wrap',
    gap: spacing.sm + 2,
    marginTop: 4,
  },
  timeText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  remainPill: {
    borderRadius: radius.pill,
    paddingHorizontal: 11,
    paddingVertical: 3,
  },
  remainPillText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  clayArt: {
    width: 86,
    height: 86,
    flexShrink: 0,
  },
  trackerSection: {
    paddingTop: 2,
  },
  barRow: {
    flexDirection: 'row',
    gap: 6,
  },
  segCol: {
    flex: 1,
    alignItems: 'center',
    gap: 6,
  },
  segTrack: {
    width: '100%',
    height: 5,
    borderRadius: radius.pill,
    overflow: 'hidden',
  },
  segFill: {
    height: '100%',
    borderRadius: radius.pill,
  },
  segLabel: {
    includeFontPadding: true,
    lineHeight: 18,
  },
});
