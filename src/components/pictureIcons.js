/**
 * Warm, high-clarity illustrated SVG picture cards designed for autistic children.
 * Clear shapes, gentle colors, and instantly recognizable silhouettes — 100% offline.
 */

export const PICTURE_CATALOG = [
  { id: 'wake', label: 'Wake Up' },
  { id: 'hands', label: 'Wash Hands' },
  { id: 'teeth', label: 'Brush Teeth' },
  { id: 'clothes', label: 'Get Dressed' },
  { id: 'breakfast', label: 'Breakfast' },
  { id: 'backpack', label: 'Backpack' },
  { id: 'sensory', label: 'Quiet Break' },
  { id: 'snack', label: 'Snack' },
  { id: 'study', label: 'Learning' },
  { id: 'play', label: 'Outdoor Play' },
  { id: 'tidy', label: 'Tidy Up' },
  { id: 'screenoff', label: 'Screen Rest' },
  { id: 'bath', label: 'Bath Time' },
  { id: 'pajamas', label: 'Pajamas' },
  { id: 'book', label: 'Story Book' },
  { id: 'sleep', label: 'Sleep' },
  { id: 'water', label: 'Drink Water' },
  { id: 'music', label: 'Music Time' },
  { id: 'shoes', label: 'Shoes On' },
  { id: 'hug', label: 'Hug & Calm' },
  { id: 'walk', label: 'Walk' },
  { id: 'car', label: 'Car Ride' },
  { id: 'art', label: 'Art & Draw' },
  { id: 'medicine', label: 'Vitamins' },
];

const SVG_MAP = {
  wake: `
    <circle cx="48" cy="44" r="16" fill="#F4B955" stroke="#9E6814" stroke-width="3"/>
    <path d="M48 16v8M48 64v4M22 44h-6M80 44h-6M29 25l5 5M67 25l-5 5" stroke="#D8962E" stroke-width="3.5" stroke-linecap="round"/>
    <path d="M18 68c8-10 20-14 30-14s22 4 30 14" fill="#A9D6CC" stroke="#2D7D7A" stroke-width="3" stroke-linecap="round"/>
    <circle cx="42" cy="42" r="2.2" fill="#4E3511"/>
    <circle cx="54" cy="42" r="2.2" fill="#4E3511"/>
    <path d="M43 49c2.5 2.5 7.5 2.5 10 0" stroke="#4E3511" stroke-width="2.5" stroke-linecap="round" fill="none"/>
  `,
  hands: `
    <path d="M48 18c-8 10-12 16-12 22a12 12 0 0 0 24 0c0-6-4-12-12-22z" fill="#7FB7E0" stroke="#356894" stroke-width="3" stroke-linejoin="round"/>
    <path d="M26 62c0-7 6-11 13-11h18c7 0 13 4 13 11 0 6-6 12-14 12H40c-8 0-14-6-14-12z" fill="#F2C8A2" stroke="#8C5D39" stroke-width="3"/>
    <circle cx="32" cy="46" r="5" fill="#FFFFFF" stroke="#4F86B5" stroke-width="2.5"/>
    <circle cx="66" cy="44" r="6" fill="#FFFFFF" stroke="#4F86B5" stroke-width="2.5"/>
    <circle cx="59" cy="56" r="4" fill="#FFFFFF" stroke="#4F86B5" stroke-width="2.2"/>
  `,
  teeth: `
    <path d="M20 56l42-18 6 12-42 18c-4 1.5-8-1-9-4.5-1-3 0-6.5 3-7.5z" fill="#52ABA7" stroke="#1E5B58" stroke-width="3" stroke-linejoin="round"/>
    <rect x="52" y="29" width="22" height="12" rx="4" transform="rotate(-22 52 29)" fill="#FFFFFF" stroke="#1E5B58" stroke-width="3"/>
    <path d="M56 29c4-4 12-4 15 0" fill="#B6E3DF" stroke="#2D7D7A" stroke-width="2.5" stroke-linecap="round"/>
    <path d="M30 26l2 5 5 2-5 2-2 5-2-5-5-2 5-2 2-5z" fill="#E8B04F" stroke="#9E6814" stroke-width="1.5"/>
    <circle cx="75" cy="58" r="4" fill="#FFFFFF" stroke="#4F86B5" stroke-width="2"/>
  `,
  clothes: `
    <path d="M34 24l14 7 14-7 15 11-9 12-8-6v31H36V41l-8 6-9-12 15-11z" fill="#A9A9DC" stroke="#4B4B85" stroke-width="3" stroke-linejoin="round"/>
    <path d="M39 27c2 5 16 5 18 0" stroke="#4B4B85" stroke-width="2.8" fill="none" stroke-linecap="round"/>
    <circle cx="48" cy="48" r="5" fill="#F4C96B" stroke="#9E6814" stroke-width="2"/>
  `,
  breakfast: `
    <path d="M20 48h56c-2 18-13 28-28 28S22 66 20 48z" fill="#F09A7D" stroke="#9E4831" stroke-width="3" stroke-linejoin="round"/>
    <path d="M24 48c4-8 14-12 24-12s20 4 24 12H24z" fill="#FFF3D6" stroke="#9E4831" stroke-width="2.5"/>
    <path d="M38 26c0-5 4-5 4-10M48 24c0-5 4-5 4-10M58 26c0-5 4-5 4-10" stroke="#D27358" stroke-width="3" stroke-linecap="round" fill="none"/>
    <circle cx="38" cy="43" r="3" fill="#E09F3E"/>
    <circle cx="52" cy="42" r="3.5" fill="#D27358"/>
    <circle cx="60" cy="45" r="2.5" fill="#4A9268"/>
  `,
  backpack: `
    <path d="M38 26v-5a10 10 0 0 1 20 0v5" stroke="#2F6648" stroke-width="3.5" fill="none" stroke-linecap="round"/>
    <rect x="26" y="26" width="44" height="48" rx="14" fill="#6BB589" stroke="#2F6648" stroke-width="3"/>
    <rect x="34" y="48" width="28" height="18" rx="7" fill="#E2F1E8" stroke="#2F6648" stroke-width="2.8"/>
    <path d="M34 55h28" stroke="#2F6648" stroke-width="2.5"/>
    <circle cx="48" cy="38" r="4" fill="#F4C96B" stroke="#9E6814" stroke-width="2"/>
  `,
  sensory: `
    <path d="M28 52a20 20 0 0 1 40 0v12a6 6 0 0 1-6 6H56v-20h12" stroke="#4B4B85" stroke-width="3.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
    <rect x="22" y="48" width="12" height="22" rx="6" fill="#A9A9DC" stroke="#4B4B85" stroke-width="3"/>
    <rect x="62" y="48" width="12" height="22" rx="6" fill="#A9A9DC" stroke="#4B4B85" stroke-width="3"/>
    <path d="M48 39c-5-8-14-3-10 4l10 10 10-10c4-7-5-12-10-4z" fill="#F09A7D" stroke="#9E4831" stroke-width="2.2" stroke-linejoin="round"/>
  `,
  snack: `
    <path d="M48 30c-12-5-26 4-24 22 2 14 12 24 21 22 2-.4 4-.4 6 0 9 2 19-8 21-22 2-18-12-27-24-22z" fill="#E87D64" stroke="#913C2A" stroke-width="3"/>
    <path d="M48 30c0-8 4-13 9-14" stroke="#6E4B32" stroke-width="3.5" stroke-linecap="round" fill="none"/>
    <path d="M51 24c6-6 14-5 15 2-6 5-12 4-15-2z" fill="#6BB589" stroke="#2F6648" stroke-width="2.4" stroke-linejoin="round"/>
    <path d="M36 42c-4 3-5 8-5 12" stroke="#FFD7CC" stroke-width="3.5" stroke-linecap="round" fill="none"/>
  `,
  study: `
    <path d="M18 28c10-5 22-4 30 3 8-7 20-8 30-3v40c-10-5-22-4-30 3-8-7-20-8-30-3V28z" fill="#E4EFF8" stroke="#356894" stroke-width="3" stroke-linejoin="round"/>
    <path d="M48 31v40" stroke="#356894" stroke-width="3"/>
    <path d="M26 40h14M26 50h12M56 40h14M56 50h10" stroke="#4F86B5" stroke-width="3" stroke-linecap="round"/>
    <path d="M62 20l14 14-5 5-14-14z" fill="#F4C96B" stroke="#9E6814" stroke-width="2.4"/>
  `,
  play: `
    <circle cx="48" cy="48" r="24" fill="#F4C96B" stroke="#9E6814" stroke-width="3"/>
    <path d="M25 44c16 8 30 8 46 0" stroke="#6BB589" stroke-width="5" fill="none"/>
    <path d="M28 58c12-6 28-6 40 0" stroke="#4F86B5" stroke-width="5" fill="none"/>
    <circle cx="48" cy="26" r="5" fill="#E87D64"/>
    <circle cx="66" cy="46" r="4" fill="#FFFFFF" opacity="0.7"/>
  `,
  tidy: `
    <path d="M22 44h52l-6 28H28L22 44z" fill="#F4C96B" stroke="#9E6814" stroke-width="3" stroke-linejoin="round"/>
    <path d="M18 44h60" stroke="#9E6814" stroke-width="4" stroke-linecap="round"/>
    <rect x="30" y="28" width="16" height="16" rx="3" fill="#6BB589" stroke="#2F6648" stroke-width="2.8"/>
    <circle cx="58" cy="34" r="9" fill="#E87D64" stroke="#913C2A" stroke-width="2.8"/>
    <path d="M40 58h16" stroke="#9E6814" stroke-width="3.5" stroke-linecap="round"/>
  `,
  screenoff: `
    <rect x="26" y="18" width="44" height="60" rx="8" fill="#5D6F7D" stroke="#2A3945" stroke-width="3"/>
    <rect x="32" y="26" width="32" height="40" rx="4" fill="#2A3945"/>
    <path d="M51 37a10 10 0 1 0 5 18 8 8 0 0 1-5-18z" fill="#F4C96B"/>
    <circle cx="48" cy="72" r="2.8" fill="#DCE4EA"/>
    <path d="M62 28l4 0-3 4 4 0" stroke="#A9D6CC" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
  `,
  bath: `
    <path d="M18 48h60v8c0 12-9 20-20 20H38c-11 0-20-8-20-20v-8z" fill="#FFFFFF" stroke="#356894" stroke-width="3" stroke-linejoin="round"/>
    <path d="M15 48h66" stroke="#356894" stroke-width="4" stroke-linecap="round"/>
    <circle cx="34" cy="38" r="8" fill="#C4E1F5" stroke="#4F86B5" stroke-width="2.5"/>
    <circle cx="49" cy="33" r="10" fill="#C4E1F5" stroke="#4F86B5" stroke-width="2.5"/>
    <circle cx="64" cy="39" r="7" fill="#C4E1F5" stroke="#4F86B5" stroke-width="2.5"/>
    <path d="M30 76v4M66 76v4" stroke="#356894" stroke-width="4" stroke-linecap="round"/>
  `,
  pajamas: `
    <rect x="30" y="24" width="36" height="24" rx="8" fill="#A9A9DC" stroke="#4B4B85" stroke-width="3"/>
    <path d="M30 50h36v24H52V60h-8v14H30V50z" fill="#C8C8EC" stroke="#4B4B85" stroke-width="3" stroke-linejoin="round"/>
    <circle cx="41" cy="36" r="2.6" fill="#F4C96B"/>
    <circle cx="55" cy="36" r="2.6" fill="#F4C96B"/>
    <circle cx="48" cy="43" r="2" fill="#F4C96B"/>
    <path d="M40 60l2 3 3 1-3 1-2 3-1-3-3-1 3-1 1-3z" fill="#F4C96B"/>
  `,
  book: `
    <rect x="24" y="20" width="48" height="56" rx="8" fill="#F4C96B" stroke="#9E6814" stroke-width="3"/>
    <rect x="24" y="20" width="12" height="56" rx="4" fill="#D8962E" stroke="#9E6814" stroke-width="3"/>
    <path d="M54 34l3 6 7 1-5 5 1 7-6-3-6 3 1-7-5-5 7-1 3-6z" fill="#FFF8E3" stroke="#9E6814" stroke-width="2"/>
    <path d="M44 62h20" stroke="#9E6814" stroke-width="3" stroke-linecap="round"/>
  `,
  sleep: `
    <path d="M58 22a24 24 0 1 0 16 38 19 19 0 0 1-16-38z" fill="#F4C96B" stroke="#9E6814" stroke-width="3" stroke-linejoin="round"/>
    <path d="M68 24l2 5 5 2-5 2-2 5-2-5-5-2 5-2 2-5z" fill="#A9A9DC" stroke="#4B4B85" stroke-width="1.8"/>
    <circle cx="30" cy="30" r="3" fill="#A9A9DC"/>
    <circle cx="24" cy="48" r="2.2" fill="#F4C96B"/>
    <path d="M64 56h12l-9 11h10" stroke="#6E6EA8" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
  `,
  water: `
    <path d="M32 24h32l-5 50H37L32 24z" fill="#E4EFF8" stroke="#356894" stroke-width="3" stroke-linejoin="round"/>
    <path d="M35 42c6-4 14 4 26 0l-3 28H38l-3-28z" fill="#7FB7E0"/>
    <path d="M54 16l-6 28" stroke="#D27358" stroke-width="4" stroke-linecap="round"/>
  `,
  music: `
    <circle cx="34" cy="64" r="10" fill="#A9A9DC" stroke="#4B4B85" stroke-width="3"/>
    <circle cx="64" cy="58" r="10" fill="#6BB589" stroke="#2F6648" stroke-width="3"/>
    <path d="M44 64V26l30-8v40" stroke="#2F6648" stroke-width="4" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
    <path d="M44 38l30-8" stroke="#4B4B85" stroke-width="4" stroke-linecap="round"/>
  `,
  shoes: `
    <path d="M22 60c0-10 4-22 14-22h8l8 16h18c8 0 12 6 12 12v4H22V60z" fill="#7FB7E0" stroke="#356894" stroke-width="3" stroke-linejoin="round"/>
    <path d="M22 64h60" stroke="#FFFFFF" stroke-width="4"/>
    <path d="M44 46h8M47 52h8" stroke="#FFFFFF" stroke-width="2.8" stroke-linecap="round"/>
  `,
  hug: `
    <path d="M48 74S20 56 20 38a14 14 0 0 1 28-4 14 14 0 0 1 28 4c0 18-28 36-28 36z" fill="#F09A7D" stroke="#9E4831" stroke-width="3" stroke-linejoin="round"/>
    <path d="M36 39c0-4 3-7 7-7" stroke="#FFE3D9" stroke-width="3.5" stroke-linecap="round" fill="none"/>
  `,
  walk: `
    <circle cx="48" cy="24" r="9" fill="#F2C8A2" stroke="#8C5D39" stroke-width="3"/>
    <path d="M48 33v20l-14 20M48 53l16 18M36 42l12-4 14 8" stroke="#2D7D7A" stroke-width="5" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    <path d="M20 74h56" stroke="#6BB589" stroke-width="4" stroke-linecap="round"/>
  `,
  car: `
    <path d="M22 50l8-18h36l8 18v18H22V50z" fill="#E87D64" stroke="#913C2A" stroke-width="3" stroke-linejoin="round"/>
    <path d="M30 48l5-12h26l5 12H30z" fill="#C4E1F5" stroke="#356894" stroke-width="2.5" stroke-linejoin="round"/>
    <circle cx="34" cy="68" r="8" fill="#3D4C56" stroke="#1F2D2C" stroke-width="3"/>
    <circle cx="62" cy="68" r="8" fill="#3D4C56" stroke="#1F2D2C" stroke-width="3"/>
  `,
  art: `
    <path d="M48 20c-18 0-30 13-30 28 0 12 9 24 22 24 6 0 9-4 9-8 0-5 5-6 9-6 10 0 20-8 20-18 0-12-13-20-30-20z" fill="#F5E4C8" stroke="#8C5D39" stroke-width="3"/>
    <circle cx="36" cy="40" r="5" fill="#E87D64"/>
    <circle cx="49" cy="33" r="5" fill="#F4C96B"/>
    <circle cx="62" cy="40" r="5" fill="#6BB589"/>
    <circle cx="34" cy="54" r="5" fill="#7FB7E0"/>
  `,
  medicine: `
    <rect x="28" y="30" width="40" height="44" rx="10" fill="#E2F1E8" stroke="#2F6648" stroke-width="3"/>
    <rect x="34" y="18" width="28" height="12" rx="4" fill="#6BB589" stroke="#2F6648" stroke-width="3"/>
    <path d="M48 44v18M39 53h18" stroke="#2D7D7A" stroke-width="5" stroke-linecap="round"/>
  `,
};

export function renderPictureSvg(iconId, className = 'picture-svg') {
  const inner = SVG_MAP[iconId] || SVG_MAP.book;
  return `<svg class="${className}" viewBox="0 0 96 96" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">${inner}</svg>`;
}

export function renderRoutineBadgeIcon(iconId) {
  if (iconId === 'sun') {
    return `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>`;
  }
  if (iconId === 'afternoon') {
    return `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M17.5 19H9a7 7 0 1 1 6.7-9h1.8a4.5 4.5 0 1 1 0 9Z"/></svg>`;
  }
  if (iconId === 'moon') {
    return `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"/></svg>`;
  }
  return `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="m12 3-1.9 5.8-5.8 1.9 5.8 1.9L12 18.4l1.9-5.8 5.8-1.9-5.8-1.9L12 3z"/></svg>`;
}
