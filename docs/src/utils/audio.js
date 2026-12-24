/**
 * Sensory-friendly audio chimes & optional speech synthesis.
 * Uses Web Audio API so it works 100% offline with soft, gentle sine tones.
 */

let audioCtx = null;

function getAudioContext() {
  if (typeof window === 'undefined') return null;
  const Ctx = window.AudioContext || window.webkitAudioContext;
  if (!Ctx) return null;
  if (!audioCtx) {
    audioCtx = new Ctx();
  }
  if (audioCtx.state === 'suspended') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

function playTone(freq, startOffset, duration, volume = 0.08, type = 'sine') {
  const ctx = getAudioContext();
  if (!ctx) return;

  const now = ctx.currentTime + startOffset;
  const osc = ctx.createOscillator();
  const gain = ctx.createGain();

  osc.type = type;
  osc.frequency.setValueAtTime(freq, now);

  // Soft attack and gentle decay so sounds are never startling
  gain.gain.setValueAtTime(0.0001, now);
  gain.gain.exponentialRampToValueAtTime(volume, now + 0.04);
  gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);

  osc.connect(gain);
  gain.connect(ctx.destination);

  osc.start(now);
  osc.stop(now + duration + 0.02);
}

export function playStepChime(enabled = true) {
  if (!enabled) return;
  playTone(523.25, 0, 0.25, 0.06); // C5 soft pop
  playTone(659.25, 0.08, 0.3, 0.05); // E5
}

export function playWarningChime(enabled = true) {
  if (!enabled) return;
  playTone(440, 0, 0.45, 0.06); // A4
  playTone(392, 0.22, 0.55, 0.05); // G4 gentle two-note transition cue
}

export function playTimerCompleteChime(enabled = true) {
  if (!enabled) return;
  playTone(523.25, 0, 0.45, 0.07); // C5
  playTone(659.25, 0.18, 0.45, 0.07); // E5
  playTone(783.99, 0.36, 0.7, 0.07); // G5
}

export function playCelebrationChime(enabled = true) {
  if (!enabled) return;
  playTone(523.25, 0, 0.35, 0.07); // C5
  playTone(659.25, 0.12, 0.35, 0.07); // E5
  playTone(783.99, 0.24, 0.4, 0.07); // G5
  playTone(1046.5, 0.38, 0.85, 0.065); // C6 warm sparkle
}

export function playGentleClick(enabled = true) {
  if (!enabled) return;
  playTone(392, 0, 0.12, 0.035);
}

export function speakText(text, enabled = false) {
  if (!enabled || typeof window === 'undefined' || !('speechSynthesis' in window)) return;
  try {
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.rate = 0.92; // slightly slower, clearer cadence
    utterance.pitch = 1.05;
    utterance.volume = 0.9;
    window.speechSynthesis.speak(utterance);
  } catch {
    // Gracefully ignore speech synthesis errors
  }
}

export function stopSpeaking() {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
  try {
    window.speechSynthesis.cancel();
  } catch {
    // ignore
  }
}
