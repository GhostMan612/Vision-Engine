# B1 — G-3: pinch-zoom / pan (SSIV depth + PhotoView gestures + Aves magnifier)

- **Item:** B1 (auto-copy spec Part B, GUI/UX #1). Finding G-3:
  ViewerDetail has no pinch-zoom/pan.
- **Status on main `cef63f8` (verified by direct read): OPEN.** Zero
  `ScaleGesture` / `Transformable` / pinch / zoom hits in
  `ViewerScreen.kt`.
- **License verdict: REUSABLE-GATED (SSIV Apache-2.0, PhotoView
  Apache-2.0 — pattern-only for PhotoView) + IDEAS-ONLY (Aves
  BSD-3-Clause, X-plore proprietary).** SSIV is a library dependency
  (pin the artifact, fork plan required). PhotoView is a **pattern
  reference ONLY — do NOT adopt it as a dependency** (unmaintained since
  2022). **OSS-D2 gate: Vision has no license file on main; nothing may
  be copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **SubsamplingScaleImageView (SSIV)**, `davemorrissey/subsampling-scale-image-view`,
  `master` head `173e421f`, v3.10.0, **Apache-2.0 — reusable-gated.**
  Pattern S-1: the depth — **tile-based region decoding** (decode only
  the visible region at the needed resolution, never the whole image),
  **double-tap zoom** (single tap / double tap / long press), **pan
  limits** (pan cannot leave the image), **scale limits** (min/max
  scale), **quick-scale** (double-tap-and-drag), **state save/restore**
  (scale + center survive rotation), **orientation handling**, and a
  **tile/region decoder** that decodes a region at a sample size. The
  B1 implementation is a *composition*: use SSIV's tile/region decoder
  for the depth, PhotoView's gesture handling for the interaction, and
  Aves's magnifier for the loupe. **Do NOT adopt SSIV upstream as a
  dependency without a fork plan** — it is quiet since Apr 2024; pin the
  artifact or carry a fork (Jays2Kings / Mihon are the live forks).
  Attribution: SSIV is Apache-2.0 — its own license entry is required in
  `THIRD_PARTY_LICENSES.md` if adopted.
- **PhotoView**, `Baseflow/PhotoView`, `master` head `565505d5`,
  tag 2.3.0, **Apache-2.0 — pattern reference ONLY, do NOT adopt as a
  dependency** (unmaintained since 2022). Pattern P-1: the gesture
  layer — `PhotoViewAttacher` with **scale limits** (min/mid/max),
  **pan limits**, **double-tap zoom**, **fling**, **scale-type
  handling**, and a **matrix-change listener**. The takeaway is the
  *gesture shape* (attacher + limits + listener), not the library.
- **Aves Libre**, `deckerst/aves`, `develop` head `a0a34d2c`, v1.15.14,
  **BSD-3-Clause — ideas-only for this item.** Pattern A-6 (pass-2
  correction C3): magnification lives in a separate `aves_magnifier`
  plugin; region decoding lives in native fetchers + a region provider.
  The takeaway: magnification and region decoding are *separate*
  concerns — do not fuse them into one class.
- **X-plore**, proprietary — **behavioral spec only.** Pattern X-5:
  the viewer behaviors — **pinch-zoom**, **double-tap zoom**, **swipe
  between images**, **slideshow**, and **image rotation** in the viewer.
  The takeaway is the *behavior list* (what the viewer must do), not
  code.

## Current state on main `cef63f8` (verified by direct read)

- Zero `ScaleGesture` / `Transformable` / pinch / zoom hits in
  `ViewerScreen.kt` (verified by direct grep).
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`
  (the viewer screen — no zoom/pan).
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt`.

## Behavior to implement

Compose three layers (do not fuse them):

1. **Tile/region decoder (SSIV shape)** — decode only the visible
   region at the needed resolution; never decode the whole image at
   full resolution for display.
2. **Gesture layer (PhotoView shape)** — pinch-zoom, double-tap zoom,
   pan with limits, fling, scale limits (min/mid/max), and a
   matrix-change listener so the UI can react to zoom changes.
3. **Magnifier (Aves shape)** — a loupe/magnifier as a separate
   concern from the region decoder.
- State (scale + center) must survive rotation (SSIV's state
  save/restore shape).
- **Device verification required** for AndroidView leak / gesture
  conflicts (the B1 spec's known risk — a gesture layer that leaks
  the AndroidView or conflicts with the swipe-between-images gesture
  is a regression).

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt`
- `native/vision-app/build.gradle.kts` (the SSIV dependency, if adopted)

## Acceptance

- (a) Pinch-zoom and double-tap zoom work on B160V.
- (b) Pan cannot leave the image (pan limits).
- (c) Scale + center survive rotation.
- (d) No AndroidView leak (verified by the device check).
- (e) Swipe-between-images still works (no gesture conflict).

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` +
  `:vision-app:assembleDebug`).
- **Device check on B160V is mandatory** (AndroidView leak / gesture
  conflicts cannot be verified on the host).

## Sequence

- After B2 (the Coil loader stack) — the zoom layer decodes through
  the loader; do not build the zoom layer on the old decode path.
  B2 first, B1 on top of it.

## What NOT to lift

- PhotoView as a dependency (unmaintained since 2022 — pattern only).
- SSIV upstream without a fork plan (quiet since Apr 2024 — pin the
  artifact or carry a fork).
- X-plore code (proprietary — behavioral spec only).
- Coil as a wholesale viewer replacement (it is a loader; the viewer
  still needs its own gesture/matrix layer).

## Sources

- Pass-2 report §2.7 (PhotoView P-1), §2.11 (SSIV S-1), §2.1 (Aves A-6)
  and correction C3 (magnification / region decoding split), §2.5
  (X-plore X-5); auto-copy spec B1; Graphics 4-pack audit (G-3).
