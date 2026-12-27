import React, { useEffect, useMemo, useState } from 'react';
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { MapPin } from 'lucide-react-native';
import { CALC_METHODS, PrayerKey, prayerTimesFor } from '../../src/prayer/calc';
import { useTheme } from '../../src/design-system/ThemeContext';
import { fonts, radius, spacing } from '../../src/design-system/tokens';
import {
  formatBanglaTime,
  formatCountdownBn,
} from '../../src/features/prayer-times/prayerFormat';
import {
  AlarmPrayerKey,
  resolveActivePlace,
  resolvePrayerDate,
  usePrayerTimesStore,
} from '../../src/features/prayer-times/usePrayerTimesStore';
import { PrayerHeroCard } from '../../src/features/prayer-times/components/PrayerHeroCard';
import { PrayerRowItem, PrayerRowList } from '../../src/features/prayer-times/components/PrayerRowList';
import { JummahCard } from '../../src/features/prayer-times/components/JummahCard';
import { PrayerEditSheet } from '../../src/features/prayer-times/components/PrayerEditSheet';
import { CityPickerSheet } from '../../src/features/prayer-times/components/CityPickerSheet';

const DAILY_META: { key: PrayerKey; nameBn: string; assetKey: string }[] = [
  { key: 'fajr', nameBn: 'ফজর', assetKey: 'fajr_dawn_clay' },
  { key: 'dhuhr', nameBn: 'যোহর', assetKey: 'dhuhr_sun_clay' },
  { key: 'asr', nameBn: 'আসর', assetKey: 'asr_afternoon_clay' },
  { key: 'maghrib', nameBn: 'মাগরিব', assetKey: 'maghrib_sunset_clay' },
  { key: 'isha', nameBn: 'এশা', assetKey: 'isha_night_clay' },
];

const JUMMAH_META: { key: AlarmPrayerKey; nameBn: string; assetKey: string } = {
  key: 'jummah',
  nameBn: 'জুমা',
  assetKey: 'prayer_hero_clay',
};

export default function PrayerTimesTab() {
  const { colors, fs } = useTheme();
  const {
    settings,
    hydrated,
    saveError,
    reload,
    selectCity,
    setDetectedLocation,
    togglePrayer,
    savePrayerAlarm,
    resetPrayerAlarm,
  } = usePrayerTimesStore();

  const [now, setNow] = useState(() => new Date());
  const [cityOpen, setCityOpen] = useState(false);
  const [editingKey, setEditingKey] = useState<AlarmPrayerKey | null>(null);

  useEffect(() => {
    const timer = setInterval(() => setNow(new Date()), 30_000);
    return () => clearInterval(timer);
  }, []);

  const activeLocation = useMemo(() => resolveActivePlace(settings), [settings]);
  const dayKey = now.toDateString();
  const isFriday = now.getDay() === 5;

  const rawTimes = useMemo(
    () => prayerTimesFor(activeLocation.place, now, settings.calcMethod, settings.asrMadhab),
    [activeLocation.place, dayKey, settings.calcMethod, settings.asrMadhab] // eslint-disable-line react-hooks/exhaustive-deps
  );
  const tomorrowTimes = useMemo(
    () =>
      prayerTimesFor(
        activeLocation.place,
        new Date(now.getTime() + 86_400_000),
        settings.calcMethod,
        settings.asrMadhab
      ),
    [activeLocation.place, dayKey, settings.calcMethod, settings.asrMadhab] // eslint-disable-line react-hooks/exhaustive-deps
  );

  const adjusted = useMemo(() => {
    const out: Record<AlarmPrayerKey, Date> = {
      fajr: resolvePrayerDate(rawTimes.fajr, settings.prayers.fajr),
      dhuhr: resolvePrayerDate(rawTimes.dhuhr, settings.prayers.dhuhr),
      asr: resolvePrayerDate(rawTimes.asr, settings.prayers.asr),
      maghrib: resolvePrayerDate(rawTimes.maghrib, settings.prayers.maghrib),
      isha: resolvePrayerDate(rawTimes.isha, settings.prayers.isha),
      jummah: resolvePrayerDate(rawTimes.dhuhr, settings.prayers.jummah),
    };
    return out;
  }, [rawTimes, settings.prayers]);

  const sequenceMeta: { key: AlarmPrayerKey; nameBn: string; assetKey: string }[] = isFriday
    ? [DAILY_META[0], JUMMAH_META, DAILY_META[2], DAILY_META[3], DAILY_META[4]]
    : DAILY_META;

  const nextMeta = sequenceMeta.find((p) => adjusted[p.key] > now) ?? sequenceMeta[0];
  const nextTime =
    adjusted[nextMeta.key] > now
      ? adjusted[nextMeta.key]
      : resolvePrayerDate(
          nextMeta.key === 'jummah' ? tomorrowTimes.dhuhr : tomorrowTimes[nextMeta.key],
          settings.prayers[nextMeta.key]
        );

  const rows: PrayerRowItem[] = DAILY_META.map((p) => {
    const cfg = settings.prayers[p.key];
    return {
      key: p.key,
      nameBn: p.nameBn,
      assetKey: p.assetKey,
      formattedTime: formatBanglaTime(adjusted[p.key]),
      isNext: p.key === nextMeta.key,
      enabled: cfg.enabled,
      timeMode: cfg.timeMode,
      offsetMinutes: cfg.offsetMinutes,
      reminderBeforeMinutes: cfg.reminderBeforeMinutes,
      label: cfg.label,
    };
  });

  const allEditable: { key: AlarmPrayerKey; nameBn: string; assetKey: string }[] = [
    ...DAILY_META,
    JUMMAH_META,
  ];
  const editingMeta = editingKey ? allEditable.find((p) => p.key === editingKey) ?? null : null;

  const methodLabel =
    settings.calcMethod === 'karachi'
      ? 'করাচি নিয়ম'
      : CALC_METHODS.find((m) => m.id === settings.calcMethod)?.nameBn ?? 'করাচি নিয়ম';
  const madhabLabel = settings.asrMadhab === 'hanafi' ? 'হানাফি আসর' : 'শাফেয়ী আসর';

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: colors.surface }]} edges={['top', 'left', 'right']}>
      <ScrollView
        style={{ backgroundColor: colors.surface }}
        contentContainerStyle={styles.container}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.header}>
          <Text
            style={[
              styles.title,
              { color: colors.onSurface, fontSize: fs(23), lineHeight: Math.round(fs(23) * 1.4) },
            ]}
          >
            আজকের নামাজের সময়
          </Text>

          <Pressable
            onPress={() => setCityOpen(true)}
            accessibilityRole="button"
            accessibilityLabel={`অবস্থান বদলান, বর্তমান: ${activeLocation.cityOnly}`}
            style={({ pressed }) => [
              styles.locPill,
              { backgroundColor: colors.surfaceCard, borderColor: colors.hairline },
              pressed && { backgroundColor: colors.surfaceRecessed },
            ]}
          >
            <MapPin size={16} strokeWidth={1.75} color={colors.brandPine} />
            <Text
              numberOfLines={1}
              style={[
                styles.locLabel,
                { color: colors.onSurface, fontSize: fs(14.5), lineHeight: Math.round(fs(14.5) * 1.35) },
              ]}
            >
              {activeLocation.cityOnly}
            </Text>
          </Pressable>
        </View>

        {saveError && (
          <View style={[styles.errorBanner, { backgroundColor: colors.destructiveBg }]}>
            <Text
              style={[
                styles.errorText,
                { color: colors.destructiveInk, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.5) },
              ]}
            >
              {saveError}
            </Text>
            <Pressable onPress={reload} accessibilityRole="button" style={styles.retryBtn}>
              <Text style={[styles.retryText, { color: colors.destructiveInk, fontSize: fs(14) }]}>
                আবার চেষ্টা করুন
              </Text>
            </Pressable>
          </View>
        )}

        {!hydrated ? (
          <View style={styles.skeletonStack}>
            <View style={[styles.skelHero, { backgroundColor: colors.surfaceRecessed }]} />
            <View style={[styles.skelList, { backgroundColor: colors.surfaceRecessed }]} />
          </View>
        ) : (
          <>
            <PrayerHeroCard
              prayerName={nextMeta.nameBn}
              nextKey={nextMeta.key}
              formattedTime={formatBanglaTime(nextTime)}
              countdownText={formatCountdownBn(nextTime, now)}
              isManual={settings.prayers[nextMeta.key].timeMode === 'manual'}
              isFriday={isFriday}
              celestial={{
                now,
                fajr: adjusted.fajr,
                sunrise: rawTimes.sunrise,
                dhuhr: adjusted.dhuhr,
                asr: adjusted.asr,
                maghrib: adjusted.maghrib,
                isha: adjusted.isha,
              }}
              onPressHero={() => setEditingKey(nextMeta.key)}
            />

            <PrayerRowList
              rows={rows}
              sunriseFormatted={formatBanglaTime(rawTimes.sunrise)}
              onTogglePrayer={togglePrayer}
              onPressRow={(key) => setEditingKey(key)}
            />

            <JummahCard
              formattedTime={formatBanglaTime(adjusted.jummah)}
              enabled={settings.prayers.jummah.enabled}
              reminderBeforeMinutes={settings.prayers.jummah.reminderBeforeMinutes}
              label={settings.prayers.jummah.label}
              isTodayJummah={isFriday}
              onToggle={() => togglePrayer('jummah')}
              onPress={() => setEditingKey('jummah')}
            />

            <Text
              style={[
                styles.footerNote,
                { color: colors.mutedText, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.55) },
              ]}
            >
              {methodLabel} · {madhabLabel} · সময় বদলাতে যেকোনো ওয়াক্তে ট্যাপ করুন
            </Text>
          </>
        )}
      </ScrollView>

      <CityPickerSheet
        visible={cityOpen}
        locationMode={settings.locationMode}
        selectedCityId={settings.cityId}
        customLocation={settings.customLocation}
        onSelectCity={selectCity}
        onSetLocation={setDetectedLocation}
        onClose={() => setCityOpen(false)}
      />

      {editingMeta && (
        <PrayerEditSheet
          visible
          prayerName={editingMeta.nameBn}
          baseTime={editingMeta.key === 'jummah' ? rawTimes.dhuhr : rawTimes[editingMeta.key]}
          config={settings.prayers[editingMeta.key]}
          onClose={() => setEditingKey(null)}
          onSave={(nextConfig) => savePrayerAlarm(editingMeta.key, nextConfig)}
          onReset={() => resetPrayerAlarm(editingMeta.key)}
        />
      )}
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: {
    flex: 1,
  },
  container: {
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.md,
    paddingBottom: spacing.xl,
    gap: spacing.base,
    maxWidth: 560,
    width: '100%',
    alignSelf: 'center',
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: spacing.md,
  },
  title: {
    flex: 1,
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  locPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    minHeight: 42,
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: radius.pill,
    borderWidth: 1,
    maxWidth: '46%',
  },
  locLabel: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  errorBanner: {
    borderRadius: radius.row,
    padding: spacing.base,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: spacing.md,
  },
  errorText: {
    flex: 1,
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  retryBtn: {
    minHeight: 40,
    justifyContent: 'center',
    paddingHorizontal: spacing.sm,
  },
  retryText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    textDecorationLine: 'underline',
  },
  skeletonStack: {
    gap: spacing.base,
  },
  skelHero: {
    height: 196,
    borderRadius: radius.card,
  },
  skelList: {
    height: 360,
    borderRadius: radius.card,
  },
  footerNote: {
    fontFamily: fonts.bnRegular,
    textAlign: 'center',
    includeFontPadding: true,
  },
});
