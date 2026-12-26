// MUQIME Vibrant Sanctuary — Typed Design Tokens (v4.1 owner-approved 2026-12-26)
// Source of truth: design/tokens.json

export interface ColorPalette {
  surface: string;
  surfaceCard: string;
  surfaceRecessed: string;
  navSurface: string;
  navIndicator: string;
  onSurface: string;
  secondaryText: string;
  mutedText: string;
  disabledText: string;
  primary: string;
  primaryHover: string;
  onPrimary: string;
  brandPine: string;
  onBrandPine: string;
  track: string;
  hairline: string;
  topHighlight: string;
  rowPress: string;
  heroSurface: readonly [string, string];
  badgePeach: string;
  onBadgePeach: string;
  badgeWajib: string;
  onBadgeWajib: string;
  badgeAqua: string;
  onBadgeAqua: string;
  badgeSage: string;
  onBadgeSage: string;
  unitAqua: readonly [string, string];
  unitPeach: readonly [string, string];
  unitSage: readonly [string, string];
  unitInk: string;
  unitSub: string;
  destructiveBg: string;
  destructiveInk: string;
  knobOn: string;
  knobOff: string;
  switchOnBg: string;
}

export const lightPalette: ColorPalette = {
  surface: '#F5F7F5',
  surfaceCard: '#FFFFFF',
  surfaceRecessed: '#EAEFE9',
  navSurface: '#EDF2EE',
  navIndicator: '#D9F4B4',
  onSurface: '#12291E',
  secondaryText: '#43574C',
  mutedText: '#556B5F',
  disabledText: '#7B9184',
  primary: '#A8EA3B',
  primaryHover: '#9BE02E',
  onPrimary: '#0E291B',
  brandPine: '#123524',
  onBrandPine: '#FFFFFF',
  track: '#DCE5DE',
  hairline: 'rgba(18, 41, 30, 0.09)',
  topHighlight: 'transparent',
  rowPress: 'rgba(18, 41, 30, 0.04)',
  heroSurface: ['#E7F6FA', '#D8F0F8'] as const,
  badgePeach: '#FDECE7',
  onBadgePeach: '#A6361D',
  badgeWajib: '#FFF1DE',
  onBadgeWajib: '#7A5311',
  badgeAqua: '#E4F5FA',
  onBadgeAqua: '#0F4C5C',
  badgeSage: '#ECFAD8',
  onBadgeSage: '#1E4D2B',
  unitAqua: ['#E4F5FA', '#CCEEFA'] as const,
  unitPeach: ['#FFF1DE', '#FDE0BA'] as const,
  unitSage: ['#ECFAD8', '#D9F4B4'] as const,
  unitInk: '#12291E',
  unitSub: '#3B4F44',
  destructiveBg: '#FDECE7',
  destructiveInk: '#B91C1C',
  knobOn: '#FFFFFF',
  knobOff: '#FFFFFF',
  switchOnBg: '#123524',
};

export const darkPalette: ColorPalette = {
  surface: '#0C1410',
  surfaceCard: '#16221C',
  surfaceRecessed: '#1C2B23',
  navSurface: '#121B16',
  navIndicator: '#274030',
  onSurface: '#F3F7F4',
  secondaryText: '#B4C8BC',
  mutedText: '#88A092',
  disabledText: '#5E7467',
  primary: '#A8EA3B',
  primaryHover: '#B6F054',
  onPrimary: '#0C1410',
  brandPine: '#F3F7F4',
  onBrandPine: '#0C1410',
  track: '#26382F',
  hairline: 'rgba(243, 247, 244, 0.08)',
  topHighlight: 'rgba(243, 247, 244, 0.08)',
  rowPress: 'rgba(243, 247, 244, 0.05)',
  heroSurface: ['#152821', '#10201A'] as const,
  badgePeach: '#321C17',
  onBadgePeach: '#F2A490',
  badgeWajib: '#2E2414',
  onBadgeWajib: '#E8C57B',
  badgeAqua: '#132830',
  onBadgeAqua: '#84D7EB',
  badgeSage: '#172B20',
  onBadgeSage: '#A8EA3B',
  unitAqua: ['#12272E', '#0F2026'] as const,
  unitPeach: ['#291F16', '#211811'] as const,
  unitSage: ['#162B1F', '#122319'] as const,
  unitInk: '#F3F7F4',
  unitSub: '#A9BFB2',
  destructiveBg: '#321A1A',
  destructiveInk: '#F49797',
  knobOn: '#0C1410',
  knobOff: '#88A092',
  switchOnBg: '#A8EA3B',
};

export type ThemeMode = 'system' | 'light' | 'dark';
export type TextSize = 'default' | 'larger' | 'largest';

export const MIN_FONT = 14;

export const textScale: Record<TextSize, number> = {
  default: 1,
  larger: 1.125,
  largest: 1.25,
};

export const spacing = {
  xs: 4,
  sm: 8,
  md: 12,
  base: 16,
  lg: 20,
  xl: 24,
  xxl: 32,
} as const;

export const radius = {
  sm: 10,
  row: 16,
  opt: 18,
  deck: 20,
  unit: 22,
  card: 24,
  sheet: 28,
  pill: 9999,
} as const;

export const fonts = {
  bnRegular: 'NotoSerifBengali_400Regular',
  bnMedium: 'NotoSerifBengali_500Medium',
  bnSemiBold: 'NotoSerifBengali_600SemiBold',
  bnBold: 'NotoSerifBengali_700Bold',
} as const;

export function scaledFont(base: number, size: TextSize): number {
  return Math.max(MIN_FONT, Math.round(base * textScale[size]));
}
