# Vision-Engine state snapshot — 2026-12-07

**What this is:** a STATE SNAPSHOT. Everything the VM knew about this repo on
2026-12-07, placed in the repo so the laptop agents can `git pull` and know
where everything stands from this end. This is the knowledge the loop works
from — it is **not** a claim the repo is now self-healing, self-improving, or
self-teaching. The loop itself lives on branch `council-chain-pilot` and
starts with Tinsel's dry run (see below). Nothing in this snapshot merges,
builds, or rebases anything.

**Base:** main `c5f3a44` ("docs(handbooks): add Flutter Play Billing Masterbook
(#41)", squash-merged 7 Dec 2026 ~17:25 CST under Glenn's auto-merge order).
Manifest regenerated for this snapshot: 339 → 402 files.

**How this snapshot was built:** GitHub API data-route only, from the VM's
local knowledge (audit reports, findings, specs, REA reports, triaged
handbook notes). No git commands, no worktrees, no clones. Every placed file
was verified byte-identical (SHA-256) to its VM source before the tree was
built. The two VM source files that were symlinks were placed as their
resolved bytes, not as links.

## Where the repo stands

### Merged
- **PR #41 — Flutter Play Billing v1.1 masterbook**, squash `c5f3a44`.
  PDF verified on main. Branch auto-deleted by GitHub. This closed Vision's
  only HIGH Matrix gap (#1, Flutter billing path). Vision still has zero
  billing surface; D1/C9 (which Flutter apps, if any, to monetize) is parked
  until Glenn's product call.

### Open PRs — states verified live via `gh api`, 7 Dec 2026 ~18:18 CST
States go stale; re-verify before acting on any of them. **None of the 18
open PRs is mergeable right now.**

**Code PRs — all CONFLICTING/DIRTY, CI build SUCCESS on head.**
Python-only CI is not a merge signal for Dart/Kotlin — it never runs their
code. Each needs a rebase onto current main, a manifest regen, and its
laptop Flutter/Gradle/device gate before it can merge.

| PR | Head | What |
|----|------|------|
| #14 | `2e2ff1b` | Flutter rename ordering + manifest/proof integrity (B3/B4/M7/M8/M9/M12) |
| #15 | `3b6a3f4` | MP4 slideshow framerate + EXIF manip safety (B1/B2/M1/M10/M11) |
| #16 | `aeb5be2` | Native rename-safety undo truth (B1/R-M1/R-M2/R-M6/C-M4) |
| #26 | `751d089` | MCP-1 Dart dangling-symlink destination guard |
| #27 | `21cd005` | FF10-1 atomic MP4 export output |
| #28 | `ca41cab` | MCP-3 Dart undo containment |
| #29 | `888f250` | PERF-2 Perfetto instrumentation |
| #30 | `236830a` | PERF-4 `@Immutable` on `ViewerRecord` / `ViewerCounts` |
| #32 | `4d1aa36` | PERF-5 keyed LazyColumn renamer preview |

**Handbook PRs #35–#39 — all CONFLICTING/DIRTY, CI build FAILURE.**
The failure is the manifest check: each branch's manifest is stale for its
own files. Each needs a manifest regeneration from a clean worktree whose
contents exactly match the commit, then a rebase.

| PR | Head | What |
|----|------|------|
| #35 | `c89499f` | Testing/QA 10-pack v1.2 |
| #36 | `d9d363e` | Play Billing & Store Release 10-pack |
| #37 | `a739cec` | OSS Licensing v1.1 |
| #38 | `308842f` | Multimedia 10-pack |
| #39 | `3cad387` | CV/OCR/Drone v1.1 |

**PR #40 — MERGEABLE/UNSTABLE, CI build FAILURE.**
Closeout decisions + repo-state snapshot (`docs/REPO_STATE.md`,
`docs/decisions/masterbook-closeout-2026-12-06.md`). Same manifest staleness
as #35–#39; needs a regen before it can go green.

**Handbook PRs #42–#45 — all CONFLICTING/DIRTY, CI build SUCCESS on head.**
They went dirty on `docs/handbooks/README.md` + the manifest the moment #41
landed (the known sequential-handbook collision: only the first merges
cleanly, the rest need a rebase + cumulative README handling + manifest
regen). Not a new problem.

| PR | Head | What |
|----|------|------|
| #42 | `2533c62` | Jetpack Compose Master Handbook (10-pack) |
| #43 | `ea7f657` | Android Gradle KTS, NDK & 16 KB Compliance |
| #44 | `fe52462` | Git & GitHub Actions CI/CD (10-pack) |
| #45 | `52be8db` | Android Security Hardening (10-pack) |

### Handbooks on main — 8 books
Android Graphics, Android Sensors/GNSS/CameraX, Dart/Flutter, Kotlin
Android, MCP Servers/Agent Orchestration, Media FFmpeg/yt-dlp, Performance
Profiling, Flutter Play Billing. See
`vision-engine-masterbooks-check-2026-12-06.md` in this directory for the
coverage answer (complete; no more books needed for Vision as of 6 Dec).
The notes behind each book are in `notes/` below.

### Decisions still Glenn's — do not settle these in a PR body
- **OSS-D2** — Vision has **no LICENSE file**. No code from any other project
  (permissive or copyleft) may be copied into Vision until Glenn decides.
  This gates every item in the REA auto-copy spec.
- **MM-D6** — FFmpegKit migration: LGPL `full` 8.1.9 + `h264_mediacodec`
  (recommended, encoder presence untested on-device) vs accept GPL-3.0 +
  `full-gpl:8.1.9` vs FFmpegKitNext source build 9.0.2. Vision ships the
  retired `ffmpeg-kit-full-gpl:2.3.0`.
- **CV-D12** — keep or cut the cloud-erase feature (before any QAD-2
  hardening).
- **K2-3** — Room media index vs filesystem-scan-as-design.
- The rest (frozen-reference re-freeze, MP9 vs the Flutter stack, DCIM leg +
  INTERNET permission, branch protection, release posture) are specced in
  `specs/vision-engine-local-model-reconciliation-spec-2026-12-05.md`
  (packages A–R). Glenn decides; the spec is build instructions, not
  authorization.

### Blockers, in one place
- 9 code PRs dirty + ungated (laptop Flutter/Gradle/device gates).
- 5 handbook PRs dirty + manifest-red (#35–#39), #40 manifest-red.
- 4 handbook PRs dirty after #41 (#42–#45).
- No LICENSE (OSS-D2). No branch protection on main (QAD-4).
- Laptop local main is diverged (`59b21eec`) — fresh worktrees, never pull
  into it. No laptop work is pushed to the remote (checked 7 Dec ~17:42
  CST: 21 remote branches, all accounted for); laptop work merges only as
  PRs from rebased branches, green CI + MERGEABLE/CLEAN, squash-merge,
  prune after confirming. No direct pushes to main.

### Laptop-gated (VM does not do these)
Rebases. Flutter gate (`flutter analyze --no-pub`, `flutter test` in `app`;
`dart analyze`, `dart test` in `packages\rename_core`). Gradle gate from
`native/` (`.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest
:vision-app:testDebugUnitTest :vision-app:lintDebug`, + `:vision-app:assembleDebug`
for the full gate). Device checks on the BLU B160V
(`7040016025040287`, Android 14 / API 34). The Council Chain dry run.
Reconciliation itself — the VM route stays stopped.

### The self-aware loop — where it actually lives
Branch `council-chain-pilot` (head `8792ac6`, 7 Dec 2026) carries the
Council Chain pilot scaffold: `artifact-chain/` (CHAIN.md status board,
PILOT.md, RSI.md), the chain MCP server, OpenCode wiring, the laptop
watcher. Main is untouched until Glenn's go/no-go after two full turns.
**Step 1 is Tinsel's dry run** (PILOT.md step 2): a trivial docs-only
change — the pilot's first dated CHAIN.md entry — as a PR targeting
`council-chain-pilot`, **not** `main`. The design note in `specs/` explains
the verdict: the Council Chain is portable with adaptation **after** the
Pathfinder pilot clears its two-full-turns bar; do not port it now.
This snapshot is the knowledge the loop works from, not the loop.

### Standing rules that apply to everything above
- Shared GGUF folder for ALL Sovereign Android apps is
  `Documents/.Sovereign_GGUFs` (`/storage/emulated/0/Documents/.Sovereign_GGUFs`),
  via SAF — never storage root. Vision has zero GGUF surface (no model
  downloads, no local LLM, no Ollama/embeddings; only the bundled TFLite
  selfie segmenter), so this changes nothing here; it is recorded for any
  future VLM scope (D7).
- Merge rule: merge only after CI is verified green on the PR head AND the
  PR is MERGEABLE/CLEAN; mark drafts ready first; squash-merge; prune the
  branch only after confirming the merge, as a separate step, never chained;
  red stays open.
- `rename_camera_prefixes.py` is CANONICAL (stdlib-only, frozen truth);
  the Dart port must stay behavior-identical. No Chaquopy / Python-in-Android.
  SAF-only, READ+WRITE grants. Genesis header on every new code file.
  Full code only, no TODO stubs.

## What's in this directory

### `audits/` — the audit program (all verdicts NOT RECONCILED)
| File | What it is |
|------|-----------|
| `vision-engine-adversarial-audit-2026-12-04.md` | Deep audit, 4 parallel tracks (native, Python, Flutter, docs). **87 findings deduped: 8 blocker / 19 major / 60 minor.** Head `e5f25db`. |
| `vision-engine-kotlin-handbook-audit-2026-12-04.md` | Kotlin Android 4-pack lens. **0 / 16 / 13.** Headlines: zero `viewModelScope`; shared `applicationId`; debug-signed Flutter release. Head `b2f3503`. |
| `vision-engine-android-gfx-audit-2026-12-04.md` | Android Graphics 4-pack lens. **0 / 0 / 3.** Headline: zero custom drawing anywhere in the repo. Head `b5d0af0`. |
| `vision-engine-ffmpeg-qa-audit-2026-12-04.md` | FFmpeg + QA lens. **0 / 2 / 12.** Majors: cloud-erase HTTP boundary untested (QAD-2); main not branch-protected (QAD-4). Head `b5d0af0`. |
| `vision-engine-kotlin-10pack-audit-2026-12-04.md` | Kotlin Android 10-pack lens (Packs 4–10). **0 / 0 / 4.** Head `8ffc585`. |
| `vision-engine-perf-mcp-ffmpeg10pack-audit-2026-12-04.md` | Perf + MCP + FFmpeg 10-pack lens. **0 / 1 / 8.** Major: MCP-1 Dart dangling-symlink overwrite (F2's Dart twin). Head `8ffc585`. |

### `findings/` — one file per audit track / single finding (30 files)
Track files (`ve-audit-<track>-findings.md`): `gfx-1/2/3`, `kotlin-1/2/3`,
`k10-1/2/3`, `ff-1`, `qa-1/2`, `perf-1`, `mcp-1`, `ff10-1`.
Single-finding files: `cv10-1` (atomic EXIF writes), `cv11-1` (TFLite
session reuse), `dart10-1`, `gradle-1` (16 KB CI script is broken as
printed — never copy verbatim), `lic-1` (GPL attribution), `mm-1`
(exifinterface pin), `oss11-1` (gate severity), `play-1/2/3`,
`qa10-1` (manifest CSV golden), `qa11-1` (rotation test), `qa12-1`,
`sensors-1` (video thumbnail rotation). Read the parent audit first;
findings files are the working notes behind it.

### `specs/` — build instructions for the laptop agent (Tinsel)
| File | What it is |
|------|-----------|
| `vision-engine-local-model-reconciliation-spec-2026-12-05.md` | Master index + one spec per package (18 packages A–R) for everything left after the 5 Dec reconciliation run. Glenn is the only merge authority. |
| `vision-engine-ci-gate-draft.yml` | Drop-in replacement for `.github/workflows/python-app.yml`: report-only perf gate, SHA-pinned actions, concurrency block. Applies via Glenn's browser route — this VM's token lacks workflow scope. |
| `vision-engine-flutter-rename-integrity-pr-spec-2026-12-04.md` | SPEC ONLY (14 files) — the implementation spec for PR #14 (Flutter B3/B4/M7/M8/M9/M12). No code was written from it on the VM. |
| `vision-engine-self-aware-self-improving-design-2026-12-07.md` | Design proposal: artifact chain vs Council Chain, portability verdict (after the Pathfinder pilot clears its bar; do not port now), RSI metric (rework rounds per PR). Proposal, not implementation. |

### `rea/` — reverse-engineering analysis (research only, nothing copied)
| File | What it is |
|------|-----------|
| `vision-engine-rea-pass-1-2026-12-07.md` | Top 10 similar apps ranked by mapping to Vision; first pass on top 3 (Aves, Fossify, Amaze). Licenses verified live. |
| `vision-engine-rea-pass-2-2026-12-07.md` | Top 12 (pass-1 ten + SubsamplingScaleImageView + TFLite sample), deep pass on all 12, decomp ledger (X-plore decompiled into a clean room — the decompiled output is NOT in this repo and never will be; only behavioral specs cross). Corrects pass 1 in 10 places (C1–C10), including: C-M12 "strip unbuilt" was wrong (it exists, 18 of 32 tags), and the B1 framerate root cause (`slideshow_service.dart:111`, `1000 ~/ 3000 = 0`). |
| `vision-engine-rea-autocopy-spec-2026-12-07.md` | Auto-copy spec pack for Tinsel: 19 differentiators (A1–A19) + 8 GUI/UX items (B1–B8). Permissive only with attribution; GPL/AGPL clean-room spec only; proprietary understanding-only. **Gated on OSS-D2 — Tinsel must not land any copy until Glenn decides the license.** |

### `notes/` — handbook notes, one per Vision book (18 files)
One notes file for each of Vision's 17 books (8 on main + 9 in open PRs),
plus the cross-repo gap record:
- On main: `android-gfx`, `android-sensors-gnss-camerax`, `dart-flutter`,
  `kotlin-android`, `mcp-servers-agent-orchestration`, `ffmpeg`,
  `performance-profiling`, `flutter-play-billing-rtdn-integrity-pad`.
- In open PRs: `qa` (#35), `play-billing-release` (#36),
  `oss-licensing-compliance-sbom` (#37), `multimedia-mediastore-ffmpeg-whisper`
  (#38), `cv-ocr-drone` (#39), `jetpack-compose-master` (#42),
  `android-gradle-kts-ndk-16kb` (#43), `git-cicd` (#44), `android-sec` (#45).
- `masterbook-matrix-gaps-2026-12-05.md` — fleet-wide gap analysis with
  Vision-pertinent gaps (gap #1 Flutter billing path names Vision; gaps
  #4/#5 are QA-M14/M15; gaps #9/#10 are RTDN/PAD). Placed as the record
  that explains why the Flutter-billing and QA books exist, not as a
  Vision book in itself.

### `vision-engine-masterbooks-check-2026-12-06.md` (this directory)
Coverage answer to Glenn's 6 Dec question: no more masterbooks needed for
Vision. 7 books on main + 5 in draft PRs at the time; Flutter Play Billing
was the one "not now" item — it has since landed as PR #41.

## What was deliberately NOT placed (and why)
- **Decompiled / proprietary content:** `~/workspace/rea-cleanrooms/` and
  any clean-room output never enter the repo, never get pasted into a file
  or PR body. Only behavioral specs (already in the REA reports) cross.
- **Other repos' handbook notes (34 files):** Godot/Pathfinder, TCS/JUCE,
  Transit, IndiOSINT federal-trust/OSINT, Atlas geo, SVTC, StoryWeaver
  TTS/RAG, and more — each belongs to its own repo's handoff.
- **Surface-rule drops (5):** Local AI (no GGUF/VLM surface), SQL/SQLite
  (no SQLite, DataStore only), Python & API + Python stdlib CLI (stdlib-only
  tooling, no API surface), TypeScript/Node (no TS surface).
- **Raw `.txt` dumps (16) and scratch dirs (7):** unprocessed extractions
  and diffs; the notes files above are the worked form.
- **One duplicate:** `jetpack-compose-handbook-notes.md` — byte-identical
  to the knowledge copy; the master version is placed instead.
- **Handbook PDFs:** already placed on main / in open PRs; not re-placed.
- Full triage record: kept on the VM at
  `~/workspace/ve-state-handoff/triage.md` (not in the repo — it is
  VM-side bookkeeping about VM-side paths).
