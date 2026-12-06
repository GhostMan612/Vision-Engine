# Handbooks (Dec 2026)

Reference sets handed over by Glenn, 4 Dec 2026. Keep in repo so any agent working the app can read the same source.

## Kotlin Android Master Handbook

- `kotlin_android_complete_10_pack_masterbook_6_b7lf.pdf` — Kotlin & Android Complete 10-Pack Masterbook, all 10 packs, 25 pp (Core Kotlin/Coroutines/Flow; Architecture/Room/Hilt/WorkManager; Gradle/NDK/16KB/ADB; Networking/OkHttp/Offline-First Sync; Lifecycle/Process Death/SavedState/Navigation; Foreground Services/Notifications/Doze; Scoped Storage/MediaStore/SAF/DataStore; Performance/Memory/StrictMode/Baseline Profiles; Kotlin Testing/Turbine/Migrations/Compose UI QA; Visual Gallery/Decoder/Index)

This 10-pack SUPERSEDES the 4-pack set merged in PR #17 (master + 4 individual pack PDFs, removed in this commit). Packs 1–3 are unchanged from the 4-pack; Packs 4–9 are new; Pack 10 is the revised gallery.

New packs that matter most here: Pack 7 Storage (SAF renamer, MediaStore, FileProvider, AtomicFile), Pack 8 Performance (Coil downsample for 12 MP photos, thumbnail cache eviction), Pack 5 Lifecycle.

Working notes (tuned to this repo): `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` (1,539 lines) on Phoenix's side, with a changelog at the top.

- `mcp_servers_agent_orchestration_complete_masterbook_8_vmad.pdf` — MCP Servers & Agent Orchestration Complete 10-Pack Masterbook, all 10 packs, 21 pp (MCP Architecture/JSON-RPC/Transports; Python FastMCP Servers; TypeScript MCP SDK; Tool Schema Design; Security/Sandboxing/Path Guards/Auth; Hybrid MCP + REST Bridges, DAW/Godot/Ollama; Multi-Agent Orchestration/State Machines/Handoffs; Context Management/RAG/Memory Hygiene; Testing/Debugging/Evaluating MCP Servers; Visual Gallery/Decoder/Index)

Fit here (lightest of the repos): Pack 5's path jail for the SAF renamer is the one clear gap; Pack 4 for renamer tool schemas. Caveat: Pack 2's FastMCP templates do not apply verbatim to Glenn's hand-rolled stdlib MCP servers (vault + overlay, protocol 2024-11-05).

## FFmpeg Master Handbook

- `media_ffmpeg_ytdlp_complete_masterbook_9_87ry.pdf` — Media Processing, FFmpeg & yt-dlp Complete 10-Pack Masterbook, all 10 packs, 21 pp (FFmpeg core pipeline/containers/codecs; audio/loudness/ID3/cover art; video filters/filter_complex/GPU/HLS; yt-dlp core acquisition/formats; yt-dlp audio/playlists/chapters/tags; yt-dlp Python API/hooks; EXIF/ID3/Mutagen; subtitles/Whisper/waveforms; production pipelines/Media3/security; gallery/decoder/index)

This 10-pack SUPERSEDES the FFmpeg 4-pack previously on this branch (ffmpeg_master_handbook_4_ai7q.pdf, removed in this commit). Packs 1–3 are unchanged from the 4-pack; Packs 4–9 are new; Pack 10 is the revised gallery.

Fit: Pack 3 §2 thumbnails + contact sheets; Pack 1 remux for renames that change containers. Note: Pack 7 now HAS EXIF-orientation content (Pillow exif_transpose + exiftool for the Python tooling), but B2 itself remains a Kotlin ExifReader fix — the book doesn't fix it (grid thumbs never EXIF-corrected). New here: Pack 8 contact sheets + waveform previews for the viewer; Pack 9 path jail for the SAF renamer. NVENC is inert here (Latitude CPU-only) — h264_mediacodec is the on-device path.

Working notes (tuned to this repo): `~/workspace/research_notes/ffmpeg-master-handbook-notes.md` (1,343 lines) on Phoenix's side.

- `performance_profiling_complete_masterbook_7_mxry.pdf` — Performance Profiling Complete 10-Pack Masterbook, all 10 packs, 21 pp (Profiling Mindset/Metrics/Flamegraphs; Android Perfetto/Trace/Frame Jank; Android Startup & Baseline Profiles; Memory/GC/Native Heaps/Leaks; Real-Time C++ & Audio DSP/JUCE; Python/FastAPI/Async I/O; SQLite/Room/sqlite-vec; GPU/Compose/Shaders/Thermals; Benchmarks/Load Tests/CI Gates; Visual Gallery/Decoder/Index)

Fit here: Pack 2 Perfetto/Jank (Android half), Pack 8 GPU/Compose (Android half), Pack 6 Python scripts, Pack 9 Python benchmarks. Caveat: Flutter/Dart profiling is NOT covered by the book (no DevTools/Dart-AOT equivalents), and neither is Godot. The book's figures are unsourced ranges — guidance, not measurements for this app.

## Android Sensors / GNSS / CameraX Complete 10-Pack Masterbook

- `android_sensors_gnss_camerax_complete_masterbook_15_xcdv.pdf` — Android Sensors / GNSS / CameraX Complete 10-Pack Masterbook, all 10 packs, 21 pp (Offline GNSS & LocationManager; Track Recording/GPX/Battery; Compass/Barometer/Fusion; CameraX Preview & Capture; EXIF/Geotagging/Thumbnails; Field Math/Grids/Solar-Lunar; BLE/Wi-Fi Direct/USB OTG; Permissions/MediaStore/Doze; Field Testing & Device QA; Master Index & Visual Gallery)

Fit here, first: Pack 9 — this pack IS the G2 test shape (JVM + GPX replay + ADB mock GPS + dual-device smoke on Moto G + BLU B160V). Pack 5 — the B2 fix shape (ImageDecoder auto-rotate). Pack 4 — CameraX capture, new scope (see below). Pack 2 light (GPX replay for tests).

Corrections, verified in code: Vision has ZERO CameraX hits anywhere (no ProcessCameraProvider/ImageCapture/dependency in any .kt/.dart/.gradle.kts/.toml) — CameraX capture is entirely new scope, NOT the G2 smoke. Do NOT let Pack 4 expand G2 (decision D2). Vision's ExifReader.kt records TAG_ORIENTATION as metadata with provenance/warnings but rotates no pixels. Vision already pins androidx.exifinterface:exifinterface:1.4.1 — current and correct. CameraX current stable is 1.7.0 (Nov 18, 2026); the book pins no version for anything. Pack 9 hardcodes ADB serial ZT4222BMWN — substitute Glenn's serial and package before running anything.

Decision for Glenn: D2 Vision CameraX capture scope (new feature vs G2 smoke); D6 CameraX pin 1.7.0 for any new Vision camera work.

Working notes (tuned to this repo): `~/workspace/research_notes/android-sensors-gnss-camerax-master-handbook-notes.md` (1,328 lines) on Phoenix's side.

## Android Graphics Complete 10-Pack Masterbook

- `android_graphics_complete_masterbook_17_vmh9.pdf` — Android Graphics Complete 10-Pack Masterbook, all 10 packs, 21 pp (Filament & .filamat PBR; Lottie & DotLottie; Compose Canvas, Path & AGSL; JankStats & FrameMetrics; Compose Layer & RenderEffect; Filament glTF, IBL & Picking; Compose Motion & Shared Elements; Surfaces, Vulkan & GLES; GPU Profiling & Screenshot QA; Master Index & Visual Gallery). This is the 10-pack EXPANSION of the original 4-pack (Packs 1–3 reproduced verbatim; Packs 4–9 new; Pack 10 revised).

Fit here: Pack 4 (JankStats & FrameMetrics — FIRST in-app frame measurement coverage in ANY set; window-level, applies here), Pack 9 (gfxinfo/overdraw/JankStats apply here; Paparazzi does not — Flutter, use matchesGoldenFile), Pack 5 (graphicsLayer/RenderEffect — discipline only). Gap 1 is STILL OPEN: the book has no bitmap/EXIF content at all — no help for Vision B2 (ExifReader records TAG_ORIENTATION but rotates no pixels).

Corrections: the new 15-row decoder is NOT a superset of the 4-pack's 13-row decoder — 7 rows dropped (including the matc version-mismatch row); both decoders are kept in the notes (§10.7). Pack 4's version pin is stale — book prints metrics-performance:1.0.0-beta01; stable 1.0.0 released 8 Oct 2025. Pack 7's shared-element example has a real code bug as printed (itemId undefined — fixed to "card-$id" in the notes).

Working notes (tuned to this repo): `~/workspace/research_notes/android-gfx-master-handbook-notes.md` (757 → 1,697 lines) on Phoenix's side.

## Dart / Flutter Complete 10-Pack Masterbook

- `dart_flutter_complete_masterbook_1_qje5.pdf` — Dart / Flutter Complete 10-Pack Masterbook, all 10 packs, 29 pp (UI/Layouts/Screens; CustomPainter/Audio/GLSL; State/Isolates/Native; DevTools/Impeller/Profiling; Dart 3 Sealed/Patterns/Records; go_router & Adaptive Layouts; Offline Storage/Drift/Files; Pigeon/FFI/Heavy-Op Guards; Testing/Goldens/Flutter CI; Master Index & Visual Gallery). This is the 10-pack EXPANSION of the original 4-pack (Packs 1–3 reproduced verbatim — 6+4+4 pp, which is why this book is 29 pp instead of 21; Packs 4–9 new; Pack 10 revised). The 4-pack's 18-widget gallery and T1–T3 templates are NOT reprinted — retained in the notes §28, still valid.

Fit here: Pack 7 — the MCP-1/F2 fix shape (atomic .tmp + flush: true + rename(), §24a, + Pack 10 decoder row 11 — never overwrite the destination directly; apply to rename_core + local_rename_adapter.dart). Pack 4 (DevTools/Impeller/Profiling — first Flutter-side frame measurement in ANY set), Pack 9 (Testing/Goldens — integration_test/ already exists), Pack 2 (CustomPainter), Pack 3 (sealed states, Isolate.run, MethodChannel bridges), Pack 5 (Dart 3 sealed/patterns), Pack 6 light (probe screens are simple). Vision has a real Flutter app (app/pubspec.yaml, lib/, test/, integration_test/) + packages/rename_core.

Corrections: the book invents identifiers that look Tagger-shaped but aren't in any repo — verify every identifier against the repo before pasting. Pack 4 §2 snippet is broken as printed (dev.log('...') string literal breaks across two lines — Dart syntax error, corrected in the notes). Stale flags: --trace-skia is legacy (Perfetto is the current path); --enable-impeller is a no-op (Impeller is default); flutter drive is the legacy route (modern: flutter test integration_test).

Working notes (tuned to this repo): `~/workspace/research_notes/dart-flutter-master-handbook-notes.md` (357 → 1,134 lines) on Phoenix's side.

## OSS Licensing, Compliance & SBOM Governance Complete 10-Pack Masterbook

- `oss_licensing_compliance_sbom_complete_masterbook_0_zd9d.pdf` — OSS Licensing, Compliance & SBOM Governance Complete 10-Pack Masterbook, all 10 packs, 12 pp A4 (Pack 10 first, 3 pp, then Packs 1–9). Packs: 1 License Taxonomy; 2 Copyleft & Linking; 3 AI Model & Weight Terms; 4 Media, Fonts & Maps; 5 Android Attribution (AboutLibraries 15.3.0); 6 Polyglot Auditing; 7 SBOM Standards (CycloneDX 1.7, SPDX 3.0); 8 Dual-License & NOTICE; 9 CI License & SBOM Gates; 10 Gallery, Decoder & Index (4 blueprints, 22-row decoder, 4 agent prompts, 10 Golden Rules).

Fit here: MEDIUM — Vision has NO root LICENSE file (no LICENSE, no NOTICE, zero SPDX headers, zero AboutLibraries) — Pack 1's rule ("no license = All Rights Reserved") applies to Glenn's own code here. Pack 5's native .so blind spot is live: ML Kit / CameraX AARs carry forced pins for bundled .so files that are 16 KB-aligned (android/app/build.gradle.kts:161–175) — those pins are the manual JSON entries Pack 5 wants under config/licenses.

Corrections: C2 — Pack 9's CI gate as printed violates Glenn's SHA-pin decision (anchore/sbom-action@v0, trivy-action@master) AND is a fragment (starts at jobs:, no on:/name:/checkout) — do not copy verbatim; re-pin to SHAs per the Git book. C3 — scanners: "license" + severity HIGH,CRITICAL is suspect (license findings carry no severity). C4 — AboutLibraries 15.3.0 VERIFIED current (13 Oct 2026) but the book never states its floor: AGP 9 / Kotlin 2.4 / compileSdk 37. C13 — zero license/SBOM CI gates in ANY repo; Pack 9 is greenfield everywhere.

Decisions for Glenn: D2 root LICENSE for Vision (MIT? GPL? LicenseRef-Proprietary?); D3 Pack 9 gate adoption order + SHA re-pinning (token-blocked, draft-from-here); D8 AboutLibraries 15.3.0 adoption order + toolchain bumps.

Working notes (tuned to this repo): `~/workspace/research_notes/oss-licensing-compliance-sbom-master-handbook-notes.md` on Phoenix's side.

### v1.1 (5 Dec 2026) — Patched

- `oss_licensing_compliance_sbom_complete_masterbook_v1_1.pdf` — v1.1 Patched (12 pp A4). Exactly 4 change sites, all in Packs 6 and 9; Packs 1–5, 7, 8, 10 text-identical (all 22 decoder rows, 4 prompts, 10 Golden Rules unchanged). No new content beyond the corrections.
- C1 FIXED: Pack 6 now correctly says JUCE/Tracktion are GPLv3, not AGPLv3 (table + callout: "GPLv3 (not AGPLv3—no SaaS network-use trigger)").
- C2 PARTIALLY FIXED: Pack 9's CI workflow now has `on: [pull_request, push]` and all three actions as `@<40-char-commit-sha>` placeholders with "(never @v4/@v0/@master!)" warnings — but a placeholder is not a pin; real SHAs must be resolved, and `name:`, `permissions:`, step names are still missing. Still cannot be copied verbatim.
- C5 PARTIALLY FIXED: Pack 9's hard-block tier now reads "Fails PR (exempt own GPL-3.0 on GPLv3-by-design repos)" — but only as a parenthetical, no worked allowlist/waiver-entry shape, and Pack 10's decoder row + Golden Rule 9 still read as unconditional "block GPL-*".
- Still wrong: C3 (Trivy `severity: "HIGH,CRITICAL"` next to `scanners: "license"` retained verbatim), C17 (Pack 8 Free+Pro muddled wording), C18 ("CISA 2026" unsourced framing), C6/C19 (Pack 2 clean-room text unchanged — the Atlas #16 caution still needs attaching).
- Decisions: D11 (lens must resolve real 40-char SHAs + add `permissions:`/`name:` before the Pack 9 gate lands; never paste the placeholders), D12 (Tagger carve-out mechanism must be designed and reconciled with Pack 10's unconditional rows). Delta track, not a full re-audit.
