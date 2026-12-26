# RATCHET — Design System (`DESIGN.md`)

## Platform: android

Material 3 is retained strictly for **behavior** (navigation, predictive back, accessibility, touch feedback/ripples). Its visual identity is completely replaced by this industrial instrument-panel system.

## Palette

### Dark Theme (Default)
| Token | Hex | Usage |
|---|---|---|
| `Ink` | `#111315` | App background, deepest canvas |
| `Surface` | `#1B1F22` | Cards, sheets, nav bar |
| `SurfaceRaised` | `#24292E` | Interactive chips, nested blocks |
| `Border` | `#3A4149` | Default 2dp structural dividers |
| `BorderStrong` | `#F2F4F1` | Active / focused / hard-shadow border |
| `TextPrimary` | `#F2F4F1` | Primary text (15.8:1 on Ink) |
| `TextSecondary` | `#A7B0B8` | Metadata, labels (7.8:1 on Ink) |
| `AccentLime` | `#C8FF2E` | Primary action, ratchet click, focus |
| `WarningAmber` | `#FFB020` | Overbooked, 14-day stall, caution |
| `InfoSteel` | `#7FB4FF` | Calendar, time blocks, neutral info |
| `DangerRed` | `#FF5A52` | Destructive confirm only (`Delete`) |

### Light Theme (Designed Separately — Not Inverted)
| Token | Hex | Usage |
|---|---|---|
| `Ink` | `#ECECE6` | Warm industrial concrete canvas |
| `Surface` | `#F7F7F2` | Cards, sheets |
| `SurfaceRaised` | `#E1E2DA` | Nested blocks, chips |
| `Border` | `#1A1D20` | Strong 2dp structural outlines |
| `TextPrimary` | `#14171A` | Primary text (15.2:1 on Surface) |
| `TextSecondary` | `#4A525A` | Labels, metadata (6.9:1 on Surface) |
| `AccentPrimary` | `#2F5E00` | High-contrast olive-lime for text/borders (7.3:1 on Surface; **lime `#C8FF2E` is never text on white**) |
| `AccentFill` | `#C8FF2E` | Fill-only with `#14171A` ink text (13.9:1) |
| `WarningAmber` | `#8A5300` | Text/borders on light (6.1:1) |
| `InfoSteel` | `#144B96` | Text/borders on light (7.7:1) |

All custom accent presets are validated by `ContrastChecker` (>= 4.5:1 against the active surface) before saving.

## Typography

Two bundled OFL font families:
1. **Display (condensed bold):** `Barlow Condensed` (Bold / ExtraBold) — screen titles, big KPI numerals, card headers, gauges.
2. **Body (readable):** `IBM Plex Sans` (Regular / Medium / SemiBold) — tasks, notes, controls, metadata.

Tabular numerals (`fontFeatureSettings = "tnum"`) on all timers, counts, percentages, and gauge readouts.

## Geometry, Borders & Shadows

- **Corners:** Clipped (`CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp)` or configurable `SHARP` / `CHAMFERED`).
- **Borders:** `2dp` solid flat borders on cards, buttons, and inputs.
- **Shadows:** Hard offset shadows (`offset(x = 3.dp, y = 3.dp)` solid `#000000` / `BorderStrong`), zero soft blur.
- **Ticks & Gauges:** Segmented progress bars and linear tick marks replace rounded Material spinners/progress indicators.

## Motion Spec (`RatchetMotionSpec`)

- **3 springs:**
  1. `ClickSnap` — crisp mechanical detent (`stiffness = 700f`, `dampingRatio = 0.72f`).
  2. `PanelShift` — card/sheet/reorder transitions (`stiffness = 420f`, `dampingRatio = 0.85f`).
  3. `WheelAdvance` — ratchet wheel notch with slight overshoot (`stiffness = 520f`, `dampingRatio = 0.62f`).
- **3 durations:**
  1. `QuickMs = 110` (press compression, chip toggle)
  2. `StandardMs = 220` (state transitions, fade/reveal)
  3. `HeroMs = 420` (ratchet wheel spark burst, gauge draw-in once)
- Animate `graphicsLayer` / draw phase only. Interruptible. Honour system reduced motion and one-tap Calm mode.
