# Forma

**Train with intention. Own your data. Pay nothing.**

Forma is a free, open-source, offline-first Android fitness app. It builds a
tailored plan from a short first-launch interview, then guides every session
with custom 2D vector motion — no accounts, no ads, no analytics, and no
network permission in the release app.

## Status

Foundation. The repository currently contains the Android project skeleton and
CI pipeline. The welcome flow, plan engine, and motion rig are being built in
public.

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
  expressive type, disciplined grids, and motion with intent.

## Tech stack

- Kotlin + Jetpack Compose + Material 3
- AGP 9.5 · Gradle 9.6 · JDK 17 · compileSdk 37.2 · minSdk 26
- MVVM / unidirectional data flow
- Room, DataStore, WorkManager, Navigation 3
- Custom Compose Canvas motion rig
- Roborazzi screenshot tests (CI-rendered, no device required)

## Building

The project is built entirely in GitHub Actions, so no local Android SDK is
required. If you have a local toolchain:

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

CI runs unit tests and builds a debug APK on every push and pull request. The
APK is available as a workflow artifact.

## Contributing

Issues and pull requests are welcome. Keep changes offline-first: any feature
that needs the network does not belong in Forma.

## License

Copyright (C) 2026 The Forma Authors.

Forma is free software: you can redistribute it and/or modify it under the
terms of the GNU General Public License as published by the Free Software
Foundation, either version 3 of the License, or (at your option) any later
version.

See [LICENSE](LICENSE) for the full text.
