# Vision-Engine Graphics 10-Pack audit — 2026-12-05

**Head:** main `2057fd6` ("fix(py): contain manifest-driven undo inside the target directory (MCP-3) (#24)")
**Lens:** Android Graphics & Motion Master Handbook notes,
`~/workspace/research_notes/android-gfx-master-handbook-notes.md`
(1,697 lines, rewritten in place 757 → 1,697 lines, 2026-12-05; 21 pp, Producer
pypdf only, no date/version/metadata). 10-pack expansion of the Graphics 4-pack:
Packs 1–3 reproduced verbatim, Packs 4–9 NEW, Pack 10 revised gallery/decoder.
Source PDF in-repo as draft PR #31 (`docs/handbooks/android_graphics_complete_masterbook_17_vmh9.pdf`).
**Method:** read-only. Worktree `~/workspace/ve-audit-gfx10-1` (detached at
`2057fd6`). Nothing cloned, fetched, edited, committed, or pushed. Worktree
verified clean at the end (`git status --porcelain` empty). Every claim
verified by reading the file at head or by grep. No Dart/Flutter/Gradle
toolchain exists on this VM — verification is code-reading and grep only; the
laptop Gradle/Flutter gates apply to any fix PR.
**Prior audit:** the 4-pack Graphics audit
(`~/workspace/your_files/vision-engine-android-gfx-audit-2026-12-04.md`, main
`b5d0af0`, verdict 0/0/3: G-1, G-2, G-3) is the baseline. Packs 1–3 are
unchanged from the 4-pack — spot-verified, not re-audited (see "Packs 1–3
unchanged" below). Also read for dedup: the Perf+MCP+FFmpeg10pack consolidated
report (`~/workspace/your_files/vision-engine-perf-mcp-ffmpeg10pack-audit-2026-12-04.md`)
and the Sensors findings (`~/workspace/ve-audit-sensors-1-findings.md`).
**Open PRs at audit time (verified live with `gh pr view` / `gh pr diff` at the
start and end of the audit):** #14, #15, #16 — still open DRAFTs,
CONFLICTING/DIRTY after main moved (the concurrently running reconciliation
coordinator is rebasing them); #25 (Sensors handbook docs) — OPEN, MERGEABLE,
UNSTABLE (CI failing on the manifest check — coordinator owns that fix);
#26 fix(dart) MCP-1, #27 fix(dart) FF10-1, #28 fix(dart) MCP-3 Dart,
#29 feat(native) PERF-2, #30 perf(viewer) PERF-4, #32 perf(renamer) PERF-5 —
all OPEN, MERGEABLE, CLEAN; #31 (Graphics 10-pack handbook docs) — OPEN,
MERGEABLE, UNSTABLE (CI fail 13s, run 47484296150 — manifest-check pattern,
coordinator's queue; do NOT touch it). Main stayed `2057fd6` through the audit;
no PR merged mid-audit.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 2 MINOR new.** The new packs
barely touch this repo either — zero Filament, zero Lottie, zero custom
drawing, zero animation, zero surfaces — but the measurement half is real:
Pack 4 gives the repo its first in-app frame-measurement source (a distinct
mechanism from PERF-1's ADB baseline and PERF-2's Perfetto lab traces), and
Pack 9 gives it its first visual-regression-test shape (a distinct axis from
QAD-1's widget tests and QAP-4's testTag work). The book's unsourced ranges
("70–85% smaller" `.lottie`, "~100 ms/screen" Paparazzi, "8–12 ms per frame"
Debug penalty) are cited nowhere as facts about this repo.

## Baseline facts (grep evidence — read before the findings)

- **Zero-hit packs (whole tree, excluding `.git`):** `JankStats` 0,
  `FrameMetrics` 0, `PerformanceMetricsState` 0, `metrics-performance` 0,
  `OnFrameMetricsAvailableListener` 0; `graphicsLayer` 0, `RenderEffect` 0,
  `BlurEffect` 0, `rememberGraphicsLayer` 0, `CompositingStrategy` 0,
  `BlendMode` 0, `drawWithCache` 0, `drawBehind` 0, `Modifier.blur` 0 (native
  Kotlin + `app/lib` + `packages/`); `filament`/`gltfio`/`.filamat`/`cmgen`/
  `KTX1Loader`/`IndirectLight`/`ModelViewer`/`AssetLoader` 0 in `.kt`/`.dart`/
  `.kts`/`.yaml`; `sharedElement`/`sharedBounds`/`SharedTransitionLayout`/
  `SharedTransitionScope`/`rememberSharedContentState`/`AnimatedContent`/
  `updateTransition`/`animateFloatAsState`/`Animatable`/
  `rememberInfiniteTransition`/`spring(`/`Hero(` 0 (native + `app/lib` +
  `packages/`); `SurfaceView`/`TextureView`/`AndroidExternalSurface`/`Vulkan`/
  `GLES`/`EGL`/`GLSurfaceView`/`HardwareBuffer` 0 (`.kt`/`.dart`); `gfxinfo` 0,
  `overdraw` 0, `Paparazzi` 0, `Roborazzi` 0, `matchesGoldenFile` 0,
  `FrameTimingMetric` 0, `Macrobenchmark` 0 (native + `app/` + `packages/`).
- **The `matc` trap, re-checked:** the only `matc` hits are `match`
  substrings — `DefaultItems.kt:37` ("dimensions match"), `ExifOps.kt:124`
  ("read-back mismatch"), `VideoReader.kt:58-60` (`iso6709.matchEntire`).
  Zero real Filament references, same as the 4-pack audit.
- **The only `dumpsys` hit in docs** is `dumpsys activity -a` (a foreground
  check in `docs/parity-mp8.md:106`) — not `gfxinfo`, not a frame measurement.
- **The only `golden` hits are JSON data fixtures**
  (`packages/metadata_core/test/golden_test.dart` — metadata model goldens).
  No screenshot goldens anywhere in either shell.
- **`MainActivity` is trivial** (`native/vision-app/src/main/kotlin/com/visionengine/app/MainActivity.kt`):
  `enableEdgeToEdge()` + `setContent { AppRoot() }`. No `Application` class.
  The JankStats wiring point (`JankStats.createAndTrack(window)` in
  `onCreate`) is clean and obvious.
- **Two themes exist, zero visual tests pin either:** `AppRoot.kt:50` —
  `val scheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()`.
- **ViewerScreen.kt has zero `Modifier.background` / `clip(` calls** — no
  stacked opaque backgrounds to strip; an overdraw audit would be a
  measurement confirming blue/green, not a fix.
- **ViewerScreen.kt has zero `offset` / `animate` hits** — no lambda offset,
  no animation of any kind in the viewer.
- **PR #29 (PERF-2) is Perfetto-only, verified from its diff:** it adds
  `implementation("androidx.tracing:tracing:1.2.0")` + new
  `native/vision-android/.../tracing/TraceSection.kt` + trace slices in
  `MediaPipeline.kt`, `PhotoThumbs.kt`, `VideoFrames.kt`,
  `RenamerViewModel.kt` + `<profileable>` in the manifest. Zero
  `metrics`/`jank`/`JankStats`/`PerformanceMetrics` hits in its diff;
  `MainActivity.kt` is not in its file list.

---

## New findings (severity-ordered)

### G10-1 — MINOR — No in-app frame measurement: zero JankStats / FrameMetrics anywhere, so the viewer-grid scroll jank the audits keep theorizing about has no live number (Pack 4)

**Files:**
- `native/vision-app/src/main/kotlin/com/visionengine/app/MainActivity.kt`
  — `onCreate` is `enableEdgeToEdge()` + `setContent { AppRoot() }`; no
  `JankStats.createAndTrack(window)`, no `PerformanceMetricsState` holder,
  no `FrameMetrics` listener.
- `native/vision-app/build.gradle.kts` — no `androidx.metrics:metrics-performance`
  dependency (whole-tree grep for `metrics-performance`: 0 hits).
- No `JankTelemetry` / ring-buffer sink exists anywhere (0 hits for
  `JankStats|FrameMetrics|PerformanceMetricsState` repo-wide).

**Rule (Pack 4 §4.1–§4.2, decoder rows 1–2, Golden Rules 1–2, Prompt 1):**
tag active UI states via `PerformanceMetricsState`; JankStats pairs every
frame's `FrameMetrics` with your live tags; run the listener on a dedicated
`HandlerThread`; toggle `isTrackingEnabled` in `onResume`/`onPause`.

**Why this is a distinct finding, not PERF-1 or PERF-2:**
- **PERF-1** (no perf baseline) is ADB-side lab measurement: `am start -W`
  TotalTime, `dumpsys gfxinfo framestats` percentiles, `dumpsys meminfo`
  PSS/RSS, Macrobenchmark cold-start — a tethered session on the B160V,
  written into `docs/perf-baseline.md`.
- **PERF-2** (open PR #29, MERGEABLE/CLEAN) is Perfetto lab traces:
  `<profileable>` + `androidx.tracing:1.2.0` + `trace()` slices on three hot
  paths + a 10 s Perfetto capture. Verified from its diff — zero JankStats
  content.
- **Pack 4 is the third mechanism, and the only in-app one:** per-frame,
  tagged by route/scroll state, live in production sessions — it catches
  jank on screens Macrobenchmark didn't script, and it works without a
  tethered ADB session. That last property is the one that matters here:
  the G2 real-shot smoke is Glenn-side and untethered; JankStats is the
  only mechanism in any handbook that would report frame jank *during his
  on-device smoke* instead of requiring a lab run afterwards.
- The Perf audit left this gap deliberately unfiled ("JankStats/FrameMetrics
  = still-open gap, NOT filed … the book's jank path is ADB/Perfetto only").
  Pack 4 is now the source that was missing, so the gap can be filed.

**Why this is a live gap, not a theoretical one:**
- Three unquantified performance claims in this repo are all about the
  viewer grid, and all three are exactly what JankStats measures: K1-5
  (sequential thumbnails, 100 dispatcher hops per 50-record page), K1-6
  (50 emissions per page, every visible cell re-executes each time),
  PERF-4 (unstable `ViewerRecord`, `ViewerCell` can never skip — open PR
  #30). Every one of them is argued from code reading, never measured —
  the same "argued, never measured" shape the notes call out for
  LexiForge's G1-1. Tagging the viewer route and scrolling the grid 10 s
  on the B160V would put a p95/overrun number on all three at once, and
  decide whether any of them needs fixing at all.
- The bucket table (§4.3) is the diagnostic map for those three claims:
  `LAYOUT_MEASURE_DURATION` for K1-6's per-emission re-layout,
  `SYNC_DURATION` for thumbnail bitmap uploads, `DRAW_DURATION` for
  uncached draw work.

**Why MINOR, not MAJOR:** measurement gap, not a defect — nothing is proven
slow. The expected jank surface is narrow: no animation loop, no custom
drawing, no AGSL, no blur; the only live frame-cost candidates are grid
scroll and page-load emissions. It becomes the measurement that decides
whether K1-5/K1-6/PERF-4 need fixing, not a fix itself.

**Fix shape:** in `MainActivity.onCreate`, `JankStats.createAndTrack(window)`
with a bounded lock-free ring sink (never allocate heavy objects on the UI
thread inside the listener — the notes' own warning); tag the routes via
`PerformanceMetricsState.getHolderForHierarchy(window.decorView)` +
`putState("Screen", route)` ("Viewer", "Renamer") in a `DisposableEffect`
that calls `removeState("Screen")` on dispose — the book's snippet elides
the removal (notes §4.5 item 3) and a leaked tag pollutes the next route's
frames; toggle `jankStats.isTrackingEnabled` in `onResume`/`onPause`;
record the `jankHeuristicMultiplier` choice explicitly (default 2.0x flags
only frames over ~33 ms at 60 Hz — the B160V is a 60 Hz panel, budget
16.6 ms, so set `1.0f` for strict accounting or record why 2.0x stands);
read `FrameDataApi31.frameDurationOverrunNanos` on API 31+ (B160V is API
34, the cast applies). Optionally add the direct
`Window.addOnFrameMetricsAvailableListener` on a dedicated `HandlerThread`
for CPU/GPU buckets (decoder row 2 — never the Main looper). Read the
p95/overrun after a 10 s grid scroll on the B160V and record it in
`docs/perf-baseline.md` — PERF-1's file, so the JankStats numbers land in
the same baseline doc. **Version pin: `androidx.metrics:metrics-performance:1.0.0`
STABLE — the book prints `1.0.0-beta01`, stale (stable 1.0.0 released 8 Oct
2025, notes §4.5 item 1).** Scope is the native app only: the Flutter shell
has no viewer grid and no scrolling list with a jank question (its screens
are forms/lists of filenames), so its frames are out of scope for this PR.
**PR plan:** one PR, "feat(native): wire JankStats + PerformanceMetricsState on viewer/renamer routes" — `MainActivity.kt` + `native/vision-app/build.gradle.kts` + ring-buffer sink + route tags + a JVM/Robolectric test that the holder/tags wire without crashing (JankStats itself needs a window — the device leg is the B160V scroll). Laptop verification: full Gradle gate + `adb shell dumpsys gfxinfo` cross-check on the B160V (JankStats jank count vs `gfxinfo` janky % should agree in direction). Not covered by PR #29 (Perfetto-only, verified diff) or any other open PR.

### G10-2 — MINOR (lowest priority) — No screenshot / visual-regression tests in either shell: two themes, zero pinned pixels (Pack 9)

**Files:** none exist — that is the gap. Native side would be a Paparazzi
snapshot test under `native/vision-app/src/test/`; Flutter side would be
`matchesGoldenFile` widget tests under `app/test/`. Whole-tree grep:
`Paparazzi` 0, `Roborazzi` 0, `matchesGoldenFile` 0. The only `golden` hits
are JSON data fixtures (`packages/metadata_core/test/golden_test.dart` —
metadata model goldens, not screenshot goldens).

**Rule (Pack 9 §9.4, Blueprint 4, Golden Rule 10):** "Automate visuals: run
Paparazzi/Roborazzi screenshot tests … in CI." JVM screenshot tests render
Compose UI without an emulator, catching clipped text, broken dark-mode
contrast, and custom Canvas regressions before merge.

**Why this is distinct from QAD-1 and QAP-4 (not a collapse):**
- **QAD-1** (no widget tests/Keys on the four bug screens) pins *behavior*:
  taps, state, `find.byKey`. **QAP-4** (native tests query by copy text,
  zero `testTag`) pins *queries*. Goldens pin *rendered output*: layout,
  typography, dark-mode contrast. A screen can pass every widget test and
  still render clipped text or broken contrast — the axes do not overlap.
- The app has two themes worth pinning (`AppRoot.kt:50` switches
  `darkColorScheme()` / `lightColorScheme()` on `isSystemInDarkTheme()`),
  and zero visual tests pin either. A dark-mode contrast break on the
  viewer grid or a clipped detail-field row would ship silently today.

**Why MINOR, and lowest priority:** the native screens are simple
(`LazyVerticalGrid` + `Image` + `Text` rows; zero custom drawing), so the
visual-regression surface is narrow — narrower than in a Canvas-heavy app.
The Flutter half is the higher-value half (the four bug screens with
complex state), but those screens have no Keys yet (QAD-1), so goldens
there sequence *after* QAD-1 lands.

**Fix shape:** native — add the Paparazzi plugin (pin **1.3.5** stable,
Oct 2026 — the book pins no version; 1.4.0 adds Compose Multiplatform,
2.0.0-alpha05 exists; verify AGP/Gradle/Kotlin compatibility at build
time, notes §11 item 19), snapshot tests for `ViewerScreen` grid + detail
and `RenamerScreen` in light AND dark, verify with
`./gradlew :vision-app:verifyPaparazziDebug`, store golden PNGs in-repo.
Flutter — `matchesGoldenFile` widget tests for the four QAD-1 screens
(slideshow, manip, DCIM, erase), sequenced after QAD-1's Keys merge
(goldens need stable finders). CI runs `verifyPaparazziDebug` + `flutter
test` on every PR (workflow change is browser-route, token-blocked — draft
the step for Glenn). **Paparazzi does NOT apply to the Flutter shell**
(notes' Vision-Engine row: "Paparazzi does not (Flutter — use
`matchesGoldenFile`)") — that is why the fix is split per shell, not one
tool for both. The "8–12 ms per frame" Debug penalty and "~100 ms/screen"
Paparazzi figures are unsourced guidance, not measurements — do not cite
them as expected numbers.
**PR plan:** two PRs, sequenced — (1) native Paparazzi goldens
(`vision-app` test source set + goldens; laptop Gradle gate +
`verifyPaparazziDebug` green); (2) Flutter `matchesGoldenFile` goldens
after QAD-1 merges (`app/test/` + goldens; `flutter test` green). Separable
by shell; one PR only if Glenn prefers. Not covered by any open PR.

---

## Resolved, not filed — B2 / Gap 1 (the book gap, not a repo defect)

The notes' Gap 1 (§11 item 8) still says the book has no bitmap/EXIF content
and repeats the stale attribution ("no help for Vision-Engine bug B2 … audit
4 Dec, main `f74c027`"). Two separate truths:

- **Gap 1 stands as a BOOK gap:** the words `Bitmap`, `BitmapFactory`,
  `ImageDecoder`, `ExifInterface`, `inSampleSize`, `loadThumbnail` never
  appear in any pack. The handbook gives no help for any EXIF/thumbnail
  work. That is a gap in the set, not a defect in this repo — record it,
  do not file it.
- **The B2 attribution is still wrong, and B2 is still closed in this
  repo:** `f74c027` is Sovereign Tagger's main (4-pack audit's Correction,
  parent-verified). The Sensors audit re-settled this at `2057fd6`:
  `PhotoThumbs.applyOrientation` handles all 8 EXIF values, both
  `MediaPipeline` fetch paths pass orientation, grid + detail show the
  oriented thumb, the S5 runbook's instrumented case is orientation 6.
  Native photo B2 is CLOSED. Do not re-file B2 on the basis of Gap 1.
- **SN-1 is the only live B2-adjacent item** (video thumbnails ignore
  rotation metadata — `VideoFrames.frameToJpeg` never reads
  `METADATA_KEY_VIDEO_ROTATION`). Re-verified still present at `2057fd6`
  (0 `ROTATION`/`rotate` hits in `VideoFrames.kt`). Already filed by the
  Sensors track; not re-filed here.

## Packs 1–3 unchanged — spot-verified, not re-audited

The notes reproduce the 4-pack pages verbatim (footers still read "Pack 1 of
4" / "Pack 2 of 4" / "Pack 3 of 4" inside a file titled "10-Pack", notes
header). Spot-checked against the 4-pack audit's record: the `RadialMeter`
270°-sweep gauge (§3.2), the `matc` version-lock box (§1.4), the invalid
`R.raw.voice_orb.lottie` reference (§2 / Template B caveat), `BlendMode.Clear`
+ `CompositingStrategy.Offscreen` (§3.2), the zero-allocation draw rule (§3.4)
— all present in the notes as read. The 4-pack audit's adjudications stand:
zero custom drawing, zero Filament, zero Lottie, zero AGSL, zero animation —
re-verified by this track's greps (see Baseline). Nothing from Packs 1–3 is
re-filed.

## Duplicates re-verified still present (not re-counted)

| ID | Finding (one line) | Status at `2057fd6` |
|---|---|---|
| G-1 | No progress affordance on any long-running op | Still true: the only progress indicator in either app is the boot spinner (`app/lib/main.dart:87`); native `ProgressIndicator` count 0. Not covered by PR #15. |
| G-2 | DCIM `_running` sticks `true` on throw (no `try`/`finally`) | Still true (not re-read line by line; unchanged since the 4-pack audit — no Dart changes on main since `b5d0af0` except docs + Python). |
| G-3 | ViewerDetail has no pinch-zoom/pan | Still true: detail is a static `FillWidth` `Image` (`ViewerScreen.kt:267-270`); zero gesture handling (`detectTransformGestures`/`pointerInput`: 0 hits). A shared-element morph (Pack 7) is separate — see Spec notes, do not merge. |
| PERF-1 | No perf baseline anywhere | Still true (no baseline doc, no benchmark module). G10-1's numbers land in PERF-1's file; the overdraw/`gfxinfo` steps below refine PERF-1, they do not re-file it. |
| PERF-2 | App uninstrumented for Perfetto | Covered by open PR #29 (MERGEABLE/CLEAN) — `<profileable>` + `tracing:1.2.0` + slices. Verified from its diff: Perfetto-only, zero JankStats content — G10-1 is the distinct follow-on. |
| PERF-4 | `ViewerRecord` unstable Compose parameter | Covered by open PR #30 (MERGEABLE/CLEAN). G10-1 is the measurement that would quantify it. |
| PERF-5 | Renamer preview renders the full plan eagerly | Covered by open PR #32 (MERGEABLE/CLEAN). |
| SN-1 | Video thumbnails ignore rotation metadata | Still present (0 `ROTATION`/`rotate` hits in `VideoFrames.kt`). Already filed by the Sensors track; not re-filed. |
| FF10-1 | Failed MP4 export leaves a partial file at `outPath` | Covered by open PR #27 (MERGEABLE/CLEAN). |
| FFM-1 / FFM-2 / FFM-3 | No `+faststart`, no `-nostdin`/`-hide_banner`, unbounded ffmpeg await | Still absent on main (not re-verified line by line; PR #15's fix is unmerged). |
| MCP-1 | Dart renamer overwrites a dangling-symlink destination | Covered by open PR #26 (MERGEABLE/CLEAN). |
| MCP-3 Dart | Manifest-driven undo restores outside the adapter directory | Covered by open PR #28 (MERGEABLE/CLEAN). |
| C-M5 | Uncapped `file.readBytes()` on the photo-thumb File path | Still verbatim at `MediaPipeline.kt` (per the Sensors audit; not re-read here). |
| C-M12 | Native `ExifOps` zero production callers | Still true (per the Sensors audit; Flutter-shell copy IS wired via MethodChannel). |
| M3 / QAD-2 | Cloud-erase HTTP: no timeout, plain HTTP accepted, any 200 body written as output | Still open (no PR fixes it). |
| QAP-5 / QAD-5 | No scripted ADB smoke gate | Still true (no script installs/launches/checks logcat). |
| K3-9 | Smoke-gate legs documented 1 of 4 | Still true (airplane-mode only). |
| P5-2 | `am kill` process-death test never run/documented | Still true (zero hits in `docs/` + `blueprints/`). |
| K3-5 | 16 KB alignment UNVERIFIED-HERE for the Flutter shell's `.so` libs | Still unproven. Decoder row 15 (new) and Pack 8's matrix row are the same rule restated for native `.so`s — duplicate, not new. The gate as a CI job still doesn't exist in any repo. |
| QAD-1 / QAP-4 | No widget tests/Keys (Flutter) / tests query by copy text, zero testTag (native) | Still true. Adjacent to G10-2, distinct axis (behavior/queries vs rendered output) — stated in G10-2. G10-2's Flutter half sequences after QAD-1. |

## Verified sound / N/A (with evidence — do not re-litigate)

- **Pack 5 (Layer & RenderEffect): N/A as code, discipline only.** Zero
  `graphicsLayer`/`RenderEffect`/`BlurEffect`/`rememberGraphicsLayer`/
  `CompositingStrategy`/`BlendMode`/`drawWithCache`/`drawBehind`/
  `Modifier.blur` in native Kotlin + `app/lib` + `packages/`. There is no
  layer to discipline and no blur to gate. The `PulsingHudBadge` pattern
  and the static-blur rule are available the day a meter or a scrim is
  built; they bind to nothing today. Do NOT file "no RenderEffect" — absence
  of a capability is not a defect.
- **Pack 6 (Filament glTF, IBL & Picking): N/A.** Zero Filament hits in code
  (see Baseline; the `matc` hits are all `match` substrings). No `.glb` /
  `.gltf` / `.filamat` / `.mat` / `.ktx` / `.hdr` files (4-pack audit's
  `find`, still true — no such files landed on main since `b5d0af0`, all
  merges since are docs + Python). glTF/IBL/picking is a 3D-viewer
  capability; this repo is a photo/video renamer + viewer. No finding.
- **Pack 7 (Motion & Shared Elements): N/A as code — spec note only.**
  Zero shared-element / animation hits in either shell (see Baseline).
  The grid→detail transition is a state switch inside `ViewerScreen` —
  there is no `NavHost` (K2-4) and no navigation structure for a
  `sharedElement` morph to attach to. See Spec notes; do not merge into G-3.
- **Pack 8 (Surfaces, Vulkan & GLES): N/A.** Zero `SurfaceView` /
  `TextureView` / `AndroidExternalSurface` / `Vulkan` / `GLES` / `EGL` /
  `GLSurfaceView` / `HardwareBuffer` hits. The viewer renders bitmaps via
  plain `Image` composables; no video playback, no camera surface, no 3D.
  The Pack 8 CameraX row points at the sensors book's Pack 4 (decision D2),
  not at a Vision finding. The 16 KB matrix row is K3-5 (duplicate).
- **Pack 9 (GPU Profiling & Screenshot QA): half N/A, half filed.**
  `dumpsys gfxinfo` / overdraw: 0 hits in code and docs (the one `dumpsys`
  hit is `dumpsys activity -a`, a foreground check). No AGI, no
  Macrobenchmark, no `FrameTimingMetric`. The `gfxinfo` + overdraw steps
  refine PERF-1 (see Spec notes), not a new finding. Paparazzi/Roborazzi:
  0 hits — filed as G10-2. AGI is Filament/Vulkan-only tooling — N/A here.
- **Decoder rows, new 15-row table — adjudicated one by one:**
  - Row 1 (wire JankStats) → **G10-1**. Row 2 (dedicated `HandlerThread`
    for the FrameMetrics listener) → part of G10-1's fix shape.
  - Row 3 (lambda `graphicsLayer`/`offset` for 30 FPS animation) → N/A:
    zero animation code to move into a lambda.
  - Row 4 (Canvas GC pauses → `drawWithCache`) → N/A: zero custom drawing.
  - Row 5 (full-screen blur kills FPS on Moto G) → N/A: zero blur code.
  - Rows 6–8 (Filament black metals / `pick()` Y-flip / teardown block) →
    N/A: zero Filament.
  - Row 9 (Lottie stutters on scroll) → N/A: zero Lottie.
  - Row 10 (`BlendMode.Clear` black hole) → N/A: zero `BlendMode`.
  - Row 11 (AGSL `RuntimeShader` crashes API 31) → N/A: zero `RuntimeShader`.
    (Wording still sloppy — see Book corrections: linkage error, not a
    shader crash.)
  - Row 12 (tween snaps on re-tap → springs) → N/A: zero animation.
  - Row 13 (4x red overdraw) → PERF-1 refinement, not a finding:
    `ViewerScreen.kt` has zero `Modifier.background`/`clip(` calls, so no
    stacked backgrounds to strip from reading; the device check confirms
    blue/green.
  - Row 14 (profiling numbers terrible → Release builds only) → PERF-1
    refinement: PERF-1 already specifies a release APK.
  - Row 15 (native `.so` fails Play → NDK r27+ flag + `readelf`) → K3-5
    duplicate.
- **Decoder rows, dropped from the 4-pack's 13 — adjudicated one by one
  (all "no live form", none re-filed):** old 1 (matc version mismatch —
  zero Filament); old 3 (rounded corners / `TextureView` vs `SurfaceView` —
  zero Filament); old 4 (mic-RMS `setParameter("pulse", v)` — zero
  Filament, no RMS signal); old 5 (raw Lottie `.json` bloats APK — zero
  Lottie); old 7 (Lottie `KeyPath` Material 3 recolor — zero Lottie); old 9
  (DotLottie v2 State Machine — zero Lottie); old 12 (`drawText()` labels
  — for Vision, the detail-view metadata-as-`Text` was considered-and-
  rejected in the 4-pack audit: static, TalkBack-readable, no finding;
  the dropped row creates no Vision finding). Old 6 → new row 3
  (generalized lambda rule — N/A, zero animation); old 8 → new row 9
  (`RenderMode.SOFTWARE` — N/A, zero Lottie). The 4-pack decoder stays the
  Filament/Lottie/`drawText` reference; keep both decoders (notes §10.7).
- **Top 10 Golden Rules — adjudicated:** 1–2 → G10-1; 3 → N/A (no animated
  state reads); 4 → N/A (zero custom drawing); 5 → N/A (zero
  RenderEffect/AGSL); 6 → N/A (zero animation); 7–8 → N/A (zero Filament);
  9 → PERF-1 refinement (overdraw/`gfxinfo` on Release); 10 → G10-2
  (visuals half) + K3-5 (16 KB gate half — the CI job doesn't exist).
- **Blueprints — adjudicated:** 1 (Filament 3D & SurfaceView) → N/A.
  2 (Zero-Recomp Compose & AGSL) → N/A as code; its live applications are
  G-1 (progress UI, already filed) and the detail-view `Text` rows
  (considered-and-rejected for `drawText()`). 3 (JankStats) → G10-1.
  4 (Visual CI & Release GPU QA) → G10-2 + PERF-1 refinements.
- **Packs 1–3 rows that stay N/A:** decoder rows 1–4, 10–13 of the retained
  4-pack table (Filament/Lottie/Canvas) — zero presence, same evidence as
  the 4-pack audit. Template A (Filament) and Template B (Lottie) N/A;
  Template C (meter) binds only to the G-1 fix.

## Spec notes (not findings — Glenn's call if ever specced)

- **Shared-element morph (Pack 7) as a product decision.** If the viewer
  ever gains navigation (K2-4) or the G-3 pinch-zoom lands, the grid→detail
  transition is the `sharedElement` case (matching photo morphs directly)
  and an expanding card/detail sheet is the `sharedBounds` case. Key must
  be unique and stable (`"card-$id"` — the notes' fix for the book's
  `itemId` bug, see Book corrections). Do NOT merge into G-3; the morph is
  a transition, G-3 is a gesture capability.
- **PERF-1 refinements (measurement steps, not findings):** add to the
  PERF-1 baseline PR — (a) `adb -s 7040016025040287 shell dumpsys gfxinfo
  com.visionengine` reset → 15 s grid scroll → `grep -E "Janky frames|
  percentile"`, recorded as p50/p90/p95/p99 in `docs/perf-baseline.md`;
  (b) `adb shell setprop debug.hwui.overdraw show`, visual check for large
  red (4x+) zones on the viewer grid/detail, `setprop … false` after
  (substitute Glenn's serial `7040016025040287` and package
  `com.visionengine` — never the book's `ZT4222BMWN` /
  `com.sovereign.lexiforge` placeholders, notes §11 item 20); (c) the
  Release-only profiling rule (decoder row 14) — PERF-1 already specifies
  a release APK, so this is a restatement, not an addition.
- **Filament / Lottie as capabilities, not fixes.** Pack 6's glTF viewer
  and Pack 2's Lottie loading pulse remain product decisions (the 4-pack
  audit's T2 verdict NEITHER still stands for this repo — zero presence,
  no RMS signal, no 16 KB proof path). If Glenn ever calls either, the
  version-lock rule (Pack 1 §1.4 — dropped from the new decoder, still the
  rule) and the 16 KB gate (K3-5) bind from day one.
- **`rememberGraphicsLayer()` / `clipToBounds()` as future discipline.**
  If a blur scrim or a rounded clip ever lands in the viewer, prefer
  `clipToBounds()` over `clip(RoundedCornerShape)` where a rectangular clip
  suffices, and blur static backgrounds once — never animated over a
  scrolling list. No code today; note only.

## Book corrections (recorded, not repo findings)

- **Pack 4's version pin is stale** (notes §4.5 item 1 / §11 item 16):
  the book prints `metrics-performance:1.0.0-beta01`; stable **1.0.0** was
  released 8 Oct 2025. G10-1's fix shape uses 1.0.0.
- **Pack 7's shared-element example has a real code bug as printed**
  (notes §7.2 / §11 item 17): the `ItemGrid` branch uses
  `key = "card-$itemId"`, but the `AnimatedContent` lambda parameter is
  `id` — `itemId` is undefined in that scope. The notes' rejoined form
  fixes it to `"card-$id"`. Verified present in the notes as read. Do not
  copy the printed form.
- **Pack 7's reduce-motion claim is unverified** (notes §7.2 / §11 item
  18): "Compose's `Animatable` respects it automatically" (i.e.
  `ANIMATOR_DURATION_SCALE == 0f` disables `Animatable` motion) — do not
  rely on this without a device check. The safe pattern is to read the
  scale yourself and skip decorative motion when it is `0f`.
- **Pack 9 pins no Paparazzi/Roborazzi version** (notes §11 item 19):
  Paparazzi stable is **1.3.5** (Oct 2026), 1.4.0 adds Compose
  Multiplatform support, 2.0.0-alpha05 exists. G10-2 pins 1.3.5 with a
  verify-at-build-time note. The "8–12 ms per frame" Debug penalty and
  "~100 ms/screen" Paparazzi figures are unsourced guidance.
- **Pack 9's `adb` commands hardcode Glenn's hardware** (notes §11 item
  20): serial `ZT4222BMWN` and package `com.sovereign.lexiforge` — substitute
  `7040016025040287` and `com.visionengine` per repo before running. The
  example test names `CompassHudCanvas` — the sensors book's Pack 3 compass
  HUD, not a Vision screen; the Paparazzi pattern transfers, the subject
  does not.
- **Decoder + Golden Rules regressions (notes §10.2/§10.4/§11 item 21):**
  the 15-row decoder drops 7 of the 4-pack's 13 rows outright (including the
  matc version-mismatch row and the `drawText`/G1-3 row) and the Top 10
  drops the `matc`-to-SDK rule, the `.lottie`-over-`.json` rule, and the
  destroy-handles rule; Lottie loses its gallery panel and its prompt. Keep
  both decoders and both rule lists; the 4-pack's rows/rules remain the
  Filament/Lottie/`drawText` reference. The most important dropped rule —
  the matc version-lock — still lives in Pack 1 §1.4's box; cite that, not
  the new decoder.
- **Gap 1 (no bitmap/EXIF content) STILL OPEN as a book gap** (notes §11
  item 8) — but the B2 attribution to Vision-Engine remains wrong (see
  "Resolved, not filed" above). **Gap 2 CLOSED by Pack 5** (blur API now
  taught). **Gap 3 CLOSED by Packs 4 + 9** (measurement now taught — but
  closing the gap in the *book* does not close it in the *repo*; G10-1 and
  G10-2 are the repo-side work). **Gap 4 PARTIALLY CLOSED** (16 KB now in
  Pack 8's matrix + decoder row 15; the gate as a CI job still doesn't
  exist). **Gap 5 STILL OPEN, narrowed** (`pointerInput` /
  `detectTransformGestures` never taught as a topic; `detectHorizontalDragGestures`
  appears only inside the §7.4 example).
- **Decoder row 11 wording is sloppy in both decoders** (notes §11 item 2):
  `RuntimeShader` does not exist before API 33, so on API 31 the failure is
  a class-linkage error at load, not a shader crash. The `SDK_INT >= 33`
  guard is correct; the symptom description is not.
- **Filament teardown snippet incomplete as printed** (notes §11 item 3):
  Pack 1 §1.4's `DisposableEffect` destroys only the material instance and
  material, never `Engine`/`Renderer`/`Scene`/`View` — Pack 6 §6.3 + Pack 8
  §8.2 now spell out the full destroy order (SwapChain, View, Scene, Assets
  BEFORE `engine.destroy()`; `onDestroyed` must block). Not applicable here
  (zero Filament); read those sections instead of the Pack 1 snippet if
  Filament is ever adopted.
- **No IBL loading code anywhere — only partially closed by Pack 6**
  (notes §11 item 4): `KTX1Loader` is named but the `IndirectLight`
  construction call is still never shown. Not applicable here.
- **Template B's resource reference is invalid** (notes §11 item 5):
  `R.raw.voice_orb.lottie` cannot exist — the file is
  `res/raw/voice_orb.lottie`, the reference `R.raw.voice_orb`. The 10-pack
  has no Lottie prompt at all; Template B lives only in the 4-pack history.
- **"70–85% smaller" is an unsourced range** (notes §11 item 6) —
  directional, not a measured saving.
- **No dependency versions pinned** (notes §11 item 7): Filament `1.x.y`,
  `lottie-compose` / `dotlottie-android` unversioned — verify current
  releases before adding any of the three.
- **No date/version printed** (notes §11 item 13): cite the set as
  "undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era".
- **10-pack reuses the 4-pack pages verbatim for Packs 1–3** (notes §11 item
  22): footers still read "Pack 1 of 4" / "Pack 2 of 4" / "Pack 3 of 4"
  inside a file titled "10-Pack". Cite packs by number, not by footer.
- **The notes' "Verified 4-pack facts" header is LexiForge-scoped**
  (re-checked against LexiForge main `269d193`) — its G1-1/G1-2/G1-3/T2
  positions are LexiForge's, not Vision-Engine's. The Vision-Engine
  equivalents in this track are G-1/G-2/G-3 (4-pack audit) and G10-1/G10-2
  (this track).

## Suggested PR split (build order)

1. **G10-1 — wire JankStats + PerformanceMetricsState** (`MainActivity.kt`
   + `native/vision-app/build.gradle.kts` + ring-buffer sink + route tags;
   laptop Gradle gate + B160V scroll, numbers into `docs/perf-baseline.md`).
   First and only measurement PR — it decides whether K1-5/K1-6/PERF-4
   need fixing at all. Distinct from PR #29 (Perfetto-only, verified diff).
2. **G10-2 — screenshot goldens** (native Paparazzi first; Flutter
   `matchesGoldenFile` after QAD-1 merges). Second — pins rendered output
   the widget tests cannot see.

Neither finding is covered by open PRs #14, #15, #16, #25, #26, #27, #28,
#29, #30, #31, or #32 (verified against their live states and, for #29, its
full diff at audit time).
