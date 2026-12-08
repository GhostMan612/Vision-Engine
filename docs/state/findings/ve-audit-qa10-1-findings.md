# QA 10-Pack Audit — Vision-Engine (handbook lens)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-qa10-1` (detached at `4d08677`, read-only; no edits, commits, or pushes)
**Handbook:** `~/workspace/research_notes/qa-master-handbook-notes.md` (1,611 lines, read in full); source PDF `docs/handbooks/testing_qa_master_complete_masterbook_4_u7fo.pdf` (21 pp, undated)
**Baseline:** FFmpeg+QA audit `~/workspace/your_files/vision-engine-ffmpeg-qa-audit-2026-12-04.md` (verdict 0/2/12) — Packs 1–3 are unchanged from the 4-pack and were NOT re-audited; a Packs 1–3 item is filed here only if the baseline did not already file it. None was.
**Python suite (run read-only, this audit):** `48 passed in 10.82s` (`~/workspace/tmp/ve-venv/bin/python -m pytest -q tests/`, from the worktree) — suite green at `4d08677`.

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 3 MINOR.**
The three new findings are all test gaps on named functions with named missing cases — no live defect in shipped behavior was found in Packs 4–9. Every "absence" the book prescribes (property-test suite, mutation gate, fuzz harness, RAG evaluation, soak test) was judged against the no-inflation rule: a missing capability is filed ONLY where the book's rule names a defect in code that exists today or a concrete test gap on a named function. Three pass that bar; the rest are recorded as verified N/A, covered, or duplicates below.

## New findings

### QA10-1 (MINOR) — No golden pins the manifest CSV bytes (Dart + Python)

**Rule:** Pack 5 §5.2/§5.4 — golden-file testing pins the serialized output format byte-for-byte ("Normalize timestamps/UUIDs before diffing; review diffs in PRs"); the manifest is the undo record, and a format change breaks undo silently.

**Evidence:**
- Kotlin DOES pin its header literally: `native/vision-core/src/test/kotlin/com/visionengine/core/rename/ManifestTest.kt:20` (`headerIsSixColumnDartForm` asserts `csv.lines().first()` equals `"original_name,new_name,original_path,new_path,content_uri,status"`).
- Dart does NOT pin any exact bytes: `packages/rename_core/test/manifest_test.dart` is round-trip only (write → parse → assert fields), plus a substring check `contains('original_name,new_name')` in `app/test/templates_test.dart:80`. No manifest golden file exists in `packages/rename_core/test/golden/` (6 JSON files: `case_gate`, `collision_trio`, `empty_skip`, `leading_only`, `recursive`, `sort_determinism` — no CSV).
- Python does NOT pin exact bytes either: no assertion of the full header literal exists in `tests/*.py` (grep for `original_name,new_name,original_path` returns nothing); tests assert parsed rows (`tests/test_rename.py`, `tests/test_rename_safety.py:329` writes a bad 3-column header only to test validation).
- Live drift already exists and is unpinned: Python writes 5 columns, Dart/Kotlin write 6 (`content_uri`). It is tolerated today only because every parser is lenient — Dart maps columns by header name (`packages/rename_core/lib/src/manifest.dart:94-108`, missing fields default `''`), Kotlin proves the tolerance is tested (`ManifestTest.kt:81` `fiveColumnPythonFormParsesWithEmptyContentUri`, `:100` `reorderedHeaderStillMapsByName`). A writer+reader-consistent format change — header rename, column drop, delimiter change, status-vocabulary change — passes every test in Dart and Python silently, and the three implementations can drift further apart unnoticed.
- Not covered by any open PR: PR #14 touches `packages/rename_core/test/manifest_test.dart` and `packages/rename_core/lib/src/manifest.dart` but its diff adds no exact-byte assertion (verified via `gh pr diff 14`).

**Fix shape:** golden test asserting the exact `manifestToCsv` bytes for a fixed op set (Dart), exact `write_manifest` bytes for a fixed op set (Python), plus a cross-implementation golden (same input → same bytes in Dart and Kotlin, modulo the documented status vocabularies). This is distinct from QAP-3 (the parity probe exists but no test executes it — already filed, not re-filed here): QAP-3 is about executing the cross-implementation probe; this is about pinning the format bytes inside each implementation's own suite.

**PR plan (one line):** `packages/rename_core/test/manifest_test.dart` (add exact-bytes test) + `tests/test_rename.py` (add exact-bytes test) + optional `tools/parity_probe.py` golden; laptop verify: `dart test` in `packages/rename_core`, `pytest -q tests/`.

### QA10-2 (MINOR) — No evaluation of the on-device TFLite eraser's output quality

**Rule:** Pack 7 §7.1/§7.3 — an ML feature needs a golden evaluation set (fixed inputs + expected-output assertions) with a quality threshold; Pack 5 §5.1 — golden fixtures pin output shape.

**Evidence:**
- `changed: true` is unconditional on the success path: `app/lib/features/erase/erase_service.dart:137` sets `changed: true` in the receipt regardless of what the mask contains. A degenerate model (all-255 mask → output is the input re-encoded as PNG; all-0 mask → fully transparent) still reports `changed: true, verified: true`.
- The only real-model test runs the model but asserts no pixels: `app/integration_test/erase_device_test.dart:40-62` (`'real TFLite model erases on device'`) asserts `r.changed`, `r.verified`, `r.outPath` exists, and the source is untouched. Its fixture is `app/assets/fixtures/ve_plain.png` — a 16×16 RGB gradient (256 unique colors, corners `(0,0,128)` / `(240,0,128)` / `(0,240,128)` / `(240,240,128)`), i.e. a synthetic gradient with no person in it. A selfie segmenter on a person-less gradient proves nothing about segmentation quality.
- The test cannot distinguish model output from the heuristic fallback: `tfliteMask` silently falls back to `heuristicMask` (border flood-fill, `app/lib/features/erase/tflite_mask.dart:87`) in four places — interpreter null (`:24`), input/output shape mismatch (`:30`), input-length mismatch (`:34`), mask-dimension mismatch (`:71`) — and `heuristicMask` has zero tests (grep in `app/test/` + `app/integration_test/` returns nothing). If the model fails to load on the test device, the heuristic runs and the test still passes.
- What IS tested (and sound, not re-filed): the alpha plumbing is pixel-asserted with an injected half/half mask — `app/test/erase_service_test.dart:78-130` (`'on-device mask -> _edit.png alpha cutout, source byte-identical'`) asserts `outBytes[3] == 255` and `outBytes[(7*8+7)*4+3] == 0` — and the offline path never uploads (`:132`, `maskFn` returning null). The gap is strictly the MODEL's output quality, not the plumbing.
- Not covered by any open PR: PR #15 is slideshow/manip (no erase-eval change); no other open PR touches `erase_service.dart` or the erase integration test.

**Fix shape (no labeled data needed):** (1) derive `changed` from the mask instead of hard-coding `true` — e.g. `changed = mask.any((b) => b < 255)`; (2) add output-property assertions to the integration test for a fixed fixture — the output alpha channel must be non-degenerate (contains both 0 and 255) and the transparent-pixel fraction within a bounded range; (3) optionally pin the output PNG bytes for the pinned model version (`app/assets/models/selfie_segmenter.tflite`, 249,537 bytes). The fixture for a meaningful assertion needs a real person in frame — Glenn-side: a real photo (or a synthetic person silhouette the model demonstrably segments on the BLU B160V); do NOT assert quality against the current 16×16 gradient, which cannot segment by construction.

**PR plan (one line):** `app/lib/features/erase/erase_service.dart` (derive `changed` from the mask) + `app/integration_test/erase_device_test.dart` (alpha non-degeneracy assertions) + real-photo golden fixture (Glenn supplies); laptop/BLU verify: `flutter test integration_test/erase_device_test.dart` on device.

### QA10-3 (MINOR) — Python suite never run in shuffled order; order-independence unproven

**Rule:** Pack 9 §9.1 / decoder row 20 — "Hidden test-order coupling: add `pytest-randomly` + enforce single-OS CI"; the fix is a proof run, not a code change.

**Evidence:**
- Zero `pytest-randomly` / order-randomization hits anywhere in the repo (grep: `randomly`, `pytest-randomly` — none). The suite has never been run shuffled.
- No order coupling is evidenced — this is an unproven property, not a demonstrated break: all filesystem tests take `tmp_path` (verified by the QA audit), and the only shared fixture is `tests/test_benchmarks.py:51` (`thousand_file_dir`, module-scoped via `tmp_path_factory`, read-only usage by its two benchmark tests — low risk). No shared mutable state was found by reading the tests. But "likely independent" is not "proven independent", and order coupling is exactly the kind of rot that grows silently as the suite grows.
- Severity is MINOR and this is the lowest-priority finding: the fix is one dev-only plugin plus one run with a recorded seed. It is filed (rather than recorded as a note) because row 20 names the exact symptom and the exact fix, and the gap is a concrete test gap on a named suite — the same class as QAP-2/QAP-3.

**Fix shape:** add `pytest-randomly` (dev-only) and run `pytest -q tests/ -p randomly` once with the seed recorded; if it passes, keep the flag in the CI Python install (CI currently installs flake8 + pytest only — workflow change is Glenn's browser route, token-blocked here). If the shuffled run fails, the failing test pair is the finding.

**PR plan (one line):** dev-dependency + one shuffled run with recorded seed; laptop/VM verify: `pytest -q tests/ -p randomly` in the worktree venv.

## Verified N/A, covered, and duplicates (not findings)

### Pack 4 — Property-based, fuzz, mutation

| Item | Verdict |
|---|---|
| Property-based testing absent | **Considered, not filed.** Zero `hypothesis` / `given(` / `strategies` in Python tests; zero `kotest`/`jqwik`/`pitest`/`mutmut`/fuzz tooling in Dart/Kotlin (grep-verified). But the concrete missing cases are QAP-1's: `strip_leading_prefix` case-fold family (`ß` covered, `ﬀ`/`İ` not) is exactly QAP-1's parametrize gap, already filed. Property generation is a DISTINCT mechanism from QAP-1's parametrize tables, but it would file the same missing cases — filing it again would double-file QAP-1. For `build_plan`, the 9-case `tools/golden_cases.json` corpus enumerates the chain/collision families by hand; no live defect was found by reading that property tests would have caught (NFC-vs-NFD filename pairs are distinct byte strings, not a collision). PBT adoption is a capability decision, Glenn's call. |
| Mutation testing absent | **Spec note, not a finding.** No live mutant was demonstrated by reading. Two tests were checked against inversion and both kill their mutant: `tests/test_rename.py` dry-run manifest test asserts `status == "planned"` (would fail if `write_manifest` stamped `"renamed"`), and `tests/test_rename_safety.py:180` `test_recursive_dangling_symlink_destination_is_collision` fails if the collision check is removed. The suite's mutant-killing at the Python level looks sound on the sampled paths. |
| Fuzzing absent | **N/A.** No parser takes untrusted input without a harness beyond the manifest CSV parser, which is lenient by design (missing fields default to `''` — DF-1's finding, already filed; Pack 4's fuzz prescription for `parseManifestCsv` names no input family DF-1 does not already cover). No GPX parser exists; EXIF reading is via platform APIs, not a hand-rolled parser. |

### Pack 5 — Snapshot, visual regression, golden files

| Item | Verdict |
|---|---|
| Manifest CSV golden | **QA10-1** (above). |
| F2 rename shape golden fit | **Covered.** F2 regression tests exist (`tests/test_rename_safety.py:148` `test_symlinks_are_not_sources_or_destinations`, `:180` `test_recursive_dangling_symlink_destination_is_collision`) + the 9-case `tools/golden_cases.json` corpus + `packages/rename_core/test/golden/` (6 JSON files) + `native/vision-core/src/test/resources/golden/` (9 JSON files, loaded by `GoldenReplayTest`) + `packages/metadata_core/test/golden_test.dart`. Pack 5's golden-file fit for F2 is satisfied. |
| Visual regression | **DUPLICATE of G10-2** (Paparazzi + `matchesGoldenFile`, already filed). Pack 5's snapshot half is the same prescription. |

### Pack 6 — Async, concurrency, race, stress

| Item | Verdict |
|---|---|
| Concurrent `loadMore` / `loadPage` race | **Covered — guard + test both exist.** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt` (real path; the brief's `vision-android` path was stale): `loadMore` early-returns on `_loading`, cancels `loadJob`, and every publish point is generation-gated (`if (generation == loadGeneration)` before appending records, setting errors, and `loadedCount += published`). A real interleaving test exists: `ViewerViewModelTest.kt` (~:423, `jobA`/`jobB` slow-vs-fast pipelines) asserts only the fast folder's records survive (1 record, `"fast_a.jpg"`) and loading clears. |
| Concurrent thumbnail fetches racing the cache | **C-M9's test half, already filed.** `ThumbnailCache` is a plain `HashMap` + `MutableList` (`native/vision-core/src/main/kotlin/com/visionengine/core/Cache.kt`); `CacheTest.kt` has zero `Thread`/`Future`/concurrent tests (grep-verified). The Pack 6 barrier test for the cache is the test half of C-M9's fix, not a new finding. |
| Python concurrency | **N/A by design.** The renamer is single-threaded; no test for parallel renames exists because there is no parallel path. |
| Stress / soak for the cache | **No added shape.** Eviction is unit-tested on both bounds (`CacheTest.kt`: `evictsLeastRecentlyUsedPastMaxEntries`, `evictsPastByteBudget`); a soak asserting bounded cache size after N page loads would restate those tests. |
| Rename execute load test (1,000-file batch end-to-end) | **PERF-3 extension note, not a finding.** PERF-3 benchmarks `build_plan` only (`tests/test_benchmarks.py`: `test_benchmark_build_plan`, `test_benchmark_manifest_verify`); execute timing is filesystem-bound (sequential `os.replace` per file, no algorithmic complexity to regress). If Glenn wants it, it extends PERF-3, it does not file as a new defect. |

### Pack 7 — AI, RAG, agent evaluation

| Item | Verdict |
|---|---|
| Eraser evaluation | **QA10-2** (above). |
| Recall@K / RAG evaluation | **N/A — no retrieval exists.** Zero `sqlite-vec` / `embedding` / `retriev` hits in `app/lib/` + `packages/*/lib/` (grep-verified this audit); zero `sqlite3` in `tools/` and no Room/SQLite in native (Perf/MCP audit, re-confirmed by the same greps). There is nothing to rank and nothing to recall. Do NOT file. |
| `tools/golden_cases.json` "symlinks" claim | **Book/audit correction, verified live.** The Perf/MCP audit claimed `"symlinks": {}` is empty in all 9 cases. WRONG: case 9 `symlink_destination` (added by PR #13, `b2f3503`, the only commit touching the file) has `{'A.jpg': 'missing-dest', 'IMG_link.jpg': 'IMG_A.jpg'}`, `planned: []`, 1 collision (`IMG_A.jpg -> A.jpg (target exists)`), `skippedSymlink: 2`. Cases 1–8 have empty symlinks; case 9 does not. QAP-3 still stands (no test executes the probe). |

### Pack 8 — Performance, load, soak

| Item | Verdict |
|---|---|
| Soak test (sustained scroll / repeated page loads, bounded memory) | **No distinct shape beyond existing coverage.** PERF-1 (baseline) + PERF-3 (benchmarks, Python half merged as #33) + G10-1 (JankStats) cover measurement; the cache's boundedness is unit-tested (`CacheTest` eviction tests above); P8-2's LMK angle is the process-death/`am kill` leg, which is a device-run gap (see Standing gaps), not a soak-test gap. |
| Execute-side load test | **PERF-3 extension note** (see Pack 6 row above). |
| PERF-1 / PERF-3 / G10-1 | **Not re-filed.** Judged explicitly: Pack 8 adds no distinct measurement or soak shape beyond them. |

### Pack 9 — Flaky triage, coverage, quality CI

| Item | Verdict |
|---|---|
| Flaky-test triage | **No concrete unhandled flake found.** The one `Thread.sleep` in tests (`ViewerViewModelTest.kt:71`, inside the fake pipeline's worker-thread delay — verified low-risk in the Dec-4 audit) and the 7 `waitUntil(5_000)` sites (QAP-4's record) were inspected; neither is a test depending on wall-clock timing with no tolerance. "No triage process" is process, not code — not filed. |
| Coverage strategy | **MATCH.** Pack 9's prescription (ratchet from a measured baseline, report-only first) matches QAP-2's fix shape exactly. QAP-2 already filed; no refinement needed. |
| Quality CI / SHA pins | **QAD-3's fix-shape input, pins re-verified live this audit via `gh api`:** `actions/checkout` v4.2.2 = `11bd71901bbe5b1630ceea73d27597364c9af683` ("Prepare 4.2.2 Release (#1953)"); `actions/upload-artifact` v4.6.2 = `ea165f8d65b6e75b540449e92b4886f43607fa02`. These are the pins to use in the QAD-3 draft. Pack 9 §2's template is the FIRST CI template in any handbook SHA-pinned as printed. |
| Internal contradiction (Pack 3 §4 tag-pinned `@v4` vs Pack 9 §2 SHA-pinned) | **Book correction, not a repo finding.** Resolves in favor of Pack 9 (SHA pins above). |

### Pack 10 — Revised gallery (20-row superset decoder)

- **Superset claim VERIFIED:** all 13 original rows are present (rows 1–13 in notes §10.3 match the 4-pack; the FFmpeg+QA audit cites rows 5, 10, 11, 12, 13 explicitly and the remaining rows' wording matches the 4-pack record) + 7 new rows (14–20). No regression.
- **New rows adjudicated one by one:**

| Row | Prescription | Verdict |
|---|---|---|
| 14 | Mutation + property tests | Considered, no finding (Pack 4 rows above). |
| 15 | Paparazzi / visual diffs | **DUPLICATE of G10-2.** |
| 16 | Single-slot guard fails under real load → Barrier/TSan | No new finding: maps to QAD-1 (no widget tests to host a guard test) + C-M9 (cache race). |
| 17 | RAG Recall@5 | **N/A** (no retrieval — Pack 7 row above). |
| 18 | k6 p95 + tracemalloc soak | No new finding (Pack 8 rows above). Note: Pack 8's `p95 < 150 ms` and k6 port `8000` are template numbers/placeholders, not repo measurements. |
| 19 | Live internet flakes → pytest-socket/MSW | **N/A.** Zero live-network tests exist (grep for `http://`/`https://` in `tests/` + `app/test/` + `packages/*/test/` + `native/*/src/test/` returns only the `eraser.example` placeholder and localhost). Nothing to flake. |
| 20 | Hidden order coupling → pytest-randomly + SHA CI | **QA10-3** (shuffled run) + QAD-3 (SHA pins, verified above). |

- **Top 8 Golden Rules and Templates A–C:** NOT reprinted in the 10-pack; retained in notes §10.5/§10.6 and still valid. Template B (hermetic integration) checked against `ThumbsDeviceTest` (`native/vision-android/src/androidTest/kotlin/com/visionengine/android/thumbs/ThumbsDeviceTest.kt`, `@RunWith(AndroidJUnit4::class)`, real decoders per the QA audit) — holds.

## Standing gaps with no source in any pack (recorded, not filed)

- **Rotation / config-change testing — still zero coverage.** Grep for `recreate()` / `configChange` / `ConfigurationChanged` / orientation-change across `native/*/src/test/` + `app/test/` + `packages/*/test/` returns nothing. The code gap is K1-1/K2-1 (rotation cancels mid-execute, already filed); the process-death leg is P5-2 (`am kill` test never run). No handbook pack in this 10-pack sources a rotation-test prescription.
- **Device-result recording — no format exists.** Grep for `device result` / `device-result` / `device check` across `docs/` + `blueprints/` returns nothing. The S5 runbook records S5's results; there is no per-PR device-result format anywhere. (QA-M15 analog in the LexiForge QA audit's numbering — process gap, not a finding.)
- **G2's remaining item (real-shot read-only smoke) — still Glenn-side, still open.** It is the live device leg for the viewer; recorded, not re-filed.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

QAD-2 (cloud-erase HTTP contract), QAD-4 (main not branch-protected), QAP-1 (parametrize gap — see Pack 4), QAP-2 (coverage ratchet — matches Pack 9), QAP-3 (parity probe unwired — stands), QAP-4 (`waitUntil` sites), QAP-5 (ADB smoke shape), QAP-6, QAD-1 (no widget tests), QAD-3 (CI gate honesty — pins verified above), FFM-1/2/3/4, K3-3 (Python-only CI), K3-6 (zero `runTest`/Turbine — re-verified: 0 `runTest` hits in `native/`), K1-1/K2-1 (rotation cancels mid-execute), C-M9 (ThumbnailCache thread-safety — test half still missing, see Pack 6), PERF-1/2/3/4/5, MCP-1, MCP-3, FF10-1, SN-1, G-1/G-2/G-3, G10-1/G10-2, DF-1 (Dart manifest writes direct/non-atomic — QA10-1 is the golden half, DF-1 is the atomicity half; distinct, both stand), DF-2, DF-3.

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~01:30 CST)

All ten open PRs are **CONFLICTING / DIRTY** except #35 (MERGEABLE, UNSTABLE) — the reconciliation coordinator is mid-rebase (heads match the last check; only the merge state changed):

| PR | Head | State |
|---|---|---|
| #14 Flutter rename integrity | `2e2ff1b` | CONFLICTING |
| #15 Flutter slideshow/manip | `3b6a3f4` | CONFLICTING |
| #16 native rename safety | `aeb5be2` | CONFLICTING |
| #26 fix(dart) MCP-1 | `751d089` | CONFLICTING |
| #27 fix(dart) FF10-1 | `21cd005` | CONFLICTING |
| #28 fix(dart) MCP-3 Dart | `ca41cab` | CONFLICTING |
| #29 feat(native) PERF-2 | `888f250` | CONFLICTING |
| #30 perf(viewer) PERF-4 | `236830a` | CONFLICTING |
| #32 perf(renamer) PERF-5 | `4d1aa36` | CONFLICTING |
| #35 Testing/QA 10-pack handbook docs | `de91f84` | MERGEABLE, UNSTABLE (CI fail, manifest-check pattern) |

None of QA10-1/2/3 is covered by any of these PRs (verified: #14's diff adds no manifest exact-byte golden; #15 touches no erase-eval code; #26–#32 are MCP/PERF, unrelated).

## Book corrections recorded (do not copy the broken forms)

1. Pack 3 §4's CI starter is tag-pinned (`@v4`); Pack 9 §2's template is SHA-pinned. Resolves in favor of Pack 9. Pins verified live: checkout `11bd71901bbe…` (v4.2.2), upload-artifact `ea165f8d65b6e…` (v4.6.2), both 19 Mar 2025.
2. Perf/MCP audit's claim that `tools/golden_cases.json` has `"symlinks": {}` empty in all 9 cases is WRONG — case 9 `symlink_destination` has non-empty symlinks (verified by reading the file this audit).
3. The Pack 10 decoder is a strict superset — 13 original rows preserved + 7 new, no regression (verified against the FFmpeg+QA audit's record).
4. Pack 8's `p95 < 150 ms` and k6 port `8000` are template numbers/placeholders, not measurements of this repo.

## Method note

- Read in full: QA 10-pack notes (1,611 lines), FFmpeg+QA audit report, Dec-4 adversarial audit, Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack consolidated report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings.
- Every identifier cited above was grepped against the worktree before use. Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- Python suite run read-only from the worktree (hermetic, `tmp_path`-based): 48 passed, 10.82s. No code, fixtures, or tests were edited; no clone/fetch/commit/push.
- The `~/workspace/ve-audit-qa10-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit.
