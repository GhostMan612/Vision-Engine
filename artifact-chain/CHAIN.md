# The artifact chain — Vision-Engine

Adapted from Anthropic's AI-native SDLC playbook: each stage produces a
version-controlled, human-readable, machine-actionable Markdown artifact,
acceptance of one artifact triggers the next stage, and human judgment
concentrates at the decision gates.

## Status board

Pilot: Sovereign Council chain in `Vision-Engine` (branch
`council-chain-pilot`, off `main` at `4d08677`). Partners: Tinsel on
Glenn's laptop (OpenCode, builder) and Muse / Phoenix from here
(reviewer/gatekeeper). Glenn is the only merge authority; nothing
merges without his explicit approval, and nothing merges to `main`
until the go/no-go. Current step: pilot install — chain scaffold,
`sovereign-chain` MCP server, OpenCode wiring, and laptop watcher in
place; first live turn (two-agent dry run) not yet run. Next: Tinsel
runs the dry run defined in `PILOT.md` (a trivial docs-only change on
a branch targeting `council-chain-pilot`), Muse reviews, Glenn merges
into the pilot branch. See `PILOT.md` for the loop in plain words and
`decisions/DECISIONS.md` for the pilot decisions. The canonical loop
design is `~/workspace/sovereign-council/COUNCIL.md` (v0.1.0); the RSI
spec is `RSI.md` in this directory.

Chain root: `artifact-chain/` at the repo root, alongside
`docs/handbooks/` and `blueprints/`. One place; the chain is not split.

`chain_check` for this repo is two checks, wired by reference — not
duplicated here:

1. **The reference manifest gate** (`tools/make_reference_manifest.py
   --check`, `tools/verify_reference.py`,
   `tests/test_reference_gate.py`) — proves the tree matches the
   recorded manifest (`blueprints/FLUTTER_REFERENCE_MANIFEST.json`).
   It runs in CI (`.github/workflows/python-app.yml`) and fails loudly
   on drift. A handbook or chain file landing without a manifest
   regeneration is a red gate, not a paperwork miss.
2. **The chain-consistency check** (`bash
   artifact-chain/evals/check-chain.sh artifact-chain`) — every spec
   requirement traces to a plan task and a check; orphans are findings.
   It runs locally until the workflow half lands (Glenn's browser
   step — see `PILOT.md`).

## Stages

| Stage | Input | Output artifact | Gate |
|---|---|---|---|
| Plan | Idea, ticket, or alert | `intent/<slug>.md` | Originator accepts the intent |
| Design | Accepted `intent/<slug>.md` | `spec/<slug>.md` | Spec approved |
| Build | Approved `spec/<slug>.md` | `plan/<slug>.md` + diff / PR | Approval authorizes implementation |
| Test | Code changes | Verified diff | Tests / checks named in the plan pass |
| Deploy | PR | Merged commit + record | Review thresholds pass |
| Maintain | Field report / anomaly | New `intent/<slug>.md` | Anomaly exceeds the control band |

Six artifacts in all: intent, spec, plan, the diff with its tests, the
PR with its review findings, and the incident record that opens the
next intent. Version history is the audit trail.

## What each artifact is

- **Intent — the why.** Problem, proposed outcomes, affected users,
  constraints, open questions, non-goals. Anyone can originate one:
  developer, PM, user filing a bug. One per change.
- **Spec — the what.** Technical requirements and expected behavior,
  decisions required, acceptance criteria, risks, explicit non-changes.
  Generated from the intent (by prompt, skill, or agent), applying the
  project's constraints as hard generation requirements.
- **Plan — the how.** Files to change and where, order of work, proof
  per task. The agent works the plan until the checks pass. No
  one-size-fits-all template; the plan template here is a starting shape.

## Three chain variants, and when to use each

1. **SDLC loop (this scaffold, default).** Feature work with real users
   and real verification. Use when the change has a user-facing outcome
   and a checkable result.
2. **dig → clarify → decomposition.** When the requirement itself is
   ambiguous. Artifacts: `decisions.md` → `specification.md` → todos.
   Use to scope something fuzzy before writing a spec; do not jump a
   fuzzy idea straight to implementation.
3. **Plan / Build / Review separation.** Verification-heavy work, or
   changes where a mistake is costly (data mutation, money, deletion,
   security boundaries). Builder and reviewer are different passes; the
   reviewer checks the diff against the spec, not against the builder's
   intentions. Vision-Engine rename work is always this variant: a
   rename that happened is a filesystem mutation with no undo unless
  the manifest is honest.

## Skills and hooks

- **Grilling skill** — interviews the originator decision-tree by
  decision-tree until intent and agent share an understanding, then
  writes the intent file. Trigger at the end of the interview.
- **Spec-generation skill** — reads the intent, applies project
  constraints, writes the spec. Trigger: intent accepted.
- **Plan skill** — reads intent + spec, interviews about the repo,
  writes the plan. Trigger: spec approved.
- **Review skill** — applies `review/REVIEW.md`. Trigger: diff ready.
- **Hooks (proposed, see `hooks/`)** — on intent acceptance, draft the
  spec; on spec approval, draft the plan. Hooks propose; humans dispose.
  Nothing here auto-commits, auto-pushes, or auto-merges.

## Evals: does the chain still work?

- **Chain-consistency check** (run before any merge; see `evals/`):
  every spec requirement traces to at least one plan task and one check;
  every plan task traces to a spec requirement. Orphans on either side
  are findings. The checker itself is proven on every run against the
  golden-path/broken fixtures in `evals/fixtures/` — the golden chain
  must pass, the broken chain must fail. The CI half
  (`.github/workflows/chain-eval.yaml`) is Glenn's browser step, not
  installed on this branch; until it lands, the check runs locally and
  the manifest gate is the CI half of `chain_check`.
- **Reversal rule:** an intent edit made after the first spec commit is
  a reversal. Append a dated entry to `decisions/DECISIONS.md` (date,
  author, reason, what it supersedes) via the `decision-capture` skill.
  Do not silently rewrite the old line — the reason for the change of
  mind is the part that gets lost. The original artifact keeps its
  history in version control; the log keeps the history of the mind
  changing.
- **Verification rule:** a claim is only as strong as the check named
  for it in the plan. Code review alone never proves runtime, device,
  or integration behavior. In this repo the device leg is real: a
  review alone never satisfies a runtime or device check, and the
  Flutter/Gradle gates on Glenn's laptop are the acceptance authority
  for native and Flutter code.

## Adapting this scaffold

- The chain lives at the repo root (`artifact-chain/`), alongside
  `docs/handbooks/` and `blueprints/`. Pick one place; don't split the
  chain.
- `CLAUDE.md` in this directory carries this project's real commands
  and laws (filled in for Vision-Engine, not placeholders).
- `review/REVIEW.md` thresholds are tightened for this project's real
  risks: rename safety, SAF grants, manifest honesty, EXIF
  losslessness, the native boundary. The defaults are a floor, not a
  ceiling.
- Add project-specific skills under `skills/`; keep shared chain skills
  generic.
- The Claude Code plugin form (`.claude-plugin/`) is NOT installed in
  this pilot — no Claude Code partner in this loop. The skills in
  `skills/` are harness-agnostic Markdown and are also copied to
  `.opencode/skills/` for Tinsel.
