# Vision-Engine FFmpeg 10-pack audit — Media Processing, FFmpeg & yt-dlp lens — 2026-12-04

**Head:** main `8ffc585` ("docs(handbooks): add Kotlin Android master handbook set (#17)")
**Lens:** Media Processing, FFmpeg & yt-dlp Master Handbook notes,
`~/workspace/research_notes/ffmpeg-master-handbook-notes.md` (1,343 lines, no
date/version/metadata printed anywhere in the source PDF). The 10-pack
supersedes the 4-pack: Packs 1–3 unchanged (verified section by section),
Pack 4 NEW (yt-dlp Core/Formats), Pack 5 NEW (yt-dlp Audio/Playlists/Tags),
Pack 6 NEW (yt-dlp Python API/Hooks), Pack 7 NEW (EXIF/ID3/Mutagen — first
EXIF-orientation content in any FFmpeg set), Pack 8 NEW (Subtitles/Whisper/
Waveforms), Pack 9 NEW (Production Pipelines/Media3/Security), Pack 10 revised
gallery (decoder 13 → 15 rows, Top 8 → Top 10 Golden Rules).
**Method:** read-only. Worktree `~/workspace/ve-audit-ff10-1` (detached at
`8ffc585`). No file modified, nothing cloned/fetched/pushed; worktree verified
clean at the end (`git status --short` = 0 lines). Packs 1–3 were NOT re-audited
(the FFmpeg+QA audit already covered them). Every claim verified by reading the
file at head or by grep. Dart verification is code-reading only (no Dart/Flutter
toolchain on this VM); the laptop Flutter gate applies to any fix PR.
**Open drafts at audit time:** #14 (Flutter rename integrity), #15 (Flutter
slideshow/manip safety), #16 (native rename safety), #19 (FFmpeg 10-pack
handbooks docs — docs-only: README + PDF + manifest), #20 (Kotlin 10-pack
docs), #21 (perf docs), #22 (MCP docs).

## Verdict: 0 BLOCKER / 0 MAJOR / 1 MINOR new

One new MINOR. The 10-pack's new material is mostly N/A for this repo by
design: Vision-Engine has no yt-dlp, no acquisition, no audio/ASR, no
subtitles, no MCP server, and no Python ffmpeg surface at all. The one real
gap is in the MP4 export's output-file lifecycle — a failure mode the earlier
audits did not file (FFM-3 owns the unbounded await, not the file left behind).

---

## New findings

### FF10-1 — MINOR — Failed MP4 export leaves a partial/corrupt file at the user-visible destination; no `.tmp` + atomic swap

**Where:** `app/lib/features/slideshow/slideshow_service.dart:115` (main) —
`final session = await FFmpegKit.execute(command);` with the command ending
`... -c:v libx264 -pix_fmt yuv420p $outPath`. Destination chosen in
`app/lib/features/slideshow/slideshow_screen.dart:97-105` (`_runMp4`): 
`<first-photo-basename>_slideshow.mp4`, beside the source photo in the user's
photo folder.
**Rule (Pack 9 §9.2, Pack 10 decoder row 13):** "Write to a `.tmp` file, and
atomically rename on exit code 0" / "Corrupt half-written file after cancel →
Write to `.tmp` file, call `os.replace()` only on exit code 0". Pack 9 §9.1's
pipeline ends "Atomic Swap (.tmp → os.replace, zero partial files)".
**Evidence:** ffmpeg writes its output progressively, directly to `outPath`.
On any mid-encode failure — corrupt frame, encoder error, disk full, OOM, app
killed — the partial file stays at the destination. Nothing deletes it: the
`finally` in `buildMp4` (`slideshow_service.dart:126-128`) deletes only the
temp input-frame dir (`temp.delete(recursive: true)`); `outPath` is never
touched on failure. The receipt honestly reports the failure (`verified: false`,
`'ffmpeg session failed'`), and the screen logs `'mp4: failed'`, but the
receipt's `outPath` is still displayed in the UI
(`slideshow_screen.dart:172`: `if (_receipt!.outPath.isNotEmpty)
Text(_receipt!.outPath)`), so the user sees the path of a corrupt partial
file — and a gallery scan can surface a broken MP4 next to their photos.
**Why MINOR, not MAJOR:** the failure is reported honestly (no silent success,
no data loss of source files — inputs are only read, never modified); the harm
is a stray corrupt file at a user-visible path, not a lost photo.
**Distinct from FFM-3:** FFM-3 is the unbounded await / no cancel / no timeout.
This is the output-file lifecycle, which survives even a fixed FFM-3: a
cancelled session (once cancel exists) and a failed session both leave the
same partial file unless the output goes through a temp file first.
**Not covered by PR #15:** verified in its diff — `mp4Command` passes
`outPath` straight through as the ffmpeg output argument (arg-list, `-y`,
rational framerate, even scale/pad, log tail — but no temp output, no move).
**Fix shape:** write ffmpeg output to `<outPath>.tmp` in the same directory,
then on `rc.isValueSuccess()` + `verified` (exists + length > 0) move it to
`outPath` (`File.rename`, same-directory so it is atomic on both Android
filesystems); delete the `.tmp` in `finally` on every path. One function,
`buildMp4` only.
**PR plan:** one PR, `fix(flutter): atomic MP4 export output (tmp + move on
success)` — `slideshow_service.dart` + a unit test asserting a failed session
leaves no file at `outPath` (drive the failure through the existing
`FFmpegKit` seam with an undecodable music path or a stubbed session, per the
existing `slideshow_service_test.dart` shape). Laptop verify: `flutter test`
in `app/` + on-device MP4 export with a deliberately failing input, confirm
no file appears at the destination. Folds naturally with the FFM-1 + FFM-2
flag PR (same argument list, same file) and with FFM-3's cancel PR (cancel
must also delete the `.tmp`).

---

## Duplicates re-verified still present (not re-counted)

| ID | Finding (one line) | Status at `8ffc585` |
|---|---|---|
| FFM-1 | MP4 export has no `-movflags +faststart` | Still absent. Main `:111-114` ends `-pix_fmt yuv420p $outPath`; PR #15's `mp4Command` (verified in its diff) also has no `-movflags`. |
| FFM-2 | MP4 export has no `-nostdin` / `-hide_banner` | Still absent on main and in PR #15 (its arg list is `-y`, `-framerate`, `-i`, `-vf scale/pad`, `-c:v libx264`, `-pix_fmt yuv420p` — no `-nostdin`, no `-hide_banner`, no `-loglevel`). |
| FFM-3 | ffmpeg session await is unbounded: no timeout, no cancel | Still true on main (`slideshow_service.dart:115`, `await FFmpegKit.execute(command)`); PR #15 touches the command, not cancellation. FF10-1 is the file-lifecycle half FFM-3 does not cover. |
| FFM-4 | Stale dependency comment misstates the native FFmpegKit binary | Still present verbatim at `app/android/build.gradle.kts:5-9` (`ffmpeg-kit-https:6.0-2`, verified 2026-11-27). Real binary is `ffmpeg-kit-full-gpl:2.3.0` via `ffmpeg_kit_flutter_new 5.0.0`. |
| C-M12 | Native `ExifOps` has zero production callers | Still true: `ExifOps.shiftDateTime` / `stripGps` / `setOrientation` (`native/vision-android/.../meta/ExifOps.kt:18`) are called only from `ExifOpsTest.kt`. (`ExifReader.readPhoto` IS called from `AndroidMetadataExtractor.kt:32,47` — read path only.) |
| B2 (Flutter) | EXIF `_edit` copy made AFTER the source is mutated | Covered by open draft PR #15 (M1: path-based `ExifOps` API, `writeAndVerify` re-opens a fresh `ExifInterface(path)`). Pack 7 gives no help for it — see below. |
| K3-5 | 16 KB alignment UNVERIFIED-HERE for the Flutter shell's `.so` libs | Still unproven; Pack 9 §9.3's 16 KB row is the same check restated for media libs. Laptop `llvm-readelf` / `zipalign -c -P 16` stands. |
| G-1 | No progress affordance on long operations | Still true; the MP4 export's `_running` label is the only signal. |
| M3 / QAD-2 | Cloud-erase HTTP defects + no contract test | Still true; Pack 9's worker hardening does not touch the erase path. |

## Covered by open PRs (verified against their diffs, not assumed)

- **Flutter B1** (`-framerate 0`, MP4 always fails): main
  `slideshow_service.dart:111` still has `'-framerate ${1000 ~/ durationMs}'`
  (= 0 at the 3000 ms default) — **covered by PR #15** (`mp4Framerate`
  rational, `executeWithArguments`).
- **MP4 scale/pad to common even size, `-y`, log tail:** **covered by PR #15**
  (`mp4Command`: `-y`, `scale=…:force_original_aspect_ratio=decrease,pad=…`
  with `_evenDown` targets). Main has no `-vf` at all — mixed-height photos
  fail the encode on main, fixed by the PR.
- **Manifest atomicity (`.tmp` + rename publish):** **covered by PR #16**,
  verified equivalent to `AtomicFile` for the single-writer manifest in the
  10-pack audit. The MP4 export does NOT share this shape — that is FF10-1.
- **PR #14** (rename/DCIM) and **PR #19–#22** (handbook docs) touch nothing in
  this track's scope (file lists checked: #14 rename/DCIM only; #19 README +
  PDF + manifest only).

## Verified sound / N/A (with evidence — do not re-litigate)

- **Pack 7 EXIF — no Python sanitize path exists to fix.** Zero Pillow /
  mutagen / exiftool imports in any Python file (grep `import PIL|from PIL|
  import mutagen|from mutagen|exif_transpose|exiftool` = 0). The one loose
  `PIL|…` grep hit is a false positive in an `--execute` epilog string
  (`rename_camera_prefixes.py:396`). The scripts never touch pixel data
  (rename only), so there is no transpose/strip call site. N/A-with-reasoning,
  not a finding.
- **Pack 7 does NOT fix B2.** The book's EXIF content is Python-side
  (`ImageOps.exif_transpose`, exiftool) and the notes say so explicitly; B2 is
  the native grid (Kotlin `ExifReader.kt` / `ExifOps.kt`). C-M12 (above) is
  the live form of that gap.
- **GPS scrub on export: N/A — no media ever leaves the app.** Zero
  `ACTION_SEND` / `ACTION_VIEW` / `Share.share` / `share_plus` /
  `Intent.createChooser` hits in `native/` + `app/lib/`; zero
  `MediaScannerConnection` hits. The only export is the manifest:
  `RenamerViewModel.exportManifest` (`RenamerViewModel.kt:393`) writes the
  manifest CSV text via SAF `openOutputStream(uri)` — no EXIF, nothing to
  scrub. The `_edit` copies are in-place edits beside the source, not exports;
  their EXIF handling is PR #15's M1 territory. (`ExifOps.stripGps` exists
  and is tested, but with zero production callers and no share path, wiring
  it has no call site — C-M12, not a new finding.)
- **Packs 4–6 (yt-dlp) — N/A, with the repo's own words as evidence.** Zero
  `yt_dlp|yt-dlp|youtube-dl|YoutubeDL` hits in code; the single tree-wide hit
  is `blueprints/blueprint-sections/BP-05-android-shell-permissions.md:30`:
  "No `ffmpeg_kit`, no `tflite`, no Chaquopy/Python in APK (unlike tagger —
  Vision Engine has no yt-dlp need; keep APK lean)." The `--no-playlist`
  trap, `--download-archive`, SSRF guards, and `asyncio.to_thread` rules have
  no call site here.
- **Pack 8 subtitles / Whisper — N/A.** Zero real hits: the 12
  `whisper|subtitle|srt|vtt` grep hits are all Flutter `ListTile subtitle:`
  widget parameters (`erase_screen.dart`, `manip_screen.dart`,
  `dcim_screen.dart`, `settings_screen.dart`, `slideshow_screen.dart`). No
  video playback exists at all in either shell (no `VideoPlayer`/`Chewie`;
  the viewer detail is a static `Image` bitmap,
  `ViewerScreen.kt:264-271`). No audio/ASR surface, no subtitle track
  handling.
- **Pack 8 contact sheets / waveforms — no surface; recorded as a spec note,
  not a finding** (see "Spec notes" below).
- **Pack 9 `shell=False` — sound.** Zero `shell` hits in any Python file;
  all 9 `subprocess` hits are `subprocess.run(...)` argv calls for `git`
  in `tools/` + `tests/` (`make_reference_manifest.py:38`,
  `verify_reference.py:38`, `parity_probe.py:240`,
  `test_reference_gate.py:37`). No `shell=True`, no `os.system`, no `Popen`
  anywhere. Zero ffmpeg invocations in Python at all.
- **Pack 9 Media3 Transformer — decision note, not a finding** (see "Spec
  notes"). Zero `media3|Transformer` hits. The book's only version pin
  (`media3-transformer:1.5.1`) is undated; verify before adopting.
- **Pack 10 decoder row 1 (ffmpeg not found) — N/A.** The Flutter shell
  bundles `ffmpeg_kit_flutter_new: ^5.0.0` (`app/pubspec.yaml:50`, locked in
  `pubspec.lock`); the single FFmpegKit call site
  (`slideshow_service.dart:115`) never touches a system ffmpeg on PATH.
- **Pack 10 decoder row 6 (WebM/AV1 instead of MP4) — sound on main.** The
  MP4 export forces `-c:v libx264 -pix_fmt yuv420p` (main `:114`; PR #15's
  `mp4Command` keeps both). No AV1 path exists.
- **Pack 10 dropped rows — checked, none live:** "Tagging MP3 degraded
  audio quality" — N/A (no audio tagging anywhere in the repo). "`scale=
  1280:-1` crashes" — N/A on main (no `-vf` in the MP4 command) and sound in
  PR #15 (explicit even dimensions via `_evenDown` + pad). "Exported GIF
  looks grainy" — N/A (GIF is Dart `package:image` `encodeGif`,
  `slideshow_service.dart:56`, not ffmpeg — the palette recipe does not
  apply). "CPU pegged at 100% during batch 4K transcodes" — N/A (no batch
  transcodes; one user-initiated export at a time).
- **Loudnorm — zero hits.** `grep -rni loudnorm` = 0 across the tree. The
  book's TP inconsistency (-1.5 vs -1 dBTP) touches no code here.
- **Single heavy-op queue — no distinct gap.** Exactly one ffmpeg call site
  exists in the whole app (`slideshow_service.dart:115`), guarded by the
  slideshow screen's single `_running` flag (`slideshow_screen.dart:26`,
  set in `_run`/`_runMp4`, reset in `finally`). Two MP4 exports cannot run
  concurrently. Cross-tab concurrency (MP4 export + a manip op) is possible
  in theory but names no demonstrable collision — manip uses package:image,
  not ffmpeg, and the book's "4 FFmpeg jobs at once OOM-kills mobile" needs
  four ffmpeg jobs, of which this repo has one. Covered by FFM-3 (cancel)
  and G-1 (progress); no separate finding.

## Considered and rejected (investigated, not filed)

- **"No `exif_transpose` in the Python tooling."** Refuted: the scripts never
  touch pixel data, so there is nothing to transpose. The absence is correct.
- **Music-path pre-flight for the MP4 export.** The image inputs ARE
  validated before ffmpeg runs (each is decoded via package:image
  `decodeJpg`/`decodePng` in `buildMp4`; undecodable inputs are skipped and
  zero decodable frames returns an early `'no decodable photos'` receipt).
  The optional `musicPath` gets no `existsSync` check — but a missing/corrupt
  music file fails gracefully inside ffmpeg with a failed receipt (+ log tail
  under PR #15), no crash, no data loss. A one-line `existsSync` check would
  be nicer; it is polish, not a defect.
- **Uncapped `File.readAsBytes()` on the Dart slideshow inputs** (the
  C-M5 shape, Dart side). Refuted as a finding: inputs are single
  user-picked photos via the file picker, not a bulk directory scan, and a
  decode failure is handled gracefully. No bulk-scan exposure exists on
  this path.
- **Contact sheets as a MINOR capability finding.** Refuted as a finding
  (see spec note below): the viewer has no video playback at all, so a
  contact sheet would be the first video-preview surface, not an incremental
  one — and the S5/MP7 viewer scope (grid + detail + 11 photo / 10 video
  metadata fields) never included it. No specced scope to violate.
- **"No yt-dlp / no Media3 / no MCP server" as findings.** All refuted: none
  of these is a requirement for this repo. The repo's own blueprint states
  the yt-dlp position explicitly (see above).

## Spec notes (not findings — Glenn's call if ever specced)

- **Contact sheets / waveform previews for the viewer.** The viewer shows
  photo/video thumbnails + metadata and has no video playback; a contact
  sheet (`fps=…`, `tile=4x3`) would be the first way to see inside a clip
  without playing it, and a `showwavespic` PNG would be the first audio
  preview surface (the viewer has no audio playback either). Concrete user
  value exists (video QA without opening each clip) but the capability was
  never specced, so this is a product decision, not a defect. If specced,
  the book offers three cadences — `fps=1/10` (Pack 3), `fps=1/15`
  (Pack 8 §4), `fps=1/30,tile=4x4` (Pack 8 §3) — and exactly one must be
  pinned per pipeline before implementation. Do not pick a cadence here.
- **Media3 Transformer as the FFmpegKit alternative.** Migration decision,
  not a fix. The Transformer covers trim/transcode/mux with hardware
  acceleration but not FFmpegKit's filtergraph or loudnorm paths; any plan
  needs a capability-by-capability gap list first, and the book's 1.5.1 pin
  is undated (verify currency). The 16 KB check (K3-5) applies to either
  native payload.
- **Future renamer MCP tool schema.** No MCP tools exist in this repo (see
  the MCP track's findings for the full N/A verification); Pack 4's schema
  discipline would apply only if tools are ever built. The MCP track owns
  that spec note.

## Book-internal inconsistencies (recorded, not repo findings)

- Loudnorm true-peak: `-1.5 dBTP` (Pack 2) vs `-1 dBTP` (Pack 10 Golden
  Rule 6, Prompt 1, decoder row 12). Zero loudnorm hits in this repo — no
  code touches it. Pin one value per pipeline if loudnorm is ever adopted.
- Contact-sheet cadence: `fps=1/10` (Pack 3) vs `fps=1/15` (Pack 8 §4) vs
  `fps=1/30,tile=4x4` (Pack 8 §3). Zero contact sheets in this repo. See the
  spec note above.
- Throttle: `--sleep-interval 3` (Pack 4) vs `2` (Pack 9 §3, decoder row 2).
  No yt-dlp in this repo. Irrelevant here.

## Suggested PR split (build order)

1. **FF10-1 — atomic MP4 export output (tmp + move on success)**
   (`slideshow_service.dart` + unit test). Folds with the FFM-1 + FFM-2 flag
   PR (same argument list, same file) and with FFM-3's cancel PR (cancel must
   also delete the `.tmp`). One PR total for the MP4 export hardening if
   Glenn prefers a single pass; the three findings are separable by flag /
   cancel / output-lifecycle if he prefers them split.
