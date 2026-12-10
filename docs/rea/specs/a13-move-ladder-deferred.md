# A13 — Move ladder (DEFERRED — design only, do not build)

- **Item:** A13 (auto-copy spec Part A, differentiator #13).
- **Status on main `cef63f8` (verified by direct read): DEFERRED.**
  This spec records the design so it is not lost; it is **not** a build
  instruction. Do not build it until Glenn approves the move feature.
- **License verdict: IDEAS-ONLY (Material Files GPL-3.0-or-later,
  X-plore proprietary).** Clean-room behavioral spec, never paste source.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Material Files**, `zhanghai/materialfiles`, `master` head
  `93c333960aa897836ba3f215a19d0cb0de494db1`, **GPL-3.0-or-later**.
  Pattern MF-6: `provider/document/DocumentCopyMove.kt:27-51` (copy) and
  `:63-95` (move) — the copy/move operation with a fallback shape.
  `provider/document/resolver/DocumentResolver.kt:489-508` — SAF rename =
  `DocumentsContract.renameDocument(...)`; null return → a resolver
  exception; the path cache is evicted **before** the call — "in case a
  rename actually succeeded despite exception".
- **X-plore**, proprietary. Pattern X-2: vendor docs — move operations
  with the same rename semantics as its batch rename (template language,
  `/` sub-folder moves, `(n)` conflict suffix).

## Design (recorded, not to build)

A move is a **ladder**, not a single call:

1. **Same-parent rename** — a move within the same parent is a rename
   (the SAF rename operation), not a copy+delete.
2. **Cross-parent move** — a SAF move operation when the provider
   supports it; fall back to **copy + delete** when it does not.
3. **Copy + delete fallback** — copy first, verify the copy (hash), then
   delete the source. Never delete before the copy is verified.
4. **Rename-must-succeed-anyway rule** — a rename that actually
   happened must be recorded as renamed even if the call returned null
   (the A1 rule applies to every rung of the ladder).

## Why deferred

Vision's renamer is rename-only today (S2/S4 scope). A move feature is
a product decision (Glenn's call) — it changes the renamer's contract
(rename → move), the manifest's semantics (a move is a rename across
parents, and undo must restore across parents), and the SAF surface.
Do not build it as a side effect of the REA work.

## Target (when approved)

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt`
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`

## Acceptance (when approved)

- (a) Same-parent move is a rename (one SAF call).
- (b) Cross-parent move falls back to copy+delete only when the SAF
  move operation is unavailable.
- (c) The source is deleted only after the copy is hash-verified.
- (d) A move that happened is never recorded as skipped (A1 rule).

## Sources

- Pass-2 report §2.4 (Material Files MF-6), §2.5 (X-plore X-2);
  auto-copy spec A13.
