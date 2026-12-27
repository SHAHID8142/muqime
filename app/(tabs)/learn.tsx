import React from 'react';
import { Image, ImageSourcePropType, Platform, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useTheme } from '../../src/design-system/ThemeContext';
import { fonts, radius, spacing } from '../../src/design-system/tokens';
import { illustration } from '../../assets/illustrations/registry';

export default function LearnTab() {
  const { colors, isDark, fs } = useTheme();
  const art = illustration('wudu_hero_clay') as ImageSourcePropType | null;

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: colors.surface }]} edges={['top', 'left', 'right']}>
      <View style={styles.container}>
        <Text
          style={[
            styles.title,
            { color: colors.onSurface, fontSize: fs(23), lineHeight: Math.round(fs(23) * 1.4) },
          ]}
        >
          নামাজ ও অজু শিক্ষা
        </Text>

        <View
          style={[
            styles.card,
            { backgroundColor: colors.surfaceCard },
            !isDark && styles.lightShadow,
            isDark && { borderTopWidth: 1, borderTopColor: colors.topHighlight },
          ]}
        >
          {art && (
            <Image source={art} style={styles.art} resizeMode="contain" accessibilityIgnoresInvertColors />
          )}

          <View style={[styles.badge, { backgroundColor: colors.badgeAqua }]}>
            <Text style={[styles.badgeText, { color: colors.onBadgeAqua, fontSize: fs(14) }]}>
              পরবর্তী ধাপে যুক্ত হচ্ছে
            </Text>
          </View>

          <Text
            style={[
              styles.cardTitle,
              { color: colors.onSurface, fontSize: fs(20), lineHeight: Math.round(fs(20) * 1.4) },
            ]}
          >
            অজু, ৫ ওয়াক্ত নামাজ ও তেলাওয়াত
          </Text>

          <Text
            style={[
              styles.cardBody,
              { color: colors.secondaryText, fontSize: fs(15), lineHeight: Math.round(fs(15) * 1.65) },
            ]}
          >
            প্রতিটি ধর্মীয় তথ্য ও আরবি তেলাওয়াত আলেম ও হাফেজের যাচাইকৃত অনুমোদনের পর এখানে ধাপে ধাপে যুক্ত হবে।
          </Text>
        </View>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1 },
  container: {
    flex: 1,
    paddingHorizontal: spacing.lg,
    paddingTop: spacing.md,
    gap: spacing.lg,
    maxWidth: 560,
    width: '100%',
    alignSelf: 'center',
  },
  title: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    includeFontPadding: true,
  },
  card: {
    borderRadius: radius.card,
    padding: spacing.xl,
    alignItems: 'center',
    gap: spacing.md,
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
  art: {
    width: 112,
    height: 112,
  },
  badge: {
    borderRadius: radius.pill,
    paddingHorizontal: 14,
    paddingVertical: 4,
  },
  badgeText: {
    fontFamily: fonts.bnSemiBold,
    fontWeight: '600',
    includeFontPadding: true,
  },
  cardTitle: {
    fontFamily: fonts.bnBold,
    fontWeight: '700',
    textAlign: 'center',
    includeFontPadding: true,
  },
  cardBody: {
    fontFamily: fonts.bnRegular,
    textAlign: 'center',
    includeFontPadding: true,
  },
});
