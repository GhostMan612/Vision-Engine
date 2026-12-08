# Multimedia / MediaStore / FFmpeg / Whisper 10-Pack Audit — Vision-Engine (handbook lens)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-mm-1` (detached at `4d08677`, read-only; no edits, commits, or pushes)
**Handbook:** `~/workspace/research_notes/multimedia-mediastore-ffmpeg-whisper-master-handbook-notes.md` (387 lines, read in full); source PDF `multimedia_mediastore_ffmpeg_whisper_complete_masterbook_6_g07d.pdf` (12 pp, real Title/Subject metadata, Author Gemini, no date/version stamp; Pack 10 first in file order, then Packs 1–9; new set — overlaps #22 Media/FFmpeg/yt-dlp and #26 Android Audio/Oboe/Whisper)
**Baseline:** Dec-4 adversarial audit, FFmpeg+QA audit (0/2/12), Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings (QA10-1/2/3), CV 10-pack findings (CV10-1), Play Billing findings (tracks 1–3, all 0/0/0) — all read for dedup before filing.

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 2 MINOR.**
Both findings are small, concrete, and verifiable in code. Pack 4's photo half is verified-covered in full; the video half is SN-1, already filed. MediaStore and Whisper are verified N/A. The two MINORs are the exifinterface version bump and the FFmpeg GPL-build verification gap (the latter with a decision attached, not a license demand — the license decision is Glenn's alone, README.md:33).

## New findings

### MM-1 (MINOR) — ExifInterface pinned at 1.4.1 in both modules; book's verified pin is 1.4.2

**Rule:** Pack 2 — use `androidx.exifinterface:exifinterface:1.4.2`, not the deprecated platform `android.media.ExifInterface`. 1.4.2 verified real by the notes (stable release 3 Dec 2025; 1.5.0-beta02 in beta Nov 2026, checked live 5 Dec 2026 against developer.android.com).

**Evidence:**
- Pins, both verified in the worktree: `app/android/app/build.gradle.kts:65` (`implementation("androidx.exifinterface:exifinterface:1.4.1")`) and `native/vision-android/build.gradle.kts:28` (same coordinate, same version).
- Usage is plain `ExifInterface(path)` / `ExifInterface(stream)` reads plus `saveAttributes()` writes — `native/vision-android/src/main/kotlin/com/visionengine/android/meta/AndroidMetadataExtractor.kt:31` (`ExifInterface(path)`), `:46` (`ExifInterface(stream)`), `app/android/app/src/main/kotlin/com/visionengine/MainActivity.kt:53` (`ExifInterface(path)`), `app/android/app/src/main/kotlin/com/visionengine/MetadataBridge.kt:20` (`ExifInterface(path)`). No 1.4.1-specific API is used anywhere, so the bump is safe by inspection: one version string in two files, no call-site change.
- The AndroidX import is already correct everywhere (no legacy `android.media.ExifInterface` imports — the Tagger's C-M1 contradiction does not exist here).

**Fix shape:** bump `1.4.1` → `1.4.2` in both build files; no code change.

**PR plan (one line):** `app/android/app/build.gradle.kts:65` + `native/vision-android/build.gradle.kts:28` (version strings only); laptop verify: `./gradlew :vision-android:compileDebugKotlin` + Flutter shell build.

### MM-2 (MINOR) — App bundles a GPL FFmpegKit build and encodes with libx264, with no buildconf verification anywhere

**Rule:** Pack 5 — "Keep commercial FFmpeg builds LGPL-only — verify no `--enable-gpl` in `-buildconf`." Bundling GPL `libx264` triggers GPLv3 across the app.

**Evidence:**
- The repo documents the GPL effect itself: `blueprints/decisions/ADR-011-build-toolchain-fixes.md:28-29` — "License note: the fork bundles `ffmpeg-kit-full-gpl`, so the APK is GPL-3.0 affected (already flagged in ADR-009; no change to that conclusion)." The Dec-4 FFmpeg+QA audit independently verified the shipped binary is Full GPL `ffmpeg-kit-full-gpl:2.3.0` with libx264 in the build.
- The live encode path uses the GPL codec: `app/lib/features/slideshow/slideshow_service.dart` builds the command `-c:v libx264 -pix_fmt yuv420p $outPath` (command at :111–117) and executes it via `FFmpegKit.execute` (`:118`). `libx264` requires a GPL FFmpeg build at runtime — the LGPL build cannot encode it.
- The dependency is live: `app/pubspec.yaml:50` — `ffmpeg_kit_flutter_new: ^5.0.0` (direct main dependency, `app/pubspec.lock:132`).
- No verification exists: zero `buildconf` hits anywhere in the repo or `.github/`; no CI step asserts the FFmpeg build flags. If a future dependency bump silently swaps the build variant, nothing catches it.
- **Correction to the notes (C-M5 is wrong for Vision):** the notes claim "Vision: no FFmpeg surface." That is false. Vision bundles `ffmpeg_kit_flutter_new` and ships a slideshow MP4 encode path. The no-FFmpeg-surface claim holds for LexiForge and MemoirForge, not Vision.
- **Scope note — the license-expression half is NOT this finding.** There is no `LICENSE`/`NOTICE` at the repo root (verified: `ls LICENSE* NOTICE*` → no such file), and `README.md:33` records "No `LICENSE` on main — the license decision is Glenn's alone." This finding does NOT demand a license file — that decision is Glenn's, and the parallel OSS Licensing track owns the no-LICENSE record. This finding is the FFmpeg-specific half: the GPL build is bundled and used, and nothing verifies it. The decision attached is MM-D6 (below): adopt the LGPL build + MediaCodec, or explicitly accept the GPL-3.0 effect the ADR already records.
- **Severity is MINOR, not MAJOR:** the app is unreleased (versionCode 1 in all three buildable apps, never published, no Play listing). No distribution has happened, so no license obligation is live yet. This is a release-gate item: settle D6 before the first Play upload, and land the buildconf check with it.

**Fix shape:** (1) Glenn decides MM-D6 (LGPL build + MediaCodec for H.264, or accept GPL-3.0 effect as ADR-011 records); (2) add a CI step that runs `ffmpeg -buildconf` (on-device or in the release job) and asserts the expected flags — no `--enable-gpl` if LGPL, the expected GPL build if accepted — failing the job otherwise.

**PR plan (one line):** decision MM-D6 first, then the buildconf CI check in the release workflow (D3's `release.yml` draft) + dependency variant pin if the LGPL build is chosen; laptop/CI verify: the buildconf assertion runs green on the chosen variant.

## Verified covered — Pack 4 thumbnails (photo half, re-verified in full)

The handoff's "already implements" claim holds for the photo path. Each sub-claim was re-read, not taken on faith:

- **(a) `PhotoThumbs` rotates — all 8 EXIF values, both fetch paths.** `native/vision-android/src/main/kotlin/com/visionengine/android/thumbs/PhotoThumbs.kt`: `applyOrientation` (:129) handles values 2–8 with the full matrix table (2 flip-H, 3 rotate 180, 4 flip-V, 5 rotate 90 + flip-H, 6 rotate 90, 7 rotate 270 + flip-H, 8 rotate 270; `else` returns the source untouched). `rotatedSize` (:49) swaps dimensions for orientations 5–8. `decodeThumbnail` (:65) applies orientation, then scales to `targetWidth` (default 256) and JPEG-85 encodes, with a 64 MB source cap and sampled decode (`sampleSizeForBounds`, :37; `boundSide` 1024). Wiring: `native/vision-android/src/main/kotlin/com/visionengine/android/pipeline/MediaPipeline.kt` — both fetch paths pass orientation from the record (`:228` and `:246`, `record.photo?.orientation?.value?.toInt()`) into `decodePhotoThumb` (`:289`), which calls `PhotoThumbs.decodeThumbnail` (`:295`). Defaults match the Dart side (`maxDimension = 256`, `maxSourceBytes = 64 MB`, `MediaPipeline.kt:54–55`). **B2 does not hold on this path — confirmed, not re-filed.**
  - Line-number correction for future audits: the notes cite `PhotoThumbs.kt:97` for the applyOrientation call and `MediaPipeline.kt:295` for the wiring — :97 is the call site inside `decodeThumbnail`, the definition is :129; and the notes' `MediaPipeline.kt` path (`.../media/MediaPipeline.kt`) is stale — the file lives at `.../pipeline/MediaPipeline.kt`. The `:295` wiring line is correct.
- **(b) `thumb_store.dart` cacheKey matches the book's rule, plus dimension.** `app/lib/library/thumb_store.dart:38` — `cacheKey` = `thumbKey(sourceId, sizeBytes, modifiedMs, maxDimension)`; `packages/media_library/lib/src/thumb_cache.dart:23` — `thumbKey` builds `'$sourceId|${sizeBytes ?? -1}|${modifiedMs ?? -1}|$maxDimension'` and FNV-1a-hashes it. The book's rule is `(uri, dateModified, size)`; Vision's key is exactly that plus `maxDimension`. **Met and exceeded.** Invalidation after tag edits follows: any edit rewrites the file, changing `modifiedMs` (and usually `sizeBytes`), so the key changes.
- **(c) Single-flight dedupe exists.** `thumb_store.dart:71` — `_dedupe` holds an in-flight `Map<String, Future<ThumbFetch>>`; a second fetch for the same key returns the existing future instead of starting a second decode, and removes the entry on completion. Called from both `fetchPhoto` (`:54–55`) and `fetchVideo` (`:67–68`). **Confirmed.**
- **Dart-side decode note:** `ThumbStore._decodePhoto` decodes via `dart:ui` `instantiateImageCodec` with `targetWidth: maxDimension` — the Dart codec applies EXIF orientation on decode (consistent with the FFmpeg+QA audit's refutation of the slideshow EXIF suspicion for JPEG). No separate rotation step is needed on that path, and none is missing.
- **Pack 4 verdict: COVERED for photos.** No finding filed.

## Pack 4 video half — SN-1 stands, nothing added

- `native/vision-android/src/main/kotlin/com/visionengine/android/thumbs/VideoFrames.kt`: `frameToJpeg` (`:79`) calls `retriever.getFrameAtTime` (`:85`); zero `ROTATION`/`rotation`/`Matrix` hits in the file, and zero `METADATA_KEY_VIDEO_ROTATION` hits in `VideoFrames.kt` + `MediaPipeline.kt` combined. **SN-1 (video thumbnails ignore rotation) is still live on main — already filed, NOT re-filed.**
- Pack 4 adds nothing beyond SN-1 for video: the video thumb path uses the same `thumbKey` (via `ThumbStore.fetchVideo` → `cacheKey`, `thumb_store.dart:67`) so there is no cache-key gap, and the MMR-fallback half does not apply (the path already uses `MediaMetadataRetriever` directly — it is the fallback, not the caller of `loadThumbnail`). The cancellation half is the spec note below.

## Spec note — no CancellationSignal on the thumb path (not filed)

- Zero `CancellationSignal` hits anywhere in `native/` + `app/` + `packages/`. The book pairs `CancellationSignal` with `loadThumbnail()`; Vision never calls `loadThumbnail()` — it decodes directly — so the book's literal prescription has no call site here.
- The residual gap is narrow: an in-flight thumb decode cannot be cancelled mid-decode. But the decode is bounded on every axis (64 MB source cap, sampled to a 1024 bound side, 256 px target, JPEG-85 output), and page-level cooperative cancellation already exists — `ViewerViewModel` checks `ensureActive()` and the generation gate between items (`ViewerViewModel.kt:255-260`, `currentCoroutineContext()[Job]?.ensureActive()`, `if (generation != loadGeneration) return`), rethrows `CancellationException` from the thumb fetch (`:268-275`), and cancels `loadJob` on a new load (QA audit, verified). A scrolled-past decode therefore runs at most one bounded decode to completion before the loop stops. That is bounded CPU waste on fast scroll, not a crash, a leak, or data loss — and the Dart side's `_dedupe` means the same key is never decoded twice concurrently.
- **Not filed.** Fix shape if Glenn wants it anyway: pass a cooperative cancellation check (a `Job.ensureActive()` call or an `AtomicBoolean`) into `PhotoThumbs.decodeThumbnail` / `ThumbStore._decodePhoto` so a cancelled page load abandons the current decode instead of finishing it. Do not present this as a defect — it is a polish item on an already-guarded path.

## MediaStore / Whisper halves — verified N/A

| Surface | Grep | Result |
|---|---|---|
| `MediaStore` | `MediaStore` in `native/` + `app/lib/` | **0 real hits** — one string literal in `app/lib/adapters/storage_probe.dart:180` (`'MediaStore path required)'`, an error message, not a call. Vision is SAF-only by design. |
| `createWriteRequest` | whole worktree | **0 hits.** The batch-consent gap is the Tagger's (C-M2), not Vision's — Vision never edits 3rd-party media via MediaStore. |
| `IS_PENDING` | whole worktree | **0 hits.** Vision never inserts into MediaStore; renames are SAF rename operations. N/A. |
| `ACCESS_MEDIA_LOCATION` / `setRequireOriginal` | whole worktree | **0 hits.** The unredacted-GPS path is MediaStore-only; Vision reads GPS straight from the file FD via `ExifInterface(path)`, so no MediaStore redaction applies. N/A. |
| `MANAGE_EXTERNAL_STORAGE` | manifests | **0 hits.** Flutter shell declares only granular `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` (`app/android/app/src/main/AndroidManifest.xml:3-5`); the native manifest declares zero permissions (Sensors audit, re-confirmed by the same greps). The "avoid All-Files-Access rejection" half is satisfied by the SAF-only design. |
| `whisper` / `Whisper` | `native/` + `app/` + `packages/` + `tools/` (`.kt`, `.dart`, `.py`, `.kts`, `.yaml`) | **0 hits.** No Whisper surface in Vision — Whisper is Tagger/MemoirForge's, not Vision's. Packs 6–7 are a migration spec for other repos, not a description of this one. N/A. |
| `AudioRecord` / `VOICE_RECOGNITION` | same scope | **0 hits.** No audio capture in Vision. Pack 6 N/A in full. |

## FFmpeg halves — mapping against FFM-1/2/3/4 (already filed, not re-filed)

The live FFmpeg surface is the Flutter slideshow MP4 encode (`app/lib/features/slideshow/slideshow_service.dart:111-117`):

```dart
'-framerate ${1000 ~/ durationMs} -i '
'${temp.path}${Platform.pathSeparator}f%03d.jpg '
'${musicPath != null && musicPath.isNotEmpty ? '-i $musicPath -shortest -c:a aac' : ''} '
'-c:v libx264 -pix_fmt yuv420p $outPath'
```

| Prior finding | Status on main `4d08677` |
|---|---|
| FFM-1 — no `+faststart` | **Still live.** The command has no `-movflags +faststart`. Already filed; not re-filed. |
| FFM-2 — no `-nostdin` / `-hide_banner` | **Still live.** Neither flag is in the command. Already filed; not re-filed. |
| FFM-3 — ffmpeg await unbounded (no timeout/cancel) | **Still live.** `FFmpegKit.execute(command)` (`:118`) is awaited with no timeout and no cancel. Already filed; not re-filed. |
| FFM-4 — stale `ffmpeg-kit-https:6.0-2` comment | **Still live, now doubly stale.** `app/android/build.gradle.kts:5` still says "ffmpeg_kit_flutter 6.0.3 pins ffmpeg-kit-https:6.0-2" — but the dependency is now the `ffmpeg_kit_flutter_new 5.0.0` fork (ADR-011), not `ffmpeg_kit_flutter 6.0.3`. Already filed; not re-filed. |
| Flutter B1 — `-framerate 0` | **Still live on main.** `${1000 ~/ durationMs}` is 0 when `durationMs` is 3000 (the old default). Fixed by open PR #15 (rational framerate); not re-filed. |
| FF10-1 — failed MP4 export leaves partial file | **Still live on main.** Fixed by open PR #27 (atomic `.tmp` + move). Not re-filed. |

- **Single-flight on FFmpeg exports: covered.** `app/lib/features/slideshow/slideshow_screen.dart:26` — `bool _running = false`, checked at `:45` and `:91`, set at `:49`/`:95`, cleared at `:75`/`:120`. Only one export runs at a time; the Pack 7 single-flight-Mutex half for FFmpeg is satisfied by the UI guard. The Whisper half is N/A (no Whisper).
- **No `ffprobe` usage** anywhere in Vision — the Pack 5 JSON-probe prescription has no call site. N/A.

## Decisions (Multimedia book's numbering, namespaced MM-D5/D6/D10 — Glenn's, not findings)

- **MM-D5 — Disk-space rule: 2x (this book's Pack 7) or 1.5x (Local AI Pack 8)?** The books disagree. **N/A for Vision** — Vision downloads no models (the TFLite segmenter is bundled in the APK; no `.tmp`/Range/SHA-256 delivery path exists). The decision is cross-repo (Tagger 141 MB model: 282 MB vs 212 MB; LexiForge PRO model: larger gap). Recorded, not Vision's call to settle.
- **MM-D6 — FFmpegKit build policy per repo: LGPL everywhere except the Tagger?** **LIVE for Vision — attached to MM-2.** The book's recommendation ("Tagger = GPL build, all other apps = LGPL build") directly contradicts Vision's current state: Vision already bundles `ffmpeg-kit-full-gpl` (ADR-011) and encodes with libx264. Adopting the rule means switching Vision to an LGPL FFmpegKit build + MediaCodec for H.264; declining it means explicitly accepting the GPL-3.0 effect the ADR already records. Either way the decision must be made before the first Play upload, and the buildconf check (MM-2's fix) enforces whichever is chosen.
- **MM-D10 — Loudnorm: tag ReplayGain (this book) or normalize (media book)?** **N/A for Vision** — no audio in the app, no loudness surface. Recorded for the Tagger, not Vision's.

## Pack 10 decoder (22 rows) — adjudicated

| Row | Prescription | Verdict |
|---|---|---|
| 1 | ID3v2.3 (UTF-16 + APIC type 3) | **N/A** — no audio tagging in Vision. |
| 2 | METADATA_BLOCK_PICTURE Vorbis block | **N/A** — no FLAC handling. |
| 3 | ExifInterface 1.4.2 via "rw" FD | **MM-1** (the bump). Note: Vision already edits in place via `ExifInterface(path)` + `saveAttributes()` without re-encoding pixels — the "rw" FD form is a nuance of the same shape, not a separate gap. |
| 4 | ACCESS_MEDIA_LOCATION + setRequireOriginal | **N/A** — SAF-only; GPS read straight from the file FD. |
| 5 | MediaStore.createWriteRequest(cr, uris) | **N/A** — zero hits; no MediaStore edits. |
| 6 | IS_PENDING = 1 → write → IS_PENDING = 0 | **N/A** — zero hits; no MediaStore inserts. |
| 7 | Scoped MediaStore + SAF tree URI | **N/A in the MediaStore half; satisfied in the SAF half** — SAF-only by design, no `MANAGE_EXTERNAL_STORAGE`. |
| 8 | Central guarded loader + MMR fallback | **COVERED** — Vision's own guarded decode path with rotation (Pack 4, above); zero `loadThumbnail` calls to guard. |
| 9 | Cache key (uri, dateModified, size) | **COVERED** — `thumbKey` = sourceId + sizeBytes + modifiedMs + maxDimension. |
| 10 | ffprobe -print_format json -show_streams | **N/A** — no ffprobe usage. |
| 11 | ffmpeg -c copy (stream copy remux) | **N/A** — no audio tagging. |
| 12 | -movflags +faststart | **FFM-1, already filed.** Not re-filed. |
| 13 | Verify no --enable-gpl in -buildconf | **MM-2.** |
| 14 | VOICE_RECOGNITION, 16 kHz mono PCM16 | **N/A** — no audio capture. |
| 15 | VAD chunking (energy / Silero gate) | **N/A** — no Whisper. |
| 16 | params.abort_callback + std::atomic\<bool\> | **N/A** — no native Whisper. |
| 17 | Single-flight Mutex heavy-op guard | **N/A for Whisper; covered for FFmpeg** — slideshow `_running` guard (`slideshow_screen.dart:26`); thumbs `_dedupe` single-flight. |
| 18 | Resumable .tmp + SHA-256 + atomic rename (model delivery) | **N/A** — no model downloads; TFLite model bundled. |
| 19 | ReplayGain / EBU R128 (ebur128) | **N/A** — no audio. |
| 20 | Sidecar .lrc / .srt | **N/A** — no Whisper segments. |
| 21 | PCM MD5 invariance (ffmpeg -f md5 -) | **N/A** — no audio tagging. |
| 22 | CI grep/lint rule for loadThumbnail( | **N/A** — zero call sites; a lint rule guarding zero sites is process, not a defect. |

## Book corrections recorded (do not copy the broken forms)

1. **C-M5 is wrong for Vision.** The notes claim "Vision: no FFmpeg surface." False — Vision bundles `ffmpeg_kit_flutter_new: ^5.0.0` (`app/pubspec.yaml:50`) and ships a libx264 slideshow encode path. The no-FFmpeg-surface claim holds for LexiForge and MemoirForge, not Vision. (The Dec-4 FFmpeg+QA audit already knew this — FFM-1/2/3/4 are about Vision's live FFmpeg command.)
2. **C5 (CV book's C10) does not describe Vision's thumbs path.** `ExifReader` records `TAG_ORIENTATION` without rotating pixels, but the grid thumbs path rotates via `PhotoThumbs.applyOrientation` — the notes already correct this; re-verified here. Do not re-file B2 against Vision's thumbs path.
3. **E1 — Golden Rule 10 is mis-numbered "0."** Pack 10 §5 lists rules 1–9, then "0. Test with synthetic golden fixtures…" — a typo for "10." The rule is sound; the numbering is wrong.
4. **E2 — NDK floor: r28+ here vs r27+ in the audio book.** Both defensible (r28 made 16 KB the default for 64-bit; r27 needs the flag). Cite the flag (`-Wl,-z,max-page-size=16384`), not the version.
5. **E3 — StatFs disk check: 2x here vs 1.5x in the Local AI book.** Unresolved between the books; Glenn's call (MM-D5).
6. **E4 — `detectPerformanceCoreCount()` is not a real Android API.** Pack 6's function name is pseudo-code. The real approach is reading `/sys/devices/system/cpu/cpu*/topology` or hardcoding 2 for the Dimensity 6300 (the LexiForge LA-P1 fix). Do not paste the name as a call.
7. **E5 — Loudnorm sidestep, not resolution.** The book never states a loudnorm true-peak target; the media book's -1 vs -1.5 dBTP split is untouched. MM-D10 records the tag-don't-normalize answer.
8. **E6 — Q5_1 ~60 MB model pick is unverified against the FFmpegKit `whisper` filter.** Do not swap models on the book's say-so; device-side verification first. (Tagger-side; N/A for Vision, which has no Whisper.)

## Duplicates / covered-by-prior-audit (checked, not re-filed)

FFM-1 (no `+faststart`), FFM-2 (no `-nostdin`/`-hide_banner`), FFM-3 (ffmpeg await unbounded), FFM-4 (stale `ffmpeg-kit-https:6.0-2` comment — now doubly stale), Flutter B1 (`-framerate 0` — open PR #15), FF10-1 (partial MP4 on failure — open PR #27), SN-1 (video thumbnails ignore rotation — the video half of Pack 4), B2 (photo orientation — closed in code on the thumbs path; lives in the Tagger now, C-M3), QA10-1/2/3, CV10-1 (in-place EXIF writes non-atomic — the same tmp+rename *shape* as Pack 7's delivery rule, but a different site; not a re-filing), DF-1/DF-2/DF-3, G10-1/G10-2, K3-1/K3-3/K3-4/K3-5, C-M9/C-M11/C-M12/C-M13, QAD-2/QAD-3/QAD-4, PERF-1/2/3/4/5, MCP-1, MCP-3.

## Open PRs at audit time (live `gh pr view`, 2026-12-05 ~11:40 CST)

All nine code PRs still **CONFLICTING / DIRTY** (coordinator mid-rebase, heads unchanged since ~01:30 CST); #35–#39 MERGEABLE/UNSTABLE (CI fail, manifest-check pattern):

| PR | State |
|---|---|
| #14 Flutter rename integrity | CONFLICTING |
| #15 Flutter slideshow/manip | CONFLICTING (fixes B1; does not touch exifinterface pin or buildconf) |
| #16 native rename safety | CONFLICTING |
| #26 fix(dart) MCP-1 | CONFLICTING |
| #27 fix(dart) FF10-1 | CONFLICTING |
| #28 fix(dart) MCP-3 Dart | CONFLICTING |
| #29 feat(native) PERF-2 | CONFLICTING |
| #30 perf(viewer) PERF-4 | CONFLICTING |
| #32 perf(renamer) PERF-5 | CONFLICTING |
| #35 Testing/QA 10-pack handbook docs | MERGEABLE, UNSTABLE |
| #36 Play Billing & Store Release 10-pack handbook docs | MERGEABLE, UNSTABLE |
| #37 OSS Licensing / Compliance / SBOM 10-pack handbook docs | MERGEABLE, UNSTABLE |
| #38 Multimedia / MediaStore / FFmpeg / Whisper 10-pack handbook docs | MERGEABLE, UNSTABLE |
| #39 CV / OCR / Drone 10-pack (v1.1 Patched) handbook docs | MERGEABLE, UNSTABLE |

Neither MM-1 nor MM-2 is covered by any open PR (verified: #15 touches the slideshow command and manip safety, not the exifinterface pin or the FFmpeg build variant; no other open PR touches a build file or the FFmpeg dependency).

## Method note

- Read in full: Multimedia notes (387 lines), Dec-4 adversarial audit, FFmpeg+QA audit, Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings, CV 10-pack findings, Play Billing findings (tracks 1–3).
- Every identifier cited above was grepped or read against the worktree before use. `PhotoThumbs.kt` and `thumb_store.dart` were read in full; `MediaPipeline.kt`, `VideoFrames.kt`, `slideshow_service.dart`, `slideshow_screen.dart`, `ViewerViewModel.kt` (thumb-drive section), `ADR-011`, and both manifests were read, not skimmed. Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- The Python suite was NOT re-run for this track: nothing in this scope depends on Python test behavior, and the QA audit already ran it read-only at this exact head (48 passed, 10.82s). No code, fixtures, or tests were edited; no clone/fetch/commit/push. Worktree clean at finish.
- The `~/workspace/ve-audit-mm-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
