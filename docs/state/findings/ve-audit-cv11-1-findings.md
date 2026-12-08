# CV / OCR / Drone 10-Pack v1.1 Audit — Vision-Engine (handbook lens, DELTA track)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-cv11-1` (detached at `4d08677`, read-only; no edits, commits, or pushes)
**Handbook:** `~/workspace/research_notes/cv-ocr-drone-master-handbook-notes.md` (779 lines, v1.1 patched, read in full); source PDF in draft PR #39 (12 pp; Title now carries "(v1.1 Patched)")
**Baseline:** CV 10-pack v1 findings `~/workspace/ve-audit-cv10-1-findings.md` (verdict 0/1/0 — CV10-1 only) — read in full for dedup before filing. The other audit reports (Dec-4 adversarial, FFmpeg+QA, Kotlin 10-pack, Perf/MCP/FFmpeg-10pack, Sensors, Graphics 10-pack, Dart/Flutter 10-pack, QA 10-pack, Play Billing 1–3) were NOT re-read cover-to-cover for this delta track; their findings are cited through the v1 findings file's dedup record, which was read, and every identifier cited below was grepped or read against the worktree before use.
**Delta scope:** v1.1 is a PATCHED re-issue of a book the v1 track already audited. Per the notes' full-text diff (26 lines), the only substantive book change is the C8 MobileCLIP license gate (two places) plus metadata and a layout reflow. The C10 amendment (Vision HAS a live TFLite surface) is a notes-side correction of a v1 ingest gap, not a book change. This track adjudicates the delta plus the one new live finding (C10a).

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 1 MINOR.**
One new finding (CV11-1, C10a — per-call Interpreter creation). Everything else in the v1.1 delta is a book correction, a decision, or verified N/A.

## New findings

### CV11-1 (MINOR) — `tfliteMask()` creates a new TFLite Interpreter on every erase; no session reuse, no warmup, no single-slot guard

**Rule:** Pack 1 §2 — "Always warm up & reuse sessions (OrtSession/LiteRT Interpreter creation takes 100–600 ms — load once on a background dispatcher, run 1 dummy warmup tensor, reuse behind a single-slot guard)."

**Evidence:**
- Live path: `app/lib/features/erase/tflite_mask.dart:22` — `tfliteMask()` calls `_createInterpreter()` on every invocation.
- `tflite_mask.dart:77-84` — `_createInterpreter()` loads the asset from the bundle on every call (`rootBundle.load('assets/models/selfie_segmenter.tflite')` at :80) and constructs a fresh `Interpreter.fromBuffer(Uint8List.sublistView(asset))` at :81.
- Zero caching anywhere: grep for `Interpreter` across `app/lib/` returns only `tflite_mask.dart` (the local at :22, the constructor at :81); grep for `static.*Interpreter` / `late.*Interpreter` / `_interpreter` across `app/lib/features/erase/` returns nothing — no stored instance, no singleton, no cached `Future`, no warmup tensor, no guard.
- Call-site count: exactly one production wiring — `app/lib/features/erase/erase_service.dart:29` (`_maskFn = maskFn ?? tfliteMask`). One erase = one `tfliteMask` call = one Interpreter create + one 249,537-byte asset reload.
- No leak half: `interpreter.close()` in `finally` (`tflite_mask.dart:72-73`) — every path closes, including the early `return heuristicMask(...)` paths inside `try` (the `finally` still runs). The defect is latency, not a leak. The asset bytes are also re-read from the bundle on every call (`rootBundle.load` at :80), so the per-call cost is create + load, not create alone.
- Cost: the book's own range is 100–600 ms per Interpreter creation, plus the asset reload. Every erase pays the full create cost.
- Severity is MINOR, not MAJOR: the eraser is user-triggered (one tap = one erase), not a hot path and not a frame loop; there is no wrong output, no crash, and no leak. The cost is paid latency on every erase, and it is exactly the anti-pattern Pack 1 names.
- Not covered by any open PR: all 14 open PRs checked live — zero erase/tflite files in any diff (#14/#15/#16/#26–#30/#32 CONFLICTING/DIRTY; #35–#39 MERGEABLE/UNSTABLE; see table below).
- Distinct from QA10-2: QA10-2 is the model *output-quality* gap (no evaluation of what the mask contains); CV11-1 is the session-*lifecycle* gap (how the runtime is created). Same file area, different defect — both stand.

**Fix shape (per decision CV-D11):** one warm Interpreter, created once on first use (background), 1 dummy warmup tensor on load, reused behind a single-slot guard (a `tflite_flutter` Interpreter is not thread-safe), closed on dispose. Concretely: a small session holder (e.g. a `TfliteSession`/`MaskEngine` class owning a lazily-created `Interpreter`, or a cached `Future<Interpreter>` + guard) replacing the per-call `_createInterpreter()`; keep the `heuristicMask` fallback on creation failure and replace the per-call `finally`-close with dispose-on-teardown. Keep the `MaskFn` typedef/injectable shape so `erase_service_test.dart`'s injected masks still work.

**PR plan (one line):** `app/lib/features/erase/tflite_mask.dart` (cached warm Interpreter + single-slot guard + dispose) + a test asserting the second erase reuses the same session (e.g. via an injected counting factory); laptop/BLU verify: `flutter test` + on-device erase smoke, two consecutive erases.

## Item 1 — The "ZERO CV surface" correction, precise statement

The v1 shorthand was imprecise, but the v1 track did NOT miss the segmenter: its zero table covered CameraX / ML Kit / Tesseract / OpenCV / ONNX / MediaPipe / ZXing / RTSP / MAVLink = zero, AND it recorded the TFLite selfie segmenter as the one ML surface that does exist. Re-verified this track, all from the worktree at `4d08677`:

- `tflite_flutter: 0.12.1` at `app/pubspec.yaml:49` — confirmed (matches the notes).
- Model `app/assets/models/selfie_segmenter.tflite`, 249,537 bytes — confirmed by `ls -l`.
- On-device engine default: `app/lib/features/erase/erase_screen.dart:26` (`EraseEngine _engine = EraseEngine.onDevice`), dropdown label at :120 ("On-device (TFLite / local fallback)").
- Cloud HTTP POST path exists: `app/lib/features/erase/erase_service.dart` `_defaultErase` (:37-61) posts to a user-configured endpoint (`settings.eraserEndpoint`, defaults to `''`). Its contract defects are QAD-2, already filed — NOT re-filed here.
- Zero-surface re-grep this track (`camerax|mlkit|ml-kit|tesseract|opencv|onnx|mediapipe|zxing|rtsp|mavlink|media3|exoplayer` across `app/lib/`, `packages/*/lib/`, `native/*/src/main/`, `tools/`): the only hits were `MediaPipeline` — a substring false positive on "mediapipe" (the app's own thumbnail pipeline class), not MediaPipe.
- **Corrected statement: zero CameraX / ML Kit / Tesseract / OpenCV / ONNX / MediaPipe / ZXing / RTSP / MAVLink; ONE live TFLite segmenter** (bundled `selfie_segmenter.tflite` via `tflite_flutter` 0.12.1) in the erase feature.
- The segmenter's existence is NOT a finding (shipped feature). Its quality gap is QA10-2 (already filed); its lifecycle gap is CV11-1 (filed above).

## Item 3 — C8 fixed in v1.1 (book correction, not a repo finding)

Verified in the notes: Pack 5's toolkit row now carries "License warning: research-only weights — use Apache/MIT SigLIP/OpenCLIP for commercial apps" and the decoder row reads "MobileCLIP (research-only; use Apache SigLIP for prod)". The book's recommendation matches the v1 correction in substance (AMLR research-only; SigLIP Apache 2.0 / EmbeddingGemma as licensed-clean alternatives). CV-D6 is effectively answered by the book; Glenn's explicit call still stands formally. No MobileCLIP finding filed — zero embedding/retrieval hits in Vision (QA audit re-verified).

## Item 4 — Still wrong in v1.1 (book corrections, do not copy)

- **C1 — still NO version pins anywhere.** The Pack 4 snippet STILL prints the literal placeholder `implementation("com.google.mlkit:text-recognition:<pinned-bundled-version>")` (v1.1 text line 284 per the notes). The live pins still stand and are still the only pins in play: CameraX 1.7.0, Media3 1.11.1, ONNX Runtime 1.32.0, LiteRT 2.4.0, ML Kit bundled 16.0.1, Tesseract Android 4.9.0.
- **C15 — "4-pt warp + CLAHE boosts accuracy 2x" STILL printed** (v1.1 text line 293). Still an unsourced multiplier; do not quote it as a result.
- **C16 — Pack 6 RTSP latencies UNCHANGED** (120–300 ms RTP/UDP, 200–450 ms RTP/TCP, 80–250 ms WebRTC, 40–100 ms USB UVC). Still template values, not measurements.
- **C18 — "80% battery" STILL printed** (v1.1 text lines 449, 456; also the Pack 10 banner "80% Less Burn"). Still unsourced.
- **C19 — Pack 9 thresholds UNCHANGED.** IoU ≥ 0.75 and CER ≤ 5% are still template thresholds, not measured baselines; the Python snippet STILL assumes a `vision_pipeline` module that exists nowhere.
- **C20 — decoder rollup inconsistency UNCHANGED.** Decoder still says "Hamming ≤ 8" while Pack 5's table still says ≤ 5 = near-identical, 6–10 = burst/crop. Use Pack 5's tiers.

## Item 5 — v1.1 deltas vs v1 (what changed, what did not)

- The v1.1 book change is a single-issue patch (C8 license gate in two places) + metadata + a layout reflow (26-line diff per the notes' full-text diff). C10 is a notes-side amendment (v1 ingest gap), not a book change.
- **dHash (CV-D8): verdict UNCHANGED (still a decision, not a finding) but WIDENED in the notes** — the question is now "audit the live erase path (CV-D11/CV-D12) and add the dHash/golden-CI halves?" rather than "adopt or keep out". NOT re-decided here.
- **Pack 9 / QAP-3 duplicate: UNCHANGED** — still a duplicate, not re-filed.
- **Zero-surface table: only the segmenter nuance (Item 1).**
- **No other NEW prescription naming a defect in code that exists today was found in the v1.1 delta.** The one new live defect is C10a → CV11-1.
- Pack 1's `setIntraOpNumThreads(2)` is correct for Glenn's phone (Dimensity 6300, exactly 2 performance cores — same as the Local AI book and LexiForge LA-M1), but there is no ONNX Runtime session in Vision to apply it to, and the TFLite path has no thread-count setting in `tflite_mask.dart`. Recorded, not filed. The 16 KB ELF gate half of Pack 1 (the `tflite_flutter` AAR also needs the `readelf` check) is K3-5's laptop check, already filed — not a new finding.

## Item 6 — Decisions (CV-namespaced; Glenn's call, none filed as findings)

- **CV-D8 — Vision: dHash burst-dedup + Pack 9 golden CI** (widened — see Item 5). Glenn's call.
- **CV-D11 — Vision erase path: adopt Pack 1's session-reuse shape?** One warm interpreter, reused behind a single-slot guard, dummy warmup tensor on load. Glenn's call; CV11-1 is the implementation shape if he says yes.
- **CV-D12 — Vision cloud erase path: keep or cut?** `EraseEngine.cloud` (`_defaultErase` — HTTP POST to an endpoint) alongside the on-device engine; the book is offline-first. Glenn's call. Distinct from QAD-2: D12 is whether the cloud path stays at all; QAD-2 is the hardening of the path if it stays (contract tests, timeout, plain-HTTP acceptance).
- **CV-D13 — Vision placement: new draft PR for the v1.1 book?** Fit went LIGHT → MEDIUM (C10). The v1 placement was short-load-only; PR #39 exists as the draft. Glenn's call.
- **CV-D6 — MobileCLIP licensing:** effectively answered by the book (SigLIP for prod); Glenn's explicit call still stands formally.
- D1–D5, D7, D9, D10 are other repos' decisions (IndiOSINT OCR, CameraX bump, HuntingDog drone, telemetry schema, RTSP adoption, Tagger B2, MAVLink library, golden CI order) — not Vision's; recorded here only as out of scope.

## Item 7 — Pack 10 decoder (v1.1)

v1.1 changed ONE decoder row (the MobileCLIP row — it now carries the research-only gate). The other 21 rows are unchanged from v1, so they are NOT re-adjudicated — the v1 findings file's adjudication stands (row 12 dHash ≤ 8 → CV-D8, use Pack 5's tiers per C20; row 14 strip EXIF via atomic `.part` → CV10-1; row 22 golden fixture CI → QAP-3 duplicate; all other rows N/A — they require a CameraX / YOLO / OCR / RTSP / MAVLink / CLIP surface that does not exist in Vision).

- **Changed row adjudication:** "Search offline photos by text description — MobileCLIP (research-only; use Apache SigLIP for prod) + sqlite-vec" → **N/A + license-blocked** (zero embedding/retrieval hits in Vision; C8 fixed in book; CV-D6 formally open). Not filed.
- **Newly live row:** "Cut mobile CV latency 3–4× on CPU — INT8 quantization + session reuse" (Pack 1) → the session-reuse half is **CV11-1** (filed above); the INT8 half is **N/A** (the bundled segmenter is a fixed asset; no quantization step exists in the app to change).
- Template 2 (offline OCR + dHash dedup + EXIF forensics) is the CV-D8/CV10-1 shape, not a description of current code — unchanged from v1.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

CV10-1 (in-place EXIF writes non-atomic — the same tmp+rename *shape* as CV11-1's fix family, but a different site; not a re-filing), QAP-3 (Pack 9 golden CI), QAD-2 (cloud-erase HTTP boundary — the live defect on the erase cloud path), QAD-3, QA10-1/2/3 (QA10-2 is the segmenter's quality gap — distinct from CV11-1's lifecycle gap), B2 (EXIF orientation — closed in code), C-M12 (native `ExifOps` wire-or-delete), C-M9 (ThumbnailCache thread-safety), DF-1/2/3, G10-1/2, SN-1, PERF-1/2/3/4/5, MCP-1, MCP-3, FF10-1, K3-1/K3-3/K3-4/K3-5 (K3-5 covers the `tflite_flutter` AAR 16 KB check), C-M11/C-M13, FFM-1/2/3/4.

## Open PRs at audit time (live `gh pr list` + per-PR diff check, 2026-12-05 ~11:40 CST)

All ten code PRs still **CONFLICTING / DIRTY** (coordinator mid-rebase, heads unchanged); the five handbook PRs are MERGEABLE/UNSTABLE (CI fail, manifest-check pattern). Zero erase/tflite files in any diff — none covers CV11-1.

| PR | State | erase/tflite files in diff |
|---|---|---|
| #14 Flutter rename integrity | CONFLICTING | 0 |
| #15 Flutter slideshow/manip | CONFLICTING | 0 |
| #16 native rename safety | CONFLICTING | 0 |
| #26 fix(dart) MCP-1 | CONFLICTING | 0 |
| #27 fix(dart) FF10-1 | CONFLICTING | 0 |
| #28 fix(dart) MCP-3 Dart | CONFLICTING | 0 |
| #29 feat(native) PERF-2 | CONFLICTING | 0 |
| #30 perf(viewer) PERF-4 | CONFLICTING | 0 |
| #32 perf(renamer) PERF-5 | CONFLICTING | 0 |
| #35 Testing/QA 10-pack handbook docs | MERGEABLE, UNSTABLE | 0 |
| #36 Play Billing handbook docs | MERGEABLE, UNSTABLE | 0 |
| #37 OSS Licensing handbook docs | MERGEABLE, UNSTABLE | 0 |
| #38 Multimedia handbook docs | MERGEABLE, UNSTABLE | 0 |
| #39 CV v1.1 handbook docs | MERGEABLE, UNSTABLE | 0 |

## Method note

- Read in full: v1.1 notes (779 lines), v1 findings file (~/workspace/ve-audit-cv10-1-findings.md). The v1.1 notes' §12 correction record and §13–§15 decision/placement sections were read, not skimmed.
- Every identifier cited above was grepped or read against the worktree before use. `tflite_mask.dart` and `erase_service.dart` were read in full (not just grepped); `erase_screen.dart` was read for the engine default. Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- The Python suite was NOT re-run for this track: nothing in the v1.1 delta hinges on test behavior, and the QA audit already ran it read-only at this exact head (48 passed, 10.82s).
- No code, fixtures, or tests were edited; no clone/fetch/commit/push. Worktree clean at finish.
- The `~/workspace/ve-audit-cv11-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
