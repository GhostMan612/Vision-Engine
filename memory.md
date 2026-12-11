<!-- Genesis: new file, 7 Dec 2026 — Vision-Engine repo-root cognitive file, 4-file protocol pilot. -->
# memory.md — Vision-Engine

**What this file is.** Vision-Engine's repo-root cognitive file under the
4-file Cognitive Root Protocol. A compact snapshot of verified state:
main SHA, test counts, open audit items, hardware quirks, post-mortems.
Updated post-merge or on a milestone — not on every PR. Distinct from
the Codex Brain skill and from the Drive/SQLite Codex store. If this
file disagrees with `RULES.md`, `RULES.md` wins.

**Snapshot date:** 8 Dec 2026. Main verified at `aa92532`.

**For changing state, read `docs/state/README.md`** (on main since
`87f07c8`). Open-PR states, CI results, and the decision list go
stale within hours; they live there, not here. This file carries only
the slow-moving facts.

## Verified main

- Main: `aa92532` — 8 Dec 2026. All previously open PRs are merged;
  the branch list is empty apart from long-lived docs branches.
- Manifest: `blueprints/FLUTTER_REFERENCE_MANIFEST.json`, 426 files
  on main. `tools/verify_reference.py` exits 0 (INTACT).
- `flutter-final-v2` exists only as a LOCAL tag (origin has just
  `flutter-final`) — re-freeze vs retire is still Glenn's call.

## Test counts (verified 8 Dec 2026)

- Python suite (`tests/`): 46 collected; run reports 44 passed,
  3 skipped.
- Native: 270 unit tests across 39 XML suites in the laptop gate
  (`:vision-core:test`, `:vision-android:testDebugUnitTest`,
  `:vision-app:testDebugUnitTest`); instrumented device suites not
  re-run in the Dec-8 audit.
- Flutter: app/test 86; `packages/rename_core` 39;
  `packages/metadata_core` 20; `packages/media_library` 17.
- CI is Python-only (`.github/workflows/python-app.yml`). It never runs
  Dart or Kotlin. A green CI run on a Dart/Kotlin PR proves the Python
  half only — the laptop Flutter/Gradle/device gates are the acceptance
  authority for that code.

## Open audit items (re-audit 2026-12-08)

- Full report: `docs/state/audits/vision-engine-re-audit-2026-12-08.md`.
  Gates green; backlog NOT finished. The 2026-12-04 audit's blockers are
  verified fixed except the decision-gated ones; P0–P3 unfinished work is
  enumerated in the re-audit.
- Sharpest open items (all STILL OPEN at the re-audit unless noted):
  cloud erase unreachable in release (no `INTERNET`) + CV-D12 keep/cut;
  Python undo jail bypass + short-row crash + manifest-after-execute;
  native mid-batch abort losing undo truth + cache thread-safety (C-M9);
  C-M12 (GPS strip covers 18 of 32 IFD tags — extend, do not rebuild);
  QAD-2 (cloud-erase HTTP boundary, no contract test); QAD-4 (main not
  branch-protected); LIC-1 (zero attribution for the shipped Full-GPL
  FFmpegKit binary); MM-2 (retired `ffmpeg-kit-full-gpl:2.3.0` —
  migration is decision MM-D6). Fixed since 4 Dec: Flutter B1–B4,
  native B1, R-M2/R-M6, C-M4.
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
  instrumented tests). **Native instrumented suite re-run 2026-12-10:
  17/17 PASS** (Extractor 6, Thumbs 6, Pipeline 1, UriPipeline 4) on
  main `4f541bf`. S4 stage (b) copied/quarantined DCIM run and
  stage (c) live DCIM still unverified; G2 real-shot smoke outstanding.
- **Moto G 5G (2025, Android 16), serial `ZT4222BMWN`** — the S1
  requirement device. First device evidence 2026-12-10: the full Flutter
  integration suite on main `420bc4e` ran 8/9 green; the one failure was a
  real regression (atomic MP4 output named `.mp4.tmp`, no muxer inferable),
  fixed in #73 and re-run GREEN on the same device. Native Kotlin
  instrumented suites are NOT claimed on it.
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

- **ALL LOCKED 2026-12-10 except signing:** OSS-D2 = Apache-2.0;
  CV-D12 = cut cloud erase (ADR-012); frozen reference = retired;
  MP9 = deferred with a trigger; templates = wire, pipeline = keep,
  native ExifOps = drop; release gate = harden now; MM-D6 = closed
  (`ffmpeg_kit_flutter_new` is the migration); K2-3 = closed (filesystem
  scan for v1). Still open: the release signing route, D1/C9, D7.
- Full list with options: `docs/state/specs/` reconciliation spec
  pack, packages A–R.

## Standing rules (pointers, not copies)

- Shared GGUF store: `Documents/.Sovereign_GGUFs` via SAF, never
  storage root. Vision has zero GGUF surface.
- Merge rule: green CI on the head + MERGEABLE/CLEAN, drafts ready
  first, squash-merge, prune after confirming, red stays open.
- `rename_camera_prefixes.py` is canonical; Dart port stays
  behavior-identical. SAF-only, READ+WRITE grants. No Chaquopy.
  Genesis header on new code files. Full code only, no TODO stubs.
