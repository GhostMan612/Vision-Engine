# B8 — Gallery strip + folder slideshow (behavioral spec)

- **Item:** B8 (auto-copy spec Part B, GUI/UX #8).
- **Status on main `cef63f8` (verified by direct read): OPEN.**
- **License verdict: IDEAS-ONLY (X-plore, proprietary).** Behavioral
  spec from vendor docs and observed behavior — never paste, never
  decompile.

## Source (behavioral spec only — no candidate code is reproduced here)

- **X-plore**, Lonely Cat Games, proprietary — **behavioral spec only.**
  Pattern X-6: the gallery behaviors — a **filmstrip** (a horizontal
  strip of thumbnails under the current image, for fast navigation),
  **folder slideshow** (play all images in a folder in order, with a
  configurable interval), and **swipe between images** (the viewer
  advances to the next/previous image on swipe). The takeaway is the
  *behavior list* (what the viewer must do), not code.

## Current state on main `cef63f8` (verified by direct read)

- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`
  (the viewer — no filmstrip, no folder slideshow).
- `app/lib/features/slideshow/slideshow_service.dart` (the slideshow
  export — A7/A8 fixes are in this file; the *viewer* slideshow is a
  separate feature from the *export* slideshow).
- No filmstrip / folder-slideshow code exists in the viewer.

## Behavior to implement

1. **Filmstrip** — a horizontal strip of thumbnails under the current
   image, for fast navigation. Tapping a thumbnail jumps to that image.
   The strip must use the thumbnail cache (B4 identity) and the
   constraint-sized decode (B2) — never full-resolution decodes for
   thumbnails.
2. **Folder slideshow** — play all images in the current folder in
   order, with a configurable interval. The slideshow must respect
   rotation (B3) and must not hold all frames in memory (B6).
3. **Swipe between images** — the viewer advances to the next/previous
   image on swipe. Must not conflict with the pinch-zoom/pan gestures
   (B1) — the gesture layer must distinguish a swipe (navigate) from a
   pan (move within a zoomed image).

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt`

## Acceptance

- (a) The filmstrip shows thumbnails for the current folder and jumps
  on tap.
- (b) Folder slideshow plays all images in order at the configured
  interval.
- (c) Swipe advances to the next/previous image; pinch-zoom/pan still
  works (no gesture conflict — see B1).

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` +
  `:vision-app:assembleDebug`).
- Device check on B160V (swipe vs pinch-zoom disambiguation is a
  device-only check).

## Sequence

- After B1 (gestures), B2 (loader), B3 (rotation), B4 (cache identity),
  B6 (streaming) — the filmstrip/slideshow is composed from all of
  them. Do not build B8 first.

## What NOT to lift

- X-plore code (proprietary — behavioral spec only).

## Sources

- Pass-2 report §2.5 (X-plore X-6); auto-copy spec B8.
