# A7 + A8 — CLOSED: slideshow framerate (B1) + atomic MP4 export (FF10-1)

- **Items:** A7 (B1, slideshow framerate) + A8 (FF10-1, atomic MP4
  export), auto-copy spec Part A, differentiators #7–#8.
- **Status on main `cef63f8` (verified by direct read): DONE.** Both
  behaviors are already implemented. This spec records the evidence so
  no one re-implements them, and records the verification still owed
  (device checks).
- **License verdict: VISION-NATIVE.** A7 was a Vision-native bug fix
  (root cause found in Vision's own code by pass 2, correction C6); A8
  follows the atomic-export shape from the exif_kit pattern (MIT, pattern
  only — no code reproduced). No candidate code was copied.

## A7 — B1 framerate (DONE)

### Source

Pass-2 correction C6: the root cause was in Vision's own code —
`app/lib/features/slideshow/slideshow_service.dart:111` built the
command with a literal `-framerate ${1000 ~/ durationMs}`; the default
`durationMs = 3000` makes `1000 ~/ 3000 = 0` → a literal `-framerate 0`
(the FFmpeg error). There was also no output rate (`-r` / `fps`
absent).

### Current state on main `cef63f8` (verified by direct read)

- `app/lib/features/slideshow/slideshow_service.dart:169` —
  `mp4Framerate(int durationMs)` — a named function computing the
  framerate from the duration.
- `:167-168` — a comment naming the old `1000 ~/ durationMs` bug.
- `:208-209` — the command now uses `'-framerate', mp4Framerate(durationMs)`.

### Remaining work

- **Device verification only:** run a real slideshow export on B160V
  and confirm the MP4 is produced with a valid framerate (Glenn's
  device leg — the code fix landed via PR #15/#27, but it was
  root-caused in code and never run on device).

## A8 — FF10-1 atomic MP4 export (DONE)

### Source

The atomic-export shape: encode to a temp sibling, verify, rename over
the destination, delete the temp on failure — the same temp+flush+rename
shape as A6 and DF-1, following the exif_kit *shape* (cleaned copy +
delete-on-failure, MIT, pattern only).

### Current state on main `cef63f8` (verified by direct read)

- `app/lib/features/slideshow/slideshow_service.dart:91` —
  `tmpPath = '$outPath.tmp'`; the export encodes to `tmpPath` (:120),
  verifies the temp (:131), renames over `outPath` (:133), and deletes
  the temp on failure (:150-151).

### Remaining work

- **Device verification only:** run a real MP4 export on B160V and
  confirm no partial file is left after a failed export (Glenn's device
  leg).
- Refinement (not a gap): the temp name is a fixed `$outPath.tmp` —
  the DF-1 spec's unique-temp-name refinement applies here too if a
  second export ever runs concurrently. Do not change it without a
  failing test.

## Acceptance (both)

- (a) Slideshow export produces a playable MP4 with a valid framerate
  on B160V.
- (b) A failed MP4 export leaves no partial file on B160V.

## Verification

- Device check on B160V (both items). No further laptop gate needed —
  the code is on main.

## Sources

- Pass-2 report §2.1 / correction C6 (B1 root cause); auto-copy spec
  A7/A8; pass-1 report §2a (B1/B2).
