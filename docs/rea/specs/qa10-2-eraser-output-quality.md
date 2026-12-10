# QA10-2 — Eraser output-quality evaluation (confidence rule + mask-health gate)

- **Item:** QA10-2 (pass-3 gap #3). Finding: no eraser output-quality
  evaluation.
- **Status on main `cef63f8` (verified by direct read): OPEN (with
  nuance).** `erase_service.dart` now returns `changed: false` on many
  failure paths, but `changed: true` is still **unconditional on the two
  success paths** (:136 on-device, :187 cloud). The on-device success
  path now carries a `verified` flag (`sourceIntact && target exists &&
  length match`); `changed` itself is still unconditional. The
  confidence-rule + mask-health gate from pass 3 is still the open work.
- **License verdict: REUSABLE-GATED (react-native-removebg MIT,
  seglint MIT).** Both patterns are license-compatible in principle,
  gated on OSS-D2 + attribution. **OSS-D2 gate: Vision has no license
  file on main; nothing may be copied in until Glenn decides OSS-D2.**
- **Needs Glenn:** a **real-photo fixture** (a real erase case — a photo
  with a person/object to erase, before/after) is needed to calibrate
  the thresholds before they can be a gate. No candidate supplies one,
  and the thresholds below (tuned on ISIC 2018 / generic photos) must be
  calibrated on real erase cases first. **Do not make the gate
  blocking until the fixture exists and the thresholds are calibrated.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **react-native-removebg**, `LordJayanta/react-native-removebg`, head
  `e11c3de`, release 0.1.1, **MIT — reusable-gated.** Pattern: a
  **per-pixel confidence → alpha rule** — map each pixel's model
  confidence to an alpha value with a **smooth interpolation (Hermite
  smoothstep)** across a band from `threshold − feather` to `threshold +
  feather`; below the band fully transparent, above fully opaque.
  Defaults: **threshold 0.5, feather 0.08**. Single pass over the mask.
  Track the **bounding box of pixels with alpha > 128**. Support a
  **`maskOnly` matte output** (return the alpha matte itself, for
  debugging). Hold the small model output in a **mask lookup** (the
  model output is small — do not hold a full-resolution mask).
  Attribution: copy the MIT `LICENSE` verbatim from
  `LordJayanta/react-native-removebg@e11c3de` into
  `docs/third-party/react-native-removebg-LICENSE` (record the exact
  copyright line from that file) + `THIRD_PARTY_LICENSES.md` entry.
- **seglint**, `Serdar1048/seglint`, default branch `main`, pushed
  2026-12-05, **MIT — reusable-gated (spec-only — it is a Python
  dataset tool, not a runtime library).** Pattern: **model-free
  mask-health checks** with exact thresholds — T001 **empty mask**;
  G001 **>10 components** (a mask with more than 10 disconnected
  components is suspicious); G002 **speckles ≤ max(4, 1e-4×grid)**,
  WARNING from 3 speckles; G003 **small holes ≤ 5e-4×grid**, WARNING at
  ≥0.2% of class area. The takeaway is the *check list + thresholds*,
  not the tool — Vision's gate should run these checks on the mask
  before accepting an erase. Attribution: copy the MIT `LICENSE`
  verbatim from `Serdar1048/seglint` into
  `docs/third-party/seglint-LICENSE` (record the exact copyright line
  from that file) + `THIRD_PARTY_LICENSES.md` entry.
- **Negative results (verified in pass 3):** Aves has no quality metric;
  the ML Kit sample and the TFLite sample evaluate nothing; the Dart
  `image` package has **no PSNR/SSIM in `lib/`** (verified by tree
  listing). **No candidate supplies a PSNR/SSIM before/after comparison
  on-device** — do not claim one exists. The confidence rule + mask-
  health gate is the pattern; a PSNR/SSIM comparison is future work,
  not part of this spec.

## Current state on main `cef63f8` (verified by direct read)

- `app/lib/features/erase/erase_service.dart:136` (on-device success
  path) and `:187` (cloud success path) — `changed: true` is still
  unconditional on both.
- The on-device success path now carries a `verified` flag
  (`sourceIntact && target exists && length match`).
- `changed: false` is now returned on many failure paths (an
  improvement since pass 3 — but the success-path unconditional `true`
  is the remaining gap).
- `app/lib/features/erase/tflite_mask.dart` (the mask — see CV11-1 for
  the session-reuse half).

## Behavior to implement

1. **Confidence rule** (react-native-removebg shape): map each pixel's
   model confidence to alpha with a smooth interpolation across a band
   from `threshold − feather` to `threshold + feather` (defaults
   **threshold 0.5, feather 0.08**); below the band transparent, above
   opaque. Track the bounding box of pixels with alpha > 128. Support
   a matte output for debugging.
2. **Mask-health gate** (seglint shape): before accepting an erase, run
   the checks — empty mask (reject), >10 components (reject), speckles
   ≤ max(4, 1e-4×grid) with a warning from 3, small holes ≤ 5e-4×grid
   with a warning at ≥0.2% of class area. A mask that fails the gate
   is rejected, not silently accepted.
3. **Make `changed` conditional** — `changed: true` only when the
   confidence rule + mask-health gate pass AND the `verified` flag is
   true. An erase that fails the gate reports `changed: false` with a
   named reason.
4. **Calibrate on a real-photo fixture first** — the thresholds above
   are tuned on ISIC 2018 / generic photos. Do not make the gate
   blocking until Glenn supplies a real erase case and the thresholds
   are calibrated on it.

## Target

- `app/lib/features/erase/erase_service.dart:136,187`
- `app/lib/features/erase/tflite_mask.dart`

## Acceptance

- (a) An erase whose mask fails the health gate reports `changed:
  false` with a named reason.
- (b) `changed: true` only when the confidence rule + mask-health gate
  pass AND the `verified` flag is true.
- (c) The thresholds are calibrated on Glenn's real-photo fixture
  (not on ISIC 2018 alone).
- (d) A matte output is available for debugging.

## Verification

- Flutter gate in `app` (`flutter test` — add mask-health tests with
  synthetic masks: empty, >10 components, speckled, holed).
- **Device check on B160V with Glenn's real-photo fixture** (the
  calibration step — cannot be done on the host).

## Sequence

- After CV11-1 (the TFLite session) — the quality gate reads the mask
  the session produces. CV11-1 first, QA10-2 on top of it.
- **Blocked on Glenn's real-photo fixture** for the calibration step —
  the gate must not be made blocking before the fixture exists.

## What NOT to lift

- A PSNR/SSIM comparison (no candidate supplies one on-device — do not
  claim it exists).
- The seglint tool as a runtime dependency (it is a Python dataset tool
  — the *check list + thresholds* are the takeaway, not the tool).
- react-native-removebg / seglint code (reusable-gated — the *patterns*
  are the takeaway, and only after OSS-D2 + attribution).

## Sources

- Pass-3 report §4 (QA10-2); auto-copy spec (QA10-2 gap item);
  Testing/QA 10-pack audit (QA10-2).
