import React, { useEffect, useRef, useState } from 'react';
import {
  NativeScrollEvent,
  NativeSyntheticEvent,
  Platform,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import DateTimePicker, { DateTimePickerEvent } from '@react-native-community/datetimepicker';
import { Clock } from 'lucide-react-native';
import { useTheme } from '../../../design-system/ThemeContext';
import { m3Ripple, triggerImpactHaptic, triggerSelectionHaptic } from '../../../design-system/nativeFeedback';
import { fonts, radius, spacing } from '../../../design-system/tokens';
import { banglaPeriod, toBanglaDigits } from '../prayerFormat';

const ITEM_H = 44;
const VISIBLE = 3;
const WHEEL_H = ITEM_H * VISIBLE;

interface WheelColumnProps {
  items: { value: number; label: string }[];
  selectedValue: number;
  onChange: (value: number) => void;
  width?: number;
}

/**
 * Borderless scroll-snap wheel column — sits inside UnifiedTimeWheel.
 * Handles momentum scrolling, tap-to-select, and Web mouse drag + wheel.
 */
function WheelColumn({ items, selectedValue, onChange, width = 76 }: WheelColumnProps) {
  const { colors, fs } = useTheme();
  const scrollRef = useRef<React.ComponentRef<typeof ScrollView>>(null);
  const dragState = useRef({ active: false, moved: false, startY: 0, startScroll: 0 });
  const currentOffset = useRef(0);
  const isMomentumRef = useRef(false);
  const settleTimer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const suppressProgrammaticRef = useRef(false);

  const selectedIndex = Math.max(
    0,
    items.findIndex((i) => i.value === selectedValue)
  );

  const syncToSelected = (animated: boolean) => {
    const targetY = selectedIndex * ITEM_H;
    currentOffset.current = targetY;
    scrollRef.current?.scrollTo({ y: targetY, animated });
  };

  useEffect(() => {
    if (suppressProgrammaticRef.current) {
      suppressProgrammaticRef.current = false;
      return;
    }
    syncToSelected(false);
  }, [selectedIndex]);

  useEffect(() => {
    return () => {
      if (settleTimer.current) clearTimeout(settleTimer.current);
    };
  }, []);

  const commitOffset = (y: number) => {
    const idx = Math.max(0, Math.min(items.length - 1, Math.round(y / ITEM_H)));
    const item = items[idx];
    const snappedY = idx * ITEM_H;
    if (item && item.value !== selectedValue) {
      suppressProgrammaticRef.current = true;
      triggerSelectionHaptic();
      onChange(item.value);
    }
    if (Math.abs(currentOffset.current - snappedY) > 1) {
      currentOffset.current = snappedY;
      scrollRef.current?.scrollTo({ y: snappedY, animated: true });
    }
  };

  const scheduleSettle = (delayMs: number) => {
    if (settleTimer.current) clearTimeout(settleTimer.current);
    settleTimer.current = setTimeout(() => {
      if (!dragState.current.active && !isMomentumRef.current) {
        commitOffset(currentOffset.current);
      }
    }, delayMs);
  };

  const handleScroll = (e: NativeSyntheticEvent<NativeScrollEvent>) => {
    currentOffset.current = e.nativeEvent.contentOffset.y;
    if (Platform.OS === 'web' && !dragState.current.active) {
      scheduleSettle(110);
    }
  };

  const handleMomentumBegin = () => {
    isMomentumRef.current = true;
    if (settleTimer.current) clearTimeout(settleTimer.current);
  };

  const handleMomentumEnd = (e: NativeSyntheticEvent<NativeScrollEvent>) => {
    isMomentumRef.current = false;
    if (settleTimer.current) clearTimeout(settleTimer.current);
    commitOffset(e.nativeEvent.contentOffset.y);
  };

  const handleScrollEndDrag = (e: NativeSyntheticEvent<NativeScrollEvent>) => {
    currentOffset.current = e.nativeEvent.contentOffset.y;
    scheduleSettle(120);
  };

  const webDragProps =
    Platform.OS === 'web'
      ? {
          onMouseDown: (e: { clientY: number }) => {
            if (settleTimer.current) clearTimeout(settleTimer.current);
            dragState.current = {
              active: true,
              moved: false,
              startY: e.clientY,
              startScroll: currentOffset.current,
            };
          },
          onMouseMove: (e: { clientY: number }) => {
            if (!dragState.current.active) return;
            const dy = dragState.current.startY - e.clientY;
            if (Math.abs(dy) > 4) {
              dragState.current.moved = true;
            }
            const nextY = Math.max(
              0,
              Math.min((items.length - 1) * ITEM_H, dragState.current.startScroll + dy)
            );
            currentOffset.current = nextY;
            scrollRef.current?.scrollTo({ y: nextY, animated: false });
          },
          onMouseUp: () => {
            if (!dragState.current.active) return;
            const didMove = dragState.current.moved;
            dragState.current.active = false;
            dragState.current.moved = false;
            if (didMove) {
              commitOffset(currentOffset.current);
            }
          },
          onMouseLeave: () => {
            if (!dragState.current.active) return;
            const didMove = dragState.current.moved;
            dragState.current.active = false;
            dragState.current.moved = false;
            if (didMove) {
              commitOffset(currentOffset.current);
            }
          },
        }
      : {};

  return (
    <View
      style={[
        styles.colWrap,
        { width },
        Platform.OS === 'web' ? ({ cursor: 'ns-resize', userSelect: 'none' } as object) : {},
      ]}
      {...(webDragProps as object)}
    >
      <ScrollView
        ref={scrollRef}
        onLayout={() => syncToSelected(false)}
        showsVerticalScrollIndicator={false}
        snapToInterval={ITEM_H}
        decelerationRate="fast"
        nestedScrollEnabled
        onScroll={handleScroll}
        scrollEventThrottle={16}
        onMomentumScrollBegin={handleMomentumBegin}
        onMomentumScrollEnd={handleMomentumEnd}
        onScrollEndDrag={handleScrollEndDrag}
        contentContainerStyle={{ paddingVertical: ITEM_H }}
      >
        {items.map((item, idx) => {
          const isSelected = item.value === selectedValue;
          return (
            <Pressable
              key={item.value}
              onPress={() => {
                if (settleTimer.current) clearTimeout(settleTimer.current);
                suppressProgrammaticRef.current = true;
                triggerSelectionHaptic();
                onChange(item.value);
                currentOffset.current = idx * ITEM_H;
                scrollRef.current?.scrollTo({ y: idx * ITEM_H, animated: true });
              }}
              style={styles.itemRow}
            >
              <Text
                style={[
                  styles.itemText,
                  {
                    color: isSelected ? colors.onSurface : colors.mutedText,
                    opacity: isSelected ? 1 : 0.36,
                    fontFamily: isSelected ? fonts.bnBold : fonts.bnRegular,
                    fontWeight: isSelected ? '700' : '400',
                    fontSize: isSelected ? fs(24) : fs(17),
                  },
                ]}
              >
                {item.label}
              </Text>
            </Pressable>
          );
        })}
      </ScrollView>
    </View>
  );
}

function toHour24(hour12: number, isPm: boolean): number {
  return isPm ? (hour12 === 12 ? 12 : hour12 + 12) : hour12 === 12 ? 0 : hour12;
}

function getBanglaPeriodDescription(hour12: number, minute: number, isPm: boolean): string {
  const hour24 = toHour24(hour12, isPm);
  const periodWord = banglaPeriod(hour24);
  const hh = toBanglaDigits(String(hour12).padStart(2, '0'));
  const mm = toBanglaDigits(String(minute).padStart(2, '0'));
  return `${periodWord} ${hh}:${mm} (${isPm ? 'PM' : 'AM'})`;
}

interface UnifiedTimeWheelProps {
  hourItems: { value: number; label: string }[];
  minuteItems: { value: number; label: string }[];
  hour12: number;
  minute: number;
  isPm: boolean;
  onChangeHour: (h: number) => void;
  onChangeMinute: (m: number) => void;
  onChangePeriod: (toPm: boolean) => void;
}

const QUICK_NUDGE_MINUTES = [-5, -1, 1, 5] as const;

/**
 * Material 3 Expressive Time Picker:
 * - Material 3 tonal digital clock header + AM/PM segmented toggle
 * - Quick ±1m / ±5m adjustment chips with haptic feedback
 * - Real Android native Clock TimePicker dialog on Android, smooth wheel on Web
 */
export function UnifiedTimeWheel({
  hourItems,
  minuteItems,
  hour12,
  minute,
  isPm,
  onChangeHour,
  onChangeMinute,
  onChangePeriod,
}: UnifiedTimeWheelProps) {
  const { colors, fs } = useTheme();
  const [showNativePicker, setShowNativePicker] = useState(false);

  const previewLabel = getBanglaPeriodDescription(hour12, minute, isPm);
  const hhLabel = toBanglaDigits(String(hour12).padStart(2, '0'));
  const mmLabel = toBanglaDigits(String(minute).padStart(2, '0'));

  const pickerDate = new Date();
  pickerDate.setHours(toHour24(hour12, isPm), minute, 0, 0);

  const applyMinuteDelta = (delta: number) => {
    triggerSelectionHaptic();
    const total = (toHour24(hour12, isPm) * 60 + minute + delta + 1440) % 1440;
    const nextH24 = Math.floor(total / 60);
    const nextMin = total % 60;
    const nextPm = nextH24 >= 12;
    const nextH12 = nextH24 % 12 || 12;
    onChangeHour(nextH12);
    onChangeMinute(nextMin);
    if (nextPm !== isPm) {
      onChangePeriod(nextPm);
    }
  };

  const handleNativeChange = (event: DateTimePickerEvent, selected?: Date) => {
    setShowNativePicker(false);
    if (event.type !== 'set' || !selected) return;
    triggerImpactHaptic();
    const h24 = selected.getHours();
    const m = selected.getMinutes();
    const nextPm = h24 >= 12;
    const nextH12 = h24 % 12 || 12;
    onChangeHour(nextH12);
    onChangeMinute(m);
    if (nextPm !== isPm) {
      onChangePeriod(nextPm);
    }
  };

  const amPmSegmented = (
    <View
      style={[
        styles.amPmGroup,
        { backgroundColor: colors.surfaceRecessed, borderColor: colors.hairline },
      ]}
    >
      <Pressable
        onPress={() => {
          triggerSelectionHaptic();
          onChangePeriod(false);
        }}
        android_ripple={m3Ripple(colors.rowPress)}
        accessibilityRole="button"
        accessibilityState={{ selected: !isPm }}
        accessibilityLabel="AM — রাত ১২টা থেকে দুপুর ১১:৫৯"
        style={[styles.amPmBtn, !isPm && { backgroundColor: colors.brandPine }]}
      >
        <Text
          style={[
            styles.amPmText,
            { color: !isPm ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
          ]}
        >
          AM
        </Text>
      </Pressable>
      <Pressable
        onPress={() => {
          triggerSelectionHaptic();
          onChangePeriod(true);
        }}
        android_ripple={m3Ripple(colors.rowPress)}
        accessibilityRole="button"
        accessibilityState={{ selected: isPm }}
        accessibilityLabel="PM — দুপুর ১২টা থেকে রাত ১১:৫৯"
        style={[styles.amPmBtn, isPm && { backgroundColor: colors.brandPine }]}
      >
        <Text
          style={[
            styles.amPmText,
            { color: isPm ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
          ]}
        >
          PM
        </Text>
      </Pressable>
    </View>
  );

  const quickNudgeBar = (
    <View style={styles.nudgeRow}>
      {QUICK_NUDGE_MINUTES.map((delta) => {
        const label =
          delta > 0
            ? `+${toBanglaDigits(delta)} মি`
            : `−${toBanglaDigits(Math.abs(delta))} মি`;
        return (
          <Pressable
            key={delta}
            onPress={() => applyMinuteDelta(delta)}
            android_ripple={m3Ripple(colors.rowPress)}
            style={[
              styles.nudgeChip,
              { backgroundColor: colors.surfaceCard, borderColor: colors.hairline },
            ]}
          >
            <Text style={[styles.nudgeText, { color: colors.onSurface, fontSize: fs(14) }]}>
              {label}
            </Text>
          </Pressable>
        );
      })}
    </View>
  );

  if (Platform.OS === 'android') {
    return (
      <View style={styles.wrapper}>
        <View style={[styles.m3Card, { backgroundColor: colors.surface }]}>
          <View style={styles.nativeTopRow}>
            <Pressable
              onPress={() => {
                triggerImpactHaptic();
                setShowNativePicker(true);
              }}
              android_ripple={m3Ripple(colors.rowPress)}
              accessibilityRole="button"
              accessibilityLabel={`ঘড়ির ডায়ালে সময় বদলান, বর্তমান ${previewLabel}`}
              style={styles.nativeClockRow}
            >
              <View
                style={[
                  styles.nativeDigitBox,
                  { backgroundColor: colors.navIndicator, borderColor: colors.hairline },
                ]}
              >
                <Text style={[styles.nativeDigitText, { color: colors.onSurface, fontSize: fs(32) }]}>
                  {hhLabel}
                </Text>
              </View>

              <Text style={[styles.nativeColon, { color: colors.onSurface, fontSize: fs(28) }]}>:</Text>

              <View
                style={[
                  styles.nativeDigitBox,
                  { backgroundColor: colors.surfaceCard, borderColor: colors.hairline },
                ]}
              >
                <Text style={[styles.nativeDigitText, { color: colors.onSurface, fontSize: fs(32) }]}>
                  {mmLabel}
                </Text>
              </View>
            </Pressable>

            {amPmSegmented}
          </View>

          {quickNudgeBar}

          <Pressable
            onPress={() => {
              triggerImpactHaptic();
              setShowNativePicker(true);
            }}
            android_ripple={m3Ripple(colors.rowPress)}
            style={[
              styles.clockTriggerBtn,
              { backgroundColor: colors.surfaceCard, borderColor: colors.hairline },
            ]}
          >
            <Clock size={16} strokeWidth={1.75} color={colors.brandPine} />
            <Text style={[styles.clockTriggerText, { color: colors.onSurface, fontSize: fs(14) }]}>
              ঘড়ির ডায়াল থেকে সময় বেছে নিন
            </Text>
          </Pressable>
        </View>

        <Text style={[styles.periodPreview, { color: colors.secondaryText, fontSize: fs(14) }]}>
          নির্বাচিত সময়: <Text style={{ color: colors.onSurface, fontWeight: '700' }}>{previewLabel}</Text>
        </Text>

        {showNativePicker && (
          <DateTimePicker
            value={pickerDate}
            mode="time"
            display="default"
            is24Hour={false}
            onChange={handleNativeChange}
          />
        )}
      </View>
    );
  }

  return (
    <View style={styles.wrapper}>
      <View style={[styles.m3Card, { backgroundColor: colors.surface }]}>
        <View style={styles.stageRow}>
          <View style={styles.wheelBox}>
            <View
              pointerEvents="none"
              style={[
                styles.centerLens,
                { backgroundColor: colors.surfaceCard, borderColor: colors.hairline },
              ]}
            />
            <WheelColumn items={hourItems} selectedValue={hour12} onChange={onChangeHour} width={68} />
            <Text style={[styles.colon, { color: colors.onSurface, fontSize: fs(24) }]}>:</Text>
            <WheelColumn items={minuteItems} selectedValue={minute} onChange={onChangeMinute} width={68} />
          </View>

          {amPmSegmented}
        </View>

        {quickNudgeBar}
      </View>

      <Text style={[styles.periodPreview, { color: colors.secondaryText, fontSize: fs(14) }]}>
        নির্বাচিত সময়: <Text style={{ color: colors.onSurface, fontWeight: '700' }}>{previewLabel}</Text>
      </Text>
    </View>
  );
}

const styles = StyleSheet.create({
  wrapper: {
    gap: spacing.xs,
  },
  m3Card: {
    borderRadius: radius.deck,
    padding: spacing.md,
    gap: spacing.md,
    overflow: 'hidden',
  },
  stageRow: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    gap: spacing.md,
    height: WHEEL_H,
  },
  wheelBox: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    height: WHEEL_H,
    paddingHorizontal: spacing.sm,
    position: 'relative',
  },
  centerLens: {
    position: 'absolute',
    left: 0,
    right: 0,
    top: ITEM_H,
    height: ITEM_H,
    borderRadius: 14,
    borderWidth: 1,
  },
  colWrap: {
    height: WHEEL_H,
    overflow: 'hidden',
  },
  itemRow: {
    height: ITEM_H,
    alignItems: 'center',
    justifyContent: 'center',
  },
  itemText: {
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  colon: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    marginHorizontal: 2,
    marginBottom: 2,
  },
  nativeTopRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: spacing.md,
  },
  nativeClockRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
  },
  nativeDigitBox: {
    minWidth: 74,
    height: 70,
    borderRadius: 16,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
    overflow: 'hidden',
  },
  nativeDigitText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  nativeColon: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    marginBottom: 2,
  },
  nudgeRow: {
    flexDirection: 'row',
    justifyContent: 'center',
    gap: spacing.sm,
  },
  nudgeChip: {
    flex: 1,
    minHeight: 38,
    borderRadius: 12,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
    overflow: 'hidden',
  },
  nudgeText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    fontVariant: ['tabular-nums'],
    includeFontPadding: true,
  },
  clockTriggerBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
    minHeight: 42,
    borderRadius: 14,
    borderWidth: 1,
    overflow: 'hidden',
  },
  clockTriggerText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  amPmGroup: {
    borderRadius: 14,
    borderWidth: 1,
    padding: 3,
    gap: 4,
    overflow: 'hidden',
  },
  amPmBtn: {
    minWidth: 54,
    paddingVertical: 8,
    paddingHorizontal: 10,
    borderRadius: 11,
    alignItems: 'center',
    justifyContent: 'center',
    overflow: 'hidden',
  },
  amPmText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    letterSpacing: 0.4,
  },
  periodPreview: {
    textAlign: 'center',
    fontFamily: fonts.bnRegular,
    includeFontPadding: true,
  },
});
