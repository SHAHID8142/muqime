import { Platform } from 'react-native';

export type BuiltInSoundId =
  | 'dawn_chime'
  | 'sanctuary_bell'
  | 'soft_mist'
  | 'adhan_makkah'
  | 'adhan_madinah'
  | 'vibrate_only'
  | 'silent'
  | 'custom';

let activeHtmlAudio: HTMLAudioElement | null = null;
let activeCtx: AudioContext | null = null;

export function stopSoundPreview() {
  if (activeHtmlAudio) {
    activeHtmlAudio.pause();
    activeHtmlAudio = null;
  }
  if (activeCtx) {
    activeCtx.close().catch(() => {});
    activeCtx = null;
  }
}

/**
 * Plays a gentle, musical synthesized preview on Web for built-in chimes,
 * or plays the uploaded audio URI for custom files.
 */
export function playSoundPreview(
  id: BuiltInSoundId,
  customUri?: string | null,
  onEnd?: () => void
): boolean {
  stopSoundPreview();
  if (Platform.OS !== 'web') return false;

  if (id === 'custom' && customUri) {
    try {
      const AudioCtor = (globalThis as unknown as { Audio?: new (s: string) => HTMLAudioElement })
        .Audio;
      if (!AudioCtor) return false;
      const el = new AudioCtor(customUri);
      el.onended = () => {
        activeHtmlAudio = null;
        onEnd?.();
      };
      el.play().catch(() => onEnd?.());
      activeHtmlAudio = el;
      return true;
    } catch {
      return false;
    }
  }

  // Synthesize serene, license-free chimes via Web Audio API
  const Ctx = (
    globalThis as unknown as {
      AudioContext?: new () => AudioContext;
      webkitAudioContext?: new () => AudioContext;
    }
  ).AudioContext ||
    (
      globalThis as unknown as {
        webkitAudioContext?: new () => AudioContext;
      }
    ).webkitAudioContext;

  if (!Ctx) return false;

  const patterns: Record<string, { notes: number[]; spacing: number; decay: number }> = {
    dawn_chime: { notes: [523.25, 659.25, 783.99, 1046.5], spacing: 0.28, decay: 1.1 },
    sanctuary_bell: { notes: [392.0, 493.88, 587.33], spacing: 0.42, decay: 1.5 },
    soft_mist: { notes: [440.0, 554.37, 659.25, 880.0], spacing: 0.34, decay: 1.3 },
  };

  const preset = patterns[id];
  if (!preset) return false;

  try {
    const ctx = new Ctx();
    activeCtx = ctx;
    const now = ctx.currentTime;

    preset.notes.forEach((freq, idx) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(freq, now + idx * preset.spacing);

      const t0 = now + idx * preset.spacing;
      gain.gain.setValueAtTime(0.0001, t0);
      gain.gain.exponentialRampToValueAtTime(0.16, t0 + 0.04);
      gain.gain.exponentialRampToValueAtTime(0.0001, t0 + preset.decay);

      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(t0);
      osc.stop(t0 + preset.decay + 0.05);
    });

    const totalMs = (preset.notes.length * preset.spacing + preset.decay) * 1000;
    setTimeout(() => {
      if (activeCtx === ctx) {
        ctx.close().catch(() => {});
        activeCtx = null;
        onEnd?.();
      }
    }, totalMs);
    return true;
  } catch {
    return false;
  }
}
