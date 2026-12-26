# RATCHET

## Platform: android

**Tagline:** A ratchet only moves forward, one click at a time. Progress over streaks.

## Product Summary

Ratchet is a fully offline, single-user personal tracker for Android (native Kotlin + Jetpack Compose). It combines tasks, calendar, habits, life logs, and goals into one fast, instrument-grade tool with zero telemetry, zero accounts, and no `INTERNET` permission.

## Identity & Voice

- **Direction:** Hard-edged industrial. Workshop tool / instrument panel: flat blocks, 2dp borders, hard offset shadows, clipped corners, big condensed numerals, ticks and gauges.
- **Voice:** Plain, direct, dry. Like a good coach. No cutesy or girly language: no pet names, baby talk, "yay", "oopsie", hearts, sparkles, pastel-cute art, or emoji. No insults or guilt either. Buttons and errors are literal (`Delete`, `Undo`).
- **Anti-patterns (strictly forbidden):** No blob mascot, no purple gradient, no default Material look, no stock emoji icons.
- **Iconography:** One custom vector icon set, one uniform stroke weight (`2dp`).
- **App icon:** Supplied ratchet wheel + check (lime on ink, with monochrome adaptive layer).

## Core Principles

1. **Progress over streaks.** Missing a habit is neutral and offers the minimum version (`"2 minutes"`). No broken-streak shaming.
2. **Offline-first, zero-telemetry.** No `INTERNET` permission, no Firebase, no analytics, no crash reporting.
3. **Speed & thumb reach.** Add task ≤ 2 taps + typing; complete from Today = 1 tap; today visible at 0 taps; other common actions ≤ 3 taps.
4. **Honest numbers.** Reality Check measures planned vs done and estimate vs actual. Cross-domain rules lower suggested load on low sleep/energy with the reason shown.
5. **Forgiveness.** Soft delete, persistent undo journal, Trash/Restore, JSON export/import via system file picker.

## Scope & Feature Map

### Core (Phases 3–6)
- Quick-add bottom sheet on every main screen, keyboard up, offline NL parser with editable preview chips, drafts surviving process death.
- Tasks: projects, tags, subtasks, priority, due, repeat, estimate, actual, notes, FTS search, bulk edit, templates, 30-day backlog pruning.
- Habits: cadence, weekly target, minimum version, weekly consistency, heatmap, neutral miss recovery.
- Calendar: month/week/day, events, time blocks, drag to reschedule, habit slot reservation, conflict slot proposals.
- Life log: mood, energy, sleep + custom metrics (`number`, `scale`, `yes/no`, `duration`) + short journal note.
- Dashboard (launch screen): `What now?` card (one action), Today, Consistency, Reality Check, Life Log trend, one insight. Reorderable/hideable modules.
- Reality Check & cross-domain load rules + rule-based insights (minimum-data thresholds, `"tends to"` wording, never causal).
- Local reminders: Done / Snooze / Tomorrow, survive reboot, exact-alarm & Xiaomi battery guidance.

### Additional (Phases 7–10)
- 2-minute weekly review, backlog pruning, goals (linked to projects/habits, 14-day stall flag), morning/evening routines, focus timer, countdown cards, monthly & yearly recaps.
- Personality engine (`Drill`, `Calm`, `Focus`, `Momentum`, `Recovery`, `Night`) — offline, deterministic, 15+ lines/context/mode.
- Live customization stored in DataStore with per-section reset.
- App lock (biometric/PIN), optional AES-256-GCM password-encrypted backup, home-screen widget, Quick Settings tile, launcher shortcuts.

## Performance & Quality Targets

- `minSdk = 26`, `targetSdk = 35` (`java.time` native, no desugaring overhead).
- 60 fps on Redmi Note 13 Pro class with 20,000 seeded rows.
- Cold start < 1s.
- Accessibility: 48dp touch targets, TalkBack semantics, 200% font scale, never color alone, no gesture-only features.
