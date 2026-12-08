# Git & GitHub Actions CI/CD Master Handbook — Cheat-Sheet Notes (10-pack expansion)

**Source:** `~/workspace/user/files/git_github_actions_complete_masterbook_5_xshs.pdf`
**Absorbed:** 2026-12-05. Git & GitHub Actions CI/CD reference, 10 packs (20 pages total).
**How to use:** handbook content first, then a `→ Glenn` line where it touches his actual code.
"Call it by name" = the exact term/command to use in code and in prompts to coding agents.

**Date/version: NONE PRINTED.** No date, version, or edition anywhere in the PDF (pdfinfo:
Producer `pypdf`, no Title/Author/date recorded). Treat all action pins in it as
undated snapshots — verify SHAs against the repo before adopting. The `5_xshs` in the
filename looks like a batch code, not a version.

**Layout note:** the ASCII wireframe diagrams (Pack 10 blueprints, Pack 1 Fig. 1,
Pack 2 Fig. 1, Pack 3 Fig. 1, Pack 8 Fig. 1) come out scrambled in text extraction — boxes
and arrows interleave. All prose, tables, code blocks, and templates below were extracted
cleanly; only the diagram geometry is uncertain, and nothing in these notes depends on it.
A few table rows also split across lines in extraction (Pack 3 §4 Composite Action path
`.github/actions/*/action.yml`; Pack 5 §2 table; Pack 10 decoder rows) — reconstructed
from context, flagged where uncertain.

## Changelog vs the 4-pack (2026-12-04 → 2026-12-05)

The 4-pack notes were 595 lines. This rewrite keeps every verified 4-pack fact that still
holds and updates the ones that moved (see "Verified workflow state", bottom of file).

- **Packs 1–3 UNCHANGED** — the original 4-pack pages reproduced verbatim (2 pp each),
  footers still read "Pack n of 4" (same reproduction pattern as the Graphics 10-pack).
  The 4-pack's internal contradiction survives into the 10-pack: Pack 2's starter pins
  `actions/checkout@v4` / `actions/setup-python@v5` by **tag**, while Pack 3 §3 and the
  new Pack 5 demand full 40-char SHAs.
- **Pack 4 NEW** — Git Worktrees, Bisect & Clean Rebase (2 pp).
- **Pack 5 NEW** — Supply-Chain & 40-Char SHA Pinning (2 pp): `persist-credentials:
  false`, zizmor, actionlint, `pull_request_target` pwn-request, Dependabot for
  github-actions.
- **Pack 6 NEW** — Release Engineering & Attestations (2 pp): full `release.yml`
  blueprint, pinned runners, `actions/attest-build-provenance`, SHA256SUMS, `--draft`
  first, never re-tag.
- **Pack 7 NEW** — Portability & Composite Actions (2 pp): the mawk/gawk trap named,
  `set -euo pipefail`, `$GITHUB_OUTPUT`, composite `.github/actions/<name>/action.yml`.
- **Pack 8 NEW** — Rulesets, CODEOWNERS & PR Hygiene (1 pp): modern GitHub Rulesets,
  draft-PR lifecycle, merge-strategy chooser, Conventional Commits — **and the book
  finally names the token-scope limit (§2, see below)**.
- **Pack 9 NEW** — .gitattributes, Hooks & Secret Purge (2 pp): `eol=lf`,
  `git filter-repo`, gitleaks, Push Protection, `ACTIONS_STEP_DEBUG`, Release Assets
  vs LFS.
- **Pack 10 REVISED** — CI/CD Gallery & Master Index (3 pp, was Pack 4, 3 pp): 4
  blueprints, **20-row superset decoder** (all 13 original rows preserved verbatim +
  7 new Packs 4–9 rows — a true superset, unlike the Graphics 10-pack's decoder
  regression), 2 audit prompts.

**Overlap boundary with the Docker & DevOps notes:** the Docker notes
(`~/workspace/research_notes/docker-devops-master-handbook-notes.md`) have **NO GitHub
Actions content** — their cross-cutting notes say so explicitly — and this handbook has
**NO Docker content**. This is the pack that fills that gap. The only shared ground is
(a) the "keep CI jobs slim" bridge the Docker notes already drew (multi-stage +
layer-cache discipline is what keeps `godot --headless` export and Android build minutes
down), and (b) the identical capstone shape both handbooks use: visual gallery +
"What Do I Call That?" decoder + copy-ready prompt-builder templates + Top 8 Golden
Rules. Everything else here is new: workflows, matrices, caching, releases, OIDC,
reusable workflows. Do not look for CI answers in the Docker notes, and do not look
for container answers here.

**Cross-references, not repeats:** Gradle Pack 9 (Android CI/CD & Release Gates —
`android-gradle-kts-ndk-16kb-master-handbook-notes.md` §9; its Pack 6 CI script is
BROKEN as written, `strtonum()` is a gawk extension); Windows Pack 9 (Windows CI/CD &
WinGet) and Pack 8 (Auto-Updates & GH Releases — `windows-desktop-packaging-…-notes.md`
§9/§8; its Pack 9 `release.yml` is the direct answer to the vault's missing release
file); Python Pack 9 (SHA-pinned CI/CD — `python-api-master-handbook-notes.md` §9;
its `uv sync --frozen` gate assumes a `uv.lock` that does not exist in hub or vault);
Dart Pack 9 (Testing, Goldens & Flutter CI — `dart-flutter-master-handbook-notes.md`
§26); QA Pack 3 (the PR-to-release quality-gate pipeline —
`qa-master-handbook-notes.md` §3.1; Pack 3 §3–4 there and Pack 2 here describe the same
pipeline from opposite ends, read them together); Perf Pack 9 (Benchmarks, Load Tests
& CI Gates — `performance-profiling-master-handbook-notes.md` §9; warmup rules, k6,
`FrameTimingMetric` named but never shown).

**⚠️ BLOCKED HERE — read before acting on any template in this handbook:** every
template in Packs 2–3 and 5–7 writes or edits files under `.github/workflows/*`.
**This VM's GitHub API token CANNOT touch `.github/workflows/*`** (verified 30 Nov
2026: tree creation 404s on those entries while identical calls succeed for other
paths). So Templates 1–3, the `ci.yml` starter (§2.2), the `release.yml` starter (§3.2
+ Pack 6 §1), the Template 3 security audit's *fixes*, and any adoption of
`concurrency` / `permissions` / `retention-days` / SHA pins in a live workflow file
**cannot be applied from this VM**. They need Glenn's browser or a workflow-scope token
— same route as the Tagger M7 workflow fix (patch saved at
`~/workspace/tagger-prs/audit-fixes/m7-workflow.patch`, still unpushed for exactly this
reason). What *is* usable from here unchanged: all `git` / `gh` CLI commands (Packs 1,
4, 8, 9), reading workflow files, verifying CI status on PR heads, running the
read-only audits, and drafting workflow YAML for Glenn to apply. Flag any agent plan
that proposes pushing a workflow edit from this VM as blocked on token scope.
**New in the 10-pack:** Pack 8 §2 names this limit in the book itself — "Standard
fine-grained PATs without the workflows scope cannot push edits to
`.github/workflows/*.yml`. That is a safety feature: have coding agents draft workflow
patches for human review and local push." The 4-pack never mentioned it; the 10-pack
does. The book's framing ("safety feature") matches Glenn's standing constraint.

---

## Pack 1 — Git Mastery, Branching, Undo/Rescue & gh CLI (2 pp.) — UNCHANGED

### 1.1 The 4 Git areas (mental model)

Every Git command moves snapshots between four zones: Working Tree → Staging (Index) →
Local Repo (`.git`) → GitHub Remote (`origin`).

```
Working Tree (edited files on disk) ── git add ──▶ Staging (Index, next commit snapshot)
  ── git commit ──▶ Local Repo (.git, branches + reflog) ── git push ──▶ GitHub (origin, PRs + Actions CI)
```

Checkpoints per zone: `git status` / `git diff` (working) · `git diff --staged` (index) ·
`git log --oneline` (local) · `gh pr checks` (remote/CI).
**Call it by name:** `Working Tree` · `Staging (Index)` · `Local Repo` · `Origin` ·
`git add -p` (stage clean chunks, not whole files)

→ **Glenn — this is the reconciliation loop's map:** every loop step is a move between
these zones — worktree edit → `add -p` → commit → push to a draft PR branch → `gh pr
checks` gates the merge. When a loop stalls, name which zone it stalled in before
debugging anything else.

### 1.2 Undo & emergency rescue cheat table

| Command | What it rescues (safe vs destructive) |
|---|---|
| `git restore --staged <file>` | Unstages a file, keeps all local edits intact |
| `git reset --soft HEAD~1` | Undoes last local commit, keeps all changes staged to edit/recommit |
| `git revert <sha>` | Brand-new undo commit — **always use this on pushed main commits** |
| `git reflog` | Time machine: every recent HEAD move, recovers "lost" commits |
| `git push --force-with-lease` | Safe force-push for rebased feature branches — aborts if someone else pushed first |

**Call it by name:** `git reflog` (local safety journal) · `--force-with-lease` (refuses
to clobber unseen remote commits) · `git cherry-pick` (copies one bugfix commit onto
another branch) · `git bisect` (binary-searches history to pinpoint the commit that
broke a test)

→ **Glenn — two live uses:** (1) `git revert`, never force-push, is the only sanctioned
way to undo a bad merge on main — his loops squash-merge 14–45 PRs in a wave, so a bad
one is reverted as one clean commit, not rewritten. (2) `git bisect` is the tool for the
next "main is broken" moment: main *was* broken at LexiForge `16fc9ba`
(`SplashOverlay.kt:135` calling the deleted `installedModels()`), and bisect across the
wave-1 merges would have pointed at PR-A's deletion faster than re-reading the audit —
Pack 4 §2 now gives the automated form (`git bisect run`, see below). (3)
`--force-with-lease` is the correct push after every rebase in his loops (e.g.
LexiForge #22 rebased head `1492cfd`, #26's rebased heads) — plain `--force` is never
acceptable on a shared branch.

### 1.3 Clean feature branch & gh CLI workflow (copy-ready)

```bash
git switch -c feat/voice-orb       # Create & switch to branch
git add -p && git commit -m "feat: add orb"
git push -u origin feat/voice-orb
gh pr create --fill                # Opens PR from commit title/body
gh pr checks --watch               # Streams live Actions CI status
gh run view <id> --log-failed      # Prints ONLY failing CI logs!
```

**Call it by name:** `gh pr create --fill` · `gh pr checks --watch` · `gh run view <id>
--log-failed` (exact failing lines in the terminal, no browser, no scrolling) ·
`gh run --log-failed`

→ **Glenn — the loop's verification commands, verbatim:** `gh pr checks --watch` +
`gh run view <id> --log-failed` are exactly how his reconciliation loops confirm "CI
green on the PR head" before merging. Note the handbook's example branch is
`feat/voice-orb` — the same feature name as LexiForge's Voice Orb branch
(`feat/smart-voice-orb-and-syllables`, PR #1, merged 2 Dec). Coincidence, but the
pattern is his: one feature branch per PR, `--fill` from a good commit message, checks
watched, never merged on a red head.

### 1.4 Merge vs rebase & everyday repo hygiene

- **Squash-merge PRs into main** so each feature is 1 clean revertible commit. Only
  `git rebase` **private local branches** — never rewrite shared main.
- **Tagging & releases:** `gh release create v2.3.0 dist/*.zip --generate-notes` — tags
  a commit, attaches build artifacts, auto-generates a changelog in one line.
- **Rule #1 of repo hygiene: never commit secrets or huge build folders.** Keep `.env`,
  `*.keystore`, `node_modules/`, `build/`, `out/` in `.gitignore` from commit #1. Once a
  secret hits GitHub, assume it is compromised and rotate it immediately.

→ **Glenn — all three rules are already his practice, with two corrections:**
(1) Squash-merge is his loop's merge mode (all wave merges were squash-merges) and
rebase is used only on PR branches before merge — consistent. **But the handbook never
gives the merge command itself** (`gh pr merge --squash`) and never mentions the two
rules that actually govern his merges: merge only after CI verified green on the PR
head **AND** `MERGEABLE`/`CLEAN`, and **never chain a branch delete after a merge in
the same command** — confirm the merge succeeded first (4 Dec lesson: a chained delete
after a failed draft-PR merge removed PR #23's head branch and auto-closed the PR).
Pack 8 §1 now prints a lifecycle that *violates* this second rule — see §8.1, flagged
there. (2) The handbook never mentions **draft PRs** in Packs 1–3: draft PRs must be
marked ready for review before they can be merged via the API — his loops build drafts
first, so any agent following only this handbook would try to merge a draft and fail.
Pack 8 §1 finally covers the draft lifecycle (with the chained-delete flaw noted
above). Treat "mark ready, verify green head, verify MERGEABLE/CLEAN, merge, *then*
delete branch" as the real procedure; the handbook covers only the middle of it.
(3) `*.keystore` in `.gitignore` is live for LexiForge (release signing) and the
`gh release create v2.3.0 … --generate-notes` shape is exactly the TCS v2.3.0 release
(PR #19, `41694fe`) and the LexiForge `v0.2.0-alpha` tag. The handbook's one-liner is
the release half of Pack 3 §1–2.

---

## Pack 2 — GitHub Actions Core: Workflows, Matrix, Caching & Artifacts (2 pp.) — UNCHANGED

### 2.1 Workflow anatomy (Event → Parallel Jobs → Artifact)

Workflows live in `.github/workflows/*.yml`. Jobs run in **parallel on fresh VMs by
default**; add `needs: [lint, test]` whenever a downstream job must wait for green checks.

```
on: push / pull_request / workflow_dispatch
  ├─ Job 1: lint (ubuntu-latest) — fast format, typecheck, static analysis
  ├─ Job 2: test [strategy.matrix] — ubuntu + windows + macos
  └─ Job 3: package — needs: [lint, test] — upload-artifact (retention: 7d)
```

**Call it by name:** `needs: [lint, test]` (downstream gate) · `strategy.matrix` ·
`upload-artifact`

→ **Glenn — his workflows already use this shape, minus two handbook pieces:**
Pathfinder `ci.yml` gates the Android build behind `needs: spoke-test` (spoke unit tests
→ spoke build) and TCS splits `windows-build.yml` / `cross-platform-build.yml` the same
way. **Verified gap (5 Dec):** Pathfinder `ci.yml` has **no `concurrency` block and no
top-level `permissions:` block** — the handbook's §2.2 starter has both, so §2.2 is the
adoption candidate for Pathfinder, LexiForge, Tagger, and the vault. (BLOCKED here by
token scope — draft the YAML, Glenn applies it.) Note the gap is narrowing elsewhere:
LexiForge `ci.yml` has since gained top-level `permissions: { contents: read }`, and
the Tagger's `android-native.yml` already has `permissions:` + `concurrency` +
`paths:` — see the verified state table at the bottom.

### 2.2 Production-ready ci.yml starter (copy-ready)

```yaml
name: CI
on:
  push: { branches: [main] }
  pull_request:
  workflow_dispatch:               # Adds manual "Run workflow" button
permissions: { contents: read }    # Least-privilege default
concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true         # Cancels stale PR runs
jobs:
  test:
    runs-on: ${{ matrix.os }}
    strategy:
      fail-fast: false             # Finish all OS legs on fail
      matrix: { os: [ubuntu-latest, windows-latest] }
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
         with: { python-version: "3.12", cache: "pip" }
      - run: pytest -q
      - uses: actions/upload-artifact@v4
         if: always()
         with: { name: logs-${{ matrix.os }}, path: logs/, retention-days: 7 }
```

**Call it by name:** `cancel-in-progress: true` (kills superseded PR runs on new
pushes) · `fail-fast: false` (every matrix leg finishes, full diagnostics) ·
`workflow_dispatch` (manual "Run workflow" button) · `GITHUB_STEP_SUMMARY` (rich
Markdown badges/tables on the run page) · `Job Outputs` (`$GITHUB_OUTPUT` +
`needs.<id>.outputs`) · `Artifact Retention` (`retention-days: 7`)

→ **Glenn — read this starter against his real constraints before copying it:**
- **Minutes cap — the handbook never mentions it, and it binds everything here.**
  GitHub Actions free tier: **2,000 minutes/month (reset Dec 1, 2026)**. A 3-OS matrix
  (the Fig. 1 diagram shows ubuntu + windows + macos) **triples** the minutes of every
  run, and `fail-fast: false` means a failing leg keeps burning minutes on the other
  legs for "full diagnostics". His repos mostly run one OS per workflow (Pathfinder
  `ubuntu-latest`, TCS `windows-build.yml` on Windows) — do **not** copy the handbook's
  multi-OS matrix blindly. One OS per workflow, matrix only where the OS actually
  matters (TCS cross-platform builds), is the minutes-aware shape. The 10-pack still
  never mentions the cap anywhere — this correction still has to be applied by hand.
- **`concurrency: cancel-in-progress: true` is the single highest-value adoption.**
  His loops push rebased heads repeatedly (LexiForge #26 took 4 CI runs to green) and
  queued runs already wait **20+ min** when backed up — every stale run a new push
  cancels is minutes and queue slots back. Caution, one observed behaviour to check
  before applying it to `main`: his merges already cancel the previous main run within
  ~30 s (per 4 Dec notes) — if a `concurrency` group keyed on `${{ github.ref }}` is
  added to a workflow that runs on `push: [main]`, rapid wave merges will keep
  cancelling main runs by design, which is fine under Glenn's rule (main CI is
  informational only, never a gate) but means "main went green" becomes rare during a
  wave. That is already true today; the block changes *why*, not *whether*. **Live
  proof it works as prescribed:** Recovery's merge loop (seven merges 01:46–01:49 UTC
  5 Dec, each cancelling the previous main run within ~30 s) is `concurrency:
  cancel-in-progress` doing its job, not a malfunction — and Recovery's
  `cmake-multi-platform.yml` now carries a `concurrency` block (verified 5 Dec).
- **`permissions: { contents: read }` is the safe default** and costs nothing — adopt
  wherever a workflow does not need write (all pure-CI workflows). The release
  workflow is the exception (§3.2, `contents: write`). LexiForge `ci.yml` and both
  Tagger workflows already have it (verified 5 Dec); Pathfinder `ci.yml` still does
  not.
- **Internal contradiction — flag it:** this starter pins `actions/checkout@v4` and
  `actions/setup-python@v5` by **tag**, while Pack 3 §3 demands third-party actions be
  pinned to full 40-char SHAs because "tags like @v3 can be silently moved". The
  handbook violates its own rule in its own starter. Follow Pack 3 (SHA pinning +
  Dependabot bumps), not Pack 2's tag pins — or at minimum know the starter is the
  convenient form, not the hardened form. The new Pack 5 hardens this further
  (persist-credentials, zizmor, Dependabot) — see §5.
- **Version pins are undated:** `setup-python@v5` with `python-version: "3.12"`.
  Pathfinder uses JDK 17 + `cache: 'gradle'`; LexiForge ETL uses pytest locally; the
  vault verifier is Python. Verify `3.12` vs each repo's actual runtime before pasting
  (LexiForge's hub pin is `python:3.14-slim` in Docker — same "verify the pin" warning
  as the Docker notes).

### 2.3 Triggers, contexts & conditionals cheat table

| Syntax / Key | What it controls |
|---|---|
| `paths: ['src/**', 'app/**']` | Skips heavy builds when only README.md or docs changed |
| `schedule: [{ cron: '0 6 * * *' }]` | Runs nightly checks (**always in UTC** — use for dependency/smoke sweeps) |
| `if: always()` / `if: failure()` | Uploads crash logs or screenshots even when a prior test step fails |
| `$GITHUB_STEP_SUMMARY` | Append Markdown (`echo "## 95/95 Passed" >> $GITHUB_STEP_SUMMARY`) to the run UI |

→ **Glenn — direct applications:**
- **`paths:` filters** are the cheapest minutes saver he has not yet adopted anywhere
  he needs it most (verified 5 Dec: no `paths:` filter in Pathfinder `ci.yml` or TCS
  workflows; LexiForge `ci.yml` has none either). His repos take frequent docs-only
  pushes (handbooks, audit reports, `docs/` branches — e.g. LexiForge PR #24 handbooks
  docs, #30 docs-only) that currently trigger full Android / Flutter / Godot builds.
  A `paths:` filter skipping docs-only commits is pure minutes back against the 2,000
  cap. BLOCKED here by token scope; queue it for Glenn. Already live where it
  matters: Tagger `android-native.yml` has `paths: ['android/**', 'lib/**']`, the
  vault's `generate-assets.yml` has a `paths:` filter, and Recovery's
  `prune-merged-pr-branches.yml` triggers only on its own path.
- **`schedule: cron` is always UTC** — his chain watcher / nightly sweeps must be
  written in UTC, not CST. `0 6 * * *` UTC = 12:00am CST / 1:00am CDT.
- **`if: always()` on `upload-artifact`** is how a failing run still yields its logs —
  the exact thing `gh run view <id> --log-failed` (§1.3) reads. Without it, the most
  useful artefact of a red run never uploads. IndiOSINT's `android.yml` uses
  `if: always()` on its summary + test-report upload steps (verified 5 Dec).
- **`$GITHUB_STEP_SUMMARY`** is the mechanism behind the "test counts printed to the
  run page" his loops already rely on informally (e.g. "pytest 50 passed", "227 tests
  OK" reported from CI) — adopt the `echo "## N/N Passed" >> $GITHUB_STEP_SUMMARY`
  line so the count is on the run page itself, not just in a chat report. IndiOSINT
  already does this (`python tools/junit_summary.py --summary "$GITHUB_STEP_SUMMARY"`,
  `android.yml`).

### 2.4 Speed & cost multipliers

- **Built-in action caches:** `cache: 'pip'`, `'pnpm'`, or `gradle` /
  `actions/setup-gradle@v4` instead of hand-rolling `actions/cache` keys — cuts build
  times by **50–80%** (handbook §4) / **60%** (Golden Rule 5 — same claim, two numbers;
  treat as "roughly half or better", not a benchmark).
- **Short artifact retention (7–14 days):** default retention is **90 days**, which
  quickly eats free storage quotas. Always set `retention-days: 7` on CI artifacts and
  keep permanent zips in GitHub Releases.

→ **Glenn — verified state (5 Dec):** Pathfinder `ci.yml` **already uses**
`cache: 'gradle'` on `setup-java@v4` (spoke tests) — the handbook's cache rule is
already live there. TCS `windows-build.yml` already sets `retention-days: 14` (within
the handbook's 7–14 range — compliant, no change needed). **Gap:** Pathfinder sets
**no** `retention-days` anywhere, so its artefacts sit at the 90-day default — the
handbook's cheapest storage fix, one line per `upload-artifact`. IndiOSINT sets
`retention-days: 3` on its test-report + debug-APK uploads (tighter than the
handbook's 7 — compliant, and the right call for a debug APK nobody keeps).
LexiForge / vault workflow files were re-verified 5 Dec for this note — see the state
table at the bottom.

---

## Pack 3 — CI/CD Security, Secrets/OIDC, Reusable Workflows & Ship Releases (2 pp.) — UNCHANGED

### 3.1 Tag-triggered release pipeline (zero manual uploads)

Push a SemVer tag (`git tag v2.3.0 && git push origin v2.3.0`) and Actions builds, signs,
hashes, and publishes an immutable release automatically.

```
1. Push Tag (tags: ['v*.*.*']) → 2. Build & Sign (APK / AAB / ZIP / EXE, secrets.KEYSTORE)
  → 3. SHA-256 Hash (SHA256SUMS.txt, verifiable integrity) → 4. Publish (gh release create, auto release notes)
```

**Call it by name:** `SHA256SUMS.txt` (cryptographic hash manifest proving downloaded
zips match CI) · `GITHUB_REF_NAME` (the tag name, e.g. `v2.3.0`) · `secrets.GITHUB_TOKEN`

→ **Glenn — this is already his release shape, done manually:** LexiForge
`v0.2.0-alpha` shipped with `lexicon_slim.db.gz` (137,961,983 bytes, SHA-256
`dc84583e…`, 175,679 words) published alongside its SHA, verified by re-download +
byte-for-byte SHA check; TCS released `v2.3.0` the same way. The handbook's pipeline
automates exactly that manual sequence — tag → build → hash → publish — so the
adoption is "wire the existing manual steps into `release.yml`", not "invent a release
process". Note the handbook's build step uses `secrets.KEYSTORE` for APK/AAB signing:
that secret name is a placeholder; LexiForge's actual signing secrets live in GitHub
Secrets under their own names — do not paste `KEYSTORE` literally without checking
what the repo actually stores. Pack 6 §1 is the full version of this pipeline (pinned
runners, provenance, `--draft` first) — use that, not this starter, when writing the
real file.

### 3.2 Minimal tag-release workflow (release.yml, copy-ready)

```yaml
on:
  push: { tags: ["v*.*.*"] }
permissions: { contents: write }
jobs:
  release:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - run: ./scripts/build_dist.sh && (cd dist && sha256sum * > SHA256SUMS.txt)
      - env: { GH_TOKEN: "${{ secrets.GITHUB_TOKEN }}" }
        run: gh release create "${GITHUB_REF_NAME}" dist/* --generate-notes
```

→ **Glenn — three notes before using this:**
- **`permissions: { contents: write }` is required here** (creating a release writes)
  — this is the deliberate exception to the Pack 2 `contents: read` default. Do not
  "fix" it back to read; the release will fail with a 403.
- **`dist/*` uploads `SHA256SUMS.txt` too** (it lives in `dist/` after the `cd dist`
  step) — intended: the hash manifest ships with the release it verifies. And
  `sha256sum *` runs *before* the redirect creates `SHA256SUMS.txt`, so the manifest
  does not hash itself. Correct as written.
- **Template 2 (Pack 4) contradicts this file on the token:** Template 2 writes
  `GH_TOKEN: <redacted>` as a placeholder, while this workflow correctly uses
  `${{ secrets.GITHUB_TOKEN }}`. Use the Pack 3 form. Never paste a real token into
  YAML; `secrets.GITHUB_TOKEN` is auto-provisioned per run.
- **BLOCKED here by token scope** like all workflow edits — `release.yml` is a new file
  under `.github/workflows/`, so it needs Glenn's browser or a workflow-scope token.
  **No `release.yml` exists in any of his 9 repos** (re-verified 5 Dec) — this file is
  the adoption, not a tweak. Pack 6 §1 supersedes this starter.

### 3.3 CI/CD security hardening (4 essential defenses)

| Defense | Rule |
|---|---|
| **Stop script injection (use `env:`)** | Never write `${{ github.event.pull_request.title }}` directly inside `run:` — an attacker's PR title can execute shell commands. Pass it via `env: { TITLE: ... }` and quote `"$TITLE"`. |
| **Pin third-party actions to full SHAs** | Tags like `@v3` can be silently moved. Pin external actions to immutable 40-char SHAs (`uses: org/action@a81bbbf... # v4`) and let Dependabot bump them. |
| **Keyless OIDC cloud deploys** | Add `permissions: { id-token: write }` to exchange short-lived OIDC tokens with AWS, GCP, or Azure — zero static long-lived cloud keys stored in GitHub Secrets. |
| **Protected environments & branch rules** | Require green CI status checks on main; attach `environment: production` with manual reviewer approval before deploy jobs run. |

**Call it by name:** `Script Injection` (unquoted `${{ ... }}` PR metadata executing
inside `run:`) · `SHA Pinning` (40-char commit hashes) · `OIDC` (`id-token: write`,
keyless cloud auth) · `Protected Environments` (reviewer-gated deploy) ·
`environment: production`

→ **Glenn — what applies, what is inert, what to audit:**
- **Script injection — audited 5 Dec, CLEAN on current heads.** Grep of all
  `.github/workflows/*.yml` across his local clones found **no** raw
  `${{ github.event.* }}` interpolation inside `run:` blocks. The two hits are safe:
  IndiOSINT `android.yml:40–41` binds `${{ github.event.pull_request.base.sha }}` and
  `${{ github.event.before }}` via `env:` (`PR_BASE:` / `PUSH_BASE:`) — exactly the
  book's prescribed pattern, feeding the leak-gate diff base. Pathfinder `ci.yml:124,
  162` uses `github.event_name` / `github.ref` only in `if:` conditionals (not shell).
  The Template 3 audit item is satisfied; re-run the grep when a workflow changes.
- **SHA pinning — real gap, real cost:** every workflow verified locally pins by tag
  (`actions/checkout@v4`, `actions/setup-java@v4` in Pathfinder; same shape in TCS,
  LexiForge, Tagger, vault, Vision, IndiOSINT, Recovery) — **except Atlas, which is
  already fully SHA-pinned** (`atlas-ci-safe.yml` pins checkout, setup-java,
  setup-android, upload-artifact to 40-char SHAs, verified 5 Dec). Adopting 40-char
  SHAs is the handbook's headline hardening, but it makes every Dependabot bump a
  workflow-file edit — which is **BLOCKED here by token scope**, so SHA pinning cannot
  even be maintained from this VM. **And no `dependabot.yml` exists in any repo**
  (verified 5 Dec) — Pack 5's Dependabot prescription is unadopted everywhere, so
  Atlas's pins will rot unless Glenn bumps them by hand. Decision for Glenn (D1):
  pin to SHAs (handbook-compliant, needs his browser/token for every bump) or stay on
  major-version tags (convenient, accepts the tag-move risk). Do not silently pick
  one inside a PR.
- **OIDC — inert for Glenn.** He has no AWS/GCP/Azure deploy anywhere: everything is
  local/offline-first (Pathfinder hub on his laptop, LexiForge/Tagger on-device,
  vault forge local). No cloud keys exist to replace. Skip this defense entirely
  unless a cloud deploy ever appears.
- **Protected environments / branch rules — half-applies:** "require green CI status
  checks on main" matches his merge rule (green on the PR head, not on main — Glenn's
  4 Dec call: main CI is informational only, never a gate; PR-head green is the gate).
  Do not convert that into a branch-protection rule requiring *main* green, or his
  waves stall every time main CI lags. `environment: production` with reviewer approval
  has no deploy job to guard in any repo — inert until one exists. Pack 8's Rulesets
  are the modern form of this defense — see §8, including the "require branches to be
  up to date" friction warning for wave merges.

### 3.4 Reusable workflows vs composite actions

| Pattern | Trigger / File | When to use it |
|---|---|---|
| **Reusable Workflow** | `on: workflow_call` | Share an entire multi-job CI/release pipeline across multiple repositories |
| **Composite Action** | `.github/actions/*/action.yml` | Reuse a bundle of setup/build steps inside a single job without duplicating YAML |

**Call it by name:** `workflow_call` (turns a workflow into a shared template callable
across repos) · `Composite Action` (step bundle, one job, no separate workflow)

→ **Glenn — the DRY answer for six repos doing the same CI:** LexiForge, Tagger,
vault, TCS, Pathfinder, and IndiOSINT all run per-repo CI with overlapping legs
(checkout → setup runtime → cache → test → upload logs). A reusable workflow
(`on: workflow_call`) holding the shared Python-pytest leg (vault verifier, LexiForge
ETL tests, IndiOSINT suite) or the shared "upload failure logs, retention-days: 7"
tail would kill the copy-paste drift — e.g. Pathfinder has `cache: 'gradle'` while
another repo's Gradle leg might not. **Two catches:** (1) a reusable workflow itself
lives under `.github/workflows/` (or in a dedicated repo's `.github/workflows/`),
so creating or editing it is **BLOCKED here by token scope**; (2) cross-repo calls
need the calling repo to reference the callee repo explicitly, which is a design
decision (which repo owns the shared workflow?) for Glenn, not a drive-by. Composite
actions are the smaller first step — one repo's repeated setup steps, no cross-repo
machinery — and Pack 7 §1 now gives the composite-action template (see §7).

---

## Pack 4 — Git Worktrees, Bisect, Interactive Rebase & Clean Branches (2 pp.) — NEW

### 4.1 Parallel workspaces with git worktree & surgical rebase

Never clone a repo twice or juggle fragile stashes when reviewing a PR or running a
coding agent alongside your own edits. `git worktree add` checks out a second branch
into a sibling folder sharing the same `.git` object database. If a branch was
accidentally cut from another feature branch instead of `main`, replay only its unique
commits onto `origin/main` with `git rebase --onto`.

```bash
# Spin up a parallel workspace for a hotfix or coding agent without stashing!
git worktree add ../repo-hotfix -b fix/auth-guard origin/main
# ... work & test independently in ../repo-hotfix ...
git worktree list
git worktree remove ../repo-hotfix

# Fix a branch accidentally cut from another feature branch instead of main:
git rebase --onto origin/main wrong-parent-branch my-feature-branch
```

**Call it by name:** `git worktree add ../dir -b <br>` (parallel checkout) ·
`git rebase --onto origin/main <wrong-parent> <branch>` (branch transplant) ·
`git worktree remove` (always remove with this, not `rm -rf`)

→ **Glenn — this pack is his loop's vocabulary, written down:** his reconciliation
loops already run in worktrees (the LexiForge wave-1/2 loops, the IndiOSINT recursive
reconciliation) — the pack formalises what the loops already do. The `rebase --onto`
form is the exact fix for a real mistake already made once: the IndiOSINT Sensors
handbook branch was first cut from the KG branch by mistake and inherited the KG PDF —
it was caught on verification, reset to `main`, and recommitted clean. Had the branch
carried real commits, `rebase --onto origin/main <kg-branch> <sensors-branch>` would
have been the surgical repair instead of a reset. **Pre-PR bleed check (pack §3,
boxed):** before opening or updating a PR, always run `git diff --name-only
origin/main...HEAD` to confirm the branch contains only the intended files and didn't
inherit commits from an adjacent feature branch — this is the check that catches the
Sensors/KG class of bleed before it ships.

### 4.2 Automated regression hunting (git bisect run)

When a test broke sometime in the last 200 commits, let Git binary-search the history
automatically. Pass any test command that exits 0 on pass and 1 on fail (or 125 to skip
unbuildable commits).

```bash
# Binary-search 500 commits in ~9 automatic steps to pinpoint the exact breaking commit
git bisect start
git bisect bad HEAD
git bisect good v2.1.0
git bisect run pytest -q tests/test_parser.py   # Automates the entire search!
git bisect reset                                 # Always return to original HEAD
```

**Call it by name:** `git bisect run <test-cmd>` (auto bug hunt) · exit code `125`
(skip unbuildable commit) · `git bisect reset` (always return to original HEAD)

→ **Glenn — the canonical case already happened:** LexiForge main was broken at
`16fc9ba` (`SplashOverlay.kt:135` calling the deleted `installedModels()`) — a
`git bisect run ./gradlew :app:testDebugUnitTest` across the wave-1 squash merges
would have pointed at PR-A's deletion in ~4 steps instead of a re-read of the audit.
Bisect works best on squash-merged main (1 commit per PR = 1 bisect step per PR);
it is the reason the squash-merge rule (§1.4) pays off a second time. Note the pack's
arithmetic: 500 commits in ~9 steps is log₂(500) — the same O(log N) the pack's
subtitle promises. **Caution:** `bisect run` needs a test command that is fast and
deterministic at every step — a full Android build per step is slow; the ETL pytest
suite or a single JVM test class is the right bisect command for LexiForge, not the
whole CI.

### 4.3 Power Git command reference

| Command | What it does | Safety rule |
|---|---|---|
| `git worktree add` | Second live checkout sharing `.git` | Remove with `git worktree remove` |
| `git rebase --onto` | Transplants commits onto clean main | Verify diff with `git log origin/main..HEAD` |
| `git commit --fixup=<sha>` | Marks a fix to fold into an earlier commit | Clean up via `git rebase -i --autosquash` |
| `git cherry-pick -x <sha>` | Copies one commit onto release branch | `-x` records source SHA in message |
| `git diff --stat origin/main` | Lists every changed file vs. main | Run before every PR push to catch bleed |

**Call it by name:** `Clean Fold-In` (`--fixup` + `rebase -i --autosquash`) ·
`git cherry-pick -x` (source SHA recorded in the message)

→ **Glenn — two of these are already loop practice, one is new:** `--force-with-lease`
after rebase (§1.2) and `git log origin/main..HEAD` verification are already in the
loops. `--fixup` + `--autosquash` is the new one: when a wave PR needs a fixup commit
during review, `--fixup=<sha>` + `rebase -i --autosquash` folds it into the original
commit instead of leaving a "fix typo" commit in the squash — keeps the squashed
single commit clean. `cherry-pick -x` is the tool for porting a fix from one repo's
main to another repo's release branch with the source SHA in the message (his repos
share fixes rarely, but the M7 patch shape — same fix, two workflow files — is the
in-repo equivalent).

---

## Pack 5 — Supply-Chain & 40-Char SHA Pinning (2 pp.) — NEW

### 5.1 Immutable 40-char SHA pinning & safe interpolation

A Git tag like `@v4` is mutable — if an upstream action maintainer is compromised,
re-pointing `v4` executes attacker code across every repo using it. Pin every
third-party Action to a full 40-character commit SHA (with the version tag as a
trailing comment) and let Dependabot open weekly update PRs.

```yaml
name: hardened-ci
on: [push, pull_request]
permissions:
  contents: read   # Least privilege at workflow top; never grant write-all!

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683 # v4.2.2
        (immutable SHA!)
        with:
          persist-credentials: false   # Stops compromised scripts from pushing
                                       # with GITHUB_TOKEN
      - name: Safe untrusted PR metadata handling
        env:
          PR_TITLE: ${{ github.event.pull_request.title }}
        run: echo "Checking PR: $PR_TITLE"   # Quoted env var — NEVER inline ${{ ... }} in run:!
```

```yaml
# .github/dependabot.yml — Keep SHA-pinned Actions updated automatically!
version: 2
updates:
  - package-ecosystem: "github-actions"
    directory: "/"
    schedule: { interval: "weekly" }
```

**Call it by name:** `Immutable Pin` (`uses: owner/repo@<40-char-sha>`) ·
`persist-credentials: false` (stops compromised scripts pushing with `GITHUB_TOKEN`) ·
`zizmor` (workflow security linter) · `actionlint` (YAML + shellcheck + invalid
expressions)

→ **Glenn — the book's three printed SHAs are all REAL (verified live 5 Dec):**
`actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683` is the real v4.2.2 SHA
(already verified in the Python book's notes, C4); `actions/attest-build-provenance@
c074443f1aee8d4aeeae555aebba3282517141b2` is a real commit (2025-03-05, "pin
actions/attest reference by commit sha (#493)"); `astral-sh/setup-uv@
d4b2f3b6ecc6e67c4457f6d3e41ec42d3d0fcb86` is a real commit (2025-04-16, "Make sure uv
installed by setup-uv is first in PATH (#373)"). Three-for-three real SHAs is rare
for these books — these pins can be copied, not just admired. **But the maintenance
half is missing everywhere:** no `dependabot.yml` exists in any of his repos
(verified 5 Dec), and Atlas — the one repo already SHA-pinned — has no Dependabot to
bump it, so its pins will rot unless Glenn bumps them by hand. And every bump is a
workflow-file edit, which is **BLOCKED here by token scope**. SHA pinning without
Dependabot, maintained by hand through Glenn's browser, is the honest cost of the
hardened form (decision D1). `persist-credentials: false` is the cheap half of this
pack — one line per checkout step, no maintenance cost, adopt it wherever a workflow
only reads the repo.

### 5.2 Critical GitHub Actions security pitfalls & fixes

| CI attack / flaw | Vulnerable pattern | Hardened control |
|---|---|---|
| Tag Hijack | `uses: org/action@v4` | Pin 40-char commit SHA + `dependabot.yml` |
| Pwn Request | `pull_request_target` + checkout PR head | Use `pull_request` (no secrets on forks!) |
| Script Injection | `run: echo "${{ github.head_ref }}"` | Bind to `env:` and quote `"$VAR"` |
| Over-Scoped Token | Default org write token on all jobs | Set `permissions: contents: read` at top |
| Static Workflow Audit | Manual YAML review only | Run actionlint + zizmor in CI |

**Why `pull_request_target` is dangerous:** it runs in the context of the base repo
with full secrets and write permissions. If you check out the fork's code and run
`npm test` or `pytest`, any stranger can exfiltrate your signing keys in a PR.
**Lint your YAML before pushing:** run actionlint (catches syntax, shellcheck, and
invalid expression errors) and zizmor (flags unpinned actions, template injections,
and over-privileged tokens) locally or in CI.

→ **Glenn — audited 5 Dec, clean on the headline items:** **no**
`pull_request_target` in any workflow in any repo — the pwn-request hole does not
exist in his setup today. The script-injection row is the same audit as §3.3 (clean,
env: binding in IndiOSINT, `if:`-only use in Pathfinder). The live gaps are the
boring ones: tag pins everywhere except Atlas, no Dependabot anywhere, no actionlint
or zizmor in any CI. **zizmor + actionlint belong in CI as a lint job** (they run
read-only against the workflow files — the lint *job* is itself a workflow edit to
add, so Glenn applies it, but the tools can run locally from here today against any
clone: `zizmor .github/workflows/` needs no token scope to *read*). Queue a
read-only zizmor pass over all nine repos' workflows as the Template 3 audit's first
run — it will flag exactly the tag pins and over-scoped tokens this pack names.

---

## Pack 6 — Release Engineering: release.yml, Checksums & Attestations (2 pp.) — NEW

### 6.1 Complete tag-triggered release.yml blueprint

Manual desktop or APK releases drift quickly: forgotten flags, mismatched toolchains,
or missing checksums. Trigger `release.yml` on SemVer tags (`v*.*.*`), pin explicit
runner versions (e.g. `windows-2022` when your CMake/MSVC toolchain expects VS 2022
rather than floating `windows-latest`), and publish artifacts with
`gh release create --verify-tag`.

```yaml
name: release
on:
  push:
    tags: ['v[0-9]+.[0-9]+.[0-9]+*']
permissions:
  contents: write
  id-token: write        # For build provenance attestation
  attestations: write

jobs:
  package:
    runs-on: windows-2022    # Pin explicit VS 2022 image (windows-latest moves to newer VS!)
    steps:
      - uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683 # v4.2.2
      - name: Build & generate SHA-256 manifest
        shell: bash
        run: |
           set -euo pipefail
           ./scripts/build_release.sh
           (cd dist && sha256sum *.zip *.exe > SHA256SUMS.txt)
      - uses: actions/attest-build-provenance@c074443f1aee8d4aeeae555aebba3282517141b2 # v2.2.3
        with: { subject-path: 'dist/*' }
      - name: Publish GitHub Release
        env: { GH_TOKEN: ${{ secrets.GITHUB_TOKEN }} }
        run: gh release create "$GITHUB_REF_NAME" dist/* --generate-notes --verify-tag
```

**Call it by name:** `SemVer Tag Hook` (`on.push.tags: ['v[0-9]+.*']`) ·
`SLSA Provenance` (`actions/attest-build-provenance`) · `Pinned Runner`
(`windows-2022` / `ubuntu-24.04`) · `gh attestation verify app.zip --owner <repo>`
(verify locally)

→ **Glenn — this is the direct answer to G3-4/G4-4 (no `release.yml` anywhere):**
**no `release.yml` exists in any of his 9 repos** (re-verified 5 Dec) — this blueprint
is the adoption file, not a tweak. Three things in it match his verified state
exactly: (1) `windows-2022` is the pinned runner — TCS already pins `windows-2022`
in its build workflows, and the Windows book proved `windows-latest` is now the VS
2026 image with no VS 2022 instance, so the book's pin is the *same* pin TCS already
uses. (2) Both SHAs in the blueprint are verified real (§5.1). (3) The vault
already has a draft release workflow written for the browser route —
`~/workspace/your_files/godot4-asset-vault-release-workflow.yml` (9,948 bytes,
tag-triggered `v*.*.*`, ubuntu-latest, Forge Check gate, ZIP + manifest +
SHA256SUMS.txt, download-back verification, fail-fast if the tag already has a
release) — Pack 6 is the spec that draft was written against, and the two should be
diffed before either is applied. **Corrections before copying:** (a) the blueprint's
tag pattern `['v[0-9]+.[0-9]+.[0-9]+*']` and the cheat strip's `['v[0-9]+.*']`
disagree — use the blueprint's tighter form (the strip's form would also match a
stray `v2` tag). (b) `shell: bash` is set on the build step — keep it: the default
shell on `windows-2022` is pwsh, and the `sha256sum` + `cd dist` block is bash.
(c) `attestations: write` is a permission the 4-pack never named — it is required
for the provenance step, not optional. (d) The blueprint builds on one runner; a
multi-OS release (TCS Windows + vault Linux) needs a matrix + `--draft` first (see
§6.2) or two release workflows.

### 6.2 Release artifact & provenance checklist

| Release layer | What to include | Why users & auditors care |
|---|---|---|
| SHA256SUMS.txt | Hash every ZIP, installer, APK, and AAB | Verifies download integrity in 1 command |
| Provenance Attest | `actions/attest-build-provenance` | Proves binary came from exact repo + commit |
| Debug Symbols | Archive R8 `mapping.txt` / `.pdb` (privately) | De-obfuscates production crash stacks |
| Release Notes | `--generate-notes` or git-cliff | Links every PR & contributor automatically |

**Draft First, Publish After Verification:** pass `--draft` to `gh release create`
when shipping multi-OS matrices so you can verify all artifacts and checksums exist
before flipping the release public (triggering notifications).
**Never Re-Tag a Published Release:** deleting and moving a published `v1.2.0` tag
breaks Go/Cargo/WinGet checksum caches and downstream package mirrors. Always cut a
clean patch release (`v1.2.1`) instead.

→ **Glenn — the mapping.txt row closes a named gap:** LexiForge CI builds no
minified release and archives no `mapping.txt` (K2/G3) — Pack 6's checklist makes
the archive an explicit release layer, so the K2 fix ("CI builds the minified
release") and the release checklist land together: build release → archive
`mapping.txt` privately → attest → publish. The `--draft` rule is the release
equivalent of his draft-PR rule (draft first, verify, then publish) — and the
"never re-tag" rule is the release equivalent of "never rewrite shared main": both
exist because downstream consumers cache the immutable thing. **Signing is still
the open decision:** Pack 6's blueprint signs nothing itself — it assumes the build
script signs (TCS's `package-windows.ps1` bundles no signing step; no signing config
exists anywhere). The signing route (Azure Trusted Signing vs SignPath vs staying
unsigned) is Windows book decision D1 / Gradle decision D6, still open — Pack 6
does not decide it.

---

## Pack 7 — Runner Portability, Shell Safety & Composite Actions (2 pp.) — NEW

### 7.1 Local composite actions (zero copy-paste YAML)

When a repo has 3+ workflows (CI, nightly, release), extract repeated toolchain setup
into `.github/actions/<name>/action.yml`. Unlike reusable workflows, composite actions
run inline inside the caller's job with zero extra runner startup delay. Always specify
`shell: bash` on every `run:` step inside a composite action.

```yaml
# .github/actions/setup-python-uv/action.yml — Local Composite Action (DRY across workflows!)
name: "Setup Python + uv"
description: "Installs uv and syncs frozen lockfile"
runs:
  using: "composite"
  steps:
    - uses: astral-sh/setup-uv@d4b2f3b6ecc6e67c4457f6d3e41ec42d3d0fcb86 # SHA-pinned
    - shell: bash
      run: |
        set -euo pipefail
        uv sync --frozen --dev
```

**Call it by name:** `DRY Local Action` (`.github/actions/<name>/action.yml`) ·
`set -euo pipefail` (fail-fast bash) · `echo "k=v" >> "$GITHUB_OUTPUT"` (step outputs)
· `echo "..." >> "$GITHUB_STEP_SUMMARY"` (run summary UI)

→ **Glenn — the composite-action template is the smaller DRY step (§3.4's catch #2
answered):** one repo's repeated setup steps, no cross-repo machinery, no
`workflow_call` design decision. **Do NOT copy the uv example verbatim into the hub
or vault:** it runs `uv sync --frozen`, which assumes a `uv.lock` — neither the hub
nor the vault has one (Python book decision D10, pip → uv migration, still open;
both use `pip install -r requirements.txt` today). The *shape* (composite action +
`shell: bash` + `set -euo pipefail` + SHA-pinned setup step) is adoptable now; the
*uv half* waits on D10. The SHA in the example is verified real (§5.1). Note the
book's own consistency: this pack SHA-pins its example while Pack 2's starter tag-pins
— Pack 7 follows Pack 5, Pack 2 does not.

### 7.2 Step outputs ($GITHUB_OUTPUT) & rich summaries

The old `::set-output` command is deprecated and removed. Write key-value pairs to
`$GITHUB_OUTPUT` and Markdown tables/metrics to `$GITHUB_STEP_SUMMARY` so reviewers see
pass/fail tables directly on the workflow run page.

```yaml
# Passing outputs cleanly between steps & writing Markdown job summaries
- id: check
  shell: bash
  run: |
    set -euo pipefail
    COUNT=$(python3 -c 'import pathlib;
      print(len(list(pathlib.Path("tests").glob("test_*.py"))))')
    echo "test_files=$COUNT" >> "$GITHUB_OUTPUT"
    echo "### Verified $COUNT test suites" >> "$GITHUB_STEP_SUMMARY"
```

→ **Glenn — this is the mechanism behind two things his loops already do by hand:**
IndiOSINT already writes JUnit counts to `$GITHUB_STEP_SUMMARY` (§2.3), and the
"pytest N passed" lines in his chat reports are the human version of this step. The
pack's example counts test files with `pathlib` in one line — the same shape as a
"test count" step for any repo. `::set-output` is gone: if any old workflow still
uses it, the step silently does nothing — grep for `::set-output` before trusting an
old workflow's outputs (none found in the 5 Dec grep, but the grep covered
`github.event`, not `set-output` — queue it with the next Template 3 audit run).

### 7.3 Cross-OS runner gotchas & portable fixes

| Runner pitfall | Why it breaks in CI | Portable fix |
|---|---|---|
| gawk `strtonum()` | `ubuntu-latest` ships **mawk**, not gawk! | Write hex/math/ELF checks in python3 (preinstalled) |
| Unchecked pipes | `cmd \| tee log` hides cmd failure exit code | Put `set -euo pipefail` at top of every bash step |
| Windows paths | Backslashes break bash; pwsh is default | Set `shell: bash` or use python3 `pathlib` |
| macOS BSD sed | `sed -i 's/a/b/'` fails without backup arg | Use `python3 -c` instead of BSD/GNU sed |

**Always use Python instead of complex awk/sed one-liners in CI:** every
GitHub-hosted runner (Linux, macOS, Windows) ships Python 3. Writing JSON parsing,
hex alignment checks, or file edits in a 5-line Python block avoids GNU vs. BSD vs.
mawk dialect bugs completely.

→ **Glenn — this pack names the exact bug that broke another book's script:** the
Gradle book's Pack 6 16 KB CI script is BROKEN as written — `strtonum()` is a gawk
extension and `ubuntu-latest` ships mawk (Gradle notes §11.1). Pack 7 §3 is the fix
prescription for that script: rewrite the ELF-alignment check in python3. The
`set -euo pipefail` rule also covers the `cmd | tee log` trap — the vault's verifier
and TCS's smoke-test loops both pipe through `tee`-style capture in places; audit
those steps for a swallowed exit code when the Template 3 audit runs. The Windows
paths row is TCS's daily reality (`windows-2022`, pwsh default, backslashes) — the
book's fix (`shell: bash` or python3 `pathlib`) is already TCS practice in
`windows-build.yml` where it matters.

---

## Pack 8 — Rulesets, Merge Queues, CODEOWNERS & PR Hygiene (1 pp.) — NEW

### 8.1 Modern GitHub Rulesets (replacing legacy branch protection)

Enable a Repository Ruleset targeting the default branch (`main`) and release tags
(`v*`): block force-pushes and deletions, require status checks to pass before merge,
require branches to be up to date, and auto-delete head branches after merge.

```
1. Scoped Branch          2. Draft PR + CI              3. Hostile Audit           4. Squash Merge
   Cut fresh from main       Required status checks         Diff + CODEOWNERS           Linear main + delete
```

```bash
# Clean Draft PR lifecycle via gh CLI (ideal for Work Order / agent PRs)
gh pr create --draft --base main --title "feat(audio): add Oboe disconnect guard" --body-file pr.md
gh pr checks --watch                              # Wait until every required CI gate finishes
gh pr diff --name-only                            # Verify zero stray files before marking ready
gh pr ready && gh pr merge --squash --delete-branch
```

**Call it by name:** `Branch Guard` (GitHub Rulesets — block force-push) ·
`Auto-Reviewers` (`.github/CODEOWNERS`) · `Safe Wait` (`gh pr checks --watch`) ·
`Clean Revert` (Squash & Merge — 1 PR = 1 SHA)

→ **Glenn — READ THIS SECTION CAREFULLY: the pack is half right and half dangerous
for his loops:**
- **The lifecycle command VIOLATES Glenn's Rule 11.** `gh pr ready && gh pr merge
  --squash --delete-branch` chains the branch delete after the merge in the same
  command — the exact pattern that killed PR #23's head branch on 4 Dec (a failed
  draft-PR merge followed by the chained delete removed the branch and auto-closed
  the PR). The `&&` does not save it: if the merge *succeeds* but the local state is
  wrong (wrong branch, stale ref), the delete still fires without a human confirming
  the merge commit landed on main. Correct form, always: `gh pr ready` → verify the
  merge commit on main (`gh pr view --json state,mergedAt,mergeCommit`) → *then*
  `gh pr branch --delete` or `git push origin --delete <branch>` as a separate step.
  Do not paste the book's one-liner into any loop script.
- **The ruleset's "auto-delete head branches after merge" is a different mechanism
  from the CLI chain** — GitHub-side auto-delete only fires after a *successful*
  merge, so it cannot fire on a failed merge the way the CLI chain did. It is
  mechanically safe. But Glenn's rule is confirm-first, and auto-delete removes the
  branch before a human looks at main — acceptable only because the merge already
  succeeded. If adopted, adopt it knowing the distinction; the CLI chain stays
  forbidden either way.
- **"Require status checks to pass" needs Glenn's gloss:** it must mean green on the
  **PR head**, not green on main (his 4 Dec merge-loop rule: main CI is informational
  only). A ruleset requiring *main* green would stall every wave. And "require
  branches to be up to date" forces a rebase on every push during a wave — friction
  against 14–45 PR waves where heads go stale by the hour. If a ruleset is adopted,
  scope it to: block force-push + block deletion on `main`, require PR-head status
  checks, and *skip* "require branches to be up to date" (decision D3).
- **"Token Scope & Workflow File Protection" box — the book names the limit (§2,
  top of file):** "Standard fine-grained PATs without the workflows scope cannot push
  edits to `.github/workflows/*.yml`. That is a safety feature: have coding agents
  draft workflow patches for human review and local push." This is the first time
  any handbook in the set has stated Glenn's token constraint in its own pages.
- **Verified state (5 Dec):** LexiForge `main` is still **NOT branch-protected**
  (API-verified 404, re-checked 5 Dec) — every green checkmark in his loops is still
  process discipline, not enforcement (QA-M12). **No `CODEOWNERS` file exists in any
  repo** and no ruleset is configured anywhere. For a solo-author setup with agents
  as the only other committers, CODEOWNERS' value is the auto-reviewer + the "hostile
  audit" step in the pack's diagram — worth adopting in LexiForge/Tagger first, where
  the audit loops are heaviest.

### 8.2 Merge strategy & commit convention chooser

| Merge strategy | History shape | Best fit |
|---|---|---|
| Squash & Merge | 1 clean commit per PR on main | Default for 90% of repos; makes `git revert` & `bisect` effortless |
| Rebase & Merge | Linear history keeping individual commits | Cleanly curated multi-commit PRs |
| Merge Commit | Preserves branch topology with merge node | Long-lived release branches (noisy for small PRs) |

**Conventional Commits = Free Changelogs:** prefix PR titles with `feat:`, `fix:`,
`chore:`, `docs:`, or `refactor:` so git-cliff and GitHub Release Notes group breaking
changes, features, and bugfixes automatically.

→ **Glenn — the chooser ratifies his existing practice:** squash-merge is already
his loop's merge mode, and the pack's stated reason ("makes `git revert` & `bisect`
effortless") is exactly the §1.2/§4.2 payoff — one PR = one SHA = one revert, one
bisect step. Rebase & Merge is the shape LexiForge PRs #1–#7 actually used (true
merge commits, not squash merges — #1 carries 8 commits, revert needs `-m 1`), which
is why the G4-1 finding matters: the history already contains both shapes, so any
"revert PR #N" instruction must first check whether #N was squash or merge-commit.
Conventional Commits prefixes are already his loop's habit (`fix:`, `docs:`,
`chore:` across the wave merges) — the pack adds the *reason* (git-cliff + Release
Notes grouping), which is the mechanism behind `--generate-notes` in §3.2/§6.1.
**Merge queues** (in the pack's title) get no body text beyond the title — the pack
promises the topic and does not deliver it. A merge queue would serialise his wave
merges and kill the parallel-loop throughput; do not adopt on the title alone.

---

## Pack 9 — .gitattributes, Pre-Commit Hooks, Secret Purge & Debug (2 pp.) — NEW

### 9.1 Cross-OS line endings (.gitattributes)

Working across Windows and WSL without `.gitattributes` causes `\r\n` errors in Linux
bash scripts (`/bin/bash^M: bad interpreter`). Commit a `.gitattributes` enforcing
`eol=lf` for code/scripts and `eol=crlf` only for Windows `.bat` / `.ps1` files.

```gitattributes
# .gitattributes — Eliminate Windows CRLF vs Linux LF diff noise forever!
* text=auto eol=lf
*.bat text eol=crlf
*.ps1 text eol=crlf
*.png binary
*.pdf binary
*.gguf binary
```

**Call it by name:** `LF Enforcement` (`.gitattributes`, `* text=auto eol=lf`) ·
`History Scrub` (`git filter-repo --invert-paths`) · `Local Secret Gate`
(`gitleaks protect --staged`) · `CI Trace Logs` (`ACTIONS_STEP_DEBUG=true`)

→ **Glenn — adoption gap, ranked:** only **Pathfinder and IndiOSINT have a
`.gitattributes`** (verified 5 Dec); the other seven repos do not — including TCS,
which is the highest-value adoption (Windows/WSL, `.ps1` scripts, `package-windows.ps1`,
`Start_*.bat` launchers in the hub). The `*.gguf binary` line matters for LexiForge
(model files) and the `*.pdf binary` line for every repo carrying handbook PDFs under
`docs/handbooks/` — without it, a CRLF conversion on a PDF is a silent corruption
vector for the exact files his loops just placed. This file is **not** under
`.github/workflows/`, so it can be committed from this VM — unlike every workflow
adoption in this book.

### 9.2 Secret-leak emergency playbook (git filter-repo)

Deleting a secret in a follow-up commit leaves it visible forever in Git history.
Revoke the credential first, then rewrite history with `git filter-repo` and turn on
GitHub Secret Scanning + Push Protection so future leaks are blocked at `git push`.

```bash
# Emergency playbook if an API key or .keystore was accidentally committed:
# STEP 1: ROTATE / REVOKE THE LEAKED SECRET IMMEDIATELY (assume it was scraped in seconds!)
# STEP 2: Scrub the file from ALL Git history using git-filter-repo (replaces slow filter-branch)
git filter-repo --invert-paths --path secrets/release.keystore
git push --force --all && git push --force --tags
```

→ **Glenn — rotate first, scrub second, and note the blast radius:** the pack's
order is correct (revoke before rewrite — the secret is public the moment it is
pushed). The `git push --force --all && git push --force --tags` step rewrites
*every* branch and tag — on a repo with 14–45 open PR branches, that invalidates
every open PR head. This is a break-glass procedure, not a routine one: it needs
Glenn's explicit go-ahead, a maintenance window with no open wave, and a
notify-collaborators step (the pack's §9.3 says the same — "notify collaborators to
re-clone fresh"). `git filter-repo` replaces `filter-branch` (which the pack
correctly calls slow) — and `filter-repo` is **not** installed by default; it needs
`pip install git-filter-repo` before the emergency, not during it. No secret leak
has been recorded in any of his repos; this section is insurance, not a live item.

### 9.3 Repo hygiene & CI debugging toolkit

| Tool / setting | What it solves | Quick usage |
|---|---|---|
| gitleaks + pre-commit | Blocks API keys/tokens before `git commit` | `gitleaks protect --staged` |
| GitHub Push Protection | Server-side block on known secret formats | Enable in Repo Settings → Code Security |
| Release Assets vs LFS | Avoids Git LFS bandwidth quota traps | Attach large models/zips to GitHub Releases |
| ACTIONS_STEP_DEBUG | Verbose trace logs for failing Actions steps | Re-run failed job with "Enable debug logging" |

**Fast local CI debugging (`gh run watch`):** watch live CI steps from your terminal
with `gh run watch --exit-status`, or inspect only failing lines with
`gh run view <id> --log-failed` without clicking through browser tabs.
**Verify before force-pushing history:** after running `git filter-repo`, inspect
`git log --all --stat` locally and verify the scrubbed path is gone before
force-pushing — and notify collaborators to re-clone fresh.
**Never commit build outputs, models, or `.venv` folders:** keep binary artifacts
(`*.apk`, `*.gguf`, `build/`, `.venv/`, `node_modules/`) in `.gitignore`. Even a
single 200 MB commit permanently bloats every future git clone and slows down every
CI checkout.

→ **Glenn — three live touchpoints:** (1) **Release Assets vs LFS is already his
practice, correctly:** LexiForge's lexicon assets (137 MB slim / 322 MB full) are
attached to GitHub Releases, not LFS — the book's row ratifies that choice, and LFS
bandwidth quotas are the reason not to switch. (2) **The leak-scan gate is the
working model of the gitleaks row:** IndiOSINT runs the leak gate in CI
(`android.yml:38–49`, verified 4 Dec) plus a pre-commit hook
(`tools/leak_scan.py --staged`) — that is `gitleaks protect --staged` implemented
with his own scanner. The other eight repos have no equivalent gate; IndiOSINT's
`tools/leak_scan.py` + hook is the portable template. (3) **The 200 MB rule is a
live constraint for LexiForge:** the full lexicon DB is 322 MB — it must never be
committed to the repo (it ships as a release asset), and the `.gitignore` must keep
`etl/lexicon.db.gz` out. `gh run watch --exit-status` is the third member of the
`gh` debugging trio alongside `gh pr checks --watch` and `gh run view --log-failed`.

---

## Pack 10 — CI/CD Gallery, Superset Decoder & 10-Pack Master Index (3 pp.) — REVISED

### 10.1 Four production Git & GitHub Actions blueprints

| # | Blueprint | Stack (exact terms) |
|---|---|---|
| A | **Clean Daily & Multi-Agent Git Flow** | `git worktree` + Draft PR + Rulesets + Squash Merge + bisect. Use Packs: 1 (Rescue/gh) + 4 (Worktrees/Bisect) + 8 (Rulesets). |
| B | **Fast, Portable Cross-OS PR CI** | Concurrency Cancel + Composite Actions + Python Checks + Cache. Use Packs: 2 (Matrix/Cache) + 7 (Portability/Composite). |
| C | **Supply-Chain Hardened Pipelines** | 40-Char SHA Pins + `contents:read` + `persist-credentials:false` + zizmor. Use Packs: 3 (OIDC/Security) + 5 (SHA/zizmor) + 9 (Secret Gate). |
| D | **Automated Tag-Triggered Releases** | `v*` Tag → Pinned Runner → SHA256SUMS + Provenance + `gh release`. Use Packs: 3 (Reusable/Tags) + 6 (release.yml/Attestations). |

→ **Glenn — his loops ARE these boxes, with the 10-pack's new letters filled in:**
the reconciliation loops (LexiForge waves 1–2, Tagger safe batch #97–#101, vault
P01–P45) are **A** with a watcher bolted on (`gh pr checks` → green head →
MERGEABLE/CLEAN → squash-merge → prune branch, never chained delete) — and A now
names worktrees and Rulesets explicitly, which the 4-pack's version did not;
**B** is the shape his per-repo CI already has (lint + matrix test → gated package)
minus the `concurrency` block (§2.2) — and B now names composite actions and Python
portability checks (Pack 7); **C** is the hardening backlog (§3.3 + §5) with the OIDC
leg struck out as inert for him — and C now names `persist-credentials: false`,
zizmor, and the Pack 9 secret gate; **D** is the LexiForge `v0.2.0-alpha` / TCS
`v2.3.0` release shape (§3.1 + §6). When an agent proposes a new workflow, ask which
letter it is — if it is none of the four, it is probably scope creep.

### 10.2 "What Do I Call That?" — superset decoder matrix (20 rows)

**Verified superset:** all 13 original Pack 4 rows are preserved verbatim, plus 7 new
Packs 4–9 rows. (Checked row-by-row against the 4-pack notes §4.2 — this decoder, unlike
the Graphics 10-pack's, loses nothing.)

| When you want to… | Call it this (exact command / key) | Category | Pack |
|---|---|---|---|
| Recover a commit lost after a bad reset | `git reflog` | Git Rescue | 1 |
| Safely undo a commit already on main | `git revert <sha>` | Git Undo | 1 |
| Force-push a rebased branch safely | `git push --force-with-lease` | Git Push | 1 |
| Read ONLY the failing CI logs in terminal | `gh run view <id> --log-failed` | gh CLI | 1 |
| Cancel old PR CI runs on a new push | `concurrency: cancel-in-progress` | Actions | 2 |
| Add a manual "Run workflow" UI button | `on: workflow_dispatch` | Triggers | 2 |
| Skip builds when only docs/README changed | `on.push.paths: ['src/**']` | Triggers | 2 |
| Keep all OS matrix legs running on 1 failure | `strategy.fail-fast: false` | Matrix | 2 |
| Keep Actions artifact storage quota free | `retention-days: 7` | Artifacts | 2 |
| Trigger builds automatically on SemVer tag | `on: { push: { tags: ['v*'] } }` | Releases | 3 |
| Stop PR titles from injecting bash commands | Pass via `env:` + quote `"$VAR"` | Security | 3 |
| Deploy to AWS/GCP without static keys | OIDC (`permissions: id-token: write`) | Cloud Auth | 3 |
| Share a full multi-job pipeline across repos | Reusable Workflow (`workflow_call`) | DRY CI | 3 |
| Work on 2 branches in parallel without stash | `git worktree add ../dir -b <br>` | Worktrees | 4 |
| Auto-find the exact commit that broke tests | `git bisect run <test-cmd>` | Debugging | 4 |
| Block mutable Action tag-hijack attacks | Pin 40-char SHA + zizmor | Supply Chain | 5 |
| Attach cryptographic provenance to releases | `actions/attest-build-provenance` | Releases | 6 |
| Avoid Linux mawk / BSD sed CI failures | Use python3 + `set -euo pipefail` | Portability | 7 |
| Protect main & enforce linear PR merges | GitHub Rulesets + Squash Merge | Governance | 8 |
| Scrub a leaked key from full Git history | Rotate first → `git filter-repo` | Recovery | 9 |

→ **Glenn — the three rows he will actually use weekly:** `gh run view <id>
--log-failed` (every red head in every wave), `concurrency: cancel-in-progress`
(minutes + queue slots back, §2.2), and `on.push.paths: ['src/**']` (docs-only pushes
skipping builds, §2.3). The OIDC row is dead for his setup (§3.3). The
`strategy.fail-fast: false` row costs minutes on every failure — use it only where
the full diagnostic matrix is worth the spend, not as a default. The decoder's
`tags: ['v*']` is the loose form; Pack 3 §1–2 and Pack 6 §1 use tighter forms
(`['v*.*.*']` / `['v[0-9]+.[0-9]+.[0-9]+*']`) — use the tighter form so a stray `v2`
tag does not trigger a release build. New rows worth memorising: `git worktree add`
(parallel loop workspaces), `git bisect run` (the 16fc9ba case), and the Pack 7 row
(python3 + `set -euo pipefail` — the mawk fix in one line).

### 10.3 Copy-ready CI/CD & audit prompt-builder (2 templates — both rewritten)

- **TEMPLATE 1 — Hardened SHA-Pinned CI + Tag-Triggered release.yml (Packs 2, 5, 6,
  7):** "Write a hardened GitHub Actions CI + release.yml pair for this repo: pin
  every Action to an immutable 40-char commit SHA with trailing version comment, set
  top-level `permissions: contents: read`, use `persist-credentials: false`,
  concurrency cancel-in-progress on PRs, `set -euo pipefail` in bash steps, portable
  python3 checks (zero gawk strtonum), SHA256SUMS.txt, and
  `actions/attest-build-provenance` on SemVer `v*` tags."
  → **Glenn, edit before pasting:** this template supersedes the 4-pack's Template 1
  (which was tag-pinned and had no SHA/provenance language). Add "merge only after CI
  green on the PR head AND MERGEABLE/CLEAN; draft PRs must be marked ready for review
  before API merge; never chain a branch delete after a merge" or the agent will
  write a workflow that assumes the handbook's thinner merge story (and Pack 8's
  one-liner violates the last clause — §8.1). Add "one OS per workflow unless the OS
  genuinely matters — 2,000 min/month cap". And remember the output files are
  **BLOCKED here by token scope** — the agent can draft them, Glenn applies them.
- **TEMPLATE 2 — Hostile Read-Only GitHub Actions & Repo Hygiene Audit (Packs 1–9):**
  "Audit all `.github/workflows/*.yml` files and repo Git hygiene against Packs 1–9:
  flag mutable `@v4` action tags, `pull_request_target` pwn-request risks, unquoted
  `${{ ... }}` shell injections, missing concurrency cancellation, floating
  `windows-latest` runners where VS 2022 is required, missing `.gitattributes`
  `eol=lf`, and any `continue-on-error: true` / `|| true` masks."
  → **Glenn — this template supersedes the 4-pack's Template 3 (which was
  supply-chain-only) and it can be RUN from here today (read-only):** the 5 Dec
  audit against current heads returns: mutable `@v4` tags — **flagged everywhere
  except Atlas** (SHA-pinned); `pull_request_target` — **clean** (none anywhere);
  unquoted `${{ }}` in `run:` — **clean** (IndiOSINT binds via `env:`, Pathfinder
  uses `if:` only); missing concurrency — **flagged** (Pathfinder `ci.yml`,
  LexiForge `ci.yml`, TCS workflows, vault, Vision, IndiOSINT); floating
  `windows-latest` where VS 2022 is required — **flagged** (any workflow still on
  `windows-latest` for a CMake/MSVC build; TCS pins `windows-2022` correctly);
  missing `.gitattributes eol=lf` — **flagged** (7 of 9 repos); `continue-on-error:
  true` — **two hits, both benign** (IndiOSINT `android.yml:82, 91`, both on
  `upload-artifact` steps where a failed upload must not fail the run —
  `retention-days: 3` test reports + debug APK); `|| true` — **benign** (Atlas report
  `cp` copies, TacPlanShooter process-cleanup `kill`/`wait`). The template's
  headline items are already clean; what remains is the missing-pieces list, not a
  vulnerability list.

### 10.4 Top 8 Golden Rules (handbook's own summary — unchanged from the 4-pack)

1. Protect main: require green PR checks; use `git revert`, never force-push main.
2. Cancel stale runs: always set `concurrency: cancel-in-progress: true` on PRs.
3. Least-privilege token: default every workflow to `permissions: { contents: read }`.
4. Zero script injection: pass PR titles/branches via `env:`, never raw `${{ }}` in bash.
5. Cache everything: enable built-in pip / pnpm / gradle caches to cut run times 60%.
6. Cap artifact retention: set `retention-days: 7` so CI storage stays clean and free.
7. Pin actions & use OIDC: lock third-party Actions to full SHAs and skip static cloud keys.
8. Verify releases: ship tag-built binaries alongside `SHA256SUMS.txt` every time.

→ **Glenn — the Golden Rules, corrected for his setup (unchanged from the 4-pack
correction — the 10-pack did not fix any of these):** Rule 1's "green PR checks"
means **green on the PR head** (his gate), not green on main (informational only, 4 Dec
call). Rule 2 is the top adoption (§2.2). Rule 5's "60%" vs §2.4's "50–80%" is the
same approximate claim twice. Rule 7's OIDC half is inert (§3.3) and its SHA-pinning
half needs a Glenn decision on maintenance (§3.3 / D1). Rule 8 is already his manual
practice (§3.1) — the rule asks for it to be automated (Pack 6 is now the automation
spec). Missing from the list entirely, and load-bearing for him — **Glenn's Rules
9–12, append when quoting this list to an agent:**
- **Rule 9 — Token scope:** this VM's token cannot touch `.github/workflows/*`;
  workflow edits are draft-from-here, Glenn applies via browser or a workflow-scope
  token. (Pack 8 §2 now states this in the book itself — the only one of the four
  the 10-pack absorbed.)
- **Rule 10 — Draft PRs:** draft PRs must be marked ready for review before they can
  be merged via the API.
- **Rule 11 — Never chain branch delete after merge:** confirm the merge commit landed
  on main first, then delete the branch as a separate step. (Pack 8 §1's one-liner
  violates this — §8.1.)
- **Rule 12 — Minutes cap:** 2,000 min/month governs matrix size, `fail-fast`, and
  every new workflow leg. (Still absent from the book entirely.)

---

## Glenn's cross-cutting notes (not in the handbook — his setup, applied)

- **What this handbook does NOT cover — and what it gets wrong about his setup.**
  No mention of the **2,000 min/month cap** (reset Dec 1, 2026) anywhere — the
  handbook's matrix and `fail-fast: false` advice is written as if minutes were free.
  No mention of **queued runs / 20+ min waits** — `cancel-in-progress` is presented as
  hygiene, not as the queue relief it actually is for him. No mention of **draft PRs**
  (Packs 1–3), **`MERGEABLE`/`CLEAN`**, or the **never-chain-branch-delete** rule —
  and Pack 8's lifecycle one-liner *violates* the last one. No mention of **token
  scope** in Packs 1–3 or 5–7 — Pack 8 §2 finally states it, but Templates 1–2 still
  assume the author can write `.github/workflows/*`, which this VM cannot. Correct
  all four before handing any template to an agent.
- **Minutes budget, the numbers that bind:** 2,000 min/month, reset Dec 1, 2026.
  Handbook levers that save minutes, in order of value: `paths:` filters skipping
  docs-only builds (§2.3 — his repos push docs constantly); `concurrency:
  cancel-in-progress` killing stale runs (§2.2 — rebased heads re-run CI repeatedly);
  built-in caches (§2.4 — already live for Gradle in Pathfinder, adopt for pip/pnpm
  elsewhere); `retention-days: 7` (§2.4 — storage, not minutes, but the same "stop
  paying for what you don't keep" logic). Handbook levers that *spend* minutes:
  multi-OS matrices and `fail-fast: false` — use sparingly, deliberately.
- **Verified workflow state (local clones + live API, 5 Dec 2026):**

  | Repo | Workflows | `permissions:` | `concurrency` | `paths:` | Pins | Other |
  |---|---|---|---|---|---|---|
  | LexiForge | `ci.yml` | `contents: read` (NEW since 4 Dec) | — | — | tags | only `testDebugUnitTest`; `pull_request: branches: [main]` (M7-shaped gap); main NOT branch-protected (404, re-checked) |
  | Tagger | `android-native.yml`, `dart.yml` | both `contents: read` | android-native only | android-native only (`android/**`, `lib/**`) | tags | both `pull_request: branches: [main]` — M7 patch removes it (unpushed, token scope) |
  | Pathfinder | `ci.yml`, `chain-eval.yaml` | — | — | — | tags | `cache: 'gradle'`; `needs: spoke-test`; has `.gitattributes` |
  | TCS | `windows-build.yml`, `cross-platform-build.yml` | — | — | — | tags | `retention-days: 14`; pins `windows-2022` |
  | Vault | `generate-assets.yml` | — | — | yes | tags | release-workflow draft exists at `~/workspace/your_files/godot4-asset-vault-release-workflow.yml` |
  | IndiOSINT | `android.yml` | — | — | — | tags | leak gates in CI (`:38–49`) + `env:`-bound bases; `retention-days: 3`; `if: always()` summary; has `.gitattributes` |
  | Vision | `python-app.yml` | — | — | — | tags | — |
  | Recovery | `cmake-multi-platform.yml`, `prune-merged-pr-branches.yml` | prune wf: `contents: write` + `pull-requests: read` | cmake-multi only | prune wf only (self-path) | tags | prune wf = server-side guarded auto-delete of verified merged heads (matching merged PR, unchanged head SHA, no open PR) |
  | Atlas | `atlas-ci-safe.yml` | — | — | — | **full 40-char SHAs (only repo)** | no Dependabot anywhere to maintain the pins |

  No `release.yml` in any repo. No `dependabot.yml` in any repo. No `CODEOWNERS` in
  any repo. No `pull_request_target` in any repo. `.gitattributes` only in Pathfinder
  + IndiOSINT. No raw `${{ github.event.* }}` in any `run:` block.
- **Reconciliation loops vs the handbook's PR loop:** the handbook's Pack 1 loop is
  one branch → one PR → green → squash-merge. Glenn's loops are that, run 14–45 times
  per wave with a chain watcher, merging only on PR-head green + MERGEABLE/CLEAN, with
  draft-first PRs and separate prune-after-confirm steps. The handbook gives the loop
  its vocabulary (`gh pr checks --watch`, `gh run view --log-failed`, `--force-with-lease`,
  squash-merge); it does not give the loop its *rules*. Keep both: handbook vocabulary,
  Glenn's rules. Pack 4 adds worktrees + `bisect run` + `rebase --onto` to the
  vocabulary, and Pack 8 adds the draft-PR lifecycle (minus its chained-delete flaw).
- **Releases:** handbook's tag → build → SHA256SUMS → `gh release create
  --generate-notes` is the automation target for what he already does by hand
  (LexiForge `v0.2.0-alpha` + SHA `dc84583e…`; TCS `v2.3.0`). Pack 6 is now the full
  automation spec (pinned runners, provenance, `--draft` first, `--verify-tag`). The
  one gap to close is the pre-publish smoke check as a workflow step (§4.3, Template
  2 in the 4-pack numbering — now Pack 10 Template 1) plus the signing decision
  (Windows D1 / Gradle D6, still open).
- **Contradiction check vs the Docker notes:** no direct conflicts — the two handbooks
  cover disjoint territory by design (see overlap boundary, top of file). The one
  shared claim to keep straight: both handbooks' "cache everything" advice is the same
  discipline applied twice (Docker layer cache vs Actions setup cache), and both
  capstones claim large savings with round numbers (Docker: WSL2 "5–10×"/"10×"; Actions:
  cache "50–80%"/"60%") — treat all of them as directional, not benchmarks.
- **Contradiction check vs known Glenn facts:** none beyond the flagged items. The
  handbook's `git tag v2.3.0` example coincidentally matches TCS's actual `v2.3.0`
  release, and its `feat/voice-orb` example branch matches LexiForge's Voice Orb
  feature — both coincidences, not errors. The handbook's claim that default artifact
  retention is 90 days matches GitHub's documented default. Its `schedule: cron` UTC
  note is correct. Its `secrets.GITHUB_TOKEN` usage is correct. The three SHAs it
  prints in Packs 5–7 are all verified real commits (§5.1) — the first book in the
  set whose printed SHAs check out.
- **Numbers to keep straight:** 2,000 min/month cap (reset Dec 1, 2026); queued runs
  20+ min when backed up; `retention-days: 7` (handbook default) vs 14 (TCS, in range)
  vs 3 (IndiOSINT uploads) vs 90 (GitHub default, what Pathfinder currently pays);
  cache savings "50–80%" / "60%" (same claim, two numbers); SHA pinning = full
  40-char commit hash; tag trigger `['v*.*.*']` (tight) vs `['v*']` (loose, decoder
  row — use tight) vs Pack 6 `['v[0-9]+.[0-9]+.[0-9]+*']` (tightest, use this);
  `python-version: "3.12"` (handbook pin, undated) vs hub's `python:3.14-slim`.
- **What stays inert:** OIDC cloud deploys (no cloud anywhere in his stack); protected
  environments (no deploy jobs); GPU/matrix-OS legs beyond what the repo actually
  needs (minutes); merge queues (pack title only, no body — would serialise wave
  merges). What to adopt first (all need Glenn's browser/token for the file edit, all
  can be drafted from here): `concurrency: cancel-in-progress` +
  `permissions: { contents: read }` on every pure-CI workflow; `paths:` filters for
  docs-only pushes; `retention-days: 7` wherever missing; Template 2 audit (read-only
  from here) for script injection + SHA pinning. What can be committed from here
  today (not under `.github/workflows/`): `.gitattributes` in the 7 repos missing one;
  `dependabot.yml` is under `.github/` but NOT under `.github/workflows/` — verify
  the token can touch it before assuming (the 30 Nov 404 was scoped to workflow
  entries; `dependabot.yml` was never tested).

## Decisions for Glenn (not decided)

- **D1 — SHA pinning + Dependabot:** pin all third-party actions to 40-char SHAs
  (Atlas already done; 8 repos tag-pinned) and add `dependabot.yml` (weekly,
  github-actions ecosystem) — or stay on major-version tags. Cost of SHAs: every
  bump is a workflow-file edit through Glenn's browser/token, since this VM cannot
  touch `.github/workflows/*` and no Dependabot exists anywhere to automate it.
- **D2 — release.yml adoption:** which repo first (TCS — Windows pin + signing +
  v2.3.0 shape; LexiForge — mapping.txt archive + lexicon asset; vault — draft
  already written at `~/workspace/your_files/godot4-asset-vault-release-workflow.yml`,
  diff Pack 6 against it before applying). Signing route still open (Windows D1 /
  Gradle D6: Azure Trusted Signing vs SignPath vs staying unsigned).
- **D3 — Rulesets on main:** scope to block force-push + block deletion + require
  PR-head status checks; explicitly skip "require branches to be up to date" (wave
  friction) and do NOT require main green (merge-loop rule). LexiForge first — main
  is unprotected (404, re-checked 5 Dec).
- **D4 — M7 patch + LexiForge twin:** apply the Tagger M7 patch (remove
  `pull_request: branches: [main]` from both workflows so non-main-base PRs get CI)
  and make the same one-line fix in LexiForge `ci.yml`, which has the identical
  restriction. Both are Glenn-applies (token scope).
- **D5 — .gitattributes adoption order:** TCS first (Windows/WSL, `.ps1`), then the
  other six repos missing one. Committable from this VM (not a workflow file).
- **D6 — Composite actions vs reusable workflows:** composite first (one repo's
  repeated setup, Pack 7 §1) or reusable `workflow_call` (cross-repo, needs an
  owning repo)? The uv half of Pack 7's example waits on Python D10 (pip → uv).
- **D7 — Mapping.txt archive in release:** LexiForge K2 — CI builds the minified
  release and archives `mapping.txt` privately as a Pack 6 release layer.

---

## Box-set index (Packs 1–10)

Pack 1: Git Mastery, Rescue & gh CLI · Pack 2: GitHub Actions Core, Matrix & Caching ·
Pack 3: Security, OIDC & Releases · Pack 4: Worktrees, Bisect & Clean Rebase ·
Pack 5: Supply-Chain & 40-Char SHA Pinning · Pack 6: Release Engineering & Attestations ·
Pack 7: Portability & Composite Actions · Pack 8: Rulesets, CODEOWNERS & PR Hygiene ·
Pack 9: .gitattributes, Hooks & Secret Purge · Pack 10: Gallery, Superset Decoder &
Master Index (this capstone).
