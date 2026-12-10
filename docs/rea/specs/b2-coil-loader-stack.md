# B2 — Coil 3 loader stack (constraint-sized decode, EXIF-first sampling, bounded cache)

- **Item:** B2 (auto-copy spec Part B, GUI/UX #2).
- **Status on main `cef63f8` (verified by direct read): OPEN.** No Coil
  in any `build.gradle.kts`.
- **License verdict: REUSABLE-GATED (Coil, Apache-2.0).** Coil is a
  library dependency, gated on OSS-D2 + attribution. **OSS-D2 gate:
  Vision has no license file on main; nothing may be copied in until
  Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Coil**, `coil-kt/coil`, `main` head `62da3e73`, 3.6.3, **Apache-2.0
  — reusable-gated.** Pattern C-1: the loader stack —
  **constraint-sized decode** (decode to the size the view actually
  needs, never full resolution for display), **EXIF-first sampling**
  (read EXIF dimensions/orientation before decoding, so the sample size
  is computed from the real dimensions), **bounded memory cache**
  (a cache with a size limit, not unbounded), **disk cache** (decoded
  results cached on disk), **request lifecycle** (a request is tied to
  the view's lifecycle — cancelled when the view goes away), and
  **transformation pipeline** (transformations applied in order, each
  producing a new bitmap). Attribution: Coil is Apache-2.0 — its own
  license entry is required in `THIRD_PARTY_LICENSES.md` if adopted.

## Current state on main `cef63f8` (verified by direct read)

- No Coil in any `build.gradle.kts` (verified by direct grep).
- `app/lib/features/slideshow/slideshow_service.dart` (the Dart decode
  sites — `_decode` at :37; the DF-2/DF-3 halves are in `b5`/`b6`).
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`
  (the viewer — no loader stack).

## Behavior to implement

Adopt Coil 3 as the native image loader with:

1. **Constraint-sized decode** — decode to the view's actual size, never
   full resolution for display.
2. **EXIF-first sampling** — read EXIF dimensions/orientation before
   decoding; compute the sample size from the real dimensions.
3. **Bounded memory cache** — a size-limited cache, not unbounded.
4. **Disk cache** — decoded results cached on disk.
5. **Request lifecycle** — requests tied to the view's lifecycle,
   cancelled when the view goes away.
6. **Transformation pipeline** — transformations in order, each
   producing a new bitmap.

## Target

- `native/vision-app/build.gradle.kts` (the Coil 3 dependency)
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`
- `app/lib/features/slideshow/slideshow_service.dart` (the Dart decode
  sites — see B5/B6 for the Dart halves)

## Acceptance

- (a) A 4000×3000 photo displayed in a 800×600 view is decoded at
  ~800×600, not 4000×3000.
- (b) EXIF orientation is respected in the sample-size computation
  (see B3 for the rotation half).
- (c) The memory cache has a size limit and evicts (see B4 for the
  cache-identity half).
- (d) A cancelled view cancels its in-flight request.

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` +
  `:vision-app:assembleDebug`).
- Device check on B160V (memory usage on a large photo).

## Sequence

- Before B1 (the zoom layer decodes through the loader). B2 first, B1
  on top of it. B3 (rotation) and B4 (cache identity) are the same
  stack — build them together with B2.

## What NOT to lift

- Coil as a wholesale viewer replacement (it is a loader; the viewer
  still needs its own gesture/matrix layer — see B1).
- Coil code (reusable-gated — the *library* is the takeaway, and only
  after OSS-D2 + attribution).

## Sources

- Pass-2 report §2.8 (Coil C-1); auto-copy spec B2.
