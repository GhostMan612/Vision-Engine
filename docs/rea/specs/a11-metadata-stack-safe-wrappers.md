# A11 — Metadata stack: metadata-extractor + Safe* wrappers for untrusted files

- **Item:** A11 (auto-copy spec Part A, differentiator #11).
- **Status on main `cef63f8` (verified by direct read): OPEN.** No
  metadata-extractor dependency exists in any `build.gradle.kts`.
- **License verdict: REUSABLE-GATED (Aves, BSD-3-Clause).** The pattern
  is license-compatible in principle, gated on OSS-D2 + attribution.
  **OSS-D2 gate: Vision has no license file on main; nothing may be
  copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Aves Libre**, `deckerst/aves`, `develop` head `a0a34d2c`, v1.15.14,
  **BSD-3-Clause — reusable-gated.** Pattern A-4: `pubspec.yaml` pins
  `metadata_extractor: ^3.0.0` — a Java/Kotlin library that reads EXIF /
  IPTC / XMP / ICC / JFIF / EXIF-thumbnail metadata, with its own
  pluggable error handler. Aves's error handler lives in
  `android/app/src/main/kotlin/deckers/aves/MainActivity.kt:40-54`:
  `metadataExtractorErrorHandler` — a *safe wrapper* pattern:
  `SafeContentResolver`, `SafeExifInterface` (returns null, never
  throws), `SafeMediaExtractor`, `SafeMediaMetadataRetriever` — every
  metadata read through the wrapper returns null on failure instead of
  throwing, so a corrupt or hostile file can never crash the app.
  Attribution: copy the BSD-3-Clause `LICENSE` verbatim from
  `deckerst/aves@a0a34d2c` into `docs/third-party/aves-LICENSE` (record
  the exact copyright line from that file) +
  `THIRD_PARTY_LICENSES.md` entry. The metadata-extractor library
  itself is Apache-2.0 (drewnoakes/metadata-extractor) — its own
  license entry is required in `THIRD_PARTY_LICENSES.md` if adopted.

## Current state on main `cef63f8` (verified by direct read)

- No `metadata-extractor` in any `build.gradle.kts` (verified by direct
  grep).
- `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifOps.kt`
  (the native twin; `writeAndVerify` at :102, bare `saveAttributes()`
  at :109).
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`
  (the rename pipeline that reads metadata).

## Behavior to implement

1. Add the metadata-extractor library as a dependency (Apache-2.0 —
  own license entry required).
2. Wrap every metadata read in a **Safe* wrapper** (the Aves shape):
   every read returns null on failure, never throws — a corrupt or
   hostile file can never crash the app or abort a batch.
3. Route all metadata reads (EXIF, IPTC, XMP, ICC, JFIF, thumbnail)
   through the wrappers; no direct `ExifInterface` / `MediaMetadataRetriever`
   call outside them.
4. The wrappers must not swallow the *reason* — log the failure with
   the file's identity so a batch report can name which file failed and
   why.

## Target

- `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifOps.kt`
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`
- `native/*/build.gradle.kts` (the metadata-extractor dependency)

## Acceptance

- (a) A corrupt JPEG (truncated EXIF, hostile XMP) returns null from
  every metadata read and never throws.
- (b) A batch containing a corrupt file completes the remaining files
  and reports the failure by name.
- (c) No direct metadata-reader call exists outside the Safe* wrappers.

## Verification

- Gradle gate (`:vision-android:testDebugUnitTest` +
  `:vision-app:testDebugUnitTest` — add corrupt-fixture tests: truncated
  EXIF, hostile XMP, truncated JPEG).
- Device check on B160V.

## Sequence

- After A6 (atomic writes) — the metadata stack reads through the
  wrappers; the writes go through the atomic wrapper. A9 (computed MP4
  edits) waits on this item.

## What NOT to lift

- Aves code (reusable-gated — the *shape* is the takeaway, and only
  after OSS-D2 + attribution).

## Sources

- Pass-2 report §2.1 (Aves A-4); auto-copy spec A11; pass-1 report §2a
  (A-4).
