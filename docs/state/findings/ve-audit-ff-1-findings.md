# Vision-Engine FFmpeg / media-pipeline audit — FFmpeg handbook lens (Pack 1–4) — 2026-12-04

**Head:** main `b5d0af0` ("docs: reconcile audit 2026-12-04 (S5 merged, MP8, counts, B160V) (#18)")
**Lens:** Media Processing & FFmpeg Master Handbook notes, `~/workspace/research_notes/ffmpeg-master-handbook-notes.md` (505 lines, undated; Pack 1 remux/codecs, Pack 2 audio/ID3, Pack 3 video filters/GPU/HLS, Pack 4 gallery + 13-row decoder + Top 8 Golden Rules). Vision-Engine application per the notes: Pack 3 §2 thumbnails + contact sheets; Pack 1 remux for renames that change containers.
**Method:** read-only. Worktree `~/workspace/ve-audit-ff-1` (detached at `b5d0af0`). No file modified, nothing cloned/fetched/pushed. Every claim verified by reading the file at head or by grep; two external facts (the fork's GPL variant, package:image's JPEG orientation behavior) verified against pub.dev documentation, cited below.
**Verdict: 0 BLOCKER / 0 MAJOR / 4 MINOR new findings.** All four are in the one place in this repo that actually runs FFmpeg — the Flutter slideshow MP4 export — plus one stale dependency comment. The native thumbnail pipeline is clean under this lens, the remux question is checked-clean, and most of the handbook (audio, HLS, contact sheets, NVENC) correctly has no call site here.

## What media processing actually exists (established first)

- **One FFmpeg call site in the whole repo:** `app/lib/features/slideshow/slideshow_service.dart:115` — `FFmpegKit.execute(command)` in `buildMp4` (photos → MP4 via an image sequence). No other `FFmpegKit` / `ffmpeg_kit` usage in `app/` or `packages/`; no ffmpeg use in `tools/` or Python.
- **GIF export is NOT ffmpeg:** `buildSlideshow` (`slideshow_service.dart:18-70`) builds the GIF with the Dart `package:image` (`encodeGif`, `copyResize`) — no `palettegen`/`paletteuse` involved, because no ffmpeg is involved.
- **Native thumbnails are Android APIs, not ffmpeg:** `VideoFrames.kt` (`MediaMetadataRetriever.getFrameAtTime`, `OPTION_CLOSEST_SYNC`) and `PhotoThumbs.kt` (`BitmapFactory` + `createScaledBitmap` + `applyOrientation`). No ffmpeg binary on the native side at all.
- **Renames never touch a container:** all three rename implementations are strict leading-prefix strips in the same directory — Python `src.with_name(stripped_name)` (`rename_camera_prefixes.py:212`), Dart parent + stripped name (`packages/rename_core/lib/src/plan.dart`, `stripLeadingPrefix`), native `Prefix.kt:23` ("The remainder is preserved verbatim (`_HDR`, `_BURST`, extension)"). No rename path can change an extension, so Pack 1 remux has no call site in Vision-Engine.

## New findings

### FFM-1 — MINOR — MP4 export has no `-movflags +faststart`: the moov atom stays at the end of the file

- **File:** `app/lib/features/slideshow/slideshow_service.dart:111-114` — the command ends `'-c:v libx264 -pix_fmt yuv420p $outPath'`. No `-movflags` anywhere in the repo (grep: 0 hits).
- **Handbook rule:** decoder row 2 ("MP4 waits for full download before playing on web → add `-movflags +faststart`"); Golden Rule 3 ("Always yuv420p + faststart"); Pack 1 §1.2 recipe 2/3 (both end `-movflags +faststart`).
- **Evidence:** the yuv420p half of Golden Rule 3 IS present (`-pix_fmt yuv420p`, `:114`) — the faststart half is not. The exported MP4's moov atom sits at the end of the file, so a player must fetch the whole file (or seek to the end) before playback starts. Local playback from the file works, which is why this is MINOR, not MAJOR — but the export's whole purpose is a shareable slideshow file, and every share/playback path (messaging apps, web, gallery players that stream) pays the full-download wait the flag exists to remove.
- **Fix shape:** add `'-movflags', '+faststart'` to the argument list (after PR #15 lands, in its `command` list — the flag is an output option, position before the output path is correct).
- **PR plan:** one PR, `fix(flutter): faststart + non-interactive flags on MP4 export` (folds FFM-1 + FFM-2; FFM-3 is the same file, same area) — `slideshow_service.dart` only (+ a unit test asserting the built argument list contains `-movflags +faststart`, `-nostdin`, `-y` — see the QA track's note on testing command construction without running ffmpeg). Laptop verify: `flutter test` in `app/` + on-device MP4 export on the B160V, then `ffprobe -show_format` on the output confirming the moov position / instant playback start. **Not covered by PR #15** — its diff was grepped for `faststart|nostdin|hide_banner|crf`: zero hits. **Not in the Dec-4 audit** — B1's companion list (framerate, arg-list, `-y`, scale/pad, log tail) does not include faststart.

### FFM-2 — MINOR — MP4 export has no `-nostdin` / `-hide_banner`: the automation-safe half of the command is missing

- **File:** `app/lib/features/slideshow/slideshow_service.dart:111-115` — the command is built with no `-nostdin`, no `-hide_banner`, no `-loglevel`.
- **Handbook rule:** decoder row 4 ("FFmpeg freezes inside Python/bash batch loops → add `-nostdin -y -hide_banner`"); Pack 1 §1.4 ("always include `-nostdin` so FFmpeg never hangs waiting on keyboard input"); Golden Rule 7 ("Use `-nostdin` in Scripts").
- **Evidence:** PR #15 (open draft) fixes the `-y` third of row 4 (overwrite prompt) and moves the command to `executeWithArguments`, which removes the shell-injection half of the problem — but the `-nostdin` half is still missing, on main and in the PR. With FFmpegKit the stdin risk is narrower than in a shell loop (there is no TTY), but it is not zero: any ffmpeg read from stdin — an unexpected interactive prompt, a corrupt input that triggers a confirmation — blocks the awaited session with no timeout (see FFM-3) and no recovery except killing the app. `-hide_banner` is the companion: PR #15 surfaces the ffmpeg log tail in the UI, and the banner lines are noise in exactly that tail.
- **Fix shape:** add `'-nostdin', '-hide_banner'` (and `-loglevel warning` to taste) to the argument list alongside PR #15's `-y`.
- **PR plan:** fold into the FFM-1 PR (same file, same argument list). Laptop verify: `flutter test` + on-device export. **Not covered by PR #15** (grep-confirmed above) and **not in the Dec-4 audit**.

### FFM-3 — MINOR — The ffmpeg session await is unbounded: no timeout, no cancel, no statistics callback

- **File:** `app/lib/features/slideshow/slideshow_service.dart:115` — `final session = await FFmpegKit.execute(command);` with no timeout wrapper, no `FFmpegKit.cancel()` anywhere in `app/lib/` (grep for `cancel` in `app/lib/features/slideshow/`: 0 hits; `timeout`: 0 hits), and no cancel affordance on the slideshow screen. The `finally` that deletes the temp dir (`:126-128`) only runs if the await returns.
- **Handbook rule:** Template A (Pack 4 §3) — "Always pass `-nostdin -hide_banner` and enforce a timeout." The `-nostdin` half is FFM-2; this is the timeout half.
- **Evidence and honest scope:** post-PR-#15 the hang scenarios are narrow (the overwrite prompt is gone with `-y`; the stdin read is FFM-2's `-nostdin`), so this is MINOR, not MAJOR — but the session is still unbounded: a corrupt input, a pathological frame count, or a hung encoder leaves the UI on a `_running` screen with no progress (Graphics audit G-1) and no way out short of killing the app, and the temp dir is never cleaned in that path. The statistics callback (`FFmpegKitConfig.enableStatisticsCallback`) is also unwired — it is the mechanism that would feed a determinate progress meter for G-1's Template C fix, but the handbook prescribes *how* to build a meter, not that one must exist, so the missing callback is noted here as the mechanism, not filed as its own defect (G-1 already owns the UI gap).
- **Fix shape:** expose a cancel (screen cancel button → `FFmpegKit.cancel()`, receipt reports `cancelled`, temp dir deleted in `finally` as today) and/or a watchdog that cancels after a bounded multiple of the expected encode time. Do NOT add a fixed `sleep`-based wait anywhere — the cancel must be event-driven.
- **PR plan:** one PR, `fix(flutter): cancellable MP4 export` — `slideshow_service.dart` + `slideshow_screen.dart` (+ widget test: cancel mid-export asserts the receipt reports cancelled and the temp dir is gone). Laptop verify: `flutter test` + on-device export of a large photo set, cancel mid-run, confirm the app stays responsive. **Not covered by any open PR** (PR #15 touches the command, not cancellation) and **not in any prior audit**.

### FFM-4 — MINOR (docs) — Stale dependency comment misstates which native FFmpegKit binary is pinned

- **File:** `app/android/build.gradle.kts:5-9` — "// ffmpeg_kit_flutter 6.0.3 pins ffmpeg-kit-https:6.0-2. The index lists it under Maven Central, but repo.maven.apache.org currently serves 404 for that path; Google's Maven Central mirror serves the exact pinned POM/AAR …"
- **Evidence the comment is stale:** ADR-009 (`blueprints/decisions/ADR-009-phase4-4c-v2.md:16`) records the swap on 2026-11-27 to `ffmpeg_kit_flutter_new 5.0.0` (v2 embedding). The fork's own pub.dev documentation for the base package states `ffmpeg_kit_flutter_new` is the **Full GPL** variant — "every supported library, including the GPL codecs" — and its changelog states "Android uses `com.antonkarpenko:ffmpeg-kit-full-gpl:2.3.0`". The pinned native binary is therefore **ffmpeg-kit-full-gpl:2.3.0**, not ffmpeg-kit-https:6.0-2.
- **Why it matters (not just a typo):** the https variant does NOT include libx264 (x264/x265/xvidcore/vid.stab are GPL-only — the fork's own "Choosing a package" table says so, and the upstream package table agrees: https = `gmp gnutls` only). Anyone reading this comment would wrongly conclude `-c:v libx264` cannot work in this app — the exact question this audit had to answer from pub.dev instead of from the repo. The comment is the repo's only record of which native binary ships, and it names the wrong one.
- **Fix shape:** rewrite the comment to name the fork (`ffmpeg_kit_flutter_new 5.0.0`, locked in `app/pubspec.lock`) and its Android AAR (`com.antonkarpenko:ffmpeg-kit-full-gpl:2.3.0`), and re-verify whether the Google Maven mirror URL is still needed for that coordinate (laptop build check — do not assert it from here).
- **PR plan:** one-line docs PR, `docs: correct ffmpeg-kit variant comment` — `app/android/build.gradle.kts` only. Laptop verify: `flutter build apk --debug` (or at least a Gradle sync) confirms the mirror comment still matches the resolved artifact. **Not covered by any open PR.**

## Verified sound (no finding) — with the evidence that would have made it one

- **libx264 IS in the shipped build (checked, not assumed).** The MP4 command's `-c:v libx264` (`slideshow_service.dart:114`) resolves: `app/pubspec.yaml:50` pins `ffmpeg_kit_flutter_new: ^5.0.0`, locked at 5.0.0 in `pubspec.lock`, and the fork's pub.dev documentation states the base package is the Full GPL variant (every library including the GPL codecs) with Android on `com.antonkarpenko:ffmpeg-kit-full-gpl:2.3.0`; the enabled-libraries table lists x264/x265/xvidcore/vid.stab in the full-gpl column. The build.gradle.kts comment claiming the https variant is the stale record (FFM-4), not the build. No "Unknown encoder 'libx264'" risk. This was the highest-stakes check in the track — it is verified, not filed.
- **`-pix_fmt yuv420p` is present** (`slideshow_service.dart:114`) — decoder row 1 satisfied; the exported MP4 will not black-screen on Android hardware decoders. **No `-crf` is fine** — libx264's default CRF 23 sits inside the handbook's 18–23 range; an explicit `-crf 20` would match the "universal" recipe but the default is not a defect. **Flag order is correct** — `-framerate` before `-i` (input option for the image2 demuxer), `-c:v`/`-pix_fmt` after the inputs (output options). **`-shortest` placement is correct** — output option, after the music input, before the output.
- **Native video thumbs use keyframe seek** (`VideoFrames.kt:85-88` — `getFrameAtTime(positionUs, OPTION_CLOSEST_SYNC)`), the native equivalent of Pack 3 §2's `-ss`-before-`-i` fast keyframe seek. Scale is aspect-preserving (`:93-99`, `minOf` ratio, capped at 1×) and the JPEG output makes the even-dimension rule (decoder row 9) inapplicable — it binds H.264/yuv420p encodes, not JPEG thumbs. **Photo thumbs are EXIF-correct** (`PhotoThumbs.applyOrientation`, `:129-160`, all 8 values) — see the B2 note below. No finding in either file.
- **GIF quality: recipe N/A as written, no evidence of a defect.** The GIF is built by Dart `package:image` `encodeGif`, not by ffmpeg — the `palettegen`/`paletteuse` recipe (Pack 3 §2 item 3, decoder row 11) has no ffmpeg command to apply to. The GIF/MP4 scale strings are NOT shared (GIF uses Dart `copyResize`; MP4 will use ffmpeg `scale/pad` in PR #15), so the handbook's "never copy-paste the GIF scale into a video encode" warning is satisfied by construction. No test asserts GIF palette quality and no graininess is evidenced in-repo — quality is unverified from here, not filed.
- **Slideshow EXIF orientation: checked and REFUTED as a defect (JPEG).** The incidental suspicion — `_decode` (`slideshow_service.dart:134-146`) uses raw `decodeJpg`/`decodePng` with no `bakeOrientation` call (zero hits repo-wide) — does not survive verification for JPEG: package:image 4.x (locked 4.13.1) applies EXIF orientation when decoding JPEG images (changelog: "Apply EXIF orientation when decoding JPEG images"; the decoder returns already-upright pixels and clears the tag). Camera output is JPEG, so the slideshow's frames are upright. PNG inputs do not get orientation applied, but PNG camera photos with an EXIF orientation tag are vanishingly rare (screenshots/edits are orientation-1). Not a finding; recorded so the next reader does not re-open it.
- **NVENC is inert, correctly so** (zero hits repo-wide). The export uses software `libx264` — the handbook's universal default and the real CPU baseline for Glenn's Latitude/Moto G. `h264_mediacodec` is also zero hits: switching the export to the hardware encoder would be a performance option, not a correctness fix, and it changes output characteristics; not filed.
- **No AV1 anywhere** (zero hits for `libsvtav1`) — correctly absent; the handbook flags it unverified in FFmpegKit builds and this audit does not recommend adopting it.

## Duplicates — already filed, not re-counted

| Earlier ID | Finding | Status at `b5d0af0` |
|---|---|---|
| Dec-4 Flutter B1 (+ companions) | MP4 always fails from the UI: `-framerate ${1000 ~/ durationMs}` → `-framerate 0` at default 3000 ms. Companions per the Dec-4 audit §"PR plan" item 1: argument-list execution, `-y`, common-size scaling, ffmpeg output surfaced. | **Still present on main, verbatim** (`slideshow_service.dart:111-115`). **COVERED-BY-PR-#15** — verified from the diff: rational framerate (3000 ms → 1/3), `FFmpegKit.executeWithArguments`, `-y`, scale/pad to a common even size, `session.getLogs()` tail surfaced. Do NOT merge on python-only CI — needs the laptop Flutter gate + on-device export. |
| K3-5 (Kotlin-handbook audit) | 16 KB ELF alignment unproven for the Flutter shell's native libs (ffmpeg-kit + tflite `.so`); no NDK pin, no flag, no check | Still present, unchanged. Refinement from this track (not a new finding): the fork's full-gpl AAR ships MORE native libraries than the old https AAR the stale comment names, so the 16 KB surface is at least as large as K3-5 assumed — but the verdict stays UNVERIFIED-HERE (no toolchain on this VM to inspect the pub-cache `.so` files). Laptop check stands: `llvm-readelf` LOAD `p_align`, `zipalign -c -P 16`. |
| G-1 (Graphics audit) | No progress affordance on any long-running operation; MP4/ffmpeg export is the longest operation in the app, with no spinner, no label change, no progress surface | Still present. The ffmpeg statistics callback is the mechanism that would feed G-1's determinate meter — noted under FFM-3 as the mechanism, not re-filed. G-1 owns the UI gap. |

## Out of scope — B2, with the citation (do not re-file)

**B2 (grid thumbs never EXIF-corrected) is NOT filed here, and FFmpeg cannot fix it.** The handbook contains no EXIF-orientation content at all (notes Flags section: "FFmpeg does not fix Vision Engine bug B2 … B2 stays an `ExifReader.kt` / `ExifOps.kt` fix, not a transcode fix"). The Graphics audit additionally corrected the notes' attribution: the B2 wording in the notes cites Tagger's main (`f74c027`), and Vision-Engine native IS EXIF-correct end to end (`PhotoThumbs.applyOrientation` handles all 8 values; Dec-4 audit verified the math with test vectors for all 9 values). Nothing in this track re-opens B2.

## Verified N/A (with grep evidence — a verified N/A is a result)

- **Audio / Pack 2 — N/A, zero presence.** Zero hits for `whisper|loudnorm|pcm_s16le|attached_pic|id3v2|libmp3lame` across `app/`, `packages/`, `native/`. Vision-Engine has no transcription, no loudness mastering, no MP3 tagging. The Whisper-prep command and the ID3v2.3 cover-art recipe have no call site here. Correctly absent.
- **Remux / Pack 1 — N/A, no call site.** Zero hits for `concat|remux|-c copy` (excluding the word "reconcile") across `app/`, `packages/`, `native/`, `tools/`, `*.py`. No rename path changes a container (see "What media processing actually exists"); no clip joining exists. Golden Rule 2 ("Copy When Possible") has nothing to apply to — the one transcode (photos → MP4) has no stream to copy.
- **Contact sheets — N/A, correctly absent.** Zero hits for `tile=|contact sheet|storyboard` in code, `blueprints/`, and `docs/`. The viewer shows one thumb per item; no storyboard preview exists or is planned. The `fps=1/10,scale=320:-1,tile=4x3` recipe is the vault's asset-preview shape, not this repo's.
- **HLS / watermark / concat — N/A.** Zero hits for `hls|m3u8|overlay=|watermark` in media code. No streaming, no branding overlay, no clip joining in Vision-Engine.
- **HEVC / `-tag:v hvc1` — N/A.** No HEVC encoding anywhere; the export is H.264-only by design. Decoder row 3 has nothing to apply to.
- **GOP / `-g 48` — N/A.** No HLS chunking; no GOP alignment needed for a single-file slideshow export. (The handbook's `-g 48` assumes 24 fps in any case — compute from source frame rate, don't copy blindly — moot here.)

## Considered and rejected (not filed)

- **Video thumb at position 0 vs the handbook's `-ss 00:00:15` example.** `VideoFrames.grabFrame` defaults to `positionUs = 0L` (first keyframe). The handbook's 15-second seek is an example for skipping black leader, not a rule; position 0 is the documented default and matches "instant keyframe thumbnail". A mid-point frame would be a product choice (better thumbs for videos with black leader), not a handbook violation. No finding.
- **Dart-side decode/resize/re-encode round trip before ffmpeg.** `buildMp4` decodes every photo with package:image, `copyResize`s to max width, and re-encodes as JPEG quality 85 into temp files before ffmpeg ever sees them — even though PR #15's ffmpeg-side scale/pad makes the Dart resize redundant. That is a wasted round trip (and a quality hit), but it is an optimization, not a correctness defect: the output is still valid. Not filed; noted as a follow-up cleanup once PR #15 lands (feed original files to ffmpeg and let scale/pad do the sizing).
- **No `-preset` on libx264.** Default `medium` is the handbook's own default in the universal recipe. Not a finding.
- **`-c:a aac` with no explicit bitrate.** FFmpeg's native AAC default (128k) is sane for a music bed. Not a finding.
- **No `-map` specifiers.** Single video input (+ optional single audio input) — default stream selection is unambiguous. Not a finding.

## Coverage matrix vs open PRs

| Finding | PR #14 | PR #15 | PR #16 | PR #17 | PR #19 |
|---|---|---|---|---|---|
| FFM-1 faststart | — | **Not covered** (grep-confirmed) | — | — | — (handbook PDF only) |
| FFM-2 nostdin/hide_banner | — | **Not covered** (grep-confirmed) | — | — | — |
| FFM-3 timeout/cancel | — | **Not covered** (command only) | — | — | — |
| FFM-4 stale comment | — | — | — | — | — |
| B1 + companions (duplicate) | — | **Covered** | — | — | — |

(PR #14 Dart rename, #16 native rename, #17 Kotlin handbooks docs: zero `ffmpeg|libx264|yuv420|faststart|framerate|palettegen` hits in their diffs. PR #19's 10 hits are the FFmpeg handbook PDF itself under `docs/handbooks/`, not code.)

## Suggested PR split (for Glenn's call — build order)

1. **MP4 export hardening** (FFM-1 + FFM-2): one small PR — `slideshow_service.dart`: add `-movflags +faststart`, `-nostdin`, `-hide_banner` to the argument list (on top of PR #15's arg-list shape; sequence AFTER #15 merges, or fold into #15 before it merges — same file, same command). Laptop verify: `flutter test` + on-device MP4 export on the B160V + `ffprobe -show_format` confirming moov placement.
2. **Cancellable MP4 export** (FFM-3): `slideshow_service.dart` + `slideshow_screen.dart` — cancel button → `FFmpegKit.cancel()`, receipt reports cancelled, temp dir cleaned. Laptop verify: `flutter test` + on-device large-set export, cancel mid-run.
3. **Dependency comment correction** (FFM-4): one-line docs fix in `app/android/build.gradle.kts`. Fold into PR (1) or land alone; laptop verify with a Gradle sync / debug build confirming the mirror comment still matches the resolved artifact.

**Laptop verification for all of the above:** `flutter analyze --no-pub`, `flutter test` in `app/`; on-device MP4 export on the B160V (the export path cannot run on this VM — no Dart/Flutter toolchain and no device here). **Do not merge on python-only CI** — the python CI job never executes the ffmpeg command.

## Handbook caveats applied

- No date/version printed — cite as "undated, FFmpeg 8.x / ffmpeg-kit 6.0 era" for the notes; the fork's live docs (verified 2026-12-04) describe `ffmpeg_kit_flutter_new` 5.0.0 as FFmpeg 8.1.3, Full GPL.
- The handbook's AV1 row (`libsvtav1`) is UNVERIFIED in FFmpegKit builds — not recommended, not filed.
- The 2-pass loudnorm recipe is prose-only (Pack 2 §2) — moot here (no audio path).
- `scale=640:-1` in the GIF recipe is fine for GIFs only — the GIF path here has no ffmpeg scale at all, so the warning is satisfied by construction.
- NVENC "5–10× faster" and HLS `-g 48` assume 24 fps source — moot here (no NVENC, no HLS).
- No Android/Flutter integration content in the handbook (no FFmpegKit session handling, cancellation, or progress callbacks) — FFM-3's fix shape comes from the FFmpegKit API, not the handbook; the handbook supplies only the "enforce a timeout" rule (Template A).
- Template B (loudness + ID3) assumes tag values are supplied, not invented — moot here (no tagging path).
- No contradictions with the Kotlin Android, Jetpack Compose, or Android Graphics handbooks on the rules that touch this repo. The one overlap (Pack 3 §2 keyframe thumbs feeding the viewer grid the Graphics notes render) is consistent: this track verifies the thumbs are correct, the Graphics audit verifies there is no custom drawing to render them with.
