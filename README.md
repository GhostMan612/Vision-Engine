# Vision-Engine

Android-first camera-file studio: safe rename of Android camera
prefixes (`IMG_`/`VID_`) + metadata viewer + simple lossless
manipulation. Python is the canonical truth; Flutter is the frozen
reference (in practice, still evolving — see below); native Kotlin is
the migration target.

## What it does

- **Renamer** — strip leading `IMG_`/`VID_` prefixes with a dry-run
  preview, honest manifest (`planned`/`renamed`/`skipped`), and
  reverse-order undo. Canonical logic: `rename_camera_prefixes.py`
  (stdlib-only, 516 lines); ported to Dart (`packages/rename_core`)
  and Kotlin (`native/vision-core/rename/`).
- **Viewer** — Compose grid → detail with orientation-corrected dims,
  `—` for unknown fields, and provenance chips per field (native MP7,
  merged 2026-11-19).
- **Manip** — native EXIF ops + Flutter pixel ops (Phase 3).
- **Erase / Slideshow / DCIM** — on-device TFLite background erase,
  GIF/MP4 slideshows with user-supplied music, and a DCIM rename leg
  with byte proof (Phase 4/5).

## Status (2026-12-04, main `e5f25db`)

- S1–S5 done on main; S6 MP8 parity done 2026-11-24 (native
  instrumented 17/17 + Flutter 2C 1/1 on BLU B160V); MP9 (delete
  `app/`) is an open decision for Glenn.
- G2's only remaining item: the real-shot read-only smoke
  (Glenn-side, B160V).
- Adversarial deep-audit 2026-12-04: NOT RECONCILED — fix PRs are
  built as drafts, one track at a time.
- No `LICENSE` on main — the license decision is Glenn's alone.
- Device truth is the BLU B160V (serial `7040016025040287`); the
  Moto G runs are 2026-09-15 history.

## Layout

- `rename_camera_prefixes.py`, `rename_min.py` — canonical Python
  (stdlib-only, frozen truth; read `RULES.md` before touching).
- `app/` — Flutter app (7 tabs: Rename, DCIM, Erase, Manip,
  Slideshow, Probe, Settings); `packages/` — pure-Dart engines.
- `native/` — Kotlin: `vision-core`, `vision-android`, `vision-app`.
- `tools/` — `parity_probe.py`, `verify_reference.py`,
  `make_reference_manifest.py`, fixture generator.
- `blueprints/` — specs, roadmap, current state, checklists,
  checkpoints, decisions (`decisions/ADR-*.md`).
- `docs/` — device runbooks, parity report, metadata matrix.

## Docs to start from

- `blueprints/CURRENT_STATE.md` — where the project is.
- `blueprints/ROADMAP.md` — phases and gates.
- `blueprints/ARCHITECTURE.md` — engine/adapters split.
- `RULES.md` — house law (wins every conflict); `AGENTS.md` —
  workflow; `SESSION_HANDOFF.md` — live state.
