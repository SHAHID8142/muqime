import { useEffect, useMemo, useState } from 'react';
import { View, Text, StyleSheet, useColorScheme, Pressable, ScrollView, Image, ImageSourcePropType } from 'react-native';
import { light, dark } from '../src/theme/tokens';
import { prayerTimesFor, DHAKA, PrayerKey } from '../src/prayer/calc';

const BN = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
const bn = (s: string) => s.replace(/\d/g, d => BN[+d]);
const fmt = (d: Date) => bn(d.toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit' }));

const PRAYERS: { key: PrayerKey; name: string; img: ImageSourcePropType }[] = [
  { key: 'fajr', name: 'ফজর', img: require('../assets/illustrations/fajr_dawn_clay.webp') },
  { key: 'dhuhr', name: 'যোহর', img: require('../assets/illustrations/dhuhr_sun_clay.webp') },
  { key: 'asr', name: 'আসর', img: require('../assets/illustrations/asr_afternoon_clay.webp') },
  { key: 'maghrib', name: 'মাগরিব', img: require('../assets/illustrations/maghrib_sunset_clay.webp') },
  { key: 'isha', name: 'এশা', img: require('../assets/illustrations/isha_night_clay.webp') },
];

export default function PrayerTimesScreen() {
  const t = useColorScheme() === 'dark' ? dark : light;
  const [now, setNow] = useState(new Date());
  const [on, setOn] = useState<Record<PrayerKey, boolean>>(
    { fajr: true, dhuhr: true, asr: true, maghrib: true, isha: true });
  useEffect(() => {
    const id = setInterval(() => setNow(new Date()), 30000);
    return () => clearInterval(id);
  }, []);

  const dayKey = now.toDateString();
  const times = useMemo(() => prayerTimesFor(DHAKA, now), [dayKey]); // eslint-disable-line
  const next = PRAYERS.find(p => times[p.key] > now) ?? PRAYERS[0];
  const nextTime = times[next.key] > now ? times[next.key]
    : prayerTimesFor(DHAKA, new Date(now.getTime() + 86400000))[next.key];
  const mins = Math.max(0, Math.round((nextTime.getTime() - now.getTime()) / 60000));
  const remain = mins >= 60
    ? `আরো ${bn(String(Math.floor(mins / 60)))} ঘণ্টা ${bn(String(mins % 60))} মিনিট বাকি`
    : `আরো ${bn(String(mins))} মিনিট বাকি`;

  return (
    <ScrollView style={{ backgroundColor: t.surface }} contentContainerStyle={styles.root}>
      <Text style={[styles.small, { color: t.muted }]}>ঢাকা, বাংলাদেশ</Text>
      <Text style={[styles.h1, { color: t.ink }]}>আজকের নামাজের সময়</Text>

      <View style={[styles.hero, { backgroundColor: t.card }]}>
        <Image source={require('../assets/illustrations/prayer_hero_clay.webp')}
          style={styles.heroImg} resizeMode="contain" />
        <View style={styles.badge}><Text style={styles.badgeText}>পরবর্তী নামাজ</Text></View>
        <Text style={[styles.heroName, { color: t.ink }]}>{next.name}</Text>
        <Text style={[styles.heroTime, { color: t.ink }]}>{fmt(nextTime)}</Text>
        <Text style={[styles.small, { color: t.muted }]}>{remain}</Text>
      </View>

      {PRAYERS.map(p => (
        <View key={p.key} style={[styles.row, { backgroundColor: t.card },
          p.key === next.key && styles.rowNext]}>
          <Image source={p.img} style={styles.rowImg} resizeMode="contain" />
          <View style={{ flex: 1 }}>
            <Text style={[styles.rowName, { color: t.ink }]}>{p.name}</Text>
            <Text style={[styles.rowTime, { color: t.secondary }]}>{fmt(times[p.key])}</Text>
          </View>
          <Pressable onPress={() => setOn(s => ({ ...s, [p.key]: !s[p.key] }))}
            accessibilityRole="switch" accessibilityState={{ checked: on[p.key] }}
            accessibilityLabel={`${p.name} আজান`}
            style={[styles.switch, { backgroundColor: on[p.key] ? t.pine : t.track }]}>
            <View style={[styles.knob, on[p.key] ? styles.knobOn : styles.knobOff]} />
          </Pressable>
        </View>
      ))}
      <Text style={[styles.small, { color: t.muted, textAlign: 'center' }]}>
        Karachi method · Hanafi Asr · সময় edit শীঘ্রই
      </Text>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  root: { padding: 20, paddingTop: 56, gap: 14, maxWidth: 560, width: '100%', alignSelf: 'center' },
  small: { fontSize: 14, lineHeight: 24 },
  h1: { fontSize: 24, fontWeight: '700', lineHeight: 38, marginBottom: 4 },
  hero: { borderRadius: 24, padding: 20, alignItems: 'center', gap: 4,
    shadowColor: '#123524', shadowOpacity: 0.05, shadowRadius: 18, shadowOffset: { width: 0, height: 4 } },
  heroImg: { width: 130, height: 130 },
  badge: { backgroundColor: '#ECFAD8', borderRadius: 9999, paddingHorizontal: 14, paddingVertical: 5 },
  badgeText: { fontSize: 14, fontWeight: '600', color: '#1E4D2B' },
  heroName: { fontSize: 22, fontWeight: '700', lineHeight: 34, marginTop: 6 },
  heroTime: { fontSize: 34, fontWeight: '700', lineHeight: 48 },
  row: { flexDirection: 'row', alignItems: 'center', gap: 14, borderRadius: 18, padding: 12, paddingHorizontal: 16,
    shadowColor: '#123524', shadowOpacity: 0.05, shadowRadius: 18, shadowOffset: { width: 0, height: 4 } },
  rowNext: { borderWidth: 2, borderColor: '#A8EA3B' },
  rowImg: { width: 52, height: 52 },
  rowName: { fontSize: 16.5, fontWeight: '600', lineHeight: 26 },
  rowTime: { fontSize: 15, lineHeight: 24 },
  switch: { width: 54, height: 32, borderRadius: 9999, justifyContent: 'center' },
  knob: { width: 24, height: 24, borderRadius: 12, backgroundColor: '#fff' },
  knobOn: { alignSelf: 'flex-end', marginRight: 4 },
  knobOff: { alignSelf: 'flex-start', marginLeft: 4 },
});
