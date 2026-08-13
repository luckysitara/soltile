import { Platform } from 'react-native';
import { createAudioPlayer, setAudioModeAsync } from 'expo-audio';

let audioCtx = null;
const toneCache = new Map();

// Configure Expo Audio mode for Android & iOS native media playback
if (Platform.OS !== 'web') {
  try {
    setAudioModeAsync({
      playsInSilentMode: true,
      interruptionMode: 'mixWithOthers',
      shouldPlayInBackground: false,
    }).catch(() => {});
  } catch (e) {}
}

function uint8ToBase64(bytes) {
  let binary = '';
  const len = bytes.byteLength;
  for (let i = 0; i < len; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  if (typeof btoa === 'function') {
    return btoa(binary);
  }
  return globalThis.Buffer ? Buffer.from(bytes).toString('base64') : '';
}

function generateToneWavUri(freq = 440, durationSec = 0.35, sampleRate = 22050) {
  const cacheKey = `${Math.round(freq)}_${durationSec}`;
  if (toneCache.has(cacheKey)) {
    return toneCache.get(cacheKey);
  }

  const numSamples = Math.floor(sampleRate * durationSec);
  const dataSize = numSamples * 2;
  const buffer = new ArrayBuffer(44 + dataSize);
  const view = new DataView(buffer);

  // WAV Header
  view.setUint32(0, 0x52494646, false); // "RIFF"
  view.setUint32(4, 36 + dataSize, true);
  view.setUint32(8, 0x57415645, false); // "WAVE"

  view.setUint32(12, 0x666d7420, false); // "fmt "
  view.setUint32(16, 16, true);
  view.setUint16(20, 1, true); // PCM
  view.setUint16(22, 1, true); // Mono
  view.setUint32(24, sampleRate, true);
  view.setUint32(28, sampleRate * 2, true);
  view.setUint16(32, 2, true);
  view.setUint16(34, 16, true);

  view.setUint32(36, 0x64617461, false); // "data"
  view.setUint32(40, dataSize, true);

  const bytes = new Uint8Array(buffer);
  let offset = 44;
  for (let i = 0; i < numSamples; i++) {
    const t = i / sampleRate;
    const envelope = Math.exp(-t / 0.12);
    const signal = Math.sin(2 * Math.PI * freq * t) * 0.7 + Math.sin(2 * Math.PI * freq * 0.5 * t) * 0.3;
    const sampleVal = Math.max(-1, Math.min(1, signal * envelope));
    const intSample = Math.floor(sampleVal * 32767);
    view.setInt16(offset, intSample, true);
    offset += 2;
  }

  const base64 = uint8ToBase64(bytes);
  const uri = `data:audio/wav;base64,${base64}`;
  toneCache.set(cacheKey, uri);
  return uri;
}

function getAudioContext() {
  if (Platform.OS !== 'web') return null;
  if (!audioCtx && typeof window !== 'undefined') {
    const AudioContextClass = window.AudioContext || window.webkitAudioContext;
    if (AudioContextClass) {
      audioCtx = new AudioContextClass();
    }
  }
  if (audioCtx && audioCtx.state === 'suspended' && typeof audioCtx.resume === 'function') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

function playNativeAudioUri(uri) {
  try {
    if (typeof createAudioPlayer === 'function') {
      const player = createAudioPlayer(uri);
      if (player && typeof player.play === 'function') {
        player.play();
      }
    }
  } catch (e) {}
}

export const AudioSynth = {
  init() {
    if (Platform.OS === 'web') {
      getAudioContext();
    }
  },

  playNote(freq = 440, duration = 0.35) {
    try {
      if (Platform.OS === 'web') {
        const ctx = getAudioContext();
        if (!ctx) return;

        const now = ctx.currentTime;

        const osc1 = ctx.createOscillator();
        osc1.type = 'sine';
        osc1.frequency.setValueAtTime(freq, now);

        const osc2 = ctx.createOscillator();
        osc2.type = 'triangle';
        osc2.frequency.setValueAtTime(freq * 0.5, now);

        const gainNode = ctx.createGain();
        gainNode.gain.setValueAtTime(0.001, now);
        gainNode.gain.linearRampToValueAtTime(0.35, now + 0.015);
        gainNode.gain.exponentialRampToValueAtTime(0.0001, now + duration);

        const filter = ctx.createBiquadFilter();
        filter.type = 'lowpass';
        filter.frequency.setValueAtTime(Math.min(freq * 3, 4000), now);

        osc1.connect(gainNode);
        osc2.connect(gainNode);
        gainNode.connect(filter);
        filter.connect(ctx.destination);

        osc1.start(now);
        osc2.start(now);

        osc1.stop(now + duration + 0.05);
        osc2.stop(now + duration + 0.05);
      } else {
        const uri = generateToneWavUri(freq, duration);
        playNativeAudioUri(uri);
      }
    } catch (e) {}
  },

  playMissSound() {
    try {
      if (Platform.OS === 'web') {
        const ctx = getAudioContext();
        if (!ctx) return;

        const now = ctx.currentTime;
        const osc = ctx.createOscillator();
        osc.type = 'sawtooth';
        osc.frequency.setValueAtTime(140, now);
        osc.frequency.linearRampToValueAtTime(60, now + 0.25);

        const gain = ctx.createGain();
        gain.gain.setValueAtTime(0.25, now);
        gain.gain.exponentialRampToValueAtTime(0.001, now + 0.25);

        osc.connect(gain);
        gain.connect(ctx.destination);

        osc.start(now);
        osc.stop(now + 0.26);
      } else {
        const uri = generateToneWavUri(110, 0.25);
        playNativeAudioUri(uri);
      }
    } catch (e) {}
  },

  playFeverSound() {
    try {
      const notes = [523.25, 659.25, 783.99, 1046.50];
      notes.forEach((freq, idx) => {
        setTimeout(() => {
          AudioSynth.playNote(freq, 0.4);
        }, idx * 60);
      });
    } catch (e) {}
  },

  playWinSound() {
    try {
      const notes = [440, 554.37, 659.25, 880];
      notes.forEach((freq, idx) => {
        setTimeout(() => {
          AudioSynth.playNote(freq, 0.5);
        }, idx * 100);
      });
    } catch (e) {}
  }
};
