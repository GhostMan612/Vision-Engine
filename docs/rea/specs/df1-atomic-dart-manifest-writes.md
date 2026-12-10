# DF-1 — Atomic Dart manifest writes + write-before-execute (merges A17 + pass-3 §5)

- **Item:** DF-1 (auto-copy spec A17 + pass-3 gap §5). Finding: Dart
  manifest writes are direct/non-atomic/after execute.
- **Status on main `cef63f8` (verified by direct read): PARTIALLY DONE.**
  PR #54 ("fix(dart): P0 ISO 6709 parsing + atomic manifest writes",
  merged as `dfedc14`) implemented `writeTextAtomically` in
  `packages/rename_core/lib/src/atomic_io.dart` (temp sibling
  `<file>.tmp` + `writeAsStringSync(contents, flush: true)` + `renameSync`
  + cleanup in `finally`), and both Dart manifest writes now use it.
  **Still open: (1) the write-before-execute half** — the manifest is
  still written *after* `execute` (the native PR #16 shape writes the
  manifest *before* execute so a crash mid-run leaves a manifest);
  **(2) the unique-temp-name / exclusive-create / `IfChanged`
  refinements** from pass 3.
- **License verdict: REUSABLE-GATED (NxFs / nucleus_flutter_toolkit,
  MIT) + IDEAS-ONLY (LibreKAT, EUPL-1.2) + PATTERN-ONLY (exif_kit, MIT).**
  The NxFs atomic-write shape is license-compatible in principle, gated
  on OSS-D2 + attribution. The LibreKAT implementation is copyleft
  (EUPL-1.2) — ideas-only, never copied. **OSS-D2 gate: Vision has no
  license file on main; nothing may be copied in until Glenn decides
  OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **NxFs.writeAtomic**, `nucleus_flutter_toolkit`, **MIT, v0.4.0**
  (published 2026-10-01) — **reusable-gated.** Pattern: write to a
  **temp sibling** (`${file.path}.tmp`) → `writeAsBytes(flush: true)` →
  **rename** over the destination; plus a `writeBytesAtomicIfChanged`
  variant that **skips the write when the bytes are identical**.
  Attribution: copy the MIT `LICENSE` verbatim from
  `nucleus_flutter_toolkit` v0.4.0 into
  `docs/third-party/nucleus-flutter-toolkit-LICENSE` (record the exact
  copyright line from that file) + `THIRD_PARTY_LICENSES.md` entry.
- **LibreKAT / Ocideck `atomic_file.dart`**, **EUPL-1.2 (copyleft) —
  ideas-only, never copied.** Pattern (from the full 504-line production
  implementation read in pass 3): **unique random temp names** (not a
  fixed `.tmp` name), **`exclusive: true`** creation (fail if the temp
  already exists — never overwrite another writer's temp), **`flush:
  true`**, a **Windows delete-then-rename fallback** (Windows cannot
  rename over an existing file — delete first, then rename), a
  **temp-kept-as-recovery** shape (if the rename fails, keep the temp
  when the target is already gone), and **sync + retrying variants**.
  Documented ceilings: `F_FULLFSYNC` / directory-fsync limits. The
  takeaway is the *refinement list* (unique names, exclusive create,
  Windows fallback, temp-as-recovery) — not the code.
- **Aves** has **no `.tmp` pattern** (0 hits, verified in pass 3) — it
  uses sqflite transactions instead. Do not cite Aves for atomic file
  writes.
- **exif_kit**, **MIT — pattern only.** Its sharing-preparation
  operation writes a cleaned **copy**, never touches the original, and
  deletes the copy on failure. Same shape, different domain.

## Current state on main `cef63f8` (verified by direct read)

- `packages/rename_core/lib/src/atomic_io.dart` — `writeTextAtomically`
  (PR #54): temp sibling `<file>.tmp` + `writeAsStringSync(contents,
  flush: true)` + `renameSync` + cleanup in `finally`.
- Both Dart manifest writes now use `writeTextAtomically`:
  `app/lib/features/dcim/dcim_rename_service.dart:103-109` and
  `app/lib/features/rename/rename_screen.dart:79-81` (previously direct
  `writeAsStringSync` after `adapter.execute(plan)`).
- **Still open (1):** the manifest is still written *after* `execute`.
  The native PR #16 shape writes the manifest *before* execute so a
  crash mid-run leaves a manifest that undo can replay. The Dart side
  does not do this yet.
- **Still open (2):** the temp name is a fixed `<file>.tmp` (not a
  unique random name); no `exclusive: true` creation; no
  `IfChanged` (skip-when-identical) variant; no Windows
  delete-then-rename fallback; no temp-kept-as-recovery shape.

## Behavior to implement (remaining work)

1. **Write-before-execute** — write the manifest *before* `execute`
   (the native PR #16 shape), so a crash mid-run leaves a manifest
   that undo can replay. The manifest must record the *planned* renames
   with a status that distinguishes "planned, not yet executed" from
   "executed" — undo must not try to restore a rename that never
   happened.
2. **Unique temp names** — a random temp name per write (never a fixed
   `.tmp` name that two concurrent writers can collide on).
3. **Exclusive create** — fail if the temp already exists; never
   overwrite another writer's temp.
4. **`IfChanged` variant** — skip the write when the bytes are
   identical (the NxFs shape).
5. **Windows delete-then-rename fallback** — on Windows, delete the
   target first, then rename (Windows cannot rename over an existing
   file).
6. **Temp-kept-as-recovery** — if the rename fails, keep the temp when
   the target is already gone (the LibreKAT shape).

## Target

- `packages/rename_core/lib/src/atomic_io.dart` (`writeTextAtomically`
  — extend with unique names, exclusive create, `IfChanged`, Windows
  fallback, temp-as-recovery)
- `app/lib/features/dcim/dcim_rename_service.dart:103-109`
  (write-before-execute)
- `app/lib/features/rename/rename_screen.dart:79-81`
  (write-before-execute)

## Acceptance

- (a) The manifest is written before `execute` and undo can replay a
  crashed run.
- (b) Two concurrent manifest writes never collide on a temp name.
- (c) A write with identical bytes is skipped (`IfChanged`).
- (d) A failed write leaves either the old manifest or the complete new
  one — never a partial file, never a lost manifest.

## Verification

- `dart analyze` + `dart test` in `packages/rename_core` (add
  failure-injection tests: kill between temp-write and rename; assert
  the old manifest is intact and no temp remains; concurrent-write
  test with unique names).
- Flutter gate in `app`.
- Device check on B160V (crash mid-run, then undo).

## Sequence

- After PR #54 (merged) — this spec's remaining work builds on
  `writeTextAtomically`. The write-before-execute half is the priority;
  the refinements follow.

## What NOT to lift

- LibreKAT code (EUPL-1.2 copyleft — ideas-only, never copied).
- Aves as an atomic-write reference (0 `.tmp` hits — it uses sqflite
  transactions).
- NxFs code (reusable-gated — the *shape* is the takeaway, and only
  after OSS-D2 + attribution).

## Sources

- Pass-3 report §5 (DF-1); auto-copy spec A17; Dart/Flutter 10-pack
  audit (DF-1); PR #54 (the partial fix, merged as `dfedc14`).
