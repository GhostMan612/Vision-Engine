# CURRENT_STATE.md — Vision Engine (verified state)

> Updated every session per RULES.md §4.2. Evidence > status.

## Implementation record (2026-12-10, main `1d713ed`, last verified 2026-12-10)

- **Moto G 5G (`ZT4222BMWN`) device evidence:** full Flutter integration suite
  at `420bc4e` → 8/9 green; the MP4 encode failure was a real regression from
  FF10-1 (`.mp4.tmp` output, muxer not inferable), fixed by explicit `-f mp4`
  in #73 and re-run GREEN on the device.
- Since the decision lock: #72 Python test gaps (recursive CLI + exact-bytes
  golden), #73 MP4 muxer. Gates: pytest 59 passed / 3 skipped, parity GREEN,
  reference INTACT 460.

## Implementation record (2026-12-10, main `0378ec0`, last verified 2026-12-10)

- **Decision lock executed (PRs #68–#71):** Apache-2.0 LICENSE; frozen
  reference retired (local v2 tag deleted); MP9 deferred with a trigger;
  ADR-012 cloud-erase cut + DCIM path; templates wired into the rename UI;
  native ExifOps deleted; release gate (R8 + shrink + mapping + 16 KB check).
- **Gates:** Flutter analyze clean + 85/85; native Gradle BUILD SUCCESSFUL;
  `flutter build apk --release` SUCCESS (R8, 254.1 MB APK, mapping.txt
  7.3 MB at app/build/app/outputs/mapping/release/); `:app:check16kb`
  BUILD SUCCESSFUL ('16 KB alignment: OK'); pytest 57 passed / 3 skipped;
  parity GREEN; reference INTACT 460.

## Implementation record (2026-12-08, main `14e15a0`, last verified 2026-12-08)

- **P1 native hardening (2 PRs, merged 2026-12-08):** #55 synchronized
  `ThumbnailCache`, bounded photo reads on both file/SAF paths, guarded video
  metadata reads (page no longer aborts) + cancellation rethrow; #57 batch
  preflight before mutation, grant-loss guards (execute/undo/preflight/
  discovery -> `grantLost`, never an uncaught SecurityException), viewer
  restore records a terminal status instead of stranding ready+null, and a
  pre-existing flaky viewer test made deterministic.
- **Final-main gates after P1:** Python 47 passed / 3 skipped; parity GREEN;
  reference INTACT 432 (`--check` exit 0); rename_core 42/42; metadata_core
  25/25; media_library 17/17; `flutter analyze` clean, `flutter test` 86/86;
  native JVM 282 tests / 40 suites + `:vision-app:assembleDebug` SUCCESSFUL.

## Implementation record (2026-12-08, main `dfedc14`, last verified 2026-12-08)

- **P0 remediation campaign (3 PRs, merged 2026-12-08):** #52 Python undo
  fallback path-jail + malformed-row refusal + pre-execute checkpointed
  manifest; #53 native abort-safe undo truth (per-op manifest checkpoints,
  NonCancellable finalize, snapshot invalidation) + Mutex run lock +
  CancellationException rethrow; #54 `parseIso6709` in metadata_core +
  `writeTextAtomically` in rename_core wired into DCIM/Rename manifest writes.
- **Final-main gates:** Python 47 passed / 3 skipped; parity GREEN;
  reference INTACT 431 files (`--check` exit 0); rename_core 42/42;
  metadata_core 25/25; media_library 17/17; `flutter analyze` clean,
  `flutter test` 86/86; native Gradle BUILD SUCCESSFUL.

## Implementation record (2026-12-08, main `aa92532`, last verified 2026-12-08)

- **All code draft PRs gated on this laptop + merged 2026-12-08:** #14 Dart
  rename integrity, #15 slideshow/manip safety (fixed undefined
  Session/Log types to `FFmpegSession`/`Log` imports), #16 native rename
  safety, #26 dangling-symlink (combined with #14 execution ordering at
  merge), #27 MP4 atomic output (combined with #15 argument-list command;
  host test needed `TestWidgetsFlutterBinding.ensureInitialized()`),
  #28 Dart undo path jail, #30 ViewerRecord/ViewerCounts @Immutable,
  #32 keyed LazyColumn renamer (kept #16 Re-scan/resumable-undo controls
  inside lazy items; screen test now swipe-scrolls the lazy list),
  #29 Perfetto (profileable + trace slices; `traceSection` rewritten on
  `Trace.beginSection/endSection` — the KTX `trace()` helper's artifact
  was never depended on), #48 splash (shape drawables — color literals are
  not drawable references; fixed native + Flutter launch backgrounds).
- **Merged-main gates (2026-12-08):** `dart analyze` clean,
  `dart test` rename_core 39/39; `flutter analyze` clean, `flutter test`
  86/86, `flutter build apk --debug` built; Gradle `:vision-core:test`
  + `:vision-android:testDebugUnitTest` + `:vision-app:testDebugUnitTest`
  + `:vision-app:assembleDebug` BUILD SUCCESSFUL; pytest 44 passed /
  3 skipped; parity probe GREEN (9 cases); `verify_reference.py` INTACT
  (412 files).
- **Docs/state PRs merged 2026-12-08:** #35, #36, #38–#40, #42–#45, #47
  (cognitive root), #50; 18 handbooks on main; manifest 426 files.
- **Adversarial re-audit 2026-12-08:** four read-only tracks re-verified the
  2026-12-04 findings. Gates green on `aa92532`; backlog NOT finished.
  Full report `docs/state/audits/vision-engine-re-audit-2026-12-08.md`
  (P0: Python undo jail bypass / manifest-after-execute / short-row crash,
  native mid-batch undo truth + lock, Dart ISO 6709 + atomic manifest;
  decision-gated: cloud erase `INTERNET`/CV-D12).
- **Open:** MP9 decision, `flutter-final-v2` re-freeze vs retire (tag is
  local-only), OSS-D2 LICENSE, MM-D6 FFmpegKit, CV-D12 cloud erase,
  K2-3, D1/C9, D7; real-shot smoke; remaining reconciliation packages B–R.

## Implementation record (2026-12-04, main `b2f3503`, last verified 2026-12-04)

- **PR #12 reference gate (merged 2026-12-04, head `9aeb036`):**
  CRLF-insensitive hashing in both reference tools, manifest
  regenerated (328 files, verify exits 0), CI wire via browser
  route (Glenn signed in); main CI green on `9aeb036`.
- **PR #13 Python robustness (merged 2026-12-04, head `b2f3503`):**
  undo column validation + duplicate-row handling, prefix edge
  cases (`ß` case-fold), parity-probe cases + golden corpus, dead
  overlay tool deleted; suite 32 → 44 passed; main CI green on
  `b2f3503`.
- **Open drafts (need laptop gates, not Python CI):** PR #14 Dart
  rename integrity (B3/B4/M7/M8/M9/M12), PR #15 Dart slideshow +
  manip safety (B1/B2/M1/M10/M11), PR #16 native rename safety
  (B1/R-M1/R-M2/R-M6/C-M4) — all CI-green on Python only;
  Flutter/Gradle gates are Glenn-side. PR #17 Kotlin Android
  handbooks (docs). PR #18 this docs reconciliation.
- **Frozen reference — gate repaired, decision still open:** PR #12
  merged, so `tools/verify_reference.py` now exits 0 at main
  `b2f3503` (manifest 328 files, CRLF-insensitive). The
  `flutter-final-v2` tag still does not exist; whether to re-freeze
  honestly or retire the freeze is still Glenn's OPEN DECISION.
  Until settled, MP8's certification cannot ground an MP9 decision.

## Implementation record (2026-11-19–2026-12-04, main `e5f25db`, last verified 2026-12-04)

- **PR #10 S5 MP7 Viewer (merged 2026-11-19 by Glenn, head
  `03a2366` — squash-merge head, on main via `f14082a`; NOT a
  merge commit):** SAF URI pipeline + Compose grid → detail
  Viewer (third tab), 53 new host-gate tests (11 core JVM + 15
  URI pipeline + 20 ViewModel + 6 screen + 1 AppRoot; + 2
  CorruptImage diagnostic tests; 4 instrumented device tests),
  vision-core JUnitCore OK (104). Host Gradle gate GREEN on the
  merge head (CI run 44259871568).
- **MP8 parity (2026-11-24, `docs/parity-mp8.md`):** native
  instrumented suites 17/17 green on BLU B160V (Extractor 6/6,
  Thumbs 6/6, Pipeline 1/1, UriPipeline 4/4) + Flutter 2C 1/1
  green; airplane-mode flow done (stale-APK diagnosis +
  reinstall). Real-shot smoke still OPEN (Glenn-side).
- **PR #11 Python rename safety (merged, head `7aed380`):**
  dangling-symlink destinations are collisions (lexists, both
  scripts) + recursive staying files tracked by full path;
  suite 30 → 32 passed; CI green.
- **Adversarial deep-audit (2026-12-04, main `e5f25db`):**
  verdict NOT RECONCILED — 8 BLOCKERs (Python F2 fixed by PR
  #11; Flutter B1–B4; native B1; docs B1 frozen reference void,
  B2 S5-as-draft), see
  `vision-engine-adversarial-audit-2026-12-04.md` (operator's
  copy). Fix PRs are built as drafts, one track at a time.
- **Frozen reference — OPEN DECISION for Glenn:** the
  `flutter-final-v2` tag named in the manifest was never
  created; `tools/verify_reference.py` exits 1 at main
  `e5f25db` (101 files differ, all CRLF-explained). Gate mechanics
  repaired by merged PR #12 (2026-12-04, `9aeb036`); Glenn's
  re-freeze-vs-retire decision still open. Until settled, MP8's
  certification cannot ground an MP9 decision.
- **G2's only remaining item:** the real-shot read-only smoke
  (Glenn-side operator paste, B160V, never committed).

## Implementation record (2026-11-15–17, main `9c3a2aa` — historical)

- **S1 MP6 device re-run (2026-11-17):** 13/13 instrumented tests
  PASS on **BLU B160V, Android 14** (ADB serial
  `7040016025040287`) — `ExtractorDeviceTest` 6/6,
  `ThumbsDeviceTest` 6/6, `PipelineDeviceTest` 1/1; Gradle `BUILD
  SUCCESSFUL` in 1m 32s; instrumented XML reports independently
  checked. **Hardware substitution:** the S1 spec named the Moto G;
  the run used the BLU B160V instead. No Moto G coverage is claimed.
  **ACCEPTED 2026-11-17 for the tested BLU B160V hardware scope:**
  run head commit `18c45c6` (confirmed); an observed second run was
  `BUILD SUCCESSFUL` in 25 seconds, watched in full by the operator,
  with no folder picker appearing at any point; DCIM isolation is
  supported by source inspection (suites stage bundled synthetic
  fixtures in app-private `ve_mp4`/`ve_mp5`/`ve_mp6`; inspected test
  execution paths contain no DCIM access, user-media renaming, or
  folder-picker launch — source-code evidence of isolation, not a
  complete filesystem-access trace). No additional S1 device run is
  required for this substituted hardware acceptance.
- **S2 native rename port (PR #4, merged 2026-11-16,
  `4ef05e7`):** `vision-core` rename package — strip, `buildPlan`,
  manifest codec (6-column Dart form), dependency-ordered execution,
  undo; 38 tests incl. golden replay of all 6 Dart fixtures;
  JUnitCore OK (93) with the pre-existing suite.
- **S3 SAF picker + grants (PR #5, merged 2026-11-16,
  `2223beb`):** system folder picker (`StartActivityForResult` +
  `ACTION_OPEN_DOCUMENT_TREE`, READ+WRITE persistable grants),
  DataStore grant store (`vision_grants`), folder list UI with
  Re-pick/Forget, lookup-only launch health check. Follow-up fixes:
  coroutines-core explicit dep (`65a27a9`), `preferencesDataStore`
  import (`67275cf`), vision-core dep (`86c47c3`), stale-test
  rewrites (`eb696b9`), manifest activity (`bf0e480`). Host gate
  green on the laptop. Device: grant + discovery proven on B160V
  (Stage A); reboot + reinstall survival verified with the S4B/S4C
  runs (see PR #7); revoke-then-re-pick NOT verified — open item.
- **S4 Renamer screen (PR #6, merged 2026-11-17,
  `5ea6c2c`):** two-tab shell (Folders | Renamer), preview → execute
  → honest manifest → undo via S2 + S3; `renameDocument` mechanism
  with verify-by-re-query; app-private manifest
  (`renames_<epochMillis>.csv`) + `CreateDocument` export; host gate
  BUILD SUCCESSFUL in 1m 40s (four tasks green).
- **PR #7 S4-FIX-01 (merged 2026-11-17, `b0d2b36`):** destination
  preflight via parent enumeration (3 outcomes) + post-rename URI
  preserved for undo; 6 Robolectric backend tests; host gate green.
  Hardware acceptance on B160V at head `4c444db` (recorded as a
  comment on PR #7): S4B synthetic rename/Undo passed (zero-byte
  synthetic files, all four restored with identical SHA-256), S4C
  real-media rename/Undo passed (a real nonempty JPEG and a
  screen-recording MP4 copied into `Pictures/VE_TEST_S4C`, 41.5 MB
  MP4 byte-identical), SAF grants survived reboot + same-signature
  reinstall, app-private manifests survived reinstall, post-rename
  SAF document URI verified, no live DCIM touched. No copied DCIM
  directory was tested; that requirement remains unverified.
- **PR #8 Python safety residuals (merged 2026-11-17,
  `18c45c6`):** exclusive manifest creation (mode `"x"` +
  pre-check), manifest alias guard (exit 2), dependency-aware undo
  (pending-map + vacated-set), 12 adapted safety tests, parity
  probe Dart-path fix + chain-execution assertion; pytest 30 passed
  (18 + 12), flake8 clean, CI pass.
- **S5 MP7 Viewer (PR #10, merged 2026-11-19 by Glenn, head
  `03a2366` — squash-merge head, on main via `f14082a`; NOT a
  merge commit):** the SAF URI gap is closed — `MediaPipeline`
  now probes + thumbs URI-only sources via the existing
  `probePhotoUri` / `probeVideoUri` / `grabFrameDescriptor`
  paths (descriptors closed in `finally` on all paths; 64 MB
  photo cap, 512 video maxSide, 100 / 32 MB cache); new
  `ViewerPipeline` interface, `DetailFields.kt` (11 photo / 10
  video fields, corrected dims, `—` for unknown, provenance
  chip per row, raw-tag badge), `ViewerViewModel` (page size 50,
  generation-guarded cancellation, grant-lost keeps records,
  one retained pipeline across pages, progressive per-record
  publishing, retained Bitmaps capped at 12 with restore on
  demand, tab-hide cancellation), `ViewerScreen`
  (third tab, grid → detail, Strip GPS button disabled as
  Phase 3), instrumented `UriPipelineDeviceTest` (4 tests) +
  test provider (fixtures staged via the instrumentation
  context's private dir). 53 new host-gate tests (11 core JVM +
  15 URI pipeline + 20 ViewModel + 6 screen + 1 new AppRoot;
  + 2 CorruptImage diagnostic tests; 4 instrumented device
  tests); 1 PipelineTest case renamed; vision-core JUnitCore
  OK (104) on this VM; pytest 30 passed. Independent audit
  requested changes (P0 missing `ensureActive` import — the
  first standalone check had missed it — plus P1 progressive
  publishing / shared pipeline / bitmap bound / tab-hide
  cancellation and P2 raw-tag badge); all addressed in the
  amended head. Host Gradle gate GREEN on the merge head;
  instrumented Viewer suite 4/4 GREEN in MP8
  (`docs/parity-mp8.md`, 2026-11-24, B160V). G2's only
  remaining item is the real-shot read-only smoke
  (Glenn-side, B160V) — see
  `blueprints/standalone-v1/S5-DEVICE-RUNBOOK.md`.
- **Remaining limitations (2026-11-17):** no Moto G coverage for
  the S1 run; S3 revoke/re-pick unverified; S4 stage (b)
  copied-DCIM requirement unverified; S4 stage (c) live DCIM
  never run (needs Glenn's separate go-ahead); symlinks
  undetectable through SAF (`skippedSymlink` stays 0 on that path);
  no native Gradle CI — only `python-app.yml`; S1 terminal
  transcripts, ADB device listing, and XML audit were supplied in
  the operator conversation but have not yet been archived in
  GitHub. S5: host gate GREEN + instrumented Viewer tests 4/4
  GREEN (MP8); real-shot read-only smoke still pending;
  `tools/verify_reference.py` fails on clean main `9c3a2aa`
  (28 files, same list as on the S5 branch — pre-existing,
  caused by PRs #1–#9 moving pinned files, not by the S5
  branch); NOTE 2026-12-04 (main `e5f25db`): the manifest was
  refreshed at `e5f25db` yet the gate still exits 1 — 101 files
  differ, all CRLF-explained; gate mechanics repaired by merged
  PR #12 (2026-12-04, `9aeb036`) + Glenn's freeze decision (open).
  The video URI retriever
  defaults over a `FileDescriptor` source are host-gate-
  verified, not proven on this VM.
- **Next:** G2 real-shot smoke (Glenn-side, B160V); S6 MP9
  decision (Glenn's call — MP8 done 2026-11-24, see
  `docs/parity-mp8.md`); adversarial-audit fix PRs as drafts.
  LICENSE is a separate owner decision (no LICENSE on main).

## Historical snapshot (2026-09-14 scaffold; subsequent dated entries below)

- **Standalone v1 spec (2026-11-15):** Glenn decided Vision
  standalone first (finish the renamer + viewer before lending the
  engine to Tagger/IndiOSINT). Spec lives in
  `blueprints/standalone-v1/` — S1 MP6 device re-run → S2 native
  rename port → S3 SAF picker/grants → S4 Renamer screen → S5 MP7
  Viewer → S6 MP8 parity + MP9 Flutter retirement, plus
  RECOMMENDATIONS (REC-01–REC-11, risks R-01–R-11) and a master
  CHECKLIST. PR #1 (`5f78388`, Python fixes, 18 tests) and PR #2
  (`d103ef6`, CI fixes) are merged on main. The MP6 device run is
  still the outstanding Glenn-side item (S1); no native rename,
  viewer, or folder picker exists yet.
  **Superseded 2026-11-17:** the MP6 device run is done (13/13 on
  BLU B160V, see Implementation record above); native rename (PR
  #4), folder picker + grants (PR #5), and the Renamer screen (PR
  #6) are all merged on main. The sentence above is kept for the
  historical record only.

- **Repo:** `C:\vision engine\` — git `main` tracks
  `github.com/GhostMan612/Vision-Engine` (init + push 2026-09-15:
  `fc4317f` scaffold, `28d7205` README merge). Contents:
  `rename_camera_prefixes.py`, `rename_min.py`, `dcim/` (empty),
  operating docs, `blueprints/`, `docs/`, `.opencode/`,
  `packages/rename_core/` (v0.1.0, 22/22 tests, analyze clean),
  `tools/parity_probe.py` (GREEN), `app/` (vision_engine, 5/5 tests,
  analyze clean, NEVER built — human builds in Android Studio),
  `packages/metadata_core/` (v0.1.0, 19/19 tests, analyze clean —
  Phase 2 Slice 1, models/provenance/codec/goldens only),
  2B extraction layer (Kotlin `MetadataBridge` + channel +
  `MetadataAdapter`, 18/18 host tests; exifinterface 1.4.1; NO Viewer/UI).
  **2B FORMALLY CLOSED 2026-09-15:** Moto G device suite 5/5 PASS
  (human-pasted `All tests passed!`), single-lane build clean — Invalid
  SDK hash episode resolved. G2 still open (needs Viewer + real-shot
  smoke).
- 2C IN PROGRESS 2026-09-15 (authorized): `packages/media_library`
  (models/ordering/cache, 17/17) + lister + `ThumbStore` + pipeline +
  device suite authored; `getVideoFrame` bridge; ADR-004. NO Viewer UI.
- PLATFORM DECISION 2026-09-15: GQ8=NO (Android-only forever) →
  native Kotlin + Compose is the target; Flutter `main` is the frozen
  reference. Migration blueprint
  (`blueprints/NATIVE_ANDROID_MIGRATION_BLUEPRINT.md`) + ADR-005 written;
  HISTORICAL ONLY: at that moment no native implementation had started;
  subsequent MP0–MP6 implementation below supersedes this line.
- MP0 REFERENCE FREEZE 2026-09-15: tag `flutter-final` (see handoff);
  `FLUTTER_REFERENCE_BASELINE.md` + manifest (137 files hashed
  at the freeze; the manifest at main `e5f25db` lists 327 files,
  1,712,037 bytes — the reference was NOT frozen in practice, see
  the 2026-12-04 record above) +
  `tools/verify_reference.py` (self-check green). Reference code frozen.
- MP1 NATIVE FOUNDATION 2026-09-15: `native/` (vision-core + android +
  app) builds green on frozen toolchain (AGP 9.1.0, Gradle 9.3.1, JBR 25):
  core 2/2, android lib compiles, app APK assembles (8.79 MB), app unit
  2/2 incl. Robolectric Compose launch. Deps: Compose BOM 2024.09.00,
  activity-compose 1.10.1, lifecycle 2.8.7, junit 4.13.2, Robolectric
  4.17. Manifest: zero permissions. NO Viewer, NO MP2.
- MP2 DOMAIN PORT 2026-09-15: vision-core holds metadata/media domain
  (48/48 JVM tests incl. golden replay of all 9 Flutter fixtures +
  Dart-byte-identical FNV vectors); Long used for int fields (Dart int
  is 64-bit — 4 GB+ file sizes survive); hand-rolled test-only JSON
  parser (zero new deps); boundary test intact. NO MP3, NO Viewer.
- MP3 SAF DISCOVERY 2026-09-15: `SafDiscovery` (DocumentsContract-direct
  single query, top-level only) + core `MimeTypes` (Turkish-proof) +
  17/17 Robolectric fake-provider tests; junit+robolectric test-scoped
  in android module (same pinned versions). NO MP4, NO Viewer.
- MP6 PIPELINE 2026-09-15: `MediaPipeline` (sequential loadPage +
  thumbnailFor over MP4/MP5 layers, URI-less degradation, guarded reads)
  + 7/7 JVM tests; instrumented `PipelineDeviceTest` authored+compiled,
  DEVICE RUN BLOCKED (Moto G not visible to adb at session time — rerun
  per `docs/device-validation-mp6.md`). NO Viewer, NO MP7.
  **Superseded 2026-11-17:** the device run is done — 13/13 PASS on
  BLU B160V, Android 14 (Extractor 6/6, Thumbs 6/6, Pipeline 1/1),
  Gradle BUILD SUCCESSFUL in 1m 32s, XML reports checked. Hardware
  substitution for the Moto G named in the S1 spec; no Moto G
  coverage claimed. **ACCEPTED 2026-11-17** for the tested BLU
  B160V hardware scope (run head commit `18c45c6`; observed
  second run BUILD SUCCESSFUL in 25s, watched in full by the
  operator, no folder picker appeared). NO Viewer, NO MP7 (S5
  next, on Glenn's nod).
- MP4 EXTRACTION 2026-09-15: `ExifReader`/`VideoReader` mapping +
  `AndroidMetadataExtractor` (file/URI, guarded lifecycle) + 15/15 JVM
  tests + **device suite 6/6 PASS on Moto G (agent-run over adb)**;
  exifinterface dep declared in native module (same 1.4.1 pin);
  test-only androidx.test artifacts (cached versions). NO MP5, NO Viewer.
- MP5 THUMBNAILS 2026-09-15: `PhotoThumbs` (sampled decode + explicit
  Matrix rotation + exact width-256 + JPEG-85) + `VideoFrames`
  (first-frame ≤512px, guarded lifecycle) + cache wiring; 12/12 JVM
  tests; instrumented `ThumbsDeviceTest` 6/6 PASS on Moto G (agent-run);
  missing-asset setup failure diagnosed + fixed same session. NO Viewer,
  NO pipeline.
- 2C DEVICE CLOSED 2026-09-15: Flutter `pipeline_device_test` 6/6 PASS
  on Moto G (agent-run; folded-sort expectation corrected to verified
  truth). Full Flutter device story now green alongside native suites.
- **Gates:** G0 CLOSED, G1 CLOSED (host). D2 CLOSED/PASS on Moto G 2025
  (2026-09-15): RAW_RENAME WORKS on shared `Pictures/VE_TEST` (2/2 renamed,
  2/2 undo, cleaned, COMPLETE ×2 runs); photos/videos granted,
  storage denied (expected 33+). G2–G5 not started (G5 DCIM round-trip
  explicitly out of scope until tasked).
- **Toolchain (device-proven 2026-09-15):** `compileSdk = 37` pinned —
  `permission_handler_android` requires SDK 37 (template default 36 fails
  `compileDebugJavaWithJavac`). AGP 9.1.0 + Gradle 9.3.1 + debug APK on
  Moto G. minSdk 26 unchanged.

## Known-issue registry (check before touching the area)

| ID | Area | Issue | Status |
|----|------|-------|--------|
| K1 | Storage | Scoped storage: raw `File.rename` assumed blocked on shared DCIM (Android 10+) — but D2 PROVED it WORKS on Moto G 2025 in a user-picked folder (`Pictures/VE_TEST`). SAF-pick + raw rename is the validated primary; MediaStore deferred. Emulator ≠ device. | Closed 2026-09-15 — D2 evidence |
| K2 | Rename | Intra-batch + staying-put collisions must BOTH be checked (Python does both; naive ports miss one). | Pinned by BP-01 golden |
| K3 | Rename | Case gate: `img_`/`vid_` lowercase must NOT match by default. | Pinned by BP-01 golden |
| K4 | Metadata | EXIF orientation lies about W×H; viewer must correct before display. | Pinned by BP-02 fixture |
| K5 | Metadata | HEIF/DNG EXIF coverage differs Dart-`exif` vs native ExifInterface — fallback required. | Open — BP-02 owns |
| K6 | Edits | FFmpeg remux for tag-only writes destroys lossless guarantee — banned (tagger law). | Rule in RULES.md §3 |
| K7 | Tooling | PS 5.1 text pipelines corrupt source (mojibake + letter swaps). Editor tools only. | Rule in RULES.md §3 |
| K8 | Env | Hub Python 3.14 has few wheels (no TF). ML prototyping needs isolated 3.12 env in project lane. | Rule in RULES.md §1.2 |
| K9 | Tests | Real dart:io awaits in widget tests hang FakeAsync — wrap setup in `tester.runAsync` (hit 2026-09-14, Atlas law confirmed). | Closed — `app/test/widget_test.dart` |
| K10 | Dart | `List.join(',')` has no spaces; `List.toString()` does — never compare a join against a toString-shaped literal. Compare element-wise. | Closed — `storage_probe.dart` |
| K11 | Deps | file_picker 12 removed `FilePicker.platform` — use static `FilePicker.getDirectoryPath`. | Closed — `probe_screen.dart` |
| K12 | Build | `permission_handler_android` requires compileSdk 37 (template pins 36 → `compileDebugJavaWithJavac` fails). Pin 37 with justification comment; toolchain bumps stay in dedicated sessions (ADR-002). | Closed 2026-09-15 — device-proven debug build |
| K13 | Tests | Plain `test()` using MethodChannel mocks needs `TestWidgetsFlutterBinding.ensureInitialized()` first line in `main()` or every test errors with binding-not-initialized. | Closed — `metadata_adapter_test.dart` |
| K14 | Toolchain | TWO Flutter installs shared this project dir + pub cache (`C:\src\flutter` Dart 3.13.0 vs `C:\android\flutter` Dart 3.13.3): stale `hook.dill` reuse failed with "Invalid SDK hash". Fixed environmentally (`flutter clean` + rebuild under one SDK). NOTE 2026-09-15: `C:\src\flutter` no longer present in this environment — single-SDK (`C:\android\flutter`, Dart 3.13.3) going forward; all suites re-verified green under it. | Closed |
| K15 | Device truth | ExifInterface surfaces absent dimensions/orientation as `"0"` (not null): SOF-less JPEGs yield dims `"0"` (real camera files always carry SOF — fixture was at fault, fixed with SOF0); orientation `0` means absent (no camera writes it) → adapter maps to unknown, rotation/duration `0` stay known (legitimate). Retriever ignores mvhd duration without tracks (trackless file reports `0`, not 8340). Status `ok` counts EXIF/container fields only, else `partial` is unreachable. | Closed — 2B triage fix, host green, device rerun pending |
| K16 | Platform form | ExifInterface `getAttribute` renders RATIONAL tags as decimal strings (`1/120` → `0.008333333333333333`, IEEE-deterministic). Core exposure contract is opaque-String-verbatim, so the canonical form is the decimal: device assertions pin it exactly, no rational reconstruction, no approximation. | Closed — exposure fix, host green, device rerun pending |
| K17 | Futures | `Future.whenComplete` awaits a returned Future: a cleanup closure returning `map.remove(key)` (the future itself) self-deadlocks forever with zero diagnostics. Use block bodies for cleanup actions. Proven by m15/m18 isolation after a long zone/binding misdiagnosis. | Closed — 2C `ThumbStore._dedupe` fix |
| K18 | Tests | `await x!` on `tester.runAsync` yields contradictory analyzer diagnostics; always parenthesize `(await tester.runAsync(...))!` (proven by experiment). Related: flutter_test `test()` runs real-async fine — `testWidgets`+`runAsync` is ONLY for widget-pumping tests; pure-logic tests with real IO/engine futures must stay plain `test()`, never convert preemptively. | Closed — 2C host suites |
| K19 | Gates | `flutter test` compiles `test/` only — `integration_test/` breakage is invisible to it. The analyzer DOES cover `integration_test/`, but only if it runs AFTER those files exist. Always re-run `flutter analyze` as the last gate after adding/changing integration files. | Closed — missed `ThumbFetch` import caught on device lane |
| K20 | Tooling | Never open the same file for read+write in one Python expression (`open(p,'w').write(open(p).read())` truncates before reading — silently empties the file). Read fully, close, then write; verify byte counts after every scripted touch. | Closed — caught by post-touch grep, files restored byte-exact |
| K21 | Toolchain | `ffmpeg_kit_flutter 6.0.3` pins an artifact not served by repo.maven.apache.org and uses removed v1 embedding; `ffmpeg_kit_flutter_new 5.0.0` + Google's Maven Central mirror fixes both. `tflite_flutter` needs Java/Kotlin target alignment to 17; `options.release` is rejected by AGP. | Closed 2026-11-27 — ADR-011 |

## Decisions log (pointer — full text in `decisions/`)

- ADR-001 ACCEPTED 2026-09-14 (engine/adapters split — scaffold conforms).
- ADR-002 ACCEPTED 2026-09-14 (dep ceiling — v1 set: rename_core path,
  path_provider, shared_preferences, permission_handler, file_picker 12.3.0).
- D1 CLOSED (`com.visionengine`). D2 CLOSED/PASS (raw rename via
  user-picked folder validated; MediaStore deferred, rename_core frozen).
  D3/D4 deferred. D5 done (pushed; explicit-path discipline).
  GQ1–GQ5 locked 2026-09-15 (SAF source, bounds thumbs, docs corrected,
  Viewer visible when read-only exists, Moto G only). Phase 2 Slices 1+2B
  CLOSED host-side; device 2B run + Viewer slice NOT authorized — STOPPED.
- ADR-003 ACCEPTED 2026-09-15 (single native extraction path, no Dart
  exif pkg, exifinterface 1.4.1 pin, §24 build leg delegated to operator
  per RULES supremacy).
- ADR-005 recorded as PROPOSED on 2026-09-15; MP0–MP6 subsequently
  progressed on the native track. Formal acceptance signature not evidenced.
  See decision record for the documented implementation-vs-approval gap.

### Phase 4 (2026-11-24) — ADR-006 + G4

- BP-04 promoted per ADR-006: 4B (honest resize) — already shipped in Phase 3
  (`app/lib/features/manip/pixel_ops.dart`, tests green). No new code.
- 4A: cloud consent path (ADR-007) + on-device engine (ADR-010, 244 KB bundled
  segmenter, `MaskFn` seam, local flood-fill fallback when LiteRT allocation
  fails on B160V, `_edit.png` copy, source-byte proof, engine toggle).
- 4C: v1 GIF (ADR-008) + v2 MP4 via `ffmpeg_kit_flutter_new 5.0.0` (ADR-009/011)
  with optional user-supplied music.
- Gates: `dart analyze` (rename_core) No issues found!; `flutter analyze` No issues
  found!; `dart test` 29/29; `flutter test` 64/64 (5 erase + 3 slideshow + 2 DCIM — erase
  grew 3 → 5 after the 2026-11-24 session; total still 64/64 at main `e5f25db`);
  `flutter test integration_test -d 7040016025040287` 9/9 PASS (B160V); native
  Robolectric green. Evidence collected before the end-of-session cache purge.

### Phase 5 (2026-11-24) — DCIM round-trip (bounded, byte-preservation OK)

- Synthetic `IMG_20261124_a/b.jpg` created on B160V (`/sdcard/DCIM/VE_RT5`, device cleaned).
- Hub Python rename executed on pulled copy: `RENAMED 2/2, errors=0, collisions=0`.
- SHA-256 of both files identical before/after (pure-rename byte-proof OK).
- App-on-device UI leg added 2026-11-27 (`DcimScreen` + `DcimRenameService`);
  the 2026-11-24 leg itself drove only the host Python rename.

- Rename templates v1: `buildTemplates` + `templateName` in
  `packages/rename_core/lib/src/templates.dart`; `buildPlan` gained the
  additive optional `nameMapper` param (defaulted, behavior unchanged —
  verified by the full existing suite, 29/29 incl. golden + parity probe
  GREEN). Tests: `packages/rename_core/test/templates_test.dart`.
- Native EXIF ops: `ExifOps.kt` in `native/vision-android/src/main/kotlin/
  com/visionengine/android/meta/` (shiftDateTime, stripGps, setOrientation;
  all write→read-back verified) + `ExifOpsTest.kt` (Robolectric, green).
- Flutter host: `app/lib/adapters/manip_adapter.dart` +
  `app/lib/features/manip/{manip_models,pixel_ops,manip_screen}.dart` +
  `vision_engine/exif_ops` MethodChannel in `app/android/app/src/main/
  kotlin/com/visionengine/MainActivity.kt` + new Manip screen tab in
  `app/lib/main.dart`. Pixel ops via new `image` dep (4.13.1 in pubspec).
- Gates this session: `dart test` rename_core 29/29; `flutter analyze`
  "No issues found!"; `flutter test` 60/60 (incl. 3 erase + 3 slideshow tests) —
  end-of-session figure for 2026-11-24, before the 2 DCIM tests + 2 more erase
  tests landed (current figure 64/64 at main `e5f25db`); native
  `:vision-android:testDebugUnitTest` BUILD SUCCESSFUL; `tools/parity_probe.py`
  GREEN. `tools/verify_reference.py`: pre-existing BROKEN (22 files, as of the
  2026-11-24 session) from S5/S6 evolution; the new Phase 3 files join the
  frozen-manifest mismatch. NOTE 2026-12-04 (main `e5f25db`): the manifest was
  refreshed at `e5f25db` yet the gate still exits 1 — 101 files differ, all
  CRLF-explained; gate mechanics repaired by merged PR #12 (2026-12-04,
  `9aeb036`) + Glenn's freeze decision (open).
