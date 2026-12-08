# Multimedia / MediaStore / FFmpeg / Whisper — Complete 10-Pack Masterbook — Notes

**Source:** `~/workspace/user/files/multimedia_mediastore_ffmpeg_whisper_complete_masterbook_6_g07d.pdf`
**Size:** 1,500,840 bytes · **Pages:** 12 (A4) · **PDF 1.4** · **Producer:** pypdf
**Metadata (real, unlike most sets):** Title "Multimedia Tagging, Android MediaStore, FFmpeg & On-Device Speech / Whisper — Complete 10-Pack Masterbook"; Subject "ID3v2.3/MP4/FLAC Tagging, ExifInterface 1.4.2, Scoped Storage MediaStore, FFmpeg LGPL, and whisper.cpp Android JNI"; Author **Gemini**.
**File order:** Pack 10 first (3 pp), then Packs 1–9 (1 pp each). No date / version stamp.
**Set number:** new set — **not** an expansion, but it **overlaps two earlier sets**: #22 Media / FFmpeg / yt-dlp (`ffmpeg-master-handbook-notes.md`, 1,343 lines) and #26 Android Audio / Oboe / Whisper (`android-audio-oboe-whisper-master-handbook-notes.md`, 1,377 lines). The overlap section below is the diff against both.
**Ingested:** 5 Dec 2026. Ingest + plan only; nothing placed yet.

---

## Pack map

| Pack | Title | One line |
|---|---|---|
| 1 | Audio Tag Formats | ID3v2.3 vs v2.4, MP4 atoms, FLAC Vorbis, DJ-frame preservation |
| 2 | EXIF, XMP & Privacy | ExifInterface 1.4.2, ACCESS_MEDIA_LOCATION, GPS strip |
| 3 | Scoped Storage & MediaStore | `createWriteRequest()`, IS_PENDING, API 33–36 permissions |
| 4 | Thumbnail Resilience | Guarded `loadThumbnail()`, MediaMetadataRetriever fallback, OOM |
| 5 | FFmpeg & ffprobe LGPL | JSON probe, `-c copy`, `+faststart`, 16 kHz WAV, LGPL check |
| 6 | On-Device Whisper & VAD | VOICE_RECOGNITION, 16 kHz PCM, Q5_1 sizing, 16 KB ELF align |
| 7 | Cancellation & Delivery | `abort_callback` atomic JNI, single-flight Mutex, .tmp SHA-256 |
| 8 | Art, LUFS & Batch Safety | 6-step atomic commit, 1000 px cover cap, ReplayGain, LRC |
| 9 | Golden Fixtures & CI | Synthetic FFmpeg tones, PCM MD5 invariance, abort latency test |
| 10 | Gallery, Decoder & Index | 4 blueprints, **22-row decoder** (counted), 4 agent prompts, 10 Golden Rules |

---

## Pack 1 — Audio Tag Formats (ID3v2.3 vs v2.4, MP4 atoms, FLAC Vorbis)

- **Default MP3 writes to ID3v2.3 (UTF-16)** — maximizes car stereo, Windows, and Android player compatibility. v2.4 is the newer spec but the less-compatible write target.
- **TYER / TDRC separated correctly** — Pack 1's table lists **TYER = v2.3** and **TDRC = v2.4** as distinct frames. This corrects the media book (#22), whose table listed TYER/TDRC together (see Overlap §C1).
- **MP4 atoms:** `©nam` / `©ART` / `©alb` / `trkn` / `disk` / `covr` (cover art). **FLAC:** Vorbis comments + `METADATA_BLOCK_PICTURE`.
- **DJ frame preservation:** preserve unknown frames on rewrite — **GEOB** (General Encapsulated Object) and **PRIV** (private) frames carry DJ software data (Serato/Rekordbox cue points, beat grids). A tagger that drops them destroys DJ libraries. First coverage of DJ frames in any book.
- **Multi-value tags:** ID3v2.4 null-separated; Vorbis repeated keys. Book warns against `/` ambiguity (e.g. `AC/DC`) when splitting artists — the Tagger's Sentinel policy already handles feat/artist splitting; the `/` rule is a new wrinkle for it (see Decisions D9).
- **Encoding rule:** write UTF-16 for v2.3 (not UTF-8 — v2.3 readers choke on UTF-8); UTF-8 is the v2.4/Vorbis norm.

> → Glenn: Pack 1 is the **tagging-spec half of the Tagger's Sentinel policy**. The Tagger currently does its tagging through FFmpegKit (`full+gpl`) — Pack 1's ID3v2.3-default + DJ-frame-preservation rules are the acceptance criteria for any Sentinel tag-write path. No repo today asserts "write v2.3, keep GEOB/PRIV" — that is a new test to write.

## Pack 2 — EXIF, XMP & Privacy (ExifInterface 1.4.2)

- **Use `androidx.exifinterface:exifinterface:1.4.2`** — **not** the deprecated platform `android.media.ExifInterface`. **1.4.2 VERIFIED real** (stable release 3 Dec 2025; latest update Nov 2026, 1.5.0-beta02 in beta — checked live 5 Dec 2026 against developer.android.com). The book's "Verified Nov 2026" holds.
- **In-place EXIF edits via `"rw"` FileDescriptor** — open the file descriptor read-write and construct `ExifInterface(pfd.fileDescriptor)`; edits touch only the EXIF segment, never re-encode pixels.
- **Read orientation:** `exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)`; rotate pixels per the 1–8 matrix (the book's rotation table matches the standard).
- **Unredacted GPS from 3rd-party photos:** `ACCESS_MEDIA_LOCATION` permission + `MediaStore.setRequireOriginal(uri)` — without both, Android strips GPS on read. Privacy corollary: **strip GPS before sharing** (remove `TAG_GPS_LATITUDE` / `TAG_GPS_LONGITUDE` / `TAG_GPS_LATITUDE_REF` / `TAG_GPS_LONGITUDE_REF`).
- **XMP:** read/write via `ExifInterface` XMP segment support; the book treats XMP as the sidecar for ratings/labels that EXIF doesn't carry.

> → Glenn: Pack 2's AndroidX-1.4.2 prescription **contradicts the Tagger's current code** — the Tagger still imports legacy `android.media.ExifInterface` in two files (see Corrections C-M1). Vision is already correct (AndroidX 1.4.1 — one minor behind; bump to 1.4.2 is trivial). The `setRequireOriginal` GPS path is new to every repo.

## Pack 3 — Scoped Storage & MediaStore

- **Batch write consent:** `MediaStore.createWriteRequest(contentResolver, urisToEdit)` — one OS approval dialog for the whole batch (API 30+). Returns a `PendingIntent`; launch it with `startIntentSenderForResult`. No `MANAGE_EXTERNAL_STORAGE`, no all-files-access rejection risk.
- **Atomic new-file creation:** insert with `IS_PENDING = 1` → write bytes → flip `IS_PENDING = 0`. The file is invisible to Gallery/other apps until the flip. On failure, delete the pending row.
- **Permission matrix (API 30–36):** `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` / `READ_MEDIA_AUDIO` (API 33+, granular — replaces `READ_EXTERNAL_STORAGE`); `READ_MEDIA_VISUAL_USER_SELECTED` (API 34+, partial photo access); `WRITE_EXTERNAL_STORAGE` is dead past API 29 for shared media. The book's table is the first scoped-storage permission matrix in any book.
- **Avoid Play's All-Files-Access rejection:** scoped MediaStore + SAF tree URI is the compliant path; `MANAGE_EXTERNAL_STORAGE` is a Play-policy rejection unless the app's core function is file management.

> → Glenn: Pack 3 is **half-built in the Tagger already** — `exportPhotoToPictures` uses the IS_PENDING insert/write/flip pattern (see Corrections C-M2). What is **missing everywhere** is `createWriteRequest()` — zero hits in any repo. That is the Tagger's batch-tag-edit consent dialog, waiting to be built.

## Pack 4 — Thumbnail Resilience

- **Never trust `ContentResolver.loadThumbnail()` alone** — it is fast when cached but "frequently throws `IOException`" on OEMs (the book's words). Route every call through one central guarded loader:

```kotlin
suspend fun loadSafeThumbnail(ctx: Context, uri: Uri, maxPx: Int = 512): Bitmap? =
    withContext(Dispatchers.IO) {
        // 1. Try the fast OS-cached thumbnail
        runCatching {
            ctx.contentResolver.loadThumbnail(uri, Size(maxPx, maxPx), null)
        }.getOrNull()
        // 2. Fallback for audio/video: MediaMetadataRetriever embedded art or frame
        ?: runCatching {
            MediaMetadataRetriever().use { mmr ->
                mmr.setDataSource(ctx, uri)
                val bytes = mmr.embeddedPicture
                bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
            }
        }.getOrNull()
    }
```

- **Cache keys:** `(uri, dateModified, size)` — invalidate cached art after tag edits. **Bound decode size ≤ 512 px** (the book's default `maxPx = 512`).
- **CI lint rule:** grep/lint-fail any PR that calls `contentResolver.loadThumbnail(` directly outside the central `ThumbnailRepository`.
- **CancellationSignal:** pass a `CancellationSignal` into `loadThumbnail()` so a scrolled-past grid cell cancels its decode instead of burning CPU (the book pairs this with `ImageDecoder.createSource()` for full-size loads).

> → Glenn: Pack 4 is **the pre-written Tagger B2 work order** — more precise than the CV book's version. The Tagger's two raw `loadThumbnail` sites and missing rotation are the exact gap (see Corrections C-M3). Vision **already implements the Pack 4 shape** on its own decode path (see Corrections C-M4) — Vision is the in-house reference for this pack, not the patient.

## Pack 5 — FFmpeg & ffprobe LGPL

- **Probe before you transcode:** `ffprobe -v quiet -print_format json -show_format -show_streams input.m4a` — parse JSON, never scrape text output.
- **Zero-loss tag/art edits:** `ffmpeg -i in.mp3 -c copy -metadata title="…" -i cover.jpg -map 0 -map 1 -c copy out.mp3` — stream copy remux; audio frames untouched.
- **Faststart:** `-movflags +faststart` fronts the `moov` atom so M4A/MP4 seeks instantly (streaming + progressive download).
- **16 kHz WAV for Whisper:** `ffmpeg -i in.m4a -ar 16000 -ac 1 -c:a pcm_s16le out.wav` — the canonical Whisper prep (matches Pack 6's capture shape).
- **LGPL-ONLY build check (the pack's headline rule):** "Keep commercial FFmpeg builds LGPL-only — verify no `--enable-gpl` in `-buildconf`." Bundling GPL `libx264` triggers GPLv3 across the app. Check `ffmpeg -buildconf` in CI; offload H.264 to Android's hardware `MediaCodec`. First licensing coverage for FFmpeg in any book (the media book never named a license).

> → Glenn: Pack 5's LGPL rule **does not indict the Tagger** — the Tagger is GPLv3-licensed and ships FFmpegKit `full+gpl` deliberately (see Corrections C-M5). The rule **does** bite every other repo: if LexiForge, Vision, MemoirForge, HuntingDog, Atlas, or IndiOSINT ever bundles FFmpegKit, it must be the LGPL build or the app inherits GPLv3. That is a decision to record now, not discover at release.

## Pack 6 — On-Device Whisper & VAD

- **Capture:** `MediaRecorder.AudioSource.VOICE_RECOGNITION` (not `MIC` — it disables OEM AGC/noise suppression, which distorts speech features), **16 kHz mono PCM16**:

```kotlin
val rate = 16_000; val ch = AudioFormat.CHANNEL_IN_MONO
val enc = AudioFormat.ENCODING_PCM_16BIT
val bufBytes = AudioRecord.getMinBufferSize(rate, ch, enc) * 4 // 4x absorbs mid-read jitter
val recorder = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, rate, ch, enc, bufBytes)
```

- **VAD chunking:** gate silent frames with energy / **Silero VAD** so Whisper never hallucinates "Thank you for watching" on dead air. (The audio book's Pack 6 named VAD in passing; this is the first Silero name-check.)
- **Model sizing for mid-range phones (2P+6E SoC):** Q5_1 `ggml-base.en.bin` ~60 MB is the book's pick; **n_threads = 2** — "Match n_threads to Performance Cores — pass `detectPerformanceCoreCount()` (typically 2 on mid-range 2P+6E phones)". **This CORRECTS the audio book's n_threads=4 error** (see Overlap §C2).
- **16 KB ELF alignment:** compile whisper.cpp with **NDK r28+** / `-Wl,-z,max-page-size=16384` so the AAB clears Google Play's **1 Feb 2027** 16 KB page-size mandate. (NDK floor discrepancy vs the audio book — see Book-internal errors §E2.)
- **Batch transcription on API 34+:** use the `mediaProcessing` foreground-service type for long Whisper jobs — first mention of the `mediaProcessing` FGS type in any book.

> → Glenn: Pack 6 gets **n_threads right where the audio book got it wrong** — 2, not 4, for the Dimensity 6300. That single line is the most important correction in this book for the Tagger and MemoirForge. Everything else in Pack 6 is a migration spec: **neither repo uses whisper.cpp today**.

## Pack 7 — Cancellation & Delivery

- **Instant JNI abort:** cancelling a Kotlin coroutine does **not** stop a blocking C++ `whisper_full()`. Wire `params.abort_callback` to an atomic flag:

```cpp
static std::atomic<bool> g_abort_flag{false};
static bool whisper_abort_cb(void* /*user_data*/) {
    return g_abort_flag.load(std::memory_order_relaxed);
}
extern "C" JNIEXPORT void JNICALL
Java_com_example_WhisperBridge_requestAbort(JNIEnv*, jclass) {
    g_abort_flag.store(true, std::memory_order_relaxed);
}
// Inside transcribe(): g_abort_flag.store(false);
//   params.abort_callback = whisper_abort_cb;
```

  Call `requestAbort()` inside `finally` / `invokeOnCancellation`. **Reset `g_abort_flag = false` at the start of every `transcribe()` call** and hold a native mutex so two threads never enter the same `whisper_context*`.
- **Single-flight heavy-op guard:** `if (!heavyOpMutex.tryLock()) return Result.failure(BusyException("Operation in progress"))` — one Mutex gates Whisper + FFmpeg + batch jobs; concurrent heavy ops OOM-kill mid-range phones. (This is the Tagger's M1 shape — the media book's Prompt 3 and the Dart book's Pack 8 §2 already wrote it; this book restates it for the JNI path.)
- **Model delivery:** download to `.tmp`, **support HTTP Range resume**, verify SHA-256, then atomic rename. **StatFs disk check: `StatFs.availableBytes >= modelBytes * 2`** before starting. (2x vs the Local AI book's 1.5x — see Book-internal errors §E3.)
- **User-imported models via SAF:** stream the picked `.bin` into `filesDir/models/model.bin.tmp`, check **magic bytes + SHA-256**, atomically rename — never overwrite a working model in place.

> → Glenn: Pack 7's Range resume + 2x disk check are the two delivery rules **no repo implements today** — the Tagger has no Range resume either (the audio book's C11 correction stands), and LexiForge's downloader is the same shape. Pack 7 + Local AI Pack 8 together are the downloader spec; the 2x-vs-1.5x split needs your call (Decisions D5).

## Pack 8 — Art, LUFS & Batch Safety

- **Crash-safe six-step tag-write protocol** (the pack's core — first atomic-write protocol for audio tags in any book):
  1. Copy source track → app cache: `cacheDir/edit_<uuid>.tmp.mp3`
  2. Normalize cover art: downscale ≤ 1000×1000 px, sRGB JPEG Q=85 (< 300 KB)
  3. Write ID3v2.3 / MP4 / FLAC tags + cover art into the `.tmp`
  4. Re-parse the `.tmp` to verify readable audio header + updated tags
  5. Stream verified bytes back into the MediaStore/SAF URI (under `createWriteRequest` consent)
  6. Delete temp file in `finally`; trigger `MediaScannerConnection.scanFile()`
- **Loudness, non-destructively:** `REPLAYGAIN_TRACK_GAIN` / `R128_TRACK_GAIN` — compute via FFmpeg `ebur128` filter; **store the gain tag instead of destructively clipping audio**. (This sidesteps the media book's loudnorm inconsistency — see Overlap §C3.)
- **Synced lyrics:** sidecar `.lrc` (`[mm:ss.xx] Line`) or SYLT — Whisper segment timestamps export cleanly to both `.lrc` and `.srt`.
- **Batch progress & resume:** for 500-track batches, persist per-track status (`PENDING`/`DONE`/`FAILED`) in SQLite so a cancel or phone call resumes cleanly without re-tagging finished tracks.

> → Glenn: Pack 8's six-step protocol is the **tag-write counterpart to the Tagger's slice-3 atomicity** (which lives at the native layer, unverified from Dart). Step 5's `createWriteRequest` ties Pack 8 back to Pack 3 — the two packs are one work order for the Tagger. The 1000 px / 300 KB cover cap is a new concrete number; the Tagger has no cover cap today.

## Pack 9 — Golden Fixtures & CI

- **Zero-copyright synthetic fixtures:** never commit copyrighted songs or personal photos to the test suite. Synthesize in CI:

```bash
# 0.5-second 440 Hz sine wave MP3 & FLAC + 16 kHz mono WAV for Whisper tests:
ffmpeg -y -f lavfi -i "sine=frequency=440:duration=0.5" -ar 16000 -ac 1 fixtures/tone_16k.wav
ffmpeg -y -i fixtures/tone_16k.wav -c:a flac fixtures/golden.flac
# Assert round-trip metadata integrity + mid-run cancellation latency (< 500 ms):
#   assert read_tags(write_tags(golden_flac, title="Ümlaut — 测试"))["title"] == "Ümlaut — 测试"
#   assert abort_elapsed_ms < 500, "Native cancellation hung!"
```

  Also: 64×64 EXIF JPEGs via FFmpeg/Pillow for the EXIF round-trip tests.
- **PCM MD5 invariance test:** decode audio to raw PCM before and after tagging (`ffmpeg -i track -f md5 -`) and assert identical hashes — proves the tagger never touches audio frames.
- **CI test matrix:** tag round-trip (Unicode + cover art, exact UTF-8/UTF-16 match + intact stream hash); EXIF orientation & GPS (write comment + strip GPS on rotated JPEG — GPS tags null, orientation & pixel dimensions unchanged); thumbnail fallback (force `loadThumbnail()` to throw `IOException` — helper falls back cleanly to the retriever without crashing UI); heavy-op guard & abort (trigger 2nd job while 1st active; cancel mid-transcription — 2nd rejected cleanly, 1st aborts in **< 500 ms**).
- **CI lint rule:** grep/lint-fail any PR that calls `contentResolver.loadThumbnail(` directly outside the central `ThumbnailRepository`.

> → Glenn: Pack 9's **< 500 ms abort-latency test** is the first numeric cancellation SLA in any book — it is the acceptance test for Pack 7's `abort_callback` wiring and for the Tagger's M1 guard. The PCM-MD5 invariance test is the tag-write counterpart: "prove you never touched the audio." Both are CI-shaped, not device-shaped — they can run on this VM's hosted runners.

---

## Overlap with sets #22 (Media / FFmpeg / yt-dlp) and #26 (Android Audio / Oboe / Whisper)

### What this book REPEATS (consistent — no action, just confirmation)

| # | Point | Media book (#22) | Audio book (#26) | This book |
|---|---|---|---|---|
| R1 | FFmpeg stream-copy tag edits (`-c copy`, no re-encode) | Pack 2/5 | — | Pack 5 |
| R2 | `+faststart` for M4A/MP4 | Pack 5 | — | Pack 5 |
| R3 | 16 kHz mono WAV as the Whisper prep shape | Pack 6 | Pack 6 | Packs 5–6 |
| R4 | Whisper model ~60 MB Q5_1 sizing | — | Pack 7 (Q5_1 ~60 MB) | Pack 6 |
| R5 | SHA-256 + `.part`/`.tmp` + atomic rename for model delivery | — | Pack 7 | Pack 7 |
| R6 | Single-flight heavy-op guard (M1 shape) | Prompt 3 (Tagger M1 work order) | Pack 7 (migration spec) | Pack 7 |
| R7 | 16 KB ELF align, Feb 1 2027 Play mandate | — | Pack 5/9 | Pack 6 |
| R8 | Tagger does NOT use whisper.cpp (FFmpegKit `whisper` filter) | — | verified in code | Pack 6 is a migration spec, not a description |
| R9 | Tagger Whisper model is FP32 `base.en`, SHA-pinned | — | verified in code | Pack 6's Q5_1 is the *target*, not the current file |
| R10 | No Range resume in the Tagger | — | C11 | Pack 7 demands it |

### What this book CORRECTS (earlier books were wrong)

- **C1 — TYER/TDRC separated.** The media book's changelog item 16 listed TYER/TDRC together in its frame table; this book's Pack 1 table lists them correctly as **TYER = v2.3, TDRC = v2.4**. Small, but the media book's table is now the wrong reference for the Tagger's tag writer.
- **C2 — n_threads = 2, not 4.** The audio book's §11.13 already flagged n_threads=4 as wrong for the Dimensity 6300 — and this book gets it **right**: "Match n_threads to Performance Cores — pass `detectPerformanceCoreCount()` (typically 2 on mid-range 2P+6E phones)". **The audio book's n_threads=4 error is corrected by this book.** The LexiForge LA-M1 finding (n_threads=4 hardcoded and test-locked, `LocalGgufLlmProvider.kt:129`) is unaffected — this book is about Whisper, not the GGUF LLM — but the *principle* is now stated twice, in two books, against the same 2-big-core phone.
- **C3 — Loudness: ReplayGain tags instead of loudnorm normalization.** The media book's loudnorm true-peak is inconsistent inside itself (-1.5 dBTP in Pack 2 vs -1 dBTP in Pack 10). This book **does not resolve that split — it sidesteps it**: Pack 8 stores a `REPLAYGAIN_TRACK_GAIN` / `R128_TRACK_GAIN` tag and never re-encodes. The media book's -1 vs -1.5 dBTP inconsistency is still open as a normalization question; this book's answer is "don't normalize, tag."
- **C4 — The Tagger's B1 "nonexistent Settings download" leg is stale — again.** The audio book already corrected this (the Settings download exists and is wired). This book's Pack 7 delivery checklist assumes a download UI exists to hang Range resume and SHA-256 verification on — in the Tagger it does (`_downloadWhisper`, `settings_screen.dart:1272` on current main — line shifted from the audio book's cited 1335; re-verify on main before citing). The correction holds; the line number drifted.
- **C5 — The CV book's C10 ("ExifReader records TAG_ORIENTATION but rotates no pixels") does not describe Vision's thumbs path.** Vision's native `PhotoThumbs` rotates (see Corrections C-M4). The CV book's claim was about the metadata-read path; it was never a thumbs-path claim, but it reads like one. This book's Pack 4 (guarded loader + rotation) is the correct frame — and Vision already implements it.

### What is GENUINELY NEW (first coverage in any book)

- **N1 — MediaStore `createWriteRequest()` / IS_PENDING / scoped-storage permission matrix (API 30–36)** (Pack 3). The media book was Python-side only; no earlier book named `createWriteRequest`, `IS_PENDING`, or the API 33/34 granular media permissions.
- **N2 — Android-native ExifInterface 1.4.2 in-place edits via `"rw"` FileDescriptor + `ACCESS_MEDIA_LOCATION` / `setRequireOriginal`** (Pack 2). First Android-side EXIF write path in any book (the media book's EXIF was Python `piexif`/mutagen-side).
- **N3 — Guarded `loadThumbnail()` three-tier loader + MMR fallback + `(uri, dateModified, size)` cache keys + `CancellationSignal` + CI lint rule** (Pack 4). Directly addresses Tagger B2 with more precision than the CV book.
- **N4 — LGPL buildconf CI check + MediaCodec for H.264** (Pack 5). First licensing coverage for FFmpeg anywhere.
- **N5 — 6-step atomic tag-write protocol** (cache `.tmp` → verify → commit via `createWriteRequest` → `scanFile`) (Pack 8). First atomic-write protocol for audio tags.
- **N6 — LRC export from Whisper segments; ReplayGain/R128 non-destructive tags; 1000 px / 300 KB cover cap** (Pack 8).
- **N7 — Model delivery with HTTP Range resume + StatFs 2x disk check + SAF user-imported models (magic bytes + SHA-256)** (Pack 7). Range resume was demanded before (Local AI Pack 8); the SAF import path and the 2x check are new.
- **N8 — Abort latency < 500 ms test; synthetic golden fixtures (0.5 s tones, 64×64 EXIF JPEGs) + PCM MD5 invariance test** (Pack 9). First numeric cancellation SLA in any book.
- **N9 — DJ frame preservation (GEOB/PRIV)** (Pack 1). First mention anywhere.
- **N10 — `mediaProcessing` FGS type for batch transcription (API 34+)** (Pack 6). First mention anywhere.
- **N11 — Silero VAD named** (Pack 6). First named VAD model in any book.
- **N12 — `setRequireOriginal` GPS path** (Pack 2). First mention anywhere.

### What this book does NOT cover (still open after this set)

- **yt-dlp / cookies / bot-wall:** the book never names `--cookies` / `--cookies-from-browser` / Netscape `cookies.txt`, and its bot-wall coverage is absent (no PO token, no player clients, no per-device/IP flagging — Glenn's observed failure mode). The media book's shallow bot-wall coverage is **not** deepened here. The Tagger's IMPORT COOKIES.TXT (PR #14) remains the only concrete cookies implementation in any repo.
- **Oboe:** zero Oboe mentions in the full read (grep-confirmed — no `Oboe` hits in the extraction). The audio book remains the only Oboe source; this book's Whisper capture is `AudioRecord`-side, not Oboe-side.
- **Media3 / ExoPlayer:** not named. The Tagger's `just_audio` + `audio_service` stack and TCS's audio engine are untouched by this book.
- **The media book's -1 vs -1.5 dBTP split** is sidestepped, not resolved (see C3).

---

## Corrections verified against Glenn's code (5 Dec 2026)

### C-M1 — Tagger still imports LEGACY `android.media.ExifInterface` (Pack 2 contradiction)

- `ExifOrientation.kt:8` and `StorageBridge.kt:16` both import `android.media.ExifInterface` — the deprecated platform class Pack 2 says not to use. The rotation helper itself (`applyExifRotation`, `StorageBridge.kt:480`) is sound; only the import is legacy. **Fix shape:** migrate both files to `androidx.exifinterface:exifinterface:1.4.2` (verified real, stable 3 Dec 2025). Vision already uses the AndroidX import (`MetadataBridge.kt:9`, `ExifOps.kt`) — copy Vision's import, not the book's snippet.

### C-M2 — Tagger's IS_PENDING pattern is ALREADY BUILT (Pack 3, half)

- `exportPhotoToPictures` (`StorageBridge.kt`, ~:390–410) inserts with `IS_PENDING = 1`, writes bytes, flips `IS_PENDING = 0`, and **deletes the pending row on failure** — exactly Pack 3's atomic-creation pattern. **Missing half:** `createWriteRequest()` — **zero hits** anywhere in the Tagger (and zero in every other repo). The Tagger's MediaStore writes are inserts of its own files (`addToMediaStore` MethodChannel path); it never edits 3rd-party media, so `createWriteRequest` is a future-capability question (batch tag edits on files the user already owns), not a live gap.

### C-M3 — Tagger B2, re-verified with more precision (Pack 4)

- **Two raw `loadThumbnail` sites, both unguarded in the same way:** `StorageBridge.kt:356` (`loadPhotoThumbnail`) and `:512` (`loadArtwork`) — both `contentResolver.loadThumbnail(uri, Size(edge, edge), null)`, no `CancellationSignal`, no try/catch beyond a bare `catch (_: Exception) {}`.
- **The fallback exists but is split across the two sites:** `:356` falls back to `decodeSampled` + `applyExifRotation` (rotation on the fallback path); `:512` falls back to `MediaMetadataRetriever.embeddedPicture` (`StorageBridge.kt:17` import, `:516` use) with **no rotation on either path**. So Pack 4's three-tier shape (OS thumb → MMR fallback → rotation) is **split in half across two functions** — the photo path has rotation but no MMR; the artwork path has MMR but no rotation.
- **Dart side:** `storage_client.dart` `loadPhotoThumbnail(uri, {size = 256})` — default 256 px, not the book's 512. Bounded, but the book's 512 default and `(uri, dateModified, size)` cache keys are not implemented (no cache keying visible on the Tagger's thumb path).
- **Work order (Pack 10 Prompt 1, verbatim):** "Audit all loadThumbnail call sites across the codebase and route them through one ThumbnailRepository with Size(512, 512) bounds, runCatching, MediaMetadataRetriever fallback, and (uri, dateModified, size) cache keys." That prompt **is** the B2 fix, with rotation added on the MMR leg.

### C-M4 — Vision's thumbs path ALREADY implements Pack 4 (B2 re-verification)

- **`PhotoThumbs.kt` rotates.** `applyOrientation` (full 1–8 matrix handling, `rotatedSize` at :49) is called in `decodeThumbnail` (:97), wired through `MediaPipeline.decodePhotoThumb` (`MediaPipeline.kt:295`), with sampled decode, a 64 MB source cap, and JPEG-85 output. Landed in commit `897061b` ("MP5 native thumbnails + 2C Flutter device suite green on Moto G"), tested in `ThumbsDeviceTest.kt` and `CorruptImageStrictLegacyGraphicsTest.kt`.
- **Vision's Dart side implements the book's cache-key rule exactly:** `thumb_store.dart` `cacheKey` = `(sourceId, sizeBytes, modifiedMs, maxDimension)` — the book's `(uri, dateModified, size)` rule, plus dimension. `_dedupe` is a single-flight in-flight map (the book's single-flight Mutex, Dart-side). Defaults: `maxDimension = 256`, `maxSourceBytes = 64 MB` — matching the native pipeline (`MediaPipeline.kt:54–55`).
- **What Vision does NOT have:** zero `loadThumbnail` / `MediaStore` / `createWriteRequest` hits — Vision decodes local files directly, never via MediaStore. No `CancellationSignal` on the thumb path (in-flight dedupe exists, but a scrolled-past decode is not cancelled). **Consequence for the audit:** the CV book's C10 ("ExifReader records TAG_ORIENTATION but rotates no pixels") does **not** hold on Vision's grid thumbs path — the grid goes through `library_pipeline.dart:90 thumbnailFor` → `ThumbStore.fetchPhoto` → `PhotoThumbs.decodeThumbnail` with rotation. **Re-verify B2 against the current native thumbs path before re-filing it as fully open against Vision.** B2 remains live as a **Tagger** finding (C-M3), not a Vision finding.
- **Vision's exifinterface pin is 1.4.1** (`app/android/app/build.gradle.kts:65`, `native/vision-android/build.gradle.kts:28`) — one minor behind the book's verified 1.4.2. Trivial bump.

### C-M5 — The Tagger ships FFmpegKit `full+gpl` — and that is CONSISTENT with its license (Pack 5)

- `pubspec.yaml:71` — `ffmpeg_kit_extended_config: type: "full", gpl: true`; `ffmpeg_kit_extended_flutter: ^0.6.2` (`pubspec.yaml:17`). AGENTS.md:7 confirms `full`+`gpl`; boot log: "FFmpeg armed: 534 filters registered (full+gpl)"; AGENTS.md:80 notes the ~40 MB-per-ABI size cost.
- **The repo is PUBLIC and GPLv3-licensed** (LICENSE = GPL v3; `gh repo view` → `visibility: PUBLIC`, `license: GNU General Public License v3.0`). Pack 5's LGPL rule ("bundling GPL libx264 triggers GPLv3 across your app") therefore **does not indict the Tagger** — the app is already GPLv3, and the GPL build is deliberate.
- **The rule bites everywhere else.** No other Glenn repo bundles FFmpegKit today (TCS: zero ffmpeg hits in `src/` or `docs/`; LexiForge: no FFmpeg surface; Vision: no FFmpeg surface; MemoirForge: no FFmpeg surface). If any of them adopts FFmpegKit, the choice is LGPL build + MediaCodec for H.264, or the app inherits GPLv3. Record the decision now.
- **Related:** the media book said AV1 (libsvtav1) is UNVERIFIED in `ffmpeg_kit_extended_flutter`. The `full+gpl` build's filter count (534) is confirmed at boot, but libsvtav1 presence is still unverified — the book's LGPL check (`ffmpeg -buildconf`) is the way to settle it, and it runs on-device or in CI, not from this VM.

### C-M6 — MemoirForge: the onset monitor IS Pack 6's capture shape; whisper.cpp is NOT built

- **Zero `whisper` hits** in MemoirForge `android/` or `docs/` (checked on main `d73a788`). The audio book's examples naming MemoirForge (`com.sovereign.memoirforge`) for whisper.cpp dictation are aspirational — whisper.cpp is spec, not code.
- **What IS built:** `AndroidVoiceOnsetMonitor.kt` — a real `AudioRecord` at **16,000 Hz, `CHANNEL_IN_MONO`, `PCM_16BIT`** (`getMinBufferSize(16_000, …)`), RMS gate (threshold 2200, 4 consecutive voiced 32 ms frames ≈ 128 ms), `AcousticEchoCanceler` attached. That is Pack 6's capture shape — with two deltas: the source is `VOICE_COMMUNICATION` (not the book's `VOICE_RECOGNITION`), and the AEC is **intentional** (the orb listens while speaking — echo cancellation is the feature, not the distortion the book warns about). The monitor is an onset detector, not the ASR feed; the book's VOICE_RECOGNITION advice applies to the ASR feed, not to this gate.
- **STT is platform, not Whisper:** `AndroidVoiceEngines.kt` — `AndroidVoiceSttEngine` uses `SpeechRecognizer.createOnDeviceSpeechRecognizer` (API 33+, on-device) fed by a recorded clip via `ParcelFileDescriptor` pipe. Same platform-STT shape as LexiForge; no whisper.cpp, no VAD model, no pre-roll, no hangover on the onset gate.
- **Zero MediaStore / ExifInterface / `loadThumbnail` hits** in MemoirForge. Packs 1–4 do not apply there today (no media library); **Packs 6–7 are the dictation migration spec**, same as for the Tagger.

### C-M7 — LexiForge: still zero AudioRecord, zero mic FGS (re-confirmed)

- Grep of `app/src/main` on the current verify-clone (handbook branch off main, code identical to main for these paths): **zero** `AudioRecord`, zero `FOREGROUND_SERVICE`, zero `foregroundServiceType` hits. The audio book's finding stands: platform STT only, no mic foreground service. Packs 6–7 do not apply to LexiForge's shipped code; the Local AI book's Pack 8 downloader (Range resume + SHA-256 + 1.5x) is the LexiForge-relevant delivery spec, and Pack 7's 2x check now competes with it (see §E3).

### C-M8 — Tagger Whisper engine, line numbers drifted (re-verify before citing)

- `WhisperFfmpegEngine` filter line is now `speech_to_text.dart:131` (`'whisper=model=${escapeFilterValue(modelPath)}'` — was :162 in the audio book's notes). `_downloadWhisper` is now `settings_screen.dart:1272` (was :1335). `WhisperModel.expectedSha256 = 'a03779c86df3323075f5e796cb2ce5029f00ec8869eee3fdfb897afe36c6d002'` at `whisper_model.dart:18`; `isReady()` at :37; `installVerifiedPart` at :95. **Cite the current numbers; the audio book's are stale.**
- The Tagger's model remains FP32 `base.en` (`ggml-base.en.bin`, 147,964,211 B) vs this book's Q5_1 ~60 MB target. Whether the FFmpegKit `whisper` filter accepts Q5_1 is still unverified — same open question as the audio book.

### C-M9 — TCS: zero multimedia surface in this book's scope

- Zero `ffmpeg` / `MediaStore` hits in TCS `src/` or `docs/` (main now `f60e30e`, PR #40 merged). The Oboe boundary exists, the APK shell does not (per the audio book) — and this book adds nothing to either, because it never mentions Oboe. TCS fit for this book is light: Pack 8's loudness section (ReplayGain/R128 tags) is adjacent to the DAW's mastering chain, and Pack 9's synthetic-fixture pattern is adjacent to the audio engine's test needs — but neither is a TCS work order as written.

---

## Book-internal errors (do not paste as written)

- **E1 — The 10th Golden Rule is numbered "0."** Pack 10 §5 lists rules 1–9, then **"0. Test with synthetic golden fixtures and PCM MD5 invariance…"** — a typo for "10." The rule itself is sound; the numbering is wrong. (Same family as the media book's internal inconsistencies — these books' numbering needs a proofread pass before quoting.)
- **E2 — NDK floor: r28+ here vs r27+ in the audio book.** This book says "Compile whisper.cpp with NDK r28+ / `-Wl,-z,max-page-size=16384`". The audio book said NDK r27+ is the floor. Both are defensible: NDK r28 made 16 KB the default for 64-bit; r27 needs the flag. The Gradle/KTS book's rule (r27 **with the flag**, or r28+ default) reconciles them. Do not silently pick one — cite the flag, not the version.
- **E3 — StatFs disk check: 2x here vs 1.5x in the Local AI book.** Pack 7: `StatFs.availableBytes >= modelBytes * 2`. Local AI Pack 8: 1.5x free-space check. For the Tagger's 141 MB Whisper model that is 282 MB vs 212 MB; for LexiForge's PRO model the gap is larger. The two books disagree; Glenn's call (Decisions D5).
- **E4 — `detectPerformanceCoreCount()` is not a real Android API.** Pack 6 says "Pass `detectPerformanceCoreCount()` (typically 2 on mid-range 2P+6E phones)". No such public API exists. The real approach is reading `/sys/devices/system/cpu/cpu*/topology` (core siblings / capacity) or using `Runtime.availableProcessors()` with a big-core heuristic — or hardcoding 2 for the Dimensity 6300, which is what the LexiForge LA-P1 fix does. Treat the book's function name as pseudo-code.
- **E5 — Loudnorm sidestep, not resolution.** See Overlap §C3: the book never states a loudnorm true-peak target, so the media book's -1 vs -1.5 dBTP split is untouched. If the Tagger ever normalizes (rather than tagging ReplayGain), the split still needs a decision.
- **E6 — The book's Pack 6 model pick (Q5_1 ~60 MB) is unverified against the FFmpegKit `whisper` filter.** Same open question as the audio book: the Tagger's FP32 `base.en` is what the filter is proven to load. Do not swap models on the book's say-so; verify Q5_1 loads through the filter first (device-side).

---

## Pack 10 — Gallery, Decoder & Index

**4 blueprints:** (1) Central Guarded Thumbnail Loader; (2) Atomic MediaStore Batch Tagger; (3) Cancellable Whisper JNI + Mutex Guard; (4) Synthetic Golden Media CI Suite. (Blueprints 1–3 are the copy-paste agent prompts below; blueprint 4 is Pack 9's fixture suite.)

**22-row decoder (counted):**

| When you want to… | Call it this (exact API / spec) | Pack |
|---|---|---|
| Maximize MP3 tag & cover compatibility | ID3v2.3 (UTF-16 + APIC type 3) | 1 |
| Store album art inside FLAC files | METADATA_BLOCK_PICTURE Vorbis block | 1 |
| Edit JPEG EXIF without losing quality | ExifInterface 1.4.2 via "rw" FD | 2 |
| Read unredacted GPS from 3rd-party photos | ACCESS_MEDIA_LOCATION + setRequireOriginal | 2 |
| Request 1-tap consent to edit 50 songs | MediaStore.createWriteRequest(cr, uris) | 3 |
| Hide half-written media from Gallery | IS_PENDING = 1 → write → IS_PENDING = 0 | 3 |
| Avoid Play's All-Files-Access rejection | Scoped MediaStore + SAF tree URI | 3 |
| Stop loadThumbnail() crashing on OEMs | Central guarded loader + MMR fallback | 4 |
| Invalidate cached art after tag edits | Cache key (uri, dateModified, size) | 4 |
| Read media streams cleanly in code | ffprobe -print_format json -show_streams | 5 |
| Update tags/art with zero audio loss | ffmpeg -c copy (stream copy remux) | 5 |
| Make M4A/MP4 seek instantly | -movflags +faststart (front moov) | 5 |
| Keep commercial FFmpeg builds LGPL-only | Verify no --enable-gpl in -buildconf | 5 |
| Capture clean mic audio for Whisper | VOICE_RECOGNITION, 16 kHz mono PCM16 | 6 |
| Stop Whisper hallucinating on silence | VAD chunking (energy / Silero gate) | 6 |
| Cancel a running native whisper_full() | params.abort_callback + std::atomic<bool> | 7 |
| Prevent Whisper + FFmpeg OOM collision | Single-flight Mutex heavy-op guard | 7 |
| Prevent truncated Whisper model crashes | Resumable .tmp + SHA-256 + atomic rename | 7 |
| Match track loudness non-destructively | ReplayGain / EBU R128 (ebur128) | 8 |
| Export Whisper segments as karaoke text | Sidecar .lrc ([mm:ss.xx]) or .srt | 8 |
| Prove tagger never altered audio samples | PCM MD5 invariance (ffmpeg -f md5 -) | 9 |
| Prevent rogue unguarded thumbnail calls | CI grep/lint rule for loadThumbnail( | 9 |

**4 copy-paste agent prompts (Pack 10 §4):**
1. **Central Guarded Thumbnail Loader** — "Audit all loadThumbnail call sites across the codebase and route them through one ThumbnailRepository with Size(512, 512) bounds, runCatching, MediaMetadataRetriever fallback, and (uri, dateModified, size) cache keys."
2. **Atomic MediaStore Batch Tagger** — "Refactor audio tag writing to stage into cache .tmp, normalize cover art to ≤ 1000 px JPEG, re-parse to verify integrity, commit via MediaStore.createWriteRequest(), and trigger MediaScannerConnection.scanFile()."
3. **Cancellable Whisper JNI + Mutex Guard** — "Wire whisper_full_params.abort_callback to a std::atomic<bool> exposed via requestAbort(), call it on coroutine cancellation, and guard all Whisper/FFmpeg work behind a single-flight Mutex with a < 500 ms abort test."
4. **Synthetic Golden Media CI Suite** — "Add an offline pytest/JUnit suite that synthesizes 0.5 s FLAC/MP3/WAV fixtures via FFmpeg, verifies Unicode tag + cover-art round-trips, and asserts identical PCM MD5 hashes before and after tagging."

**10 Golden Rules (Pack 10 §5 — note rule 10 is mis-numbered "0." in the book, see §E1):**
1. Default MP3 writes to ID3v2.3 (UTF-16); preserve unknown DJ frames.
2. Never re-encode pixels or audio just to edit tags: ExifInterface 1.4.2 in-place, FFmpeg `-c copy`.
3. Batch MediaStore writes with `createWriteRequest()`; use IS_PENDING for atomic new files.
4. Guard every `loadThumbnail()` call in one repository; bound decode ≤ 512 px; MMR fallback.
5. Use VOICE_RECOGNITION 16 kHz mono PCM for Whisper; gate dead air with VAD.
6. Wire native `abort_callback` to coroutine cancellation; never let cancelled JNI work burn CPU.
7. Serialize heavy native work with a single-flight Mutex.
8. Stage, verify, and atomically rename model downloads & tag edits; check SHA-256 and audio headers before replacing working files.
9. Audit FFmpeg build flags for LGPL compliance; zero `--enable-gpl` in commercial apps; offload H.264 to MediaCodec.
10. Test with synthetic golden fixtures and PCM MD5 invariance; prove zero audio corruption and < 500 ms cancel latency on every PR.

---

## Decisions for Glenn

- **D1 — Tagger B2: build the central ThumbnailRepository?** Pack 10 Prompt 1 is the work order; the two sites (`StorageBridge.kt:356`, `:512`) and the split fallback (rotation on one leg, MMR on the other) are the exact gap. Vision's `ThumbStore` + `PhotoThumbs` is the in-house reference implementation. *Recommend yes — this is B2's fix, and it is small.*
- **D2 — Tagger ExifInterface migration: legacy → AndroidX 1.4.2?** Two files (`ExifOrientation.kt:8`, `StorageBridge.kt:16`). Trivial, no behavior change. *Recommend yes, fold into the B2 PR.*
- **D3 — `createWriteRequest()` batch consent for the Tagger?** Zero hits anywhere; the Tagger only inserts its own files today. Building it is the precondition for batch tag edits on user-owned files (Pack 8's six-step protocol, step 5). *Recommend yes as the follow-up to D1 — Pack 3 + Pack 8 are one work order.*
- **D4 — Whisper migration: FFmpegKit filter → whisper.cpp JNI, or stay?** Packs 6–7 are a migration spec for both the Tagger and MemoirForge. The migration buys VAD-gated capture, `abort_callback` cancellation, and Q5_1 (~60 MB vs 141 MB FP32) — but it is a new native engine, not a patch. *Recommend: decide the shape first (M1 guard + abort test are engine-agnostic and can land before any migration).*
- **D5 — Disk-space rule: 2x (this book) or 1.5x (Local AI Pack 8)?** The books disagree. For the Tagger's 141 MB model: 282 MB vs 212 MB. *Recommend 2x — the stricter rule costs nothing on a phone with room and fails safe on one without; record it so the next book doesn't re-litigate it.*
- **D6 — FFmpegKit build policy per repo: LGPL everywhere except the Tagger?** The Tagger is GPLv3 and ships `full+gpl` deliberately. Every other repo that ever adopts FFmpegKit must use the LGPL build + MediaCodec, or inherit GPLv3. *Recommend: record "Tagger = GPL build, all other apps = LGPL build" as a standing rule.*
- **D7 — Q5_1 model swap for the Tagger: verify before adopting?** The book's Q5_1 pick is unverified against the FFmpegKit `whisper` filter. *Recommend: device-side verification first (does the filter load Q5_1, same accuracy on Glenn's voice?) — do not swap on the book's say-so.*
- **D8 — MemoirForge dictation: whisper.cpp JNI, or stay on platform STT?** The onset monitor already matches Pack 6's capture shape; the STT leg is platform on-device SpeechRecognizer. Pack 7's abort/Mutex/Range/SAF-import shape is the migration spec. *Recommend: MemoirForge's WO-005 remediation decides — if dictation is in WO-005's scope, Packs 6–7 are its spec; if not, defer.*
- **D9 — Tag-artist splitting: adopt the book's `/` rule?** Pack 1 warns against `/` ambiguity (e.g. `AC/DC`) when splitting artists. Sentinel already handles `ft.`/`&` splitting; `/` is a new edge. *Recommend: add `AC/DC` to the Sentinel test fixtures; no policy change until a real file hits it.*
- **D10 — Loudnorm: tag ReplayGain (this book) or normalize (media book)?** This book says tag, don't normalize; the media book's -1 vs -1.5 dBTP split is still open. *Recommend: tag-only (ReplayGain/R128) — non-destructive, reversible, and it makes the dBTP split moot for the Tagger.*

---

## Placement plan

**Branch:** `docs/handbooks-multimedia-mediastore-ffmpeg-whisper-10pack-2026-12-04` off `origin/main`, PDF under `docs/handbooks/` + README index entry, draft PR, blob-verified on the remote (same flow as sets #42–#46). **Do not place yet — ingest and plan only; placement is the parent's call.**

| Repo | Placement | Why |
|---|---|---|
| Sovereign Tagger | **Draft PR** | Strongest fit: B2 work order (Pack 4), ExifInterface migration (Pack 2), `createWriteRequest` + six-step tag protocol (Packs 3/8), Whisper migration spec (Packs 6–7), LGPL rule as the license record (Pack 5). |
| Vision Engine | **Draft PR** | Pack 4 reference implementation lives here (`PhotoThumbs` + `ThumbStore`); exifinterface 1.4.1 → 1.4.2 bump; `CancellationSignal` gap on the thumb path. |
| Sovereign-MemoirForge | **Draft PR** | Packs 6–7 are the dictation migration spec; onset monitor already matches Pack 6's capture shape. First multimedia book for this repo. |
| Sovereign-LexiForge | **Draft PR** | Pack 7 delivery rules (Range resume, 2x vs 1.5x) compete with Local AI Pack 8's downloader spec; Pack 6's n_threads=2 correction reinforces LA-M1's fix direction. |
| HuntingDog | **Draft PR** | MediaStore/EXIF/thumbnail rules apply to the field-vault photo path; no Whisper surface yet, but the capture + VAD shape is relevant to the voice orb. |
| Sovereign Atlas Engine | **Draft PR** | EXIF/GPS + MediaStore rules apply to the atlas photo/pin path; LGPL rule as the license record (Atlas already carries the Meshtastic licensing blocker — same family of decision). |
| IndiOSINT | **Draft PR** | EXIF/GPS + `setRequireOriginal` apply to the evidence-photo path; LGPL rule as the license record. |
| Pathfinder God | **Short load only** | No media surface (hub is JSON/.db; the GM map is a non-georeferenced fantasy grid). Pack 9's synthetic-fixture + CI pattern is the only transferable piece. |
| Toxic Creationz Studio | **Short load only** | Zero FFmpeg/MediaStore surface; Oboe not mentioned in the book. Pack 8 loudness + Pack 9 fixtures are adjacent, not work orders. |
| Godot4 Asset Vault | **Short load only** | No Android media surface. Pack 9's fixture/CI pattern (synthetic golden media, hash invariance) transfers to asset-pipeline QA. |
| Recovery-for-All | **Short load only** | No media surface. Pack 3's scoped-storage permission matrix is the only transferable piece (Flutter file access on Android). |
| Council overlay (`~/workspace/council-overlay/docs/handbooks/`) | **Local copy** | Same as prior sets — reference copy alongside the other handbooks. |

**Audit restart (per Glenn's standing instruction):** load these notes into the Tagger, Vision, MemoirForge, LexiForge, HuntingDog, Atlas, and IndiOSINT side chats with a fresh read-only adversarial deep-audit track against the new findings — sequenced around open work, never re-auditing closed items, Glenn sole merge authority. **Vision B2 note for the audit:** re-verify B2 against the current native thumbs path (`PhotoThumbs.kt:97`, `ThumbStore.cacheKey`) before re-filing it as fully open — the native path rotates; the Tagger's two `loadThumbnail` sites are where B2 lives now.

---

## Verification log (5 Dec 2026)

- PDF extracted in full (12 pp, 564-line extraction at `~/workspace/research_notes/.scratch/multimedia-extract.txt`); both prior notes read in full (ffmpeg 1,343 lines; audio 1,377 lines).
- ExifInterface 1.4.2 verified live (developer.android.com: stable 1.4.2, released 3 Dec 2025; 1.5.0-beta02 in beta Nov 2026).
- Tagger (`~/workspace/sovereign_tagger_audit`, main `de0942a`): `loadThumbnail` at `StorageBridge.kt:356` and `:512`; MMR import `:17`, use `:516`; legacy ExifInterface imports `ExifOrientation.kt:8`, `StorageBridge.kt:16`; zero `createWriteRequest`/`IS_PENDING`-write hits (IS_PENDING present only in `exportPhotoToPictures`); `ffmpeg_kit_extended_flutter: ^0.6.2`, `pubspec.yaml:71` `gpl: true`, `type: "full"`; repo PUBLIC, GPLv3; `WhisperModel.expectedSha256` `whisper_model.dart:18`, `isReady()` `:37`; filter line `speech_to_text.dart:131`; `_downloadWhisper` `settings_screen.dart:1272`.
- Vision (`~/workspace/vision-engine`, clone HEAD `d9d363e`, main `4d08677`): `PhotoThumbs.kt:97` `applyOrientation`, `rotatedSize` `:49`; `MediaPipeline.kt:295` wiring; `thumb_store.dart` `cacheKey` (sourceId, sizeBytes, modifiedMs, maxDimension), `_dedupe` single-flight; exifinterface 1.4.1 in both build files; zero `loadThumbnail`/`MediaStore`/`createWriteRequest` hits.
- MemoirForge (`~/workspace/repos/Sovereign-MemoirForge`, main `d73a788`): zero `whisper` hits in `android/`/`docs/`; `AndroidVoiceOnsetMonitor.kt` AudioRecord 16 kHz mono PCM16, `VOICE_COMMUNICATION`, RMS 2200, 4-frame gate, AEC attached; `AndroidVoiceEngines.kt` platform on-device `SpeechRecognizer` (API 33+); zero MediaStore/ExifInterface/`loadThumbnail` hits.
- LexiForge (`~/workspace/sovereign-lexiforge-docs/verify-clone`, handbook branch off main): zero `AudioRecord` / `FOREGROUND_SERVICE` / `foregroundServiceType` hits in `app/src/main`.
- TCS (`~/workspace/toxic-creationz-studio`, main `f60e30e`): zero `ffmpeg`/`MediaStore` hits in `src/`/`docs/`.
- Extraction grep: zero `Oboe` hits; zero `--cookies`/`cookies.txt`/PO-token hits (bot-wall/cookies not covered by this book).
