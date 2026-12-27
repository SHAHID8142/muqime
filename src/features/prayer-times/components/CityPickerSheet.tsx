import React, { useMemo, useState } from 'react';
import {
  ActivityIndicator,
  FlatList,
  Modal,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { Check, LocateFixed, MapPin, Search, X } from 'lucide-react-native';
import { useTheme } from '../../../design-system/ThemeContext';
import { fonts, radius, spacing } from '../../../design-system/tokens';
import { BANGLADESH_CITIES, CityOption } from '../data/cities';
import { CustomLocation, LocationMode } from '../usePrayerTimesStore';

interface CityPickerSheetProps {
  visible: boolean;
  locationMode: LocationMode;
  selectedCityId: string;
  customLocation: CustomLocation | null;
  onSelectCity: (cityId: string) => void;
  onSetLocation: (loc: CustomLocation, mode: 'gps' | 'custom') => void;
  onClose: () => void;
}

function findNearestCity(lat: number, lon: number): CityOption {
  let best = BANGLADESH_CITIES[0];
  let bestDist = Infinity;
  for (const c of BANGLADESH_CITIES) {
    const d = (c.latitude - lat) ** 2 + (c.longitude - lon) ** 2;
    if (d < bestDist) {
      bestDist = d;
      best = c;
    }
  }
  return best;
}

export function CityPickerSheet({
  visible,
  locationMode,
  selectedCityId,
  customLocation,
  onSelectCity,
  onSetLocation,
  onClose,
}: CityPickerSheetProps) {
  const { colors, isDark, fs } = useTheme();
  const [tab, setTab] = useState<'list' | 'manual'>('list');
  const [query, setQuery] = useState('');
  const [detecting, setDetecting] = useState(false);
  const [gpsError, setGpsError] = useState<string | null>(null);

  // Manual entry fields
  const [manualName, setManualName] = useState(customLocation?.name ?? '');
  const [manualLat, setManualLat] = useState(
    customLocation ? String(customLocation.latitude) : '23.8103'
  );
  const [manualLon, setManualLon] = useState(
    customLocation ? String(customLocation.longitude) : '90.4125'
  );
  const [manualErr, setManualErr] = useState<string | null>(null);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return BANGLADESH_CITIES;
    return BANGLADESH_CITIES.filter(
      (c) => c.name.includes(q) || c.enName.toLowerCase().includes(q)
    );
  }, [query]);

  const handleAutoDetect = () => {
    setGpsError(null);
    const geo = typeof navigator !== 'undefined' ? navigator.geolocation : undefined;
    if (!geo) {
      setGpsError('এই ডিভাইসে অটো লোকেশন পাওয়া যায়নি — নিচ থেকে শহর বাছাই করুন।');
      return;
    }
    setDetecting(true);
    geo.getCurrentPosition(
      (pos) => {
        const lat = Number(pos.coords.latitude.toFixed(4));
        const lon = Number(pos.coords.longitude.toFixed(4));
        const nearest = findNearestCity(lat, lon);
        const distDeg = Math.hypot(nearest.latitude - lat, nearest.longitude - lon);
        const name = distDeg < 0.6 ? `${nearest.name} (অটো)` : 'আপনার অবস্থান (অটো)';
        onSetLocation(
          { name, regionBn: distDeg < 0.6 ? nearest.regionBn : '', latitude: lat, longitude: lon },
          'gps'
        );
        setDetecting(false);
        onClose();
      },
      () => {
        setDetecting(false);
        setGpsError('লোকেশন অনুমতি দেওয়া হয়নি — নিচ থেকে শহর বাছাই বা ম্যানুয়াল লিখুন।');
      },
      { enableHighAccuracy: false, timeout: 10000 }
    );
  };

  const handleSaveManual = () => {
    const name = manualName.trim();
    const lat = Number(manualLat);
    const lon = Number(manualLon);
    if (!name) {
      setManualErr('এলাকা বা শহরের নাম লিখুন।');
      return;
    }
    if (Number.isNaN(lat) || lat < -90 || lat > 90 || Number.isNaN(lon) || lon < -180 || lon > 180) {
      setManualErr('সঠিক অক্ষাংশ (-90 থেকে 90) ও দ্রাঘিমাংশ (-180 থেকে 180) দিন।');
      return;
    }
    setManualErr(null);
    onSetLocation({ name, regionBn: 'ম্যানুয়াল', latitude: lat, longitude: lon }, 'custom');
    onClose();
  };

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
                অবস্থান নির্বাচন করুন
              </Text>
              <Text
                style={[
                  styles.subtitle,
                  { color: colors.mutedText, fontSize: fs(14), lineHeight: Math.round(fs(14) * 1.5) },
                ]}
              >
                অটো জিপিএস অথবা ম্যানুয়াল শহর বেছে নিন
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

          {/* Auto-Detect GPS Action Row */}
          <Pressable
            onPress={handleAutoDetect}
            disabled={detecting}
            accessibilityRole="button"
            accessibilityLabel="অটো লোকেশন চালু করুন"
            style={({ pressed }) => [
              styles.gpsBtn,
              {
                backgroundColor: locationMode === 'gps' ? colors.badgeSage : colors.surface,
                borderColor: colors.hairline,
              },
              pressed && { backgroundColor: colors.surfaceRecessed },
            ]}
          >
            {detecting ? (
              <ActivityIndicator size="small" color={colors.brandPine} />
            ) : (
              <LocateFixed size={20} strokeWidth={1.75} color={colors.onBadgeSage} />
            )}
            <View style={{ flex: 1 }}>
              <Text style={[styles.gpsTitle, { color: colors.onSurface, fontSize: fs(15.5) }]}>
                {detecting ? 'অবস্থান খোঁজা হচ্ছে...' : 'অটো লোকেশন (GPS)'}
              </Text>
              <Text style={[styles.gpsSub, { color: colors.mutedText, fontSize: fs(14) }]}>
                আপনার বর্তমান স্থানাঙ্ক থেকে স্বয়ংক্রিয় সময়
              </Text>
            </View>
            {locationMode === 'gps' && (
              <View style={[styles.checkPill, { backgroundColor: colors.brandPine }]}>
                <Check size={15} strokeWidth={2} color={colors.onBrandPine} />
              </View>
            )}
          </Pressable>

          {gpsError && (
            <Text style={[styles.errText, { color: colors.destructiveInk, fontSize: fs(14) }]}>
              {gpsError}
            </Text>
          )}

          {/* Mode Tabs: City List vs Manual Entry */}
          <View style={[styles.segmented, { backgroundColor: colors.surfaceRecessed }]}>
            <Pressable
              onPress={() => setTab('list')}
              style={[styles.segBtn, tab === 'list' && { backgroundColor: colors.brandPine }]}
            >
              <Text
                style={[
                  styles.segText,
                  { color: tab === 'list' ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
                ]}
              >
                শহরের তালিকা
              </Text>
            </Pressable>
            <Pressable
              onPress={() => setTab('manual')}
              style={[styles.segBtn, tab === 'manual' && { backgroundColor: colors.brandPine }]}
            >
              <Text
                style={[
                  styles.segText,
                  { color: tab === 'manual' ? colors.onBrandPine : colors.secondaryText, fontSize: fs(14) },
                ]}
              >
                নিজে লিখুন (ম্যানুয়াল)
              </Text>
            </Pressable>
          </View>

          {tab === 'list' ? (
            <>
              <View style={[styles.searchBox, { backgroundColor: colors.surface, borderColor: colors.hairline }]}>
                <Search size={18} strokeWidth={1.75} color={colors.mutedText} />
                <TextInput
                  value={query}
                  onChangeText={setQuery}
                  placeholder="শহর খুঁজুন (যেমন: ঢাকা, সিলেট)"
                  placeholderTextColor={colors.mutedText}
                  style={[styles.input, { color: colors.onSurface, fontSize: fs(15) }]}
                  accessibilityLabel="শহর খুঁজুন"
                />
              </View>

              <FlatList
                data={filtered}
                keyExtractor={(item) => item.id}
                style={styles.list}
                keyboardShouldPersistTaps="handled"
                ListEmptyComponent={
                  <Text style={[styles.emptyText, { color: colors.mutedText, fontSize: fs(14.5) }]}>
                    এই নামে কোনো শহর পাওয়া যায়নি — “নিজে লিখুন” ট্যাবে যোগ করুন।
                  </Text>
                }
                renderItem={({ item }) => {
                  const selected = locationMode === 'city' && item.id === selectedCityId;
                  return (
                    <Pressable
                      onPress={() => {
                        onSelectCity(item.id);
                        setQuery('');
                        onClose();
                      }}
                      accessibilityRole="button"
                      accessibilityState={{ selected }}
                      style={({ pressed }) => [
                        styles.cityRow,
                        { borderBottomColor: colors.hairline },
                        pressed && { backgroundColor: colors.surfaceRecessed },
                      ]}
                    >
                      <MapPin size={17} strokeWidth={1.75} color={colors.mutedText} />
                      <View style={{ flex: 1 }}>
                        <Text style={[styles.cityName, { color: colors.onSurface, fontSize: fs(15.5) }]}>
                          {item.name}
                        </Text>
                        <Text style={[styles.cityEn, { color: colors.mutedText, fontSize: fs(14) }]}>
                          {item.enName}, {item.regionBn}
                        </Text>
                      </View>
                      {selected && (
                        <View style={[styles.checkPill, { backgroundColor: colors.badgeSage }]}>
                          <Check size={16} strokeWidth={2} color={colors.onBadgeSage} />
                        </View>
                      )}
                    </Pressable>
                  );
                }}
              />
            </>
          ) : (
            <View style={styles.manualForm}>
              <View style={styles.field}>
                <Text style={[styles.fieldLabel, { color: colors.onSurface, fontSize: fs(14.5) }]}>
                  এলাকা বা শহরের নাম
                </Text>
                <TextInput
                  value={manualName}
                  onChangeText={setManualName}
                  placeholder="যেমন: উত্তরা, ঢাকা বা লন্ডন"
                  placeholderTextColor={colors.mutedText}
                  style={[
                    styles.manualInput,
                    { backgroundColor: colors.surface, borderColor: colors.hairline, color: colors.onSurface, fontSize: fs(15) },
                  ]}
                />
              </View>

              <View style={styles.coordRow}>
                <View style={[styles.field, { flex: 1 }]}>
                  <Text style={[styles.fieldLabel, { color: colors.onSurface, fontSize: fs(14) }]}>
                    অক্ষাংশ (Latitude)
                  </Text>
                  <TextInput
                    value={manualLat}
                    onChangeText={setManualLat}
                    keyboardType="numeric"
                    placeholder="23.8103"
                    placeholderTextColor={colors.mutedText}
                    style={[
                      styles.manualInput,
                      { backgroundColor: colors.surface, borderColor: colors.hairline, color: colors.onSurface, fontSize: fs(15) },
                    ]}
                  />
                </View>
                <View style={[styles.field, { flex: 1 }]}>
                  <Text style={[styles.fieldLabel, { color: colors.onSurface, fontSize: fs(14) }]}>
                    দ্রাঘিমাংশ (Longitude)
                  </Text>
                  <TextInput
                    value={manualLon}
                    onChangeText={setManualLon}
                    keyboardType="numeric"
                    placeholder="90.4125"
                    placeholderTextColor={colors.mutedText}
                    style={[
                      styles.manualInput,
                      { backgroundColor: colors.surface, borderColor: colors.hairline, color: colors.onSurface, fontSize: fs(15) },
                    ]}
                  />
                </View>
              </View>

              {manualErr && (
                <Text style={[styles.errText, { color: colors.destructiveInk, fontSize: fs(14) }]}>
                  {manualErr}
                </Text>
              )}

              <Pressable
                onPress={handleSaveManual}
                style={({ pressed }) => [
                  styles.saveBtn,
                  { backgroundColor: colors.primary },
                  pressed && { borderRadius: 16, transform: [{ scale: 0.985 }] },
                ]}
              >
                <Text style={[styles.saveText, { color: colors.onPrimary, fontSize: fs(15.5) }]}>
                  অবস্থান সংরক্ষণ করুন
                </Text>
              </Pressable>
            </View>
          )}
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
    maxHeight: '86%',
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
    includeFontPadding: true,
  },
  closeBtn: {
    width: 44,
    height: 44,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  gpsBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    padding: spacing.md,
    borderRadius: radius.opt,
    borderWidth: 1,
    minHeight: 60,
  },
  gpsTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  gpsSub: {
    fontFamily: fonts.bnRegular,
    includeFontPadding: true,
  },
  errText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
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
  },
  segText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  searchBox: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    borderWidth: 1,
    borderRadius: radius.row,
    paddingHorizontal: spacing.base,
    minHeight: 46,
  },
  input: {
    flex: 1,
    fontFamily: fonts.bnRegular,
    paddingVertical: 8,
  },
  list: {
    maxHeight: 270,
  },
  cityRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    paddingVertical: spacing.md,
    borderBottomWidth: 1,
    minHeight: 54,
  },
  cityName: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  cityEn: {
    fontFamily: fonts.bnRegular,
    includeFontPadding: true,
  },
  checkPill: {
    width: 30,
    height: 30,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  emptyText: {
    fontFamily: fonts.bnRegular,
    textAlign: 'center',
    paddingVertical: spacing.lg,
  },
  manualForm: {
    gap: spacing.md,
    paddingTop: spacing.xs,
  },
  field: {
    gap: 6,
  },
  fieldLabel: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  coordRow: {
    flexDirection: 'row',
    gap: spacing.md,
  },
  manualInput: {
    minHeight: 48,
    borderWidth: 1,
    borderRadius: radius.row,
    paddingHorizontal: spacing.base,
    fontFamily: fonts.bnRegular,
  },
  saveBtn: {
    minHeight: 50,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
  },
  saveText: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
});
