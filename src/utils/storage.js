import { INITIAL_APP_STATE, DEFAULT_SETTINGS } from '../data/seedData.js';

const STORAGE_KEY = 'autiroutine_state_v1';

export function loadAppState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return INITIAL_APP_STATE;
    const parsed = JSON.parse(raw);
    if (!parsed || !Array.isArray(parsed.routines) || parsed.routines.length === 0) {
      return INITIAL_APP_STATE;
    }
    return {
      ...INITIAL_APP_STATE,
      ...parsed,
      settings: {
        ...DEFAULT_SETTINGS,
        ...(parsed.settings || {}),
      },
      rewards: Array.isArray(parsed.rewards) ? parsed.rewards : INITIAL_APP_STATE.rewards,
      completedHistory: Array.isArray(parsed.completedHistory) ? parsed.completedHistory : [],
    };
  } catch {
    return INITIAL_APP_STATE;
  }
}

export function saveAppState(state) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    return true;
  } catch {
    // Handle storage quota issues gracefully (e.g., large uploaded photos)
    return false;
  }
}

export function exportStateAsJson(state) {
  const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  const stamp = new Date().toISOString().slice(0, 10);
  link.href = url;
  link.download = `autiroutine-backup-${stamp}.json`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}

/**
 * Resizes an uploaded image file to a compact data URL suitable for localStorage.
 */
export function resizeImageToDataUrl(file, maxDimension = 280) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = (e) => {
      const img = new Image();
      img.onload = () => {
        const scale = Math.min(1, maxDimension / Math.max(img.width, img.height));
        const width = Math.max(1, Math.round(img.width * scale));
        const height = Math.max(1, Math.round(img.height * scale));
        const canvas = document.createElement('canvas');
        canvas.width = width;
        canvas.height = height;
        const ctx = canvas.getContext('2d');
        ctx.drawImage(img, 0, 0, width, height);
        resolve(canvas.toDataURL('image/jpeg', 0.8));
      };
      img.onerror = reject;
      img.src = e.target.result;
    };
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });
}
