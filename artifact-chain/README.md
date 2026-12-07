# Artifact Chain — Vision-Engine council pilot

The artifact chain for the Vision-Engine Council Chain pilot (branch
`council-chain-pilot`, off `main` at `4d08677`). Intent → spec → plan
→ diff + tests → review → next intent. See `CHAIN.md` for the loop and
`PILOT.md` for the pilot in plain words.

## Quickstart

1. This folder is already installed at the repo root (`artifact-chain/`).
   Do not copy it elsewhere; do not split the chain.
2. Read `CLAUDE.md` for this project's real commands and laws.
3. Start a chain: run the **grilling** skill (`skills/grilling/SKILL.md`)
   or just talk through the change, then save the result as
   `intent/<slug>.md` using `templates/intent-template.md`.
4. Work the gates in `CHAIN.md`. Nothing is implemented until the spec
   is approved; nothing merges until the review thresholds pass and
   Glenn — the only merge authority — merges it.
5. See `examples/hello-version/` for one complete, tiny chain filled in,
   so the shape is visible before you write your own.

## What's inside

| Path | What it is |
|---|---|
| `CHAIN.md` | The loop: status board, stages, artifacts, gates, reversal rule, evals, and the three chain variants with when to use each. |
| `PILOT.md` | The pilot in plain words: partners, triggers, dry run, pilot steps, success criteria. Read this first. |
| `RSI.md` | Recursive Self-Improvement: metric, baseline, budgets, separations, guardrails. |
| `CLAUDE.md` | Session brief for this project: where the chain lives, what to read first, and the project's rules. |
| `intent/` | One file per change. The *why*. Nothing else lives here. |
| `spec/` | One file per change. The *what*: requirements and expected behavior. |
| `plan/` | One file per change. The *how*: files, order of work, proof per task. |
| `review/REVIEW.md` | Review passes, severity definitions (P0/P1/P2), merge thresholds. Written before the diff exists. |
| `review/findings/` | One dated file per review pass. Findings are immutable; never edit or delete one (deleting one is a P0). |
| `decisions/` | Append-only decision log (`DECISIONS.md`), entry template, and rules. Reversals are events with a history, not silent rewrites. |
| `templates/` | Blank intent / spec / plan templates. Copy, don't edit in place. |
| `skills/` | Chain skills (SKILL.md format): grilling, spec-generation, plan-generation, review, decision-capture. Also copied to `.opencode/skills/` for Tinsel. |
| `hooks/` | The three proposed automation hooks (intent accepted → draft spec; spec approved → draft plan; gated edit → capture decision) plus an example `hooks.json` to adapt. Hooks propose; humans dispose. |
| `evals/` | Chain-consistency check (`check-chain.sh`), plus `fixtures/` (golden-path and broken chains that prove the checker bites) and `metrics/` (RSI metrics files + baseline). |
| `examples/hello-version/` | A complete worked example chain for a trivial feature. |

## chain_check for this repo

Two checks, wired by reference — not duplicated here:

1. **Reference manifest gate** — `python
   tools/make_reference_manifest.py --check`,
   `python tools/verify_reference.py`,
   `tests/test_reference_gate.py`. Proves the tree matches the recorded
   manifest. Runs in CI; fails loudly on drift.
2. **Chain-consistency check** — `bash
   artifact-chain/evals/check-chain.sh artifact-chain`. Every spec
   requirement traces to a plan task and a check; orphans are findings.
   Runs locally until the workflow half lands (Glenn's browser step).

## Rules of the scaffold

- One intent per change. One spec per intent. One plan per spec.
- Acceptance is a gate, not a formality: intent accepted → spec;
  spec approved → plan and implementation; review passed → merge.
- A reversal is an event, not an edit: if an intent changes after the
  first spec commit, append a dated reversal entry (date, author,
  reason, what it supersedes) to `decisions/DECISIONS.md` via the
  `decision-capture` skill. Never silently rewrite the old line.
- No artifact authorizes what it doesn't say. An intent never
  authorizes implementation; a plan never authorizes a merge.
- Claims need the check named in the plan. A code review alone never
  proves behavior that only a run, test, or device can prove.
- Glenn alone merges. No agent merges, pushes to `main`, force-pushes,
  or approves its own PR.
