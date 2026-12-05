# Handbooks (Dec 2026)

Reference sets handed over by Glenn, 4 Dec 2026. Keep in repo so any agent working the app can read the same source.

## Kotlin Android Master Handbook

- `kotlin_android_master_handbook_all_4_packs_15_rr9k.pdf` — master set, all 4 packs
- `kotlin_android_core_coroutines_flow_pack1_17_rlht.pdf` — Pack 1: core, coroutines, Flow
- `kotlin_android_architecture_room_hilt_work_pack2_19_app4.pdf` — Pack 2: architecture, Room, Hilt, WorkManager
- `kotlin_android_gradle_ndk_16kb_adb_pack3_14_1nsz.pdf` — Pack 3: Gradle, NDK, 16 KB, ADB
- `kotlin_android_visual_gallery_prompt_builder_pack4_18_e19h.pdf` — Pack 4: visual gallery, prompt builder

Working notes (tuned to this repo): `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` on Phoenix's side.

- `mcp_servers_agent_orchestration_complete_masterbook_8_vmad.pdf` — MCP Servers & Agent Orchestration Complete 10-Pack Masterbook, all 10 packs, 21 pp (MCP Architecture/JSON-RPC/Transports; Python FastMCP Servers; TypeScript MCP SDK; Tool Schema Design; Security/Sandboxing/Path Guards/Auth; Hybrid MCP + REST Bridges, DAW/Godot/Ollama; Multi-Agent Orchestration/State Machines/Handoffs; Context Management/RAG/Memory Hygiene; Testing/Debugging/Evaluating MCP Servers; Visual Gallery/Decoder/Index)

Fit here (lightest of the repos): Pack 5's path jail for the SAF renamer is the one clear gap; Pack 4 for renamer tool schemas. Caveat: Pack 2's FastMCP templates do not apply verbatim to Glenn's hand-rolled stdlib MCP servers (vault + overlay, protocol 2024-11-05).

## FFmpeg Master Handbook

- `ffmpeg_master_handbook_4_ai7q.pdf` — Media Processing & FFmpeg master set, all 4 packs (core pipeline/containers/codecs, audio/loudness/ID3/cover art, video filters/filter_complex/GPU/HLS, capstone)

Fit: Pack 3 §2 thumbnails + contact sheets; Pack 1 remux for renames that change containers. Note: FFmpeg does NOT fix bug B2 — no EXIF content in the handbook at all (grid thumbs never EXIF-corrected). NVENC is inert here (Latitude CPU-only) — h264_mediacodec is the on-device path.

Working notes (tuned to this repo): `~/workspace/research_notes/ffmpeg-master-handbook-notes.md` on Phoenix's side.
