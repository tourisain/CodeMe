# Changelog

## 1.3.0 — 2026-12-13

- Removed decorative lines, eyebrow labels, row indices, subtitles, S/M/L chips,
  close crosses and unnecessary footer/Done/Unfold buttons.
- Settings simplified to version, one line of copy and the developer email.
- Files sheet simplified; long-press a row to close a document.
- Folded code unfolds by tapping the code itself.
- Format now has a safe fallback for all 71 languages.
- Inspection adds HTML/XML tag balance, CSS semicolons, mixed indentation and
  extra blank lines.
- Find supports `/regex/` queries with group replacements in Replace All.
- Fold falls back to all top-level blocks when the cursor is outside one.

## 1.2.0 — 2026-12-11

- Multi-file workspace: up to 20 open documents, per-file undo/scroll and instant switching.
- Files sheet via the filename chevron; close buttons with unsaved-change confirmation.
- New Format dock icon: a double sparkle with a slender wand.
- Developer contact added to Settings → About: tourisain@163.com.

## 1.1.1 — 2026-12-11

- Removed the white outline around liquid-glass buttons; the stroke did not align
  with the rounded glass shape and left a visible line at the bottom.
- Removed the library's default highlight rim on buttons and switches as well.
- Buttons now rely only on the surface gradient, lens refraction and shadow.

## 1.1.0 — 2026-12-11

- 71-language registry with automatic filename/shebang/content detection.
- Line-number gutter and live line:column cursor display.
- New TextFieldState editor foundation with native undo/redo.
- Find & replace sheet with match highlighting, previous/next, replace and replace-all.
- Fold-at-cursor read-only preview with original line numbers and tap-to-unfold.
- Inspect & fix sheet: delimiter/whitespace/JSON checks plus safe auto-fix.
- Equal-size 1080 × 1350 PNG export, automatically paginated up to 120 pages,
  saved to Pictures/CodeMe via MediaStore (legacy permission on Android 8–9).
- Four-button glass dock and a unified glass Tools sheet.
- Formatting expanded to more brace languages and Less.
- Lint clean; signed release with pinned certificate.

## 1.0.0 — 2026-12-11

- First signed release (`versionCode` 1).
- Limestone-white, edge-to-edge Compose editor with Instrument Serif and JetBrains Mono.
- Liquid-glass Open / Format / Save dock, settings button and settings sheet.
- Syntax colouring, JSON/HTML/XML/CSS and brace formatters.
- SAF open/save with persistent permissions and save-as fallback.
- Unsaved-change guard, type-size setting, custom `CM` launcher icon.
- Automatic version bump, release signing and certificate pinning.
