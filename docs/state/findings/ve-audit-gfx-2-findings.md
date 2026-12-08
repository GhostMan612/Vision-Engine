# Vision-Engine Motion / Lottie / loading-state audit (Pack 2 lens) — 2026-12-04

**Head:** main `b5d0af0` ("docs: reconcile audit 2026-12-04 (S5 merged, MP8, counts, B160V) (#18)")
**Lens:** Android Graphics & Motion Master Handbook notes, `~/workspace/research_notes/android-gfx-master-handbook-notes.md` (757 lines, undated, AGSL API 33+ / `dotlottie-android` v2 / Filament `1.x.y` era). Pack 2 (§2.1–2.4: compressed `.lottie` ZIP vs raw `.json`, `rememberLottieComposition` + `LottieClipSpec`, `lottie-compose` vs `dotlottie-android`/ThorVG, `KeyPath` Material 3 recoloring, lambda scrubbing, `RenderMode`) + Pack 4 §4.2 decoder rows 5–9, §4.3 Template B, §4.4 Golden Rules 3–4.
**Method:** read-only. Worktree `~/workspace/ve-audit-gfx-2` (detached at `b5d0af0`). No file modified, nothing cloned/fetched/pushed.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 2 MINOR new findings.** Plus 1 Dec-4 duplicate confirmed still present, and 0 findings covered by open PRs #14–#17.

## Baseline facts (grep evidence — read before the findings)

The headline fact of this track is absence. Every claim below was verified by grep/read at `b5d0af0`, not assumed:

- **Zero Lottie anywhere.** `grep -rni "lottie"` over all `.kts` / `.kt` / `.yaml` / `.dart` / `.xml` / `.md` files returns **0 hits**. No `lottie-compose` or `dotlottie-android` dependency in any native `build.gradle.kts`; no `lottie` package in `app/pubspec.yaml` (dependencies are `cupertino_icons`, `rename_core`, `metadata_core`, `media_library`, `path_provider`, `file_picker_platform_interface`, `image`, `shared_preferences`, `permission_handler`, `file_picker`, `tflite_flutter`, `ffmpeg_kit_flutter_new` — nothing motion-related). No `.lottie` file, no Lottie-named file, no `res/raw/` directory at all.
- **Zero animation anywhere.** `grep -rni "animation"` over `native/` (`.kt`) + `app/lib` + `packages/` (`.dart`), excluding tests, returns **0 hits**. Zero `AnimationController`, `TweenAnimationBuilder`, `AnimatedBuilder`, `InfiniteTransition`, `animateFloatAsState`, `animateValueAsState`, `rememberInfiniteTransition` in production code on either side.
- **Zero raw `.json` animation assets.** No `.json` file shipped in `assets/` or `res/` that is an animation. The only shipped assets are test fixtures (`app/assets/fixtures/ve_exif.jpg`, `ve_minimal.mp4`, `ve_plain.png`, `ve_thumb.jpg`) and the TFLite model (`app/assets/models/selfie_segmenter.tflite`); the androidTest assets are the same four fixtures.
- **Exactly one progress indicator in the whole repo:** `app/lib/main.dart:87` — `Center(child: CircularProgressIndicator())` in the boot gate while `_boot` is null. Native code has **zero** `ProgressIndicator` / `CircularProgressIndicator` / `LinearProgressIndicator` (grep: 0 hits).
- **The house busy-state pattern is text, not motion.** Native viewer: static `Text("Loading...")` (`ViewerScreen.kt:143`) and per-thumb `"Loading..."` (`ViewerScreen.kt:222`); native renamer: static `Text("Executing…")` (`RenamerScreen.kt:202-204`) with buttons disabled via `enabled = !executing`. Dart screens: a `bool _running` flag in each of erase (`erase_screen.dart:28`), manip (`manip_screen.dart:30`), DCIM (`dcim_screen.dart:24`), slideshow (`slideshow_screen.dart:26`) — of which only Manip surfaces it (label `"Running..."`, `manip_screen.dart:202`).

## New findings

### G2-1 — MINOR — Three Dart screens run long operations with zero busy feedback

- **Files:**
  - `app/lib/features/slideshow/slideshow_screen.dart` — `_running` flag at `:26`; `_run` guard at `:45-49`, `_runMp4` guard at `:91-95`; buttons at `:145-148` (`onPressed: _run`, label `const Text('Build GIF (_edit copy)')`) and `:158-161` (`onPressed: _runMp4`, label `const Text('Build MP4 (ffmpeg, ADR-009)')`) — both always wired, labels never change, no spinner, no progress.
  - `app/lib/features/erase/erase_screen.dart` — `_running` at `:28`; `_run` guard at `:60-64`; button at `:146-149` (`onPressed: _run`, label `const Text('Erase background')`) — always wired, label never changes, no spinner.
  - `app/lib/features/rename/dcim_screen.dart` — `_running` at `:24`; `_execute` guard at `:63-66`, `_undo` guard at `:84-88`; buttons at `:126-134` (`onPressed: _preview`, `_execute`, `_undo`) — all always wired, labels never change, no spinner.
- **Handbook rule:** Pack 2 §2.1–2.2 — loading states are the one Vision-Engine application the handbook names for Lottie ("Loading-state animation in the viewer"), and the performance rule (§2.4) is about making busy states visible without recomposition churn. The defect here is more basic than the handbook's Lottie guidance: the busy state exists as a boolean and is never shown.
- **Evidence:** in all three screens the `_running` flag is set `true` before the await and `false` after, but nothing in `build()` reads it except (nowhere). The buttons stay enabled and tappable while the operation runs; the only defence against double-tap is the early-return guard inside the handler, which is invisible to the user. Concrete durations the user waits with no feedback: MP4 export via FFmpegKit (`buildMp4`, seconds to minutes depending on photo count and music), cloud erase (network round-trip to a user endpoint), DCIM execute with byte-proof re-read over a whole folder. The user taps "Build MP4 (ffmpeg, ADR-009)" and the screen does not change at all until the receipt lands in the log.
- **Contrast — the one correct screen:** `manip_screen.dart:202` — `label: _running ? const Text('Running...') : Text('Run: ${_kindName()}')`, plus a `try/catch/finally` that resets `_running` in `finally` (`:61-67`). Same flag, same pattern, but the user can see it. Native side is also adequate-but-static: `RenamerScreen.kt:202` shows `"Executing…"` and disables the buttons while executing.
- **Fix shape:** copy the Manip pattern to the three screens — `onPressed: _running ? null : _run` (and `_runMp4` / `_execute` / `_undo` / `_preview`) plus a visible busy marker: either the Manip label swap (`'Building…'` / `'Erasing…'` / `'Executing…'`) or a `CircularProgressIndicator` next to the button. No new dependency, no Lottie — the existing flag is the whole mechanism; the fix is wiring it into `build()`.
- **PR plan:** one PR, `fix(flutter): show busy state on slideshow/erase/dcim` — the three screen files only (+ widget tests asserting the button disables and the busy label appears while `_running`). Laptop verify: `flutter test` + device tap-through (tap Build MP4, see the disabled button / busy label while FFmpeg runs). **Not covered by PR #15** — its `slideshow_screen.dart` diff adds only the duration picker (`_durationMs`, `:25`, `:58`, `:104`) and a copy change; it touches no button wiring or busy feedback. **Not covered by PR #14** either (its `dcim_screen.dart` diff is the settings wiring, not busy state).

### G2-2 — MINOR — DCIM `_running` sticks `true` forever if execute/undo throws; the tab's buttons go dead with no error

- **Files:** `app/lib/features/rename/dcim_screen.dart` — `_execute` at `:62-79`, `_undo` at `:83-100`. Neither has `try`/`finally`. `app/lib/features/rename/dcim_rename_service.dart` — `roundTrip` at `:56`, `undo` at `:115`, `_fnv1a` at `:154-163`. The service file contains **zero** `try`/`catch`/`throw` (grep for `try|catch|throw` returns only the two method signatures).
- **Handbook rule:** Pack 2 loading-state presentation — a busy flag that can wedge `true` is a loading state that can never clear. (This is a busy-state correctness defect found through the loading-state lens, not a Lottie defect.)
- **Evidence:** `_execute` sets `_running = true`, then `await service.roundTrip(execute: true)`, then sets `_running = false` in a plain `setState` — no `finally`. `_undo` is the same shape. Inside `roundTrip`, `_fnv1a` reads files with `file.openRead()` (`:156`), which throws `FileSystemException` if a file vanishes or becomes unreadable mid-run, and `File(manifestPath).writeAsStringSync(...)` throws if the manifest cannot be written. Nothing catches. If either throws, the exception propagates out of the screen handler (also uncaught there), `_running` stays `true`, and every subsequent tap on Preview/Execute/Undo hits the `if (service == null || _running) return;` guard — the buttons render normally but do nothing, with no error shown and no recovery except restarting the app. Reachability is an edge case (a file deleted between preview and execute, an unwritable manifest dir), which is why this is MINOR, not MAJOR — but the failure mode is a wedged tab, and the fix is one `finally`.
- **Refuted sibling (checked, not filed):** the same shape was suspected in `erase_screen.dart` (`_run` at `:59-83` also has no `try`/`finally`), but the service catches internally on both paths — `_eraseOnDevice` wraps everything in `try/catch` returning a receipt (`erase_service.dart:74-145`), and `_eraseCloud` does the same (`:172-191`, `catch (_)` → "offline or request failed"). `eraseBackground` cannot throw to the screen, so the erase flag always resets. Slideshow (`_run`/`_runMp4`) and Manip (`_run`) both reset `_running` in `finally` — verified, correct.
- **Fix shape:** wrap the `await` in `_execute` and `_undo` in `try/finally { setState(() => _running = false); }` and log the error into `_log` in a `catch` — the Manip `_run` shape (`manip_screen.dart:61-67`) copied verbatim. Optionally harden `roundTrip` itself to return a proof with `errors > 0` instead of throwing, per the Dec-4 B4 manifest-honesty direction.
- **PR plan:** fold into the G2-1 PR (same file, same area) or a one-line follow-up — `dcim_screen.dart` only. Laptop verify: `flutter test` (a test that throws inside `roundTrip` and asserts `_running` clears and the error is logged) + device check. **Not covered by PR #14** — its `dcim_rename_service.dart` rewrite changes proof/manifest honesty, not the screen's `try`/`finally` shape (verified from the diff file list; the screen diff is settings wiring only).

## Duplicates — Dec-4 findings confirmed still present at `b5d0af0`

| Dec-4 ID | Finding | Status at `b5d0af0` |
|---|---|---|
| Flutter grouped MINOR ("boot failure = permanent spinner") | `app/lib/main.dart` `_start()` has no `try`/`catch`: if `getApplicationDocumentsDirectory()` or `SettingsStore.load()` throws, `_boot` stays `null` forever and the app shows the `CircularProgressIndicator` at `:87` permanently — no error, no retry. | **Still present, verbatim.** Read at `b5d0af0`: `_start()` (`main.dart:60-79`) awaits both calls with no error path; `build()` (`:85-89`) returns the spinner whenever `boot == null`. Not a new finding — the Dec-4 audit filed it. **Not covered by PR #14** — its `main.dart` diff is one line (`DcimScreen(settings: boot.settings)`, `:92`), no error handling. The fix belongs to that Dec-4 minor: wrap `_start()` in `try`/`catch`, show the error with a retry button. |

## Not applicable — with grep evidence (not findings)

- **ClipSpec / sub-segment looping (Pack 2 §2.2):** N/A — no Lottie composition exists to clip. Zero `rememberLottieComposition` / `LottieClipSpec` hits repo-wide.
- **KeyPath Material 3 recoloring (Pack 2 §2.4):** N/A — no Lottie animation exists to recolor. Zero `LottieDynamicProperties` / `KeyPath` hits repo-wide.
- **RenderMode (Pack 2 §2.2):** N/A — no Lottie animation exists to render. Zero `RenderMode` hits repo-wide. The `RenderMode.SOFTWARE` escape hatch (decoder row 8) is therefore not a live option or a live problem; it becomes relevant only if a Lottie animation is ever added, and then only if mattes clip wrong on one GPU.
- **Decoder row 5 (raw `.json` bloats APK):** N/A — no `.json` animation file is shipped in `assets/` or `res/`. (The `.json` files in the repo are test fixtures, manifests, and configs — none is an animation.)
- **Decoder row 6 (animation recomposes whole screen at 60fps):** N/A — there is no animated progress value anywhere to misread. Zero `animate*AsState` / `InfiniteTransition` / `AnimationController` in production code on either side, so no composable body reads a per-frame value and no screen recomposes at 60fps from animation. The handbook's `progress = { progress }` lambda rule has nothing to bind to in this repo today.
- **Decoder row 7 (Lottie colors vs Material 3 theme):** N/A — no Lottie.
- **Decoder row 8 (masks/mattes clip wrong on one GPU):** N/A — no Lottie.
- **Decoder row 9 (multi-state Lottie / state machine):** N/A — no multi-state animation exists; the app's states are boolean flags (`_running`, `loading`, `executing`) with no animation to drive.
- **Template B (DotLottie recoloring + live scrubbing):** N/A as printed — it assumes a `R.raw.voice_orb` Lottie asset that does not exist here, and the handbook's own caveat notes the template's `R.raw.voice_orb.lottie` reference is invalid. Nothing to apply it to.
- **Template C (zero-GC Canvas + AGSL meter):** not applicable to any existing viewer meter, because no Canvas meter exists — the viewer has no waveform, gauge, or progress meter at all (that is track G1's territory). The slideshow export's missing progress feedback is filed above as G2-1 (busy-state visibility), not as a Template C violation: Template C prescribes *how* to build a meter, not that one must exist.
- **Flutter `lottie` package (Pack 2, Flutter note):** absent from `app/pubspec.yaml`, and correctly so — no concrete loading state in the Dart screens needs a vector animation. The boot spinner and the text states suffice; adding the `lottie` package would be garnish. If Glenn ever wants an animated viewer loading state, the handbook's choice is `.lottie` (never raw `.json`) via the Flutter `lottie` package, `RenderMode.AUTOMATIC` by default, `.lottie` in `assets/` — but that is a product decision, not a fix.

## Verified sound (no finding)

- **ManipScreen busy state is correct.** Label swaps to `"Running..."` while `_running` (`manip_screen.dart:202`), and `_running` resets in `finally` (`:61-67`). This is the pattern G2-1 proposes copying.
- **Erase service cannot strand the flag.** Both erase paths catch internally and always return a receipt (`erase_service.dart:74-145` on-device, `:172-191` cloud), so `EraseScreen._run`'s missing `try`/`finally` is safe in practice.
- **Slideshow flag reset is correct.** Both `_run` and `_runMp4` reset `_running` in `finally` (`slideshow_screen.dart:74-76`, `:119-121`).
- **Native busy states are adequate-but-static.** `RenamerScreen.kt:202-204` shows `"Executing…"` and disables Execute/Undo while `executing`; `ViewerScreen.kt:142-144` shows `"Loading..."` while the first page loads and `:222` shows per-thumb `"Loading..."` / `"Thumb failed"` / `"Thumb unavailable"`. No spinner anywhere in native code, but the states are visible and the buttons are guarded (`RenamerScreen.kt:156,195,232` disable while executing; `ViewerViewModel.loadMore` guards on `_loading` at `:193`). The "Load more" button stays enabled while loading (`ViewerScreen.kt:170-176`, no `enabled = !loading`), but the guard makes repeat taps harmless no-ops — a cosmetic inconsistency, not a defect.
- **No whole-screen recomposition from animation.** Verified by the zero-hit greps above: there is no per-frame animated value in the repo, so decoder row 6 cannot fire.
- **No APK bloat from animation assets.** Verified by the asset inventory above.

## Coverage matrix vs open PRs

| Finding | PR #14 | PR #15 | PR #16 | PR #17 |
|---|---|---|---|---|
| G2-1 busy feedback (3 Dart screens) | — (settings wiring only) | **Not covered** (duration picker only) | — (native) | — (docs) |
| G2-2 DCIM `_running` stuck on throw | — (proof/manifest honesty, not screen `try`/`finally`) | — | — (native) | — (docs) |
| Boot spinner (duplicate) | **Not covered** (one-line settings wiring) | — | — | — |

## Suggested PR split (for the parent / Glenn's call)

1. **Busy-state visibility + DCIM flag safety** (G2-1 + G2-2): one small PR — `slideshow_screen.dart`, `erase_screen.dart`, `dcim_screen.dart`: disable buttons while `_running` + visible busy label/spinner (copy the Manip pattern), and `try`/`finally` in DCIM `_execute`/`_undo` with the error logged. Laptop verify: `flutter test` + device tap-through on all three screens.
2. **Boot failure handling** (Dec-4 duplicate, not new): wrap `main.dart` `_start()` in `try`/`catch`, show the error with a retry button instead of the permanent spinner. Fold into PR (1) or file as its own one-line fix — it is the Dec-4 minor's fix, not a new finding.

Laptop verification for all of the above: `flutter analyze --no-pub`, `flutter test` in `app/`, plus a device check on the B160V (tap each long operation, confirm the busy state is visible and the button cannot double-fire). No Dart/Python CI covers UI busy states — do not merge on python-only CI.

## Handbook caveats applied

- "70–85% smaller" for `.lottie` vs `.json` is an unsourced marketing-style range — treated as directional, not a measured saving; not relied on for any finding.
- Template B's `R.raw.voice_orb.lottie` reference is invalid (file is `res/raw/voice_orb.lottie`, reference is `R.raw.voice_orb`) — not copied, and Template B is N/A here anyway.
- No dependency versions are pinned in the handbook (Filament `1.x.y`, `lottie-compose` / `dotlottie-android` unversioned) — no version is recommended for any finding; G2-1/G2-2 need no new dependency at all.
- The handbook's Vision-Engine application for Pack 2 is narrow ("Loading-state animation in the viewer; `RenderMode.SOFTWARE` escape hatch if mattes clip on one device") — this track did not expand it into a general "add motion" brief. Absence of Lottie is recorded as a fact, not a defect.
