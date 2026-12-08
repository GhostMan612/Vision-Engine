# Vision-Engine adversarial audit — Android Graphics handbook lens (2026-12-04)

**Head:** main `b5d0af0` ("docs: reconcile audit 2026-12-04 (S5 merged, MP8, counts, B160V) (#18)")
**Lens:** Android Graphics & Motion Master Handbook, all 4 packs — notes at `~/workspace/research_notes/android-gfx-master-handbook-notes.md` (757 lines, undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era). Pack 1 (Filament PBR), Pack 2 (Lottie/DotLottie), Pack 3 (Compose Canvas/DrawScope/AGSL), Pack 4 (gallery, 13-row decoder, 3 prompt templates, Top 8 Golden Rules).
**Method:** three parallel read-only tracks in detached worktrees at `b5d0af0` (`~/workspace/ve-audit-gfx-1/2/3`). No files modified, nothing cloned/fetched/pushed. Track findings files: `~/workspace/ve-audit-gfx-1-findings.md` (Canvas/AGSL), `~/workspace/ve-audit-gfx-2-findings.md` (Motion/Lottie), `~/workspace/ve-audit-gfx-3-findings.md` (Filament/3D verdict).
**Prior audits:** the Dec 4 adversarial deep-audit (`~/workspace/your_files/vision-engine-adversarial-audit-2026-12-04.md`, main `e5f25db`) and the Kotlin-handbook audit (`~/workspace/your_files/vision-engine-kotlin-handbook-audit-2026-12-04.md`, main `b2f3503`) are the baseline. Findings that duplicate either are listed as DUPLICATE, not re-counted.
**Open PRs at audit time:** #14 Dart rename integrity, #15 Dart slideshow + manip safety, #16 native rename safety, #17 Kotlin handbooks (docs). Coverage is checked per finding.

## Verdict: NOT RECONCILED under this lens, no green light — but the lens barely touches this repo

**0 BLOCKER / 0 MAJOR / 3 MINOR new findings.** (The three tracks filed 5 MINORs between them; three were the same progress-affordance gap seen from three angles — G1-1, G2-1, G3-1 — merged into one finding, G-1, below. The merge is stated, not hidden.)

The headline fact, established by grep, not sampling: **there is zero custom drawing anywhere in this repo.** Zero hits for `Canvas` / `drawBehind` / `drawWithCache` / `DrawScope` / `Path` / `Brush` / `RuntimeShader` / `BlendMode` / `CompositingStrategy` / `graphicsLayer` in native Kotlin; zero `CustomPainter` / `CustomPaint` / `Canvas` / `Paint` / `FragmentProgram` in Dart; no `.agsl` / `.glsl` / `.frag` / `.vert` files; no Lottie anywhere; no `Animated*` / `Tween` / `AnimationController` in `app/lib/`. Pack 3's Golden Rules 4–7 and decoder rows 10–13 are vacuous on the current codebase — there is no draw loop to mis-allocate in, no shader to leave unguarded, no blend mask to render black. The handbook's own per-repo table predicted exactly this: "Vision-Engine viewer: panel 3 for metadata overlays and progress UI; the thumbnails themselves are bitmaps, which no panel in this gallery covers."

The three findings below are all in the "missing affordance" shape, not defects in existing drawing code. Nothing found here corrupts data, loses a file, or mis-renders a pixel.

---

## New findings

### G-1 — MINOR — No progress affordance on any long-running operation (merged from G1-1 + G2-1 + G3-1)

All three tracks filed this independently from different angles; it is one finding, counted once.

- **Rule:** Pack 3 §3.2 `RadialMeter` pattern + Pack 4 Template C (read amplitude/progress inside `onDrawBehind` via a lambda); Pack 2 per-repo table — "Loading-state animation in the viewer" is the named Vision-Engine application of this set; Golden Rule 4 — pass progress lambdas so the parent never recomposes.
- **Evidence — exactly one progress indicator exists in the whole repo:** the boot spinner at `app/lib/main.dart:87` (`Center(child: CircularProgressIndicator())` while `_boot` is null). Native code has zero `ProgressIndicator` of any kind.

| Screen | What the user sees while it runs | File:line |
|---|---|---|
| Slideshow GIF (`_run`) | Button stays wired, label never changes, no spinner — MP4/ffmpeg export is the longest operation in the app | `slideshow_screen.dart:26,45-49,75,91-95,120,145-161` |
| Slideshow MP4 (`_runMp4`, ffmpeg) | Same — taps during the run hit the early-return guard and silently no-op | `slideshow_screen.dart:91-95,158-161` |
| Erase (cloud HTTP round-trip) | Button stays wired (`onPressed: _run`), label never changes, no spinner | `erase_screen.dart:28,60-64,146-149` |
| DCIM execute / undo (byte-proof re-read over a whole folder) | All three buttons always wired, labels never change, no spinner | `dcim_screen.dart:24,63-66,84-88,126-134` |
| Manip (EXIF/pixel ops) | **The one correct screen** — label swaps to `"Running..."` while `_running` | `manip_screen.dart:30,61-67,202` |
| Native viewer folder load | Bare `Text("Loading...")`; per-cell placeholder is `Text("Loading...")` | `ViewerScreen.kt:142-144,222` |
| Native renamer execute | Static `Text("Executing…")` — buttons ARE disabled while executing (`:156,195,232`), so the state is visible but static | `RenamerScreen.kt:202-204` |

- **Correction inside this finding (parent-verified):** the G1 track's line "erase button disabled while running" is wrong — `erase_screen.dart:146-149` wires `onPressed: _run` unconditionally; the `_running` guard is inside the handler. Same for DCIM and slideshow and Manip: the buttons are never disabled; only Manip's label changes. The native renamer is the only screen that actually disables its buttons during a run.
- **Why MINOR, not MAJOR:** the operations complete and report success/failure; nothing is lost or corrupted. The defect is feedback, not function. The thumbnail pipeline knows `loadedCount` vs total, so a determinate meter is possible in the native viewer; ffmpeg progress parsing would be needed for a determinate MP4 meter.
- **Fix shape:** (a) cheap, zero new deps: copy the Manip pattern — `onPressed: _running ? null : _run` (and `_runMp4` / `_execute` / `_undo` / `_preview`) plus a visible busy marker (the Manip label swap `'Building…'` / `'Erasing…'` / `'Executing…'` or a `CircularProgressIndicator` next to the button); native: `CircularProgressIndicator()` next to the loading text at `ViewerScreen.kt:143` and `RenamerScreen.kt:203`, a small spinner in place of the per-cell pending `Text` at `ViewerScreen.kt:222`. (b) Template C shape where a fraction is known: a `drawWithCache` `RadialMeter` (270° sweep from 135°, `StrokeCap.Round`, cached `Brush.sweepGradient`, `levelProvider()` lambda read inside `onDrawBehind`) for thumbnail page-load progress (`loadedCount / total`). Do NOT read the progress value in the composable body — the lambda rule is the whole point. The Lottie variant (a `.lottie` loading pulse via `lottie-compose`, Pack 2) is the richer alternative and needs an authored animation file Glenn does not have yet — built-in indicator now, Lottie only if a designer authors one.
- **PR plan:** one PR, `feat/flutter-native-progress-affordances` — `erase_screen.dart`, `manip_screen.dart` (no change needed — the pattern source), `dcim_screen.dart`, `slideshow_screen.dart`, `ViewerScreen.kt`, `RenamerScreen.kt`, + widget tests asserting the indicator appears while `_running`/`loading`/`executing` and disappears after. Laptop verify: `flutter test` + `flutter analyze --no-pub` in `app/`, full Gradle gate from `native/`, on-device MP4 export and large-folder load on the B160V. **Not covered by PR #15** (its `slideshow_screen.dart` diff adds only the duration picker; no progress/indicator change) or any other open PR (verified by grepping all four PR diffs for `ProgressIndicator|Canvas|drawWithCache`).

### G-2 — MINOR — DCIM `_running` sticks `true` forever if execute/undo throws; the tab's buttons go dead with no error

- **Files:** `app/lib/features/rename/dcim_screen.dart` — `_execute` at `:62-79`, `_undo` at `:83-100`. Neither has `try`/`finally`. `app/lib/features/rename/dcim_rename_service.dart` — `roundTrip` at `:56`, `undo` at `:115`; the service file contains **zero** `try`/`catch`/`throw`.
- **Rule:** Pack 2 loading-state presentation — a busy flag that can wedge `true` is a loading state that can never clear.
- **Evidence:** `_execute` sets `_running = true`, then `await service.roundTrip(execute: true)`, then sets `_running = false` in a plain `setState` — no `finally`. Inside `roundTrip`, `_fnv1a` reads files with `file.openRead()` (`:156`), which throws `FileSystemException` if a file vanishes mid-run, and `File(manifestPath).writeAsStringSync(...)` throws if the manifest cannot be written. Nothing catches. If either throws, the exception propagates out of the screen handler (also uncaught there), `_running` stays `true`, and every subsequent tap on Preview/Execute/Undo hits the `if (service == null || _running) return;` guard — the buttons render normally but do nothing, with no error shown and no recovery except restarting the app. Reachability is an edge case (a file deleted between preview and execute, an unwritable manifest dir), which is why this is MINOR, not MAJOR.
- **Refuted sibling (checked, not filed):** the same shape was suspected in `erase_screen.dart` (`_run` at `:59-83` also has no `try`/`finally`), but the service catches internally on both paths — `_eraseOnDevice` wraps everything in `try/catch` returning a receipt (`erase_service.dart:74-145`), and `_eraseCloud` does the same (`:172-191`). `eraseBackground` cannot throw to the screen, so the erase flag always resets. Slideshow (`_run`/`_runMp4`) and Manip (`_run`) both reset `_running` in `finally` — verified, correct.
- **Fix shape:** wrap the `await` in `_execute` and `_undo` in `try/finally { setState(() => _running = false); }` and log the error into `_log` in a `catch` — the Manip `_run` shape (`manip_screen.dart:61-67`) copied verbatim. Optionally harden `roundTrip` itself to return a proof with `errors > 0` instead of throwing, per the Dec-4 B4 manifest-honesty direction.
- **PR plan:** fold into the G-1 PR (same file, same area) or a one-line follow-up — `dcim_screen.dart` only. Laptop verify: `flutter test` (a test that throws inside `roundTrip` and asserts `_running` clears and the error is logged) + device check. **Not covered by PR #14** — its `dcim_rename_service.dart` rewrite changes proof/manifest honesty, not the screen's `try`/`finally` shape.

### G-3 — MINOR (capability gap, not a defect) — ViewerDetail has no pinch-zoom or pan; the detail image is a static `FillWidth` image

- **File:** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt:264-271` — detail `Image(bitmap = bitmap.asImageBitmap(), contentScale = ContentScale.FillWidth)` with no `graphicsLayer`, no `pointerInput`, no transform state.
- **Rule:** Pack 3 §3.3 `withTransform { translate; rotate; scale; clipPath }` — the prescribed shape for pan/zoom; Golden Rule 4 (read animated scale/offset inside Draw, not Composition).
- **Evidence:** full read of `ViewerScreen.kt` — no gesture handling anywhere in the viewer (no `detectTransformGestures`, no scale/offset state). The detail view shows the thumbnail at fill-width only; a user cannot zoom into a photo to check focus or read small text. This is a missing feature, not a bug in existing drawing code — there is no hand-rolled transform math to replace.
- **Caveat (honest):** the handbook has **no gesture/hit-testing content at all** (Gap 5 — `pointerInput`, `detectTransformGestures`, `detectDragGestures` never appear), so the gesture half of this work comes from the Jetpack Compose handbook Pack 3, not from this set. This set contributes only the `withTransform` draw-side shape.
- **Fix shape:** add pinch-zoom to `ViewerDetail` via `Modifier.graphicsLayer { scaleX/scaleY/translationX/translationY }` driven by `detectTransformGestures`, with the image drawn inside a `withTransform { translate(pan); scale(zoom) }` block if any Canvas overlay is ever added on top. Keep the current `FillWidth` image as the zoom-1.0 base.
- **PR plan:** one PR, `feat/native-viewer-detail-zoom` — `ViewerScreen.kt` + `ViewerViewModel.kt` (zoom state, `rememberSaveable` per V-M4/K2-2) + instrumented test rotating + zooming on the B160V. Laptop verify: full Gradle gate + device check (pinch to 2×, pan, rotate, back — image returns to fit). **Not covered by any open PR** (no PR touches `ViewerScreen.kt`).

---

## Duplicates — already filed, not re-counted

| Earlier ID | Finding | Status at `b5d0af0` |
|---|---|---|
| Dec-4 Flutter grouped MINOR ("boot failure = permanent spinner") | `app/lib/main.dart` `_start()` (`:60-79`) has no `try`/`catch`: if `getApplicationDocumentsDirectory()` or `SettingsStore.load()` throws, `_boot` stays `null` forever and the app shows the `CircularProgressIndicator` at `:87` permanently — no error, no retry. | **Still present, verbatim.** Not covered by PR #14 (its `main.dart` diff is one line — `DcimScreen(settings: boot.settings)`, `:92`). Fix: wrap `_start()` in `try`/`catch`, show the error with a retry button. Fold into the G-1 PR or file as its own one-line fix. |
| K3-5 (Kotlin-handbook audit) | 16 KB ELF alignment unproven for the Flutter shell's native libs (ffmpeg-kit + tflite `.so`); no NDK pin, no flag, no check | Still present, unchanged. Re-verified independently: zero `.so`, zero JNI, zero `System.loadLibrary` / `external fun` under `native/`, so 16 KB remains N/A for `vision-app` and open-but-unverified for the Flutter shell exactly as K3-5 filed it. Nothing in this repo's graphics surface adds a new native-lib concern K3-5 missed — no Filament dep, no new plugin with `.so`. |
| C-M11 (Dec-4, native half) | Release gate entirely absent (R8 off, no shrinking, no 16 KB check) | Still present; the 16 KB half is K3-5 above. This handbook never mentions 16 KB (Gap 4), so nothing new to add from this lens. |

---

## Correction — the handbook notes misattribute Tagger's B2 to Vision-Engine

The handbook notes' Gap 1 attributes B2 to Vision-Engine ("Vision-Engine bug B2 … audit 4 Dec, main `f74c027`"). **That attribution is wrong on the evidence, and the parent verified it before repeating it:**

- `f74c027` is **Sovereign Tagger's** main, not Vision-Engine's. The B2 wording ("viewer orientations 2/4/5/7 fall through; grid thumbs never EXIF-corrected") matches the Tagger audit's B2, not anything in the Vision-Engine Dec-4 audit (whose Flutter B2 is the EXIF `_edit`-copy issue, fixed by open PR #15).
- In Vision-Engine native at `b5d0af0` the thumbnail path **is** EXIF-correct, verified end to end: both fetch paths read the orientation and pass it through (`MediaPipeline.kt:228` file path, `:246` URI path — `val orientation = record.photo?.orientation?.value?.toInt()` → `decodePhotoThumb(bytes, orientation, key)` → `PhotoThumbs.decodeThumbnail(bytes, orientation, …)` at `:295-297`); `PhotoThumbs.applyOrientation` (`PhotoThumbs.kt:129-160`) handles all 8 EXIF values with the canonical `Matrix` ops (2 flip-H, 3 rotate-180, 4 flip-V, 5 rotate-90 + flip-H, 6 rotate-90, 7 rotate-270 + flip-H, 8 rotate-270; `else` returns the source untouched); orientation is populated by the probe (`AndroidMetadataExtractor.probePhotoFile` / `probePhotoUri` → `ExifReader.readPhoto` → `orientationField`, `ExifReader.kt:42-53,83-86,119`). The Dec-4 Vision-Engine audit already verified this as sound: "EXIF orientation math matches the canonical mapping with test vectors for all 9 values." The S5 blueprint specs it: "256px thumbs, orientation-applied" (`S5-MP7-VIEWER.md:71,118`).

So: B2 is closed / never-open in Vision-Engine native. The B2 fix stays `ExifInterface` + rotation from the Android docs, and it belongs to the Tagger repo where it was filed — not to this audit. The handbook notes' Gap 1 should read "Tagger's B2" where it says "Vision-Engine bug B2". (The handbook gives zero help for the Tagger B2 either way — Gap 1 stands as a gap, only the attribution is wrong.)

---

## Verified N/A (with grep evidence — a verified N/A is a result)

- **Filament — N/A, zero presence, zero plans.** `grep -rniE "filament|gltfio|\.filamat|matc|ModelViewer|cmgen|KTX1Loader|IndirectLight|setParameter"` over all `.kt` / `.kts` / `.dart` / `.md` / `.yaml` / `.gradle` files: zero real hits (only `match` word-fragments). `find . -name "*.glb" -o -name "*.gltf" -o -name "*.filamat" -o -name "*.mat" -o -name "*.ktx" -o -name "*.hdr"`: zero files. `grep` over `blueprints/` and `docs/` for `filament|lottie|3d |Canvas|drawWithCache`: zero hits — no 3D work is planned anywhere in the blueprints. **Do not adopt Filament.** Decoder rows 1–4 and Template A are N/A with the same evidence. Golden Rules 1–2 and 8 bind only if Filament is ever adopted; recorded as conditional, not as findings. (Parent-verified: zero `filament` / `filamat` / `.glb` hits; the one 39-hit grep in the audit was the `matc` substring matching `match`.)
- **AGSL / RuntimeShader — N/A, zero presence.** Zero hits for `RuntimeShader|ShaderBrush|AGSL|FragmentProgram|RuntimeEffect` over all `.kt` / `.dart`. Nothing runs a custom GPU shader, so Golden Rule 7 (guard with `SDK_INT >= 33` + cached gradient fallback) has nothing to guard. If a shader is ever added, the guard + fallback is mandatory from the first commit — record it as a standing rule, not a finding. Note `minSdk` is 26, so any future AGSL needs the API 33 guard + radialGradient fallback.
- **Lottie — N/A, zero presence.** Zero hits for `lottie` over all `.kts` / `.kt` / `.yaml` / `.dart` / `.xml` / `.md`. No `lottie-compose` / `dotlottie-android` dep, no `lottie` package in `app/pubspec.yaml` (deps: `cupertino_icons`, `rename_core`, `metadata_core`, `media_library`, `path_provider`, `file_picker_platform_interface`, `image`, `shared_preferences`, `permission_handler`, `file_picker`, `tflite_flutter`, `ffmpeg_kit_flutter_new`), no `.lottie` file, no `res/raw/` directory at all. (Parent-verified: zero `lottie` hits repo-wide.)
- **Animation — N/A, zero presence.** Zero hits for `animation` / `AnimationController` / `TweenAnimationBuilder` / `AnimatedBuilder` / `InfiniteTransition` / `animateFloatAsState` in production code on either side. No per-frame animated value exists, so decoder row 6 (animation recomposes whole screen at 60fps) cannot fire, and the `progress = { progress }` lambda rule has nothing to bind to.
- **Compose Canvas in native — N/A, zero usage.** Zero files matching `Canvas|drawWithCache|drawBehind|drawArc|drawText|rememberTextMeasurer` under `native/`. The viewer is `LazyVerticalGrid` + plain `Image(bitmap.asImageBitmap())` composables (`ViewerScreen.kt:148-174` grid, `:206-212` cell, `:266-270` detail) with `Text` labels.
- **Dart custom painting — N/A, zero usage.** Zero hits for `CustomPainter|CustomPaint|Canvas\(|Paint\(\)|shouldRepaint|RepaintBoundary|drawImage|drawArc|drawRect|drawText` over `app/` and `packages/`. The slideshow screen (182 lines) shows picked filenames as `ListTile` titles and build results as log lines; it never previews an image (no `Image.file` / `Image.memory` / `Image.asset` anywhere in `app/lib/`).
- **Debug overlay — plain composables, no drawing.** 10 files; zero `Canvas|drawWithCache|drawBehind|Paint|Path\(` hits. The overlay renders checklist state as ordinary composables.
- **Native `.so` / JNI — N/A, zero presence (K3-5's native half, re-verified).** Zero hits for `loadLibrary|external fun|System\.load|\.so\b|jniLibs|useLegacyPackaging` under `native/` and `app/android/`; `find . -name "*.so"`: zero files.
- **Decoder rows 1–9, 13; Templates A and B; ClipSpec; KeyPath; RenderMode:** all N/A with the same zero-hit evidence. Template B is additionally invalid as printed (`R.raw.voice_orb.lottie` cannot exist — the file would be `res/raw/voice_orb.lottie`, the reference `R.raw.voice_orb`). Template C prescribes *how* to build a meter, not that one must exist — no Canvas meter exists, so it binds only to the G-1 fix.

---

## Considered and rejected (not filed)

- **Detail-view metadata as ~33 `Text` composables vs `drawText()` in Canvas.** The detail view renders ~11 photo fields as one `Row` each with three `Text`s (label, value, provenance) — `ViewerScreen.kt:274-292`. The handbook's `drawText()` guidance targets labels that pay a Layout pass **per pan/zoom frame** (the LexiForge Mind Map). The detail view is static: the fields compose once, never animate, never recompose on scroll. Moving them into a Canvas would save nothing measurable and would lose accessibility (TalkBack reads `Text`; `drawText()` output is not semantics). **Correct as written; no finding.** Re-examine only if the detail view ever gains pan/zoom (G-3).
- **Detail view shows the cached 256px thumb at full width** (`ViewerScreen.kt:264-271`, `ContentScale.FillWidth`). A ~4x upscale of a 256px JPEG on a phone screen. **As-designed, not a finding:** S5 Q4 decided it — "the cached 256px thumb is the detail image for v1; no larger decode" (`S5-MP7-VIEWER.md:342-347,402-403,903`). Reopening it is a product decision (detail full-resolution decode), not a graphics-lens defect.
- **Slideshow screen never previews picked photos or the built output.** The screen lists filenames and log lines only. A preview would be an `Image` widget, not a Canvas/Lottie/Filament concern, and the Dec-4 audit did not flag it. **Feature gap, not a graphics finding; no filing.**
- **Grid cells crop thumbs to 1:1 squares** (`ViewerScreen.kt:210-213`, `aspectRatio(1f)` + `ContentScale.Crop`) while thumbs keep their native aspect ratio (e.g. 256×384). **Display choice, not a defect; no finding.**
- **Lottie for loading states.** Absent from `app/pubspec.yaml`, correctly so — no concrete loading state in the Dart screens needs a vector animation. The boot spinner and the text states suffice; adding the `lottie` package would be garnish. If Glenn ever wants an animated viewer loading state, the handbook's choice is `.lottie` (never raw `.json`) via the Flutter `lottie` package, `RenderMode.AUTOMATIC` by default, `.lottie` in `assets/` — a product decision, not a fix.

---

## Decisions / notes for Glenn (nothing built until he calls these)

1. **No UI element is a 3D candidate.** Nothing in the viewer (grid/detail), renamer, or slideshow would benefit from a Filament PBR treatment — the product is a photo/video renamer + viewer, not a 3D showcase. If a 3D treatment is ever wanted for any element, that is a product decision first; the version-lock + `matc` rebuild discipline (Golden Rule 1) and the 16 KB rule (K3-5) would both bind from day one.
2. **Loading-state animation: built-in indicator vs Lottie.** G-1's fix needs no new dependency (`CircularProgressIndicator`). The richer Lottie loading pulse (Pack 2, `.lottie` asset + `lottie-compose`) is a design decision — it needs an authored animation file Glenn does not have yet. Recommend the built-in indicator now; Lottie only if a designer authors an animation.
3. **Detail full-resolution decode stays a v1 scope decision** (S5 Q4). Revisit only as a product call, not as an audit fix.
4. **Pinch-zoom in ViewerDetail (G-3)** is a capability decision — the feature does not exist today, and adding it is a product call, not a bug fix.

---

## Suggested PR split (for Glenn's call — build order)

1. **Busy-state visibility + DCIM flag safety** (G-1 + G-2 + Dec-4 boot-spinner duplicate): one small PR — `slideshow_screen.dart`, `erase_screen.dart`, `dcim_screen.dart` (disable buttons while `_running` + visible busy label/spinner, copy the Manip pattern; `try`/`finally` in DCIM `_execute`/`_undo` with the error logged), `ViewerScreen.kt`, `RenamerScreen.kt` (spinner next to the loading text), `main.dart` (boot `_start()` `try`/`catch` + error + retry instead of the permanent spinner). Laptop verify: `flutter test` + `flutter analyze --no-pub` in `app/`, full Gradle gate from `native/`, device tap-through on all three Dart screens + a large-folder load on the B160V.
2. **ViewerDetail pinch-zoom** (G-3): `ViewerScreen.kt` + `ViewerViewModel.kt` (zoom state, `rememberSaveable` per V-M4/K2-2) + instrumented test. Only if Glenn calls the capability decision. Laptop verify: full Gradle gate + device check (pinch to 2×, pan, rotate, back — image returns to fit).

**Laptop verification for all of the above:** `flutter analyze --no-pub`, `flutter test` in `app/`; `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/` in PowerShell with `$env:JAVA_HOME` / `$env:ANDROID_HOME` set per the repo runbook. **No Dart/Python CI covers UI busy states — do not merge on python-only CI.**

## Handbook caveats applied

- No date/version printed — cite as "undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era".
- "70–85% smaller" (`.lottie` vs `.json`) is an unsourced range — directional only.
- Template B's `R.raw.voice_orb.lottie` is invalid (file `res/raw/voice_orb.lottie`, reference `R.raw.voice_orb`) — do not copy literally.
- Decoder row 13's wording is sloppy (`RuntimeShader` on API 31 fails at class linkage, not a shader crash) — the `SDK_INT >= 33` guard is correct.
- Filament teardown snippet is incomplete as printed (destroys material only, never `Engine`/`Renderer`/`Scene`/`View`) — not applicable here (no Filament).
- No dependency versions pinned (Filament `1.x.y`, `lottie-compose`/`dotlottie-android` unversioned) — verify current releases before adding any of the three.
- Gap 2 (no `RenderEffect`/blur API), Gap 3 (no performance measurement — no Macrobenchmark/JankStats/FrameMetrics/`dumpsys gfxinfo`), Gap 4 (no 16 KB mention — K3-5 governs), Gap 5 (no gesture/hit-testing content) — all noted; none produced a finding in this track.
- No contradictions with the Jetpack Compose or Kotlin Android handbooks on the rules that touch this repo (`drawWithCache`, lambda progress reads, AGSL API 33+ + fallback all agree). The only tension is one of emphasis: the Compose handbook's orb is Canvas/AGSL, this set's orb is Filament PBR — two different answers to "how do I build a voice orb", not a contradiction. The Canvas/AGSL answer is the one already built (in LexiForge); the Filament answer is the heavier alternative.
- **Attribution correction (this audit's own):** the notes' Gap 1 misattributes Tagger's B2 to Vision-Engine (see the Correction section above). The gap itself (no bitmap/EXIF content) stands; only the attribution is wrong.
