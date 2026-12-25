/**
 * Autiroutine — Main Application (Zero-Dependency ES Module)
 * Visual daily schedules, picture cards with micro-steps, countdown timers,
 * rewards & star jar celebrations, and caregiver tools.
 */

import {
  CARD_COLORS,
  REWARD_EMOJIS,
  PRAISE_MESSAGES,
  INITIAL_APP_STATE,
  createId,
} from './data/seedData.js';
import { PICTURE_CATALOG, renderPictureSvg, renderRoutineBadgeIcon } from './components/pictureIcons.js';
import { ui } from './components/icons.js';
import {
  playStepChime,
  playWarningChime,
  playTimerCompleteChime,
  playCelebrationChime,
  playGentleClick,
  speakText,
} from './utils/audio.js';
import {
  loadAppState,
  saveAppState,
  exportStateAsJson,
  resizeImageToDataUrl,
} from './utils/storage.js';

// ---------------------------------------------------------------------------
// Application State
// ---------------------------------------------------------------------------
let state = loadAppState();

let activeTab = 'schedule'; // 'schedule' | 'timer' | 'rewards' | 'caregiver'
let expandedCardId = null;
let caregiverUnlocked = false;
let lockChallenge = generateLockChallenge();

// Timer runtime state (lives outside persisted state for smooth ticking)
const timer = {
  cardId: null,
  totalSeconds: 180,
  remainingSeconds: 180,
  running: false,
  warningPlayed: false,
  finishedPlayed: false,
  fullscreen: false,
  intervalId: null,
};

// Modals & UI feedback
let celebration = null; // { title, message, stars, kind: 'card' | 'reward' | 'routine' }
let cardEditor = null; // { mode: 'create' | 'edit', card: {...} }
let rewardEditor = null; // { mode: 'create' | 'edit', reward: {...} }
let routineEditor = null; // { mode: 'create' | 'edit', routine: {...} }
let toastMessage = '';
let toastTimeout = null;

// Initialize timer to first incomplete card
syncTimerDefaultCard();
handleDayRollover();
applyDocumentPreferences();

const appRoot = document.getElementById('app');

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------
function escapeHtml(value) {
  return String(value ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function getColorObj(colorId) {
  return CARD_COLORS.find((c) => c.id === colorId) || CARD_COLORS[0];
}

function getActiveRoutine() {
  return (
    state.routines.find((r) => r.id === state.activeRoutineId) ||
    state.routines[0]
  );
}

function getCardById(cardId) {
  for (const routine of state.routines) {
    const found = routine.cards.find((c) => c.id === cardId);
    if (found) return { card: found, routine };
  }
  return null;
}

function getCurrentAndNextCard(routine) {
  if (!routine || routine.cards.length === 0) return { current: null, next: null, index: -1 };
  const idx = routine.cards.findIndex((c) => !c.completed);
  if (idx === -1) return { current: null, next: null, index: -1 };
  return {
    current: routine.cards[idx],
    next: routine.cards[idx + 1] || null,
    index: idx,
  };
}

function syncTimerDefaultCard() {
  const routine = getActiveRoutine();
  const { current } = getCurrentAndNextCard(routine);
  const fallback = current || (routine && routine.cards[0]) || null;
  if (fallback && !timer.running) {
    timer.cardId = fallback.id;
    const secs = Math.max(1, fallback.durationMinutes || 3) * 60;
    timer.totalSeconds = secs;
    timer.remainingSeconds = secs;
    timer.warningPlayed = false;
    timer.finishedPlayed = false;
  }
}

function handleDayRollover() {
  const today = new Date().toISOString().slice(0, 10);
  if (state.lastActiveDate !== today) {
    // Check if yesterday was active to keep streak accurate
    const prev = new Date(state.lastActiveDate);
    const curr = new Date(today);
    const diffDays = Math.round((curr - prev) / (1000 * 60 * 60 * 24));
    if (diffDays === 1) {
      state.streakDays = (state.streakDays || 1) + 1;
    } else if (diffDays > 1) {
      state.streakDays = 1;
    }
    state.lastActiveDate = today;
    saveAppState(state);
  }
}

function persist() {
  const ok = saveAppState(state);
  if (!ok) {
    showToast('Storage is almost full — try a smaller photo.');
  }
}

function applyDocumentPreferences() {
  document.documentElement.setAttribute('data-theme', state.settings.theme || 'light');
  document.documentElement.setAttribute(
    'data-motion',
    state.settings.reducedMotion ? 'reduced' : 'full'
  );
}

function showToast(msg) {
  toastMessage = msg;
  clearTimeout(toastTimeout);
  renderToastOnly();
  toastTimeout = setTimeout(() => {
    toastMessage = '';
    renderToastOnly();
  }, 2600);
}

function renderToastOnly() {
  const existing = document.querySelector('.toast');
  if (existing) existing.remove();
  if (toastMessage) {
    const el = document.createElement('div');
    el.className = 'toast';
    el.setAttribute('role', 'status');
    el.textContent = toastMessage;
    document.body.appendChild(el);
  }
}

function formatTime(totalSeconds) {
  const s = Math.max(0, Math.floor(totalSeconds));
  const mins = Math.floor(s / 60);
  const secs = s % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

function getGreeting() {
  const hour = new Date().getHours();
  const name = state.settings.childName ? `, ${state.settings.childName}` : '';
  if (hour < 12) return `Good morning${name}`;
  if (hour < 17) return `Good afternoon${name}`;
  return `Good evening${name}`;
}

function generateLockChallenge() {
  const a = 4 + Math.floor(Math.random() * 6);
  const b = 3 + Math.floor(Math.random() * 6);
  return { a, b, answer: a + b };
}

function renderCardArtwork(card, frameClass = 'picture-frame') {
  const color = getColorObj(card.color);
  const content = card.photoUrl
    ? `<img src="${escapeHtml(card.photoUrl)}" alt="${escapeHtml(card.title)}" class="picture-photo" />`
    : renderPictureSvg(card.icon, 'picture-svg');
  return `<div class="${frameClass}" style="background:${color.bg};">${content}</div>`;
}

function getTodayCompletedHistory() {
  const today = new Date().toISOString().slice(0, 10);
  return (state.completedHistory || []).filter((item) => item.date === today);
}

// ---------------------------------------------------------------------------
// Timer Engine
// ---------------------------------------------------------------------------
function startTimer() {
  if (timer.running) return;
  if (timer.remainingSeconds <= 0) {
    timer.remainingSeconds = timer.totalSeconds;
    timer.warningPlayed = false;
    timer.finishedPlayed = false;
  }
  timer.running = true;
  playGentleClick(state.settings.soundEnabled);

  timer.intervalId = setInterval(() => {
    if (timer.remainingSeconds > 0) {
      timer.remainingSeconds -= 1;

      const warnAt = Number(state.settings.warningSeconds || 0);
      if (
        warnAt > 0 &&
        !timer.warningPlayed &&
        timer.remainingSeconds === warnAt &&
        timer.totalSeconds > warnAt
      ) {
        timer.warningPlayed = true;
        playWarningChime(state.settings.soundEnabled);
        const minsLabel = warnAt >= 60 ? `${Math.round(warnAt / 60)} minute` : `${warnAt} seconds`;
        speakText(`${minsLabel} left. Almost time to finish.`, state.settings.voiceEnabled);
      }

      if (timer.remainingSeconds === 0 && !timer.finishedPlayed) {
        timer.finishedPlayed = true;
        pauseTimer(true);
        playTimerCompleteChime(state.settings.soundEnabled);
        const linked = timer.cardId ? getCardById(timer.cardId) : null;
        const label = linked ? linked.card.title : 'this activity';
        speakText(`Time is up! Great job with ${label}.`, state.settings.voiceEnabled);
        showToast('Time is up! Ready for the next step.');
      }

      if (activeTab === 'timer') {
        updateTimerDomInPlace();
      }
    }
  }, 1000);

  render();
}

function pauseTimer(silent = false) {
  if (timer.intervalId) {
    clearInterval(timer.intervalId);
    timer.intervalId = null;
  }
  timer.running = false;
  if (!silent) playGentleClick(state.settings.soundEnabled);
  if (activeTab === 'timer') render();
}

function setTimerDuration(minutes, cardId = timer.cardId) {
  pauseTimer(true);
  timer.cardId = cardId;
  const secs = Math.max(1, Math.round(minutes * 60));
  timer.totalSeconds = secs;
  timer.remainingSeconds = secs;
  timer.warningPlayed = false;
  timer.finishedPlayed = false;
  render();
}

function updateTimerDomInPlace() {
  const digits = document.getElementById('timer-digits');
  const ring = document.getElementById('timer-ring-progress');
  const bar = document.getElementById('timer-bar-fill');
  const banner = document.getElementById('timer-status-banner');
  const panel = document.getElementById('timer-panel');
  const subLabel = document.getElementById('timer-sub-label');

  if (!digits || !ring || !bar) {
    render();
    return;
  }

  digits.textContent = formatTime(timer.remainingSeconds);

  const ratio = timer.totalSeconds > 0 ? timer.remainingSeconds / timer.totalSeconds : 0;
  const circumference = 2 * Math.PI * 112;
  ring.setAttribute('stroke-dashoffset', String(circumference * (1 - ratio)));
  bar.style.width = `${Math.max(0, Math.min(100, ratio * 100))}%`;

  const warnAt = Number(state.settings.warningSeconds || 0);
  const isFinished = timer.remainingSeconds === 0;
  const isWarning = !isFinished && warnAt > 0 && timer.remainingSeconds <= warnAt && timer.totalSeconds > warnAt;

  ring.classList.toggle('warning', isWarning);
  ring.classList.toggle('finished', isFinished);
  bar.classList.toggle('warning', isWarning);
  bar.classList.toggle('finished', isFinished);
  if (panel) {
    panel.classList.toggle('is-warning', isWarning);
    panel.classList.toggle('is-finished', isFinished);
  }
  if (banner) {
    banner.className = `timer-status-banner ${isFinished ? 'finished' : isWarning ? 'warning' : ''}`;
    banner.textContent = isFinished
      ? 'Time is up! Great job transitioning!'
      : isWarning
      ? 'Gentle heads-up — almost time to finish'
      : timer.running
      ? 'Calm focus time — you are doing great'
      : 'Ready when you are';
  }
  if (subLabel) {
    subLabel.textContent = isFinished
      ? 'Tap Finish to earn your stars'
      : timer.running
      ? 'Counting down calmly'
      : 'Paused';
  }
}

// ---------------------------------------------------------------------------
// Actions — Routines, Cards, Steps, Rewards
// ---------------------------------------------------------------------------
function toggleStep(routineId, cardId, stepId) {
  const routine = state.routines.find((r) => r.id === routineId);
  if (!routine) return;
  const card = routine.cards.find((c) => c.id === cardId);
  if (!card) return;
  const step = card.steps.find((s) => s.id === stepId);
  if (!step) return;

  step.done = !step.done;
  if (step.done) {
    playStepChime(state.settings.soundEnabled);
    speakText(`Done: ${step.text}`, state.settings.voiceEnabled);
  } else {
    playGentleClick(state.settings.soundEnabled);
  }
  persist();
  render();
}

function completeCard(routineId, cardId) {
  const routine = state.routines.find((r) => r.id === routineId);
  if (!routine) return;
  const card = routine.cards.find((c) => c.id === cardId);
  if (!card || card.completed) return;

  card.completed = true;
  card.steps.forEach((s) => {
    s.done = true;
  });

  const earned = Math.max(1, Number(card.stars || 1));
  state.stars += earned;
  state.totalStarsEarned += earned;

  state.completedHistory.unshift({
    id: createId('hist'),
    date: new Date().toISOString().slice(0, 10),
    time: new Date().toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' }),
    title: card.title,
    icon: card.icon,
    photoUrl: card.photoUrl || null,
    color: card.color,
    stars: earned,
    routineName: routine.name,
  });

  if (state.completedHistory.length > 60) {
    state.completedHistory = state.completedHistory.slice(0, 60);
  }

  // Stop timer if it was running for this card
  if (timer.cardId === card.id) {
    pauseTimer(true);
  }

  const allDone = routine.cards.length > 0 && routine.cards.every((c) => c.completed);
  const praise = PRAISE_MESSAGES[Math.floor(Math.random() * PRAISE_MESSAGES.length)];

  playCelebrationChime(state.settings.soundEnabled);

  if (allDone) {
    const bonus = 3;
    state.stars += bonus;
    state.totalStarsEarned += bonus;
    celebration = {
      kind: 'routine',
      title: `${routine.name} Complete!`,
      message: `Every picture card is finished. You earned a bonus of ${bonus} extra stars!`,
      stars: earned + bonus,
      emoji: '🎉⭐',
    };
    speakText(`Hooray! You finished ${routine.name}! You earned ${earned + bonus} stars!`, state.settings.voiceEnabled);
  } else {
    celebration = {
      kind: 'card',
      title: praise,
      message: `You finished "${card.title}"!`,
      stars: earned,
      emoji: '⭐🌟',
    };
    speakText(`${praise} You finished ${card.title} and earned ${earned} stars!`, state.settings.voiceEnabled);
  }

  // Prepare next card timer automatically
  const { current: nextUp } = getCurrentAndNextCard(routine);
  if (nextUp) {
    timer.cardId = nextUp.id;
    timer.totalSeconds = Math.max(1, nextUp.durationMinutes || 3) * 60;
    timer.remainingSeconds = timer.totalSeconds;
    timer.warningPlayed = false;
    timer.finishedPlayed = false;
    expandedCardId = nextUp.id;
  }

  persist();
  render();
}

function undoCompleteCard(routineId, cardId) {
  const routine = state.routines.find((r) => r.id === routineId);
  if (!routine) return;
  const card = routine.cards.find((c) => c.id === cardId);
  if (!card || !card.completed) return;

  card.completed = false;
  const earned = Math.max(1, Number(card.stars || 1));
  state.stars = Math.max(0, state.stars - earned);
  state.totalStarsEarned = Math.max(0, state.totalStarsEarned - earned);

  const histIdx = state.completedHistory.findIndex((h) => h.title === card.title);
  if (histIdx !== -1) state.completedHistory.splice(histIdx, 1);

  playGentleClick(state.settings.soundEnabled);
  persist();
  showToast(`"${card.title}" moved back to your schedule.`);
  render();
}

function resetRoutineProgress(routineId) {
  const routine = state.routines.find((r) => r.id === routineId);
  if (!routine) return;
  routine.cards.forEach((c) => {
    c.completed = false;
    c.steps.forEach((s) => {
      s.done = false;
    });
  });
  syncTimerDefaultCard();
  persist();
  showToast(`"${routine.name}" is fresh and ready again!`);
  render();
}

function redeemReward(rewardId) {
  const reward = state.rewards.find((r) => r.id === rewardId);
  if (!reward || state.stars < reward.cost) return;

  state.stars -= reward.cost;
  reward.redeemedCount = (reward.redeemedCount || 0) + 1;

  playCelebrationChime(state.settings.soundEnabled);
  speakText(`Reward unlocked! Time for ${reward.title}!`, state.settings.voiceEnabled);

  celebration = {
    kind: 'reward',
    title: 'Reward Unlocked!',
    message: `Show your caregiver: "${reward.title}"`,
    stars: null,
    emoji: reward.emoji || '🎁',
  };

  persist();
  render();
}

// ---------------------------------------------------------------------------
// View Renderers
// ---------------------------------------------------------------------------
function renderHeader() {
  const navItems = [
    { id: 'schedule', label: 'Schedule', icon: ui.calendar(18) },
    { id: 'timer', label: 'Timer', icon: ui.timer(18) },
    { id: 'rewards', label: 'Rewards', icon: ui.star(18) },
    { id: 'caregiver', label: 'Caregiver', icon: ui.settings(18) },
  ];

  return `
    <header class="app-header">
      <div class="header-inner">
        <a href="#schedule" class="brand" data-action="go-home">
          <img src="./autiroutine_logo.jpg" alt="AutiRoutine logo" class="brand-mark" />
          <div>
            <div class="brand-name">AutiRoutine</div>
            <div class="brand-sub">My Day, My Way</div>
          </div>
        </a>

        <nav class="top-nav" aria-label="Primary Navigation">
          ${navItems
            .map(
              (item) => `
              <button
                type="button"
                class="top-nav-btn ${activeTab === item.id ? 'is-active' : ''}"
                data-action="nav"
                data-tab="${item.id}"
              >
                ${item.icon}
                <span>${item.label}</span>
              </button>
            `
            )
            .join('')}
        </nav>

        <div class="header-controls">
          <button
            type="button"
            class="star-pill"
            data-action="nav"
            data-tab="rewards"
            title="View your Star Jar & Rewards"
          >
            ${ui.star(17, true)}
            <span>${state.stars}</span>
          </button>

          <button
            type="button"
            class="icon-btn ${state.settings.soundEnabled ? 'is-active' : ''}"
            data-action="toggle-sound"
            title="${state.settings.soundEnabled ? 'Mute gentle chimes' : 'Turn on gentle chimes'}"
            aria-label="${state.settings.soundEnabled ? 'Mute gentle chimes' : 'Turn on gentle chimes'}"
          >
            ${state.settings.soundEnabled ? ui.volume(19) : ui.mute(19)}
          </button>

          <button
            type="button"
            class="icon-btn"
            data-action="toggle-theme"
            title="${state.settings.theme === 'dark' ? 'Switch to Light Mode' : 'Switch to Calm Dark Mode'}"
            aria-label="${state.settings.theme === 'dark' ? 'Switch to Light Mode' : 'Switch to Calm Dark Mode'}"
          >
            ${state.settings.theme === 'dark' ? ui.sun(19) : ui.moon(19)}
          </button>
        </div>
      </div>
    </header>
  `;
}

function renderBottomNav() {
  const navItems = [
    { id: 'schedule', label: 'Schedule', icon: ui.calendar(21) },
    { id: 'timer', label: 'Timer', icon: ui.timer(21) },
    { id: 'rewards', label: 'Rewards', icon: ui.star(21) },
    { id: 'caregiver', label: 'Caregiver', icon: ui.settings(21) },
  ];

  return `
    <nav class="bottom-nav" aria-label="Bottom Navigation">
      ${navItems
        .map(
          (item) => `
          <button
            type="button"
            class="bottom-nav-btn ${activeTab === item.id ? 'is-active' : ''}"
            data-action="nav"
            data-tab="${item.id}"
          >
            ${item.icon}
            <span>${item.label}</span>
          </button>
        `
        )
        .join('')}
    </nav>
  `;
}

function renderScheduleView() {
  const routine = getActiveRoutine();
  const totalCards = routine.cards.length;
  const doneCards = routine.cards.filter((c) => c.completed).length;
  const pct = totalCards > 0 ? Math.round((doneCards / totalCards) * 100) : 0;
  const { current, next } = getCurrentAndNextCard(routine);
  const viewMode = state.settings.scheduleView || 'focus';

  return `
    <section class="routine-hero">
      <div class="hero-top">
        <div>
          <h1 class="hero-greeting">${escapeHtml(getGreeting())}</h1>
          <p class="hero-subtitle">
            ${doneCards === totalCards && totalCards > 0
              ? `All done with ${escapeHtml(routine.name)}! Time to celebrate!`
              : `One calm picture step at a time — ${escapeHtml(routine.description || routine.name)}`}
          </p>
        </div>

        <div class="view-toggle" role="group" aria-label="Schedule view mode">
          <button
            type="button"
            class="view-toggle-btn ${viewMode === 'focus' ? 'is-active' : ''}"
            data-action="set-schedule-view"
            data-view="focus"
          >
            ${ui.focus(15)} Now & Next
          </button>
          <button
            type="button"
            class="view-toggle-btn ${viewMode === 'list' ? 'is-active' : ''}"
            data-action="set-schedule-view"
            data-view="list"
          >
            ${ui.list(15)} Full Strip
          </button>
        </div>
      </div>

      <div class="routine-pills" role="tablist" aria-label="Daily routines">
        ${state.routines
          .map((r) => {
            const rDone = r.cards.filter((c) => c.completed).length;
            return `
              <button
                type="button"
                role="tab"
                aria-selected="${r.id === routine.id}"
                class="routine-pill ${r.id === routine.id ? 'is-active' : ''}"
                data-action="select-routine"
                data-routine-id="${escapeHtml(r.id)}"
              >
                ${renderRoutineBadgeIcon(r.icon)}
                <span>${escapeHtml(r.name)}</span>
                <span class="pill-count">${rDone}/${r.cards.length}</span>
              </button>
            `;
          })
          .join('')}
      </div>

      <div class="progress-summary">
        <div class="progress-meta">
          <span>${doneCards} of ${totalCards} picture cards done</span>
          <span>${pct}% complete</span>
        </div>
        <div class="progress-track" role="progressbar" aria-valuenow="${pct}" aria-valuemin="0" aria-valuemax="100">
          <div class="progress-fill" style="width:${pct}%;"></div>
        </div>
      </div>
    </section>

    ${
      totalCards === 0
        ? `
          <div class="all-done-card">
            <div class="all-done-emoji">🧩</div>
            <h2>No picture cards yet</h2>
            <p class="hero-subtitle">Ask a caregiver to add the first step to ${escapeHtml(routine.name)}.</p>
            <button type="button" class="btn btn-primary" data-action="nav" data-tab="caregiver">
              Open Caregiver Hub
            </button>
          </div>
        `
        : doneCards === totalCards
        ? renderRoutineAllDoneBanner(routine)
        : viewMode === 'focus'
        ? renderNowAndNextView(routine, current, next)
        : renderFullScheduleList(routine, current)
    }
  `;
}

function renderRoutineAllDoneBanner(routine) {
  const nextRoutine = state.routines.find((r) => r.id !== routine.id && r.cards.some((c) => !c.completed));
  return `
    <div class="all-done-card">
      <div class="all-done-emoji">🌟🎉</div>
      <h2>You finished ${escapeHtml(routine.name)}!</h2>
      <p class="hero-subtitle" style="max-width:440px;">
        Wonderful job following every picture card step by step. Your stars are glowing in the Star Jar!
      </p>
      <div class="card-actions" style="justify-content:center;margin-top:8px;">
        <button type="button" class="btn btn-honey" data-action="nav" data-tab="rewards">
          ${ui.star(18, true)} Visit Reward Jar
        </button>
        ${
          nextRoutine
            ? `<button type="button" class="btn btn-primary" data-action="select-routine" data-routine-id="${escapeHtml(nextRoutine.id)}">
                Start ${escapeHtml(nextRoutine.name)} ${ui.arrowRight(18)}
              </button>`
            : ''
        }
        <button type="button" class="btn btn-outline" data-action="reset-routine" data-routine-id="${escapeHtml(routine.id)}">
          ${ui.undo(16)} Do Again
        </button>
      </div>
    </div>
    <div style="margin-top:18px;">
      ${renderMiniStrip(routine, null)}
    </div>
  `;
}

function renderStepsHtml(routineId, card) {
  const doneCount = card.steps.filter((s) => s.done).length;
  if (card.steps.length === 0) return '';
  return `
    <div class="steps-section">
      <div class="steps-heading">
        <span>Small Steps to Follow</span>
        <span>${doneCount} / ${card.steps.length} done</span>
      </div>
      <div class="steps-list">
        ${card.steps
          .map(
            (step, idx) => `
            <button
              type="button"
              class="step-item ${step.done ? 'is-done' : ''}"
              data-action="toggle-step"
              data-routine-id="${escapeHtml(routineId)}"
              data-card-id="${escapeHtml(card.id)}"
              data-step-id="${escapeHtml(step.id)}"
              aria-pressed="${step.done}"
            >
              <span class="step-check">${ui.check(18)}</span>
              <span class="step-number">${idx + 1}.</span>
              <span class="step-text">${escapeHtml(step.text)}</span>
            </button>
          `
          )
          .join('')}
      </div>
    </div>
  `;
}

function renderNowAndNextView(routine, current, next) {
  const showTimes = state.settings.showTimes !== false;
  return `
    <div class="now-next-grid">
      <article class="now-card">
        <span class="focus-card-label label-now">${ui.spark(15)} First / Now</span>
        <div class="now-card-header">
          ${renderCardArtwork(current, 'picture-frame')}
          <div style="flex:1;">
            <h2 class="card-title-lg">${escapeHtml(current.title)}</h2>
            ${current.note ? `<p class="card-note">${escapeHtml(current.note)}</p>` : ''}
            <div class="badge-row">
              ${showTimes && current.timeLabel ? `<span class="info-badge">${ui.clock(14)} ${escapeHtml(current.timeLabel)}</span>` : ''}
              <span class="info-badge">${ui.timer(14)} ${current.durationMinutes} min</span>
              <span class="info-badge star">${ui.star(14, true)} +${current.stars} ${current.stars === 1 ? 'star' : 'stars'}</span>
            </div>
          </div>
        </div>

        ${renderStepsHtml(routine.id, current)}

        <div class="card-actions">
          <button
            type="button"
            class="btn btn-soft"
            data-action="open-card-timer"
            data-card-id="${escapeHtml(current.id)}"
          >
            ${ui.timer(18)} Start ${current.durationMinutes}m Timer
          </button>
          <button
            type="button"
            class="btn btn-outline"
            data-action="speak-card"
            data-card-id="${escapeHtml(current.id)}"
            title="Read this card aloud"
          >
            ${ui.speak(18)} Read
          </button>
          <button
            type="button"
            class="btn btn-success"
            data-action="complete-card"
            data-routine-id="${escapeHtml(routine.id)}"
            data-card-id="${escapeHtml(current.id)}"
          >
            ${ui.check(20)} I Did It! (+${current.stars} ${ui.star(16, true)})
          </button>
        </div>
      </article>

      <div style="display:flex;flex-direction:column;gap:16px;">
        <aside class="next-card">
          <span class="focus-card-label label-next">${ui.arrowRight(15)} Then / Next</span>
          ${
            next
              ? `
                <div class="next-card-inner">
                  ${renderCardArtwork(next, 'picture-frame picture-frame-sm')}
                  <div>
                    <h3 style="font-size:1.18rem;">${escapeHtml(next.title)}</h3>
                    <p class="section-desc" style="margin-top:2px;">
                      ${next.durationMinutes} min • ${next.steps.length} small steps
                    </p>
                  </div>
                </div>
                <p class="section-desc">
                  Knowing what comes next helps transitions feel calm and predictable.
                </p>
              `
              : `
                <div class="next-card-inner">
                  <div class="reward-emoji" style="background:var(--sage-soft);">🎉</div>
                  <div>
                    <h3 style="font-size:1.14rem;">Routine Complete!</h3>
                    <p class="section-desc">This is the last card in ${escapeHtml(routine.name)}. Bonus stars ahead!</p>
                  </div>
                </div>
              `
          }
        </aside>

        ${renderMiniStrip(routine, current.id)}
      </div>
    </div>
  `;
}

function renderMiniStrip(routine, currentId) {
  return `
    <div class="mini-strip">
      <div class="mini-strip-title">Today's Picture Strip</div>
      <div class="mini-cards-row">
        ${routine.cards
          .map(
            (card) => `
            <button
              type="button"
              class="mini-card ${card.id === currentId ? 'is-current' : ''} ${card.completed ? 'is-done' : ''}"
              data-action="focus-strip-card"
              data-card-id="${escapeHtml(card.id)}"
            >
              ${card.completed ? `<span class="done-dot">${ui.check(13)}</span>` : ''}
              ${renderCardArtwork(card, 'picture-frame picture-frame-xs')}
              <span class="mini-card-label">${escapeHtml(card.title)}</span>
            </button>
          `
          )
          .join('')}
      </div>
    </div>
  `;
}

function renderFullScheduleList(routine, current) {
  const showTimes = state.settings.showTimes !== false;
  return `
    <div class="schedule-grid">
      ${routine.cards
        .map((card) => {
          const isCurrent = current && current.id === card.id;
          const isExpanded = expandedCardId === card.id || (!expandedCardId && isCurrent);
          const stepsDone = card.steps.filter((s) => s.done).length;
          return `
            <article class="schedule-card ${isCurrent ? 'is-current' : ''} ${card.completed ? 'is-done' : ''}">
              <div class="schedule-card-top" data-action="toggle-expand" data-card-id="${escapeHtml(card.id)}" role="button" tabindex="0" aria-expanded="${isExpanded}">
                ${renderCardArtwork(card, 'picture-frame picture-frame-sm')}
                <div class="schedule-card-info">
                  <h3 class="schedule-card-title">
                    <span>${escapeHtml(card.title)}</span>
                  </h3>
                  <div style="display:flex;flex-wrap:wrap;gap:8px;margin-top:4px;font-size:0.82rem;font-weight:700;color:var(--text-muted);">
                    ${showTimes && card.timeLabel ? `<span>${ui.clock(13)} ${escapeHtml(card.timeLabel)}</span>` : ''}
                    <span>${card.durationMinutes} min</span>
                    <span style="color:var(--honey-dark);">+${card.stars} ${card.stars === 1 ? 'star' : 'stars'}</span>
                  </div>
                  ${
                    card.steps.length > 0
                      ? `
                        <div class="step-dots">
                          ${card.steps.map((s) => `<span class="step-dot ${s.done ? 'is-done' : ''}"></span>`).join('')}
                          <span class="step-dots-label">${stepsDone}/${card.steps.length} steps</span>
                        </div>
                      `
                      : ''
                  }
                </div>
                <div class="schedule-card-status">
                  ${
                    card.completed
                      ? `<span class="status-chip done">${ui.check(13)} Done</span>`
                      : isCurrent
                      ? `<span class="status-chip now">Now</span>`
                      : `<span class="status-chip todo">Next</span>`
                  }
                </div>
              </div>

              ${
                isExpanded
                  ? `
                    ${card.note ? `<p class="card-note" style="margin-top:12px;">${escapeHtml(card.note)}</p>` : ''}
                    ${renderStepsHtml(routine.id, card)}
                    <div class="card-actions">
                      ${
                        !card.completed
                          ? `
                            <button type="button" class="btn btn-soft btn-sm" data-action="open-card-timer" data-card-id="${escapeHtml(card.id)}">
                              ${ui.timer(16)} Timer (${card.durationMinutes}m)
                            </button>
                            <button type="button" class="btn btn-outline btn-sm" data-action="speak-card" data-card-id="${escapeHtml(card.id)}">
                              ${ui.speak(16)} Read
                            </button>
                            <button type="button" class="btn btn-success btn-sm" data-action="complete-card" data-routine-id="${escapeHtml(routine.id)}" data-card-id="${escapeHtml(card.id)}">
                              ${ui.check(16)} Mark Done (+${card.stars} ${ui.star(14, true)})
                            </button>
                          `
                          : `
                            <button type="button" class="btn btn-outline btn-sm" data-action="undo-card" data-routine-id="${escapeHtml(routine.id)}" data-card-id="${escapeHtml(card.id)}">
                              ${ui.undo(15)} Undo Done
                            </button>
                          `
                      }
                    </div>
                  `
                  : ''
              }
            </article>
          `;
        })
        .join('')}
    </div>
  `;
}

function renderTimerView() {
  const routine = getActiveRoutine();
  const linked = timer.cardId ? getCardById(timer.cardId) : null;
  const activeCard = linked ? linked.card : routine.cards[0] || null;
  const activeRoutineId = linked ? linked.routine.id : routine.id;

  const radius = 112;
  const circumference = 2 * Math.PI * radius;
  const ratio = timer.totalSeconds > 0 ? timer.remainingSeconds / timer.totalSeconds : 0;
  const dashOffset = circumference * (1 - ratio);

  const warnAt = Number(state.settings.warningSeconds || 0);
  const isFinished = timer.remainingSeconds === 0;
  const isWarning = !isFinished && warnAt > 0 && timer.remainingSeconds <= warnAt && timer.totalSeconds > warnAt;

  const statusText = isFinished
    ? 'Time is up! Great job transitioning!'
    : isWarning
    ? 'Gentle heads-up — almost time to finish'
    : timer.running
    ? 'Calm focus time — you are doing great'
    : 'Ready when you are';

  const presets = [1, 2, 3, 5, 10, 15];

  return `
    <div class="timer-layout">
      <section
        id="timer-panel"
        class="timer-panel ${isWarning ? 'is-warning' : ''} ${isFinished ? 'is-finished' : ''} ${timer.fullscreen ? 'is-fullscreen' : ''}"
      >
        <div style="width:100%;display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;">
          <span class="info-badge">${ui.timer(14)} Transition Countdown</span>
          <button
            type="button"
            class="btn btn-outline btn-sm"
            data-action="toggle-timer-fullscreen"
          >
            ${timer.fullscreen ? `${ui.close(15)} Exit Focus` : `${ui.focus(15)} Big View`}
          </button>
        </div>

        ${
          activeCard
            ? `
              <div style="display:flex;align-items:center;gap:14px;margin-bottom:14px;text-align:left;">
                ${renderCardArtwork(activeCard, 'picture-frame picture-frame-sm')}
                <div>
                  <h2 style="font-size:1.35rem;">${escapeHtml(activeCard.title)}</h2>
                  <p class="section-desc">${escapeHtml(activeCard.note || `${activeCard.durationMinutes} min activity`)}</p>
                </div>
              </div>
            `
            : ''
        }

        <div id="timer-status-banner" class="timer-status-banner ${isFinished ? 'finished' : isWarning ? 'warning' : ''}">
          ${statusText}
        </div>

        <div class="timer-ring-wrap">
          <svg class="timer-ring-svg" viewBox="0 0 260 260" aria-hidden="true">
            <circle class="timer-ring-bg" cx="130" cy="130" r="${radius}" fill="none" stroke-width="18" />
            <circle
              id="timer-ring-progress"
              class="timer-ring-progress ${isWarning ? 'warning' : ''} ${isFinished ? 'finished' : ''}"
              cx="130"
              cy="130"
              r="${radius}"
              fill="none"
              stroke-width="18"
              stroke-linecap="round"
              stroke-dasharray="${circumference}"
              stroke-dashoffset="${dashOffset}"
            />
          </svg>
          <div class="timer-center">
            <div id="timer-digits" class="timer-digits">${formatTime(timer.remainingSeconds)}</div>
            <div id="timer-sub-label" class="timer-sub-label">
              ${isFinished ? 'Tap Finish to earn stars' : timer.running ? 'Counting down calmly' : 'Paused'}
            </div>
          </div>
        </div>

        <div class="timer-bar-track" aria-hidden="true">
          <div
            id="timer-bar-fill"
            class="timer-bar-fill ${isWarning ? 'warning' : ''} ${isFinished ? 'finished' : ''}"
            style="width:${Math.max(0, Math.min(100, ratio * 100))}%;"
          ></div>
        </div>

        <div class="timer-presets" role="group" aria-label="Quick time presets">
          ${presets
            .map(
              (m) => `
              <button
                type="button"
                class="preset-btn ${Math.round(timer.totalSeconds / 60) === m ? 'is-active' : ''}"
                data-action="timer-preset"
                data-minutes="${m}"
              >
                ${m} min
              </button>
            `
            )
            .join('')}
        </div>

        <div class="timer-controls">
          ${
            timer.running
              ? `<button type="button" class="btn btn-honey" data-action="timer-pause">${ui.pause(18)} Pause</button>`
              : `<button type="button" class="btn btn-primary" data-action="timer-start">${ui.play(18)} ${timer.remainingSeconds < timer.totalSeconds && timer.remainingSeconds > 0 ? 'Resume' : 'Start Timer'}</button>`
          }
          <button type="button" class="btn btn-outline" data-action="timer-add-min">
            ${ui.plus(16)} 1 min
          </button>
          <button type="button" class="btn btn-outline" data-action="timer-reset">
            ${ui.reset(16)} Reset
          </button>
          ${
            activeCard && !activeCard.completed
              ? `<button
                  type="button"
                  class="btn btn-success"
                  data-action="complete-card"
                  data-routine-id="${escapeHtml(activeRoutineId)}"
                  data-card-id="${escapeHtml(activeCard.id)}"
                >
                  ${ui.check(18)} Done (+${activeCard.stars} ${ui.star(15, true)})
                </button>`
              : ''
          }
        </div>
      </section>

      <aside class="timer-activity-card">
        <h3 class="section-title">Choose Activity Card</h3>
        <p class="section-desc" style="margin-top:4px;">
          Pick a picture card from <strong>${escapeHtml(routine.name)}</strong> to load its timer.
        </p>

        <div class="activity-picker-list">
          ${routine.cards
            .map(
              (c) => `
              <button
                type="button"
                class="activity-picker-item ${timer.cardId === c.id ? 'is-active' : ''}"
                data-action="pick-timer-card"
                data-card-id="${escapeHtml(c.id)}"
              >
                ${renderCardArtwork(c, 'picture-frame picture-frame-xs')}
                <div style="flex:1;min-width:0;">
                  <div style="font-weight:800;font-size:0.95rem;">${escapeHtml(c.title)}</div>
                  <div style="font-size:0.8rem;color:var(--text-muted);">${c.durationMinutes} min ${c.completed ? '• Done ✓' : ''}</div>
                </div>
              </button>
            `
            )
            .join('')}
        </div>

        <div class="setting-row" style="margin-top:14px;border-top:1px solid var(--border);padding-top:14px;">
          <div>
            <div class="setting-label">Gentle warning chime</div>
            <div class="setting-hint">Plays before time ends</div>
          </div>
          <select class="form-select" style="width:auto;" data-action="change-warning">
            <option value="0" ${Number(state.settings.warningSeconds) === 0 ? 'selected' : ''}>Off</option>
            <option value="30" ${Number(state.settings.warningSeconds) === 30 ? 'selected' : ''}>30 sec left</option>
            <option value="60" ${Number(state.settings.warningSeconds) === 60 ? 'selected' : ''}>1 min left</option>
            <option value="120" ${Number(state.settings.warningSeconds) === 120 ? 'selected' : ''}>2 min left</option>
          </select>
        </div>
      </aside>
    </div>
  `;
}

function renderStarJarSvg(stars, target) {
  const safeTarget = Math.max(1, target);
  const fillPct = Math.min(1, stars / safeTarget);
  const fillHeight = Math.round(126 * fillPct);
  const fillY = 172 - fillHeight;

  // Render deterministic little stars inside the filled portion
  const starPositions = [
    [68, 158], [94, 152], [116, 160], [80, 138], [104, 132],
    [64, 120], [92, 114], [118, 122], [78, 98], [108, 94],
    [68, 80], [96, 76], [116, 80], [82, 62],
  ];

  const visibleStars = starPositions
    .slice(0, Math.min(starPositions.length, Math.max(0, Math.ceil(fillPct * starPositions.length))))
    .map(
      ([x, y], i) => `
      <g transform="translate(${x}, ${y}) scale(${i % 2 === 0 ? 0.95 : 0.78})">
        <polygon points="0,-9 2.6,-3 9,-2.5 4.2,1.8 5.6,8.2 0,4.8 -5.6,8.2 -4.2,1.8 -9,-2.5 -2.6,-3" fill="#F6C453" stroke="#9E6814" stroke-width="1.3"/>
      </g>
    `
    )
    .join('');

  return `
    <svg class="jar-svg" viewBox="0 0 180 200" fill="none" aria-label="Star jar with ${stars} of ${safeTarget} stars">
      <defs>
        <clipPath id="jarClip">
          <path d="M52 54h76c14 0 22 10 22 24v82c0 16-12 24-28 24H58c-16 0-28-8-28-24V78c0-14 8-24 22-24z"/>
        </clipPath>
      </defs>
      <!-- Lid -->
      <rect x="52" y="18" width="76" height="22" rx="8" fill="#52ABA7" stroke="#2D7D7A" stroke-width="3.5"/>
      <rect x="46" y="38" width="88" height="14" rx="6" fill="#2D7D7A"/>
      <!-- Glass body -->
      <path d="M52 54h76c14 0 22 10 22 24v82c0 16-12 24-28 24H58c-16 0-28-8-28-24V78c0-14 8-24 22-24z" fill="var(--bg-subtle)" stroke="var(--border-strong)" stroke-width="4"/>
      <!-- Soft warm fill -->
      <g clip-path="url(#jarClip)">
        <rect x="28" y="${fillY}" width="124" height="${fillHeight + 16}" fill="rgba(232, 176, 79, 0.30)"/>
        ${visibleStars}
      </g>
      <!-- Glass highlight -->
      <path d="M46 76v72" stroke="rgba(255,255,255,0.55)" stroke-width="6" stroke-linecap="round"/>
    </svg>
  `;
}

function renderRewardsView() {
  const todayDone = getTodayCompletedHistory();
  const nextGoal = [...state.rewards]
    .sort((a, b) => a.cost - b.cost)
    .find((r) => r.cost > state.stars) || state.rewards[0] || { title: 'Keep shining!', cost: 10, emoji: '⭐' };
  const needed = Math.max(0, nextGoal.cost - state.stars);

  return `
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-value" style="color:var(--honey-dark);">${state.stars}</div>
        <div class="stat-label">${ui.star(15, true)} Stars to Spend</div>
      </div>
      <div class="stat-card">
        <div class="stat-value" style="color:var(--sage);">${todayDone.length}</div>
        <div class="stat-label">${ui.check(15)} Done Today</div>
      </div>
      <div class="stat-card">
        <div class="stat-value" style="color:var(--primary);">${state.totalStarsEarned}</div>
        <div class="stat-label">${ui.trophy(15)} Lifetime Stars</div>
      </div>
      <div class="stat-card">
        <div class="stat-value" style="color:var(--peach);">${state.streakDays}d</div>
        <div class="stat-label">${ui.flame(15)} Routine Streak</div>
      </div>
    </div>

    <section class="jar-card">
      ${renderStarJarSvg(state.stars, nextGoal.cost)}
      <div>
        <h2 style="font-size:1.5rem;">Your Star Jar</h2>
        <p class="hero-subtitle" style="margin-top:4px;max-width:440px;">
          ${
            needed === 0
              ? `Yay! You have enough stars to claim <strong>${escapeHtml(nextGoal.title)}</strong> ${escapeHtml(nextGoal.emoji)}!`
              : `<strong>${needed} more ${needed === 1 ? 'star' : 'stars'}</strong> to unlock <strong>${escapeHtml(nextGoal.title)}</strong> ${escapeHtml(nextGoal.emoji)}!`
          }
        </p>
      </div>
    </section>

    <div class="section-header">
      <div>
        <h2 class="section-title">Rewards Board</h2>
        <p class="section-desc">Celebrate your completed routines with joyful rewards!</p>
      </div>
    </div>

    <div class="rewards-grid">
      ${state.rewards
        .map((r) => {
          const unlocked = state.stars >= r.cost;
          const pct = Math.min(100, Math.round((state.stars / Math.max(1, r.cost)) * 100));
          return `
            <article class="reward-card ${unlocked ? 'is-unlocked' : ''}">
              <div class="reward-top">
                <div class="reward-emoji">${escapeHtml(r.emoji || '⭐')}</div>
                <div style="flex:1;">
                  <h3 class="reward-title">${escapeHtml(r.title)}</h3>
                  <p class="reward-desc">${escapeHtml(r.description || '')}</p>
                </div>
              </div>

              <div>
                <div class="progress-meta" style="font-size:0.82rem;margin-bottom:5px;">
                  <span>${state.stars} / ${r.cost} stars</span>
                  ${r.redeemedCount > 0 ? `<span style="color:var(--sage);">Claimed ${r.redeemedCount}×</span>` : `<span>${pct}%</span>`}
                </div>
                <div class="reward-bar-track">
                  <div class="reward-bar-fill" style="width:${pct}%;"></div>
                </div>
              </div>

              <button
                type="button"
                class="btn ${unlocked ? 'btn-honey' : 'btn-outline'} btn-sm"
                data-action="redeem-reward"
                data-reward-id="${escapeHtml(r.id)}"
                ${unlocked ? '' : 'disabled'}
              >
                ${unlocked ? `Claim Reward! (${r.cost} ${ui.star(14, true)})` : `Need ${r.cost - state.stars} more stars`}
              </button>
            </article>
          `;
        })
        .join('')}
    </div>

    <section class="section-card">
      <div class="section-header">
        <div>
          <h3 class="section-title">Completed Today</h3>
          <p class="section-desc">Every single activity you finished today gets celebrated here.</p>
        </div>
      </div>
      ${
        todayDone.length === 0
          ? `<p class="section-desc">Complete a picture card on your schedule and watch your trophies appear here!</p>`
          : `
            <div class="history-list">
              ${todayDone
                .map(
                  (item) => `
                  <span class="trophy-chip">
                    ${ui.check(15)}
                    <span>${escapeHtml(item.title)}</span>
                    <span style="color:var(--honey-dark);">+${item.stars}⭐</span>
                    <span style="color:var(--text-muted);font-size:0.76rem;">${escapeHtml(item.time || '')}</span>
                  </span>
                `
                )
                .join('')}
            </div>
          `
      }
    </section>
  `;
}

function renderCaregiverLockGate() {
  return `
    <div class="lock-card">
      <div class="reward-emoji" style="margin:0 auto 14px;background:var(--primary-soft);color:var(--primary);">
        ${ui.lock(28)}
      </div>
      <h2 style="font-size:1.35rem;">Caregiver Check</h2>
      <p class="section-desc" style="margin:8px 0 18px;">
        Solve this quick check to open editing tools:
      </p>
      <div style="font-family:var(--font-display);font-size:1.9rem;font-weight:700;margin-bottom:16px;">
        ${lockChallenge.a} + ${lockChallenge.b} = ?
      </div>
      <form data-form="unlock-caregiver" style="display:flex;gap:8px;justify-content:center;">
        <input
          type="number"
          name="answer"
          class="form-input"
          style="width:110px;text-align:center;font-size:1.1rem;font-weight:700;"
          placeholder="Answer"
          required
          autofocus
        />
        <button type="submit" class="btn btn-primary">
          ${ui.unlock(16)} Unlock
        </button>
      </form>
    </div>
  `;
}

function renderCaregiverView() {
  if (state.settings.caregiverLock && !caregiverUnlocked) {
    return renderCaregiverLockGate();
  }

  const routine = getActiveRoutine();

  return `
    <section class="section-card">
      <div class="section-header">
        <div>
          <h2 class="section-title">Caregiver Hub</h2>
          <p class="section-desc">Customize routines, picture cards, micro-steps, sensory settings, and rewards.</p>
        </div>
        <div style="display:flex;flex-wrap:wrap;gap:8px;">
          <button type="button" class="btn btn-outline btn-sm" data-action="print-schedule">
            ${ui.print(16)} Print Visual Strip
          </button>
          <button type="button" class="btn btn-outline btn-sm" data-action="export-backup">
            ${ui.download(16)} Export Backup
          </button>
          <label class="btn btn-outline btn-sm" style="cursor:pointer;">
            ${ui.upload(16)} Import Backup
            <input type="file" accept="application/json" style="display:none;" data-action="import-backup" />
          </label>
          ${
            state.settings.caregiverLock
              ? `<button type="button" class="btn btn-soft btn-sm" data-action="relock-caregiver">${ui.lock(15)} Lock Hub</button>`
              : ''
          }
        </div>
      </div>

      <div class="routine-pills" style="margin-bottom:0;">
        ${state.routines
          .map(
            (r) => `
            <button
              type="button"
              class="routine-pill ${r.id === routine.id ? 'is-active' : ''}"
              data-action="select-routine"
              data-routine-id="${escapeHtml(r.id)}"
            >
              ${renderRoutineBadgeIcon(r.icon)}
              <span>${escapeHtml(r.name)}</span>
            </button>
          `
          )
          .join('')}
        <button type="button" class="routine-pill" data-action="open-new-routine">
          ${ui.plus(16)} New Routine
        </button>
      </div>
    </section>

    <section class="section-card">
      <div class="section-header">
        <div>
          <h3 class="section-title">Picture Cards in "${escapeHtml(routine.name)}"</h3>
          <p class="section-desc">Add, reorder, upload real photos, or break any activity into tiny steps.</p>
        </div>
        <div style="display:flex;flex-wrap:wrap;gap:8px;">
          <button type="button" class="btn btn-outline btn-sm" data-action="open-edit-routine" data-routine-id="${escapeHtml(routine.id)}">
            ${ui.edit(15)} Rename
          </button>
          <button type="button" class="btn btn-outline btn-sm" data-action="reset-routine" data-routine-id="${escapeHtml(routine.id)}">
            ${ui.reset(15)} Reset Checks
          </button>
          <button type="button" class="btn btn-primary btn-sm" data-action="open-new-card">
            ${ui.plus(16)} Add Picture Card
          </button>
        </div>
      </div>

      ${
        routine.cards.length === 0
          ? `<p class="section-desc">No picture cards in this routine yet. Tap "Add Picture Card" to start.</p>`
          : routine.cards
              .map(
                (card, idx) => `
                <div class="editor-card-row">
                  ${renderCardArtwork(card, 'picture-frame picture-frame-xs')}
                  <div class="editor-card-row-info">
                    <div style="font-weight:800;">${escapeHtml(card.title)}</div>
                    <div style="font-size:0.8rem;color:var(--text-muted);">
                      ${card.durationMinutes} min • ${card.steps.length} steps • +${card.stars}⭐ ${card.timeLabel ? `• ${escapeHtml(card.timeLabel)}` : ''}
                    </div>
                  </div>
                  <div class="editor-card-row-actions">
                    <button type="button" class="icon-btn" style="width:34px;height:34px;" data-action="move-card-up" data-card-id="${escapeHtml(card.id)}" ${idx === 0 ? 'disabled' : ''} title="Move Up">${ui.arrowUp(16)}</button>
                    <button type="button" class="icon-btn" style="width:34px;height:34px;" data-action="move-card-down" data-card-id="${escapeHtml(card.id)}" ${idx === routine.cards.length - 1 ? 'disabled' : ''} title="Move Down">${ui.arrowDown(16)}</button>
                    <button type="button" class="icon-btn" style="width:34px;height:34px;" data-action="duplicate-card" data-card-id="${escapeHtml(card.id)}" title="Duplicate">${ui.copy(15)}</button>
                    <button type="button" class="icon-btn" style="width:34px;height:34px;" data-action="open-edit-card" data-card-id="${escapeHtml(card.id)}" title="Edit">${ui.edit(15)}</button>
                    <button type="button" class="icon-btn" style="width:34px;height:34px;color:var(--peach);" data-action="delete-card" data-card-id="${escapeHtml(card.id)}" title="Delete">${ui.trash(15)}</button>
                  </div>
                </div>
              `
              )
              .join('')
      }

      ${
        state.routines.length > 1
          ? `
            <div style="margin-top:12px;text-align:right;">
              <button type="button" class="btn btn-danger btn-sm" data-action="delete-routine" data-routine-id="${escapeHtml(routine.id)}">
                ${ui.trash(15)} Delete "${escapeHtml(routine.name)}"
              </button>
            </div>
          `
          : ''
      }
    </section>

    <section class="section-card">
      <div class="section-header">
        <div>
          <h3 class="section-title">Rewards Board Editor</h3>
          <p class="section-desc">Set motivating, meaningful rewards for your child.</p>
        </div>
        <button type="button" class="btn btn-primary btn-sm" data-action="open-new-reward">
          ${ui.plus(16)} Add Reward
        </button>
      </div>

      ${state.rewards
        .map(
          (r) => `
          <div class="editor-card-row">
            <div class="reward-emoji" style="width:46px;height:46px;font-size:1.5rem;">${escapeHtml(r.emoji)}</div>
            <div class="editor-card-row-info">
              <div style="font-weight:800;">${escapeHtml(r.title)}</div>
              <div style="font-size:0.8rem;color:var(--text-muted);">${r.cost} stars • ${escapeHtml(r.description || '')}</div>
            </div>
            <div class="editor-card-row-actions">
              <button type="button" class="icon-btn" style="width:34px;height:34px;" data-action="open-edit-reward" data-reward-id="${escapeHtml(r.id)}" title="Edit">${ui.edit(15)}</button>
              <button type="button" class="icon-btn" style="width:34px;height:34px;color:var(--peach);" data-action="delete-reward" data-reward-id="${escapeHtml(r.id)}" title="Delete">${ui.trash(15)}</button>
            </div>
          </div>
        `
        )
        .join('')}
    </section>

    <section class="section-card">
      <div class="section-header">
        <div>
          <h3 class="section-title">Sensory & Accessibility Settings</h3>
          <p class="section-desc">Tailor sound, motion, contrast, and voice cues to your child's comfort.</p>
        </div>
      </div>

      <div class="setting-row">
        <div>
          <div class="setting-label">Child's name</div>
          <div class="setting-hint">Used in the friendly greeting</div>
        </div>
        <input
          type="text"
          class="form-input"
          style="max-width:190px;"
          value="${escapeHtml(state.settings.childName)}"
          data-action="change-child-name"
          placeholder="e.g. Sam"
        />
      </div>

      ${renderToggleRow('soundEnabled', 'Gentle Sound Chimes', 'Soft sine chimes when finishing steps or transitioning')}
      ${renderToggleRow('voiceEnabled', 'Voice Read-Aloud', 'Speaks steps, timer warnings, and praise aloud')}
      ${renderToggleRow('reducedMotion', 'Calm / Reduced Motion', 'Minimizes pops and animations for visual comfort')}
      ${renderToggleRow('showTimes', 'Show Clock Times on Cards', 'Hide times if clock numbers feel stressful')}
      ${renderToggleRow('caregiverLock', 'Caregiver Math Lock', 'Adds a simple math check before opening this tab')}

      <div class="setting-row">
        <div>
          <div class="setting-label">Theme Appearance</div>
          <div class="setting-hint">Warm light paper or calm low-light slate</div>
        </div>
        <button type="button" class="btn btn-outline btn-sm" data-action="toggle-theme">
          ${state.settings.theme === 'dark' ? `${ui.sun(15)} Switch to Light` : `${ui.moon(15)} Switch to Dark`}
        </button>
      </div>

      <div class="setting-row">
        <div>
          <div class="setting-label">Reset All Demo Data</div>
          <div class="setting-hint">Restores the original sample routines and rewards</div>
        </div>
        <button type="button" class="btn btn-danger btn-sm" data-action="factory-reset">
          Restore Defaults
        </button>
      </div>
    </section>
  `;
}

function renderToggleRow(key, label, hint) {
  const isOn = Boolean(state.settings[key]);
  return `
    <div class="setting-row">
      <div>
        <div class="setting-label">${escapeHtml(label)}</div>
        <div class="setting-hint">${escapeHtml(hint)}</div>
      </div>
      <button
        type="button"
        role="switch"
        aria-checked="${isOn}"
        class="toggle-btn ${isOn ? 'is-on' : ''}"
        data-action="toggle-setting"
        data-setting="${key}"
      >
        <span class="toggle-knob"></span>
      </button>
    </div>
  `;
}

// ---------------------------------------------------------------------------
// Modals
// ---------------------------------------------------------------------------
function renderCelebrationModal() {
  if (!celebration) return '';
  return `
    <div class="modal-backdrop" data-action="close-celebration-backdrop">
      <div class="modal-card celebration-card" role="dialog" aria-modal="true">
        <div class="celebration-stars">${escapeHtml(celebration.emoji || '⭐')}</div>
        <h2 style="font-size:1.7rem;">${escapeHtml(celebration.title)}</h2>
        <p class="card-note" style="font-size:1.04rem;margin-top:8px;">${escapeHtml(celebration.message)}</p>
        ${
          celebration.stars
            ? `<div class="celebration-badge">${ui.star(20, true)} +${celebration.stars} ${celebration.stars === 1 ? 'Star' : 'Stars'} Added!</div>`
            : `<div class="celebration-badge">Enjoy your reward!</div>`
        }
        <div style="display:flex;gap:10px;justify-content:center;flex-wrap:wrap;">
          ${
            celebration.kind !== 'reward'
              ? `<button type="button" class="btn btn-honey" data-action="celebration-to-rewards">${ui.star(16, true)} See Star Jar</button>`
              : ''
          }
          <button type="button" class="btn btn-primary" data-action="close-celebration">
            ${celebration.kind === 'card' ? 'Next Activity →' : 'Yay!'}
          </button>
        </div>
      </div>
    </div>
  `;
}

function renderCardEditorModal() {
  if (!cardEditor) return '';
  const { mode, card } = cardEditor;
  return `
    <div class="modal-backdrop" data-action="close-modal-backdrop">
      <div class="modal-card" role="dialog" aria-modal="true" aria-label="${mode === 'edit' ? 'Edit Picture Card' : 'Add Picture Card'}">
        <div class="modal-header">
          <h2>${mode === 'edit' ? 'Edit Picture Card' : 'New Picture Card'}</h2>
          <button type="button" class="icon-btn" data-action="close-card-editor" aria-label="Close">${ui.close(18)}</button>
        </div>

        <form data-form="save-card">
          <div class="form-group">
            <label class="form-label">Activity Title</label>
            <input type="text" class="form-input" data-field="title" value="${escapeHtml(card.title)}" placeholder="e.g. Brush Teeth" required />
          </div>

          <div class="form-group">
            <label class="form-label">Gentle Cue / Note (optional)</label>
            <input type="text" class="form-input" data-field="note" value="${escapeHtml(card.note || '')}" placeholder="e.g. Use the soft blue towel" />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">Time Label (optional)</label>
              <input type="text" class="form-input" data-field="timeLabel" value="${escapeHtml(card.timeLabel || '')}" placeholder="e.g. 7:15 AM" />
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">Minutes</label>
                <input type="number" min="1" max="120" class="form-input" data-field="durationMinutes" value="${card.durationMinutes}" required />
              </div>
              <div class="form-group">
                <label class="form-label">Stars</label>
                <input type="number" min="1" max="10" class="form-input" data-field="stars" value="${card.stars}" required />
              </div>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Color Theme</label>
            <div class="color-swatches">
              ${CARD_COLORS.map(
                (c) => `
                  <button
                    type="button"
                    class="color-swatch ${card.color === c.id ? 'is-selected' : ''}"
                    style="background:${c.hex};"
                    title="${c.label}"
                    data-action="editor-pick-color"
                    data-color="${c.id}"
                  ></button>
                `
              ).join('')}
            </div>
          </div>

          <div class="form-group">
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <label class="form-label">Picture Illustration (or Upload Real Photo)</label>
              <label class="btn btn-soft btn-sm" style="cursor:pointer;">
                ${ui.upload(14)} Upload Photo
                <input type="file" accept="image/*" style="display:none;" data-action="editor-upload-photo" />
              </label>
            </div>
            ${
              card.photoUrl
                ? `
                  <div style="display:flex;align-items:center;gap:12px;margin:8px 0;">
                    <img src="${escapeHtml(card.photoUrl)}" alt="Preview" style="width:68px;height:68px;object-fit:cover;border-radius:12px;border:2px solid var(--primary);" />
                    <button type="button" class="btn btn-danger btn-sm" data-action="editor-clear-photo">Remove Photo</button>
                  </div>
                `
                : ''
            }
            <div class="picker-grid">
              ${PICTURE_CATALOG.map(
                (item) => `
                  <button
                    type="button"
                    class="picker-tile ${!card.photoUrl && card.icon === item.id ? 'is-selected' : ''}"
                    data-action="editor-pick-icon"
                    data-icon="${item.id}"
                  >
                    <div style="width:40px;height:40px;">${renderPictureSvg(item.id, 'picture-svg')}</div>
                    <span>${escapeHtml(item.label)}</span>
                  </button>
                `
              ).join('')}
            </div>
          </div>

          <div class="form-group">
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <label class="form-label">Small Steps Checklist</label>
              <button type="button" class="btn btn-soft btn-sm" data-action="editor-add-step">${ui.plus(14)} Add Step</button>
            </div>
            <div id="editor-steps-list">
              ${card.steps
                .map(
                  (s, idx) => `
                  <div class="step-edit-row">
                    <span class="step-number">${idx + 1}.</span>
                    <input
                      type="text"
                      class="form-input"
                      data-step-index="${idx}"
                      value="${escapeHtml(s.text)}"
                      placeholder="Describe a tiny step..."
                    />
                    <button type="button" class="icon-btn" style="width:36px;height:36px;color:var(--peach);" data-action="editor-remove-step" data-step-index="${idx}" aria-label="Remove step">
                      ${ui.trash(15)}
                    </button>
                  </div>
                `
                )
                .join('')}
            </div>
          </div>

          <div style="display:flex;gap:10px;justify-content:flex-end;margin-top:18px;">
            <button type="button" class="btn btn-outline" data-action="close-card-editor">Cancel</button>
            <button type="submit" class="btn btn-primary">Save Picture Card</button>
          </div>
        </form>
      </div>
    </div>
  `;
}

function renderRewardEditorModal() {
  if (!rewardEditor) return '';
  const { mode, reward } = rewardEditor;
  return `
    <div class="modal-backdrop" data-action="close-modal-backdrop">
      <div class="modal-card" role="dialog" aria-modal="true" style="max-width:460px;">
        <div class="modal-header">
          <h2>${mode === 'edit' ? 'Edit Reward' : 'New Reward'}</h2>
          <button type="button" class="icon-btn" data-action="close-reward-editor" aria-label="Close">${ui.close(18)}</button>
        </div>

        <form data-form="save-reward">
          <div class="form-group">
            <label class="form-label">Reward Title</label>
            <input type="text" class="form-input" data-rfield="title" value="${escapeHtml(reward.title)}" placeholder="e.g. Trip to the Park" required />
          </div>
          <div class="form-group">
            <label class="form-label">Short Description</label>
            <input type="text" class="form-input" data-rfield="description" value="${escapeHtml(reward.description || '')}" placeholder="e.g. 20 minutes on the swings" />
          </div>
          <div class="form-group">
            <label class="form-label">Stars Needed</label>
            <input type="number" min="1" max="100" class="form-input" data-rfield="cost" value="${reward.cost}" required />
          </div>
          <div class="form-group">
            <label class="form-label">Icon</label>
            <div style="display:flex;flex-wrap:wrap;gap:8px;">
              ${REWARD_EMOJIS.map(
                (em) => `
                  <button
                    type="button"
                    class="picker-tile ${reward.emoji === em ? 'is-selected' : ''}"
                    style="width:46px;height:46px;font-size:1.5rem;justify-content:center;"
                    data-action="reward-pick-emoji"
                    data-emoji="${em}"
                  >${em}</button>
                `
              ).join('')}
            </div>
          </div>
          <div style="display:flex;gap:10px;justify-content:flex-end;margin-top:18px;">
            <button type="button" class="btn btn-outline" data-action="close-reward-editor">Cancel</button>
            <button type="submit" class="btn btn-primary">Save Reward</button>
          </div>
        </form>
      </div>
    </div>
  `;
}

function renderRoutineEditorModal() {
  if (!routineEditor) return '';
  const { mode, routine } = routineEditor;
  return `
    <div class="modal-backdrop" data-action="close-modal-backdrop">
      <div class="modal-card" role="dialog" aria-modal="true" style="max-width:440px;">
        <div class="modal-header">
          <h2>${mode === 'edit' ? 'Rename Routine' : 'Create New Routine'}</h2>
          <button type="button" class="icon-btn" data-action="close-routine-editor" aria-label="Close">${ui.close(18)}</button>
        </div>

        <form data-form="save-routine">
          <div class="form-group">
            <label class="form-label">Routine Name</label>
            <input type="text" class="form-input" data-rtfield="name" value="${escapeHtml(routine.name)}" placeholder="e.g. Weekend Morning" required />
          </div>
          <div class="form-group">
            <label class="form-label">Short Description</label>
            <input type="text" class="form-input" data-rtfield="description" value="${escapeHtml(routine.description || '')}" placeholder="e.g. Relaxed Saturday rhythm" />
          </div>
          <div class="form-group">
            <label class="form-label">Time of Day Icon</label>
            <div style="display:flex;gap:8px;">
              ${['sun', 'afternoon', 'moon', 'star']
                .map(
                  (ic) => `
                  <button
                    type="button"
                    class="routine-pill ${routine.icon === ic ? 'is-active' : ''}"
                    style="padding:8px 14px;"
                    data-action="routine-pick-icon"
                    data-icon="${ic}"
                  >${renderRoutineBadgeIcon(ic)} ${ic}</button>
                `
                )
                .join('')}
            </div>
          </div>
          <div style="display:flex;gap:10px;justify-content:flex-end;margin-top:18px;">
            <button type="button" class="btn btn-outline" data-action="close-routine-editor">Cancel</button>
            <button type="submit" class="btn btn-primary">Save Routine</button>
          </div>
        </form>
      </div>
    </div>
  `;
}

function renderPrintSheet() {
  const routine = getActiveRoutine();
  return `
    <div class="print-sheet" aria-hidden="true">
      <h1 class="print-title">${escapeHtml(routine.name)} — Autiroutine Visual Strip</h1>
      <p class="print-sub">${escapeHtml(state.settings.childName ? `${state.settings.childName}'s Schedule` : 'Daily Visual Schedule')} • Cut along dashed lines if desired</p>
      <div class="print-grid">
        ${routine.cards
          .map(
            (card, i) => `
            <div class="print-card">
              <div style="width:72px;height:72px;flex-shrink:0;">
                ${card.photoUrl
                  ? `<img src="${escapeHtml(card.photoUrl)}" alt="" style="width:72px;height:72px;object-fit:cover;border-radius:10px;" />`
                  : renderPictureSvg(card.icon, 'picture-svg')}
              </div>
              <div>
                <div class="print-card-title">${i + 1}. ${escapeHtml(card.title)}</div>
                <div class="print-card-meta">${card.timeLabel ? `${escapeHtml(card.timeLabel)} • ` : ''}${card.durationMinutes} min • +${card.stars}⭐</div>
                ${
                  card.steps.length
                    ? `<ul class="print-steps">${card.steps.map((s) => `<li>☐ ${escapeHtml(s.text)}</li>`).join('')}</ul>`
                    : ''
                }
              </div>
            </div>
          `
          )
          .join('')}
      </div>
    </div>
  `;
}

// ---------------------------------------------------------------------------
// Master Render
// ---------------------------------------------------------------------------
function render() {
  let viewHtml = '';
  if (activeTab === 'schedule') viewHtml = renderScheduleView();
  else if (activeTab === 'timer') viewHtml = renderTimerView();
  else if (activeTab === 'rewards') viewHtml = renderRewardsView();
  else if (activeTab === 'caregiver') viewHtml = renderCaregiverView();

  appRoot.innerHTML = `
    <div class="app-shell">
      ${renderHeader()}
      <main class="main-content">${viewHtml}</main>
      ${renderBottomNav()}
    </div>
    ${renderPrintSheet()}
    ${renderCelebrationModal()}
    ${renderCardEditorModal()}
    ${renderRewardEditorModal()}
    ${renderRoutineEditorModal()}
  `;

  renderToastOnly();
}

// ---------------------------------------------------------------------------
// Event Delegation
// ---------------------------------------------------------------------------
function syncEditorDraftFromDom() {
  if (!cardEditor) return;
  const form = document.querySelector('form[data-form="save-card"]');
  if (!form) return;
  const titleEl = form.querySelector('[data-field="title"]');
  const noteEl = form.querySelector('[data-field="note"]');
  const timeEl = form.querySelector('[data-field="timeLabel"]');
  const durEl = form.querySelector('[data-field="durationMinutes"]');
  const starsEl = form.querySelector('[data-field="stars"]');

  if (titleEl) cardEditor.card.title = titleEl.value;
  if (noteEl) cardEditor.card.note = noteEl.value;
  if (timeEl) cardEditor.card.timeLabel = timeEl.value;
  if (durEl) cardEditor.card.durationMinutes = Number(durEl.value) || 3;
  if (starsEl) cardEditor.card.stars = Number(starsEl.value) || 1;

  form.querySelectorAll('[data-step-index]').forEach((input) => {
    if (input.tagName === 'INPUT') {
      const idx = Number(input.dataset.stepIndex);
      if (cardEditor.card.steps[idx]) cardEditor.card.steps[idx].text = input.value;
    }
  });
}

function syncRewardDraftFromDom() {
  if (!rewardEditor) return;
  const form = document.querySelector('form[data-form="save-reward"]');
  if (!form) return;
  const t = form.querySelector('[data-rfield="title"]');
  const d = form.querySelector('[data-rfield="description"]');
  const c = form.querySelector('[data-rfield="cost"]');
  if (t) rewardEditor.reward.title = t.value;
  if (d) rewardEditor.reward.description = d.value;
  if (c) rewardEditor.reward.cost = Number(c.value) || 5;
}

function syncRoutineDraftFromDom() {
  if (!routineEditor) return;
  const form = document.querySelector('form[data-form="save-routine"]');
  if (!form) return;
  const n = form.querySelector('[data-rtfield="name"]');
  const d = form.querySelector('[data-rtfield="description"]');
  if (n) routineEditor.routine.name = n.value;
  if (d) routineEditor.routine.description = d.value;
}

document.addEventListener('click', (event) => {
  const target = event.target.closest('[data-action]');
  if (!target) return;

  const action = target.dataset.action;

  if (action === 'go-home') {
    event.preventDefault();
    activeTab = 'schedule';
    render();
    return;
  }

  if (action === 'nav') {
    activeTab = target.dataset.tab;
    timer.fullscreen = false;
    playGentleClick(state.settings.soundEnabled);
    render();
    window.scrollTo({ top: 0, behavior: state.settings.reducedMotion ? 'auto' : 'smooth' });
    return;
  }

  if (action === 'toggle-sound') {
    state.settings.soundEnabled = !state.settings.soundEnabled;
    if (state.settings.soundEnabled) playStepChime(true);
    persist();
    showToast(state.settings.soundEnabled ? 'Gentle chimes turned on' : 'Sound muted');
    render();
    return;
  }

  if (action === 'toggle-theme') {
    state.settings.theme = state.settings.theme === 'dark' ? 'light' : 'dark';
    applyDocumentPreferences();
    persist();
    render();
    return;
  }

  if (action === 'set-schedule-view') {
    state.settings.scheduleView = target.dataset.view;
    persist();
    render();
    return;
  }

  if (action === 'select-routine') {
    state.activeRoutineId = target.dataset.routineId;
    expandedCardId = null;
    syncTimerDefaultCard();
    persist();
    playGentleClick(state.settings.soundEnabled);
    render();
    return;
  }

  if (action === 'toggle-step') {
    toggleStep(target.dataset.routineId, target.dataset.cardId, target.dataset.stepId);
    return;
  }

  if (action === 'complete-card') {
    completeCard(target.dataset.routineId, target.dataset.cardId);
    return;
  }

  if (action === 'undo-card') {
    undoCompleteCard(target.dataset.routineId, target.dataset.cardId);
    return;
  }

  if (action === 'toggle-expand') {
    const cid = target.dataset.cardId;
    expandedCardId = expandedCardId === cid ? null : cid;
    render();
    return;
  }

  if (action === 'focus-strip-card') {
    const cid = target.dataset.cardId;
    state.settings.scheduleView = 'list';
    expandedCardId = cid;
    persist();
    render();
    return;
  }

  if (action === 'speak-card') {
    const found = getCardById(target.dataset.cardId);
    if (found) {
      const stepsText = found.card.steps.filter((s) => !s.done).map((s) => s.text).join('. ');
      speakText(`${found.card.title}. ${found.card.note || ''} ${stepsText}`, true);
      showToast(`Reading "${found.card.title}" aloud`);
    }
    return;
  }

  if (action === 'open-card-timer') {
    const found = getCardById(target.dataset.cardId);
    if (found) {
      setTimerDuration(found.card.durationMinutes || 3, found.card.id);
      activeTab = 'timer';
      render();
      window.scrollTo({ top: 0 });
    }
    return;
  }

  if (action === 'pick-timer-card') {
    const found = getCardById(target.dataset.cardId);
    if (found) {
      setTimerDuration(found.card.durationMinutes || 3, found.card.id);
    }
    return;
  }

  if (action === 'timer-preset') {
    setTimerDuration(Number(target.dataset.minutes) || 3, timer.cardId);
    return;
  }

  if (action === 'timer-start') {
    startTimer();
    return;
  }

  if (action === 'timer-pause') {
    pauseTimer();
    return;
  }

  if (action === 'timer-add-min') {
    timer.totalSeconds += 60;
    timer.remainingSeconds += 60;
    timer.finishedPlayed = false;
    updateTimerDomInPlace();
    showToast('Added 1 calm minute');
    return;
  }

  if (action === 'timer-reset') {
    pauseTimer(true);
    timer.remainingSeconds = timer.totalSeconds;
    timer.warningPlayed = false;
    timer.finishedPlayed = false;
    render();
    return;
  }

  if (action === 'toggle-timer-fullscreen') {
    timer.fullscreen = !timer.fullscreen;
    render();
    return;
  }

  if (action === 'redeem-reward') {
    redeemReward(target.dataset.rewardId);
    return;
  }

  if (action === 'close-celebration') {
    celebration = null;
    render();
    return;
  }

  if (action === 'close-celebration-backdrop' && event.target === target) {
    celebration = null;
    render();
    return;
  }

  if (action === 'celebration-to-rewards') {
    celebration = null;
    activeTab = 'rewards';
    render();
    return;
  }

  if (action === 'reset-routine') {
    resetRoutineProgress(target.dataset.routineId);
    return;
  }

  if (action === 'print-schedule') {
    window.print();
    return;
  }

  if (action === 'export-backup') {
    exportStateAsJson(state);
    showToast('Backup JSON downloaded!');
    return;
  }

  if (action === 'relock-caregiver') {
    caregiverUnlocked = false;
    lockChallenge = generateLockChallenge();
    render();
    return;
  }

  if (action === 'toggle-setting') {
    const key = target.dataset.setting;
    state.settings[key] = !state.settings[key];
    applyDocumentPreferences();
    persist();
    render();
    return;
  }

  if (action === 'factory-reset') {
    if (confirm('Reset all routines, picture cards, and rewards back to the default samples?')) {
      state = JSON.parse(JSON.stringify(INITIAL_APP_STATE));
      syncTimerDefaultCard();
      applyDocumentPreferences();
      persist();
      showToast('Sample routines restored.');
      render();
    }
    return;
  }

  // Caregiver Routine Actions
  if (action === 'open-new-routine') {
    routineEditor = {
      mode: 'create',
      routine: { id: createId('routine'), name: '', description: '', icon: 'star', color: 'teal', cards: [] },
    };
    render();
    return;
  }

  if (action === 'open-edit-routine') {
    const r = state.routines.find((item) => item.id === target.dataset.routineId);
    if (!r) return;
    routineEditor = { mode: 'edit', routine: { ...r } };
    render();
    return;
  }

  if (action === 'routine-pick-icon') {
    syncRoutineDraftFromDom();
    routineEditor.routine.icon = target.dataset.icon;
    render();
    return;
  }

  if (action === 'close-routine-editor') {
    routineEditor = null;
    render();
    return;
  }

  if (action === 'delete-routine') {
    if (state.routines.length <= 1) return;
    const rid = target.dataset.routineId;
    const r = state.routines.find((item) => item.id === rid);
    if (r && confirm(`Delete routine "${r.name}" and all its picture cards?`)) {
      state.routines = state.routines.filter((item) => item.id !== rid);
      state.activeRoutineId = state.routines[0].id;
      syncTimerDefaultCard();
      persist();
      showToast(`Deleted "${r.name}".`);
      render();
    }
    return;
  }

  // Caregiver Picture Card Actions
  if (action === 'open-new-card') {
    cardEditor = {
      mode: 'create',
      card: {
        id: createId('card'),
        title: '',
        icon: 'wake',
        photoUrl: null,
        color: 'teal',
        durationMinutes: 5,
        stars: 1,
        timeLabel: '',
        note: '',
        steps: [{ id: createId('st'), text: '', done: false }],
        completed: false,
      },
    };
    render();
    return;
  }

  if (action === 'open-edit-card') {
    const r = getActiveRoutine();
    const found = r.cards.find((c) => c.id === target.dataset.cardId);
    if (!found) return;
    cardEditor = {
      mode: 'edit',
      card: JSON.parse(JSON.stringify(found)),
    };
    render();
    return;
  }

  if (action === 'close-card-editor') {
    cardEditor = null;
    render();
    return;
  }

  if (action === 'close-modal-backdrop' && event.target === target) {
    cardEditor = null;
    rewardEditor = null;
    routineEditor = null;
    render();
    return;
  }

  if (action === 'editor-pick-icon') {
    syncEditorDraftFromDom();
    cardEditor.card.icon = target.dataset.icon;
    cardEditor.card.photoUrl = null;
    render();
    return;
  }

  if (action === 'editor-pick-color') {
    syncEditorDraftFromDom();
    cardEditor.card.color = target.dataset.color;
    render();
    return;
  }

  if (action === 'editor-clear-photo') {
    syncEditorDraftFromDom();
    cardEditor.card.photoUrl = null;
    render();
    return;
  }

  if (action === 'editor-add-step') {
    syncEditorDraftFromDom();
    cardEditor.card.steps.push({ id: createId('st'), text: '', done: false });
    render();
    return;
  }

  if (action === 'editor-remove-step') {
    syncEditorDraftFromDom();
    const idx = Number(target.dataset.stepIndex);
    cardEditor.card.steps.splice(idx, 1);
    render();
    return;
  }

  if (action === 'move-card-up' || action === 'move-card-down') {
    const r = getActiveRoutine();
    const idx = r.cards.findIndex((c) => c.id === target.dataset.cardId);
    const swapIdx = action === 'move-card-up' ? idx - 1 : idx + 1;
    if (idx !== -1 && swapIdx >= 0 && swapIdx < r.cards.length) {
      [r.cards[idx], r.cards[swapIdx]] = [r.cards[swapIdx], r.cards[idx]];
      persist();
      render();
    }
    return;
  }

  if (action === 'duplicate-card') {
    const r = getActiveRoutine();
    const idx = r.cards.findIndex((c) => c.id === target.dataset.cardId);
    if (idx !== -1) {
      const copy = JSON.parse(JSON.stringify(r.cards[idx]));
      copy.id = createId('card');
      copy.title = `${copy.title} (Copy)`;
      copy.completed = false;
      copy.steps.forEach((s) => {
        s.id = createId('st');
        s.done = false;
      });
      r.cards.splice(idx + 1, 0, copy);
      persist();
      showToast('Picture card duplicated');
      render();
    }
    return;
  }

  if (action === 'delete-card') {
    const r = getActiveRoutine();
    const found = r.cards.find((c) => c.id === target.dataset.cardId);
    if (found && confirm(`Delete picture card "${found.title}"?`)) {
      r.cards = r.cards.filter((c) => c.id !== found.id);
      syncTimerDefaultCard();
      persist();
      showToast(`Deleted "${found.title}"`);
      render();
    }
    return;
  }

  // Caregiver Reward Actions
  if (action === 'open-new-reward') {
    rewardEditor = {
      mode: 'create',
      reward: { id: createId('rew'), title: '', description: '', emoji: '🎁', cost: 10, redeemedCount: 0 },
    };
    render();
    return;
  }

  if (action === 'open-edit-reward') {
    const found = state.rewards.find((item) => item.id === target.dataset.rewardId);
    if (!found) return;
    rewardEditor = { mode: 'edit', reward: { ...found } };
    render();
    return;
  }

  if (action === 'reward-pick-emoji') {
    syncRewardDraftFromDom();
    rewardEditor.reward.emoji = target.dataset.emoji;
    render();
    return;
  }

  if (action === 'close-reward-editor') {
    rewardEditor = null;
    render();
    return;
  }

  if (action === 'delete-reward') {
    const found = state.rewards.find((item) => item.id === target.dataset.rewardId);
    if (found && confirm(`Delete reward "${found.title}"?`)) {
      state.rewards = state.rewards.filter((item) => item.id !== found.id);
      persist();
      showToast('Reward removed');
      render();
    }
  }
});

// Change events (select, file upload, child name)
document.addEventListener('change', async (event) => {
  const target = event.target;
  const action = target.dataset.action;

  if (action === 'change-warning') {
    state.settings.warningSeconds = Number(target.value);
    timer.warningPlayed = false;
    persist();
    showToast('Transition warning updated');
    return;
  }

  if (action === 'change-child-name') {
    state.settings.childName = target.value.trim();
    persist();
    showToast('Greeting updated!');
    return;
  }

  if (action === 'editor-upload-photo' && target.files && target.files[0]) {
    try {
      syncEditorDraftFromDom();
      const dataUrl = await resizeImageToDataUrl(target.files[0], 260);
      cardEditor.card.photoUrl = dataUrl;
      render();
    } catch {
      showToast('Could not read that image file.');
    }
    return;
  }

  if (action === 'import-backup' && target.files && target.files[0]) {
    try {
      const text = await target.files[0].text();
      const parsed = JSON.parse(text);
      if (!parsed || !Array.isArray(parsed.routines) || parsed.routines.length === 0) {
        throw new Error('Invalid backup');
      }
      state = { ...INITIAL_APP_STATE, ...parsed };
      applyDocumentPreferences();
      syncTimerDefaultCard();
      persist();
      showToast('Backup restored successfully!');
      render();
    } catch {
      showToast('That file is not a valid Autiroutine backup.');
    }
  }
});

// Form submissions
document.addEventListener('submit', (event) => {
  const form = event.target;
  const formType = form.dataset.form;
  if (!formType) return;
  event.preventDefault();

  if (formType === 'unlock-caregiver') {
    const val = Number(form.querySelector('input[name="answer"]').value);
    if (val === lockChallenge.answer) {
      caregiverUnlocked = true;
      showToast('Caregiver Hub unlocked');
      render();
    } else {
      lockChallenge = generateLockChallenge();
      showToast('Not quite — try this new one.');
      render();
    }
    return;
  }

  if (formType === 'save-card' && cardEditor) {
    syncEditorDraftFromDom();
    const cleaned = {
      ...cardEditor.card,
      title: cardEditor.card.title.trim(),
      note: (cardEditor.card.note || '').trim(),
      timeLabel: (cardEditor.card.timeLabel || '').trim(),
      durationMinutes: Math.max(1, Number(cardEditor.card.durationMinutes) || 3),
      stars: Math.max(1, Number(cardEditor.card.stars) || 1),
      steps: cardEditor.card.steps
        .map((s) => ({ ...s, text: s.text.trim() }))
        .filter((s) => s.text.length > 0),
    };
    if (!cleaned.title) return;

    const r = getActiveRoutine();
    if (cardEditor.mode === 'create') {
      r.cards.push(cleaned);
      showToast(`Added "${cleaned.title}"`);
    } else {
      const idx = r.cards.findIndex((c) => c.id === cleaned.id);
      if (idx !== -1) r.cards[idx] = cleaned;
      showToast(`Saved "${cleaned.title}"`);
    }
    cardEditor = null;
    persist();
    render();
    return;
  }

  if (formType === 'save-reward' && rewardEditor) {
    syncRewardDraftFromDom();
    const cleaned = {
      ...rewardEditor.reward,
      title: rewardEditor.reward.title.trim(),
      description: (rewardEditor.reward.description || '').trim(),
      cost: Math.max(1, Number(rewardEditor.reward.cost) || 5),
    };
    if (!cleaned.title) return;

    if (rewardEditor.mode === 'create') {
      state.rewards.push(cleaned);
      showToast(`Added reward "${cleaned.title}"`);
    } else {
      const idx = state.rewards.findIndex((r) => r.id === cleaned.id);
      if (idx !== -1) state.rewards[idx] = cleaned;
      showToast(`Saved reward "${cleaned.title}"`);
    }
    rewardEditor = null;
    persist();
    render();
    return;
  }

  if (formType === 'save-routine' && routineEditor) {
    syncRoutineDraftFromDom();
    const cleaned = {
      ...routineEditor.routine,
      name: routineEditor.routine.name.trim(),
      description: (routineEditor.routine.description || '').trim(),
    };
    if (!cleaned.name) return;

    if (routineEditor.mode === 'create') {
      state.routines.push(cleaned);
      state.activeRoutineId = cleaned.id;
      showToast(`Created routine "${cleaned.name}"`);
    } else {
      const idx = state.routines.findIndex((r) => r.id === cleaned.id);
      if (idx !== -1) state.routines[idx] = { ...state.routines[idx], ...cleaned };
      showToast(`Updated routine "${cleaned.name}"`);
    }
    routineEditor = null;
    syncTimerDefaultCard();
    persist();
    render();
  }
});

// Keyboard support for closing modals / expanding cards
document.addEventListener('keydown', (event) => {
  if (event.key === 'Escape') {
    if (celebration || cardEditor || rewardEditor || routineEditor || timer.fullscreen) {
      celebration = null;
      cardEditor = null;
      rewardEditor = null;
      routineEditor = null;
      timer.fullscreen = false;
      render();
    }
  }
});

// Initial render
render();
