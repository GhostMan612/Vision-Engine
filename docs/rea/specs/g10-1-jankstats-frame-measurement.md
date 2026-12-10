# G10-1 — In-app frame measurement via JankStats

- **Item:** G10-1 (pass-3 gap #1). Finding: no in-app frame measurement.
- **Status on main `cef63f8` (verified by direct read): OPEN.** Zero
  JankStats / FrameMetrics / metrics-performance hits in `native/` and
  `app/android/`.
- **License verdict: REUSABLE-GATED (Now in Android, Apache-2.0).**
  The JankStats wiring pattern is license-compatible in principle,
  gated on OSS-D2 + attribution. **OSS-D2 gate: Vision has no license
  file on main; nothing may be copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Now in Android**, `android/nowinandroid`, head `2982e63`
  (2026-10-20), **Apache-2.0 — reusable-gated.** Pattern: a dependency-
  injection module provides a **JankStats instance per Activity window**
  — created once per Activity via `JankStats.createAndTrack(window,
  frameListener)` — and the listener acts **only on frames flagged
  janky** (non-janky frames cost nothing beyond the tracker overhead).
  The listener logs the jank (frame duration, jank reason) for later
  analysis. Attribution: Now in Android is Apache-2.0 — its own license
  entry is required in `THIRD_PARTY_LICENSES.md` if the pattern is
  lifted (the JankStats *library* is androidx.metrics — its own license
  entry is also required).
- **Correction to pass 2 (verified live in pass 3):**
  `androidx.metrics:metrics-performance:1.0.0` **stable does exist** on
  Maven Central (released 20251008) — pass 2's fix is correct. **Do NOT
  copy Now in Android's pin** — Now in Android itself still pins the
  stale `1.0.0-beta01`. Pin **1.0.0 stable**.

## Current state on main `cef63f8` (verified by direct read)

- Zero JankStats / FrameMetrics / metrics-performance hits in `native/`
  and `app/android/` (verified by direct grep).
- No `build.gradle.kts` in the repo references metrics-performance.
- `native/vision-app/src/main/kotlin/com/visionengine/app/MainActivity.kt`
  (the Activity whose window JankStats would track).

## Behavior to implement

1. Add the `androidx.metrics:metrics-performance:1.0.0` dependency
   (**stable, not `1.0.0-beta01`**).
2. Create **one JankStats per Activity window** (via
   `JankStats.createAndTrack(window, frameListener)`), once per Activity.
3. The listener acts **only on frames flagged janky** — log the frame
   duration and jank reason for later analysis; non-janky frames cost
   nothing beyond the tracker overhead.
4. Wire the JankStats instance through the app's dependency injection
   (a module that provides one instance per Activity window).

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/MainActivity.kt`
- `native/vision-app/build.gradle.kts` (the metrics-performance
  dependency — pin **1.0.0 stable**)
- The app's DI module (whatever provides per-Activity instances)

## Acceptance

- (a) JankStats is created once per Activity window.
- (b) Janky frames are logged with duration + reason; non-janky frames
  are not logged.
- (c) The dependency pins `1.0.0` stable, not `1.0.0-beta01`.

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` +
  `:vision-app:assembleDebug`).
- Device check on B160V (scroll a large album; jank is logged).

## Sequence

- Before PERF-1 (the device baseline) — the baseline needs frame
  measurements to exist before it can record them. G10-1 first, PERF-1
  on top of it.

## What NOT to lift

- Now in Android's `1.0.0-beta01` pin (stale — pin 1.0.0 stable).
- Now in Android code (reusable-gated — the *pattern* is the takeaway,
  and only after OSS-D2 + attribution).

## Sources

- Pass-3 report §2 (G10-1); auto-copy spec (G10-1 gap item); Graphics
  10-pack audit (G10-1).
