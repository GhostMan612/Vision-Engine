<!-- Genesis: new file, 7 Dec 2026 — Vision-Engine repo-root cognitive file, 4-file protocol pilot. -->
# intent.md — Vision-Engine

**What this file is.** Vision-Engine's repo-root cognitive file under the
4-file Cognitive Root Protocol. The north star, the locked decisions, the
active milestone and its Work Orders, and the explicit non-goals. Updated
per milestone or ADR lock; finished phases move to history, not to the
bin. Distinct from the Codex Brain skill and from the Drive/SQLite Codex
store. If this file disagrees with `RULES.md`, `RULES.md` wins.

## North star

Finish the standalone renamer + viewer. A camera-photo studio an agent
can verify end to end: rename is safe and provable (manifest + byte
proof), the viewer shows what was renamed, undo restores what was done.
Nothing ships on a claim the gates did not prove.

## Where the product stands (verified live 8 Dec 2026, main `aa92532`)

- Slices S1–S5 merged and on main: S1 device re-run, S2 native rename
  port, S3 SAF picker, S4 renamer screen, S5 MP7 viewer.
- S6 (parity / retirement) not started — needs Glenn's nod. MP9 (the
  "delete `app/`" question) is undecided.
- Main: `aa92532`. Every previously open PR is merged (8 Dec 2026): the
  10 code PRs #14–16, #26–30, #32, #48 after laptop gates, and the 11
  docs/state PRs #35, 36, 38–40, 42–45, 47, 50.
- Handbooks: 18 on main.
- Latest audit: `docs/state/audits/vision-engine-re-audit-2026-12-08.md`
  (gates green; backlog NOT finished — see its unfinished-work list).

## Locked decisions

- **S3 — SAF grants are READ+WRITE.** Decided 15 Nov 2026. Not revisited
  without new evidence.
- **GGUF store — `Documents/.Sovereign_GGUFs` via SAF, never storage
  root.** Canonical for ALL Sovereign Android apps (Glenn, 6 Dec 2026,
  re-confirmed 7 Dec). Vision has zero GGUF surface today; the rule is
  recorded for any future VLM scope (D7).
- **QA D15 — one JSON file per QA run** at
  `docs/qa/runs/<date>_<sha>.json`; status `pass | fail | flaky |
  quarantined`. Settled by Glenn, 6 Dec 2026.
- **Auto-merge order (Glenn, 7 Dec 2026 ~17:17 CST):** merge only after
  CI is verified green on the PR head AND the PR is MERGEABLE/CLEAN;
  mark drafts ready first; squash-merge; prune the branch only after
  confirming the merge, as a separate step, never chained; red stays
  open. Applies to handbook and knowledge-base draft PRs too.
- **Laptop work merges only as PRs from rebased branches** — green CI +
  MERGEABLE/CLEAN, squash-merge, prune after confirming. No direct
  pushes to `main`, no merging diverged branches without rebase + green
  CI (Glenn, 7 Dec 2026 ~17:41 CST).
- **ADRs 001–011** in `blueprints/decisions/` are locked (engine-adapters
  split, dependency ceiling, extraction path, pipeline 2c, native
  Android platform, Phase 4 promotions, eraser/slideshow, on-device,
  build-toolchain fixes). A new ADR is written when a decision locks;
  a locked ADR is not re-argued in a PR body.
- **Repo license: Apache-2.0** (Glenn, 2026-12-10; `LICENSE` at root).
  The shipped APK remains GPL-affected through FFmpegKit.
- **Cloud erase CUT** (Glenn, 2026-12-10; ADR-012) — no `INTERNET`
  permission, offline-first erase only.
- **Frozen reference RETIRED** (Glenn, 2026-12-10) — Flutter is the
  active stack; no `flutter-final-v2` tag; the manifest is the chain
  check.
- **MP9 DEFERRED with a trigger** (Glenn, 2026-12-10) — retire `app/`
  only after native `:vision-app` covers manip/erase/slideshow/DCIM.
- **Orphaned code** (Glenn, 2026-12-10): wire rename templates, keep the
  media_library pipeline, drop the native ExifOps duplicate.
- **Release gate HARDENED now** (Glenn, 2026-12-10): R8 + shrinking +
  symbols plan + 16 KB page check; signing route still open.
- **MM-D6 CLOSED** (2026-12-10): `ffmpeg_kit_flutter_new` is the FFmpegKit
  migration. **K2-3 CLOSED** (2026-12-10): filesystem scan stands for v1.

## Active milestone — reconciliation queue

The Dec-4 audit program found **87 findings, deduped: 8 blocker /
19 major / 60 minor** (all verdicts NOT RECONCILED). Roughly 8–10 are
closed by merged PRs; ~20 sit in the 9 open code PRs; roughly 55–60
remain unbuilt in the spec pack. The milestone is: land the queue, in
order, with the laptop gates proving each landing.

- **Code PRs:** all landed 8 Dec 2026 (#14, #15, #16, #26, #27, #28,
  #29, #30, #32) with laptop Flutter/Gradle gates green; #48 splash too.
- **Handbook/closeout PRs:** all landed 8 Dec 2026 (#35, #36, #38–#40,
  #42–#45, #47, #50) after rebase + cumulative README handling.
- **State handoff PR #46:** merged (`87f07c8`); `docs/state/` is on main.
- **Next:** the unfinished-work list in
  `docs/state/audits/vision-engine-re-audit-2026-12-08.md` (P0 security
  fixes, then decision-gated items).

## Work Orders (build instructions, not authorization)

- **Reconciliation spec pack** — 18 packages A–R, master index + one
  spec per package. In `docs/state/specs/` (PR #46 — draft, not on
  main yet). Glenn is the only merge authority; the spec is build
  instructions, not authorization.
- **REA auto-copy spec pack** — 19 differentiators (A1–A19) + 8 GUI/UX
  items (B1–B8). Same directory. Builds gated on OSS-D2: Tinsel must
  not land any copy until Glenn decides the license.
- **CI-gate draft** — replacement for `.github/workflows/python-app.yml`
  (report-only perf gate, SHA-pinned actions). Applies via Glenn's
  browser route; this VM's token lacks `workflow` scope.
- **Council Chain pilot** — scaffold lives on branch
  `council-chain-pilot` (head `8792ac6`). Step 1 is Tinsel's dry run
  (PILOT.md step 2), a trivial docs-only change as a PR targeting the
  pilot branch, not `main`. Main untouched until Glenn's go/no-go
  after two full turns. The Council loop itself is NOT ported in this
  PR — only these four root files.

## Explicit non-goals

- Not yet an engine for Tagger / IndiOSINT. Standalone first.
- No billing surface. Vision has zero billing; D1/C9 (which Flutter
  apps, if any, to monetize) is parked until Glenn's product call.
  The Flutter Play Billing masterbook closes a knowledge gap, not a
  product gap.
- No VLM / GGUF scope (D7 undecided). No local LLM, no Ollama, no
  embeddings. The only ML in the app is the bundled TFLite selfie
  segmenter.
- No Room media index until K2-3 is decided. Filesystem-scan-as-design
  stands until then.
- No cloud-erase hardening until CV-D12 (keep or cut cloud erase) is
  decided.
- No re-freeze of the `flutter-final-v2` tag until the code PRs land;
  re-freeze vs retire is Glenn's call.
