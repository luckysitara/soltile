import { Vibration, Platform } from 'react-native';
import * as Haptics from 'expo-haptics';

export const triggerHaptic = (style) => {
  try {
    if (Platform.OS === 'android') {
      Vibration.vibrate(12);
    } else if (Haptics && typeof Haptics.impactAsync === 'function') {
      Haptics.impactAsync(Haptics.ImpactFeedbackStyle?.Light || 'light').catch(() => {});
    }
  } catch (e) {}
};
