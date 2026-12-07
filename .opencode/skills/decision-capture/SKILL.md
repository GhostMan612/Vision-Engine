---
name: decision-capture
description: Record a decision or reversal in the append-only decision log (decisions/DECISIONS.md). Use whenever a gated intent, spec, or plan changes, or when a decision is made that later work will depend on.
---

# Decision-capture skill

Record decisions where they cannot be silently lost: the append-only
log at `decisions/DECISIONS.md`. A reversal is an event, not an edit.

## When to use

- An intent is edited after the first spec commit for the same change.
- A spec is edited after plan approval.
- A plan is edited after implementation starts.
- Any decision is made that later work will depend on (a default
  chosen, a trade-off settled, a scope call).

If the edit is a typo fix, a formatting fix, or a correction that
changes no decision, say so and record nothing.

## How to capture

1. Read `decisions/DECISIONS.md` and take the next free ID (`D-####`).
2. Copy `decisions/decision-template.md` and fill it: date, author,
   artifact + gate, the single question, the previous decision quoted
   briefly (or "None — first decision"), the new decision quoted
   briefly, the reason, and what it supersedes.
3. Append the entry at the end of `DECISIONS.md`. Never edit, reorder,
   or delete an existing entry. A mistaken entry is fixed by appending
   a correction entry that references it.
4. Make the artifact edit itself in the same change, referencing the
   entry ID (e.g. in the commit message or a short note at the top of
   the artifact's changelog, if the project keeps one).

## Rules

- One entry per decision. If two questions were decided, write two
  entries.
- The reason is mandatory and must be specific. "Decided to change it"
  is not a reason; "the short flag collides with an existing verbose
  flag, so the alias was dropped" is.
- Never rewrite the old wording in the artifact to hide the change.
  The artifact's version history plus this entry together are the
  audit trail.
- If the reason is unknown ("the originator just wanted it"), record
  that honestly instead of inventing a rationale.
