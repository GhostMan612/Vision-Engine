# Vision-Engine QA / test-discipline audit — Python + native Kotlin track (2026-12-04)

**Head:** main `b5d0af0` ("docs: reconcile audit 2026-12-04 (S5 merged, MP8, counts, B160V) (#18)")
**Lens:** Testing & QA Master Handbook notes, `~/workspace/research_notes/qa-master-handbook-notes.md` (627 lines, undated; Pack 1 pyramid/AAA/fakes/boundary matrix/runTest, Pack 2 hermetic integration/Turbine/MockWebServer/real SQLite, Pack 3 testTag/waitUntil/ADB smoke/CI gates, Pack 4 gallery + 13-row decoder + Top 8 Golden Rules).
**Method:** read-only. Worktree `~/workspace/ve-audit-qa-1` (detached at `b5d0af0`). No file modified, nothing cloned/fetched/pushed. (Running pytest created `__pycache__` dirs; removed before finishing — `git status` clean.)
**Scope:** Python + native Kotlin tests only. The Flutter/Dart test suite is the sibling QA track (ve-audit-qa-2); do not duplicate its scope.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 6 MINOR new findings.** Plus 2 verified-fixed stale claims, 2 duplicates confirmed still present, and 0 findings covered by open PRs #14–#19.

## Baseline (counts, not vibes — all measured at `b5d0af0`)

- **Python suite: 44 passed in 0.91 s** (`~/workspace/tmp/ve-venv/bin/python -m pytest tests/ -q`, pytest 9.2.0). 3 test files: `tests/test_rename.py`, `tests/test_rename_safety.py`, `tests/test_reference_gate.py`. flake8 hard gate (E9,F63,F7,F82,F401) clean: 0 errors.
- **Native @Test count re-verified by grep: 277 = 104 core + 85 android unit + 71 app unit + 17 instrumented.** Exactly matches the Dec-4 audit count. 36 `*Test.kt` files (38 paths matched the `src/*Test*` glob — the other 2 are test doubles: `FakeRenameBackend.kt` and one helper).
- **Zero MockK / Mockito / `mock(` in native tests.** Fake-first holds: `FakeRenameBackend`, fakes in `UriPipelineTest`, `ViewerScreenTest`, `ViewerViewModelTest`.
- **Zero `runTest` / Turbine / `StandardTestDispatcher` / `kotlinx-coroutines-test`** anywhere in `native/` (code or tests) — K3-6 still true (see Duplicates).
- **One `Thread.sleep` in tests:** `ViewerViewModelTest.kt:71`, inside the fake pipeline's `thumbnailFor` delay (see Verified sound).
- **No coverage config exists:** no `.coveragerc`, `pyproject.toml`, `setup.cfg`, `tox.ini`, `pytest.ini`, or `conftest.py` anywhere in the repo. No `pytest-randomly`, no `pytest-cov` in the venv (pytest 9.2.0 + flake8 7.5.0 only).
- **CI is a single workflow, `python-app.yml` only** (K3-3 still true — see Duplicates). It runs flake8 (hard E9/F63/F7/F82/F401 + exit-zero warnings), `py_compile`, `pytest -q tests/`, and the reference-manifest verify step. No `continue-on-error`, no `|| true` — the Python gate is honest. It installs `flake8 pytest` **unpinned** (F5 leftover, already known open item).

## Pyramid verdict (Pack 1 §1.1, 70/20/10)

The pyramid is **bottom-heavy and healthy**, not inverted. 44 millisecond Python tests + 260 JVM unit tests underneath 17 instrumented tests and a manual Glenn-side device smoke (G2 real-shot smoke). The device pass confirms rather than discovers for the thumbnail path: `PhotoThumbsTest` (Robolectric, real `BitmapFactory` decode) covers decode + orientation with fixtures, and `ThumbsDeviceTest` covers the same on device. The named thin areas are QAP-6 (debug overlay, zero tests), QAP-4 (Compose UI tests, brittle selectors), and QAP-3 (parity probe, unwired) — not a structural inversion.

## New findings

### QAP-1 — MINOR — Zero `@pytest.mark.parametrize` anywhere: no boundary matrix in the Python suite

- **Files:** `tests/test_rename.py`, `tests/test_rename_safety.py` — `grep -rn "parametrize" tests/` returns **0 hits** across all 44 tests.
- **Handbook rule:** Pack 1 §1.3 boundary matrix + Pack 4 decoder row 5 — "Edge-case crashes (`""`, `0`, `../`, Unicode) slip past: add a `@pytest.mark.parametrize` boundary matrix." Always cover `0`, `-1`, `""`, `null`, max-size, Unicode & `../`.
- **Evidence:** the suite tests edge cases one-by-one with individually named tests — and the cases it covers are good (ß case-fold at `test_rename_safety.py:265-269`, empty prefix at `:255`, dangling symlinks at `:148,180`, recursive staying files at `:168`). But there is no parametrized table anywhere, so each new edge case costs a whole new test function and the input *family* is never enumerated in one place. The functions a matrix fits best are exactly the renamer's validators: `strip_leading_prefix` (prefix × case-sensitivity × fold family — the single ß test covers one fold; `ﬀ`, `İ`, and other length-changing folds are untested), filename safety / path traversal, and the exit-code rows.
- **Why MINOR, not MAJOR:** the edge cases that exist are tested and pass; the gap is systematic coverage of the input family, not a missing specific case. Nothing is known-broken.
- **Fix shape:** convert the one-off edge tests into `@pytest.mark.parametrize` tables — `strip_leading_prefix` (prefix, input, case_sensitive, expected), exit codes (target state → code), and the symlink family. Template A (Pack 4 §3) is the prompt shape. No new dependency (stdlib pytest already parametrizes).
- **PR plan:** one PR, `test(python): parametrize renamer boundary matrices` — `tests/test_rename.py`, `tests/test_rename_safety.py` only. Laptop verify: `pytest -q tests/` (44 → more, still <2 s) + flake8. **Not covered by any open PR** (PRs #14/#15 are Dart, #16 is native Kotlin, #17/#19 docs — none touch `tests/`).

### QAP-2 — MINOR — No coverage measured anywhere; `tools/` scripts at 0–26%

- **Files:** no coverage config, no `--cov` step in `.github/workflows/python-app.yml`, no `pytest-cov`/`coverage` in the venv.
- **Handbook rule:** Pack 3 §3.3 — Unit + Coverage gate (`pytest --cov=src --cov-fail-under=80`). **Per the audit brief, `--cov-fail-under=80` is aspirational — ratchet, don't impose.** This finding is NOT "coverage < 80%": the core renamer is at 87%, above the aspirational floor. The finding is that coverage is never measured, so regressions in coverage are invisible.
- **Evidence (measured for this audit with `coverage.py`, installed in the scratch venv only; `COVERAGE_FILE` pointed at `/tmp`, worktree untouched):**

  | File | Stmts | Cover | Biggest gaps |
  |---|---|---|---|
  | `rename_camera_prefixes.py` | 307 | **87%** | `main()` error paths: 498–523, 536–556 (manifest-write `OSError` paths, execute error branches) |
  | `rename_min.py` | 85 | **76%** | symlink branches, `OSError` paths (43–45, 57–59, 80–88) |
  | `tools/verify_reference.py` | 50 | 66% | error/edge branches |
  | `tools/make_reference_manifest.py` | 58 | 26% | generator paths (38–59, 73, 77–110) |
  | `tools/make_fixtures.py` | 255 | **0%** | entire file (fixture generator, never imported by a test) |
  | `tools/parity_probe.py` | 135 | **0%** | entire file (needs Dart to execute — structural, see QAP-3) |
  | TOTAL | 890 | 43% | dominated by the untested `tools/` scripts |

- **Fix shape (ratchet):** (1) measure first, report-only — add `pip install coverage` + `pytest --cov` report step to CI (informational, no fail-under yet); (2) record the baseline (core renamer ~85%); (3) set `--cov-fail-under` at the measured floor and raise it per PR. Exclude `parity_probe.py` from the floor (its 0% is structural — it shells to Dart) or cover its pure functions separately. The workflow-file change needs Glenn's browser (token cannot touch `.github/workflows/*`); the measurement itself can land as a docs/CI draft.
- **PR plan:** one PR (CI draft for the browser route) + one test PR covering the `main()` error paths in `rename_camera_prefixes.py` (manifest-write failure, execute `OSError`). Laptop verify: `pytest -q tests/` + `coverage report`. **Not covered by any open PR.**

### QAP-3 — MINOR — Parity probe has no automated execution: F5 remainder (probe unwired into any test or CI job)

- **Files:** `tools/parity_probe.py` (135 stmts), `tools/golden_cases.json` (9 cases, added by merged PR #13).
- **Handbook rule:** Pack 2 §2.1 hermetic integration + Pack 3 §3.1 gate pipeline (Stage 1: contract checks run on every PR). A cross-implementation comparison that only runs when someone remembers to run it is not a gate.
- **Evidence:** no test references the probe (`grep -rn "parity_probe\|golden_cases" tests/` returns zero hits outside the probe itself), and CI runs only `pytest -q tests/` (`python-app.yml` — no probe step, no fixture-regen step). The probe runs manually on Glenn's host with Dart on PATH (`tools/parity_probe.py:13` documents a Windows venv path). F5 was "CI runs pytest only (parity probe, reference check, fixture regen unwired)" — merged PR #12 fixed the reference-check half (the verify step is in CI); the parity-probe half and the fixture-regen half (`tools/make_fixtures.py`, 0% coverage, never run by CI) are still open. This is the F5 remainder, not a re-file of F5: the reference half is done, these two halves are not.
- **Fix shape:** (1) a host-side test that replays `golden_cases.json` through the Python side of each case (`build_plan` → assert expected plan) with no Dart needed — that pins the Python half in the suite; (2) a CI step draft (browser route) that runs the full probe where Dart is available, or at minimum asserts `golden_cases.json` is current. The Dart-side execute comparison and the `RenameEntry` symlink field are the known F6-remainder content work (see Remaining work in the parent context) — this finding is only the *execution wiring*, not that content.
- **PR plan:** one PR, `test(python): golden-case replay test for the parity probe` — new `tests/test_parity.py` + `golden_cases.json` freshness check. Laptop verify: `pytest -q tests/` + manual `python tools/parity_probe.py` on the host with Dart. **Not covered by any open PR.**

### QAP-4 — MINOR — Native Compose UI tests query by copy text: zero `testTag` hooks (77 `onNodeWithText` queries)

- **Files:** `native/vision-app/src/test/kotlin/com/visionengine/app/AppRootTest.kt`, `.../renamer/RenamerScreenTest.kt`, `.../viewer/ViewerScreenTest.kt` — **77** `onNodeWithText` / `onAllNodesWithText` queries across the three files; **0** `testTag` in any native main code (`grep -rn "testTag" native/*/src/main` returns 0).
- **Handbook rule:** Pack 3 §3.2 "Stable selectors beat brittle text" + Pack 4 decoder row 11 — "UI test breaks whenever button text or layout shifts: query by `Modifier.testTag` / `getByTestId` + `waitUntil`."
- **Evidence:** the tests assert user-visible copy verbatim — `"Vision Engine"`, `"Native foundation ready"`, `"No folders yet — pick a folder to begin"`, `"Vision lost access to Pictures."`, `"Re-pick"`, `"Selected"`, filenames (`"IMG_b.jpg"`, `"VID_a.mp4"`). Any copy edit to those strings breaks the suite, and `onNodeWithText` requires exactly one matching node (a known gotcha from the Dec-4 audit). The waiting half of Pack 3 §3.2 IS honored — `waitUntil(5_000)` is used correctly at 7 sites (RenamerScreenTest ×4, ViewerScreenTest ×3) — only the selector half is missing.
- **Why MINOR, not MAJOR:** the tests pass today; brittleness only bites on copy edits. Nothing is flaky right now.
- **Fix shape:** add `Modifier.testTag("...")` to the stable nodes (nav tabs, buttons, status text, grant-lost banner) in `AppRoot` / `RenamerScreen` / `ViewerScreen`, and switch the 77 queries to `onNodeWithTag`. Template: Pack 3 §3.2's `saveButtonPersistsNote` shape.
- **PR plan:** one PR, `test(native): stable testTag hooks for Compose UI tests` — 3 screen files + 3 test files. Laptop verify: full Gradle gate (`:vision-app:testDebugUnitTest`). **Not covered by any open PR** (PR #16 touches `RenamerScreen.kt` but adds no testTag; the Flutter `testTag`/`Key` gaps are the sibling track's scope — do not duplicate).
- **Note for the parent:** IndiOSINT's reconciliation already did this exact fix (PR-35 C7 testTags in that repo) — same pattern, proven shape.

### QAP-5 — MINOR — No scripted ADB smoke gate: install + cold launch + logcat FATAL check exists nowhere

- **Files:** `tools/smoke_checklist.ps1` (only queries the debug-overlay checklist via `adb shell content query` — it does not install, launch, or check logcat); `grep -rln "am start\|logcat" tools/ docs/ blueprints/` finds only prose in `docs/parity-mp8.md`.
- **Handbook rule:** Pack 3 §3.2 ADB smoke gate + Golden Rule 8 — "Smoke Real Hardware: verify signed release APKs on device via ADB before tagging." The handbook prints the exact script shape (install `-r`, `am start -W`, fail on `FATAL EXCEPTION` in logcat).
- **Evidence:** no script in the repo installs an APK, cold-launches it, or fails on a logcat FATAL. Device checks are Glenn-side manual runs (S4/S5 evidence, G2 real-shot smoke) — they happen, but they are not repeatable or scripted, and nothing fails a release automatically on a cold-start crash. (The handbook's `sleep 3` is shell sleep, not test sleep — it does not violate Golden Rule 2 — but it is a fixed wait that will flake on a slow cold start; `waitUntil` on logcat output would be the honest version.)
- **Relationship to K3-9 — RELATED, NOT DUPLICATE:** K3-9 (Kotlin audit) filed the *documented legs* gap — cold start, rotation, background return missing as runbook prose (docs-only PR). This finding is the *executable* gate — a script that runs the install + launch + logcat check and exits non-zero on FATAL. Different artifact (executable script vs runbook prose); K3-9's docs PR is a prerequisite/parallel item, not a fix for this.
- **Fix shape:** `tools/adb_smoke.ps1` (serial param, `install -r` release APK, `am start -W com.visionengine/.MainActivity` — verify the real package/activity before pasting; the handbook's `com.app` is a placeholder that must be replaced — plus a logcat FATAL check with a `waitUntil`-style poll instead of fixed `sleep`) + a runbook entry naming it as the pre-tag gate.
- **PR plan:** one PR, `test(device): scripted ADB smoke gate` — new `tools/adb_smoke.ps1` + runbook entry. Laptop/device verify: run against the B160V (`-s 7040016025040287`). **Not covered by any open PR.**

### QAP-6 — MINOR — Debug overlay has zero tests (7 main files, no test dir)

- **Files:** `native/debug_overlay/src/main/kotlin/com/visionengine/debugoverlay/` — 7 files (`AutoChecks.kt`, `ChecklistItem.kt`, `ChecklistProvider.kt`, `ChecklistStore.kt`, `DefaultItems.kt`, `MainActivity.kt`, `OverlayConfig.kt`); **no `src/test` or `src/androidTest` exists under `debug_overlay/` at all.**
- **Handbook rule:** Pack 1 §1.1 pyramid — pure logic belongs in millisecond unit tests. `ChecklistStore` state transitions (check-off, persistence round-trip) and `DefaultItems` are pure Kotlin with no fast unit test anywhere.
- **Evidence:** `find native -path "*debug*" -name "*.kt"` returns only the 7 main files. The overlay is a dev-only diagnostic surface (its exported `ContentProvider` was already flagged as a Dec-4 native minor — no permission), so this is the lowest-priority finding in this track; but zero coverage on pure logic is exactly the pyramid thin spot the handbook names.
- **Fix shape:** JVM unit tests for `ChecklistStore` (check-off transitions, persistence round-trip via a fake store) + `DefaultItems` — the same Fake-first shape as `FakeRenameBackend`. No Robolectric needed for the store logic.
- **PR plan:** one PR, `test(native): unit tests for debug-overlay store` — new files under `native/debug_overlay/src/test/`. Laptop verify: Gradle gate. **Not covered by any open PR.**

---

## Verified fixed (stale handbook claims — do NOT re-file)

| Handbook claim | Status at `b5d0af0` |
|---|---|
| QA notes: "Python F2 (test pins the dangling-symlink bug — regression-test-first, fix still missing)" | **STALE — FIXED by merged PR #11** (squash merge `7aed380`). The fix is present in `rename_camera_prefixes.py` (`lexists` in plan Collision 1 + execute TOCTOU guard) and the regression tests exist and pass: `test_symlinks_are_not_sources_or_destinations` (`tests/test_rename_safety.py:148`, covers source + dangling-destination symlinks) and `test_recursive_dangling_symlink_destination_is_collision` (`:180`). Suite 30 → 32 at the PR, now 44. Do not re-file. |
| QA notes: "F3" (listed without detail) | **STALE — FIXED by merged PR #11.** Dec-4 F3 was the `--recursive` false collision (staying files tracked by bare name). Regression test exists and passes: `test_recursive_staying_file_in_subfolder_does_not_block_top_level_rename` (`tests/test_rename_safety.py:168`). Do not re-file. |

## Regression-test spot-check (Dec-4 Python fixes, merged PRs #11/#12/#13)

| Dec-4 ID | Fix | Regression test present? |
|---|---|---|
| F2 | dangling-symlink destination = collision | **Yes** — `test_rename_safety.py:148,180` |
| F3 | recursive staying files by full path | **Yes** — `test_rename_safety.py:168` |
| F4 | undo `KeyError` on malformed manifest | **Yes** — `test_undo_malformed_manifest_returns_clean_error` (`:274`) |
| F13 | empty `--prefixes` usage error; `ß` case-fold mangling | **Yes** — `test_empty_prefix_is_usage_error_and_never_matches` (`:255`); `test_case_insensitive_fold_never_mangles_length_changing_folds` (`:265`, asserts `strip_leading_prefix("ßx.jpg", ("SS",), case_sensitive=False) is None`) |
| F16 | undo `pending` keyed by row index; `--undo` + `--manifest` warns | **Yes** — `test_undo_duplicate_new_path_rows_are_not_silently_collapsed` (`:284`); `test_undo_with_manifest_flag_warns_it_is_ignored` (`:305`) |
| F7 | CLI flag tests | **Yes** — `test_cli_ignore_case_flag` (`:219`), `test_cli_prefixes_flag` (`:231`), `test_cli_log_file_flag` (`:238`), `test_cli_verbose_lists_every_planned_file` (`:247`) |
| F12 | docstring exit-code table | **Yes, behaviorally** — all three table rows asserted via `main()` return codes: 0 (`test_rename.py:110,128,143,154`), 1 (`test_rename.py:173,195` — nonexistent target), 2 (`test_rename.py:119,134`). The table text itself is not parsed by a test, but every row it documents is pinned by a CLI test, so it cannot drift silently in a harmful way. No finding. |
| F6 | parity probe cases + shared corpus | **Partial** — corpus exists (`tools/golden_cases.json`, 9 cases, PR #13) but no test executes the probe; see QAP-3. |
| F10/F14/F17 | reference gate (CRLF-normalized hashing, `--check`, manifest honesty) | **Yes** — `tests/test_reference_gate.py` (3 tests: CRLF invariance incl. lone-CR-is-content, verify exits 0 on current checkout, `--check`); CI runs both verify steps. |
| F8 | dead 644-line overlay tool deleted | N/A (deletion — verified absent: `tools/apply_vision_engine_overlay.py` does not exist at `b5d0af0`). |

## Duplicates — already filed, not re-counted

| Earlier ID | Finding | Status at `b5d0af0` |
|---|---|---|
| K3-6 (Kotlin audit) | Zero `runTest`, no `kotlinx-coroutines-test`, no Turbine in any test dependency (35 unit-test files) | **Still present, unchanged.** Re-verified: 0 hits for `runTest\|Turbine\|StandardTestDispatcher\|kotlinx-coroutines-test` across all of `native/` (code + tests). No test added since `b2f3503` uses them. The `Thread.sleep` at `ViewerViewModelTest.kt:71` is filed as a symptom of K3-6 in that audit — see Verified sound below; not re-filed here. |
| K3-3 (Kotlin audit) | No Gradle, Flutter, or Dart job in CI; documented host gate runs only on Glenn's laptop | **Still present, unchanged.** Re-verified: `.github/workflows/` contains only `python-app.yml`. The Python side of the gate is honest (no `continue-on-error`, no `\|\| true`); the native/Flutter half is the K3-3 gap. Do not re-file. |
| K3-9 (Kotlin audit) | Handbook 4-point hardware smoke gate is 1 of 4 legs as a documented gate (cold start, rotation, background return missing) | **Still present.** QAP-5 is related (the executable script) but a different artifact — see QAP-5. |

## Verified sound (no finding)

- **Python test isolation:** every filesystem test takes `tmp_path` (isolated per-test dirs); no `conftest.py`, no shared mutable fixtures. The one exception is by design: `test_reference_gate.py` runs against the real checkout because the gate *is* about the checkout (manifest must be current). No order-dependence found. (`pytest --randomly` was NOT run — the plugin is not installed, and the brief says not to claim shuffled-order passing without it.)
- **`Thread.sleep` in `ViewerViewModelTest.kt:71` is low-risk and stays inside K3-6.** It lives in the *fake* pipeline's `thumbnailFor` (a deliberate 300 ms simulated delay, default 0), and the three tests that use it (`cancellingLoadStopsWithoutThumbs` `:391`, `viewerHiddenCancelsInFlightLoad` `:531`, `foldersChangedToLostCancelsInFlightLoad` `:595`) use `runBlocking` + `delay(50)` + cancel + `job.join()` before asserting final state — cancel is valid at any point, so the 50 ms wait cannot make the assertions flaky. The proper fix is still `runTest` + virtual clock, which is K3-6's PR plan (add the deps, migrate these three tests). Not a separate finding.
- **Fakes over mocks holds in native tests.** Zero MockK/Mockito usage; working fakes (`FakeRenameBackend`, fake pipelines in `UriPipelineTest`/`ViewerScreenTest`/`ViewerViewModelTest`) assert observable state, not call counts. No tautological test found on this track's scope (no test mocks the unit under test).
- **EXIF orientation vectors are a real boundary matrix in Kotlin.** `PhotoThumbsTest.orientationVectors()` (`:37-58`) is a table loop over null, 1–9, 0 (11 entries: identity, all 8 EXIF values, out-of-range 0/9) asserting display dimensions — the Dec-4 audit's "all 9 values" claim verified in code. This is the one place the repo already does what QAP-1 asks the Python side to do.
- **`ThumbsDeviceTest` is hermetic and exercises real decoders.** Per-run dir `run-${System.currentTimeMillis()}` under app-private storage, stages real fixture assets (`ve_thumb.jpg`, `ve_plain.png`, `ve_minimal.mp4`, `ve_exif.jpg` + a junk file), `@After deleteRecursively()`. Tests call the real `PhotoThumbs.decodeThumbnail` on real bytes — no mocks in the loop. (The `currentTimeMillis()` dir name is not injected-clock logic; it is just a unique name — not a Pack 1 §1.2 violation.)
- **CI Python gate is honest.** `python-app.yml` runs flake8 (hard gate clean at `b5d0af0`), `py_compile`, `pytest -q tests/`, and both reference-manifest verify steps. No masking. The only CI-side notes are the known unpinned `pip install flake8 pytest` (F5 leftover) and the missing coverage/probe steps (QAP-2/QAP-3).
- **Exit codes fully pinned.** See the F12 row in the regression-test table above.

## Coverage matrix vs open PRs

| Finding | PR #14 (Dart rename) | PR #15 (Dart slideshow) | PR #16 (native rename) | PR #17 (Kotlin handbooks) | PR #19 (FFmpeg handbooks) |
|---|---|---|---|---|---|
| QAP-1 parametrize | — (Dart only) | — (Dart only) | — (Kotlin, no Python tests) | — (docs) | — (docs) |
| QAP-2 coverage | — | — | — | — | — |
| QAP-3 parity probe | — | — | — | — | — |
| QAP-4 testTag | — (Dart `Key` gaps are sibling track) | — | **Not covered** (touches `RenamerScreen.kt`, adds no testTag) | — | — |
| QAP-5 ADB smoke | — | — | — | — | — |
| QAP-6 debug overlay | — | — | — | — | — |

## Suggested PR split (for the parent / Glenn's call — build order)

1. **Python boundary matrices** (QAP-1): `tests/test_rename.py`, `tests/test_rename_safety.py`. No new dep. Verify: `pytest -q tests/` + flake8.
2. **Parity-probe golden replay test** (QAP-3): new `tests/test_parity.py`. No Dart needed for the Python half. Verify: `pytest -q tests/` + manual probe run on the host with Dart.
3. **Coverage measurement, report-only first** (QAP-2): CI draft (browser route — workflow file) + test PR for the `main()` error paths. Ratchet: floor at measured core coverage, raise per PR. Never impose 80 on day one.
4. **Native `testTag` hooks** (QAP-4): 3 screen files + 3 test files. Verify: full Gradle gate on the laptop.
5. **ADB smoke script** (QAP-5): new `tools/adb_smoke.ps1` + runbook entry; after/parallel with K3-9's docs legs. Verify: run against the B160V.
6. **Debug-overlay unit tests** (QAP-6): new files under `native/debug_overlay/src/test/`. Verify: Gradle gate.

**Laptop verification for all of the above:** Python — `pytest -q tests/` + `flake8` (venv `~/workspace/tmp/ve-venv`); native — `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/` in PowerShell with `$env:JAVA_HOME` / `$env:ANDROID_HOME` set per the repo runbook (the Windows host Gradle gate is the acceptance authority for Robolectric/Compose — cannot run on this VM). **Do not merge Kotlin/Dart test PRs on python-only CI.**

## Handbook caveats applied

- No date/version printed — cite as "undated, Turbine/MockWebServer/`pytest-randomly` era; verify availability before adopting".
- `--cov-fail-under=80` is aspirational (ratchet, don't impose) — applied in QAP-2: the core is already at 87%, so the floor is set from measurement, not from the handbook's number.
- Pack 3 §4 YAML pins actions by tag (`@v4`), contradicting the Git/CI-CD notes' Pack 3 rule (full 40-char SHA pins) — the CI/CD notes win for any workflow draft (QAP-2/QAP-3 CI steps).
- Template C / Pack 3 §4 starter write `.github/workflows/ci.yml` — blocked from this VM (token scope); CI halves of QAP-2/QAP-3 are drafts for Glenn's browser.
- `pytest --randomly` requires the `pytest-randomly` plugin (not installed, not stdlib) — no shuffled-order claim made in this track.
- The ADB smoke script's `sleep 3` is shell sleep, not test sleep — does not violate Golden Rule 2, but a fixed wait will flake on a slow cold start; QAP-5 specifies a `waitUntil`-style poll instead.
- No Flutter/Dart test content in this handbook — the Dart `testTag`/`Key` mapping belongs to the sibling track; this track covers native Compose `testTag` only.
- The QA notes' Vision-Engine paragraph is stale on F2/F3 (see Verified fixed above) — the notes were absorbed before PR #11 merged. Do not cite the notes' "fix still missing" for either.
