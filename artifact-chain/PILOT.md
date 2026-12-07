# Council chain pilot — Vision-Engine

Plain-words version of the loop. The full rules live in the canonical
design (`~/workspace/sovereign-council/COUNCIL.md`, v0.1.0); the
pilot decisions live in `decisions/DECISIONS.md` (D-0001–D-0006); the
RSI spec is `RSI.md`. This file is the one to read first.

## The loop

1. **Tinsel builds.** On Glenn's laptop, OpenCode (Tinsel) works a task
   on a branch and pushes the branch to GitHub. It never merges, never
   touches `main`, never touches `council-chain-pilot` except through
   a PR Glenn merges.
2. **Muse reviews.** Phoenix (Muse, from here) reviews the diff
   against the spec and `artifact-chain/review/REVIEW.md`, and writes
   its findings as a dated file in `artifact-chain/review/findings/`
   — never by editing the code under review. The reviewer pass is a
   different session from the builder; a builder reviewing its own
   work is not a review.
3. **The laptop watcher notices.** `tools/chain-watcher.ps1`, running
   on Glenn's laptop, sees the new findings file and prints the exact
   `opencode` command to run.
4. **Glenn hands the findings to Tinsel.** One command; Tinsel reads
   the findings, fixes them in the same PR branch, runs the checks,
   and pushes again. Back to step 2.
5. **Glenn merges.** When the findings are closed and the gates are
   green, Muse presents the PR and Glenn — the only merge authority —
   merges it. No agent merges, ever. Nothing merges to `main` until
   the go/no-go (step 4 below).

## Why the repo is the wire

Muse and OpenCode do not share memory, a chat, or a private channel.
The only thing both can read and write is this repo: chain artifacts,
the decision log, branches, and PRs. That is deliberate — everything
either agent does is visible in git, and either side can pick the loop
up from the recorded state if the other goes quiet.

## What is installed (pilot)

- `artifact-chain/` — the chain scaffold: `CHAIN.md` (with status
  board), `PILOT.md` (this file), `RSI.md`, `CLAUDE.md`, `README.md`,
  `intent/`, `spec/`, `plan/`, `review/` (guide + findings),
  `decisions/` (log, seeded with D-0001–D-0006), `templates/`,
  `skills/` (grilling, spec-generation, plan-generation, review,
  decision-capture), `hooks/` (proposed hooks, inert),
  `evals/` (consistency check + fixtures + RSI metrics),
  `examples/hello-version/` (worked example chain).
- `tools/chain-mcp/server.py` — the `sovereign-chain` MCP server,
  byte-identical to the council reference (SHA-256
  `a17657577e1cc216776ed4b0a352157dd02e8110bf0582133fc2e56d8f309fc8`).
  Six tools: `chain_status`, `chain_read`, `chain_append_decision`,
  `chain_check`, `chain_propose`, `chain_review_submit`. See
  `tools/chain-mcp/SPEC.md`. Vendored — do not add a Genesis header
  (see `decisions/DECISIONS.md` D-0005).
- `.opencode.json` — registers `sovereign-chain` for OpenCode (V2
  `mcp.servers` shape, `python3 tools/chain-mcp/server.py`). Verify
  with `opencode mcp list`. Note: on Glenn's Windows laptop, if
  `python3` is not on PATH, change that one word to `python`.
- `.opencode/agents/council-reviewer.md` — the reviewer pass, as an
  OpenCode subagent. `.opencode/commands/chain-check.md` — a
  `/chain-check` command. `.opencode/skills/` — copies of the chain
  skills for Tinsel.
- `tools/chain-watcher.ps1` — laptop-side watcher (script only; run
  it on Glenn's laptop, never from here).

## What was deliberately NOT installed

- The overlay's blank code skeletons (`skeletons/`) — the repo already
  has its own Dart/Kotlin/Python structure.
- The overlay's cold-start triple (`RULES.md`, `SESSION_HANDOFF.md`,
  `CLAUDE.md` templates) — the repo already has `AGENTS.md`,
  `RULES.md`, and `SESSION_HANDOFF.md`; the overlay versions are blank
  templates with placeholders. (The chain's own `CLAUDE.md` in
  `artifact-chain/` IS installed — filled in for Vision-Engine.)
- The CI workflow (`.github/workflows/chain-eval.yaml`) — the token on
  this VM lacks `workflow` scope, so the push would be rejected. This
  is Glenn's browser step (see below).
- `.mcp.json`, `.claude/`, `codex.toml.snippet` — no Claude Code /
  Codex partner in this pilot (partners are Tinsel/OpenCode and Muse).
- `.claude-plugin/` — the Claude Code plugin form of the scaffold;
  inert for this pilot's partners, not installed.
- A repo-root `COUNCIL.md` — the canonical design lives at
  `~/workspace/sovereign-council/COUNCIL.md`; duplicating it here
  would fork it. Roles and triggers are in this file and in
  `CHAIN.md`.

## Triggers — the honest limit

AIs cannot wake each other unaided. This pilot has two triggers and
one fallback:

- **GitHub event (primary).** A push, PR open/synchronize, or review
  comment fires a webhook or scheduled workflow that wakes an agent
  with the event payload. Not wired yet — that is pilot step 3, and
  it needs Glenn's browser/GitHub settings step (it changes repo
  settings).
- **Laptop watcher (OpenCode side).** `tools/chain-watcher.ps1`
  watches `artifact-chain/review/findings/` and tells Glenn what to
  run. It does not start OpenCode by itself.
- **Human handoff (always works).** Glenn pastes or names the next
  step in chat. The loop must never require anything else to make
  progress.

**No VM-cron trigger.** The VM coordinator route is stopped, so no
scheduled poll wakes a reviewer from here. This is recorded plainly,
not worked around: the loop runs on GitHub events + the laptop
watcher + human handoff.

There is no webhook trigger yet — that is pilot step 3. There is no
private channel between the AIs, and inventing one would hide the
audit trail.

## Pilot steps

1. **Overlay install (adapted).** Done by this branch: scaffold,
   server, OpenCode wiring, watcher script. Verify: `chain_check`
   passes on the example chain, the MCP smoke test passes, the
   watcher script parses. Verification note: the MCP smoke test
   (`tools/chain-mcp/tests/smoke_test.py`) expects a FRESH decision
   log and reports 2 failures on this seeded one — it expects
   `chain_append_decision` to assign D-0001 first, but this log is
   seeded D-0001–D-0006, so the server correctly assigns D-0007
   next. That is the server behaving correctly on a seeded log, not
   a defect; the other 26 checks pass.
2. **Two-agent dry run (Tinsel's first turn).** Defined below.
3. **Webhook trigger.** One GitHub event (PR opened targeting
   `council-chain-pilot`) wakes the reviewer pass. Record whether the
   trigger fired, what the agent did, and where it stopped. Needs
   Glenn's browser/GitHub settings step.
4. **Go/no-go.** Glenn decides whether the loop graduates to `main`.
   The pilot's decision log is the evidence. If any step needed
   silent human repair, that is a finding against the loop, fixed
   before graduation — not worked around.

## Two-agent dry run (step 2 — Tinsel, pick this up cold)

**The change (trivial, docs-only):** record the pilot's first
status-board entry in `artifact-chain/CHAIN.md` — one dated entry
under the Status board reading, in substance: "Turn 1 — dry run,
<date>: loop exercised end-to-end (intent → spec → plan → build →
review → present); baseline batch 1 still 0 of 3."

**How Tinsel runs it:**

1. From a fresh worktree off `council-chain-pilot` (never pull into
   the diverged laptop `main` at `59b21eec`): branch
   `dry-run/chain-status-first-entry`.
2. Originate the intent as Drafter: `artifact-chain/intent/
   chain-status-first-entry.md` (copy
   `artifact-chain/templates/intent-template.md`). One problem: the
   status board has no dated entry yet. One outcome: the entry
   exists. No code, no device leg, no open questions.
3. Draft the spec: `artifact-chain/spec/chain-status-first-entry.md`
   (one requirement: R1 — the entry is present, dated, and names the
   dry run; R2 — no other file changes). Glenn accepts the intent
   and approves the spec — acceptance authorizes the spec stage only,
   approval authorizes implementation task by task.
4. Draft the plan: `artifact-chain/plan/chain-status-first-entry.md`
   (one task: T1 — edit the Status board in `CHAIN.md`; proof: R1,
   `check-chain.sh` exit 0, manifest `--check` exit 0).
5. Build: make the one edit, run `bash
   artifact-chain/evals/check-chain.sh artifact-chain` (expect OK,
   exit 0), regenerate the manifest from the clean worktree
   (`python tools/make_reference_manifest.py` — Windows laptop:
   `C:\venv-hub\venv\Scripts\python.exe
   tools\make_reference_manifest.py`), verify `python
   tools/make_reference_manifest.py --check` and `python
   tools/verify_reference.py` exit 0, run `python -m pytest tests/
   -q` (expect 48 passed). Commit by explicit paths. Push the
   branch. Open a PR targeting `council-chain-pilot` (NOT `main`).
   Do not merge.
6. Muse reviews from here: reads the diff against the spec and
   `review/REVIEW.md`, writes findings to
   `artifact-chain/review/findings/<date>-phoenix.md` (or records
   zero findings). The watcher prints the handoff command; Glenn
   hands the findings to Tinsel; Tinsel fixes in the same PR branch
   and pushes again. Repeat until findings are closed.
7. Muse presents the PR (what changed, what was verified and how,
   what is still unproven, what needs Glenn). Glenn merges into
   `council-chain-pilot`.

**Success for the dry run:** the loop completes end to end with no
unsigned contributions, no gate bypassed, no message sent on Glenn's
behalf, and the presentation step delivered before any merge was
requested. That is turn 1 of the two full turns the pilot's bar
requires. The dry run is NOT baseline data (it is the loop proving
itself, not a measured PR under RSI) unless Glenn says otherwise —
record the call in the decision log when it happens.

## Pilot success criteria

Two full turns completed with no unsigned contributions, no gate
bypassed, no message sent on Glenn's behalf, and the presentation step
delivered before any merge was requested. The decision log is the
evidence.

## Pathfinder status (for the record)

The Pathfinder God pilot's two-full-turns bar has NOT cleared
(branch head `1994212`, "Merge pull request #53", 19 Nov 2026;
baseline batch 1 open, 0 of 3). The Vision pilot proceeds in
PARALLEL per Glenn's 7 Dec 2026 decision — that is a timing decision,
not a claim that the Pathfinder bar is cleared. If the Pathfinder
pilot later finds a chain defect, the Vision pilot takes the fix as a
chain change through the RSI gate, not as a silent edit.
