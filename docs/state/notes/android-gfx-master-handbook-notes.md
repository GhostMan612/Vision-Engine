# Android Graphics & Motion Master Handbook — Cheat-Sheet Notes (all 10 packs)

**Source (10-pack):** `~/workspace/user/files/android_graphics_complete_masterbook_17_vmh9.pdf`
(21 pages, A4, PDF 1.4, 1,875,047 bytes, Producer pypdf, **no Title/Author/date/version
metadata at all**).
**Source (4-pack):** `~/workspace/user/files/android_gfx_master_handbook_1_x5sh.pdf`
(9 pages, A4, PDF 1.4, 785,299 bytes). PDF metadata title:
"Android Graphics & Motion: Filament, Lottie & Compose Canvas Master Handbook (4-Pack)",
Author: Gemini, Producer: pypdf. Subject: "Google Filament .filamat, Lottie/DotLottie,
Jetpack Compose Canvas & AGSL".
**Absorbed:** 2026-12-04 (4-pack). **Expanded to 10 packs:** 2026-12-05.
**Date/version:** **none printed** anywhere in either file. Era anchors from content only:
AGSL `RuntimeShader` API 33+ (Android 13, Aug 2022), `dotlottie-android` v2, Filament
`1.x.y` (no minor pinned), `lottie-compose` (no version pinned), JankStats
`metrics-performance:1.0.0-beta01` (stale — stable **1.0.0** released 8 Oct 2025, see
§4.5). Content is current to roughly the 2024–2025 era; the APIs it teaches are not
thereby wrong, but the version pins are illustrative, not current recommendations —
verify Filament / lottie-compose / dotlottie-android versions against current releases
before adding the deps.
**How to use:** handbook content first, then a `→ Glenn` line where it touches his actual code.
"Call it by name" = the exact term/call to use in code and in prompts to coding agents.
**PDF order quirk (10-pack):** Pack 10 (capstone) is printed FIRST (pp. 1–3), then
Packs 1–3 — which are the original 4-pack pages reproduced verbatim, footers still
reading "Pack 1 of 4" / "Pack 2 of 4" / "Pack 3 of 4" — then the six new packs
4–9. The notes below follow pack number, not file order.
**Layout note:** extraction is mostly clean (`pdftotext -layout`, 980 lines). Worst spots:
the Pack 10 decoder table splits across pp. 1–2 (15 rows recovered in full), the gallery
captions interleave across the two columns on p. 1, and a few identifiers break across
lines (`setParameter("pul se"`, `matc` split from its flags, Pack 4's
`INPUT_HANDLING_DURATIOTouch/scroll` and `COMMAND_ISSUE_DURATIO N`). All code below is the
rejoined, cross-checked form.

## Changelog — 4-pack → 10-pack (2026-12-05)

| Pack | Status | What changed |
|---|---|---|
| 1 Filament & .filamat | **Unchanged** | Same pages, same code, same caveats (§1). |
| 2 Lottie & DotLottie | **Unchanged** | Same pages, same code, same caveats (§2). |
| 3 Compose Canvas & AGSL | **Unchanged** | Same pages, same code; §3.5 (PR #18) still holds (§3). |
| 4 JankStats & FrameMetrics | **NEW** | First JankStats/FrameMetrics coverage in ANY set — closes the known "no in-app frame measurement" gap. |
| 5 Compose Layer & RenderEffect | **NEW** | Lambda `graphicsLayer`, `drawWithCache`, API 31+ `RenderEffect` blur, `rememberGraphicsLayer`, `clipToBounds`. Closes 4-pack Gap 2 (no blur API). |
| 6 Filament glTF, IBL & Picking | **NEW** | `AssetLoader`/`ResourceLoader`, `releaseSourceData()`, Choreographer loop, `View.pick()` Y-flip, `DynamicResolutionOptions`, destroy order. |
| 7 Compose Motion & Shared Elements | **NEW** | Springs vs tweens, `SharedTransitionLayout`, `sharedElement` vs `sharedBounds`, `Animatable` fling, reduce-motion. |
| 8 Surfaces, Vulkan & GLES | **NEW** | `SurfaceView` vs `TextureView`, `AndroidExternalSurface`, Vulkan vs GLES 3.0, 16 KB ELF gate, `HardwareBuffer`. |
| 9 GPU Profiling & Screenshot QA | **NEW** | `dumpsys gfxinfo`, overdraw audit, AGI, Paparazzi/Roborazzi, Macrobenchmark `FrameTimingMetric`. Closes 4-pack Gap 3 (no measurement). |
| 10 Master Index & Gallery | **Revised** | 13-row decoder → **15 rows** (but 7 of the 4-pack rows were DROPPED — see §10.5); Top 8 → **Top 10** Golden Rules; 4 blueprints (Lottie loses its panel); 3 Muse prompts rewritten. |

**Verified 4-pack facts that still hold (re-checked 2026-12-05, LexiForge main
`269d193`):** PR #18 (commit `d35c313`), NOT PR #13, did the `drawWithCache` work;
`onRmsChanged` is still an empty no-op (`AndroidVoiceEngines.kt:132`); zero AGSL /
`RuntimeShader` / `ShaderBrush` hits repo-wide; zero Filament/Lottie hits; zero
`rememberTextMeasurer` / `drawText` hits; node cards are still per-node composables
(`StudioNodeCard`, `offset { IntOffset… }`, `key(node.id)`). The graphics audit's
G1-1, G1-2, G1-3 and T2 (NEITHER) all still stand — see §10.6.

---

## Pack map

| Pack | Title | What's inside | Status |
|---|---|---|---|
| 1 | Google Filament & .filamat PBR Materials on Android | Offline `.mat` → `matc` → `.filamat` + `cmgen` IBL pipeline, custom PBR shaders/uniforms, `Engine`/`Scene`/`View`/`ModelViewer`/`MaterialInstance`, Compose `AndroidView(TextureView)` host + teardown, version-lock rule | Unchanged |
| 2 | Lottie & DotLottie (.lottie / .json) in Jetpack Compose | Compressed `.lottie` ZIP bundles vs raw `.json`, `rememberLottieComposition` + `LottieClipSpec`, `lottie-compose` vs `dotlottie-android` (ThorVG), `KeyPath` Material 3 recoloring, lambda scrubbing, `RenderMode` | Unchanged |
| 3 | Jetpack Compose Canvas, DrawScope & AGSL Shaders | Zero-recomposition draw pipeline, `drawWithCache`, `Path.rewind()`, `Brush`, `withTransform`, `drawText`, `CompositingStrategy.Offscreen` blend masks, Android 13+ AGSL `RuntimeShader` + `ShaderBrush` | Unchanged |
| 4 | In-App Frame Measurement: Jetpack JankStats & FrameMetrics | `JankStats.createAndTrack`, `PerformanceMetricsState` route/scroll tagging, `FrameDataApi31` CPU/GPU/overrun, `Window.OnFrameMetricsAvailableListener` on a dedicated `HandlerThread`, `jankHeuristicMultiplier`, VSYNC budgets | **NEW** |
| 5 | Compose Graphics Performance: graphicsLayer, drawWithCache & Blur | Lambda `graphicsLayer` / `offset` (Draw/Layout only), `PulsingHudBadge` pattern, `Modifier.blur()` + `BlurEffect` API 31+ with fallback, `rememberGraphicsLayer()`, `clipToBounds()` vs rounded-clip cost | **NEW** |
| 6 | Filament Advanced: glTF 2.0, IBL Lighting, Shadows & Touch Picking | `AssetLoader`/`ResourceLoader` + `releaseSourceData()`, `cmgen` KTX IBL, Choreographer frame loop, `View.pick()` Y-flip, `DynamicResolutionOptions`, `LightManager` shadow cap, strict reverse-order destroy | **NEW** |
| 7 | Compose Motion, Shared Element Transitions & Spring Physics | Springs vs fixed-duration tweens, `SharedTransitionLayout`, `sharedElement` vs `sharedBounds`, `Animatable` gesture fling, `updateTransition` / `AnimatedContent`, `rememberInfiniteTransition`, reduce-motion | **NEW** |
| 8 | Android Hardware Surfaces: SurfaceView, TextureView & Vulkan | `SurfaceView` (HWC overlay) vs `TextureView` (+1 frame), `AndroidExternalSurface` (Compose 1.7+), Vulkan vs GLES 3.0 + fallback, 16 KB ELF gate, `HardwareBuffer`, one-EGL-context-per-thread rule | **NEW** |
| 9 | GPU Profiling, Overdraw Audits, Screenshot Tests & CI | 4-layer verification pipeline, `dumpsys gfxinfo` p50/p90/p95/p99, `debug.hwui.overdraw`, AGI, Paparazzi/Roborazzi JVM screenshot tests, Macrobenchmark `FrameTimingMetric`, Release-only profiling rule | **NEW** |
| 10 | Master Index & Visual Gallery (capstone) | 4 blueprints, 15-row bug decoder, 3 copy-ready Muse prompt templates, Top 10 Golden Rules, 10-pack master index | **Revised** |

---

## Pack 1 — Google Filament & .filamat PBR Materials

### 1.1 Filament asset & .filamat build pipeline

Filament never compiles raw shader text on the phone by default. You pre-compile `.mat`
files with `matc` into binary `.filamat` packages (or bake HDR skies with `cmgen`) for
instant zero-stutter mobile startup.

```
1. Source Assets          2. Offline Tools          3. App Assets           4. Android GPU
   orb.mat (PBR)            matc (SPIR-V/GLSL)        orb.filamat             ModelViewer / View
   model.glb + .hdr         cmgen (KTX IBL)           sky_ibl.ktx + .glb      60fps GLES / Vulkan
```

Figure 1 (verbatim rule): "Compile `.mat` materials with `matc` matching your EXACT
Filament SDK version; load `.filamat` from Android assets into a `ByteBuffer`."

→ **Glenn — LexiForge only, and only as an alternative:** this is the 3D-orb path.
The Voice Orb today is a Compose Canvas / AGSL orb (see §3.4 and the Compose handbook
Pack 3). Filament would replace it with a real PBR 3D orb — heavier (native `.so`s,
`.filamat` + `.glb` + `.ktx` assets, version-locked binaries) for a visual gain the
current orb does not need. Do not adopt Filament for the orb unless a 3D look is an
explicit product decision. No other repo needs a 3D renderer.

### 1.2 Custom .mat material & matc compilation

```glsl
// orb.mat -- Physically Based (PBR) glowing material with runtime uniforms
material {
  name : VoiceOrb, shadingModel : lit,
  parameters : [
    { type : float3, name : baseColor },
    { type : float, name : pulse }
  ]
}
fragment {
  void material(inout MaterialInputs m) {
    prepareMaterial(m);
    m.baseColor.rgb = materialParams.baseColor;
    m.roughness = 0.25; m.metallic = 0.85;
    m.emissive = float4(materialParams.baseColor * materialParams.pulse, 1.0);
  }
}
```

```bash
# Compile for Android mobile (OpenGL ES + Vulkan) using matching matc:
matc --platform=mobile --api=opengl --api=vulkan \
     -o app/src/main/assets/orb.filamat orb.mat
```

**Shading models:** `lit` for full PBR reflections, `unlit` for flat UI/glows (cheapest
GPU cost), `cloth` / `subsurface` for fabric and skin.

**Gradle dependencies:** `filament-android` + `filament-utils-android` (for `ModelViewer`
& `KTX1Loader`) + `gltfio-android` — all at the **exact same version**. No version is
pinned in the handbook (only `com.google.android.filament:filament-android:1.x.y` in
the version-lock box) — pin from the current Filament release before adding.

→ **Glenn — LexiForge (Filament orb, if ever):** the `pulse` uniform is the mic-RMS
hook — `setParameter("pulse", amp)` per frame (§1.3). The `emissive =
baseColor * pulse` line is the whole glow effect: no Canvas halo, no AGSL ring, the
glow lives in the material. Note the `roughness = 0.25; metallic = 0.85` values are
example tuning for a glossy orb, not measured values for any of Glenn's assets.

### 1.3 Core Filament runtime objects (Android)

| Filament class | What it owns & how you use it |
|---|---|
| `Engine` / `Renderer` | Owns the GPU context; drives frame rendering inside `Choreographer.FrameCallback` |
| `Scene` / `View` | `Scene` holds entities & lights; `View` connects a `Scene` + `Camera` to a viewport |
| `ModelViewer` | High-level Android helper wrapping `SurfaceView` / `TextureView` + glTF/GLB loading + touch orbit |
| `MaterialInstance` | Mutable copy of a loaded `.filamat`; update uniforms live via `setParameter("pulse", amp)` |

→ **Glenn — LexiForge (Filament orb, if ever):** `ModelViewer` is the shortcut —
it owns the `Choreographer` loop, the `SurfaceView`/`TextureView`, and glTF loading,
so a first Filament integration should start there, not hand-rolled
`Engine`/`Renderer`/`beginFrame()` plumbing. `MaterialInstance.setParameter` is the
per-frame mic-RMS entry point; everything else is setup/teardown.

### 1.4 Loading .filamat & hosting in Jetpack Compose

```kotlin
// 1. Load pre-compiled .filamat from assets into a direct ByteBuffer
val bytes = context.assets.open("orb.filamat").use { it.readBytes() }
val buffer = ByteBuffer.allocateDirect(bytes.size).apply { put(bytes); rewind() }
val mat = Material.Builder().payload(buffer, buffer.remaining()).build(engine)
val instance = mat.createInstance().apply { setParameter("pulse", 0.75f) }

// 2. Host in Compose via AndroidView (TextureView supports rounded corners/alpha)
AndroidView(factory = { ctx -> TextureView(ctx).also { viewer.attach(it) } })
DisposableEffect(Unit) {
    onDispose { engine.destroyMaterialInstance(instance);
  engine.destroyMaterial(mat) }
}
```

**Filament Version-Lock Rule (Avoid Instant Native Crash!) — verbatim:** "A `.filamat`
binary MUST be compiled with the exact same Filament release version as your Android
Gradle dependency (`com.google.android.filament:filament-android:1.x.y`). Version
mismatches fail to load at runtime. Always call `engine.destroy*()` in reverse order
on teardown."

**Call-it-by-name — Filament & .filamat vocab:**
- **`.filamat` Package:** pre-compiled binary shader bundle produced by `matc`.
- **`MaterialInstance`:** per-object uniform state (`setParameter`) sharing 1 compiled shader.
- **glTF / GLB:** standard 3D mesh + PBR material + animation format loaded via `gltfio`.
- **IBL (`IndirectLight`):** environment reflection & ambient lighting baked via `cmgen`.
- **TextureView vs SurfaceView:** use `TextureView` inside Compose if you need rounded
  clips/alpha.
- **Choreographer Loop:** syncs `renderer.beginFrame()` cleanly to Android's VSYNC clock.

**Caveats — read before copying:** (a) the `DisposableEffect` snippet destroys only
the material instance and the material — it never destroys the `Engine`, `Renderer`,
`Scene`, `View`, or the `ModelViewer`/surface itself, even though Prompt 3 (§10.3)
says "destroys all Filament resources cleanly in `DisposableEffect`". Treat the
snippet as the material half of teardown, not the complete teardown. (b) No IBL
loading code is printed anywhere — `sky_ibl.ktx` appears only in the pipeline diagram
and the decoder ("Missing `IndirectLight` (IBL `.ktx` via `cmgen`)"); `KTX1Loader`
is named in §1.2 but never shown in a code block. (c) The `.filamat` must live in
`assets/` (`app/src/main/assets/orb.filamat`); `matc` output goes there, not `res/raw/`.

→ **Glenn — LexiForge (Filament orb, if ever):** `TextureView`, not `SurfaceView`,
is the Compose-correct host — it is the only one that respects rounded corners and
alpha, which the orb card (`RoundedCornerShape(16.dp)` in `MindMapStudioScreen`-style
cards) needs. The version-lock rule is the real cost of this pack: every Filament
Gradle bump must be paired with a `matc` rebuild of every `.filamat`, or the app
crashes on launch. That is a CI job (rebuild assets on dep bump), not a manual step.

---

## Pack 2 — Lottie & DotLottie (.lottie / .json) in Jetpack Compose

### 2.1 How .lottie bundles & Compose playback work

A `.lottie` (DotLottie) file is a ZIP archive containing compressed animation JSON,
embedded images/fonts, themes, and optional state machines — typically **70–85% smaller
than raw `.json`** and natively supported by both `lottie-compose` and
`dotlottie-android`.

```
1. Motion Author           2. .lottie Archive        3. Compose State          4. Vector Render
   After Effects /           manifest.json            rememberLottieComp        LottieAnimation /
   LottieFiles Studio        animations/ + themes/    progress: () -> Float    DotLottie (ThorVG)
```

Figure 1 (verbatim rule): "Drop `.lottie` files into `res/raw/` or `assets/`; parse once
off the main thread, then drive frames with a lambda progress reader."

→ **Glenn — LexiForge first, Tagger second (different API — see §5):** the 70–85%
figure is an unsourced marketing-style range — treat as directional ("much smaller"),
not a measured saving for any of Glenn's assets. The real rule is the format choice:
ship `.lottie`, never raw `.json`, for anything bundled in the APK. Candidate uses in
LexiForge: a loading-pulse animation for lexicon download/splash, an onboarding
animation, a mic-listening state animation — all places currently done with Canvas
halos or static UI.

### 2.2 Core Compose playback, clipping & looping

```kotlin
// lottie-compose (com.airbnb.android:lottie-compose)
@Composable
fun LoadingPulse(isPlaying: Boolean) {
  val comp by rememberLottieComposition(
    LottieCompositionSpec.RawRes(R.raw.voice_pulse) // .lottie or .json
  )
  val progress by animateLottieCompositionAsState(
    composition = comp,
    isPlaying = isPlaying,
    iterations = LottieConstants.IterateForever,
    clipSpec = LottieClipSpec.Progress(0.15f, 0.85f) // loop a sub-segment
  )
  LottieAnimation(
    composition = comp,
    progress = { progress }, // lambda avoids recomposing parent every frame!
    modifier = Modifier.size(140.dp)
  )
}
```

**`lottie-compose` vs `dotlottie-android`:**
- Use Airbnb `lottie-compose` for standard Android UI, dynamic keypath recoloring, and
  Compose-native scrubbing.
- Use `dotlottie-android` (ThorVG) when you need DotLottie v2 state machines & themes.

**RenderMode & asset placement:** keep `RenderMode.AUTOMATIC` (hardware GPU
accelerated) by default. Switch to `RenderMode.SOFTWARE` only if a file uses
unsupported masks/mattes that clip incorrectly. Store local files in `res/raw/` or
`assets/`.

→ **Glenn — LexiForge:** `LottieClipSpec.Progress(0.15f, 0.85f)` is the loop-a-subsegment
trick — a single authored animation can loop just its "active" middle (e.g. skip an
intro/outro) without re-authoring the file. `RenderMode.SOFTWARE` is the escape hatch
for the one-GPU-clips-wrong case (retained decoder row 8, §10.7); do not default to it — it costs
the hardware path. The `progress = { progress }` lambda is the same zero-recomposition
rule as Pack 3's `onDrawBehind` lambdas: read animated values in Draw, never in
Composition.

### 2.3 Key Lottie & DotLottie Compose APIs

| API / Composable | Role & best-practice usage |
|---|---|
| `rememberLottieComposition` | Parses `.lottie` / `.json` asynchronously off the main thread and caches it in memory |
| `animateLottieCompositionAsState` | Drives declarative playback (`isPlaying`, `speed`, `iterations`, `clipSpec`) |
| `rememberLottieAnimatable` | Imperative coroutine controller (`anim.animate(...)`, `anim.snapTo(0.5f)`) for button clicks |
| `LottieDynamicProperties` | Overrides layer colors, stroke widths, or opacity at runtime to match Material 3 themes |
| `DotLottieAnimation` | Official LottieFiles Compose wrapper supporting `.lottie` themes, multi-animations & state machines |

→ **Glenn — LexiForge:** `rememberLottieAnimatable` + `snapTo(0.5f)` is the
button-press / tap-feedback controller (imperative, coroutine-driven); `animateLottie-
CompositionAsState` is the declarative loop driver. Pick by who owns the timing: a
state (`isPlaying`) → the `AsState` API; a tap → the `Animatable`.

### 2.4 Dynamic theme recoloring & live scrubbing

```kotlin
// 1. Recolor any vector fill dynamically to match MaterialTheme.colorScheme
val accentArgb = MaterialTheme.colorScheme.primary.toArgb()
val dynamicProps = rememberLottieDynamicProperties(
  rememberLottieDynamicProperty(
    property = LottieProperty.COLOR_FILTER,
    value = BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
      accentArgb, BlendModeCompat.SRC_ATOP
    ),
    keyPath = arrayOf("**", "OrbFill", "**") // wildcard "**" matches any nesting
  )
)

// 2. Scrub from audio amplitude, gesture drag, or scroll offset (0f..1f)
LottieAnimation(
  composition = comp,
  progress = { uiState.audioLevel.coerceIn(0f, 1f) },
  dynamicProperties = dynamicProps
)
```

**Performance Rule — Defer Progress Reads & Avoid Heavy Blurs (verbatim):** "Always
pass `progress = { progress }` as a lambda so Compose skips the Composition phase and
jumps straight to Draw at 60/120fps. Ask motion designers to avoid Gaussian blurs, huge
4K embedded PNGs, and deeply nested alpha mattes — those force expensive offscreen
bitmap allocations on budget Android GPUs."

**Call-it-by-name — Lottie & DotLottie vocab:**
- **`.lottie` (DotLottie):** compressed ZIP container bundling JSON, images, themes &
  state machines.
- **`LottieClipSpec`:** constrains playback to a frame, marker name, or `0f..1f`
  progress range.
- **DotLottie State Machine:** built-in trigger/transition graph (idle → hover → active)
  inside a `.lottie`.
- **`KeyPath`:** string path (e.g. `"**"`, `"Fill 1"`) targeting a specific layer for
  live property overrides.
- **Scrubbing:** binding progress directly to scroll, drag, or audio RMS instead of a timer.
- **ThorVG:** lightweight C++ vector engine powering `dotlottie-android`
  hardware/software rendering.

→ **Glenn — LexiForge strongest:** the scrubbing pattern is the Lottie twin of the
Voice Orb's mic-RMS drive — `progress = { uiState.audioLevel.coerceIn(0f, 1f) }`
binds a Lottie orb/pulse animation straight to audio level with zero recomposition,
exactly as the Canvas orb reads `levelProvider()` inside `onDrawBehind` (§3.2).
`KeyPath("**", "OrbFill", "**")` + `LottieProperty.COLOR_FILTER` is how a single
authored animation follows `MaterialTheme.colorScheme.primary` instead of shipping
one file per theme. The blur/4K-PNG/matte warning matters on the Moto G: a designer
handing over a 4K-embedded-PNG Lottie will jank on exactly the budget GPU Glenn tests
on. **Caveat:** Template B (§10.3) prints `R.raw.voice_orb.lottie` — that is not a
valid resource reference. The file is `res/raw/voice_orb.lottie`; the reference is
`R.raw.voice_orb`. Do not copy the Template B form literally.

---

## Pack 3 — Jetpack Compose Canvas, DrawScope & AGSL Shaders

### 3.1 Compose draw pipeline & zero-allocation caching

`Canvas(modifier)` is just a thin wrapper around `Spacer(modifier.drawBehind { ... })`.
For smooth 60/120fps graphics, allocate heavy objects (`Path`, `Brush`,
`RuntimeShader`) inside `drawWithCache` so they rebuild only when the widget's size
changes.

```
1. Animated State          2. drawWithCache            3. DrawScope              4. Skia GPU
   State<Float> /            Build Path & Brush         onDrawBehind { }          RenderNode / AGSL
   InfiniteTransition        Once per Size              Read State Here!          Zero Recomposition
```

Figure 1 (verbatim rule): "Reading animated state inside `onDrawBehind` /
`onDrawWithContent` skips Composition & Layout completely."

→ **Glenn — LexiForge first:** this is the theoretical basis of PR #18 (see §3.5).
The pipeline is State → `drawWithCache` (build once per size) → `DrawScope`
(read animated state here) → Skia GPU. Anything read inside `onDrawBehind` costs a
Draw pass only; anything read in the composable body costs Composition + Layout.
The "Canvas = Spacer + drawBehind" line is essentially accurate as an implementation
description — treat it as a mental model, not an API to rely on.

### 3.2 Cached gradient gauge & live waveform pattern

```kotlin
@Composable
fun RadialMeter(levelProvider: () -> Float, modifier: Modifier = Modifier) {
  Box(modifier.size(160.dp).drawWithCache {
    val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
    val brush = Brush.sweepGradient(listOf(Color(0xFF0891B2), Color(0xFF6D28D9)))
    onDrawBehind {
      val sweep = 270f * levelProvider().coerceIn(0f, 1f)
      drawArc(Color(0x226D28D9), startAngle = 135f, sweepAngle = 270f,
              useCenter = false, style = stroke)
      drawArc(brush, startAngle = 135f, sweepAngle = sweep,
              useCenter = false, style = stroke)
    }
  })
}
```

**Three draw modifiers:** use `drawBehind` for backgrounds, `drawWithContent` when you
need to draw over children (call `drawContent()` first), and `drawWithCache` whenever
creating `Path`, `Brush`, or shaders.

**BlendModes & offscreen layers:** to punch transparent holes (`BlendMode.Clear`) or
mask glows cleanly, wrap the composable with
`Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }`.

→ **Glenn — LexiForge first:** `RadialMeter` is the copy-ready shape for the Voice
Orb's mic-level ring and for the Flow Engine metronome / syllable-grid level meters
— 270° sweep from 135°, `StrokeCap.Round`, `Brush.sweepGradient` cached once,
`levelProvider()` lambda read inside `onDrawBehind`. The `0x22`-alpha track arc
(`Color(0x226D28D9)`) is the dim background ring under the live arc. **Vision-Engine
second:** the same gauge shape works for any audio/progress meter in the viewer.
`BlendMode.Clear` + `CompositingStrategy.Offscreen` is the fix for the classic
"Clear draws black" bug (decoder row 10, §10.2) — without the offscreen layer there is
no destination alpha to clear into, so the hole renders black.

### 3.3 Essential DrawScope & graphics primitives

| Compose graphics API | What it draws & pro tip |
|---|---|
| `drawPath` / `Path.rewind()` | Custom curves, waveforms, sparklines; reuse 1 `Path` via `rewind()` per frame |
| `Brush.sweepGradient` | Hardware-accelerated fills & strokes; cache inside `drawWithCache` to avoid GC churn |
| `withTransform { ... }` | Combines `translate`, `rotate`, `scale`, and `clipPath` cleanly in one save/restore block |
| `rememberTextMeasurer()` | Measures & draws crisp Compose typography inside Canvas via `drawText()` |
| `RuntimeShader` / `ShaderBrush` | Runs custom AGSL GPU fragment shaders (ripples, metaballs, glow) on Android 13+ (API 33+) |

→ **Glenn — LexiForge Mind Map first:** two primitives from this table are direct
upgrades to code that already exists (see §3.5):
- **`withTransform { translate; scale }`** — the Mind Map currently computes
  `screenPosition(node)` by hand for every node/edge and does pan/zoom arithmetic
  inline (`pan = centroid - (centroid - pan) * (nextScale / scale) + drag`). A
  `withTransform { translate(pan.x, pan.y); scale(scale, scale) }` block around the
  edge/path drawing would hold the transform in one save/restore instead of baking
  it into every coordinate.
- **`rememberTextMeasurer()` + `drawText()`** — the Mind Map and Root Map render
  labels as node composables (`StudioNodeCard`) positioned with `offset { IntOffset…
  }`. For static, non-interactive labels (root names, edge-type tags, axis labels),
  `drawText()` inside the Canvas is cheaper than a composable per label — no Layout
  pass, no per-node recomposition on pan/zoom. Interactive/expanding nodes stay as
  composables; labels that never handle input can move into the Canvas.
- **`Path.rewind()`** — reuse one `Path` for dynamic plots (waveforms, live-drag
  edges) instead of `Path()` per frame; `rewind()` clears vertices while keeping the
  internal arrays allocated (zero GC).

### 3.4 Custom GPU effects with AGSL RuntimeShader (API 33+)

```kotlin
// AGSL (Android Graphics Shading Language) -- runs on Skia GPU
private const val GLOW_AGSL = """
  uniform float2 resolution; uniform float time;
  half4 main(float2 fragCoord) {
    float2 uv = (fragCoord - 0.5 * resolution) / min(resolution.x, resolution.y);
    float ring = 0.04 / abs(length(uv) - (0.32 + 0.04 * sin(time * 3.0)));
    return half4(half3(0.43, 0.16, 0.85) * ring, 1.0);
  }
"""
// Guard with Build.VERSION.SDK_INT >= 33 (fall back to radialGradient on older APIs)
Modifier.drawWithCache {
  val shader = RuntimeShader(GLOW_AGSL).apply {
    setFloatUniform("resolution", size.width, size.height)
  }
  val brush = ShaderBrush(shader)
  onDrawBehind { shader.setFloatUniform("time", timeProvider()); drawRect(brush)
}
}
```

**Zero-Allocation Draw Rule — Keep 120fps Butter-Smooth! (verbatim):** "Never call
`Path()`, `Brush.radialGradient()`, or `Paint()` directly inside `Canvas { ... }` or
`onDrawBehind { ... }` — that allocates garbage every frame. Cache them in
`drawWithCache` or `remember`, pass animated values as lambdas (`() -> Float`), and
call `path.rewind()` for dynamic audio or sensor plots."

**Call-it-by-name — Compose Canvas & AGSL vocab:**
- **`DrawScope`:** density-aware 2D drawing receiver (`dp.toPx()`, `size`, `center`).
- **`drawWithCache`:** caches `Path` / `Brush` / shaders across frames until size changes.
- **AGSL (`RuntimeShader`):** Skia's fragment shader language for per-pixel GPU
  effects (API 33+).
- **`ShaderBrush`:** bridges an Android `RuntimeShader` into any Compose `drawRect` /
  `drawPath`.
- **`CompositingStrategy.Offscreen`:** renders to a temp buffer so `BlendMode` masks
  composite cleanly.
- **`Path.rewind()`:** clears vertices while keeping internal arrays allocated for
  zero-GC plots.

→ **Glenn — LexiForge Voice Orb first:** `GLOW_AGSL` is a copy-ready pulsing-ring
shader — `half4 main(float2 fragCoord)`, a ring at radius `0.32 + 0.04 * sin(time *
3.0)`, purple `half3(0.43, 0.16, 0.85)`. This is the AGSL alternative to the Canvas
halo the orb uses today, and the direct complement to the Compose handbook's plasma
orb (Pack 3, uniforms `iRes`/`iTime`/`iAmp`): this handbook's version drives `time`
with a `timeProvider()` lambda read inside `onDrawBehind`, while the Compose
handbook drives it with a `withFrameNanos` produceState clock — both valid, both
stay in the Draw phase. The guard is non-negotiable: `Build.VERSION.SDK_INT >= 33`,
with the cached `Brush.radialGradient` fallback below API 33. Note the
`resolution` uniform is set once inside `drawWithCache` — that is correct because
the cache rebuilds when `size` changes. **Moto G note:** the orb's minimum API
matters here — if LexiForge's `minSdk` is below 33, the fallback path is load-bearing,
not decorative.

### 3.5 What PR #18 already did vs what this handbook adds (LexiForge)

**Correction to the task brief:** the brief said "PR #13 already did drawWithCache +
lifecycle-aware collection + memoized layout". That is the wrong PR number. Verified
against the local clone (`sovereign-lexiforge-docs/verify-clone`, HEAD `883e42a`):
the work is **PR #18, commit `d35c313` — "Compose perf: drawWithCache,
lifecycle-aware collection, memoized layout (M12, M13, m40, m41, m46)"**.
PR #13 was **D — the Settings apply fix** (M5, m14: `configureAi()` on tier-chip click;
mirror `isGenerating` around `handleUtterance`). The 4 Dec audit's track-E report
predates PR #18 and correctly said at the time that "No `drawWithCache` exists in any
of the three Canvas sites read" — PR #18 is what closed that gap.

What PR #18 did (in `MindMapStudioScreen.kt`, verified in the clone):
- Edge `Path`s + `Stroke` built once in `drawWithCache`, rebuilt only when an input
  they read (nodes, edges, scale, pan, live drag) changes; `Stroke(3f)` hoisted to
  `remember`.
- `val state by vm.uiState.collectAsStateWithLifecycle()` — lifecycle-aware collection.
- Node cards positioned with `offset { IntOffset… }` + `onSizeChanged` width memo,
  `rememberUpdatedState(node)`, `key(node.id)` — the memoized layout.
- Dot-grid backdrop drawn from the same cache.

What this handbook adds on top of PR #18 (not yet in the code):
1. **`Path.rewind()` for the live-drag path.** PR #18 builds a fresh `Path()` per edge
   inside `drawWithCache` — fine, because the cache rebuilds only when inputs change.
   `rewind()` matters for the *per-frame* case PR #18 does not cover: a path rebuilt
   every frame during an active drag, or a waveform/sparkline. If a future live-drag
   edge or audio waveform allocates `Path()` per frame, switch it to one reused
   `Path` + `rewind()`.
2. **`withTransform` for pan/zoom.** PR #18 bakes `scale`/`pan` into every
   `screenPosition()` call and the dot-grid loop. `withTransform { translate(pan.x,
   pan.y); scale(scale, scale) }` would hold the transform once; node-card offsets
   would still need manual math (they are composables, outside the Canvas), but the
   edge/dot-grid drawing would simplify.
3. **`rememberTextMeasurer()` + `drawText()` for static labels.** Node cards stay
   composables (they expand, handle taps, speak, delete). But any label that is
   text-only — root names on the Root Map, edge-type tags — can move into the Canvas
   via `drawText()` and stop paying a Layout pass per label per pan/zoom frame.
4. **AGSL glow for the Voice Orb** (§3.4) — the orb is the one Canvas site PR #18
   did not touch (it covered the Mind Map). The `GLOW_AGSL` ring + `ShaderBrush` +
   radial-gradient fallback is the orb upgrade.
5. **`BlendMode.Clear` + `CompositingStrategy.Offscreen`** — not used anywhere in
   LexiForge today; the fix if an orb glow mask ever renders black instead of
   transparent.

→ **Glenn — LexiForge:** PR #18 already implements this pack's headline rule. Do not
re-do it; the remaining work is items 1–5 above, smallest first: `drawText()` labels,
then `withTransform`, then the orb AGSL glow. Filament (§1) and Lottie (§2) are new
capabilities, not completions of PR #18.

---

## Pack 4 — In-App Frame Measurement: Jetpack JankStats & FrameMetrics **[NEW]**

### 4.1 How JankStats & FrameMetrics capture real user jank

Perfetto and Macrobenchmark measure lab runs; Jetpack JankStats (built on
`Window.OnFrameMetricsAvailableListener`) measures every rendered frame in live
sessions and attaches your UI-state tags so you know which screen or scroll dropped
frames.

```
1. UI State              2. OS Pipeline              3. JankStats              4. Telemetry
   MetricsState           FrameMetrics               OnFrameListener           Ring / Logcat
   Screen + Scroll        CPU + GPU ns               isJank + Overrun          p95 / p99 Audit
```

Figure 1 (verbatim rule): "Tag active UI states via `PerformanceMetricsState`;
JankStats pairs every frame's `FrameMetrics` with your live tags."

→ **Glenn — LexiForge first, every Android repo second:** this is the first
in-app frame-measurement source in ANY set — the perf-profiling notes said flatly
"JankStats/FrameMetrics are NOT covered". The graphics audit's G1-1 (Mind Map
`drawWithCache` invalidating per gesture frame) was argued from code reading, never
measured. Pack 4 is how you measure it: tag the Mind Map route and the Root Map
route, drag/pan/zoom on the Moto G, read the p95. Do not "fix" G1-1 on theory alone.

### 4.2 Wiring Jetpack JankStats + Compose PerformanceMetricsState

```kotlin
// build.gradle.kts: implementation("androidx.metrics:metrics-performance:1.0.0")
// (book prints 1.0.0-beta01 — STALE, see §4.5; stable 1.0.0 released 8 Oct 2025)
// In MainActivity.onCreate():
val metricsHolder =
    PerformanceMetricsState.getHolderForHierarchy(window.decorView)
val jankStats = JankStats.createAndTrack(window) { frameData ->
    if (frameData.isJank) {
        val overrunMs = (frameData as?
            FrameDataApi31)?.frameDurationOverrunNanos?.div(1e6) ?: 0.0
        val cpuMs = frameData.frameDurationUiNanos / 1e6
        val states = frameData.states.joinToString { "${it.key}=${it.value}" }
        // Push into lock-free ring or background logger — NEVER allocate heavy
        // objects on UI!
        JankTelemetry.record(cpuMs, overrunMs, states)
    }
}
// In Compose: tag active route or scroll state:
// DisposableEffect(route) { metricsHolder.state?.putState("Screen", route);
//   onDispose { ... } }
```

**`FrameDataApi31` gives exact overrun & GPU time:** on Android 12+ (API 31+,
including the Moto G 2025), cast `frameData` to `FrameDataApi31` for
`frameDurationOverrunNanos` (how many ms past the VSYNC deadline) and
`frameDurationCpuNanos` vs total GPU duration.

**Pause JankStats in `onPause()` to avoid noise:** toggle
`jankStats.isTrackingEnabled = true` in `onResume()` and `false` in `onPause()`
so background transitions don't pollute your jank metrics.

→ **Glenn — LexiForge:** `frameDurationOverrunNanos` is the number the G1-1
argument needs — "how many ms past VSYNC" per gesture frame on the Mind Map.
The `JankTelemetry.record(...)` sink is yours to write: a bounded lock-free ring
buffer for p95/p99 reporting (Pack 10 Prompt 1 spells out the same shape). The
`putState("Screen", route)` tag is what turns "the app janks" into "the Mind Map
janks while dragging". `isTrackingEnabled` toggling is not optional garnish —
without it, every background transition lands in the same bucket as real jank.

### 4.3 FrameMetrics breakdown & JankStats API reference

| Metric / Class | What it measures | How to diagnose |
|---|---|---|
| `INPUT_HANDLING_DURATION` | Touch/scroll dispatch on Main thread | High → heavy gesture math or sync DB call in click |
| `LAYOUT_MEASURE_DURATION` | Compose measure/layout pass | High → deep nested layouts or unstable `LazyColumn` keys |
| `DRAW_DURATION` | Recording display lists / Canvas draw | High → uncached `Path` / `Brush` (use `drawWithCache`) |
| `SYNC_DURATION` | Uploading bitmaps/textures to RenderThread | High → decoding huge bitmaps without `inSampleSize` |
| `COMMAND_ISSUE_DURATION` | RenderThread sending GL/Vulkan to GPU | High → excessive overdraw or complex AGSL shaders |
| `GPU_DURATION` (API 31+) | Actual GPU shader & raster time | High → large blur `RenderEffect` or heavy Filament PBR |
| `TOTAL_DURATION` | End-to-end VSYNC-to-swap time | Compare vs refresh budget (16.6 ms @ 60 Hz, 8.3 ms @ 120 Hz) |

### 4.4 Direct `Window.FrameMetrics` listener for granular CPU vs GPU buckets (API 24+)

```kotlin
window.addOnFrameMetricsAvailableListener({ _, metrics, droppedCount ->
    val totalMs = metrics.getMetric(FrameMetrics.TOTAL_DURATION) / 1e6
    val drawMs = metrics.getMetric(FrameMetrics.DRAW_DURATION) / 1e6
    val syncMs = metrics.getMetric(FrameMetrics.SYNC_DURATION) / 1e6
    val gpuMs = if (Build.VERSION.SDK_INT >= 31)
        metrics.getMetric(FrameMetrics.GPU_DURATION) / 1e6 else -1.0
    if (totalMs > 16.6) JankTelemetry.recordBuckets(totalMs, drawMs, syncMs,
        gpuMs, droppedCount)
}, metricsHandler) // Dedicated HandlerThread — NEVER pass Main Looper!
```

**Always run the FrameMetrics listener on a dedicated `HandlerThread`:**
`OnFrameMetricsAvailableListener` fires on every single rendered frame (60–120
times/sec). Passing a background `HandlerThread` ensures logging, percentile
histograms, and disk flushes never cause the very jank you're trying to measure.

**Call-it-by-name — JankStats & FrameMetrics vocab:**
- **`JankStats`:** Jetpack library tracking live per-frame jank paired with UI state tags.
- **`PerformanceMetricsState`:** key-value tag holder attaching screen/scroll context to each frame.
- **`FrameMetrics`:** Android API 24+ per-stage frame timing breakdown (Input → Draw → GPU).
- **Overrun nanos:** exact nanoseconds a frame missed its VSYNC deadline (API 31+).
- **`jankHeuristicMultiplier`:** JankStats threshold multiplier (default 2.0x; set 1.0x for strict 60/120 FPS).
- **VSYNC budget:** 16.67 ms at 60 Hz, 11.11 ms at 90 Hz, 8.33 ms at 120 Hz.

→ **Glenn — LexiForge:** the bucket table is the diagnostic map for every
graphics finding so far: G1-1 (Mind Map gesture frames) should show up in
`LAYOUT_MEASURE_DURATION` (per-node composables re-laying out) and/or
`DRAW_DURATION` (cache rebuild per frame); a future AGSL orb glow that is too
heavy shows up in `GPU_DURATION` / `COMMAND_ISSUE_DURATION`; a Lottie with 4K
PNGs shows up in `SYNC_DURATION`. The default 2.0x heuristic means JankStats
only flags frames over ~33 ms at 60 Hz — set `jankHeuristicMultiplier = 1.0f`
if you want strict 16.6 ms accounting. **Note the bucket that matters most for
the Moto G:** the book's 16.6 ms threshold is the 60 Hz budget; the Moto G 2025
panel is 120 Hz, so the real budget there is 8.3 ms — a frame that "passes" at
16.6 ms still drops on a 120 Hz panel.

### 4.5 Corrections — Pack 4

1. **The version pin is stale.** The book prints
   `implementation("androidx.metrics:metrics-performance:1.0.0-beta01")`. Stable
   **`1.0.0`** was released **8 Oct 2025** (verified against the Android
   developer docs, 2026-12-05). Use `1.0.0`.
2. **Zero hits in every repo** (verified 2026-12-05): no `JankStats`,
   `FrameMetrics`, `PerformanceMetricsState`, or `androidx.metrics` dependency in
   LexiForge, Vision-Engine, IndiOSINT, Pathfinder, or Tagger. Pack 4 is entirely
   new work everywhere — nothing to reconcile against, only to add.
3. **The `DisposableEffect(route)` snippet is elided** (`onDispose { ... }`) —
   the tag-removal half is yours to write (`removeState("Screen")` on dispose,
   or the tag leaks into the next route's frames).

---

## Pack 5 — Compose Graphics Performance: graphicsLayer, drawWithCache & Blur **[NEW]**

### 5.1 Skipping Composition & Layout during 60/120 FPS animations

Compose runs three phases: Composition → Layout → Draw. Reading animated
`State<Float>` inside a composable body triggers all three phases every frame;
reading it inside a lambda `graphicsLayer { }` or `drawBehind { }` runs Draw only.

```
1. State Change           2. Skip Comp                3. Skip Layout             4. Fast Draw
   scroll / anim           Lambda Read                 graphicsLayer              drawWithCache
   60–120 Hz Tick          Zero Recompose              GPU Transform              Cached Path/AGSL
```

Figure 1 (verbatim rule): "Lambda modifiers (`graphicsLayer { }`, `offset { }`,
`drawWithCache`) bypass Composition and Layout completely."

→ **Glenn — LexiForge first:** this is the fix shape for G1-1 and G1-3 in one
pack. G1-1's Mind Map cache reads live gesture state (`scale`, `pan`, live drag)
inside `drawWithCache`, so the cache rebuilds per gesture frame; Pack 5's rule
says animated values belong in a lambda `graphicsLayer { }` (Draw only) or
`offset { }` (Layout only), never in a cache-building block. G1-3's Root Map
labels are per-node composables positioned with `offset { IntOffset… }` — the
lambda-`offset` form is already the cheap half; the expensive half is that each
label is still a composable paying a Layout pass per pan/zoom frame, which is
what `drawText()` (§3.3) removes.

### 5.2 Zero-recomposition animation & cached Canvas Path/Shader

```kotlin
@Composable
fun PulsingHudBadge(progress: () -> Float) {
    Box(
        Modifier
            .graphicsLayer {
                val p = progress()                // Read inside Draw phase ONLY!
                scaleX = 1f + 0.08f * p; scaleY = 1f + 0.08f * p
                alpha = 0.7f + 0.3f * p
            }
            .drawWithCache {
                val ringBrush = Brush.sweepGradient(listOf(Color(0xFF6D28D9),
                    Color(0xFF0891B2)))
                val ringPath = Path().apply { addOval(Rect(Offset.Zero, size)) }
                onDrawBehind { drawPath(ringPath, brush = ringBrush, style =
                    Stroke(6f)) }
            }
    )
}
```

**`drawWithCache` prevents per-frame GC allocations:** creating a `Path()`,
`Brush`, or `RuntimeShader` inside `Canvas { }` allocates garbage 60–120 times
per second. Move all geometry/brush setup into `drawWithCache { ...
onDrawBehind { } }` — it only re-runs when size changes.

**`CompositingStrategy.Offscreen` for BlendModes:** blend modes like
`BlendMode.Clear` or `SrcIn` punch holes into the window unless isolated in an
offscreen layer. Use `graphicsLayer { compositingStrategy =
CompositingStrategy.Offscreen }` sparingly (extra GPU memory).

→ **Glenn — LexiForge Voice Orb first:** `PulsingHudBadge` is the Canvas-side
shape for the orb's mic-level ring once the RMS signal exists (m42) — the
`progress()` lambda read inside `graphicsLayer` is exactly where `onRmsChanged`
would feed in, and the `Brush.sweepGradient` ring cached in `drawWithCache` is
the same pattern as `RadialMeter` (§3.2). The `scaleX = 1f + 0.08f * p` pulse
is the cheapest possible "breathing" animation: GPU transform only, zero
recomposition. **Vision-Engine second:** the same badge shape works for any
progress/level meter in the viewer. **Tagger (Flutter):** discipline only — the
Dart equivalent is caching `Paint`/`Gradient` in the `CustomPainter` and
`shouldRepaint => false` (the Tagger notes §7/§10 already cover it).

### 5.3 Compose graphics modifiers & performance impact

| Modifier / API | Phases triggered | Best practice / gotcha |
|---|---|---|
| `graphicsLayer { ... }` | Draw only (GPU matrix) | Always prefer lambda form over `graphicsLayer(alpha = ...)` |
| `offset { IntOffset(...) }` | Layout only (no comp) | Use lambda offset for drag/scroll; never `offset(x.dp)` |
| `drawWithCache { ... }` | Draw only (cached) | Allocate `Path`, `Brush`, `TextMeasurer` results here |
| `Modifier.blur()` (API 31+) | GPU `RenderEffect` | Expensive on large areas! Keep blur radius small (<16dp) & static |
| `rememberGraphicsLayer()` | Captures composable | Renders any Compose tree into a reusable GPU layer or `ImageBitmap` |
| `Modifier.clipToBounds()` | GPU scissor clip | Cheaper than arbitrary rounded-corner `clip(RoundedCornerShape)` |

### 5.4 API 31+ hardware RenderEffect blur with safe fallback

```kotlin
Modifier.graphicsLayer {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        renderEffect = BlurEffect(radiusX = 12f, radiusY = 12f, edgeTreatment =
            TileMode.Clamp)
    } else {
        alpha = 0.92f // Clean translucent scrim fallback on Android 10/11 (zero crash)
    }
}
```

**Avoid animated `Modifier.blur()` over full-screen scrolling lists:**
re-blurring a full-screen 1080p/1440p surface every frame spikes `GPU_DURATION`
above 16 ms on mid-range Adreno/Mali GPUs (like Moto G 2025). Blur static
backgrounds once or use translucent dark scrims over live scrolling content.

**Call-it-by-name — Compose Layer & RenderEffect vocab:**
- **Lambda modifier:** a modifier reading `State` inside Layout/Draw to skip Recomposition.
- **`drawWithCache`:** Compose modifier caching `Path`s, `Brush`es, and shaders across frames.
- **`RenderEffect`:** Android 12+ hardware-accelerated GPU blur/color-filter pipeline.
- **`CompositingStrategy`:** controls whether a `graphicsLayer` allocates an offscreen GPU buffer.
- **`rememberGraphicsLayer`:** Compose 1.7+ API capturing composables into a GPU-backed layer.
- **Scissor clip:** fast rectangular GPU clip via `clipToBounds()` vs expensive path clips.

→ **Glenn — LexiForge:** this pack closes 4-pack Gap 2 (no `RenderEffect`, no
blur API). The blur rule matters for the orb card and any frosted-glass UI:
static blur once, never animated over a scrolling list — and the fallback is a
translucent scrim, not a crash, below API 31. `clipToBounds()` is the cheap
clip to prefer over `clip(RoundedCornerShape)` anywhere a rectangular clip
suffices. **Moto G note:** the book says "mid-range Adreno/Mali GPUs (like Moto
G 2025)" — the Dimensity 6300 is Mali-G57 MC2, so the "blur spikes
`GPU_DURATION` above 16 ms" warning is aimed squarely at Glenn's test phone.
**Zero hits verified:** no `RenderEffect`, `BlurEffect`, `graphicsLayer`, or
`rememberGraphicsLayer` anywhere in LexiForge main `269d193` — Pack 5 is entirely
new work there.

---

## Pack 6 — Filament Advanced: glTF 2.0, IBL Lighting, Shadows & Touch Picking **[NEW]**

### 6.1 Filament 3D scene & Choreographer frame loop

Filament separates `Engine` (GPU context), `Scene` (renderables + lights),
`AssetLoader` (glTF/GLB), and `SwapChain` (Android Surface). Drive rendering from
Android's `Choreographer` so frames lock cleanly to VSYNC.

```
1. AssetLoader              2. Scene Graph              3. Choreographer           4. View.pick()
   .glb + KTX IBL           Entities + Sun              beginFrame()               Touch X,Y -> ID
   Load Off-Main            TransformMgr                VSYNC Lock                 3D Selection
```

Figure 1 (verbatim rule): "Load GLB and KTX IBL assets off-main, render inside
`Choreographer.FrameCallback`, and pick 3D entities via `View.pick()`."

### 6.2 Loading a glTF/GLB asset + KTX IBL & running the Filament render loop

```kotlin
// 1. Load GLB binary from assets/ into Filament Scene:
val glbBuf = readAssetByteBuffer(context, "models/rover.glb")
val asset = assetLoader.createAsset(glbBuf)!!
resourceLoader.loadResources(asset)
asset.releaseSourceData()                        // Free raw CPU buffer immediately!
scene.addEntities(asset.entities)

// 2. Drive rendering on Choreographer VSYNC:
val frameCallback = object : Choreographer.FrameCallback {
    override fun doFrame(frameTimeNanos: Long) {
        choreographer.postFrameCallback(this)
        if (renderer.beginFrame(swapChain, frameTimeNanos)) {
            renderer.render(view); renderer.endFrame()
        }
    }
}
```

**Always call `asset.releaseSourceData()` after `loadResources()`:** once
Filament uploads vertex buffers and textures to the GPU, keeping the raw CPU
`ByteBuffer` alive doubles RAM usage. Calling `releaseSourceData()` frees it
immediately.

**Pre-bake IBL & skybox with `cmgen` at build time:** use Filament's CLI tool
`cmgen --format=ktx` during asset prep to bake HDRI skyboxes into tiny
mipmapped `.ktx` files — giving realistic metallic reflections at almost zero
runtime GPU cost.

### 6.3 Filament production APIs & mobile GPU budgets

| Component / Tool | Role | Mobile best practice |
|---|---|---|
| `AssetLoader` / `ResourceLoader` | Parses `.glb` / `.gltf` & uploads GPU buffers | Prefer single-file binary `.glb` with KTX2/Basis textures |
| `KTX1Loader` | Loads pre-baked `cmgen` IBL & skybox | Essential for PBR metals (without IBL, metals render pitch black!) |
| `View.pick(x, y)` | GPU ID-buffer touch picking on 3D mesh | Flip Y coordinate (`height - touchY`) for OpenGL/Filament origin! |
| `DynamicResolutionOptions` | Auto-scales render resolution to hold 60 FPS | Set `enabled = true; minScale = 0.6f` on budget Adreno/Mali GPUs |
| `LightManager` | Directional sun + shadow map cascades | Cap directional shadow map at 1024px on mid-range phones |
| `Engine.destroy()` | Tears down native EGL/Vulkan resources | Destroy SwapChain, View, Scene, Assets BEFORE `engine.destroy()`! |

### 6.4 3D touch picking with correct Y-axis flip

```kotlin
// Convert Android top-left touch (x, y) to Filament bottom-left viewport coordinates:
val pickY = surfaceView.height - touchEvent.y.toInt()
view.pick(touchEvent.x.toInt(), pickY, mainHandler) { result ->
    if (result.renderable != 0) {
        val pickedName = asset.getName(result.renderable)
        onEntitySelected(pickedName)
    }
}
```

**Destroy Filament entities & assets before destroying the Engine:** Filament is
backed by native C++ GPU handles. Destroying `Engine` while an active `SwapChain`
or `FilamentAsset` still exists triggers native abort/ASAN errors. Always tear
down in strict reverse order inside `onDestroy()`.

**Call-it-by-name — Filament glTF, IBL & Picking vocab:**
- **IBL:** image-based lighting using pre-baked environment cubemaps for PBR reflections.
- **`cmgen`:** Filament build-time CLI baking HDR panoramas into fast KTX cubemaps.
- **`View.pick()`:** async GPU picking query returning the exact 3D Entity ID under a finger tap.
- **Dynamic Resolution:** Filament feature scaling render resolution smoothly to hold target FPS.
- **`SwapChain`:** native GPU presentation surface bound to Android's `SurfaceView`/`TextureView`.
- **`releaseSourceData()`:** frees CPU-side GLB parse buffers after GPU upload completes.

→ **Glenn — LexiForge only, and only if T2 ever flips:** T2 still says NEITHER
Filament nor Lottie — verified 2026-12-05, zero Filament hits repo-wide, and both
blockers from the audit still stand (the orb has no mic-RMS signal for
`setParameter("pulse", v)` to read, and Filament has no 16 KB proof path — though
Pack 8 + decoder row 15 now give the 16 KB gate, so one of the two T2 legs has a
shape and the other does not). Pack 6 is the production half of Pack 1: if the 3D
orb ever becomes a product decision, this is the load/pick/teardown half, and the
two rules that matter most are `releaseSourceData()` (RAM doubles without it)
and the Y-flip on `View.pick()` (taps miss without it). **Caveat carried from
the 4-pack:** 4-pack caveat 4 (no IBL loading code) is only *partially* closed —
`KTX1Loader` is named in the table above, but the `IndirectLight` construction
call is still never shown in a code block. A Filament integration still needs
that call from the Filament docs, not from this handbook. **No other repo needs
any of this pack.**

---

## Pack 7 — Compose Motion, Shared Element Transitions & Spring Physics **[NEW]**

### 7.1 Why springs beat fixed-duration tweens for touch UI

Duration-based `tween(300)` animations snap awkwardly when a user interrupts
them mid-flight. `spring()` preserves current velocity seamlessly across
interruptions, matching real physical momentum.

```
1. Gesture                   2. Physics                   3. Shared UI              4. A11y Scale
   VelocityTracker           spring(d, s)                 SharedTransLay            Reduce Motion
   px/sec Momentum           Interruptible                Hero Morph                OS Respect
```

Figure 1 (verbatim rule): "Feed gesture velocity into physics springs and
`SharedTransitionLayout` while respecting OS reduced-motion settings."

### 7.2 Shared element transition between list card & detail screen (Compose 1.7+)

```kotlin
SharedTransitionLayout {
    AnimatedContent(targetState = selectedId, label = "detail") { id ->
        if (id == null) {
            ItemGrid(onSelect = { selectedId = it }, modifier =
                Modifier.sharedElement(
                    rememberSharedContentState(key = "card-$id"),
                    animatedVisibilityScope = this@AnimatedContent
                ))
        } else {
            ItemDetail(id = id, modifier = Modifier.sharedElement(
                rememberSharedContentState(key = "card-$id"),
                animatedVisibilityScope = this@AnimatedContent
            ))
        }
    }
}
```

**`sharedElement` vs `sharedBounds`:** use `sharedElement()` for matching
media/icons that scale directly (photos, album covers). Use `sharedBounds()` for
containers whose inner layout changes (card → full-screen sheet).

**Respect accessibility reduce-motion:** Android's
`Settings.Global.ANIMATOR_DURATION_SCALE == 0f` disables decorative motion for
motion-sensitive users. Compose's `Animatable` respects it automatically — avoid
bypassing it with manual frame loops!

→ **Glenn — LexiForge first:** `sharedElement` is the card→detail morph for
the Dossier / word-detail flow — one shared key (`"card-$id"`) across the list
and the detail screen, no manual hero animation. **`sharedBounds` is the one
for the Mind Map node cards** — a node card that expands into a full-screen
sheet changes its inner layout, which is exactly the `sharedBounds` case.
**Caveats, both verified against the printed code:** (a) the book's snippet as
printed uses `key = "card-$itemId"` in the `ItemGrid` branch, but the lambda
parameter there is `id`, not `itemId` — `itemId` is undefined in that scope.
The rejoined form above fixes it to `"card-$id"`. Do not copy the printed form.
(b) "Compose's `Animatable` respects it automatically" is **unverified** — do
not rely on it without a device check; the safe pattern is to read
`ANIMATOR_DURATION_SCALE` yourself and skip decorative motion when it is `0f`.
(c) Zero `sharedElement` / `sharedBounds` / `SharedTransitionLayout` hits in
LexiForge main `269d193` — but `spring()` IS already used
(`EtymologyMapScreen.kt:175-176`, pulse `animateTo` with `spring(stiffness =
420f, dampingRatio = 0.45f)`), so the spring half of this pack is already
proven in the codebase; the shared-element half is new.

### 7.3 Compose animation API selection matrix

| API | Best use case | Performance / usage rule |
|---|---|---|
| `animateFloatAsState` | Simple fire-and-forget state → value | Pass `spring(Spring.DampingRatioNoBouncy)` for crisp UI |
| `Animatable` | Gesture-driven drag + velocity fling | Supports `snapTo()` during drag and `animateTo(initialVelocity)` |
| `SharedTransitionLayout` | Hero morph across screens/dialogs | Keep key unique and stable; avoid animating huge bitmaps |
| `updateTransition` | Coordinating 3+ properties together | All child animations stay locked to one state machine |
| `AnimatedContent` | Crossfade/slide between distinct states | Always specify a clean `contentKey` to avoid unnecessary swaps |
| `rememberInfiniteTransition` | Pulsing radar/loading indicator | Read output in `graphicsLayer { }` so it never recomposes! |

### 7.4 Gesture-driven interruptible spring fling with Animatable

```kotlin
val offsetX = remember { Animatable(0f) }
val scope = rememberCoroutineScope()
Box(Modifier.graphicsLayer { translationX = offsetX.value }
    .pointerInput(Unit) {
        detectHorizontalDragGestures(
            onHorizontalDrag = { _, dx -> scope.launch {
                offsetX.snapTo(offsetX.value + dx) } },
            onDragEnd = { scope.launch { offsetX.animateTo(0f, spring(dampingRatio
                = 0.75f, stiffness = 400f)) } }
        )
    })
```

**Never animate DP layout padding or width at 60 FPS when scale/translation
works:** animating `Modifier.width()` or `padding()` forces Compose to
re-measure and re-layout every sibling on every frame. Animate
`graphicsLayer { translationX; scaleX }` instead for GPU-only 120 FPS smoothness.

**Call-it-by-name — Compose Motion & Shared Elements vocab:**
- **Spring physics:** velocity-preserving motion parameterized by damping ratio and stiffness.
- **`SharedTransitionLayout`:** Compose 1.7+ root coordinating hero morphs between screens.
- **`sharedBounds`:** shared container transition crossfading differing child layouts.
- **`Animatable`:** coroutine-driven single-value animator supporting `snapTo()` + flings.
- **`VelocityTracker`:** gesture utility measuring finger release speed in px/sec.
- **Duration scale:** Android system accessibility setting scaling or disabling animations.

→ **Glenn — LexiForge:** the "never animate width/padding" rule is the
complement to Pack 5: the Mind Map node cards resize via `onSizeChanged` width
memo + `offset`, which is already the cheap shape — but any future card-expand
animation should use `graphicsLayer { scaleX/scaleY }` or `sharedBounds`, never
an animated `width()`. **Pathfinder spoke second:** card→detail hero morphs for
GM encounter cards. **Tagger (Flutter):** springs translate to Flutter's
`SpringSimulation`; `sharedElement` does not — Flutter's equivalent is the
`Hero` widget.

---

## Pack 8 — Android Hardware Surfaces: SurfaceView, TextureView & Vulkan **[NEW]**

### 8.1 SurfaceView (dedicated overlay) vs TextureView (composited)

`SurfaceView` punches a hole straight to Android's Hardware Composer (HWC) for
lowest latency and battery draw. `TextureView` copies frames through the UI GPU
pass so it can clip/rotate inside Compose lists — at +1 frame latency.

```
1. Renderer                 2. BufferQueue                 3. Surface                   4. Display
   Vulkan / GLES3           Triple Buffer                  SurfaceView HWC              SurfaceFlinger
   Dedicated Thread         Acquire / Swap                 Zero-Copy Scan               60 / 120 Hz Panel
```

Figure 1 (verbatim rule): "SurfaceView hands buffers straight to
SurfaceFlinger/HWC, avoiding TextureView's extra UI-thread GPU copy."

### 8.2 Hosting a SurfaceView safely inside Jetpack Compose (AndroidExternalSurface)

```kotlin
// Compose Foundation 1.7+ provides native AndroidExternalSurface (wraps SurfaceView!):
AndroidExternalSurface(modifier = Modifier.fillMaxSize()) {
    onSurface { surface, width, height ->
        // Called on surface creation — bind Filament SwapChain or EGL/Vulkan here:
        renderer.attachSurface(surface, width, height)
        surface.onChanged { newW, newH -> renderer.resize(newW, newH) }
        surface.onDestroyed {
            // MUST block until render thread releases surface before returning!
            renderer.detachSurfaceBlocking()
        }
    }
}
```

**`onDestroyed` must wait for the render thread:** if `surfaceDestroyed`
returns while your C++/Filament thread is still calling `eglSwapBuffers()` or
`vkQueuePresentKHR()`, Android crashes with SIGSEGV inside the GPU driver.
Always synchronize teardown!

**Vulkan vs OpenGL ES 3.0 on real Android devices:** Vulkan cuts CPU draw-call
overhead dramatically, but budget SoCs (e.g. older Mali/PowerVR) still ship buggy
Vulkan drivers. Support Vulkan primary with GLES 3.0 fallback (Filament and
Godot 4 both handle this cleanly).

### 8.3 SurfaceView vs TextureView & native GPU decision matrix

| Dimension | SurfaceView / ExternalSurface | TextureView / EmbeddedExternal |
|---|---|---|
| Latency & power | Lowest (direct HWC hardware overlay) | +1 frame latency + extra GPU copy |
| Compose clipping | Limited (Z-ordered behind/above UI) | Full Compose clip, alpha, rotation, scroll |
| Best for | Full-screen 3D, CameraX, Godot, Video | Small 3D previews inside scrolling cards |
| EGL thread rule | 1 EGLContext active per thread only | Never call GL commands from Main thread |
| 16 KB ELF gate | Native GL/Vulkan `.so` must align `0x4000` | Mandatory for Android 15/16 Play Store |
| `HardwareBuffer` | Zero-copy GPU memory shared with NDK | Bridges CameraX/MediaCodec → Vulkan/GL |

### 8.4 Checking Vulkan 1.1+ support before selecting graphics backend

```kotlin
val pm = context.packageManager
val hasVulkan11 =
    pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x401000)
val backend = if (hasVulkan11 && !isKnownBuggyGpu()) Backend.VULKAN else
    Backend.OPENGL_ES3
```

**Never share one OpenGL ES context across two threads simultaneously:** OpenGL
ES contexts are strictly thread-local (`eglMakeCurrent`). Calling GL functions
from Kotlin UI while a render thread owns the context silently corrupts state or
crashes. Queue all scene updates to your render thread.

**Call-it-by-name — Surfaces, Vulkan & GLES vocab:**
- **`SurfaceFlinger`:** Android system compositor merging app windows and overlays onto display.
- **HWC Overlay:** display hardware plane scanning a `SurfaceView` directly with zero GPU copy.
- **`AndroidExternalSurface`:** Compose 1.7+ composable wrapping `SurfaceView` with clean lifecycle hooks.
- **`BufferQueue`:** producer-consumer ring of 2–3 graphics buffers decoupling GPU from display.
- **`HardwareBuffer`:** native `AHardwareBuffer` enabling zero-copy GPU texture sharing across APIs.
- **`eglMakeCurrent`:** binds an OpenGL ES context exclusively to the calling native thread.

→ **Glenn — LexiForge / Filament only, and only if T2 ever flips:** Pack 8 is
the hosting half of the Filament decision — `AndroidExternalSurface` is the
Compose 1.7+ replacement for the hand-rolled `AndroidView(TextureView)` host in
Pack 1 §1.4, and its `onDestroyed`-must-block rule is the teardown half the
4-pack's `DisposableEffect` snippet never showed (see §1 caveat (a)). The 16 KB
ELF gate row is the first time this set mentions 16 KB at all — consistent with
the Gradle book (NDK r27 WITH `-Wl,-z,max-page-size=16384`, or r28+ default;
Play blocks API 35+ updates from 1 Feb 2027). **Zero hits verified:**
no `AndroidExternalSurface`, `SurfaceView`, or `TextureView` anywhere in
LexiForge main `269d193`. **Other repos:** the "Best for" row names CameraX and
Godot — the sensors book's Pack 4 (CameraX) and the vault/TacPlanShooter's Godot
rendering are the other consumers of this pack's surface rules, but neither
needs the Filament half. **Vulkan check:** `0x401000` is version 1.1.0 encoded
(major 1, minor 1) — correct as printed.

---

## Pack 9 — GPU Profiling, Overdraw Audits, Screenshot Tests & CI **[NEW]**

### 9.1 Four-layer graphics verification pipeline

Visual regressions and dropped frames slip past unit tests. Pair JVM screenshot
tests (catch layout/theme breaks in seconds) with ADB `gfxinfo` + JankStats on
physical phones (catch real GPU bottlenecks).

```
1. Screenshots                 2. Overdraw                     3. gfxinfo                 4. JankStats
   Paparazzi/Roborazzi         HWUI Debug                      p90/p95/p99 ms             Live Telemetry
   JVM Visual Diff             Blue/Green Only                 ADB Framestats             Moto G + BLU
```

Figure 1 (verbatim rule): "Catch visual diffs in JVM CI via Paparazzi/Roborazzi,
and verify real p95/p99 frame times on hardware via `gfxinfo`."

→ **Glenn — LexiForge first:** this pack closes 4-pack Gap 3 (no performance
measurement) and pairs with Pack 4: Paparazzi catches the *visual* regression
(a Mind Map label clipped, a dark-mode contrast break), JankStats + `gfxinfo`
catch the *frame* regression (gesture frames over budget). The pipeline order
matters — screenshots in JVM CI on every PR, `gfxinfo` + JankStats on the Moto G
before release. **Zero hits verified:** no Paparazzi, Roborazzi,
Macrobenchmark, or `FrameTimingMetric` anywhere in LexiForge main `269d193`.

### 9.2 Measuring real p90/p95/p99 frame times & overdraw via ADB

```bash
# 1. Reset frame counters, scroll your app for 15 seconds, then dump exact percentiles:
adb -s ZT4222BMWN shell dumpsys gfxinfo com.sovereign.lexiforge reset
# ... interact with app on device ...
adb -s ZT4222BMWN shell dumpsys gfxinfo com.sovereign.lexiforge | grep -E "Janky frames|percentile"

# 2. Enable GPU Overdraw coloring on device (True=1x Blue, 2x Green, 3x Pink, 4x+ Red):
adb -s ZT4222BMWN shell setprop debug.hwui.overdraw show
# Turn off after audit:
adb -s ZT4222BMWN shell setprop debug.hwui.overdraw false
```

**Eliminate red (4x+) overdraw on budget GPUs:** on low-bandwidth mobile GPUs
(like BLU B160V), painting 4 stacked opaque backgrounds on every pixel saturates
memory bandwidth and drops FPS. Remove redundant `Modifier.background()` layers
and set `windowBackground = null` when Compose fills the screen.

**Paparazzi / Roborazzi catch visual regressions in CI:** JVM screenshot tests
render Compose UI without an Android emulator (~100 ms/screen), catching clipped
text, broken dark-mode contrast, and custom Canvas regressions before merge —
pin CI actions by 40-char SHA.

→ **Glenn:** the `adb` commands hardcode Glenn's Moto G serial (`ZT4222BMWN`)
and LexiForge's package (`com.sovereign.lexiforge`) — substitute serial/package
per repo before running. The "~100 ms/screen" figure is unsourced guidance, not
a measurement. "Pin CI actions by 40-char SHA" matches Glenn's recorded SHA-pin
decision. **Overdraw colors:** 1x blue, 2x green, 3x pink, 4x+ red — aim for
blue/green only; any large red zone on the Mind Map or Root Map is a stacked-
background bug worth stripping before any shader work.

### 9.3 Android graphics profiling & visual QA tools

| Tool / command | What it catches | How to use effectively |
|---|---|---|
| `dumpsys gfxinfo` | Exact p50/p90/p95/p99 & janky % | Run on Release + Baseline Profile builds (never judge Debug!) |
| `debug.hwui.overdraw` | Redundant opaque pixel layers | Aim for Blue (1x) / Green (2x); eliminate large Red (4x+) zones |
| Android GPU Inspector (AGI) | GPU shader stalls, texture bandwidth | Google's AGI tool for deep Adreno/Mali counter traces on Filament |
| Paparazzi / Roborazzi | Layout, typography & Canvas diffs | Run in headless JVM CI; store golden PNGs or verify diffs on PRs |
| Macrobenchmark | Automated `FrameTimingMetric` | Runs scripted scroll/animation loops on device; fails CI on regression |
| JankStats in-app | Live field jank tagged by screen | Catches real-world jank on screens Macrobenchmark didn't script |

### 9.4 Minimal Compose visual regression test (Paparazzi / Roborazzi pattern)

```kotlin
@Test fun `compass hud renders cleanly in dark mode`() {
    paparazzi.snapshot {
        AppTheme(darkTheme = true) {
            CompassHudCanvas(azimuthDeg = 42.5f, declDeg = -2.1f, baroHpa =
                1014.2f)
        }
    }
}
// Verify in CI: ./gradlew :app:verifyPaparazziDebug --no-daemon
```

**Always profile graphics on Release builds (Debug disables R8 & Compose
optimizations):** Debug Compose builds run live-edit hooks and un-minified
bytecode that easily add 8–12 ms per frame. Always run `dumpsys gfxinfo`,
JankStats audits, and Macrobenchmark on Release (or `benchmark`) builds!

**Call-it-by-name — GPU Profiling & Screenshot QA vocab:**
- **`dumpsys gfxinfo`:** ADB utility reporting janky frame count and p50/p90/p95/p99 frame times.
- **Overdraw:** painting the same screen pixel multiple times in a single frame.
- **AGI:** Android GPU Inspector — hardware counter profiler for Vulkan/GLES/Filament.
- **Paparazzi / Roborazzi:** headless JVM screenshot-testing libraries for Jetpack Compose.
- **`FrameTimingMetric`:** Macrobenchmark metric measuring automated scroll/animation frame times.
- **Benchmark build type:** minified, non-debuggable build with `profileable=true` for accurate QA.

→ **Glenn — LexiForge:** the test names `CompassHudCanvas` — the sensors
book's Pack 3 compass HUD, not a LexiForge screen. The pattern transfers
verbatim (swap in `MindMapStudioScreen` / `StudioNodeCard` / the orb), but the
example itself is written for the Atlas compass, not for LexiForge. **Versions
(verified 2026-12-05):** the book pins no Paparazzi/Roborazzi version — Paparazzi
stable is **1.3.5** (Oct 2026), **1.4.0** adds Compose Multiplatform support,
2.0.0-alpha05 exists; pin from current releases and check AGP/Gradle/Kotlin
compatibility before adding. **"8–12 ms per frame" Debug penalty is unsourced**
— directionally true (Debug is slower), not a measured figure for any of
Glenn's apps. **Tagger (Flutter):** Paparazzi/Roborazzi do not apply — Flutter's
equivalent is `matchesGoldenFile` golden tests; `dumpsys gfxinfo`, overdraw,
and JankStats (window-level) do apply to the Flutter app. **Vision-Engine:**
same split — `gfxinfo`/overdraw/JankStats apply to the Flutter viewer,
Paparazzi does not.

---

## Pack 10 — Master Index & Visual Gallery (capstone) **[REVISED]**

### 10.1 Visual Android Graphics & Frame-Measurement Blueprints — pick the right pattern

Four boxed panels (revised from the 4-pack's 4-renderer gallery — **Lottie loses
its panel**; JankStats and visual CI take its place):

1. **Filament 3D & SurfaceView (Packs 1, 6, 8):** `.glb` + KTX IBL, render on
   `AndroidExternalSurface` via `Choreographer`, pick with Y-flip, 16 KB native.
   "Load `.glb` + KTX IBL, render on `AndroidExternalSurface` via `Choreographer`,
   and pick with Y-flip." Best for 3D orbs, product viewers, physically lit GLB meshes.
2. **Zero-Recomp Compose & AGSL (Packs 2–3, 5, 7):** `drawWithCache`, lambda
   `graphicsLayer`, AGSL shader, springs, shared elements. "Cache geometry in
   `drawWithCache`, animate via lambda `graphicsLayer` + springs, gate AGSL to API
   33+." Best for real-time audio waveforms, gauges, charts, custom UI shapes.
3. **In-App JankStats & FrameMetrics (Pack 4):** `PerformanceMetricsState`,
   `JankStats`, `HandlerThread`. "Tag routes/scrolls with
   `PerformanceMetricsState` and capture CPU/GPU/overrun buckets off-Main." Best
   for knowing which screen actually janks in production.
4. **Visual CI & Release GPU QA (Pack 9):** Paparazzi, overdraw, `gfxinfo`.
   "Run JVM Paparazzi/Roborazzi diffs in CI, strip 4x overdraw, and verify
   `dumpsys gfxinfo` p95 on Release." Best for catching visual and frame
   regressions before merge / before release.

→ **Glenn — decision map:** LexiForge Voice Orb today = blueprint 2 (Canvas)
with the AGSL glow as the upgrade; blueprint 1 (Filament) is the heavier 3D
alternative and blueprint 3 (JankStats) is now the *measurement* half the orb
and Mind Map never had. For the Mind Map canvas and the Flow Engine
waveform/syllable grid, blueprint 2 is the only correct pick — Filament and
Lottie cannot draw a live data-driven graph. For IndiOSINT map overlays,
blueprint 2 (Canvas over a native map view) is the pick. Vision-Engine viewer:
blueprint 2 for metadata overlays and progress UI; the thumbnails themselves are
bitmaps, which no blueprint here covers (Gap 1, §11). **The Lottie panel is gone
from the gallery** — Lottie still lives in Pack 2, but the capstone no longer
presents it as a first-class blueprint. Do not read that as "Lottie is
deprecated"; read it as "the 10-pack's capstone is about measurement now".

### 10.2 "What Do I Call That?" — symptom-to-API decoder (15 rows, revised)

| # | Symptom or goal | Exact API / term to ask for | Pack |
|---|---|---|---|
| 1 | No visibility into live production jank | Wire `JankStats.createAndTrack(window)` + `PerformanceMetricsState` | 4 |
| 2 | FrameMetrics listener causes jank | Pass a dedicated background `HandlerThread` to `addOnFrameMetricsAvailableListener` | 4 |
| 3 | Compose animation drops to 30 FPS | Move read into lambda `graphicsLayer { }` or `offset { }` (Draw/Layout only) | 5 |
| 4 | Custom Canvas triggers GC pauses | Move allocations into `Modifier.drawWithCache { ... onDrawBehind { } }` | 3/5 |
| 5 | Full-screen blur kills FPS on Moto G | Keep `RenderEffect` blur small/static or use translucent scrims over lists | 5 |
| 6 | Filament PBR metals render pitch black | Bake HDRI with `cmgen --format=ktx` and load via `KTX1Loader` | 1/6 |
| 7 | Filament `View.pick()` misses taps | Pass `surfaceView.height - event.y.toInt()` as Y coordinate | 6 |
| 8 | Crash closing Filament / GL screen | Synchronize/block in `onDestroyed`; destroy Assets/View before Engine | 6/8 |
| 9 | Lottie animation stutters on scroll | Use `.lottie` (DotLottie), hardware rendering, pause when off-screen | 2 |
| 10 | `BlendMode.Clear` punches black hole | Set `graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }` | 3/5 |
| 11 | AGSL `RuntimeShader` crashes Android 11 | Gate with `Build.VERSION.SDK_INT >= 33` and provide `Brush` fallback | 3 |
| 12 | Tween snaps awkwardly on re-tap | Switch to interruptible `spring()` / `Animatable` with gesture velocity | 7 |
| 13 | High GPU bandwidth drain (4x red) | Audit with `debug.hwui.overdraw show` and strip redundant backgrounds | 9 |
| 14 | Profiling numbers look terrible | Always run `dumpsys gfxinfo` and JankStats on Release/Benchmark builds | 9 |
| 15 | Native 3D/Filament `.so` fails Play | Link with NDK r27+ `-Wl,-z,max-page-size=16384` and verify via `readelf` | 8 |

**Decoder regression — read this before using the new table.** The 15-row
decoder is NOT a superset of the 4-pack's 13-row decoder. Seven 4-pack rows were
**fully dropped** and are not replaced anywhere in the 10-pack (an eighth, old
row 6, survives only in generalized form as new row 3):
- Old row 1 — Filament crashes loading `.filamat` (version mismatch: rebuild with exact SDK `matc`). **This is the single most important Filament survival rule in the whole set, and it is gone from the decoder.** It still lives in Pack 1 §1.4's version-lock box — keep citing that, not the new decoder.
- Old row 3 — Filament 3D view ignores Compose rounded corners (`TextureView` instead of `SurfaceView`). Now partly covered by Pack 8's matrix, but no longer a decoder row.
- Old row 4 — animate 3D glow intensity from mic RMS (`MaterialInstance.setParameter("pulse", v)`). The mic-RMS hook has no decoder row anymore.
- Old row 5 — raw Lottie `.json` bloats APK (export compressed `.lottie`). Still in Pack 2 §2.1, no longer a decoder row.
- Old row 6 — Lottie recomposes whole screen at 60fps (`progress = { progress }` lambda). Partly covered by new row 3 (same lambda rule, generalized beyond Lottie), but the Lottie-specific form is gone.
- Old row 7 — Lottie vector colors to match Material 3 (`LottieDynamicProperties` + `KeyPath`). Still in Pack 2 §2.4, no longer a decoder row.
- Old row 9 — interactive multi-state Lottie (`dotlottie-android` v2 State Machine). Still in Pack 2 §2.3, no longer a decoder row.
- Old row 12 — crisp labels drawn directly on a Canvas chart (`rememberTextMeasurer()` + `drawText()`). **This is the G1-3 row — the Root Map labels fix — and it is gone from the new decoder.** It still lives in Pack 3 §3.3. Keep citing §3.3 for G1-3, not the decoder.

Net: 7 rows fully dropped (old 1, 3, 4, 5, 7, 9, 12), 2 rows surviving only in
generalized form (old 6 → new 3, old 8 → new 9), 4 rows retained (old 2, 10, 11,
13), and 9 genuinely new rows (1, 2, 5, 7, 8, 12, 13, 14, 15 — measurement,
blur, picking, teardown, springs, overdraw, Debug-vs-Release, 16 KB). **Keep both
decoders.** The 4-pack's 13 rows remain the Filament/Lottie/`drawText` reference;
the 10-pack's 15 rows are the measurement/blur/picking/teardown reference. Row
11's wording is still sloppy
(see §11, caveat 2): `RuntimeShader` does not exist before API 33, so on API 31
the failure is a linkage error, not a shader crash — but the prescribed guard is
correct.

→ **Glenn — LexiForge:** new rows 1–2 are the G1-1 measurement rows (wire
JankStats, tag the Mind Map route, read the overrun). New row 3 is the G1-1 fix
row in one line. New row 5 is the orb-card blur row. New row 15 is the first
16 KB row this set has ever printed — it closes 4-pack Gap 4 in the decoder,
and it agrees with the Gradle book (r27 WITH the flag). **Vision-Engine:** new
row 9 is the viewer row if a Lottie loading animation ever stutters on scroll.
**Tagger:** rows 1–2, 5, 13–14 transfer as principles (window-level JankStats,
`gfxinfo`, overdraw all apply to Flutter); rows 3–4, 10–12 are Compose-only.

### 10.3 Copy-ready Muse prompts (rewritten)

**PROMPT 1 — WIRE IN-APP JANKSTATS + FRAMEMETRICS TELEMETRY ACROSS SCREENS
(Pack 4)**
> "Integrate Jetpack JankStats (`metrics-performance`) and a background
> `HandlerThread` `FrameMetrics` listener into `MainActivity`. Tag every Compose
> route and `LazyColumn` scroll state via `PerformanceMetricsState`, toggle
> `isTrackingEnabled` in `onResume`/`onPause`, and log `FrameDataApi31`
> CPU/GPU/overrun durations into a bounded ring buffer for p95/p99 reporting."

**PROMPT 2 — OPTIMIZE COMPOSE CANVAS / ANIMATIONS TO ZERO RECOMPOSITION
(Packs 3, 5, 7)**
> "Audit our Compose UI for frame jank: move animated state reads into lambda
> `graphicsLayer` and `offset` modifiers, cache all Canvas `Path`/`Brush`/`Shader`
> objects in `drawWithCache`, replace fixed-duration tweens on gestures with
> velocity-preserving springs, gate API 31+ `RenderEffect` blur and API 33+ AGSL
> `RuntimeShader` cleanly, and eliminate 4x overdraw."

**PROMPT 3 — ADD FILAMENT GLTF VIEWER + SAFE SURFACEVIEW TEARDOWN
(Packs 1, 6, 8)**
> "Embed a Google Filament 3D viewer inside Compose `AndroidExternalSurface`
> loading `.glb` + `cmgen` KTX IBL off-main, call `releaseSourceData()` after GPU
> upload, drive rendering via `Choreographer`, flip Y on `View.pick()`,
> synchronize surface teardown in `onDestroyed` before `Engine.destroy()`, and
> verify 16 KB ELF alignment."

→ **Glenn — LexiForge:** Prompt 1 is the new one — it is the G1-1 measurement
brief in one paragraph, and it is the first prompt in any set that asks for
telemetry instead of a feature. Prompt 2 is the revised Template C (orb glow +
Flow Engine waveform + blur gating + overdraw). Prompt 3 is the revised Template
A (Filament viewer, only if the 3D orb is ever a product decision). Template B
(Lottie recoloring + scrubbing) is **gone** — the 10-pack has no Lottie prompt;
the 4-pack's Template B (with its `R.raw.voice_orb.lottie` fix) still lives in
Pack 2 §2.4. **Fix before pasting Prompt 1:** the book's `1.0.0-beta01` pin —
use `metrics-performance:1.0.0` (stable, 8 Oct 2025).

### 10.4 Top 10 Golden Rules — Android Graphics, Motion & Frame Measurement

1. **Measure live jank:** wire JankStats + `PerformanceMetricsState` on every Android app.
2. **Off-main metrics:** run `FrameMetrics` listeners on a dedicated `HandlerThread`.
3. **Defer state reads:** read animation states inside lambda `graphicsLayer { }` / `offset { }`.
4. **Cache draw objects:** allocate `Path` / `Brush` / `Shader` inside `drawWithCache`.
5. **Gate API 31/33 FX:** guard `RenderEffect` (API 31+) and AGSL `RuntimeShader` (API 33+).
6. **Prefer springs:** use velocity-preserving `spring()` over rigid fixed-duration tweens.
7. **SurfaceView for 3D:** use `AndroidExternalSurface` / `SurfaceView` + block on teardown.
8. **Bake IBL + free CPU:** load KTX IBL in Filament and call `releaseSourceData()` after upload.
9. **Audit overdraw:** check `debug.hwui.overdraw` and `dumpsys gfxinfo` on Release builds.
10. **Automate visuals:** run Paparazzi/Roborazzi screenshot tests + 16 KB ELF gate in CI.

→ **Glenn:** rules 3–5 are the LexiForge Canvas rules (PR #18 implemented 3–4
for the Mind Map; 5 is the blur/AGSL gating work, §5.4/§3.4). Rules 1–2 and 9–10
are the new measurement rules — the ones that turn "the Mind Map feels janky"
into a number. Rules 7–8 are Filament-only and bind only if the 3D orb is
adopted. **Dropped from the 4-pack's Top 8:** the `matc`-to-SDK version-lock
rule (old rule 1), the "prefer `.lottie` over `.json`" rule (old rule 3), and
the "destroy native handles" rule (old rule 8, partly covered by new rule 7).
Same warning as the decoder: the version-lock rule is still Pack 1 §1.4's box —
keep citing that.

### 10.5 Ten-pack Master Index (quick-jump map)

- **Pack 1:** Offline `.mat` → `matc` → `.filamat` + `cmgen` IBL pipeline; custom PBR
  shaders, uniforms & shading models; `Engine`, `Scene`, `View`, `ModelViewer` &
  `MaterialInstance`; Compose `AndroidView(TextureView)` + teardown rules.
- **Pack 2:** Compressed `.lottie` ZIP bundles vs raw `.json`;
  `rememberLottieComposition` & `LottieClipSpec`; `lottie-compose` vs
  `dotlottie-android` (ThorVG); `KeyPath` Material 3 recoloring & lambda scrubbing.
- **Pack 3:** Zero-recomposition draw pipeline & `drawWithCache`; `Path.rewind()`,
  `Brush`, `withTransform` & `drawText`; `CompositingStrategy.Offscreen` for blend
  masks; Android 13+ AGSL `RuntimeShader` + `ShaderBrush`.
- **Pack 4:** In-app frame measurement — JankStats + `PerformanceMetricsState`,
  `FrameDataApi31` CPU/GPU/overrun, `HandlerThread` `FrameMetrics` listener,
  `jankHeuristicMultiplier`, VSYNC budgets.
- **Pack 5:** Lambda `graphicsLayer` / `offset` (Draw/Layout only);
  `PulsingHudBadge` pattern; API 31+ `RenderEffect` blur + fallback;
  `rememberGraphicsLayer()`; `clipToBounds()` vs rounded-clip cost.
- **Pack 6:** `AssetLoader`/`ResourceLoader` + `releaseSourceData()`; `cmgen` KTX
  IBL; Choreographer loop; `View.pick()` Y-flip; `DynamicResolutionOptions`;
  `LightManager` shadow cap; strict reverse-order destroy.
- **Pack 7:** Springs vs tweens; `SharedTransitionLayout`; `sharedElement` vs
  `sharedBounds`; `Animatable` fling; `updateTransition` / `AnimatedContent`;
  reduce-motion.
- **Pack 8:** `SurfaceView` vs `TextureView` matrix; `AndroidExternalSurface`;
  Vulkan vs GLES 3.0 + fallback; 16 KB ELF gate; `HardwareBuffer`;
  one-EGL-context-per-thread.
- **Pack 9:** `dumpsys gfxinfo` p50/p90/p95/p99; overdraw audit; AGI;
  Paparazzi/Roborazzi JVM screenshot tests; Macrobenchmark `FrameTimingMetric`;
  Release-only profiling rule.
- **Pack 10:** 4 blueprints (Filament/SurfaceView, Zero-Recomp Compose & AGSL,
  JankStats, Visual CI); 15-row bug decoder; 3 Muse prompts; Top 10 Golden Rules.

### 10.6 What the 10-pack means for the LexiForge graphics audit (G1-1 / G1-2 / G1-3 / T2)

Re-verified 2026-12-05 against LexiForge main `269d193` — all four audit
positions still stand; the 10-pack gives each one a measurement or a fix shape,
not a reversal:

- **G1-1 (Mind Map `drawWithCache` invalidates per gesture frame): STILL LIVE.**
  `MindMapStudioScreen.kt:165` — the cache reads `state.nodes`, `state.edges`,
  `scale`, `pan`, and live drag; the comment itself says it rebuilds "when an
  input they read (nodes, edges, scale, pan, live drag) changes", and a fresh
  `Path()` is created per edge inside the cache block. Pack 4 is the measurement
  (tag the Mind Map route, drag on the Moto G, read the overrun); Pack 5 is the
  fix direction (animated values into lambda `graphicsLayer`/`offset`, not into
  cache inputs; `withTransform` for pan/zoom; one reused `Path` + `rewind()`
  for the live-drag edge). **Do not "fix" G1-1 on theory — measure it first.**
- **G1-2 (orb has no mic-RMS drive, zero AGSL repo-wide): STILL OPEN.**
  `onRmsChanged` is still an empty no-op (`AndroidVoiceEngines.kt:132`, m42
  still open); zero `RuntimeShader`/`ShaderBrush`/AGSL hits repo-wide; `minSdk`
  26, so the gradient fallback is load-bearing. Pack 5's `PulsingHudBadge` is
  the Canvas-side shape for the orb ring *once the RMS signal exists* — the
  signal itself is still missing, and no pack in this set creates it. Pack 2's
  Lottie scrubbing (`progress = { uiState.audioLevel }`) is the same shape from
  the other side. The RMS signal is the blocker, not the rendering.
- **G1-3 (Root Map labels are per-node composables re-laying out per pan/zoom
  frame): STILL OPEN.** `StudioNodeCard` per node with `offset { IntOffset… }`
  and `key(node.id)`; zero `rememberTextMeasurer`/`drawText` hits repo-wide.
  Pack 3 §3.3 (`drawText()` for static labels) is still the fix shape — and
  note the new decoder *dropped* the `drawText` row, so cite §3.3, not the
  decoder.
- **T2 (NEITHER Filament nor Lottie): STILL HOLDS.** Zero Filament/Lottie hits
  repo-wide. Packs 6 and 8 make the Filament path *more* buildable (load/pick/
  teardown/16 KB gate all spelled out), but neither pack supplies the missing
  RMS signal, and Filament still has no 16 KB proof path *in the repo* (the gate
  is a CI job that does not exist yet). Do not adopt either on the strength of
  this expansion.

### 10.7 Retained 4-pack decoder (13 rows) — kept because the 10-pack dropped 7 of these

The 10-pack's 15-row decoder (§10.2) is not a superset of this table. Keep this
one as the Filament / Lottie / `drawText` reference.

| # | Symptom or goal | Exact API / term to ask for | Pack |
|---|---|---|---|
| 1 | Filament crashes immediately loading `.filamat` | Version mismatch: rebuild with exact SDK `matc` | 1 |
| 2 | 3D GLB model renders pitch-black with no highlights | Missing `IndirectLight` (IBL `.ktx` via `cmgen`) | 1 |
| 3 | Filament 3D view ignores Compose rounded corners | Host in `TextureView` instead of `SurfaceView` | 1 |
| 4 | Need to animate 3D glow intensity from mic RMS | `MaterialInstance.setParameter("pulse", v)` | 1 |
| 5 | Raw Lottie `.json` bloats APK size by megabytes | Export compressed `.lottie` (DotLottie ZIP) | 2 |
| 6 | Lottie animation recomposes whole screen at 60fps | Pass `progress = { progress }` lambda | 2 |
| 7 | Need Lottie vector colors to match Material 3 theme | `LottieDynamicProperties` + `KeyPath` | 2 |
| 8 | Lottie masks/mattes clip wrong on one GPU | Test `RenderMode.SOFTWARE` or simplify mattes | 2 |
| 9 | Interactive multi-state Lottie (idle/hover/tap) | `dotlottie-android` v2 State Machine | 2 |
| 10 | Compose Canvas stutters / triggers GC pauses | Move `Path` / `Brush` to `drawWithCache` + `rewind()` | 3 |
| 11 | `BlendMode.Clear` draws black instead of transparent | `graphicsLayer { CompositingStrategy.Offscreen }` | 3 |
| 12 | Need crisp labels drawn directly on a Canvas chart | `rememberTextMeasurer()` + `drawText()` | 3 |
| 13 | Custom per-pixel neon ripple shader crashes API 31 | Guard `RuntimeShader` with `SDK_INT >= 33` | 3 |

Rows 1–4 are the Filament survival checklist; rows 10–12 are the Canvas survival
checklist; row 11 is the single most likely "why is my glow black" answer in any
of Glenn's Canvas code. Row 10 was closed for Mind Map edges by PR #18; row 12
is still open for static labels (G1-3). Row 4 is the Filament-orb mic-RMS row.
Row 6 is the Lottie-orb row.

---

## Per-repo application (where each pack lands hardest)

| Repo | Packs 1–3 (unchanged) | Pack 4 JankStats | Pack 5 Layer / RenderEffect | Pack 6 Filament glTF | Pack 7 Motion / Shared | Pack 8 Surfaces / Vulkan | Pack 9 Profiling / QA | Pack 10 |
|---|---|---|---|---|---|---|---|---|
| **LexiForge** | **Core.** PR #18 already did `drawWithCache` + `collectAsStateWithLifecycle` + memoized layout; remaining: `Path.rewind()` (live-drag/waveform), `withTransform` pan/zoom, `drawText()` static labels, AGSL orb glow + fallback, `Offscreen` for `BlendMode.Clear`. Filament = 3D-orb alternative only; Lottie = loading-pulse / onboarding / mic-state animations | **Core, new.** First measurement in any set: wire JankStats, tag Mind Map + Root Map + orb routes, read `frameDurationOverrunNanos` on the Moto G — measure G1-1 before "fixing" it | **Core, new.** Lambda `graphicsLayer`/`offset` is the G1-1 fix direction; `PulsingHudBadge` is the orb-ring shape once m42 lands; static blur only, scrim fallback | Only if T2 ever flips (it hasn't) — `releaseSourceData()`, Y-flip pick, destroy order | Springs already proven (`EtymologyMapScreen` pulse); `sharedElement` for Dossier/detail morph, `sharedBounds` for expanding node cards | Only if T2 flips — `AndroidExternalSurface` replaces the Pack 1 `TextureView` host; 16 KB gate | **Core, new.** Paparazzi goldens for Mind Map/Root Map/orb; `gfxinfo` p95 on Release before ship; overdraw audit | Blueprints 2 + 3; decoder rows 1–3, 5, 15; Prompts 1–2; Golden Rules 1–6, 9–10; §10.6 (G1-1/G1-2/G1-3/T2 all still stand) |
| **Vision-Engine** | Viewer overlays: `drawText()` metadata labels, `drawWithCache` for progress/level meters, `Offscreen` for blend masks. **Thumbnails are bitmaps — no pack here covers them (§11, Gap 1)** | Applies (window-level): tag the viewer route, measure scroll jank on Moto G / BLU | Discipline translates to the Flutter viewer (cache, lambda reads); `RenderEffect` blur is Compose-only | Not applicable (no 3D) | Springs translate to Flutter `SpringSimulation`; `sharedElement` does not (Flutter `Hero` instead) | `SurfaceView`/`TextureView` rules apply to the Flutter host surface; CameraX row is the sensors-book Pack 4 | `gfxinfo` + overdraw + JankStats apply; Paparazzi does **not** (Flutter — use `matchesGoldenFile`) | Decoder rows 9, 13–14; Golden Rules 1–2, 9 as principles |
| **IndiOSINT** | Map overlays only: Canvas over native map `AndroidView` in a `Box`; AGSL ripple as garnish; `drawText()` for map labels | Applies: tag map + list routes; C1 GPS gate work pairs with frame measurement | Lambda `graphicsLayer`/`offset` for map pan/zoom overlays | Not applicable | `sharedElement` for evidence-detail morph (minor) | Light — map surface hosting rules | `gfxinfo` + JankStats on device; Paparazzi for map-overlay screens | Decoder rows 1–3, 13–15 |
| **Pathfinder spoke** | GM token-stream / encounter meters via `RadialMeter` shape; `drawText()` for HUD labels; `GodCard` already uses `drawWithCache`, `DiceCanvas` uses `Canvas` | Applies: tag GM screens, measure scroll jank | Lambda `graphicsLayer` for card animations; `clipToBounds()` over rounded clips | Not applicable | `sharedElement` for card→detail hero morphs | Not applicable | Paparazzi goldens for `GodCard`/`DiceCanvas`; `gfxinfo` on device | Decoder rows 1–3, 12; Prompts 1–2 shapes |
| **Tagger (Flutter)** | **Discipline only, not APIs.** Zero-allocation draw discipline translates: cache `Paint`/`Gradient`, `shouldRepaint => false` — Dart/Flutter notes §7 (VoiceOrbPainter + `RepaintBoundary`) and §10 (`FragmentProgram` GLSL) already cover the Flutter equivalents. `CustomPaint` painters already exist (crop, PCM wave, page transitions) | Applies (window-level): JankStats tracks the Flutter app's `Window`; tag routes | Discipline translates; `RenderEffect` blur is Compose-only | Not applicable — native Android only | Springs translate to Flutter `SpringSimulation`; `sharedElement` does not (Flutter `Hero`) | Light — Flutter PlatformView surface rules | `gfxinfo` + overdraw + JankStats apply; Paparazzi does **not** (Flutter goldens instead) | Golden Rules 1–2, 9–10 as principles; decoder rows 1–2, 5, 13–14 |

---

## Relation to the Jetpack Compose handbook, the Kotlin Android handbook & the other sets

**Overlap — same rules, two angles. No contradictions found:**
- `drawWithCache` — never allocate `Path`/`Brush`/`Stroke` inside `Canvas {}` on
  animated frames — both. (Compose Pack 2 golden rule; this set Pack 3 §3.1–3.4,
  Pack 5 §5.2.)
- Defer animated-state reads to lambdas (`progress = { … }`, `levelProvider()`,
  `onDrawBehind`, lambda `graphicsLayer { }` / `offset { }`) so animated values
  skip Composition/Layout — both. (This set Pack 5 is the fuller statement.)
- AGSL `RuntimeShader` is API 33+ and always needs a gradient fallback below 33 — both.
  (Compose Pack 3 drives `time` with a `withFrameNanos` produceState clock; this set
  drives it with a `timeProvider()` lambda inside `onDrawBehind`. Both stay in the Draw
  phase; neither is wrong.)
- `collectAsStateWithLifecycle()` over `collectAsState` — Compose Pack 4; this set does
  not re-teach it, but PR #18 (LexiForge) implements it on the Mind Map canvas this
  set's rules govern.
- 16 KB alignment as a ship-blocker — Compose Pack 5 (`zipalign -c -P 16`,
  AGP 8.5+ `useLegacyPackaging = false`); Kotlin notes §3.3 (NDK/linker +
  `llvm-readelf`); Gradle/NDK 10-pack (r27 WITH `-Wl,-z,max-page-size=16384`, or
  r28+ default; Play blocks API 35+ updates from 1 Feb 2027). This set now mentions
  it too — Pack 8 matrix + decoder row 15 — so 4-pack Gap 4 is closed in the
  decoder, though the gate itself is still a CI job that does not exist in any repo.

**Genuinely new in this set (not in the Compose handbook):**
- Filament end-to-end: `.mat` authoring, `matc`/`cmgen` offline pipeline, `.filamat`
  version-lock rule, `Engine`/`Scene`/`View`/`ModelViewer`/`MaterialInstance`,
  `TextureView` vs `SurfaceView` in Compose, `setParameter("pulse", v)` mic drive.
- Filament production half (Pack 6, new): `AssetLoader`/`ResourceLoader`,
  `releaseSourceData()`, `View.pick()` Y-flip, `DynamicResolutionOptions`,
  `LightManager` shadow cap, strict reverse-order destroy.
- Surfaces half (Pack 8, new): `AndroidExternalSurface`, `SurfaceView` vs
  `TextureView` decision matrix, Vulkan vs GLES 3.0 + fallback, `HardwareBuffer`.
- Lottie end-to-end: `.lottie` ZIP packaging, `lottie-compose` vs `dotlottie-android`
  (ThorVG), `LottieClipSpec.Progress` sub-segment looping, `rememberLottieAnimatable`
  imperative control, `KeyPath` + `LottieDynamicProperties` Material 3 recoloring,
  `RenderMode.AUTOMATIC` vs `SOFTWARE`, DotLottie v2 state machines, scrubbing from
  audio RMS / scroll / drag.
- Canvas specifics the Compose handbook does not spell out: `Path.rewind()` for
  zero-GC dynamic paths, `withTransform { translate; rotate; scale; clipPath }`,
  `rememberTextMeasurer()` + `drawText()` for in-Canvas labels,
  `CompositingStrategy.Offscreen` as the `BlendMode.Clear` fix, the `RadialMeter`
  270°-sweep gauge pattern, the `GLOW_AGSL` pulsing-ring shader verbatim.
- Measurement half (Packs 4 + 9, new): JankStats + `PerformanceMetricsState` +
  `FrameDataApi31`, `HandlerThread` `FrameMetrics` listener, `dumpsys gfxinfo`
  p50/p90/p95/p99, overdraw audit, AGI, Paparazzi/Roborazzi, Macrobenchmark
  `FrameTimingMetric`, Release-only profiling rule.
- Motion half (Pack 7, new): springs vs tweens, `SharedTransitionLayout`,
  `sharedElement` vs `sharedBounds`, `Animatable` fling, reduce-motion.
- RenderEffect half (Pack 5, new): lambda `graphicsLayer`, `Modifier.blur()` /
  `BlurEffect` API 31+ with scrim fallback, `rememberGraphicsLayer()`,
  `clipToBounds()`.
- The 4 blueprints, the 15-row graphics decoder, and the 3 Muse prompts (the Kotlin
  set's templates are Room/Hilt/sync/release; these are graphics + measurement).

**Cross-set relations (new packs):**
- **Perf-profiling notes Pack 2 (Android Perfetto/Trace/Jank) + Pack 8
  (GPU/Compose/Thermals):** the perf set teaches *lab* measurement (Perfetto
  traces, Macrobenchmark, Baseline Profiles) and said "JankStats/FrameMetrics are
  NOT covered". This set's Pack 4 is the *in-app* complement — live production
  frames with UI-state tags. Load both: Perfetto/Macrobenchmark for lab
  regressions, JankStats for field regressions. No contradictions; the VSYNC
  budgets (16.67/11.11/8.33 ms) agree.
- **Kotlin Android 10-pack Pack 8 (Performance):** StrictMode, `onTrimMemory`,
  `dumpsys gfxinfo`/`meminfo`, cold start < 500 ms, Coil downsample. This set's
  Pack 9 is the GPU-specific half of the same discipline — `gfxinfo` percentiles
  + overdraw + screenshot goldens. The Kotlin set's `dumpsys` row and this set's
  Pack 9 agree; neither contradicts the other.
- **Gradle/NDK 10-pack:** the 16 KB rule, NDK r27 flag, `readelf` gate, and the
  SHA-pinned CI shape. This set's decoder row 15 and Pack 8 matrix restate the
  16 KB gate for native `.so`s — consistent, not a second rule. The Gradle book's
  broken `strtonum()` CI script warning still applies if anyone copies a
  `readelf`-parsing gate from a handbook.
- **Sensors/GNSS/CameraX Pack 4 (CameraX) + Pack 5 (EXIF):** Pack 8's "Best for"
  row names CameraX as a `SurfaceView` consumer — the camera surface rules live
  here, the CameraX capture rules live there. Pack 9's example test names
  `CompassHudCanvas` — the sensors book's Pack 3 compass HUD; the Paparazzi
  pattern transfers to it verbatim.
- **Audio/Oboe/Whisper Pack 8 (Playback/Media3/Metronomes):** the Flow Engine
  metronome timing question (sample-counted vs delay-based) is an audio question;
  this set's Pack 5 is the *visual* half — how the metronome's UI pulse animates
  without recomposition. No overlap, no contradiction.

**How they pair:** the Compose handbook is the **UI layer at large** (screens, HUDs,
motion, theming, wireframes, and its own Canvas/AGSL Pack 2–3); this set is the
**graphics-engine layer underneath it** (which renderer to pick, how to compile and
host a 3D material, how to ship vector motion, the zero-allocation Canvas
discipline in full, and now how to *measure* it); the Kotlin Android handbook is the
**language + architecture + build layer** (Kotlin idioms, UDF/Room/Hilt/WorkManager,
Gradle/NDK/R8/ADB) — its §3.3 16 KB rule and §3.5 `adb` workflow are the ones that
govern a Filament build's native libs and device testing; the perf-profiling set is
the **lab measurement layer** (Perfetto, Macrobenchmark, Baseline Profiles) while
this set's Packs 4 + 9 are the **in-app + visual-CI measurement layer**. For any
native Kotlin repo with custom drawing, load all four; for Flutter (Tagger), load
the Dart/Flutter notes instead — this set does not transfer as APIs, only as
discipline.

---

## Corrections, gaps & caveats

1. **PR-number correction (task brief was wrong).** The brief said "PR #13 already did
   `drawWithCache` + lifecycle-aware collection + memoized layout". Verified in the
   local clone (`verify-clone`, HEAD `883e42a`, `git log` on
   `MindMapStudioScreen.kt`): that work is **PR #18, commit `d35c313`** ("Compose perf:
   `drawWithCache`, lifecycle-aware collection, memoized layout (M12, M13, m40, m41,
   m46)"). PR #13 was D, the Settings apply fix (M5, m14). See §3.5.
2. **Decoder row 11 wording is sloppy (both decoders).** "Neon ripple shader crashes
   API 31 — Guard `RuntimeShader` with `SDK_INT >= 33`." `RuntimeShader` does not
   exist before API 33, so on API 31 the failure is a class-linkage error at load,
   not a shader crash. The guard is correct; the symptom description is not. Do not
   "debug the shader" on API 31 — guard or fallback.
3. **Filament teardown snippet is incomplete as printed.** Pack 1 §1.4's
   `DisposableEffect` destroys only the material instance and the material — never the
   `Engine`, `Renderer`, `Scene`, `View`, or `ModelViewer`/surface — while Template A
   promises "destroys all Filament resources cleanly". Use the snippet as the material
   half only; a real teardown must destroy in reverse order through the engine.
   Pack 6 §6.3 + Pack 8 §8.2 now spell out the full destroy order (SwapChain, View,
   Scene, Assets BEFORE `engine.destroy()`; `onDestroyed` must block) — read those
   instead of the Pack 1 snippet for teardown.
4. **No IBL loading code anywhere — only partially closed by Pack 6.**
   `sky_ibl.ktx` and `KTX1Loader` are named but the `IndirectLight` construction call
   is still never shown in a code block (Pack 6's table names `KTX1Loader` as the
   loader; the decoder says "missing `IndirectLight` (IBL `.ktx` via `cmgen`)"). A
   Filament integration needs the `IndirectLight` construction from the Filament
   docs, not from this handbook.
5. **Template B's resource reference is invalid (4-pack Template B).**
   `R.raw.voice_orb.lottie` cannot exist — the file is `res/raw/voice_orb.lottie`,
   the reference is `R.raw.voice_orb`. Note: the 10-pack has no Lottie prompt at
   all — Template B lives only in the 4-pack history and Pack 2 §2.4.
6. **"70–85% smaller" is an unsourced range.** Directional, not a measured saving for
   any of Glenn's assets. Same treatment as the Kotlin notes' "20–40% cold-start"
   Baseline Profiles range: plausible guidance, not a verified figure.
7. **No dependency versions pinned.** Filament is `1.x.y`, `lottie-compose` and
   `dotlottie-android` have no version at all. Verify current releases before adding
   any of the three to a repo. (Paparazzi is also unpinned — stable is 1.3.5, see
   item 18.)
8. **Gap 1 — NO bitmap / EXIF / image-decoding content at all. STILL OPEN.** The words
   `Bitmap`, `BitmapFactory`, `ImageDecoder`, `ExifInterface`, `inSampleSize`,
   `loadThumbnail` never appear in any pack. This handbook gives **no help for
   Vision-Engine bug B2** (grid thumbnails never EXIF-corrected; viewer rotation-only
   for EXIF orientations 2/4/5/7 — audit 4 Dec, main `f74c027`) or for the Tagger's
   B2 (refined 4 Dec: the rotation helper exists; the grid's primary
   `loadThumbnail` path skips it). The B2 fix stays `ExifInterface` + rotation /
   `ImageDecoder` + sampling, from the Android docs and the sensors book's Pack 5,
   not from here. The only bitmap mention in the whole set is a warning that heavy
   Lottie blurs/4K PNGs/mattes "force expensive offscreen bitmap allocations on
   budget Android GPUs".
9. **Gap 2 — CLOSED by Pack 5.** `Modifier.blur` / `RenderEffect` / `BlurEffect` /
   `rememberGraphicsLayer()` / `clipToBounds()` are all in Pack 5 §5.3–5.4, with the
   API 31+ gate and the scrim fallback. Frosted-glass / blur work now has a source
   in this set as well as in the Compose notes Pack 3.
10. **Gap 3 — CLOSED by Packs 4 + 9.** JankStats, `FrameMetrics`, Macrobenchmark,
    `dumpsys gfxinfo`, AGI, and Paparazzi/Roborazzi are all in the 10-pack. The set
    now teaches how to *measure* jank, not just avoid it. The Kotlin notes §3.6
    (Baseline Profiles, 4-point hardware smoke gate) is still the Baseline Profiles
    source — this set never covers Baseline Profiles.
11. **Gap 4 — PARTIALLY CLOSED.** The 16 KB rule now appears in this set — Pack 8's
    decision matrix ("Native GL/Vulkan `.so` must align `0x4000`", "Mandatory for
    Android 15/16 Play Store") and decoder row 15 (NDK r27+
    `-Wl,-z,max-page-size=16384`, verify via `readelf`), both consistent with the
    Gradle book. What is still missing: the gate as a CI job in any repo, and any
    16 KB proof path for a Filament build. Verify with `zipalign -c -P 16` / AGP
    `useLegacyPackaging = false` before shipping a Filament AAB.
12. **Gap 5 — No `Canvas` hit-testing / gesture content. STILL OPEN (narrowed).**
    `pointerInput`, `detectTransformGestures` never appear as a topic — the Mind
    Map's pan/zoom/drag handling (already in `MindMapStudioScreen.kt`) has no
    counterpart here. Pack 7 §7.4 does show `detectHorizontalDragGestures` inside
    the spring-fling example, so drag gestures appear as an example, not as a
    taught topic. Gesture work stays in the Compose handbook Pack 3.
13. **No date/version printed.** Cite the set as "undated, AGSL API 33+ /
    `dotlottie-android` v2 / Filament `1.x.y` era" rather than assigning a date.
14. **Layout scrambling is light but real.** Worst: Pack 10 p. 1 gallery captions
    interleaved across columns, decoder table split across pp. 1–2, identifiers
    broken across line wraps (`setParameter("pul se"`, Pack 4's
    `INPUT_HANDLING_DURATIOTouch/scroll` and `COMMAND_ISSUE_DURATIO N`). All code
    blocks above are the rejoined forms; nothing material was unrecoverable.
15. **No contradictions with the other handbook sets.** Checked against the Jetpack
    Compose notes (`~/workspace/knowledge/jetpack-compose-handbook-notes.md`), the
    Kotlin Android notes (`~/workspace/research_notes/kotlin-android-master-handbook-notes.md`),
    the perf-profiling notes, and the Gradle/NDK notes:
    `drawWithCache`, lambda progress reads, AGSL API 33+ + fallback, VSYNC budgets,
    and the 16 KB rule all agree where they touch. The only tension is one of
    emphasis: the Compose handbook's orb is Canvas/AGSL, this set's orb is Filament
    PBR — two different answers to "how do I build a voice orb", not a
    contradiction. The Canvas/AGSL answer is the one already built; the Filament
    answer is the heavier alternative.
16. **NEW — Pack 4's version pin is stale.** The book prints
    `implementation("androidx.metrics:metrics-performance:1.0.0-beta01")`. Stable
    **1.0.0** was released **8 Oct 2025** (verified against the Android developer
    docs, 2026-12-05). Use `1.0.0`.
17. **NEW — Pack 7's shared-element example has a real code bug.** As printed, the
    `ItemGrid` branch uses `rememberSharedContentState(key = "card-$itemId")`, but
    the `AnimatedContent` lambda parameter is `id` — `itemId` is undefined in that
    scope. The rejoined form in §7.2 fixes it to `"card-$id"`. Do not copy the
    printed form.
18. **NEW — Pack 7's reduce-motion claim is unverified.** "Compose's `Animatable`
    respects it automatically" (i.e. `ANIMATOR_DURATION_SCALE == 0f` disables
    `Animatable` motion) — do not rely on this without a device check. The safe
    pattern is to read the scale yourself and skip decorative motion when it is `0f`.
19. **NEW — Pack 9 pins no Paparazzi/Roborazzi version.** Verified 2026-12-05:
    Paparazzi stable is **1.3.5** (Oct 2026), **1.4.0** adds Compose Multiplatform
    support, 2.0.0-alpha05 exists. Pin from current releases and check AGP/Gradle/
    Kotlin/Compose compatibility before adding. The "8–12 ms per frame" Debug
    penalty and "~100 ms/screen" Paparazzi figures are unsourced guidance, not
    measurements for any of Glenn's apps.
20. **NEW — Pack 9's `adb` commands hardcode Glenn's hardware.** Serial
    `ZT4222BMWN` (Moto G 2025) and package `com.sovereign.lexiforge` — substitute
    serial/package per repo before running. The example test names
    `CompassHudCanvas` — the sensors book's Pack 3 compass HUD, not a LexiForge
    screen; the Paparazzi pattern transfers, the subject does not.
21. **NEW — Decoder + Golden Rules regressions (10-pack capstone).** The 15-row
    decoder drops 7 of the 4-pack's 13 rows outright (including the matc
    version-mismatch row and the `drawText`/G1-3 row) and the Top 10 drops the
    `matc`-to-SDK rule, the `.lottie`-over-`.json` rule, and the destroy-handles
    rule; Lottie loses its gallery panel and its prompt. See §10.2/§10.3/§10.4 —
    **keep both decoders and both rule lists**; the 4-pack's rows/rules remain the
    Filament/Lottie/`drawText` reference.
22. **NEW — The 10-pack reuses the 4-pack pages verbatim for Packs 1–3.** The
    footers still read "Pack 1 of 4" / "Pack 2 of 4" / "Pack 3 of 4" inside a file
    titled "10-Pack". Cite packs by number, not by footer.
