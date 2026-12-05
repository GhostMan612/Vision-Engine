# BP-02 — Metadata viewer (read-only first)

> Phase 2. Viewer ships BEFORE any edit op. Honesty over completeness.
>
> **Native-only per ADR-003 (2026-12-04, main `e5f25db`):** this
> slice was written for the Flutter stack (Dart `metadata_core` +
> Dart adapter + Flutter Viewer UI). The as-built is native-only:
> the Dart `exif` package was never adopted (single native
> extraction path, ExifInterface 1.4.1); the Viewer UI was NOT built
> in Flutter — it moved to native MP7 (PR #10, merged 2026-11-19).
> The scope below is the 2026-09-15 plan, preserved as the record;
> the implementation is MP4 (extraction) + MP5 (thumbnails) + MP7
> (Viewer) in `native/`.

## Objective
Read-only grid → detail viewer for device-camera photos/videos with provenance per field.

## Scope
- `packages/metadata_core`: `PhotoMeta` (datetimeOriginal, gps, orientation, make/model, exposure, width/height raw+corrected, size, mime), `VideoMeta` (durationMs, width/height, rotation, creationTime, location, codec), `Provenance {exif, container, filesystem, unknown}`, JSON fixture codec.
- Adapter — as built natively (ADR-003): `Extractor.kt` in
  `native/vision-android` (ExifInterface 1.4.1 + MediaMetadataRetriever
  bridge); the Dart adapter line below (`app/lib/adapters/metadata_adapter.dart`,
  photo via `exif` pkg → native `ExifInterface` fallback) was never
  built — the `exif` package was not adopted.
- Viewer UI — as built natively as MP7 (PR #10, merged 2026-11-19):
  Compose grid → detail; orientation-corrected dims with raw-tag
  badge; missing = `—`; provenance chip per row; GPS row → "Strip…"
  button disabled as Phase 3 (never edits inline). The Flutter
  Viewer UI line below was not built.
- Fixtures: synthetic EXIF dump JSON + fake video meta JSON (no real media committed).

## Non-scope
No edits, no share, no slideshow. No `ffmpeg_kit` (not needed for viewing).

## Verification (G2)
Fixture renders match expected JSON; no invented values; analyzer zero + host tests green; Moto G smoke on operator shots (pasted evidence, files never committed).

## Reference lineage
Tagger Forge read-path + `probeStreams` verify pattern; Atlas provenance-travels + unknown>invented; Recovery offline-first (viewer works airplane-mode).
