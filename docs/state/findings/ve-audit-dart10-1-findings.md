# Vision-Engine Dart / Flutter 10-Pack audit — 2026-12-05

**Head:** main `53fc14c` ("perf(py): report-only benchmarks for build_plan and manifest hashing (PERF-3) (#33)")
**Lens:** Dart & Flutter Master Handbook notes,
`~/workspace/research_notes/dart-flutter-master-handbook-notes.md`
(1,134 lines, rewritten in place 357 → 1,134 lines, 2026-12-05; 29 pp, Producer
pypdf only, no date/version/metadata). 10-pack expansion of the Dart/Flutter
4-pack: Packs 1–3 reproduced verbatim (UI/Layouts/Screens, 6 pp;
CustomPainter/Audio/GLSL, 4 pp; State/Isolates/Native, 4 pp — which is why this
book is 29 pp instead of 21); Packs 4–9 NEW; Pack 10 revised gallery/decoder
(the 4-pack's 18-widget gallery and T1–T3 templates are NOT reprinted —
retained in notes §28, still valid).
**Method:** read-only. Worktree `~/workspace/ve-audit-dart10-1` (detached at
`53fc14c`). Nothing cloned, fetched, edited, committed, or pushed. Worktree
verified clean at the end (`git status --porcelain` empty). Every claim
verified by reading the file at head or by grep. No Dart/Flutter/Gradle
toolchain exists on this VM — verification is code-reading and grep only; the
laptop Flutter/Gradle gates apply to any fix PR.
**Open PRs at audit time (verified live with `gh pr view` / `gh pr diff` at the
start and end of the audit):** #14 (Flutter rename integrity), #15 (Flutter
slideshow/manip safety) — both OPEN, MERGEABLE, CLEAN at audit end (the
coordinator rebased them); #16 (native rename safety) — OPEN, CONFLICTING,
DIRTY; #26 fix(dart) MCP-1, #27 fix(dart) FF10-1, #28 fix(dart) MCP-3 Dart,
#29 feat(native) PERF-2, #30 perf(viewer) PERF-4, #32 perf(renamer) PERF-5 —
all OPEN, MERGEABLE, CLEAN (the #29/#30 `build` checks pass, 15 s each);
#34 (Dart/Flutter 10-pack handbook docs, head `24d3b09`) — OPEN, MERGEABLE,
UNSTABLE (CI fail 10 s, run 47485549846 — manifest-check pattern,
coordinator's queue; do NOT touch it). Main stayed `53fc14c` through the
audit; no PR merged mid-audit. Recently merged, not re-audited: #23 MCP-2
Python (`ffd4000`), #24 MCP-3 Python (`2057fd6`), #25 Sensors handbook
(`4911d1a`), #31 Graphics 10-pack (`3457fa5`), #33 PERF-3 Python benchmarks
(`53fc14c`, report-only, pytest-benchmark importorskip).
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 3 MINOR new.** The new packs
bite hardest on the two things the Flutter shell actually does with files and
pixels: Pack 7's crash-safe-write rule names a real hole in the Dart manifest
writes (DF-1 — the R-M2 twin the Dec-4 audit filed native-only), and Packs
3/5's isolate rule names real UI-isolate decode work the audits had never
filed (DF-2, DF-3). Everything else is verified N/A, sound, or a migration
decision. The book's unsourced ranges ("80 ms" Skia stutters, "95%"
ResizeImage saving, "700+ MB" grid figure — the last checks arithmetically,
36 MB × 20 = 720 MB) are cited nowhere as facts about this repo.

## Baseline facts (grep evidence — read before the findings)

- **Zero-hit packs (whole tree, excluding `.git`):** `CustomPainter` 0,
  `CustomPaint` 0, `FragmentShader` 0, `FragmentProgram` 0, `BackdropFilter`
  0, `ImageFilter` 0 (`app/lib` + `packages/`); `Isolate.run` 0,
  `Isolate.spawn` 0, `compute(` 0; `sealed class` 0 (`app/lib` +
  `packages/`); `go_router` 0, `GoRouter` 0, `Navigator.` 0, `MaterialApp.router`
  0; `drift` 0, `sqflite` 0, `flutter_secure_storage` 0, `pigeon` 0,
  `dart:ffi` 0, `DynamicLibrary` 0; `addTimingsCallback` 0, `Timeline` 0,
  `dart:developer` 0, `developer.log` 0; `traceAction` 0, `Paparazzi` 0,
  `Roborazzi` 0, `matchesGoldenFile` 0 (`app/` + `packages/`);
  `cacheWidth` 0, `ResizeImage` 0, `imageCache` 0 (`app/lib`);
  `MediaQuery.of` 0, `MediaQuery.sizeOf` 0, `LayoutBuilder` 0,
  `SelectionArea` 0, `CallbackShortcuts` 0; `Opacity` 0, `saveLayer` 0;
  `Hero(` 0; `EventChannel` 0; `AnimationController` 0;
  `StreamSubscription` 0, `StreamController` 0; `pumpAndSettle` 0
  (`app/test/` + `app/integration_test/` + `packages/`);
  `--trace-skia` 0, `--enable-impeller` 0, `flutter drive` 0 (`docs/` +
  `blueprints/` + `app/` + `tools/`, `.md`/`.ps1`/`.dart`/`.yml`).
- **Dart SDK constraint:** `app/pubspec.yaml:22` — `sdk: ^3.13.0`
  (Flutter 3.47.0 / Dart 3.13 per the repo AGENTS.md). Sealed
  classes/patterns/records are available; their absence is a choice, not a
  version block.
- **`package:path` is NOT a dependency** (`app/pubspec.yaml` has
  `path_provider: ^2.1.6` and `shared_preferences: ^2.5.5`, no `path:`).
  Every path join in `app/lib` uses
  `'${dir.path}${Platform.pathSeparator}...'` — correct on Android, no
  hardcoded `'/'` joins found. The book's `p.join()` rule (§24c) has no
  live violation.
- **Navigation is `IndexedStack`, not routes:** `app/lib/main.dart:99` —
  `body: IndexedStack(index: _index, children: tabs)` with 7 live tabs
  (`RenameScreen`, `DcimScreen`, `EraseScreen`, `ManipScreen`,
  `SlideshowScreen`, `ProbeScreen`, `SettingsScreen`) under a
  `NavigationBar`. Zero `Navigator.` calls, zero `GoRoute`, zero deep
  links. Tab switching never disposes a screen's `State` — this decides
  the mounted-guard question (see "Considered and rejected").
- **Integration tests: 5 files, 9 `test()` cases, 0 `testWidgets`, 0
  `traceAction`.** `dcim_rename_device_test.dart` (1), `extraction_device_test.dart`
  (5), `mp4_device_test.dart` (1), `on_device_erase_device_test.dart` (1),
  `pipeline_device_test.dart` (1). All hermetic device tests (real
  decoders/ffmpeg/TFLite on device), not widget tests — the `testWidgets`
  shape lives in `app/test/widget_test.dart` only.
- **`analysis_options.yaml` includes `package:flutter_lints/flutter.yaml`**
  — the static gate exists; `flutter analyze --fatal-infos` as a CI step is
  K3-3's workflow draft (browser route, token-blocked), not a code gap.
- **Channel result handling is defensive (sound):**
  `metadata_adapter.dart` validates every reply with `is` checks
  (`bytes is Uint8List && width is int && height is int`, `:194-199`) and
  returns `'malformed reply'` otherwise; `probePhoto`/`probeVideo` rebuild
  the payload only from `String`-keyed `Map` values (`:121-131`,
  `:158-168`). One unguarded cast exists — the inner
  `value.cast<String, dynamic>()` — but it sits inside the `try` whose
  `catch` is `PlatformException`-only, so a non-`String`-keyed inner map
  would escape as a `CastError`; the Kotlin side returns typed
  `Map<String, Any?>`, so there is no live failure path. Not a finding.
- **`mounted` appears 0 times in the Dec-4 audit report and `isolate`
  appears 0 times** — neither the mounted-guard shape nor the isolate
  shape was previously filed anywhere. Both are new to this track
  (one filed, one rejected — see below).

---

## New findings (severity-ordered)

### DF-1 — MINOR — Dart manifest writes are direct, non-atomic, and written AFTER execute: a crash leaves renames with a half-written manifest — or no manifest at all (Pack 7 §24a, Pack 10 decoder row 11; R-M2's Dart twin)

**Files:**
- `app/lib/features/rename/dcim_rename_service.dart:96-101` — `roundTrip`
  calls `adapter.execute(plan)` first, then writes the undo record with a
  bare `File(manifestPath).writeAsStringSync(manifestToCsv(plan.planned,
  status: 'renamed'))`. No `.tmp` file, no `flush: true`, no `rename()`.
  Filename is `renames_${DateTime.now().millisecondsSinceEpoch}.csv`
  (`:97-98`).
- `app/lib/features/rename/rename_screen.dart:76-80` — `_execute` has the
  identical shape: `adapter.execute(plan)`, then
  `File(path).writeAsStringSync(manifestToCsv(plan.planned, status:
  'renamed'))` under a millisecond-epoch name (`:77-78`).

**Rule (Pack 7 §24a, Pack 10 decoder row 11):** "never overwrite the
destination directly" — write to `.tmp` with `flush: true`, then atomic
`tmp.rename(dest)`; never leave a half-written file behind after a crash.

**Why this is two defects in one write site:**
1. **Non-atomic write (row 11).** A crash or process kill mid-write
   leaves a half-written CSV. `parseManifestCsv`
   (`packages/rename_core/lib/src/manifest.dart`) is lenient — missing
   fields default to `''` — so a truncated manifest does not throw; it
   silently yields partial rows, and every rename after the truncation
   point has no undo record. The rows are lost without an error.
2. **Written AFTER execute (R-M2's Dart twin).** The Dec-4 audit filed
   this exact shape native-only: "R-M2 manifest written after renames,
   non-atomically, under a millisecond-epoch name (crash = no manifest;
   same-ms collision overwrites prior batch's undo)". The Dart side has
   all three properties verbatim: after execute, non-atomic,
   millisecond-epoch name. A kill between `execute()` returning and the
   `writeAsStringSync` — or mid-batch, since the manifest does not exist
   until execute finishes — leaves renames with no manifest at all, i.e.
   no undo. Two executes in the same millisecond would collide on the
   filename and the second batch's manifest overwrites the first batch's
   undo record.

**Why MINOR, not MAJOR:** the window is small (one synchronous write
immediately after execute returns) and the common path works; the harm is
a lost undo record, not lost photos (the renamed files themselves are
intact). Same severity as the native R-M2 grading.

**Fix shape:** mirror PR #16's native fix, in Dart — one shared
`writeManifestAtomic` helper (write `manifestToCsv` to
`<name>.tmp.<pid>`, `flush: true`, `rename()` to a UUID filename), and
write the PLANNED manifest BEFORE `execute()` (status `'planned'`), then
rewrite it with per-op statuses after execute returns. Apply at both
call sites (`dcim_rename_service.dart`, `rename_screen.dart`).
**PR plan:** one PR, "fix(dart): atomic manifest write before execute" —
`dcim_rename_service.dart` + `rename_screen.dart` + a `write_manifest_atomic`
helper (new file or in `rename_core`) + unit tests (killed-mid-write leaves
either the old manifest or the new one, never a half file; manifest exists
before any rename runs). Laptop verification: `flutter test` in `app/` +
`dart test` in `packages/rename_core`.
**Not covered by any open PR:** PR #14 touches both files but keeps the
direct write — its diff changes the `manifestToCsv` call to pass per-op
statuses (M9) while `File(manifestPath).writeAsStringSync(...)` stays
verbatim, same filename, same after-execute order (verified from
`/tmp/df14.diff`). PR #26 (MCP-1) and PR #28 (MCP-3 Dart) touch only
`local_rename_adapter.dart` + tests, never the manifest write. PR #16 is
the native side only.

### DF-2 — MINOR — Heavy image decode / encode / pixel work runs synchronously on the UI isolate: every slideshow, manip, and erase op freezes the UI for its whole duration (Pack 3 §16, Pack 5 §22c, Pack 10 decoder row 2)

**Files (four sites, one rule):**
- `app/lib/features/slideshow/slideshow_service.dart:31-56`
  (`buildSlideshow`) — `await File(path).readAsBytes()` then synchronous
  `_decode(bytes)` (`decodeJpg`/`decodePng`, `:141-156`) for every picked
  photo, `copyResize` per frame, `encodeGif` — all on the calling (UI)
  isolate, one photo after another.
- `app/lib/features/slideshow/slideshow_service.dart:86-103`
  (`buildMp4`) — same decode loop per frame plus `encodeJpg(decoded,
  quality: 85)` per frame, on the UI isolate.
- `app/lib/adapters/manip_adapter.dart:72-95` (`crop`/`resize`) —
  `Future<Uint8List?>.sync(() => cropJpeg(...))` /
  `Future<Uint8List?>.sync(() => resizeJpeg(...))` — a full JPEG
  decode + re-encode executed synchronously on the UI isolate
  (`Future.sync` runs the callback immediately on the calling isolate;
  there is no thread hop).
- `app/lib/features/erase/erase_service.dart:76-132` (`_eraseDevice`) —
  `_decodeImage` (`decodeJpg`/`decodePng`, `:200-211`), then a nested
  per-pixel mask loop over the full-resolution image (`for (int y = 0; y <
  h; y++)` `:109`, `for (int x = 0; x < w; x++)` `:111` — 12M
  iterations for a 12 MP photo), then `encodePng` (`:123`) — all on the
  UI isolate.

**Rule (Pack 3 §16, Pack 5 §22b table, Pack 10 decoder row 2):** "Move
heavy work to `Isolate.run()`" — heavy JSON/EXIF/ID3 work or huge
`build()` on the UI thread is the high-UI-bar cause; the book names EXIF
work explicitly as `Isolate.run()` material.

**Why this is live, not theoretical:** zero `Isolate.run` / `compute(` /
`Isolate.spawn` hits anywhere in `app/lib` + `packages/` — every heavy
op in the app runs on the UI isolate by construction. A 12 MP JPEG decode
is ~100 ms+ on B160V-class hardware; the slideshow decodes N of them
back-to-back plus a GIF encode, so the UI thread is blocked for seconds
while the screen shows "Running..." — a label the blocked UI thread
cannot even repaint. The `_running` flag (G-1's progress story) guards
re-entry, not the freeze. This is distinct from FFM-3 (the unbounded
ffmpeg await — a different await, filed) and from M13 (MethodChannel IO
on the UI thread — the Kotlin side, filed): this is Dart-side CPU work,
never filed anywhere (`isolate` appears 0 times in the Dec-4 audit
report).

**Why MINOR, not MAJOR:** the ops complete and no data is lost; the harm
is dropped frames / a frozen UI during user-initiated work, not a crash
or corruption. Same severity class as FFM-3.

**Fix shape:** wrap each decode/encode/mask step in `Isolate.run(() =>
...)` — `Isolate.run(() => decodeJpg(bytes))` per frame in the slideshow
loop, `Isolate.run(() => cropJpeg(...))` / `resizeJpeg(...)` in
`ManipAdapter.crop`/`resize`, `Isolate.run` for the erase mask+encode
step (pass bytes in, PNG bytes out; the mask array is already a plain
`List<int>`). No cancellation needed for these (unlike M4's metadata
extraction — `Isolate.run` is fire-and-forget; the book's own caveat,
§16). Keep the `_running` flags as the re-entry guard.
**PR plan:** one PR, "fix(dart): move image decode/encode off the UI
isolate" — `slideshow_service.dart` + `manip_adapter.dart` +
`erase_service.dart` + unit tests asserting the receipts are unchanged
(pure-function results identical; the isolate hop is invisible to the
caller). Laptop verification: `flutter test` in `app/` + on-device
slideshow/manip/erase smoke on the B160V (serial `7040016025040287`) —
the UI stays responsive (button label repaints) during a multi-photo
build. Not covered by any open PR: PR #15's diff has zero
`Isolate`/`mounted`/`.tmp`/`flush` hits and its decode changes are the
M10 re-read restructure, not isolate hops (verified from `/tmp/df15.diff`).

### DF-3 — MINOR — The GIF path decodes every picked photo at full resolution and holds ALL of them in memory at once (Pack 4 §21d, Pack 3 §16)

**File:** `app/lib/features/slideshow/slideshow_service.dart:29-57`
(`buildSlideshow`) — `final List<Image> frames = <Image>[];` (`:30`),
then the loop decodes each picked photo at full resolution and `frames.add(decoded)`
(`:31-44`); the timeline is then built from `frames.map((Image f) =>
copyResize(f, width: width))` (`:55`) and `encodeGif(timeline)` (`:56`).
Peak memory is every original + every resized copy + the timeline: N
12 MP photos ≈ N × ~48 MB decoded, plus copies. The MP4 path does NOT
have this shape — it decodes one frame, writes it out, and drops it
(`:86-103`).

**Rule (Pack 4 §21d, Pack 3 §16):** never hold full-resolution decodes
in memory — `cacheWidth` / `ResizeImage` at decode time, cap the image
cache; heavy decode belongs in `Isolate.run()`. The book's §21d figure
(3000×3000×4 = 36 MB × 20 = 720 MB) is the same arithmetic at this
site's scale.

**Why MINOR, not MAJOR:** the picker is user-driven (a handful of photos
in practice) and the op completes; the harm is peak RSS on a 4 GB phone
(B160V) growing linearly with the pick count, with no cap and no
downsample at decode time. No OOM has been observed — this is the shape
that produces one, not a measured crash. Distinct from DF-2 (DF-2 is
where the work runs; DF-3 is what is retained — streaming fixes DF-3
without touching isolates, and vice versa).

**Fix shape:** stream the GIF path — decode one photo, `copyResize` it
immediately, append the resized frame to the timeline, drop the original
before the next decode (same one-at-a-time shape `buildMp4` already
uses); optionally downsample at decode time. Folds into the DF-2 PR
(one function, same file) or ships separately.
**PR plan:** one PR (or fold into DF-2), "fix(dart): stream GIF frames
instead of retaining full-res decodes" — `slideshow_service.dart` only
+ a unit test with 3+ synthetic photos asserting the receipt is
unchanged. Laptop verification: `flutter test` in `app/`. Not covered by
any open PR (PR #15's diff touches `slideshow_service.dart` for B1/M10,
not the frame-retention shape).

---

## Pack 7 vs PR #26 — verdict: PR #26 matches the rename half; Pack 7's tmp+rename rule applies to WRITES, and the manifest writes are the uncovered half (DF-1)

The handoff named Pack 7 §24a as "the MCP-1/F2 fix shape". Read against
the code, the prescription splits by operation — and the notes conflate
the two:

- **The RENAME operation** — `File(op.srcPath).renameSync(op.dstPath)`
  (`local_rename_adapter.dart:95`) — is itself the atomic operation; you
  cannot "write to tmp then rename" a rename. The MCP-1 defect is that
  `renameSync` silently *replaces* a dangling-symlink destination, and
  the fix is the lexists-equivalent guard — which is exactly what open PR
  #26 does: `FileSystemEntity.typeSync(op.dstPath, followLinks: false) !=
  FileSystemEntityType.notFound` in `execute()`, plus the
  `RenameEntry.isSymlink` field, symlink-to-`stayingPaths` in `buildPlan`,
  and the `symlink_destination.json` golden case (verified from the live
  diff). **Verdict on the rename half: MATCH — PR #26 is the correct
  shape, no stronger shape exists for a rename.**
- **The WRITE operations** — the manifest CSVs, the `_edit` outputs, the
  GIF/MP4 outputs — are where §24a's tmp+rename rule literally applies.
  PR #26 does not touch any write site (its file list is
  `local_rename_adapter.dart` + tests + `model.dart` + `plan.dart` +
  golden + `dump_plan.dart` + `parity_probe.py`). The manifest writes are
  the uncovered half, filed as DF-1 above. The `_edit`/GIF/MP4 writes
  (`erase_service.dart:132,185`, `manip_screen.dart:82,84`,
  `slideshow_service.dart:57`) are the same direct-overwrite shape but
  lower stakes — every one of them is re-derivable from the untouched
  source photo, so a half-written output costs a re-run, not an undo
  record. They should use the same atomic-write helper once it exists;
  they are not separately filed.

---

## Considered and rejected (investigated, not filed)

- **Mounted guards in `manip_screen.dart` / `slideshow_screen.dart`
  (Pack 5 §22a/§22c, decoder row 5).** Both screens call `setState`
  after `await` with no `if (!mounted)` check (`manip_screen.dart`
  `_pick`, `_run` incl. the `finally` reset; `slideshow_screen.dart`
  `_pick`, `_run`, `_pickMusic`, `_runMp4`), while erase/probe/dcim/
  rename all guard. **Not filed — there is no disposal path.** The shell
  is an `IndexedStack` (`main.dart:99`): all seven tab screens stay
  mounted for the app's lifetime; there are zero `Navigator.` calls and
  no routes to pop a screen from. A `State` can only be disposed by whole-
  app teardown, after which no `setState` runs. The guards elsewhere are
  belt-and-braces; their absence here is not a live defect. (Note the
  interaction: dcim's guard is the G-2 mechanism — it returns early
  without resetting `_running`. Any future guard added to manip/slideshow
  must reset the flag before the mounted check, or use `if (mounted)
  setState(...)` in the `finally`.)
- **Cross-tab HeavyOpGuard (Pack 8 §25a, decoder row 9).** Each screen
  has its own `_running` flag (erase, manip, dcim, slideshow); no
  app-wide guard exists, and the `IndexedStack` keeps every screen alive,
  so a manip op + a slideshow build can run concurrently by tab
  switching. **Not filed — the Perf/MCP audit already considered and
  rejected this** ("cross-tab concurrency (MP4 export + manip op) names
  no demonstrable collision (manip uses package:image, not ffmpeg)"). The
  memory variant (erase's full-res decode + mask loop running while the
  slideshow holds N full-res frames) is plausible but unmeasured, and the
  trigger requires deliberately starting two heavy ops in two tabs. Spec
  note only: the book's single-slot `HeavyOpGuard` is the pre-written
  shape if Glenn ever wants cross-tab serialization.
- **Eager plan rendering in `rename_screen.dart` (Pack 5 §22c, the PERF-5
  Dart twin).** `_RenameScreenState.build` renders the full plan with
  `...plan.planned.map((RenameOp op) => Text(...))` inside a
  `SingleChildScrollView` + `Column` (`:137-142`) — the exact
  Column+map shape §22c forbids for 500-item lists. **Not filed — bounded
  in practice.** The screen's adapter is fixed to the `vision_demo` dir
  (`main.dart:67-68,91`), seeded with 3 files (`rename_screen.dart:33-48`).
  The plan cannot grow large on this screen. If `RenameScreen` ever takes
  an arbitrary directory, switch to `ListView.builder` (the PERF-5 fix).
  The live renamer screen (`DcimScreen`) uses a `ListView` and shows only
  counts + byte-proof, no plan list. The `_log.map(...)` spreads in
  slideshow/manip/erase are log lists, bounded by session usage — same
  non-finding.
- **Pigeon migration (Pack 8 §25c, decoder row 8).** The two
  `MethodChannel`s (`manip_adapter.dart:18`,
  `metadata_adapter.dart:90`, channel `vision_engine/exif_ops` + the
  metadata channel) are stringly-typed, and Pigeon would give
  compile-time-checked bindings. **Not filed — migration decision, not a
  defect.** No live typo/cast failure exists in the channel code (results
  are validated with `is` checks; see Baseline). The Tagger's Pigeon
  decision (D4) is Tagger's, not Vision's.
- **go_router migration (Pack 6, decoder row 7).** Zero `go_router`, plain
  `MaterialApp` + `IndexedStack` + `NavigationBar`. **Not filed — the
  current shape already satisfies row 7** (tab state is preserved by
  `IndexedStack` construction, no route replacement). `StatefulShellRoute`
  would be a migration for deep links the app does not have.
- **Drift adoption (Pack 7 §24c).** Zero Drift/sqflite anywhere; settings
  live in `SharedPreferences` via `SettingsStore` (small strings only:
  comma-joined prefixes, eraser endpoint). **Not filed — no store exists
  to migrate, and nothing stored needs a DB.** `SharedPreferencesAsync`
  vs the sync `getInstance()` is a modern-API preference, not a defect
  (single-isolate access only). The Tagger's Drift decision (PR-N) is
  Tagger's.

## Duplicates re-verified still present (not re-counted)

| ID | Finding (one line) | Status at `53fc14c` |
|---|---|---|
| MCP-1 | Dart renamer overwrites a dangling-symlink destination | Covered by open PR #26 (MERGEABLE/CLEAN) — guard + symlink field + golden case, verified from its live diff. Pack 7's tmp+rename rule does NOT apply to the rename op itself (see verdict section). |
| MCP-3 Dart | Manifest-driven undo restores outside the adapter directory | Covered by open PR #28 (MERGEABLE/CLEAN). Distinct from DF-1 (DF-1 is write atomicity + write ordering; MCP-3 is path containment). |
| FF10-1 | Failed MP4 export leaves a partial file at `outPath` | Covered by open PR #27 (MERGEABLE/CLEAN). |
| FFM-1 / FFM-2 / FFM-3 | No `+faststart`, no `-nostdin`/`-hide_banner`, unbounded ffmpeg await | Still absent on main (`slideshow_service.dart:114-115` still the string command with `-framerate ${1000 ~/ durationMs}` — the B1 bug PR #15 fixes). FFM-3 is the ffmpeg await; DF-2 is Dart-side CPU decode, a different await — not a duplicate. |
| Flutter B1 / B2 / M1 / M10 / M11 | MP4 `-framerate 0`, `_edit` copy order, ExifOps path API, post-condition verification, crop/resize UI | Covered by open PR #15 (MERGEABLE/CLEAN). PR #15's diff has zero `Isolate`/`mounted`/`.tmp`/`flush` hits — DF-1/DF-2/DF-3 are not covered by it. |
| Flutter B3 / B4 / M7 / M8 / M9 / M12 | Chain renames, byte-proof/manifest honesty, settings wiring, manifest statuses | Covered by open PR #14 (MERGEABLE/CLEAN). PR #14 keeps the direct manifest write (see DF-1) and adds mounted guards only in dcim screens. |
| M13 | MethodChannel IO on UI thread | Still open (no PR fixes it; the Kotlin side hops are the fix). Distinct from DF-2 (DF-2 is Dart-side CPU decode/encode, not channel IO). |
| M3 / QAD-2 | Cloud-erase HTTP: no timeout, plain HTTP accepted, any 200 body written as output image | Still open (no PR fixes it; the contract-test PR is QAD-2's plan). `erase_service.dart:185`'s direct `writeAsBytesSync` is the write half of that finding's third defect — the atomic-write helper from DF-1 should be used there too once it exists. |
| QAD-1 | No widget tests/Keys on the four bug screens | Still true (zero `Key(` on slideshow/manip/DCIM/erase; only `widget_test.dart` queries by copy text). Pack 9's `testWidgets` + fake-bridge shape is the same prescription, not a new finding. |
| G-1 | No progress affordance on long-running ops | Still true (only indicator is the boot spinner; five screens flip a label to "Running..."). Pack 4's telemetry would measure the freeze DF-2 names; G-1 is the UI half, DF-2 the work-placement half — adjacent, not duplicates. |
| G-2 | DCIM `_running` sticks `true` on throw (no `try`/`finally`) | Still true (`dcim_screen.dart:63-75`: `if (!mounted) return;` after the await leaves `_running` true — the mounted guard IS the mechanism). Manip/slideshow/erase reset in `finally`; dcim does not. |
| G-3 | ViewerDetail has no pinch-zoom/pan | Still true (native, static `FillWidth` `Image`). Pack 2's `InteractiveViewer` (§12) is the prescribed shape — product decision, not a new finding. |
| PERF-4 / PERF-5 | `ViewerRecord` unstable; renamer preview renders full plan eagerly | Covered by open PRs #30 / #32 (both MERGEABLE/CLEAN). PERF-5 is native-only; the Dart `rename_screen.dart` eager shape is bounded by the demo dir (see rejected). |
| SN-1 | Video thumbnails ignore rotation metadata | Still present (native `VideoFrames.kt`, already filed by the Sensors track). Pack 2's `cacheWidth` row is adjacent (OOM), not rotation — no overlap. |
| C-M5 | Uncapped `file.readBytes()` on the photo-thumb File path | Still verbatim at native `MediaPipeline.kt` (per the Sensors audit). The Dart `readAsBytes()` calls in slideshow/manip/erase are single user-picked photos, not a bulk scan (Perf/MCP refutation stands). |
| C-M12 | Native `ExifOps` zero production callers | Still true (native-module copy only; Flutter-shell copy IS wired via MethodChannel). |
| K3-3 | CI is Python-only | Still true (only `python-app.yml`). Pack 9's SHA-pinned Flutter CI (`subosito/flutter-action@<sha>`, `flutter analyze --fatal-infos`, `flutter test`) is the same prescription, not a new finding — the workflow draft is browser-route, token-blocked. |
| K3-5 | 16 KB alignment UNVERIFIED-HERE for the Flutter shell's `.so` libs | Still unproven. Pack 8 §25b's 16 KB row is the same rule restated for FFI/plugin `.so`s — duplicate, not new. |
| G10-1 / G10-2 | No in-app frame measurement (native JankStats); no screenshot goldens | Still open (no PR fixes them). G10-1 explicitly scoped the Flutter shell out; Pack 4's `addTimingsCallback` is the Dart twin — N/A here (see below), not a re-filing. G10-2's Flutter half is `matchesGoldenFile`, sequenced after QAD-1. |

## Verified sound / N/A (with evidence — do not re-litigate)

- **Pack 4 (DevTools/Impeller/Profiling): N/A as a finding for this shell.**
  Zero `addTimingsCallback`/`Timeline` hits — but there is no Flutter-side
  frame question to measure. G10-1 scoped the Flutter shell out
  explicitly ("no viewer grid and no scrolling list with a jank
  question — its screens are forms/lists of filenames"), and that still
  holds: the screens are forms, file lists, and log lists; the one
  frame-relevant behavior (slideshow/manip/erase op latency) is a
  work-placement defect (DF-2), already known from code reading —
  telemetry would only confirm what the code shows. The Impeller half is
  sound-as-absent: no `--enable-impeller` flag anywhere (correct — it is a
  no-op, Impeller is default), no Skia-specific code, zero
  `Opacity`/`saveLayer`/`BackdropFilter` (decoder row 3 N/A), zero
  `CustomPainter` (nothing to isolate in a `RepaintBoundary`). No stale
  flags cited anywhere in docs or code (`--trace-skia` /
  `--enable-impeller` / `flutter drive`: 0 hits tree-wide in docs,
  blueprints, app, tools). Do NOT file "no frame telemetry" — the
  measurement gap that matters here is DF-2's placement, not a missing
  callback.
- **Pack 9 (Testing/Goldens/CI): no new finding.** The 5 integration-test
  files (9 cases) are hermetic device tests; no `traceAction` benchmark
  exists — but there is no scroll/perf question in the Flutter shell to
  benchmark (see Pack 4 above), so its absence is N/A, not a gap. The
  `testWidgets` + fake-bridge + golden shape is QAD-1 + G10-2 restated.
  `flutter analyze --fatal-infos` is available (`flutter_lints` is
  included) but unwired in CI — K3-3. The `flutter drive` legacy route is
  cited nowhere in the repo (0 hits) — no docs MINOR to file.
- **Pack 2 (CustomPainter/Audio/GLSL): N/A.** Zero `CustomPainter` /
  `CustomPaint` / `FragmentShader` / `FragmentProgram` hits; zero audio
  playback (no video playback exists at all in either shell — the viewer
  detail is a static bitmap). The `VoiceOrbPainter` / `WaveformPainter`
  snippets (§7/§8, verified verbatim against the 10-pack text) are
  Tagger patterns, not Vision code. No finding for absence.
- **Pack 3 state shapes: sound where it matters.** All `switch`
  expressions over `ManipKind` are exhaustive (all 5 values in
  `kindName` / `isExifKind`, `manip_models.dart:8-20`; the statement
  switch in `manip_screen.dart:57-93` covers all 5 kinds). The
  `library_pipeline.dart` switches cover all `MediaKind` values
  (photo/video/unsupported in the record switch; photo/video in the
  source switch). Zero `sealed class` usage, but no switch exists that a
  sealed type would have caught — the enums are exhaustive already.
  Modernization to sealed classes is a note, not a defect (Pack 5 §22).
- **Pack 5 (Sealed/Patterns/Records): adoption state, not a finding.**
  SDK `^3.13.0` — Dart 3 sealed/patterns/records available. Usage: zero
  `sealed class`, zero records, zero pattern-matching switches beyond
  the exhaustive enum switches above. No non-exhaustive switch or unsafe
  cast exists that sealed/patterns would have caught. The `TagOpState`
  example (§22a) is literally Tagger-shaped (`Tagged $count tracks`) —
  verify identifiers before pasting; it is not Vision code.
- **Pack 6 (go_router/Adaptive): N/A as a finding.** No `go_router`,
  no `Navigator.` calls, `IndexedStack` + `NavigationBar` preserves tab
  state by construction (decoder row 7 satisfied). Zero
  `MediaQuery.of` / `sizeOf` (decoder row 6 N/A — no keyboard-subscribed
  rebuilds). Zero `LayoutBuilder` / `SelectionArea` /
  `CallbackShortcuts` — desktop ergonomics for a phone-only Android app;
  not a defect.
- **Pack 8 (Pigeon/FFI/Guards): N/A as a finding, one migration note.**
  Zero Pigeon, zero `dart:ffi` / `DynamicLibrary`, zero `EventChannel`.
  The two raw `MethodChannel`s work and are tested with injectable fake
  channels (constructors take an optional `MethodChannel?`). Pigeon is a
  migration decision (see rejected). The 16 KB `.so` row is K3-5.
- **Decoder rows, 15-row table — adjudicated one by one:**
  - Row 1 (profile in debug) → N/A: no profiling exists; PERF-1/G10-1
    already specify profile/release measurement.
  - Row 2 (high UI bar → `Isolate.run()`) → **DF-2**.
  - Row 3 (high Raster bar → alpha/`RepaintBoundary`) → N/A: zero
    `Opacity`/`saveLayer`/`BackdropFilter`/`CustomPainter`.
  - Row 4 (OOM grid → `cacheWidth: 256` + 64 MB cap) → N/A for the grid
    (no Flutter grid exists); DF-3 is the adjacent memory shape in the
    GIF path, filed under §21d + §16, not row 4.
  - Row 5 (crash after `await` → `mounted` guard) → considered and
    rejected (IndexedStack — no disposal path).
  - Row 6 (`MediaQuery.of` keyboard stutter) → N/A: 0 hits.
  - Row 7 (tab state reset → `StatefulShellRoute`) → N/A: `IndexedStack`
    preserves state by construction.
  - Row 8 (`MethodChannel` typo → Pigeon) → migration decision, not a
    finding (no live typo).
  - Row 9 (double-tap OOM → `HeavyOpGuard`) → considered and rejected
    (Perf/MCP audit already rejected the cross-tab gap; per-screen
    `_running` flags serialize within each screen).
  - Row 10 (ANR → `Dispatchers.IO`) → duplicate of M13.
  - Row 11 (half-written file → tmp+rename) → **DF-1**.
  - Row 12 (Windows paths → `p.join()`) → N/A: `Platform.pathSeparator`
    used consistently; no hardcoded `'/'` joins.
  - Row 13 (`pumpAndSettle` hang) → N/A: 0 hits; only `tester.pump()`
    in `widget_test.dart`; no infinite animations in the app.
  - Row 14 (undisposed controllers/subs) → N/A: both
    `TextEditingController`s disposed (`erase_screen.dart:39-41`,
    `settings_screen.dart:29`); zero `AnimationController` /
    `StreamSubscription`.
  - Row 15 (`MissingPlugin` in tests) → N/A: bridges are injectable
    (optional `MethodChannel?` constructor params) and tests inject
    fakes (channel mocks at the platform boundary, per the QA audit).
- **Top 10 Golden Rules — adjudicated:** 1–2 → DF-2's measurement is
  code reading, not profiling (no new finding — see Pack 4); 3 → DF-3
  (adjacent) + N/A for the grid; 4 → sound (exhaustive enum switches);
  5 → considered and rejected (IndexedStack); 6 → N/A (0 hits);
  7 → DF-1 (atomic writes; Drift half N/A — no store); 8 → Pigeon
  migration note + HeavyOpGuard spec note (both rejected as findings);
  9 → N/A (`Platform.pathSeparator`, no violations); 10 → K3-3 (CI gate,
  already filed) + QAD-1/G10-2 (already filed).
- **Blueprints — adjudicated:** A (Adaptive UI + Dart 3 State) → sound
  (exhaustive switches, `IndexedStack` tabs); B (DevTools/Impeller) →
  N/A (see Pack 4); C (Offline Drift + Atomic Files) → DF-1 (atomic
  files half) + Drift N/A; D (Pigeon + Visual CI) → migration note +
  QAD-1/G10-2 (already filed).
- **Packs 1–3 unchanged — spot-verified, not re-audited.** The notes
  reproduce the 4-pack pages verbatim; the §7 `VoiceOrbPainter` and §8
  `WaveformPainter` snippets are verified against the clean 10-pack text
  (notes changelog). The Dec-4 adversarial audit is the baseline for
  this surface (Flutter B1–B4, M1–M15) — every Packs 1–3 item maps to a
  filed finding or to N/A above. Nothing from Packs 1–3 is newly filed.

## Spec notes (not findings — Glenn's call if ever specced)

- **Pigeon migration (Pack 8 §25c).** The two raw `MethodChannel`s
  (`vision_engine/exif_ops`, metadata channel) are the migration
  candidates; Pigeon only for new bridges, or migrate both? The
  `cancelOperation(opId)` shape in the book's schema is the shape M4's
  cancel needs — but M4 is a Tagger item, not Vision's. For Vision,
  Pigeon buys compile-time-checked bindings for two small, tested
  channels; the value is concentrated in new bridges.
- **HeavyOpGuard as an app-wide guard (Pack 8 §25a).** The book's
  single-slot cancellable guard is the pre-written shape if Glenn ever
  wants cross-tab serialization of the slideshow/erase/manip heavy ops.
  Per-screen `_running` flags hold today; the guard would live above the
  screens (e.g. in the shell) and own the Cancel affordance FFM-3's PR
  also needs.
- **Dart 3 sealed states (Pack 5 §22).** The screens' state is parallel
  booleans + strings today (`_running`, `_log`, `_receipt`, `_path`) —
  the same shape as native K1-7. A sealed `ManipUiState` /
  `SlideshowUiState` with an exhaustive switch would make the
  running/done/error branches compiler-checked. Modernization note, not
  a defect — no missed case exists today.
- **go_router (Pack 6 §23).** `StatefulShellRoute.indexedStack` would
  buy deep links + per-tab back-stacks the app does not have. The
  `MediaQuery.sizeOf()` rule is the portable half — adopt it the day any
  screen reads `MediaQuery` at all (zero hits today).
- **`SharedPreferencesAsync` (Pack 7 §24b).** The modern non-caching
  preferences API, safe across isolates. `SettingsStore` uses the sync
  API today; the swap matters only if settings are ever read off the UI
  isolate (e.g. from inside a DF-2 `Isolate.run` — the sync API would
  throw there). Note for the DF-2 PR, not a separate finding.

## Book corrections (recorded, not repo findings)

- **Pack 4 §2 snippet is broken as printed** (notes §21b): the
  `dev.log('...')` string literal breaks across two lines — a Dart
  syntax error in a single-quoted string. The notes' one-line form is
  the correct one. Do not copy the printed form.
- **Stale flags:** `--trace-skia` is legacy (Perfetto is the current
  path, notes §21d); `--enable-impeller` is a no-op (Impeller is
  default); `flutter drive` is the legacy route (modern: `flutter test
  integration_test`, notes §26c). None of the three is cited anywhere in
  this repo (0 hits) — no docs fix needed here.
- **Invented identifiers — verify before pasting (notes §33):** the
  book's examples are Tagger-shaped (`TagOpState`, `Tagged $count
  tracks`, `/library`, `/tagger/:id`, `com.sovereign.app/audio`,
  `sovereign_tagger.db`, `ZT4222BMWN`) and several are invented, not read
  from any repo — `com.sovereign.app/audio` exists nowhere (the Tagger's
  real channels are `com.sovereign.tagger/*`), `sovereign_tagger.db` is
  invented (no Drift store exists). Every identifier in this track's
  findings was grepped against Vision-Engine before citing; the
  Tagger-shaped names above appear nowhere in this repo.
- **Pack 2 internal inconsistency (notes §8):** contents page says
  `ValueNotifier<Float32List>`, §04 body says
  `ValueNotifier<List<double>>` — body wins; `Float32List` appears
  nowhere else in the book.
- **Pack 5 extension-type snippet was layout-scrambled** (notes §22a):
  the book's printed block splits mid-identifier; the notes'
  reconstructed form is the valid Dart 3 syntax.
- **Unsourced figures:** "80 ms" Skia stutters, "95%" ResizeImage
  saving (§21a/§21d) — guidance, not measurements. The "700+ MB" grid
  figure checks arithmetically.
- **No date/version printed** (notes §33): cite the set as "undated,
  Dart 3 + Flutter 3, Material 3 era". The 4-pack's two reconstructed
  snippets (§7/§8) are now verified verbatim against the 10-pack text —
  the 4-pack's scrambling warning is retired for Packs 1–3 and survives
  only for the two spots flagged inline (§21b, §22a).

## Suggested PR split (build order)

1. **DF-1 — atomic manifest write before execute**
   (`dcim_rename_service.dart` + `rename_screen.dart` + atomic-write
   helper + tests; `flutter test` + `dart test`). First — it closes the
   undo-record hole R-M2 named on the native side, and the helper it
   introduces is reused by the `_edit`/GIF/MP4 writes.
2. **DF-2 — move image decode/encode off the UI isolate**
   (`slideshow_service.dart` + `manip_adapter.dart` +
   `erase_service.dart`; `Isolate.run` per decode/encode/mask step;
   `flutter test` + B160V smoke). Second — the freeze is the largest
   user-visible defect in the Flutter shell.
3. **DF-3 — stream GIF frames instead of retaining full-res decodes**
   (`slideshow_service.dart` only; folds into DF-2's PR or ships
   separately). Third — same file as DF-2, separable fix.

None of the three is covered by open PRs #14, #15, #16, #26, #27, #28,
#29, #30, #32, or #34 (verified against their live states and, for #14
and #15, their full diffs at audit time).
