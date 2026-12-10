# A6 — CV10-1: atomic EXIF writes (temp file + rename, verified by re-read)

- **Item:** A6 (auto-copy spec Part A, differentiator #6). Finding
  CV10-1: in-place EXIF edits write non-atomically.
- **Status on main `cef63f8` (verified by direct read): OPEN.**
  `saveAttributes()` is still bare in both `ExifOps.kt` twins.
- **License verdict: IDEAS-ONLY (exiv2 GPL-2.0-or-later) +
  PATTERN-ONLY (exif_kit MIT).** No code from either candidate is
  reproduced here. The exif_kit *shape* (cleaned copy + delete-on-failure)
  is a pattern reference.

## Source (behavioral spec only — no candidate code is reproduced here)

- **exiv2**, `Exiv2/exiv2`, main `95e9f03`, v0.28.9, **GPL-2.0-or-later**.
  Pattern X-2: the write path for a modified image renders the new file
  into an **in-memory buffer**, then swaps the buffer into the original
  file; a failure mid-transfer can leave a partial file. **Do NOT lift
  this as "atomic"** — it is one rung below temp-file + rename (and the
  in-memory buffer is only safe for small files; Vision must not hold a
  whole image in memory). The lesson is the failure mode: any
  render-then-swap write must have a failure path that never leaves a
  partial file.
- **exif_kit**, `AbdeldjalilChougui/exif_kit`, **MIT — pattern only, NOT
  the package.** Its sharing-preparation operation writes a cleaned
  **copy**, never touches the original, deletes the copy on failure, and
  returns a removed/changed report. That is the shape Vision's write
  path should follow.
- The atomic-write shape itself (temp sibling + flush + rename + re-read
  verify) is also the DF-1 / A17 shape — see `df1-atomic-dart-manifest-writes.md`.

## Current state on main `cef63f8` (verified by direct read)

- `app/android/app/src/main/kotlin/com/visionengine/ExifOps.kt:108`
  — bare `saveAttributes()` (Flutter shell).
- `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifOps.kt:109`
  — same shape, zero production callers (native twin).
- `writeAndVerify` at `ExifOps.kt:102` (Flutter shell) — verify-by-re-read
  exists; the write itself is still direct.
- PR #15 does NOT cover CV10-1.

## Behavior to implement

All EXIF mutations (including the A5 strip) must go through a
temp-file + rename wrapper in BOTH `ExifOps.kt` twins (lockstep):

1. Write the mutated image to a **temporary sibling file** (same
   directory, unique name — not a fixed `.tmp` name).
2. **Flush to disk** before the rename.
3. **Rename over the original** (atomic on the same filesystem).
4. On failure: **delete the temp**, leave the original untouched.
5. **Re-read the result** after the rename and verify the written tags
   are present (extend the existing `writeAndVerify` shape).
6. Never hold a whole image in memory for this (the exiv2 failure mode
   — a multi-megabyte JPEG in a buffer is a memory and partial-write
   risk).

## Target

- `app/android/app/src/main/kotlin/com/visionengine/ExifOps.kt:102,108`
- `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifOps.kt:109`
  (twin — lockstep)

## Acceptance

- (a) A killed process mid-write leaves either the original or the
  complete new file — never a partial file.
- (b) A failed write deletes the temp and leaves the original untouched.
- (c) The re-read after rename confirms the written tags.
- (d) Both twins behave identically.

## Verification

- Gradle gate (`:vision-android:testDebugUnitTest` +
  `:vision-app:testDebugUnitTest` — add a failure-injection test:
  kill the write between temp-write and rename; assert the original is
  intact and no temp remains).
- Device check on B160V.

## Sequence

- **Before A5** (the strip's copy must be written atomically). A6 first,
  A5 on top of it.

## What NOT to lift

- exiv2's render-then-swap as "atomic" (partial-file failure mode; in-
  memory buffer for whole images).
- exif_kit as a dependency (its write/strip are in-place via
  ExifInterface — same non-atomicity as Vision's own code).

## Sources

- Pass-2 report §2.9 (exiv2 X-2) and pass-2 correction C9 (render-then-
  swap, not temp-file + rename); auto-copy spec A6; CV/OCR/Drone v1.1
  delta (CV10-1).
