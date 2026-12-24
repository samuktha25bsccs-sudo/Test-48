# Autiroutine

Calm, predictable **visual daily schedules** for autistic children and their caregivers.

- **Picture Card Schedules** — Break Morning, After School, Bedtime, and custom routines into small, approachable steps with 24 custom illustrated SVG picture cards (or upload your own real photos).
- **Focus (Now & Next) & Full Strip Views** — Reduce overwhelm with a gentle **First / Now → Then / Next** view, or switch to the full daily picture strip anytime.
- **Visual Countdown Timers** — Smooth radial ring + shrinking time bar, gentle warning chimes before time ends, `+1 min` cushion button, and a distraction-free **Big View** for tablets.
- **Rewards & Star Jar** — Completing activities fills the visual **Star Jar**, celebrates progress with sensory-friendly feedback (respecting Reduced Motion), and unlocks caregiver-chosen rewards.
- **Caregiver Hub** — Add, edit, duplicate, reorder, and print cut-out visual schedule strips; customize sensory controls (Calm Dark Mode, Mute Chimes, Voice Read-Aloud, Reduced Motion, Hide Clock Times, Caregiver Math Lock); and export/import JSON backups.
- **100% Offline-First & Zero Dependencies** — Runs instantly with native HTML, CSS, and ES Modules. All data persists locally in `localStorage`.

## Run Locally

Serve the folder with any static server, for example:

```bash
cd autiroutine
python -m http.server 8080
```

Then open `http://localhost:8080` in your browser.

## Build an Android APK

The installable Android app is the native Jetpack Compose implementation in [`native/`](./native/).
It is offline-first (Room + DataStore) with an optional family-scoped Firebase sync adapter
in [`native/firebase/`](./native/firebase/). Requires JDK 17+ and Android SDK platform 34.

```powershell
$env:ANDROID_HOME = "C:\Users\samuktha\ArtiRoti-tools\android-sdk"
& "C:\Users\samuktha\ArtiRoti-tools\gradle\gradle-8.7\bin\gradle.bat" -p native assembleRelease bundleRelease
```

The signed release APK is written to `native/app/build/outputs/apk/release/app-release.apk`
and the Play Store AAB to `native/app/build/outputs/bundle/release/app-release.aab`.
Do not commit `native/local.properties` or `native/release/autiroutine.jks`.

For the browser/PWA version, serve this folder statically (e.g. `python -m http.server 8080`),
or deploy it to Vercel as described below.

## Deploy to Vercel

1. Push this `autiroutine/` folder to your GitHub repository under [`github.com/samuktha25bsccs-sudo`](https://github.com/samuktha25bsccs-sudo).
2. Import the repository in **Vercel** (Framework Preset: **Other**, Root Directory: `./`, Build Command: empty, Output Directory: `.`).
3. Assign your custom/project domain (note: verify the spelling between `autiroutinr.vercel.app` and `autiroutine.vercel.app`).

## Project Structure

```
autiroutine/
├── index.html                  # App shell & metadata
├── icon.svg                    # App logo & favicon
├── manifest.json               # PWA manifest
├── vercel.json                 # Vercel static deployment config
├── package.json                # Project metadata & syntax check script
└── src/
    ├── app.js                  # State management, views, timer, modals & events
    ├── components/
    │   ├── icons.js            # Crisp inline UI icons
    │   └── pictureIcons.js     # 24 illustrated SVG picture cards
    ├── data/
    │   └── seedData.js         # Sample Morning, After School & Bedtime routines
    ├── styles/
    │   ├── tokens.css          # Calm light/dark theme & reduced-motion tokens
    │   └── global.css          # Responsive UI & @media print card strip styles
    └── utils/
        ├── audio.js            # Soft Web Audio chimes & optional speech synthesis
        └── storage.js          # Offline localStorage, backup JSON & photo resize
```
