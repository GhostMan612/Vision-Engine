# A4 — Conflict handling + name validation (resolve deterministically at plan time)

- **Item:** A4 (auto-copy spec Part A, differentiator #4).
- **Status on main `cef63f8` (verified by direct read): OPEN.** No
  same-name early return was found by grep in Vision's renamer files
  (grep-scoped, not exhaustive — the plan builder was not read
  line-by-line); the plan-time collision reporting exists but the
  deterministic `(n)` resolution and pre-plan validation do not.
- **License verdict: IDEAS-ONLY.** Sources are proprietary (X-plore)
  and GPL (Amaze GPL-3.0, Material Files GPL-3.0-or-later) — clean-room
  behavioral spec, never paste source.

## Source (behavioral spec only — no candidate code is reproduced here)

- **X-plore**, proprietary. Pattern X-4: batch-rename doc — "In case of
  name conflict, X-plore adds number (n) in brackets to avoid name
  duplication."
- **Amaze File Manager**, `TeamAmaze/AmazeFileManager`, `release/4.0`
  head `a4326abf71bd0963ff1c7f9e7405e725121b150d`, GPL-3.0. Pattern M-4:
  PR #4347 (MERGED 2026-07-03, `f4c5c643789a`, +10/−3, fixes #4340) —
  same-name rename guard, live at `MainActivityHelper.java:348-353`.
  PR #4584 (MERGED 2026-07-21, `c7965a08cee3`, +3/−2, fixes #4560) —
  rename-from-drawer uses the selected item's own mode + parent, not
  ambient nav state, live at `MainFragment.java:1065-1072`.
- **Material Files**, `zhanghai/materialfiles`, `master` head
  `93c333960aa897836ba3f215a19d0cb0de494db1`, GPL-3.0-or-later. Pattern
  MF-7: `provider/document/DocumentCopyMove.kt:27-51` (copy) and `:63-95`
  (move) — pre-check whether the target exists; if exists and no
  replace-existing flag → a file-already-exists error; if
  replace-existing → remove the target first. `filelist/FileNameDialogFragment.kt:15-32`:
  empty → file-name-error-empty; invalid as a file name →
  file-name-error-invalid; a file with that name already exists →
  file-name-error-already-exists.

## Current state on main `cef63f8` (verified by direct read)

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt:73-91`
  (pre-check via `backend.destinationExists`, skip "target already
  exists") and `:367-412` (plan-time collision reporting).
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt:120`
  (`selectGrant`) and `:221` (`execute`).
- No same-name early return found by grep in Vision's renamer files —
  grep-scoped, not exhaustive; the plan builder was not read line-by-line.
  Tinsel must confirm the absence by reading the plan builder before
  claiming the guard is missing.

## Behavior to implement

1. **Deterministic conflict resolution at plan time** — when the planned
   target exists, append `(n)` (X-plore rule) instead of failing or
   silently skipping; the `(n)` assignment must be computed in the plan,
   not discovered at execute time.
2. **Same-name early return** — renaming a file to its own current name
   is a no-op, detected before any SAF call.
3. **Pre-plan name validation** — empty / separator-containing /
   duplicate names are rejected before a rename op is even constructed
   (Material Files' three error classes).
4. **Grant-context correctness** — execute uses the selected grant's own
   mode + parent, not ambient nav state (Amaze PR #4584 shape).
- Acknowledge the TOCTOU window openly: check-then-rename cannot be
  atomic under SAF — the same window exists in Material Files; no fix is
  available from either side. Either deterministic resolution (this
  item) or probe-after-rename (A1) is defensible; silently skipping is
  not.

## Target

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt:73-91`
  and `:367-412`
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt:120,221`

## Acceptance

- (a) A planned rename onto an existing name resolves to a deterministic
  `(n)` name in the plan.
- (b) Same-name rename is a no-op with no SAF call.
- (c) Empty/invalid/duplicate names are rejected at plan time with a
  named error.
- (d) Execute under grant A never touches grant B's tree.

## Verification

- Gradle gate (`:vision-app:testDebugUnitTest` — plan-builder unit
  tests); device check on B160V for the `(n)` resolution path.

## Sequence

- After A1 (the three-outcome rule) — A4's plan-time resolution and A1's
  execute-time truth must agree on what "conflict" means.

## What NOT to lift

- X-plore / Amaze / Material Files code (proprietary / GPL — ideas-only).
- Amaze's check-then-rename pre-checks as an atomicity claim (TOCTOU
  window acknowledged, not fixed).

## Sources

- Pass-2 report §2.3 (Amaze M-4), §2.4 (Material Files MF-7), §2.5
  (X-plore X-4); auto-copy spec A4.
