# Dart & Flutter Master Handbook — Cheat-Sheet Notes

Source: `~/workspace/user/files/dart_flutter_complete_masterbook_1_qje5.pdf`
(Dart 3 + Flutter 3, Material 3, **Complete 10-Pack**, 29 pages, 1,948,417 bytes,
Producer pypdf only — no Title/Author/date/version metadata at all).
Read 2026-12-05. Tuned for Glenn's actual work: **Sovereign Tagger** — Flutter/Dart
Android app, offline-first media tagging, Ghost voice orb, Doctor registry, embeddings
(slice 4); secondarily **Recovery-for-All** (Flutter web shell) and **Vision-Engine**
(Flutter app + rename_core).

> Rule of the handbook: **call it by name** — use the exact widget/class/API name in
> specs and prompts so a coding agent builds the right thing first pass. This file
> keeps the exact names, APIs, and gotchas; vague summaries were dropped.

## Changelog — 4-pack → 10-pack (5 Dec 2026)

The 4-pack notes (357 lines, source `00_Dart_Flutter_Master_For_Dummies_Handbook_5_auut.pdf`,
14 pp) are rewritten in place against the 10-pack. The 10-pack is 29 pp because
Packs 1–3 are the full 4-pack pages reproduced (6 + 4 + 4 = 14 pp), Pack 10 is
3 pp, and Packs 4–9 are 2 pp each (12 pp).

- **Packs 1–3 — UNCHANGED.** Same pages, same content. Two things the 4-pack notes
  had flagged as reconstructed-from-scrambled-text are now **verified against the
  clean 10-pack text**: the §7 `VoiceOrbPainter` snippet and the §8
  `WaveformPainter` snippet are reproduced verbatim in the 10-pack and match the
  4-pack reconstruction exactly. The 4-pack's `sealed class TrackUiState` version
  (with `const` constructor) is kept — the 10-pack prints it without the const
  constructor; both compile, the const form is slightly better.
- **Pack 4 — NEW.** DevTools, Impeller & Profiling. **First Flutter-side frame
  measurement coverage in any set** — `addTimingsCallback` + `--profile` + UI vs
  Raster bars + Heap Diff. (The Graphics 10-pack Pack 4 is the Kotlin/JankStats
  twin; this is the Dart twin.)
- **Pack 5 — NEW.** Dart 3 Sealed, Patterns & Records. Deepens Pack 3 §01: Records,
  extension types, `when` guards, mounted guards, `Isolate.run` table.
- **Pack 6 — NEW.** go_router & Adaptive Layouts. `StatefulShellRoute.indexedStack`,
  `MediaQuery.sizeOf`, NavigationRail, `CallbackShortcuts`, `SelectionArea`.
- **Pack 7 — NEW.** Offline Storage, Drift & Files. Drift WAL on a background
  isolate, atomic `.tmp` → `rename()`, `path_provider` dirs, 64 MB `imageCache` cap.
- **Pack 8 — NEW.** Pigeon, FFI & Heavy-Op Guards. Type-safe Pigeon `@HostApi`,
  `dart:ffi`/`ffigen`, single-slot cancellable `HeavyOpGuard`, `Dispatchers.IO`.
- **Pack 9 — NEW.** Testing, Goldens & Flutter CI. `testWidgets` + fake bridges,
  `matchesGoldenFile`, `traceAction()` scroll benchmarks, SHA-pinned CI.
- **Pack 10 — REVISED.** Master Index & Visual Gallery. Replaces the 4-pack's
  Pack 4 (18 wireframes + 3 templates): 4 blueprints, 15-row bug decoder, 3 NEW
  Muse prompts, Top 10 Golden Rules. **The 4-pack's 18-widget gallery and T1–T3
  templates are NOT reprinted in the 10-pack — they are retained in §14 below,
  still valid.**
- All verified 4-pack facts still hold unless a correction is flagged inline.

## Pack map — grab this pack when you need…

| Pack | Title | Status | Core content |
|---|---|---|---|
| 1 | UI, Layouts & Screens (6 pp) | Unchanged | Splash, title screen, GoRouter, slivers, drawers, sheets, Compose → Flutter map |
| 2 | CustomPainter, Audio & GLSL (4 pp) | Unchanged | CustomPainter HUDs, waveforms, rotary knobs, animations, GLSL `FragmentProgram` |
| 3 | State, Isolates & Native (4 pp) | Unchanged | Dart 3 sealed states/Records, Riverpod/ValueNotifier, `Isolate.run`, Drift, `MethodChannel` |
| 4 | DevTools, Impeller & Profiling (2 pp) | **NEW** | `--profile` mode, UI vs Raster bars, `addTimingsCallback`, Heap Diff, `ResizeImage` |
| 5 | Dart 3 Sealed, Patterns & Records (2 pp) | **NEW** | Exhaustive switch, Records, extension types, `when` guards, `context.mounted` |
| 6 | go_router & Adaptive Layouts (2 pp) | **NEW** | `StatefulShellRoute`, `MediaQuery.sizeOf`, NavigationRail, desktop keys |
| 7 | Offline Storage, Drift & Files (2 pp) | **NEW** | Drift WAL on bg isolate, atomic `.tmp` rename, `path_provider`, `imageCache` |
| 8 | Pigeon, FFI & Heavy-Op Guards (2 pp) | **NEW** | Type-safe Pigeon bridges, `dart:ffi`, single-slot `HeavyOpGuard` |
| 9 | Testing, Goldens & Flutter CI (2 pp) | **NEW** | `WidgetTester`, `matchesGoldenFile`, `integration_test` `traceAction`, SHA CI |
| 10 | Master Index & Visual Gallery (3 pp) | Revised | 4 blueprints, 15-row bug decoder, 3 Muse prompts, Top 10 Golden Rules |

---

## 1. Splash & title screens (Pack 1)

- `flutter_native_splash` holds the native Android/iOS launch logo until local init finishes
  (zero white flash).
- `WidgetsFlutterBinding.ensureInitialized()` → `FlutterNativeSplash.preserve(widgetsBinding: widgetsBinding)`
  → run init (DB/prefs) → `FlutterNativeSplash.remove()`.
- Title screen: full-bleed `Stack` + `LinearGradient` scrim (`BoxDecoration`, `Alignment.topCenter` →
  `Alignment.bottomCenter`) + `SafeArea` + `Column` (`MainAxisAlignment.end`,
  `CrossAxisAlignment.stretch`) with `FilledButton` / `OutlinedButton` CTAs.
- **Tagger:** splash holds while lexicon/DB init runs; remove only after init completes.
- **Tagger — adoption, not current code:** `flutter_native_splash` is NOT in the
  Tagger's `pubspec.yaml` (verified 5 Dec). Pack 1's splash pattern is a migration
  to adopt, not a description of the current launch.

## 2. Navigation & GoRouter (Pack 1)

- `NavigationBar` — Material 3 bottom tab bar, 3–5 main routes.
- `NavigationRail` — vertical side rail for tablets/desktop.
- `StatefulShellRoute.indexedStack` — tab switching that **preserves each tab's scroll
  position and state** (use for Tagger's main tabs: scan list / workbench / Ghost).
- `GoRoute(path: '/detail/:id', ...)` + `CustomTransitionPage`:
  - `pageBuilder: (context, state) => CustomTransitionPage(key: state.pageKey, child: DetailScreen(id: state.pathParameters['id']!), transitionsBuilder: (context, anim, _, child) => FadeTransition(opacity: anim, child: SlideTransition(position: Tween(begin: const Offset(0.08, 0), end: Offset.zero).animate(anim), child: child)))`.
- **Tagger:** detail route for a track/file is `/detail/:id`; fade+slide transition as above.
- **Tagger — adoption:** `go_router` is NOT in the Tagger's `pubspec.yaml` and no
  `GoRouter`/`flutter_riverpod` import exists anywhere in `lib/` (verified 5 Dec).
  Pack 1 §02 + Pack 6 are the migration spec, not current code (decision D1).

## 3. Lists, cards & swipe rows (Pack 1)

- `ListView.builder` + `Card.outlined` + `ListTile` (leading icon, title, subtitle,
  trailing) + `ExpansionTile` for expandable cards.
- `Dismissible` — swipe-to-delete/archive:
  `Dismissible(key: ValueKey(item.id), direction: DismissDirection.endToStart, background: Container(color: Colors.redAccent, alignment: Alignment.centerRight, child: const Icon(Icons.delete, color: Colors.white)), onDismissed: (_) => onDelete(item.id), child: ...)`.
- **Perf:** set `itemExtent` on `ListView.builder` — skips per-row layout measurement
  during fast flings (Pack 2 checklist). Critical for Tagger's long scan lists.
- **Tagger:** swipe-to-delete on scan rows; `ExpansionTile` for per-file tag detail.

## 4. Drawers, sheets, dialogs, feedback (Pack 1)

- `NavigationDrawer` on `Scaffold.drawer` for side menus.
- `showModalBottomSheet(context: context, isScrollControlled: true, showDragHandle: true, builder: (ctx) => Padding(padding: EdgeInsets.only(bottom: MediaQuery.viewInsetsOf(ctx).bottom), child: const FilterSheetContent()))` — thumb-reachable editors/filters; `showDragHandle: true` is the M3 affordance.
- `DraggableScrollableSheet` — multi-stop snap drawers (peek → half → full) via `snapSizes`.
- `AlertDialog` via `showDialog()` for confirmations.
- `ScaffoldMessenger.showSnackBar(...)` for bottom toasts (e.g. "Tags saved — UNDO").
- **Tagger:** tag editor and filters go in a `showModalBottomSheet` with drag handle;
  "Tags saved" snackbar with UNDO action.

## 5. Buttons, dropdowns, chips, sliders (Pack 1)

- M3 button hierarchy: `FilledButton` (primary), `FilledButton.tonal`, `OutlinedButton`;
  `FloatingActionButton.extended` bottom-right.
- `DropdownMenu<T>` — **replaces legacy `DropdownButton`**; searchable/read-only M3 selector.
- `SegmentedButton<T>` — joined 2–4 option pill switcher for tool modes
  (`segments: [ButtonSegment(value: ..., label: Text(...))]`, `selected: {current}`,
  `onSelectionChanged: (s) => onModeChange(s.first)`).
- `FilterChip` / `InputChip` — compact tappable tag pills inside `Wrap` or `ListView`.
- `Slider` / `RangeSlider` — continuous value track.
- **DSP rule:** fast UI preview in `onChanged`, **commit heavy DSP/DB work in
  `onChangeEnd`** so dragging stays silky:
  `Slider(value: gainDb, min: -12, max: 12, divisions: 24, onChanged: (v) => setState(() => gainDb = v), onChangeEnd: (v) => audioEngine.setBandGain(v))`.
- **Tagger (Flat Curve / EQ):** this is the exact pattern for the Flat Curve DSP —
  preview in `onChanged`, commit in `onChangeEnd`. A slider that reports success
  without committing in `onChangeEnd` is a silent no-op (cf. Tagger audit M2).

## 6. Adaptive sliver dashboards (Pack 1)

- `CustomScrollView` + `SliverAppBar.large(title: ...)` + `SliverToBoxAdapter` (full-width
  KPI strip) + `SliverGrid.extent(maxCrossAxisExtent: 200, mainAxisSpacing: 12, crossAxisSpacing: 12)` — auto-column grid adapting phone → tablet.
- Wrap grid in `SliverPadding(padding: const EdgeInsets.all(16), sliver: ...)`.
- `LayoutBuilder` for adaptive breakpoints.
- **Tagger:** workbench dashboard = `SliverAppBar.large` + KPI strip (files scanned /
  fixed / pending) + `SliverGrid.extent` module tiles.

## 7. Voice orb — zero-rebuild CustomPainter (Packs 1 + 2) ★ Ghost

The single most Tagger-relevant pattern in the set. The Ghost voice orb must **never**
call `setState` on the whole page per frame.

- Drive the painter with a listenable, not `setState`:
  `class VoiceOrbPainter extends CustomPainter { VoiceOrbPainter({required this.pulse, required this.amp}) : super(repaint: pulse); ... }`
  or `super(repaint: notifier)` with a `ValueNotifier`.
- Wrap the canvas in `RepaintBoundary` — Flutter repaints only the canvas, never
  static siblings.
- Orb paint (**verified against the clean 10-pack text 5 Dec** — the 4-pack
  reconstruction was exact):
  - Pulse ring: `canvas.drawCircle(c, r + size.shortestSide * 0.16 * pulse.value, Paint()..color = const Color(0xFF027DFD).withValues(alpha: (1 - pulse.value) * 0.45)..style = PaintingStyle.stroke..strokeWidth = 2)`.
  - Core sphere: `RadialGradient(colors: [Colors.white, Color(0xFF027DFD), Color(0xFF042B59)]).createShader(Rect.fromCircle(center: c, radius: r))`, then `canvas.drawCircle(c, r, Paint()..shader = ...)`.
  - `shouldRepaint(VoiceOrbPainter old) => old.amp != amp;` — driven by the repaint listenable.
- Drive with `AnimationController` + `SingleTickerProviderStateMixin` (explicit
  animation: loops/gestures/orbs). Implicit widgets (`AnimatedContainer`,
  `AnimatedSwitcher`, `AnimatedOpacity`) are for simple A→B value changes only —
  no controller/dispose boilerplate, but wrong for a live orb.
- `CurvedAnimation` for easing; `AnimationController` gives play/pause/repeat +
  repaint hooks.
- **Tagger (Ghost orb):** orb = `RepaintBoundary` + `CustomPaint(painter:
  VoiceOrbPainter(pulse: controller, amp: micLevelNotifier))`. Mic RMS feeds the
  `ValueNotifier<double>` amp; pulse ring from the controller. Zero widget rebuilds
  per frame.
- GLSL alternative: `FragmentProgram.fromAsset('shaders/plasma_orb.frag')` (§10).

## 8. Live audio waveform & peak hold (Pack 2)

- Push normalized RMS bars at 30–60 Hz into `ValueNotifier<List<double>>` and paint
  mirrored rounded capsules — zero widget tree rebuilds.
- `class WaveformPainter extends CustomPainter { WaveformPainter(this.bars) : super(repaint: bars); final ValueNotifier<List<double>> bars; ... paint: slot = size.width / data.length; w = (slot * 0.6).clamp(2.0, 12.0); h = data[i].clamp(0.06, 1.0) * midY; canvas.drawRRect(RRect.fromRectAndRadius(Rect.fromLTWH(i * slot + (slot - w) / 2, midY - h, w, h * 2), Radius.circular(w / 2)), _paint); shouldRepaint => false; // driven by repaint listenable }`
  (**verified against the clean 10-pack text 5 Dec** — matches the 4-pack
  reconstruction exactly.)
- **Correction — internal inconsistency:** Pack 2's contents page says
  `ValueNotifier<Float32List>` but the §04 body says `ValueNotifier<List<double>>`.
  The body is the real pattern; `Float32List` appears nowhere else in the book.
- **Tagger:** waveform strip in the workbench / Ghost listening indicator uses this
  exact shape; feed it from the audio pipeline's RMS, not from `setState`.
  (The Tagger also ships `audio_waveforms: ^2.0.2` — a package alternative to this
  hand-rolled painter; the pattern still governs how RMS reaches the canvas.)

## 9. Interactive EQ & rotary knobs (Pack 2)

- Rotary knob: `GestureDetector(onVerticalDragUpdate: (d) { final next = (value - d.delta.dy / 180).clamp(0.0, 1.0); if ((next == 0.0 || next == 1.0) && next != value) HapticFeedback.selectionClick(); onChanged(next); }, onDoubleTap: () { HapticFeedback.lightImpact(); onChanged(0.5); }, child: CustomPaint(size: const Size(64, 64), painter: RotaryKnobPainter(value)))`.
  - Drag up = increase; double-tap resets (0.5 in the example — 0 dB in a real EQ);
    `HapticFeedback.selectionClick()` at endpoints.
- EQ curves: draw with `Path.cubicTo`.
- **Tagger:** EQ/knob controls in the audio workbench follow this verbatim.

## 10. Impeller GLSL FragmentProgram shaders (Pack 2)

- Flutter compiles standard GLSL into GPU-native Impeller programs on Android/iOS/desktop.
  Ideal for plasma orbs, glow, CRT/scanline overlays.
- Register in `pubspec.yaml`: `flutter: shaders: - shaders/plasma_orb.frag`.
- Load once and bind uniforms:
  `final program = await FragmentProgram.fromAsset('shaders/plasma_orb.frag');`
  `final shader = program.fragmentShader();`
  `shader..setFloat(0, size.width)   // uRes.x`
  `      ..setFloat(1, size.height)  // uRes.y`
  `      ..setFloat(2, elapsedSec)   // uTime`
  `      ..setFloat(3, micRmsAmp);   // uAmp`
  then `canvas.drawCircle(center, radius, Paint()..shader = shader);`
- **Tagger:** GLSL orb is the GPU alternative to the `CustomPainter` orb (§7); same
  uniform contract (resolution, time, mic amplitude).

## 11. Frosted glass & Hero morphs (Pack 2)

- Frosted HUD cards: `ClipRRect` + `BackdropFilter(filter: ImageFilter.blur(sigmaX: 14, sigmaY: 14))`.
- Shared-element flight between routes: wrap matching art in `Hero(tag: item.id)`.
- **Tagger:** frosted overlay cards on the workbench; `Hero(tag: fileId)` for
  artwork flying from list → detail.

## 12. Pan/zoom & node graphs (Pack 2)

- `InteractiveViewer(minScale: 0.5, maxScale: 3.5, boundaryMargin: const EdgeInsets.all(120), transformationController: ..., child: CustomPaint(size: const Size(1200, 1200), painter: NodeGraphPainter(edges)))` — pinch-zoom + inertia panning.
- **Tagger:** use for the Mind Map / Root Map node graph (accordion nodes + active-word sync).

## 13. 120fps Impeller performance checklist (Pack 2)

| Rule | Pattern | Why |
|---|---|---|
| Isolate repaints | Wrap live canvases in `RepaintBoundary` | Stops 60fps meters repainting static siblings |
| Offload heavy CPU | `Isolate.run(() => parseTags())` | Keeps FFmpeg/ID3/JSON parsing off the UI thread |
| Fixed row heights | `itemExtent` on `ListView.builder` | Skips per-row layout during fast flings |
| Use `const` widgets | Mark static icons/padding/text `const` | Skips widget recreation on parent rebuilds |
| Avoid `saveLayer` | Skip `Opacity` widget on canvases; use alpha in `Paint` | Prevents expensive offscreen GPU texture copies |

- **Tagger:** every rule applies — scan list (`itemExtent` + `const` rows), tag
  parsing (`Isolate.run`), orb (`RepaintBoundary`), no `Opacity` over canvases.

## 14. Dart 3 sealed states & Records (Pack 3) ★ Doctor registry

- Model UI state as a `sealed class` so the compiler forces every `switch` to be
  exhaustive — no forgotten Loading/Ready/Error branch:
  `sealed class TrackUiState { const TrackUiState(); }`
  `final class TrackLoading extends TrackUiState { const TrackLoading(); }`
  `final class TrackReady extends TrackUiState { final List<Track> tracks; const TrackReady(this.tracks); }`
  `final class TrackError extends TrackUiState { final String msg; const TrackError(this.msg); }`
- Exhaustive switch expression in `build()`:
  `switch (state) { TrackLoading() => ShimmerList(), TrackReady(:final tracks) => TrackListView(tracks: tracks), TrackError(:final msg) => ErrorRetryView(message: msg), }`
  (Dart 3 pattern destructuring: `TrackReady(:final tracks)`.)
- `Record` — lightweight tuple for returning 2–3 values without a throwaway wrapper
  class: `(int bpm, String key)` with destructuring.
- **Note:** the 10-pack prints `sealed class TrackUiState {}` without the const
  constructor; the const form above is kept — both compile.
- **Tagger (Doctor registry):** Doctor checks are a textbook sealed-state case —
  `DoctorChecking / DoctorReady / DoctorFailed(msg)` with an exhaustive switch in
  the workbench; adding a new Doctor outcome without handling it becomes a
  compile error, not a silent stale entry (cf. audit M3 stale Doctor entries).
- Pack 5 (§18) deepens this: Records, extension types, `when` guards, mounted
  guards, and a second sealed example (`TagOpState` with Idle/Running/Done/Error).

## 15. State management quick-pick (Pack 3)

| Tool | Cost | Use for |
|---|---|---|
| `ValueNotifier` + `ValueListenableBuilder` | Zero packages, no boilerplate | Local HUD, sliders, EQ, orb amp |
| Riverpod `AsyncNotifier` / `ref.watch` + `ConsumerWidget` | App-wide DI + async cache | App state, DB-backed lists |
| `Bloc` / `Cubit` | Event → state stream | Strict enterprise audit trails |
| `StreamBuilder` / `FutureBuilder` | Built-in | One-shot async UI |

- **Tagger:** `ValueNotifier` for orb/waveform/EQ (local, high-frequency);
  Riverpod `AsyncNotifier` for scan results and Doctor state (app-wide, async).
  Do **not** put 60 Hz audio values through Riverpod/`setState`.
- **Tagger — adoption:** no `flutter_riverpod` import exists anywhere in `lib/`
  (verified 5 Dec). The Riverpod column is a migration option (decision D1),
  not current code. The Tagger's current state story is `ValueNotifier` +
  `StreamBuilder`/`FutureBuilder` + ad-hoc notifiers.

## 16. Async, streams & Isolate.run (Pack 3)

- Dart is single-threaded per isolate — heavy JSON parsing, ID3 extraction, or image
  work on the main isolate drops frames.
- One-line offload: `final parsedTags = await Isolate.run(() => parseId3FramesSync(rawBytes));`
- **Always guard `BuildContext` after an `await`:** `if (!context.mounted) return;`
  before touching `ScaffoldMessenger.of(context)` / `Navigator` — prevents crashes
  if the user leaves the screen mid-async.
- **Tagger caveat (audit M4 — cancel dead during metadata extraction):**
  `Isolate.run` is fire-and-forget with **no cancellation**. For cancellable work
  (metadata extraction the user can cancel), use a long-lived `Isolate` with
  `SendPort`/`ReceivePort` and a cancel message — `Isolate.run` cannot be the
  cancel path. Same for the heavy-op guard (M1): the guard must live outside the
  isolate call it is supposed to police.
- **Tagger:** `Isolate.run` for tag parsing, embedding computation, JSON; long-lived
  isolate + ports for anything cancellable.

## 17. Offline DB & secure storage (Pack 3) ★ SEC1/SEC2

- Offline tables / FTS5 search: **Drift** (type-safe reactive SQLite) or `sqflite`.
- Tokens and keys: **`flutter_secure_storage`** (backed by Android Keystore / iOS
  Keychain). **Never put secrets in `SharedPreferences`.**
- `path_provider` for file paths.
- **Tagger — direct hit:** audit SEC2 is "tokens in plaintext `SharedPreferences`".
  The handbook's rule is the fix: move tokens to `flutter_secure_storage`.
  SEC1 (vault backup) is the same principle — a backup is only as encrypted as its
  cipher, not its file extension. Drift + FTS5 is the local-search shape for the
  scan index / embeddings store.
- **Tagger — adoption:** `flutter_secure_storage`, `drift`, and `sqflite` are all
  ABSENT from the Tagger's `pubspec.yaml` (verified 5 Dec); the only "drift" hits
  in `lib/` are Sentinel's `TITLE_CASE_DRIFT`. Audit-2 verified there is no
  Drift/SQLite store at all (JSON + SharedPreferences only). Pack 7 (§20) is the
  full Drift adoption spec — it lands on the PR-N decision (Drift vault vs
  smaller JSON path), not on existing code.

## 18. Platform channels & dart:ffi (Pack 3)

- `MethodChannel` — call Android Kotlin/Java APIs (FFmpegKit, Keystore, sensors):
  `static const _channel = MethodChannel('com.sovereign.app/audio');`
  `Future<int> applyEqPreset(String preset) async => await _channel.invokeMethod<int>('applyEq', {'preset': preset}) ?? -1;`
- `EventChannel` — stream continuous native events to Dart (progress, audio levels).
- `Pigeon` — typed channels (codegen'd, no stringly-typed method names).
- `dart:ffi` — bind directly to C/C++ `.so` libraries at zero serialization cost.
- **Correction — the book's channel name is invented:** the Tagger's real channels
  are `com.sovereign.tagger/<feature>` (verified 5 Dec): `acrcloud`, `audio_fx`,
  `embeddings`, `id3`, `pcloud_auth`, `pcm_recorder`, `secrets`, `sfx`, `spider`,
  `storage` — ten `MethodChannel`s — plus `EventChannel`s `pcm_events`, `share`,
  `ytdlp_events`. `com.sovereign.app/audio` exists nowhere in the repo. Use the
  `com.sovereign.tagger/*` pattern for new bridges.
- **Tagger:** FFmpegKit calls go through `MethodChannel`; prefer `Pigeon` for
  new typed bridges (Pack 8, decision D4); `EventChannel` for FFmpeg progress /
  mic level streams. `context.mounted` checks after every `await` on channel calls.
- **Tagger — Pigeon/FFI are adoption, not current code:** no `pigeon` dep, no
  `dart:ffi` use in the Tagger (verified 5 Dec). Pack 8 is the migration spec.

## 19. Widget & golden testing (Pack 3)

- `testWidgets` — fast headless UI tests, no emulator needed.
- `WidgetTester` + `pumpAndSettle()` + `find.byKey()` + `matchesGoldenFile()`.
- `testWidgets('tapping EQ toggle reveals slider bank', (tester) async { await tester.pumpWidget(const MaterialApp(home: WorkbenchScreen())); await tester.tap(find.byKey(const Key('eq_toggle_btn'))); await tester.pumpAndSettle(); expect(find.text('10-Band EQ'), findsOneWidget); });`
- **Tagger:** key every interactive control (`Key('eq_toggle_btn')` style) so
  `testWidgets` can drive the workbench; golden tests for orb/list layouts.
- Pack 9 (§22) deepens this: fake bridges via Riverpod/Provider overrides,
  `traceAction()` scroll benchmarks, SHA-pinned CI.

## 20. Release builds & anti-pattern audit (Pack 3)

| Topic / pitfall | Best practice / command | Why |
|---|---|---|
| Smaller release APKs | `flutter build apk --release --split-per-abi` | Lean per-ABI APK instead of fat multi-ABI |
| Code obfuscation | `--obfuscate --split-debug-info=build/symbols` | Shrinks Dart symbols, keeps crash stack traces |
| Future in `build()` | Cache futures in `initState()` or Riverpod | Prevents re-firing DB/API calls on every rebuild |
| Missing `dispose()` | Dispose every `AnimationController` & `TextEditingController` | Prevents Ticker/listener memory leaks |
| Context after `await` | Always `if (!context.mounted) return;` | Prevents crashes if user leaves screen mid-async |

- **Tagger:** release gate is `flutter build apk --release --split-per-abi`
  (+ `--obfuscate --split-debug-info=build/symbols`); `flutter analyze` zero
  warnings; `flutter test` green. Orb `AnimationController` must be disposed —
  a leaked Ticker is the classic orb leak.

---

## 21. DevTools, Impeller & frame profiling (Pack 4) ★ NEW

**First Flutter-side frame measurement coverage in any set.** The Graphics
10-pack Pack 4 is the Kotlin/JankStats twin; this is the Dart twin. Both close
the "no in-app frame measurement" gap from different sides.

### 21a. The frame pipeline — UI thread vs Raster thread

- **Never profile in debug mode** (JIT + asserts add ~10x overhead). Always run
  `flutter run --profile` on physical hardware and read two separate bars per
  frame: **UI** (Dart build/layout) and **Raster** (Impeller GPU).
- High UI bar (>8 ms): heavy Dart `build()` or JSON/ID3 parse → add `const`, split
  widgets, move work to `Isolate.run()`.
- High Raster bar (>8 ms): GPU overdraw, `Opacity`, `saveLayer` → replace `Opacity`
  with color alpha; avoid `BackdropFilter` in lists.
- `saveLayer()` checker (DevTools → Track Widget / Clip layers): expensive offscreen
  GPU buffer; minimize `ClipPath` & `ShaderMask`.
- `RepaintBoundary` isolates fast-changing `CustomPainter` so static sibling cards
  don't repaint.
- `ResizeImage` decodes 4000px cover art at 128px — the book claims it "cuts GPU
  texture RAM by 95% in album-art grids". Direction right, figure unsourced.

### 21b. In-app frame measurement — `SchedulerBinding.addTimingsCallback`

```dart
import 'dart:developer' as dev;
import 'package:flutter/scheduler.dart';

void attachFrameTelemetry({double budgetMs = 16.6}) {
  SchedulerBinding.instance.addTimingsCallback((List<FrameTiming> timings) {
    for (final t in timings) {
      final uiMs = t.buildDuration.inMicroseconds / 1000.0;
      final rasterMs = t.rasterDuration.inMicroseconds / 1000.0;
      final totalMs = t.totalSpan.inMicroseconds / 1000.0;
      if (totalMs > budgetMs) {
        dev.log('JANK ui=${uiMs.toStringAsFixed(1)}ms raster=${rasterMs.toStringAsFixed(1)}ms');
      }
    }
  });
}
```

- `FrameTiming` reports exact build, raster, and total durations per frame.
  `buildDuration` / `rasterDuration` / `totalSpan` are real `FrameTiming` members.
- **Correction — layout scrambling:** the book's printed snippet breaks the
  `dev.log('...')` string literal across two lines, which is a Dart syntax error
  in a single-quoted string. The form above (one line, or `\n` escape) is the
  correct one.
- Annotate custom spans visible in the DevTools Performance Flame Chart:
  `dev.Timeline.timeSync('parse_id3_batch', () => parseTags(files));`
- **→ Glenn (Tagger):** wire this into the workbench + Ghost orb screen first —
  it is the measurement that decides whether the orb/waveform/grid jank is a UI
  problem (build) or a Raster problem (GPU). Do not fix on theory — measure first.
  Same rule the LexiForge graphics audit applied to G1-1.

### 21c. Impeller vs Skia, Heap Diff

- Legacy Skia compiled GPU shaders on first frame draw — the book claims "huge
  80 ms stutters on first scroll" (unsourced figure, direction right). Impeller
  (default on iOS & Android API 29+ Vulkan) pre-compiles shaders at build time.
  **Caveat:** "pre-compiles ALL shaders at build time" is slightly over-broad —
  custom `FragmentProgram` shaders still benefit from warm-up; the claim is
  about the framework shaders.
- Find memory leaks with DevTools Heap Diff: Memory → Diff Snapshots — Snapshot A,
  push & pop a screen 3 times, force GC, Snapshot B. Any retained
  `AnimationController`, `StreamSubscription`, or `Image` stands out.
- **→ Glenn (Tagger):** the Heap Diff workflow is the orb-leak check (§20) and
  the photo-grid check (retained `Image`s after popping the grid).

### 21d. Cover-art / photo-grid OOM rule

- Loading 20 full-resolution 3000×3000 album covers into a `ListView` consumes
  700+ MB of Raster GPU memory and OOM-kills mid-range phones. Arithmetic checks:
  3000×3000×4 bytes = 36 MB each × 20 = 720 MB.
- **Always pass `Image.file(f, cacheWidth: 256)`** on cover-art and photo grids.
  `ResizeImage` is the `ImageProvider` form of the same rule.
- **→ Glenn (Tagger):** this is the grid rule that sits next to B2 — the photo
  grid needs BOTH the `cacheWidth: 256` cap (decoder row 4) AND the EXIF
  rotation fix (sensors book Pack 5). One without the other leaves the grid
  either OOM-prone or sideways.
- Launch commands in the book hardcode Glenn's actual Moto G serial:
  `flutter run --profile -d ZT4222BMWN` and
  `flutter run --profile --enable-impeller -d ZT4222BMWN`. The
  `--enable-impeller` flag is now a no-op (Impeller is default); harmless.
- **Correction — stale flag:** `--trace-skia` (Pack 4 §3, "exports DevTools
  timeline to Perfetto") is the legacy Skia-tracing flag; the current path is
  Perfetto via the DevTools timeline export. Do not build new tooling on
  `--trace-skia`.

---

## 22. Dart 3 Sealed, Patterns & Records (Pack 5) ★ NEW

Deepens Pack 3 §01 (which stays the Tagger's Doctor-registry reference).

### 22a. Exhaustive sealed UI state, Records & destructuring

```dart
sealed class TagOpState {}
final class TagIdle extends TagOpState {}
final class TagRunning extends TagOpState { final double pct; TagRunning(this.pct); }
final class TagDone extends TagOpState { final int count; TagDone(this.count); }
final class TagError extends TagOpState { final String msg; TagError(this.msg); }

// Compiler errors if ANY subclass is missed!
Widget renderStatus(TagOpState state) => switch (state) {
  TagIdle() => const Text('Ready'),
  TagRunning(:final pct) => LinearProgressIndicator(value: pct),
  TagDone(:final count) => Text('Tagged $count tracks'),
  TagError(:final msg) => Text('Error: $msg', style: const TextStyle(color: Colors.red)),
};

// Lightweight Record return (zero boilerplate class):
(int width, int height) parseDims(Map<String, dynamic> j) => (j['w'] as int, j['h'] as int);
```

- **→ Glenn (Tagger):** the book's example state is literally Tagger-shaped
  (`TagOpState`, `Tagged $count tracks`). Use it as the template for the
  workbench op states — and for the Doctor registry alongside §14.
- Zero-cost extension type prevents ID mix-ups:
  `extension type const TrackId(int value) {}` — compiles down to a raw `int`
  at runtime (zero wrapper allocation) while stopping you from accidentally
  passing an `AlbumId` into `loadTrack(TrackId)`.
  **Correction — layout scrambling:** the book's printed extension-type block is
  split mid-identifier across columns; the syntax above is the reconstructed,
  valid Dart 3 form.
- Cancelable async & mounted guards: after any `await` inside a `State` class,
  always check `if (!context.mounted) return;` before calling `setState` or
  showing a `SnackBar` — prevents "Looking up a deactivated widget's ancestor"
  crashes.

### 22b. Modern Dart 3 features table

| Feature | Syntax | When to use |
|---|---|---|
| `sealed class` | `sealed class Result<T> {}` | UI states, bridge responses, error unions (compiler-checked) |
| Records | `final (lat, lon) = getFix();` | Returning 2–3 related values without a DTO class |
| `switch` expr | `final label = switch (x) { ... };` | Concise, exhaustive mapping with `when` guard clauses |
| `extension type` | `extension type const PathStr(String s) {}` | Type-safe domain primitives, zero runtime allocation |
| `Isolate.run()` | `await Isolate.run(() => parse(raw));` | 1-line background isolate for heavy JSON/EXIF/hash work |
| `final class` | `final class TrackMeta { ... }` | Prevents accidental subclassing outside its library |

### 22c. Safe stream/future cancellation & mounted check

```dart
Future<void> runSafeBatch(BuildContext context, List<String> paths) async {
  final summary = await Isolate.run(() => computeHashes(paths)); // Off UI isolate!
  if (!context.mounted) return; // Guard after await!
  ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Verified ${summary.length}')));
}
```

- **Always use `const` constructors & `ListView.builder` over `Column + map()`:**
  rendering 500 audio tracks with `Column(children: items.map(...).toList())`
  builds all 500 widgets eagerly on frame 1. Use `ListView.builder` with
  `itemExtent` (fixed height) + `const` leaf widgets.
- **→ Glenn (Tagger):** `Isolate.run` for hashing/EXIF/ID3 is the Pack 7
  companion rule — EXIF rotation work for B2 belongs off the UI isolate too.

## 23. go_router & Adaptive Layouts (Pack 6) ★ NEW

### 23a. Declarative routing & persistent multi-tab shells

- Imperative `Navigator.push()` breaks down on deep links, Windows window resizes,
  and multi-tab state preservation. `go_router` + `StatefulShellRoute` keeps each
  tab's scroll & nav stack alive.
- `GoRouter` — official Flutter declarative routing package supporting deep links
  & guards. `StatefulShellRoute` — shell preserving independent back-stacks per tab.
  `StatefulShellBranch` — one branch per tab. `StatefulNavigationShell` — the shell
  object passed to the scaffold (`shell.currentIndex`, `shell.goBranch`).

```dart
final appRouter = GoRouter(
  initialLocation: '/library',
  routes: [
    StatefulShellRoute.indexedStack(
      builder: (ctx, state, shell) => AdaptiveAppScaffold(shell: shell),
      branches: [
        StatefulShellBranch(routes: [
          GoRoute(path: '/library', builder: (_, __) => const LibraryScreen()),
        ]),
        StatefulShellBranch(routes: [
          GoRoute(path: '/tagger/:id', builder: (_, s) => TaggerScreen(id: s.pathParameters['id']!)),
        ]),
      ],
    ),
  ],
);
```

- **→ Glenn (Tagger):** the book's example routes are Tagger-shaped
  (`/library`, `/tagger/:id`). This is the migration template for decision D1 —
  the Tagger currently has no `go_router` at all.

### 23b. Adaptive breakpoints & desktop ergonomics

- Use `MediaQuery.sizeOf(context).width` (**not** `MediaQuery.of(context)`, which
  rebuilds on keyboard/inset changes): <600 dp → `NavigationBar`, >=600 dp →
  `NavigationRail`. (`MediaQuery.sizeOf` is a granular `InheritedModel` lookup —
  it subscribes ONLY to window size.)
- **Always use `MediaQuery.sizeOf(context)` instead of `MediaQuery.of(context)`:**
  calling `MediaQuery.of(context).size` subscribes your widget to every
  `MediaQuery` property — forcing full-screen rebuilds on every animation frame
  of the Android keyboard. Targeted `sizeOf` / `paddingOf` avoids this completely.
- `CustomScrollView` — unified scrolling with `SliverList`. Never nest a `ListView`
  inside a `SingleChildScrollView`.
- `CallbackShortcuts` — maps Ctrl+K / Space to actions. Essential for Flutter
  Windows/macOS desktop usability. On Windows desktop Flutter apps, wrap the
  scaffold in `CallbackShortcuts` (Ctrl+S save, Ctrl+Z undo, Space play/pause).
- `SelectionArea` — enables copy-paste on desktop text. Wrap log/doctor/metadata
  views so users can select text.
- **→ Glenn (Recovery):** `SelectionArea` around the web shell's log/doctor views
  and `CallbackShortcuts` (Space play/pause) are the two cheapest desktop wins
  in this pack.

### 23c. Adaptive scaffold shape

```dart
class AdaptiveAppScaffold extends StatelessWidget {
  const AdaptiveAppScaffold({super.key, required this.shell});
  final StatefulNavigationShell shell;

  @override
  Widget build(BuildContext context) {
    final wide = MediaQuery.sizeOf(context).width >= 600;
    return Scaffold(
      body: Row(children: [
        if (wide) NavigationRail(selectedIndex: shell.currentIndex,
          onDestinationSelected: shell.goBranch, destinations: railItems),
        Expanded(child: shell),
      ]),
      bottomNavigationBar: wide ? null : NavigationBar(
        selectedIndex: shell.currentIndex, onDestinationSelected: shell.goBranch,
        destinations: barItems),
    );
  }
}
```

---

## 24. Offline Storage, Drift & Files (Pack 7) ★ NEW

### 24a. Crash-safe local storage & reactive UI flow

- Never block the UI isolate with synchronous `File.readAsBytesSync()` or raw SQL
  loops. Combine Drift (compiled SQLite on a background isolate) with atomic
  `.tmp` → `rename()` file writes.
- **Atomic write** (never leaves a half-written JSON/ID3/playlist file):

```dart
import 'dart:io';
import 'package:path/path.dart' as p;

Future<void> writeBytesAtomic(File dest, List<int> bytes) async {
  final tmp = File('${dest.path}.tmp.${pid}');
  try {
    await tmp.writeAsBytes(bytes, flush: true);
    await tmp.rename(dest.path); // Atomic swap on POSIX/Android & NTFS
  } catch (_) {
    if (await tmp.exists()) await tmp.delete();
    rethrow;
  }
}
```

- **→ Glenn (Vision):** this is the fix shape for MCP-1 / F2 — the Dart renamer
  silently overwrites a dangling-symlink destination (and its Python twin F2).
  Write to `.tmp` + `flush: true` + `rename()` instead of overwriting the
  destination directly; the rename is atomic and a crash mid-write leaves the
  old file intact. Same rule is decoder row 11 (§26).
- Drift reactive stream (auto-emits to `StreamBuilder` / Riverpod whenever rows
  change):
  `Stream<List<Track>> watchTaggedTracks() => (select(tracks)..orderBy([(t) => OrderingTerm.asc(t.title)])).watch();`
- `path_provider` dirs: `getApplicationSupportDirectory()` for SQLite DBs and
  Whisper models (hidden from user, backed up), `getTemporaryDirectory()` for
  thumbnails/scratch (OS can evict), `getApplicationDocumentsDirectory()` for
  user exports.
  **Verified match:** the Tagger's Whisper model already lives at
  `getApplicationSupportDirectory()/whisper_model` (`whisper_model.dart:32`) —
  the book's placement advice matches the Tagger's actual layout.
- Cap `PaintingBinding.imageCache` on low-RAM phones:
  `PaintingBinding.instance.imageCache.maximumSizeBytes = 64 << 20;` (64 MB) at
  startup on media-heavy apps, so scrolling hundreds of tagged tracks never
  triggers Android's Low Memory Killer. (Default cap is 100 MB — this tightens it.)

### 24b. Local storage & file I/O reference

| Package / API | Best for | Best practice / gotcha |
|---|---|---|
| Drift (`drift`) | Type-safe reactive SQLite + migrations | Run `NativeDatabase.createInBackground(file)` for zero UI jank |
| `shared_preferences` | Tiny key-value settings (<50 keys) | Use `SharedPreferencesAsync`; never store large JSON blobs here |
| `flutter_secure_storage` | API tokens & cookies (Keystore/DPAPI) | Encrypted at rest; never store secrets in plaintext JSON |
| `path_provider` | Cross-platform Android/Windows dirs | Never hardcode `/sdcard/` or `C:\Users\...`! |
| `p.join()` (`path`) | Cross-OS path joining (`/` vs `\`) | Prevents Windows backslash bugs in shared Flutter/Dart code |
| `Isolate.run()` | Hashing, EXIF/ID3 parse, ZIP extract | Keeps UI isolate 100% free at 60/120 FPS during batch scans |

### 24c. Opening Drift SQLite safely on a background isolate with WAL

```dart
LazyDatabase openAppDatabase() => LazyDatabase(() async {
  final dir = await getApplicationSupportDirectory();
  final file = File(p.join(dir.path, 'sovereign_tagger.db'));
  return NativeDatabase.createInBackground(file, setup: (db) {
    db.execute('PRAGMA journal_mode = WAL;');
    db.execute('PRAGMA foreign_keys = ON;');
  });
});
```

- **Always use `path.join()` instead of string `'/'` concatenation for Windows
  compatibility:** raw `'$dir/$name'` mixes slashes and breaks native Win32/FFmpeg
  CLI calls. Always use `package:path` (`p.join(dir.path, name)`).
- **→ Glenn (Tagger):** this whole pack is the PR-N adoption spec. There is no
  Drift/SQLite store in the Tagger today (JSON + SharedPreferences only,
  audit-2 verified) and the book's `sovereign_tagger.db` filename is invented,
  not the Tagger's actual store. The decision (PR-N: Drift vault vs smaller JSON
  path) is still Glenn's — the book is the Drift side of that decision, not a
  description of current code.
- `SharedPreferencesAsync` is the modern non-caching preferences API, safe across
  multiple isolates. The Tagger ships `shared_preferences: ^2.5.6` (which
  includes it) — but SEC2 (tokens in plaintext SharedPreferences) is still open;
  the fix is `flutter_secure_storage` per §17, not a preferences-API swap.

---

## 25. Pigeon, FFI & Heavy-Op Guards (Pack 8) ★ NEW

### 25a. Type-safe native interop & single-slot heavy-op lock

- String-typed `MethodChannel` calls fail silently at runtime when a Kotlin
  argument name changes. Pigeon generates compile-time-checked Dart +
  Kotlin/Swift/C++ bindings, while a Heavy-Op Guard prevents overlapping native
  jobs from OOM-crashing the device.
- **Single-slot cancellable heavy-op guard** (the book's own pattern, not a
  Flutter API — and the pre-written **M1 work order**):

```dart
class HeavyOpGuard {
  bool _busy = false;
  void Function()? _cancelActive;
  bool get isBusy => _busy;

  Future<T> runExclusive<T>(Future<T> Function() work, {void Function()? onCancel}) async {
    if (_busy) throw StateError('A heavy media operation is already running');
    _busy = true;
    _cancelActive = onCancel;
    try {
      return await work();
    } finally {
      _busy = false;
      _cancelActive = null;
    }
  }
  void cancelCurrent() => _cancelActive?.call();
}
```

- **→ Glenn (Tagger):** this is M1 — the dead heavy-operation guard Ghost
  promises. The Tagger has no such guard today (the only "guard" in the
  workbench is a RAM-guard *warning* for heavy mixes, which unloads EmbeddingGemma
  but does not serialize ops). Decoder row 9 (§26) states it as a bug: "Double-tap
  triggers OOM native crash — two FFmpeg/Whisper/tagger ops ran at once — serialize
  heavy native bridges through a single-slot HeavyOpGuard." The guard must live
  outside the isolate call it polices (§16, M4 note).
- **B1-adjacent, not a B1 fix:** the guard's `cancelCurrent()` is the closest
  thing in any Flutter book to the cancel path the FFmpegKit-whisper filter
  lacks (no abort hook, no thread control). It does not add cancellation to the
  filter itself — that needs the whisper.cpp migration (audio book Pack 7,
  decision D1) or a filter-level cancel. Do not cite Pack 8 as fixing B1.

### 25b. Native interop options & guardrails

| Mechanism | Best for | Rule / trade-off |
|---|---|---|
| Pigeon (`pigeon`) | Kotlin/Swift/Win32 platform APIs | Compile-time type safety; async `@async` avoids blocking UI |
| `dart:ffi` | Direct C/C++ libs (whisper.cpp, Oboe, SQLite) | Zero serialization overhead; run heavy C calls inside `Isolate.run()`! |
| `ffigen` | Auto-generates `dart:ffi` from C `.h` | Eliminates manual pointer/struct offset bugs |
| `EventChannel` | Streaming native progress (0..100%) | Always cancel subscription in `dispose()` to free native listeners |
| Heavy-Op Guard | Whisper, FFmpeg, yt-dlp, batch tagging | Prevents double-tap OOM & wires Cancel button cleanly |
| 16 KB native `.so` | Any FFI or Android plugin `.so` | Verify Align >= 0x4000 in CI before Play Store upload |

- **Always dispatch native bridge work off Android Main Thread:** Flutter invokes
  Android `MethodChannel` / Pigeon handlers on the Android Main Thread. Always hop
  to `Dispatchers.IO` in Kotlin before calling FFmpeg, MediaStore, or EXIF I/O so
  Android never triggers an ANR. (Decoder row 10, §26.)
- **FFI row — aspiration for the Tagger, not current code:** the Tagger has no
  whisper.cpp and no Oboe — `dart:ffi` to whisper.cpp would be the B1 migration
  spec (audio book Pack 7). The 16 KB `.so` row ties to the Gradle book Pack 6:
  the Tagger's live 16 KB case is the FFmpegKit prebuilt AARs, not an FFI `.so`.

### 25c. Pigeon HostApi schema

```dart
// pigeons/media_bridge.dart -> run: dart run pigeon --input pigeons/media_bridge.dart
@HostApi()
abstract class MediaBridgeApi {
  @async
  TagExtractResult extractMetadata(String filePath, String opId);
  void cancelOperation(String opId);
}
class TagExtractResult {
  TagExtractResult({required this.title, required this.artist, this.thumbPath});
  String title; String artist; String? thumbPath;
}
```

- Define the native bridge once in a small Dart schema file (`@HostApi()`) and run
  `dart run pigeon`. Both Dart and Kotlin get strongly typed classes and methods —
  zero runtime cast exceptions.
- **Always validate native return values & handle missing plugins gracefully:**
  in headless JVM/desktop `flutter test` runs, Android platform plugins aren't
  registered and throw `MissingPluginException`. Wrap every native bridge behind
  an abstract Dart interface so widget tests inject a fast fake. (Decoder row 15.)
- **→ Glenn (Tagger):** Pigeon migration is decision D4. The Tagger's ten
  `com.sovereign.tagger/*` MethodChannels (§18) are the migration candidates;
  `cancelOperation(opId)` in the schema above is the shape M4's cancel needs.

## 26. Testing, Goldens & Flutter CI (Pack 9) ★ NEW

### 26a. The four-layer Flutter testing pyramid

Run 90% of tests as millisecond unit & widget tests (zero emulator needed), lock
UI design with golden PNG diffs, and run `integration_test` frame benchmarks on
real hardware for performance truth.

1. Static gate — `flutter analyze --fatal-infos`
2. Unit/Widget — `flutter test`, mock bridges
3. Golden diff — `matchesGoldenFile`, visual regress
4. Device perf — `traceAction()`, p95 frame JSON

### 26b. Widget test with fake bridge & golden visual assertion

```dart
testWidgets('Tagger screen cancels active op cleanly', (tester) async {
  final fakeBridge = FakeMediaBridge();
  await tester.pumpWidget(ProviderScope(
    overrides: [mediaBridgeProvider.overrideWithValue(fakeBridge)],
    child: const MaterialApp(home: TaggerScreen()),
  ));

  await tester.tap(find.byKey(const Key('extract_btn')));
  await tester.pump();
  expect(find.byType(LinearProgressIndicator), findsOneWidget);

  await tester.tap(find.byKey(const Key('cancel_btn')));
  await tester.pumpAndSettle();
  expect(fakeBridge.cancelledOps, hasLength(1));
  await expectLater(find.byType(TaggerScreen),
    matchesGoldenFile('goldens/tagger_idle.png'));
});
```

- **Note:** the book's test uses Riverpod's `ProviderScope` + `overrideWithValue`.
  The Tagger has no Riverpod (§15) — the same shape works with any DI override
  (constructor-injected fake bridge, `Provider` override, or a test-only
  `InheritedWidget`). The *pattern* (fake bridge + keyed buttons + golden) is
  what transfers, not the Riverpod import.
- **Never use `pumpAndSettle()` on screens with infinite animations:**
  `tester.pumpAndSettle()` waits until all animations finish — so a spinning
  `CircularProgressIndicator` or pulsing waveform causes it to time out after 10
  minutes. Use `tester.pump(const Duration(milliseconds: 300))` instead.
  **→ Glenn (Tagger):** the Ghost orb and waveform screens have infinite
  animations — every widget test touching them must use `pump(Duration)`, never
  bare `pumpAndSettle()`. (Decoder row 13, §27.)

### 26c. Automated frame-timing benchmarks via integration_test

```dart
// integration_test/scroll_perf_test.dart
testWidgets('library scroll holds 60fps budget', (tester) async {
  final binding = IntegrationTestWidgetsFlutterBinding.ensureInitialized();
  app.main(); await tester.pumpAndSettle();
  await binding.traceAction(() async {
    await tester.fling(find.byType(ListView), const Offset(0, -1500), 1200);
    await tester.pumpAndSettle();
  }, reportKey: 'library_scroll_timeline');
});
// Run: flutter drive --profile --driver=test_driver/perf_driver.dart --target=integration_test/scroll_perf_test.dart
```

- Wrap scroll/animation scripts in `binding.traceAction(() async { ... },
  reportKey: 'scroll_summary')` inside `integration_test/` to output exact
  `average_frame_build_time_millis` and `99th_percentile_frame_rasterizer_time_millis`.
- **Correction — legacy command:** `flutter drive --profile --driver=...` is the
  legacy route; the modern route is `flutter test integration_test`. Both run the
  same `traceAction` benchmark; prefer `flutter test integration_test` for new
  work.
- Strict static analysis catches bugs before tests: enable `flutter_lints` (or
  `very_good_analysis`) and run `flutter analyze --fatal-infos --fatal-warnings`
  in CI — catching unawaited Futures, missing `const`, and undisposed controllers
  automatically. (The Tagger ships `flutter_lints: ^6.0.0` — the gate is available.)

### 26d. Flutter testing & CI/CD commands reference

| Command / API | What it verifies | CI best practice |
|---|---|---|
| `flutter analyze --fatal-infos` | Zero lints, unused imports, unawaited ops | Run first in CI; fails fast in ~10 seconds |
| `flutter test --reporter expanded` | All Dart unit + headless widget tests | Mock native bridges via Riverpod/Provider overrides |
| `flutter test --update-goldens` | Regenerates golden PNG baselines | Always generate goldens on Linux CI or pin font to avoid OS drift |
| `binding.traceAction()` | Automated p90/p99 UI & Raster frame times | Run in `--profile` mode on real phone (Moto G / BLU) |
| `flutter build appbundle` | Signed Android Release AAB | Follow with `readelf -lW` 16 KB ELF gate on bundled `.so`s |
| SHA-pinned Actions | Pin `subosito/flutter-action@<sha>` | Pin every GH Action by 40-char commit SHA (never mutable tags) |

- **Adaptation — AAB vs APK:** the book's release row builds an AAB
  (`flutter build appbundle`). The Tagger ships a sideload APK
  (`flutter build apk --release --split-per-abi`, §20) — run the `readelf -lW`
  16 KB gate on the APK's bundled `.so`s instead. Same gate, different artifact.
- **SHA pins match Glenn's recorded decision:** pin every GitHub Action by full
  40-char SHA, never mutable tags — the book agrees (`subosito/flutter-action@<sha>`).

---

## 27. Master Index & Visual Gallery (Pack 10) ★ REVISED

Replaces the 4-pack's Pack 4. The 4-pack's 18-widget gallery and T1–T3 templates
are NOT reprinted here — retained in §28, still valid.

### 27a. Visual blueprint gallery (4 core patterns)

| Blueprint | Packs | Shape |
|---|---|---|
| A. Adaptive UI & Dart 3 State | 1–2, 5–6 | Model states with `sealed class`, navigate via `StatefulShellRoute`, use `sizeOf()` & `RepaintBoundary` |
| B. DevTools & Impeller Profiling | 4 | Profile in `--profile` mode, separate UI vs Raster bars, wire `addTimingsCallback`, verify Heap Diffs |
| C. Offline Drift & Atomic Files | 7 | Run Drift WAL off-main, write files via `.tmp` + `rename()`, use `p.join()`, cap `imageCache` |
| D. Pigeon Bridges & Visual CI | 3, 8–9 | Generate type-safe Pigeon APIs, enforce single-slot `HeavyOpGuard`, gate PRs with `traceAction()` |

### 27b. 15-row Flutter, Impeller, DevTools & Bridge bug decoder

| # | Symptom / bug | Root cause | Exact fix |
|---|---|---|---|
| 1 | App feels janky while testing | Measured in debug mode (JIT + asserts) | Always profile in `flutter run --profile` on real hardware |
| 2 | High UI-thread frame bar (>8 ms) | Heavy JSON/EXIF/ID3 work or huge `build()` | Move heavy work to `Isolate.run()`, add `const`, use `ListView.builder` |
| 3 | High Raster-thread bar (>8 ms) | Excessive `saveLayer()`, `Opacity`, `BackdropFilter` | Use color alpha instead of `Opacity`; wrap fast painters in `RepaintBoundary` |
| 4 | OOM crash scrolling cover-art grid | Decoded full 3000px images into GPU memory | Pass `cacheWidth: 256` / `ResizeImage` and cap `imageCache` to 64 MB |
| 5 | Crash after async `await` in UI | Called `setState` / `Navigator` on disposed widget | Always guard with `if (!context.mounted) return;` after every `await` |
| 6 | Keyboard animation stutters UI | Called `MediaQuery.of(context).size` | Switch to targeted `MediaQuery.sizeOf(context)` |
| 7 | Switching tabs resets scroll/state | Plain `GoRoute` replacing entire screen | Use `StatefulShellRoute.indexedStack` for persistent multi-tab state |
| 8 | `MethodChannel` crashes at runtime | String method/arg typo between Dart & Kotlin | Replace raw channels with compile-time-checked Pigeon |
| 9 | **Double-tap triggers OOM native crash** | **Two FFmpeg/Whisper/tagger ops ran at once** | **Serialize heavy native bridges through a single-slot `HeavyOpGuard`** |
| 10 | Android ANR during native call | Kotlin channel handler blocked Main thread | Dispatch native I/O/FFmpeg work onto `Dispatchers.IO` in Kotlin |
| 11 | Half-written corrupt config/tag file | Wrote directly to final path before crash | Write to `.tmp` with `flush: true`, then atomic `tmp.rename(dest)` |
| 12 | Paths break on Flutter Windows | Hardcoded `'$dir/$file'` slashes | Always use `package:path` (`p.join()`) + `path_provider` |
| 13 | `flutter test` hangs 10 minutes | Called `pumpAndSettle()` with infinite spinner | Use `tester.pump(Duration(milliseconds: 300))` on active animations |
| 14 | Memory climbs after screen pop | Undisposed `AnimationController` / `StreamSubscription` | Dispose all controllers/subs in `dispose()`; verify via DevTools Heap Diff |
| 15 | Widget tests throw `MissingPlugin` | Called real Android channel inside JVM test | Wrap native bridges behind interfaces and override with fakes in tests |

- **→ Glenn (Tagger):** rows 9, 11, 13, and 4 are the Tagger's own bugs by
  number. Row 9 is the pre-written **M1** work order (single-slot guard). Row 11
  is the tag-write corruption fix (atomic rename — and the Vision MCP-1 fix shape,
  §24a). Row 13 is the orb/waveform test rule (`pump(Duration)`, §26b). Row 4 is
  the photo-grid OOM rule next to B2 (§21d). Row 2 names EXIF work explicitly as
  `Isolate.run()` material — B2's rotation belongs off the UI isolate.
- **→ Glenn (Vision):** row 11 is the MCP-1/F2 fix shape in one line — never write
  directly to the final path; `.tmp` + `rename()`.

### 27c. Copy-ready Muse prompts (paste directly into your coding agent)

- **Prompt 1 — Wire Flutter Frame Telemetry + DevTools Impeller Audit:**
  Add `SchedulerBinding.instance.addTimingsCallback` frame-jank logging (UI vs
  Raster ms) and an `integration_test` `traceAction()` scroll benchmark. Audit
  widget trees for missing `const`, `MediaQuery.of(ctx)` calls (replace with
  `sizeOf`), unresized cover-art images (add `cacheWidth: 256` + 64 MB
  `imageCache` cap), and `RepaintBoundary` isolation.
- **Prompt 2 — Harden Native Media Bridge With HeavyOpGuard + Atomic Writes:**
  Wrap the native media/metadata bridge in a single-slot `HeavyOpGuard` with
  `cancelCurrent()`, ensure Kotlin handlers hop to `Dispatchers.IO`, move
  JSON/EXIF/hash work into `Isolate.run()`, use atomic `.tmp` → `rename()` file
  writes with `package:path` `p.join()`, and add unit/widget tests overriding
  the bridge with a fake. **This is the pre-written M1 + atomic-writes work order.**
- **Prompt 3 — Refactor State to Dart 3 Sealed Classes + Adaptive GoRouter:**
  Migrate string/boolean screen states to exhaustive Dart 3 sealed classes with
  switch expressions, guard every post-await UI call with `context.mounted`,
  wire `StatefulShellRoute.indexedStack` with `NavigationBar` (<600dp) /
  `NavigationRail` (>=600dp), and pass `flutter analyze --fatal-infos`.

### 27d. Top 10 Golden Rules — Dart 3, Flutter 3 & Impeller Profiling

1. Profile in AOT: always measure FPS in `flutter run --profile` on real hardware.
2. Split UI vs Raster: fix UI bars with `const` / `Isolate.run()`; Raster with `RepaintBoundary`.
3. Resize images: pass `cacheWidth` / `ResizeImage` and cap `imageCache` to 64 MB.
4. Exhaustive Dart 3: model UI/bridge states as `sealed class` + exhaustive switch.
5. Guard after `await`: always check `if (!context.mounted) return;` before touching UI.
6. Use `sizeOf()`: call `MediaQuery.sizeOf(ctx)` instead of broad `MediaQuery.of(ctx)`.
7. Drift off-main: run Drift SQLite in background isolate with WAL + atomic file writes.
8. Pigeon + op guard: use Pigeon over raw channels + single-slot `HeavyOpGuard` with cancel.
9. Cross-OS paths: use `path_provider` + `p.join()` so Android and Windows both work.
10. Automate perf: gate PRs with `--fatal-infos`, widget tests & `traceAction()`.

---

## 28. Retained 4-pack material NOT reprinted in the 10-pack

### 28a. Wireframe gallery — 18 widgets by exact name (4-pack Pack 4)

Point-and-name reference; each wireframe pairs with its Dart class:

1. `NavigationBar` — M3 bottom tab bar, 3–5 routes
2. `NavigationRail` — vertical side rail, tablet/desktop
3. `SliverAppBar.large` — collapsing header in `CustomScrollView`
4. `NavigationDrawer` — slide-out M3 side menu on `Scaffold.drawer`
5. `showModalBottomSheet` — slide-up thumb panel, `showDragHandle: true`
6. `AlertDialog` — centered confirmation via `showDialog()`
7. `FilledButton` (+ `.tonal`) — primary/tonal M3 buttons
8. `FloatingActionButton.extended` — bottom-right extended FAB
9. `SegmentedButton<T>` — joined 2–4 option pill switcher
10. `DropdownMenu<T>` — searchable/read-only M3 dropdown
11. `FilterChip` / `InputChip` — compact tag pills in `Wrap`
12. `Slider` / `RangeSlider` — commit in `onChangeEnd`
13. `Card.outlined` — bordered card; pair with `ExpansionTile`
14. `ListTile` — leading icon, title, subtitle, trailing
15. `Dismissible` — swipe row to red Delete / green Archive
16. `SnackBar` — bottom toast via `ScaffoldMessenger.showSnackBar`
17. Shimmer skeleton — animated gradient placeholder blocks while loading
18. `CustomPaint` — voice/AI orb via `CustomPainter` or GLSL `FragmentShader`

### 28b. Copy-paste spec templates (4-pack Pack 4, condensed)

Swap bracketed items with exact names from Packs 1–4 so a coding agent builds the
exact screen, state model, and test gate first pass. The 10-pack's Prompts 1–3
(§27c) supersede T2/T3 in part — keep both; T1–T3 are screen/audio/bridge
blueprints, Prompts 1–3 are telemetry/hardening/refactor work orders.

- **T1 — Screen blueprint:** "Build [Screen Name] in Flutter 3 (Material 3) using
  `CustomScrollView` + `SliverAppBar.large`, `FilterChip`s for [Category A, B], and
  `ListView.builder` with `Dismissible` + `Card.outlined` (`ExpansionTile`). Trigger
  edits via `showModalBottomSheet(showDragHandle: true)` from a
  `FloatingActionButton.extended`. Model UI state with a Dart 3 sealed class +
  exhaustive switch."
- **T2 — Audio workbench / CustomPainter / GLSL:** "Build the [Workbench / EQ /
  Voice] widget wrapped in `RepaintBoundary` using `CustomPainter` driven by a
  `ValueNotifier` (`super(repaint: notifier)`) so zero widgets rebuild per frame.
  Use `GestureDetector.onVerticalDragUpdate` + `HapticFeedback.selectionClick()`
  for rotary knobs, commit DSP changes in `Slider.onChangeEnd`, and offload heavy
  parsing via `Isolate.run()`."
- **T3 — Native bridge & QA gate:** "Wire native Android calls through
  `MethodChannel` (with `context.mounted` checks after await), add `testWidgets`
  coverage with `pumpAndSettle()`, verify zero `flutter analyze` warnings, and
  build release artifacts via `flutter build apk --release --split-per-abi`."

### 28c. Compose → Flutter quick map (Pack 1, §08)

| Jetpack Compose (Kotlin) | Flutter (Dart) |
|---|---|
| Column / Row / Box | Column / Row / Stack |
| LazyColumn | ListView.builder |
| LazyVerticalGrid (Adaptive) | SliverGrid.extent / GridView |
| LargeTopAppBar | SliverAppBar.large |
| ModalBottomSheet | showModalBottomSheet |
| ExposedDropdownMenuBox | DropdownMenu<T> |
| SwipeToDismissBox | Dismissible |
| Canvas + drawWithCache | CustomPaint + RepaintBoundary |
| ViewModel + StateFlow | Riverpod / ValueNotifier / Bloc |
| AGSL RuntimeShader | FragmentProgram.fromAsset |

---

## 29. Tagger cross-reference — where each handbook item lands

| Tagger area | Handbook item | Why it matters here |
|---|---|---|
| Ghost voice orb | §7 CustomPainter orb, §10 GLSL orb, §21 frame telemetry | Zero-rebuild pattern is the orb's correctness rule; GLSL is the GPU alternative; telemetry decides UI vs Raster |
| Ghost listening waveform | §8 WaveformPainter | `ValueNotifier<List<double>>` RMS bars, no `setState` per frame |
| Doctor registry | §14 + §22 sealed states | `DoctorChecking/Ready/Failed` + exhaustive switch kills stale-entry class (M3) |
| Embeddings (slice 4) | §16 `Isolate.run`, §13 checklist | Embedding compute off UI thread; `itemExtent` for result lists |
| SEC2 tokens in SharedPreferences | §17 `flutter_secure_storage` | Handbook rule is the fix: Keystore-backed storage, never prefs |
| SEC1 vault backup | §17 secure storage | Backup encryption must be a real cipher, not a file extension |
| Flat Curve DSP | §5 `Slider.onChangeEnd` | Commit in `onChangeEnd`; success without commit = silent no-op (M2) |
| Heavy-op guard (M1) | §25 `HeavyOpGuard`, §27b row 9, Prompt 2 | Single-slot guard + `cancelCurrent()` is the pre-written M1 work order |
| Cancel during extraction (M4) | §16 isolates, §25 Pigeon `cancelOperation` | `Isolate.run` has no cancel — long-lived isolate + ports, or Pigeon cancel, for cancellable work |
| FFmpegKit bridge | §18 `MethodChannel` / Pigeon | Real channels are `com.sovereign.tagger/*` (10 MethodChannels); typed `Pigeon` for new bridges; `EventChannel` for progress streams |
| Workbench / scan list | §3, §6, §13 | `Dismissible` rows, sliver dashboard, `itemExtent` + `const` rows |
| Mind Map / Root Map | §12 `InteractiveViewer` | Pinch-zoom node graph for map sync |
| Photo grid (B2-adjacent) | §21d `cacheWidth: 256` + 64 MB cap, §27b row 4 | Grid OOM rule; EXIF rotation itself is the sensors book Pack 5, not this book |
| Whisper (B1) | — | Not covered in this handbook; Pack 8's guard/cancel is adjacent only — see §25a |
| Release gate | §20 + §26d | `flutter build apk --release --split-per-abi`, zero `analyze` warnings, SHA-pinned CI |
| YouTube bot hint / cookies | — | Not covered in this handbook; Tagger's own `youtube_error_hint.dart` stands |
| Drift adoption (PR-N) | §24 Drift spec | Book is the Drift side of the PR-N decision (Drift vault vs smaller JSON path) |
| go_router adoption (D1) | §2 + §23 | Migration spec — no `go_router` in the Tagger today |

## 30. Per-repo fit

- **Pack 1 (UI/Screens)** — Tagger first (slivers/sheets/chips all apply; splash is
  adoption — no `flutter_native_splash` dep), Recovery second (web shell screens),
  Vision third (probe screens).
- **Pack 2 (CustomPainter/Audio/GLSL)** — Tagger first (orb, waveform, EQ knobs,
  GLSL orb), Vision second (photo viewer canvases), Recovery light.
- **Pack 3 (State/Isolates/Native)** — Tagger first (sealed Doctor states,
  `Isolate.run` for tag parsing, MethodChannel bridges), Vision second (Dart
  renamer isolates), Recovery third.
- **Pack 4 (DevTools/Profiling)** — Tagger first (frame telemetry for orb/grid),
  Vision second, Recovery third. LexiForge is Kotlin — its twin is the Graphics
  book Pack 4 (JankStats); do not apply Flutter `addTimingsCallback` there.
- **Pack 5 (Sealed/Patterns/Records)** — Tagger first (the book's `TagOpState`
  example is literally Tagger-shaped), Vision second, Recovery third.
- **Pack 6 (go_router/Adaptive)** — Tagger first as ADOPTION (no `go_router` dep),
  Recovery second (web shell deep links + `SelectionArea`/`CallbackShortcuts`),
  Vision third (probe screens are simple; rail is overkill there).
- **Pack 7 (Drift/Files)** — Tagger first as ADOPTION (PR-N: Drift vault vs
  smaller JSON path), Vision second (rename_core persistence + atomic rename =
  the MCP-1 fix shape), Recovery third.
- **Pack 8 (Pigeon/FFI/Guards)** — Tagger first (M1 work order + Pigeon migration
  + `Dispatchers.IO`; FFI row is B1-migration-adjacent), Vision second (native
  bridges), Recovery light (web — no native bridges; guard pattern only).
- **Pack 9 (Testing/Goldens/CI)** — Tagger first (goldens for orb/list,
  `traceAction` scroll benchmark, SHA-pinned CI — M7-adjacent), Vision second
  (`integration_test/` already exists), Recovery third.
- **Pack 10** — all fitted repos.
- **No pack fits nothing.** Narrowest: Pack 6 for Vision (probe screens are
  simple) and Pack 8's FFI row for Recovery (web — no native bridges).
- **LexiForge, IndiOSINT, Pathfinder, TCS, Atlas, vault, TacPlanShooter:** no
  direct fit — LexiForge/Pathfinder-spoke/IndiOSINT are Kotlin (their graphics
  twin is the Graphics 10-pack Pack 4); TCS is C++/JUCE; the vault is Python.
  Do not place this book in those repos.

## 31. Packs speaking directly to the headline items

- **Tagger B1 (Whisper):** NO pack covers Whisper. Closest is Pack 8 — the
  `HeavyOpGuard` + `cancelCurrent()` + `Dispatchers.IO` + `Isolate.run()` rows
  are the guard/cancel story the FFmpegKit filter path lacks — but they do not
  add cancellation to the filter itself. B1's source remains the audio book
  Pack 7 (whisper.cpp migration spec, decision D1) + the MCP lens (MC-1).
- **Tagger B2 (EXIF grid):** Pack 4 decoder row 4 (`cacheWidth: 256` + 64 MB
  cap — the grid OOM rule) + Pack 10 decoder row 2 (EXIF work belongs in
  `Isolate.run()`) are adjacent. The rotation fix itself is NOT in this book —
  its source is the sensors book Pack 5 (B2 refined: rotation helper exists,
  the grid's `loadThumbnail` primary path skips it; `StorageBridge.kt` imports
  legacy `android.media.ExifInterface`).
- **Vision Dart renamer (MCP-1 / F2 dangling symlink):** Pack 7's atomic
  `.tmp` + `flush: true` + `rename()` (§24a) + Pack 10 decoder row 11 are the
  fix shape — never overwrite the destination directly. Vision's `rename_core`
  package + `local_rename_adapter.dart` are the code to apply it to.

## 32. Decisions for Glenn (not decided)

- **D1 — go_router + Riverpod adoption (Tagger):** Pack 1 §02 + Pack 6 + §15
  are a migration spec. The Tagger has neither dep today. Adopt go_router
  (`StatefulShellRoute.indexedStack` for the main tabs) and/or Riverpod
  (`AsyncNotifier` for scan results + Doctor state), or stay on Navigator 1.0 +
  `ValueNotifier`? The book's value is concentrated in the shell route + the
  `sizeOf()` rule; the rest is optional.
- **D2 — Drift adoption (PR-N):** Pack 7 is the Drift side of the standing PR-N
  decision (Drift vault vs smaller JSON path). The book's `sovereign_tagger.db`
  filename is invented — the real store name, migration path, and FTS5 shape
  are all undecided.
- **D3 — HeavyOpGuard / M1:** Pack 8 §25a + decoder row 9 + Prompt 2 are the
  pre-written M1 work order. Build the guard as written, or assign-vs-delete
  (M1's standing question)?
- **D4 — Pigeon migration:** Pack 8 §25c. Migrate the ten
  `com.sovereign.tagger/*` MethodChannels to Pigeon, or Pigeon only for new
  bridges?
- **D5 — `flutter_native_splash`:** Pack 1 splash pattern is adoption, not
  current code. Adopt for the launch hold, or keep the current launch?
- **D6 — `flutter_secure_storage` / SEC2:** §17 rule is the SEC2 fix (tokens out
  of plaintext SharedPreferences). Straightforward, but still Glenn's call
  with the audit-2 decisions.

## 33. Gaps / caveats in the source

- The 10-pack's Packs 1–3 extraction is clean — the 4-pack notes' two
  reconstructed snippets (§7 `VoiceOrbPainter`, §8 `WaveformPainter`) are now
  verified verbatim against the 10-pack text. The 4-pack's warning about
  scrambled snippets is retired for Packs 1–3; it survives only for the two
  spots flagged inline (§21b string-literal break, §22a extension-type column
  split).
- Pack 2 contents page says `ValueNotifier<Float32List>`; the §04 body says
  `ValueNotifier<List<double>>` — body wins (§8).
- Pack 4's `--trace-skia` is the legacy Skia-tracing flag; Perfetto is the
  current path (§21d). `--enable-impeller` is a no-op (Impeller is default).
- Pack 4 figures are unsourced ("80 ms" Skia stutters, "95%" ResizeImage saving);
  the "700+ MB" grid figure checks arithmetically (36 MB × 20 = 720 MB).
- Pack 7's `sovereign_tagger.db` filename is invented; the Tagger has no Drift
  store. Pack 8's `com.sovereign.app/audio` channel name is invented; the
  Tagger's real channels are `com.sovereign.tagger/*`.
- No Whisper, EXIF-orientation, or pCloud material in this handbook — Tagger's
  B1/B2 items need other sources (audio book Pack 7 for B1; sensors book Pack 5
  for B2). No YouTube bot-wall content — `youtube_error_hint.dart` stands.
- `Qwen3.5-2B` / `Ministral-3:3B` size figures in the companion model research
  disagree between sources; not a handbook issue, noted for completeness.
- The book's example routes (`/library`, `/tagger/:id`) and `ZT4222BMWN` device
  serial are Tagger/Glenn-shaped — the book was clearly tuned for this app, but
  its channel names, DB filename, and model paths are invented, not read from
  the repo. Verify every identifier against the repo before pasting (§18, §24c).
