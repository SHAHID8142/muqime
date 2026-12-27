import { Platform } from 'react-native';
import * as Haptics from 'expo-haptics';

/**
 * Subtle native Android/iOS selection haptic feedback; safe no-op on Web.
 */
export function triggerSelectionHaptic(): void {
  if (Platform.OS === 'web') return;
  void Haptics.selectionAsync().catch(() => {});
}

/**
 * Light impact haptic for primary actions (Save, Reset, Toggle); safe no-op on Web.
 */
export function triggerImpactHaptic(): void {
  if (Platform.OS === 'web') return;
  void Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
}

/**
 * Standard Material 3 ripple config for Android Pressables.
 */
export function m3Ripple(color: string, borderless = false) {
  return Platform.OS === 'android' ? { color, borderless } : undefined;
}
