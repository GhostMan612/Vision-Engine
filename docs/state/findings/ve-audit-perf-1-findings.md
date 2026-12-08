# Vision-Engine performance-profiling audit — Pack 2/8 (Android) + Pack 6/9 (Python) track — 2026-12-04

**Head:** main `8ffc585` ("docs(handbooks): add Kotlin Android master handbook set (#17)")
**Lens:** Performance Profiling Complete 10-Pack Masterbook notes, `~/workspace/research_notes/performance-profiling-master-handbook-notes.md` (1,119 lines, undated; era anchors: Compose strong skipping 2.0+, Macrobenchmark/Microbenchmark, `ReportDrawnWhen`, sqlite-vec, Tracy, k6, pytest-benchmark). Fit here per the notes: Pack 2 Perfetto/Trace/Jank (Android half only), Pack 8 GPU/Compose (Android half only — the Compose halves do NOT apply to the Flutter UI), Pack 6 Python scripts, Pack 9 Python benchmarks. Pack 1 (measure-first discipline) is the lens for all of it; Pack 10's 15-row decoder applies where its rows have a call site.
**Method:** read-only. Worktree `~/workspace/ve-audit-perf-1` (detached at `8ffc585`). Nothing cloned, fetched, edited, committed, or pushed. Worktree verified clean at the end (`git status --porcelain` empty). Every claim verified by reading the file at head or by grep.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 5 MINOR new findings.** No data-loss or correctness issue: every new finding is an unmeasured behavior or a wasted-recomposition shape, and each names the concrete behavior it would catch. The book's unsourced ranges (3–10x debug distortion, 300–600 ms stutter, ±10–15% runner variance, 20% thresholds) are cited nowhere as facts about this repo.

## Baseline facts (grep evidence — read before the findings)

- **No perf number exists anywhere in the repo.** Whole-tree grep (excluding `.git`, excluding handbook notes) for `framestats|TotalTime|gfxinfo|dumpsys meminfo|perfetto`: **0 hits**. Docs + blueprints grep for `TotalTime|framestats|p95|p99|benchmark|flamegraph|perfetto|gfxinfo|py-spy|scalene|cProfile`: **1 hit** — and it is an admission of no measurement (see PERF-1).
- **Zero Perfetto instrumentation:** `profileable`: **0 hits** in `native/` + `app/`; `androidx.tracing`: **0 hits**; no `tracing` dependency in any `build.gradle.kts`.
- **Zero in-app frame measurement:** `JankStats|FrameMetrics`: **0 hits** (still-open gap with no source in any set — notes correction 10; NOT filed, see below).
- **Zero benchmark harness:** `benchmark|BenchmarkRule|pytest-benchmark|Microbenchmark|Macrobenchmark` across `*.kt` / `*.kts` / `*.py` / `*.yml` / `*.md` (excluding handbook): **1 hit** — the same ADR-010 admission. No `baseline-prof.txt`, no benchmark module.
- **Zero C++ source:** `*.cpp` / `*.c` / `*.h` / `CMakeLists.txt`: **0 files** (Pack 5 N/A).
- **Zero SQLite/Room:** `sqlite3|androidx.room|@Entity|@Dao|RoomDatabase` in Kotlin + `import sqlite3` in Python: **0 hits** (Pack 7 N/A).
- **Zero async/server Python:** `asyncio|aiohttp|FastAPI|fastapi|uvicorn`: **0 hits** in `*.py`; `py-spy|scalene|cProfile|snakeviz|memray`: **0 hits** in docs/tools (Pack 6 server half N/A).
- **Zero `@Immutable`:** **0 hits** in `native/` + `app/`; strong skipping not enabled: `strongSkipping`: **0 hits**.
- **Zero thermal/overdraw surface:** `addThermalStatusListener|ThermalStatus|PowerManager`: **0 hits**; `.blur|CompositingStrategy|Offscreen`: **0 hits** (Graphics audit's zero-custom-drawing verdict holds).
- **Zero LeakCanary:** **0 hits** in `native/` + `app/`.
- **Zero `ReportDrawnWhen` / `reportFullyDrawn`:** **0 hits**.
- **Main manifest has zero providers** (`native/vision-app/src/main/AndroidManifest.xml` declares only `MainActivity`, launcher, `exported=true`). No `Application` class exists (`: Application()`: **0 hits**); `MainActivity.onCreate` is trivial (`enableEdgeToEdge()` + `setContent { AppRoot() }`).
- **Viewer grid IS keyed:** `ViewerScreen.kt:148-153` — `items(records, key = { it.record.source.id })`. Sound (decoder row 13's key half).
- **Python `build_plan` is O(n) by inspection** (`rename_camera_prefixes.py:154-216`): one pass over entries; all membership checks are set lookups (`candidate_sources`, `staying_paths`, `seen_destinations` are `set[Path]`); sort is O(n log n). No quadratic path.
- **No HTTP server:** `k6|http.server|Flask|uvicorn` in Python/YAML: **0 hits** (k6 N/A).

---

## New findings

### PERF-1 — MINOR — No performance baseline anywhere (Pack 1)

**Rule (Pack 1 §1.1, Golden Rule 1):** "Measure Before Guessing — capture a baseline flamegraph before touching code." Loop: baseline (release build, p50/p95/p99) → sample → isolate → verify (A/B benchmark, lock it in CI).
**Evidence:** no recorded cold-start time, frame-time percentile, benchmark result, flamegraph, or Perfetto trace exists anywhere in the repo — the whole-tree grep above returns zero hits outside the handbook notes themselves. The single docs hit is an explicit admission of no measurement: `blueprints/decisions/ADR-010-phase4-4a-ondevice.md:31` — "GPU/CPU latency and edge quality are not benchmarked against BP-04's <5 s/preview bar; no quality claim is made." No `baseline-prof.txt` (artifact itself is K3-8, duplicate — see below), no Macrobenchmark module, no benchmark of any kind.
**Why MINOR, not MAJOR:** nothing is proven slow. The cost of this gap is that every perf claim in the repo (including this audit's PERF-4/PERF-5) is unquantified — the audit can name the mechanism but not the wall-clock cost. It is the precondition for all other perf work, not a defect in the shipped app.
**Fix shape:** one measurement PR, no behavior change: (1) on the B160V, release APK, run `adb shell am force-stop com.visionengine`, `adb shell am start -W -n com.visionengine/.MainActivity` and record TotalTime; scroll the viewer grid 10 s, run `adb shell dumpsys gfxinfo com.visionengine framestats` and record the frame-time percentiles; run `adb shell dumpsys meminfo com.visionengine` and record Total PSS/RSS; (2) write the three numbers into a new `docs/perf-baseline.md` with device, APK version, and date; (3) add the Pack 3 Macrobenchmark cold-start test (`StartupTimingMetric`, `CompilationMode.Partial()`, 5 iterations) as the repeatable mechanism so the numbers can be re-taken. Add `ReportDrawnWhen` in the same PR only if the Macrobenchmark test needs a TTFD signal — there is no splash screen, so TTID (StartupTimingMetric) is the metric; do not add TTFD signaling with no consumer. Do NOT generate the Baseline Profile in this PR — that is K3-8's PR.
**PR plan:** "perf baseline + Macrobenchmark cold-start test" — new `benchmark` module (or `macrobenchmark` module) + `docs/perf-baseline.md`; laptop verification is the device run itself (paste the three numbers into the PR body). Thresholds: none imposed — record the measured numbers; ratchet later (QA notes' rule).

### PERF-2 — MINOR — App is uninstrumented for Perfetto: no `<profileable>` tag, no `androidx.tracing` slices (Pack 2, decoder row 4)

**Files:** `native/vision-app/src/main/AndroidManifest.xml` (no `<profileable android:shell="true" />` inside `<application>`); no `androidx.tracing` dependency in any `build.gradle.kts`; zero `trace()` slices in main Kotlin.
**Rule (Pack 2 §2.2):** add `<profileable android:shell="true" />` so Perfetto and Android Studio can profile non-debuggable release APKs with full ART speed — "without it, Perfetto won't attach to a release APK" (Pack 10 decoder row 4). Add zero-overhead custom slices via `androidx.tracing.trace("name") { ... }` so hot work shows up on the app's Perfetto track.
**Evidence:** all three absences verified by grep (0 hits each). The concrete unmeasured behavior: viewer-grid scroll jank and thumbnail page-load stalls cannot be attributed to Main (`Choreographer#doFrame`) vs RenderThread (`DrawFrame`) — the two causes have opposite fixes (move I/O off Main vs downsample/overdraw), and today there is no trace that distinguishes them. The release APK is also unprofileable as shipped (`isMinifyEnabled = false`, K2 — but even a future minified release would stay unprofileable without the tag).
**Fix shape:** (1) add `<profileable android:shell="true" />` to the manifest's `<application>`; (2) add `implementation("androidx.tracing:tracing:1.2.0")` to `vision-android` (verify the current pin at build time — no pin is printed in the book); (3) wrap the three hot paths in `trace()` slices: `MediaPipeline` page load, `PhotoThumbs`/`VideoFrames` thumbnail decode, `RenamerViewModel.execute`; (4) capture a 10 s Perfetto trace on the B160V (`adb shell perfetto -o /data/misc/perfetto-traces/trace.pftrace -t 10s sched freq idle am wm gfx view binder_driver hal dalvik`, open in ui.perfetto.dev) and record Expected vs Actual Timeline in the PR body.
**PR plan:** "Perfetto instrumentation (profileable + trace slices)" — `AndroidManifest.xml` + `vision-android/build.gradle.kts` + the three hot-path files; laptop verification `.\gradlew.bat :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest` + the device trace capture.

### PERF-3 — MINOR — No performance benchmark or CI perf gate exists (Pack 9)

**Rule (Pack 9 §9.1, §9.4; Golden Rule 10):** "Gate Deterministic Metrics — block CI on alloc/query regressions + nightly p95." Warmup → measure (N iterations, p50/p95) → CI trend; wall-clock fluctuates on shared runners, so heap-allocation counts and query counts are the hard PR blockers and wall-clock p95 trends nightly.
**Evidence:** zero benchmark harness of any kind (see baseline facts): no Microbenchmark module, no `BenchmarkRule`, no pytest-benchmark in `tests/` or CI, no alloc-count or query-count assertion anywhere. The Python suite (44 tests) asserts correctness only; the native suite (277 @Test) asserts correctness only. `python-app.yml` runs `pytest -q tests/` with no benchmark step.
**Why MINOR, not MAJOR:** there is no perf regression history to guard against — nothing has ever been measured (PERF-1), so a gate today would have no baseline to compare against. The gate is the second step, not the first.
**Fix shape (two halves, one PR or two — do the Python half first, it runs on host CI):** (1) Python: add `pytest-benchmark` (pin it — it is not currently a dependency) and two benchmark tests, `test_benchmark_build_plan` (1,000-file synthetic dir through `build_plan`) and `test_benchmark_manifest_verify` (manifest verify over the same dir), report-only in CI first (`--benchmark-save=main`, no `--benchmark-compare-fail` until a baseline exists); (2) Android: add a `:benchmark` (Microbenchmark) module with one `BenchmarkRule.measureRepeated` test on the thumbnail decode hot path (`PhotoThumbs.decodeThumbnail` over a fixture JPEG, with the dead-code-elimination guard — consume the result, `error("unreachable")` if empty), run on device nightly, NOT as a PR gate. Thresholds: none imposed day one — the book's spread (alert > 15% drift, `--benchmark-compare-fail=mean:20%`, 20–25% on shared runners, 20% p95 margin) is unreconciled; pick one per context (nightly trend vs CI gate) and write it down when the baseline lands. k6 is N/A — no HTTP server exists in this repo.
**PR plan:** "perf benchmarks (pytest-benchmark + Microbenchmark module)" — `tests/test_benchmarks.py` (new) + `.github/workflows/python-app.yml` (report-only step — **workflow file needs the browser route**; this VM's token lacks `workflow` scope) + new `:benchmark` module; laptop verification `pytest --benchmark-only` + `./gradlew :benchmark:connectedBenchmarkAndroidTest` on the B160V (device leg is Glenn-side).

### PERF-4 — MINOR — `ViewerRecord` is an unstable Compose parameter, so `ViewerCell` can never skip (Pack 8, decoder row 13)

**Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt:37-42` (`ViewerRecord`); `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt:148-153` (keyed grid) and the `ViewerCell(viewerRecord = ...)` call site.
**Rule (Pack 8 §8.2):** "Compose stability: standard `List<T>` is UNSTABLE! Wrap or annotate `@Immutable`." A data class is stable only if every property is a stable type; an unstable parameter forces the composable to re-execute whenever the parent recomposes — Layout Inspector shows 0 skips.
**Evidence:** `ViewerRecord` holds `thumbBitmap: Bitmap?` (`android.graphics.Bitmap` is a platform class — unstable for the Compose compiler) and, via `record: MediaRecord`, `warnings: List<String>` (`MediaRecord.kt:13` — standard `List`, unstable per the book). Every other field in the tree is stable (`MediaSource`: Strings/Longs/enums; `PhotoMeta`/`VideoMeta`: `MetaField<String|Double|Long>` data classes; `ThumbInfo`: String/Int/enum). Zero `@Immutable` in `native/` + `app/`, and strong skipping is not enabled (`strongSkipping`: 0 hits), so nothing rescues the skip. The exposure is concrete and quantified by an already-filed finding: K1-6 (duplicate, see below) shows the record list is copied and re-emitted once per record — 50 emissions per page — and on every emission every visible cell re-executes (each doing `bitmap.asImageBitmap()` + `Image` recomposition), because the new `ViewerRecord` instance is unstable. **Even after K1-6's batched publish lands (one emission per page), one emission still re-executes every visible cell** — K1-6 fixes the emission count, not the skipping; this finding is the complementary half, not the same finding.
**Why the `@Immutable` promise is defensible here (verified, not assumed):** updates are copy-on-write — every record update creates a new `ViewerRecord` instance (K1-6's `map` copies); zero post-publish pixel mutation — grep for `setPixel|eraseColor` in main Kotlin: **0 hits**; `recycle()` calls in `PhotoThumbs.kt`/`VideoFrames.kt` are on intermediate bitmaps before publish (decoded/rotated/scaled intermediates), never on a published record's bitmap.
**Fix shape:** annotate `ViewerRecord` (and `ViewerCounts`, whose `warnings: List<String>` is the same instability, `ViewerViewModel.kt:44-50`) with `@Immutable`, with a one-line comment recording the promise (records are built once, never mutated; bitmaps are never pixel-mutated after publish). Enable strong skipping mode in the same PR (Compose compiler option — verify the flag spelling for the pinned Kotlin/Compose versions at build time). Verify with Layout Inspector: recomposition vs skipped counts on `ViewerCell` before/after a page load.
**PR plan:** "Compose stability: @Immutable viewer records + strong skipping" — `ViewerViewModel.kt` + build config; laptop verification `.\gradlew.bat :vision-app:testDebugUnitTest` + Layout Inspector skip counts on the B160V (device leg is Glenn-side). Depends on nothing; composes with K1-6 (do K1-6 first or together — K1-6 cuts emissions 50→1, this cuts the per-emission cell cost).

### PERF-5 — MINOR — Renamer preview renders the full plan eagerly: no `LazyColumn`, no keys (Pack 8, decoder row 13)

**Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerScreen.kt:81-83` (plain `Column` with `.verticalScroll(rememberScrollState())`), `:179-186` (`for (op in report.planned) { Text(...) }` + `for (skipped in skippedRows) { Text(...) }`).
**Rule (Pack 8 §8.3):** "Missing LazyColumn Key — Entire list recomposes on insert — Always pass `items(list, key = { it.id })`." The book presupposes a `LazyColumn`; this screen does not even have one.
**Evidence:** the plan list is unbounded — no `take()`/`subList()` cap anywhere in `RenamerScreen.kt` or `RenamerViewModel.kt` (grep: 0 hits), and the app's purpose is renaming hundreds of device-camera photos in one batch. Every planned op and every skipped row composes a `Text` up front inside a scrolling `Column`, and the whole list re-composes on every plan emission. Contrast the viewer grid, which IS keyed and lazy (sound — see baseline facts). This is the renamer half of decoder row 13, not filed by any earlier audit (K1-6 is the viewer record list, not the renamer plan list).
**Fix shape:** replace the `for` loops with a `LazyColumn` (or nest the two lists in one `LazyColumn` with item types) using `items(report.planned, key = { it.oldName })` and `items(skippedRows, key = { it.name })` — source names are unique within a batch. Keep the surrounding `verticalScroll` Column for the header controls; the list itself becomes the lazy region.
**PR plan:** "LazyColumn for renamer plan preview" — `RenamerScreen.kt`; laptop verification `.\gradlew.bat :vision-app:testDebugUnitTest` + a device preview over a 200-file folder on the B160V (Glenn-side).

---

## Duplicates re-verified still present (not re-counted)

| ID | Finding (one line) | Status at `8ffc585` |
|---|---|---|
| P8-1 | No debug StrictMode anywhere | Still 0 hits (10-pack audit). Perfetto's sibling tripwire; not re-filed. |
| P8-2 | No `onTrimMemory` eviction | Still 0 hits (10-pack audit). |
| K1-6 | O(n²) record-list updates, one StateFlow emission per record (`ViewerViewModel.kt`) | Still present (Kotlin audit). PERF-4 is the complementary stability half, not this finding — K1-6 fixes emission count, PERF-4 fixes per-emission cell cost. |
| K1-7 | No sealed `UiState` (14+8+4 parallel StateFlows) | Still present (Kotlin audit). Distinct from PERF-4: state *shape* vs parameter *stability*. |
| K2 | CI never builds a minified release (`isMinifyEnabled = false`, `vision-app/build.gradle.kts:22`) | Still present (Kotlin audit). Pack 3's "unminified release APK" startup row is this finding. |
| K3-8 | No Baseline Profile for the viewer cold start (no `baseline-prof.txt`, no Macrobenchmark module) | Still present (Kotlin audit). Decoder row 5's Baseline half is this finding — folded into PERF-1 only as evidence, not re-filed. |
| K3-9 | 4-point smoke gate is 1 of 4 legs documented (airplane-mode only) | Still present (Kotlin audit). The unmeasured cold-start leg is within K3-9's scope; PERF-1's Macrobenchmark test is the mechanism that would close that leg, not a separate gap. |
| K3-5 | 16 KB alignment UNVERIFIED-HERE for the Flutter shell's `.so` libs | Still unproven (10-pack audit). Out of this book's scope except as a release-build note. |
| C-M5 | Uncapped `file.readBytes()` in thumbnail fetch (`MediaPipeline.kt:230`) | Still verbatim (10-pack audit). Perf-relevant (full file into RAM before downsample) but already filed. |
| R-M4 | Main-thread discovery I/O (now scoped to 3 sites) | Still present (10-pack audit). Main-thread I/O is a frame-stall cause, but the finding is filed. |
| QAP-2 | No coverage measured anywhere (core 87%, tools/ 0–26%) | Adjacent, not duplicate: coverage measures test completeness, PERF-3 measures performance. Both are "no measurement" gaps in different dimensions. |
| M3 / QAD-2 | Cloud-erase HTTP defects + no contract test | Still present (FFmpeg+QA audit). Out of perf-book scope. |
| G-1 | No progress affordance on long operations | Still present (Graphics audit). Not a measurement gap. |

## Verified sound / N/A (with evidence — do not re-litigate)

- **Python `build_plan` is O(n)** — one pass, set lookups, O(n log n) sort (`rename_camera_prefixes.py:154-216`). No quadratic path; no profiling run exists to confirm wall-clock, and none is needed for a linear scan of a few hundred files (PERF-1 covers the absence of profiling runs generally).
- **Viewer grid keyed** — `items(records, key = { it.record.source.id })` (`ViewerScreen.kt:148-153`). Decoder row 13's key half is satisfied for the viewer.
- **Pack 5 (C++/DSP) N/A** — zero C++ source files in the repo (0 `*.cpp`/`*.c`/`*.h`/`CMakeLists.txt`). The FFmpegKit/TFLite native libs are third-party AARs shipping no source; there is no DSP code of Glenn's to profile.
- **Pack 7 (SQLite/Room) N/A** — zero SQLite/Room in native and in Python (0 hits). The only store is DataStore Preferences (`GrantStore.kt`).
- **Pack 6 server half N/A** — zero asyncio/FastAPI/uvicorn in the Python code (CLI tools only, no event loop to starve). py-spy/Scalene never run (0 hits) — folded into PERF-1.
- **k6 N/A** — no HTTP server exists in the repo (0 hits for k6/http.server/Flask/uvicorn).
- **Thermal listener N/A with reasoning** — zero `addThermalStatusListener`/`PowerManager`, and correctly so: there is no sustained GPU work to throttle (no AGSL, no shaders, no `Modifier.blur`, no animation loop; the viewer shows static downsampled bitmaps; the only GPU load is grid scrolling). Do not add a thermal listener to an app with nothing to throttle.
- **GPU overdraw N/A** — zero `blur`/`Offscreen`/custom drawing (Graphics audit's verdict holds).
- **ContentProvider audit N/A for the shipped app** — the main manifest declares zero providers. `ChecklistProvider` (`debug_overlay`) lives in a *separate application* (`com.android.application`, own applicationId `com.visionengine.debugoverlay`, own launcher activity); `vision-app` does not depend on `:debug_overlay` (its `build.gradle.kts` has no such dependency). Its `onCreate` does `SharedPreferences` init, but only in the debug app — not in the shipped app's startup path.
- **Startup deferral N/A** — no `Application` class exists and `MainActivity.onCreate` is trivial; there is no heavy init to defer. Startup cost is DEX load + Compose init, unmeasured (PERF-1).
- **`ReportDrawnWhen` folded into PERF-1** — 0 hits, and there is no splash screen and no Macrobenchmark consumer; add TTFD signaling only if the Macrobenchmark test needs it.
- **LeakCanary: tooling note, not a finding** — 0 hits, and no concrete leak is named. The one retention risk (thumbnail bitmaps) is bounded (12 retained, 32 MB cap) with a `clear()` seam and is already filed as P8-2 (eviction trigger missing). Adding the debug dependency without a suspect would be cargo-cult tooling.
- **tracemalloc: N/A with reasoning** — `build_plan` holds one `Path` list + three sets; a few hundred entries is trivially small. No Python memory concern by inspection.
- **`JankStats` / `FrameMetrics`: still-open gap, NOT filed** — 0 hits, and the perf notes' correction 10 states they have no source in any handbook set (the book's jank path is ADB/Perfetto only). This is a known uncovered area, not a new finding from this lens.
- **Flutter/Dart: no finding from this book** — the book never mentions Flutter (notes correction 12); DevTools timeline / Dart AOT startup have no source here. Principles apply, commands do not. The Dart-side perf surface (slideshow MP4 export time, manip op latency) is unmeasured, which is PERF-1's scope, not a separate Dart finding.

## Considered and rejected (investigated, not filed)

- **"No Coil" as a finding.** Refuted by the 10-pack audit's Track B (hand-rolled downsample correct — `inSampleSize` at `PhotoThumbs.kt:86`, bound 1024 → 256 px, 12 MP peaks ~12 MB). Re-verified here: the decode path downsamples before allocating the full bitmap.
- **Thermal listener absence.** Refuted — no sustained GPU load exists to throttle (see N/A above).
- **LeakCanary absence.** Refuted as a finding — no concrete leak named; tooling note only.
- **`ReportDrawnWhen` absence as its own finding.** Folded into PERF-1 — no splash, no Macrobenchmark consumer.
- **Baseline Profile absence as its own finding.** Duplicate K3-8.
- **Cold-start measurement as its own finding.** Within K3-9 (smoke-gate legs); PERF-1's Macrobenchmark test is the mechanism.
- **Python O(n²) in `build_plan`.** Refuted — linear by inspection (set lookups). K1-6 is native-Kotlin-only (ViewerViewModel record-list updates); it does not cover the Python side, and the Python side has no equivalent defect.
- **A finding per benchmark tool.** Rejected — Microbenchmark, pytest-benchmark, and k6 are three tools for one gap (PERF-3); k6 additionally has no call site.
- **A finding per unmeasured number.** Rejected — cold start, frame percentiles, and RSS are three evidences for one gap (PERF-1), per the brief.

## Pack 10 decoder rows applied (mapping — no double-filing)

| Row | Symptom → fix | Disposition |
|---|---|---|
| 1 | Averages hide freezes → measure p95/p99 | PERF-1 (the gap is the absence of any p95/p99) |
| 2 | Low CPU + high latency → off-CPU trace | PERF-1 (no trace exists to show it) |
| 3 | Scroll drops frames → Perfetto + `dumpsys gfxinfo framestats` | PERF-2 (instrumentation) + PERF-1 (no run ever recorded) |
| 4 | Perfetto won't attach to release APK → `<profileable>` | PERF-2 |
| 5 | First launch > 1.2 s → Baseline Profile + defer init | DUPLICATE K3-8 (Baseline Profile); defer-init N/A (no init to defer) |
| 6 | App killed with 40 MB Java Heap → check Native Heap | N/A — Kotlin-only app, no native heap; LMK exposure is the thumbnail cache, P8-2 (duplicate) |
| 7–8 | Audio XRUNs / 0.001 ns benchmark | N/A — Pack 5 has no call site (zero C++ source) |
| 9–10 | FastAPI freeze / live Python trace | N/A — no server; py-spy never run folded into PERF-1 |
| 11–12 | SQLite SCAN / bulk insert | N/A — Pack 7 has no call site (zero SQLite) |
| 13 | LazyColumn recomposes every frame → key + `@Immutable` + graphicsLayer | PERF-4 (viewer `@Immutable`) + PERF-5 (renamer has no LazyColumn at all); viewer key half SOUND |
| 14 | FPS collapses after 3 min → thermal listener | N/A with reasoning (no sustained GPU load) |
| 15 | CI latency flake → alloc/query gate + 20% p95 margin | PERF-3 (threshold spread noted: 15% / 20% / 20–25% unreconciled — pick one per context when the baseline lands) |

## Open-PR coverage check (verified 2026-12-04)

File lists pulled via `gh pr view <n> --json files` for all seven open drafts. None covers any finding in this track:

| PR | Files (summary) | Perf relevance |
|---|---|---|
| #14 | Dart rename (adapters, rename screens, `rename_core` plan/manifest/execution_order) + manifest JSON | None — no native viewer, no manifest, no benchmark |
| #15 | Dart slideshow/manip + `app/android/.../ExifOps.kt`, Flutter `MainActivity.kt` + manifest JSON | None — the two Kotlin files are the Flutter shell's, not `native/`; no instrumentation |
| #16 | Native rename execution/manifest/plan (`RenameExecution.kt`, `RenamerScreen.kt`, `RenamerViewModel.kt`, `Manifest.kt`, `Plan.kt`) + tests + manifest JSON | None — touches `RenamerScreen.kt` but not the plan-list rendering (no LazyColumn) and not the viewer; no manifest, no benchmark |
| #19 | FFmpeg handbook PDF + README + manifest JSON | Docs only |
| #20 | Kotlin 10-pack handbook PDFs + README | Docs only |
| #21 | Performance Profiling handbook PDF + README | Docs only (the book itself, not its application) |
| #22 | MCP handbook PDF + README | Docs only |

## Suggested PR split (build order)

1. **PERF-1 — perf baseline + Macrobenchmark cold-start test** (docs + new benchmark module). First — it makes every other perf claim measurable, including PERF-4/PERF-5's payoff.
2. **PERF-2 — Perfetto instrumentation** (manifest + tracing dep + three `trace()` slices + a captured trace). Second — it attributes the jank PERF-1's numbers will show.
3. **PERF-4 — `@Immutable` viewer records + strong skipping** (`ViewerViewModel.kt` + build config). Third — pairs with K1-6 (do K1-6 first or together).
4. **PERF-5 — LazyColumn for renamer plan preview** (`RenamerScreen.kt`). Fourth — independent of the others.
5. **PERF-3 — benchmarks + CI perf gate** (pytest-benchmark first, Microbenchmark module second, report-only until a baseline exists). Last — it needs PERF-1's baseline to gate against.

None of the five is covered by open PRs #14, #15, #16, #19, #20, #21, or #22 (verified against their file lists above).
