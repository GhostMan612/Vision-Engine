# On-Device Computer Vision, OCR & Drone Telemetry — Complete 10-Pack Masterbook Notes

## Source

- **v1:** `~/workspace/user/files/cv_ocr_drone_complete_masterbook_6_w2tp.pdf`
  - **Size:** 1,365,285 bytes · **Pages:** 12 (A4) · **Producer:** pypdf
  - **Metadata:** none — no Title, Author, date, or version printed anywhere.
- **v1.1:** `~/workspace/user/files/cv_ocr_drone_complete_masterbook_v1_1_4_hh6b.pdf`
  - **Size:** 1,365,687 bytes (+402 vs v1) · **Pages:** 12 (A4) · **Producer:** pypdf
  - **Metadata:** now present — Title "On-Device Computer Vision, OCR & Drone / RTSP Telemetry —
    Complete 10-Pack Masterbook (v1.1 Patched)", Author "Sovereign Engineering Masterbook
    Series", Subject "LiteRT/ONNX, CameraX, YOLO/ByteTrack, Offline OCR, pHash/MobileCLIP
    License Gate, RTSP/WebRTC & MAVLink".
- **Status:** set #46 in the master count (the v1 notes header said "#44" — numbering corrected
  here; the five 5 Dec sets are #42 Play Billing, #43 OSINT/GEDCOM, #44 Mesh/CRDT, #45 Doc
  Publishing, #46 CV/OCR/Drone). v1.1 is a REVISION of set #46, not a new set and not an
  expansion; no prior 4-pack notes exist.
- **Shape note:** this book is 12 pages, not 21. Pack 10 is 3 pp; Packs 1–9 are 1 pp each.
  Cheat-sheet depth throughout — terse vs the 2-page packs of the other 10-packs. Pack 10 sits
  FIRST in the PDF file order, then Packs 1–9 (same file order as the C++/JUCE book).

## Changelog

- 5 Dec 2026: notes created from the full 12-page v1 PDF (read in full via `pdftotext -layout`).
  No prior notes to diff against. All corrections verified against Glenn's code or live
  sources on 5 Dec 2026.
- 5 Dec 2026 (later): **v1.1 ingested — full-text diff of v1.1 against v1** (`pdftotext -layout`
  on both, `diff`: 26 lines total). Notes rewritten in place. The v1.1 change is a single-issue
  patch: the MobileCLIP license gate (C8) is now printed in the book itself. Everything else
  is byte-identical in substance (one layout reflow, trailing blank lines removed). See
  "v1 → v1.1 changes" below. Still-open repo items re-verified against current mains:
  HuntingDog 485807f, IndiOSINT 2575092, Tagger de0942a, Vision 4d08677, LexiForge 20a91db,
  Atlas ec1b005. One v1 ingest gap found and corrected: **C10 amended — Vision Engine DOES
  have a live on-device TFLite surface** (the v1 grep searched CameraX/ML Kit/Tesseract/OpenCV
  only and missed `tflite_flutter`).

## v1 → v1.1 changes — what changed, what was FIXED, what is still wrong

Verified by full-text diff of the two PDFs (26 diff lines, all accounted for below). v1.1 is
12 pp, same pack order, same file order (Pack 10 first).

### Changed in v1.1

1. **Pack 5 toolkit, MobileCLIP row — license gate ADDED (the only substantive content change).**
   v1: "512-d L2-normalized vector stored in sqlite-vec — Enables offline text-to-photo search
   (\"red truck at gate\")". v1.1: "512-d L2-normalized vector stored in sqlite-vec — Offline
   text-to-photo search. **License warning: research-only weights — use Apache/MIT SigLIP/OpenCLIP
   for commercial apps**". Note the "red truck at gate" example query is dropped in v1.1.
2. **Pack 10 decoder row — license gate ADDED.** v1: "Search offline photos by text description
   — MobileCLIP 512-d vectors + sqlite-vec". v1.1: "Search offline photos by text description —
   **MobileCLIP (research-only; use Apache SigLIP for prod)** + sqlite-vec".
3. **Metadata added** (see Source above): Title now carries "(v1.1 Patched)", Author "Sovereign
   Engineering Masterbook Series", Subject names the "MobileCLIP License Gate".
4. **Layout reflow, no content change:** the decoder row "Cut continuous phone vision battery
   80%" re-wrapped across different line breaks (same words, same "80%" figure).
5. **Trailing blank lines** removed at end of file.

### FIXED in v1.1

- **C8 — MobileCLIP license gate.** The book now prints the research-only warning itself, in
  both Pack 5 and the decoder, and recommends SigLIP/OpenCLIP for commercial apps — exactly
  the v1 correction (AMLR research-only; SigLIP Apache 2.0 / EmbeddingGemma as licensed-clean
  alternatives). D6 is effectively answered by the book's own recommendation (SigLIP for prod);
  Glenn's explicit licensing call still stands formally, but there is no longer a book-vs-code
  conflict to resolve. The book's recommendation matches the v1 correction verbatim in
  substance; the only delta is the book names "Apache/MIT SigLIP/OpenCLIP" where the v1 notes
  named "SigLIP (Apache 2.0) or the hub's EmbeddingGemma spine".

### Still wrong in v1.1 — NOT fixed

- **C1 — still NO version pins anywhere.** The Pack 4 snippet STILL prints the literal
  placeholder `implementation("com.google.mlkit:text-recognition:<pinned-bundled-version>")`
  (v1.1 text line 284). The v1 live pins still stand and are still the only pins in play:
  CameraX 1.7.0; Media3 1.11.1; ONNX Runtime 1.32.0; LiteRT 2.4.0; ML Kit bundled 16.0.1;
  Tesseract Android 4.9.0.
- **C15 — "4-pt warp + CLAHE boosts accuracy 2x" STILL printed** (v1.1 text line 293). Still an
  unsourced multiplier; do not quote it as a result.
- **C16 — Pack 6 RTSP latencies UNCHANGED** (120–300 ms RTP/UDP, 200–450 ms RTP/TCP, 80–250 ms
  WebRTC, 40–100 ms USB UVC). Still template values, not measurements.
- **C18 — "80% battery" STILL printed** (v1.1 text lines 449, 456; also the Pack 10 banner
  "80% Less Burn"). Still unsourced.
- **C19 — Pack 9 thresholds UNCHANGED.** IoU ≥ 0.75 and CER ≤ 5% are still template thresholds,
  not measured baselines; the Python snippet STILL assumes a `vision_pipeline` module that
  exists nowhere. The `.tlog` replay idea is still the strongest idea in the pack.
- **C20 — decoder rollup inconsistency UNCHANGED.** Decoder still says "Hamming ≤ 8" while
  Pack 5's table still says ≤ 5 = near-identical, 6–10 = burst/crop. Use Pack 5's tiers.

### Repo-side corrections — re-verified status (5 Dec 2026, current mains)

- **C2, C3, C4, C5, C6, C7, C9, C11, C12, C13, C14, C17 — HOLD.** All re-verified against
  current mains (details in §12). One path correction: C4's `QrCameraScanner.kt` lives in
  `com/sovereign/mantle/ui/`, not `camera/` (the v1 notes cited the filename without the
  package dir); the quote is at :79, `image.close()` at :117, both confirmed.
- **C10 — AMENDED (v1 ingest gap, not a repo change).** Vision Engine DOES have a live
  on-device ML surface, missed by the v1 grep. See §12 C10 for the full amendment: a bundled
  `selfie_segmenter.tflite` run through `tflite_flutter: 0.12.1` in the erase feature, plus a
  NEW live finding (per-call Interpreter creation — the exact anti-pattern Pack 1 warns
  against). Vision fit is upgraded LIGHT → MEDIUM.

## 1. Pack Map

| Pack | Title | Core topics | Pages |
|------|-------|-------------|-------|
| 10 | Gallery, Decoder & Index | 4 blueprints, 22-row decoder, 3 prompt templates, Top 8 Golden Rules | 3 pp (first in file order) |
| 1 | On-Device Vision Runtimes | LiteRT, ONNX Runtime XNNPACK, MediaPipe, 16 KB ELF | 1 pp |
| 2 | CameraX & Tensor Hygiene | KEEP_ONLY_LATEST, close() in finally, letterbox, rotation | 1 pp |
| 3 | YOLO / RT-DETR, NMS & Track | IoU NMS 0.45, inverse letterbox, ByteTrack IDs, Canvas | 1 pp |
| 4 | Offline OCR & Dewarping | Bundled ML Kit, Tesseract LSTM, 4-pt warp, whitelists | 1 pp |
| 5 | pHash/dHash & Forensics | 64-bit dHash, Hamming dist, MobileCLIP, EXIF privacy/SHA | 1 pp |
| 6 | Low-Latency RTSP & Media3 | 150 ms buffer, RTP-over-TCP, hardware Surface, reconnect | 1 pp |
| 7 | MAVLink & Tactical HUD | GLOBAL_POSITION_INT, ATTITUDE, stale >2 s alarm, FOV | 1 pp |
| 8 | Motion, Trail-Cam & Thermal | Sub-ms motion gate, CLAHE dusk, Ironbow LUT, FGS watch | 1 pp |
| 9 | Golden CI & Latency Budgets | Fixed fixture IoU/CER tests, 33 ms budget, .tlog replay | 1 pp |

**Pack 10 blueprints:**
- **A. Live CameraX + YOLO / ByteTrack** — CameraX → ONNX/LiteRT → Compose HUD. Packs 1, 2, 3, 9.
- **B. Offline Document OCR & Forensics** — 4-pt warp → ML Kit/Tess → dHash + EXIF. Packs 4, 5.
- **C. Drone Recon RTSP + MAVLink HUD** — Media3 RTSP → MAVLink v2 → Map + FOV. Packs 6, 7.
- **D. Motion-Gated Trail-Cam & Thermal** — 0.5 ms motion → CLAHE/UVC → Golden CI. Packs 8, 9.

**Pack 10 decoder: 22 rows, verified by counting.** No regression possible (no prior decoder).
**Pack 10 Top 8 Golden Rules:** 1 Close Every ImageProxy (close() in finally + KEEP_ONLY_LATEST) ·
2 Letterbox + Rotate (never squash aspect ratios or skip rotationDegrees) ·
3 Reuse Buffers & Sessions (1 pre-allocated FloatBuffer, 1 warm runtime session) ·
4 Motion-Gate Heavy Models (wake YOLO only on motion, ~80% battery/heat) ·
5 Bundle Offline OCR (bundled ML Kit or noBackupFilesDir tessdata for Airplane Mode) ·
6 Alarm Stale Telemetry (MAVLink linkAgeMs > 2 s; never display frozen drone GPS) ·
7 Hash Originals First (raw SHA-256 + 64-bit dHash before stripping EXIF for sharing) ·
8 Gate Golden Fixtures in CI (IoU, OCR accuracy, latency, 16 KB ELF alignment).

## 2. Pack 1 — On-Device Vision Runtimes (LiteRT, ONNX Runtime, MediaPipe)

**Runtime chooser (as printed):**

| Runtime | Best fit | Key operational rule |
|---------|----------|----------------------|
| LiteRT (TFLite) | Smallest APK; Google GPU/XNNPACK delegates | Prefer INT8 quantized models for 3–4× CPU speedup |
| ONNX Runtime | Cross-platform Kotlin + Python parity (YOLO, CLIP, OCR) | Enable XNNPACK; cap intra-op threads to big cores (2–4) |
| MediaPipe Tasks | Turnkey face, hand, pose, segmentation & object tasks | Bundle .task models in noBackupFilesDir for offline |
| OpenCV | Classical CV: warp, CLAHE, contours, motion diff | Never run heavy pixel loops in Kotlin when Mat ops take 1 ms |

**Copy-ready — ONNX Runtime Mobile init (Kotlin, as printed, with the thread count that matters):**

```kotlin
val opts = OrtSession.SessionOptions().apply {
    setIntraOpNumThreads(2) // Match big performance cores on mid-range Android!
    setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
    runCatching { addXnnpack(mapOf("intra_op_num_threads" to "2")) }
}
val session = OrtEnvironment.getEnvironment().createSession(modelPath, opts)
// Verify every native runtime AAR (.so) passes 16 KB ELF alignment before Play upload!
```

**Rules as printed:** avoid deprecated NNAPI delegates on Android 15+ (default to XNNPACK CPU
pinned to performance cores; wrap optional GPU/NPU delegates in `runCatching` so driver quirks
never crash cold start). Always warm up & reuse sessions (OrtSession/LiteRT Interpreter creation
takes 100–600 ms — load once on a background dispatcher, run 1 dummy warmup tensor, reuse behind
a single-slot guard). Gate the final AAB with `readelf -l` — Play's Feb 1, 2027 16 KB requirement
never blocks a release.

**→ Glenn:** Pack 1's `setIntraOpNumThreads(2)` is right for your phone — Dimensity 6300 has
exactly 2 performance cores (2× A76 + 6× A55). Same number as the Local AI book's n_threads=2
correction and the LexiForge LA-M1 finding (n_threads=4 encoded twice, test-locked).

**v1.1 note:** Pack 1 is unchanged in v1.1 — but it now has a LIVE in-repo consumer to audit.
Vision's erase feature runs a bundled TFLite model through `tflite_flutter` and re-creates the
Interpreter on every call (see C10 amendment). Pack 1's "load once, warm up, reuse behind a
single-slot guard" is now a concrete fix shape for live code, not just a rule for future work.

## 3. Pack 2 — CameraX & Tensor Hygiene

**Zero-freeze analyzer pattern (as printed):**

```kotlin
val analysis = ImageAnalysis.Builder()
    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
    .build()

analysis.setAnalyzer(inferenceExecutor) { proxy ->
    try {
        val rot = proxy.imageInfo.rotationDegrees
        val tensor = letterboxToSquare(proxy, targetSize = 640, rotationDeg = rot)
        emitDetections(detector.run(tensor))
    } finally { proxy.close() } // Forgetting close() freezes CameraX after 3 frames!
}
```

**Preprocessing bugs table (as printed):**

| Bug | Symptom | Exact fix |
|-----|---------|-----------|
| RGB vs BGR Swap | Model confidence drops 30–50% on colored targets | Check training channel order; OpenCV defaults BGR, CameraX RGBA |
| Aspect Squash | Tall people/wildlife misclassified as wrong species | Letterbox with gray 114 padding + store (scale, padX, padY) |
| Missing Rotation | Detections work in landscape but fail in portrait | Rotate by `proxy.imageInfo.rotationDegrees` before inference |
| Wrong Norm Range | Zero detections or garbage boxes everywhere | Verify [0, 1] vs [-1, 1] vs ImageNet mean/std normalization |

**Rules as printed:** pre-allocate one direct `FloatBuffer` — a fresh 640×640×3×4 (4.9 MB) float
array per frame triggers GC jank 10×/second; reuse one inside the single-threaded analyzer.
Honor lifecycle & thermal backoff — throttle analyzer FPS (30 fps → 5 fps) when
`PowerManager.currentThermalStatus ≥ MODERATE`.

## 4. Pack 3 — YOLO / RT-DETR, NMS & Tracking

**Greedy NMS + inverse letterbox (as printed):**

```kotlin
fun nms(boxes: List<DetBox>, iouThresh: Float = 0.45f): List<DetBox> {
    val kept = mutableListOf<DetBox>()
    for (cand in boxes.sortedByDescending { it.score }) {
        if (kept.none { iou(it, cand) > iouThresh }) kept += cand
    }
    return kept
}
// Inverse letterbox: origX = (boxX - padX) / scale; origY = (boxY - padY) / scale
```

**Tuning guide (as printed):** YOLO-nano/small INT8, 640 or 416 px (416 runs ~2.2× faster on phone
CPU; 640 for distant targets). Confidence gate conf ≥ 0.35 live, 0.50 alerts. IoU NMS 0.45
(class-aware). ByteTrack / IoU + Kalman for stable IDs (eliminates flickering boxes, enables
entry/exit counting). Export end-to-end NMS when possible — RT-DETR and NMS-fused YOLO ONNX
exports run NMS inside optimized C++ instead of Kotlin loops, cutting post-processing from
12 ms to <1 ms. Draw overlays on a stateless Canvas — emit immutable `List<ScreenBox>` via
StateFlow, draw in Compose Canvas, never allocate Paint objects inside onDraw.

## 5. Pack 4 — Offline OCR & Dewarping

**Bundled 100% offline ML Kit OCR (as printed — note the placeholder, see C1; STILL printed in v1.1):**

```kotlin
// implementation("com.google.mlkit:text-recognition:<pinned-bundled-version>")
val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
suspend fun ocrBitmapOffline(bmp: Bitmap): String = suspendCancellableCoroutine { cont ->
    recognizer.process(InputImage.fromBitmap(bmp, 0))
        .addOnSuccessListener { cont.resume(it.text) }
        .addOnFailureListener { cont.resumeWithException(it) }
}
// For skewed receipts/docs: 4-point perspective warp + CLAHE before OCR boosts accuracy 2x
```

**Engine guide (as printed):**

| Engine / Step | Strengths | Best use case |
|---------------|-----------|---------------|
| ML Kit (Bundled) | Fast, handles curved/rotated scene text & blocks | Signs, labels, receipts, live camera viewfinder OCR |
| Tesseract 5 LSTM | 100% open-source, AOSP-friendly, custom whitelists | Scanned PDFs, serial numbers, de-Googled / Python pipelines |
| 4-Point Warp | Detect page corners → getPerspectiveTransform | Straightens angled phone photos of paper documents |
| Adaptive Thresh | Handles uneven shadows & flash glare on paper | Pre-clean before Tesseract (skip for ML Kit, which likes RGB) |

**Rules as printed:** constrain character sets for plates & serials —
`tessedit_char_whitelist=ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-` eliminates punctuation
hallucinations. Store tessdata in `noBackupFilesDir` — keep `eng.traineddata` (~4 MB,
tessdata_fast) outside cacheDir and verify SHA-256 on copy so Android never evicts the offline
OCR dictionary. ML Kit ships two artifacts: unbundled (downloads model via Google Play Services —
breaks in Airplane Mode) and bundled (~4 MB inside APK — works immediately on cold boot, zero
network).

## 6. Pack 5 — pHash/dHash & Forensics

**64-bit dHash (as printed):**

```kotlin
fun dHash64(gray9x8: ByteArray): Long {
    var hash = 0L
    for (y in 0 until 8) {
        val row = y * 9
        for (x in 0 until 8) {
            val left = gray9x8[row + x].toInt() and 0xFF
            val right = gray9x8[row + x + 1].toInt() and 0xFF
            if (left > right) hash = hash or (1L shl (y * 8 + x))
        }
    }
    return hash
}
fun hammingDist(a: Long, b: Long): Int = java.lang.Long.bitCount(a xor b) // <= 8 => near-dup
```

**Toolkit (as printed — v1.1 CHANGED the MobileCLIP row; see below):** dHash/pHash — Hamming
≤ 5 = near-identical; 6–10 = burst/crop. MobileCLIP embed — 512-d L2-normalized vector stored
in sqlite-vec; enables offline text-to-photo search ("red truck at gate") **[v1 text; v1.1
replaces the tail with: "Offline text-to-photo search. License warning: research-only weights
— use Apache/MIT SigLIP/OpenCLIP for commercial apps" — the "red truck at gate" example is
dropped]**. EXIF preservation — read ExifInterface GPS, DateTimeOriginal, orientation; always
apply EXIF orientation tag before cropping/hashing. Privacy scrubbing — strip GPS, serial,
software tags before public share; re-encode clean JPEG/WebP; verify zero EXIF tags remain.
Chain-of-custody — compute SHA-256 on the raw original file bytes before generating thumbnails
or EXIF-stripped share copies, and log both hashes in SQLite. Never overwrite originals during
EXIF edits — write EXIF updates or stripped copies to a `.part` temp file and atomically rename
so a crash mid-write never corrupts a user's only photo.

**→ Glenn:** dHash fits in a single SQLite INTEGER (Room/SQLite INTEGER is 64-bit signed; dHash
as Long works) — the same store shape the KG book's vec0 work already uses.

## 7. Pack 6 — Low-Latency RTSP & Media3

**Media3 low-latency RTSP (as printed):**

```kotlin
val loadControl = DefaultLoadControl.Builder()
     .setBufferDurationsMs(/*min*/ 150, /*max*/ 400, /*playback*/ 100, /*rebuffer*/ 150)
     .build()
val mediaSource = RtspMediaSource.Factory()
     .setForceUseRtpTcp(true) // Avoid dropped UDP packets over noisy Wi-Fi bridges
     .setTimeoutMs(4_000L)
     .createMediaSource(MediaItem.fromUri("rtsp://192.168.42.1:554/live"))
exoPlayer.setMediaSource(mediaSource); exoPlayer.prepare()
exoPlayer.playWhenReady = true
```

**Protocol chooser (as printed — all latencies are unsourced ranges, see C16; UNCHANGED in v1.1):**

| Protocol | Latency | Best fit & field reality |
|----------|---------|--------------------------|
| RTSP (RTP/UDP) | 120–300 ms | Standard IP cams & drone ground stations; lowest latency on clean RF |
| RTSP (RTP/TCP) | 200–450 ms | Interleaved over port 554; prevents smeared H.264 frames on lossy Wi-Fi |
| WebRTC | 80–250 ms | Adaptive bitrate + built-in DTLS-SRTP encryption; ideal over LTE/Starlink |
| USB UVC | 40–100 ms | Direct USB-C capture cards, FPV receivers & thermal dongles |

**Rules as printed:** auto-reconnect with capped backoff — on PlaybackException show a
non-blocking "Reconnecting..." HUD pill and retry at 1 s → 2 s → 4 s (capped at 5 s) while
preserving the last telemetry frame. Tap hardware Surface for AI snapshots — don't
software-decode 1080p just to run YOLO at 2 fps; render via hardware MediaCodec to a Surface
and grab 1–2 fps frames via PixelCopy or a secondary ImageReader.

## 8. Pack 7 — MAVLink & Tactical HUD

**MAVLink telemetry state & stale-link guard (as printed):**

```kotlin
data class DroneHudState(
    val lat: Double, val lon: Double, val relAltM: Float,
    val pitchRad: Float, val rollRad: Float, val headingDeg: Float,
    val batteryPct: Int, val linkAgeMs: Long
)
// MAVLink GLOBAL_POSITION_INT: lat = rawLat / 1e7, lon = rawLon / 1e7, relAltM = rawRelAlt / 1000f
// Alert stale telemetry if (nowMs - state.linkAgeMs) > 2_000L -> draw RED LINK LOST banner!
```

Pipeline as printed: MAVLink v2 UDP :14550 / USB → CRC16 + stale check → conflated StateFlow
@ 30 Hz → HUD + MapLibre FOV cone + horizon. Conflate 50 Hz telemetry into a single StateFlow
so Compose draws smoothly without dropping frames.

**Core MAVLink messages (as printed — all verified correct, see C17):**

| Message | Key fields | Units / scaling |
|---------|-----------|-----------------|
| HEARTBEAT (#0) | base_mode, custom_mode | 1 Hz liveness check + armed state |
| ATTITUDE (#30) | roll, pitch, yaw | Radians (→ degrees for horizon tape) |
| GLOBAL_POSITION_INT (#33) | lat, lon, relative_alt, hdg | 1e7 deg; mm AGL; centidegrees |
| BATTERY_STATUS (#147) | voltages, battery_remaining | mV per cell; 0–100% (or -1 unknown) |

## 9. Pack 8 — Motion, Trail-Cam & Thermal

**Motion gate (as printed):**

```kotlin
fun hasMotion(prevLuma: ByteArray, currLuma: ByteArray, diffThresh: Int = 24): Boolean {
    var changed = 0
    for (i in prevLuma.indices step 4) { // Subsample 4x for <1 ms CPU cost
        if (kotlin.math.abs((prevLuma[i].toInt() and 0xFF) - (currLuma[i].toInt() and 0xFF)) > diffThresh)
            changed++
    }
    return changed > (prevLuma.size / 4) * 0.015 // >1.5% pixels moved -> run YOLO!
}
```

**Field techniques (as printed):** Trail-Cam SD triage — batch scan 2,000 JPEGs via WorkManager +
dHash + YOLO; filters out 1,800 wind/branch false triggers in minutes offline. Dusk/low-light —
apply CLAHE on Y/L channel only (not raw RGB); recovers shadow detail without blowing out
highlights or color. Thermal UVC — map 16-bit radiometric frame to 256-entry Ironbow LUT;
instant heat-signature contrast with zero shader overhead. ROI cropping — second-pass high-res
crop on detected bounding box; reads distant signs/tags without running 1280 px full-frame.
Use a Foreground Service for unattended watch — Android kills background camera/USB sessions
within minutes; run sentry/motion-watch modes inside a camera/connectedDevice FGS with a
persistent notification and battery-low cutoff. Debounce wind & shadow false alarms — require
motion or detection in 2 of 3 consecutive frames (or minimum bounding-box area) before firing an
alert or saving a clip.

## 10. Pack 9 — Golden CI & Latency Budgets

**Golden-image CI gate (as printed — template, see C19; UNCHANGED in v1.1):**

```python
# Zero-camera Vision CI gate: fixed golden fixtures -> assert IoU, OCR accuracy & latency
import time
from vision_pipeline import detect_image, compute_iou
t0 = time.perf_counter()
boxes = detect_image("tests/fixtures/trail_deer_640.jpg")
ms = (time.perf_counter() - t0) * 1000
assert any(b.label == "deer" and compute_iou(b.xyxy, [120, 88, 410, 395]) >= 0.75
           for b in boxes)
assert ms < 250.0, f"Inference budget regressed: {ms:.1f} ms"
print(f"VISION CI GATE PASSED ({ms:.1f} ms, {len(boxes)} detections)")
```

**Budgets (as printed — template thresholds, not measured baselines):** live camera HUD ≤ 33 ms
(30 fps) or ≤ 66 ms (15 fps) — log P95 inference ms + verify zero ImageProxy leaks. Detection
accuracy — golden fixture IoU ≥ 0.75. Offline OCR — Character Error Rate (CER) ≤ 5%; assert
known fixture receipt/plate text matches expected. Model integrity — SHA-256 verified + atomic
`.part` rename; never load truncated `.onnx` / `.tflite` / `.traineddata` files. Record & replay
raw RTSP/MAVLink logs — capture 30-second .mp4 + MAVLink .tlog recordings from one real flight
and replay them in unit tests so HUD & tracking fixes are 100% reproducible indoors. Test
portrait, landscape & front camera — on physical device smoke tests, rotate the phone 90°/270°
and confirm bounding boxes stay locked onto the target — the #1 missed bug in mobile CV apps.

## 11. Pack 10 — Gallery, Decoder & Templates (full)

**22-row decoder (verified by counting; all rows reproduced; v1.1 changed ONE row — the
MobileCLIP row, see below):**

| When you want to... | Call it this (exact spec / API) | Category | Pack |
|---|---|---|---|
| Run YOLO/CLIP identically on Android & Python | ONNX Runtime + XNNPACK (2–4 threads) | Runtime | 1 |
| Cut mobile CV latency 3–4× on CPU | INT8 quantization + session reuse | Perf | 1 |
| Stop CameraX freezing after 3 frames | Always call `imageProxy.close()` in `finally` | CameraX | 2 |
| Stop inference building a 5-second lag queue | `STRATEGY_KEEP_ONLY_LATEST` | CameraX | 2 |
| Resize frames without squashing targets | Letterboxing (gray 114 pad + inverse map) | Tensors | 2–3 |
| Fix detections breaking in portrait mode | Apply `proxy.imageInfo.rotationDegrees` | CameraX | 2 |
| Remove 10 duplicate boxes on one object | Class-aware NMS (`iouThresh = 0.45`) | YOLO | 3 |
| Keep stable target IDs across video frames | ByteTrack / IoU + Kalman tracker | Tracking | 3 |
| Run fast OCR in 100% Airplane Mode | Bundled ML Kit Text Recognition | OCR | 4 |
| Read skewed paper receipts cleanly | OpenCV 4-point `getPerspectiveTransform` | Dewarp | 4 |
| Stop Tesseract hallucinating punctuation | `tessedit_char_whitelist` + `tessdata_fast` | OCR | 4 |
| Find burst/resized duplicate photos fast | 64-bit dHash + Hamming ≤ 8 | Dedup | 5 |
| Search offline photos by text description | MobileCLIP (research-only; use Apache SigLIP for prod) + sqlite-vec **[v1.1 — v1 said "MobileCLIP 512-d vectors + sqlite-vec"]** | Search | 5 |
| Share field photos without leaking GPS | Strip ExifInterface tags via atomic `.part` | Privacy | 5 |
| Stream drone RTSP with <300 ms latency | Media3 DefaultLoadControl (150–400 ms) | Video | 6 |
| Fix smeared H.264 video over noisy Wi-Fi | `setForceUseRtpTcp(true)` | RTSP | 6 |
| Read live drone GPS, altitude & attitude | MAVLink v2 (#30 ATTITUDE, #33 POS) | Drone | 7 |
| Warn operator when telemetry freezes | Monotonic `linkAgeMs > 2000` HUD alarm | Safety | 7 |
| Cut continuous phone vision battery 80% | Sub-ms luma motion gate before YOLO | Battery | 8 |
| Recover dusk trail-cam shadow detail | CLAHE on Y/luma channel only | Low-Light | 8 |
| Colorize 16-bit USB thermal camera feeds | 256-entry Ironbow lookup table (LUT) | Thermal | 8 |
| Catch CV/OCR regressions with no camera | Golden fixture CI (assert IoU ≥ 0.75 & ms) | Vision CI | 9 |

**Prompt templates (as printed, condensed):**
- **Template 1 — Live CameraX + ONNX / LiteRT Detector Overlay:** offline CameraX + ONNX
  Runtime / LiteRT detector for `com.example.visionapp`; STRATEGY_KEEP_ONLY_LATEST, close
  ImageProxy in finally, apply imageInfo.rotationDegrees, letterbox to 640×640 reusing a single
  FloatBuffer; class-aware NMS (IoU 0.45), inverse letterbox transform, draw onto a stateless
  Compose Canvas.
- **Template 2 — Offline OCR, dHash Dedup & EXIF Forensics Pipeline:** bundled ML Kit Text
  Recognition (or Tesseract tessdata_fast in noBackupFilesDir) with 4-point perspective warp;
  64-bit dHash (Hamming ≤ 8 near-dup) + raw-file SHA-256 before writing EXIF-stripped share
  copies atomically via `.part` rename.
- **Template 3 — Low-Latency RTSP + MAVLink HUD & Golden Vision CI:** RTSP via AndroidX Media3
  (150–400 ms DefaultLoadControl, RTP-over-TCP, capped reconnect backoff) + MAVLink v2 UDP
  telemetry with a >2 s stale-link alarm; golden-fixture CI asserting IoU ≥ 0.75, OCR accuracy,
  and 16 KB ELF alignment on all bundled native CV .so libraries.

## 12. Corrections — verified in code or live sources (5 Dec 2026)

Each correction now carries its **v1.1 status**: FIXED / NOT FIXED / HOLDS / AMENDED.

### C1 — The book pins NO versions for anything. Filled in live (5 Dec 2026) — **NOT FIXED in v1.1**

| Component | Book says | Verified current pin |
|-----------|-----------|----------------------|
| CameraX | no pin | **1.7.0** (stable, Nov 18, 2026) |
| Media3 | no pin | **1.11.1** stable (1.12.0-rc01 Nov 25, 2026) |
| ONNX Runtime Android | no pin | **`com.microsoft.onnxruntime:onnxruntime-android:1.32.0`** (Nov 13, 2026) |
| LiteRT | no pin | **2.4.0** |
| ML Kit Text Recognition (bundled) | literal `<pinned-bundled-version>` placeholder | **`com.google.mlkit:text-recognition:16.0.1`** |
| ML Kit Text Recognition (unbundled) | not named | `com.google.android.gms:play-services-mlkit-text-recognition:19.0.1` |
| Tesseract on Android | "Tesseract 5 LSTM", no artifact | **`cz.adaptech.tesseract4android:tesseract4android:4.9.0`** (JitPack, Tesseract 5.5.1) |

The Pack 4 snippet STILL prints
`implementation("com.google.mlkit:text-recognition:<pinned-bundled-version>")` in v1.1 (text
line 284) — a literal placeholder, not a version. Do not paste it; use **16.0.1**. (Also note:
the "ONNX Runtime Mobile" name is the older branding — the current Android AAR is
`onnxruntime-android` 1.32.0; the separate size-optimized `onnxruntime-mobile` package last
released May 20, 2024.)

### C2 — ML Kit bundled claim verified CORRECT (Google docs, 5 Dec 2026) — **HOLDS in v1.1**

Bundled `com.google.mlkit:text-recognition:16.0.1` = ~4 MB per script per architecture, model
ready at install, zero network — the book's "~4 MB inside APK" is right. Unbundled
`play-services-mlkit-text-recognition:19.0.1` = ~260 KB stub, model downloads via Play Services
before first use — breaks Airplane Mode on first use, exactly as the book warns. Caveats: the
ML Kit migration doc lists bundled text recognition as **beta**; the guide asks for
`minSdkVersion` 23 (its summary line says API level 21 — trust the build requirement).
`TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)` is the Latin model — correct
as printed. One recognizer per script (Latin, Chinese, Devanagari, Japanese, Korean — separate
artifacts, all 16.0.1 bundled). v1.1 text unchanged on this point.

### C3 — IndiOSINT CameraX is real but pins 1.3.4 (stale) — **HOLDS, re-verified on main 2575092**

`android/app/build.gradle:446-448` pins `camera-camera2` / `camera-lifecycle` / `camera-view`
**1.3.4** — four minor versions behind 1.7.0 (Nov 18, 2026). 1.7.0 stabilizes Camera2Interop V2
+ Kotlin DSL builders and adds `CameraXViewfinder` (Compose-idiomatic, pinch-to-zoom /
tap-to-focus built in) — the Compose-native successor to the PreviewView + LifecycleCameraController
pattern IndiOSINT's TacticalCamera uses. The book never pins a CameraX version — use 1.7.0 for
any new work; the 1.3.4 → 1.7.0 bump is a decision (D2), not a drive-by. v1.1 does not pin a
version either.

### C4 — IndiOSINT's QrAnalyzer ALREADY implements the book's Pack 2 close() discipline — **HOLDS, re-verified on main 2575092 (path corrected)**

`android/app/src/main/java/com/sovereign/mantle/ui/QrCameraScanner.kt:79` (the v1 notes cited
the filename without the package dir — the file lives in `ui/`, not `camera/`): "Every frame
MUST be `close()`d exactly once regardless of outcome — CameraX backpressure depends on it."
`image.close()` at :117 inside `try/finally`. The book's zero-freeze pattern is verify-don't-add
here. But IndiOSINT has NO ImageAnalysis-based detector beyond QR — no YOLO/ONNX/LiteRT anywhere;
Pack 3 is new scope, not a description of current code.

### C5 — IndiOSINT has NO on-device OCR engine (OCR exists only as defended-against input) — **HOLDS, re-verified on main 2575092**

Zero `TextRecognition` / `com.google.mlkit` hits under `android/app/src/main/java`. OCR is
referenced, never run: `ProvenanceGate.kt:384` ("OCR output routinely render names as
'JANE ELIZABETH DOE'") — the gate defends against OCR text arriving from elsewhere. The KYC gate
is explicitly receipt-only (`KycOnboardingGate.kt:63`: "not OCR, liveness, authenticity or
government-ID verification"; `DocumentAttachmentValidator.kt:8`: same). Tesseract is known-blocked
on stock Termux (`FieldBridgeStatus.kt:30`). `SovereignEvent.kt:405` records a
`documentPayloadHash` "post OCR" — the hash exists, the recognizer does not. Pack 4 (bundled ML
Kit 16.0.1 or Tesseract in noBackupFilesDir) is the spec to ADD on-device OCR. Do not claim
IndiOSINT "has OCR."

### C6 — HuntingDog's drone surface is a stub + sim, not a live aircraft link — **HOLDS, re-verified on main 485807f**

- `DjiDroneAdapter.kt:15` — `connect()` ALWAYS fails ("DJI aircraft bridge requires physical SDK
  registration"); `DjiDroneAdapter.kt:25` — `executePhotoReconAndReturn()` returns
  `Result.success(emptyList())` even on the success path.
- `SimulatedDroneAdapter.kt:29` — the only working path; returns fake `sim_<id>_wp<idx>.jpg`
  filenames, battery 96%, state machine READY → RETURNED_HOME.
- `DroneTelemetry` (`DroneController.kt:25-31`) has connected / modelName / batteryPercent /
  position / activeMissionState — NO attitude, heading, link age, or GPS fix quality. Pack 7's
  `DroneHudState` (lat/lon/relAltM/pitch/roll/heading/batteryPct/linkAgeMs) is a schema the
  telemetry must GROW INTO, not a mapping of current fields.
- Zero MAVLink, zero RTSP, zero Media3/ExoPlayer, zero CameraX, zero ONNX/TFLite/ML Kit/ZXing in
  HuntingDog (verified by grep on main 485807f; the only "mavlink" hit anywhere is a mention in
  `docs/WORK_ORDERS.md`). Pack 6 + Pack 7 are build specs, not descriptions.
- DJI MSDK v5 facts (verified live, 5 Dec 2026): App Key registration required (DJI Developer
  Center; `registerApp()` verifies against DJI's server — internet on first launch unless offline
  license file / LDM); highest supported Android API level is **35**; arm64-only; no emulator.
  MSDK 5.20.0 deprecates the old `init`. DJI Pilot 2 opened to third-party Pilot Plugins Nov 30,
  2026 (DJI App HUB) — a plugin route exists alongside the standalone-MSDK route.
- The FAA VLOS + DNR compliance interlock on recon missions
  (`DroneController.executePhotoReconAndReturn` — `vlosConfirmed` + `dnrComplianceAcknowledged`,
  `SecurityException` otherwise) is REAL safety gating — a different control from the book's
  stale-link alarm; both belong in the HUD. `DJI_DRONE_RECON` is a gated entitlement
  (`EntitlementContract.kt:21`).

### C7 — Zero RTSP in any repo (all "rtsp" hits are substring false positives) — **HOLDS, re-verified**

Every `rtsp` grep hit is `importSpatial` / `restartSpatialLogging` / `StartsPlanned` ("rtsp"
inside "impo**rtSp**atial"). No Media3/ExoPlayer dependency exists in any repo (verified:
HuntingDog, IndiOSINT, Tagger, LexiForge, Vision, Atlas — zero `media3`/`exoplayer` hits).
Pack 6 is greenfield everywhere. Media3 pin: **1.11.1** stable;
`RtspMediaSource.Factory().setForceUseRtpTcp(true)` + `setTimeoutMs` verified real in the
Media3 source — note `RtspMediaSource` is `@UnstableApi`.

### C8 — MobileCLIP 512-d verified, but the LICENSE is the story — **FIXED in v1.1 (book now prints the gate)**

S0/S1/S2/B are all 512-d (MobileCLIP2-L is 768-d) — the book's number is right for the variants
it names. MobileCLIP ships under Apple's AMLR license: **research purposes only, excludes
commercial exploitation, product development, or use in any commercial product**. A shipped
HuntingDog/Vision feature built on MobileCLIP would violate the license — same family as the
Atlas Meshtastic blocker (#16). Licensed-clean alternatives: SigLIP (Apache 2.0) or the hub's
own EmbeddingGemma spine. **v1.1 change:** the book now prints this itself — Pack 5's toolkit
row carries "License warning: research-only weights — use Apache/MIT SigLIP/OpenCLIP for
commercial apps" and the decoder row reads "MobileCLIP (research-only; use Apache SigLIP for
prod)". The book's recommendation matches the v1 correction; D6 is effectively answered by the
book (SigLIP for prod), with Glenn's explicit call still formally open. Do not paste MobileCLIP
into a product repo without Glenn's licensing call (D6).

### C9 — Pack 5's EXIF rules land directly on Tagger B2 + IndiOSINT's image pipeline — **HOLDS, re-verified on main de0942a / 2575092**

- **Tagger B2 re-verified at current lines:** `photos_screen.dart:120` →
  `storage_client.dart:166` → `StorageBridge.kt:350` `loadPhotoThumbnail`, `:356`
  `contentResolver.loadThumbnail` FIRST (no explicit rotation), `:360` fallback decode +
  `applyExifRotation`, `:372` full-photo path applies rotation, `:480` `applyExifRotation` def —
  **and a SECOND `loadThumbnail` site at `:512`** (confirmed again on main de0942a — check which
  method owns it before claiming B2 closed). Pack 5's "Always apply EXIF orientation tag before
  cropping/hashing" + "Write EXIF updates or stripped copies to a `.part` temp file and atomically
  rename" is the fix shape for BOTH sites. The photo editor already drops EXIF on export and
  bakes orientation into pixels (`photo_editor_screen.dart:401`).
- **IndiOSINT already bakes rotation into pixels** (`SovereignImageEngine.kt:153-157`:
  `compressToWebp` — "rotationDegrees is the sensor's EXIF orientation, baked into the pixels so
  it survives the re-encode (BitmapFactory drops EXIF metadata)") — the Pack 5 pattern, already
  built. Verify-don't-add.
- Tagger's `ExifOrientation.kt` + `StorageBridge.kt` import legacy `android.media.ExifInterface`
  (Sensors book correction stands — re-verified on main de0942a: `ExifOrientation.kt:8`,
  `StorageBridge.kt:16`); Vision uses AndroidX ExifInterface 1.4.1 (correct).

### C10 — Vision Engine has ZERO CV surface — **AMENDED: v1 ingest gap. Vision HAS a live on-device TFLite surface.**

The v1 claim was wrong in substance. The v1 grep searched CameraX / ML Kit / Tesseract / OpenCV
only and missed `tflite_flutter` / `Interpreter`. Main 4d08677 has not moved since v1 — this
surface existed all along and was missed, not added since. What v1 got right: zero CameraX, zero
ML Kit, zero Tesseract, zero OpenCV, zero OCR; Python stdlib-only holds (zero PIL/cv2/numpy);
`ExifReader`/`ExifOps` records TAG_ORIENTATION as metadata but rotates no pixels; CameraX capture
is entirely new scope, not the G2 smoke. What v1 missed:

- **`app/lib/features/erase/tflite_mask.dart`** — `tfliteMask()` runs a bundled
  `selfie_segmenter.tflite` (249,537 bytes, ADR-010-phase4-4a-ondevice) via
  `tflite_flutter: 0.12.1` (`app/pubspec.yaml:49`), with a `heuristicMask` fallback. The model
  is loaded from the asset bundle (`rootBundle.load('assets/models/selfie_segmenter.tflite')`).
- **`app/lib/features/erase/erase_service.dart`** — `EraseService` defaults to
  `EraseEngine.onDevice` with `_maskFn = maskFn ?? tfliteMask`, `modelSide = 256`. A cloud path
  also exists (`EraseEngine.cloud`, `_defaultErase` — HTTP POST to an endpoint), which is an
  offline-first tension worth a decision (D12).
- **NEW live finding (C10a) — per-call Interpreter creation is the exact anti-pattern Pack 1
  warns against.** `tfliteMask()` calls `_createInterpreter()` on EVERY invocation and closes
  it in `finally` — no warmup, no session reuse, no single-slot guard. Pack 1: "OrtSession/LiteRT
  Interpreter creation takes 100–600 ms — load once on a background dispatcher, run 1 dummy
  warmup tensor, reuse behind a single-slot guard." Every erase call pays the full create cost.
  Pack 1 is now a concrete fix shape for live Vision code (D11), not just a rule for future work.
- **Fit change:** Vision goes LIGHT → **MEDIUM** (Pack 1 runtime audit on the live erase path +
  Pack 5 dHash + Pack 9 golden CI). Placement implication: Vision now merits a draft PR on the
  v1.1 update rather than short-load-only (see §15).

### C11 — LexiForge: zero fit, verified — **HOLDS, re-verified on main 20a91db**

Zero camera / OCR / CV / ML Kit hits in `android/app/src/main`. No placement, no load.

### C12 — Atlas: zero fit, verified — **HOLDS, re-verified on main ec1b005**

Zero drone / RTSP / MAVLink / OpenCV / Tesseract / CameraX hits (the "rtsp" hits were
"StartsPlanned" false positives). Pack 7's HUD-over-MapLibre shape is adjacent to Atlas's
tactical HUD (`TacticalHud.kt`, `AtlasMotionMath`) — but Atlas has no drone feed to overlay; the
FOV-cone-over-map pattern transfers as vocabulary only. No placement.

### C13 — Pack 1's thread count is right for Glenn's phone — **HOLDS**

`setIntraOpNumThreads(2)` — "Match big performance cores on mid-range Android!" — Dimensity 6300
has exactly 2 performance cores. Consistent with the Local AI book's n_threads=2 correction and
the LexiForge LA-M1 finding (n_threads=4 encoded twice, test-locked). Pack 1's "Avoid deprecated
NNAPI delegates on Android 15+" is correct (NNAPI deprecated in Android 15). Pack 1's 16 KB ELF
gate is the same K1 rule (Play blocks API 35+ updates from 1 Feb 2027) — native CV AARs (ONNX
Runtime, OpenCV, LiteRT) must pass `readelf` before upload. v1.1 text unchanged; the Vision
erase path (C10a) is a second live consumer of the same rule — its `tflite_flutter` AAR also
needs the 16 KB check.

### C14 — Pack 3's numbers check out — **HOLDS**

YOLO output `[1, 84, 8400]` is correct for YOLOv8 at 640 px (84 = 4 box + 80 classes; 8400
anchors). NMS IoU 0.45, conf ≥ 0.35 live / 0.50 alerts are sane defaults. ByteTrack / IoU +
Kalman is the standard tracker. "Export End-to-End NMS" (RT-DETR / NMS-fused YOLO) is the right
perf call — 12 ms → <1 ms post-processing. v1.1 text unchanged.

### C15 — Pack 4's Tesseract half needs the Android artifact pin (C1) — otherwise sound — **NOT FIXED in v1.1**

Tesseract 5.5.1 via `cz.adaptech.tesseract4android:tesseract4android:4.9.0` (JitPack).
tessdata_fast `eng.traineddata` ~4 MB — the book's "~4 MB" is right. The whitelist
`tessedit_char_whitelist=ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-` is the correct shape for
plates/serials. The book's "4-point warp + CLAHE before OCR boosts accuracy 2x" is STILL
printed in v1.1 (text line 293) — an UNSOURCED multiplier, a claim, not a measurement; do not
quote it as a result.

### C16 — Pack 6's RTSP latencies are template values, not measurements — **NOT FIXED in v1.1**

150–400 ms DefaultLoadControl, 120–300 ms RTP/UDP, 200–450 ms RTP/TCP, 80–250 ms WebRTC,
40–100 ms USB UVC — all unsourced ranges, byte-identical in v1.1. Measure on Glenn's hardware
(Moto G + field Wi-Fi) before promising latency. The reconnect backoff (1 s → 2 s → 4 s, capped
5 s) is a sane shape. `rtsp://192.168.42.1:554/live` is a placeholder address. `RtspMediaSource`
is `@UnstableApi` (C7) — the API can change under a future Media3 minor.

### C17 — Pack 7's MAVLink table is correct — **HOLDS**

#0 HEARTBEAT, #30 ATTITUDE (radians), #33 GLOBAL_POSITION_INT (lat/lon /1e7, relative_alt mm),
#147 BATTERY_STATUS (mV per cell, battery_remaining 0–100 or -1 unknown). UDP :14550 is the
standard port. The >2 s stale-link alarm is the right safety rule — and HuntingDog's telemetry
has no `linkAgeMs` field at all, so the alarm has nothing to read today (C6). v1.1 text
unchanged.

### C18 — Pack 8's "80% battery" and "0.5 ms" figures are unsourced — **NOT FIXED in v1.1**

The motion-gate shape (subsampled luma diff, 2-of-3 frame debounce, FGS camera/connectedDevice
for unattended watch) is sound; the percentages are claims. CLAHE-on-Y-only is correct practice.
Ironbow LUT for 16-bit thermal is the standard approach. No thermal/UVC hardware exists in any
repo — Pack 8's thermal half is pure new capability. The "80%" figure is STILL printed in v1.1
(text lines 449, 456, and the Pack 10 banner "80% Less Burn").

### C19 — Pack 9's CI shape is portable and new everywhere — **NOT FIXED in v1.1**

Zero golden-fixture vision CI exists in any repo. The Python snippet STILL assumes a
`vision_pipeline` module that exists nowhere — it's a template, not a drop-in. The `.tlog`
replay idea (record 30 s .mp4 + MAVLink .tlog from one real flight, replay in unit tests) is the
strongest idea in the pack for HuntingDog — but it needs a real flight first. IoU ≥ 0.75 and
CER ≤ 5% are STILL template thresholds, not measured baselines.

### C20 — Decoder rollup inconsistency (minor) — **NOT FIXED in v1.1**

Pack 10's decoder row still says "64-bit dHash + Hamming ≤ 8" while Pack 5's table still says
Hamming ≤ 5 = near-identical and 6–10 = burst/crop. The decoder's ≤ 8 is a coarser rollup of
Pack 5's two-tier threshold — use Pack 5's tiers, not the decoder's single number.

## 13. Decisions for Glenn (→ Glenn lines)

Carried from v1 (all still open — v1.1 resolves none of them except D6, which the book now
answers itself; Glenn's explicit call still stands):

- **D1 — IndiOSINT on-device OCR:** bundled ML Kit 16.0.1 vs Tesseract 5.5.1 in
  `noBackupFilesDir`? The KYC gate is receipt-only today; OCR is the missing half of the
  document pipeline (C5). → Glenn: pick the engine, or keep OCR out of the app?
- **D2 — IndiOSINT CameraX 1.3.4 → 1.7.0 bump:** and evaluate `CameraXViewfinder`
  (Compose-native, gestures built in) as the successor to PreviewView + LifecycleCameraController.
  → Glenn: bump now, or pin 1.3.4 until the viewfinder work lands?
- **D3 — HuntingDog drone: real DJI MSDK v5 or stay sim-only?** Real integration needs a DJI
  developer account + App Key + server registration on first launch (internet) + arm64-only +
  API 35 cap — against an offline-first app. `DJI_DRONE_RECON` is already a gated entitlement.
  → Glenn: register the app key, or keep the sim as the drone story?
- **D4 — HuntingDog telemetry schema:** grow `DroneTelemetry` toward Pack 7's `DroneHudState`
  (attitude / heading / linkAgeMs) or keep the minimal 5-field model? The stale-link alarm has
  nothing to read until linkAgeMs exists. → Glenn: schema growth now, or when the real link lands?
- **D5 — RTSP / Media3 adoption:** Media3 1.11.1 for HuntingDog drone video? Greenfield — no
  Media3 anywhere today; `RtspMediaSource` is `@UnstableApi`. → Glenn: adopt for the drone feed,
  or wait for the DJI decision (D3)?
- **D6 — MobileCLIP licensing:** v1.1 answers this itself — the book now says research-only,
  use Apache SigLIP for prod. → Glenn: confirm SigLIP (or EmbeddingGemma) as the prod pick, or
  overrule the book?
- **D7 — Tagger B2:** force rotation on BOTH `loadThumbnail` sites (`StorageBridge.kt:356` and
  `:512`) — Pack 5's `.part` + atomic rename shape for EXIF-stripped share copies. → Glenn: build
  the B2 fix as written?
- **D8 — Vision Engine:** dHash burst-dedup for the photo library (product decision — the renamer
  is a file renamer, not a photo manager) + Pack 9 golden-fixture CI for the Python scripts?
  → Glenn: adopt either, or keep Vision out of the CV book? **v1.1 update:** this decision is
  now wider — Vision HAS a live CV surface (C10), so the question is no longer "adopt or keep
  out" but "audit the live erase path (D11/D12) and add the dHash/golden-CI halves?"
- **D9 — MAVLink:** hand-rolled UDP parser vs a MAVLink library? No canonical Kotlin MAVLink
  library was verified — check before adopting. → Glenn: hand-roll, or hold until a library is vetted?
- **D10 — Pack 9 golden CI adoption order:** HuntingDog first (needs a real flight recording for
  `.tlog` replay) or IndiOSINT second (fixture OCR/CER gate needs an OCR engine first — D1)?
  → Glenn: which repo gets the first golden gate?

New in v1.1:

- **D11 — Vision erase path: adopt Pack 1's session-reuse shape?** `tfliteMask()` re-creates the
  Interpreter on every call (C10a). Pack 1's fix shape: one warm interpreter, reused behind a
  single-slot guard, dummy warmup tensor on load. → Glenn: fix the erase path to reuse the
  session, or keep per-call create/close?
- **D12 — Vision cloud erase path: keep or cut?** `EraseService` has `EraseEngine.cloud`
  (`_defaultErase` — HTTP POST to an endpoint) alongside the on-device engine. The book is
  offline-first. → Glenn: keep the cloud erase path, or make erase on-device-only?
- **D13 — Vision placement: new draft PR for v1.1?** Fit went LIGHT → MEDIUM (C10). The v1
  placement was short-load-only. → Glenn: open a Vision draft PR for the v1.1 book, or keep the
  short load?

## 14. Fit Matrix (verified by grep, 5 Dec 2026; Vision row amended for v1.1)

| Repo | CV/OCR/drone surface found | Fit |
|------|---------------------------|-----|
| HuntingDog | DroneController + DJI stub + working sim + DroneTelemetry (5 fields); DJI_DRONE_RECON entitlement; zero MAVLink/RTSP/Media3/CameraX/ONNX | **STRONGEST** — Packs 6, 7, 8, 9 |
| IndiOSINT | Real CameraX 1.3.4 viewfinder (PreviewView + LifecycleCameraController, in-memory capture, FLAG_SECURE dialog) + ZXing 3.5.3 QR via ImageAnalysis + SovereignImageEngine (rotation baked into pixels); OCR referenced, never run; zero ML Kit/Media3/OpenCV/Tesseract | **STRONG** — Packs 2, 3, 4, 5 |
| Tagger | EXIF orientation (ExifOrientation.kt all 8 values + applyExifRotation); B2 refined (grid path skips rotation; second loadThumbnail site :512); zero dHash/dedup/Media3/RTSP/OCR | **MEDIUM** — Pack 5 (B2 fix shape + dedup decision) |
| Vision Engine | **v1.1 AMENDED:** live on-device TFLite surface — `tflite_mask.dart` runs bundled `selfie_segmenter.tflite` (249,537 B) via `tflite_flutter: 0.12.1` in the erase feature (on-device engine default; cloud HTTP POST path also exists); per-call Interpreter creation (C10a); ExifOps records orientation, rotates no pixels; zero CameraX/ML Kit/Tesseract/OpenCV/OCR | **MEDIUM** (was LIGHT) — Pack 1 (live runtime audit) + Pack 5 (dHash) + Pack 9 (golden CI) |
| Atlas | Zero drone/RTSP/MAVLink/CV; Pack 7 HUD-over-MapLibre is vocabulary only | **NONE** — no placement |
| LexiForge | Zero camera/OCR/CV hits | **NONE** — no placement, no load |
| Pathfinder God | No camera/CV/drone surface (hub is FastAPI + PySide6 Command Center) | **NONE** — no placement |
| TCS | No camera/CV/OCR surface (Pack 8 Canvas/Web Audio rows adjacent to DAW metering only) | **NONE** — no placement |
| Recovery-for-All | No camera/CV/drone surface | **NONE** — no placement |
| Vault | No camera/CV/drone surface | **NONE** — no placement |

## 15. Placement Plan (NOT executed — ingest and plan only)

The v1 PDF is already placed as **HuntingDog PR #11, IndiOSINT PR #57, Tagger PR #143** (all
draft, open, off origin/main). The v1→v1.1 diff is tiny — one substantive change (the C8
license gate in two places) plus metadata and a layout reflow — so **UPDATE IN PLACE is
clearly cleaner than new PRs**:

| Repo | Action | Branch |
|------|--------|--------|
| **HuntingDog** | **Update PR #11 in place** — swap the PDF for v1.1, retitle to v1.1, append the v1.1 changes (C8 fixed; nothing else changed) to the README | `docs/handbooks-cv-ocr-drone-10pack-2026-12-04` (existing branch) |
| **IndiOSINT** | **Update PR #57 in place** — same swap / retitle / README append | `docs/handbooks-cv-ocr-drone-10pack-2026-12-04` (existing branch) |
| **Tagger** | **Update PR #143 in place** — same swap / retitle / README append (use `--head` on `gh pr` commands, per the known quirk; verify via the git trees API) | `docs/handbooks-cv-ocr-drone-10pack-2026-12-04` (existing branch) |
| **Vision Engine** | **NEW draft PR recommended** — fit went LIGHT → MEDIUM (C10 amendment: live TFLite erase path + C10a per-call Interpreter finding). No v1 PR exists here. Glenn's call (D13) | `docs/handbooks-cv-ocr-drone-10pack-2026-12-04` off origin/main |
| LexiForge / Atlas / Pathfinder / TCS / Recovery / Vault | No placement, no load — no fit (verified by grep) | — |

- **HuntingDog has no side chat** — its report (PR #11 updated in place + audit-restart
  instruction: fresh read-only tracks against current main, Packs 6–7 as the drone build spec,
  D3/D4/D5 decisions for Glenn) goes in the **main chat**.
- Atlas has no side chat either, but there is no Atlas placement — mention the zero-fit result in
  the main-chat report only (one line).
- IndiOSINT + Tagger loads go to their side chats in the usual form (v1.1 swap + C8 fixed +
  nothing else changed); Vision load to its side chat (v1.1 + the C10 amendment + D11/D12/D13,
  and the new-PR recommendation if Glenn approves it).
- PDF to verify on the remote at placement time: `cv_ocr_drone_complete_masterbook_v1_1_4_hh6b.pdf`,
  1,365,687 bytes, 12 pp.
- Scratch extraction files live at `~/workspace/research_notes/_scratch_cv11/` (v1.txt, v11.txt,
  diff.txt) — remove after placement.
