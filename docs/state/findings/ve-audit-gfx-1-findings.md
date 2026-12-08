# Vision-Engine graphics audit — Compose Canvas / DrawScope / AGSL track (Pack 3 lens) — 2026-12-04

**Head:** main `b5d0af0` ("docs: reconcile audit 2026-12-04 (S5 merged, MP8, counts, B160V) (#18)")
**Lens:** Android Graphics & Motion Master Handbook notes, `~/workspace/research_notes/android-gfx-master-handbook-notes.md` (757 lines, undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era). Pack 3 (§3.1–3.5) + Pack 4 §4.1 panels 3/4, §4.2 decoder rows 10–13, §4.4 Golden Rules 4–7.
**Method:** read-only. Worktree `~/workspace/ve-audit-gfx-1` (detached at `b5d0af0`). No file modified, nothing cloned/fetched/pushed.
**Verdict: 0 BLOCKER / 0 MAJOR / 2 MINOR new findings.** Both MINORs are opportunities, not defects in existing code.

## Headline — there is no custom drawing anywhere in this repo

This is the finding-grade fact of the track, established by grep, not by sampling:

- `Canvas` / `drawBehind` / `drawWithContent` / `drawWithCache` / `DrawScope` / `drawArc` / `drawRect` / `drawText` / `rememberTextMeasurer` / `RuntimeShader` / `ShaderBrush` / `BlendMode` / `CompositingStrategy` / `graphicsLayer` / `drawPath` / `drawCircle` / `drawLine` / `drawImage`: **zero hits** in `native/` and `app/android/` (main Kotlin, tests included).
- `CustomPainter` / `CustomPaint` / `Canvas` / `Paint` / `LinearGradient` / `RadialGradient` / `SweepGradient` / `shouldRepaint` / `RepaintBoundary` / `FragmentProgram`: **zero hits** in `app/lib/` (Dart).
- `Path(` / `Brush.` / `Stroke(`: **zero hits** in native Kotlin.
- `*.agsl` / `*.glsl` / `*.frag` / `*.vert` files: **none** in the tree.
- `lottie` (any case): **zero hits** in `app/`, `native/` (deps, code, assets). No animation assets under `app/assets/` (only `fixtures/` test media + `models/selfie_segmenter.tflite`).
- Whole-tree sweep (excluding `.git`, excluding `build/`) for `drawWithCache|RuntimeShader|ShaderBrush|rememberTextMeasurer|CustomPainter|CustomPaint|CompositingStrategy|BlendMode.Clear|LottieAnimation|rememberLottie`: **zero hits**.
- `Animated*` / `Tween` / `AnimationController`: **zero hits** in `app/lib/`.

What the UI actually draws:
- **Native viewer** (`ViewerScreen.kt`, read in full): bitmap thumbnails via `Image(bitmap.asImageBitmap())` — grid cells (`:204-212`) and detail view (`:264-271`) — plus plain `Text`/`Button`/`Column`/`Row` layout. No Canvas, no progress indicator, no zoom/pan gesture handling.
- **Flutter screens:** one `CircularProgressIndicator()` in the whole app — the boot spinner (`app/lib/main.dart:87`, indeterminate, correct usage). Every long-running operation signals "running" only by flipping a button label (see G1-1).
- **Pixel manipulation** (`app/lib/features/manip/pixel_ops.dart`): `package:image` bitmap ops (`copyCrop`, `copyResize`) — bitmap work, not Canvas drawing; out of Pack 3 scope, and the handbook gives no help here (Gap 1 — see below).
- **Debug overlay** (`native/debug_overlay/`): no Canvas/draw hits in main code.

Consequence: Pack 3's rules 4–7 (Golden Rules) and decoder rows 10–13 are **vacuous** on the current codebase — there is no draw loop to mis-allocate in, no shader to leave unguarded, no blend mask to render black. The handbook's per-repo table says it plainly: "Vision-Engine viewer: panel 3 for metadata overlays and progress UI; the thumbnails themselves are bitmaps, which no panel in this gallery covers." Both findings below are the two places where a panel-3 pattern is *missing*, not misused.

## New findings

### G1-1 — MINOR — No progress affordance on any long-running operation; five screens signal "running" only by flipping a button label

- **Files:**
  - `app/lib/features/erase/erase_screen.dart:28,60-80` — `_running` bool; button disabled while running, no indicator during the cloud-erase HTTP call.
  - `app/lib/features/manip/manip_screen.dart:30,49-53,111,202` — `_running` bool; button label becomes `Text('Running...')` (`:202`) while EXIF/pixel ops run.
  - `app/lib/features/rename/dcim_screen.dart:24,63-94` — `_running` bool on both execute and undo paths; no indicator.
  - `app/lib/features/slideshow/slideshow_screen.dart:26,45-49,75,91-95,120` — `_running` bool on both the GIF (`_run`) and MP4 (`_runMp4`, ffmpeg export — the longest operation in the app) paths; no indicator.
  - `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt:142-144` — grid loading is bare `Text(text = "Loading...")`; per-cell placeholder is `Text(text = "Loading...")` (`:226-228`). No indicator of any kind in native.
- **Handbook rule:** Pack 3 §3.2 `RadialMeter` pattern + Pack 4 Template C ("Build a 60fps … waveform + glow … read amplitude inside `onDrawBehind` via a lambda"); Golden Rule 4 — pass progress lambdas, read animated floats inside `{ progress }` or `onDrawBehind` so the parent never recomposes.
- **Evidence:** `CircularProgressIndicator|LinearProgressIndicator|Slider|Gauge` grep over `app/lib/` returns exactly one hit — the boot spinner in `main.dart:87`. The `_running`-bool pattern is consistent across all five Flutter screens and is the *only* running-state feedback anywhere. The MP4 export path (`_runMp4`) runs ffmpeg with no progress surface at all — on a multi-photo export the user watches a disabled button.
- **Why MINOR, not MAJOR:** the operations complete and report success/failure; nothing is lost or corrupted. The defect is feedback, not function. The native viewer's "Loading..." text is the same shape (a large folder loads with no sense of progress), but the thumbnail pipeline does know `loadedCount` vs total, so a determinate meter is possible there.
- **Fix shape:** (a) cheap: add `CircularProgressIndicator()` (indeterminate) next to the running button on the four Flutter screens, and in the native grid while `loading && records.isEmpty()`; (b) Template C shape where a fraction is known: a `drawWithCache` `RadialMeter` (270° sweep from 135°, `StrokeCap.Round`, cached `Brush.sweepGradient`, `levelProvider()` lambda read inside `onDrawBehind`) for thumbnail page-load progress (`loadedCount / total`) and, if ffmpeg progress parsing is ever added, MP4 export. Do NOT read the progress value in the composable body — the lambda rule is the whole point.
- **PR plan:** one PR, `feat/flutter-native-progress-affordances` — `erase_screen.dart`, `manip_screen.dart`, `dcim_screen.dart`, `slideshow_screen.dart`, `ViewerScreen.kt`, + widget tests asserting the indicator appears while `_running`/`loading` and disappears after. Laptop verify: `flutter test` + on-device run of an MP4 export and a large-folder load on the B160V. **Not covered by PR #15** (its diff contains no progress-indicator change — verified by grepping the PR #15 diff for `ProgressIndicator|Canvas|drawWithCache`).

### G1-2 — MINOR (capability gap, not a defect) — ViewerDetail has no pinch-zoom or pan; the detail image is a static `FillWidth` image

- **File:** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt:264-271` — detail `Image(bitmap = bitmap.asImageBitmap(), contentScale = ContentScale.FillWidth)` with no `graphicsLayer`, no `pointerInput`, no transform state.
- **Handbook rule:** Pack 3 §3.3 `withTransform { translate; rotate; scale; clipPath }` — the prescribed shape for pan/zoom; Golden Rule 4 (read animated scale/offset inside Draw, not Composition).
- **Evidence:** full read of `ViewerScreen.kt` — there is no gesture handling anywhere in the viewer (no `detectTransformGestures`, no scale/offset state). The detail view shows the thumbnail at fill-width only; a user cannot zoom into a photo to check focus or read small text. This is a missing feature, not a bug in existing drawing code — there is no hand-rolled transform math to replace, so task item 4 has no defect to file.
- **Caveat (honest):** the handbook has **no gesture/hit-testing content at all** (Gap 5 — `pointerInput`, `detectTransformGestures`, `detectDragGestures` never appear), so the gesture half of this work comes from the Jetpack Compose handbook Pack 3, not from this set. This set contributes only the `withTransform` draw-side shape.
- **Fix shape:** add pinch-zoom to `ViewerDetail` via `Modifier.graphicsLayer { scaleX/scaleY/translationX/translationY }` driven by `detectTransformGestures`, with the image drawn inside a `withTransform { translate(pan); scale(zoom) }` block if any Canvas overlay is ever added on top. Keep the current `FillWidth` image as the zoom-1.0 base.
- **PR plan:** one PR, `feat/native-viewer-detail-zoom` — `ViewerScreen.kt` + `ViewerViewModel.kt` (zoom state, `rememberSaveable` per V-M4/K2-2) + instrumented test rotating + zooming on the B160V. Laptop verify: full Gradle gate + device check (pinch to 2×, pan, rotate, back — image returns to fit). **Not covered by any open PR** (no PR touches `ViewerScreen.kt`).

## Duplicates — none

Verified by grepping both prior audit reports for `canvas|drawWithCache|AGSL|RuntimeShader|lottie|Filament|CustomPaint|drawText|BlendMode`: **zero mentions** in either. The Dec 4 audit (`~/workspace/your_files/vision-engine-adversarial-audit-2026-12-04.md`) and the Kotlin-handbook audit (`~/workspace/your_files/vision-engine-kotlin-handbook-audit-2026-12-04.md`) filed nothing in the graphics-drawing area — the Dec 4 audit's B2 (grid thumbs never EXIF-corrected) is a *bitmap/EXIF* bug, and this handbook gives zero help for it (Gap 1, below). No finding here duplicates or re-files B2.

## Covered by open draft PRs — none

Checked `gh pr diff` (full diff, grepped for `canvas|drawWithCache|drawBehind|RuntimeShader|CustomPaint|CustomPainter|BlendMode|CompositingStrategy|ProgressIndicator|RadialMeter|Lottie|Filament`) for all four open drafts:
- **PR #14** (Dart rename integrity): no graphics terms in the diff.
- **PR #15** (Dart slideshow + manip safety): no graphics terms in the diff — it touches `slideshow_screen.dart` and `manip_screen.dart` but adds no progress indicator or drawing.
- **PR #16** (native rename safety): no graphics terms in the diff.
- **PR #17** (Kotlin handbook PDFs): docs only.
Zero findings covered by an open PR.

## Checked, no finding (with reasoning — these were investigated, not skipped)

- **Task item 1 — allocation in draw (decoder row 10):** no finding. There is no `Canvas {}` / `onDrawBehind {}` anywhere to allocate in. The rule is vacuous on this codebase.
- **Task item 2 — drawWithCache:** no finding. No Canvas site exists; nothing is rebuilt per frame. The boot `CircularProgressIndicator` is a stock composable, not custom drawing.
- **Task item 3 — `Path.rewind()`:** no finding. No per-frame `Path()` allocation exists — no dynamic plots, waveforms, or live-drag edges anywhere. (The `image`-package pixel ops allocate bitmaps per op, not per frame; that is bitmap work, not a draw-loop allocation.)
- **Task item 4 — `withTransform`:** no finding. No hand-rolled pan/zoom/rotate math exists anywhere in the repo. See G1-2 for the capability gap.
- **Task item 5 — `drawText` / `rememberTextMeasurer` for metadata labels:** investigated, **deliberately not filed**. `ViewerDetail` renders the 11 photo / 10 video fields as composable `Text` rows in a vertically scrolling `Column` (`ViewerScreen.kt:239-258`). The handbook's `drawText()` prescription is for labels that re-layout on every pan/zoom frame — here there is no pan/zoom, no animation, and the list scrolls once per user gesture. Moving static labels into a Canvas would lose TalkBack accessibility and text selection for zero measured gain. If the detail view ever gains pan/zoom (G1-2), re-examine `drawText()` for the overlay labels then.
- **Task item 6 — `BlendMode.Clear` / Offscreen (decoder row 11):** no finding. No `BlendMode` usage exists anywhere; nothing renders black that should be transparent.
- **Task item 7 — AGSL `RuntimeShader` (decoder row 13, Golden Rule 7):** no finding — and the absence is not a defect. No `RuntimeShader`/`ShaderBrush` usage exists, so there is no unguarded shader. Recorded for the future: `minSdk` is 26, so any future AGSL work needs the `Build.VERSION.SDK_INT >= 33` guard plus a cached `Brush.radialGradient` fallback below API 33.
- **Lottie (Pack 2):** no finding in this track (motion/animation track's scope) — recorded only as absence: no `lottie-compose` / `dotlottie-android` dependency, no `.lottie`/`.json` animation asset. The only loading animation in the app is the stock boot spinner.
- **Filament (Pack 1):** not applicable to Vision-Engine (no 3D renderer, no `.filamat`/`.glb`/`.ktx` assets, no `Engine`/`ModelViewer`) — the Filament verdict belongs to the G3 track; this track confirms only that no Filament code exists to audit.
- **B2 (grid thumbs never EXIF-corrected):** explicitly out of scope for this lens. The handbook contains **no** `Bitmap` / `BitmapFactory` / `ImageDecoder` / `ExifInterface` / `inSampleSize` / `loadThumbnail` content at all (Gap 1). The B2 fix stays `ExifInterface` + rotation / `ImageDecoder` + sampling from the Android docs, not from here. Not re-filed.

## PR-plan summary (for the parent / Glenn's call)

| # | PR | Files | Verify (laptop) |
|---|---|---|---|
| G1-1 | Progress affordances on long-running screens (indeterminate spinner now; `RadialMeter`/`drawWithCache` where a fraction is known) | `erase_screen.dart`, `manip_screen.dart`, `dcim_screen.dart`, `slideshow_screen.dart`, `ViewerScreen.kt` | `flutter test` + on-device MP4 export and large-folder load on the B160V |
| G1-2 | Pinch-zoom in ViewerDetail (`graphicsLayer` + `withTransform`; gestures per Compose handbook Pack 3) | `ViewerScreen.kt`, `ViewerViewModel.kt` | Full Gradle gate + device check (pinch 2×, pan, rotate, back) |

## Handbook caveats applied

- No date/version printed — cite as "undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era".
- "70–85% smaller" (`.lottie` vs `.json`) is an unsourced range — directional only.
- Template B's `R.raw.voice_orb.lottie` is invalid (file `res/raw/voice_orb.lottie`, reference `R.raw.voice_orb`) — do not copy literally.
- Decoder row 13's wording is sloppy (`RuntimeShader` on API 31 fails at class linkage, not a shader crash) — the `SDK_INT >= 33` guard is correct.
- Filament teardown snippet is incomplete as printed (destroys material only, never `Engine`/`Renderer`/`Scene`/`View`) — not applicable here (no Filament).
- No dependency versions pinned (Filament `1.x.y`, `lottie-compose`/`dotlottie-android` unversioned) — verify current releases before adding any of the three.
- Gap 2 (no `RenderEffect`/blur API), Gap 3 (no performance measurement — no Macrobenchmark/JankStats/FrameMetrics/`dumpsys gfxinfo`), Gap 4 (no 16 KB mention — the Flutter `.so` question is K3-5, already filed in the Kotlin audit, not re-filed here), Gap 5 (no gesture/hit-testing content) — all noted; none produced a finding in this track.
- No contradictions with the Jetpack Compose or Kotlin Android handbooks on the rules that touch this repo (`drawWithCache`, lambda progress reads, AGSL API 33+ + fallback all agree).
