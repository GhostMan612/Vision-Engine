# B5 — DF-2: Isolate.run for Dart decode/encode (Vision-native; no candidate answers it)

- **Item:** B5 (auto-copy spec Part B, GUI/UX #5). Finding DF-2: heavy
  image work is synchronous on the UI isolate; zero `Isolate.run` hits.
- **Status on main `cef63f8` (verified by direct read): OPEN.** Zero
  `Isolate.run` hits in `app/lib/` and `packages/`.
- **License verdict: VISION-NATIVE.** No candidate answers this item —
  it is a Vision-native fix. No code is copied.

## Source (behavioral spec only — no candidate code is reproduced here)

- **No candidate answers DF-2.** Pass 2 checked Aves, Fossify, Amaze,
  Material Files, Coil, SSIV, PhotoView, exiv2, FFmpegKitNext, TFLite
  sample, exif_kit, and Glide — none of them supplies an
  `Isolate.run` pattern for Dart decode/encode. The fix is Vision's own
  design, following Dart's standard isolate guidance: heavy work off the
  UI isolate, results back on it.

## Current state on main `cef63f8` (verified by direct read)

- Zero `Isolate.run` hits in `app/lib/` and `packages/` (verified by
  direct grep).
- `app/lib/features/slideshow/slideshow_service.dart:32` —
  `final List<Image> frames = <Image>[];` with `_decode(bytes)` at :37
  and `frames.add(decoded)` at :43 — decodes every photo synchronously
  on the UI isolate (see also B6).
- `app/lib/features/erase/erase_service.dart:200` (`_decodeImage`).

## Behavior to implement

Move heavy image work (decode, encode, resize) off the UI isolate with
`Isolate.run`: the decode/encode functions must be top-level or static
(so they can cross the isolate boundary), take plain data in (bytes,
dimensions), and return plain data out (decoded image, encoded bytes).
No UI state crosses the boundary. The UI isolate must never block on a
decode — a decode that takes 200ms on the UI isolate is a dropped
frame.

## Target

- `app/lib/features/slideshow/slideshow_service.dart:32,37,43`
- `app/lib/features/erase/erase_service.dart:200`
- `app/lib/features/viewer/` (any decode site — see the auto-copy spec
  verification correction V-3: `app/lib/features/viewer/` does not
  exist as a directory on main; the Dart decode sites are
  `slideshow_service.dart`, `erase_service.dart:200`, and
  `metadata_adapter.dart:257/283` — Tinsel must re-verify the decode
  sites against the live tree before building)

## Acceptance

- (a) Decoding a 4000×3000 photo does not block the UI isolate
  (verified by a frame-timing test, not by inspection).
- (b) All decode/encode call sites use `Isolate.run`.
- (c) No UI state crosses the isolate boundary.

## Verification

- Flutter gate in `app` (`flutter test` — add a frame-timing test that
  fails if decode blocks the UI isolate).
- Device check on B160V (scroll a large album; no dropped frames).

## Sequence

- With B6 (GIF streaming) — both are the Dart decode path. Build them
  together.

## Sources

- Auto-copy spec B5; Dart/Flutter 10-pack audit (DF-2).
