# A3 — Bulk-rename pattern language (one typed processor list with live preview)

- **Item:** A3 (auto-copy spec Part A, differentiator #3).
- **Status on main `cef63f8` (verified by direct read): OPEN.** Vision's
  renamer has no pattern tokens at all; the Python canonical script is
  prefix-only.
- **License verdict: REUSABLE-GATED (Aves, BSD-3-Clause) + IDEAS-ONLY
  (X-plore, proprietary).** The Aves pattern language is
  license-compatible in principle, gated on OSS-D2 + attribution. The
  X-plore template syntax is a behavioral spec from vendor docs — never
  paste, never decompile. **OSS-D2 gate: Vision has no license file on
  main; nothing may be copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Aves Libre**, `deckerst/aves`, default branch `develop`, head
  `a0a34d2c0761b966ae76c22fd912f8ce98ef4244`, v1.15.14 (5 Dec 2026),
  **BSD-3-Clause — reusable-gated.** Pattern A-1:
  `lib/model/naming_pattern.dart` — a `NamingProcessor` hierarchy with
  processors for Literal, Date (key `'date'`), Tags, MetadataField (key
  `'field'`), Name, Width (key `'width'`), Height (key `'height'`),
  Counter, and Hash. UI: a rename-entry page with a pattern text field,
  a width/height insert menu, and a live preview that applies the
  pattern to each entry with its index. CHANGELOG v1.14.0 (2026-02-14):
  "Collection: allow using width/height when bulk renaming". The `Hash`
  processor is the interesting one for Vision — a content-hash token
  makes renamed files self-verifying against the manifest. Attribution:
  copy the BSD-3-Clause `LICENSE` verbatim from `deckerst/aves@a0a34d2c`
  into `docs/third-party/aves-LICENSE` (record the exact copyright line
  from that file) + `THIRD_PARTY_LICENSES.md` entry. Only the `libre`
  flavor is fully open-source; the patterns cited are flavor-neutral
  code paths (Dart `lib/` + shared Kotlin).
- **X-plore**, Lonely Cat Games, proprietary — **behavioral spec only,
  never paste code.** Pattern X-1: vendor docs batch-rename page (read
  7 Dec 2026). Template language: `%name` (original name), `%date` /
  `%time` / `%YYYY` etc. (file timestamp), `%artist` / `%album` / `%title`
  (MP3 ID3 tags), `%[a-b]` character ranges from the original name
  (indexes from 0, either end negative = from the end, `b` optional),
  counter `%#` with start / width / step (`%0010,2#` = start 10, 4 digits,
  zero-padded, step 2; step may be negative). `/` in a template moves
  files into sub-folders relative to the source folder (created as
  needed — e.g. `%YYYY/%MM/%DD/%time` sorts photos into date folders).
  **JPG timestamps come from EXIF, not the file timestamp.** Name
  conflict → a number `(n)` in brackets is appended. Preview shows the
  new names on the first few files only; last parameters are remembered
  in history. Extension is copied unless set (not applied to folders).
  Whether batch rename requires X-plore's donation is unverified — the
  Play listing says "*** marked features are paid", the batch-rename doc
  does not mark it paid.

## Current state on main `cef63f8` (verified by direct read)

- No pattern-token code exists in `packages/rename_core/` or
  `app/lib/features/rename/` (no `NamingProcessor` / `naming_pattern`
  hits).
- `packages/rename_core/lib/src/manifest.dart` (`undoOrder`:113).
- `app/lib/features/rename/rename_screen.dart`.
- `native/vision-core/src/main/kotlin/com/visionengine/core/rename/`
  (rename dir).
- Canonical `rename_camera_prefixes.py` (prefix-only today — the pattern
  language is additive; do NOT rewrite the canonical script's existing
  behavior).

## Behavior to implement

ONE pattern language, not two. Aves gives the **typed-processor shape**
(a processor list with a live preview, not string munging); X-plore
gives the **template syntax and behaviors** (EXIF timestamp as the date
source for photos — not file mtime; `%[a-b]` char ranges; `%#` counter
with start/width/step; `/` sub-folder moves; `(n)` conflict suffix;
preview-before-execute on the first few files). Minimum viable scope:
`Literal`, `Date` (EXIF `DateTimeOriginal` for photos, file mtime
fallback), `Name`, `Counter`, `Hash` (content-hash token, self-verifying
against the manifest). `Width`/`Height` processors follow the Aves
shape when the metadata pipeline can supply dimensions. The Python
canonical script stays prefix-only unless Glenn extends it — the Dart
pattern language must not diverge from the canonical script on the
existing prefix behavior (reconciliation Package I / Dart `undoOrder`
port governs the ordering half).

## Target

- `packages/rename_core/lib/src/manifest.dart`
- `app/lib/features/rename/rename_screen.dart`
- `native/vision-core/src/main/kotlin/com/visionengine/core/rename/`
- Canonical `rename_camera_prefixes.py` (prefix-only; do not rewrite)

## Acceptance

- (a) Pattern applies deterministically to a file set with a live
  preview before execute.
- (b) `Date` for a photo reads EXIF, not mtime.
- (c) `Hash` token matches the manifest's stored hash after rename.
- (d) Counter start/width/step behave per the X-plore spec (`%0010,2#`
  = start 10, 4 digits, step 2).
- (e) Existing prefix renames are byte-identical in behavior to the
  canonical script.

## Verification

- `dart analyze` + `dart test` in `packages/rename_core`; Flutter gate
  in `app`; device check on B160V for the EXIF-date path.

## Sequence

- After reconciliation Package I (Dart `undoOrder` port) — the pattern
  language sits on top of dependency-ordered undo. Do NOT build the
  pattern language before undo ordering is correct, or patterns will
  rename in the wrong order. Note: PR #14 (rename ordering) has merged;
  verify the dependency-ordered undo landed there (main `cef63f8`)
  before building.

## What NOT to lift

- X-plore anything as code (proprietary; behavioral spec only).
- Any rewrite of the canonical Python script's existing prefix behavior.

## Sources

- Pass-2 report §2.1 (Aves A-1) and §2.5 (X-plore X-1); auto-copy spec
  A3; pass-1 report §2a (A-1).
- Aves `lib/model/naming_pattern.dart`,
  `lib/widgets/dialogs/entry_editors/rename_entry_set_page.dart`; X-plore
  vendor docs batch-rename page.
