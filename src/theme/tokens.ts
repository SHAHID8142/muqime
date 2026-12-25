// MUQIME Vibrant Sanctuary tokens (design/tokens.json is the source record)
export const light = {
  surface: '#F5F7F5', card: '#FFFFFF', ink: '#12291E',
  secondary: '#4A5E53', muted: '#556B5F', track: '#DCE5DE',
  primary: '#A8EA3B', onPrimary: '#0E291B', pine: '#123524',
};
export const dark = {
  surface: '#0C1410', card: '#16221C', ink: '#F3F7F4',
  secondary: '#A8C0B2', muted: '#88A092', track: '#26382F',
  primary: '#A8EA3B', onPrimary: '#0C1410', pine: '#F3F7F4',
};
export type ThemeMode = 'system' | 'light' | 'dark'; // default: system
export type TextSize = 'default' | 'larger' | 'largest';
export const textScale: Record<TextSize, number> = { default: 1, larger: 1.125, largest: 1.25 };
export const MIN_FONT = 14;
