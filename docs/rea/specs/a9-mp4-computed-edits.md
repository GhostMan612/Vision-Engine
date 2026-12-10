# A9 — MP4 metadata edits as computed (offset, bytes) pairs

- **Item:** A9 (auto-copy spec Part A, differentiator #9). Follow-up
  design item — do not build it until the metadata pipeline (A11) is in
  place.
- **Status on main `cef63f8` (verified by direct read): OPEN.**
- **License verdict: REUSABLE-GATED (Aves, BSD-3-Clause).** The pattern
  is license-compatible in principle, gated on OSS-D2 + attribution.
  **OSS-D2 gate: Vision has no license file on main; nothing may be
  copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Aves Libre**, `deckerst/aves`, `develop` head `a0a34d2c`, v1.15.14,
  **BSD-3-Clause — reusable-gated.** Pattern A-2: `lib/model/media/video/
  video_edit.dart` — an edit language where each `VideoMetadataField`
  (title, artist, date, location, description, duration) **computes**
  its own edit as an (offset, bytes) pair and returns a list of edits;
  `save` applies them with `randomAccessFile` writes at the computed
  offsets. CHANGELOG v1.14.0 (2026-02-14): "Metadata: allow editing
  dates and locations of videos". Note: Aves's MP4 metadata editing is
  itself new (v1.14.0) and the `video_edit.dart` shape was confirmed only
  by tree listing + CHANGELOG — the exact offset computation was not
  read in pass 2. Attribution: copy the BSD-3-Clause `LICENSE` verbatim
  from `deckerst/aves@a0a34d2c` into `docs/third-party/aves-LICENSE`
  (record the exact copyright line from that file) +
  `THIRD_PARTY_LICENSES.md` entry.

## Current state on main `cef63f8` (verified by direct read)

- No computed-edit code exists in `app/lib/features/slideshow/` or
  `packages/rename_core/`.
- `app/lib/features/slideshow/slideshow_service.dart` (slideshow/MP4
  export; the A7/A8 fixes are in this file).
- The metadata pipeline (A11) does not exist yet — A9 waits on it.

## Behavior to implement

Represent every MP4 metadata edit as a **computed (offset, bytes)
pair**: each field (title, artist, date, location, description,
duration) knows how to compute its own edit from the file's own box
structure; the save applies the edits as random-access writes at the
computed offsets. Never rewrite the whole file for a metadata edit.
Fields that do not fit in their existing box must grow the box or be
rejected — never silently truncate. The date field reads EXIF
`DateTimeOriginal` for photos (same rule as A3).

## Target

- `app/lib/features/slideshow/slideshow_service.dart`
- `packages/rename_core/` (the computed-edit shape, if the edit language
  belongs in the shared core)

## Acceptance

- (a) Editing a video's title/date/location changes only the computed
  bytes; the rest of the file is byte-identical.
- (b) An edit that does not fit its box is rejected, never truncated.
- (c) The edited file still plays (device check).

## Verification

- Flutter gate in `app`; `dart analyze` + `dart test` in
  `packages/rename_core`; device check on B160V (play the edited file).

## Sequence

- **After A11** (the metadata pipeline) — A9 needs the metadata stack
  to exist before it can compute edits. Do not build A9 first.

## What NOT to lift

- Aves code (reusable-gated — the *shape* is the takeaway, and only
  after OSS-D2 + attribution).

## Sources

- Pass-2 report §2.1 (Aves A-2); auto-copy spec A9.
