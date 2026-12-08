# Media Processing, FFmpeg & yt-dlp Master Handbook — Cheat-Sheet Notes (all 10 packs)

**Source:** `~/workspace/user/files/media_ffmpeg_ytdlp_complete_masterbook_9_87ry.pdf`
**Absorbed:** 2026-12-05. Media Processing, FFmpeg & yt-dlp reference, 10 packs (21 pages total).
**Supersedes:** the 4-pack set absorbed 2026-12-04 (`ffmpeg_master_handbook_4_ai7q.pdf`,
notes were 505 lines). Packs 1–3 are unchanged; Packs 4–9 are new; Pack 10 is the
revised gallery/decoder/index (was Pack 4).
**How to use:** handbook content first, then a `→ Glenn` line where it touches his actual code.
"Call it by name" = the exact term/command to use in code and in prompts to coding agents.

**Date/version: NONE PRINTED.** No date, version, or edition anywhere in the PDF.
pdfinfo carries NO Title, Author, CreationDate, or ModDate at all (Producer `pypdf`
only) — even less metadata than the 4-pack, which at least had a metadata title and
Author `Gemini`. The printed title on page 1 is "Media Processing, FFmpeg & yt-dlp
Masterbook". The `9_87ry` in the filename looks like a batch code, not a version.
Treat all codec defaults, encoder names, and the single version pin in the book
(`media3-transformer:1.5.1`, Pack 9) as undated snapshots — verify `libsvtav1`,
`h264_mediacodec`, `ffmpeg_kit_extended_flutter`, and the Media3 pin before adopting
(see Flags). **No yt-dlp version pin exists anywhere in the book** — "pin recent
yt-dlp" (Pack 9 §3) is given with no number.

## Changelog — 10-pack vs. the 4-pack (read this first)

1. **Title change:** yt-dlp is promoted into the title — "Media Processing, FFmpeg &
   yt-dlp Masterbook". The 4-pack was FFmpeg-only; this is now a media-acquisition
   book too.
2. **Pack 4 NEW — yt-dlp Core & Format Selection:** `-F` inspection, `-f`/`-S`
   codec sorting, `--download-archive`, polite throttling.
3. **Pack 5 NEW — yt-dlp Audio, Playlists & Metadata:** `-x` audio extraction,
   `--embed-thumbnail`/`--convert-thumbnails jpg`, `--split-chapters`,
   `--parse-metadata`, `--no-playlist` trap, bounded playlist sync.
4. **Pack 6 NEW — yt-dlp Python API & Progress Hooks:** `yt_dlp.YoutubeDL` dicts,
   `extract_info(download=False)` probe, `progress_hooks`/`postprocessor_hooks`,
   SSRF guards, `asyncio.to_thread` rule.
5. **Pack 7 NEW — EXIF, ID3 & Metadata (Mutagen/ExifTool):** lossless cross-format
   tagging in Python, APIC type 3, EXIF GPS scrub, `ImageOps.exif_transpose`,
   MediaScannerConnection rescan. First EXIF-orientation content in any FFmpeg set.
6. **Pack 8 NEW — Subtitles, Whisper ASR & Waveforms:** `--write-subs` /
   `--write-auto-subs`, 16 kHz mono Whisper prep, soft `mov_text` vs. burn-in,
   `showwavespic` / `showspectrumpic` PNGs, contact sheets.
7. **Pack 9 NEW — Production Pipelines & Security:** path jail, atomic `os.replace`,
   `shell=False` worker, ffprobe validation, Media3 Transformer (pinned 1.5.1),
   16 KB ELF alignment, single heavy-op queue. The heavy-op guard is the Tagger
   audit M1 shape.
8. **Pack 10 REVISED (was Pack 4) — Master Index & Visual Gallery:** 4 blueprints
   reorganized (Music Archive & ID3 Tagger; Web/Mobile Video & HLS; Offline Whisper
   ASR & Captions; Hardened Worker & Media3), bug decoder 13 → 15 rows, Top 8 →
   Top 10 Golden Rules, 3 Muse prompts rewritten (they subsume the old Templates
   A–C).
9. **Packs 1–3 verified unchanged** section by section against the 4-pack notes —
   same recipes, same tables, same vocab. Nothing in Packs 1–3 was corrected.
10. **Loudnorm true-peak inconsistency (new, internal to the 10-pack):** Pack 2
    says `-1.5 dBTP` everywhere; Pack 10 Golden Rule 6, Prompt 1, and decoder row
    12 say `-1 dBTP`. The 4-pack was consistent at -1.5. Pick one and pin it; do
    not copy both into the same pipeline.
11. **Contact-sheet inconsistency (new, internal):** Pack 3 says `fps=1/10`
    (1 frame / 10 s, 4×3 tile); Pack 8 §4 says `fps=1/15`; Pack 8 §3 table says
    `fps=1/30,tile=4x4` (16-frame sheet). Three recipes, one book — pick the
    cadence per use case, don't treat any of them as canonical.
12. **Throttle inconsistency (new, internal):** Pack 4 says `--sleep-requests 1.5
    --sleep-interval 3`; Pack 9 §3 and decoder row 2 say `--sleep-interval 2`.
13. **Cookies: the book is generic, Glenn's implementation is more specific.**
    The book says "pass browser cookies" / "pass cookies file" in exactly two
    places and never names `--cookies`, `--cookies-from-browser`, or the Netscape
    `cookies.txt` format. The Tagger's IMPORT COOKIES.TXT (PR #14) already does
    the concrete thing the book only gestures at.
14. **Bot-wall coverage is shallow.** The book treats HTTP 403 / bot confirmation
    as "stale extractor or rate limit" (update yt-dlp, sleep, cookies). No PO
    token, no player clients, no age-restricted / sign-in discussion, no
    per-device/IP flagging — Glenn's observed failure mode (same video: bot wall
    on one device, 177 formats from the VM) is not described.
15. **SponsorBlock is promised by the index and never delivered:** Pack 10's index
    lists SponsorBlock under Pack 5; the Pack 5 body never mentions it.
16. **Pack 7 field table lists TYER / TDRC together for Year/Date** — TYER is
    ID3v2.3, TDRC is ID3v2.4. Don't write both into one file; v2.3 files use TYER.
17. **Pack 10 Prompt 3 names the Tagger audit M1 shape directly** (single-slot
    heavy-op lock with cancellation) and adds EXIF scrubbing + Media3 — the first
    time a handbook prompt has described the Tagger's own open audit item.

**Layout note:** Pack 10 is printed first in file order (pp. 1–3), then Packs 1–9
at 2 pp each. The ASCII wireframe diagrams (Pack 10 gallery cards A–D, Pack 1
Fig. 1 pipeline, Pack 2 Fig. 1 loudness chain, Pack 3 Fig. 1 filtergraph, Pack 4
Fig. 1 acquisition chain, Pack 5 Fig. 1 postprocessor chain, Pack 6 Fig. 1 service
flow, Pack 7 Fig. 1 metadata flow, Pack 8 Fig. 1 speech pipeline, Pack 9 Fig. 1
guardrail) come out scrambled in text extraction — boxes and arrows interleave.
All prose, tables, code blocks, and templates below were extracted cleanly; only
the diagram geometry is uncertain, and nothing in these notes depends on it.
Two code blocks wrap mid-command and were reconstructed from standard recipes,
flagged where uncertain: the Pack 3 §2 palette GIF chain
(`split[s0][s1];[s0]palettegen[p];[s1][p]paletteuse`) and the Pack 5 §2 `--ppa`
square-crop expression.

**Overlap boundary with the Local AI notes:** the Local AI notes
(`~/workspace/research_notes/local-ai-master-handbook-notes.md`) own whisper.cpp
itself (model fetch, runtime, GBNF). This handbook owns the **FFmpeg side of the
whisper pipeline only**: the 16 kHz mono PCM prep command
(`-vn -ac 1 -ar 16000 -c:a pcm_s16le`) that produces the WAV whisper.cpp expects,
plus the yt-dlp subtitle fetch that feeds it (Pack 8). Do not look for model or
runtime answers here, and do not look for transcode/tag answers in the Local AI
notes.

**Overlap boundary with the C++/JUCE notes:** the JUCE notes
(`~/workspace/research_notes/cpp-juce-master-handbook-notes.md`) own the Toxic
Creationz realtime audio engine (audio thread, DSP, JUCE 9). FFmpeg **complements**
it — file import/export, transcode, loudness mastering, tagging — and never
replaces the realtime engine. The Flat Curve DSP in the Tagger is also NOT FFmpeg:
it is the app's own DSP code. Do not confuse `loudnorm` (a mastering filter) with
Flat Curve (a per-app EQ curve).

**Overlap boundary with the Android Graphics notes:** none. That set owns
Filament/Lottie/Compose Canvas rendering; this set owns media files. The only
shared ground is the thumbnail pipeline (Pack 3 §2 keyframe thumbs feed the
viewer grids the Graphics notes render).

**Overlap boundary with the Performance Profiling notes:** the Perf notes
(`~/workspace/research_notes/performance-profiling-master-handbook-notes.md`) own
measurement (py-spy, Macrobenchmark, k6, CI gates). This handbook owns the media
operations being measured. Pack 6's `asyncio.to_thread` rule and Pack 9's worker
hardening are the operations; the Perf notes' Pack 6 (Python/FastAPI) and Pack 9
(Benchmarks/CI Gates) are how you prove they are fast enough. The Perf notes'
k6 warning (port 8787 is the vault's production REST port — test instance only)
applies to any load test of a Pack 6 backend.

**Overlap boundary with the MCP notes:** the MCP notes
(`~/workspace/research_notes/mcp-servers-agent-orchestration-master-handbook-notes.md`)
own the vault's MCP server shape (hand-rolled stdlib, protocol 2024-11-05, 20
tools). Pack 6's `quiet + no_warnings` rule exists precisely so a yt-dlp backend
doesn't corrupt MCP stdio — the two sets agree here. Pack 6 is the backend; the
MCP notes are the interface around it.

**Overlap boundary with the QA notes:** the QA notes
(`~/workspace/research_notes/qa-master-handbook-notes.md`) own the hermetic rule
(socketpair + mocked Ollama/TCS, tmp_path, REST smoke binds 18787 not production
8787). Pack 9's hardened worker (path jail, `.tmp` + `os.replace`, timeout) is
the shape a hermetic test wraps — test the worker, not the network.

---

## Pack 1 — FFmpeg Core Pipeline, Containers & Codecs (2 pp.) [UNCHANGED from 4-pack]

### 1.1 How FFmpeg processes media (transcode vs. stream copy)

Every job is Demux → Decode → Filter → Encode → Mux. `-c copy` skips
Decode/Filter/Encode entirely — use it whenever you only remux or cut on
keyframes. Any filter (`-vf` / `-af`) forces a full decode + re-encode.

```
input.mkv ── Demux ──▶ Decode (YUV + PCM) ──▶ Filter (-vf/-af) ──▶ Encode (libx264/aac) ──▶ Mux ──▶ output.mp4
              -c copy skips Decode/Filter/Encode completely: milliseconds, zero generation loss
```

**Call it by name:** `Demux / Mux` · `Stream Copy (-c copy)` · `CRF` (Constant Rate
Factor, lower = sharper; 18–23 for x264) · `moov Atom (+faststart)` · `Stream
Specifier` (`0:v:0`, `0:a:1`, optional `0:s?`) · `-tag:v hvc1` (Apple/QuickTime
FourCC tag so HEVC MP4s play on iOS/macOS)

→ **Glenn — the Tagger's `media_probe.dart` is this pack's "inspect first" rule
in code:** ffprobe before any transcode decision. The Tagger's grabber already
probes YouTube formats; the same discipline applies to local files — probe, then
decide remux vs. transcode, never guess from the extension.

### 1.2 Inspect first (ffprobe) & core remux / transcode recipes

```bash
# 1. Inspect container, codecs, pixel format, sample rate & tags as JSON
ffprobe -v error -show_format -show_streams -of json input.mkv

# 2. Lossless container swap (MKV -> MP4), zero re-encoding
ffmpeg -i input.mkv -c copy -movflags +faststart output.mp4

# 3. Universal Web/Android H.264 + AAC transcode (CRF 18=high, 23=default)
ffmpeg -i raw.mov -c:v libx264 -crf 20 -preset medium -pix_fmt yuv420p \
       -c:a aac -b:a 192k -movflags +faststart out.mp4
```

Containers are envelopes (`.mp4`, `.mkv`, `.webm`, `.wav`); codecs live inside
them (H.264, HEVC, AV1, AAC, Opus, FLAC). One container can hold multiple codecs.

**Flag position matters:** flags before `-i` apply to the input (fast keyframe
seek `-ss 00:01:00 -i in.mp4`); flags after `-i` apply to the output (`-c:v`,
`-crf`, `-t 30`).

→ **Glenn — Tagger `lib/core/media_probe.dart` should emit exactly the Pack 1
§2 command:** `ffprobe -v error -show_format -show_streams -of json`. If the
probe wrapper returns anything else (plain text, `-show_entries` subsets), the
downstream "is it already H.264 yuv420p + AAC?" decision in Template A cannot be
made reliably.

### 1.3 Essential codecs, containers & quality settings

| Target use case | Codec & container | Battle-tested output flags |
|---|---|---|
| Universal Web / Mobile | H.264 + AAC (`.mp4`) | `-c:v libx264 -crf 20 -pix_fmt yuv420p -c:a aac -b:a 192k` |
| 4K Archive / Compact | HEVC + AAC (`.mp4`) | `-c:v libx265 -crf 24 -tag:v hvc1 -c:a aac -b:a 192k` |
| Open Web / Smallest | AV1 + Opus (`.webm`) | `-c:v libsvtav1 -crf 30 -preset 6 -c:a libopus -b:a 128k` |
| Lossless Audio Master | FLAC / PCM (`.flac` / `.wav`) | `-vn -c:a flac -compression_level 8` (or `pcm_s24le`) |
| Instant Remux / Cut | Stream Copy (any) | `-c copy -map 0` (keeps all video, audio & subtitle tracks) |

→ **Glenn — the AV1 row is UNVERIFIED for his stack:** `libsvtav1` is not in
stock FFmpegKit builds in most distributions. Before any Tagger or vault work
promises AV1 output, check whether `ffmpeg_kit_extended_flutter` (the package
`lib/core/ffmpeg_executor.dart` imports) actually ships SVT-AV1. H.264 + AAC is
the safe default everywhere; HEVC is the archive pick. Do not write AV1 into a
plan until the encoder is confirmed present. (The 10-pack doubles down on this
in the other direction: decoder row 6 tells you to force H.264 when yt-dlp's
default selector hands you WebM/AV1 — same conclusion, from the acquisition side.)

### 1.4 Stream mapping (-map) & automation-safe scripting

```bash
# Pick video 0, 2nd audio track (index 1), optional subtitles (?), keep metadata
ffmpeg -y -nostdin -hide_banner -loglevel warning \
  -i movie.mkv \
  -map 0:v:0 -map 0:a:1 -map 0:s? \
  -map_metadata 0 -c:v copy -c:a aac -b:a 192k -c:s mov_text out.mp4

# Strip audio (-an) or strip video (-vn) completely
ffmpeg -i clip.mp4 -an -c:v copy muted.mp4
ffmpeg -i clip.mp4 -vn -c:a copy audio_only.m4a
```

**The yuv420p + faststart + nostdin rule:** always pass `-pix_fmt yuv420p` for
H.264 so Safari, QuickTime, and Android hardware decoders don't show a black
screen. Add `-movflags +faststart` to move the MP4 moov atom to the front for
instant playback. In Python/shell loops, always include `-nostdin` so FFmpeg
never hangs waiting on keyboard input.

→ **Glenn — this is the same discipline as Tagger PR #96, from the other
side:** #96 removed the executable token from the FFmpegKit postprocessor argv.
The handbook's rule is the general form — never pass shell-shaped input to
FFmpeg, always `-nostdin -hide_banner`, always an argv array, never
`shell=True`. `lib/core/ffmpeg_executor.dart` already runs a queued executor
with a `beforeExecuteHook` and cancel support; the handbook's Template A (Pack 10
§3, Prompt 1) is the Python mirror of that same executor shape. Any new FFmpeg
call site in the Tagger should go through `FFmpegExecutor`, never a raw session.

---

## Pack 2 — Audio Processing, Loudness, ID3 Tags & Cover Art (2 pp.) [UNCHANGED from 4-pack]

### 2.1 Audio filterchain (-af) & loudness pipeline

Comma-separated filters inside `-af "..."` execute strictly left-to-right on
decoded PCM. Put cleanup (`highpass`, `silenceremove`) **before** loudness
normalization (`loudnorm`) so rumble or dead air never skews the target LUFS.

```
Source (.wav/.flac/.m4a) ──▶ Clean & Trim (highpass=f=80, silenceremove)
  ──▶ Loudness (loudnorm, -14 LUFS) ──▶ Encode & Tag (FLAC / MP3 V0, ID3v2.3 + Cover)
```

Targets: **-14 LUFS** for Spotify/YouTube music, **-16 LUFS** for stereo
podcasts, **16 kHz mono PCM** for Whisper ASR.

**Call it by name:** `LUFS (EBU R128)` · `True Peak (dBTP)` (-1.0 to -1.5 dBTP
avoids AAC/MP3 clip) · `attached_pic` · `-id3v2_version 3` · `pcm_s16le (16kHz
Mono)` · `-q:a 0 (LAME V0)` (highest-quality VBR MP3, transparent to human ears)

→ **Glenn — loudnorm is NOT the Tagger's Flat Curve:** Flat Curve is the
Tagger's own DSP (audit M2: silent no-op in 2 of 3 paths — a real bug, still
open). `loudnorm` is a mastering filter for exported files. If anyone proposes
"fix M2 with loudnorm", that is a category error — M2 needs the DSP commit path
fixed, loudnorm only normalizes finished masters for the library.

### 2.2 Loudness normalization, Whisper prep & MP3 V0 export

```bash
# 1. Streaming-ready EBU R128 loudness (-14 LUFS, -1.5 dBTP true peak)
ffmpeg -i raw.wav -af "loudnorm=I=-14:TP=-1.5:LRA=11" -ar 48000 -c:a flac master.flac

# 2. Whisper / on-device ASR speech prep (16 kHz, mono, signed 16-bit PCM)
ffmpeg -i voice_note.m4a -vn -ac 1 -ar 16000 -c:a pcm_s16le whisper_in.wav

# 3. Transparent VBR MP3 (LAME V0 ~245 kbps) with universal ID3v2.3 tags
ffmpeg -i master.flac -c:a libmp3lame -q:a 0 -id3v2_version 3 out.mp3
```

**1-pass vs. 2-pass loudnorm:** 1-pass uses dynamic compression (great for
speech/batch). For music mastering, run Pass 1 with `print_format=json` to
measure `measured_I`/`TP`/`LRA`/`thresh`, then Pass 2 with `linear=true` for
zero pumping. (Note: the commands above show the 1-pass form only; the 2-pass
recipe is prose in the handbook, not a printed command — reconstruct from the
`loudnorm` docs before pasting. Pack 10's Prompt 1 now names the 2-pass form
explicitly — "-14 LUFS / -1 dBTP" — but note the TP discrepancy: Pack 2 says
-1.5, Pack 10 says -1. See changelog item 10.)

**ID3v2.3 vs. ID3v2.4:** FFmpeg defaults to ID3v2.4 on MP3s, which older
Windows Explorer builds and car head units ignore. Always pass
`-id3v2_version 3` so artwork and track metadata show up everywhere.

→ **Glenn — the Whisper prep command is the Tagger's B1 seam:** the Tagger's
`lib/core/speech_to_text.dart` + Whisper path needs exactly this input shape
(16 kHz, mono, `pcm_s16le`). B1 is install-gated/fail-closed out of the box
(141 MB model must be fetched, only triggerable from Workbench transcribe) —
the FFmpeg prep side is the cheap half; the model-fetch side is still the open
decision. Do not let anyone claim "Whisper works" on the strength of the prep
command alone.

→ **Glenn — Sentinel naming policy meets ID3v2.3 here:** the locked policy
(`TT - Album Artist · Song Title with featured artists.ext`, feat at end of
TITLE and ARTIST as `ft. Yara & Zed`, ALBUM_ARTIST main artist only) is about
filenames and tags. The Pack 2 §4 command is how those tags get written without
re-encoding the audio — `-map 0:a -map 1:v -c copy -id3v2_version 3
-disposition:v:0 attached_pic`. A tagger that re-encodes to write a tag is
degrading the file to label it. (Pack 7 now gives the same operation in Python
via mutagen — same values, no FFmpeg call at all. Prefer mutagen for
tag-only writes; FFmpeg for tag + transcode in one pass.)

### 2.3 Everyday audio filters (-af) & processing recipes

| Audio goal | FFmpeg filter / flags | What it does |
|---|---|---|
| Voice Cleanup | `-af "highpass=f=80,dynaudnorm"` | Cuts sub-80Hz mic rumble, evens out quiet/loud speech |
| Trim Dead Air | `-af "silenceremove=1:0:-50dB"` | Removes leading silence below -50 dB automatically |
| Smooth Fade | `-af "afade=t=in:d=1.5,afade=t=out:st=58:d=2"` | 1.5s fade-in, 2s fade-out starting at 58s |
| Gain / Volume | `-af "volume=+3dB"` | Adjusts gain in dB (use `alimiter` after to prevent clip) |
| Stereo Split | `channelsplit=channel_layout=stereo[L][R]` | Splits stereo track into two independent mono L/R stems |

→ **Glenn — Voice Cleanup is the cheap version of what the Tagger's voice
loop needs:** `highpass=f=80,dynaudnorm` before Whisper input is a one-line
upgrade to the B1 transcription path when it lands. `silenceremove` before
`loudnorm` is the same ordering rule as §2.1 — cleanup first, measure second.

### 2.4 Lossless ID3 metadata & cover art embedding

```bash
# 1. Embed JPEG cover art + ID3v2.3 tags WITHOUT re-encoding the MP3 audio!
ffmpeg -i song.mp3 -i cover.jpg \
  -map 0:a -map 1:v -c copy -id3v2_version 3 \
  -disposition:v:0 attached_pic \
  -metadata:s:v title="Album cover" -metadata:s:v comment="Cover (front)" \
  -metadata artist="Artist" -metadata album="Album" -metadata title="Track" \
  tagged.mp3

# 2. Extract embedded cover art back out to an image file
ffmpeg -i tagged.mp3 -an -c:v copy extracted_cover.jpg
```

**Cover Art Trap — always set `-disposition:v:0 attached_pic`:** without it,
many players treat embedded artwork as a broken 1-frame video stream. Always
pair `-map 0:a -map 1:v -c copy` so FFmpeg never re-encodes the audio, and
verify embedded tags with `ffprobe -show_entries format_tags`.

→ **Glenn — this is the Tagger's Slice-4/5 territory:** the Sentinel policy
already defines what the tags must say; this pack defines how to write them
without touching the audio. The `attached_pic` disposition is the exact flag
the Tagger's metadata writer must set — if the Tagger ever writes cover art
without it, car stereos and Windows will show a broken video stream instead of
art. Worth a test: embed, then `ffprobe -show_entries format_tags` + a
disposition check on the video stream.

---

## Pack 3 — Video Filters, filter_complex, GPU Accel & HLS (2 pp.) [UNCHANGED from 4-pack]

### 3.1 How filter_complex wires multi-input video graphs

Use simple `-vf` for a single video stream; switch to `-filter_complex`
whenever you combine 2+ inputs (watermarks, picture-in-picture, split-screen,
palettegen GIFs). Semicolons (`;`) separate chains; brackets (`[v0]`) label
links. Named pads like `[outv]` connect filter outputs straight into
`-map "[outv]"` while passing audio through untouched.

**Call it by name:** `filter_complex` · `Pad Labels ([0:v], [v])` ·
`palettegen / paletteuse` · `GOP (-g 48)` (keyframe interval, e.g. 2s at 24fps)
· `Concat Demuxer` (`-f concat -safe 0 -c copy`) · `NVENC (-cq)` (NVIDIA GPU
hardware encoder, constant-quality `-cq` mode, NOT `-crf`)

→ **Glenn — NVENC is inert for him:** no NVIDIA GPU on the Latitude 5400
(CPU-only) or the Moto G. The on-device hardware path is `h264_mediacodec`
(Android) / `h264_videotoolbox` (macOS). Any plan that quotes NVENC speedups
for his machines is quoting someone else's hardware. CPU `libx264` is the real
baseline; MediaCodec is the mobile acceleration.

### 3.2 Fast thumbnails, aspect-safe scaling & crisp GIFs

```bash
# 1. Instant keyframe thumbnail at 00:00:15 (-q:v 2 = sharp JPEG)
ffmpeg -ss 00:00:15 -i video.mp4 -frames:v 1 -q:v 2 thumb.jpg

# 2. Aspect-safe 720p scale (-2 rounds height to an even number for H.264!)
ffmpeg -i 4k.mp4 -vf "scale=1280:-2" -c:v libx264 -crf 21 -c:a copy 720p.mp4

# 3. Sharp 256-color palette GIF (avoids muddy default dithering)
ffmpeg -ss 5 -t 4 -i clip.mp4 \
  -vf "fps=15,scale=640:-1:flags=lanczos,split[s0][s1];[s0]palettegen[p];[s1][p]paletteuse" \
  preview.gif
```

**Why `scale=1280:-2` beats `-1`:** H.264 with `yuv420p` strictly requires even
width and height. `-1` can compute an odd pixel count and crash the encoder;
`-2` guarantees an even dimension automatically.

**Fast seek vs. frame-accurate seek:** put `-ss` before `-i` for instant
keyframe seeking. Put `-ss` after `-i` only when exact frame accuracy during
re-encoding is needed (or combine coarse pre-seek + fine post-seek).

→ **Glenn — Vision Engine, this is the thumbnail pipeline:** the keyframe
thumbnail command (`-ss` before `-i`, `-frames:v 1`, `-q:v 2`) is the fast
path for the viewer/grid. Two things it does NOT do: it does not fix bug B2
(grid thumbs never EXIF-corrected — FFmpeg has no EXIF-orientation handling in
this pack at all; orientation is an EXIF/metadata concern, handled by
`ExifReader.kt` / `ExifOps.kt`, not by the transcode), and the `scale=640:-1`
in the GIF recipe is fine for GIFs (no even-dimension requirement) but would
crash an H.264 encode — keep `-1` in the GIF path and `-2` in every video
encode path, and never let one copy-paste into the other. (Pack 7 now adds the
Python-side EXIF answer — Pillow `exif_transpose` — but that is still not the
Kotlin fix B2 needs. See Pack 7.)

→ **Glenn — vault asset previews:** the contact-sheet filter
(`fps=1/10,scale=320:-1,tile=4x3`, Pack 3 §3) is a 4×3 storyboard grid — one
frame every 10 seconds. That is the cheap preview generator for vault video
assets: a contact sheet per asset instead of a full scrub UI. (Pack 8 §4 now
gives the same recipe at `fps=1/15` and Pack 8 §3 at `fps=1/30,tile=4x4` —
three cadences in one book; pick per use case, see changelog item 11.)

### 3.3 Essential video filters & hardware encoders

| Video task | Filter / hardware encoder | Notes & gotchas |
|---|---|---|
| Crop & Scale | `-vf "crop=1080:1080,scale=720:-2"` | Centers a square crop before downscaling cleanly |
| Side-by-Side | `-filter_complex "[0:v][1:v]hstack"` | Inputs must share height (use `vstack` for top/bottom) |
| NVIDIA GPU | `-c:v h264_nvenc -cq 22 -preset p5` | 5–10× faster than CPU x264; uses `-cq` instead of `-crf` |
| Apple / Android HW | `h264_videotoolbox` / `h264_mediacodec` | Zero-CPU-heat mobile & macOS hardware encoding |
| Contact Sheet | `-vf "fps=1/10,scale=320:-1,tile=4x3"` | 4×3 storyboard grid (1 frame every 10s) |

### 3.4 Watermark overlay, concat & HLS streaming packager

```bash
# 1. Bottom-right PNG watermark while copying original audio
ffmpeg -i main.mp4 -i logo.png \
  -filter_complex "[0:v][1:v]overlay=W-w-24:H-h-24[v]" \
  -map "[v]" -map 0:a -c:v libx264 -crf 20 -pix_fmt yuv420p -c:a copy branded.mp4

# 2. Instant lossless join of matching clips (clips.txt: "file 'a.mp4'\nfile 'b.mp4'")
ffmpeg -f concat -safe 0 -i clips.txt -c copy joined.mp4

# 3. Package VOD HLS (.m3u8 + 4-second .ts chunks with aligned keyframes)
ffmpeg -i in.mp4 -c:v libx264 -g 48 -sc_threshold 0 -c:a aac \
  -hls_time 4 -hls_playlist_type vod stream.m3u8
```

**Concat Rule — match codecs, resolution & timebase first!** `-f concat -safe 0
-i clips.txt -c copy` joins in milliseconds only when all clips share the exact
same codec, resolution, frame rate, and audio sample rate. If clips differ, use
`-filter_complex "[0:v][0:a][1:v][1:a]concat=n=2:v=1:a=1[v][a]"` to re-encode
without A/V sync drift.

→ **Glenn — Tagger video downloads:** the concat rule is the one that bites
YouTube downloads — grabbed segments that differ in codec or sample rate will
lose A/V sync under `-c copy` concat. The handbook's fix (re-encode concat via
`filter_complex`) is the correct fallback when segments don't match, and it is
exactly the kind of thing `media_probe.dart` should decide: probe all segments
first, concat-copy only if they match, re-encode concat otherwise.

→ **Glenn — HLS is a vault/TCS shape, not a Tagger shape:** `-g 48` (2s GOP
at 24fps) + `-sc_threshold 0` (no scene-cut keyframes) + `-hls_time 4` is the
VOD packaging recipe. It matters for the vault if assets are ever streamed, and
for the TCS Web Companion if it previews video. It does not matter for the
Tagger's local files.

---

## Pack 4 — yt-dlp Core Acquisition, Formats & Safe Archiving (2 pp.) [NEW]

### 4.1 How yt-dlp + FFmpeg work together

Modern sites serve high-res video and audio as separate streams. yt-dlp downloads
the best matching video + audio tracks, then hands them to FFmpeg to mux losslessly
into one container. **Without FFmpeg on PATH, yt-dlp cannot merge 1080p/4K
video+audio streams** — you get separate files instead (decoder row 1).

```
Extract (yt-dlp -F URL) → Select (-f bv*+ba / -S) → FFmpeg Mux (--merge-output-format, zero re-encode) → Archive (archive.txt + JSON)
```

**Call it by name:** `bv* + ba / b` (best video + best audio, else best combined)
· `Format Sort (-S)` (priority ordering for resolution/codec/container without hard
failure) · `Download Archive` (flat ID ledger preventing duplicate downloads) ·
`Output Template (-o)` (Python-format path string, `%(uploader)s`, `%(id)s`) ·
`--restrict-filenames` (ASCII-safe filenames) · `Info JSON Sidecar` (full metadata
dump for offline cataloging & ETL)

→ **Glenn — this pack is the Tagger's grabber in CLI form:** the Tagger's grabber
(`android/app/src/main/python/sovereign_yt/bridge.py`) does in Python what this
pack does on the command line. The "sort, don't guess" rule (Pack 10 Golden Rule
4) is the same lesson as PR #90's format fix — PR #90 made the format parser
resilient across the wider response instead of trusting brittle format IDs. Any
new grabber work should be checked against this pack's `-S` guidance before it is
checked against a hardcoded format list.

### 4.2 Everyday yt-dlp format selection & safe archiving

```bash
# 1. Inspect available formats & codecs BEFORE downloading
yt-dlp -F "https://example.com/watch?v=ID"

# 2. Best <=1080p H.264 + AAC MP4 (plays everywhere on Android/iOS/Web!)
yt-dlp -f "bv*[height<=1080]+ba/b" -S "vcodec:h264,acodec:aac,ext:mp4" \
  --merge-output-format mp4 --restrict-filenames \
  -o "%(uploader)s/%(upload_date>%Y-%m-%d)s_%(title)s [%(id)s].%(ext)s" \
  --download-archive archive.txt "URL"
```

**Format Selector (-f) vs. Format Sort (-S):** use `-f` for hard filters (e.g.
`height<=1080`). Use `-S` to rank preferences cleanly (e.g.
`res:1080,vcodec:h264,ext:mp4`) without failing when an exact codec is missing.

**Preventing rate-limits & broken filenames:** always pass
`--restrict-filenames` (ASCII-safe, no spaces/emoji) and `--sleep-requests 1.5
--sleep-interval 3` on batch archives so servers don't HTTP 429 throttle you.
(Note: Pack 9 §3 and decoder row 2 say `--sleep-interval 2` instead — the book
disagrees with itself on the throttle value. See changelog item 12.)

→ **Glenn — the `-S` selector is the fix for decoder row 6:** yt-dlp's default
selector picks highest bitrate regardless of codec, so you get WebM/AV1 when you
wanted MP4. `-S "vcodec:h264,ext:mp4:m4a" --merge-output-format mp4` forces the
H.264 path. This is the same AV1-avoidance as Pack 1 §1.3 (libsvtav1 unverified
in FFmpegKit) — two packs, one conclusion: H.264 + AAC is the safe default until
an encoder is confirmed present.

### 4.3 Essential yt-dlp CLI flags cheat table

| yt-dlp flag | What it does |
|---|---|
| `-f "bv*+ba/b"` | Best video + best audio merged, falling back to best single combined file |
| `--download-archive file.txt` | Records downloaded IDs; skips already-archived items automatically |
| `--write-info-json` | Saves full metadata (title, uploader, chapters, tags) alongside media |
| `--restrict-filenames` | Strips spaces, quotes, and special chars — safe for Android/Windows/CI |
| `--retries 10 --fragment-retries 10` | Survives flaky Wi-Fi drops during multi-fragment HLS/DASH pulls |

### 4.4 Dry-run metadata preview & persistent yt-dlp.conf

```bash
# Preview exact resolved filename & metadata as JSON without downloading bytes:
yt-dlp --skip-download --dump-single-json "URL" | jq '{id, title, duration, ext}'

# Save defaults in ~/.config/yt-dlp/config (or %APPDATA%/yt-dlp/config.txt):
--restrict-filenames
--embed-metadata
--download-archive ~/media/archive.txt
```

**Archiving Rule — always include `[%(id)s]` & `--download-archive`:** titles
change over time; media IDs do not. Including `[%(id)s]` in your output template
and logging IDs to `--download-archive` makes repeat sync jobs 100% idempotent.

→ **Glenn — the dry-run probe is the grabber's pre-flight check:** `--skip-download
--dump-single-json` is the CLI twin of Pack 6's `extract_info(download=False)`
probe. The Tagger's grabber should resolve the filename and duration before it
downloads a byte — same rule, two surfaces. The info-JSON sidecar is also the
offline cataloging source: title, uploader, chapters, tags, all structured, no
scraping.

---

## Pack 5 — yt-dlp Audio Extraction, Playlists, Chapters & Tags (2 pp.) [NEW]

### 5.1 yt-dlp audio + metadata postprocessor chain

After downloading the best audio stream (`ba`), yt-dlp runs a chain of FFmpeg
Postprocessors to convert/remux audio, crop square cover art, write ID3v2.3/Vorbis
tags, and optionally split chapters.

```
Best Audio (-x -f ba) → Transcode (mp3/opus/flac, quality 0) → Art & Tags (--embed-thumbnail, --embed-metadata) → Chapters (--split-chapters)
```

**Call it by name:** `Postprocessor (PP)` (step run after download: audio extract,
thumbnail embed, metadata write) · `--ppa` (pass custom FFmpeg args to a named
postprocessor) · `Chapter Splitting` (one long file → per-chapter tracks via
`--split-chapters`) · `Lossless Audio Extract` (`-x --audio-format best`, no double
lossy compression) · `--parse-metadata` (regex-map title/description into clean
artist/album tags) · `--ignore-errors` (continue a playlist even if one video is
private/deleted)

→ **Glenn — use `--audio-format best` or `opus` to avoid lossy re-encoding when
the source is already Opus/AAC.** Re-encoding an Opus source to MP3 is a
generation loss for no reason. This is the audio twin of Pack 1's `-c copy`
rule: don't transcode what you don't have to.

### 5.2 Tagged music/podcast extraction & chapter splitting

```bash
# 1. Extract best audio -> MP3 V0 with embedded cover art + clean ID3 metadata
yt-dlp -x --audio-format mp3 --audio-quality 0 \
  --embed-thumbnail --convert-thumbnails jpg \
  --embed-metadata --parse-metadata "title:%(artist)s - %(track)s" \
  --no-playlist -o "%(title)s.%(ext)s" "URL"

# 2. Split a long mix/lecture into individual audio files by embedded chapters
yt-dlp -x --audio-format flac --split-chapters \
  -o "chapter:%(section_number)02d - %(section_title)s.%(ext)s" "URL"
```

**Always pass `--no-playlist` for single URLs!** URLs copied from a playlist
include `&list=...`, causing yt-dlp to download 200 videos by accident. Pass
`--no-playlist` for single items and `--yes-playlist` only when intended.

**Square cover art via FFmpeg postprocessor args:** thumbnail images are often
16:9 widescreen. Pass `--ppa "EmbedThumbnail+ffmpeg_o:-c:v mjpeg -vf
crop='if(gt(ih,iw),iw,ih)':'if(gt(iw,ih),ih,iw)'"` to auto-crop square 1:1 album
art. (Reconstructed from a wrapped code block — verify the quoting before pasting
into a script.)

→ **Glenn — the `--parse-metadata` line is the Sentinel policy's front door:**
`--parse-metadata "title:%(artist)s - %(track)s"` is how a grabbed title becomes
clean artist/track tags. The locked Sentinel policy (`ft. Yara & Zed` at the end
of TITLE and ARTIST, ALBUM_ARTIST main artist only) is the rule for what those
values must look like after parsing — the parse step produces raw values, the
policy normalizes them. A grabber that writes parsed tags without the policy
normalization step will produce filenames the Sentinel scanner then flags.

### 5.3 Audio, playlist & metadata flags reference

| yt-dlp flag | What it does |
|---|---|
| `-x --audio-format opus` | Extracts audio; keeps native Opus losslessly when available |
| `--embed-thumbnail --convert-thumbnails jpg` | Converts WebP thumbnails to JPEG so MP3/Android players show art |
| `--playlist-items 1-10` | Downloads only a bounded slice of a large playlist |
| `--parse-metadata "..."` | Regex-parses title/description into clean artist/album tags |
| `--embed-chapters` | Embeds chapter markers directly inside MP4/MKV/M4A containers |

### 5.4 Safe playlist sync with bounded range & error resilience

```bash
# Sync latest 20 items from a channel/playlist without stopping on 1 deleted video
yt-dlp --yes-playlist --playlist-end 20 --ignore-errors \
  --download-archive playlist_archive.txt \
  -x --audio-format m4a --embed-metadata --embed-thumbnail \
  -o "%(playlist_title)s/%(playlist_index)03d - %(title)s.%(ext)s" "PLAYLIST_URL"
```

**WebP Thumbnail Trap — always add `--convert-thumbnails jpg`!** Many platforms
serve thumbnails as `.webp`, which ID3v2.3 MP3 tags and older Android media
scanners cannot render. Adding `--convert-thumbnails jpg` guarantees crisp
embedded album art everywhere.

→ **Glenn — the bounded-sync recipe is the Tagger's bulk-grab shape:**
`--yes-playlist --playlist-end 20 --ignore-errors --download-archive` is
idempotent, bounded, and resilient to one deleted video killing the run. If the
Tagger ever adds a playlist/channel sync, this is the flag set — and the
`--download-archive` ledger is what makes a second sync a no-op instead of a
re-download. (The index promises SponsorBlock content for this pack; the body
never mentions it — see changelog item 15. Do not plan a SponsorBlock feature
off this book.)

---

## Pack 6 — yt-dlp Python API, Progress Hooks & Backends (2 pp.) [NEW]

### 6.1 Embedding yt_dlp.YoutubeDL inside a Python service

Never shell out to yt-dlp with string interpolation when you're already in
Python. Use `yt_dlp.YoutubeDL(opts)` inside `asyncio.to_thread()` with typed
progress hooks and strict URL/path validation.

```
Validate URL (https:// allowlist, block file:// / SSRF) → Probe Info (extract_info(False), duration/size) → Download (to_thread(ydl)) → Emit Result (final path + tags, SSE / job status)
```

**Call it by name:** `YoutubeDL(opts)` (official Python context manager exposing
every CLI feature as a dict) · `extract_info(download=False)` (metadata-only probe
for validating duration, title & formats) · `progress_hooks` (callback list firing
per chunk with downloaded/total bytes and ETA) · `postprocessor_hooks` (callback
firing after FFmpeg conversion with the final output path) · `max_filesize` (hard
byte-size guard protecting disk on unattended servers) · `quiet + no_warnings`
(silences stdout prints so MCP stdio servers stay uncorrupted)

→ **Glenn — this is the vault's MCP-tool shape and the Tagger's bridge shape in
one pack:** the vault's `tools/audio_studio_mcp_server.py` (hand-rolled stdlib,
20 tools) and the Tagger's `sovereign_yt/bridge.py` both embed yt-dlp in Python
rather than shelling out. The `quiet + no_warnings` rule is load-bearing for the
vault: any stdout print corrupts MCP stdio. The same rule applies to any Python
service that wraps yt-dlp behind an API.

### 6.2 Production Python yt_dlp wrapper with progress hooks

```python
import yt_dlp

def download_audio(url: str, out_dir: str, on_pct) -> dict:
    final_path = {"file": None}
    def on_progress(d):
        if d["status"] == "downloading" and d.get("total_bytes"):
            on_pct(round(d["downloaded_bytes"] / d["total_bytes"] * 100, 1))
    def on_post(d):
        if d["status"] == "finished":
            final_path["file"] = d["info_dict"].get("filepath")

    opts = {
      "format": "ba/b", "noplaylist": True, "restrictfilenames": True,
      "outtmpl": f"{out_dir}/%(id)s.%(ext)s", "quiet": True, "no_warnings": True,
      "progress_hooks": [on_progress], "postprocessor_hooks": [on_post],
      "postprocessors": [{"key": "FFmpegExtractAudio", "preferredcodec": "mp3",
  "preferredquality": "0"}],
    }
    with yt_dlp.YoutubeDL(opts) as ydl:
      info = ydl.extract_info(url, download=True)
    return {"id": info["id"], "title": info["title"], "path": final_path["file"]}
```

**Prevent SSRF & local file reads in backends:** validate that incoming URLs
strictly start with `https://` and pass `allowed_extractors`, or reject
local/private IPs so a backend service cannot be tricked into probing internal
LAN endpoints.

**Capture the TRUE final path via postprocessor_hooks:** after FFmpegExtractAudio
converts `.webm` → `.mp3`, the filename changes! Reading
`d["info_dict"]["filepath"]` inside `postprocessor_hooks` always returns the real
post-processed file.

→ **Glenn — the postprocessor-hook path rule is a real bug class:** any code
that reads the download path from the pre-conversion info dict will point at a
file that no longer exists (`.webm`) after the extract runs. If the Tagger's
bridge or the vault's MCP tools ever report "file not found" on a successful
grab, check this first — the path was read from the wrong hook.

### 6.3 Key YoutubeDL option keys reference

| YoutubeDL option key | Python type | Purpose |
|---|---|---|
| `outtmpl` | str | Output path template (always anchor inside a jailed dir) |
| `progress_hooks` | list[fn] | Receives byte counts, ETA & speed for UI/SSE progress bars |
| `postprocessor_hooks` | list[fn] | Fires after FFmpeg merge/extract with final filepath |
| `max_filesize` | int | Aborts download if stream exceeds byte cap (e.g. 200 MB) |
| `socket_timeout` | int | Prevents stalled TCP connections from hanging workers |

### 6.4 Fast probe before download (size & duration guard)

```python
def probe_url(url: str, max_seconds: int = 3600) -> dict:
    if not url.startswith(("https://", "http://")):
        raise ValueError("Only http(s) URLs allowed")
    with yt_dlp.YoutubeDL({"quiet": True, "noplaylist": True, "socket_timeout": 15}) as ydl:
      info = ydl.extract_info(url, download=False)
    if (info.get("duration") or 0) > max_seconds:
        raise ValueError(f"Duration exceeds {max_seconds}s limit")
    return {"id": info["id"], "title": info["title"], "duration": info.get("duration")}
```

**Async FastAPI rule — never call `ydl.extract_info()` directly on the event
loop:** yt_dlp is synchronous blocking I/O. Always run it inside `await
asyncio.to_thread(download_audio, ...)` or a background job queue, and push
`on_pct` updates over SSE/WebSocket.

→ **Glenn — the `asyncio.to_thread` rule is the vault's Pack 6 rule from the
Perf notes, stated from the media side:** sync FFmpeg/GGUF in a FastAPI route
freezes the hub. yt-dlp is the same class of blocking call. Any vault MCP tool
or FastAPI endpoint that wraps yt-dlp must go through `to_thread` or a job
queue — never on the event loop, never on the UI thread on Android either
(Pack 9 §4 makes the same point for Flutter).

---

## Pack 7 — EXIF, ID3, Vorbis & Media Metadata (Mutagen/ExifTool) (2 pp.) [NEW]

### 7.1 Metadata containers across audio & photo formats

Every media format stores tags differently: MP3 uses ID3v2.3 frames (`TIT2`,
`APIC`), FLAC/Opus use Vorbis Comments, MP4/M4A uses atoms (`©nam`, `covr`), and
JPEG/HEIC use EXIF/XMP.

```
Inspect (mutagen / exiftool) → Normalize (unified dict: Artist / Title / GPS) → Write Tags (in-place header, zero audio re-encode) → Verify (ffprobe / Android MediaStore scan)
```

**Call it by name:** `mutagen` (pure-Python library editing MP3, FLAC, M4A, Opus &
WAV tags losslessly) · `ID3v2.3 APIC` (Attached Picture frame, type=3 = Front
Cover, inside MP3 headers) · `Vorbis Comment` (key=value metadata standard used by
FLAC, OGG & Opus) · `EXIF Orientation` (tag 1–8 telling viewers how to rotate raw
camera sensor pixels) · `exiftool` (Swiss-army CLI for reading, writing &
scrubbing EXIF/IPTC/XMP) · `MediaScannerConnection` (Android API notifying
MediaStore to re-index edited media files)

→ **Glenn — mutagen edits file headers in milliseconds with zero audio
re-encoding and full Unicode/artwork support.** This is the Python twin of Pack 2
§4's FFmpeg tag command. For tag-only writes, mutagen is the right tool (no
FFmpeg process, no re-encode risk); FFmpeg is the right tool when tagging rides
along with a transcode. The Tagger's metadata writer should know both paths and
pick by whether the audio is being touched.

### 7.2 Lossless cross-format audio tagging & cover art in Python (mutagen)

```python
from mutagen.id3 import ID3, TIT2, TPE1, TALB, APIC
from mutagen.flac import FLAC, Picture

# 1. MP3: write universal ID3v2.3 tags + front JPEG cover art (zero audio touch!)
tags = ID3("track.mp3")
tags.add(TIT2(encoding=3, text="Midnight Drive"))
tags.add(TPE1(encoding=3, text="GhostMan612"))
tags.add(APIC(encoding=3, mime="image/jpeg", type=3, desc="Cover",
              data=open("cover.jpg", "rb").read()))
tags.save(v2_version=3) # CRITICAL: v2_version=3 for Windows/car/Android compat!

# 2. FLAC: Vorbis comments + native PICTURE block
audio = FLAC("track.flac")
audio["title"] = "Midnight Drive"; audio["artist"] = "GhostMan612"; audio.save()
```

**EXIF privacy scrubbing vs. geo-tagging:** use `exiftool -gps:all= photo.jpg`
(or Pillow without EXIF) before sharing public images to strip home GPS
coordinates; **preserve the Orientation tag** so portrait phone photos don't
rotate sideways!

**Triggering Android MediaStore rescan:** after writing new ID3/EXIF tags on
Android, call `MediaScannerConnection.scanFile(ctx, arrayOf(path), null, null)`
so music players and galleries immediately refresh artwork and titles.

→ **Glenn — the Sentinel policy now has a Python implementation path:**
`TIT2`/`TPE1`/`TALB` + `APIC type=3` + `save(v2_version=3)` is exactly the tag
shape the locked policy demands (`ft. Yara & Zed` in TITLE and ARTIST,
ALBUM_ARTIST main artist only). If the Tagger's tagging path ever moves to
Python (vault-side or bridge-side), this is the code — and the `v2_version=3`
argument is the load-bearing line. Without it, mutagen defaults to v2.4 and the
artwork goes blank in Windows Explorer and car stereos, same as the FFmpeg
default in Pack 2.

### 7.3 Metadata standards & field mapping table

| Logical field | MP3 (ID3v2.3) | FLAC / Opus | MP4 / M4A |
|---|---|---|---|
| Title | TIT2 | TITLE | ©nam |
| Artist | TPE1 | ARTIST | ©ART |
| Album | TALB | ALBUM | ©alb |
| Year / Date | TYER / TDRC | DATE | ©day |
| Front Cover | APIC (type=3) | METADATA_BLOCK_PICTURE | covr |

(Flag: the table lists TYER / TDRC together — TYER is ID3v2.3, TDRC is ID3v2.4.
In a v2.3 file the year frame is TYER. See changelog item 16.)

### 7.4 EXIF orientation & privacy-safe image sanitization (exiftool / Pillow)

```bash
# 1. Strip GPS coordinates while KEEPING camera Orientation & ICC color profile:
exiftool -overwrite_original -gps:all= -Make= -Model= photo.jpg

# 2. Python Pillow: auto-rotate pixels by EXIF Orientation, then save clean JPEG
from PIL import Image, ImageOps
img = ImageOps.exif_transpose(Image.open("raw_phone.jpg"))
img.save("clean_web.jpg", quality=88, optimize=True) # zero leaked GPS EXIF!
```

**Tagging rule — always save MP3 ID3 as v2_version=3 & auto-transpose EXIF!**
Saving ID3v2.4 causes blank artwork in Windows Explorer and car stereos;
stripping EXIF without calling `ImageOps.exif_transpose()` flips portrait Android
photos 90 degrees sideways.

→ **Glenn — Vision Engine, this is the first EXIF-orientation content in any
FFmpeg set, and it is Python-side:** `ImageOps.exif_transpose` + `exiftool
-gps:all=` is the recipe for the Python tooling (renamer scripts, vault
previews). It does NOT fix bug B2 — B2 is the native grid (Kotlin
`ExifReader.kt` / `ExifOps.kt`), and no FFmpeg or Pillow recipe reaches it. But
it does give the Python half of the pipeline a correct answer for the first time:
transpose the pixels, then strip the EXIF, never strip-then-display. Any Vision
Python script that sanitizes photos should follow this order.

→ **Glenn — the GPS scrub is a privacy rule, not a cleanup nicety:** `-gps:all=`
before sharing public images strips home coordinates. The Tagger's export path
and the Vision share path should both scrub GPS on export by default — the
book's Pack 10 Prompt 3 says exactly this ("scrub GPS/EXIF metadata on export").

---

## Pack 8 — Subtitles, Whisper ASR Pipelines & Waveform Visuals (2 pp.) [NEW]

### 8.1 End-to-end speech, subtitle & waveform pipeline

Never feed raw MP3/Opus/48 kHz stereo directly into local ASR models or burn
subtitles blindly. Normalize once to 16 kHz mono 16-bit PCM for Whisper, keep
soft subtitle tracks in MP4/MKV for toggleable captions, and render lightweight
PNG waveforms for UI scrubbers.

```
Fetch Subs (--write-auto-subs, SRT/VTT) → Whisper Prep (-ar 16000 -ac 1, 16 kHz mono PCM) → Transcribe (whisper.cpp / API, timestamped SRT) → Mux / Visual (mov_text + PNG)
```

**Call it by name:** `Soft Subtitles` (separate caption stream, `mov_text`/SRT,
toggleable in players) · `Hard Burn-In` (captions rasterized permanently onto
video pixels via `-vf subtitles`) · `PCM s16le` (uncompressed 16-bit signed
little-endian WAV required by whisper.cpp) · `WebVTT (.vtt)` (HTML5 caption
format returned by YouTube; convert to SRT for tooling) · `showwavespic`
(FFmpeg filter plotting an entire audio file into one waveform PNG) ·
`Spectrogram` (time-vs-frequency heatmap used to spot clipped or lossy audio)

→ **Glenn — "Feeding 48 kHz stereo wastes 6x memory" is arithmetic, not hype:**
48000 × 2 channels vs. 16000 × 1 channel = 6× the samples. The 16 kHz mono
rule is a memory rule as much as a model rule — on a 4 GB Moto G running
on-device Whisper, the 6× matters. This is the same reason the Tagger's B1
Whisper path must prep with the Pack 2 command before the model ever sees the
audio.

### 8.2 yt-dlp subtitles, Whisper 16 kHz prep & soft vs. burn-in muxing

```bash
# 1. Download existing or auto-generated English subtitles as SRT (no video)
yt-dlp --skip-download --write-subs --write-auto-subs \
  --sub-langs "en.*,en" --convert-subs srt -o "%(title)s.%(ext)s" "URL"

# 2. Convert ANY media file to Whisper-ready 16 kHz mono 16-bit PCM WAV
ffmpeg -y -nostdin -i input.mp4 -vn -ar 16000 -ac 1 -c:a pcm_s16le speech_16k.wav

# 3. Soft-mux SRT into MP4 (zero video re-encode, toggleable in players)
ffmpeg -y -i video.mp4 -i speech.srt -c:v copy -c:a copy -c:s mov_text \
  -metadata:s:s:0 language=eng -movflags +faststart out_softsub.mp4

# 4. Hard-burn SRT into pixels (requires video re-encode; ideal for Reels/Shorts)
ffmpeg -y -i video.mp4 -vf \
  "subtitles=speech.srt:force_style='FontSize=20,Outline=2'" \
  -c:v libx264 -crf 20 -pix_fmt yuv420p -c:a copy out_burned.mp4
```

**Soft mux (mov_text) vs. hard burn-in:** always prefer soft muxing (`-c:s mov_text`
for MP4, `-c:s srt` for MKV): it finishes in under 1 second with zero quality
loss and lets viewers toggle captions. Burn in only for social platforms that
strip caption tracks.

**The 16 kHz mono Whisper rule:** whisper.cpp and OpenAI Whisper expect 16 kHz,
1-channel, 16-bit signed PCM (`pcm_s16le`). Feeding 48 kHz stereo wastes 6x
memory and triggers silent resampling bugs or empty transcripts.

→ **Glenn — the subtitle fetch is the Tagger's cheapest caption source:**
`--write-subs --write-auto-subs --sub-langs "en.*,en" --convert-subs srt` gets
creator captions or auto-generated ones as SRT without downloading the video.
For any Tagger flow that wants lyrics/captions for a grabbed track, fetch the
subs first — transcribing with Whisper (B1, install-gated, 141 MB model) is the
expensive fallback, not the first move. And soft-muxing (`-c:s mov_text`) is
how captions ride along in an MP4 without re-encoding the video — the same
zero-re-encode discipline as Pack 1's `-c copy`.

### 8.3 Subtitles, Whisper prep & audio visuals cheat sheet

| Flag / filter | Purpose | Gotcha / best practice |
|---|---|---|
| `--write-subs` | Download creator-uploaded captions | Pair with `--write-auto-subs` as fallback when manual subs are absent |
| `--convert-subs srt` | Convert WebVTT / JSON3 to clean SRT | Requires FFmpeg on PATH; SRT is universal for Whisper diffs & editors |
| `-ar 16000 -ac 1` | Resample & downmix to 16 kHz mono | Add `-vn` to skip video decode and cut prep time by 10x |
| `-c:s mov_text` | MP4-compatible soft subtitle codec | Raw `-c:s copy` fails on MP4 with SRT input; MKV accepts srt directly |
| `subtitles=f.srt` | Burn captions into video frames | Must re-encode video (cannot combine with `-c:v copy`) |
| `showwavespic` | Render full-track waveform PNG | Fast, single-frame PNG for audio players, DAWs, tagger UIs |
| `showspectrumpic` | Render frequency spectrogram PNG | Reveals fake lossless transcodes (hard 16 kHz shelf = low-bitrate MP3) |
| `fps=1/30,tile=4x4` | Generate 16-frame video contact sheet | Great for video thumbnails, QA previews, media vault indexes |

### 8.4 Generating waveform PNGs, spectrograms & video contact sheets

```bash
# 1. Transparent/themed 1200x240 waveform PNG (great for Flutter/Android UI)
ffmpeg -y -nostdin -i track.flac \
  -filter_complex "compand,showwavespic=s=1200x240:colors=#e11d48|#312e81" \
  -frames:v 1 waveform.png

# 2. Spectrogram PNG with legend (verify true lossless vs upscaled MP3)
ffmpeg -y -nostdin -i track.flac \
  -lavfi "showspectrumpic=s=1280x512:mode=combined:color=magma:legend=1" \
  spectrogram.png

# 3. Video contact sheet: 1 frame every 15s tiled into a 4x3 thumbnail grid
ffmpeg -y -nostdin -i clip.mp4 \
  -vf "fps=1/15,scale=320:-1,tile=4x3" -frames:v 1 contact_sheet.jpg
```

**Windows path-escaping trap in `subtitles=` filter:** inside `-vf
"subtitles=..."`, colons and backslashes are filtergraph delimiters. On Windows,
`C:\dir\a.srt` crashes FFmpeg! Either chdir to the folder and pass a relative
name (`subtitles=a.srt`) or escape drive colons as `C\\:/dir/a.srt`.

→ **Glenn — the spectrogram is a fake-lossless detector:** a hard shelf at
16 kHz in `showspectrumpic` output means the "FLAC" is an upscaled MP3. That is
a Tagger forensics tool — `lib/core/media_forensics.dart` territory — and a
vault QA tool for incoming assets. The waveform PNG (`showwavespic`,
1200×240) is the UI asset: cheap, single-frame, themeable by color, ready for
the Tagger's player UI or the vault's asset cards.

---

## Pack 9 — Production Media Pipelines: Python, Android Media3 & Security (2 pp.) [NEW]

### 9.1 Hardening media workers against injection, hangs & corrupt files

Media tooling touches untrusted URLs, weird Unicode filenames, and multi-gigabyte
streams. Production pipelines treat every input as hostile: validate with ffprobe,
invoke binaries via argv arrays with `-nostdin`, write to a `.tmp` file, and
atomically rename on exit code 0.

```
Path Jail (resolve() + allowlist, block ../ escape) → ffprobe (codec & size gate, reject media bombs) → Safe Exec (shell=False + timeout + cancel) → Atomic Swap (.tmp → os.replace, zero partial files)
```

**Call it by name:** `shell=False` (passes argv directly to OS execve,
neutralizing all shell metacharacters) · `-nostdin` (disables FFmpeg interactive
keyboard reading so workers never deadlock) · `os.replace()` (POSIX/Windows
atomic rename preventing half-written output files) · `Path Jail` (verifying
resolved paths stay inside an allowed workspace directory) · `Media3
Transformer` (Google's hardware-accelerated Android API for trim, transcode &
mux) · `Heavy-Op Guard` (lock/queue preventing concurrent transcodes from
OOM-crashing a device)

→ **Glenn — this pack is the production form of Tagger PR #96 and the audit M1
shape in one place:** #96 removed the executable token from the FFmpegKit
postprocessor argv (argv arrays, never shell-shaped input). M1 is the dead
heavy-operation guard Ghost promises — the single-slot lock with cancellation
that Pack 10's Prompt 3 now names explicitly. Pack 9 §2's "Cancel Safety &
Single Heavy-Op Queue" box ("Running 4 FFmpeg or Whisper jobs at once OOM-kills
mobile devices") is the reason M1 exists. Any fix for M1 should be checked
against this pack's guardrail shape.

### 9.2 Hardened Python FFmpeg worker (zero shell=True, timeout & atomic rename)

```python
import os, subprocess
from pathlib import Path

def safe_transcode(src: Path, dst: Path, root: Path, timeout_s: int = 300) -> Path:
    src_r, dst_r, root_r = src.resolve(), dst.resolve(), root.resolve()
    if not (src_r.is_relative_to(root_r) and dst_r.is_relative_to(root_r)):
        raise ValueError("Path escapes media workspace jail")
    tmp = dst_r.with_suffix(".tmp" + dst_r.suffix)
    cmd = ["ffmpeg", "-y", "-nostdin", "-hide_banner", "-loglevel", "error",
           "-i", str(src_r), "-c:v", "libx264", "-crf", "22",
           "-pix_fmt", "yuv420p", "-movflags", "+faststart", "-c:a", "aac",
           str(tmp)]
    try:
        subprocess.run(cmd, shell=False, check=True, timeout=timeout_s,
                       capture_output=True)
        os.replace(tmp, dst_r) # Atomic swap: never leaves a half-written MP4
        return dst_r
    except Exception:
        tmp.unlink(missing_ok=True); raise
```

**Never use shell=True or unescaped URLs:** passing a video title like
`song$(rm -rf).mp3` into `shell=True` executes arbitrary commands. Always pass a
Python list of args (`shell=False`) and add `--` before untrusted URLs or
filenames starting with `-`.

**Cancel safety & single heavy-op queue:** serialize heavy media jobs through a
bounded worker queue (1–2 slots) and kill child process trees cleanly on user
cancel.

→ **Glenn — this worker is Template A in full code, not prompt form:**
`safe_transcode` is the Pack 10 Prompt 1 pipeline written out — probe-gate it
first (Pack 1 §1.2's ffprobe), then this. It belongs in the vault's
`tools/audio_studio_tools.py` (today the only ffmpeg surface there is the
`list_backends` availability probe at line 208 — zero ffmpeg calls) and in any
Python-side Tagger tooling. The `.tmp` + `os.replace` shape is also the answer
to decoder row 13 (corrupt half-written file after cancel).

### 9.3 Production failure modes & exact engineering defenses

| Failure / threat | Why it breaks prod | Exact defense |
|---|---|---|
| Command Injection | Malicious title/URL executes shell code | Always `subprocess.run(argv, shell=False)` + `--` before URL |
| Path Traversal | yt-dlp title contains `../../` | Use `--restrict-filenames` + `Path.resolve().is_relative_to()` |
| Background Hang | FFmpeg waits for stdin [y/N] prompt | Always pass `-y -nostdin` in automated scripts and services |
| Half-Written File | Cancel or OOM leaves corrupt MP4/MP3 | Write to `.tmp` sibling; call `os.replace()` only on exit 0 |
| Codec / Zip Bomb | Tiny file decodes to 100 GB raw frames | Pre-check duration/streams with ffprobe + enforce timeout & `-fs` cap |
| YouTube 403 / Bot | Outdated extractor or missing cookies | Pin recent yt-dlp, pass cookies file, use `--sleep-interval 2` |
| 50 MB APK Bloat | Bundling full FFmpegKit in Android | Use Jetpack Media3 Transformer for trim/transcode; keep FFmpeg minimal |
| 16 KB Page Crash | Android 15+ rejects unaligned `.so` libs | Verify native media `.so` libs have 16 KB ELF alignment in CI |

→ **Glenn — the 403/Bot row is the book's thinnest defense, and it names the
Tagger's existing cure without naming it:** "pin recent yt-dlp, pass cookies
file" is IMPORT COOKIES.TXT (PR #14) + the PR #95 bot-error mapping
(`lib/core/youtube_error_hint.dart`) in one line — but the book never names
`--cookies`, `--cookies-from-browser`, or the Netscape format, and it never
mentions that the observed failure is per-device/IP flagging rather than a stale
extractor. The Tagger's implementation is ahead of the book here; do not
"downgrade" the grabber to the book's generic advice. Also note the throttle
value disagrees with Pack 4 (`--sleep-interval 2` here vs. `--sleep-requests 1.5
--sleep-interval 3` there).

→ **Glenn — the 16 KB row is the Kotlin K1 finding, restated for media libs:**
Kotlin-lens audit K1 says 16 KB alignment is at risk (NDK r27, no linker flag,
Play blocks API 35+ updates from 1 Feb 2027). This pack adds the media angle:
verify the native media `.so` libs (FFmpegKit's included) have 16 KB ELF
alignment in CI. The 50 MB APK bloat row is the other half of the same
decision: Media3 Transformer for simple trim/transcode keeps FFmpeg out of the
APK entirely.

### 9.4 Android Media3 Transformer (hardware transcode without FFmpeg bloat)

```kotlin
// build.gradle.kts: implementation("androidx.media3:media3-transformer:1.5.1")
val editedItem = EditedMediaItem.Builder(MediaItem.fromUri(inputUri)).build()
val transformer = Transformer.Builder(context)
    .setVideoMimeType(MimeTypes.VIDEO_H264)
    .setAudioMimeType(MimeTypes.AUDIO_AAC)
    .addListener(object : Transformer.Listener {
        override fun onCompleted(c: Composition, r: ExportResult) { /* atomic swap */ }
        override fun onError(c: Composition, r: ExportResult, e: ExportException) { /* cleanup */ }
    }).build()
transformer.start(editedItem, tempOutputFile.absolutePath)
```

**Mobile & desktop guardrail — keep heavy media ops cancellable:** never run
ffprobe, FFmpeg, or yt-dlp on the UI thread. Guard heavy ops with a single active
job token, wire a cancel button to kill the child process or
`Transformer.cancel()`, and delete temp files in `finally`.

→ **Glenn — Media3 Transformer is the alternative to FFmpegKit for simple
on-device jobs, and the book pins it at 1.5.1:** verify the pin before adopting
(the book is undated; 1.5.1 is the only version number in the entire 10-pack).
The Tagger currently ships FFmpegKit (`ffmpeg_kit_extended_flutter`); Media3
is a migration decision, not a drop-in — the Transformer handles trim/transcode/
mux with hardware acceleration, but it does not replace FFmpegKit's filtergraph
or loudnorm paths. Any "replace FFmpegKit with Media3" plan needs a
capability-by-capability gap list first, and the 16 KB alignment check applies
to either native payload.

---

## Pack 10 — Visual Gallery, Decoder & Master Index (capstone, 3 pp.) [REVISED from 4-pack Pack 4]

### 10.1 Visual media & yt-dlp blueprint gallery (4 core patterns)

Match your engineering goal to one of these four proven architectures before
writing a single FFmpeg flag or Python worker:

A. **Music Archive & ID3 Tagger** (Packs 2, 5, 7) — `yt-dlp -x` best audio →
   `loudnorm` -14 LUFS → ID3v2.3 + front cover via mutagen. Extract best audio,
   normalize, write tags + art.
B. **Web / Mobile Video & HLS** (Packs 1, 3) — NVENC/x264 H.264 yuv420p (CRF 20)
   → `+faststart` moov front → HLS/MP4 web-ready. Encode, move moov, or package
   multi-bitrate HLS.
C. **Offline Whisper ASR & Captions** (Pack 8) — 16 kHz mono `pcm_s16le` →
   whisper.cpp → local SRT → soft-mux with `-c:s mov_text` (zero re-encode).
D. **Hardened Worker & Media3** (Packs 6, 9) — ffprobe gate → `shell=False` +
   `-nostdin` → atomic `os.replace` (or Media3 on Android). Validate, execute
   safely, swap atomically.

### 10.2 "What Do I Call That?" media + yt-dlp bug decoder (15 rows)

| Media bug / playback symptom | Exact FFmpeg / yt-dlp flag / fix | Pack |
|---|---|---|
| `ffmpeg not found` / yt-dlp downloaded video & audio separately without merging | Install FFmpeg on PATH or pass `--ffmpeg-location /path/to/bin` | 4 |
| HTTP 403 / Bot confirmation error | Update yt-dlp, add `--sleep-interval 2`, or pass browser cookies | 4/9 |
| MP4 has audio only / black screen on iOS | Force `-c:v libx264 -pix_fmt yuv420p -profile:v high` (yuv444p/10-bit rejected by QuickTime) | 1 |
| Web MP4 buffers whole file before playing | Add `-movflags +faststart` (moves moov atom to byte 0) | 1 |
| Audio/video desync after fast trim | Put `-ss` before `-i` for keyframe cut, or re-encode for frame accuracy | 1/3 |
| yt-dlp saves WebM/AV1 instead of MP4 | Use `-S "vcodec:h264,ext:mp4:m4a" --merge-output-format mp4` | 4 |
| Playlist re-downloads existing tracks | Always add `--download-archive archive.txt` for idempotent sync | 4 |
| FFmpeg hangs forever in Python worker | Pass `-y -nostdin` and `subprocess.run(..., timeout=300)` | 1/9 |
| Cover art invisible in Explorer / Android | Write ID3v2.3 (`save(v2_version=3)`) with APIC type 3 (Front Cover) | 2/7 |
| Whisper outputs gibberish or errors | Pre-convert with `-vn -ar 16000 -ac 1 -c:a pcm_s16le` | 2/8 |
| `subtitles=` fails on Windows paths | Run from subtitle dir with relative name, or escape `C\\:/path` | 8 |
| Volume jumps wildly across album/tracks | Use two-pass `loudnorm=I=-14:TP=-1:LRA=11` (or ReplayGain tags) | 2 |
| Corrupt half-written file after cancel | Write to `.tmp` file, call `os.replace()` only on exit code 0 | 9 |
| Filename breaks OS or escapes folder | Enable `--restrict-filenames` and verify `Path.resolve().is_relative_to()` | 4/9 |
| Android APK bloats 50 MB / 16 KB fail | Use Jetpack Media3 Transformer for hardware on-device media jobs | 9 |

(New rows vs. the 4-pack's 13: ffmpeg-not-found/separate streams, HTTP 403/Bot,
WebM/AV1 instead of MP4, playlist re-downloads, subtitles= Windows paths,
corrupt half-written file, filename escapes folder, APK bloat/16 KB. Dropped vs.
the 4-pack: "Tagging MP3 degraded audio quality (re-encoded)" and "`scale=1280:-1`
crashes" and "Exported GIF looks grainy" and "CPU pegged at 100% during batch 4K
transcodes" — the 10-pack's decoder is yt-dlp/production-weighted; the dropped
rows are still correct and still live in Packs 1–3 above.)

→ **Glenn — the decoder's first row is the one the Tagger's users will hit:**
black-screen H.264 is a `yuv420p` problem, not a codec problem. Any Tagger
export/transcode path that produces H.264 without `-pix_fmt yuv420p` will
produce files that play in VLC and black-screen on Android hardware decoders.
The decoder table is the triage sheet for user-reported playback bugs — match
the symptom to the flag before opening the code. (Row 2 is the bot-wall row:
"update yt-dlp, sleep, cookies" — correct as far as it goes, but see the
changelog: the Tagger's PR #14 + PR #95 implementation is more specific than
the book.)

### 10.3 Copy-ready Muse prompt templates (paste directly into your coding agent)

**PROMPT 1 — Safe yt-dlp + FFmpeg + Mutagen Audio Pipeline**
> "Build a Python module using yt_dlp.YoutubeDL with download_archive,
> restrictfilenames=True, progress_hooks, and postprocessors to extract audio,
> normalize with two-pass FFmpeg loudnorm (-14 LUFS / -1 dBTP), and write ID3v2.3
> tags + APIC type 3 cover art via mutagen. Enforce Path.resolve() workspace
> jailing, subprocess shell=False, -nostdin, and atomic os.replace()."
> (Subsumes old Template A + Template B. Note the -1 dBTP — Pack 2 says -1.5.
> Pick one before pasting.)

**PROMPT 2 — Offline Whisper ASR + Soft Subtitles + Waveform Preview**
> "Create a cancellable media worker that validates inputs with ffprobe, extracts 16
> kHz mono pcm_s16le WAV (-vn -ar 16000 -ac 1), runs whisper.cpp to generate SRT,
> soft-muxes captions into MP4 (-c:v copy -c:a copy -c:s mov_text -movflags
> +faststart), and renders a 1200x240 showwavespic PNG thumbnail."
> (New — no 4-pack equivalent. The 1200×240 showwavespic is the Tagger player-UI
> asset in prompt form.)

**PROMPT 3 — Mobile / Flutter Heavy-Op Guard + EXIF Scrubber**
> "Audit our media processing bridge: add a single-slot heavy-op lock with
> cancellation, scrub GPS/EXIF metadata on export (ExifTool -gps:all= or FFmpeg -
> map_metadata -1), verify native .so 16 KB ELF alignment, and use Jetpack Media3
> Transformer for on-device H.264/AAC trim & transcode."
> (New — and the most Glenn-specific prompt in any handbook so far: the
> single-slot heavy-op lock IS Tagger audit M1; the EXIF scrub is the Pack 7
> privacy rule; the 16 KB check is Kotlin K1; Media3 is the FFmpegKit
> alternative. This prompt is a work order for the Tagger's open audit items.)

→ **Glenn — Prompt 3 is a pre-written M1 work order:** the single-slot
heavy-op lock with cancellation, the EXIF scrub on export, the 16 KB ELF check,
and the Media3 evaluation are four of the Tagger's open items in one prompt.
If M1 ever gets built, this prompt is the acceptance shape — but the Media3
half needs the capability-gap list first (see Pack 9 §9.4), and the lock half
needs the existing `FFmpegExecutor` queue as the starting point, not a new
executor.

### 10.4 Top 10 Golden Rules — Media Processing, FFmpeg & yt-dlp

1. **Stream Copy First:** use `-c copy` whenever you only trim, remux, or add
   soft subs.
2. **Always Probe First:** run `ffprobe -of json` before transcoding unknown
   user files.
3. **Force yuv420p + faststart:** guarantees every H.264 MP4 plays on iOS,
   Android & browsers.
4. **Sort, Don't Guess:** in yt-dlp, prefer `-S "vcodec:h264,res:1080"` over
   brittle format IDs.
5. **Always Use Archives:** pass `--download-archive` on every playlist or
   channel sync.
6. **Two-Pass Loudnorm:** target -14 LUFS / -1 dBTP for consistent music &
   podcast volume. (Pack 2 says -1.5 dBTP — see changelog item 10.)
7. **ID3v2.3 + Type 3 Art:** maximum compatibility across Android, Windows
   Explorer, and car stereos.
8. **16 kHz Mono for ASR:** convert with `-vn -ar 16000 -ac 1 -c:a pcm_s16le`
   before Whisper.
9. **Zero shell=True:** use argv lists, `-y -nostdin`, path jails, and atomic
   `os.replace`.
10. **Media3 on Android:** prefer Jetpack Media3 Transformer over 50 MB native
    FFmpeg binaries.

---

## Flags / corrections / things the handbook does NOT cover

- **NVENC is inert for Glenn** (Latitude 5400 CPU-only, Moto G no NVIDIA GPU).
  The on-device hardware path is `h264_mediacodec`; CPU `libx264` is the real
  baseline. Any NVENC speedup claim in a plan for his machines is wrong.
- **AV1 (`libsvtav1`) is UNVERIFIED in `ffmpeg_kit_extended_flutter`.** Do not
  promise AV1 output from the Tagger or vault until the encoder is confirmed
  present in the shipped FFmpegKit build. (The 10-pack agrees from the other
  side: decoder row 6 forces H.264 when yt-dlp defaults to WebM/AV1.)
- **The 2-pass loudnorm recipe is prose-only** (Pack 2 §2). The printed commands
  are 1-pass. Reconstruct Pass 1 (`print_format=json`, measure) + Pass 2
  (`linear=true`) from the `loudnorm` docs before pasting into a script. Pack 10
  Prompt 1 names the 2-pass form but uses -1 dBTP where Pack 2 uses -1.5 — pick
  one TP and pin it.
- **`scale=640:-1` in the GIF recipe is fine — for GIFs only.** `-1` is safe
  where no even-dimension requirement exists (GIF, palette path). It crashes
  H.264/yuv420p encodes. Keep the two apart; never copy-paste the GIF scale
  into a video encode.
- **FFmpeg does not fix Vision Engine bug B2.** No FFmpeg-side EXIF-orientation
  handling exists in this book either. Pack 7 adds Python-side EXIF
  (`exif_transpose`, exiftool) — that is the Python tooling answer, not the
  Kotlin one. B2 (grid thumbs never EXIF-corrected) stays an `ExifReader.kt` /
  `ExifOps.kt` fix, not a transcode fix.
- **The handbook's "5–10× faster than CPU x264" (NVENC) and HLS `-g 48` assume
  24fps source.** At other frame rates the GOP math changes (`-g` = fps ×
  seconds). Compute `-g` from the source frame rate; don't copy 48 blindly.
- **No Android/Flutter integration content beyond Pack 9 §9.4.** Nothing here
  about FFmpegKit session handling, cancellation, progress callbacks, or the
  `ffmpeg_kit_extended_flutter` package — that lives in the Tagger's
  `FFmpegExecutor` and the Dart/Flutter notes. This handbook is CLI-shape
  knowledge; the Dart embedding is separate. (Pack 9 §9.4 + Prompt 3 are the
  exception: Media3 Transformer is named as the FFmpegKit alternative.)
- **No yt-dlp version pin anywhere.** "Pin recent yt-dlp" with no number is not
  a pin. Before any backend pins yt-dlp, check the current release and pin the
  actual version — the extractor churn is the whole reason the pin matters.
- **Cookies are generic in the book, specific in the Tagger.** The book never
  names `--cookies`, `--cookies-from-browser`, or the Netscape `cookies.txt`
  format. The Tagger's IMPORT COOKIES.TXT (PR #14) + PR #95 bot-error mapping
  (`lib/core/youtube_error_hint.dart`) is the concrete implementation. Do not
  let a plan "simplify" the grabber down to the book's two generic lines.
- **Bot-wall model is incomplete.** The book's only model is "stale extractor or
  rate limit". Glenn's observed failure is per-device/IP flagging (same video:
  bot wall on one device, 177 formats from the VM), and his videos are
  age-restricted (sign-in required to watch at all). The book has no
  age-restricted / sign-in content, no PO token, no player clients. Treat the
  book's 403 guidance as the first rung, not the whole ladder.
- **Internal inconsistencies (all new in the 10-pack):** loudnorm TP -1.5 (Pack 2)
  vs. -1 (Pack 10); contact-sheet cadence 1/10 (Pack 3) vs. 1/15 (Pack 8 §4) vs.
  1/30 tile 4×4 (Pack 8 §3); throttle `--sleep-interval 3` (Pack 4) vs. `2`
  (Pack 9 §3, decoder row 2). None of these is a factual error — each value is
  defensible in its own context — but the book never says which context applies.
  Pin one value per pipeline and record the choice.
- **SponsorBlock is index-only.** Pack 10's index lists it under Pack 5; the
  Pack 5 body never mentions it. Do not plan a SponsorBlock feature off this book.
- **Media3 pin is the only version number in the book (1.5.1) and the book is
  undated.** Verify currency before adopting; a newer Media3 may have moved the
  Transformer API.
- **Vault loudness cross-check still holds:** vault integrated_loudness -22.99
  LUFS vs. ffmpeg loudnorm input_i -23.05 LUFS on a -23 dBFS 1 kHz sine (delta
  +0.06 LU, verified 4 Dec). The vault's -16 LUFS target is a product choice —
  the handbook gives -14 music / -16 podcast and no game-audio target. Nothing
  in the 10-pack changes any of this.
- **No contradictions with the Local AI notes** (whisper prep command matches
  the whisper.cpp input shape exactly) or the JUCE notes (different layers of
  the stack). The only tension is terminological: the handbook's "loudness"
  (EBU R128 mastering) vs. the Tagger's "Flat Curve" (app DSP) — different
  things, same word family. Keep them apart in plans.
- **No contradictions with the Perf notes** (Pack 6 `asyncio.to_thread` and Pack 9
  worker hardening are the operations the Perf notes measure) or the MCP notes
  (Pack 6's `quiet + no_warnings` is the stdio-purity rule the MCP notes state
  for the vault's server). The three sets agree where they touch.

## Where this applies most (for placement + audit restarts)

1. **Sovereign Tagger — first, by a wide margin.** `lib/core/ffmpeg_executor.dart`
   (FFmpegKit queued executor), `lib/core/media_probe.dart` (ffprobe),
   `lib/core/media_forensics.dart`, `lib/core/speech_to_text.dart` (Whisper prep),
   `android/app/src/main/python/sovereign_yt/bridge.py` (grabber),
   `lib/core/youtube_error_hint.dart` (PR #95 bot-error mapping). Pack 4 is the
   grabber's format discipline (PR #90's `-S` lesson); Pack 5 is the tagging
   path (Sentinel policy + `--parse-metadata`); Pack 6 is the bridge's Python
   shape; Pack 7 is the mutagen alternative for tag-only writes; Pack 8 is the
   subtitle fetch (cheaper than Whisper) + waveform UI asset; Pack 9 is the
   production hardening (M1 heavy-op guard, PR #96 argv discipline, 16 KB
   check). Pack 10 Prompt 3 is a pre-written M1 work order.
2. **Vision Engine — second.** `native/vision-android/.../meta/ExifReader.kt`,
   `ExifOps.kt`, `pipeline/MediaPipeline.kt`, `pipeline/ViewerPipeline.kt`,
   `thumbs/ThumbsDeviceTest.kt`. Pack 3 §2 thumbnails + contact sheets; Pack 1
   remux for renames that change containers; Pack 7 is the Python-side EXIF
   answer (`exif_transpose`) for the scripts — B2 itself is explicitly NOT
   covered (see Flags); Pack 8 contact sheets + waveform previews for the
   viewer; Pack 9 path jail for the SAF renamer.
3. **godot4-asset-vault — third.** `tools/audio_studio_tools.py` is the Python
   media surface today (only ffmpeg surface is the `list_backends` availability
   probe at line 208 — zero ffmpeg calls in the repo at absorb time).
   Template A (safe Python wrapper, now Pack 10 Prompt 1) + Template C
   (thumbnails/watermark/GIF, now Pack 10 Prompt 1/2) are the asset-preview
   pipeline; Pack 2 loudnorm for SFX/BGM masters; Pack 6 is the MCP-tool
   backend shape (`asyncio.to_thread`, SSRF guards, `quiet + no_warnings` for
   stdio purity); Pack 8's `showspectrumpic` is the fake-lossless detector for
   incoming assets.
4. **Toxic Creationz Studio — fourth.** FFmpeg for file import/export, transcode,
   loudness mastering, tagging. JUCE stays the realtime engine; FFmpeg is the
   file layer around it. Pack 2 loudnorm for the mastering chain; Pack 8
   waveform/spectrogram PNGs for the DAW UI; Pack 9's worker hardening for any
   Python-side tooling.
5. **LexiForge / IndiOSINT / Pathfinder — light, via Pack 8 + Pack 9 only.**
   LexiForge: Whisper prep shape is the same 16 kHz mono command its voice
   features use; Pack 9's worker hardening applies to any Python-side media
   job. IndiOSINT: Pack 9 path jail + atomic writes for vault imports/exports.
   Pathfinder: Pack 8 subtitle fetch for GM session recordings, if any. None of
   the three needs the yt-dlp packs; do not place the book there on their account.
