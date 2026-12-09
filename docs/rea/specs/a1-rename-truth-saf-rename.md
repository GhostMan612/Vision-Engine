# A1 — Rename truth after a SAF rename (post-rename re-read on the null-URI path)

- **Item:** A1 (auto-copy spec Part A, differentiator #1). Highest-value
  pattern in the whole REA pass.
- **Status on main `cef63f8` (verified by direct read): PARTIALLY DONE.**
  PR #53 ("fix(native): P0 undo truth on abort + atomic run lock",
  merged as `1f6685d`) fixed the non-null verification downgrade: a rename
  whose result URI is non-null is now re-read with a retry-once helper, and
  a failed re-read downgrades it to UNVERIFIED — never to SKIPPED — keeping
  the post-rename URI so the manifest stamps it `renamed_unverified`,
  which stays restorable. **Still open: the null-URI seam.** When the
  rename call returns null, the code still stamps SKIPPED ("rename
  refused") with no re-read attempt. That is the remaining work in this
  spec.
- **License verdict: IDEAS-ONLY.** Sources are GPL (Amaze GPL-3.0,
  Material Files GPL-3.0-or-later) — clean-room behavioral spec, never
  paste source. The OSS-D2 gate does not change this: GPL items are
  ideas-only in any case.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Amaze File Manager**, `TeamAmaze/AmazeFileManager`, `release/4.0`
  head `a4326abf71bd0963ff1c7f9e7405e725121b150d`, GPL-3.0. Pattern M-2:
  PR #4611 (OPEN, unmerged, head `015f7cff`, +3/−1, 1 file
  `MainActivityHelper.java`, closes #4610): success = rename boolean OR
  (target is DOCUMENT_FILE or OTG **and** a post-rename existence probe
  on the expected target succeeds); the probe is gated to SAF-backed
  targets only. Pre-existing comment on live `release/4.0`:
  `DocumentFile.renameTo()` may return false even when the rename
  succeeds.
- **Material Files**, `zhanghai/materialfiles`, `master` head
  `93c333960aa897836ba3f215a19d0cb0de494db1`, GPL-3.0-or-later. Pattern
  MF-4: `provider/document/resolver/DocumentResolver.kt:489-508` — SAF
  rename = `DocumentsContract.renameDocument(...)`; null return →
  `ResolverException`; the path cache is evicted **before** the call —
  "in case a rename actually succeeded despite exception".
- Supporting evidence: Aves CHANGELOG v1.15.5 (2026-10-02), Fixed:
  "failing to rename or move files on SD card" — Aves hit and fixed the
  same SAF rename failure class (CHANGELOG-level evidence; the rename
  dispatch file was not resolved in pass 2).

## Current state on main `cef63f8` (verified by direct read)

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`:
  the non-null path now re-reads via a retry-once helper (`readVerifiedName`,
  retrying the display-name read once; a provider can serve a stale cached
  name immediately after a rename, so a single stale read must never
  downgrade a successful rename) and stamps UNVERIFIED (never SKIPPED)
  when the re-read fails, keeping the post-rename URI so the manifest
  stamps it `renamed_unverified`, which stays restorable.
- **The null-URI seam is still present:** when the rename call returns
  null, the code returns the outcome SKIPPED with reason "rename refused"
  — with no re-read attempt. A rename that actually happened but whose
  call returned null is therefore still stamped `skipped`, and undo can
  never restore it (only rows stamped `renamed` are restorable).
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt:21-26`
  calls `renameDocument` directly and returns a nullable result with no
  try/catch and no null-vs-exception distinction.
- `native/vision-core/src/main/kotlin/com/visionengine/core/rename/Manifest.kt:246`
  (`isRestorable` — a row is restorable only when its status is the
  renamed status).

## Behavior to implement (remaining work)

Treat a null rename return as *unknown*, not *refused*:

1. On a null return, re-read the target by display name (and/or probe
   existence on the expected target URI) **before** stamping any
   outcome — a rename that actually happened must never be stamped
   `skipped`. Reuse the retry-once re-read helper PR #53 added for the
   non-null path; do not write a second re-read mechanism.
2. Distinguish three outcomes: re-read confirms the new name →
   RENAMED; re-read confirms the old name still there → SKIPPED
   (genuinely refused); re-read inconclusive → UNVERIFIED, never
   SKIPPED.
3. In the SAF backend's rename operation, catch the exception path
   separately from the null path (null is not the same as exception —
   the Material Files distinction) and invalidate any cached state on
   rename *attempt*, not on success.
4. Do NOT lift Amaze's existence probe verbatim as the only check —
   Vision's existing display-name re-read is stronger; extend it to
   the null path instead of replacing it.

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`
  (null-URI path; the retry-once re-read helper already there)
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt`
  (rename operation: null vs exception distinction, cache invalidation
  on attempt)
- `native/vision-core/src/main/kotlin/com/visionengine/core/rename/Manifest.kt:246`
  (`isRestorable`; undo skips non-restorable rows)

## Acceptance

- (a) A rename whose rename call returns null but whose target re-read
  shows the new name is recorded `renamed` and is restorable
  (`isRestorable` true).
- (b) A genuinely refused rename is recorded `skipped`.
- (c) An inconclusive rename is recorded `unverified`, never `skipped`.
- (d) No manifest row stamped `skipped` can be a rename that happened.
- (e) Undo restores every row stamped `renamed`.

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` — add/extend
  `RenameExecution` unit tests covering null-return-with-success,
  null-return-with-refusal, null-return-inconclusive).
- Device check on B160V (real SAF rename on device storage).

## Sequence

- After PR #16 (merged) and PR #53 (merged) — same files. This spec's
  remaining work is the null-URI seam on top of what #53 built. Build
  A2 (the SAF seam) after this item, not before it.

## What NOT to lift

- Amaze's existence probe verbatim as the only check (Vision's
  display-name re-read is stronger).
- Amaze's check-then-rename pre-checks (same TOCTOU shape as Vision's
  own `destinationExists` → `rename` bug).

## Sources

- Pass-2 report §2.3 (Amaze M-2, MF-4 in §2.4); auto-copy spec A1;
  pass-1 report §2c (M-2, highest-value pattern).
- Amaze PR #4611 (`MainActivityHelper.java`); Material Files
  `DocumentResolver.kt:489-508`.
