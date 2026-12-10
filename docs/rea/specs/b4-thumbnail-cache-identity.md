# B4 — Thumbnail cache identity (device + inode + size + mtime + rotation)

- **Item:** B4 (auto-copy spec Part B, GUI/UX #4).
- **Status on main `cef63f8` (verified by direct read): OPEN.**
- **License verdict: IDEAS-ONLY (Amaze, GPL-3.0) + REUSABLE-GATED
  (Coil, Apache-2.0).** The Amaze key shape is a behavioral spec (GPL —
  never paste). The Coil cache is a library dependency (OSS-D2-gated).
  **OSS-D2 gate: Vision has no license file on main; nothing may be
  copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Amaze File Manager**, `TeamAmaze/AmazeFileManager`, `release/4.0`
  head `a4326abf71bd0963ff1c7f9e7405e725121b150d`, **GPL-3.0**.
  Pattern M-3: the thumbnail cache key includes the **device + inode +
  size + mtime** — a file's identity is not its path (a path can be
  reused by a different file) but its filesystem identity. **Do NOT
  lift the Amaze key verbatim without the rotation fix** — an identity
  key without rotation still serves rotated thumbs (see B3).
- **Coil**, `coil-kt/coil`, `main` head `62da3e73`, 3.6.3, **Apache-2.0
  — reusable-gated.** Pattern C-3: the disk cache key includes the
  request parameters (including transformations) — a thumbnail cached
  under one set of parameters is never served for a different set.
  The takeaway: the cache key must include *everything* that changes
  the output — including rotation.

## Current state on main `cef63f8` (verified by direct read)

- No thumbnail cache identity key exists in
  `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/`.
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/VideoFrames.kt`
  (`frameToJpeg` — no rotation read, see B3).
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`.

## Behavior to implement

The thumbnail cache key must be **device + inode + size + mtime +
rotation** — a file's identity is its filesystem identity (not its
path), and the rotation is part of the output (a rotated thumbnail is
a different image from an unrotated one). Any change to any component
invalidates the cached thumbnail. The key must be computed from the
file's actual metadata, not from a cached copy of it.

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/VideoFrames.kt`
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`

## Acceptance

- (a) Replacing a file at the same path (different inode) does not
  serve the old thumbnail.
- (b) Rotating a video invalidates its cached thumbnail.
- (c) A file whose size or mtime changed does not serve the old
  thumbnail.

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` — add cache-identity
  tests: same-path-different-inode, rotation-change, size-change).
- Device check on B160V.

## Sequence

- With B2 (the Coil loader stack) and B3 (rotation) — the three are one
  stack. Do not build B4 alone and leave the rotation out of the key.

## What NOT to lift

- Amaze's key verbatim without the rotation fix (still serves rotated
  thumbs).
- Amaze code (GPL — ideas-only).

## Sources

- Pass-2 report §2.3 (Amaze M-3), §2.8 (Coil C-3); auto-copy spec B4.
