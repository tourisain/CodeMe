# CodeMe 1.3

A quiet, iOS 18–inspired code viewer, editor and image exporter for Android.
Limestone paper, iron ink, Instrument Serif, and real refracted-glass controls.

![CodeMe monogram](preview/icon-master.png)

- **Package:** `com.tourisain.codeme`
- **Stack:** Kotlin 2.4 + Jetpack Compose 1.13 + AGP 9.5
- **Android:** 8.0+ (minSdk 26, targetSdk 37)
- **Liquid glass:** [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), `io.github.kyant0:backdrop:2.0.2`

## What is new in 1.3.0

- **Quieter interface**: removed decorative hairlines, dividers, eyebrow labels,
  row indices, subtitles, close buttons and the S/M/L type-size chips.
- Settings is now a calm card with the version, one line about the app and
  `tourisain@163.com`; tap outside to close.
- Files sheet has no close crosses or footer button: tap a file to switch,
  long-press a file to close it (with a discard confirmation for unsaved work).
- Folding no longer shows an extra UNFOLD button — tap the folded code to edit.
- **Stronger formatting**: every one of the 71 languages now receives a safe
  whitespace/composition pass; JSON/HTML/CSS and brace languages still get
  structural formatting.
- **Stronger inspection**: HTML/XML unclosed-tag checks, CSS missing-semicolon
  checks, mixed-indentation and extra-blank-line checks.
- **Stronger search**: wrap a query in `/slashes/` to search/replace with a
  case-insensitive regular expression (`$1` group references work in Replace All).
- **Stronger folding**: folds the block under the cursor, or every top-level
  block when the cursor is not inside one.

## What is new in 1.2.0

- **Multiple open files**: tap the filename chevron to switch between up to 20
  documents. Each file keeps its own text, undo history and scroll position.
- Dirty files can be closed from the same sheet, with a discard confirmation.
- **New Format icon**: a refined double-sparkle and wand mark replaces the old
  diagonal-plus-symbols glyph.
- Settings → About now lists the developer contact: `tourisain@163.com`.

## What is new in 1.1.1

- Removed the mismatched stroke and default glass rim from every button.
- Glass buttons are now borderless: surface gradient, refraction and shadow only.

## What is new in 1.1

- **71 programming languages** with automatic extension/shebang/content detection
- **Line numbers** and live **line:column** cursor position
- Native Compose **undo / redo** with a shared history
- **Find & replace** with highlighted matches, previous/next, replace and replace-all
- **Fold at cursor**: a read-only folded view with original line numbers; tap to unfold
- **Inspect & fix**: bracket/whitespace/JSON checks and a safe auto-fix
- **Code image export**: equal 1080 × 1350 PNG pages, split automatically for long code
- Faster editor foundation: `TextFieldState`, background file I/O, incremental dirty state

## The app

- Full-screen editor with line-number gutter and syntax colouring
- Open and save through Android's document picker, with write-back to writable documents
- Formatting for JSON, HTML/XML, CSS/SCSS/Less and 20+ brace languages
- A four-button glass dock: **Open**, **Format**, **Save**, **Tools**
- Tap the filename chevron to switch among up to 20 open documents
- Tools sheet: undo, redo, find, inspect, fold, export images, detect language
- Glass settings sheet: version, about and developer contact
- Unsaved-change guard before opening another file
- No drawer, tabs, footer, onboarding, account, ads, analytics or network permission

The top bar still carries only the **CodeMe** wordmark at the far left and the glass
settings button at the far right. There is no app icon or Chinese label in the bar.

## Languages

The automatic detector covers 71 languages, including:

Kotlin, Java, JavaScript, TypeScript, Python, C, C++, C#, Go, Rust, Swift,
Objective-C, PHP, Ruby, Perl, Lua, R, MATLAB, Julia, Scala, Groovy, Dart,
Haskell, Elixir, Erlang, Clojure, Lisp, Scheme, OCaml, F#, Pascal, Visual Basic,
PowerShell, Batch, Shell, SQL, HTML, XML, CSS, SCSS, Less, JSON, YAML, TOML, INI,
Markdown, Dockerfile, Makefile, CMake, Gradle, Nginx, Apache, Protobuf, GraphQL,
Solidity, Verilog, VHDL, Assembly, Fortran, COBOL, Ada, Prolog, Crystal, Nim, Zig,
LaTeX, Racket, Elm, Terraform and Apex.

Detection uses the filename first; unknown or unfamiliar files fall back to a
content matcher (shebangs, imports, keywords, comment styles). **Tools → Detect
language** re-runs the matcher on the current buffer.

## Multiple files

- **Open** adds a document to the current workspace instead of replacing it.
- Tap the file icon beside the filename to open the **Files** sheet.
- The sheet shows every open file, its language and an unsaved dot.
- Each file remembers its own undo/redo history, cursor, scroll position and fold state.
- Long-press a file in the **Files** sheet to close it; dirty files ask before
  discarding. The last file cannot be closed.
- Limit: 20 open documents.

## Export images

- **Tools → Export images**
- Every page is exactly **1080 × 1350 px**, limestone background, black CM wordmark,
  file name, language, code line numbers and page number.
- Long code is split at line boundaries; all images have equal dimensions.
- Modern Android writes to **Pictures/CodeMe** through MediaStore. Android 8–9 asks
  for the legacy storage permission once.
- Limits: 3000 lines / 120 pages.

## Build and release

```bash
./release.sh --no-bump     # build current version.properties
./release.sh               # bump patch + versionCode, build, sign, verify
./release.sh --minor       # bump minor
./release.sh --major       # bump major
```

On shared storage (this workspace is on `/sdcard`, where execute bits are
dropped), run it as `bash release.sh`. The script finds the installed Gradle
even when `./gradlew` is not executable.

Every release:

1. increments `versionCode` monotonically and `versionName` semantically;
2. builds a release APK with the pinned keystore;
3. checks 4-byte ZIP alignment;
4. runs `apksigner verify --verbose --print-certs`;
5. refuses to ship if the signer no longer matches `signing/cert.sha256`;
6. writes the APK, verification log, badging and SHA-256 to `dist/` and
   `/sdcard/Download/DSH-Go/`.

The current release is **1.3.0 (versionCode 5)**.

## Signing

- Keystore: `signing/codeme-release.jks`
- Alias: `codeme`
- RSA 4096, validity 10,000 days
- Certificate SHA-256:
  `7c3675de8569c597cfc019fee4e8638831c5e90fce90c55f7b6e97e8247f7697`
- APK signatures: v2 + v3 (v1 is not needed above Android 7.0)

**Keep `signing/codeme-release.jks` and `keystore.properties` together and
private.** Future CodeMe builds must use the same key to install over this one.

## Notes

- `local.properties` points at `/root/android-sdk` for this machine.
- `./gradlew` prefers an installed Gradle 9.9.3; otherwise it uses the wrapper.
- The ARM environment's SDK `zipalign`/`aapt2` binaries are x86, so release uses a
  Python alignment check and the ARM `aapt2` fallback.
- Fold is a read-only preview: the document is not altered, and tapping the view
  or the UNFOLD button returns to editing.
- This build was **not installed or run on a device**, per request. It was built,
  linted, aligned, signed, signature-verified and package-inspected.

## 开源许可

本项目**源代码**采用 [PolyForm Noncommercial License 1.0.0](LICENSE)（该许可属于「源码可用」许可，并非 OSI 定义的开源许可）：

- 可以自由学习、研究、修改、二次开发和再分发；
- **仅限非商业用途**；任何商业使用都必须事先取得作者的书面许可；
- 再分发或发布修改版本时，须保留本许可证及原有的版权与署名声明。

如需商业授权，请联系作者：tourisain <tourisain@163.com>。

Copyright © 2026 tourisain

注意：

- 本仓库不包含发布签名密钥（`*.jks`、`keystore.properties`、`local.properties`）与构建产物，自行构建请使用自己的签名配置。
- 第三方组件、字体、素材仍遵循其原有许可证，详见正文中的第三方声明 / 许可与署名或仓库内的许可文件。
- 特别注意：`third_party/p7zip/` 以及由它构建的 `app/src/main/jniLibs/libp7zip.so` 等属于第三方代码，遵循 GNU LGPL 2.1 / GPL 2.0 及 unRAR 许可限制，**不受本项目的非商业许可覆盖**；再分发时须同时遵守其原有许可并提供对应源码。

