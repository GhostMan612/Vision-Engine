# Testing / QA Master Complete 10-Pack Masterbook (Dec 2026)

Reference set handed over by Glenn, 4 Dec 2026. Keep in repo so any agent working the app can read the same source.

- `testing_qa_master_complete_masterbook_4_u7fo.pdf` â€” Testing / QA Master Complete 10-Pack Masterbook, all 10 packs, 21 pp (Test Pyramid, Unit Tests & Doubles; Integration, Contract, DB/API & Flow Testing; E2E, Compose UI, ADB Device QA & CI Gates; Property-Based Testing, Fuzzing & Mutation Testing; Snapshot, Visual Regression & Golden-File Testing; Async, Concurrency, Race-Condition & Stress Testing; AI, RAG & Agent Evaluation: Golden Sets & Recall@K; Performance, Load & Soak Testing; Flaky-Test Triage, Coverage Strategy & Quality CI; QA Strategy Gallery & Master Index). This is the 10-pack EXPANSION of the original 4-pack (Packs 1â€“3 reproduced verbatim; Packs 4â€“9 new; Pack 10 revised â€” 20-row superset decoder, all 13 original rows preserved + 7 new; the 4-pack's Top 8 Golden Rules and Templates Aâ€“C are NOT reprinted â€” retained in the notes Â§10.5/Â§10.6, still valid).

Fit here: Pack 3 (B1â€“B4, G2 smoke), Pack 5 (golden files for the F2 rename shape), Pack 2 (integration/contract/DB/API/flow), Pack 9 (flake triage + SHA CI). The audit's Python F2 dangling-symlink overwrite has a test pinning the bug; G2 is down to the one remaining item, the real-shot read-only smoke on Glenn's side.

Corrections: internal contradiction resolved in favor of Pack 9 (Pack 3 Â§4 CI starter is tag-pinned @v4 while Pack 9 Â§2 template is SHA-pinned â€” both Pack 9 pins VERIFIED real: checkout v4.2.2, upload-artifact v4.6.2 19 Mar 2025; first CI template in any handbook SHA-pinned as printed). Decoder is a strict superset â€” no regression. Remaining gaps with no source in any pack: rotation/config-change testing (QA-M14); device-result recording format (QA-M15 â€” a process gap).

Working notes (tuned to this repo): `~/workspace/research_notes/qa-master-handbook-notes.md` (627 â†’ 1,611 lines) on Phoenix's side.

## v1.1 (5 Dec 2026) â€” Patched

- QA-M14 + QA-M15 callouts added in Pack 9 p.1 (rotation/config-change testing via `ActivityScenario.recreate()` + `StateRestorationTester`; device-result recording format as a versioned table/JSON) â€” both matrix gaps closed in-book. Caveats: callouts only, no example test body or example JSON; the QA-M15 field list has no timestamp and no test/suite name; no decoder row added.
- REGRESSIONS in the book: the 24-hour flake-quarantine SLA ("fix flakes within 24 hours or quarantine") and the test-data-builders callout (`make_user(role="admin")`) were both DROPPED â€” carried as standing workspace rules, not in the book.
- Unchanged: Pack 3 Â§4 still pins `actions/checkout@v4` / `actions/upload-artifact@v4` (SHA pins win per Glenn's decision); `--cov-fail-under=80` still printed as a hard gate (ratchet rule stands).
- Delta track, not a full re-audit (one content change site; everything else byte-identical).

## v1.2 (6 Dec 2026) â€” Patched (Full QA-M14/QA-M15)

- Exactly ONE content change site: the Pack 9 p.1 QA-M15 callout revised â€” C2 FIXED. Storage path now printed (`docs/qa/device_results.json`), `timestamp_utc` + `suite_name` added, field list printed as a JSON object.
- C4 partially restored: the 24h number is back for flakes only ("fix flakes within 24 hours or quarantine") â€” the standalone Quarantine Policy callout is NOT restored; D13 (keep the 24-hour quarantine SLA as a workspace rule) remains the authority for red builds generally.
- C5 still dropped: the test-data-builders callout is not restored â€” D14 (test-data builders as standing practice) stands.
- Still wrong: Pack 3 Â§4 still pins `actions/checkout@v4` / `actions/upload-artifact@v4` (C6); `--cov-fail-under=80` still printed as a hard gate (C7). C10 new: the book's title overstates the patch ("Full QA-M14/QA-M15" â€” QA-M14 is unchanged from the v1.1 callout).
- New decisions D15â€“D17 (D15: adopt the v1.2 M15 field list verbatim; single accumulating file vs one-file-per-run; status enum recommended `pass | fail | flaky | quarantined`).
- Delta track, not a full re-audit (one content change site; everything else byte-identical).

## FFmpeg Master Handbook

- `media_ffmpeg_ytdlp_complete_masterbook_9_87ry.pdf` â€” Media Processing, FFmpeg & yt-dlp Complete 10-Pack Masterbook, all 10 packs, 21 pp (FFmpeg core pipeline/containers/codecs; audio/loudness/ID3/cover art; video filters/filter_complex/GPU/HLS; yt-dlp core acquisition/formats; yt-dlp audio/playlists/chapters/tags; yt-dlp Python API/hooks; EXIF/ID3/Mutagen; subtitles/Whisper/waveforms; production pipelines/Media3/security; gallery/decoder/index)

This 10-pack SUPERSEDES the FFmpeg 4-pack previously on this branch (ffmpeg_master_handbook_4_ai7q.pdf, removed in this commit). Packs 1â€“3 are unchanged from the 4-pack; Packs 4â€“9 are new; Pack 10 is the revised gallery.

Fit: Pack 3 Â§2 thumbnails + contact sheets; Pack 1 remux for renames that change containers. Note: Pack 7 now HAS EXIF-orientation content (Pillow exif_transpose + exiftool for the Python tooling), but B2 itself remains a Kotlin ExifReader fix â€” the book doesn't fix it (grid thumbs never EXIF-corrected). New here: Pack 8 contact sheets + waveform previews for the viewer; Pack 9 path jail for the SAF renamer. NVENC is inert here (Latitude CPU-only) â€” h264_mediacodec is the on-device path.

Working notes (tuned to this repo): `~/workspace/research_notes/ffmpeg-master-handbook-notes.md` (1,343 lines) on Phoenix's side.

**Errata — re-placed from Drive v1.1 (2026-12-08):** this file now holds the Drive v1.1 bytes (md5 `aecd8d23d2326fe3c6196cd669e7594b`). The v1.1 patch is exactly two changes: (1) the worked-example header gained "/ ITU-R BS.1770"; (2) the glossary "True Peak (dBTP)" definition now reads "Inter-sample peak ceiling (-1.5 dBTP game/streaming target; -1.0 dBFS hard PCM ceiling)" (was "-1.0 to -1.5 dBTP avoids AAC/MP3 clip"). **D2 still open — Glenn has not picked −1.5 vs −1 dBTP; the book's rows still contradict** (cheat-sheet rows say "-14 LUFS / -1 dBTP", `loudnorm=I=-14:TP=-1:LRA=11`, while the worked example says "-14 LUFS, -1.5 dBTP", `TP=-1.5`); do not paste either value as settled. **FFmpegKit-retired erratum:** neither this book nor Drive v1.1 contains the word "retired", while Vision still pins the retired `ffmpeg-kit-full-gpl:2.3.0`; the migration (MM-D6) is Glenn's decision, unchanged.

- `performance_profiling_complete_masterbook_7_mxry.pdf` — Performance Profiling Complete 10-Pack Masterbook, all 10 packs, 21 pp (Profiling Mindset/Metrics/Flamegraphs; Android Perfetto/Trace/Frame Jank; Android Startup & Baseline Profiles; Memory/GC/Native Heaps/Leaks; Real-Time C++ & Audio DSP/JUCE; Python/FastAPI/Async I/O; SQLite/Room/sqlite-vec; GPU/Compose/Shaders/Thermals; Benchmarks/Load Tests/CI Gates; Visual Gallery/Decoder/Index)
- `performance_profiling_complete_masterbook_7_mxry.pdf` â€” Performance Profiling Complete 10-Pack Masterbook, all 10 packs, 21 pp (Profiling Mindset/Metrics/Flamegraphs; Android Perfetto/Trace/Frame Jank; Android Startup & Baseline Profiles; Memory/GC/Native Heaps/Leaks; Real-Time C++ & Audio DSP/JUCE; Python/FastAPI/Async I/O; SQLite/Room/sqlite-vec; GPU/Compose/Shaders/Thermals; Benchmarks/Load Tests/CI Gates; Visual Gallery/Decoder/Index)

Fit here: Pack 2 Perfetto/Jank (Android half), Pack 8 GPU/Compose (Android half), Pack 6 Python scripts, Pack 9 Python benchmarks. Caveat: Flutter/Dart profiling is NOT covered by the book (no DevTools/Dart-AOT equivalents), and neither is Godot. The book's figures are unsourced ranges â€” guidance, not measurements for this app.

## Android Sensors / GNSS / CameraX Complete 10-Pack Masterbook

- `android_sensors_gnss_camerax_complete_masterbook_15_xcdv.pdf` â€” Android Sensors / GNSS / CameraX Complete 10-Pack Masterbook, all 10 packs, 21 pp (Offline GNSS & LocationManager; Track Recording/GPX/Battery; Compass/Barometer/Fusion; CameraX Preview & Capture; EXIF/Geotagging/Thumbnails; Field Math/Grids/Solar-Lunar; BLE/Wi-Fi Direct/USB OTG; Permissions/MediaStore/Doze; Field Testing & Device QA; Master Index & Visual Gallery)

Fit here, first: Pack 9 â€” this pack IS the G2 test shape (JVM + GPX replay + ADB mock GPS + dual-device smoke on Moto G + BLU B160V). Pack 5 â€” the B2 fix shape (ImageDecoder auto-rotate). Pack 4 â€” CameraX capture, new scope (see below). Pack 2 light (GPX replay for tests).

Corrections, verified in code: Vision has ZERO CameraX hits anywhere (no ProcessCameraProvider/ImageCapture/dependency in any .kt/.dart/.gradle.kts/.toml) â€” CameraX capture is entirely new scope, NOT the G2 smoke. Do NOT let Pack 4 expand G2 (decision D2). Vision's ExifReader.kt records TAG_ORIENTATION as metadata with provenance/warnings but rotates no pixels. Vision already pins androidx.exifinterface:exifinterface:1.4.1 â€” current and correct. CameraX current stable is 1.7.0 (Nov 18, 2026); the book pins no version for anything. Pack 9 hardcodes ADB serial ZT4222BMWN â€” substitute Glenn's serial and package before running anything.

Decision for Glenn: D2 Vision CameraX capture scope (new feature vs G2 smoke); D6 CameraX pin 1.7.0 for any new Vision camera work.

Working notes (tuned to this repo): `~/workspace/research_notes/android-sensors-gnss-camerax-master-handbook-notes.md` (1,328 lines) on Phoenix's side.

## Android Graphics Complete 10-Pack Masterbook

- `android_graphics_complete_masterbook_17_vmh9.pdf` â€” Android Graphics Complete 10-Pack Masterbook, all 10 packs, 21 pp (Filament & .filamat PBR; Lottie & DotLottie; Compose Canvas, Path & AGSL; JankStats & FrameMetrics; Compose Layer & RenderEffect; Filament glTF, IBL & Picking; Compose Motion & Shared Elements; Surfaces, Vulkan & GLES; GPU Profiling & Screenshot QA; Master Index & Visual Gallery). This is the 10-pack EXPANSION of the original 4-pack (Packs 1â€“3 reproduced verbatim; Packs 4â€“9 new; Pack 10 revised).

Fit here: Pack 4 (JankStats & FrameMetrics â€” FIRST in-app frame measurement coverage in ANY set; window-level, applies here), Pack 9 (gfxinfo/overdraw/JankStats apply here; Paparazzi does not â€” Flutter, use matchesGoldenFile), Pack 5 (graphicsLayer/RenderEffect â€” discipline only). Gap 1 is STILL OPEN: the book has no bitmap/EXIF content at all â€” no help for Vision B2 (ExifReader records TAG_ORIENTATION but rotates no pixels).

Corrections: the new 15-row decoder is NOT a superset of the 4-pack's 13-row decoder â€” 7 rows dropped (including the matc version-mismatch row); both decoders are kept in the notes (Â§10.7). Pack 4's version pin is stale â€” book prints metrics-performance:1.0.0-beta01; stable 1.0.0 released 8 Oct 2025. Pack 7's shared-element example has a real code bug as printed (itemId undefined â€” fixed to "card-$id" in the notes).

Working notes (tuned to this repo): `~/workspace/research_notes/android-gfx-master-handbook-notes.md` (757 â†’ 1,697 lines) on Phoenix's side.

## Dart / Flutter Complete 10-Pack Masterbook

- `dart_flutter_complete_masterbook_1_qje5.pdf` â€” Dart / Flutter Complete 10-Pack Masterbook, all 10 packs, 29 pp (UI/Layouts/Screens; CustomPainter/Audio/GLSL; State/Isolates/Native; DevTools/Impeller/Profiling; Dart 3 Sealed/Patterns/Records; go_router & Adaptive Layouts; Offline Storage/Drift/Files; Pigeon/FFI/Heavy-Op Guards; Testing/Goldens/Flutter CI; Master Index & Visual Gallery). This is the 10-pack EXPANSION of the original 4-pack (Packs 1â€“3 reproduced verbatim â€” 6+4+4 pp, which is why this book is 29 pp instead of 21; Packs 4â€“9 new; Pack 10 revised). The 4-pack's 18-widget gallery and T1â€“T3 templates are NOT reprinted â€” retained in the notes Â§28, still valid.

Fit here: Pack 7 â€” the MCP-1/F2 fix shape (atomic .tmp + flush: true + rename(), Â§24a, + Pack 10 decoder row 11 â€” never overwrite the destination directly; apply to rename_core + local_rename_adapter.dart). Pack 4 (DevTools/Impeller/Profiling â€” first Flutter-side frame measurement in ANY set), Pack 9 (Testing/Goldens â€” integration_test/ already exists), Pack 2 (CustomPainter), Pack 3 (sealed states, Isolate.run, MethodChannel bridges), Pack 5 (Dart 3 sealed/patterns), Pack 6 light (probe screens are simple). Vision has a real Flutter app (app/pubspec.yaml, lib/, test/, integration_test/) + packages/rename_core.

Corrections: the book invents identifiers that look Tagger-shaped but aren't in any repo â€” verify every identifier against the repo before pasting. Pack 4 Â§2 snippet is broken as printed (dev.log('...') string literal breaks across two lines â€” Dart syntax error, corrected in the notes). Stale flags: --trace-skia is legacy (Perfetto is the current path); --enable-impeller is a no-op (Impeller is default); flutter drive is the legacy route (modern: flutter test integration_test).

Working notes (tuned to this repo): `~/workspace/research_notes/dart-flutter-master-handbook-notes.md` (357 → 1,134 lines) on Phoenix's side.

## Android Security Hardening Complete 10-Pack Masterbook

- `android_security_hardening_complete_masterbook_3_lky8.pdf` — Android Security Hardening, all 10 packs, 21 pp (Secrets, Android Keystore & Cryptography; Network, TLS, Cleartext LAN & WebView Hardening; Manifest, IPC, Storage, R8 & Release Gates; Biometrics, CryptoObject & StrongBox; SQLCipher, Scoped Storage & Privacy; Deep Links, Intent Redirection, Tapjacking & Providers; NDK Memory Safety, JNI & ELF; OAuth2 PKCE, Passkeys & Sessions; Security Testing, R8 & SHA CI; Threat-Surface Gallery, Superset Decoder & Master Index). Pack 10 first in file order.

Fit here: LIGHT — Packs 5, 6, 9, 10. Pack 5's EXIF GPS strip maps onto C-M12 (`stripGps` exists at native `ExifOps.kt:69` with zero production callers; the Flutter-shell copy is wired via MethodChannel). Zero share/export paths in the repo (no ACTION_SEND), so the strip is a user-invoked op, not an automatic export control. Zero passphrase/SQLCipher/SupportFactory hits (no Room, no secrets in the app as specced). Pack 6 tapjacking is new work, not a defect (zero `filterTouchesWhenObscured`/`FLAG_SECURE` hits). Pack 3's ZIP-slip guard has no ZIP call site. Pack 9's CI template is the QAD-3 fix shape.

Corrections: Pack 5's `finally { passphraseBytes.fill(0) }` reproduces IndiOSINT's confirmed SEC-H3 bug — do NOT paste it onto a SupportFactory (Room opens connections lazily; SupportFactory retains the passphrase). Pack 9's CI template has the same two gaps as the Gradle book's Pack 9 (no `paths:`, no `concurrency:`). Pack 7's 16 KB flag matches the Gradle book exactly and is a citable 16 KB source. The PDF carries no Title/Author metadata — the title above is from the printed first page.

Working notes (tuned to this repo): `~/workspace/research_notes/android-sec-master-handbook-notes.md` (1,932 lines) on Phoenix's side.
## Git & GitHub Actions CI/CD Complete 10-Pack Masterbook

- `git_github_actions_complete_masterbook_5_xshs.pdf` — Git & GitHub Actions CI/CD, all 10 packs, 20 pp (Git Mastery, Branching, Undo/Rescue & gh CLI; GitHub Actions Core: Workflows, Matrix, Caching & Artifacts; Tag Release, SHA-256 & Hardened OIDC Supply Chain; Git Worktrees, Bisect & Clean Rebase; Supply-Chain & 40-Char SHA Pinning; Release Engineering & Attestations; Portability & Composite Actions; Rulesets, CODEOWNERS & PR Hygiene; .gitattributes, Hooks & Secret Purge; CI/CD Gallery & Master Index). Packs 1–3 reproduced verbatim from the 4-pack; Packs 4–9 new; Pack 10 revised.

Fit here: the repo-touching items are Glenn's decisions (rulesets/CODEOWNERS adoption — skip "require branches to be up to date"; release.yml; SHA pinning; .gitattributes), sequenced behind the open code PRs. Pack 5's SHA pinning is the authority the QA/OSS gate drafts follow. Pack 9's .gitattributes advice matters here — this repo is one of 7 without one. The book names the token-scope limit IN THE BOOK ITSELF: fine-grained PATs without the `workflows` scope cannot push `.github/workflows/*.yml` edits — matches this VM's token.

Corrections: the book's Pack 8 lifecycle command VIOLATES Rule 11 (chained `gh pr ready && gh pr merge --squash --delete-branch`) — never run it; merge, verify the merge commit, then delete the branch as a separate step. All three SHAs printed in Packs 5–7 are verified real (via `gh api`). Source note: the notes cite `git_github_actions_complete_masterbook_5_xshs.pdf` (20 pp); the shorter `git_cicd_master_handbook_2_xwvx.pdf` (9 pp) is the 4-pack and was NOT placed. The PDF carries no Title/Author metadata — the title above is from the printed first page.

Working notes (tuned to this repo): `~/workspace/research_notes/git-cicd-master-handbook-notes.md` (1,320 lines) on Phoenix's side.
## Android Gradle KTS, NDK & 16 KB Compliance Complete 10-Pack Masterbook

- `android_gradle_kts_ndk_16kb_complete_masterbook_13_4qnk.pdf` — Android Gradle KTS, NDK & 16 KB Compliance, all 10 packs, 21 pp (Gradle KTS & Version Catalogs; Build Types & Product Flavors; BOMs, KSP & Convention Plugins; R8 Shrinking, ProGuard Rules, Resource Shrinking & Retrace; NDK/CMake/ABIs; Play 16 KB Compliance; Signing & Bundletool; Build Speed & Cache Isolation; Android CI/CD; Gallery & Decoder). Pack 10 first in file order.

Fit here: the Gradle audit (GR-1/GR-2) was run against this book. Pack 6 is the first complete 16 KB gate script; Pack 9 is the first Android CI/CD pack naming Glenn's devices (Moto G 2025 + BLU B160V) for ADB smoke tests. Pack 1's `libs.versions.toml` adoption is decision D1 (K3-2); Pack 7's signing route is decision D6. Era anchors are illustrative, not current (AGP 8.7.3 / Kotlin 2.1.0 / NDK r27/r28).

Corrections: the book's Pack 6 16 KB CI script is BROKEN as printed — `strtonum()` is gawk-only and ubuntu-latest has mawk; never copy it verbatim. The fixed form is in `~/workspace/ve-audit-gradle-1-findings.md`. The older `kotlin_android_gradle_ndk_16kb_adb_pack3_14_1nsz.pdf` (3 pp, Pack 3 quick-peek) is NOT this book and was not placed. The PDF carries no Title/Author metadata — the title above is from the printed first page.

Working notes (tuned to this repo): `~/workspace/research_notes/android-gradle-kts-ndk-16kb-master-handbook-notes.md` (1,142 lines) on Phoenix's side.
## Jetpack Compose Master Handbook (Complete 10-Pack)

- `00_Jetpack_Compose_Master_For_Dummies_Handbook_0_f9bk.pdf` — Jetpack Compose Master Handbook, all 10 packs, 63 pp (UI & Screen Architecture; Canvas HUDs, Maps & Audio/EQ; Motion, Gestures & AGSL Shaders; Architecture, StateFlow & Data; Testing, ADB QA & Release; Material 3 Theming & Adaptive; AI, Voice & Hardware Quick-Peek; Visual UI Wireframe Gallery; Full-Screen Archetypes Gallery; Master Index & Prompt-Builder). Pack 10 first in file order.

Fit here: the native app IS Jetpack Compose — every screen uses `collectAsStateWithLifecycle()` (verified: zero plain `collectAsState()` hits). Pack 4 (Architecture, StateFlow & Data — UDF, side-effects matrix) and Pack 5 (Testing, ADB QA & Release — Compose UI tests, 16 KB alignment, R8) are the live fit. Packs 2/3 (Canvas HUDs, AGSL shaders) are discipline-only — the Graphics audit verified zero custom drawing anywhere in either shell. Pack 7's GGUF LLM / CameraX / BLE mesh diagrams are new-scope content, not Vision code (no GGUF/VLM, no CameraX, no BLE in this repo). Vision has NO splash screen (MainActivity has `enableEdgeToEdge()` only), so Pack 1's splash guidance does not apply.

Corrections: the three same-byte copies in Drive (`_0_f9bk`, `_2_e3ji`, `_9_5mv9` — identical SHA-256 `39370a19…284c62`) are one file; the `_0_f9bk` copy is placed because the notes cite it. The PDF carries no Title/Author metadata — the title above is from the printed first page.

Working notes (tuned to this repo): `~/workspace/knowledge/jetpack-compose-handbook-notes.md` (404 lines) on Phoenix's side.
## On-Device Computer Vision, OCR & Drone / RTSP Telemetry Complete 10-Pack Masterbook (v1.1 Patched)

- `cv_ocr_drone_complete_masterbook_v1_1_4_hh6b.pdf` — On-Device Computer Vision, OCR & Drone / RTSP Telemetry Complete 10-Pack Masterbook (v1.1 Patched), all 10 packs, 12 pp A4 (Pack 10 first, 3 pp, then Packs 1–9). Packs: 1 On-Device Vision Runtimes (LiteRT, ONNX Runtime XNNPACK, MediaPipe, 16 KB ELF); 2 CameraX & Tensor Hygiene; 3 YOLO / RT-DETR, NMS & Track; 4 Offline OCR & Dewarping; 5 pHash/dHash & Forensics; 6 Low-Latency RTSP & Media3; 7 MAVLink & Tactical HUD; 8 Motion, Trail-Cam & Thermal; 9 Golden CI & Latency Budgets; 10 Gallery, Decoder & Index (4 blueprints, 22-row decoder, 3 prompt templates, Top 8 Golden Rules).

Fit here: MEDIUM (upgraded LIGHT → MEDIUM in v1.1) — the v1 claim "Vision has ZERO CV surface" was WRONG. There is a live on-device TFLite surface: tflite_mask.dart runs a bundled selfie_segmenter.tflite (249,537 bytes) via tflite_flutter 0.12.1 in the erase feature (on-device engine is the default; a cloud HTTP POST path also exists). Zero CameraX / ML Kit / Tesseract / OpenCV / OCR still holds; ExifOps records TAG_ORIENTATION but rotates no pixels (metadata path, not the thumbs path — the thumbs path rotates, see the Multimedia book entry).

Corrections: C10a (NEW live finding) — tfliteMask() creates a NEW Interpreter on EVERY call and closes it in finally: no warmup, no session reuse, no single-slot guard — the exact anti-pattern Pack 1 warns against (Interpreter creation takes 100–600 ms; Pack 1: load once on a background dispatcher, run 1 dummy warmup tensor, reuse behind a single-slot guard). C8 FIXED in v1.1 — the book now prints the MobileCLIP research-only license gate itself (Pack 5 + decoder), recommending Apache SigLIP/OpenCLIP for prod. Still wrong in v1.1: C1 no version pins anywhere (live pins: CameraX 1.7.0, Media3 1.11.1, ONNX Runtime 1.32.0, LiteRT 2.4.0, ML Kit bundled 16.0.1, Tesseract Android 4.9.0); C15 "4-pt warp + CLAHE boosts accuracy 2x" still unsourced; C16 RTSP latencies still template values; C18 "80% battery" still unsourced; C19 Pack 9 thresholds (IoU ≥ 0.75, CER ≤ 5%) still template, snippet assumes a vision_pipeline module that exists nowhere; C20 decoder says Hamming ≤ 8 while Pack 5 says ≤ 5 near-identical / 6–10 burst-crop — use Pack 5's tiers.

Decisions for Glenn: D11 adopt Pack 1's session-reuse shape for the erase path (one warm interpreter, single-slot guard) or keep per-call create/close; D12 keep the cloud erase path or make erase on-device-only; D13 this draft PR vs short load only (fit went LIGHT → MEDIUM, so a draft PR was opened); D8 dHash burst-dedup + Pack 9 golden CI — now wider, since Vision HAS a live CV surface to audit.

Working notes (tuned to this repo): `~/workspace/research_notes/cv-ocr-drone-master-handbook-notes.md` on Phoenix's side.
Working notes (tuned to this repo): `~/workspace/research_notes/dart-flutter-master-handbook-notes.md` (357 â†’ 1,134 lines) on Phoenix's side.

## Multimedia / MediaStore / FFmpeg / Whisper Complete 10-Pack Masterbook

- `multimedia_mediastore_ffmpeg_whisper_complete_masterbook_6_g07d.pdf` â€” Multimedia Tagging, Android MediaStore, FFmpeg & On-Device Speech / Whisper Complete 10-Pack Masterbook, all 10 packs, 12 pp A4 (Pack 10 first, 3 pp, then Packs 1â€“9). Packs: 1 Audio Tag Formats (ID3v2.3 default, DJ GEOB/PRIV frames); 2 EXIF, XMP & Privacy (ExifInterface 1.4.2, setRequireOriginal); 3 Scoped Storage & MediaStore (createWriteRequest, IS_PENDING); 4 Thumbnail Resilience (guarded loadThumbnail + MMR fallback); 5 FFmpeg & ffprobe LGPL; 6 On-Device Whisper & VAD (n_threads = 2, Silero VAD, mediaProcessing FGS); 7 Cancellation & Delivery (abort_callback, single-flight Mutex, Range resume, 2x disk check); 8 Art, LUFS & Batch Safety (6-step atomic tag protocol); 9 Golden Fixtures & CI (PCM MD5 invariance, < 500 ms abort SLA); 10 Gallery, Decoder & Index (4 blueprints, 22-row decoder, 4 agent prompts, 10 Golden Rules).

Fit here: Vision's thumbs path ALREADY implements Pack 4 â€” PhotoThumbs.kt rotates (applyOrientation, full 1â€“8 matrix, MediaPipeline.kt:295), thumb_store.dart cacheKey = (sourceId, sizeBytes, modifiedMs, maxDimension) is the book's (uri, dateModified, size) rule plus dimension, with single-flight in-flight dedupe. B2 does NOT hold here â€” it lives in the Tagger now (two raw loadThumbnail sites, StorageBridge.kt:356 and :512). Vision has zero loadThumbnail / MediaStore / createWriteRequest hits â€” it decodes local files directly. Pack 9's golden-fixture pattern and Pack 5's dHash are the adjacent fits; Pack 8's ReplayGain/R128 tagging is adjacent to nothing here (no audio surface).

Corrections: C-M4 â€” the CV book's C10 ("ExifReader records TAG_ORIENTATION but rotates no pixels") does not hold on Vision's grid thumbs path; the grid goes through library_pipeline.dart:90 thumbnailFor â†’ ThumbStore.fetchPhoto â†’ PhotoThumbs.decodeThumbnail with rotation. C-M5 â€” Pack 5's LGPL rule does not indict the Tagger (GPLv3 by design, full+gpl deliberate) but bites every other repo that ever bundles FFmpegKit: LGPL build + MediaCodec for H.264, or inherit GPLv3. E2 â€” NDK floor: r28+ here vs r27+ in the audio book; cite the -Wl,-z,max-page-size=16384 flag, not the version. E3 â€” StatFs disk check 2x here vs 1.5x in the Local AI book; Glenn's call. E4 â€” detectPerformanceCoreCount() is not a real Android API (pseudo-code; hardcode 2 for the Dimensity 6300). E1 â€” Golden Rule 10 is mis-numbered "0." in the book.

Decisions for Glenn: D5 disk-space rule 2x vs 1.5x; D6 FFmpegKit build policy per repo (Tagger = GPL build, all other apps = LGPL build); D10 loudnorm â€” tag ReplayGain (this book) vs normalize (media book, -1 vs -1.5 dBTP split still open). Vision-side: exifinterface 1.4.1 â†’ 1.4.2 bump (trivial); no CancellationSignal on the thumb path (in-flight dedupe exists, scrolled-past decode is not cancelled).

Working notes (tuned to this repo): `~/workspace/research_notes/multimedia-mediastore-ffmpeg-whisper-master-handbook-notes.md` on Phoenix's side.
## Play Billing & Store Release Engineering Complete 10-Pack Masterbook

- `play_billing_release_complete_masterbook_4_eitb.pdf` â€” Play Billing & Store Release Engineering Complete 10-Pack Masterbook, all 10 packs, 14 pp (Pack 10 sits first in the PDF file order, then Packs 1â€“9). Packs: 1 PBL 9.1 Core & Products; 2 Ack, Pending & Restore; 3 Offline Entitlements & Flavors; 4 Subscriptions & RTDN; 5 Play Integrity API; 6 App Signing & AAB Hygiene; 7 R8, Symbols & 16 KB / API 36; 8 Tracks, Vitals & Auto Backup; 9 Billing QA & Release CI; 10 Gallery, Decoder & Index (4 blueprints, 22-row decoder, 3 prompt templates, Top 8 Golden Rules).

Fit here: backup is fully live (main manifest declares no backup attributes at all â€” zero grep hits â€” Auto Backup defaults on with no exclusions); release = debug signingConfig. Pack 7 Â§2 is already handled in-repo for ML Kit / CameraX AAR pins (forced pins for bundled .so files that are 16 KB-aligned, android/app/build.gradle.kts:161â€“175, with a comment naming the 4 KB offenders libbarhopper_v3.so, libimage_processing_util_jni.so).

Corrections: C5 â€” Feb 1, 2027 16 KB date VERIFIED against Google's official page-size guide â€” but Google has moved this date before, so re-check Play Console before release. C10 â€” versionCode is 1. C11 â€” no release.yml in any repo's own workflows; no bundleRelease in any CI. C4 â€” Pack 9's CI gate is broken three ways, do not copy verbatim. C13 â€” Pack 4 (RTDN) and Pack 5 (Integrity server-decode) have no backend to run on.

Decisions for Glenn: D2 signing route (upload key + CI secret vs Azure Trusted Signing ~$10/mo vs SignPath free for OSS â€” still open; no keystore exists anywhere); D3 release.yml adoption order (token-blocked, draft-from-here, Glenn applies); D8 backup â€” Vision rules-or-off.

Working notes (tuned to this repo): `~/workspace/research_notes/play-billing-release-master-handbook-notes.md` (338 lines) on Phoenix's side.

## Flutter Play Billing, RTDN Integrity & Play Asset Delivery Complete 10-Pack Masterbook (v1.1 Patched)

- `flutter_play_billing_rtdn_integrity_pad_complete_masterbook_v1_1_13_xkd2.pdf` â€” Flutter Play Billing, RTDN Integrity & Play Asset Delivery, all 10 packs, 12 pp (Flutter IAP 3.3.1 Core; SKUs & Account Binding; Pending, Ack & Restore; Offline Entitlement Cache; Play RTDN & Pub/Sub; Grace, Hold & Refunds; Play Integrity 1.6.0; Play Asset Delivery 2.3.0; Testing & bundletool CI; Gallery, Decoder & Index). Pack 10 first in file order.

Fit here: Vision has ZERO billing surface today â€” no billingclient, no in_app_purchase, no ProductDetails, no flavors or entitlements. This book is placed as the reference for the future monetization call (Flutter D1/C9 parked), not as a live build order. It closes the Matrix's only HIGH gap for Vision (#1, Flutter billing path): in_app_purchase 3.3.1, purchaseStream boot singleton, in_app_purchase_android cast, pending/ack/restore with the 72-hour guard, HMAC-signed offline entitlement cache, RTDN Pub/Sub, Integrity 1.6.0 server decode, PAD 2.3.0. The Play Billing & Store Release book (PR #36) is Kotlin-native throughout and has no Flutter billing path â€” this book is the Flutter half.

Corrections: the v1.1 patch is Pack 8 only â€” it fixes `ggml-base.bin` â†’ `ggml-base.en.bin` and replaces the "up to 1 GB" install-time cap with "512 MB/pack, 2 GB all-packs cap" (new C14). The book never states the Billing 8 floor (C2); flutter_secure_storage sits on deprecated EncryptedSharedPreferences (C10).

Working notes (tuned to this repo): `~/workspace/research_notes/flutter-play-billing-rtdn-integrity-pad-master-handbook-notes.md` (546 lines) on Phoenix's side.

## On-Device AI & Local LLMs Complete 10-Pack Masterbook

- `local_ai_complete_masterbook_3_ib7k.pdf` â€” On-Device AI & Local LLMs Complete 10-Pack Masterbook, all 10 packs, 24 pp (GGUF/Quantization/KV Cache/Decoding; Runtimes/Ollama/Android/Local RAG; Agents/MCP/Context/Pitfalls; KV-Prefix Caching/Prompt Templates/Sessions; Android NDK llama.cpp/Threads/Thermal/OOM; Structured Output/GBNF/Speculative Decoding; Local Embeddings/VLMs/Cross-Encoder Rerankers; Offline Model Delivery/SHA-256/Storage Hygiene; Benchmarking/Peak RSS/CI Model Gates; Master Index/Superset Decoder/AI Gallery)

Fit here (light): Vision has ZERO GGUF/VLM/Ollama surface â€” no model downloads, no local LLM, no embeddings; the only ML is the bundled TFLite selfie segmenter. This book is placed as the reference for the TFLite session-reuse rule (CV11-1) and the D7 VLM scope decision, not as a live build order.

Errata, verified against the repo (no corrected Drive version exists â€” recorded here until a rebuild lands): Ollama is port 11450, not 11434 (the book prints `http://127.0.0.1:11434/v1`); `n_threads = 2` on Dimensity 6300 (2 performance cores), not "pin to your 4 performance cores"; nomic-embed-text is 768d, not 384d.

## Open-Source Licensing, Commercial Compliance & SBOM Governance (v1.2)

- `oss_licensing_compliance_sbom_complete_masterbook_v1_2.pdf` â€” Open-Source Licensing, Commercial Compliance & SBOM Governance Complete 10-Pack Masterbook (v1.2), all 10 packs, 12 pp (License Taxonomy/Commercial Matrix; Copyleft/Linking/IPC/Clean Room; AI Models/Weights/Research-Only Traps; Fonts/Maps/Audio/Creative Commons Assets; Android AboutLibraries/Native .so; Python/C++/Godot Polyglot Auditing; SBOM/CycloneDX/SPDX/CISA; Dual Licensing/NOTICE/Commercial Editions; CI License Policy Gates/SBOM; Master Index/Decoder/Compliance Gallery)

Fit here: Vision has no license file on main (OSS-D2 still open, Glenn's decision). This book is the reference for OSS-D2, the SBOM gate, and the FFmpegKit GPL attribution (LIC-1). It supersedes open draft PR #37, which places the v1.1 book â€” #37 should be closed unmerged once this lands.

Errata, verified by text extraction of the v1.2 PDF (8 Dec 2026): C1 STILL WRONG â€” Pack 6 still labels JUCE as GPLv3 ("Dual-licensed frameworks (JUCE/Tracktion GPLv3 vs. Commercial)"; "Frameworks like JUCE or Tracktion Engine offer GPLv3 (not AGPLv3...)"); JUCE 9.0.5 is AGPL-3.0-only (Tracktion as GPLv3 is right, JUCE as GPLv3 is wrong). C3 STILL WRONG â€” the Pack 9 gate still prints `scanners: "license"` + `severity: "HIGH,CRITICAL"`; unknown licenses are not blocked (fix: `severity: "UNKNOWN,HIGH,CRITICAL"`). v1.2's only content change vs v1.1 is one added SDXL model-license row; the file's internal title still reads "(v1.1 Patched)".
