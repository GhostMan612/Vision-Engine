# QA 10-Pack v1.2 Delta Audit — Vision-Engine (handbook lens)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-qa12-1` (detached at `4d08677`, read-only; no edits, commits, or pushes — clean at finish)
**Handbook:** `~/workspace/research_notes/qa-master-handbook-notes.md` (Changelog v1.1 → v1.2, lines 267–396, read in full; Decisions D15–D17, lines 2034–2061, read in full); source PDF in draft PR #35 (new head `c89499f`, MERGEABLE/UNSTABLE, CI fail — manifest-check pattern, coordinator's queue; not touched)
**Baseline:** QA 10-pack v1.1 delta audit `~/workspace/ve-audit-qa11-1-findings.md` (0/0/1 — QA11-1), read for dedup before filing. QA 10-pack v1 audit (QA10-1/2/3) re-verified below. Dec-4 adversarial audit, FFmpeg+QA audit, Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors/Graphics/Dart findings — known, not re-read; nothing in this delta re-opens them.

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 0 MINOR.**
No new findings. v1.2 is a one-callout patch that completes the QA-M15 prescription instead of opening a new gap: the device-result format is now fully specified (storage, timestamp, suite name, JSON example), and the only repo consequence is a decision (D15 — adopt the field list verbatim, settle the file shape), not a defect. The 24h number is back in the book for flakes only (C4 partial restoration); the standalone Quarantine Policy callout is still gone, so D13 remains the authority for red builds generally. QA11-1 stands unchanged (QA-M14 byte-identical in v1.2). The title overstates the patch (C10) — a book correction, not a finding.

## C2 adjudication — QA-M15 callout FIXED in v1.2 (format complete, decision recorded, NOT filed)

- The revised callout verified verbatim from the PR #35 PDF blob itself (extraction, modulo `pdftotext` spacing artifacts): "QA-M15: Physical-Device Result Format (24h Flake SLA)" / "Store runs in docs/qa/device_results.json : {"timestamp_utc","suite_name","device_model","android_api","git_sha","cold_start_ms","peak_rss_mb","status"} . Fix or quarantine flakes within 24 h." (blob lines 749–755). All four v1.1 gaps are closed as the notes claim: (a) storage specified — `docs/qa/device_results.json`, in-repo; (b) timestamp added — `timestamp_utc`; (c) test/suite name added — `suite_name`; (d) the field list IS the example, printed as a JSON object. Two wording changes against v1.1, both confirmed in the blob: "pass/fail evidence" (prose) is now a `"status"` field (no enum given), and "versioned table/JSON" is now a **single accumulating file**, not one file per run.
- The gap is still open in Vision (re-verified): zero `cold_start_ms` / `device_model` / `peak_rss` / `coldStart` / `device_results` hits anywhere (`native/` + `app/` + `packages/` + `tools/` + `docs/` + `blueprints/`); neither `docs/qa/` nor `docs/device-results/` exists. No device-results log exists yet — same as v1.1.
- **D15 (Vision) — adopt the v1.2 field list verbatim, keep D11's one-file-per-run shape.** The field list is the book's content and is now complete; adopt it exactly as printed (`timestamp_utc`, `suite_name`, `device_model`, `android_api`, `git_sha`, `cold_start_ms`, `peak_rss_mb`, `status`), superseding D11's names (`timestamp`, `test/suite_name` — same meaning, book's names win). The file shape is a storage choice, and the book's single accumulating file is the wrong one for Vision: device results arrive via PRs (the QA10 standing gap is precisely "no per-PR device-result format"), and two open device-result PRs appending to the same JSON array would conflict on every merge; a single file also grows unboundedly with no per-run boundary. One file per run under `docs/qa/device_results/<timestamp_utc>_<suite_name>.json` keeps the book's directory, survives PR merges cleanly (each run is a new file), and bounds each file. The directory path honors the book's location; the per-run split is the recorded deviation, not a silent one. The notes' own D15 reaches the same shape question and recommends deciding per repo — this is Vision's answer.
- **Status enum (D15, recommended): `pass | fail | flaky | quarantined`.** The book leaves the enum unstated; this is the obvious reading (per the notes), recorded here so the first record does not invent its own vocabulary. `quarantined` covers a run whose flakes were quarantined under the 24h SLA rather than fixed.
- **No cadence added.** The callout still says nothing beyond "every hardware smoke run." Vision's cadence remains: per-PR device runs where a PR needs one, plus the G2 real-shot smoke. No finding follows from the missing cadence — it is a book gap, not a repo defect.
- **One Vision extension needed (not a finding): the G2 smoke's rename evidence has no slot in the book's fields.** The G2 real-shot smoke is an operator paste of before/after SHA-256 over real shots in `Pictures/VE_TEST_S5` — the hashes ARE the evidence, and the v1.2 field list has no field for them. When the G2 run is recorded, record the eight v1.2 fields verbatim PLUS the rename evidence (before/after SHA-256) as run-specific evidence — e.g. an `evidence` object alongside the book fields. The exact key is Glenn's call; do not invent a book field. `cold_start_ms` / `peak_rss_mb` for that run are measured via ADB or recorded as null-with-reason if the run does not measure them — do not fabricate numbers to fill the fields.
- **Not filed as a finding:** the artifact is a device-run record, not code — same reasoning as QA11's C2. No code change exists to write from this VM, the G2 item already tracks the run, and v1.2 changes nothing about QA11-1 or the D11 requirement except completing it (field names superseded to the book's, file shape settled per the recommendation above). Filing would produce a PR plan with no diff.
- **D11 status:** superseded in its field-list half (the book now prints `timestamp_utc` + `suite_name`), refined in its shape half (one-file-per-run kept, directory moved to the book's `docs/qa/device_results/`). The D11 decision line in QA11 is updated by D15, not re-filed.

## C1 — QA-M14 callout UNCHANGED, QA11-1 stands (not re-filed)

- The QA-M14 callout is byte-identical to v1.1 — confirmed two ways: the raw extraction diff (`~/workspace/research_notes/qa-v12-diff/v11-v12.diff`, 26 lines) shows it only as diff context, and the v1.2 blob extraction carries the same callout text at lines 749–754 (`ActivityScenario.recreate()` + `StateRestorationTester`, `SavedStateHandle` / `rememberSaveable`, zero duplicate collectors).
- QA11-1 re-verified still live (not re-filed): zero `ActivityScenario` / `StateRestorationTester` / `.recreate()` / `SavedStateHandle` / `rememberSaveable` hits across `native/` + `app/lib/` + `packages/` (grep-verified at `4d08677`). All v1.1 caveats stand (callout, not a section; no example test body; no CI placement; no named screens; Pack 9 rather than Pack 3; decoder gains NO new row — still 20 rows, "20-row" verified 2× in the v1.2 blob text).
- v1.2 changes nothing about QA11-1's fix shape (recreate leg now under Robolectric; process-death leg after K2-2) or its PR plan. No new filing.

## C4 — 24-hour quarantine SLA PARTIALLY RESTORED (book corroborates flakes; D13 still the authority — boundary recorded)

- Verified from the PR #35 PDF blob: `"24 hour"` — **0 hits** in the v1.2 body; the number appears only as `"24 h"` — **1 hit**, the last line of the revised QA-M15 callout ("Fix or quarantine flakes within 24 h.", blob line 755). `"Zero Broken Windows"` — **0 hits**; `"Quarantine Policy"` — **0 hits**. The standalone callout is NOT restored. `"quarantine"` survives 4 lines total: the Pack 10 index line (:296), Pack 3 §3.2's "Flaky-Test Quarantine Rule" title (:326) and body (:329, "quarantine with an issue" — still no number), and the M15 callout (:755).
- **The exact boundary (D16):** the book can now be cited for the 24h **flake** SLA only — "fix or quarantine flakes within 24 h." D13 (keep 24h as a standing workspace rule) remains the authority for red builds generally; the book restored no general red-build policy and no standalone Quarantine Policy callout. Do not claim the book restored the Quarantine Policy — it did not.
- **The Pack 9 §9.1 Glenn line (PR-B "past that window") still needs the D13 citation, not the book.** PR-B is a red build handled as a bug, not a flake (QA11 C4) — the book's restored 24h-for-flakes does not cover it. The v1.1 notes correction stands: reword that line to cite the workspace rule (D13). This is a notes correction for the next notes pass, not a code finding.
- Vision's CI has no quarantine policy to change (only `python-app.yml`, verified by QA11 — zero quarantine/flake mentions beyond `flake8`). No finding filed: a partially restored book sentence is not a repo defect, and the rule survives as workspace practice for the general case.

## C5 — Test-Data Builders STILL DROPPED (D14 carried forward, no finding)

- Verified from the PR #35 PDF blob: `"make_user"` — **0 hits**; `"Test-Data Builders"` — **0 hits**. No fixture-factory pattern is named anywhere in v1.2. The regression stands for a second revision.
- The pattern is still in use in Vision — no adoption work needed: `tools/make_fixtures.py` has `build_jpeg()` (:37), `build_png()` (:190), `build_thumb_jpeg()` (:229), `build_mp4()` (:324) factory functions (re-verified at `4d08677`). **D14 (recorded): keep test-data builders as standing practice.** No finding follows.

## C6 / C7 / C8 / C9 — unchanged, stand as filed, NOT re-filed

- **C6 — Pack 3 §4 YAML starter still tag-pinned `@v4`.** Unchanged in v1.2 (verified in the blob: `checkout@v4` 1 line, `upload-artifact@v4` 1 line). The internal contradiction with Pack 9 §2's SHA-pinned template stands, resolved in favor of Pack 9 — QA10 book correction 1. Two patch revisions in a row have now left it untouched.
- **C7 — `--cov-fail-under=80` still printed as a hard gate in three places.** Unchanged (verified in the blob: `under=80` at lines 343, 361, 741 — Pack 3 §3.3 gate table, Pack 3 §4 starter, Pack 9 §2 template; the naive `cov-fail-under=80` grep returns 0 only because `pdftotext` breaks the token across lines, e.g. `--cov-fail-` / `under=80` — the token is present). The ratchet rule stands exactly as written (QAP-2); the book still presents 80 as a drop-in gate in the templates. Do not copy the templates verbatim.
- **C8 — Everything else unchanged.** Verified against the raw diff (26 lines): the ONLY content change is the Pack 9 p.1 right-callout revision; the footer line gains one trailing space (re-flow only, same class as v1.1's C3). Decoder still 20 rows, both CI templates byte-identical, four-pillar architecture untouched, Pack 10 index still "21 Pages Total", Packs 1–8 entire, Top 8 Golden Rules and Templates A–C still not reprinted (retained in notes §10.5/§10.6, still valid).
- **C9 — No other v1 correction is touched.** TQ-M1 (mutation lens), TQ-M12 (golden set / Recall@K), TQ-M13 (tool-call accuracy eval), TQ-M15 (coverage measurement) reproduced verbatim — LexiForge items, N/A for Vision. The v1 notes' standing corrections (SHA-pin resolution, 80% ratchet, Paparazzi 1.3.5 via the Graphics notes, k6 port warning, p95 template number) all still stand.

## C10 — NEW: title overstates the patch scope (book correction, not a finding)

- Verified from the PR #35 PDF blob metadata: Title `Testing & QA Master — Complete 10-Pack Masterbook (v1.2 Patched: Full QA-M14/QA-M15)`. "Full QA-M14/QA-M15" implies both callouts were completed; the diff shows only the QA-M15 callout changed (QA-M14 byte-identical, C1 above). The "Full" applies to M15 only.
- Record it so nobody cites the title as evidence that M14 was revised. Same class as the v1.1 metadata-only marker note. The PR retitle ("… (v1.2 Patched)") is correct and is the only place the revision is visible without `pdfinfo` — the title's overstatement lives in the PDF metadata, not the PR title.

## QA10-1/2/3 re-verified still live (not re-filed)

| Finding | Re-check at `4d08677` |
|---|---|
| QA10-1 manifest CSV exact-bytes golden (Dart + Python) | Still live: no exact 6-column header literal in `packages/rename_core/test/manifest_test.dart` (grep-verified); no exact-bytes assertion added anywhere. |
| QA10-2 TFLite eraser output-quality evaluation | Still live: `erase_service.dart:136` (and `:187`, second success path) still set `changed: true` unconditionally on the success path. Line-number correction vs QA11: the first site is `:136`, not `:137` (same head, verified by reading the file — QA11's `:137` was off by one). |
| QA10-3 Python suite never run shuffled | Still live: zero `pytest-randomly` / `randomly` hits in `tests/` + `.github/`. |

v1.2 changes nothing about any of the three — book-side only, as expected.

## PR #35 placement spot-check (v1.2 PDF in place — VERIFIED)

- Head `c89499f8ff3016da8ca53a6b66f806b192cd417d` (live `gh pr view`, 6 Dec 2026). Blob `docs/handbooks/testing_qa_complete_masterbook_v1_2.pdf` read from the PR head ref (fetch only, no checkout touched): **1,601,566 bytes — byte-size exact match to the v1.2 source file** (`~/workspace/user/files/testing_qa_master_complete_masterbook_v1_2_25_jlae.pdf`).
- `pdfinfo` on the PR-head blob: Title `Testing & QA Master — Complete 10-Pack Masterbook (v1.2 Patched: Full QA-M14/QA-M15)`, Author `Sovereign Engineering Masterbook Series`, Producer `pypdf`, **21 pages**, A4. No Subject / CreationDate / ModDate (unchanged from v1.1).
- Body text contains **zero** `"v1.2"` / `"Patched"` hits — the version marker exists ONLY in the metadata, exactly as the notes warned (same as v1.1). A reader holding printed pages cannot tell this is a revision. Mitigation is the PR retitle: PR #35's live title carries "(v1.2 Patched)" — correct, and the only place the revision is visible without `pdfinfo`.
- QA-M15 revised callout text present in the extracted body, wording as the notes record (modulo `pdftotext` spacing artifacts around commas and the JSON braces); QA-M14 callout byte-identical to v1.1 (diff context only).

## Decisions (Glenn's — none filed as findings)

- **D15 (Vision) — Adopt the v1.2 QA-M15 field list verbatim; keep one-file-per-run under `docs/qa/device_results/`.** Field list exactly as printed (`timestamp_utc`, `suite_name`, `device_model`, `android_api`, `git_sha`, `cold_start_ms`, `peak_rss_mb`, `status`); status enum `pass | fail | flaky | quarantined`; per-run files named `<timestamp_utc>_<suite_name>.json`. The G2 smoke record extends the format with its rename evidence (before/after SHA-256) as run-specific evidence — exact key is Glenn's call. Applies when the G2 real-shot smoke runs (Glenn-side); no diff exists to write from this VM.
- **D16 — Cite the book for the 24h flake SLA only.** v1.2 restores the number inside the QA-M15 callout ("Fix or quarantine flakes within 24 h"). D13 remains the authority for the general rule and for red builds (including PR-B). Do not claim the book restored the Quarantine Policy — it did not.
- **D17 — Delta track, not a full re-audit (this track).** One content change site; everything else byte-identical to v1.1. Scope executed as specified.
- **D11 (Vision, superseded in part) — QA-M15 format.** Field-list half superseded by the book's v1.2 list (names `timestamp_utc` / `suite_name` win over D11's `timestamp` / `test/suite_name`); shape half refined by D15 (one-file-per-run kept, directory moved to the book's `docs/qa/device_results/`).
- **D12 — QA-M14 shape for the LexiForge leg + Flutter leg.** Unchanged by v1.2; LexiForge leg is LexiForge's; Vision's Flutter rotation leg needs a source outside this set. Not Vision's call to settle here.
- **D13 — Keep the 24-hour quarantine SLA as a standing workspace rule.** v1.2 partially restores the number for flakes only; the general rule still rests on D13 alone. Do not cite the book for the general rule. (Notes §10.5/§10.6 Glenn line rewording still owed — see C4.)
- **D14 — Keep test-data builders as standing practice.** v1.2 drops the pattern for a second revision; it is sound and already in use in Vision (`tools/make_fixtures.py` `build_*` factories). No book citation needed.

## Book corrections recorded (do not copy the broken forms)

1. **C10 — the v1.2 title overstates the patch.** "Full QA-M14/QA-M15" with only M15 changed. Cite the diff, never the title, when describing what v1.2 revised.
2. **Version marker is metadata-only (again).** The strings "v1.2" and "Patched" appear nowhere in the v1.2 body text (0 hits, verified from the PR #35 blob). Cite the PR title or `pdfinfo`, never a body page, when identifying the revision.
3. **Pack 3 §4 `@v4` pins vs Pack 9 §2 SHA pins — still contradictory, still resolves in favor of Pack 9** (QA10 correction 1, unchanged by v1.2 — second revision in a row).
4. **`--cov-fail-under=80` is still printed as a drop-in hard gate in three places** — ratchet, never impose 80 (QAP-2, unchanged by v1.2). Note the verification trap: `pdftotext` breaks the token across lines (`--cov-fail-` / `under=80`), so a naive `cov-fail-under=80` grep returns 0 — grep `under=80` instead.
5. **QA-M15's `status` field has no enum in the book** — adopt `pass | fail | flaky | quarantined` (D15); do not invent a per-record vocabulary.
6. **The book's single accumulating file is a storage choice, not the format.** For Vision, one file per run under `docs/qa/device_results/` (D15) — the field list is adopted verbatim, the file shape is decided per repo.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

QA11-1 (rotation/config-change test — M14 unchanged in v1.2, still live), K1-1/K2-1 (rotation cancels mid-execute — code half of QA11-1), K2-2 (zero `SavedStateHandle` — code half of QA11-1), P5-2 (`am kill` process-death test never run — the device leg of QA11-1), QA10-1/2/3 (re-verified live above), QAD-1 (no widget tests — the Compose half of QA11-1 has no host until QAD-1 lands), QAD-3 (CI gate honesty — Pack 3 `@v4` vs Pack 9 SHA pins, C6), QAP-2 (coverage ratchet, C7), QAP-3 (parity probe unwired), G10-2 (visual regression), DF-1 (Dart manifest atomicity — distinct from QA10-1's golden half), SN-1, G10-1, PERF-1/2/3, MCP-1/3, FF10-1, FFM-1/2/3/4, CV10-1, CV11-1, LIC-1/2, MM-1/2, OSS11-1/2, QA12 — none (no new finding filed by this track).

## Open PRs at audit time (live `gh pr list`, 2026-12-06 ~11:10 CST)

| PR | Head | State |
|---|---|---|
| #14 Flutter rename integrity | `2e2ff1b` | CONFLICTING / DIRTY |
| #15 Flutter slideshow/manip | `3b6a3f4` | CONFLICTING / DIRTY |
| #16 native rename safety | `aeb5be2` | CONFLICTING / DIRTY |
| #26 fix(dart) MCP-1 | `751d089` | CONFLICTING / DIRTY |
| #27 fix(dart) FF10-1 | `21cd005` | CONFLICTING / DIRTY |
| #28 fix(dart) MCP-3 Dart | `ca41cab` | CONFLICTING / DIRTY |
| #29 feat(native) PERF-2 | `888f250` | CONFLICTING / DIRTY |
| #30 perf(viewer) PERF-4 | `236830a` | CONFLICTING / DIRTY |
| #32 perf(renamer) PERF-5 | `4d1aa36` | CONFLICTING / DIRTY |
| #35 Testing/QA 10-pack handbook docs (v1.2 Patched) | `c89499f` | MERGEABLE / UNSTABLE (CI fail, manifest-check pattern) |
| #36 Play Billing handbook docs | `d9d363e` | MERGEABLE / UNSTABLE |
| #37 OSS Licensing handbook docs (v1.1 Patched) | `a739cec` | MERGEABLE / UNSTABLE |
| #38 Multimedia handbook docs | `308842f` | MERGEABLE / UNSTABLE |
| #39 CV v1.1 handbook docs | `3cad387` | MERGEABLE / UNSTABLE |

Notes: nine code PRs, CONFLICTING/DIRTY (coordinator mid-rebase, heads unchanged since ~01:30 CST on 5 Dec). Five handbook PRs MERGEABLE/UNSTABLE. No QA12 finding exists to be covered by any open PR. The "ten code PRs" figure in older audit files is the corrected miscount (nine) — this track's table lists nine code PRs, verified live.

## Method note

- Read in full: QA notes Changelog v1.1 → v1.2 (lines 267–396) + Decisions D15–D17 (lines 2034–2061); QA11 findings in full; the 26-line raw extraction diff (`~/workspace/research_notes/qa-v12-diff/v11-v12.diff`).
- Every identifier cited above was grepped or read against the worktree before use. `erase_service.dart:125-145` and `:180-192` read (the two `changed: true` success paths). Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- PR #35's PDF verified from the PR head blob (`git fetch origin pull/35/head`, `git cat-file`, `pdfinfo`/`pdftotext`) — no checkout touched. Scratch extraction under `~/workspace/qa12-scratch/` removed after verification.
- The Python suite was NOT re-run for this track: nothing in this scope depends on test execution, and the QA audit already ran it read-only at this exact head (48 passed, 10.82s). No code, fixtures, or tests were edited; no clone/fetch/commit/push (one read-only `git fetch` of a PR head ref only).
- The `~/workspace/ve-audit-qa12-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
- Worktree clean at finish (0 modified files).
