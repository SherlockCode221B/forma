# Forma

**Train with intention. Own your data. Pay nothing.**

Forma is a free, open-source, offline-first Android fitness app. It builds a
tailored plan from a short first-launch interview, then guides every session
with custom 2D vector motion — no accounts, no ads, no analytics, and no
network permission in the release app.

<p align="center">
  <img src="docs/screenshots/home.jpg" width="240" alt="Forma home screen with the week strip, workout card, and fuel targets" />
  <img src="docs/screenshots/workout.jpg" width="240" alt="Workout player with an animated line figure and set chips" />
  <img src="docs/screenshots/exercise-detail.jpg" width="240" alt="Exercise form guide with a large animation and coaching notes" />
</p>
<p align="center">
  <img src="docs/screenshots/welcome.jpg" width="240" alt="Welcome screen with plan and restore actions" />
  <img src="docs/screenshots/fuel.jpg" width="240" alt="Daily calorie and macro targets from body stats" />
  <img src="docs/screenshots/diary.jpg" width="240" alt="Training log grouped by month with an export action" />
</p>

Captured by the screenshot suite in CI — phone and tablet widths, light and dark
themes, all rendered on the JVM without a device.

## What works today

- **Welcome and an eight-step interview** — goal, training experience, days per
  week, session length, equipment, noise tolerance, body stats, and name. Every
  answer can be edited later, and changing the interview rebuilds the plan.
- **A generated four-week plan** — workout days, movement patterns, set and rep
  ranges, session length, and exercise selection all follow from the answers,
  respecting the kit you own and whether your floor can take noise. The plan
  shows which of its four weeks you are in, adding a set to one more movement
  each week. After the fourth week, one action starts a new block without
  touching your log or fuel data. Changing a goal or schedule is a change of
  inputs, not a locked template.
- **Four rooms in one dock** — Today, Plan, Fuel, and You, with an editorial
  week strip, next-session card, daily numbers, and a back button that always
  returns to Today first.
- **A workout player** — a guided warm-up chosen from the day's patterns, an
  animated side-view figure, exercise stats, coach cue, tappable set logging,
  a live session stopwatch, and a rest countdown between sets that can be
  skipped and buzzes when it ends. The screen stays awake while you train.
- **A form guide** — tap the drawing or any exercise in the list for a larger
  animation, the coaching cue, and three durable form notes.
- **Session completion** — log the work, see the totals and the time taken,
  cool down with three mobility moves, and return to a plan that says "kept
  today" on the week strip.
- **A training log** — every finished session with its date, sets, time taken,
  and workout, grouped by month, a month-at-a-glance grid of kept days, an
  eight-week sets chart, plus lifetime session, set, and day counts. Tap a
  session to see the movements and prescriptions you logged. Stored on device
  and capped so the app stays small.
- **A take-it-with-you export** — write the profile, body stats, weight
  history, session history (including duration), meals, and water to a readable
  JSON file through the system picker. No storage permission, no account, and
  no cloud.
- **Restore on a new device** — pick a Forma backup, see exactly what it
  contains, and confirm before it replaces the data on this phone. The file is
  read on device; nothing is uploaded.
- **A streak** — consecutive kept days, shown on the plan once you have two in
  a row.
- **Body weight trend** — every changed weight saved from the body editor is
  recorded as a check-in; the body screen shows the latest weight, change
  since the first check-in, and a sparkline over time.
- **Fuel tracking** — calorie and protein/carb/fat targets from height, weight,
  age, and training load, plus a daily log of meals (calories, optional macros,
  quick-add chips, edit any meal, delete with undo) and water (hold-to-repeat ±250 ml) against
  a gentle 2 L goal. No food database and no cloud; you type a quick estimate.
- **Erase everything** — remove the profile, body stats, weight history,
  training log, meals, and water in one confirmed action from the You tab.
- **A composed wide layout** — on tablets and unfolded foldables the editorial
  column stays centred at a readable measure while backgrounds run edge to edge.
- **Light and dark themes**, bundled variable fonts, and a launcher mark drawn
  as a vector.

## Principles

- **Offline by default.** Forma requests no `INTERNET` permission. Your profile,
  plans, and history stay on your device.
- **Free forever.** GPL-3.0-or-later. No subscriptions, tracking, or locked
  features.
- **Tailored, not generic.** A short interview shapes goals, volume, schedule,
  and exercise selection.
- **Motion that teaches.** Every movement is demonstrated with lightweight 2D
  vector animation drawn in Compose — no video files.
- **Designed, not templated.** A distinctive _Kinetic Editorial_ visual system:
  warm paper, ink typography, Signal orange and Volt lime, oversized editorial
  composition, and motion with intent.

## Design system

- **Bricolage Grotesque** for display type and **Instrument Sans** for UI and
  body copy, both bundled as variable fonts under the SIL Open Font License.
- A single custom theme in `ui/theme` defines colour, type, shape, and motion.
- A joint-based figure rig draws eight side-view poses — squat, hinge, push-up,
  lunge, plank, bridge, calf raise, and high knees — directly on a Compose
  canvas.
- Motion is disabled in screenshot tests through `LocalFormaMotionEnabled`, so
  infinite animations never block rendering.

## Tech stack

- Kotlin 2.3 · Jetpack Compose (BOM 2026.12) · Material 3
- AGP 9.5 · Gradle 9.6 · JDK 17 · compileSdk 37.2 · targetSdk 37 · minSdk 26
- MVVM with unidirectional state; no navigation library — screens are driven by
  a small amount of saved UI state
- Preferences DataStore for the profile, body stats, weight history, session
  history, and daily meal/water logs, with a readable JSON export and restore
  through the system document picker
- Custom Compose Canvas motion rig
- Roborazzi + Robolectric screenshot tests rendered on the JVM in CI, no device
  or emulator required
- Room and WorkManager are deliberately deferred until the data needs outgrow
  Preferences DataStore

## Building

The project is built entirely in GitHub Actions, so no local Android SDK is
required. If you have a local toolchain:

```bash
./gradlew assembleDebug            # debug APK
./gradlew recordRoborazziDebug     # render screenshots
```

The debug APK is written to `app/build/outputs/apk/debug/`. CI runs unit tests,
renders the screenshot suite, and uploads both the APK and the PNG captures as
workflow artifacts.

## Privacy

Forma collects nothing. There is no `INTERNET` permission in the manifest, no
analytics SDK, and no remote configuration. CI builds the release APK and fails
if a network permission ever appears. The training log can write a JSON copy
through the system picker whenever you want one, and the welcome screen can
read one back. "Erase my data" on the You tab — or clearing app data — removes
everything Forma knows about you.

## Contributing

Issues and pull requests are welcome. Keep changes offline-first: any feature
that needs the network does not belong in Forma. New movement animations and
additional exercise seeds are especially useful.

## License

Copyright (C) 2026 The Forma Authors.

Forma is free software: you can redistribute it and/or modify it under the
terms of the GNU General Public License as published by the Free Software
Foundation, either version 3 of the License, or (at your option) any later
version.

See [LICENSE](LICENSE) for the full text.
