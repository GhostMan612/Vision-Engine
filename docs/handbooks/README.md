# Testing / QA Master Complete 10-Pack Masterbook (Dec 2026)

Reference set handed over by Glenn, 4 Dec 2026. Keep in repo so any agent working the app can read the same source.

- `testing_qa_master_complete_masterbook_4_u7fo.pdf` — Testing / QA Master Complete 10-Pack Masterbook, all 10 packs, 21 pp (Test Pyramid, Unit Tests & Doubles; Integration, Contract, DB/API & Flow Testing; E2E, Compose UI, ADB Device QA & CI Gates; Property-Based Testing, Fuzzing & Mutation Testing; Snapshot, Visual Regression & Golden-File Testing; Async, Concurrency, Race-Condition & Stress Testing; AI, RAG & Agent Evaluation: Golden Sets & Recall@K; Performance, Load & Soak Testing; Flaky-Test Triage, Coverage Strategy & Quality CI; QA Strategy Gallery & Master Index). This is the 10-pack EXPANSION of the original 4-pack (Packs 1–3 reproduced verbatim; Packs 4–9 new; Pack 10 revised — 20-row superset decoder, all 13 original rows preserved + 7 new; the 4-pack's Top 8 Golden Rules and Templates A–C are NOT reprinted — retained in the notes §10.5/§10.6, still valid).

Fit here: Pack 3 (B1–B4, G2 smoke), Pack 5 (golden files for the F2 rename shape), Pack 2 (integration/contract/DB/API/flow), Pack 9 (flake triage + SHA CI). The audit's Python F2 dangling-symlink overwrite has a test pinning the bug; G2 is down to the one remaining item, the real-shot read-only smoke on Glenn's side.

Corrections: internal contradiction resolved in favor of Pack 9 (Pack 3 §4 CI starter is tag-pinned @v4 while Pack 9 §2 template is SHA-pinned — both Pack 9 pins VERIFIED real: checkout v4.2.2, upload-artifact v4.6.2 19 Mar 2025; first CI template in any handbook SHA-pinned as printed). Decoder is a strict superset — no regression. Remaining gaps with no source in any pack: rotation/config-change testing (QA-M14); device-result recording format (QA-M15 — a process gap).

Working notes (tuned to this repo): `~/workspace/research_notes/qa-master-handbook-notes.md` (627 → 1,611 lines) on Phoenix's side.

## v1.1 (5 Dec 2026) — Patched

- QA-M14 + QA-M15 callouts added in Pack 9 p.1 (rotation/config-change testing via `ActivityScenario.recreate()` + `StateRestorationTester`; device-result recording format as a versioned table/JSON) — both matrix gaps closed in-book. Caveats: callouts only, no example test body or example JSON; the QA-M15 field list has no timestamp and no test/suite name; no decoder row added.
- REGRESSIONS in the book: the 24-hour flake-quarantine SLA ("fix flakes within 24 hours or quarantine") and the test-data-builders callout (`make_user(role="admin")`) were both DROPPED — carried as standing workspace rules, not in the book.
- Unchanged: Pack 3 §4 still pins `actions/checkout@v4` / `actions/upload-artifact@v4` (SHA pins win per Glenn's decision); `--cov-fail-under=80` still printed as a hard gate (ratchet rule stands).
- Delta track, not a full re-audit (one content change site; everything else byte-identical).

## v1.2 (6 Dec 2026) — Patched (Full QA-M14/QA-M15)

- Exactly ONE content change site: the Pack 9 p.1 QA-M15 callout revised — C2 FIXED. Storage path now printed (`docs/qa/device_results.json`), `timestamp_utc` + `suite_name` added, field list printed as a JSON object.
- C4 partially restored: the 24h number is back for flakes only ("fix flakes within 24 hours or quarantine") — the standalone Quarantine Policy callout is NOT restored; D13 (keep the 24-hour quarantine SLA as a workspace rule) remains the authority for red builds generally.
- C5 still dropped: the test-data-builders callout is not restored — D14 (test-data builders as standing practice) stands.
- Still wrong: Pack 3 §4 still pins `actions/checkout@v4` / `actions/upload-artifact@v4` (C6); `--cov-fail-under=80` still printed as a hard gate (C7). C10 new: the book's title overstates the patch ("Full QA-M14/QA-M15" — QA-M14 is unchanged from the v1.1 callout).
- New decisions D15–D17 (D15: adopt the v1.2 M15 field list verbatim; single accumulating file vs one-file-per-run; status enum recommended `pass | fail | flaky | quarantined`).
- Delta track, not a full re-audit (one content change site; everything else byte-identical).
