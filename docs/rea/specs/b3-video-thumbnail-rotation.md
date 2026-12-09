# B3 — SN-1: video thumbnails respect rotation (one-line fix shape)

- **Item:** B3 (auto-copy spec Part B, GUI/UX #3). Finding SN-1:
  video thumbnails ignore rotation metadata.
- **Status on main `cef63f8` (verified by direct read): OPEN.** Zero
  `METADATA_KEY_VIDEO_ROTATION` hits in `VideoFrames.kt`.
- **License verdict: REUSABLE-GATED (Coil Apache-2.0, SSIV
  Apache-2.0).** The fix shape is a pattern reference, gated on OSS-D2
  + attribution. **OSS-D2 gate: Vision has no license file on main;
  nothing may be copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Coil**, `coil-kt/coil`, `main` head `62da3e73`, 3.6.3, **Apache-2.0
  — reusable-gated.** Pattern C-2: the video-frame decoder reads the
  rotation metadata key and applies the rotation to the decoded frame
  before returning it. The takeaway is the *read-then-apply shape*:
  rotation is metadata, not a property of the pixels — read it, then
  rotate.
- **SSIV**, `davemorrissey/subsampling-scale-image-view`, `master` head
  `173e421f`, v3.10.0, **Apache-2.0 — reusable-gated.** Pattern S-2:
  orientation handling — the image is displayed with its orientation
  applied, not as stored. Same shape: read orientation, apply it.

## Current state on main `cef63f8` (verified by direct read)

- Zero `METADATA_KEY_VIDEO_ROTATION` hits in `VideoFrames.kt`
  (verified by direct grep).
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/VideoFrames.kt`
  — `frameToJpeg` never reads the rotation metadata key.
- `MetadataBridge.getVideoFrame` — same latent gap (the bridge does not
  read rotation either).

## Behavior to implement

Read the video rotation metadata key in **both** `frameToJpeg` and
`getVideoFrame`, and apply the rotation to the decoded frame before
returning it. This is a one-line fix shape (read the key, rotate the
frame) — but it must be applied in both places, or one path will still
serve rotated thumbnails. The rotation must also be part of the
thumbnail cache identity (see B4) — a rotated thumbnail cached under
an unrotated key will serve the wrong image.

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/VideoFrames.kt`
  (`frameToJpeg`)
- `MetadataBridge.getVideoFrame` (same latent gap)

## Acceptance

- (a) A video recorded in portrait produces a portrait thumbnail
  (not a sideways one).
- (b) Both `frameToJpeg` and `getVideoFrame` apply rotation.
- (c) The cache key includes rotation (see B4).

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` — add a rotation test
  with a fixture video carrying rotation metadata).
- Device check on B160V (record a portrait video, view its thumbnail).

## Sequence

- With B2 (the Coil loader stack) and B4 (cache identity) — the three
  are one stack. Do not build B3 alone and leave the cache key
  unrotated.

## What NOT to lift

- Coil / SSIV code (reusable-gated — the *shape* is the takeaway, and
  only after OSS-D2 + attribution).

## Sources

- Pass-2 report §2.8 (Coil C-2), §2.11 (SSIV S-2); auto-copy spec B3;
  Sensors/GNSS/CameraX audit (SN-1).
