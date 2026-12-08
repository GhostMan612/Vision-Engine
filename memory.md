<!-- Genesis: new file, 7 Dec 2026 — Vision-Engine repo-root cognitive file, 4-file protocol pilot. -->
# memory.md — Vision-Engine

**What this file is.** Vision-Engine's repo-root cognitive file under the
4-file Cognitive Root Protocol. A compact snapshot of verified state:
main SHA, test counts, open audit items, hardware quirks, post-mortems.
Updated post-merge or on a milestone — not on every PR. Distinct from
the Codex Brain skill and from the Drive/SQLite Codex store. If this
file disagrees with `RULES.md`, `RULES.md` wins.

**Snapshot date:** 7 Dec 2026. Main verified live ~20:26 CST.

**For changing state, read `docs/state/README.md`** (PR #46 — draft,
not on main yet). Open-PR states, CI results, and the decision list go
stale within hours; they live there, not here. This file carries only
the slow-moving facts.

## Verified main

- Main: `c5f3a44` — "docs(handbooks): add Flutter Play Billing
  Masterbook (#41)", squash-merged 7 Dec 2026 ~17:25 CST under
  Glenn's auto-merge order.
- 26 of 46 PRs merged; 20 open, all drafts. 1 green draft (PR #46,
  state handoff); the other 19 are dirty or manifest-red.
- Manifest: `blueprints/FLUTTER_REFERENCE_MANIFEST.json`, 339 files
  on main (402 with the PR #46 snapshot). The manifest gate is the
  chain check: it proves the tree matches the recorded manifest, and
  CI fails loudly on drift.

## Test counts (verified)

- Python suite (`tests/`): **48 tests, passing** on main. Re-verified
  on every placement run, most recently PR #46.
- Native `@Test` total: **277** = 104 core + 85 android unit + 71 app
  + 17 instrumented. (Dec-4 audit count; re-verify before citing in a
  gate.)
- Flutter: app/test 64; `packages/rename_core` 29;
  `packages/metadata_core` 20; `packages/media_library` 17.
  (Dec-4 audit counts.)
- CI is Python-only (`.github/workflows/python-app.yml`). It never runs
  Dart or Kotlin. A green CI run on a Dart/Kotlin PR proves the Python
  half only — the laptop Flutter/Gradle/device gates are the acceptance
  authority for that code.

## Open audit items (Dec-4 program; all verdicts NOT RECONCILED)

- **87 findings, deduped: 8 blocker / 19 major / 60 minor.** Detail in
  `docs/state/audits/` (PR #46). Roughly 8–10 closed by merged PRs;
  ~20 in the 9 open code PRs; roughly 55–60 unbuilt in the 18-package
  reconciliation spec pack (`docs/state/specs/`).
- Sharpest open items: Flutter B1 (MP4 `-framerate 0` — root cause
  pinned: `slideshow_service.dart:111`, `1000 ~/ 3000 = 0`, plus no
  output rate); Flutter B3/B4 (chained-rename ordering, manifest
  honesty); native B1 (unverified renames staying restorable);
  C-M12 (GPS strip exists but covers 18 of 32 IFD tags — extend, do
  not rebuild); QAD-2 (cloud-erase HTTP boundary, no contract test);
  QAD-4 (main not branch-protected); LIC-1 (zero attribution for the
  shipped Full-GPL FFmpegKit binary); MM-2 (retired
  `ffmpeg-kit-full-gpl:2.3.0` — migration is decision MM-D6).
- Sound areas — do not re-litigate without new evidence: Python
  canonical renamer core (chain ordering, manifest honesty, dry-run
  defaults, exit-code discipline); native no stubs/TODOs on main
  paths; EXIF orientation math (all-9-value test vectors); Flutter
  zero TODOs/stubs; 4A consent gating genuinely enforced; TFLite
  model asset present (249,537 bytes); DCIM round-trip hashing and
  undo-via-manifest real.

## Hardware quirks

- **BLU B160V (BLU View 5), serial `7040016025040287`, Android 14 /
  API 34** — USB-connected to Glenn's laptop. All device evidence so
  far is B160V. S1 MP6 re-run accepted for B160V scope (13/13
  instrumented tests). S4 stage (b) copied/quarantined DCIM run and
  stage (c) live DCIM still unverified; G2 real-shot smoke outstanding.
- **Moto G 5G (2025, Android 16)** — the S1 requirement device. Zero
  device evidence on it yet. Do not claim Moto G coverage.
- **Glenn's laptop local main is diverged at `59b21eec`.** Never reset,
  merge, or pull into it. Fresh worktrees only. No laptop work is
  pushed to the remote (checked 7 Dec ~17:42 CST); laptop work merges
  only as PRs from rebased branches, green CI + MERGEABLE/CLEAN.
- **This VM has no Java/Android SDK and no device.** Flutter/Gradle
  gates cannot run here. Flutter 3.47.7 exists at
  `~/workspace/flutter-sdk/flutter/bin/flutter` on the VM, but the
  gates that matter run on Glenn's laptop (Tinsel).
- `/tmp` on this VM is wiped mid-task and nearly full — keep working
  files under `~/workspace/`, never `/tmp`.

## Post-mortems (durable lessons, earned the hard way)

1. **Never chain a branch delete after a merge.** 4 Dec 2026: a failed
   draft-PR merge was followed by the chained delete, which removed
   the PR's head branch and auto-closed the PR. Prune only after
   confirming the merge succeeded, as a separate step.
2. **Never merge on a fabricated padded SHA.** Twice, merges were
   attempted with invented `--match-head-commit` SHAs; GitHub rejected
   both, nothing merged. Copy SHAs verbatim from tool output only.
3. **A handbook merge silently dropped the index.** PR #25's merge
   dropped the handbook index + 4 entries; the next chain audit
   caught it, #31/#34 restored it. Sequential handbook PRs collide
   on `docs/handbooks/README.md` + the manifest: only the first
   merges cleanly; the rest need rebase + cumulative README handling.
   That is the known pattern, not a new problem.
4. **The manifest gate fails on stale manifests, not on bad code.**
   PRs #35–#39/#40 stay red because each branch's manifest is stale
   for its own files. Regen from a clean worktree whose contents
   exactly match the commit — the regen reads worktree contents, not
   git objects.
5. **Draft PRs cannot merge via the API.** Mark ready first
   (`gh pr ready N`), then squash-merge.
6. **The VM coordinator route is stopped.** A reconciliation
   coordinator's answer was removed by safety classifiers (6 Dec
   2026). Do not recover it, re-create it, or continue that delegation
   from the VM. Reconciliation is gated to Tinsel on the laptop.

## Decisions still Glenn's (do not settle in a PR body)

- **OSS-D2** — no LICENSE file on main. Gates every REA copy.
- **MM-D6** — FFmpegKit migration (3 options; LGPL `full` 8.1.9 +
  `h264_mediacodec` recommended, encoder presence untested).
- **CV-D12** — keep or cut cloud erase. **K2-3** — Room index vs
  filesystem scan. **D1/C9** — which Flutter apps, if any, to
  monetize. **Frozen re-freeze vs retire.** **MP9 / delete `app/`**
  + S6 nod. **Pilot go/no-go** after two full turns.
- Full list with options: `docs/state/specs/` reconciliation spec
  pack, packages A–R (PR #46).

## Standing rules (pointers, not copies)

- Shared GGUF store: `Documents/.Sovereign_GGUFs` via SAF, never
  storage root. Vision has zero GGUF surface.
- Merge rule: green CI on the head + MERGEABLE/CLEAN, drafts ready
  first, squash-merge, prune after confirming, red stays open.
- `rename_camera_prefixes.py` is canonical; Dart port stays
  behavior-identical. SAF-only, READ+WRITE grants. No Chaquopy.
  Genesis header on new code files. Full code only, no TODO stubs.
