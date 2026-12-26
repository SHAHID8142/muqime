import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { AsrMadhabId, CalcMethodId, Place, PrayerKey } from '../../prayer/calc';
import { storage } from '../../core/storage/storage';
import { DEFAULT_CITY, findCityById } from './data/cities';

const STORAGE_KEY = 'muqime:prayer-times:v4';
const LEGACY_V3_KEY = 'muqime:prayer-times:v3';

export type AlarmPrayerKey = PrayerKey | 'jummah';
export type RingtoneMode =
  | 'dawn_chime'
  | 'sanctuary_bell'
  | 'soft_mist'
  | 'adhan_makkah'
  | 'adhan_madinah'
  | 'vibrate_only'
  | 'silent'
  | 'custom';
export type ReminderOffset = 0 | 5 | 10 | 15;
export type SnoozeMinutes = 0 | 5 | 10 | 15;
export type AutoSilenceMinutes = 1 | 3 | 5;
export type TimeMode = 'auto' | 'manual';
export type LocationMode = 'city' | 'gps' | 'custom';

/** 0=Sun, 1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat */
export type WeekdayIndex = 0 | 1 | 2 | 3 | 4 | 5 | 6;

export interface CustomLocation extends Place {
  regionBn: string;
}

export interface PrayerAlarmConfig {
  enabled: boolean;
  timeMode: TimeMode;
  offsetMinutes: number;
  manualHour: number | null;
  manualMinute: number | null;
  reminderBeforeMinutes: ReminderOffset;
  ringtone: RingtoneMode;
  customRingtoneName: string | null;
  customRingtoneUri: string | null;
  snoozeMinutes: SnoozeMinutes;
  repeatDays: WeekdayIndex[];
  gradualVolume: boolean;
  autoSilenceMinutes: AutoSilenceMinutes;
  vibrate: boolean;
  label: string;
}

export interface PrayerTimesSettings {
  schemaVersion: 4;
  locationMode: LocationMode;
  cityId: string;
  customLocation: CustomLocation | null;
  calcMethod: CalcMethodId;
  asrMadhab: AsrMadhabId;
  prayers: Record<AlarmPrayerKey, PrayerAlarmConfig>;
}

const ALL_DAYS: WeekdayIndex[] = [6, 0, 1, 2, 3, 4, 5];

const DEFAULT_PRAYER_CONFIG: PrayerAlarmConfig = {
  enabled: true,
  timeMode: 'auto',
  offsetMinutes: 0,
  manualHour: null,
  manualMinute: null,
  reminderBeforeMinutes: 0,
  ringtone: 'dawn_chime',
  customRingtoneName: null,
  customRingtoneUri: null,
  snoozeMinutes: 5,
  repeatDays: ALL_DAYS,
  gradualVolume: true,
  autoSilenceMinutes: 3,
  vibrate: true,
  label: '',
};

const DEFAULT_JUMMAH_CONFIG: PrayerAlarmConfig = {
  ...DEFAULT_PRAYER_CONFIG,
  timeMode: 'manual',
  manualHour: 13,
  manualMinute: 15,
  reminderBeforeMinutes: 15,
  repeatDays: [5],
  label: 'জুমাবার',
};

function makeDefaultSettings(): PrayerTimesSettings {
  return {
    schemaVersion: 4,
    locationMode: 'city',
    cityId: DEFAULT_CITY.id,
    customLocation: null,
    calcMethod: 'karachi',
    asrMadhab: 'hanafi',
    prayers: {
      fajr: { ...DEFAULT_PRAYER_CONFIG },
      dhuhr: { ...DEFAULT_PRAYER_CONFIG },
      asr: { ...DEFAULT_PRAYER_CONFIG },
      maghrib: { ...DEFAULT_PRAYER_CONFIG },
      isha: { ...DEFAULT_PRAYER_CONFIG },
      jummah: { ...DEFAULT_JUMMAH_CONFIG },
    },
  };
}

const ALL_KEYS: AlarmPrayerKey[] = ['fajr', 'dhuhr', 'asr', 'maghrib', 'isha', 'jummah'];

function mergePrayerConfig(
  raw: Partial<PrayerAlarmConfig> | undefined,
  fallback: PrayerAlarmConfig = DEFAULT_PRAYER_CONFIG
): PrayerAlarmConfig {
  const validRingtone: RingtoneMode =
    raw?.ringtone === 'dawn_chime' ||
    raw?.ringtone === 'sanctuary_bell' ||
    raw?.ringtone === 'soft_mist' ||
    raw?.ringtone === 'adhan_makkah' ||
    raw?.ringtone === 'adhan_madinah' ||
    raw?.ringtone === 'vibrate_only' ||
    raw?.ringtone === 'silent' ||
    raw?.ringtone === 'custom'
      ? raw.ringtone
      : fallback.ringtone;

  const validDays =
    Array.isArray(raw?.repeatDays) && raw.repeatDays.length > 0
      ? (raw.repeatDays.filter((d) => d >= 0 && d <= 6) as WeekdayIndex[])
      : fallback.repeatDays;

  return {
    enabled: typeof raw?.enabled === 'boolean' ? raw.enabled : fallback.enabled,
    timeMode: raw?.timeMode === 'manual' ? 'manual' : raw?.timeMode === 'auto' ? 'auto' : fallback.timeMode,
    offsetMinutes:
      typeof raw?.offsetMinutes === 'number'
        ? Math.max(-30, Math.min(30, raw.offsetMinutes))
        : fallback.offsetMinutes,
    manualHour:
      typeof raw?.manualHour === 'number' && raw.manualHour >= 0 && raw.manualHour <= 23
        ? raw.manualHour
        : fallback.manualHour,
    manualMinute:
      typeof raw?.manualMinute === 'number' && raw.manualMinute >= 0 && raw.manualMinute <= 59
        ? raw.manualMinute
        : fallback.manualMinute,
    reminderBeforeMinutes:
      raw?.reminderBeforeMinutes === 5 ||
      raw?.reminderBeforeMinutes === 10 ||
      raw?.reminderBeforeMinutes === 15 ||
      raw?.reminderBeforeMinutes === 0
        ? raw.reminderBeforeMinutes
        : fallback.reminderBeforeMinutes,
    ringtone: validRingtone,
    customRingtoneName:
      typeof raw?.customRingtoneName === 'string' ? raw.customRingtoneName : fallback.customRingtoneName,
    customRingtoneUri:
      typeof raw?.customRingtoneUri === 'string' ? raw.customRingtoneUri : fallback.customRingtoneUri,
    snoozeMinutes:
      raw?.snoozeMinutes === 0 ||
      raw?.snoozeMinutes === 5 ||
      raw?.snoozeMinutes === 10 ||
      raw?.snoozeMinutes === 15
        ? raw.snoozeMinutes
        : fallback.snoozeMinutes,
    repeatDays: validDays,
    gradualVolume:
      typeof raw?.gradualVolume === 'boolean' ? raw.gradualVolume : fallback.gradualVolume,
    autoSilenceMinutes:
      raw?.autoSilenceMinutes === 1 || raw?.autoSilenceMinutes === 3 || raw?.autoSilenceMinutes === 5
        ? raw.autoSilenceMinutes
        : fallback.autoSilenceMinutes,
    vibrate: typeof raw?.vibrate === 'boolean' ? raw.vibrate : fallback.vibrate,
    label:
      typeof raw?.label === 'string'
        ? (raw.label === 'শুক্রবার' ? 'জুমাবার' : raw.label).slice(0, 40)
        : fallback.label,
  };
}

export function resolvePrayerDate(baseDate: Date, config: PrayerAlarmConfig): Date {
  if (config.timeMode === 'manual' && config.manualHour !== null && config.manualMinute !== null) {
    const d = new Date(baseDate.getTime());
    d.setHours(config.manualHour, config.manualMinute, 0, 0);
    return d;
  }
  if (!config.offsetMinutes) return baseDate;
  return new Date(baseDate.getTime() + config.offsetMinutes * 60_000);
}

export function resolveActivePlace(settings: PrayerTimesSettings): {
  place: Place;
  cityOnly: string;
  fullLabel: string;
  isGps: boolean;
} {
  if ((settings.locationMode === 'gps' || settings.locationMode === 'custom') && settings.customLocation) {
    const cleanCity = settings.customLocation.name.replace(/\s*\(অটো\)$/, '');
    return {
      place: settings.customLocation,
      cityOnly: cleanCity,
      fullLabel: settings.customLocation.regionBn
        ? `${settings.customLocation.name}, ${settings.customLocation.regionBn}`
        : settings.customLocation.name,
      isGps: settings.locationMode === 'gps',
    };
  }
  const city = findCityById(settings.cityId);
  return {
    place: city,
    cityOnly: city.name,
    fullLabel: `${city.name}, ${city.regionBn}`,
    isGps: false,
  };
}

interface PrayerTimesContextValue {
  settings: PrayerTimesSettings;
  hydrated: boolean;
  saveError: string | null;
  reload: () => Promise<void>;
  selectCity: (cityId: string) => void;
  setDetectedLocation: (loc: CustomLocation, mode: 'gps' | 'custom') => void;
  setCalcMethod: (method: CalcMethodId) => void;
  setAsrMadhab: (madhab: AsrMadhabId) => void;
  togglePrayer: (key: AlarmPrayerKey) => void;
  savePrayerAlarm: (key: AlarmPrayerKey, nextConfig: PrayerAlarmConfig) => void;
  resetPrayerAlarm: (key: AlarmPrayerKey) => void;
  resetAllSettings: () => void;
}

const PrayerTimesContext = createContext<PrayerTimesContextValue | null>(null);

export function PrayerTimesProvider({ children }: { children: React.ReactNode }) {
  const [settings, setSettings] = useState<PrayerTimesSettings>(makeDefaultSettings);
  const [hydrated, setHydrated] = useState(false);
  const [saveError, setSaveError] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      const rawV4 = await storage.getItem(STORAGE_KEY);
      if (rawV4) {
        const parsed = JSON.parse(rawV4) as Partial<PrayerTimesSettings>;
        const defaults = makeDefaultSettings();
        const prayers = { ...defaults.prayers };
        for (const k of ALL_KEYS) {
          prayers[k] = mergePrayerConfig(
            parsed.prayers?.[k],
            k === 'jummah' ? DEFAULT_JUMMAH_CONFIG : DEFAULT_PRAYER_CONFIG
          );
        }
        setSettings({
          schemaVersion: 4,
          locationMode:
            parsed.locationMode === 'gps' || parsed.locationMode === 'custom'
              ? parsed.locationMode
              : 'city',
          cityId: typeof parsed.cityId === 'string' ? parsed.cityId : defaults.cityId,
          customLocation: parsed.customLocation ?? null,
          calcMethod:
            parsed.calcMethod === 'mwl' ||
            parsed.calcMethod === 'isna' ||
            parsed.calcMethod === 'umm_al_qura' ||
            parsed.calcMethod === 'egyptian'
              ? parsed.calcMethod
              : 'karachi',
          asrMadhab: parsed.asrMadhab === 'shafi' ? 'shafi' : 'hanafi',
          prayers,
        });
        setSaveError(null);
        return;
      }

      const rawV3 = await storage.getItem(LEGACY_V3_KEY);
      if (rawV3) {
        const v3 = JSON.parse(rawV3) as Partial<PrayerTimesSettings>;
        const defaults = makeDefaultSettings();
        const prayers = { ...defaults.prayers };
        for (const k of ALL_KEYS) {
          prayers[k] = mergePrayerConfig(
            v3.prayers?.[k],
            k === 'jummah' ? DEFAULT_JUMMAH_CONFIG : DEFAULT_PRAYER_CONFIG
          );
        }
        const migrated: PrayerTimesSettings = {
          ...defaults,
          locationMode:
            v3.locationMode === 'gps' || v3.locationMode === 'custom' ? v3.locationMode : 'city',
          cityId: typeof v3.cityId === 'string' ? v3.cityId : defaults.cityId,
          customLocation: v3.customLocation ?? null,
          prayers,
        };
        setSettings(migrated);
        await storage.setItem(STORAGE_KEY, JSON.stringify(migrated));
      }
      setSaveError(null);
    } catch {
      setSaveError('সংরক্ষিত সেটিংস পড়া যায়নি — ডিফল্ট চালু আছে।');
    } finally {
      setHydrated(true);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const update = useCallback((updater: (prev: PrayerTimesSettings) => PrayerTimesSettings) => {
    setSettings((prev) => {
      const next = updater(prev);
      storage
        .setItem(STORAGE_KEY, JSON.stringify(next))
        .then(() => setSaveError(null))
        .catch(() => setSaveError('ফোনে সংরক্ষণ করা যায়নি।'));
      return next;
    });
  }, []);

  const selectCity = useCallback(
    (cityId: string) => {
      update((prev) => ({ ...prev, locationMode: 'city', cityId, customLocation: null }));
    },
    [update]
  );

  const setDetectedLocation = useCallback(
    (loc: CustomLocation, mode: 'gps' | 'custom') => {
      update((prev) => ({ ...prev, locationMode: mode, customLocation: loc }));
    },
    [update]
  );

  const setCalcMethod = useCallback(
    (calcMethod: CalcMethodId) => {
      update((prev) => ({ ...prev, calcMethod }));
    },
    [update]
  );

  const setAsrMadhab = useCallback(
    (asrMadhab: AsrMadhabId) => {
      update((prev) => ({ ...prev, asrMadhab }));
    },
    [update]
  );

  const togglePrayer = useCallback(
    (key: AlarmPrayerKey) => {
      update((prev) => ({
        ...prev,
        prayers: {
          ...prev.prayers,
          [key]: { ...prev.prayers[key], enabled: !prev.prayers[key].enabled },
        },
      }));
    },
    [update]
  );

  const savePrayerAlarm = useCallback(
    (key: AlarmPrayerKey, nextConfig: PrayerAlarmConfig) => {
      const fallback = key === 'jummah' ? DEFAULT_JUMMAH_CONFIG : DEFAULT_PRAYER_CONFIG;
      const merged = mergePrayerConfig(
        {
          ...nextConfig,
          enabled: nextConfig.ringtone === 'silent' ? false : nextConfig.enabled,
        },
        fallback
      );
      update((prev) => ({
        ...prev,
        prayers: {
          ...prev.prayers,
          [key]: merged,
        },
      }));
    },
    [update]
  );

  const resetPrayerAlarm = useCallback(
    (key: AlarmPrayerKey) => {
      const fallback = key === 'jummah' ? DEFAULT_JUMMAH_CONFIG : DEFAULT_PRAYER_CONFIG;
      update((prev) => ({
        ...prev,
        prayers: {
          ...prev.prayers,
          [key]: { ...fallback },
        },
      }));
    },
    [update]
  );

  const resetAllSettings = useCallback(() => {
    const fresh = makeDefaultSettings();
    setSettings(fresh);
    storage
      .setItem(STORAGE_KEY, JSON.stringify(fresh))
      .then(() => setSaveError(null))
      .catch(() => setSaveError('ফোনে সংরক্ষণ করা যায়নি।'));
  }, []);

  return React.createElement(
    PrayerTimesContext.Provider,
    {
      value: {
        settings,
        hydrated,
        saveError,
        reload: load,
        selectCity,
        setDetectedLocation,
        setCalcMethod,
        setAsrMadhab,
        togglePrayer,
        savePrayerAlarm,
        resetPrayerAlarm,
        resetAllSettings,
      },
    },
    children
  );
}

export function usePrayerTimesStore(): PrayerTimesContextValue {
  const ctx = useContext(PrayerTimesContext);
  if (!ctx) throw new Error('usePrayerTimesStore must be used inside PrayerTimesProvider');
  return ctx;
}
