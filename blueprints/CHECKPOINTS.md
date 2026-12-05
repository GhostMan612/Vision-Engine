# CHECKPOINTS.md — Vision Engine (gates; evidence before status flips)

## G0 — Foundation freeze (Phase 0)
- [x] `RULES.md`, `AGENTS.md`, `SESSION_HANDOFF.md`, all `blueprints/*.md`, `BP-01..BP-05`, `ADR-001/002`, `.opencode/` agents+commands, `docs/` matrix, `C:\venv-hub\vision-engine\` lane exist.
- [x] No writes outside `C:\vision engine` + new `C:\venv-hub\vision-engine\` (+ flutter build cache).
- [x] Operator decided D1/D5; D2 probe launched (execution = G5 work).
  Evidence: handoff 2026-09-14 scaffold entry.

## G1 — Rename parity (Phase 1)
- [x] Python↔Dart parity probe green on ALL golden cases + chain case + ignore-case.
- [x] `dart analyze` (rename_core) + `flutter analyze --no-pub` (app) → "No issues found!".
- [x] Tests green: 22/22 package + 5/5 app (round-trip, TOCTOU, probes, widget).
- [x] Pure-rename byte-proof: SHA-256 identical before/after (probe + app flow test).

## G2 — Viewer honesty (Phase 2)
- [x] Synthetic EXIF + video fixtures render with correct orientation-corrected dims, `—` for missing, provenance chips accurate. — met by MP7 (PR #10, merged 2026-11-19) + MP8 instrumented 4/4 green (`docs/parity-mp8.md`, 2026-11-24, B160V).
- [x] No invented values (grep: no silent mtime-as-EXIF substitution). — met by MP7 (same evidence as above).
- [x] Analyzer zero + host tests green. — met by MP7 (host Gradle gate GREEN on the merge head `03a2366`).
- [ ] Real-shot smoke on the B160V pasted by the operator (real shots, files never committed) — G2's only remaining item. (The "Moto G smoke" wording this box used to carry is superseded by the B160V hardware substitution.)

## G3 — Lossless edits (Phase 3)
- [x] Each op (date-shift, GPS-strip, orient-fix, crop, resize/compress) shows plan→preview→execute→re-read with mismatch warnings.
- [x] GPS-strip verified gone on re-read; date-shift preserves other tags (read-back); crop/resize default to `*_edit` copies.
- [x] Analyzer zero + host tests green (flutter analyze: "No issues found!"; dart analyze: "No issues found!"; native unit tests green; rename_core dart test 29/29 green).

## G4 — Advanced spec (Phase 4) [x — see ADR-006, 2026-11-24]
- [x] BP-04 reviewed; 4B (honest resize) promoted — shipped in Phase 3.
- [x] 4A (bg-erase) — ADR-007 implemented: consent-gated cloud-fallback EraseService + EraseScreen (endpoint URL + consent in device prefs; no repo). Offline degrades to warning, source untouched.
- [x] 4A on-device TFLite engine (ADR-010): 244 KB bundled segmenter, `MaskFn` seam, `_edit.png` copy, source-byte proof; cloud path stays consent-gated (ADR-007).
- [x] 4C v1 GIF + v2 MP4 export (ADR-008/009/011); music input user-supplied (ADR-009 extension, 2026-11-27). Plugin build fixes in ADR-011.
- [x] Promotion ADRs on record (ADR-006..011); general-object RMBG / real upscale stay deferred.

## G5 — Shell round-trip (Phase 5)
- [x] D2 device evidence 2026-09-15: Moto G shared-folder probe COMPLETE
  (RAW_RENAME WORKS, undo 2/2, cleaned; human-pasted reports).
> - [x] Full DCIM round-trip (2026-11-24, bounded leg): synthetic
>   `IMG_20261124_a/b.jpg` created on-device in `/sdcard/DCIM/VE_RT5`
>   via adb (device cleaned after); pulled to host; hub Python rename
>   executed (2/2 RENAMED, 0 collisions); SHA-256 hashes of the two
>   files identical before/after (byte-preservation OK). The app-on-device
>   UI leg was added 2026-11-27 (`DcimScreen` + `DcimRenameService`: folder
>   pick, dry-run, FNV-1a byte proof, manifest, undo) with a device suite
>   authored; pure-rename byte-proof green on both legs.

## 2026-12-04 note (main `e5f25db`) — G2 status correction

- The 2026-11-17 note below ("no instrumented Viewer device
  evidence") is superseded: PR #10 merged 2026-11-19 (head
  `03a2366`), host gate green, and the instrumented Viewer
  suite is 4/4 GREEN in MP8 (`docs/parity-mp8.md`, 2026-11-24,
  B160V). The G2 boxes above are ticked accordingly; the only
  open G2 item is the real-shot smoke (Glenn-side, B160V).
- MP8 done 2026-11-24 (native instrumented 17/17 + Flutter 2C
  1/1 on the B160V); MP9 is an OPEN DECISION for Glenn.

## 2026-11-17 note (main `9c3a2aa`) — no checkpoint flips

- S1's platform-truth leg is done: the MP6 device suite ran 13/13
  PASS on BLU B160V (hardware substitution for the Moto G named in
  the S1 spec; no Moto G coverage claimed). This feeds S5/MP7
  readiness, but it flips no checkpoint on its own.
- G2 stays open: the Viewer (S5) is built as draft PR #10
  (`feat/mp7-native-viewer`, base main `9c3a2aa`) but the host
  Gradle gate has not run yet and there is no instrumented Viewer
  device evidence or real-shot smoke yet. (At the time — merged
  2026-11-19, host gate green, instrumented 4/4 green in MP8; see
  the 2026-12-04 note above.) G2 flips only when the
  instrumented Viewer tests + the real-shot smoke pass (FULL ALLOW, 2026-11-24).
  (runbook: `blueprints/standalone-v1/S5-DEVICE-RUNBOOK.md`).
- G5: DCIM round-trip proven on the host-Python leg and implemented in the
  app UI (2026-11-27); S4 stage (c) live DCIM was explicitly not run.
- S1 is now ACCEPTED for the tested BLU B160V hardware scope
  (2026-11-17): the operator confirmation was received — no
  folder picker appeared during the watched second run — and the
  run head commit is `18c45c6`. See
  `blueprints/standalone-v1/S1-MP6-DEVICE-RERUN.md` §7 and §13.
