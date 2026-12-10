# A14 — Undo verb naming + shared filename flow (DESIGN NOTE — no code)

- **Item:** A14 (auto-copy spec Part A, differentiator #14).
- **Status on main `cef63f8` (verified by direct read): DESIGN NOTE.**
  This spec records a naming/design decision for the undo surface. It
  is **not** a build instruction — it is a note for the next person who
  touches the undo UI.
- **License verdict: IDEAS-ONLY (Material Files GPL-3.0-or-later,
  Fossify GPL-3.0-only).** Clean-room behavioral spec, never paste source.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Material Files**, `zhanghai/materialfiles`, `master` head
  `93c333960aa897836ba3f215a19d0cb0de494db1`, **GPL-3.0-or-later**.
  Pattern MF-8: `filelist/UndoManager.kt:15-31` — a two-level undo
  naming: `UndoInfo` (file list + a delete or move operation) and
  `MoveInfo` (which itself may contain `UndoInfo`s); `UndoSnackbar.kt`:
  a snackbar **with** an undo button, a queue of pending operations, and
  a `commitUndoOnCleared` that applies the undo when the snackbar is
  dismissed. The design point: undo is a *named, queued operation* with
  a visible affordance — not a silent background action.
- **Fossify Gallery**, `FossifyOrg/Gallery`, `main` head `18e69d63`,
  v1.14.3, **GPL-3.0-only**. Pattern F-3: a **shared filename flow** —
  one filename-prompt dialog used by both copy and move, with one
  `copyOrMoveFilesTo` dispatcher. The design point: copy and move share
  the same filename prompt and the same dispatcher; they are not two
  separate flows that can drift apart.

## Design note

1. **Undo verb naming** — when the undo surface is next touched, name
   the undo operation after what it undoes (a rename undo is "Undo
   rename", a move undo is "Undo move"), and queue pending undo
   operations with a visible affordance (the Material Files snackbar
   shape). Do not leave undo as a silent background action with no
   visible name.
2. **Shared filename flow** — if a move feature is ever added (A13),
   copy and move must share one filename prompt and one dispatcher
   (the Fossify shape) — never two separate flows.
3. **Do not conflate trash with manifest undo** — Fossify's recycle bin
   (trash) and Vision's manifest undo are different recovery models
   (trash vs manifest replay). Do not merge the concepts.

## Target (when the undo UI is next touched)

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt`
- `app/lib/features/rename/rename_screen.dart`

## Sources

- Pass-2 report §2.4 (Material Files MF-8), §2.2 (Fossify F-3);
  auto-copy spec A14.
