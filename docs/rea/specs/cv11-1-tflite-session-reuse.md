# CV11-1 — TFLite session reuse (one Interpreter + rotation as segmentation input)

- **Item:** CV11-1 (auto-copy spec A18 + pass-3 gap §6). Finding: a new
  TFLite Interpreter is created per erase, with no session reuse /
  warmup / single-slot guard.
- **Status on main `cef63f8` (verified by direct read): OPEN.**
  `tflite_mask.dart` still creates a new `Interpreter` per call via
  `_createInterpreter()` (:22, :77-85), closed in `finally` (:72-74).
- **License verdict: REUSABLE-GATED (TFLite sample + ML Kit sample,
  Apache-2.0).** Both patterns are license-compatible in principle,
  gated on OSS-D2 + attribution. **OSS-D2 gate: Vision has no license
  file on main; nothing may be copied in until Glenn decides OSS-D2.**
- **Do better than the samples on teardown:** both official samples
  NEVER close the segmenter on teardown — the TFLite sample's clear
  method only nulls the segmenter (no `close()`); the ML Kit base
  class's `stop()` shuts down the executor only. **Vision's spec must
  do better: hold one session AND close it on teardown.** No
  single-slot guard exists in either sample (that would be
  Vision-original).

## Source (behavioral spec only — no candidate code is reproduced here)

- **TFLite image-segmentation sample**, `tensorflow/examples`,
  `lite/examples/image_segmentation/android`, **Apache-2.0 —
  reusable-gated.** Pattern: an `ImageSegmentationHelper` that **creates
  the segmenter once in `init`, holds it as a field, reuses it for every
  call, and recreates it only if null**; **thread count** and **output
  type** are constructor options (`setNumThreads(2)`,
  `CATEGORY_MASK` vs `CONFIDENCE_MAP`); **rotation is passed as an input
  to each call** (the sample's `segment()` takes a rotation parameter —
  rotation is an *input to the segmentation*, not a post-processing
  step). **Correction to pass 2 (verified live in pass 3):** the
  TFLite sample's clear method **only nulls the segmenter — it never
  closes it**. Pass 2's lifecycle note is incomplete: the sample does
  not close on teardown. Attribution: the TFLite sample is Apache-2.0
  — its own license entry is required in `THIRD_PARTY_LICENSES.md` if
  the pattern is lifted.
- **ML Kit sample**, `googlesamples/mlkit`, `android/vision-quickstart`,
  **Apache-2.0 — reusable-gated.** Pattern: a `SegmenterProcessor`
  that is **created once in the constructor, reused for every call, and
  never closed**. Same teardown gap: the base class's `stop()` shuts
  down the executor only — the segmenter is never closed. Attribution:
  ML Kit is Apache-2.0 — its own license entry is required in
  `THIRD_PARTY_LICENSES.md` if the pattern is lifted.

## Current state on main `cef63f8` (verified by direct read)

- `app/lib/features/erase/tflite_mask.dart:22,77-85` —
  `_createInterpreter()` creates a new `Interpreter` per call; `:72-74`
  — closed in `finally`. (No leak half: the interpreter IS closed —
  the gap is the *per-call creation*, not a leak.)
- `app/lib/features/erase/erase_service.dart` (the erase flow that
  calls the mask).

## Behavior to implement

1. **Create the Interpreter once** (at construction / init), **hold it
   as a field, reuse it for every call, recreate only if null.**
2. **Thread count and output type as constructor options**
   (`setNumThreads(2)`, `CATEGORY_MASK` vs `CONFIDENCE_MAP`).
3. **Rotation as an input to each segmentation call** — rotation is an
   input to the segmentation, not a post-processing step. (This is also
   the B3/SN-1 rule applied to the eraser: a rotated image must be
   segmented with its rotation, not segmented unrotated and rotated
   after.)
4. **Close on teardown** — hold one session AND close it when the
   eraser is disposed. Do NOT copy the samples' teardown gap (both
   samples never close).
5. **Single-slot guard (Vision-original)** — no sample supplies this:
   guard against two concurrent segmentations sharing one Interpreter
   (a single slot, or an explicit error if a second call arrives while
   one is in flight).

## Target

- `app/lib/features/erase/tflite_mask.dart:22,72-74,77-85`
- `app/lib/features/erase/erase_service.dart`

## Acceptance

- (a) One Interpreter per eraser lifetime (created once, reused,
  recreated only if null).
- (b) Thread count and output type are constructor options.
- (c) Rotation is passed as an input to each segmentation call.
- (d) The Interpreter is closed on teardown.
- (e) Two concurrent segmentations cannot share one Interpreter
  (single-slot guard).

## Verification

- Flutter gate in `app` (`flutter test` — add a session test: two
  erases share one Interpreter; a second concurrent call is guarded;
  teardown closes the Interpreter).
- Device check on B160V (erase a rotated photo; the mask must match
  the rotated image).

## Sequence

- Before QA10-2 (the quality gate reads the mask the session
  produces). CV11-1 first, QA10-2 on top of it.

## What NOT to lift

- The samples' teardown gap (both samples never close the segmenter —
  Vision must do better).
- TFLite / ML Kit code (reusable-gated — the *patterns* are the
  takeaway, and only after OSS-D2 + attribution).

## Sources

- Pass-3 report §6 (CV11-1); auto-copy spec A18; CV v1.1 delta
  (CV11-1).
