# CodeMe

> A quiet, iOS 18–inspired code viewer, editor and image exporter for Android.

![CodeMe banner](docs/banner.png)

[![License](https://img.shields.io/badge/license-CC%20BY--NC--SA%204.0-111111)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/tourisain/CodeMe?color=111111)](https://github.com/tourisain/CodeMe/releases/latest)
![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84)
![Language](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)

[Download APK](https://github.com/tourisain/CodeMe/releases/latest) · [Changelog](CHANGELOG.md) · [Issues](https://github.com/tourisain/CodeMe/issues) · [Contributing](CONTRIBUTING.md)

## Overview

CodeMe is a quiet, iOS 18–inspired code viewer, editor and image exporter for Android, built with Kotlin and Jetpack Compose. Limestone paper, iron ink, Instrument Serif, and real refracted-glass controls from [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass).

- **Package:** `com.tourisain.codeme`
- **Version:** 1.3.0 (versionCode 5)
- **Android:** 8.0+ (minSdk 26, targetSdk 37)
- **Stack:** Kotlin 2.4 + Jetpack Compose 1.13 + AGP 9.5

## Features

- **71 programming languages** with automatic extension / shebang / content detection.
- Full-screen editor with line-number gutter, live **line:column** position and syntax colouring.
- Native Compose **undo / redo** with a shared history, and **find & replace** with highlighted matches (supports `/regex/` queries and `$1` group references in Replace All).
- **Formatting** for JSON, HTML/XML, CSS/SCSS/Less and 20+ brace languages, plus a safe whitespace pass for every supported language.
- **Inspect & fix**: bracket balance, HTML/XML tag pair checks, CSS missing semicolons, mixed indentation, extra blank lines and JSON checks with safe auto-fix.
- **Fold at cursor** into a read-only folded view; tap the folded code to return to editing.
- **Multiple open files**: up to 20 documents, each with its own text, undo history, cursor, scroll position and fold state.
- **Code image export**: equal 1080 × 1350 PNG pages, split at line boundaries for long code (up to 3000 lines / 120 pages).
- Open and save through Android's document picker, with write-back to writable documents.
- No drawer, tabs, footer, onboarding, account, ads, analytics or network permission.

## Preview

![CodeMe UI mockup](docs/ui-mock.png)

> Design mockup of the CodeMe interface; the running app may differ slightly.

## Download

The latest APK is published on [GitHub Releases](https://github.com/tourisain/CodeMe/releases/latest):

- `CodeMe-1.3.0.apk` ([download](https://github.com/tourisain/CodeMe/releases/download/v1.3.0/CodeMe-1.3.0.apk))
- SHA-256:

```text
4dad24fb502b689a5d30da8553cd807403daae28a3e868443bf1eac03d7202bf  CodeMe-1.3.0.apk
```

```bash
adb install -r CodeMe-1.3.0.apk
```

On Android 8–9, exporting images asks for the legacy storage permission once; Android 10+ writes to `Pictures/CodeMe` through MediaStore.

## Build and release

Requirements: JDK 21, Android SDK (platform 37.2 / build-tools 37.0.0), Gradle 9.9.3. Create `local.properties` (not committed):

```properties
sdk.dir=/path/to/Android/Sdk
```

```bash
bash gradlew :app:assembleDebug     # debug build
./release.sh --no-bump              # build the current version.properties
./release.sh                        # bump patch + versionCode, build, sign, verify
./release.sh --minor                # bump minor
./release.sh --major                # bump major
```

`gradlew` prefers an installed Gradle 9.9.3 and falls back to the wrapper jar. Release builds require your own signing key at `signing/codeme-release.jks` with matching `keystore.properties` (both ignored by git); the script verifies the signer against `signing/cert.sha256`. **No release signing key is included in this repository.**

## Project structure

```text
app/src/main/kotlin/com/tourisain/codeme/
  MainActivity.kt           edge-to-edge entry point
  editor/                   language detection, syntax highlighting, formatting,
                            inspection, folding, find & replace, undo history
  ui/                       editor screen, glass dock, files / tools / settings sheets
  util/                     file I/O and helpers
app/src/main/res/font/      Instrument Serif, JetBrains Mono
app/src/main/assets/        bundled third-party license texts
docs/                       banner, icon and design previews
release.sh                  version bump + build + sign + verify + archive
tools/                      version bump and ZIP alignment helpers
version.properties          current release version
```

## Tech stack

- Kotlin 2.4, Jetpack Compose 1.13 (foundation / ui / animation, no Material components)
- `io.github.kyant0:backdrop:2.0.2`, `io.github.kyant0:shapes:1.2.1` (Apache-2.0)
- AndroidX Core / Activity Compose

## Permissions and privacy

| Permission | Purpose |
| --- | --- |
| `WRITE_EXTERNAL_STORAGE` (maxSdkVersion 28) | Saving exported PNG pages to `Pictures/CodeMe` on Android 8–9 |

- No network permission, no analytics, no accounts, no ads.
- Files stay on the device and are only accessed through Android's document picker.
- `allowBackup=true` lets Android include the app's private data in system backups if the user enables backup.

## Third-party notices

- [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), Apache License 2.0
- Instrument Serif and JetBrains Mono, SIL Open Font License 1.1
- AndroidX / Jetpack Compose, Apache License 2.0

See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for full details.

## License

The source code in this repository is licensed under the [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International (CC BY-NC-SA 4.0)](LICENSE):

- **Attribution** — give appropriate credit to tourisain, provide a link to the license, and indicate if changes were made;
- **NonCommercial** — you may not use the material for commercial purposes; commercial use requires prior written permission from the author;
- **ShareAlike** — adaptations must be distributed under the same CC BY-NC-SA 4.0 license.

This is not an OSI-approved software license.

For commercial licensing, contact tourisain <tourisain@163.com>.

Copyright © 2026 tourisain

This repository does not contain release signing keys (`*.jks`, `keystore.properties`, `local.properties`) or build artifacts; APKs are provided only through Releases. Third-party components and fonts keep their own licenses.
## Contributing

Bug reports and pull requests are welcome via [Issues](https://github.com/tourisain/CodeMe/issues). Please read [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) first. Report security issues privately as described in [SECURITY.md](SECURITY.md).

## Contact

- Author: tourisain
- Email: tourisain@163.com
