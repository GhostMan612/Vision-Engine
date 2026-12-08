# Vision-Engine adversarial re-audit — 2026-12-08

**Head:** main `aa92532` (all open PRs reconciled and merged: 10 code PRs #14–16,
#26–30, #32, #48 on 2026-12-08; 11 docs/state PRs #35, 36, 38–40, 42–45, 47, 50
merged the same day).
**Method:** 4 parallel read-only tracks (Python/tools, Flutter/Dart, native
Kotlin, docs/state/process), each re-verifying the 2026-12-04 findings against
the current tree and probing the newly merged code. Cross-cutting checks by
the coordinator (manifest permission, tag state, spec-pack index).
**Verdict: gates GREEN, audit COMPLETE, backlog NOT finished.** The remaining
work is enumerated below; nothing in this report is claimed as done.

## Gates on main `aa92532` (all green)

- Python: 46 collected, 44 passed + 3 skipped; parity probe GREEN (9 cases + byte proof).
- Reference gate: INTACT, 426 files (`tools/verify_reference.py` exit 0).
- Flutter `app/`: analyze clean; 86/86 tests.
- `packages/rename_core`: analyze clean; 39/39. `metadata_core` 20/20. `media_library` 17/17.
- Native: `:vision-core:test :vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest :vision-app:assembleDebug` BUILD SUCCESSFUL
  (270 unit tests across 39 XML suites; instrumented device tests not run in
  this audit).

## Reconciled since 2026-12-04 (verified FIXED in code)

- **Flutter:** B1 MP4 framerate, B2 EXIF copy-before-op, B3 chain ordering,
  B4 proof/manifest honesty, M1 EXIF fresh read-back, M8 dir destinations,
  M9 per-op manifest status, M10 real re-read, M11 dead crop/resize removed,
  M12 DCIM try/finally, MCP-1 dangling symlink, MCP-3 undo jail, FF10-1 atomic
  MP4 output.
- **Native:** B1 unverified renames restorable, R-M2 pre-execute atomic manifest
  (+UUID name), R-M6 resumable undo, C-M4 unexecutable-plan demotion; R-M1 and
  R-M14 partially.
- **Python:** F2, F3, F8, F9, F10, F12, F13, F14, F16, F17, MCP-2; F1 gate
  mechanics repaired (tag decision still open).
- **Docs:** B-D2, M1–M4, M6–M18, M20, M22.

## Still open (majors, per track)

- **Python:** F4 short row crashes (NEW-2), F5 probe/fixture not in CI, F6
  plan-only parity, F7 no `--recursive` CLI test, F11 Collision-2 residue,
  F15 unrecorded, MCP-3 fallback unjailed, QAP-3 no parity test, QAP-1 no
  parametrized boundaries, QA10-1/3 no byte golden / no shuffle, C-M4
  (Package H) still live.
- **Flutter:** M2 silent eraser fallback in the receipt, M3 cloud erase
  unhardened (no timeout/HTTPS/validation), M4 orphaned templates, M6 unused
  library pipeline, M5 manifest header still says the v2 tag was never
  created, M7 partial (probe hardcodes defaults), M13 channel I/O on the
  platform thread, M14 partial (no widget/device coverage of the fixes).
- **Native:** R-M3 check-then-set lock (+ `resetRunState` mid-batch), R-M4
  main-thread discovery, R-M5 no grant-loss guard in execute/undo, R-M7 O(n²)
  TOCTOU preflight, R-M8 export catch, R-M9–11 debug overlay, R-M12 15
  parallel StateFlows, R-M13 flat discovery + Pictures default, R-M15 parsed
  display strings, V-M1–V-M4 restore path, C-M1–C-M13 (video GPS, EXIF save
  honesty, cache thread-safety, page abort, unbounded read, optional columns,
  sub-IFD fallback, release gate, unwired ExifOps, dead grant-health).
- **Docs:** M5 count contradictions (stale cognitive files), M19 no ADR-012
  for the DCIM leg / INTERNET, M21 INTERNET gap (see NEW).

## New findings (verified this audit)

1. **Cloud erase is unreachable in a release build:** `app/android/app/src/main/
   AndroidManifest.xml` declares no `INTERNET` (only Flutter's debug/profile
   manifests do), while `erase_service.dart` POSTs via `HttpClient`. Debug
   works; release silently reports "offline or request failed".
2. **Python undo path-jail bypass:** the fallback restore path
   (`orig_path.parent / row["new_name"]`) is never re-jailed
   (`rename_camera_prefixes.py:392`) — a crafted `new_name="../outside/x"` moves
   an outside file into the target with `errors=[]` (reproduced).
3. **Python undo TypeError:** a short CSV row yields `new_path=None` →
   `Path(None)` crashes (`:383-384`; reproduced).
4. **Python manifest written only after execute** (`:560-569`) — a crash loses
   undo truth; the native side fixed this exact class in #16.
5. **Parity probe claims GREEN when the Dart leg is skipped**
   (`parity_probe.py:195-199,313-315`; reproduced with `--no-dart`).
6. **Python exit-code asymmetry:** outside-jail skip gives 2 on dry-run, 0 on
   execute (`:542,:553` vs `:574-580`).
7. **`--log-file` inside the scanned dir** is planned as media and can block a
   real rename (`:464`; reproduced on Windows).
8. **Python undo uses `exists()` not `lexists()`** (`:396`).
9. **Native mid-batch abort loses undo truth:** the pre-written manifest is all
   `planned`, which `isRestorable` rejects; cancellation skips the finalize
   write (`RenamerViewModel.kt:319-342,381`).
10. **Native `loadMore` generation race** (`ViewerViewModel.kt:196-222`).
11. **Native select-during-execute** clears run state mid-batch
    (`RenamerScreen.kt:118-125`, `RenamerViewModel.kt:614-631`).
12. **Dart ISO 6709 parsing** drops real video GPS strings (trailing `/` or
    altitude) (`metadata_adapter.dart:78-79,318-325`) — twin of native C-M1.
13. **Dart manifest writes still non-atomic and after execute**
    (`dcim_rename_service.dart:100-109`, `rename_screen.dart:75-81`).
14. **Dart undoOrder is plain reversal**, not the Python dependency-aware undo
    (`manifest.dart:114-116`, spec Package I).
15. **Non-atomic outputs:** GIF (`slideshow_service.dart:59`), on-device erase
    (`erase_service.dart:132`), cloud erase (`:185`).
16. **Slideshow screen** probes `outPath` even when empty and a GIF as a photo
    (`slideshow_screen.dart:63-74`).
17. **Erase screen** promises "replace in place" but the eraser has no
    in-place option (`erase_screen.dart:100-104`).
18. **Boot failure = permanent spinner** (`main.dart:65-80`).
19. **Manifest CSV embedded-newline round-trip bug** (`manifest.dart:16-24`
    vs `:85-91`).
20. **Handbooks README defects:** line 5 names a PDF not on disk; the
    Performance entry is duplicated (lines 41–42).
21. **`flutter-final-v2` is a local-only tag** (origin has only
    `flutter-final`).

## Unfinished work (consolidated priority)

- **P0 security/correctness (fix now, no decision needed):** Python undo jail
  bypass + short-row crash + manifest-before-execute; native mid-batch
  manifest finalize + lock; Dart ISO 6709 + atomic manifest helper.
- **P0 decision-gated:** cloud erase (add `INTERNET` + harden, or cut per
  CV-D12/ADR-012).
- **P1:** native cache thread-safety (C-M9) before parallel thumbs; page-abort
  (C-M10); unbounded read (C-M5); native preflight batch (R-M7); grant-loss
  guards (R-M5); viewer restore path (V-M1/M3).
- **P2:** parity probe honesty + `tests/test_parity.py`; Package I undo port;
  wire-or-delete templates/library pipeline/ExifOps; release gate (C-M11);
  sealed UiState (R-M12); ISO/EXIF pairing across Dart+native.
- **P3:** remaining reconciliation packages B–R (~55 findings after the P0–P2
  subset), device legs (G2 real-shot smoke, S3 revoke/re-pick, S4 b/c).

## Open decisions (Glenn's; not settled here)

1. Frozen reference: re-freeze vs retire (tag still local-only).
2. MP9 / delete `app/` + S6 nod.
3. OSS-D2 LICENSE (widest blocker: gates REA copies).
4. MM-D6 FFmpegKit migration.
5. CV-D12 cloud erase keep/cut (+ INTERNET + ADR-012).
6. K2-3 Room index vs filesystem scan.
7. D1/C9 billing (parked).
8. D7 VLM/GGUF scope (parked).

## State-doc reconciliation (same session)

- Cognitive files (`intent.md`, `memory.md`, `brain.md`) refreshed to
  `aa92532` facts; `docs/handbooks/README.md` defects fixed;
  `SESSION_HANDOFF.md` / `CURRENT_STATE.md` updated with this audit.
