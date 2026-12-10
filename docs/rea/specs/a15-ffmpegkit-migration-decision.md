# A15 — MM-D6: FFmpegKit migration decision (DECISION — do not settle)

- **Item:** A15 (auto-copy spec Part A, differentiator #15). Decision
  MM-D6: what replaces the retired FFmpegKit.
- **Status on main `cef63f8` (verified by direct read): OPEN — DECISION.**
  `app/pubspec.yaml:50` still pins `ffmpeg_kit_flutter_new: ^5.0.0`
  (retired upstream). **Do not settle this decision inside a PR body or
  inside a build — present the options and wait for Glenn's call.**
- **License verdict: DECISION INPUT ONLY (FFmpegKitNext + maintained
  fork, LGPL-3.0).** The fork artifact is the practical path if Option 1
  is chosen. No code is copied by this spec.

## Source (behavioral spec only — no candidate code is reproduced here)

- **FFmpegKitNext**, `arthenica/ffmpeg-kit-next`, main `d031df3`,
  9.0.2, **LGPL-3.0**. Pattern F-1: the upstream `arthenica/ffmpeg-kit`
  is **retired** (2026-01-06) and its binaries were **removed from Maven
  Central** (2026-04-01). The maintained fork is
  `ffmpegkit-maintained/ffmpeg` — Maven Central latest
  `dev.ffmpegkit-maintained:ffmpeg-kit-full:8.1.9` (2026-09-26); the
  fork README still cites 8.1.7 (pass-2 correction C8 — pin **8.1.9**,
  not 8.1.7). The fork README says: **h264_mediacodec is NOT included
  in its LGPL build** (the maintained fork's LGPL "full" variant omits
  the MediaCodec hardware encoder — a one-line correction to pass 2's
  claim). Untested on-device: whether `h264_mediacodec` is present in
  the fork's LGPL full build (the fork README says it is not; a device
  check would confirm).
- **Do NOT lift the retired `full-gpl:2.3.0`** — what Vision ships now:
  retired, binary-removed, zero attribution. The migration is off it,
  not deeper into it.
- **The libx264 codec trap:** an LGPL `full` build cannot contain x264
  (x264 is GPL). Swapping the group ID without changing the encoder
  breaks every encode. Any migration must change the encoder together
  with the artifact.

## The three options (present to Glenn; do not settle)

1. **Migrate to the maintained fork, LGPL build, `h264_mediacodec`.**
   The fork's LGPL "full" variant omits the MediaCodec hardware
   encoder — the `h264_mediacodec` presence is untested on-device and
   the fork README says it is not included. If the encoder is absent,
   the migration must also change the encoder (see the codec trap).
2. **Migrate to the maintained fork, GPL build.** Accepts the GPL-3.0
   effect on the app (the same effect Vision already has from shipping
   `full-gpl:2.3.0` — but now with attribution and a maintained
   artifact). Requires the OSS-D2 license decision to be made first
   (the app's license must be compatible with GPL-3.0).
3. **Drop FFmpegKit; use MediaCodec + MediaMuxer directly.** No
   third-party FFmpeg at all. The largest build, but the only option
   that removes the FFmpeg licensing question entirely. Requires
   re-implementing the slideshow MP4 export (A7/A8) on MediaCodec.

## Current state on main `cef63f8` (verified by direct read)

- `app/pubspec.yaml:50` — `ffmpeg_kit_flutter_new: ^5.0.0` (retired
  upstream).
- `app/lib/features/slideshow/slideshow_service.dart` (the slideshow
  MP4 export that depends on FFmpegKit — A7/A8 fixes are in this file).
- No build configuration verification exists for the FFmpegKit build
  (MM-2: no buildconf verification, no SBOM entry for the GPL binary —
  see LIC-1 in the audit findings).

## What this spec does NOT do

- It does not choose an option. It does not migrate anything. It does
  not change `pubspec.yaml`. It records the options, the codec trap,
  and the untested encoder question so Glenn can decide.

## Verification (after Glenn decides)

- The chosen option's acceptance: the slideshow MP4 export still works
  on B160V (A7/A8 acceptance), the encoder is verified present on
  device, and the license/attribution entries are in
  `docs/THIRD_PARTY_LICENSES.md` + the Settings Licenses entry.

## Sources

- Pass-2 report §2.10 (FFmpegKitNext F-1) and correction C8 (pin 8.1.9);
  auto-copy spec A15; Multimedia audit (MM-2, MM-D6); OSS Licensing
  audit (LIC-1).
