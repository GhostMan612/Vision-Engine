# B6 — DF-3: GIF streaming / downsampled decode (native Coil half + Dart half)

- **Item:** B6 (auto-copy spec Part B, GUI/UX #6). Finding DF-3: GIF
  decodes every picked photo at full resolution and holds all frames.
- **Status on main `cef63f8` (verified by direct read): OPEN.**
  `slideshow_service.dart:32` still holds `List<Image> frames` with
  `_decode` at :37 and `frames.add(decoded)` at :43.
- **License verdict: REUSABLE-GATED (Coil, Apache-2.0 — native half) +
  VISION-NATIVE (Dart half).** The Coil GIF decoder is a library
  dependency (OSS-D2-gated). The Dart half is Vision-native. **OSS-D2
  gate: Vision has no license file on main; nothing may be copied in
  until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Coil**, `coil-kt/coil`, `main` head `62da3e73`, 3.6.3, **Apache-2.0
  — reusable-gated (native half).** Pattern C-4: Coil's GIF decoder
  decodes **one frame at a time** (streaming) at the **requested size**
  (downsampled to the view's constraints), never the whole GIF at full
  resolution. The takeaway: stream frames, downsample to the view size.
  Attribution: Coil is Apache-2.0 — its own license entry is required in
  `THIRD_PARTY_LICENSES.md` if adopted.
- **Dart half — Vision-native.** No candidate supplies a Dart GIF
  streaming pattern. The Dart side must mirror the native shape: decode
  one frame at a time at the requested size, never hold all frames.

## Current state on main `cef63f8` (verified by direct read)

- `app/lib/features/slideshow/slideshow_service.dart:32` —
  `final List<Image> frames = <Image>[];` with `_decode(bytes)` at :37
  and `frames.add(decoded)` at :43 — still decodes every photo at full
  resolution and holds all frames.
- No Coil GIF decoder in any `build.gradle.kts`.

## Behavior to implement

1. **Native half (Coil):** use Coil's GIF decoder — one frame at a
   time, downsampled to the view's constraints.
2. **Dart half (Vision-native):** stream GIF frames — decode one frame
   at a time at the requested size, dispose each frame after display,
   never hold all frames in a list. The `List<Image> frames` shape must
   go; replace it with a streaming frame source.
3. **Downsampled decode:** both halves decode to the view's actual size
   (the B2 constraint-sized decode rule applies here too).

## Target

- `app/lib/features/slideshow/slideshow_service.dart:32,37,43`
- `native/vision-app/build.gradle.kts` (the Coil GIF decoder, if adopted)

## Acceptance

- (a) A 100-frame GIF does not hold 100 full-resolution frames in memory.
- (b) Frames are decoded at the view's size, not full resolution.
- (c) No `List<Image> frames` (or equivalent) holds all frames.

## Verification

- Flutter gate in `app` (`flutter test` — add a memory test with a
  multi-frame GIF fixture: assert peak memory stays bounded).
- Gradle gate (`:vision-app:testDebugUnitTest`).
- Device check on B160V (play a large GIF; no OOM, no dropped frames).

## Sequence

- With B5 (Isolate.run) — both are the Dart decode path. Build them
  together. After B2 (the Coil loader stack) for the native half.

## What NOT to lift

- Coil code (reusable-gated — the *library* is the takeaway, and only
  after OSS-D2 + attribution).

## Sources

- Pass-2 report §2.8 (Coil C-4); auto-copy spec B6; Dart/Flutter
  10-pack audit (DF-3).
