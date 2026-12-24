# Autiroutine — Native Android App

A calm, child-friendly visual daily routine app for autistic children and their caregivers.

**Package:** `com.autiroutine.app` · **Min SDK:** 26 (Android 8.0) · **Target SDK:** 34

## Features

- **Branding & Splash**: Pastel blue, lavender, mint and light yellow logo, "My Day, My Way" tagline, animated loading splash.
- **Onboarding**: 3 picture-schedule / countdown-timer / rewards pages with Next, Back, Skip and Get Started; completion saved.
- **Parent Account**: Full-name, email, password & confirm validation; PBKDF2 hashed passwords; login, logout, 6-digit password reset, persistent session.
- **Child Profiles**: Multiple children with name, age, uploaded photo, preferred language and routine preferences; edit and delete.
- **Dashboard**: Today's date, daily progress ring, upcoming/completed activities, star points, quick links.
- **Daily Schedule**: Morning, Afternoon, Evening and Night sections; add, edit, delete and reorder activities.
- **Picture Cards**: 8 built-in illustrated cards plus caregiver-uploaded custom photos saved to on-device storage and Firestore (when configured).
- **Step-by-Step Activities**: Break activities into small checkable steps (e.g. Brushing Teeth → Take toothbrush → Apply toothpaste → Brush teeth → Rinse mouth).
- **Countdown Timer**: Start, Pause, Resume, Reset and Complete; radial visual countdown; optional gentle chime, vibration and visual alert before an activity ends; per-activity alert lead time.
- **Completion & Rewards**: Done button saves completion timestamp and step states; stars, badges and caregiver-configurable rewards with redemption.
- **Progress & History**: Daily progress ring, weekly bar chart, achievement list, month calendar with completed-day markers and timestamped history.
- **Visual Communication**: Large Food, Water, Break, Help, Toilet and Play cards.
- **Custom Routine Builder**: Reusable routine templates from picture cards; apply to any child.
- **Local Notifications**: Daily routine reminders via AlarmManager; configurable time and on/off switch.
- **Settings**: Language, sound, vibration, notifications, theme (Light / Calm Dark / High Contrast), high contrast, larger text, reduced motion, hide clock times, timer defaults, alert timing, account details, backup export and privacy controls.
- **Clean Architecture**: `data/` (Room entities, DAOs, DataStore, repository, optional Firebase sync), `domain/` (validators), `notifications/`, `ui/theme`, `ui/components`, `ui/screens`, `ui/viewmodel`.

## Build

Requires JDK 17+, Android SDK platform 34 and build-tools 34.0.0.

```powershell
$env:ANDROID_HOME = "C:\Users\samuktha\ArtiRoti-tools\android-sdk"
& "C:\Users\samuktha\ArtiRoti-tools\gradle\gradle-8.7\bin\gradle.bat" assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

```powershell
& "C:\Users\samuktha\ArtiRoti-tools\gradle\gradle-8.7\bin\gradle.bat" assembleRelease bundleRelease
```

See `firebase/README.md` to activate optional Firebase Auth / Firestore / Storage sync.
