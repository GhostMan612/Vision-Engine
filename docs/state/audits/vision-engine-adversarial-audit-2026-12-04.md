# Vision-Engine adversarial deep-audit — 2026-12-04

**Head:** main `e5f25db` ("finish all deferred work — on-device erase, DCIM UI leg, MP4 build fixes, cache cleanup")
**Verdict: NOT RECONCILED, no green light.**
**Method:** 4 parallel read-only tracks (native Kotlin, Python reference, Flutter/Dart, docs/specs), handbook lens (Jetpack Compose, SQL/SQLite, Python API notes loaded 4 Dec). Every material claim verified by reading code or by repro; no file modified by the audit itself.

## Correction to prior reports (owned)

`03a2366` (PR #10 head) is **not** a merge commit — `git log` shows a single parent (`560aa64`). It is the squash-merge head, on main via `f14082a`. Prior reports calling it a merge commit were wrong on the mechanics. The stale local `feat/mp7-native-viewer` branch was pruned 4 Dec (remote already had main only).

## Cross-track findings (deduplicated)

The same root cause appears in multiple tracks; counted once here.

### BLOCKERs (8)

| # | Finding | Tracks |
|---|---|---|
| B-P1 | Dangling-symlink destination silently overwritten; the test pinned the bug. `Path.exists()` is False for a dangling symlink, so plan + execute rename straight over it. | Python F2 — **FIXED in PR #11** |
| B-F1 | MP4 always fails from the UI: default `durationMs = 3000` → `-framerate 0`. Only test hard-codes 1000. | Flutter B1 |
| B-F2 | EXIF "Replace in place" ignored; the `_edit` copy is made *after* the source is mutated. The original the UI promises to preserve is destroyed. | Flutter B2 |
| B-F3 | Chained renames half-fail; Dart has no execution ordering. Python (`_execution_order`) and Kotlin (`ExecutionOrder.kt`) both fixed this; Dart never ported it. | Flutter B3 |
| B-F4 | Byte-proof and manifest lie about renames: missing destinations skipped from both counts, `byteProofOk` never checks `passed`, manifest stamps `renamed` on ops that never renamed. | Flutter B4 |
| B-N1 | A rename that happened is stamped `skipped`; undo can never restore it. Verification re-read failure downgrades a successful SAF rename to UNVERIFIED → manifest `skipped` → `isRestorable()` excludes it. | Native B1 |
| B-D1 | Frozen Flutter reference is void; MP8's certification is unreproducible. `verify_reference.py` exits 1 (101 CRLF mismatches); manifest silently re-frozen to 327 files under the old tag; `flutter-final-v2` tag and `4055119` head commit don't exist anywhere. | Docs B1, Python F1, Flutter M5 |
| B-D2 | S5/MP7 Viewer recorded as an unmerged draft in 8+ places; PR #10 merged 19 Nov 2026, instrumented suite green inside MP8 17/17. | Docs B2 |

### MAJORs (grouped)

**Python (6):** F1 reference gate false-BROKEN on Linux + never in CI (see B-D1); F3 recursive false collision from bare-name staying paths (**fixed in PR #11**, also a Python/Kotlin parity divergence); F4 undo crashes `KeyError` on malformed manifest; F5 CI runs pytest only (parity probe, reference check, fixture regen unwired); F6 parity probe is plan-only, 6 cases, no recursive/symlink/execute-vs-Dart; F7 zero tests for `--recursive` and four other CLI flags.

**Flutter (10):** M1 EXIF "verified" is self-referential (re-reads the same in-memory object; failed save reports `changed=true`); M2 on-device eraser silently substitutes a border flood-fill for the ML model and reports success; M3 cloud eraser: no timeout, plain HTTP accepted, any HTTP-200 body written as the output image; M4 rename templates orphaned *and* single-file-only (zero callers; N−1 collide by construction); M5 freeze is fiction (see B-D1); M6 library pipeline has no production caller (384 lines, tests only); M7 settings honoured by exactly one of three rename entry points (DCIM tab uses hardcoded defaults); M8 `buildPlan` collision checks miss directory destinations; M9 manifest has no per-op status; M10 Dart-side re-read never validates anything, `ManipReceipt.reRead` never populated. Plus M11 crop/resize dead UI with lying receipts (incl. `-1440` label shifting +1440), M12 DcimScreen no try/finally (throw leaves UI stuck "running"), M13 MethodChannel handlers do file I/O on the UI thread, M14 test gaps that hide the above.

**Native (32):** R-M1 no re-discovery after execute (second Preview/Execute runs on stale snapshot); R-M2 manifest written after renames, non-atomically, under a millisecond-epoch name (crash = no manifest; same-ms collision overwrites prior batch's undo); R-M3 execute/undo mutual exclusion is a non-atomic check-then-set; R-M4 discovery runs ContentResolver I/O on Main; R-M5 grant loss not checked by execute/undo; R-M6 undo history only in memory, manifest never updated after undo, no recovery/import; R-M7 destination preflight is TOCTOU + O(n²) enumeration per rename; R-M8 `CancellationException` swallowed in 5 renamer places; R-M9–M11 debug overlay: auto-check results never reach UI, `focus_offline`/`launch_offline` false positives, concurrent runs clobber results; R-M12 no sealed UiState (13 parallel StateFlows); R-M13 discovery flat-only, picker defaults to Pictures not DCIM/Camera; R-M14 plan list is an unbounded `Column`, not a keyed `LazyColumn`; R-M15 `skippedRowsFor` re-parses collision reasons out of display strings. V-M1 `restoreThumb` failure strands a record at `ready` + null bitmap forever; V-M2 discovery warnings computed but never shown; V-M3 `restoreThumb` has no non-cancellation catch (throw escapes into `LaunchedEffect`); V-M4 `repickTarget`/`tab` are `remember`, not `rememberSaveable`. C-M1 video GPS never parses (ISO 6709 regex rejects the real trailing-slash form); C-M2 `shiftTimestamp` crashes on unparseable dates; C-M3 `writeAndVerify` reports `changed=true` on failed save; C-M4 `buildPlan` plans renames that cannot execute; C-M5 file-path thumbnails `readBytes()` the whole file with no cap; C-M6 SAF discovery fails entirely when a provider omits any "optional" column; C-M7 `ExifReader` never reads sub-IFD dimension/date tags; C-M8 `CancellationException` swallowed at ~20 pipeline sites; C-M9 `ThumbnailCache` not thread-safe, shared across two concurrent IO paths; C-M10 video probe exceptions abort the whole page; C-M11 release gate entirely absent (R8 off, no shrinking, no 16 KB check); C-M12 `ExifOps` has zero production callers; C-M13 grant health never refreshed, refresh API dead.

**Docs (~20):** M1 G2 shown fully open (only real-shot smoke remains); M2 MP8/S6 completion recorded nowhere, MP9 unreconciled with active Flutter work; M3 ADR-005 status two milestones out of date, core premise false; M4 `SESSION_HANDOFF.md` contradicts itself (top says all deferred work done, tail still asks operator to authorize 2C); M5 test-count contradictions for the same sessions; M6 CHECKLIST S5 counts wrong in every component (30≠29, vision-core 99 vs 104); M7 S5 §11 header (41) contradicts its own list (48) and the code (53); M8 S2 has no implementation record; M9 README native-layer row stale; M10 S6 never records the B160V substitution or that MP8 already ran; M11 S3/S4 gate commands wrong (no `gradlew` at repo root); M12 S1 contradicts itself on run location; M13/M14 frozen master blueprint + native-migration blueprint present superseded states as live; M15 BP-02 prescribes a dead extraction path; M16 BP-05 stale on toolchain/non-scope/G5; M17 ADR-006/007/008 state "deferred / spec-only" for shipped work; M18 ADR-009 contradicts itself on music input, ADR-002 ceiling misses shipped deps; M19 no decision record for the DCIM leg, cache cleanup, or debug overlay; M20 MP6 doc asserts a blocked state that no longer holds; M21 `ARCHITECTURE.md` points at directories that don't exist + INTERNET-permission gap (4A cloud erase POSTs via `HttpClient`, manifest declares no `INTERNET` — needs a device check); M22 README is two lines, `muse.md` is a raw failed-build log, overlay/remediation pair cannot apply to current main.

**MINORs:** Python 10 (incl. F8 dead 644-line overlay tool, F9 twin `OSError` crash + no genesis header — both fixed in PR #11 — F10 dead `import io`, F11 Collision 2 dead code + O(n²), F12 docstring exit-code table wrong, F13 empty `--prefixes` self-rename, F14–F17); Flutter grouped minors (demo seam, stale copy, dead state, silent swallowing, `setState` after async gaps, boot failure = permanent spinner, EXIF coverage gaps, unused `cupertino_icons`, duplicate `MediaKind`, thumb-key staleness, manifest CSV newline bug); Native 48 (incl. orientation/GPS precision, `formatFileSize` no GB branch, locale-sensitive sort, `pageOf` overflow, missing MIME types, lenient status rules, unsafe map casts, bitmap leaks on error paths, ultra-wide thumbs, grant-health read-only misreport, manifest CSV drops data, exported debug ContentProvider with no permission); Docs ~25 (HEAD pins at `9c3a2aa`, "137-file manifest", unchecked boxes for completed work, G3 gate contradiction, S5 line-ref drift, decision-date imprecision, fixture sizes, ADR-009 `%03d` vs `%04d`, device-identity drift Moto G vs B160V, fragile run commands).

## What is actually sound

- Python canonical renamer core: chain ordering correct and tested, manifest honesty correct and tested, dry-run defaults and exit-code discipline correct, symlink *sources* correctly skipped, TOCTOU re-check exists at execute time, 30-test suite green (now 32).
- Native: no stubs, zero TODO/FIXME/XXX in Kotlin; no resource leaks on main paths (every PFD/retriever traced to close/release); EXIF orientation math matches the canonical mapping with test vectors for all 9 values; rename-core correct as written; no permissions declared and none needed (SAF-only); FNV thumb keys injective.
- Flutter: zero TODOs/FIXMEs/stubs in Dart; 4A consent gating genuinely enforced before any cloud call; platform channels fully wired (method names match both sides); TFLite model asset present; DCIM round-trip hashing and undo-via-manifest real; rename-core goldens agree with `buildPlan` semantics.
- Docs: corrupt-photo expectation resolved (runbook matches spec); S4 stage (b)/(c) and S3 revoke/re-pick consistently recorded as open; counts verified correct in many places; fixtures verified (324B/454B/150B/194B); FNV parity independently reproduced; no placeholders in docs.
- Handbook notes: no SQLite anywhere in native (SQL rules vacuous there); Python stdlib-only clean; Compose collection already `collectAsStateWithLifecycle()` everywhere; viewer load path already rethrows `CancellationException` correctly.

## PRs

- **PR #11 OPEN/DRAFT** — `fix/py-rename-symlink-recursive`, head `89f1f7b`, CI green: Python F2 (BLOCKER) + F3 (MAJOR) + twin fixes + 2 new tests, suite 30→32. Merge is Glenn's call.
- **Proposed split (not built yet):**
  1. **MP4 slideshow fix** (Flutter B1 + companions): framerate rational, argument-list execution, `-y`, common-size scaling, ffmpeg output surfaced, default-duration + music tests. Needs device verification on Glenn's laptop (no Dart toolchain on this VM).
  2. **Manip safety** (Flutter B2 + M10 + M1): copy-before-op, real re-read against expected post-conditions, fresh-object native verification, `changed=false` on failed save, Crop/Resize implemented or deleted, `-1440` fix.
  3. **Rename ordering + manifest/proof integrity** (Flutter B3 + B4 + M8 + M9 + native B1 + R-M1/M2/M6 + C-M4): port `executionOrder` to Dart, per-op manifest status, `byteProofOk` gated on `passed == toRename`, rename-safety undo-truth fixes.
  4. **Eraser honesty + cloud hardening** (Flutter M2 + M3): fallback surfaced or removed, HTTPS + timeouts + response validation.
  5. **Cancellation hygiene** (native C-M8 + R-M8 + V-m8/m9): mechanical rethrow + narrowed catches, low regression risk. Host gate on Glenn's laptop.
  6. **Viewer restore path** (native V-M1/M3 + V-m6/m7) and **pipeline correctness** (C-M1/M5/M6/M7/M9/M10).
  7. **Docs reconciliation** (docs B2 + M1–M22): S5/G2 stamping, ADR status headers, supersession banners, count refresh sweep. No code, safe.
  8. **Release gate + dead-code/unwired cleanup** (native C-M11/M12/M13 + Flutter M4/M6/M7 + Python F8): R8 + 16 KB gate, ExifOps wire-or-delete, templates/library-pipeline decisions.
  9. **Reference-gate repair** (Python F1 + docs B1): normalize line endings in manifest generation/verification + CI step. Blocked on Glenn's freeze decision (see below).

## Decisions needed from Glenn (nothing built until he calls these)

1. **Frozen reference: re-freeze honestly or retire?** `flutter-final-v2` was never tagged, `4055119` doesn't exist, the manifest was re-frozen to post-freeze content under the old tag, and `verify_reference.py` exits 1. Either create/push the tag at a real commit + regenerate from the tagged tree + re-run to exit 0, or record that Flutter is the active stack and the freeze is retired. Until settled, MP8's certification and any MP9 decision are ungrounded.
2. **MP9 vs active Flutter stack:** Phase 3/4/5 added major Flutter features on main — the opposite direction from MP9's "delete `app/`". Deferred, or still the plan with a trigger?
3. **Templates / library pipeline / settings:** wire or delete (Flutter M4/M6/M7)? Each has a real UX cost either way.
4. **DCIM leg + INTERNET permission:** needs ADR-012 (SAF vs raw rename vs MediaStore) and a decision on the missing `INTERNET` permission for the 4A cloud fallback (add it, or record cloud-erase as broken until it is added).
