---
description: Run the artifact-chain consistency check over artifact-chain/
---

Run the chain-consistency check and report the result plainly:

```sh
bash artifact-chain/evals/check-chain.sh artifact-chain
```

Exit 0 means no orphan requirements or tasks. Any `ORPHAN` line is a
finding: name the requirement or task, the file, and what trace is
missing. Do not fix artifacts yourself on this command — report, and
let the builder pass fix them. The check is a heuristic over Markdown
conventions; correctness still belongs to the reviewer pass (see the
`council-review` skill).
