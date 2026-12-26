# Ratchet

> A ratchet only moves forward, one click at a time. Progress over streaks.

Ratchet is a fully offline, single-user personal tracker for Android built with native **Kotlin** and **Jetpack Compose**. Zero accounts, zero analytics, zero telemetry, and **no `INTERNET` permission**.

## Features

- **Today & Quick-Add:** Single-action `What now?` card, 1-tap task completion advancing the ratchet wheel, offline natural-language parser (`gym tomorrow 6pm @health #core 45m`), dismissible preview chips, and persistent drafts that survive process death.
- **Tasks:** Search, `OPEN` / `DONE` tabs, priority, due dates, recurrence engine (with DST-safe wall-clock resolution), soft-delete, and persistent `Undo`.
- **Habits:** Weekly consistency targets, neutral miss recovery offering the minimum version (`"2 minutes"`), and a 12-week heatmap (never relies on color alone).
- **Calendar & Reminders:** `DAY` / `WEEK` / `MONTH` views, time blocks, slot conflict detection with nearest-free-slot proposal, local reminders (`Done` / `Snooze` / `Tomorrow`) surviving reboot, and Xiaomi/HyperOS battery guidance.
- **Life Log, Reality Check & Insights:** Mood (1–5), energy (1–5), sleep duration, journal note, cross-domain load rules that lower suggested capacity on low sleep/energy with the reason shown, and rule-based insights (`"tends to"` wording with minimum-data thresholds).
- **Workshop Hub:** 25-minute Focus Timer, 2-minute Weekly Review & Recap, 30-day Backlog Pruning, Goals with 14-day stall flag, Morning Routine checklist, and Countdown cards.
- **Coursework:** Assignments and projects sorted by deadline with days left, course filter, Active / Archive tabs, and overdue indicators (icon + text).
- **Personality & Customization:** Deterministic `PersonaEngine` (6 modes: `DRILL`, `CALM`, `FOCUS`, `MOMENTUM`, `RECOVERY`, `NIGHT`), live Preferences DataStore customization (theme, corner style, motion level, persona policy, per-section reset).
- **Encrypted Backup:** Optional AES-256-GCM + PBKDF2-HMAC-SHA256 (310,000 iterations) encryption helper (`BackupCrypto`).
- **Launch Animation:** GPU-cached spinning ratchet wheel gear splash screen (`drawWithCache` + `graphicsLayer`).

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (behavior/accessibility only; custom hard-edged industrial design system)
- **Persistence:** Room + KSP (`version = 5`, exported schemas, explicit migrations), Preferences DataStore
- **Architecture:** Single `:app` module, strict pure-Kotlin `domain` package, MVVM + `StateFlow`, manual DI (`AppContainer`)
- **SDK:** `minSdk = 26`, `targetSdk = 35`

## Build & Install

```powershell
# Run unit tests
.\gradlew.bat testDebugUnitTest

# Build optimized release APK (signed with debug key for USB debugging install)
.\gradlew.bat assembleRelease -x lintVitalAnalyzeRelease -x lintVitalRelease

# Install via ADB
adb install -r app\build\outputs\apk\release\app-release.apk
```

> Note: On machines without a global `java` on `PATH`, set `JAVA_HOME` to Android Studio's JBR (`C:\Program Files\Android\Android Studio\jbr`).
