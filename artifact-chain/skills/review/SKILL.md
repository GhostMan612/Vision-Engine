---
name: review
description: Review a diff against its spec using review/REVIEW.md — spec trace, safety, boundaries, failure behavior, docs — with P0/P1/P2 severities. Use when a diff is ready, before merge.
---

# Review skill

Review the diff against the spec, not against the builder's intentions.
Read the spec, the plan, and the diff. Verify findings against the code
before reporting them; do not accept a claim (including your own first
impression) without checking the file it concerns.

## Passes (in order, per review/REVIEW.md)

1. **Spec trace.** Every requirement maps to code or a check; every
   change maps to a requirement. Orphans are findings.
2. **Safety.** Trace every path that mutates, deletes, moves, charges,
   or shares real data or money, from trigger to effect. Assume inputs
   are wrong or adversarial.
3. **Boundary.** Names, argument keys, constants, and error shapes
   agree on both sides of every interface the change touches.
4. **Failure behavior.** Every new failure mode is surfaced and leaves
   the system usable. Silent fallbacks and swallowed return values are
   findings.
5. **Docs.** Docs describing the changed behavior match the shipped
   behavior.

## Reporting

- Grade every finding P0, P1, or P2 using `review/REVIEW.md`.
- A P0 blocks merge. Findings are fixed in the same PR unless
  explicitly deferred with a recorded reason (P1) or filed as a dated
  note / new intent (P2).
- State what was verified and how (files read, checks run). Separate
  verified results from untested claims.
- Review does not re-decide the intent. If the intent itself is wrong,
  that is a reversal: record it dated in the intent and re-run the
  gates.
