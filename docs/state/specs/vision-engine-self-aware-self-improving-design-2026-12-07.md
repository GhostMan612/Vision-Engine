# Vision-Engine: self-aware, self-healing, self-teaching, self-building, self-improving

**Proposal, not an implementation — Glenn decides.** Written 2026-12-07.
Research: `~/workspace/goals/council-chain-pilot-in-pathfinder-god/GOAL.md`,
`~/workspace/goals/ai-collaborative-council-and-overlay/GOAL.md`,
`~/workspace/sovereign-council/COUNCIL.md` (v0.1.0),
`~/workspace/pathfinder-god/artifact-chain/RSI.md`,
`~/workspace/council-overlay/` (the overlay package),
`~/workspace/pathfinder-god/AGENTS.md`.

## The question, answered short

Glenn asked: the artifact chains — or the other chain that lives in Pathfinder God,
the Council Chain, what is that? Is it usable anywhere else?

- The **artifact chain** is the discipline this repo already runs on: every change
  carries Intent → Evidence → Work Order → Verification, verifiable from the chain
  alone. It is portable everywhere — it is templates + discipline, no code.
- The **Council Chain** is the multi-agent loop that runs *on top of* the artifact
  chain: one agent builds, a different agent reviews, the repo itself carries the
  messages between them, Glenn alone merges. It was designed as an overlay for any
  repo, so yes, it is usable elsewhere — including here.
- **Verdict for Vision: portable with adaptation, AFTER the Pathfinder pilot clears
  its bar. Do not port it now.** The pilot has not cleared its two-full-turns bar
  (baseline 0 of 3), so porting today copies an unproven chain. The artifact-chain
  half is already here; the Council loop half waits for the pilot to prove itself.

---

## 1. The artifact chain — what it is, and how it works in this repo

The chain is the scaffold in `COUNCIL.md`: **intent → spec → plan → diff → PR →
incident record**. Each step cites the governing artifact and the evidence; the
next agent can re-verify every claim from the chain alone, without trusting the
previous agent's word.

In Vision's practice the chain shows up as the four-part section in every PR body:

- **Intent** — what the change is and why. One paragraph, Glenn's words where possible.
- **Evidence** — verified live facts, not assertions: byte sizes, SHA-256 hashes,
  `pdfinfo` Title/Author/pages, grep hits with file:line, live `gh pr view` state.
  A claim with no evidence is not counted toward any gate.
- **Work Order** — the exact steps taken, in order, so the next agent can repeat or
  audit them.
- **Verification** — the commands run and their results: `manifest --check` exit 0,
  `verify_reference` exit 0, `pytest` 48 passed, diff read back, no empty blob.

Today's five handbook PRs (#41–#45) all used exactly this shape, and it is what
caught the two corrections in this run: the Compose triple-copy (three filenames,
one SHA-256 — exactly one canonical file by content) and the Git source-file swap
(the brief named the 4-pack; the notes cited the 10-pack; the chain's Evidence
step forced the check before anything was placed).

The repo already has chain machinery that is not a PR body:

- **The reference manifest gate** (`tools/make_reference_manifest.py`,
  `tools/verify_reference.py`, `tests/test_reference_gate.py`) is a chain check:
  it proves the tree matches the recorded manifest, and CI fails loudly on drift.
  PRs #41–#45 went MERGEABLE/CLEAN because the manifest was regenerated from the
  clean worktree; PRs #35–#39 stay UNSTABLE until theirs is. That is the gate
  doing its job.
- **The README index** is chain state too: PR #25's merge silently dropped the
  index + 4 entries, and the chain audit caught it — #31/#34 restored it. That is
  the closest thing this repo has to a self-healing event so far (see §4).

What the chain does NOT do: it does not merge, it does not decide, it does not
heal silently. A red gate blocks; a finding is fixed in the same PR or recorded
as deferred with a reason. Deleting a finding file is a P0 in the Council design.

---

## 2. The Council Chain — what lives in Pathfinder God

The Council Chain is the loop that runs *between* AIs on top of the artifact
chain (`~/workspace/sovereign-council/COUNCIL.md`, v0.1.0). Nothing in it changes
the chain's gates; it assigns the passes to different agents and states what
each pass may do alone. The only shared state is the repo: chain artifacts,
decision log, branches, PRs. That is deliberate — shared files are the one
medium every partner already reads and writes, on any device, offline included.

### The partners and roles

Four roles. A role is a pass with a job and a signature, not a person or a fixed
model. The same model may fill different roles on different passes, but never
two roles on the same pass.

- **Drafter.** Writes the next artifact: intent from an idea, spec from an
  accepted intent, plan from an approved spec. Works only from the governing
  artifact and cited evidence. Signs every file it writes.
- **Reviewer.** Checks a finished artifact or diff against the governing artifact
  and `review/REVIEW.md`. Writes findings only — dated files under
  `review/findings/`. Never edits the artifact under review, never edits
  `REVIEW.md` itself, never approves its own review.
- **Builder.** Implements an approved plan, task by task, fixing reviewer findings
  in the same PR. Owns the diff and its tests.
- **Gatekeeper.** Runs the machine gates and assembles the presentation. Usually
  the agent closest to Glenn. Never approves its own build.

**The reviewer pass must differ from the builder pass.** Different agent session,
different model, or different harness — at minimum a fresh context that has read
the spec and the diff but did not write the diff. A builder reviewing its own
work is not a review; it is a re-read.

### Turn order (one change, one chain, in order)

1. **Originate.** Any partner (or Glenn) opens an intent. Status DRAFT. Glenn
   accepts it, or the drafter records why it is deferred. Acceptance is a human act.
2. **Draft spec.** Drafter writes `spec/<slug>.md` (DRAFT). Reviewer checks it
   against the intent. Findings go to `review/findings/`. Builder fixes.
3. **Approve spec.** Glenn approves. Approval authorizes implementation task by
   task; the plan draft alone authorizes nothing.
4. **Draft plan.** Drafter writes `plan/<slug>.md` (DRAFT). Reviewer checks
   traceability and proof per task.
5. **Build.** Builder implements on a branch, in a PR, fixing findings in the
   same PR. Machine gates run: `chain_check` and the CI evals.
6. **Review the diff.** Reviewer pass (different from builder) checks the diff
   against the spec, the safety paths, the native boundary, failure behavior,
   and docs. P0 findings block. P1 findings block unless Glenn defers one with
   a recorded reason. P2 findings are fixed or filed as a dated note.
7. **Present.** Gatekeeper assembles the PR plus a chat summary: what changed,
   what was verified and how, what is still unproven, what needs Glenn. Glenn is
   the merge gate. Nothing merges on a green check alone.
8. **Maintain.** A field report or anomaly opens a new intent. The loop restarts;
   the old chain stays readable in version history.

### Triggers — the honest limit

AIs cannot wake each other unaided. Every autonomous step needs a trigger, and
the trigger must be built, not assumed:

- **GitHub event (primary).** A push, PR open/synchronize, or review comment
  fires a webhook or scheduled workflow that wakes an agent with the event
  payload. The woken agent takes exactly the next turn the loop allows, then stops.
- **Scheduled poll (fallback).** A cron wakes an agent on a schedule to check for
  unreviewed artifacts, open findings, or stale gates. Polling spends attention
  whether or not anything changed; keep the interval coarse and the check cheap.
- **Human handoff (always available).** Glenn pastes, forwards, or names the next
  step in chat. This is the trigger that always works, including on mobile, and
  the loop must never require anything else to make progress.

What is NOT a trigger: one AI sending another AI a message in some private
channel. No such channel exists in this build, and inventing one would hide the
audit trail. Everything a partner does must be visible in the repo or in Glenn's
chat.

### Signing, gates, bounded autonomy

Every contribution carries three facts, in the artifact and in the decision log:
**Author** (agent or human), **Model** (as reported by the harness; `unknown` is
honest, inventing one is a finding), **Timestamp** (UTC, ISO 8601). A contribution
without a signature is unsigned evidence: readable, but not counted toward any gate.

Gate rules: `chain_check` green is required before a plan is built and before a
PR merges. A red gate blocks; it is never waved through by the agent that produced
the red state. All review findings are closed or explicitly deferred by Glenn with
a reason. Glenn approves the merge. No agent merges, pushes to `main`,
force-pushes, or approves its own PR.

AIs may do alone: draft intents, specs, and plans; run checks; write findings;
open draft PRs on branches; push branch commits the PR needs; fix reviewer
findings in the same PR; record decisions the evidence compels, signed.

AIs must not do without Glenn's explicit approval: merge, approve, or close a PR;
push to `main`; change a workflow file; change CI, permissions, billing,
subscriptions, or account access; send a message, email, or comment to any person
on Glenn's behalf; spend money, install software on Glenn's devices, or change
device settings; decide a destructive or irreversible action; present a plan or
blueprint as final.

When a step needs Glenn and he is unavailable, the loop parks: state is recorded,
the agent stops, and the next trigger resumes it. Parking is not failure; silent
progress past a gate is.

What the design deliberately does not include: no HTTP MCP server, no hosted
service, no shared inbox, no bot accounts. The wire is local stdio; the table
is git. No autonomous merging, spending, messaging, or publishing. No Notion
dependency. No new permissions model: the harness's existing approvals govern
every action, and the server adds no privilege.

### The Pathfinder pilot (status)

- Pilot branch `council-chain-pilot` in GhostMan612/pathfinder_god carries the
  chain scaffold, the sovereign-chain MCP server, and the laptop watcher script.
  OpenCode builds on the laptop, Muse reviews from here, the repo itself
  (branches, PRs, artifact-chain log) carries messages between them. Glenn is
  the only merge authority.
- Pilot scope, in order: overlay install → two-agent dry run → webhook trigger →
  go/no-go (Glenn decides whether the loop graduates to a real repo). Pilot on a
  scratch repo or `sovereign-nodes-engine` first. Explicitly NOT on Atlas PR #1
  or on Tagger `main`.
- Pilot success criteria: **two full turns completed with no unsigned
  contributions, no gate bypassed, no message sent on Glenn's behalf, and the
  presentation step delivered before any merge was requested.**
- Status: scaffold applied to `council-chain-pilot` and pushed 18 Nov 2026
  (commit `dbd690a`); main untouched at `7cc5735`. **The two-full-turns bar has
  not been cleared.**

### RSI — Recursive Self-Improvement (approved by Glenn 18 Nov 2026)

RSI adds a second loop: each run's outcome feeds back into the *machinery*
(skills, templates, review thresholds, evals), so the chain gets better at
producing mergeable work first time. Full spec:
`~/workspace/pathfinder-god/artifact-chain/RSI.md`.

- **One turn:** run → measure → review → learn → change the chain → next run.
  Steps 4–5 are the self-improvement; without them this is just the same chain
  running repeatedly.
- **The metric (one, and only one): rework rounds per PR** — how many review →
  fix cycles a PR takes before it is mergeable. A PR that merges after the first
  review with zero findings is 0 rounds. Judged second: first-review P0 count,
  first-review P1 count, CI first-pass, gate dwell.
- **Baseline: the next 3 PRs, change nothing.** Run the loop exactly as built;
  the only new thing is a metrics file per PR
  (`artifact-chain/evals/metrics/<date>-pr<nn>.md`). No metrics file, no RSI:
  without it you are changing the chain on anecdotes. PRs #40, #41, #49, #50,
  #51 merged before RSI started and are NOT baseline data. **Baseline batch 1
  is open — 0 of 3 recorded.**
- **Budgets:** max **1 chain change per batch of 3 PRs**. One variable per turn.
  **Revert on 2 consecutive worsening batches** (git revert on the pilot branch,
  decision-log entry saying why) and stop proposing changes until Glenn says go.
  Max 2 self-improvement turns per feature PR; the batch budget is the tighter
  binding rule during the pilot.
- **Separations (non-negotiable):** builder ≠ reviewer ≠ chain-changer. Chain
  changes are code-reviewed like product changes (diff on the pilot branch, own
  findings file, Glenn approves). No self-grading: the agent that proposes a
  chain change does not write its metrics file.
- **Guardrails:** a self-improvement turn may only touch chain files
  (`artifact-chain/skills/`, `templates/`, `review/`, `evals/`, `CHAIN.md`,
  `decisions/`, `RSI.md`). It may not touch product code and may not touch
  `main` — pilot branch only. Golden tests for the checker: `evals/fixtures/good/`
  must pass, `evals/fixtures/broken/` must fail, on every run. **No
  auto-commit / auto-push / auto-merge, ever.** Scope stays out: no permission
  widening, no workflow, no repo settings, no `sovereign_mantle`.
- **Failure mode to watch: reward hacking** — the chain learning to pass the eval
  instead of doing good work. The defence is the outcome metric: rework rounds
  and P0s cannot be gamed by wording alone.
- **What proves it is improving, not churning:** a falling trend over 5–10 PRs,
  not one good PR. Every change has a before/after pair. Reversals are visible,
  not hidden — a reverted chain change is a successful experiment, not a failure.
  If rework rounds do not move after 2–3 chain changes, the honest conclusion
  is the chain is not the bottleneck — the work is — and self-improvement turns stop.
- **First live turn first.** The pilot's own bar (two full turns) still comes
  before any chain change. Until those two turns exist, there is a loop to
  prove, not a loop to improve.

### The overlay package (what "usable anywhere else" rests on)

`~/workspace/council-overlay/` (also `~/workspace/your_files/sovereign-council-overlay.zip`)
is the installable form: it places the chain, harness configs, cold-start files,
and blank code skeletons into a **fresh** repo. Contents verified on disk:

- `artifact-chain/` — `CHAIN.md` (status board), `README.md`, `CLAUDE.md`,
  `intent/` + `spec/` + `plan/` + `review/` (with `REVIEW.md`) templates,
  `templates/` (intent/spec/plan), `skills/` (spec-generation, grilling,
  plan-generation, review, decision-capture), `hooks/`, `evals/` (`check-chain.sh`
  + good/broken fixtures), `examples/hello-version/`, `decisions/` (DECISIONS.md
  + template), `.claude-plugin/`.
- Harness configs: `.claude/skills/`, `.opencode/agents/council-reviewer.md`,
  `.opencode/skills/`, `.opencode.json`, `.mcp.json`, `codex.toml.snippet`,
  `.github/workflows/chain-eval.yaml`.
- `install.sh` refuses a second run without `--force`.

That is the portability mechanism: the overlay is repo-agnostic by design. The
pilot scope (scratch repo or `sovereign-nodes-engine`) is a *caution* about where
to prove it first, not a technical limit.

---

## 3. Portability verdict for Vision-Engine

**Portable with adaptation, AFTER the Pathfinder pilot clears its bar. Do not
port it now.**

| Question | Answer |
|---|---|
| Is the Council Chain usable in Vision? | Yes, in principle. The overlay is repo-agnostic; the loop needs two harnesses + a repo, and Vision has both halves available. |
| Is the artifact-chain half portable? | Already ported — it is in use in this repo today (every PR body, §1). No code needed. |
| Can it be copied as-is? | No. The overlay assumes a **fresh** repo (`install.sh` refuses a second run without `--force`). Vision is not fresh: 338+ tracked files, 20 open PRs, a live manifest gate, README/docs conventions, a diverged laptop main. Porting means **adapting** the scaffold: chain root placement alongside `docs/handbooks/` and `blueprints/`, the manifest gate as the `chain_check`, existing README conventions as the index. |
| What blocks porting now? | (1) The pilot has not cleared its two-full-turns bar — baseline 0 of 3. Porting now copies an **unproven** chain. (2) RSI needs a Vision baseline measured first (next 3 PRs under the loop, change nothing, metrics files only). (3) The VM coordinator route is stopped — the review loop would run through Tinsel (laptop) + direct review, not a VM coordinator, so the trigger story changes: GitHub events + human handoff, no VM cron waking a reviewer. |
| What are the prerequisites? | Tinsel as the laptop side (OpenCode + watcher script) — Tinsel is now the laptop agent for Vision anyway (Glenn's 09:05 decision, 6 Dec 2026). Muse review from here. The repo as message carrier — already true (branches/PRs carry the work). Glenn as merge authority — already true. The sovereign-chain MCP server is local stdio — no hosted service, no new permissions. |
| What is the first step, when the time comes? | Port the overlay's `artifact-chain/` scaffold onto a Vision pilot branch (not `main`), wire the manifest gate in as `chain_check`, run the two-agent dry run on a trivial change, then the webhook trigger, then Glenn's go/no-go — the same four pilot steps as Pathfinder. |

The five handbook PRs placed today (#41–#45) do NOT count as council-loop baseline
data: they were single-agent builds with no council loop and no metrics files.
Baseline must be measured under the loop itself.

---

## 4. The ladder for Vision — rung by rung

### Self-aware — the repo knows its own state

- **In place:** `docs/REPO_STATE.md` as the single true-state file — draft PR #40
  exists (closeout decisions + repo state snapshot, head `ca9cbae`,
  MERGEABLE/UNSTABLE). The manifest gate proves the tree matches the recorded
  manifest. CI reports state per PR. The 12 handbooks (7 on main + 5 in
  #41–#45) are in-repo knowledge.
- **Gap:** the audit reports, the 946-line local-model spec pack, and the working
  notes live on the VM (`~/workspace/your_files/`, `~/workspace/research_notes/`),
  not in the repo. A fresh agent on the laptop cannot see them — Tinsel needs
  them copied. Self-awareness that lives on one machine is not self-awareness.
- **Buildable from the VM:** REPO_STATE refreshes; in-repo state snapshots;
  placing the notes-derived guidance as in-repo docs (the handbook PRs are this
  step, in progress).
- **Laptop-only:** device state — device results per D15
  (`docs/qa/runs/<date>_<sha>.json`), the G2 real-shot smoke, the laptop gates.
- **Glenn's decisions:** REPO_STATE refresh timing/ownership; whether the VM
  notes files themselves belong in-repo (they cite `~/workspace` paths).

### Self-teaching — the repo teaches the next agent

- **In place:** the handbooks + README index entries teach the next agent the
  repo's rules (e.g. the Gradle README entry teaches "never copy the Pack 6
  script verbatim"; the Git README entry teaches "the Pack 8 lifecycle command
  violates Rule 11"). The audit reports are the worked examples of what was
  found and why.
- **Gap:** the teaching material is split — PDFs + README entries in-repo,
  notes + audit reports on the VM. The next agent reads the repo first and the
  VM second, so the in-repo half must carry the load.
- **Buildable from the VM:** more README-entry teaching (done for all 5 books
  today); in-repo docs distilled from the notes.
- **Laptop-only:** device-runbook evidence (G2 smoke) — the runbooks are in-repo,
  the evidence is operator paste.
- **Glenn's decisions:** whether the VM notes files belong in-repo; which
  decisions get an ADR (Docs M19/M21 needs ADR-012).

### Self-building — the repo builds from instructions

- **In place:** the 946-line local-model reconciliation spec pack
  (`~/workspace/your_files/vision-engine-local-model-reconciliation-spec-2026-12-05.md`,
  18 packages A–R) lets Tinsel build from instructions without this VM. The
  CI-gate draft (`vision-engine-ci-gate-draft.yml`) is the same shape for the
  gate half.
- **Gap:** the spec pack lives on the VM, not in the repo — same gap as above.
  And the spec pack is a snapshot (5 Dec 2026); it goes stale as PRs merge.
- **Buildable from the VM:** spec packs for new work; keeping the spec pack
  current as PRs land.
- **Laptop-only:** the builds themselves + the Flutter/Gradle gates (no toolchain
  on this VM — that is the one hard limit, and it is why Tinsel exists).
- **Glenn's decisions:** the open decisions list (re-freeze vs retire, MP9,
  LICENSE, MM-D6, templates/library wire-or-delete, DCIM leg + INTERNET
  permission, K2-3/K2-2/K3-1/K3-4, branch protection, coverage ratchet, and the
  rest in the closeout doc). A spec pack cannot decide; it can only present.

### Self-healing — the repo catches its own drift and repairs it

- **In place:** the manifest gate + CI fail loudly on drift (proven today:
  #41–#45 went MERGEABLE/CLEAN because the manifest was regenerated; #35–#39
  stay UNSTABLE until theirs is). The chain audit catches a broken link: PR
  #25's merge silently dropped the handbook index + 4 entries, and the next
  chain audit caught it — #31/#34 restored it. That is a real self-healing
  event in this repo's history: detection by the next chain, repair by a fix
  PR, not by silent rewrite.
- **What the healing action is:** fail loudly, then a specced fix PR. The gate
  must go red (with a fixture proving it can go red — the Council design's
  "prove the gate can go red" rule), a human or a builder fixes it in the open,
  the chain records why.
- **What must never auto-heal:** never auto-merge; never rewrite a finding;
  never silently fix a red gate; never push to `main`; never delete a finding
  file (P0 in the Council design); never rewrite history to hide a bad merge.
  An auto-heal that hides the failure destroys the evidence the next agent
  needs. The healing must leave a scar (a commit, a decision-log entry, a
  finding) or it did not happen.
- **Buildable from the VM:** more gates of the same shape (the QAD-3 CI gate
  draft, the OSS11-1 severity fix, the D12 waiver mechanism) — all drafted,
  all waiting on Glenn's browser route for the workflow half.
- **Laptop-only:** device-side healing (grant-health refresh on launch,
  C-M13 — needs a device leg to prove).
- **Glenn's decisions:** which gates are blocking vs advisory (branch
  protection, QAD-4); the coverage ratchet (QAP-2).

### Self-improving / RSI — the repo improves its own machinery

- **In place:** nothing yet. No metrics files, no chain files, no baseline in
  Vision. The RSI spec exists for Pathfinder, not for Vision.
- **What it would take (the Council second loop, applied to Vision):**
  metric = rework rounds per PR; baseline = the next 3 PRs under the loop,
  change nothing, metrics files only; budget = max 1 chain change per batch
  of 3 PRs; one variable per turn; revert on 2 consecutive worsening batches;
  separations (builder ≠ reviewer ≠ chain-changer); guardrails (chain files
  only, pilot branch only, golden tests for the checker, no auto-commit/push/
  merge ever).
- **Buildable from the VM:** the metrics templates + the chain scaffold
  adaptation (porting the overlay's `artifact-chain/` onto a Vision pilot
  branch). The baseline cannot be measured from here — it needs runs under
  the loop.
- **Laptop-only:** the runs themselves (Tinsel builds, review loop, device legs).
- **Glenn's decisions:** whether to port at all; the metric (adopt rework rounds
  per PR, or a Vision-specific one); where metrics files live in-repo; the
  go/no-go after the pilot's two full turns.

---

## 5. Decisions for Glenn (presented, not settled)

1. **Port the Council Chain to Vision?** Recommendation: yes, after the Pathfinder
   pilot clears its two-full-turns bar. Not now.
2. **When it ports, pilot branch or straight to `main`?** Recommendation: pilot
   branch first (same as Pathfinder), `main` untouched until the go/no-go.
3. **RSI metric for Vision:** adopt rework rounds per PR, or a Vision-specific
   one? Recommendation: adopt rework rounds per PR — it is the only metric the
   pilot has defined, and comparability across repos is the point.
4. **Do the VM notes + audit reports + spec pack belong in-repo?** The
   self-awareness and self-teaching rungs both point at the same gap: the
   knowledge lives on one VM. Recommendation: distill the notes into in-repo
   docs over time; the raw `~/workspace` notes files stay on the VM.
5. **Who runs the review loop while the VM coordinator route is stopped?**
   Tinsel on the laptop + direct review from here. The GitHub-event + human
   handoff triggers still work; the VM-cron trigger does not.

---

## Sources

- `~/workspace/sovereign-council/COUNCIL.md` (v0.1.0) — roles, turn order,
  triggers, signing, gates, bounded autonomy, pilot plan.
- `~/workspace/pathfinder-god/artifact-chain/RSI.md` (approved 18 Nov 2026) —
  RSI loop, metric, baseline, budgets, separations, guardrails.
- `~/workspace/goals/council-chain-pilot-in-pathfinder-god/GOAL.md` — pilot
  status: baseline batch 1 open, 0 of 3; two-full-turns bar not cleared.
- `~/workspace/goals/ai-collaborative-council-and-overlay/GOAL.md` — overlay
  purpose; pilot scoped to scratch repo or sovereign-nodes-engine.
- `~/workspace/council-overlay/` — the overlay package contents, verified on
  disk (artifact-chain scaffold, skills, evals, harness configs).
- Vision-Engine repo state verified live 7 Dec 2026: main `4d08677`; 20 open
  PRs (9 code CONFLICTING/DIRTY, 6 handbook MERGEABLE/UNSTABLE, 5 new
  MERGEABLE/CLEAN #41–#45); manifest 339 files per new PR.
