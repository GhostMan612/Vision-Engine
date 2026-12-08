# Jetpack Compose Handbook — Working Notes

> **ADOPTION HEADER — added 7 Dec 2026 (adoption, not a rewrite).**
>
> - **Original location/date:** `~/workspace/knowledge/jetpack-compose-handbook-notes.md`, written 4 Dec 2026 (404 lines). Original content below is kept essentially intact; one correction is noted under "Corrections made".
> - **Verified against (Drive PDF):** `00 - Master Handbook (All 10 Packs Combined).pdf` — 2,200,787 bytes, SHA-256 `39370a1989c082279add8c6cd347b2d8b941beff1acf461808ae248917284c62`, Drive folder ID `1c4EQKG0Huma5ohptBzp-ur1A0UqQhoHQ`. Local copies: `~/workspace/pfg-placements-2026-12-07/pdfs/jetpack-compose-complete.pdf` (SHA-256 re-verified on 7 Dec 2026 — matches) and extracted text `jetpack-compose-complete.txt` (2,270 lines; 63 pages confirmed by `/Type /Page` count). Note: the original notes cite a differently-named local source file (`~/workspace/user/files/00_Jetpack_Compose_Master_For_Dummies_Handbook_0_f9bk.pdf`, 63 pages, 2.2 MB) — same 10-pack set, different filename; the Drive PDF above is the canonical source verified for this adoption.
> - **What was checked (spot-check against the PDF text):** all 10 pack titles; Pack 8 = 18 mini wireframes, Pack 9 = 12 full-screen blueprints; API/version floors (SplashScreen API 31+, `Modifier.blur` 31+, dynamic color 31+, AGSL `RuntimeShader` 33+ with fallback, shared-element transitions Compose 1.7+, 16 KB alignment Android 15+ / Play, AGP 8.5+ `useLegacyPackaging = false`, billing-ktx 7.1.1, `WindowSizeClass` Compact < 600 / Medium 600–839 / Expanded ≥ 840 dp); surface-ladder hexes (`#0B0E11`/`#14191F`/`#1B222B`/`#242E3A`/`#2F3B4A`); Red Night `#050000` + `#FF3B30`; compass `shortestAngleDelta` formula `((to - from + 540f) % 360f) - 180f`, 120° field, 5° ticks; spring damping ratios 0.45 / 0.75 / 1.00; EQ slider `-12f..12f, steps = 23`, 24 dp nodes / 28 dp hit radius, `sample(20)` RMS throttle, 0.94 peak decay, knob arc 135°→405°; stagger 30–40 ms capped ~280 ms; `WhileSubscribed(5_000)`; FTS5 `sanitizeFts5Query` implementation; `Settings.Global.ANIMATOR_DURATION_SCALE` reduced-motion check; `AnchoredDraggable` `@OptIn(ExperimentalFoundationApi::class)`; `apksigner verify`, `usesCleartextTraffic="false"`, `NavigationSuiteScaffold` (material3-adaptive-navigation-suite). All matched the PDF except the one correction below.
> - **Corrections made:** 1. Compass tape (§2): the notes said "labels every 45° (N/E/S/W)". The PDF code labels at every `deg % 45 == 0` — cardinals N/E/S/W at 0/90/180/270 **plus numeric labels at 45/135/225/315** — and major ticks are every 15°, not only at labels. Wording corrected in place; nothing else changed.
> - **Pathfinder mapping (read-only check of `~/workspace/pathfinder-god`):** the notes cite **no Pathfinder-specific file paths** (only the generic `MainActivity` / `installSplashScreen()` pattern from Pack 1), so there were no Pathfinder paths to verify and no line numbers to drift. VERIFIED: the spoke exists on main `9579cfa` at `spoke_kt/app/src/main/java/com/pathfindergod/spoke/MainActivity.kt`, uses Jetpack Compose (`spoke_kt/app/build.gradle.kts` — Compose BOM, `kotlin.compose` plugin), and has `ui/theme/Theme.kt` (`PathfinderGodTheme`) + `ui/navigation/NavigationShell.kt`. UNTESTED / NOT APPLICABLE as written: the notes' `installSplashScreen()` pattern is **not** what the spoke does today — `MainActivity.kt` on main uses `WindowCompat.setDecorFitsSystemWindows(window, false)` + `PitFrameGovernor.bind(this)` + `PathfinderGodTheme { NavigationShell() }`, with no splash call. Treat the splash pattern as a handbook pattern to adopt, not a description of current spoke code. ASSUMED: the handbook's applicability to the spoke (Jetpack Compose UI, offline-first, dark/tactical theming) — consistent with the spoke's Compose stack but not proven feature-by-feature. Clone caveat: the local clone was checked out on branch `docs/knowledge-base-2026-12-06` (head `6e574a8`), not main; main `9579cfa` was read via `git show`/`git ls-tree` without checking out or modifying anything.
> - **Claim labels:** handbook facts cited below are VERIFIED against the PDF text where listed in "What was checked"; anything not listed there is UNTESTED against the PDF (not re-checked in this pass). No code was run and no device test was performed.

# Jetpack Compose Handbook — Working Notes

Source: `~/workspace/user/files/00_Jetpack_Compose_Master_For_Dummies_Handbook_0_f9bk.pdf`
(63 pages, 2.2 MB). A 10-pack cheat-sheet box set, "Call-It-By-Name" style: each pack is
copy-ready Kotlin patterns + an exact-API lookup index, tuned for offline-first, tactical /
dark-themed Android apps (maps, audio/EQ, voice AI, vaults). No version number is printed
on the set; API floors are stated per feature below. Tagger is Flutter, so this is adjacent
knowledge for Glenn's native Kotlin/Compose work (Vision-Engine, IndiOSINT, LexiForge,
Pathfinder spoke) — not Tagger-specific.

## Pack map (what lives where)

| Pack | Topic | Grab when you need… |
|---|---|---|
| 1 | UI & Screen Architecture | Splash, title, menu, transitions, loading, icons, dashboards, cards, dropdowns, drawers/sheets, orbs |
| 2 | Canvas HUDs, Maps & Audio/EQ | Compass tape, radar cones, map overlays, waveforms, EQ curves, knobs, node graphs, night vision |
| 3 | Motion, Gestures & AGSL Shaders | Springs, PTT hold-to-talk, snap sheets, AGSL plasma shaders, blur, haptics |
| 4 | Architecture, StateFlow & Data | UDF, side-effects matrix, Room/FTS5, SQLCipher vaults, WorkManager |
| 5 | Testing, ADB QA & Release | Compose UI tests, ADB commands, 16 KB alignment, R8, Free/Pro flavors, release gate |
| 6 | Material 3 Theming & Adaptive | Surface ladder, Dark/Tactical/Red Night themes, tokens, WindowSizeClass |
| 7 | AI, Voice & Hardware Quick-Peek | GGUF LLM, PTT voice, sensors, CameraX, BLE mesh, Keystore, Media3 (diagrams + exact names) |
| 8 | Visual UI Wireframe Gallery | 18 mini wireframes: bars, sheets, dialogs, chips, cards, orbs |
| 9 | Full-Screen Archetypes Gallery | 12 complete screen blueprints (Dashboard, Map HUD, Studio, Chat…) |
| 10 | Master Index & Prompt-Builder | A–Z cross-pack lookup + fill-in-the-blank spec prompt templates |

## 1. Screen architecture (Pack 1)

- **Splash (Android 12+ SplashScreen API):** call `installSplashScreen()` in `MainActivity`
  *before* `super.onCreate()`, with `enableEdgeToEdge()`; hold with
  `setKeepOnScreenCondition { !viewModel.isReady.value }` tied to a *real* readiness state
  (vault unlock, auth, DB seed) — never `delay(2000)`. Exit animation via
  `setOnExitAnimationListener` (220 ms fade + 1.06× scale). Keep the vector logo inside a
  160 dp circle in a 240 dp viewport so circular masks never clip corners. Zero double-splash
  flicker comes from the native window holding until Compose is ready.
- **Title/hero:** full-bleed artwork + vertical scrim for legible type, CTA stack inset above
  gesture nav (`systemBarsPadding()`).
- **Menus:** 48 dp minimum touch targets; press-scale feedback (0.97× via
  `collectIsPressedAsState` + `animateFloatAsState` + `graphicsLayer`, `ripple()` indication).
  Settings/actions → `LazyColumn` + `ListItem`; 4–8 modules → `LazyVerticalGrid(Fixed(2))`.
- **Transitions:** directional slides for drill-ins (`slideInHorizontally { it / 3 }` + 220 ms
  fade; pop is the mirror), crossfades for peer tabs. **Shared element transitions need
  Compose 1.7+**: wrap in `SharedTransitionLayout`, tag with
  `Modifier.sharedElement(rememberSharedContentState(key = id), animatedVisibilityScope)`.
- **Loading:** drive every async screen from a sealed `UiState` (Loading / Ready / Error).
  Shimmer skeleton = `rememberInfiniteTransition` driving a linear-gradient brush
  (−400 → 1200 px, 1100 ms). Delay the spinner slightly for waits < 300 ms so instant
  local SQLite/cache loads never flash. Determinate progress: pass a *lambda* to
  `LinearProgressIndicator(progress = { pct })` so the parent doesn't recompose per tick.
  Always pair long loads with Cancel/Retry.
- **Icons/badges:** `Icons.Rounded`/`Outlined` for standard UI, vector XML via
  `painterResource` for custom glyphs. `BadgedBox` + `Badge` for counts. Descriptive
  `contentDescription` on standalone icons, `null` when paired with visible text.
  **Multicolor vectors: pass `tint = Color.Unspecified`** or Compose flattens them to one
  silhouette. **Avoid `material-icons-extended` in release builds** unless R8 shrinking is
  verified — import individual vector XMLs instead.
- **Dashboards:** `Scaffold` + `LargeTopAppBar` with `exitUntilCollapsedScrollBehavior()` +
  `LazyVerticalGrid(GridCells.Adaptive(minSize = 160.dp))`. Always pass `key = { it.id }`
  (and `contentType`) to `items(...)` for smooth 60–120 fps scrolling. Max 4 KPIs in the
  top strip; detail charts go in full-width spanning cards.
- **Cards:** three M3 tiers — `Card` (filled), `ElevatedCard` (shadow), `OutlinedCard`
  (1 dp border, best for dark/tactical). `Modifier.animateContentSize()` for expand/collapse.
  `SwipeToDismissBox` for delete/archive rows. Dark mode: prefer tonal surface steps over
  heavy drop shadows.
- **Dropdowns:** `ExposedDropdownMenuBox` + read-only `OutlinedTextField` with
  `.menuAnchor(MenuAnchorType.PrimaryNotEditable)`; standalone `DropdownMenu` for overflow.
  For 2–4 short options prefer a `FilterChip` row — no extra tap.
- **Drawers/sheets/sliders:** `ModalNavigationDrawer` (side nav),
  `ModalBottomSheet(skipPartiallyExpanded = true)` for pin editors/filters. Slider rule:
  **preview in `onValueChange`, commit heavy work (persist / DSP) in
  `onValueChangeFinished`** — e.g. `valueRange = -12f..12f, steps = 23`. **Drawer gesture
  conflict: set `gesturesEnabled = false` on `ModalNavigationDrawer` when hosting a
  full-screen map or horizontal canvas**, or edge drags open the drawer instead of panning.
- **Orbs (voice/AI/status):** three-layer Canvas — pulse halo ring (infinite transition),
  radial-gradient glow, core sphere with off-center specular highlight. Drive idle breathing
  with `rememberInfiniteTransition`; smooth live mic RMS with `animateFloatAsState`
  (spring, damping 0.65) so nothing recomposes per frame. State colors via
  `animateColorAsState`: Teal = listening, Indigo = thinking, Amber = tool action,
  Crimson = error/muted.

## 2. Canvas, HUDs & audio/EQ (Pack 2)

- **Golden rule — `drawWithCache`:** never allocate `Path`, `Brush`, or `Stroke` inside
  `Canvas {}` on animated frames. Build geometry/shaders once in `drawWithCache` (rebuilds
  only on size/input change). Cache `TextMeasurer.measure(...)` there too.
  **Defer state reads:** pass lambdas like `headingProvider: () -> Float` so animated values
  trigger only the Draw phase, skipping Composition and Layout.
- **Compass tape:** compute the shortest angular delta before animating or the tape spins
  backward across North: `((to - from + 540f) % 360f) - 180f`. 120° visible field, ticks
  every 5° (major ticks every 15°), labels every 45° — N/E/S/W cardinals plus numeric
  labels at 45°/135°/225°/315° — fixed red lubber line at center.
- **Radar/cones:** `Brush.sweepGradient` for the sweep beam; note **Compose 0° = East, so
  subtract 90° for North-up** when drawing FOV wedges. Layer order: MapView → non-clickable
  Canvas HUD → status strip → pill FABs.
- **Telemetry:** `fontFeatureSettings = "tnum"` (tabular numerals) on live bearings,
  altitudes, dB meters, timers — changing digits must not jitter horizontally. Cap HUD
  strips at 36–40 dp, `RoundedCornerShape(50)`, ~0.82 alpha.
- **Map overlays:** layer Compose over a native `AndroidView` (MapLibre/Maps) in a `Box`;
  keep overlay containers `wrapContentSize()` so empty space passes pan/pinch/long-press to
  the map. **Never put `fillMaxSize().clickable(...)` on an overlay container** unless a
  modal sheet/dialog is open — it swallows every map gesture.
- **Waveforms:** fixed-length ring buffer / `FloatArray` of normalized RMS (0–1), mirrored
  rounded capsules in one Canvas pass. Throttle audio-thread RMS to **30–60 Hz
  (`sample(20)`)** before touching Compose state. Peak hold: separate array decaying
  0.94× per frame (DAW-style peak caps).
- **EQ canvas:** log-frequency grid (20 Hz–20 kHz), cubic Bezier response curve through
  sorted band points (midpoint control points), draggable 24 dp touch nodes with
  28 dp hit radius (`detectDragGestures`, hit-test nearest node on drag start). **Preview
  gain immediately during drag; commit DSP filter coefficients on release or throttled
  intervals.**
- **Rotary knobs:** use **vertical drag** (up = increase), not circular finger tracing —
  far more accurate on touchscreens. Double-tap resets, haptics on detents
  (`HapticFeedbackType.TextHandleMove`). Arc: 135° → 405° (270° sweep).
- **Node graphs:** world-space `pan`/`zoom` state (zoom clamped 0.45–2.5×),
  `drawScope.withTransform { translate; scale }` for edges, node composables positioned via
  `graphicsLayer` so panning stays 60–120 fps. Divide stroke width by zoom.
- **Night vision / 120 fps:** Red Night = pure black `#050000` + crimson `#FF3B30`
  (preserves scotopic dark adaptation on OLED). AGSL shaders (API 33+) via `RuntimeShader`
  wrapped in `drawWithCache`. Sensor safety: register in `callbackFlow` + `awaitClose` so
  compass/barometer wake-locks die when the HUD leaves composition. Stable collections:
  pass `FloatArray` or `@Immutable` holders so Compose skips unchanged siblings during
  60 Hz ticks. Visual node 7 dp, **hit radius 24–28 dp**.

## 3. Motion, gestures & AGSL (Pack 3)

- **Springs over tweens** for anything interruptible mid-flight. Damping ratios:
  **0.45 bouncy (FAB/orb), 0.75 snappy (cards), 1.00 no bounce (HUD/data)**.
  `Animatable` for imperative gesture/fling work (`snapTo` during drag, `animateTo` with
  `initialVelocity` on release).
- **Multi-property transitions:** one `updateTransition(state)` driving width + color +
  corner radius together, so they stay synchronized and inspectable in Animation Preview.
- **Staggered entrance:** 30–40 ms per item, **capped ~280 ms total**; animate via
  `graphicsLayer` (alpha + translationY) to avoid layout thrashing. Guard against replay
  bugs with a saved progress flag.
- **Hold-to-talk PTT:** build the gesture machine with `awaitEachGesture` + `pointerInput`
  (exact control over down / drag-to-cancel threshold / release). **Always handle pointer
  cancellation** — a call, notification shade, or system gesture cancels the coroutine, so
  clean up recording in `try`/`finally`.
- **Snap sheets:** `AnchoredDraggableState` with 3 stops (Collapsed / Peek / Full),
  `positionalThreshold = { d -> d * 0.45 }`, velocity threshold 125 dp, spring damping
  0.85, `exponentialDecay()` for flings. Needs `@OptIn(ExperimentalFoundationApi::class)`.
- **Nested scroll:** custom `NestedScrollConnection` (`onPreScroll`, return `Offset.Zero`
  to not consume) to hide floating bars / collapse headers from any child Lazy list.
- **AGSL RuntimeShader (API 33+, Android 13):** `RuntimeShader(agslCode)` → `ShaderBrush`
  inside `drawWithCache`; drive time with `withFrameNanos` (produceState clock);
  **always provide a lightweight gradient fallback for API < 33**. Uniforms used in the
  book's plasma orb: `iRes`, `iTime`, `iAmp` (mic amplitude expands glow radius).
- **Blur / frosted glass:** `Modifier.blur(radius)` is API 31+ (automatic no-op below).
  Frosted card = translucent tint scrim + 1 dp light border for WCAG legibility.
  **Overdraw rule: never blur inside every row of a LazyColumn** — blur one shared
  background layer. `BlurredEdgeTreatment.Rectangle` on full-bleed backgrounds so edges
  don't fade inward.
- **Haptics & accessibility:** `LocalHapticFeedback` — `LongPress` for PTT start / pin
  drops / knob detents. **Reduced motion: check
  `Settings.Global.ANIMATOR_DURATION_SCALE == 0f`** and swap springs/slides for instant
  crossfades. Pause `produceState` / sensors when `Lifecycle.State.STARTED` drops, or GPU
  shaders and infinite loops keep running in background.

## 4. Architecture, StateFlow & data (Pack 4)

- **UDF:** single immutable `StateFlow<UiState>` down from the ViewModel; intents up as
  plain lambdas. Sealed `UiState` (Loading / Ready / Error). `stateIn(viewModelScope,
  SharingStarted.WhileSubscribed(5_000), Loading)` — survives rotation, stops 5 s after
  backgrounding.
- **Collection:** **always `collectAsStateWithLifecycle()`** (lifecycle-runtime-compose) —
  `collectAsState()` leaves GPS/sensors/Room observers running while backgrounded.
  One-shot events (snackbar, nav): buffered `Channel<UiEffect>` + `LaunchedEffect`
  collecting it; never a `StateFlow` for events (replays on rotation).
- **Side-effects matrix** — never launch coroutines / touch listeners / mutate externals
  in a composable body (it re-runs constantly):

  | API | Use for |
  |---|---|
  | `LaunchedEffect(key)` | One-shot work, delayed splash/debounce, collecting a Flow; restarts on key change |
  | `DisposableEffect(key)` | Register/cleanup on enter/leave (`LifecycleEventObserver`, MapView, BroadcastReceiver) |
  | `rememberCoroutineScope()` | Manual triggers inside callbacks (drawer open, list scroll, snackbar) |
  | `produceState(init)` | Convert async/external callbacks into `State<T>` (frame clocks, async file load) |
  | `rememberUpdatedState` | Latest lambda/value inside a long-lived effect without restarting it |
- **State hoisting & process death:** hoist business state to the ViewModel; keep pure UI
  state (expanded flags, search drafts) in `rememberSaveable` with a custom `Saver`
  (`listSaver` / `MapCameraSaver`) so it survives rotation *and* process death.
- **Recomposition stability:** Compose skips a child only if **all** params are stable.
  `List<T>` is unstable unless strong-skipping mode is on — wrap in `@Immutable` holder
  classes or `ImmutableList`. Use `derivedStateOf` to convert high-frequency input
  (scroll offset) into low-frequency output (show/hide FAB) so the screen doesn't
  recompose every pixel. Avoid lambdas capturing unstable refs; prefer
  `onClick = viewModel::onRefresh`. Inspect with Layout Inspector's *Show Recomposition
  Counts*.
- **Room / FTS5:** SQLite/Room as single source of truth → identical behavior in airplane
  mode. **Always sanitize FTS5 input** — `-`, `*`, unbalanced quotes throw
  `SQLiteException`. Book's sanitizer: trim → split on whitespace → strip
  non-letter/digit/`_` → drop empties → join as `"term"*` (quoted prefix terms).
  Reactive search via `Flow<List<…>>` + `@Transaction @Upsert`.
- **SQLCipher / Keystore vaults:** never hardcode a passphrase; never call
  `fallbackToDestructiveMigration()` on user vaults. Generate a random 32-byte key once,
  wrap with AndroidKeyStore **AES-256-GCM**, store ciphertext in `noBackupFilesDir`,
  **zero the byte array after open**. Write explicit `Migration(1, 2)` objects. Lockdown:
  `android:allowBackup="false"` + `data_extraction_rules.xml` so Keystore-wrapped blobs
  never restore onto a new device without the hardware key.
- **Repositories & structured concurrency:** inject dispatchers so JVM tests can swap in
  `StandardTestDispatcher`. **Never swallow `CancellationException`** — always rethrow,
  or coroutines become zombies after navigation.
- **WorkManager:** for deferrable guaranteed work (map pack extraction, model indexing,
  media batch tagging) that must survive app exit. `enqueueUniqueWork(name,
  ExistingWorkPolicy.KEEP, req)`; observe in Compose via
  `getWorkInfosForUniqueWorkFlow(name).collectAsStateWithLifecycle()`.
- **Anti-patterns audit (top 5):** `GlobalScope.launch` → `viewModelScope`/WorkManager;
  `collectAsState()` → `collectAsStateWithLifecycle()`; swallowing cancellation → rethrow;
  unkeyed Lazy items → `key = { it.id }` + `contentType`; destructive migration → explicit
  `Migration` + instrumented migration test.

## 5. Testing, ADB QA & release (Pack 5)

- **Four-stage gate:** (1) JVM unit (domain/VM), (2) Compose UI (semantics + DB),
  (3) device ADB (real hardware), (4) signed R8 + 16 KB + ship.
- **Compose UI tests:** `createComposeRule()`, test through the **semantics tree**
  (`onNodeWithTag`, `onNodeWithText`) not view IDs. Tag key controls with
  `Modifier.testTag("…")`. Control animated frames deterministically with
  `composeRule.mainClock`.
- **Coroutine/ViewModel tests:** `runTest` + `StandardTestDispatcher` + a
  `MainDispatcherRule` (`Dispatchers.setMain` / `resetMain`); step virtual time with
  `advanceUntilIdle()`. **Never `Thread.sleep()` in tests.**
- **DB migration & restart proofs:** in-memory tests miss real SQLite locks and Keystore
  survival. Two-phase instrumented test separated by `adb shell am force-stop`: phase 1
  writes a 32-hex sentinel + writer PID into the SQLCipher DB; phase 2 reopens in a fresh
  process and asserts a *different* PID + intact sentinel.
- **Deep-link QA hooks:** read-only debug deep links (`myapp://verify/<tab>?night=1`)
  to jump straight to any screen/theme via ADB for repeatable screenshot audits. Never
  expose destructive mutations through them.
- **ADB essentials (always `-s <SERIAL>` with multiple devices):** `adb devices -l`,
  `getprop ro.product.cpu.abi`, `install -r -t`, `am force-stop <pkg>` + `pidof` to verify
  dead, `logcat -d *:E | grep -E "FATAL|UnsatisfiedLinkError|SQLite"`, `logcat -c`,
  `exec-out screencap -p > shot.png`, `am start -W -a android.intent.action.VIEW -d <url>`.
- **Frame jitter:** `dumpsys gfxinfo <pkg> reset` → interact 10 s → `dumpsys gfxinfo` and
  read Total / Janky frames, 95th/99th percentile.
- **16 KB alignment (Android 15+ / Play requirement):** `zipalign -c -P 16 -v 4 app-release.apk`
  must verify. In AGP 8.5+ keep `packaging { jniLibs { useLegacyPackaging = false } }` so
  uncompressed `.so` files align directly on 16 KB boundaries.
- **R8:** release `isMinifyEnabled = true`, `isShrinkResources = true`,
  `proguard-android-optimize.txt` + `proguard-rules.pro`. **Test the minified APK on real
  hardware** — reflection, JSON serialization, and JNI callbacks are the top three things
  R8 strips. Keep rules: `-keepattributes Signature, InnerClasses, EnclosingMethod`,
  `-keepclassmembers class * { native <methods>; }`.
- **Flavors (Free vs Pro):** scope billing/ad SDKs to `freeImplementation`
  (`com.android.billingclient:billing-ktx:7.1.1` in the example) so the Pro flavor compiles
  with zero billing classes, zero paywall UI, cleaner privacy surface. Dimension
  `"edition"`, Pro gets `applicationIdSuffix = ".pro"`.
- **Signing/security:** `apksigner verify --verbose --print-certs` (v2/v3 schemes + SHA-256
  digest). `android:usesCleartextTraffic="false"`. Keep proprietary blobs (GMS, Play
  Billing, Crashlytics) in a non-FOSS flavor; pin deterministic Gradle/JDK versions.
- **Pre-ship release gate (6 points):** JVM suite 0 failures/0 skipped; instrumented +
  migration green; force-stop restart (new PID + intact vault); R8 release smoke on a
  physical phone (zero ClassNotFound/JNI crash); `zipalign -c -P 16` verifies; clean
  `logcat *:E` after a full screen tour.

## 6. Material 3 theming & adaptive (Pack 6)

- **Surface ladder (dark):** depth via five tonal steps, not black shadows —
  Lowest `#0B0E11`, Low `#14191F`, Default `#1B222B`, High `#242E3A`, Highest `#2F3B4A`.
  Canvas = Lowest, cards = Default, dialogs/sheets = High, active menus/chips = Highest.
  Always pair each container with its matching `on*` token.
- **Multi-mode themes:** single `AppThemeMode` enum (System / Dark / Tactical /
  NightVisionRed) drives one `SovereignTheme`. Dynamic color is API 31+ only
  (`dynamicDarkColorScheme`/`dynamicLightColorScheme`); below that fall back to a static
  palette. Red Night = `#050000` bg + `#FF3B30` primary. Zero hardcoded hex in screens.
- **Custom semantic tokens:** M3 has no success/warning/hudGlow roles — expose via
  `staticCompositionLocalOf` (zero recomposition overhead when unchanged) with an accessor
  on `MaterialTheme` (e.g. `MaterialTheme.extColors`).
- **Typography:** max two font families — geometric sans for UI/display, monospace for
  telemetry/coordinates/frequencies/dB/hashes. Monospace telemetry style: 13 sp, Medium,
  `fontFeatureSettings = "tnum"`.
- **Shapes:** concentric radius math — inner radius = outer radius − padding (e.g. 20 dp
  outer card + 8 dp padding → 12 dp inner) so corners curve in parallel instead of
  pinching. 1 dp hairline borders.
- **Spacing:** snap padding/gaps/icon sizes to a 4 dp / 8 dp grid (`xs 4, sm 8, md 16,
  lg 24, xl 32`). **48 dp × 48 dp touch floor** — never shrink interactive controls below
  it; use `Modifier.minimumInteractiveComponentSize()` on custom clickables.
- **Adaptive navigation:** `NavigationSuiteScaffold` (material3-adaptive-navigation-suite)
  auto-switches Bar → Rail → Drawer by width. `WindowSizeClass` breakpoints: Compact
  < 600 dp (phones), Medium 600–839 dp (foldables/small tablets), Expanded ≥ 840 dp
  (tablets/DeX).
- **List-detail:** `NavigableListDetailPaneScaffold` instead of manual `if (isTablet)` —
  phones push detail onto the back stack, expanded screens show list + detail side by side.
- **Edge-to-edge:** `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` with
  `SystemBarStyle.dark/light(Color.Transparent)`; sync bar icon contrast when toggling
  dark/night-vision in-app. `displayCutoutPadding()` for landscape camera notches.
- **Audit:** contrast ≥ 4.5:1 normal text, ≥ 3.0:1 large/icons; `@Preview(fontScale = 1.5f)`
  with `maxLines` + ellipsis (zero clipped labels); RTL via `padding(start = …)` and
  `Icons.AutoMirrored` — zero hardcoded left/right; `@PreviewScreenSizes` +
  `@PreviewLightDark` to verify phone/foldable/dark in one click.

## 7. AI, voice & hardware quick-peek (Pack 7 — diagrams + exact names)

- **On-device LLM:** llama.cpp JNI + GGUF weights on disk; tokens stream via `callbackFlow`
  into chat bubbles; warm KV-cache; Stop button cancels mid-generation.
- **Voice/PTT pipeline:** hold-to-talk orb → `AudioRecord` 16 kHz PCM + RMS → VAD silence
  cut → Whisper/STT → response → `TextToSpeech` with AudioFocus ducking.
- **Sensors/GNSS:** `SensorManager` `TYPE_ROTATION_VECTOR` (tilt-compensated 0–360°
  heading) + `TYPE_PRESSURE` (hPa, storm/falling alert); raw GNSS via `LocationManager`,
  **zero Google Play Services dependency**; `callbackFlow` + `awaitClose` to kill sensors
  when minimized.
- **CameraX:** `PreviewView` inside `AndroidView` + `ImageAnalysis` background frame stream
  for QR/OCR; HUD overlay = scan reticle + torch toggle + tap-to-focus ring.
- **BLE mesh:** `BluetoothLeScanner` / Wi-Fi Direct peer radar with RSSI signal rings
  (−62 dBm / −78 dBm examples), offline sync queue; privacy filter blocks
  `PRIVATE_VAULT` content.
- **Keystore vault:** AndroidKeyStore TEE/StrongBox AES-GCM wrapping a 32-byte key,
  SQLCipher vault in `noBackupFilesDir`, key zeroed after open, `BiometricPrompt` unlock.
- **Media3:** ExoPlayer + `MediaSessionService` + persistent mini-player dock above bottom
  tabs; lock-screen transport mirrors play/pause/skip; seek scrubber + AudioEffect EQ.
- **Quick lookup (when you picture X → call it Y):** native launch logo → SplashScreen API
  (`installSplashScreen`); slide-up thumb panel → `ModalBottomSheet` / `AnchoredDraggable`;
  glowing voice orb → Canvas `VoiceStatusOrb` / AGSL `RuntimeShader` orb; shimmer blocks →
  Shimmer Skeleton (`rememberInfiniteTransition`); expanding card → `OutlinedCard` +
  `animateContentSize()`; compass strip → `CompassTapeHud` + `shortestAngleDelta`;
  read-only selector → `ExposedDropdownMenuBox (PrimaryNotEditable)`; shrinking top bar →
  `LargeTopAppBar` + `exitUntilCollapsedScrollBehavior`; red night screen →
  `RedNightColorScheme (#050000 + #FF3B30)`; work surviving app exit → WorkManager
  (`enqueueUniqueWork`).

## 8. Wireframe & archetype galleries (Packs 8–9)

- **Pack 8 — 18 wireframes in 6 groups:** Navigation & Chrome (NavigationBar / Rail /
  LargeTopAppBar); Overlays/Sheets/Drawers (ModalNavigationDrawer, ModalBottomSheet,
  AlertDialog); Buttons & FABs (Filled/Tonal/Outlined tiers, FAB/ExtendedFAB,
  SegmentedButtonRow); Inputs/Pickers/Selection (ExposedDropdownMenuBox, FilterChip /
  InputChip, Slider/RangeSlider); Containers/Lists/Cards (OutlinedCard, ListItem,
  SwipeToDismissBox); Feedback/Loading/FX (Snackbar + Undo, Shimmer Skeleton,
  VoiceStatusOrb).
- **Pack 9 — 12 full-screen blueprints in 4 groups:** Entry & Flow (Splash Handoff,
  Title Hero, Onboarding Pager via `HorizontalPager` + dots); Core Hubs (Adaptive KPI
  Dashboard, Searchable Vault List, Grouped Settings Hub); Live & Spatial (Map + Tactical
  HUD, CameraX Scanner, Node Graph); AI/Voice/Media Studios (AI Streaming Chat, Audio/EQ
  Deck, Media Player). Each blueprint names its exact Compose stack, e.g. AI Chat =
  `LazyColumn` + PTT Orb; EQ Deck = EQ Canvas + RotaryKnobs; Map HUD = MapView +
  Telemetry + FABs.

## 9. Master index & prompt templates (Pack 10)

- A–Z directory of exact API/widget names across all ten packs (widgets, HUDs, shaders,
  data, hardware, QA) — the "call-it-by-name" lookup. Includes: `AnchoredDraggable`
  (3-stop sheet), `collectAsStateWithLifecycle`, `drawWithCache`, `FTS5` /
  `sanitizeFts5Query`, `InteractiveEqCanvas`, `llama.cpp` JNI + GGUF, `Media3` ExoPlayer,
  `RotaryKnob`, `RuntimeShader` (AGSL), `WorkManager`, `zipalign -c -P 16`,
  `ZoomableNodeCanvas`, `AndroidKeyStore` AES-GCM, `awaitEachGesture`, `CameraX`
  `PreviewView`, `CompassTapeHud`, `DisposableEffect`, `enableEdgeToEdge()`,
  `RedNightColorScheme`, `VoiceStatusOrb`.
- Three copy-paste spec prompt templates (A: screen blueprint, B: HUD/studio deck, C:
  standard QA/release gate) — drop into a chat or work order, swap bracketed names from
  the A–Z sections, and a coding agent builds the layout on the first pass. The templates
  name: `Adaptive LargeTopAppBar`, `LazyVerticalGrid`, `SwipeToDismissBox`, shimmer,
  `collectAsStateWithLifecycle()`, `ModalBottomSheet`, `ExtendedFloatingActionButton`,
  `CompassTapeHud`, `InteractiveEqCanvas`, `VoiceStatusOrb`, `awaitEachGesture`, haptics
  (`HapticFeedbackType.LongPress`), `createComposeRule` UI tests, `zipalign -P 16`,
  two-phase JVM + device tests, `logcat -d *:E` proof, SQLCipher.

## Gotchas & corrections to common assumptions

1. **Modifier order is load-bearing:** `padding(outer) → background → padding(inner) →
   clickable → clip` — order decides margin vs padding and whether ripples clip cleanly
   to rounded corners. Wrong order = ripples bleeding outside the card.
2. **`collectAsState()` is a background battery leak**, not a harmless default — sensors/GPS
   keep running when the app is stopped. Always `collectAsStateWithLifecycle()`.
3. **Animated state read in `graphicsLayer`/`Canvas` skips Composition and Layout entirely**
   — the single biggest 60–120 fps win in the book; reading it in the composable body
   recomposes per frame.
4. **AGSL is API 33+ only and needs a fallback** — the book never presents a shader without
   the `Build.VERSION.SDK_INT < TIRAMISU` gradient fallback next to it.
5. **`delay(2000)` splash timers are an anti-pattern** — splash must be gated on real
   readiness state; the book is explicit that fake Compose timers are wrong.
6. **FTS5 `MATCH` is not safe with raw user text** — punctuation crashes it; sanitize
   first (the book's one-liner is in §4).
7. **SQLCipher migration is not optional** — `fallbackToDestructiveMigration()` silently
   wipes user vaults on a schema bump; explicit `Migration` + instrumented test is the
   only safe path.
8. **`Thread.sleep()` never belongs in tests** — `runTest` + `StandardTestDispatcher` +
   `advanceUntilIdle()` is the book's rule, and `Dispatchers.Main` must be swapped via a
   JUnit rule.
9. **16 KB page alignment is a ship-blocker on Android 15+**, not an optimization —
   `zipalign -c -P 16` verification is in the release gate, and AGP 8.5+ needs
   `useLegacyPackaging = false` for uncompressed `.so` alignment.
10. **In-memory DB tests prove nothing about vault survival** — only the two-phase
    force-stop test (sentinel + PID change) proves Keystore + SQLCipher survive a cold
    restart.
11. **A rotary knob should use vertical drag, not circular tracing** — counter-intuitive,
    but the book is firm: circular tracing is inaccurate on touchscreens.
12. **`List<T>` is unstable in Compose** — passing a plain list as a param defeats skipping
    unless strong-skipping mode is on or it's wrapped in an `@Immutable` holder.
13. **Blur is a shared-layer operation, not a per-row modifier** — blurring every
    LazyColumn row is an overdraw disaster; blur one background layer.
14. **Draw with `drawWithCache`, animate with `graphicsLayer`** — allocating in
    `Canvas {}` per frame is the book's #1 Canvas performance trap.
15. **Don't trust `material-icons-extended` in release** — R8 can strip it; individual
    vector XMLs are the safe import.

## Version / API floors stated in the handbook

- SplashScreen API: Android 12+ (API 31+). `Modifier.blur`: API 31+. Dynamic color: API 31+.
- AGSL `RuntimeShader`: API 33+ (Android 13), fallback required below.
- Shared element transitions (`SharedTransitionLayout`): Compose 1.7+.
- 16 KB native alignment: Android 15+ / Google Play requirement; AGP 8.5+ flag.
- `AnchoredDraggable`: `@OptIn(ExperimentalFoundationApi::class)`.
  `ExposedDropdownMenuBox`: `@OptIn(ExperimentalMaterial3Api::class)`.
- Billing client in flavor example: `com.android.billingclient:billing-ktx:7.1.1`.
- WindowSizeClass: Compact < 600 dp, Medium 600–839 dp, Expanded ≥ 840 dp.
- No overall Compose/BOM version is printed anywhere in the set.
