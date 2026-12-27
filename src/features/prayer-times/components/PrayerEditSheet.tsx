import React, { useEffect, useMemo, useState } from 'react';
import {
  Modal,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import * as DocumentPicker from 'expo-document-picker';
import {
  Bell,
  Check,
  Clock,
  Play,
  RotateCcw,
  Square,
  Upload,
  Vibrate,
  Volume2,
  X,
} from 'lucide-react-native';
import { useTheme } from '../../../design-system/ThemeContext';
import { fonts, radius, spacing } from '../../../design-system/tokens';
import {
  AutoSilenceMinutes,
  PrayerAlarmConfig,
  ReminderOffset,
  resolvePrayerDate,
  RingtoneMode,
  SnoozeMinutes,
  TimeMode,
  WeekdayIndex,
} from '../usePrayerTimesStore';
import { formatBanglaTime, toBanglaDigits } from '../prayerFormat';
import { UnifiedTimeWheel } from './WheelDialPicker';
import { playSoundPreview, stopSoundPreview } from '../soundPreview';

interface PrayerEditSheetProps {
  visible: boolean;
  prayerName: string;
  baseTime: Date | null;
  config: PrayerAlarmConfig;
  onClose: () => void;
  onSave: (next: PrayerAlarmConfig) => void;
  onReset: () => void;
}

const REMINDER_OPTIONS: { value: ReminderOffset; label: string }[] = [
  { value: 0, label: 'ঠিক সময়ে' },
  { value: 5, label: '৫ মি আগে' },
  { value: 10, label: '১০ মি আগে' },
  { value: 15, label: '১৫ মি আগে' },
];

const SOUND_CATALOG: { id: RingtoneMode; title: string; subtitle: string; playable: boolean }[] = [
  { id: 'dawn_chime', title: 'প্রশান্ত ফজর টোন', subtitle: 'মৃদু সুরেলা ঘণ্টি (ডিফল্ট)', playable: true },
  { id: 'sanctuary_bell', title: 'মসজিদের প্রশান্ত সুর', subtitle: 'গভীর ও শান্ত ধাতব টোন', playable: true },
  { id: 'soft_mist', title: 'মৃদু প্রকৃতি সুর', subtitle: 'নরম সুরে জাগানোর জন্য', playable: true },
  { id: 'adhan_makkah', title: 'মক্কার আজান', subtitle: 'লাইসেন্সড অডিও শীঘ্রই যুক্ত হবে', playable: false },
  { id: 'adhan_madinah', title: 'মদিনার আজান', subtitle: 'লাইসেন্সড অডিও শীঘ্রই যুক্ত হবে', playable: false },
  { id: 'vibrate_only', title: 'শুধু ভাইব্রেশন', subtitle: 'কোনো শব্দ ছাড়া শুধু কম্পন', playable: false },
  { id: 'silent', title: 'নীরব', subtitle: 'অ্যালার্ট বন্ধ থাকবে', playable: false },
];

const SNOOZE_OPTIONS: { value: SnoozeMinutes; label: string }[] = [
  { value: 0, label: 'বন্ধ' },
  { value: 5, label: '৫ মি' },
  { value: 10, label: '১০ মি' },
  { value: 15, label: '১৫ মি' },
];

const AUTO_SILENCE_OPTIONS: { value: AutoSilenceMinutes; label: string }[] = [
  { value: 1, label: '১ মি' },
  { value: 3, label: '৩ মি' },
  { value: 5, label: '৫ মি' },
];

const WEEKDAYS: { index: WeekdayIndex; short: string }[] = [
  { index: 6, short: 'শনি' },
  { index: 0, short: 'রবি' },
  { index: 1, short: 'সোম' },
  { index: 2, short: 'মঙ্গল' },
  { index: 3, short: 'বুধ' },
  { index: 4, short: 'বৃহঃ' },
  { index: 5, short: 'জুমা' },
];

export function PrayerEditSheet({
  visible,
  prayerName,
  baseTime,
  config,
  onClose,
  onSave,
  onReset,
}: PrayerEditSheetProps) {
  const { colors, isDark, fs } = useTheme();
  const [draft, setDraft] = useState<PrayerAlarmConfig>(config);
  const [playingId, setPlayingId] = useState<RingtoneMode | null>(null);
  const [pickError, setPickError] = useState<string | null>(null);

  const hourItems = useMemo(
    () =>
      Array.from({ length: 12 }, (_, i) => ({
        value: i + 1,
        label: toBanglaDigits(String(i + 1).padStart(2, '0')),
      })),
    []
  );

  const minuteItems = useMemo(
    () =>
      Array.from({ length: 60 }, (_, i) => ({
        value: i,
        label: toBanglaDigits(String(i).padStart(2, '0')),
      })),
    []
  );

  useEffect(() => {
    if (visible) {
      const baseH = baseTime ? baseTime.getHours() : 5;
      const baseM = baseTime ? baseTime.getMinutes() : 0;
      setDraft({
        ...config,
        manualHour: config.manualHour ?? baseH,
        manualMinute: config.manualMinute ?? baseM,
      });
      setPickError(null);
    }
    return () => {
      stopSoundPreview();
      setPlayingId(null);
    };
  }, [visible, config, baseTime]);

  const effectiveTime = baseTime ? resolvePrayerDate(baseTime, draft) : null;
  const previewLabel = effectiveTime ? formatBanglaTime(effectiveTime) : '';
  const autoTimeLabel = baseTime ? formatBanglaTime(baseTime) : '';

  const mHour = draft.manualHour ?? 5;
  const mMin = draft.manualMinute ?? 0;
  const hour12 = mHour % 12 || 12;
  const isPm = mHour >= 12;

  const setTimeMode = (mode: TimeMode) => {
    setDraft((prev) => ({
      ...prev,
      timeMode: mode,
      manualHour: prev.manualHour ?? (baseTime ? baseTime.getHours() : 5),
      manualMinute: prev.manualMinute ?? (baseTime ? baseTime.getMinutes() : 0),
    }));
  };

  const setHour12 = (h12: number) => {
    const h24 = isPm ? (h12 === 12 ? 12 : h12 + 12) : h12 === 12 ? 0 : h12;
    setDraft((prev) => ({ ...prev, timeMode: 'manual', manualHour: h24 }));
  };

  const setMinuteVal = (min: number) => {
    setDraft((prev) => ({ ...prev, timeMode: 'manual', manualMinute: min }));
  };

  const toggleAmPm = (toPm: boolean) => {
    setDraft((prev) => {
      const curr = prev.manualHour ?? 5;
      const base12 = curr % 12;
      return { ...prev, timeMode: 'manual', manualHour: toPm ? base12 + 12 : base12 };
    });
  };

  const toggleDay = (day: WeekdayIndex) => {
    setDraft((prev) => {
      const exists = prev.repeatDays.includes(day);
      if (exists && prev.repeatDays.length === 1) return prev; // Keep at least 1 day
      const next = exists
        ? prev.repeatDays.filter((d) => d !== day)
        : [...prev.repeatDays, day];
      return { ...prev, repeatDays: next };
    });
  };

  const handlePickRingtone = async () => {
    setPickError(null);
    try {
      const res = await DocumentPicker.getDocumentAsync({
        type: 'audio/*',
        copyToCacheDirectory: true,
      });
      if (res.canceled || !res.assets?.length) return;
      const file = res.assets[0];
      setDraft((prev) => ({
        ...prev,
        ringtone: 'custom',
        customRingtoneName: file.name,
        customRingtoneUri: file.uri,
        enabled: true,
      }));
    } catch {
      setPickError('অডিও ফাইল বাছাই করা যায়নি — আবার চেষ্টা করুন।');
    }
  };

  const handlePreviewSound = (id: RingtoneMode, customUri?: string | null) => {
    if (playingId === id) {
      stopSoundPreview();
      setPlayingId(null);
      return;
    }
    const started = playSoundPreview(id, customUri, () => setPlayingId(null));
    setPlayingId(started ? id : null);
  };

  const offsetSign = draft.offsetMinutes > 0 ? '+' : draft.offsetMinutes < 0 ? '−' : '';
  const offsetText = `${offsetSign}${toBanglaDigits(Math.abs(draft.offsetMinutes))} মিনিট`;

  const isCustomized =
    draft.timeMode === 'manual' ||
    draft.offsetMinutes !== 0 ||
    draft.reminderBeforeMinutes !== 0 ||
    draft.ringtone !== 'dawn_chime' ||
    draft.snoozeMinutes !== 5 ||
    !draft.vibrate ||
    !draft.gradualVolume ||
    draft.autoSilenceMinutes !== 3 ||
    draft.label.trim().length > 0;

  return (
    <Modal visible={visible} transparent animationType="slide" onRequestClose={onClose}>
      <Pressable style={styles.backdrop} onPress={onClose}>
        <Pressable
          onPress={(e) => e.stopPropagation?.()}
          style={[
            styles.sheet,
            { backgroundColor: colors.surfaceCard },
            isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
          ]}
        >
          <View style={[styles.grab, { backgroundColor: colors.track }]} />

          <View style={styles.header}>
            <View style={{ flex: 1 }}>
              <Text
                style={[
                  styles.title,
                  { color: colors.onSurface, fontSize: fs(20), lineHeight: Math.round(fs(20) * 1.45) },
                ]}
              >
                {prayerName} — অ্যালার্ম ও সময়
              </Text>
              <Text
                style={[
                  styles.subtitle,
                  { color: colors.secondaryText, fontSize: fs(14.5), lineHeight: Math.round(fs(14.5) * 1.5) },
                ]}
              >
                নির্বাচিত সময়: {previewLabel} {draft.timeMode === 'manual' ? '(ম্যানুয়াল)' : '(অটো)'}
              </Text>
            </View>
            <Pressable
              onPress={onClose}
              accessibilityRole="button"
              accessibilityLabel="বন্ধ করুন"
              style={[styles.closeBtn, { backgroundColor: colors.surfaceRecessed }]}
            >
              <X size={20} strokeWidth={1.75} color={colors.onSurface} />
            </Pressable>
          </View>

          <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.scrollBody}>
            {/* 1. Time Mode Segmented Control */}
            <View style={[styles.segmented, { backgroundColor: colors.surfaceRecessed }]}>
              <Pressable
                onPress={() => setTimeMode('auto')}
                accessibilityRole="tab"
                accessibilityState={{ selected: draft.timeMode === 'auto' }}
                style={[
                  styles.segBtn,
                  draft.timeMode === 'auto' && { backgroundColor: colors.brandPine },
                ]}
              >
                <Text
                  style={[
                    styles.segText,
                    {
                      color: draft.timeMode === 'auto' ? colors.onBrandPine : colors.secondaryText,
                      fontSize: fs(14.5),
                    },
                  ]}
                >
                  অটো হিসাব
                </Text>
              </Pressable>
              <Pressable
                onPress={() => setTimeMode('manual')}
                accessibilityRole="tab"
                accessibilityState={{ selected: draft.timeMode === 'manual' }}
                style={[
                  styles.segBtn,
                  draft.timeMode === 'manual' && { backgroundColor: colors.brandPine },
                ]}
              >
                <Text
                  style={[
                    styles.segText,
                    {
                      color: draft.timeMode === 'manual' ? colors.onBrandPine : colors.secondaryText,
                      fontSize: fs(14.5),
                    },
                  ]}
                >
                  ম্যানুয়াল সময় সেট
                </Text>
              </Pressable>
            </View>

            {/* 2. Auto Offset OR Camera-Lens Drag/Scroll Wheel */}
            {draft.timeMode === 'auto' ? (
              <View style={[styles.panel, { backgroundColor: colors.surface }]}>
                <View style={styles.rowBetween}>
                  <View style={{ flex: 1 }}>
                    <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                      মিনিট সমন্বয় (±)
                    </Text>
                    <Text style={[styles.hint, { color: colors.mutedText, fontSize: fs(14) }]}>
                      হিসাবকৃত সময়: {autoTimeLabel}
                    </Text>
                  </View>
                  <View style={[styles.stepper, { backgroundColor: colors.surfaceRecessed }]}>
                    <Pressable
                      onPress={() =>
                        setDraft((p) => ({ ...p, offsetMinutes: Math.max(-30, p.offsetMinutes - 1) }))
                      }
                      accessibilityLabel="১ মিনিট কমান"
                      style={[styles.stepBtn, { backgroundColor: colors.surfaceCard }]}
                    >
                      <Text style={[styles.stepBtnText, { color: colors.onSurface, fontSize: fs(20) }]}>−</Text>
                    </Pressable>
                    <Text style={[styles.stepVal, { color: colors.onSurface, fontSize: fs(14.5) }]}>
                      {offsetText}
                    </Text>
                    <Pressable
                      onPress={() =>
                        setDraft((p) => ({ ...p, offsetMinutes: Math.min(30, p.offsetMinutes + 1) }))
                      }
                      accessibilityLabel="১ মিনিট বাড়ান"
                      style={[styles.stepBtn, { backgroundColor: colors.surfaceCard }]}
                    >
                      <Text style={[styles.stepBtnText, { color: colors.onSurface, fontSize: fs(20) }]}>+</Text>
                    </Pressable>
                  </View>
                </View>
              </View>
            ) : (
              <UnifiedTimeWheel
                hourItems={hourItems}
                minuteItems={minuteItems}
                hour12={hour12}
                minute={mMin}
                isPm={isPm}
                onChangeHour={setHour12}
                onChangeMinute={setMinuteVal}
                onChangePeriod={toggleAmPm}
              />
            )}

            {/* 3. Repeat Days */}
            <View style={styles.section}>
              <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                কোন দিন বাজবে
              </Text>
              <View style={styles.dayRow}>
                {WEEKDAYS.map((d) => {
                  const active = draft.repeatDays.includes(d.index);
                  return (
                    <Pressable
                      key={d.index}
                      onPress={() => toggleDay(d.index)}
                      accessibilityRole="button"
                      accessibilityState={{ selected: active }}
                      style={[
                        styles.dayPill,
                        {
                          backgroundColor: active ? colors.brandPine : colors.surface,
                          borderColor: active ? 'transparent' : colors.hairline,
                        },
                      ]}
                    >
                      <Text
                        style={[
                          styles.dayText,
                          { color: active ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
                        ]}
                      >
                        {d.short}
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>

            {/* 4. Pre-Prayer Reminder */}
            <View style={styles.section}>
              <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                কখন মনে করিয়ে দেবে
              </Text>
              <View style={styles.chips}>
                {REMINDER_OPTIONS.map((opt) => {
                  const selected = draft.reminderBeforeMinutes === opt.value;
                  return (
                    <Pressable
                      key={opt.value}
                      onPress={() => setDraft((p) => ({ ...p, reminderBeforeMinutes: opt.value }))}
                      style={[
                        styles.chip,
                        {
                          backgroundColor: selected ? colors.brandPine : colors.surface,
                          borderColor: selected ? 'transparent' : colors.hairline,
                        },
                      ]}
                    >
                      <Text
                        style={[
                          styles.chipText,
                          { color: selected ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
                        ]}
                      >
                        {opt.label}
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>

            {/* 5. Curated Ringtone, Adhan & Beautiful Sounds + Device Upload */}
            <View style={styles.section}>
              <View style={styles.iconLabel}>
                <Bell size={17} strokeWidth={1.75} color={colors.secondaryText} />
                <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                  রিংটোন, আজান ও প্রশান্ত সুর
                </Text>
              </View>

              <View style={[styles.soundList, { backgroundColor: colors.surface, borderColor: colors.hairline }]}>
                {SOUND_CATALOG.map((item, idx) => {
                  const selected = draft.ringtone === item.id;
                  const isPlaying = playingId === item.id;
                  const isLast = idx === SOUND_CATALOG.length - 1;
                  return (
                    <Pressable
                      key={item.id}
                      onPress={() =>
                        setDraft((p) => ({
                          ...p,
                          ringtone: item.id,
                          enabled: item.id !== 'silent',
                        }))
                      }
                      style={[
                        styles.soundRow,
                        !isLast && { borderBottomWidth: 1, borderBottomColor: colors.hairline },
                        selected && { backgroundColor: colors.badgeSage },
                      ]}
                    >
                      <View style={{ flex: 1, minWidth: 0 }}>
                        <Text style={[styles.soundTitle, { color: colors.onSurface, fontSize: fs(14.5) }]}>
                          {item.title}
                        </Text>
                        <Text style={[styles.hint, { color: colors.mutedText, fontSize: fs(14) }]}>
                          {item.subtitle}
                        </Text>
                      </View>

                      {item.playable && (
                        <Pressable
                          onPress={(e) => {
                            e.stopPropagation?.();
                            handlePreviewSound(item.id);
                          }}
                          accessibilityLabel={isPlaying ? 'থামান' : `${item.title} শুনুন`}
                          style={[
                            styles.previewBtn,
                            { backgroundColor: isPlaying ? colors.brandPine : colors.surfaceCard },
                          ]}
                        >
                          {isPlaying ? (
                            <Square size={13} strokeWidth={2} color={colors.onBrandPine} />
                          ) : (
                            <Play size={13} strokeWidth={2} color={colors.onSurface} />
                          )}
                        </Pressable>
                      )}

                      {selected && (
                        <View style={[styles.selectedDot, { backgroundColor: colors.brandPine }]}>
                          <Check size={14} strokeWidth={2.5} color={colors.onBrandPine} />
                        </View>
                      )}
                    </Pressable>
                  );
                })}
              </View>

              {/* Upload / Pick Custom Ringtone From Device */}
              <Pressable
                onPress={handlePickRingtone}
                accessibilityRole="button"
                accessibilityLabel="ডিভাইস থেকে রিংটোন বা আজান ফাইল বেছে নিন"
                style={({ pressed }) => [
                  styles.uploadRow,
                  {
                    backgroundColor:
                      draft.ringtone === 'custom' ? colors.badgeSage : colors.surface,
                    borderColor: colors.hairline,
                  },
                  pressed && { backgroundColor: colors.surfaceRecessed },
                ]}
              >
                <Upload size={18} strokeWidth={1.75} color={colors.onSurface} />
                <View style={{ flex: 1, minWidth: 0 }}>
                  <Text
                    numberOfLines={1}
                    style={[styles.uploadTitle, { color: colors.onSurface, fontSize: fs(14.5) }]}
                  >
                    {draft.customRingtoneName
                      ? draft.customRingtoneName
                      : 'ডিভাইস থেকে রিংটোন / আজান বেছে নিন'}
                  </Text>
                  <Text style={[styles.hint, { color: colors.mutedText, fontSize: fs(14) }]}>
                    MP3, M4A, WAV — ফোনের যেকোনো অডিও ফাইল
                  </Text>
                </View>

                {draft.customRingtoneUri && (
                  <Pressable
                    onPress={(e) => {
                      e.stopPropagation?.();
                      handlePreviewSound('custom', draft.customRingtoneUri);
                    }}
                    accessibilityLabel={playingId === 'custom' ? 'থামান' : 'শুনুন'}
                    style={[styles.previewBtn, { backgroundColor: colors.brandPine }]}
                  >
                    {playingId === 'custom' ? (
                      <Square size={14} strokeWidth={2} color={colors.onBrandPine} />
                    ) : (
                      <Play size={14} strokeWidth={2} color={colors.onBrandPine} />
                    )}
                  </Pressable>
                )}
              </Pressable>

              {pickError && (
                <Text style={[styles.hint, { color: colors.destructiveInk, fontSize: fs(14) }]}>
                  {pickError}
                </Text>
              )}
            </View>

            {/* 6. Snooze */}
            <View style={styles.section}>
              <View style={styles.iconLabel}>
                <Clock size={17} strokeWidth={1.75} color={colors.secondaryText} />
                <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                  একটু পর আবার মনে করান
                </Text>
              </View>
              <View style={styles.chips}>
                {SNOOZE_OPTIONS.map((opt) => {
                  const selected = draft.snoozeMinutes === opt.value;
                  return (
                    <Pressable
                      key={opt.value}
                      onPress={() => setDraft((p) => ({ ...p, snoozeMinutes: opt.value }))}
                      style={[
                        styles.chip,
                        {
                          backgroundColor: selected ? colors.brandPine : colors.surface,
                          borderColor: selected ? 'transparent' : colors.hairline,
                        },
                      ]}
                    >
                      <Text
                        style={[
                          styles.chipText,
                          { color: selected ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
                        ]}
                      >
                        {opt.label}
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>

            {/* 7. Auto-Silence */}
            <View style={styles.section}>
              <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                কতক্ষণ পর অ্যালার্ম থামবে
              </Text>
              <View style={styles.chips}>
                {AUTO_SILENCE_OPTIONS.map((opt) => {
                  const selected = draft.autoSilenceMinutes === opt.value;
                  return (
                    <Pressable
                      key={opt.value}
                      onPress={() => setDraft((p) => ({ ...p, autoSilenceMinutes: opt.value }))}
                      style={[
                        styles.chip,
                        {
                          backgroundColor: selected ? colors.brandPine : colors.surface,
                          borderColor: selected ? 'transparent' : colors.hairline,
                        },
                      ]}
                    >
                      <Text
                        style={[
                          styles.chipText,
                          { color: selected ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
                        ]}
                      >
                        {opt.label} পর
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>

            {/* 8. Vibration + Gradual Volume Switches */}
            <View style={[styles.toggleGroup, { borderColor: colors.hairline }]}>
              <View style={[styles.rowBetween, styles.toggleRow, { borderBottomColor: colors.hairline }]}>
                <View style={styles.iconLabel}>
                  <Vibrate size={18} strokeWidth={1.75} color={colors.secondaryText} />
                  <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                    ভাইব্রেশন
                  </Text>
                </View>
                <Pressable
                  onPress={() => setDraft((p) => ({ ...p, vibrate: !p.vibrate }))}
                  accessibilityRole="switch"
                  accessibilityState={{ checked: draft.vibrate }}
                  style={[
                    styles.switchTrack,
                    { backgroundColor: draft.vibrate ? colors.switchOnBg : colors.track },
                  ]}
                >
                  <View
                    style={[
                      styles.switchKnob,
                      {
                        backgroundColor: draft.vibrate ? colors.knobOn : colors.knobOff,
                        alignSelf: draft.vibrate ? 'flex-end' : 'flex-start',
                      },
                    ]}
                  />
                </Pressable>
              </View>

              <View style={[styles.rowBetween, styles.toggleRow, { borderBottomWidth: 0 }]}>
                <View style={styles.iconLabel}>
                  <Volume2 size={18} strokeWidth={1.75} color={colors.secondaryText} />
                  <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                    ধীরে ধীরে শব্দ বাড়বে
                  </Text>
                </View>
                <Pressable
                  onPress={() => setDraft((p) => ({ ...p, gradualVolume: !p.gradualVolume }))}
                  accessibilityRole="switch"
                  accessibilityState={{ checked: draft.gradualVolume }}
                  style={[
                    styles.switchTrack,
                    { backgroundColor: draft.gradualVolume ? colors.switchOnBg : colors.track },
                  ]}
                >
                  <View
                    style={[
                      styles.switchKnob,
                      {
                        backgroundColor: draft.gradualVolume ? colors.knobOn : colors.knobOff,
                        alignSelf: draft.gradualVolume ? 'flex-end' : 'flex-start',
                      },
                    ]}
                  />
                </Pressable>
              </View>
            </View>

            {/* 9. Optional Alarm Label */}
            <View style={styles.section}>
              <Text style={[styles.label, { color: colors.onSurface, fontSize: fs(15) }]}>
                ছোট নোট (ইচ্ছা হলে)
              </Text>
              <TextInput
                value={draft.label}
                onChangeText={(text) => setDraft((p) => ({ ...p, label: text }))}
                placeholder="যেমন: মসজিদের জামাত"
                placeholderTextColor={colors.mutedText}
                maxLength={40}
                style={[
                  styles.input,
                  {
                    backgroundColor: colors.surface,
                    borderColor: colors.hairline,
                    color: colors.onSurface,
                    fontSize: fs(15),
                  },
                ]}
              />
            </View>
          </ScrollView>

          {/* Sticky Footer Actions */}
          <View style={styles.footer}>
            {isCustomized && (
              <Pressable
                onPress={() => {
                  onReset();
                  onClose();
                }}
                accessibilityRole="button"
                accessibilityLabel="অটো সময়ে ফিরুন"
                style={[styles.resetBtn, { backgroundColor: colors.surfaceRecessed }]}
              >
                <RotateCcw size={17} strokeWidth={1.75} color={colors.onSurface} />
                <Text style={[styles.resetText, { color: colors.onSurface, fontSize: fs(14.5) }]}>
                  অটো
                </Text>
              </Pressable>
            )}

            <Pressable
              onPress={() => {
                onSave(draft);
                onClose();
              }}
              accessibilityRole="button"
              accessibilityLabel="সংরক্ষণ করুন"
              style={({ pressed }) => [
                styles.saveBtn,
                { backgroundColor: colors.primary },
                pressed && { borderRadius: 16, transform: [{ scale: 0.985 }] },
              ]}
            >
              <Text
                style={[
                  styles.saveText,
                  { color: colors.onPrimary, fontSize: fs(16), lineHeight: Math.round(fs(16) * 1.45) },
                ]}
              >
                সংরক্ষণ করুন
              </Text>
            </Pressable>
          </View>
        </Pressable>
      </Pressable>
    </Modal>
  );
}

const styles = StyleSheet.create({
  backdrop: {
    flex: 1,
    backgroundColor: 'rgba(12, 20, 16, 0.48)',
    justifyContent: 'flex-end',
  },
  sheet: {
    borderTopLeftRadius: radius.sheet,
    borderTopRightRadius: radius.sheet,
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.md,
    paddingBottom: spacing.xl,
    gap: spacing.md,
    maxHeight: '90%',
    maxWidth: 560,
    width: '100%',
    alignSelf: 'center',
  },
  grab: {
    width: 44,
    height: 5,
    borderRadius: radius.pill,
    alignSelf: 'center',
  },
  header: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: spacing.md,
  },
  title: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  subtitle: {
    fontFamily: fonts.bnRegular,
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
    marginTop: 2,
  },
  closeBtn: {
    width: 44,
    height: 44,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  scrollBody: {
    gap: spacing.base,
    paddingBottom: spacing.sm,
  },
  segmented: {
    flexDirection: 'row',
    borderRadius: radius.pill,
    padding: 4,
    gap: 4,
  },
  segBtn: {
    flex: 1,
    minHeight: 44,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: spacing.sm,
  },
  segText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  panel: {
    borderRadius: radius.deck,
    padding: spacing.base,
    gap: spacing.md,
  },
  rowBetween: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: spacing.md,
    flexWrap: 'wrap',
  },
  label: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  hint: {
    fontFamily: fonts.bnRegular,
    includeFontPadding: true,
  },
  stepper: {
    flexDirection: 'row',
    alignItems: 'center',
    borderRadius: radius.pill,
    padding: 4,
    gap: spacing.sm,
  },
  stepBtn: {
    width: 44,
    height: 44,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  stepBtnText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
  },
  stepVal: {
    minWidth: 72,
    textAlign: 'center',
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  wheelRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: spacing.md,
  },
  clockColon: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    marginBottom: 24,
  },
  periodCol: {
    gap: spacing.sm,
    marginBottom: 24,
  },
  periodBtn: {
    minHeight: 44,
    paddingHorizontal: 14,
    borderRadius: radius.row,
    alignItems: 'center',
    justifyContent: 'center',
  },
  periodText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  section: {
    gap: spacing.sm,
  },
  iconLabel: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
  },
  dayRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 6,
  },
  dayPill: {
    minWidth: 44,
    minHeight: 40,
    paddingHorizontal: 10,
    borderRadius: radius.pill,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  dayText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  chips: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: spacing.sm,
  },
  chip: {
    minHeight: 42,
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: radius.pill,
    borderWidth: 1,
    justifyContent: 'center',
  },
  chipText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  soundList: {
    borderRadius: radius.row,
    borderWidth: 1,
    overflow: 'hidden',
  },
  soundRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    paddingVertical: spacing.md,
    paddingHorizontal: spacing.base,
    minHeight: 56,
  },
  soundTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  selectedDot: {
    width: 26,
    height: 26,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  uploadRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    padding: spacing.md,
    borderRadius: radius.row,
    borderWidth: 1,
    minHeight: 58,
  },
  uploadTitle: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  previewBtn: {
    width: 38,
    height: 38,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  toggleGroup: {
    borderTopWidth: 1,
    borderBottomWidth: 1,
  },
  toggleRow: {
    paddingVertical: spacing.md,
    borderBottomWidth: 1,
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
  input: {
    minHeight: 48,
    borderWidth: 1,
    borderRadius: radius.row,
    paddingHorizontal: spacing.base,
    fontFamily: fonts.bnRegular,
  },
  footer: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    paddingTop: spacing.xs,
  },
  resetBtn: {
    minHeight: 52,
    paddingHorizontal: spacing.base,
    borderRadius: radius.pill,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
  },
  resetText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  saveBtn: {
    flex: 1,
    minHeight: 52,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: spacing.xl,
  },
  saveText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
});
