# Vision-Engine local-model reconciliation spec — 2026-12-05

Master index + one spec per package for everything left after the
2026-12-05 reconciliation run. The remote repo is GhostMan612/Vision-Engine.
Glenn is the only merge authority. Nothing here merges, pushes, commits, or
spends without his word; this spec is build instructions for a local model
on his laptop, not authorization.

## State at handoff (verified live 2026-12-05 ~06:00 UTC)

- **Main: `4d08677`** — "docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)".
  Python suite: **48 passed** (`pytest -q tests/`). Reference manifest:
  **338 files**. `docs/handbooks/README.md` is a restored index with 7 books
  (Kotlin, MCP, FFmpeg, Perf Profiling, Sensors/GNSS/CameraX, Graphics,
  Dart/Flutter).
- **Merged this run (all after verified-green CI on the head, squash-merge,
  branch pruned):** #19, #20, #21, #22 (docs handbooks), #23 (MCP-2 Python
  path jail), #24 (MCP-3 Python undo containment), #25 (Sensors handbook),
  #31 (Graphics handbook), #33 (PERF-3 Python benchmarks), #34 (Dart/Flutter
  handbook). Merge commits: #19 `dffd7d9`, #20 `5c5e488`, #21 `8c01c5d`,
  #22 `9baec94`, #23 `ffd4000`, #24 `2057fd6`, #25 `4911d1a`, #31 `3457fa5`,
  #33 `53fc14c`, #34 `4d08677`.
- **Open drafts (all CI-pass on their heads — Python CI only — all DO NOT
  MERGE until their laptop gate passes):**

  | PR | Branch | Head | CI run | Blocks on |
  |----|--------|------|--------|-----------|
  | #14 | fix/flutter-rename-integrity | `2e2ff1b` | 47485936111 pass | Flutter gate (B3/B4/M7/M8/M9/M12) |
  | #15 | fix/flutter-slideshow-manip-safety | `3b6a3f4` | 47486020811 pass | Flutter gate (B1/B2/M1/M10/M11) |
  | #16 | fix/native-rename-safety | `aeb5be2` | 47486101461 pass | Gradle gate |
  | #26 | fix/dart-rename-symlink (MCP-1) | `751d089` | 47485630379 pass | Flutter gate + Dart symlink probe |
  | #27 | fix/dart-mp4-atomic-output (FF10-1) | `21cd005` | 47485648016 pass | Flutter gate + device MP4 checks |
  | #28 | fix/dart-undo-path-jail (MCP-3 Dart) | `ca41cab` | 47485665326 pass | Flutter gate |
  | #29 | fix/perf-perfetto-instrumentation (PERF-2) | `888f250` | 47485680196 pass | Gradle gate + 10 s Perfetto trace |
  | #30 | fix/perf-immutable-viewer (PERF-4) | `236830a` | 47485695151 pass | Gradle gate + Layout Inspector skips |
  | #32 | fix/perf-lazycolumn-renamer (PERF-5) | `4d1aa36` | 47485710870 pass | Gradle gate + 200-file device preview |

- **All nine drafts are one commit behind main `4d08677`** (they were rebased
  onto `53fc14c`; #34's merge added the Dart/Flutter PDF after). Before any
  of them merges: rebase onto current main, regenerate the manifest
  (`python tools/make_reference_manifest.py`, then `pytest -q tests/` and
  `--check`), re-verify CI green on the new head. The manifest delta is
  exactly one file each time a docs PR lands — mechanical, never hand-merge
  the JSON.
- **Python CI is not a merge signal for Dart/Kotlin PRs.** It never runs
  their code. A Python-only pass on #14/#15/#16/#26/#27/#28/#29/#30/#32
  means "manifest + Python suite green", nothing more.

## How to work (house rules, condensed — RULES.md wins every conflict)

- Repo on the laptop: `C:\vision engine`. SDK `C:\android\sdk`. Gradle gate
  per terminal (PowerShell):
  `$env:JAVA_HOME = "C:\android\Android Studio\jbr"`,
  `$env:ANDROID_HOME = "C:\android\sdk"`, run `.\gradlew.bat` from `native/`.
  Full gate: `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest :vision-app:lintDebug` (plus
  `:vision-app:assembleDebug` for the full gate).
  Flutter gate: `dart analyze` / `dart test` in `packages\rename_core`;
  `flutter analyze --no-pub` / `flutter test` in `app`.
  Python: hub venv `C:\venv-hub\venv\Scripts\python.exe`, `pytest -q tests/`.
- `rename_camera_prefixes.py` is CANONICAL — port faithfully. Python is
  stdlib-only (pytest-benchmark is the one test-only exception, pinned
  `==5.3.1`, importorskip-guarded). Genesis header on every new
  `.dart`/`.kt`/`.py` file; no other comments in code. Full code only, no
  TODO stubs. Synthetic data only in tests/fixtures.
- Manifest discipline: regenerate ONLY from a clean worktree whose contents
  exactly match the commit being fixed; new files must be staged/committed
  before regenerating (the tool reads `git ls-files` — untracked files come
  back NOT-PINNED). After any push, read the PR diff back and check no blob
  is the empty blob (`e69de29bb2d1d6434b8b29ae775ad8c2e48c5391`).
- Merge rule (Glenn's): merge ONLY after CI is VERIFIED green on the PR head
  AND the PR is MERGEABLE/CLEAN. Mark draft PRs ready first
  (`gh pr ready N`), then squash-merge with
  `--match-head-commit <exact full 40-char SHA from gh pr view>`. Never
  invent or pad a SHA. Never chain a branch delete after a merge in the same
  command — confirm the merge first, then delete separately.
- Token lacks `workflow` scope: `.github/workflows/*` changes go through
  Glenn's browser route, never `git push`. The PERF-3 CI-gate draft is at
  `~/workspace/your_files/vision-engine-ci-gate-draft.yml` (already written,
  YAML-valid, SHA pins resolved live 2026-12-05).
- Devices: BLU B160V, serial `7040016025040287`, Android 14 / API 34.
  Glenn runs all device work. Laptop local main is diverged — never
  reset/merge/pull into it; use fresh worktrees.
- Project threads stay separate: do not mix Vision Engine work into other
  threads.

## Corrections discovered during this reconciliation (do not re-litigate)

1. **PERF-4 strong skipping is already on.** Strong skipping is enabled by
   default starting Kotlin 2.0.20; the repo pins Kotlin 2.4.0 with
   `org.jetbrains.kotlin.plugin.compose` and no `composeCompiler` block, so
   no flag change was needed. PR #30 is the `@Immutable` half only. (Sources:
   Android Developers stability docs; kotlinlang Compose compiler API —
   the flag "will be removed with Kotlin 2.5.0".)
2. **PERF-5 nested shape is unbuildable as written.** A `LazyColumn`
   nested inside a scrolling `Column` is measured with infinite height
   constraints and throws at runtime. PR #32 converts the whole
   `RenamerScreen` to one `LazyColumn` instead (single scroll region, same
   order). Do not "fix" it back to the nested shape.
3. **Handbook PRs kept replacing `docs/handbooks/README.md` wholesale.**
   PR #25's merge silently dropped the `# Handbooks` index and four entries;
   #31's rebase and #34's rebase repeated the pattern. Fixed in #31 (index
   restored, Sensors + Graphics appended) and #34 (Dart/Flutter appended).
   Every future handbook PR must APPEND its section to the index (title
   demoted to `##`, duplicate intro line dropped), never replace the file.
4. **`LazyListScope.items` key lambda is single-parameter.** The `List<T>`
   overload takes `key: ((item) -> Any)?`, so `key = { it.oldName }` is
   valid; the two-parameter form belongs to `itemsIndexed`. (Android
   Developers `LazyListScope` reference.)
5. **PERF-3 benchmarks:** `pytest-benchmark==5.3.1`, means on this VM —
   `build_plan` 29.4 ms, manifest hashing 13.1 ms over 1,000 files. The
   manifest test benchmarks the read + normalized-SHA-256 step (the tools
   hash via `git ls-files` over the repo tree and take no directory
   argument). Threshold spread (15% / 20% / 20–25%) still unreconciled —
   impose none until the baseline lands.
6. **Audit correction carried forward:** the Dec-4 audit's claim that
   `tools/golden_cases.json` carries `"symlinks": {}` in all 9 cases was
   WRONG — the `symlink_destination` case was already present and populated.
   MCP-1 (#26) did not touch that file.

## Master index

| Pkg | Package | Status | Depends on |
|-----|---------|--------|------------|
| A | Laptop gates for #14/#15/#16 | Ready to run | Nothing (gates are the blocker) |
| B | PERF-1 device baseline + Macrobenchmark | Spec only | Nothing (do first — it makes PERF-4/PERF-5 measurable) |
| C | PERF-3 CI-gate half + Microbenchmark module | Workflow drafted; baseline + module to build | B (baseline first) |
| D | Kotlin audit 13-PR plan (D1–D13) | Spec only | D2 after #16 merges; D6 needs decision; D8/D9 browser/decision-gated |
| E | Graphics audit 2 PRs (G-1+G-2, G-3) | Spec only | G-3 needs Glenn's call |
| F | FFmpeg+QA 13-item split (F1–F13) | Spec only | F2 after #15 merges (or fold in); F13 Glenn-side |
| G | 10-pack 4-PR split (P8-1 first) | Spec only | Nothing |
| H | C-M4 demotion pass (Python + Dart) | Spec only | Nothing |
| I | Dart undoOrder port (dependency-order undo) | Spec only | Nothing (direction note inside) |
| J | Python F15 minors | BLOCKED — no F15 in any audit report; do not invent | — |
| K | Parity completion (F6 remainder + QAP-3) | Spec only | Dart toolchain for the probe leg |
| L | Eraser honesty + cloud hardening (M2+M3, QAD-2) | Spec only | F1 (QAD-2) is the same work — do once |
| M | Cancellation hygiene rescoped (K1-2+K1-3+K1-12) | Spec only | Nothing; replaces Dec-4 PR #5 shape |
| N | Viewer restore + pipeline correctness | Spec only | Nothing (C-M9 is a D3 prerequisite) |
| O | Release gate + unwired cleanup | Spec only | O1 needs K3-4 decision; M4/M6 need wire-or-delete decisions |
| P | Final re-freeze step | Proposal, NOT Glenn's decision | After ALL code PRs merge |
| Q | G2 real-shot read-only smoke | Glenn-side operator paste | Nothing |
| R | S6 (MP8 parity + MP9 Flutter retirement) | Glenn's nod required | MP9 "delete `app/`" needs his explicit decision |

---

## Package A — Laptop gates for #14 / #15 / #16

**Goal:** run the real gates for the three pre-existing safety PRs and merge
what passes. Python CI is already green on all three heads; it proves
nothing about their code.

**#14 — Flutter rename integrity (B3/B4/M7/M8/M9/M12).**
Files: `app/`, `packages/rename_core/` (rename ordering, manifest/proof
integrity). Laptop verification:
```powershell
cd C:\vision engine\packages\rename_core; dart analyze; dart test
cd C:\vision engine\app; flutter analyze --no-pub; flutter test
```
Also run the parity probe's Dart comparison end to end on the host (needs
Dart). Merge criteria: all four commands green + probe Dart comparison
passes. Then: rebase onto current main, regen manifest, re-verify CI, mark
ready, squash-merge with `--match-head-commit`, prune.

**#15 — Flutter slideshow / manip safety (B1/B2/M1/M10/M11).**
Files: `app/lib/features/slideshow/`, manip screens. Same Flutter gate as
#14, plus on-device: MP4 export of a photo set on the B160V, then
`ffprobe -show_format` on the output (moov position / instant playback
start); EXIF manip round-trip on a real shot. Merge criteria: Flutter gate
green + device export + EXIF round-trip clean. Same merge sequence as #14.
Note: FFM-1/FFM-2 (Package F2) fold into #15 before it merges OR land after
it merges — Glenn's call at merge time, not the builder's.

**#16 — Native rename safety.**
Files: `native/vision-app/.../renamer/`, `native/vision-android/...`.
Laptop verification (from `native/`):
```powershell
.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug
```
Plus `:vision-app:assembleDebug` for the full gate, and a device run:
copy/quarantine DCIM run on the B160V (stage (b) — still unverified; stage
(c) live DCIM needs Glenn's separate explicit go-ahead, never assume it).
Merge criteria: Gradle gate green + device stage (b) clean. Same merge
sequence. **Sequencing:** the Kotlin D2 ViewModel-scope PR (Package D2)
touches the same files — it sequences AFTER #16 merges.

**If a gate fails:** leave the PR open, paste the failure (command + first
failing assertion) into the PR body or the spec, and do not merge. A red
laptop gate is not fixable from the VM — it is a new work item, not a
reason to force the merge.

---

## Package B — PERF-1 device baseline + Macrobenchmark module

**Goal:** the measurement PR. No behavior change. It makes every other perf
claim (including PERF-4/PERF-5's payoff) quantifiable. Do first among the
perf packages.

**Exact files:** new `docs/perf-baseline.md`; new `benchmark`/`macrobenchmark`
module (Pack 3 Macrobenchmark cold-start test: `StartupTimingMetric`,
`CompilationMode.Partial()`, 5 iterations).

**Fix shape (from the audit, verbatim in substance):**
1. On the B160V, release APK: `adb shell am force-stop com.visionengine`,
   `adb shell am start -W -n com.visionengine/.MainActivity`, record
   TotalTime.
2. Scroll the viewer grid 10 s, `adb shell dumpsys gfxinfo com.visionengine
   framestats`, record frame-time percentiles.
3. `adb shell dumpsys meminfo com.visionengine`, record Total PSS/RSS.
4. Write the three numbers into `docs/perf-baseline.md` with device, APK
   version, and date.
5. Add the Macrobenchmark cold-start test as the repeatable mechanism.
6. Add `ReportDrawnWhen` ONLY if the Macrobenchmark test needs a TTFD
   signal — there is no splash screen, so TTID is the metric; do not add
   TTFD signaling with no consumer.
7. Do NOT generate the Baseline Profile in this PR — that is K3-8's PR
   (Package D9).

**Laptop verification:** the device run itself; paste the three numbers into
the PR body. **Merge criteria:** `docs/perf-baseline.md` present with all
three numbers + device/APK/date; Macrobenchmark module builds
(`./gradlew :macrobenchmark:connectedBenchmarkAndroidTest` on the B160V is
the device leg). **Thresholds:** none imposed — record the measured
numbers; ratchet later.

---

## Package C — PERF-3 CI-gate half + Microbenchmark module

**Goal:** finish PERF-3. The Python half is DONE (merged PR #33:
`tests/test_benchmarks.py`, pytest-benchmark==5.3.1, means 29.4 ms /
13.1 ms). What remains: (1) apply the workflow draft, (2) capture the
baseline, (3) build the Android `:benchmark` Microbenchmark module.

**Exact files:** `.github/workflows/python-app.yml` (via the draft);
new `:benchmark` module (Microbenchmark).

**Fix shape:**
1. **Workflow (Glenn applies via browser route):** copy
   `~/workspace/your_files/vision-engine-ci-gate-draft.yml` to
   `.github/workflows/python-app.yml`. It SHA-pins checkout/setup-python/
   upload-artifact (pins resolved live 2026-12-05 — re-verify if months have
   passed), installs `pytest-benchmark==5.3.1`, runs the benchmarks
   report-only (`--benchmark-save=main`, NO `--benchmark-compare-fail`),
   runs coverage report-only (QAP-2), adds a concurrency block and a
   failure-artifact upload. Validate YAML before applying (already valid).
2. **Baseline:** after the first green run on main, the `--benchmark-save`
   output IS the baseline. Only then consider adding
   `--benchmark-compare-fail=mean:20%` — and pick one threshold per context
   (nightly trend vs CI gate) and write it down; the book's 15% / 20% /
   20–25% spread is unreconciled.
3. **Microbenchmark module:** new `:benchmark` module with one
   `BenchmarkRule.measureRepeated` test on the thumbnail decode hot path
   (`PhotoThumbs.decodeThumbnail` over a fixture JPEG, with the
   dead-code-elimination guard). Run on device nightly, NOT as a PR gate.

**Laptop verification:** `pytest --benchmark-only` on the host;
`./gradlew :benchmark:connectedBenchmarkAndroidTest` on the B160V (device
leg Glenn-side). **Merge criteria:** workflow green on the branch (Glenn
applies it — the run going green is the verification); Microbenchmark
module builds and runs on device; no `--benchmark-compare-fail` switched
on before the baseline exists.

---

## Package D — Kotlin audit 13-PR plan

Source: `vision-engine-kotlin-handbook-audit-2026-12-04.md` (main `b2f3503`:
0 BLOCKER / 16 MAJOR / 13 MINOR). Build order is the audit's, D1 first.
Laptop gate for all (from `native/`, PowerShell, `$env:JAVA_HOME` /
`$env:ANDROID_HOME` set):
`.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest
:vision-app:testDebugUnitTest :vision-app:lintDebug` (+
`:vision-app:assembleDebug` for the full gate). Flutter-side where noted:
`flutter analyze --no-pub`, `flutter test`. **No Dart/Python CI covers
these — do not merge on python-only CI.**

- **D1 — Cancellation hygiene, rescoped (K1-2 + K1-3 + K1-12).** One
  rethrow, `ensureActive()` in the three loops, log the silent catches.
  Low risk, mechanical. *Replaces the Dec-4 proposed PR #5 as specified.*
  See Package M for the full shape — D1 and M are the same PR, listed twice
  only because two audits filed it. Build once.
- **D2 — ViewModel-owned scope (K1-1 + K2-1).** Move launching into the
  ViewModels: convert the public entry points to non-suspend event
  functions that `viewModelScope.launch { … }` internally; screens call
  them directly and drop the `scope` parameter. Files:
  `RenamerViewModel.kt`, `ViewerViewModel.kt`, `MainViewModel.kt`,
  `RenamerScreen.kt`, `ViewerScreen.kt`, `AppRoot.kt` + rotation-cancel
  regression tests. Medium risk (lifecycle behavior change). **Sequence
  AFTER PR #16 merges (same files).** Not covered by #16 (zero
  `viewModelScope` in its diff).
- **D3 — Dispatcher split + parallel thumbnails (K1-4 + K1-5 + K1-13,
  with C-M9 cache fix as prerequisite).** One `withContext` per page,
  `async` with a cap, decode on Default, publish once on Main. Files:
  `ViewerViewModel.kt`, `MediaPipeline.kt`, `Cache.kt` (C-M9: make
  `ThumbnailCache` thread-safe first — see Package N). Page-load test
  asserting all 50 thumbs land and order is preserved.
- **D4 — Indexed record updates (K1-6).** Can ride with D3 (same file) or
  stand alone. `ViewerViewModel.kt`; test asserting one emission per page.
- **D5 — Sealed UiState per screen (K1-7 + K1-10).** Three small PRs, one
  per screen (renamer, viewer, main), each updating its ViewModel + screen
  + tests.
- **D6 — Process-death restore (K2-2 + K2-4).** `SavedStateHandle` +
  launch-time restore + `BackHandler`. Files: `MainViewModel.kt`,
  `RenamerViewModel.kt`, `ViewerViewModel.kt`, `AppRoot.kt`,
  `MainActivity.kt` (pass-through only if needed), factories + tests.
  Device check: background the app, `adb shell am kill com.visionengine`,
  relaunch, assert the last folder is re-selected and re-discovered.
  **Decision needed (Glenn):** auto-restore the last grant + re-discover
  on launch, or restore selection only (user taps to re-discover)? The
  full auto-restore is the Blueprint C shape; the lighter version is less
  surprising if the folder moved. Build nothing until he calls it.
- **D7 — Build hygiene (K3-2 + K3-7 + K3-10).** Version catalog, pin
  Flutter targetSdk/NDK, one versioning rule. No behavior change; laptop
  gate only. Files: new `native/gradle/libs.versions.toml` (+
  `app/android/gradle/libs.versions.toml` or a shared catalog if the two
  Gradle roots can share one); convert all seven build files to `libs.*`
  references. Verify: full host gate + `flutter analyze`/`flutter test`
  pass unchanged.
- **D8 — CI for native/Flutter (K3-3).** New `.github/workflows/
  native-app.yml` (or extend `python-app.yml`): JDK 17 setup +
  `./gradlew :vision-core:test :vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/`; a
  Flutter job is a second step (needs a Flutter setup action + the
  laptop's Flutter 3.47 pin). **Workflow file needs the browser route**
  (token lacks `workflow` scope). Laptop verify: the workflow file is
  committed via the browser route; the run goes green on the branch.
- **D9 — Release hardening (K3-4 + K3-5 + K3-8).** Real release signing
  config (keystore via `key.properties`, never committed) +
  `isMinifyEnabled = true` + `shrinkResources = true` +
  `proguard-rules.pro` with `@Keep` audit for ExifInterface/serialization
  call sites, in both the Flutter and native apps; NDK pin (verify
  against the NDK release notes per the handbook's own caveat — do not
  rely on `flutter.ndkVersion` defaulting to r28+); add the max-page-size
  flag path if the pinned NDK predates the default; Baseline Profile
  (`baseline-prof.txt` generation for the viewer launch path — this is
  K3-8, NOT part of Package B). **Needs the K3-4 release-posture
  decision (Glenn):** real signing + R8 vs dev-only record ("debug-signed
  release is dev-only, Play upload blocked" in the runbook). Laptop
  verify: `flutter build apk --release` + `:vision-app:assembleRelease`,
  install, smoke the 4-point gate on the B160V; 16 KB check per K3-5:
  build the release APK, `unzip -l` it, then for each `.so`:
  `<ndk>/toolchains/llvm/prebuilt/windows-x86_64/bin/llvm-readelf -l
  <lib>.so` and confirm every `LOAD` segment has `p_align` 16384; then
  `zipalign -c -P 16 <apk>`.
- **D10 — Test pyramid tools (K3-6).** `kotlinx-coroutines-test` +
  Turbine deps; migrate the one `Thread.sleep` test to `runTest`.
  Verify: full host gate green; the migrated test asserts the same
  behavior with no `Thread.sleep`.
- **D11 — Hygiene (K1-8 + K1-9 + K1-11, K2-5).** Value classes, `!!`
  removal, KDoc contract, debug-overlay DataStore (`ChecklistStore.kt`,
  `MainActivity.kt` in `debug_overlay`). Fold into nearby PRs.
  Debug-overlay gate: `.\gradlew.bat :debug_overlay:testDebugUnitTest`
  (if the module has a test task; otherwise `:vision-app:testDebugUnitTest`
  + build the overlay).
- **D12 — Room media index (K2-3).** ONLY if Glenn picks option (a)
  (Room index vs filesystem-scan-as-design — his decision). Largest PR in
  this audit. Files: new `MediaDatabase.kt`, `MediaDao.kt`,
  `MediaEntity.kt`, `MediaRepository.kt`; `MediaPipeline.kt` (read-through
  to Room); `ViewerViewModel.kt` (observe Flow via
  `stateIn(WhileSubscribed(5_000))`); `SafDiscovery.kt` (upsert path);
  migration tests with `Room.inMemoryDatabaseBuilder` +
  `MigrationTestHelper`. Laptop gate: `:vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest` + device check on the B160V with a large
  folder.
- **D13 — Docs (K3-9).** Docs-only PR: add the three missing smoke-gate
  legs (cold start, rotation, background return) to
  `S5-DEVICE-RUNBOOK.md` (or a release-gate checklist) with exact `adb`
  commands and pass criteria. Laptop/device verify: run all four legs on
  the B160V and paste results.

---

## Package E — Graphics audit 2 PRs

Source: `vision-engine-android-gfx-audit-2026-12-04.md` (main `b5d0af0`:
0/0/3 MINOR). Zero custom drawing anywhere in the repo (zero
Canvas/drawWithCache/RuntimeShader in Kotlin, zero CustomPainter in Dart,
zero Lottie/Filament) — verified, do not re-litigate.

- **E1 — Busy-state visibility + DCIM flag safety (G-1 + G-2, one PR).**
  Goal: every long-running operation shows progress; the DCIM tab can never
  stick "running" with dead buttons. Files: `erase_screen.dart`,
  `manip_screen.dart` (no change needed — the pattern source),
  `dcim_screen.dart`, `slideshow_screen.dart`, `ViewerScreen.kt`,
  `RenamerScreen.kt`. Fix shape: add the indicator pattern (visible while
  `_running`/`loading`/`executing`, gone after) to every screen that lacks
  it; in `dcim_screen.dart`, wrap `roundTrip` in try/finally so `_running`
  clears and the error is logged even when execute/undo throws (G-2 is the
  same file, same area — fold it in, or a one-line follow-up). Add widget
  tests asserting the indicator appears while running and disappears
  after, and a test that throws inside `roundTrip` and asserts `_running`
  clears. Not covered by PR #15 (its `slideshow_screen.dart` diff adds
  only the duration picker) or PR #14 (its `dcim_rename_service.dart`
  rewrite changes proof/manifest honesty, not the screen's try/finally
  shape). Laptop verification: `flutter test` + `flutter analyze --no-pub`
  in `app/`, full Gradle gate from `native/`, on-device MP4 export and
  large-folder load on the B160V. Merge criteria: all gates green + device
  legs clean.
- **E2 — ViewerDetail pinch-zoom (G-3). ONLY if Glenn calls it.** Capability
  gap, not a defect: ViewerDetail has no pinch-zoom/pan; the detail image
  is a static `FillWidth` image. Files: `ViewerScreen.kt` +
  `ViewerViewModel.kt` (zoom state, `rememberSaveable` per V-M4/K2-2) +
  instrumented test rotating + zooming on the B160V. Laptop verification:
  full Gradle gate + device check (pinch to 2×, pan, rotate, back — image
  returns to fit). Merge criteria: gate green + device check clean. Build
  nothing until Glenn calls it.

---

## Package F — FFmpeg+QA audit 13-item split

Source: `vision-engine-ffmpeg-qa-audit-2026-12-04.md` (main `b5d0af0`:
0 BLOCKER / 2 MAJOR / 12 MINOR). Build order is the audit's, F1 first.
Laptop verification for all: Python — `pytest -q tests/` + `flake8`;
Dart — `flutter analyze --no-pub`, `flutter test` in `app/`,
`dart analyze`, `dart test` in each package; native —
`.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest
:vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/`.
**No Dart/Kotlin CI exists — do not merge Dart/Kotlin PRs on python-only
CI.**

- **F1 — Cloud-erase HTTP contract tests + M3 fix (QAD-2, MAJOR). Do
  first.** It pins the only untested network boundary in the app. Files:
  `erase_service.dart` + new `app/test/erase_service_http_test.dart`
  (local `HttpServer` on port 0). Fix shape: timeout on the request,
  HTTPS-only (reject plain HTTP), validate the response before writing it
  as the output image (any HTTP-200 body is currently written as the
  output image). This is the same work as Package L's M3 half — do once,
  not twice. Laptop verify: `flutter test` in `app/` + device erase
  against a local server on the B160V. Merge criteria: tests green +
  device erase clean. Not covered by any open PR (no PR touches
  `erase_service.dart`).
- **F2 — MP4 export hardening (FFM-1 + FFM-2).** Files:
  `slideshow_service.dart` only (+ a unit test asserting the built
  argument list contains `-movflags +faststart`, `-nostdin`, `-y`).
  Sequence AFTER #15 merges, or fold into #15 before it merges (Glenn's
  call at merge time). Laptop verify: `flutter test` + on-device MP4
  export + `ffprobe -show_format` confirming moov placement / instant
  playback start.
- **F3 — Cancellable MP4 export (FFM-3).** Files: `slideshow_service.dart`
  + `slideshow_screen.dart` (+ widget test: cancel mid-export asserts the
  receipt reports cancelled and the temp dir is gone). Fix shape: cancel
  button → `FFmpegKit.cancel()`, receipt reports cancelled, temp dir
  cleaned. Laptop verify: `flutter test` + on-device export of a large
  photo set, cancel mid-run, confirm the app stays responsive.
- **F4 — Stable Keys + widget tests for the bug screens (QAD-1).** Files:
  the four screen files + `rename_screen.dart` + new
  `app/test/*_screen_test.dart` files. Laptop verify: `flutter test` in
  `app/`. Not covered by #14/#15 (their diffs add zero `Key(` to any lib
  file).
- **F5 — Python boundary matrices (QAP-1).** Files:
  `tests/test_rename.py`, `tests/test_rename_safety.py` only. Add
  `@pytest.mark.parametrize` boundary matrices. No new dep. Verify:
  `pytest -q tests/` (48 → more, still <2 s) + flake8. Fully buildable
  from the VM — if the local model wants a first PR, this is it.
- **F6 — Parity-probe golden replay test (QAP-3).** Files: new
  `tests/test_parity.py` + `golden_cases.json` freshness check. Verify:
  `pytest -q tests/` + manual `python tools/parity_probe.py` on the host
  with Dart. See also Package K (the F6 remainder — Dart-side execute
  comparison — is a separate, larger item).
- **F7 — Native `testTag` hooks (QAP-4).** Files: 3 screen files + 3 test
  files (77 `onNodeWithText` queries → stable `testTag` hooks). Verify:
  full Gradle gate. Not covered by any open PR (#16 touches
  `RenamerScreen.kt` but adds no testTag).
- **F8 — Scripted ADB smoke gate (QAP-5/QAD-5).** Files: new
  `tools/adb_smoke.ps1` + `tools/adb_smoke.sh` + runbook line. Verify: run
  both scripts against the B160V after a clean install. **Decision
  needed (Glenn):** ADB smoke script shape — the exact legs and pass
  criteria are his call; the spec below is the audit's shape, not his
  approval.
- **F9 — Coverage measurement, report-only first (QAP-2).** CI draft
  (browser route — the draft at
  `~/workspace/your_files/vision-engine-ci-gate-draft.yml` already covers
  this: report-only `coverage report`, no ratchet) + one test PR covering
  the `main()` error paths in `rename_camera_prefixes.py` (manifest-write
  failure, execute `OSError`). Laptop verify: `pytest -q tests/` +
  `coverage report`. Ratchet: floor at measured core coverage, raise per
  PR. **Never impose 80 on day one. Decision needed (Glenn):** coverage
  ratchet target — his call.
- **F10 — Debug-overlay unit tests (QAP-6).** Files: new files under
  `native/debug_overlay/src/test/`. Verify: Gradle gate.
- **F11 — CI gate honesty draft (QAD-3).** Workflow draft for Glenn's
  browser route (token-blocked) — failure artifacts, SHA pins,
  concurrency. **Already written:**
  `~/workspace/your_files/vision-engine-ci-gate-draft.yml` (YAML-valid,
  pins resolved live 2026-12-05). No laptop verification beyond YAML
  validation + a `gh workflow view` after he applies it. (K3-3's PR plan
  #8 is a *new* native/Flutter workflow, not a fix to this one —
  different item, see D8.)
- **F12 — Dependency comment correction (FFM-4).** One-line docs fix in
  `app/android/build.gradle.kts` (the stale comment misstates which
  native FFmpegKit binary is pinned). Fold into F2 or land alone. Laptop
  verify: `flutter build apk --debug` (or at least a Gradle sync)
  confirms the mirror comment still matches the resolved artifact.
  **Laptop check still open:** whether the Google Maven mirror is still
  needed for `ffmpeg-kit-full-gpl:2.3.0` — answer it in this PR's body.
- **F13 — Branch protection (QAD-4, MAJOR).** NOT a PR — repo-settings
  change, Glenn-side: required check `build` on `main`. Verified live
  2026-12-04: `gh api .../branches/main/protection` returns 404. Every
  green checkmark so far has been process discipline, not enforcement.

---

## Package G — 10-pack audit 4-PR split

Source: `vision-engine-kotlin-10pack-audit-2026-12-04.md` (main `8ffc585`:
0/0/4 MINOR). Build order is the audit's, G1 first.

- **G1 — Debug StrictMode tripwire (P8-1). Do first.** Files:
  `MainActivity.kt`. Fix shape: enable StrictMode in debug builds so
  live Main-thread disk I/O trips the log. Laptop verification:
  `.\gradlew.bat :vision-app:testDebugUnitTest` + device run showing the
  violation logged on folder pick. Merge criteria: gate green + violation
  visible on device.
- **G2 — `onTrimMemory` eviction (P8-2).** Files: `ViewerViewModel.kt` +
  `AppRoot.kt`. Fix shape: evict the thumbnail cache and decoded bitmaps
  when the app backgrounds. Laptop verification:
  `.\gradlew.bat :vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest` + a device background/foreground check
  that the cache empties (logcat or the debug overlay).
- **G3 — Typed folder-picker contract (P5-1).** Files: `AppRoot.kt` +
  `SafPicker.kt`. Fix shape: replace the untyped
  `StartActivityForResult` contract + hand-built Intent with
  `ActivityResultContracts.OpenDocumentTree()`. Laptop verification:
  `.\gradlew.bat :vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest` + device pick-a-folder smoke on the
  B160V.
- **G4 — `am kill` process-death test (P5-2).** Docs-only PR (or a runbook
  entry in the existing S5 device-runbook): record the three-screen
  `am kill` results. Laptop verification is the device run itself, pasted
  into the PR body. (The `am kill` process-death test has never been run
  or documented — this PR is the run, not code.)

---

## Package H — C-M4 demotion pass (Python + Dart)

**Goal:** `buildPlan` must never plan a rename that cannot execute. Today
it plans them (C-M4, Dec-4 audit); the failure then surfaces at execute
time as an error instead of at plan time as a skip.

**Exact files:** `rename_camera_prefixes.py` (`build_plan`),
`packages/rename_core/lib/src/plan.dart` (Dart `buildPlan`), plus their
tests (`tests/test_rename.py` / `tests/test_rename_safety.py`,
`packages/rename_core/test/plan_test.dart`).

**Fix shape:** in both implementations, when a candidate cannot execute
(destination unwritable, destination is a directory, rename would cross
the plan's own containment rules — enumerate the concrete unexecutable
conditions from the execute path, do not invent new ones), demote it from
`planned` to the skipped set with a reason string (same shape as the
existing `skippedCollision` / `skippedRows` entries), so the plan's
`toRename` count only ever counts executable renames. Mirror the two
ports exactly — the Python side is canonical; the Dart side must match
it, and the parity probe's plan comparison is the check that they do.
Add a test per side: a candidate that cannot execute appears in skipped
with its reason and never in `planned`. Python side is verifiable here
(`pytest -q tests/` + flake8 + manifest regen); Dart side by code reading
+ the laptop gate.

**Laptop verification:** Python suite green; `dart analyze` / `dart test`
in `packages/rename_core`; `flutter test` in `app`. **Merge criteria:**
both ports green + parity probe plan comparison passes on the new cases.
**Note:** C-M4 was also in the Dec-4 proposed split item 3 (rename
ordering + manifest/proof integrity) — that split item is bigger than
this package; this package is the C-M4 slice only.

---

## Package I — Dart undoOrder port (dependency-order undo)

**Goal:** give the Dart undo path the same dependency-order replay the
Python side already has, so a chained batch undoes fully on the Flutter
side too.

**Direction note (read before building):** Dart already HAS `undoOrder`
(`packages/rename_core/lib/src/manifest.dart:113` — plain
`rows.reversed.toList()`, tested, used by
`local_rename_adapter.dart:108`). Python's `undo_from_manifest`
(`rename_camera_prefixes.py:329`) does NOT plain-reverse: its docstring
explains why plain reversal restores only 1 of 2 chain rows (a row whose
original name is still occupied by another pending row waits until that
row vacates it). So the port direction is **Python → Dart**, not the
reverse — the Python side already has the stronger algorithm and there is
nothing to port to it. If the original task meant the opposite direction,
it is already done; verify and close it instead of building.

**Exact files:** `packages/rename_core/lib/src/manifest.dart`
(`undoOrder`), `app/lib/adapters/local_rename_adapter.dart` (`undoRows`),
`packages/rename_core/test/manifest_test.dart`,
`app/test/rename_flow_test.dart`.

**Fix shape:** replace/augment Dart's plain-reversal `undoOrder` with the
dependency-order algorithm from Python's `undo_from_manifest` (port
faithfully — same wait-until-vacated rule, same error reporting for rows
that can never restore). Keep the `undoOrder` name and its existing test;
add a test proving a 2-chain batch undoes fully (both rows restored),
which plain reversal fails.

**Laptop verification:** `dart test` in `packages/rename_core`;
`flutter analyze --no-pub` / `flutter test` in `app`. **Merge
criteria:** both green + the 2-chain test passes. No Python CI signal
(the Python side is untouched).

---

## Package J — Python F15 minors — BLOCKED, do not invent

**Status:** there is NO F15 in any audit report on disk. The Dec-4
adversarial audit's Python track is F1–F7 (F1 gate, F3 collision, F4 undo
KeyError, F5 unwired probe, F6 plan-only probe, F7 CLI-flag tests). A
workspace-wide grep for "F15" across all Vision-Engine audit reports
returns zero hits. **Do not invent an F15.** The builder must locate the
reference in the parent conversation's remaining-work list (it may be a
typo for F1–F5, or a Flutter M15) and, if it cannot be sourced, close
this package as unresolvable rather than building a guess. The closest
real items are already spec'd elsewhere: F4 (undo KeyError — verify it is
still open; PR #13 may have covered it), F5 (probe unwiring — see
Package K / F6), F7 (CLI-flag tests — fold into Package F5's parametrize
PR if still open).

---

## Package K — Parity completion (F6 remainder)

**Goal:** finish what F6 started. The parity probe is plan-only, 6 cases,
no recursive/symlink/execute-vs-Dart (Dec-4 audit). The plan half is now
covered (MCP-1 #26 added the `RenameEntry.isSymlink` field + the Dart
`symlink_destination` comparison; the probe's Dart comparison for that
case must PASS on the laptop). What remains is the **Dart-side execute
comparison**: run a plan through the Dart executor and through the Python
executor on identical synthetic trees and compare the resulting trees +
manifests, not just the plans.

**Exact files:** `tools/parity_probe.py`, `tools/golden_cases.json`,
`tests/test_parity.py` (new — see Package F6, which is the golden-replay
test half of this work), `packages/rename_core/` executor path,
`app/lib/adapters/local_rename_adapter.dart`.

**Fix shape:** extend the probe with an execute leg: for each golden case
(extend beyond the current 6 — add recursive + symlink + chain cases),
build the plan in both implementations, execute both in sandboxed
synthetic dirs, and compare (a) the resulting file trees, (b) the
manifest CSVs row-for-row. Wire the probe into a test (`tests/test_parity.py`)
and document the manual host run (`python tools/parity_probe.py` with
Dart available). The `RenameEntry` symlink field half is DONE by #26 —
do not rebuild it; verify it instead.

**Laptop verification:** `pytest -q tests/` + manual probe run on the
host with Dart; `dart test` in `packages/rename_core`. **Merge criteria:**
probe execute leg green on all golden cases; the golden-case count and the
new cases recorded in the PR body. **Note:** the probe needs a Dart
toolchain, so the execute leg is laptop-only; the golden-replay test
(F6) is the CI-visible half.

---

## Package L — Eraser honesty + cloud hardening (Flutter M2 + M3, QAD-2)

**Goal:** the eraser must never report success for work it did not do, on
either path. (Dec-4 audit items M2/M3; FFmpeg+QA QAD-2 is the same M3 work
— do once, see Package F1.)

**Exact files:** on-device eraser (ML fallback path — find the border
flood-fill substitution), `erase_service.dart` + new
`app/test/erase_service_http_test.dart` (local `HttpServer` on port 0),
erase screen(s).

**Fix shape:**
- **M2 (on-device):** surface the fallback or remove it. Either the
  eraser reports "model unavailable — fell back to border fill" honestly
  in the receipt/UI, or the fallback path is deleted and the eraser
  reports failure when the model is unavailable. Never silently
  substitute and report success. Glenn's preference between
  surface-vs-remove is a build-time question for him — ask before
  choosing; the default if he does not answer is SURFACE (less
  destructive).
- **M3 (cloud):** timeout on the request, HTTPS-only (reject plain HTTP),
  validate the response before writing it as the output image. Same as
  Package F1 — one PR covers both packages; do not file two PRs.
- **QAD-2 (contract tests):** the tests from F1 pin the M3 fix.

**Laptop verification:** `flutter test` in `app/` + device erase against
a local server on the B160V (cloud path) + device erase with the model
unavailable (on-device path). **Merge criteria:** both paths report
honestly in receipts; tests green. **Decision needed (Glenn):** DCIM leg
+ INTERNET permission (needs ADR-012 and a device check — see Decisions).
Do not assume the cloud eraser works or is broken; the device check in
this package is the evidence.

---

## Package M — Cancellation hygiene rescoped (K1-2 + K1-3 + K1-12)

**Goal:** the one mechanical cancellation PR. Same PR as Package D1 — build
once. *Replaces the Dec-4 proposed PR #5 as specified.*

**Exact files:** the renamer/pipeline loop sites + the five renamer
`CancellationException` swallow sites (see below).

**Fix shape:** (1) one rethrow where a catch swallows
`CancellationException`; (2) `ensureActive()` in the three loops
(rename + pipeline loops); (3) log the silent catches that remain
deliberately silent. **Correction to the Dec-4 audit (do not
re-litigate):** C-M8/R-M8 overstated the swallow count — 51 generic
catches exist repo-wide, but exactly **1** live `CancellationException`
swallow is at `RenamerViewModel.exportManifest:410` (the Kotlin audit
re-verified this; the ~20 pipeline sites in C-M8 are the same mechanism
counted a second way — the PR must enumerate the sites it actually
changes, not quote 51 or 20). Narrow the catches; do not blanket-rethrow.

**Laptop verification:** full Gradle gate from `native/` + a test
asserting a cancelled load/execute stops after the current item.
**Merge criteria:** gate green + cancellation test passes. Low risk,
mechanical.

---

## Package N — Viewer restore path + pipeline correctness

**Goal:** the viewer stops stranding records and the pipeline stops
failing whole pages on single-item errors.

**Exact files:** `ViewerViewModel.kt` (`restoreThumb`, record updates),
`MediaPipeline.kt`, `SafDiscovery.kt`, `ExifReader.kt`,
`ThumbnailCache` (`Cache.kt`), video probe path, `ViewerScreen.kt`
(V-M4 — see below).

**Fix shape, item by item (Dec-4 audit):**
- **V-M1:** `restoreThumb` failure strands a record at `ready` + null
  bitmap forever. Fix: on failure, move the record to a failed state
  with a retry affordance instead of stranding it.
- **V-M3:** `restoreThumb` has no non-cancellation catch (throw escapes
  into `LaunchedEffect`). Fix: catch, log, and fail the record as in V-M1.
- **C-M1:** video GPS never parses (ISO 6709 regex rejects the real
  trailing-slash form). Fix the regex to accept the trailing-slash form;
  add a test with a real trailing-slash GPS string.
- **C-M5:** file-path thumbnails `readBytes()` the whole file with no cap.
  Fix: cap the read (stream + size limit) and fail cleanly over the cap.
- **C-M6:** SAF discovery fails entirely when a provider omits any
  "optional" column. Fix: tolerate missing optional columns (default
  them) instead of failing the whole discovery.
- **C-M7:** `ExifReader` never reads sub-IFD dimension/date tags. Fix:
  read them; add a test with a fixture carrying sub-IFD tags.
- **C-M9:** `ThumbnailCache` not thread-safe, shared across two
  concurrent IO paths. Fix: make it thread-safe (this is a prerequisite
  for Package D3 — do it here first or inside D3, not twice).
- **C-M10:** video probe exceptions abort the whole page. Fix: catch per
  item, mark that item failed, continue the page.
- **V-M4 (from the Kotlin audit's V-M4/K2-2 note):** `repickTarget`/`tab`
  are `remember`, not `rememberSaveable` — they do not survive
  process death. Fix as part of this package or fold into D6.
- **V-M2 (warnings computed but never shown) and V-m6/m7:** fold into
  this package if the fix is in the same files; otherwise file as a
  follow-up note, not a second PR.

**Laptop verification:** full Gradle gate + a page-load test with one
bad video item asserting the rest of the page still loads. **Merge
criteria:** gate green + the per-item-failure test passes.

---

## Package O — Release gate + unwired cleanup

**Goal:** the release is gated (or honestly recorded as ungated) and the
dead code is wired or deleted — by decision, not by drift.

**Exact files:** release config (`build.gradle.kts` files, manifest),
`ExifOps` (zero production callers), grant-health refresh path, rename
templates, library pipeline, `SESSION_HANDOFF.md` / runbook (M4/M6/M13/
M14 doc halves), debug overlay (R-M9–M11).

**Fix shape, item by item:**
- **C-M11 — release gate entirely absent (R8 off, no shrinking, no 16 KB
  check).** This is the same work as Package D9 — do once, in D9, not
  twice. This package covers only the gate's *documentation* half if D9
  lands first: record the gate (or its deliberate absence) in the runbook.
- **C-M12 — `ExifOps` has zero production callers.** Wire-or-delete
  (Glenn's decision — see Decisions). Either a production caller is
  added with a test, or the file is deleted. No third option.
- **C-M13 — grant health never refreshed, refresh API dead.** Wire the
  refresh API into the grant lifecycle or delete it; add a test asserting
  a lost grant is detected on next launch.
- **M4 — rename templates orphaned *and* single-file-only (zero callers;
  N−1 collide by construction).** Wire-or-delete (Glenn's decision).
- **M6 — library pipeline has no production caller (384 lines, tests
  only).** Wire-or-delete (Glenn's decision).
- **M7 — settings honoured by exactly one of three rename entry points
  (DCIM tab uses hardcoded defaults).** Wire the settings through all
  three entry points (or delete the settings surface). Same decision
  family as M4/M6 — ask with the PR, do not assume.
- **M13 — MethodChannel handlers do file I/O on the UI thread.** Move
  the I/O off the UI thread (background dispatcher) with a test.
- **M14 — test gaps that hide the above.** The tests added by the other
  items in this package are the M14 fix; no separate PR.
- **R-M9–M11 — debug overlay:** auto-check results never reach UI,
  `focus_offline`/`launch_offline` false positives, concurrent runs
  clobber results. Fix the result plumbing (results reach the UI, one
  run at a time or last-write-wins documented) + tests.
- **R-M12 — no sealed UiState (13 parallel StateFlows).** Same work as
  Package D5 — do once, in D5.
- **R-M13 — discovery flat-only, picker defaults to Pictures not
  DCIM/Camera.** Change the picker default to DCIM/Camera (or record why
  Pictures is correct — Glenn's call if contested).
- **R-M14 — plan list is an unbounded `Column`, not a keyed `LazyColumn`.**
  DONE by merged PR #32 (PERF-5) — verify, do not rebuild.
- **R-M15 — `skippedRowsFor` re-parses collision reasons out of display
  strings.** Carry the reason as data from the plan instead of parsing
  the display string.
- **Python F8 (from the Dec-4 split item 8):** the Python half of the
  unwired cleanup — enumerate it from the code at build time; if F8 is
  already covered by merged PRs, record that and close it.

**Laptop verification:** full Gradle gate + `flutter test` for the Dart
halves. **Merge criteria:** gate green; every wire-or-delete item has
Glenn's decision recorded in the PR body (decision or deletion — never
silent).

---

## Package P — Final re-freeze step (PROPOSAL, not Glenn's decision)

**Goal:** after ALL code PRs merge, re-freeze the reference honestly at
the reconciled head. The standing recommendation is to re-freeze honestly
rather than retire (reversible) — but this is a proposal, NOT Glenn's
decision. Build nothing here until he calls it.

**Exact steps (in order):**
1. Confirm zero open code PRs and main CI green.
2. Create and push the real `flutter-final-v2` tag at the reconciled head
   (the tag was never created; `4055119` doesn't exist — do not reference
   it as if it does).
3. Regenerate the manifest from the tagged tree with normalized hashing
   (`python tools/make_reference_manifest.py`), verify exit 0
   (`python tools/verify_reference.py`, `make_reference_manifest.py
   --check`, `pytest -q tests/`).
4. Amend `docs/parity-mp8.md:8-11` to record the re-freeze (tag, head,
   date, manifest file count).

**Merge criteria:** tag exists on the remote at the reconciled head;
manifest verifies exit 0 from the tagged tree; `parity-mp8.md` amended.
**If Glenn instead calls retire:** delete the tag-creation step, record
the retirement decision in `parity-mp8.md`, and close this package.

---

## Package Q — G2 real-shot read-only smoke (Glenn-side)

**Goal:** the last open G2 item. Everything else in G2 is done (S1 MP6
accepted 2026-11-17 for the B160V scope, 13/13 instrumented).

**Fix shape:** none — this is an operator run, not code. Glenn (or the
local model with him present) runs the real-shot read-only smoke per the
S5 device runbook and pastes the results (operator paste; never
committed). The smoke asserts the viewer/grid path over real camera
shots without writing anything. **Do not commit the results, the shots,
or any device output.** When the paste lands, stamp G2 closed in the
docs (Package F11 / docs reconciliation covers the stamping).

---

## Package R — S6 (MP8 parity + MP9 Flutter retirement)

**Goal:** close S6 honestly. **Requires Glenn's nod — do not start.**

- **MP8 parity:** record the parity completion (Package K) in the docs;
  MP8 is done when the probe's execute leg is green (Package K merge
  criteria).
- **MP9 Flutter retirement:** MP9's "delete `app/`" needs Glenn's
  explicit decision. The Flutter stack is ACTIVE (PRs #14/#15/#26/#27/#28
  all touch it; the Dart/Flutter handbook just landed as #34). Do not
  delete anything, do not spec the deletion, until he explicitly calls
  it. If he calls retire, the spec is: delete `app/` + `packages/` +
  Flutter references in CI/docs, re-freeze the manifest, and record the
  retirement in `docs/parity-mp8.md`. If he calls keep, record that and
  close MP9.

---

## Decisions still Glenn's (build nothing on them)

1. **Frozen reference: re-freeze honestly or retire?** (Package P.)
2. **MP9 vs active Flutter stack.** (Package R.)
3. **Templates / library pipeline (Flutter M4/M6) — wire or delete?**
   (Package O.)
4. **DCIM leg + INTERNET permission — needs ADR-012 and a device check.**
   Do not assume the cloud eraser works or is broken. (Packages L, F1.)
5. **LICENSE** — his alone.
6. **Kotlin-audit decisions:** K2-3 Room index vs filesystem-scan-as-
   design (D12); K2-1 vs PR #16 sequencing (D2 after #16 — already
   decided by sequencing, but the scope is his); K2-2 restore scope
   (auto-restore vs selection-only, D6); K3-1 applicationId (distinct now
   vs mutually-exclusive-by-record, tied to MP9); K3-4 release posture
   (real signing + R8 vs dev-only record, D9).
7. **FFmpeg+QA decisions:** branch protection (F13); coverage ratchet
   (F9); cloud-erase hardening split (F1/L — surface-vs-remove for M2);
   ADB smoke script shape (F8); MP4 hardening fold-into-#15 vs follow-up
   (F2); pinch-zoom capability (E2).
8. **Media3 Transformer migration; contact sheets / waveform previews
   for the viewer** (spec notes in the FFmpeg audit, not findings — no
   build until he calls them).
9. **Kotlin-audit further decisions (from the audit's list):** K2-3 (see
   6); the K3-1 applicationId decision gates D7's versioning rule; the
   K3-4 decision gates D9.
10. **Eraser M2 surface-vs-remove** (Package L) — ask before choosing;
    default SURFACE if he does not answer.

---

## Sources

- `~/workspace/your_files/vision-engine-perf-mcp-ffmpeg10pack-audit-2026-12-04.md`
  (47,766 bytes; the Perf/MCP/FFmpeg-10pack audit — PERF-1–5, MCP-1–3,
  FF10-1) + track findings `~/workspace/ve-audit-perf-1-findings.md`,
  `~/workspace/ve-audit-mcp-1-findings.md`,
  `~/workspace/ve-audit-ff10-1-findings.md`.
- `~/workspace/your_files/vision-engine-adversarial-audit-2026-12-04.md`
  (Dec-4 deep audit — C-M/R-M/V-M/M/F findings, Docs M1–M22).
- `~/workspace/your_files/vision-engine-kotlin-handbook-audit-2026-12-04.md`
  (Kotlin audit, 13-PR plan).
- `~/workspace/your_files/vision-engine-android-gfx-audit-2026-12-04.md`
  (Graphics audit, G-1–G-3).
- `~/workspace/your_files/vision-engine-ffmpeg-qa-audit-2026-12-04.md`
  (FFmpeg+QA audit, 13-item split).
- `~/workspace/your_files/vision-engine-kotlin-10pack-audit-2026-12-04.md`
  (10-pack audit, P5-1/P5-2/P8-1/P8-2).
- `~/workspace/your_files/vision-engine-ci-gate-draft.yml` (PERF-3/QAD-3/
  QAP-2 workflow draft — already written, YAML-valid).
- Open PRs #14/#15/#16/#26/#27/#28/#29/#30/#32 (drafts, CI-pass on heads
  listed above, laptop gates pending). Merged PRs #19–#25, #31, #33, #34.
- Main at handoff: `4d08677`, Python suite 48 passed, manifest 338 files.

## Still unverified — do not claim done

- S4 stage (b) copied/quarantined DCIM run; S4 stage (c) live DCIM (needs
  Glenn's separate explicit go-ahead); S3 revoke-then-re-pick device
  proof; parity probe end-to-end on the host (needs Dart); Moto G
  coverage (all device evidence is B160V); cloud-erase INTERNET
  permission (device check needed); process-death graceful degradation
  (P5-2 `am kill` test never run); all Dart/Kotlin code in PRs
  #14/#15/#16/#26/#27/#28/#29/#30/#32 (no toolchain on the VM — laptop
  gates pending); K3-5 16 KB alignment for the Flutter shell's `.so`
  libs (laptop `llvm-readelf`/`zipalign` check); whether the Google Maven
  mirror is still needed for `ffmpeg-kit-full-gpl:2.3.0` (FFM-4's laptop
  build check).
