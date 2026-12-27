import React, { useState } from 'react';
import { Modal, Platform, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Check, RotateCcw, ShieldCheck } from 'lucide-react-native';
import { useTheme } from '../../src/design-system/ThemeContext';
import { fonts, radius, spacing, TextSize, ThemeMode } from '../../src/design-system/tokens';
import { AsrMadhabId, CALC_METHODS } from '../../src/prayer/calc';
import { usePrayerTimesStore } from '../../src/features/prayer-times/usePrayerTimesStore';

const THEME_OPTIONS: { id: ThemeMode; label: string }[] = [
  { id: 'system', label: 'ফোনের মতো' },
  { id: 'light', label: 'হালকা' },
  { id: 'dark', label: 'গাঢ়' },
];

const TEXT_SIZE_OPTIONS: { id: TextSize; label: string }[] = [
  { id: 'default', label: 'স্বাভাবিক' },
  { id: 'larger', label: 'বড়' },
  { id: 'largest', label: 'সবচেয়ে বড়' },
];

const MADHAB_OPTIONS: { id: AsrMadhabId; label: string; desc: string }[] = [
  { id: 'hanafi', label: 'হানাফি নিয়ম (বাংলাদেশ)', desc: 'বাংলাদেশে সাধারণত এই সময়ে আসর পড়া হয়' },
  { id: 'shafi', label: 'অন্যান্য নিয়ম (আগে শুরু)', desc: 'শাফেয়ী, মালেকি ও হাম্বলি মত অনুযায়ী' },
];

export default function SettingsTab() {
  const { colors, isDark, fs, themeMode, setThemeMode, textSize, setTextSize } = useTheme();
  const { settings, setCalcMethod, setAsrMadhab, resetAllSettings } = usePrayerTimesStore();
  const [confirmResetOpen, setConfirmResetOpen] = useState(false);
  const [savedHint, setSavedHint] = useState(false);

  const flashSaved = () => {
    setSavedHint(true);
    setTimeout(() => setSavedHint(false), 1800);
  };

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: colors.surface }]} edges={['top', 'left', 'right']}>
      <ScrollView
        style={{ backgroundColor: colors.surface }}
        contentContainerStyle={styles.container}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.headerRow}>
          <Text
            style={[
              styles.title,
              { color: colors.onSurface, fontSize: fs(23), lineHeight: Math.round(fs(23) * 1.4) },
            ]}
          >
            সেটিংস
          </Text>
          {savedHint && (
            <View style={[styles.savedBadge, { backgroundColor: colors.badgeSage }]}>
              <Text style={[styles.savedText, { color: colors.onBadgeSage, fontSize: fs(14) }]}>
                সংরক্ষিত
              </Text>
            </View>
          )}
        </View>

        {/* Group 1: Display & Readability */}
        <View style={styles.group}>
          <Text style={[styles.sectionLabel, { color: colors.mutedText, fontSize: fs(14) }]}>
            দেখা ও পড়ার সুবিধা (শুধু আপনার ফোনে)
          </Text>

          <View
            style={[
              styles.card,
              { backgroundColor: colors.surfaceCard },
              !isDark && styles.lightShadow,
              isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
            ]}
          >
            <View style={[styles.rowBlock, { borderBottomColor: colors.hairline }]}>
              <Text style={[styles.rowTitle, { color: colors.onSurface, fontSize: fs(16) }]}>
                অ্যাপের রং
              </Text>
              <View style={[styles.segmented, { backgroundColor: colors.surfaceRecessed }]}>
                {THEME_OPTIONS.map((opt) => {
                  const active = themeMode === opt.id;
                  return (
                    <Pressable
                      key={opt.id}
                      onPress={() => {
                        setThemeMode(opt.id);
                        flashSaved();
                      }}
                      accessibilityRole="button"
                      accessibilityState={{ selected: active }}
                      style={[
                        styles.segBtn,
                        active && { backgroundColor: colors.brandPine },
                      ]}
                    >
                      <Text
                        style={[
                          styles.segText,
                          {
                            color: active ? colors.onBrandPine : colors.secondaryText,
                            fontSize: fs(14.5),
                          },
                        ]}
                      >
                        {opt.label}
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>

            <View style={[styles.rowBlock, { borderBottomWidth: 0 }]}>
              <View>
                <Text style={[styles.rowTitle, { color: colors.onSurface, fontSize: fs(16) }]}>
                  লেখার আকার
                </Text>
                <Text style={[styles.rowDesc, { color: colors.mutedText, fontSize: fs(14) }]}>
                  বড় ও সহজপাঠ্য ফন্টের জন্য
                </Text>
              </View>
              <View style={[styles.segmented, { backgroundColor: colors.surfaceRecessed }]}>
                {TEXT_SIZE_OPTIONS.map((opt) => {
                  const active = textSize === opt.id;
                  return (
                    <Pressable
                      key={opt.id}
                      onPress={() => {
                        setTextSize(opt.id);
                        flashSaved();
                      }}
                      accessibilityRole="button"
                      accessibilityState={{ selected: active }}
                      style={[
                        styles.segBtn,
                        active && { backgroundColor: colors.brandPine },
                      ]}
                    >
                      <Text
                        style={[
                          styles.segText,
                          {
                            color: active ? colors.onBrandPine : colors.secondaryText,
                            fontSize: fs(14.5),
                          },
                        ]}
                      >
                        {opt.label}
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>
          </View>
        </View>

        {/* Group 2: Prayer Calculation & Madhab */}
        <View style={styles.group}>
          <Text style={[styles.sectionLabel, { color: colors.mutedText, fontSize: fs(14) }]}>
            নামাজের সময়ের নিয়ম
          </Text>

          <View
            style={[
              styles.card,
              { backgroundColor: colors.surfaceCard },
              !isDark && styles.lightShadow,
              isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
            ]}
          >
            <View style={[styles.rowBlock, { borderBottomColor: colors.hairline }]}>
              <View>
                <Text style={[styles.rowTitle, { color: colors.onSurface, fontSize: fs(16) }]}>
                  আসরের নামাজের সময়
                </Text>
                <Text style={[styles.rowDesc, { color: colors.mutedText, fontSize: fs(14) }]}>
                  আসর কখন শুরু হবে তা বেছে নিন (বাংলাদেশে হানাফি নিয়ম চলে)
                </Text>
              </View>
              <View style={styles.optionList}>
                {MADHAB_OPTIONS.map((opt) => {
                  const selected = settings.asrMadhab === opt.id;
                  return (
                    <Pressable
                      key={opt.id}
                      onPress={() => {
                        setAsrMadhab(opt.id);
                        flashSaved();
                      }}
                      style={[
                        styles.choiceRow,
                        {
                          backgroundColor: selected ? colors.badgeSage : colors.surface,
                          borderColor: selected ? 'transparent' : colors.hairline,
                        },
                      ]}
                    >
                      <View style={{ flex: 1 }}>
                        <Text
                          style={[
                            styles.choiceTitle,
                            {
                              color: selected ? colors.onBadgeSage : colors.onSurface,
                              fontSize: fs(15),
                            },
                          ]}
                        >
                          {opt.label}
                        </Text>
                        <Text style={[styles.rowDesc, { color: colors.mutedText, fontSize: fs(14) }]}>
                          {opt.desc}
                        </Text>
                      </View>
                      {selected && <Check size={18} strokeWidth={2.2} color={colors.onBadgeSage} />}
                    </Pressable>
                  );
                })}
              </View>
            </View>

            <View style={[styles.rowBlock, { borderBottomWidth: 0 }]}>
              <View>
                <Text style={[styles.rowTitle, { color: colors.onSurface, fontSize: fs(16) }]}>
                  ফজর ও এশার সময় নির্ধারণ
                </Text>
                <Text style={[styles.rowDesc, { color: colors.mutedText, fontSize: fs(14) }]}>
                  সূর্যের অবস্থান অনুযায়ী কোন নিয়মে ওয়াক্ত হিসাব হবে
                </Text>
              </View>
              <View style={styles.optionList}>
                {CALC_METHODS.map((m) => {
                  const selected = settings.calcMethod === m.id;
                  return (
                    <Pressable
                      key={m.id}
                      onPress={() => {
                        setCalcMethod(m.id);
                        flashSaved();
                      }}
                      style={[
                        styles.choiceRow,
                        {
                          backgroundColor: selected ? colors.badgeSage : colors.surface,
                          borderColor: selected ? 'transparent' : colors.hairline,
                        },
                      ]}
                    >
                      <View style={{ flex: 1 }}>
                        <Text
                          style={[
                            styles.choiceTitle,
                            {
                              color: selected ? colors.onBadgeSage : colors.onSurface,
                              fontSize: fs(15),
                            },
                          ]}
                        >
                          {m.nameBn}
                        </Text>
                        <Text style={[styles.rowDesc, { color: colors.mutedText, fontSize: fs(14) }]}>
                          {m.noteBn}
                        </Text>
                      </View>
                      {selected && <Check size={18} strokeWidth={2.2} color={colors.onBadgeSage} />}
                    </Pressable>
                  );
                })}
              </View>
            </View>
          </View>
        </View>

        {/* Group 3: Privacy & Local Storage */}
        <View style={styles.group}>
          <Text style={[styles.sectionLabel, { color: colors.mutedText, fontSize: fs(14) }]}>
            গোপনীয়তা ও তথ্য
          </Text>

          <View
            style={[
              styles.card,
              { backgroundColor: colors.surfaceCard },
              !isDark && styles.lightShadow,
              isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
            ]}
          >
            <View style={styles.privacyRow}>
              <ShieldCheck size={20} strokeWidth={1.75} color={colors.onBadgeSage} />
              <Text style={[styles.privacyText, { color: colors.secondaryText, fontSize: fs(14.5) }]}>
                সম্পূর্ণ অফলাইন ও নিরাপদ। কোনো অ্যাকাউন্ট বা ট্র্যাকিং নেই — আপনার সব পছন্দ ও সময় শুধু এই ফোনেই সংরক্ষিত থাকে।
              </Text>
            </View>
          </View>
        </View>

        {/* Separated Danger Zone */}
        <View style={styles.dangerZone}>
          <Pressable
            onPress={() => setConfirmResetOpen(true)}
            accessibilityRole="button"
            style={({ pressed }) => [
              styles.resetBtn,
              { backgroundColor: colors.destructiveBg },
              pressed && { opacity: 0.9 },
            ]}
          >
            <RotateCcw size={18} strokeWidth={1.75} color={colors.destructiveInk} />
            <Text style={[styles.resetText, { color: colors.destructiveInk, fontSize: fs(15) }]}>
              সবকিছু আগের মতো রিসেট করুন
            </Text>
          </Pressable>
        </View>
      </ScrollView>

      {/* Cancel-Default Destructive Confirmation Modal */}
      <Modal
        visible={confirmResetOpen}
        transparent
        animationType="fade"
        onRequestClose={() => setConfirmResetOpen(false)}
      >
        <Pressable style={styles.modalBackdrop} onPress={() => setConfirmResetOpen(false)}>
          <Pressable
            onPress={(e) => e.stopPropagation?.()}
            style={[
              styles.modalCard,
              { backgroundColor: colors.surfaceCard },
              isDark && { borderWidth: 1, borderColor: colors.topHighlight },
            ]}
          >
            <Text style={[styles.modalTitle, { color: colors.onSurface, fontSize: fs(19) }]}>
              সব সেটিংস রিসেট করবেন?
            </Text>
            <Text style={[styles.modalBody, { color: colors.secondaryText, fontSize: fs(15) }]}>
              আপনার ঠিক করা নামাজের সময়, রিংটোন এবং শহর মুছে গিয়ে আবার ঢাকা (বাংলাদেশের সাধারণ নিয়ম) চালু হবে।
            </Text>
            <View style={styles.modalActions}>
              <Pressable
                onPress={() => setConfirmResetOpen(false)}
                style={[styles.modalBtn, { backgroundColor: colors.brandPine }]}
              >
                <Text style={[styles.modalBtnText, { color: colors.onBrandPine, fontSize: fs(15) }]}>
                  বাতিল করুন
                </Text>
              </Pressable>
              <Pressable
                onPress={() => {
                  resetAllSettings();
                  setThemeMode('system');
                  setTextSize('default');
                  setConfirmResetOpen(false);
                  flashSaved();
                }}
                style={[styles.modalBtn, { backgroundColor: colors.destructiveBg }]}
              >
                <Text style={[styles.modalBtnText, { color: colors.destructiveInk, fontSize: fs(15) }]}>
                  হ্যাঁ, রিসেট করুন
                </Text>
              </Pressable>
            </View>
          </Pressable>
        </Pressable>
      </Modal>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1 },
  container: {
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.md,
    paddingBottom: spacing.xxl,
    gap: spacing.lg,
    maxWidth: 560,
    width: '100%',
    alignSelf: 'center',
  },
  headerRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: spacing.md,
  },
  title: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  savedBadge: {
    borderRadius: radius.pill,
    paddingHorizontal: 12,
    paddingVertical: 4,
  },
  savedText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  group: {
    gap: spacing.sm,
  },
  sectionLabel: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
    paddingHorizontal: 4,
  },
  card: {
    borderRadius: radius.card,
    overflow: 'hidden',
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
  rowBlock: {
    padding: spacing.base,
    gap: spacing.md,
    borderBottomWidth: 1,
  },
  rowTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  rowDesc: {
    fontFamily: fonts.bnRegular,
    includeFontPadding: true,
  },
  segmented: {
    flexDirection: 'row',
    borderRadius: radius.pill,
    padding: 4,
    gap: 4,
  },
  segBtn: {
    flex: 1,
    minHeight: 42,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 8,
  },
  segText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  optionList: {
    gap: spacing.sm,
  },
  choiceRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    paddingHorizontal: spacing.base,
    paddingVertical: spacing.md,
    borderRadius: radius.row,
    borderWidth: 1,
    minHeight: 56,
  },
  choiceTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  privacyRow: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: spacing.md,
    padding: spacing.base,
  },
  privacyText: {
    flex: 1,
    fontFamily: fonts.bnRegular,
    lineHeight: 23,
    includeFontPadding: true,
  },
  dangerZone: {
    marginTop: spacing.xs,
  },
  resetBtn: {
    minHeight: 50,
    borderRadius: radius.pill,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: spacing.sm,
    paddingHorizontal: spacing.lg,
  },
  resetText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  modalBackdrop: {
    flex: 1,
    backgroundColor: 'rgba(12, 20, 16, 0.52)',
    justifyContent: 'center',
    padding: spacing.lg,
  },
  modalCard: {
    borderRadius: radius.card,
    padding: spacing.lg,
    gap: spacing.md,
    maxWidth: 420,
    width: '100%',
    alignSelf: 'center',
  },
  modalTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  modalBody: {
    fontFamily: fonts.bnRegular,
    lineHeight: 24,
    includeFontPadding: true,
  },
  modalActions: {
    flexDirection: 'row',
    gap: spacing.sm,
    marginTop: spacing.xs,
  },
  modalBtn: {
    flex: 1,
    minHeight: 48,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: spacing.md,
  },
  modalBtnText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
});
