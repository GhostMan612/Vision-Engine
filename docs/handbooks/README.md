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
