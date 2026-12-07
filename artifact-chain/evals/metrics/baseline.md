# RSI baseline — batch 1 (Vision-Engine)

Started: 2026-12-07 (approved by Glenn; see `../RSI.md` and
`../decisions/DECISIONS.md` D-0002).
Metric: **rework rounds per PR**. Secondary: first-review P0/P1 counts,
CI first-pass, gate dwell.

## Rules for this batch

- 3 PRs under the council loop, change nothing in the chain. Metrics files only.
- A spotted fix goes in `decisions/DECISIONS.md` as a *proposed* change
  and waits for the learning pass after the batch.
- The pilot's two-full-turns bar still comes first: no chain change
  until the loop has proven itself with two full turns.

## PRs in this batch (0 of 3)

| PR | Opened | Rework rounds | First-review P0s | CI first-pass | Metrics file |
|----|--------|---------------|------------------|---------------|--------------|
| —  | —      | —             | —                | —             | —            |
| —  | —      | —             | —                | —             | —            |
| —  | —      | —             | —                | —             | —            |

## Excluded (not baseline data)

- PRs #41–#45 (handbook placements, 7 Dec 2026) — single-agent builds,
  no council loop, no metrics files. Retrofitting numbers would be
  guessing, not measuring.
- Every PR that predates the loop (the 9 open code PRs #14/#15/#16/
  #26/#27/#28/#29/#30/#32 and handbook PRs #35–#40) — none ran
  through the council loop and none has a metrics file.
- The two-agent dry run (see `../PILOT.md`) is the loop proving itself,
  not a measured baseline PR, unless Glenn says otherwise — record the
  call in the decision log when it happens.

## After the batch

One learning pass: read the 3 findings files + 3 metrics files
together, propose **one** chain change as a diff on
`council-chain-pilot`, Glenn approves or rejects. Then measure the
next 3 PRs the same way and compare.
