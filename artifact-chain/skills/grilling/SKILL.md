---
name: grilling
description: Interview the originator to capture a change as an intent.md artifact. Use when starting a new artifact chain, or when a requirement is vague and needs decision-tree questioning before any spec is written.
---

# Grilling skill

Interview the originator until the agent and the originator share an
understanding of the change, then capture it as an intent file. Do not
write code, specs, or plans in this skill.

## Interview

Ask questions one decision at a time, walking each decision tree branch
by branch: what is the problem, who is affected, what outcome is wanted,
what constraints bind it, what is explicitly out of scope. Prefer
concrete examples over abstractions ("show me the case that hurts" beats
"describe the problem generally"). Stop when answers start repeating
rather than adding information.

Rules:

- One question at a time in conversation; never a questionnaire dump.
- Record the originator's words for the problem and the outcome. Do not
  paraphrase a constraint into a weaker form.
- Every uncertainty becomes an open question in the intent. Never fill
  a gap with an assumption and stay silent about it.
- If the originator can't answer something, record it as an open
  question with a proposed default, and mark it deferred.

## Write the intent

At the end of the interview, copy `templates/intent-template.md` to
`intent/<slug>.md` and fill it from the conversation. Then stop. Do not
draft the spec — that is the next gate, triggered by acceptance.

## Gate

Present the intent for acceptance. Acceptance triggers the
spec-generation skill. If the originator corrects the intent, correct
it in the file and re-present; do not proceed on a stale intent.
