---
name: spec-generation
description: Generate a spec.md from an accepted intent.md, applying the project's constraints as hard generation requirements. Use only after the intent gate has been accepted.
---

# Spec-generation skill

Read the accepted intent and convert it into a proper spec. Never start
from a vague request — if there is no accepted intent, run the grilling
skill first.

## Inputs

- `intent/<slug>.md` (accepted version governs)
- `CLAUDE.md` (project conventions, commands, constraints, laws)
- The actual codebase: verify current behavior in code before writing
  claims about it. Separate code-verified facts from run-verified facts.

## Generate

Copy `templates/spec-template.md` to `spec/<slug>.md` and fill it:

- Requirements (R1, R2, ...), each testable, covering every proposed
  outcome in the intent. No requirement without an intent outcome; no
  intent outcome without a requirement.
- Decisions required (D1, D2, ...), each with options, a
  recommendation, and the default that applies if deferred.
- Acceptance criteria (A1, A2, ...), including the runtime / device /
  integration checks where code checks cannot reach.
- Risks, and explicit non-changes.

Apply project constraints as hard generation requirements: naming and
style rules, safety rules, platform limits, and anything in `CLAUDE.md`
marked as law. If a constraint conflicts with an intent outcome, say so
in the spec and stop — do not quietly resolve the conflict.

## Gate

Present the spec for approval. Approval triggers the plan skill. If the
intent and the spec disagree, the intent wins and the spec is revised.
