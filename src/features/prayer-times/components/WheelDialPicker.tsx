import React, { useEffect, useRef } from 'react';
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
import { useTheme } from '../../../design-system/ThemeContext';
import { fonts, radius, spacing } from '../../../design-system/tokens';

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
 * Borderless scroll-snap wheel column — sits inside UnifiedTimeWheel
 * so there are zero nested mini-boxes.
 */
function WheelColumn({ items, selectedValue, onChange, width = 76 }: WheelColumnProps) {
  const { colors, fs } = useTheme();
  const scrollRef = useRef<ScrollView>(null);
  const dragState = useRef({ active: false, startY: 0, startScroll: 0 });
  const currentOffset = useRef(0);

  const selectedIndex = Math.max(
    0,
    items.findIndex((i) => i.value === selectedValue)
  );

  useEffect(() => {
    const targetY = selectedIndex * ITEM_H;
    currentOffset.current = targetY;
    scrollRef.current?.scrollTo({ y: targetY, animated: false });
  }, [selectedIndex]);

  const commitOffset = (y: number) => {
    const idx = Math.max(0, Math.min(items.length - 1, Math.round(y / ITEM_H)));
    const item = items[idx];
    if (item && item.value !== selectedValue) {
      onChange(item.value);
    }
    scrollRef.current?.scrollTo({ y: idx * ITEM_H, animated: true });
  };

  const handleScroll = (e: NativeSyntheticEvent<NativeScrollEvent>) => {
    currentOffset.current = e.nativeEvent.contentOffset.y;
  };

  const handleScrollEnd = (e: NativeSyntheticEvent<NativeScrollEvent>) => {
    commitOffset(e.nativeEvent.contentOffset.y);
  };

  const webDragProps =
    Platform.OS === 'web'
      ? {
          onMouseDown: (e: { clientY: number }) => {
            dragState.current = {
              active: true,
              startY: e.clientY,
              startScroll: currentOffset.current,
            };
          },
          onMouseMove: (e: { clientY: number }) => {
            if (!dragState.current.active) return;
            const dy = dragState.current.startY - e.clientY;
            const nextY = Math.max(
              0,
              Math.min((items.length - 1) * ITEM_H, dragState.current.startScroll + dy)
            );
            currentOffset.current = nextY;
            scrollRef.current?.scrollTo({ y: nextY, animated: false });
          },
          onMouseUp: () => {
            if (!dragState.current.active) return;
            dragState.current.active = false;
            commitOffset(currentOffset.current);
          },
          onMouseLeave: () => {
            if (!dragState.current.active) return;
            dragState.current.active = false;
            commitOffset(currentOffset.current);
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
        showsVerticalScrollIndicator={false}
        snapToInterval={ITEM_H}
        decelerationRate="fast"
        nestedScrollEnabled
        onScroll={handleScroll}
        scrollEventThrottle={16}
        onMomentumScrollEnd={handleScrollEnd}
        onScrollEndDrag={handleScrollEnd}
        contentContainerStyle={{ paddingVertical: ITEM_H }}
      >
        {items.map((item, idx) => {
          const isSelected = item.value === selectedValue;
          return (
            <Pressable
              key={item.value}
              onPress={() => {
                onChange(item.value);
                scrollRef.current?.scrollTo({ y: idx * ITEM_H, animated: true });
              }}
              style={styles.itemRow}
            >
              <Text
                style={[
                  styles.itemText,
                  {
                    color: isSelected ? colors.onSurface : colors.mutedText,
                    opacity: isSelected ? 1 : 0.34,
                    fontFamily: isSelected ? fonts.bnBold : fonts.bnRegular,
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

/**
 * Single unified Apple/Pixel-Clock style wheel stage:
 * Hour : Minute + Period sharing ONE continuous center highlight lens bar.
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

  const periodItems = [
    { value: 0, label: 'সকাল' },
    { value: 1, label: 'বিকাল' },
  ];

  return (
    <View style={[styles.stage, { backgroundColor: colors.surface }]}>
      {/* Single Continuous Center Selection Lens Pill */}
      <View
        pointerEvents="none"
        style={[
          styles.centerLens,
          { backgroundColor: colors.surfaceCard, borderColor: colors.hairline },
        ]}
      />

      <View style={styles.wheelsRow}>
        <WheelColumn items={hourItems} selectedValue={hour12} onChange={onChangeHour} width={68} />
        <Text style={[styles.colon, { color: colors.onSurface, fontSize: fs(24) }]}>:</Text>
        <WheelColumn items={minuteItems} selectedValue={minute} onChange={onChangeMinute} width={68} />
        <View style={styles.divider} />
        <WheelColumn
          items={periodItems}
          selectedValue={isPm ? 1 : 0}
          onChange={(v) => onChangePeriod(v === 1)}
          width={86}
        />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  stage: {
    borderRadius: radius.deck,
    height: WHEEL_H + 16,
    paddingVertical: 8,
    justifyContent: 'center',
    alignItems: 'center',
    position: 'relative',
    overflow: 'hidden',
  },
  centerLens: {
    position: 'absolute',
    left: spacing.md,
    right: spacing.md,
    top: 8 + ITEM_H,
    height: ITEM_H,
    borderRadius: radius.row,
    borderWidth: 1,
  },
  wheelsRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    height: WHEEL_H,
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
    marginHorizontal: 2,
    marginBottom: 2,
  },
  divider: {
    width: spacing.sm,
  },
});
