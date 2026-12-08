# QA 10-Pack v1.1 Delta Audit — Vision-Engine (handbook lens)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-qa11-1` (detached at `4d08677`, read-only; no edits, commits, or pushes — clean at finish)
**Handbook:** `~/workspace/research_notes/qa-master-handbook-notes.md` (Changelog v1 → v1.1, lines 29–148, read in full; rest is background); source PDF in draft PR #35 (new head `7db9d6f`, MERGEABLE/UNSTABLE, CI fail — manifest-check pattern, coordinator's queue; not touched)
**Baseline:** QA 10-pack v1 audit `~/workspace/ve-audit-qa10-1-findings.md` (0/0/3 — QA10-1/2/3), read for dedup before filing. Dec-4 adversarial audit, FFmpeg+QA audit, Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors/Graphics/Dart findings — known, not re-read; nothing in this delta re-opens them.

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 1 MINOR.**
One new finding, and it exists only because v1.1 sources the prescription: the rotation-test gap was a recorded standing gap in the v1 audit precisely because no pack prescribed a rotation test — v1.1 now prescribes the exact test (QA-M14), and zero such tests exist. Everything else in the delta is book-side: the QA-M15 format is adopted as a recording shape (not filed — its artifact is a device-run record, Glenn-side), and the two dropped callouts are carried as workspace rules (D13/D14), not findings.

## New finding

### QA11-1 (MINOR) — No rotation / config-change test exists, now that the book prescribes the exact test (QA-M14)

**Rule:** Pack 9 p.1, QA-M14 callout (NEW in v1.1) — "Assert `ActivityScenario.recreate()` and Compose `StateRestorationTester` survive screen rotation, dark-mode flips, and process death via `SavedStateHandle` / `rememberSaveable` with zero duplicate collectors."

**Evidence:**
- Zero hits for every API in the callout across `native/` + `app/lib/` + `packages/`: `ActivityScenario`, `StateRestorationTester`, `.recreate()`, `SavedStateHandle`, `rememberSaveable` — all zero (grep-verified). Zero `recreate` hits of any form in those trees.
- Zero config-change coverage in tests, re-verified: `configChange` / `ConfigurationChanged` / orientation-change across `native/*/src/test/` + `app/test/` + `packages/*/test/` returns nothing. The only "orientation" hits in tests are EXIF metadata values (`ExifOpsTest.kt:66-72` `setOrientationWritesAndVerifies`, `ExifReaderTest.kt:51,75` — orientation as a file attribute, not a configuration change).
- The three native ViewModels take no `SavedStateHandle` — the K2-2 code gap, re-confirmed: `RenamerViewModel.kt:35` takes `filesDir` + backend/discovery factories only; `ViewerViewModel.kt:53` same shape; `MainViewModel.kt:29` takes `store: GrantStore` only. K2-2 (zero `SavedStateHandle` anywhere in native) is the code half; this finding is the test half. Distinct, both stand — the same split as DF-1 (atomicity) vs QA10-1 (golden).
- Flutter shell: zero `OrientationBuilder` / `MediaQuery.of…orientation` / `didChangeMetrics` hits in `app/lib/`. The book's shape is Android-native; the Flutter rotation leg needs a source outside this set (notes D12) — not filed here.
- All four API names verified REAL against Android Developers docs (search, 5 Dec 2026): `StateRestorationTester` (`androidx.compose.ui.test.junit4`, `emulateSavedInstanceStateRestore()`), `ActivityScenario.recreate()` (androidx.test core), `SavedStateHandle` (lifecycle-viewmodel), `rememberSaveable` (`androidx.compose.runtime.saveable`).
- Adjudication nuance the callout elides: the two tools test different layers. Per the `StateRestorationTester` KDoc, it round-trips only `rememberSaveable` local state — it does NOT restart the Activity and does NOT exercise ViewModel/`SavedStateHandle` integration. A complete QA11-1 test needs BOTH halves: `ActivityScenario.recreate()` for the Activity/ViewModel path, `StateRestorationTester` for the composable-local path. Do not file the test as one `StateRestorationTester` case and call the ViewModel leg covered.
- Severity is MINOR: test gap only. The live code defect underneath (rotation cancels mid-execute, K1-1/K2-1; process death loses state, K2-2/P5-2) is already filed — this finding adds the missing acceptance test, not a new defect. No wrong behavior is newly demonstrated.

**Fix shape:** two legs. (1) `recreate()` leg, landable now: Robolectric test launching `MainActivity` via `ActivityScenario`, setting a selection/grant, calling `recreate()`, asserting the selection survives with zero duplicate collectors (counting collector on the StateFlow). (2) Process-death leg, sequences AFTER K2-2: `StateRestorationTester.emulateSavedInstanceStateRestore()` on the renamer/viewer screens once `SavedStateHandle`/`rememberSaveable` exist — it fails until then by construction; land as failing-acceptance test or with the K2-2 fix, Glenn's call.

**PR plan (one line):** new `native/vision-app/src/test/…/RotationResilienceTest.kt` (Robolectric `ActivityScenario.recreate()` + `StateRestorationTester`, zero-duplicate-collector assertion) — recreate leg now, process-death leg with K2-2; laptop verify: `./gradlew :vision-app:testDebugUnitTest` on Glenn's laptop (no toolchain on this VM); merge criteria: recreate leg green, duplicate-collector count asserted == 1.

## C1 adjudication — QA-M14 (gap FIXED in-book, pattern adopted)

- The callout is real, the APIs are real, the placement is odd (Pack 9 flake triage rather than Pack 3 E2E/device — rotation is a Pack 3 topic), and the Pack 10 decoder gains NO new row (still 20 rows — "20-row strict-" / "20-row superset decoder" verified in the PR #35 PDF text). Pillar D unchanged.
- The LexiForge re-verification in the notes (zero hits at `20a91db`) is LexiForge's; the Vision re-verification above is this track's own: zero hits at `4d08677`.
- QA-M14 is the TEST shape for K2-2's fix, not a separate code defect — filed as QA11-1 (test half) above, not as a second code finding.
- The Sensors book's Pack 9 remains the closest device-QA shape for the run itself (notes) — the `am kill` process-death leg (P5-2) is still the device half of this, still Glenn-side.

## C2 adjudication — QA-M15 (gap FIXED in-book, format adopted, NOT filed)

- The six fields verified verbatim in the PR #35 PDF text: `device_model`, `android_api`, `git_sha`, `cold_start_ms`, `peak_rss_mb`, pass/fail evidence. The field list has NO timestamp and NO test/suite name — confirmed by reading the callout text, not assumed.
- The gap is still open in Vision: zero `cold_start_ms` / `device_model` / `peak_rss` / `coldStart` hits anywhere (`native/` + `app/` + `packages/` + `tools/` + `docs/` + `blueprints/`); no `*device*result*` / `*smoke*result*` file exists.
- **Adopted format (D11, Vision):** the six book fields + `timestamp` (ISO-8601 UTC) + `test/suite_name`. A result without a time field is unauditable across runs — the timestamp is not optional, it is the correction.
- **Application:** Vision's G2 real-shot smoke — the one remaining G2 item, Glenn-side operator paste of before/after SHA-256 over real shots in `Pictures/VE_TEST_S5` (`blueprints/standalone-v1/S5-DEVICE-RUNBOOK.md` records S5's results; there is no per-PR device-result format anywhere — the QA10 standing gap). When the run happens, record it in the D11 format.
- **Not filed as a finding:** the artifact is a device-run record, not code. No code change exists to write from this VM, and the G2 item already tracks the run. Filing would produce a PR plan with no diff. Storage place still open (D11): versioned JSON in-repo (`docs/device-results/`, one file per smoke run — recommended, so the record survives PR merges) vs PR-template checkbox vs device-results log. Glenn's call.
- Correction to the notes' LexiForge framing, Vision-side: the notes' D11 is written for LexiForge; the Vision adoption above is the same format with the same two added fields — the format is repo-agnostic, the storage decision is per-repo.

## C4 — 24-hour quarantine SLA DROPPED (book regression, carried as workspace rule D13)

- Verified from the PR #35 PDF text itself: `"24 hour"` — **0 hits** in the v1.1 body. `"quarantine"` survives 3 times, all without a number: the Pack 10 index line ("flaky-test quarantine…"), Pack 3 §3.2's "Flaky-Test Quarantine Rule" ("…or quarantine with an issue"), and the same rule's body text. The 24-hour number is gone from the book entirely.
- Vision's CI has no quarantine policy to drop: `.github/workflows/` contains only `python-app.yml`, and it has zero `quarantine` / `flake` / `flaky` mentions (the only "flake" hits are the `flake8` lint invocations). There is nothing in CI to change.
- **D13 (recorded): keep 24 hours as a standing workspace rule.** The loops already treat red builds as tracked bugs (PR-B is past the window and handled as a bug, not a flake), so the rule is live in practice. The book's silence does not repeal it — but do not cite the book for the number anymore.
- Consequence for the notes: the v1 notes' Pack 9 §9.1 Glenn line (PR-B "past that window") now cites a window that no longer exists in the book. The line needs rewording to cite the workspace rule (D13), not the book. Not a code finding; a notes correction for the next notes pass.
- No finding filed: a dropped book sentence is not a repo defect, and the rule survives as workspace practice.

## C5 — Test-data builders DROPPED (carried as standing practice D14)

- Verified from the PR #35 PDF text: `"make_user"` — **0 hits** in the v1.1 body. The factory-function pattern is gone entirely, no replacement anywhere.
- The pattern is already in use in Vision — no adoption work needed: `tools/make_fixtures.py` has `build_jpeg()` (:37), `build_png()` (:190), `build_thumb_jpeg()` (:229), `build_mp4()` (:324) factory functions. **D14 (recorded): keep test-data builders as standing practice.** No finding follows.

## C6 / C7 / C8 / C9 — unchanged, stand as filed, NOT re-filed

- **C6 — Pack 3 §4 YAML starter still tag-pinned `@v4`.** Unchanged in v1.1 (the 43-line diff touches no CI template). The internal contradiction with Pack 9 §2's SHA-pinned template stands, resolved in favor of Pack 9 — QA10 book correction 1. Pins re-verified by QA10 via `gh api`: checkout v4.2.2 `11bd71901bbe…`, upload-artifact v4.6.2 `ea165f8d65b6e…`.
- **C7 — `--cov-fail-under=80` still printed as a hard gate in three places.** Unchanged (Pack 3 §3.3 gate table, Pack 3 §4 starter, Pack 9 §2 template). The ratchet rule stands exactly as written (QAP-2); the book still presents 80 as a drop-in gate in the templates. Do not copy the templates verbatim.
- **C8 — Everything else unchanged.** Verified against the raw diff (`~/workspace/research_notes/qa-v11-diff/v1-v11.diff`, 43 lines): the ONLY content change is the Pack 9 p.1 callout swap (two callouts in, two out); the flake table is a re-flow only (same 5 rows, column widths shifted); the rest is a footer-spacing line. Decoder still 20 rows, both CI templates byte-identical, four-pillar architecture untouched, Pack 10 index still "21 Pages Total", Packs 1–8 entire, Top 8 Golden Rules and Templates A–C still not reprinted (retained in notes §10.5/§10.6, still valid).
- **C9 — No other v1 correction is touched.** TQ-M1 (mutation lens), TQ-M12 (golden set / Recall@K), TQ-M13 (tool-call accuracy eval), TQ-M15 (coverage measurement) reproduced verbatim — LexiForge items, N/A for Vision. The v1 notes' standing corrections (SHA-pin resolution, 80% ratchet, Paparazzi 1.3.5 via the Graphics notes, k6 port warning, p95 template number) all still stand.

## QA10-1/2/3 re-verified still live (not re-filed)

| Finding | Re-check at `4d08677` |
|---|---|
| QA10-1 manifest CSV exact-bytes golden (Dart + Python) | Still live: `grep -c` for the exact 6-column header literal in `packages/rename_core/test/manifest_test.dart` returns 0; no exact-bytes assertion added anywhere. |
| QA10-2 TFLite eraser output-quality evaluation | Still live: `erase_service.dart:137` still sets `changed: true` unconditionally on the success path. |
| QA10-3 Python suite never run shuffled | Still live: zero `pytest-randomly` / `randomly` hits in `tests/` + `.github/`. |

v1.1 changes nothing about any of the three — book-side only, as expected.

## PR #35 placement spot-check (v1.1 PDF in place — VERIFIED)

- Head `7db9d6fcb6b1f90e963d2c2b0703d33756680fac` (live `gh pr view`, 5 Dec 2026). Blob `docs/handbooks/testing_qa_complete_masterbook_v1_1.pdf` read from the PR head ref (fetch only, no checkout touched): **1,602,350 bytes — byte-size exact match to the v1.1 source file** (`~/workspace/user/files/testing_qa_complete_masterbook_v1_1.pdf`).
- `pdfinfo` on the PR-head blob: Title `Testing & QA Master — Complete 10-Pack Masterbook (v1.1 Patched: QA-M14 & QA-M15)`, Author `Sovereign Engineering Masterbook Series`, Producer `pypdf`, **21 pages**. No CreationDate/ModDate (unchanged from v1).
- Body text contains **zero** `"v1.1"` / `"Patched"` hits — the version marker exists ONLY in the metadata, exactly as the notes warned. A reader holding printed pages cannot tell this is a revision. Mitigation is the PR retitle: PR #35's live title carries "(v1.1 Patched)" — correct, and the only place the revision is visible without `pdfinfo`.
- QA-M14 + QA-M15 callout text present in the extracted body, wording as the notes record (modulo `pdftotext` spacing artifacts around commas).

## Decisions (Glenn's — none filed as findings)

- **D11 (Vision) — Adopt the QA-M15 device-result format, extended.** Six book fields + `timestamp` (ISO-8601 UTC, required) + `test/suite_name`. Apply to the G2 real-shot smoke when it runs. Storage place open: versioned JSON in-repo (`docs/device-results/`, one file per smoke run — recommended) vs PR-template checkbox vs device-results log.
- **D12 — QA-M14 shape for the LexiForge leg + Flutter leg.** LexiForge leg is LexiForge's. Vision's Flutter rotation leg needs a source outside this set (notes: Dart notes Pack 9) — the QA book's shape is Android-native and does not cover it. Not Vision's call to settle here.
- **D13 — Keep the 24-hour quarantine SLA as a standing workspace rule.** v1.1 dropped it (C4); the rule is live in practice and stays. Do not cite the book for the number anymore. (Notes §10.5/§10.6 Glenn line rewording noted under C4.)
- **D14 — Keep test-data builders as standing practice.** v1.1 dropped the pattern (C5); it is sound and already in use in Vision (`tools/make_fixtures.py` `build_*` factories). No book citation needed.

## Book corrections recorded (do not copy the broken forms)

1. **Version marker is metadata-only.** The strings "v1.1" and "Patched" appear nowhere in the v1.1 body text (0 hits, verified from the PR #35 blob). Cite the PR title or `pdfinfo`, never a body page, when identifying the revision.
2. **Pack 3 §4 `@v4` pins vs Pack 9 §2 SHA pins — still contradictory, still resolves in favor of Pack 9** (QA10 correction 1, unchanged by v1.1).
3. **`--cov-fail-under=80` is still printed as a drop-in hard gate in three places** — ratchet, never impose 80 (QAP-2, unchanged by v1.1).
4. **QA-M14's two tools test different layers** — `StateRestorationTester` round-trips only `rememberSaveable` local state; it does not restart the Activity or test ViewModel/`SavedStateHandle` integration. The callout lumps them; a complete test needs both halves (see QA11-1).
5. **QA-M15's six fields have no timestamp and no test/suite name** — adopt with both added (D11), or results are unauditable across runs.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

K1-1/K2-1 (rotation cancels mid-execute — code half of QA11-1), K2-2 (zero `SavedStateHandle` — code half of QA11-1), P5-2 (`am kill` process-death test never run — the device leg of QA11-1), QA10-1/2/3 (re-verified live above), QAD-1 (no widget tests — the Compose half of QA11-1 has no host until QAD-1 lands; the `ActivityScenario` leg can run under Robolectric without it), QAD-3 (CI gate honesty — Pack 3 `@v4` vs Pack 9 SHA pins, C6), QAP-2 (coverage ratchet, C7), QAP-3 (parity probe unwired), G10-2 (visual regression), DF-1 (Dart manifest atomicity — distinct from QA10-1's golden half), SN-1, G10-1, PERF-1/2/3, MCP-1/3, FF10-1, FFM-1/2/3/4, CV10-1, CV11-1, LIC-1/2, MM-1/2.

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~18:15 CST)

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
| #35 Testing/QA 10-pack handbook docs (v1.1 Patched) | `7db9d6f` | MERGEABLE / UNSTABLE (CI fail, manifest-check pattern) |
| #36 Play Billing handbook docs | `d9d363e` | MERGEABLE / UNSTABLE |
| #37 OSS Licensing handbook docs (v1.1 Patched) | `a739cec` | MERGEABLE / UNSTABLE |
| #38 Multimedia handbook docs | `308842f` | MERGEABLE / UNSTABLE |
| #39 CV v1.1 handbook docs | `3cad387` | MERGEABLE / UNSTABLE |

Notes: the ten code PRs are still CONFLICTING/DIRTY (coordinator mid-rebase, heads unchanged since ~01:30 CST). **#36's head moved since the Batch C check (`8015de3` → `d9d363e`)** — observed live, not adjudicated here (possible Play Billing v1.1 placement or coordinator rebase; the OSS v1.1 delta track owns the v1.1 placements). QA11-1 is covered by no open PR (verified: no open PR touches a rotation test or `SavedStateHandle`).

## Method note

- Read in full: QA notes Changelog v1 → v1.1 (lines 29–148) + Decisions D11–D14 (lines 1834–1867); QA10 findings in full; the 43-line raw extraction diff (`~/workspace/research_notes/qa-v11-diff/v1-v11.diff`).
- Every identifier cited above was grepped or read against the worktree before use. `RenamerViewModel.kt:35-41` read (constructor takes `filesDir` + factories, no `SavedStateHandle`). Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- PR #35's PDF verified from the PR head blob (`git fetch origin pull/35/head`, `git cat-file`, `pdfinfo`/`pdftotext`) — no checkout touched. Scratch extraction under `~/workspace/qa11-scratch/` removed after verification.
- The Python suite was NOT re-run for this track: nothing in this scope depends on test execution, and the QA10 audit already ran it read-only at this exact head (48 passed, 10.82s). No code, fixtures, or tests were edited; no clone/fetch/commit/push (one read-only `git fetch` of a PR head ref only).
- The `~/workspace/ve-audit-qa11-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
