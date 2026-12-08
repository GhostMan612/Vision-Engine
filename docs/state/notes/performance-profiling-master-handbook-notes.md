# Performance Profiling Master Handbook — Cheat-Sheet Notes (all 10 packs)

**Source:** `~/workspace/user/files/performance_profiling_complete_masterbook_7_mxry.pdf`
(21 pages; PDF metadata title "Performance Profiling Complete 10-Pack Masterbook (All 10
Packs Combined)", Author Gemini, Producer pypdf). **This is the 20th cheat-sheet set in
Glenn's collection and the first Performance Profiling set — there is no earlier 4-pack
for it.** It is the pick Phoenix made on 4 Dec 2026 after the FFmpeg + QA batch
("performance profiling" was the recommended next 4-pack; Glenn uploaded the 10-pack
instead).
**Absorbed:** 2026-12-04 (evening). Cross-stack reference (Android, C++/DSP, Python/FastAPI,
SQLite), 10 packs. Pack 10 (Master Index) is printed FIRST in the PDF (pp. 1–3), then
Packs 1–9 (2 pp each).
**Date/version:** **none printed** anywhere in the set. Era anchors from content only:
Compose compiler strong skipping mode (2.0+), Jetpack Macrobenchmark/Microbenchmark,
`ReportDrawnWhen`, sqlite-vec, Tracy, k6, pytest-benchmark. No version pins are printed
for any tool — every version in these notes is a real pin added by Phoenix, not the book's.
**How to use:** handbook content first, then a `→ Glenn` line where it touches his actual
code. "Call it by name" = the exact term/call to use in code and in prompts to coding agents.
**Layout note:** PDF text extraction is clean for Packs 1–9 (code blocks intact). Worst
scrambling: Pack 10 p. 1 gallery (4-column visual layout, reconstructed from the extracted
fragments) and a few two-column boxes (Pack 4 §2 LeakCanary box, Pack 8 §2). Where the
extraction interleaved columns, the notes below re-join them in reading order; nothing
material was unrecoverable.

---

## Pack map

| Pack | Title | One line |
| --- | --- | --- |
| 1 | Profiling Mindset, Metrics & Flamegraphs | p50/p95/p99 tail latency, sampling vs. tracing, reading flamegraphs, Amdahl's Law |
| 2 | Android Perfetto, Trace & Frame Jank | 16.6 ms VSYNC budget, UI vs. RenderThread, `androidx.tracing`, `dumpsys gfxinfo` |
| 3 | Android Startup & Baseline Profiles | TTID vs. TTFD, `ReportDrawnWhen`, ContentProvider audits, AOT Baseline Profiles, Macrobenchmark |
| 4 | Memory, GC, Native Heaps & Leaks | `dumpsys meminfo`, LeakCanary, heapprofd, tracemalloc, ASAN/LSAN, `onTrimMemory` |
| 5 | Real-Time C++ & Audio DSP (JUCE) | 2.67 ms audio budget, lock-free SPSC, Tracy/perf, SIMD cache locality, `ScopedNoDenormals` |
| 6 | Python, FastAPI & Async I/O Profiling | py-spy live flamegraphs, Scalene, asyncio slow-callback debug, `asyncio.to_thread` |
| 7 | SQLite, Room & sqlite-vec Profiling | `EXPLAIN QUERY PLAN`, covering indexes, WAL/PRAGMA tuning, FTS5, batch transactions |
| 8 | GPU, Compose, Shaders & Thermals | Layout Inspector skip counts, `@Immutable`, graphicsLayer deferral, GPU overdraw, PowerManager |
| 9 | Benchmarks, Load Tests & CI Gates | Warmup rules, Jetpack Microbenchmark, pytest-benchmark, k6 p95 SLAs, alloc budgets |
| 10 | Visual Gallery, Decoder & Master Index | 4-profiler visual gallery, 15-row bottleneck decoder, 3 Muse prompts, Top 10 Golden Rules |

**Cross-reference map (read these instead of re-learning):** Packs 2–4 and 8 overlap
Kotlin Android Pack 8 (Performance, Memory, StrictMode & Baseline Profiles) — this book
is the measurement half Kotlin Pack 8 only sketches. Pack 2/3/9 fill the Android Graphics
notes' "Gap 3 — NO performance measurement" (Macrobenchmark, Baseline Profiles, `dumpsys
gfxinfo`) but NOT `JankStats`/`FrameMetrics` (see §Corrections). Pack 9's CI-gate shape
is the performance twin of the QA notes' hermetic rule. Pack 5 is the profiling companion
to the C++/JUCE notes' audio-thread rules. Pack 7 is the query half of the SQL/SQLite
notes' indexing guidance. Pack 6 is the profiling half of the Python API notes' FastAPI
material.

---

## Pack 1 — Profiling Mindset, Metrics & Flamegraphs

### 1.1 The measure-first optimization loop

Never optimize by intuition. Loop: (1) **Baseline** — release build, p50/p95/p99;
(2) **Sample** — flamegraph / trace, CPU + off-CPU; (3) **Isolate** — widest plateau,
Amdahl's Law; (4) **Verify** — A/B benchmark, lock it in CI.

> Figure 1: always profile optimized release builds; debug builds distort hot paths by
> **3–10x** (book's range — unsourced, see §Corrections).

### 1.2 Reading flamegraphs & computing tail percentiles

Flamegraph rules:

- Y-axis = call-stack depth (bottom = entry, top = leaf function on CPU).
- X-axis = **alphabetical sort, NOT time**; WIDTH = % of total samples.
- Look for WIDE FLAT PLATEAUS at the top — high self-time = real hotspot.

```python
# Quick Python p50 / p95 / p99 latency summary from timings (ms)
def summarize(samples_ms: list[float]) -> dict:
    s = sorted(samples_ms)
    p = lambda q: s[min(len(s) - 1, int(len(s) * q))]
    return {"p50": p(0.50), "p95": p(0.95), "p99": p(0.99), "max": s[-1]}
```

**Call it by name:** `p` here is nearest-rank without interpolation — fine for a cheat
sheet, NOT numpy-compatible; do not compare its output against pytest-benchmark or k6
percentiles.

### 1.3 Sampling vs. tracing profilers

| Kind | Tools | Trade-off |
| --- | --- | --- |
| Sampling | `py-spy`, `perf`, `simpleperf` | Interrupts CPU at ~1 kHz with < 2% overhead |
| Tracing | `cProfile`, Perfetto slices | Records every call — exact counts, noisy on tiny loops |

### 1.4 CPU-bound vs. off-CPU / I/O-bound

A CPU flamegraph **hides threads sleeping on locks, disk, or SQLite**. If CPU is 15%
while latency is 800 ms, switch to an off-CPU / wall-clock trace to spot mutex
contention or I/O waits.

### 1.5 Core performance metrics & what they expose

| Metric | What it measures | Why averages lie |
| --- | --- | --- |
| p50 / p95 / p99 | Median and worst 5% / 1% tail latency | One 2 s GC pause hides inside a 20 ms mean |
| Self Time | Time directly in a function (not callees) | Shows the exact leaf loop burning CPU |
| Total Time | Self time + all child functions called | Shows high-level callers orchestrating work |
| Throughput (RPS) | Completed ops per second under load | Can look fine while p99 latency explodes |
| Alloc Rate (MB/s) | Bytes allocated per second | High alloc rate triggers constant GC pauses |

### 1.6 Amdahl's Law sanity check before optimizing

```
# Amdahl's Law: max speedup if you optimize fraction P of total runtime by factor S:
#   Speedup = 1 / ((1 - P) + P / S)
# Example: JSON parsing is only 10% (P=0.10) of a 500 ms request — making it
# INFINITELY fast saves at most 50 ms (1.11x total speedup!).
# Always attack the component consuming >= 40% of wall-clock time first.
```

**Golden rule:** never profile debug builds or emulators. Debug builds disable
R8/ProGuard, ART AOT, and C++ `-O3` inlining — turning trivial getters into fake
hotspots. Always profile release builds with symbols (`-g` / `profileable`) on real
target hardware.

**Call it by name — profiling fundamentals vocab:** Flamegraph (stacked bar chart,
bar width = % of sampled CPU/wall time); Self Time (time inside a function excluding
callees); Tail Latency / p99 (slowest 1% of requests or frames); Off-CPU Profiling
(time threads spend blocked on locks, disk, or network); Amdahl's Law (upper bound on
total speedup from the fraction optimized); Observer Effect (profiler overhead
distorting the timing of the code you measure).

→ **Glenn — every repo, LexiForge + TCS first:** this pack is the discipline behind
every audit finding that says "no measurement exists anywhere". LexiForge's graphics
audit (G1-1 drawWithCache invalidating per gesture frame), the QA audit (zero Turbine,
zero Flow-transition tests), and the 10-pack audit (X-M5–X-M8: no StrictMode, no
cold-start/frame/RSS measurement) are all Pack 1 violations — claims without baselines.
Before any perf PR: capture the baseline the way this pack teaches, or the PR proves
nothing.

---

## Pack 2 — Android Perfetto, Trace & Frame Jank

### 2.1 Android frame rendering pipeline (16.6 ms budget)

Every VSYNC tick triggers Choreographer on the UI Thread (Input → Animation →
Measure/Layout → Draw), hands a DisplayList to RenderThread, and submits GPU commands
to SurfaceFlinger. 16.6 ms at 60 Hz, 8.3 ms at 120 Hz. If UI Thread + RenderThread miss
the VSYNC deadline, the previous frame repeats (visible jank).

> Same 16.6 ms budget as Kotlin Pack 8 §8.1 — this pack adds the measurement half
> (Perfetto + `dumpsys gfxinfo`) that Kotlin Pack 8 only names.

### 2.2 Custom trace sections & instant ADB frame-jank capture

```kotlin
// 1. Add zero-overhead custom slices visible directly inside Perfetto!
import androidx.tracing.trace
fun parseEntries(raw: String) = trace("LexiForge.parseEntries") {
    json.decodeFromString<List<EntryDto>>(raw)
}
```

> The book's example literally names **LexiForge** — the set is tuned to Glenn's repos,
> not generic. `trace()` is `androidx.tracing.trace`; the slice shows up in Perfetto
> under the app's track.

```bash
# 2. Reset & dump exact frame-time percentiles from a connected device
adb shell dumpsys gfxinfo com.your.app reset
# (scroll your app for 10 seconds, then capture:)
adb shell dumpsys gfxinfo com.your.app framestats | head -n 45
```

**Manifest `<profileable>` tag** — add `<profileable android:shell="true" />` inside
`<application>` so Perfetto and Android Studio can profile non-debuggable release APKs
with full ART speed. (Without it, Perfetto won't attach to a release APK — Pack 10
decoder row.)

**Reading UI Thread vs. RenderThread:** long `Choreographer#doFrame` on Main =
Compose/layout/SQLite bug. Long `DrawFrame` on RenderThread = heavy shadows,
`saveLayer` alpha, or oversized Bitmaps.

### 2.3 Perfetto & ADB jank diagnostics cheat table

| Symptom in Perfetto | Root cause | Exact fix |
| --- | --- | --- |
| Long doFrame (Main) | Work on Main thread (DB, JSON, heavy Compose) | Move I/O to `Dispatchers.IO`; cache in `remember` |
| Orange/Red Runnable | CPU starved by background threads/LLM | Lower worker thread priority; cap thread pool |
| Long Uninterruptible Sleep | Blocking disk read or kernel I/O stall | Preload async; avoid synchronous prefs/files |
| Long DrawFrame | GPU overdraw, blur, or huge bitmap upload | Downsample with Coil; avoid `Modifier.blur` |
| Monitor Contention | Main thread waiting on a synchronized lock | Shorten critical section; use lock-free state |

### 2.4 Recording a clean Perfetto trace via ADB

```bash
# Capture a 10-second system trace (sched + gfx + view + app) directly over ADB
adb shell perfetto -o /data/misc/perfetto-traces/trace.pftrace -t 10s \
  sched freq idle am wm gfx view binder_driver hal dalvik

adb pull /data/misc/perfetto-traces/trace.pftrace .
# Open trace.pftrace in https://ui.perfetto.dev -- inspect Expected vs Actual Timeline!
```

**Perfetto tip — always check Expected Timeline vs. Actual Timeline:** in Perfetto UI,
expand the app's Actual Timeline track — green frames met VSYNC, red frames dropped.
Click any red frame to see whether the bottleneck was App Main Thread, RenderThread,
or SurfaceFlinger.

**Call it by name — Android frame & trace vocab:** Perfetto (system-wide Android
profiler: CPU scheduling, frames, memory, traces); VSYNC (display refresh pulse,
16.6 ms at 60 Hz, 8.3 ms at 120 Hz); RenderThread (translates DisplayLists into GPU
draw calls); `<profileable>` (manifest flag enabling release-mode profiling without
`debuggable=true`); `androidx.tracing` (lightweight API adding custom named slices to
Perfetto timelines); Janky Frame (any frame whose total draw time misses the current
VSYNC deadline).

→ **Glenn — LexiForge first, Vision-Engine second:** LexiForge is where this pack
lands hardest — graphics audit G1-1 (drawWithCache invalidating on every gesture
frame), G1-3 (Root Map labels as per-node composables re-laying out per pan/zoom
frame), and the orb's missing mic-RMS drive are all Perfetto-visible, and none has a
trace behind it yet. `trace("LexiForge.parseEntries")` is the exact shape to wrap the
lexicon JSON parse and the Root Map draw path. Vision-Engine second — but note the
caveat: this pack is Android-native; Flutter jank needs DevTools' timeline too, and
the book never mentions it. Pathfinder spoke third (GM sessions), IndiOSINT fourth.

---

## Pack 3 — Android Startup & Baseline Profiles

### 3.1 Cold start anatomy (TTID vs. TTFD)

A cold start creates a fresh OS process, runs `ContentProvider`s and
`Application.onCreate`, draws the first frame (TTID), and finishes loading initial
content (TTFD). Pipeline: Process Fork (Zygote + ClassLoad, DEX / ART AOT) →
`App.onCreate` (DI + Providers — **keep < 100 ms**) → TTID Frame (Splash / Skeleton)
→ TTFD Ready (`reportFullyDrawn()`, data interactive).

> Figure 1: `ContentProvider`s (like unused SDK initializers) execute BEFORE
> `Application.onCreate` — audit them ruthlessly.

### 3.2 Measuring cold start & signaling reportFullyDrawn()

```bash
# 1. Measure real cold-start time over ADB (force-stop clears process cache)
adb shell am force-stop com.your.app
adb shell am start-activity -W -n com.your.app/.MainActivity
# Watch TotalTime & WaitTime (target < 500ms on mid-range hardware)
```

> Same `< 500 ms` target as Kotlin Pack 8 §8.3 — this pack adds the `reportFullyDrawn`
> half and the Macrobenchmark test below.

```kotlin
// 2. Tell Android & Macrobenchmark exactly when real data is rendered (TTFD)
ReportDrawnWhen { uiState is HomeUiState.Loaded } // Jetpack Activity-Compose helper
```

**Why Baseline Profiles matter so much:** without one, ART interprets or JIT-compiles
Compose classes on first launch, causing **300–600 ms of startup stutter** (book's
range — unsourced). A Baseline Profile pre-compiles hot classes to native AOT at
install time.

**Warm vs. hot vs. cold start:** Cold = new process (worst case — benchmark this!).
Warm = process alive, Activity recreated. Hot = Activity brought from background
(< 100 ms).

### 3.3 Startup killers & high-impact fixes

| Startup killer | Why it hurts cold start | Hardened fix |
| --- | --- | --- |
| Heavy `Application.onCreate` | Blocks main thread before Activity launches | Defer non-critical init to background coroutine |
| Auto-init `ContentProvider`s | Third-party SDKs run synchronously at launch | Use Jetpack App Startup or lazy init |
| Sync Room / Prefs read | Disk I/O stalls first frame draw | Render skeleton immediately; collect Flow async |
| Missing Baseline Profile | JIT compiles Compose during first scroll | Generate `baseline-prof.txt` via Gradle plugin |
| Unminified release APK | Extra DEX classes slow classloading | Enable R8 `isMinifyEnabled = true` |

### 3.4 Jetpack Macrobenchmark cold-start test

```kotlin
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule val rule = MacrobenchmarkRule()
    @Test fun startupCompilation() = rule.measureRepeated(
        packageName = "com.your.app",
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.COLD,
        compilationMode = CompilationMode.Partial() // tests real Baseline Profile!
    ) { pressHome(); startActivityAndWait() }
}
```

> `CompilationMode.Partial()` is the detail that matters — it tests the real shipped
> Baseline Profile instead of full AOT. This is the test the Kotlin-lens audit's K2
> (CI never builds a minified release) and the 10-pack audit's X-M5–X-M8 (no
> cold-start measurement) are both asking for.

**Startup rule — audit the merged manifest for hidden ContentProviders:** open the
merged manifest (`build/intermediates/merged_manifest/`) and search for `<provider`.
Every library provider runs on the main thread before `Application.onCreate()` —
remove or lazily initialize anything not needed on frame 1.

**Call it by name — startup & AOT vocab:** TTID (Time To Initial Display — first
non-splash frame); TTFD (Time To Full Display — async content finishes via
`ReportDrawnWhen`); Baseline Profile (shipped AOT method list compiled by ART during
APK installation); Macrobenchmark (AndroidX library measuring real-app startup &
frame timing on device); ART AOT / JIT (ahead-of-time native compilation vs.
just-in-time runtime compilation); App Startup (Jetpack library consolidating multiple
`ContentProvider`s into one initializer).

→ **Glenn — LexiForge first, IndiOSINT second:** LexiForge cold start is the
unmeasured number behind K2 and X-M5 — GGUF model load + 933k-word lexicon + orb init,
all before first frame, with no Baseline Profile and no Macrobenchmark anywhere.
This pack's test is the first measurement to add. IndiOSINT second (vault load +
Room). Pathfinder spoke third. Vision-Engine / Tagger last — Flutter startup is Dart
AOT, not ART; Baseline Profiles don't apply there.

---

## Pack 4 — Memory, GC, Native Heaps & Leaks

### 4.1 Where memory actually lives (Java/Kotlin vs. native vs. GPU)

Android memory isn't just the JVM heap. Native Heap (C++/JNI, llama.cpp, Filament,
SQLite) and Graphics (textures, Skia) count toward total RSS and trigger the kernel
Low Memory Killer (LMK).

| Heap | Contents | Watch for |
| --- | --- | --- |
| JVM / ART Heap | Kotlin objects | GC pauses / OOM |
| Native Heap | C++ / GGUF / JNI | Invisible to JVM GC |
| Graphics / GPU | Bitmaps / shaders | Textures & buffers |
| Total PSS/RSS | `dumpsys meminfo` | LMK kill threshold |

> Figure 1: an app with 40 MB Java Heap and **800 MB Native Heap will still be killed
> by Android LMK on a 4 GB Moto G**. Cross-checks against Kotlin Pack 8's LMK rule
> (~600–900 MB RSS): 40 + 800 = 840 MB total, inside that band. The two books agree;
> neither measured it on Glenn's hardware.

### 4.2 Inspecting memory across Android (ADB) & Python (tracemalloc)

```bash
# 1. Android: inspect Java Heap, Native Heap, Graphics & Total PSS live
adb shell dumpsys meminfo com.your.app
```

```python
# 2. Python: pinpoint top RAM-allocating source lines with built-in tracemalloc
import tracemalloc
tracemalloc.start()
run_etl_pipeline()
for stat in tracemalloc.take_snapshot().statistics("lineno")[:5]:
    print(stat)
```

**LeakCanary (zero-config Android leak detector):** add
`debugImplementation("com.squareup.leakcanary:leakcanary-android:...")` — it watches
destroyed Activities/Fragments/ViewModels and dumps the exact shortest GC-root
reference chain. **Caveat: the book prints a literal `...` for the version** — no pin
is given anywhere. Real pin needed (LeakCanary 2.x line); do not copy the `...`.

**Memory churn vs. memory leak:** a leak grows forever until OOM. Churn allocates
thousands of short-lived objects per second (e.g. `Path()` inside Canvas) causing
frequent GC stop-the-world pauses — same shape as LexiForge G1-1 (fresh `Path()` per
edge per frame).

### 4.3 Memory profiling tools by stack

| Stack | Primary tool | What it catches |
| --- | --- | --- |
| Android Kotlin | LeakCanary + Memory Profiler | Retained Activity contexts, static listeners, GC churn |
| Android Native | heapprofd (Perfetto) / meminfo | C++/JNI malloc leaks, GGUF/Filament native bloat |
| C++ / JUCE | ASAN / LSAN / Valgrind | Heap use-after-free, buffer overflows, unfreed buffers |
| Python | tracemalloc / memray | Unbounded caches, large DataFrame/list copies |
| Web / JS | Chrome DevTools Heap Snapshot | Detached DOM nodes, unremoved event listeners |

> **Valgrind caveat:** Valgrind is Linux-only. TCS builds on Windows (MSVC/Clang)
> cannot use it, and it doesn't run on Android either — ASAN/UBSAN is the
> cross-platform path. The book lists it without that qualifier.

### 4.4 C++ ASAN/LSAN build flag & Android bitmap downsampling

```bash
# 1. C++ / CMake: enable AddressSanitizer + LeakSanitizer in CI test builds
cmake -B build-asan -DCMAKE_CXX_FLAGS="-fsanitize=address,undefined -fno-omit-frame-pointer -g"
cmake --build build-asan && ctest --test-dir build-asan --output-on-failure
```

```kotlin
// 2. Kotlin: reuse buffers & evict caches under OS memory pressure
override fun onTrimMemory(level: Int) {
    if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
        modelCache.evictAll(); System.gc()
    }
}
```

> `System.gc()` is a hint, not a command — same pattern as Kotlin Pack 8 §8.2.
> Calling it on trim is the book's advice, not a guarantee; the eviction is the part
> that matters.

**Native memory rule — always pair every native alloc with deterministic release:**
the JVM garbage collector does NOT know how big a native C++/Vulkan/GGUF allocation
is. Always release native handles in `Closeable.close()`, `DisposableEffect.onDispose`,
or `ViewModel.onCleared()` — never rely on `finalize()`.

**Call it by name — memory & GC vocab:** PSS (Proportional Set — app's private RAM
plus its proportional share of shared libraries); GC Root (live anchor — static field,
active thread — keeping a leaked object alive); Memory Churn (rapid temp allocations
triggering frequent GC pauses inside hot loops); heapprofd (Android Perfetto native
heap profiler tracking C++/JNI callstacks); ASAN / LSAN (compiler sanitizers catching
C++ memory corruption and leaks in tests); `onTrimMemory()` (OS callback telling the
app to drop caches before LMK kills it).

→ **Glenn — LexiForge first, Tagger second:** LexiForge is the LMK case study —
X-M2 (no `onTrimMemory`, GGUF engine never released on backgrounding, 491 MB–2.1 GB
models) is exactly this pack's Figure 1, and the book's `onTrimMemory` eviction is
the fix shape. Tagger second: the 141 MB Whisper model (B1, install-gated) and grid
thumbnails never EXIF-corrected (B2) are both native-heap pressure the book's
`meminfo` + heapprofd path would catch. IndiOSINT third (vault), TCS fourth (ASAN
build flag — the TCS audit's A-M1 use-after-free is ASAN-catchable, A-M2 heap allocs
on the audio thread are NOT).

---

## Pack 5 — Real-Time C++ & Audio DSP Profiling (JUCE)

### 5.1 The real-time audio thread budget (zero-glitch rule)

At 48 kHz with a 128-sample buffer, the audio callback has just **2.67 ms** total
(128 / 48000 = 2.667 ms — the book's number checks out). Any `malloc`,
`std::mutex`, file I/O, or syscall on the audio thread causes audible clicks and
XRUNs. Pipeline: Audio IRQ (128 samples @ 48k, 2.67 ms hard limit) → Lock-Free Q
(SPSC RingBuffer, atomics only) → DSP Kernel (SIMD / SoA data, zero malloc/lock) →
Tracy / perf (flamegraph + zones, verify < 50% CPU).

> Cross-check: the C++/JUCE notes say **2.6 ms** for the same budget — same rule,
> this book is more precise. The "< 50% CPU" target is the book's rule of thumb
> (~1.33 ms of the 2.67 ms budget).

> Figure 1: never profile with ASAN enabled — run ASAN for correctness tests, then
> benchmark pure `-O3 -DNDEBUG` Release builds. (Matches the TCS audit: A-M1 is
> ASAN-catchable, A-M2 is NOT — ASAN and benchmarking are separate runs.)

### 5.2 Linux perf flamegraph & Tracy real-time zone instrumentation

```bash
# 1. Linux perf: sample C++ release binary with DWARF call stacks (zero code changes)
perf record -F 999 -g --call-graph dwarf -- ./build/Release/dsp_bench
perf report --stdio --sort=dso,symbol | head -n 30
```

> `perf` is Linux-host. **On Android it is `simpleperf`** (Pack 1 names it) — the
> book never says this; don't try to run `perf` on the Moto G.

```cpp
// 2. Tracy Profiler: nanosecond real-time frame/audio-block timeline
void AudioEngine::processBlock(juce::AudioBuffer<float>& buf) {
    ZoneScopedN("DSP::processBlock"); // lock-free ~15ns timestamp marker
    renderSynthVoices(buf);
}
```

> Tracy is NEW to Glenn's notes — neither the C++/JUCE notes nor any audit mentions
> it. `ZoneScopedN` is the call to use; the "~15 ns" marker cost is the book's
> unsourced figure.

**Forbidden on the audio thread:** zero `new` / `delete` / `std::vector::push_back`,
zero `std::mutex::lock` (use `try_lock` or lock-free SPSC queues), zero logging,
zero OS file/network syscalls.

**Data-oriented cache locality (SoA vs. AoS):** iterating contiguous `float[]` arrays
(Structure of Arrays) lets the CPU prefetcher and SIMD (SSE/AVX/NEON) process 4–8
samples per cycle instead of stalling on pointer chasing.

### 5.3 C++ & DSP profiling tools cheat table

| Tool | Platform | Best for |
| --- | --- | --- |
| Tracy Profiler | Win / Linux / Mac | Real-time frame/audio-block timelines, lock contention, plot graphs |
| Linux perf | Linux / WSL | Hardware PMU counters (cache misses, branch mispredicts, IPC) |
| Visual Studio / ETW | Windows | Sampling CPU + thread scheduling on Windows DAW builds |
| Google Benchmark | Cross-platform | Nanosecond C++ microbenchmarks with `DoNotOptimize()` |
| Compiler Explorer | Web / Local | Checking if `-O3` auto-vectorized the inner DSP loop |

### 5.4 Preventing dead-code elimination in C++ microbenchmarks

```cpp
// Google Benchmark: prevent the compiler from deleting the loop you are timing!
static void BM_BiquadFilter(benchmark::State& state) {
    std::vector<float> buf(1024, 0.5f);
    Biquad filter;
    for (auto _ : state) {
        filter.process(buf.data(), buf.size());
        benchmark::DoNotOptimize(buf.data());
        benchmark::ClobberMemory();
    }
}
BENCHMARK(BM_BiquadFilter);
```

**DSP profiling rule — check denormal floats & hardware cache misses:** tiny
subnormal floats (`1e-38f`) in decaying reverb/filter tails can slow x86/ARM CPUs by
**10x** (book's figure — unsourced, but the standard claim). Always enable
`juce::ScopedNoDenormals` inside `processBlock()` and measure L1/LLC cache misses
with `perf stat`.

**Call it by name — C++ & DSP performance vocab:** XRUN / Glitch (audio buffer
underrun when DSP misses its real-time callback deadline); Lock-Free SPSC
(Single-Producer Single-Consumer ring buffer safe between UI & audio threads);
Denormal Float (subnormal floating-point number causing massive CPU pipeline
stalls); SIMD / AVX / NEON (Single Instruction Multiple Data — vectorizing 4–8
floats per CPU cycle); Cache Miss L1/L3 (CPU stall, ~100+ cycles, fetching scattered
memory from main RAM); `DoNotOptimize()` (benchmark barrier stopping `-O3` from
optimizing away tested code).

→ **Glenn — TCS first, by a mile, and essentially alone:** Pack 5 is the profiling
companion to the TCS audit's two majors — A-M1 (VintageSampler use-after-free race,
ASAN-catchable) and A-M2 (heap allocations on the audio thread every block, NOT
ASAN-catchable). Tracy + `perf stat` + Google Benchmark are all new tooling for TCS;
none appears in the C++/JUCE notes. Secondary fit only: LexiForge's native GGUF
(llama.cpp via JNI) could be `perf`/`simpleperf`-profiled the same way, but the
book's DSP focus is JUCE. The vault has no C++ DSP — **no Godot-side fit for this
pack at all**.

---

## Pack 6 — Python, FastAPI & Async I/O Profiling

### 6.1 Finding slow Python: CPU vs. event-loop starvation

In FastAPI/asyncio, one synchronous `requests.get()`, heavy regex, or unindexed
SQLite query inside an `async def` route freezes every concurrent request on the
event loop. Pipeline: Live Attach (`py-spy top/record`, zero code change) →
Event Loop (asyncio debug, catch sync stalls) → Line Profile (Scalene / cProfile)
→ Scale Out (`to_thread` / workers, clean async I/O).

> Figure 1: use py-spy first in production/staging — it samples Python stacks from
> outside the process with **~1% overhead** (book's figure — unsourced).

### 6.2 Zero-overhead py-spy flamegraphs & event-loop stall detection

```bash
# 1. Attach py-spy to a running FastAPI / Python PID and save a live flamegraph
py-spy record -o flame.svg --pid 12345 --duration 30 --rate 250
py-spy top --pid 12345 # live htop-style Python function monitor
```

```python
# 2. Catch blocking calls (>100ms) inside asyncio event loops during dev/CI
import asyncio
loop = asyncio.get_running_loop()
loop.set_debug(True)
loop.slow_callback_duration = 0.05 # logs warning for any callback > 50ms!
```

**`def` vs. `async def` in FastAPI:** FastAPI runs plain `def` endpoints in an
AnyIO threadpool automatically — great for sync SQLite/FFmpeg/CPU work. Use
`async def` ONLY when all I/O inside is truly async (or wrapped in
`asyncio.to_thread`).

**Scalene — CPU + memory + native C time:** unlike `cProfile`, Scalene separates
Python CPU time from native C/NumPy/SQLite time and highlights exact
memory-leaking lines side-by-side.

### 6.3 Python profiling toolkit cheat table

| Tool | Overhead | Best use case |
| --- | --- | --- |
| py-spy | Very low (~1%) | Production flamegraphs, stuck processes, native C-extension stacks |
| Scalene | Low (~10%) | Line-level Python vs. C CPU time + per-line RAM allocation |
| cProfile + snakeviz | High (2–4x) | Exact call counts & cumulative times in local micro-runs |
| memray | Low | Native + Python heap flamegraphs for ETL / data pipelines |
| asyncio debug | Dev only | Pinpointing sync code accidentally blocking the FastAPI event loop |

> Overhead figures are the book's unsourced ranges. Direction is right (py-spy <
> Scalene < cProfile); don't quote the percentages as measured.

### 6.4 Offloading CPU / blocking I/O safely in FastAPI

```python
# Never block an async FastAPI route with sync FFmpeg, SQLite, or GGUF calls!
@app.post("/transcribe")
async def transcribe(path: str):
    # Offload blocking call to worker thread so health checks & other routes stay fast
    result = await asyncio.to_thread(run_whisper_sync, path)
    return {"text": result}

# Uvicorn worker sizing rule of thumb:
# I/O-bound API: workers = (2 * CPU_cores) + 1   |   Local LLM hub: workers = 1 (RAM cap)
```

> The `/transcribe` + `run_whisper_sync` example is Tagger/Whisper-shaped — the book
> is tuned to Glenn's stacks. The worker rule matches his hub: the local LLM hub
> runs one worker because a GGUF model eats the RAM (the `(2 * cores) + 1` half is
> the gunicorn formula, commonly applied to uvicorn — fine as a rule of thumb).

**FastAPI rule — never put sync network or heavy disk loops inside `async def`:**
if you call `time.sleep()`, `requests.get()`, or `subprocess.run()` inside an
`async def` endpoint, the entire Uvicorn worker stops accepting requests until it
finishes. Use `httpx.AsyncClient`, `asyncio.to_thread()`, or a plain `def` route.

**Call it by name — Python profiling vocab:** py-spy (sampling profiler written in
Rust that inspects running Python processes externally); Event-Loop Starvation
(blocking an asyncio thread so all concurrent coroutines stall); GIL (Global
Interpreter Lock — CPython mutex limiting pure-Python bytecode to 1 CPU core per
process); `asyncio.to_thread()` (runs blocking sync functions on a threadpool without
stalling the loop); cProfile (built-in deterministic tracer counting every Python
function call); Scalene (line-level profiler separating Python time, C/native time,
and memory).

→ **Glenn — vault first, Tagger second, Pathfinder hub third:** the vault's MCP
server + FastAPI hub is the live `async def` surface — a sync FFmpeg or GGUF call in
a route freezes the whole hub, and `py-spy record --pid` is how you catch it without
restarting. Tagger second (Python suite + FFmpegKit argv calls are all sync work
that belongs in `to_thread` or plain `def`). Pathfinder hub third (Ollama client
calls). LexiForge fourth (ETL only — `py-spy`/`memray` for the lexicon build).
Vision-Engine last (Python renamer scripts, no server).

---

## Pack 7 — SQLite, Room & sqlite-vec Profiling

### 7.1 Reading EXPLAIN QUERY PLAN (SCAN = danger, SEARCH = fast)

Whenever a Room or Python SQLite query feels slow, prefix it with
`EXPLAIN QUERY PLAN`. Any `SCAN table` on a large table means SQLite is reading
every single row from disk. Pipeline: Explain Plan (spot full SCANs) → Add Index
(composite / covering, SEARCH USING INDEX) → Tune PRAGMA (WAL + `cache_size`, zero
reader locks) → Batch Writes (single transaction, 100x faster inserts).

> Figure 1: wrapping 1,000 inserts in ONE BEGIN/COMMIT transaction turns 10 seconds
> of fsync stalls into 15 milliseconds. Direction is right (autocommit fsync per row
> is the classic SQLite trap); the exact 10 s → 15 ms is the book's unmeasured
> illustration, not a benchmark.

### 7.2 Diagnosing full scans & tuning SQLite PRAGMAs

```sql
-- 1. Check query plan (look for SEARCH USING COVERING INDEX, never SCAN!)
EXPLAIN QUERY PLAN
SELECT id, title FROM entries WHERE user_id = ? ORDER BY updated_at DESC LIMIT 20;

-- Fix: composite index matching WHERE equality first, then ORDER BY column!
CREATE INDEX idx_entries_user_updated ON entries(user_id, updated_at DESC);

-- 2. High-performance local SQLite PRAGMAs (Python / Android)
PRAGMA journal_mode = WAL;          -- concurrent readers + writers
PRAGMA synchronous = NORMAL;        -- safe with WAL, 3-5x faster commits
PRAGMA temp_store = MEMORY;         -- keep sort/group temp tables in RAM
```

> `synchronous = NORMAL` with WAL is the standard safe pairing (the SQL/SQLite notes
> agree). The "3–5x faster commits" is the book's unsourced range.

**Eliminate N+1 queries in loops:** running 1 query to fetch 200 IDs and then 200
queries inside a `for` loop destroys latency. Use a single JOIN, `WHERE id IN (...)`,
or Room `@Relation`.

**FTS5 & sqlite-vec performance:** use FTS5 for sub-millisecond full-text prefix
search instead of `LIKE '%term%'` (which forces a full SCAN). For sqlite-vec,
pre-filter metadata or cap k to keep KNN latency under **20 ms** (book's target —
unsourced, treat as a budget to verify, not a measured figure).

### 7.3 SQLite & Room performance patterns

| Slow pattern | Why it's slow | Fast replacement |
| --- | --- | --- |
| `LIKE '%word%'` | Leading wildcard defeats B-Tree index | Use FTS5 `MATCH 'word*'` virtual table |
| Autocommit loop | Every INSERT triggers a disk `fsync()` | Wrap batch in `db.withTransaction { }` |
| `SELECT *` on blobs | Reads huge binary columns unnecessarily | Project only needed columns + covering index |
| Unindexed foreign key | Parent DELETE scans entire child table | Add `@Index` on every FK column in Room |
| Default rollback journal | Writers block all concurrent readers | Enable `PRAGMA journal_mode = WAL` |

### 7.4 Room index annotation & query timing hook

```kotlin
// 1. Room composite index matching WHERE + ORDER BY
@Entity(
    tableName = "entries",
    indices = [Index(value = ["userId", "updatedAt"],
                     orders = [Index.Order.ASC, Index.Order.DESC])]
)
data class EntryEntity(@PrimaryKey val id: Long, val userId: String, val updatedAt: Long)

// 2. Debug-only slow-query logger on RoomDatabase.Builder
if (BuildConfig.DEBUG) setQueryCallback({ sql, args -> Log.v("RoomSQL", "$sql $args") }, executor)
```

**SQLite rule — always index foreign keys & run ANALYZE after bulk ETL:** SQLite
does NOT auto-index foreign key columns, and its query planner uses table statistics
collected by `ANALYZE`. After bulk Python ETL imports (like dictionary or ontology
builds), run `PRAGMA optimize; ANALYZE; VACUUM;` before shipping the DB.

> **VACUUM caveat:** build-time only. VACUUM rewrites the entire file — never run
> it on-device at runtime against a shipped read-only asset (LexiForge lexicon,
> IndiOSINT vault). The book's sentence is about the build pipeline, but it doesn't
> say so.

**Call it by name — database profiling vocab:** `EXPLAIN QUERY PLAN` (SQLite
diagnostic showing whether a query uses an index or full table scan); Covering Index
(index containing all queried columns, so SQLite never touches the main table);
N+1 Query Problem (fetching N parent rows then issuing N extra queries inside a
loop); WAL / Write-Ahead Log (journal mode allowing simultaneous readers while a
writer commits); FTS5 (SQLite's built-in inverted full-text search index — the book
claims 100x faster than `LIKE`, unsourced); `PRAGMA optimize` (lightweight command
updating SQLite planner stats before closing DB).

→ **Glenn — LexiForge first, IndiOSINT second, Tagger third:** LexiForge first —
the 933k-word Room lexicon, FTS5, and K6 (Room v1, no migration infra) are exactly
this pack's surface; `EXPLAIN QUERY PLAN` + the slow-query callback belong on the
lexicon queries, and the FTS5-vs-`LIKE` row is the search path. IndiOSINT second —
the RAG FTS5-first decision and the PR-N Drift-vault-vs-JSON decision are this
pack's argument in code form. Tagger third — the audit's headline (NO Drift/SQLite
store exists, JSON + SharedPreferences only, linear scans) is the anti-pattern this
pack fixes; the book is the case for the Drift vault. Pathfinder hub fourth
(chronicle SQLite/WAL). Vision-Engine last (no SQLite store in the current stack).

---

## Pack 8 — GPU, Compose, Shaders & Thermals

### 8.1 Compose recomposition & GPU overdraw pipeline

Compose runs three phases: Composition (what) → Layout (where) → Draw (pixels).
Deferring animated state reads to Layout/Draw lambdas skips the two most expensive
phases completely. Pipeline: Composition (`@Immutable` state, skip unchanged UI) →
Layout (`offset { IntOffset }`, skip composition) → Draw / GPU (`drawWithCache`, zero
per-frame GC) → Thermals (PowerManager, prevent throttling).

> Figure 1: passing `() -> Float` lambdas into `graphicsLayer` or `onDrawBehind`
> avoids recomposing parent trees at 60/120 fps. This is the fix shape for LexiForge
> G1-1 (drawWithCache invalidating on every gesture frame because it reads live
> gesture state) and G1-3 (per-node composables re-laying out per pan/zoom frame) —
> read the state inside the draw lambda, not in composition.

### 8.2 Fixing Compose unstable classes & thermal throttling listeners

```kotlin
// 1. Compose stability: standard List<T> is UNSTABLE! Wrap or annotate @Immutable
@Immutable
data class FeedUiState(val title: String, val items: List<Item>) // enables skipping

// 2. React to Android thermal pressure before the OS slashes CPU/GPU clocks in half!
val pm = context.getSystemService(PowerManager::class.java)
pm.addThermalStatusListener { status ->
    val throttled = status >= PowerManager.THERMAL_STATUS_MODERATE
    renderer.setTargetFps(if (throttled) 30 else 60)
}
```

> `addThermalStatusListener` is API 29+ — the book doesn't state the level. The
> `THERMAL_STATUS_MODERATE` threshold is the book's choice, not an OS default.

**Compose compiler metrics & Layout Inspector:** enable Compose compiler reports or
open Android Studio Layout Inspector to see live Recomposition vs. Skipped counts
next to every composable — high counts on static items mean an unstable parameter.

**GPU overdraw & offscreen layer costs:** enable Debug GPU Overdraw in Developer
Options. Stacking opaque full-screen backgrounds, heavy `Modifier.blur`, or nested
`CompositingStrategy.Offscreen` layers starves mobile tile-based GPUs.

### 8.3 GPU, Compose & thermal bottlenecks

| Bottleneck | How to spot it | Exact fix |
| --- | --- | --- |
| Unstable List / Lambda | Layout Inspector shows 0 skips | Use `@Immutable` / `kotlinx.collections.immutable` |
| Missing LazyColumn Key | Entire list recomposes on insert | Always pass `items(list, key = { it.id })` |
| Animated State in Parent | 60 fps recomposition storm | Read state inside `Modifier.graphicsLayer { }` |
| Heavy AGSL / Shadow Blur | Long RenderThread DrawFrame | Bake static glows; simplify fragment math |
| Sustained Thermal Spike | FPS drops from 60 → 22 after 3 min | Listen to PowerManager; cap FPS & threads |

### 8.4 Deferring state reads to the draw/graphicsLayer phase

```kotlin
// BAD: reading scrollOffset.value here recomposes the whole Header every pixel!
// GOOD: pass lambda into graphicsLayer -- skips Composition AND Layout!
Box(
    Modifier.graphicsLayer {
        translationY = scrollOffsetProvider() * 0.5f
        alpha = (1f - scrollOffsetProvider() / 400f).coerceIn(0f, 1f)
    }
)
```

**GPU rule — profile on real mobile GPUs (Mali / Adreno / PowerVR), never desktop:**
desktop GPUs hide massive fragment shader and overdraw costs. Budget mobile GPUs
(like Moto G) are fill-rate and memory-bandwidth bound — cut redundant background
fills, downsample textures, and throttle gracefully on thermal warnings.

**Call it by name — GPU & thermal vocab:** Recomposition Skipping (Compose
optimization skipping functions whose inputs are stable & unchanged); Strong Skipping
Mode (Compose 2.0+ compiler mode making lambdas & more classes skippable); GPU
Overdraw (drawing the same screen pixel multiple times in a single frame); Fill-Rate
Bound (GPU bottlenecked by per-pixel shader work rather than vertex count); Thermal
Throttling (OS lowering CPU/GPU clock frequencies to keep device skin cool);
`graphicsLayer { }` (modifier applying alpha/scale/translation directly in the Draw
phase).

→ **Glenn — LexiForge first, Vision-Engine second (with a caveat):** LexiForge
first — the orb's AGSL glow (Q2, zero AGSL repo-wide, minSdk 26 so the gradient
fallback is load-bearing), the Root Map `drawText` labels (Q3), and G1-1/G1-3 are
all Pack 8 rows. Vision-Engine second for the GPU-overdraw and thermal halves —
but the Compose halves (`@Immutable`, `graphicsLayer`, Layout Inspector) do NOT
apply to its Flutter UI, and the book never mentions Flutter DevTools. Tagger
fourth (Flutter orb, same caveat — and its orb has no mic-RMS drive either, M1).
Pathfinder spoke third, IndiOSINT last.

---

## Pack 9 — Microbenchmarks, Load Testing & CI Perf Gates

### 9.1 Benchmarking & regression-gate architecture

A single timing check on a shared GitHub Actions runner is noisy. Use proper warmup
iterations, compare median/p95 ratios, run heavy benchmarks on dedicated/nightly
jobs, and fail PRs only on clear regressions. Pipeline: Warmup (JIT / cache prime,
discard cold runs) → Measure (N iterations, record p50 & p95) → Load Test (k6 /
Locust, concurrency curve) → CI Trend (baseline compare, alert > 15% drift).

> Figure 1: never compare a cold first run against a warmed-up run — always warm
> caches and JIT before recording.

### 9.2 pytest-benchmark (Python) & k6 load test script

```python
# 1. Python pytest-benchmark: saves JSON baseline & fails on >20% slowdown
def test_rhyme_index_lookup(benchmark):
    result = benchmark(index.find_rhymes, "sovereign")
    assert len(result) > 0
# Run: pytest --benchmark-save=main && pytest --benchmark-compare=main --benchmark-compare-fail=mean:20%
```

> The example is LexiForge-shaped (`find_rhymes`, `"sovereign"`) — tuned to his
> repos again. The 20% figure is the book's CI-gate choice; see the threshold spread
> in §Corrections.

```js
// 2. k6 load test (load.js): 20 virtual users, fail CI if p95 > 150ms or errors > 1%
import http from 'k6/http'; import { check } from 'k6';
export const options = { vus: 20, duration: '30s',
    thresholds: { http_req_duration: ['p(95)<150'], http_req_failed: ['rate<0.01'] } };
export default () => check(http.get('http://127.0.0.1:8787/health'), { '200': r => r.status === 200 });
```

> **Port caveat:** `8787` is the vault's production REST port (QA notes: the smoke
> test binds 18787, not production 8787). Run k6 against a test instance on a test
> port, never the production hub.

**Microbenchmark pitfalls (JIT & dead code):** without warmup, JVM/V8 measures
interpreter speed instead of JIT. Without consuming the return value, C++/JVM
compilers delete the entire benchmarked loop.

**Dedicated hardware vs. shared cloud runners:** shared GitHub Actions VMs vary
**±10–15%** due to noisy neighbors (book's range — unsourced). Use instruction
counts / allocations on shared CI, or set a realistic **20–25%** regression
threshold and run tight latency checks on pinned local hardware.

### 9.3 Benchmarking & load-testing tools by stack

| Tool | Stack | Best for |
| --- | --- | --- |
| Jetpack Microbenchmark | Android / Kotlin | Tight CPU/alloc loops on device with clock locking |
| Jetpack Macrobenchmark | Android / Kotlin | Cold startup, scroll jank & Baseline Profile verification |
| pytest-benchmark | Python | Comparing ETL/parser speed across commits in CI |
| Google Benchmark | C++ / JUCE | Nanosecond DSP kernel throughput & SIMD verification |
| k6 / Locust | HTTP / FastAPI | Sustained concurrent RPS & p95/p99 threshold gates |

### 9.4 Jetpack Microbenchmark (Android) with allocation tracking

```kotlin
@RunWith(AndroidJUnit4::class)
class ParserBenchmark {
    @get:Rule val benchmarkRule = BenchmarkRule()
    @Test fun parseKmlHotPath() {
        val sample = loadFixture("trail.kml")
        benchmarkRule.measureRepeated {
            val pts = parseKmlPoints(sample)
            if (pts.isEmpty()) error("unreachable") // prevents dead-code elimination
        }
    }
}
```

> The example is Atlas-shaped (`parseKmlPoints`, `trail.kml`) — the third tuned
> example in the set. `error("unreachable")` is the dead-code-elimination guard,
> the JVM equivalent of Pack 5's `DoNotOptimize()`.

**CI perf rule — lock clocks or track allocations to beat noisy runners:**
wall-clock milliseconds fluctuate on shared cloud VMs, but heap allocation counts,
SQLite query counts, and `EXPLAIN QUERY PLAN` assertions are 100% deterministic —
make those hard PR blockers and track wall-clock p95 on nightly trends.

> This is the performance twin of the QA notes' hermetic rule (tests use socketpair
> + mocked Ollama/TCS, no live connections) and the Git/CI-CD notes' honest-gate
> shape: deterministic metrics gate PRs, noisy metrics trend nightly. It is also the
> direct answer to the LexiForge QA audit's "no release-variant gate" gap — the gate
> belongs in CI, not in a developer's head.

**Call it by name — benchmarking & load vocab:** Warmup Phase (initial unmeasured
iterations that prime JIT compilers and CPU caches); Dead-Code Elimination (compiler
deleting benchmark work whose result is never observed); Noisy Neighbor (co-located
cloud VM stealing CPU cycles and skewing CI timings); Threshold Gate (automated
pass/fail SLA, e.g. `p(95)<150ms`, inside k6 or pytest); Allocation Budget
(deterministic test asserting zero or bounded heap allocations per op); Soak Test
(long-running load test exposing slow memory leaks and thermal drift).

→ **Glenn — vault first, LexiForge second, TCS third:** the vault first — 227 tests
already pass and the CI workflow exists, so pytest-benchmark for ETL/parser speed
and k6 for the MCP/REST surface slot straight into the honest-gate shape; the
deterministic-metrics rule (alloc/query counts as hard blockers) is the one to adopt
first. LexiForge second (Macrobenchmark cold start from Pack 3 + Microbenchmark
lexicon parse). TCS third (Google Benchmark DSP kernels — new tooling, pairs with
Pack 5). Tagger fourth (pytest-benchmark on the 64/64 Python suite). IndiOSINT
fifth, Pathfinder sixth, Vision-Engine seventh (Python pytest-benchmark only).

---

## Pack 10 — Visual Gallery, Decoder & Master Index

### 10.1 Visual profiling gallery (pick the right profiler)

Four panels, each mapped to packs:

1. **CPU Flamegraph & Perfetto** (Packs 1, 2, 3) — wide top plateaus = real CPU
   hotspots; verify on release builds. Visual: `main() / Choreographer#doFrame`
   with a HOT PLATEAU (self time).
2. **Memory, Native Heap & DSP** (Packs 4, 5) — `meminfo` / heapprofd, LeakCanary +
   tracemalloc, Tracy / Linux perf. Catch native GGUF/JNI leaks, GC churn & audio
   XRUNs. Visual: 2.67 ms lock-free DSP.
3. **Python Async & SQLite Plans** (Packs 6, 7) — py-spy + Scalene,
   `asyncio.to_thread()`, `EXPLAIN QUERY PLAN`, WAL + covering index. Eliminate
   event-loop stalls, full table SCANs & N+1 loops.
4. **GPU, Thermals & CI Gates** (Packs 8, 9) — `@Immutable` + `graphicsLayer`,
   PowerManager thermal, Macrobenchmark + pytest-benchmark + k6 p(95). Lock in
   zero-regression budgets across mobile & backend CI.

### 10.2 "What do I call that?" 15-row bottleneck decoder

| Performance symptom you see | Exact profiler / fix | Pack |
| --- | --- | --- |
| Average latency looks fine, users report freezes | Measure p95 / p99 tail latency, not mean | 1 |
| Low CPU % (15%) yet request takes 900 ms | Off-CPU / wall-clock trace (lock or I/O wait) | 1 |
| Scroll drops frames on Android device | Perfetto + `dumpsys gfxinfo framestats` | 2 |
| Perfetto won't attach to release APK | Add `<profileable android:shell="true"/>` | 2 |
| First launch takes > 1.2 s and stutters | Ship ART Baseline Profile + defer init | 3 |
| Android kills app with only 40 MB Java Heap | Check Native Heap (GGUF/JNI) in `meminfo` | 4 |
| Audio clicks / XRUNs in JUCE DAW callback | Remove malloc / mutex + add `ScopedNoDenormals` | 5 |
| C++ benchmark claims 0.001 ns (impossible!) | Dead-code elimination: use `DoNotOptimize()` | 5 |
| All FastAPI routes freeze during 1 slow job | Sync call inside `async def`: use `to_thread()` | 6 |
| Need live Python CPU trace without restart | Attach `py-spy record --pid <PID>` | 6 |
| SQLite search takes 600 ms on 100k rows | `EXPLAIN QUERY PLAN` → replace SCAN / use FTS5 | 7 |
| Bulk SQLite insert takes 15 seconds | Wrap in 1 transaction + `PRAGMA journal_mode=WAL` | 7 |
| Compose LazyColumn recomposes every frame | Add `key = { it.id }`, `@Immutable` & `graphicsLayer` | 8 |
| FPS collapses from 60 to 20 after 3 minutes | Thermal throttling: listen to PowerManager | 8 |
| CI latency tests flake on shared GitHub VMs | Gate on alloc/query counts + 20% p95 margin | 9 |

> Same 15-row count as the Kotlin 10-pack's decoder — and the CI row adds a fourth
> threshold number (20% p95 margin) to the spread in §Corrections.

### 10.3 Copy-ready Muse profiling prompt templates

**TEMPLATE A — Android startup, jank & 4 GB RAM audit (Packs 2, 3, 4, 8):**
"Profile this Android module for 60fps on a 4 GB Moto G: ensure `<profileable
android:shell='true'/>` is set, move `Application.onCreate` work off Main, annotate
Compose UI state classes `@Immutable` with LazyColumn keys, defer animated reads into
`graphicsLayer`/`drawWithCache`, and add `onTrimMemory` + PowerManager thermal
throttling."

**TEMPLATE B — Python FastAPI + SQLite query optimization (Packs 6, 7, 9):**
"Audit this FastAPI + SQLite backend for latency: move any blocking calls out of
`async def` via `asyncio.to_thread`, enable WAL + `synchronous=NORMAL`, run `EXPLAIN
QUERY PLAN` on all hot queries to eliminate full SCANs with composite covering
indexes or FTS5, and add a pytest-benchmark + k6 p(95)<150ms gate."

**TEMPLATE C — Real-time C++ / JUCE audio thread hardening (Packs 4, 5, 9):**
"Audit `processBlock()` for real-time audio safety: eliminate all heap allocations,
locks, and syscalls on the audio thread (use lock-free SPSC ring buffers), add
`juce::ScopedNoDenormals`, instrument hot DSP paths with Tracy `ZoneScopedN`, and add
a Google Benchmark test using `DoNotOptimize()` on `-O3` Release builds."

### 10.4 Complete 10-pack master index (quick-jump map)

Pack 1: Profiling Mindset, Metrics & Flamegraphs — p50/p95/p99 tail latency,
sampling vs. tracing, reading flamegraphs & Amdahl's Law. Pack 2: Android Perfetto,
Trace & Frame Jank — 16.6 ms VSYNC budget, UI vs. RenderThread, `androidx.tracing` &
`dumpsys gfxinfo`. Pack 3: Android Startup & Baseline Profiles — TTID vs. TTFD,
`ReportDrawnWhen`, ContentProvider audits, AOT Baseline Profiles & Macrobenchmark.
Pack 4: Memory, GC, Native Heaps & Leaks — `dumpsys meminfo`, LeakCanary, heapprofd,
tracemalloc, ASAN/LSAN & `onTrimMemory`. Pack 5: Real-Time C++ & Audio DSP (JUCE) —
2.67 ms audio budget, lock-free SPSC, Tracy/perf, SIMD cache locality &
`ScopedNoDenormals`. Pack 6: Python, FastAPI & Async I/O Profiling — py-spy live
flamegraphs, Scalene, asyncio slow-callback debug & `asyncio.to_thread`. Pack 7:
SQLite, Room & sqlite-vec Profiling — `EXPLAIN QUERY PLAN`, covering indexes,
WAL/PRAGMA tuning, FTS5 & batch transactions. Pack 8: GPU, Compose, Shaders &
Thermals — Layout Inspector skip counts, `@Immutable`, `graphicsLayer` deferral, GPU
overdraw & PowerManager. Pack 9: Benchmarks, Load Tests & CI Gates — warmup rules,
Jetpack Microbenchmark, pytest-benchmark, k6 p95 SLAs & alloc budgets. Pack 10:
Visual Gallery, Decoder & Master Index — 4-profiler visual gallery, 15-row
bottleneck decoder, 3 Muse prompts & Top 10 Golden Rules.

### 10.5 Top 10 Golden Rules

1. Measure Before Guessing — capture a baseline flamegraph before touching code.
2. Profile Release Builds Only — never benchmark debug APKs or `-O0`/ASAN binaries.
3. Track p95/p99, Not Mean — averages hide GC spikes and lock stalls.
4. Check Off-CPU Waits — low CPU + high latency = mutex, disk, or network wait.
5. Watch Native & GPU RAM — LMK kills apps on total RSS, not just Java Heap.
6. Zero Allocs on Hot Loops — keep audio callbacks & Canvas draws allocation-free.
7. Never Block asyncio — offload sync work from FastAPI `async def` via `to_thread`.
8. Kill SQLite Table SCANs — verify every hot query with `EXPLAIN QUERY PLAN`.
9. Ship Baseline Profiles — pre-compile Compose hot paths for instant cold starts.
10. Gate Deterministic Metrics — block CI on alloc/query regressions + nightly p95.

---

## Corrections, caveats & gaps (read before trusting a number)

1. **Unsourced ranges throughout — the same Gemini-cheat-sheet pattern as the
   Kotlin 10-pack.** The book states precise-looking numbers with no source, no
   device, and no measurement behind them. Treat every one as guidance / a budget to
   verify, never as a fact about Glenn's apps: debug builds "distort hot paths by
   3–10x" (P1); cold-start cut "30–50%" (P3); "300–600 ms of startup stutter"
   without a Baseline Profile (P3); 1,000 inserts "10 seconds → 15 milliseconds"
   (P7); FTS5 "100x faster than LIKE" (P7); py-spy "~1%", Scalene "~10%",
   cProfile "2–4x" overhead (P6); denormals "slow CPUs by 10x" (P5); GitHub Actions
   VMs "vary ±10–15%" (P9); sqlite-vec KNN "under 20 ms" (P7); Tracy `ZoneScopedN`
   "~15 ns" (P5); `synchronous=NORMAL` "3–5x faster commits" (P7). The Kotlin
   10-pack had the identical pattern ("30%+ faster launch", "20–40% cold-start
   cut") and was flagged the same way.
2. **Threshold spread — four different regression numbers, never reconciled:**
   "Alert > 15% drift" (P9 Fig. 1), pytest-benchmark `--benchmark-compare-fail=
   mean:20%` (P9 §9.2), "20–25% regression threshold" on shared runners (P9 §9.2),
   "Gate on alloc/query counts + 20% p95 margin" (Pack 10 decoder). They are
   plausibly different contexts (nightly trend alert vs. CI gate vs. p95 margin) but
   the book never says so. Pick one per context and write it down; don't quote "20%"
   as if it were a single rule. The QA notes' advice applies: ratchet from a
   measured baseline, don't impose a number day one.
3. **LeakCanary version is a literal `...` placeholder** (P4 §4.2). The PDF itself
   prints `com.squareup.leakcanary:leakcanary-android:...` — no version given.
   Real pin needed (LeakCanary 2.x line).
4. **Valgrind is Linux-only** (P4 §4.3). TCS builds on Windows (MSVC/Clang) cannot
   use it; it doesn't run on Android either. ASAN/UBSAN is the cross-platform path.
5. **`perf` is Linux-host; on Android it is `simpleperf`** (P5 §5.2). The book
   never says this. Don't try to run `perf` on the Moto G.
6. **VACUUM is build-time only** (P7 §7.4). It rewrites the entire file — never run
   it on-device at runtime against a shipped read-only asset (LexiForge lexicon,
   IndiOSINT vault).
7. **`System.gc()` in the `onTrimMemory` snippet is a hint, not a command** (P4
   §4.4). Same pattern as Kotlin Pack 8 §8.2; the eviction is the part that
   matters.
8. **k6 example hits port 8787 — the vault's production REST port** (P9 §9.2).
   QA notes: the smoke test binds 18787, not production 8787. Run k6 against a
   test instance on a test port, never the production hub.
9. **`addThermalStatusListener` is API 29+** (P8 §8.2); the book doesn't state the
   level. The `THERMAL_STATUS_MODERATE` threshold is the book's choice.
10. **JankStats / FrameMetrics are NOT covered.** The book's jank path is
    ADB/Perfetto (`dumpsys gfxinfo framestats` + Perfetto UI) — it never teaches
    in-app frame measurement. The Android Graphics notes' Gap 3 is therefore only
    partly filled: Macrobenchmark, Baseline Profiles, and `dumpsys gfxinfo` are
    now covered; `JankStats` and `FrameMetrics` still have no source in any set.
    If a PR needs in-app jank numbers, that gap still has to be closed from
    elsewhere.
11. **No Macrobenchmark setup code for scroll jank** — Pack 3's Macrobenchmark
    test is cold-start only (`StartupTimingMetric`). Scroll-jank Macrobenchmark
    (`FrameTimingMetric`) is named in the Pack 9 tools table but never shown.
    No Perfetto walkthrough beyond the 10-second ADB capture, either.
12. **Flutter is never mentioned.** Packs 2, 3, and 8 are Android-native
    (Perfetto, Baseline Profiles, Compose). For Tagger and Vision-Engine, the
    Flutter equivalents (DevTools timeline, Dart AOT startup, `RepaintBoundary`)
    are not in this book — apply the principles, not the commands.
13. **No Godot content.** The book has no Godot profiler / Monitor / GDScript
    profiling material. The vault's Godot-side profiling is NOT covered here;
    vault fit is Python/MCP-side only (Packs 6, 7, 9).
14. **Verified correct against the other notes:** 2.67 ms audio budget (vs. JUCE
    notes' 2.6 ms — same rule, more precise); LMK 40 MB Java + 800 MB native =
    840 MB total, inside Kotlin Pack 8's ~600–900 MB RSS band (the two books
    agree); `CompilationMode.Partial()` tests the real Baseline Profile;
    `synchronous=NORMAL` + WAL is the standard safe pairing; `ReportDrawnWhen`
    is the real Jetpack Activity-Compose helper; FastAPI plain-`def`-in-threadpool
    behavior is correct; `Index.Order.ASC/DESC` in the Room `@Entity` example is
    the correct API.
15. **Tuned examples — the book names Glenn's apps:** `trace("LexiForge.
    parseEntries")` (P2), `test_rhyme_index_lookup` / `index.find_rhymes`
    (P9), `parseKmlHotPath` / `parseKmlPoints` / `trail.kml` (P9, Atlas-shaped),
    `/transcribe` + `run_whisper_sync` (P6, Tagger/Whisper-shaped). These are
    copy-ready starting points, not generic filler — but verify each against the
    real code before pasting; the book was generated, not run.

---

## Per-repo fit (which pack lands where)

| Pack | LexiForge | IndiOSINT | Vision-Engine | Tagger | Pathfinder | TCS | Vault |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 Metrics & Flamegraphs | ★ first | ● | ● | ● | ● | ★ first | ● |
| 2 Perfetto & Jank | ★ first | ● | ● (Android half only) | ● (Android half only) | ● spoke | — | — |
| 3 Startup & Baseline Profiles | ★ first | ● | — (Dart AOT) | — (Dart AOT) | ● spoke | — | — |
| 4 Memory, GC & Leaks | ★ first | ● | ● | ● (Whisper heap) | ● | ● (ASAN flag) | ● (ETL RAM) |
| 5 C++ & DSP (JUCE) | ○ (GGUF JNI only) | — | — | ○ (FFmpegKit native) | — | ★ first, alone | — |
| 6 Python, FastAPI & Async | ● (ETL) | ● | ● (scripts) | ● | ● hub | — | ★ first |
| 7 SQLite, Room & sqlite-vec | ★ first | ★ (FTS5-first) | ○ | ★ (case for Drift) | ● hub | — | ● |
| 8 GPU, Compose & Thermals | ★ first | ● | ● (GPU half only) | ● (GPU half only) | ● spoke | — | — |
| 9 Benchmarks & CI Gates | ● | ● | ● (Python) | ● | ● | ● (G. Benchmark) | ★ first |
| 10 Gallery / Decoder / Index | ★ all | ★ all | ★ all | ★ all | ★ all | ★ all | ★ all |

★ = first priority for that repo · ● = applies · ○ = marginal/secondary · — = no fit

- **Pack 5 is the narrowest pack in the set:** TCS essentially alone (A-M1/A-M2);
  LexiForge's native GGUF is a secondary fit, Tagger's FFmpegKit native layer a
  marginal one. No other repo has C++ DSP.
- **No pack fits nothing** — every pack lands on at least one repo. The gaps are
  the other way: Godot-side profiling and Flutter-side profiling are both absent
  from the book (see corrections 12–13).
- **Suggested first measurements (cheapest, highest signal):** LexiForge cold
  start via Pack 3 Macrobenchmark + `dumpsys meminfo` on the GGUF heap (P4);
  TCS `perf`/`Tracy` on `processBlock` (P5) + a Google Benchmark for the DSP
  kernel; vault pytest-benchmark on the ETL + k6 against a test-port hub (P9);
  Tagger `py-spy` on the Python suite + `EXPLAIN QUERY PLAN` on the first Drift
  prototype queries (P6/P7).
