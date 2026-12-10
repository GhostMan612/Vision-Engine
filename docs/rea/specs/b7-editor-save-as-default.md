# B7 — Editor: Save As by default, Overwrite Original explicit

- **Item:** B7 (auto-copy spec Part B, GUI/UX #7).
- **Status on main `cef63f8` (verified by direct read): OPEN.**
- **License verdict: IDEAS-ONLY (Fossify, GPL-3.0-only).**
  Clean-room behavioral spec, never paste source.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Fossify Gallery**, `FossifyOrg/Gallery`, `main` head `18e69d63`,
  v1.14.3, **GPL-3.0-only**. Pattern F-4: the built-in editor's
  **copy-before-edit** shape — the editor works on a **copy** of the
  image, never the original, and saving is **Save As by default** with
  **Overwrite Original as an explicit, separate action**. The design
  point: the original is never destroyed by an edit the user did not
  explicitly approve as destructive.

## Current state on main `cef63f8` (verified by direct read)

- `app/lib/features/manip/manip_screen.dart` (the editor screen).
- `app/lib/adapters/manip_adapter.dart` (the editor adapter).
- `app/android/app/src/main/kotlin/com/visionengine/ExifOps.kt`
  (the EXIF operations the editor uses).

## Behavior to implement

The editor must work on a **copy** of the image, never the original.
Saving defaults to **Save As** (a new file, named by the user or by
the pattern language from A3). **Overwrite Original** is a separate,
explicit action the user must choose — never the default, never
silent. An edit that fails mid-save must leave the original untouched
(the A6 atomic-write rule applies to the editor's save path too).

## Target

- `app/lib/features/manip/manip_screen.dart`
- `app/lib/adapters/manip_adapter.dart`

## Acceptance

- (a) Editing never mutates the original file unless the user explicitly
  chose Overwrite Original.
- (b) Save defaults to Save As.
- (c) A failed save leaves the original untouched.

## Verification

- Flutter gate in `app` (`flutter test` — add an editor test: edit,
  save, assert the original is byte-identical).
- Device check on B160V.

## Sequence

- After A6 (atomic EXIF writes) — the editor's save path must be atomic.

## What NOT to lift

- Fossify code (GPL — ideas-only).

## Sources

- Pass-2 report §2.2 (Fossify F-4); auto-copy spec B7.
