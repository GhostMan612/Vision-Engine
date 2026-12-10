# A12 — Grant flow hardening (persist helper + URI-shape validation + per-grant records)

- **Item:** A12 (auto-copy spec Part A, differentiator #12).
- **Status on main `cef63f8` (verified by direct read): OPEN.**
  `GrantStore.kt:23` still holds `grant_uris` as a set of URIs, not
  per-grant records.
- **License verdict: IDEAS-ONLY (Material Files, GPL-3.0-or-later).**
  Clean-room behavioral spec, never paste source.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Material Files**, `zhanghai/materialfiles`, `master` head
  `93c333960aa897836ba3f215a19d0cb0de494db1`, **GPL-3.0-or-later**.
  Pattern MF-5: a preferences helper with an explicit **Boolean
  persist operation**; a **URI-shape validation operation**; and a
  **per-grant record** (a URI **with a display name**). The design
  point: a grant is a *record* (URI + display name + whatever else the
  grant needs), not a bare URI string in a set — and every preference
  write goes through a named helper, not an inline edit.

## Current state on main `cef63f8` (verified by direct read)

- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantStore.kt:23`
  — `stringSetPreferencesKey("grant_uris")` — a set of URIs, not
  per-grant records.
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt:120`
  (`selectGrant`).
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`
  (the rename pipeline that consumes grants).

## Behavior to implement

1. Replace the bare `grant_uris` string set with **per-grant records**
   (URI + display name, extensible for whatever else a grant needs).
2. Add a named **Boolean persist helper** for preference writes (no
   inline edits).
3. Add a **URI-shape validation operation** that rejects a malformed
   grant URI before it is stored (never store a URI the app cannot use).
4. Migrate existing stored grants (the old set) to records on first
   run — do not drop a user's existing grants.

## Target

- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantStore.kt`
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt:120`

## Acceptance

- (a) Every stored grant is a record (URI + display name).
- (b) A malformed grant URI is rejected at store time with a named error.
- (c) Existing grants migrate to records on first run (no grant loss).
- (d) No inline preference edit exists outside the named helpers.

## Verification

- Gradle gate (`:vision-android:testDebugUnitTest` +
  `:vision-app:testDebugUnitTest` — add grant-migration + validation
  tests).
- Device check on B160V (re-pick a folder after the migration; the
  grant must survive).

## Sequence

- After A2 (the SAF seam) — the per-grant records are consumed by the
  seam. S3 revoke-then-re-pick device proof (still unverified) should be
  re-run after this item lands.

## What NOT to lift

- Material Files code (GPL — ideas-only).
- Amaze's single-global-root holder (Vision's multi-grant store is
  already better).

## Sources

- Pass-2 report §2.4 (Material Files MF-5); auto-copy spec A12.
