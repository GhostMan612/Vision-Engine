# A10 — API-level storage adaptation (branch storage ops by API level)

- **Item:** A10 (auto-copy spec Part A, differentiator #10).
- **Status on main `cef63f8` (verified by direct read): OPEN.**
- **License verdict: REUSABLE-GATED (Aves, BSD-3-Clause).** The pattern
  is license-compatible in principle, gated on OSS-D2 + attribution.
  **OSS-D2 gate: Vision has no license file on main; nothing may be
  copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Aves Libre**, `deckerst/aves`, `develop` head `a0a34d2c`, v1.15.14,
  **BSD-3-Clause — reusable-gated.** Pattern A-3: `lib/model/source/
  collection_source.dart` — an enum for storage type with **per-API
  branches** that switch the write strategy by platform version: one
  branch for direct I/O (API 21–28), one for MediaStore insert-or-update
  (API 29), one for MediaStore create-write-request (API 30+); the
  delete branch switches between direct delete and a MediaStore
  create-delete-request for API 30+. The `FILE` branch (direct I/O) is
  **NOT to be lifted** — Vision is SAF-only by Glenn's S3 decision; the
  `FILE` branch is the regression path. The takeaway is the *branching
  shape* (one source enum, per-API strategy), not the direct-I/O branch.
  Attribution: copy the BSD-3-Clause `LICENSE` verbatim from
  `deckerst/aves@a0a34d2c` into `docs/third-party/aves-LICENSE` (record
  the exact copyright line from that file) +
  `THIRD_PARTY_LICENSES.md` entry.

## Current state on main `cef63f8` (verified by direct read)

- No per-API storage branching exists in
  `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/` or
  `native/vision-android/src/main/kotlin/com/visionengine/android/saf/`.
- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantStore.kt`
  (DataStore `vision_grants`, `grant_uris` set at :23).
- Vision targets API 34 (B160V, Android 14) and native `targetSdk = 36`.

## Behavior to implement

Branch storage operations by API level through one enum: the SAF path
for all supported versions (Vision's only write path), with the branch
points explicit so a future API-level behavior change (a new MediaStore
requirement, a new SAF capability) lands in one place. Do NOT add a
direct-I/O branch — SAF-only is Glenn's S3 decision and the Aves `FILE`
branch is explicitly excluded. The enum must name the API level it
applies to; a branch that silently applies to the wrong version is a
regression.

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt`
- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantStore.kt`

## Acceptance

- (a) Storage ops route through one per-API-level enum.
- (b) No direct-I/O path exists anywhere in the tree.
- (c) The behavior on API 34 (B160V) is unchanged.

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` +
  `:vision-android:testDebugUnitTest`); device check on B160V.

## Sequence

- After A2 (the SAF seam) — the API-level branching lives inside the
  seam, not beside it.

## What NOT to lift

- Aves's `FILE` branch (direct I/O — the regression path; Vision is
  SAF-only).
- Aves code (reusable-gated — the *shape* is the takeaway, and only
  after OSS-D2 + attribution).

## Sources

- Pass-2 report §2.1 (Aves A-3); auto-copy spec A10; pass-1 report §2a
  (A-3).
