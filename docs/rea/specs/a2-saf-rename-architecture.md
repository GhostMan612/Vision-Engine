# A2 — SAF rename architecture (one filesystem seam)

- **Item:** A2 (auto-copy spec Part A, differentiator #2).
- **Status on main `cef63f8` (verified by direct read): OPEN.** The SAF
  layer is still ad-hoc per call site; no single filesystem seam exists.
- **License verdict: IDEAS-ONLY.** Sources are GPL (Amaze GPL-3.0,
  Material Files GPL-3.0-or-later) — clean-room behavioral spec, never
  paste source.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Amaze File Manager**, `TeamAmaze/AmazeFileManager`, `release/4.0`
  head `a4326abf71bd0963ff1c7f9e7405e725121b150d`, GPL-3.0. Pattern M-1:
  `HybridFile` — one file object with per-backend modes, including a
  DOCUMENT_FILE mode; the rename dispatch calls the SAF rename operation
  inside a try/catch. Do NOT lift: the single-global-root holder (exactly
  two mutable static variables holding the SAF root URI and the volume
  label) — Vision's multi-grant `GrantStore` is already better; and the
  check-then-rename pre-checks — the same TOCTOU shape as Vision's own
  `destinationExists` → `rename` bug.
- **Material Files**, `zhanghai/materialfiles`, `master` head
  `93c333960aa897836ba3f215a19d0cb0de494db1`, GPL-3.0-or-later. Pattern
  MF-1: `DocumentFileSystem.kt` (139 lines) — a filesystem class backed
  by a filesystem provider; a `getOrNewFileSystem(treeUri)` operation
  resolves a tree URI to a filesystem instance; SAF attributes are
  exposed through an attribute-view seam. The design point: SAF is
  wrapped so the rest of the app talks to a *filesystem*, not to
  DocumentFile calls scattered through UI code.

## Current state on main `cef63f8` (verified by direct read)

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt`
  (whole file — ad-hoc per-call-site backend).
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt:73-91`
  (pre-check via `backend.destinationExists`, skip "target already
  exists").
- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantStore.kt`
  (DataStore `vision_grants`, `grant_uris` set at :23).

## Behavior to implement

Wrap SAF so the rest of the app talks to **one filesystem seam**, not to
DocumentFile calls scattered through call sites: a single provider that
turns a tree URI into a filesystem instance, through which
rename/copy/exists/displayName all go, so the rename-truth rules from A1
live in exactly one tested layer. Keep Vision's per-call
`treeUri`/`treeDocumentId` parameters (do NOT regress to Amaze's
single-global-root holder). This is a refactor of existing behavior, not
a feature — observable rename behavior must not change.

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt`
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt:73-91`
- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantStore.kt`

## Acceptance

- (a) All SAF operations route through the one seam.
- (b) No call site outside the seam touches `DocumentsContract` /
  `DocumentFile` directly.
- (c) Existing rename tests pass unchanged.
- (d) A1's three-outcome rule is enforced in the seam, not duplicated
  per caller.

## Verification

- Gradle gate (full:
  `:vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug`).
- Device check on B160V.

## Sequence

- After A1. A1 first (one seam), A2 second (one architecture).

## What NOT to lift

- Amaze's single-global-root holder (Vision's multi-grant store is
  already better).
- Amaze's check-then-rename pre-checks (TOCTOU shape).

## Sources

- Pass-2 report §2.3 (Amaze M-1) and §2.4 (Material Files MF-1);
  auto-copy spec A2.
