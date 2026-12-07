# Decision log

Append-only. New entries go at the end, in `D-####` order. Never edit,
reorder, or delete an existing entry — correct one by appending a new
entry that references it. Format and rules: `decisions/README.md`.
Template: `decisions/decision-template.md`.

## D-0001 — 2026-12-07 — Glenn

- **Artifact / gate:** artifact-chain/ (pilot install), pilot branch
- **Question:** Pilot the Sovereign Council chain in Vision-Engine?
- **Previous decision:** Design note
  (`~/workspace/your_files/vision-engine-self-aware-self-improving-design-2026-12-07.md`,
  §3) recommended portable with adaptation AFTER the Pathfinder pilot
  clears its two-full-turns bar — "Do not port it now."
- **New decision:** Yes. Install the council chain on branch
  `council-chain-pilot` off `main` at `4d08677`: `artifact-chain/`
  scaffold (adapted — see `PILOT.md`), `tools/chain-mcp/server.py`
  (byte-identical to the council reference), OpenCode MCP wiring
  (`.opencode.json`, `.opencode/agents/council-reviewer.md`,
  `.opencode/commands/chain-check.md`, `.opencode/skills/`), and
  `tools/chain-watcher.ps1` on the laptop. Scaffold + docs only —
  nothing merged, no PR to `main`, `main` untouched until the go/no-go.
- **Reason:** Glenn's decision this turn ("Yes, let's pilot it") —
  it overrides the design note's timing recommendation. The Pathfinder
  pilot's two-full-turns bar is still open (baseline 0 of 3, head
  `1994212`, 19 Nov 2026); the Vision pilot proceeds in PARALLEL, not
  after. The loop is the thing being tested, and Vision has both halves
  available now (Tinsel on the laptop, Muse review from here).
- **Supersedes:** the design note's "do not port now" timing (the
  portability verdict itself — portable with adaptation — stands).
- **Signature:** Glenn / unknown / 2026-12-07T14:06:06Z

## D-0002 — 2026-12-07 — Glenn

- **Artifact / gate:** artifact-chain/RSI.md, artifact-chain/evals/metrics/baseline.md
- **Question:** What is the RSI metric for the Vision pilot?
- **Previous decision:** None — first RSI decision for Vision. The
  design note recommended adopting rework rounds per PR.
- **New decision:** Adopted: **rework rounds per PR** — how many
  review → fix cycles a PR takes before it is mergeable (0 rounds =
  merges after the first review with zero findings; 1 round = one
  findings file + one fix push). Secondary, judged second: first-review
  P0 count, first-review P1 count, CI first-pass, gate dwell. Budget:
  max 1 chain change per batch of 3 PRs, one variable per turn, revert
  on 2 consecutive worsening batches. Baseline = the next 3 PRs under
  the loop, change nothing, metrics files only. PRs #41–#45 (handbook
  placements, 7 Dec 2026) are NOT baseline data — single-agent builds,
  no council loop, no metrics files — and neither is any PR that
  predates the loop.
- **Reason:** Cross-repo comparability is the point — Pathfinder uses
  the same metric, so the two pilots' numbers mean the same thing.
- **Supersedes:** none.
- **Signature:** Glenn / unknown / 2026-12-07T14:06:06Z

## D-0003 — 2026-12-07 — Glenn

- **Artifact / gate:** artifact-chain/PILOT.md (roles + triggers)
- **Question:** Who fills the council roles for the Vision pilot, and
  what wakes the loop?
- **Previous decision:** None — first decision for Vision.
- **New decision:** Builder = Tinsel on the laptop (OpenCode + watcher
  script). Reviewer = Muse / Phoenix from here — a different session
  from the builder; a builder reviewing its own work is not a review.
  Gatekeeper / merge authority = Glenn alone. Triggers: GitHub events
  (primary — needs Glenn's browser/GitHub settings step) and human
  handoff (always works, including on mobile). NO VM-cron trigger —
  the VM coordinator route is stopped, so no scheduled poll wakes a
  reviewer from here; record that plainly, do not work around it.
  Signing on every contribution: Author, Model, Timestamp (UTC,
  ISO 8601). No agent merges, pushes to `main`, force-pushes, or
  approves its own PR. Deleting a finding file is a P0.
- **Reason:** The pilot approval (D-0001) carries these roles and
  triggers as specified; the VM-cron exclusion follows from the
  stopped coordinator route, which is a standing fact, not a choice
  to revisit in this pilot.
- **Supersedes:** none.
- **Signature:** Glenn / unknown / 2026-12-07T14:06:06Z

## D-0004 — 2026-12-07 — Glenn

- **Artifact / gate:** .github/workflows/chain-eval.yaml (excluded)
- **Question:** Does the pilot branch carry the chain-eval workflow
  file?
- **Previous decision:** None — first decision for Vision. The overlay
  ships `.github/workflows/chain-eval.yaml` and the scaffold's
  chain-consistency doc describes it running in CI.
- **New decision:** NO workflow file in the pushed branch. The
  GitHub token on this VM lacks `workflow` scope and the push would
  be rejected. The workflow half is Glenn's browser step (recorded in
  `PILOT.md`): add `chain-eval.yaml` from the overlay
  (`~/workspace/council-overlay/.github/workflows/chain-eval.yaml`,
  `CHAIN_ROOT: artifact-chain`) via github.com when he chooses.
  Until then the chain-consistency check runs locally and the manifest
  gate is the CI half of `chain_check`.
- **Reason:** A push the token cannot make must not be attempted; the
  workflow is a settings change, and settings changes are Glenn's
  explicit approval, not an agent's.
- **Supersedes:** none.
- **Signature:** Glenn / unknown / 2026-12-07T14:06:06Z

## D-0005 — 2026-12-07 — muse

- **Artifact / gate:** tools/chain-mcp/server.py,
  tools/chain-mcp/tests/smoke_test.py, RULES.md §2.2 (Genesis header)
- **Question:** Do the vendored MCP server files get the Genesis header
  that `RULES.md` §2.2 requires on every new `.py` file?
- **Previous decision:** RULES.md §2.2 — Genesis header on every new
  `.dart`/`.kt`/`.py` file, no other comments in code.
- **New decision:** No. `tools/chain-mcp/server.py` and
  `tools/chain-mcp/tests/smoke_test.py` stay byte-identical to the
  sovereign-chain reference (server.py SHA-256
  `a17657577e1cc216776ed4b0a352157dd02e8110bf0582133fc2e56d8f309fc8`,
  verified on copy). They are vendored third-party files, not authored
  Vision code. Adding a header would void the reference identity and
  the smoke-test verification that proves the server is the reference
  implementation.
- **Reason:** The evidence compels the exception — the server's value
  is that it IS the verified reference. The exception is narrow (these
  two files only) and recorded here, not silently applied.
- **Supersedes:** none (narrow exception to RULES.md §2.2 for vendored files).
- **Signature:** muse / muse-spark-1.3 / 2026-12-07T14:10:59Z

## D-0006 — 2026-12-07 — muse

- **Artifact / gate:** artifact-chain/CHAIN.md (chain_check definition)
- **Question:** What is `chain_check` for Vision-Engine?
- **Previous decision:** None — first definition for Vision. The
  overlay's `chain_check` is the `check-chain.sh` consistency check;
  Vision already has a manifest gate.
- **New decision:** `chain_check` is two checks, wired by reference,
  not duplicated: (1) the reference manifest gate
  (`tools/make_reference_manifest.py --check`,
  `tools/verify_reference.py`, `tests/test_reference_gate.py`) — the
  tree must match the recorded manifest; runs in CI and fails loudly
  on drift; (2) the chain-consistency check (`bash
  artifact-chain/evals/check-chain.sh artifact-chain`) — every spec
  requirement traces to a plan task and a check; runs locally until
  the workflow half lands (D-0004). Both must pass before a plan is
  built and before a PR merges.
- **Reason:** Duplicating the manifest gate inside the chain would
  fork it; the repo's existing gate is the stronger check and already
  runs in CI. The consistency check covers what the manifest cannot
  (requirement → task traceability).
- **Supersedes:** none.
- **Signature:** muse / muse-spark-1.3 / 2026-12-07T14:10:59Z
