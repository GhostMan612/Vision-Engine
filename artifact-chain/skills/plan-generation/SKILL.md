---
name: plan-generation
description: Generate a plan.md from an approved spec.md, with file changes, order of work, and proof per task. Use only after the spec gate has been approved.
---

# Plan-generation skill

Read the approved spec and the accepted intent, interview the engineer
about the repository where the plan needs repo knowledge, and produce
the implementation plan. Never implement from this skill.

## Inputs

- `spec/<slug>.md` (approved version governs)
- `intent/<slug>.md`
- `CLAUDE.md` and the actual codebase (verify file paths exist before
  naming them in the plan)

## Generate

Copy `templates/plan-template.md` to `plan/<slug>.md` and fill it:

- Tasks (T1, T2, ...) ordered by dependency, each naming exact files,
  a done-condition, and its proof (acceptance criterion, test, or run).
- Every task cites the requirement ID(s) it implements. Every
  requirement is covered by at least one task.
- Verification gate: the exact commands, where they run, and the
  runtime/device/integration checks with where results are recorded.
- Risks carried into the build, each owned by a task.

Rules:

- If a task's diff would grow past one reviewable change, split it.
- Note parallelizable tasks and why they are safe to parallelize.
- Never claim a verification run that has not happened. "Will run on
  host" is a plan statement, not a result.

## Gate

Approval of the spec authorizes implementation task by task, with
review per `review/REVIEW.md`. The plan itself authorizes nothing.
