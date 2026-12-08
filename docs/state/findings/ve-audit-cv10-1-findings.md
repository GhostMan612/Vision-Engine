# CV / OCR / Drone 10-Pack Audit — Vision-Engine (handbook lens, SHORT track)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-cv10-1` (detached at `4d08677`, read-only; no edits, commits, or pushes)
**Handbook:** `~/workspace/research_notes/cv-ocr-drone-master-handbook-notes.md` (625 lines, read in full); source PDF `cv_ocr_drone_complete_masterbook_6_w2tp.pdf` (12 pp, undated, no version/metadata; set #44, NEW — no 4-pack predecessor, so no decoder regression is possible)
**Baseline:** Dec-4 adversarial audit, FFmpeg+QA audit (0/2/12), Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings (QA10-1/2/3) — all read for dedup before filing.

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 1 MINOR.**
One new finding (CV10-1, a Pack 5 prescription naming a defect in code that exists today). The dHash lens is a D8 DECISION, not a finding. The Pack 9 golden-CI lens is a DUPLICATE of QAP-3. Everything else in the book is verified N/A for Vision — zero CV surface, verified by grep, not assumed.

## New findings

### CV10-1 (MINOR) — In-place EXIF edits write non-atomically; a crash mid-save can corrupt the user's only copy

**Rule:** Pack 5 §6 — "Never overwrite originals during EXIF edits — write EXIF updates or stripped copies to a `.part` temp file and atomically rename so a crash mid-write never corrupts a user's only photo."

**Evidence:**
- Live path (Flutter shell, the one the MethodChannel actually calls): `app/android/app/src/main/kotlin/com/visionengine/ExifOps.kt:108` — `writeAndVerify` calls bare `exif.saveAttributes()` and returns. Zero `tmp` / `rename` / `flush` / `.part` hits in the 128-line file (grep-verified). No repo-side atomicity of its own; the platform API's contract gives none.
- Native twin, same shape: `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifOps.kt:109` — `saveAttributes()` inside `writeAndVerify`, zero tmp/rename hits in the 128-line file. Currently zero production callers (C-M12) — dead code in production, same fix shape if ever wired.
- Trigger is opt-in, which is why this is MINOR not MAJOR: `_inPlace` defaults to `false` (`app/lib/features/manip/manip_screen.dart:29`); the default path edits a disposable `_edit` copy, so a crash there loses only the copy. Only a user who checks "replace-in-place" puts their only copy on the non-atomic path — but that checkbox is the entire point of the option, and nothing warns that the write is unprotected.
- On main, the sharper instance was the crop/resize direct overwrite — `manip_screen.dart:83-84` `File(_path).writeAsBytesSync(out)` when `_inPlace`, `File(target).writeAsBytesSync(out)` otherwise. That instance is GONE on PR #15's head (the whole crop/resize branch is deleted from the screen; subtitle changes to "EXIF ops"), so the remaining live instance is `saveAttributes()` — and PR #15 does NOT cover it: its rewrite of the Flutter `ExifOps.kt` (path-based API, M1 fix) keeps the bare `saveAttributes()` (new-file line 95), and it touches neither the native `ExifOps.kt` nor any tmp/rename helper. Verified from `gh pr diff 15`, not from the PR body.
- Not covered by any other open PR (checked live: #14/#16/#26–#30/#32 are rename/slideshow/PERF/MCP, none touches either `ExifOps.kt` write path).

**Fix shape:** write EXIF updates to a same-dir `<path>.part` (or tmp) file + flush + atomic rename over the target, mirroring PR #16's tmp+rename manifest publish; apply to the Flutter-shell `ExifOps.kt` first (live path), native twin when C-M12 wires it. The `_edit`-copy default path needs no change (the copy is disposable by construction).

**PR plan (one line):** `app/android/app/src/main/kotlin/com/visionengine/ExifOps.kt` (tmp+flush+rename in `writeAndVerify`) + a crash-mid-write regression test (kill during save → original intact or new file complete, never truncated); laptop/BLU verify: `flutter test` + on-device manip smoke with replace-in-place on.

## Adjudication 1 — Pack 5 dHash burst-dedup: D8 DECISION, not a finding

**Verdict: not filed. The book's dHash prescription names a new capability, not a defect in code that exists today.**

- Zero content-based duplicate detection exists anywhere (grep-verified): the viewer is a flat `List<ViewerRecord>` (`native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt:73-75`, appended in `loadMore` `:237`) with no dedup/grouping/burst/similar handling — zero such hits in the whole viewer directory. What LOOKS like dedup is not content dedup: `Ordering.dedupeSources` (`native/vision-core/src/main/kotlin/com/visionengine/core/Ordering.kt:19`) dedupes identical *sources* (path-level); `Plan.kt` "duplicate target in batch" is name-collision detection; `thumb_store.dart:_dedupe` (`app/lib/library/thumb_store.dart:71`) dedupes concurrent thumbnail *fetches* for one key. `_BURST` is preserved verbatim (`Prefix.kt:23`) — bursts are kept, never grouped.
- No function misbehaves on burst duplicates: renames are name-based with collisions detected, the viewer lists everything it is given. Nothing silently drops, overwrites, or corrupts a burst photo. There is no defect for dHash to fix — only a feature to add.
- **D8 decision shape (so Glenn's call is actionable):** pure-Kotlin 64-bit dHash computed from the already-decoded thumbnail in `PhotoThumbs` (vision-android) — 9×8 grayscale downsample + 64 left/right comparisons, the book's `dHash64` verbatim, zero new dependencies, no model, no network. Thresholds per Pack 5's tiers — Hamming ≤ 5 near-identical, 6–10 burst/crop — NOT the decoder's ≤ 8 rollup (C20: the decoder's single number is a coarser rollup; use the tiers). Store: a `Long` alongside `ViewerRecord` (in-memory per session) or a manifest-adjacent file — the notes' "single SQLite INTEGER" store shape does NOT apply here (Vision has no Room/SQLite by design; DataStore Preferences only for grants). EXIF orientation must be applied before hashing — already available via `PhotoThumbs.applyOrientation` (`:129`, called `:97`). **Excluded from the D8 shape:** the MobileCLIP half of Pack 5 — 512-d vectors + sqlite-vec text-to-photo search — is license-blocked (C8: Apple's AMLR license is research-only; a shipped feature would violate it) and needs a store Vision does not have. Do not paste MobileCLIP without Glenn's licensing call (D6); SigLIP / EmbeddingGemma are cross-repo alternatives, not Vision work.

## Adjudication 2 — Pack 9 golden CI for the Python scripts: DUPLICATE of QAP-3

**Verdict: not filed. Pack 9's golden-CI prescription for Vision's Python scripts is the same fix QAP-3 already filed.**

- QAP-3 (FFmpeg+QA audit, MINOR): "Parity probe has no automated execution: F5 remainder (probe unwired into any test or CI job)" — fix: new `tests/test_parity.py` + `golden_cases.json` freshness check + CI runs it.
- Pack 9's shape, mapped onto Vision: run the golden corpus (`tools/golden_cases.json`, 9 cases) + `tools/parity_probe.py` in CI as a gate. The probe already exists and is runnable — it proves Dart `rename_core` matches `rename_camera_prefixes.py` (exit 0 = full parity; `--no-dart` skips the Dart comparisons and reports SKIPPED, not PASS, on machines without Dart). CI has no Dart, so the CI shape is Python-side assertions + golden freshness, with the Dart half on the laptop host gate — exactly QAP-3's plan. No distinct command, gate, or threshold in Pack 9 changes that.
- What Pack 9 adds beyond QAP-3, judged separately:
  - Latency budgets (ms assertions; the template's 250 ms): **PERF-3 extension note, not a finding.** PERF-3's benchmarks are report-only by design (merged as #33); a budget *gate* would be a new decision, not a defect.
  - `.tlog` replay: **N/A** — no drone/flight logs; zero RTSP/MAVLink anywhere (C7).
  - Rotate-phone device smoke (90°/270°): maps to the standing rotation gap (QA-M14 analog) — recorded, not filed.
  - IoU ≥ 0.75 / CER ≤ 5% thresholds: **N/A** — no detection or OCR to score.
- The other golden half is QA10-1 (exact-bytes manifest golden, Dart + Python) — not re-filed. The CI-honesty half is QAD-3 (SHA pins, failure artifacts, concurrency) — Pack 9's CI template shape is QAD-3's fix input, already recorded in the QA audit (pins re-verified live there: checkout v4.2.2 `11bd71901bbe…`, upload-artifact v4.6.2 `ea165f8d65b6e…`).

## Verified zero-CV-surface table (grep evidence, worktree at 4d08677)

| Surface | Grep | Result |
|---|---|---|
| CameraX / ImageAnalysis / ImageProxy | `camerax\|imageanalysis\|imageproxy` in `app/lib/`, `packages/*/lib/`, `native/*/src/main/`, `tools/` | **0 hits** |
| ML Kit / Tesseract / OpenCV / cv2 | `mlkit\|ml-kit\|tesseract\|opencv\|\bcv2\b` | **0 hits** (earlier "ocr" hits were `docRow` false positives) |
| dHash / pHash / perceptual hash | `dhash\|phash\|perceptual.?hash` | **0 hits** (`LinkedHashMap`/`HashMap` are not hash functions) |
| ONNX / LiteRT / MediaPipe / ZXing | `ortsession\|onnx\|liteit\|mediapipe\|zxing` | **0 hits** — except the TFLite *selfie segmenter* (below), which is not a CV-pack runtime |
| RTSP / Media3 / ExoPlayer | `rtsp\|media3\|exoplayer` (C7) | **0 hits** — Pack 6 greenfield everywhere |
| MAVLink / drone | `mavlink\|drone` | **0 hits** — Pack 7 greenfield |
| Python CV libs | `PIL\|cv2\|numpy\|import Image` in `rename_camera_prefixes.py` + `tools/` | **0 imports** — stdlib-only holds (`logging`, `dataclasses`, `pathlib`, `typing`, `binascii`, `struct`, `zlib` only) |
| OCR | `ocr` (case-insensitive) | **0 real hits** — `docRow` false positives only |
| The one ML surface that DOES exist | `tflite` | **TFLite selfie segmenter only** — `app/lib/features/erase/tflite_mask.dart:80` loads `assets/models/selfie_segmenter.tflite` (249,537 bytes) for the eraser; a segmenter, not a Pack 1–3 vision runtime. Its quality-evaluation gap is QA10-2, already filed — not re-filed here. |

- `ExifReader.kt` re-verified: `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifReader.kt:84` records `TAG_ORIENTATION` as metadata; zero `rotate`/`Matrix` hits in the file — it records orientation, rotates no pixels. Pixel rotation lives in `PhotoThumbs.applyOrientation` (`:129`, called `:97`), which handles all 8 EXIF values — B2 closed in code (Sensors audit), re-verified, not re-filed.
- Pack 1's `setIntraOpNumThreads(2)` is correct for Glenn's phone (Dimensity 6300, exactly 2 performance cores — same correction as the Local AI book and LexiForge LA-M1) but there is no inference runtime in Vision to apply it to — **N/A**, recorded, not filed.

## Pack 5's other prescriptions (covered / N/A, with evidence)

| Prescription | Verdict |
|---|---|
| Apply EXIF orientation before cropping/hashing | **COVERED** — `PhotoThumbs.applyOrientation` (`:129`, all 8 values, called `:97`); the D8 dHash shape must hash the oriented thumb, not the raw bytes. |
| Strip GPS/serial/software tags before public share | **COVERED in substance** — `stripGps` exists (native `ExifOps.kt:69`, zero callers = C-M12; Flutter shell wired via manip screen "Strip GPS") and there is **zero share/export surface** (no `ACTION_SEND`/`Share` — Security load verified), so there is no share path to leak from. The atomic-write half of the same rule is CV10-1. |
| Chain-of-custody: SHA-256 on raw original before thumbnails, log both hashes in SQLite | **N/A with reason** — Vision has no SQLite by design (no Room; DataStore Preferences only for grants), so there is no log to write to. Per-photo SHA-256 exists in a different shape: the rename byte-proof (`parity_probe.py` proves pure renames preserve bytes via SHA-256 before/after execute; DCIM round-trip hashing) and the reference manifest (`tools/make_reference_manifest.py`, `hashlib`, CRLF-normalized SHA-256). Logging hashes in SQLite presumes a store Vision deliberately does not have — spec note, not a defect. |
| MobileCLIP 512-d + sqlite-vec text-to-photo search | **N/A + license-blocked** — zero embedding/retrieval hits (QA audit re-verified); C8 (AMLR research-only) bars product use without Glenn's licensing call (D6). |
| 4-point warp / CLAHE / motion gate / thermal LUT (Packs 4, 8) | **N/A** — no OCR, no trail-cam, no thermal/UVC hardware in any repo; pure new capability. |

## Pack 10 decoder (22 rows, NEW — no prior decoder, no regression possible)

Rows relevant to Vision: row 12 (dHash ≤ 8 — use Pack 5's tiers, C20, not the rollup) → D8 decision; row 14 (strip EXIF via atomic `.part` — CV10-1); row 22 (golden fixture CI — QAP-3 duplicate). All other rows require a CameraX / YOLO / OCR / RTSP / MAVLink / CLIP surface that does not exist in Vision — **N/A**, not filed. Template 2 (offline OCR + dHash dedup + EXIF forensics) is the D8/CV10-1 shape, not a description of current code.

## Book corrections recorded (do not copy the broken forms)

1. **C20 — decoder vs Pack 5 threshold rollup:** the decoder says "Hamming ≤ 8" while Pack 5's table says ≤ 5 = near-identical, 6–10 = burst/crop. Use Pack 5's tiers, not the decoder's single number.
2. **C19 — Pack 9's CI snippet is a template, not a drop-in:** it assumes a `vision_pipeline` module that exists nowhere; IoU ≥ 0.75 and CER ≤ 5% are template thresholds, not measured baselines.
3. **C16 — Pack 6's RTSP latencies are unsourced ranges** (150–400 ms buffers, 120–300 ms RTP/UDP, etc.) — measure on Glenn's hardware before promising latency. `rtsp://192.168.42.1:554/live` is a placeholder; `RtspMediaSource` is `@UnstableApi`.
4. **C1 — the book pins NO versions for anything.** Filled in live by the ingester (recorded as book pins, not re-verified here): CameraX 1.7.0 (Nov 18, 2026), Media3 1.11.1, ONNX Runtime Android 1.32.0, LiteRT 2.4.0, ML Kit bundled text-recognition 16.0.1, Tesseract Android 4.9.0. Pack 4's `<pinned-bundled-version>` is a literal placeholder — use 16.0.1.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

QAP-3 (Pack 9 golden CI — see adjudication 2), QAD-3 (CI honesty — Pack 9's template is its fix input), QA10-1 (manifest exact-bytes golden), QA10-2 (eraser quality evaluation — the TFLite segmenter's gap), QA10-3 (shuffled Python suite), B2 (EXIF orientation — closed in code), C-M12 (native `ExifOps` wire-or-delete — the native twin of CV10-1's write path), C-M9 (ThumbnailCache thread-safety), DF-1/DF-2/DF-3, G10-1/G10-2, SN-1, PERF-1/2/3/4/5, MCP-1, MCP-3, FF10-1 (failed MP4 export leaves no partial file — the same *shape* as CV10-1's crash-mid-write, but a different site; CV10-1 is the EXIF-write instance, not a re-filing), M1 (ExifOps path-based API — PR #15's fix; CV10-1 is the atomicity half, not the API half).

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~04:50 CST)

All ten code PRs still **CONFLICTING / DIRTY** (coordinator mid-rebase, heads unchanged since ~01:30 CST); #35 and #36 MERGEABLE/UNSTABLE (CI fail, manifest-check pattern):

| PR | State |
|---|---|
| #14 Flutter rename integrity | CONFLICTING |
| #15 Flutter slideshow/manip | CONFLICTING (verified from its diff: removes the main `writeAsBytesSync` instance, keeps bare `saveAttributes()` — does NOT cover CV10-1) |
| #16 native rename safety | CONFLICTING |
| #26 fix(dart) MCP-1 | CONFLICTING |
| #27 fix(dart) FF10-1 | CONFLICTING |
| #28 fix(dart) MCP-3 Dart | CONFLICTING |
| #29 feat(native) PERF-2 | CONFLICTING |
| #30 perf(viewer) PERF-4 | CONFLICTING |
| #32 perf(renamer) PERF-5 | CONFLICTING |
| #35 Testing/QA 10-pack handbook docs | MERGEABLE, UNSTABLE |
| #36 Play Billing & Store Release 10-pack handbook docs | MERGEABLE, UNSTABLE — NEW since the brief; not audited here |

None of CV10-1 is covered by any of these PRs. The D8 decision (dHash) and the QAP-3 duplicate (Pack 9) need no PR.

## Method note

- Read in full: CV/OCR/Drone notes (625 lines), Dec-4 adversarial audit, FFmpeg+QA audit, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings.
- Every identifier cited above was grepped against the worktree before use. Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- The Python suite was NOT re-run for this track: nothing in the two adjudications hinges on test behavior, and the QA audit already ran it read-only at this exact head (48 passed, 10.82s). No code, fixtures, or tests were edited; no clone/fetch/commit/push.
- The `~/workspace/ve-audit-cv10-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
