# Vision-Engine Android-Graphics-handbook audit — Filament/3D verdict + graphics-adjacent surface (Pack 1 + Pack 4 gallery)

**Head:** main `b5d0af0` ("docs: reconcile audit 2026-12-04 (S5 merged, MP8, counts, B160V) (#18)")
**Lens:** Android Graphics & Motion Master Handbook notes, `~/workspace/research_notes/android-gfx-master-handbook-notes.md` (757 lines, undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era). Pack 1 (§1.1–1.4 Filament/.filamat) + Pack 4 §4.1 (4-renderer decision gallery), §4.2 decoder rows 1–4, §4.3 Template A, §4.4 Golden Rules 1–2, 8, plus §6 gaps 1–5.
**Method:** read-only. Worktree `~/workspace/ve-audit-gfx-3` (detached at `b5d0af0`). No file modified, nothing cloned/fetched/pushed. Every claim verified by reading the file at head or by grep.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 1 MINOR new finding.** Plus 1 duplicate (K3-5), 1 out-of-scope item with a correction to the handbook notes' attribution, and 8 verified N/A items. The graphics surface of this repo is tiny by design: zero Canvas, zero Lottie, zero Filament, zero AGSL in either app. The handbook's own per-repo table predicted exactly that ("Viewer overlays: `drawText()` metadata labels on detail view, `drawWithCache` for any progress/level meters" — neither exists yet, because there are no overlays or meters to draw).

## New findings

### MINOR

#### G3-1 — No visual progress affordance anywhere a user waits: every long-running state is bare text
- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt:143` (`Text(text = "Loading...")` while a folder opens), `:222` (per-cell pending state is `Text("Loading...")`); `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerScreen.kt:203` (`Text(text = "Executing…")` during a rename batch); `app/lib/features/slideshow/slideshow_screen.dart` (`_running` bool gates re-entry at `:59-76` / `:141-160` but drives no indicator at all during ffmpeg GIF/MP4 builds).
- **Handbook rule:** Pack 2 per-repo table — "Loading-state animation in the viewer" is the named Vision-Engine application of this set; Pack 4 gallery panel 2 (Lottie) / panel 3 (Canvas meter) are the renderer choices for it. Golden Rule 4 (progress lambdas) is the mechanism if the indicator is ever driven by a live fraction.
- **Evidence:** `grep -rn "CircularProgressIndicator|LinearProgressIndicator"` over `native/` (Kotlin) and `app/` (Dart) returns exactly **one** hit in the whole repo: the boot spinner at `app/lib/main.dart:87` (`Center(child: CircularProgressIndicator())` while `_boot == null`). No `Shimmer`, no Lottie, no determinate progress anywhere. The viewer, the renamer, and the slideshow all report "busy" as a static string, so the user cannot distinguish "working" from "stuck" — the exact failure mode a loading animation exists to prevent.
- **Why MINOR, not MAJOR:** the states are honest (the text is truthful, the buttons are disabled/gated where it matters — RenamerScreen `:156,195,232` disable during execute), nothing lies or loses data. It is a UX affordance gap, not a correctness defect.
- **Fix shape (zero new deps):** `CircularProgressIndicator()` next to the loading text at ViewerScreen `:143` and RenamerScreen `:203`, a small spinner in place of the per-cell pending `Text` at ViewerScreen `:222`, and a `CircularProgressIndicator` in `slideshow_screen.dart` while `_running` (with the buttons' `onPressed` set to null while running, so the silent no-op tap also goes away). The Lottie variant (a `.lottie` loading pulse via `lottie-compose`, Pack 2) is the richer alternative and belongs to track G2 — do not add the dep for this fix alone.
- **PR plan:** one PR — `ViewerScreen.kt`, `RenamerScreen.kt`, `slideshow_screen.dart` + screen tests asserting the indicator is present while loading/executing/running. Laptop verify: full host gate (`.\gradlew.bat :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/`, `flutter test` in `app/`) + device check on the B160V (loading states visibly spin). **Not covered by open PR #15** — its `slideshow_screen.dart` diff contains no progress/indicator/spinner change (verified from `gh pr diff 15`).

## Duplicates — already filed, not re-counted

| Earlier ID | Finding | Status at `b5d0af0` |
|---|---|---|
| K3-5 (Kotlin-handbook audit) | 16 KB ELF alignment unproven for the Flutter shell's native libs (ffmpeg-kit + tflite `.so`); no NDK pin, no flag, no check | Still present, unchanged. This track re-verified the native half independently (see "Verified N/A" §4): zero `.so`, zero JNI, zero `System.loadLibrary` / `external fun` under `native/`, so 16 KB remains N/A for `vision-app` and open-but-unverified for the Flutter shell exactly as K3-5 filed it. Nothing in this repo's graphics surface adds a new native-lib concern K3-5 missed — no Filament dep, no new plugin with `.so` (see §1). |
| C-M11 (Dec-4 audit, native half) | Release gate entirely absent (R8 off, no shrinking, no 16 KB check) | Still present; the 16 KB half is K3-5 above. This handbook never mentions 16 KB (Gap 4), so nothing new to add from this lens. |

## Out of scope — B2, with a correction to the handbook notes' attribution

**B2 (grid thumbnails never EXIF-corrected) is NOT filed here.** The handbook gives zero help for it (Gap 1: no `Bitmap` / `BitmapFactory` / `ImageDecoder` / `ExifInterface` content at all), as the task brief states.

**Correction:** the handbook notes' Gap 1 attributes B2 to Vision-Engine ("Vision-Engine bug B2 … audit 4 Dec, main `f74c027`"). That attribution is wrong on the evidence. `f74c027` is **Sovereign Tagger's** main, and the B2 wording ("viewer orientations 2/4/5/7 fall through; grid thumbs never EXIF-corrected") matches the Tagger audit's B2, not anything in the Vision-Engine Dec-4 audit (whose Flutter B2 is the EXIF `_edit`-copy issue, fixed by open PR #15). In Vision-Engine native at `b5d0af0` the thumbnail path **is** EXIF-correct, verified end to end:

- Both fetch paths read the orientation and pass it through: `MediaPipeline.kt:228` (`fetchPhotoThumb`, file path) and `:246` (`fetchPhotoThumbUri`, URI path) — `val orientation = record.photo?.orientation?.value?.toInt()` → `decodePhotoThumb(bytes, orientation, key)` → `PhotoThumbs.decodeThumbnail(bytes, orientation, …)` (`:295-297`).
- `PhotoThumbs.applyOrientation` (`PhotoThumbs.kt:129-160`) handles all 8 EXIF values with the canonical `Matrix` ops (2 flip-H, 3 rotate-180, 4 flip-V, 5 rotate-90 + flip-H, 6 rotate-90, 7 rotate-270 + flip-H, 8 rotate-270; `else` returns the source untouched).
- Orientation is populated by the probe: `AndroidMetadataExtractor.probePhotoFile` / `probePhotoUri` → `ExifReader.readPhoto` → `orientationField` (`ExifReader.kt:42-53,83-86,119`).
- The Dec-4 Vision-Engine audit already verified this as sound: "EXIF orientation math matches the canonical mapping with test vectors for all 9 values."
- The S5 blueprint specs it: "256px thumbs, orientation-applied" (`blueprints/standalone-v1/S5-MP7-VIEWER.md:71,118`).

So: B2 is closed / never-open in Vision-Engine native. The B2 fix stays `ExifInterface` + rotation from the Android docs, and it belongs to the Tagger repo where it was filed — not to this audit.

## Verified N/A (with grep evidence — a verified N/A is a result)

### 1. Filament — N/A, zero presence, zero plans
- `grep -rniE "filament|gltfio|\.filamat|matc|ModelViewer|cmgen|KTX1Loader|IndirectLight|setParameter"` over all `.kt` / `.kts` / `.dart` / `.md` / `.yaml` / `.gradle` files: **zero real hits** (only `match` word-fragments in prose and unrelated `match` identifiers). `find . -name "*.glb" -o -name "*.gltf" -o -name "*.filamat" -o -name "*.mat" -o -name "*.ktx" -o -name "*.hdr"`: **zero files**. `grep -rniE "filament|lottie|3d |Canvas|drawWithCache"` over `blueprints/` and `docs/`: **zero hits** — no 3D work is planned anywhere in the blueprints.
- **Verdict:** Pack 1 does not apply. The viewer shows photos/videos; there is no 3D orb, product viewer, or GLB mesh anywhere in scope, and the handbook's own per-repo table says Filament is "Not applicable (no 3D)" for Vision-Engine. **Do not adopt Filament.** Decoder rows 1–4 and Template A are N/A with the same evidence — no findings filed for them. Golden Rules 1–2 and 8 bind only if Filament is ever adopted; they are recorded here as conditional, not as findings.

### 2. AGSL / RuntimeShader — N/A, zero presence
- `grep -rniE "RuntimeShader|ShaderBrush|AGSL|FragmentProgram|RuntimeEffect"` over all `.kt` / `.dart`: **zero hits**. Nothing in either app runs a custom GPU shader, so Golden Rule 7 (guard with `SDK_INT >= 33` + cached gradient fallback) has nothing to guard. If a shader is ever added (e.g. an orb-style glow on a viewer overlay), the guard + fallback is mandatory from the first commit — record it as a standing rule, not a finding.

### 3. Lottie — N/A in code; Pack 2 owned by track G2
- `grep -rniE "lottie"` over all `.kt` / `.kts` / `.dart` / `.yaml`: **zero hits**. No `lottie-compose` / `dotlottie-android` dep in any `build.gradle.kts`, no `lottie` package in `app/pubspec.yaml`, no `.lottie` / `.json` animation asset in the repo. The absence is noted here for the record; the loading-state application of Pack 2 is track G2's scope, and the zero-dep half of that gap is filed above as G3-1.

### 4. Native `.so` / JNI — N/A, zero presence (K3-5's native half, re-verified)
- `grep -rniE "loadLibrary|external fun|System\.load|\.so\b|jniLibs|useLegacyPackaging"` over `native/` and `app/android/`: **zero hits**. `find . -name "*.so"`: **zero files**. The native Kotlin app is Kotlin-only, exactly as the Kotlin audit's K3-5 recorded. No graphics-surface change since `b2f3503` adds a native lib.

### 5. Compose Canvas in native — N/A, zero usage
- `grep -rln "Canvas|drawWithCache|drawBehind|drawArc|drawText|rememberTextMeasurer"` over `--include="*.kt" native/`: **zero files**. The native app contains no custom drawing at all. Pack 3's zero-allocation rules (Golden Rules 4–6, decoder rows 10–12) therefore have no violations to find — there is no `Path` / `Brush` / `Stroke` allocated inside a draw loop because there is no draw loop. The viewer is `LazyVerticalGrid` + plain `Image(bitmap.asImageBitmap())` composables (`ViewerScreen.kt:148-174` grid, `:206-212` cell, `:266-270` detail) with `Text` labels; the renamer and debug overlay are plain composables throughout.

### 6. Dart custom painting — N/A, zero usage
- `grep -rniE "CustomPainter|CustomPaint|Canvas\(|Paint\(\)|shouldRepaint|RepaintBoundary|drawImage|drawArc|drawRect|drawText"` over `--include="*.dart" app/ packages/`: **zero hits**. The Flutter side does no custom painting either — the slideshow screen (`app/lib/features/slideshow/slideshow_screen.dart`, 182 lines) shows picked filenames as `ListTile` titles and build results as log lines; it never previews an image (no `Image.file` / `Image.memory` / `Image.asset` anywhere in `app/lib/`), and it draws nothing custom. Pack 3's discipline-as-principles (cache `Paint`/`Gradient`, `shouldRepaint`, `RepaintBoundary`) has no code to apply to.

### 7. Debug overlay — plain composables, no drawing
- `native/debug_overlay/` is 10 files (`MainActivity.kt`, `AutoChecks.kt`, `ChecklistItem.kt`, `ChecklistProvider.kt`, `ChecklistStore.kt`, `DefaultItems.kt`, `OverlayConfig.kt`, `AndroidManifest.xml`, `build.gradle.kts`, `README.md`). `grep -rniE "Canvas|drawWithCache|drawBehind|Paint|Path\("` over it: **zero hits**. The overlay renders checklist state as ordinary composables; nothing to audit under Pack 3.

### 8. Decoder rows 1–4, Template A — N/A
- All four Filament decoder rows and Template A presuppose a Filament integration. Per §1 there is none; no findings filed.

## Gallery decision-map check (§4.1) — repo matches the map

The handbook's decision map says Vision-Engine viewer = **panel 3 (Canvas) for metadata overlays and progress UI**, and explicitly that **thumbnails are bitmaps, which no panel covers**. Verified against the code:

- **Thumbnails as bitmaps — correct.** Grid and detail render decoded bitmaps through `Image(bitmap.asImageBitmap())` (`ViewerScreen.kt:206`, `:266`). No bitmap operation is done inside a Canvas (there is no Canvas), and no vector/3D renderer is misapplied to photo content. The map's "no panel covers thumbnails" holds.
- **Metadata overlays — absent, by design, not a mismatch.** Metadata is rendered as `Text` rows *below* the image in the detail view (`ViewerScreen.kt:274-292`: label/value/provenance per field), not as an overlay *on* the image. That is a layout choice, not a wrong-renderer choice; adding a Canvas overlay would be a new feature, not a fix. No finding.
- **Progress UI — absent; filed as G3-1.** The one place the map's panel-3/2 promise is unmet in the repo.
- **No wrong-renderer mismatches found.** Nothing in the repo uses Filament, Lottie, AGSL, or Canvas where another panel would be correct, and nothing uses a composable-per-item where the handbook's Canvas rule would demand drawing (see "Considered and rejected" below).

## Considered and rejected (not filed)

- **Detail-view metadata as ~33 `Text` composables vs `drawText()` in Canvas.** The detail view renders ~11 photo fields as one `Row` each with three `Text`s (label, value, provenance) — `ViewerScreen.kt:274-292`. The handbook's `rememberTextMeasurer()` + `drawText()` guidance (§3.3, §3.5 item 3) targets labels that pay a Layout pass **per pan/zoom frame** (the LexiForge Mind Map). The detail view is static: the fields compose once, never animate, never recompose on scroll (the `Column` is vertically scrolled, not drawn per frame). Moving them into a Canvas would save nothing measurable and would lose accessibility (TalkBack reads `Text`; `drawText()` output is not semantics). **Correct as written; no finding.**
- **Detail view shows the cached 256px thumb at full width** (`ViewerScreen.kt:264-271`, `ContentScale.FillWidth`). A ~4x upscale of a 256px JPEG on a phone screen. **As-designed, not a finding:** S5 Q4 decided it — "the cached 256px thumb is the detail image for v1; no larger decode" (`blueprints/standalone-v1/S5-MP7-VIEWER.md:342-347,402-403,903`). Reopening it is a product decision (detail full-resolution decode), not a graphics-lens defect.
- **Slideshow screen never previews picked photos or the built output.** The screen lists filenames and log lines only. A preview would be an `Image` widget, not a Canvas/Lottie/Filament concern, and the Dec-4 audit did not flag it. **Feature gap, not a graphics finding; no filing.**
- **Grid cells crop thumbs to 1:1 squares** (`ViewerScreen.kt:210-213`, `aspectRatio(1f)` + `ContentScale.Crop`) while thumbs keep their native aspect ratio (e.g. 256×384). **Display choice, not a defect; no finding.**

## Decisions / notes for Glenn (nothing built until he calls these)

1. **No UI element is a 3D candidate.** Nothing in the viewer (grid/detail), renamer, or slideshow would benefit from a Filament PBR treatment — the product is a photo/video renamer + viewer, not a 3D showcase. The handbook's per-repo table agrees ("Not applicable (no 3D)"). If a 3D treatment is ever wanted for any element, that is a product decision first; the version-lock + `matc` rebuild discipline (Golden Rule 1) and the 16 KB rule (K3-5) would both bind from day one.
2. **Loading-state animation: built-in indicator vs Lottie.** G3-1's fix needs no new dependency (`CircularProgressIndicator`). The richer Lottie loading pulse (Pack 2, `.lottie` asset + `lottie-compose`) is a design decision — it needs an authored animation file Glenn does not have yet. Recommend the built-in indicator now; Lottie only if a designer authors an animation.
3. **Detail full-resolution decode stays a v1 scope decision** (S5 Q4). Revisit only as a product call, not as an audit fix.

## Coverage vs open draft PRs

| Finding | PR #14 | PR #15 | PR #16 | PR #17 |
|---|---|---|---|---|
| G3-1 progress affordance | — (Dart rename) | **Not covered** (its `slideshow_screen.dart` diff has no progress/indicator change; native screens untouched) | — (native rename) | — (handbook PDFs) |
| K3-5 (duplicate) | — | — | — | — |

## Handbook caveats applied

- Version pins are illustrative, not recommendations (Filament `1.x.y`, `lottie-compose` / `dotlottie-android` unpinned — verify current releases before adding any dep).
- "70–85% smaller" (`.lottie` vs `.json`) is an unsourced range — directional only.
- Decoder row 13's wording is sloppy (`RuntimeShader` on API 31 fails as a linkage error, not a shader crash); the guard (`SDK_INT >= 33`) is correct. No AGSL exists here, so the row is moot.
- Template B's `R.raw.voice_orb.lottie` is not a valid resource reference (file `res/raw/voice_orb.lottie`, reference `R.raw.voice_orb`) — noted, not applicable here (no Lottie).
- Filament teardown snippet as printed is incomplete (destroys material only, not Engine/Renderer/Scene/View) — noted, not applicable here (no Filament).
- No date/version printed — cite as "undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era".
- Gaps honored, not worked around: Gap 1 (no bitmap/EXIF help — B2 out of scope, see above), Gap 2 (no RenderEffect/blur), Gap 3 (no measurement — Macrobenchmark/JankStats/`dumpsys gfxinfo` stay in the Kotlin notes §3.6), Gap 4 (no 16 KB mention — K3-5 governs), Gap 5 (no gesture/hit-testing).
