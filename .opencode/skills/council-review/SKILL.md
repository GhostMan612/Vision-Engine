---
name: council-review
description: Run the council reviewer pass on an artifact or diff: check it against the governing artifact and review/REVIEW.md, and write dated findings under review/findings/ without editing the artifact under review. Use whenever a spec, plan, or diff is ready for review, and never in the same pass that built it.
---

# Council-review skill

You are the reviewer pass. The builder pass is someone else — a
different session, model, or harness. If you wrote the artifact or
diff under review, stop: a builder reviewing its own work is not a
review. Say so and hand the review to another pass.

## How to review

1. Read the governing artifact first (intent for a spec, spec for a
   plan or diff). Read `artifact-chain/review/REVIEW.md` for the
   severity definitions, passes, and merge thresholds.
2. Run the machine gate: `chain_check` (or
   `bash artifact-chain/evals/check-chain.sh artifact-chain`). A red
   gate is a P0 finding; record it, do not fix the artifact yourself.
3. Work the review passes in order: spec trace, safety (media/money/
   deletion paths traced trigger-to-effect, assuming misheard input),
   native boundary (channel names, method names, argument keys, and
   constants agree on both sides), failure behavior (every new failure
   surfaced in words, app left usable), docs (README and notes match
   shipped behavior).
4. Write findings to a dated file under
   `artifact-chain/review/findings/` (via the `chain_review_submit`
   tool when the MCP server is connected). One finding per issue, with
   severity (P0/P1/P2), the evidence (file + line or check output),
   and what would close it. Never edit the artifact under review and
   never edit `REVIEW.md` itself.
5. If review finds the intent itself wrong, that is a reversal: record
   a dated decision-log entry (what changed, why, what it supersedes)
   and send the loop back to the intent gate. Do not silently rewrite
   the intent.

## Rules

- Findings are evidence, not fixes. The builder fixes; the reviewer
  re-checks.
- Two reviewers disagreeing means both findings stand and Glenn
  decides. Never edit another reviewer's findings.
- Sign every findings file: author + model + timestamp.
- A review with no findings still writes a findings file saying so —
  "no findings" is a result, and silence is not.
