# Forma — shared project context

Last updated: 2026-12-21

This file is the shared starting point for anyone (human or agent) working on
Forma. Read it before changing the app, then verify details against the code.

## What this is

Forma is a free, offline-first Android fitness app built with Kotlin and Jetpack
Compose. It generates a four-week plan from an eight-step interview and guides
workouts with custom 2D vector motion.

## Non-negotiables

- **Offline only.** Debug and release builds must not request `INTERNET`.
- **No accounts, cloud sync, analytics, ads, or remote config in the app.**
- No food database, barcode scanning, camera, Wear OS, Health Connect, widgets,
  or notifications unless the product direction explicitly changes.
- User data stays on the phone; backups leave only through the system picker.

## Current state

- Default branch: `main`.
- Current commit: `699d22c` — "Strip AI telltales from copy and styling,
  refresh screenshots".
- Feature branch `fix/privacy-and-log-integrity` points at the same commit.
- Release `v1.0.0` is published with an installable, debug-signed APK:
  `forma-1.0.0.apk` (SHA-256
  `56a566b40aaded5bbf9131ef9ded431bdcfc1854c8d741bad574d5499241ca08`).
- Verification baseline: 210 tests passing, 46 Roborazzi screenshots, 14
  advisory lint warnings and no lint errors, no `INTERNET` permission in debug
  or release.
- Local deliverables: `/home/neo33/Downloads/forma-fixed/app-debug.apk` and
  `/home/neo33/Downloads/forma-fixed/screenshots/`.

## Build and verify

```bash
ANDROID_HOME=/home/neo33/Android/Sdk ./gradlew \
  testDebugUnitTest lintDebug assembleDebug assembleRelease \
  recordRoborazziDebug --console=plain
```

- Screenshots: `app/build/outputs/roborazzi/`
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk`
- Check permissions:
  `aapt2 dump permissions <apk>` (must not contain `android.permission.INTERNET`).

CI runs on pushes to `main` and pull requests: tests, screenshots, debug APK,
release APK, and the network-permission guard. It uploads workflow artifacts but
does not publish a GitHub release.

## Open notes

- **Account status (owner, 2026-12-21): the owner is working on getting an
  account created.** This is assumed to be a Google Play developer / Play
  Console account for publishing Forma. Do not assume it exists or that
  credentials are available; verify before planning a store listing or upload.
  The app itself still has no account system.
- **Release signing:** the repository has no signing keystore. Local release
  builds are unsigned; the `v1.0.0` release asset is the debug-signed APK. Decide
  on a Play App Signing / upload-key strategy before publishing.
- **Design direction:** the 2026-12 de-slop pass removed all-caps display
  slogans, pull-quotes, fake editorial metadata, dock numerals, and the figure
  halo. Keep headings sentence-case and calm; do not reintroduce those tells.
- README screenshots under `docs/screenshots/` are refreshed from the current
  screenshot suite.

## Repository

- Remote: <https://github.com/SherlockCode221B/forma>
- Release: <https://github.com/SherlockCode221B/forma/releases/tag/v1.0.0>
