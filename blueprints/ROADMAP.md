# ROADMAP.md — Vision Engine (phase tracker)

> Status tokens: `[x]` done · `[~]` in progress · `[ ]` todo · `[-]` deferred/dropped. Gate per phase in `CHECKPOINTS.md`.

## Phase 0 — Foundation & spec [x] (closed 2026-09-14)
- [x] Python truth analyzed (`rename_camera_prefixes.py` 387 L + `rename_min.py` 43 L)
- [x] Reference survey (6 Sovereign dirs, read-only) + toolchain verify (Flutter 3.47 / Dart 3.13 / hub Python 3.14.6)
- [x] Operating docs freeze (`RULES.md`, `AGENTS.md`, `SESSION_HANDOFF.md`, blueprints, agents/commands, docs matrix)
- [x] `C:\venv-hub\vision-engine\` helper lane (requirements + README, no settings touched)
- [x] Master blueprint v1.0 frozen + `decisions/ADR-001` + `ADR-002` (both ACCEPTED at scaffold)
- Gate: G0 CLOSED.

## Phase 1 — Core renamer (port + prove parity) [x] (host side closed 2026-09-14)
- [x] `packages/rename_core`: `stripLeadingPrefix`, `buildPlan` (3 collisions, sort), manifest CSV codec, undo-order codec
- [x] `test/golden/`: 6 fixtures (leading-only, case gate, empty skip, collision trio, sort, recursive)
- [x] `tools/parity_probe.py`: Python `build_plan` vs Dart `buildPlan` — GREEN (6/6 + byte proof)
- [x] `app/` rename preview screen (dry-run default) wired to `rename_core` on app-private dir first (no MediaStore yet)
- Gate: G1 CLOSED (host). Device round-trip tracked under G5/D2.

## Phase 2 — Metadata viewer (read-only first) [~] (2C authorized + in progress 2026-09-15; Viewer UI built natively as MP7 — see the 2026-12-04 update below)

> Platform track (GQ8=NO): native Kotlin + Compose is the migration
> target — see `NATIVE_ANDROID_MIGRATION_BLUEPRINT.md` + ADR-005. No
> implementation started; 2D stays locked until kickoff. MP0 reference
> freeze done (`flutter-final` tag + baseline + manifest). MP1 native
> foundation done (core/android/app build green, APK assembles). MP2
> domain port done (48/48 golden replay, no new deps). MP3 SAF discovery
> done (core 55/55 + 17/17 Robolectric, no MP4). MP4 extraction done
> (32/32 JVM + device suite 6/6 PASS on Moto G, agent-run). MP5 thumbnails
> done (12/12 JVM + device 6/6 PASS on Moto G, agent-run; no Viewer, no
> pipeline). 2C Flutter device suite 6/6 PASS (agent-run). MP6 pipeline
> implemented + JVM-green; device run blocked (Moto G not on adb —
> rerun per `docs/device-validation-mp6.md`).
>
> **Update 2026-12-04 (main `e5f25db`):** the block above is the
> 2026-09-15 snapshot. Since then: MP6 device run DONE 2026-11-17
> (13/13 PASS on BLU B160V, hardware substitution for the Moto G);
> MP7 Viewer merged 2026-11-19 (PR #10, head `03a2366`); MP8 done
> 2026-11-24 (native instrumented 17/17 + Flutter 2C 1/1 on the
> B160V, `docs/parity-mp8.md`). G2's only remaining item is the
> real-shot smoke (Glenn-side, B160V).
- [x] `packages/metadata_core`: `PhotoMeta`/`VideoMeta` + provenance enum + fixture JSON (19/19 tests, analyze clean; no app code, no new deps)
- [x] 2B extraction layer: Kotlin bridge + channel + `MetadataAdapter` (18/18 host tests); device integration test authored, human Moto G run pending; NO Viewer/UI started
- [x] 2B triage 2026-09-15 (SOF fixture, orient-0 normalization, status-rule fix, duration truth) — host green, device rerun pending; no 2C
- [x] 2B FORMALLY CLOSED 2026-09-15: Moto G device suite 5/5 PASS, single-lane build clean; G2 still open (Viewer + real-shot smoke)
- [-] Adapter: `exif` + ExifInterface fallback (photo); MediaMetadataRetriever bridge (video) — SUPERSEDED: the Dart `exif` package was never adopted (ADR-003: single native extraction path, ExifInterface 1.4.1). The native ExifInterface + retriever bridge is the implementation (MP4, device 6/6 on Moto G 2026-09-15).
- [x] Viewer UI: grid → detail, orientation-corrected dims, unknown-as-`—`, provenance chips, GPS→strip shortcut (routes to Phase 3, no silent edit) — done natively as MP7 (PR #10, merged 2026-11-19); instrumented 4/4 green in MP8.
- Gate: G2 (viewer shows synthetic EXIF/video fixtures correctly; analyzer zero; real-shot smoke on the B160V — operator-supplied, never committed)

## Standalone v1 — spec (2026-11-15)

> Decision 2026-11-14: Vision standalone FIRST — finish the renamer +
> viewer before lending the engine to Tagger/IndiOSINT. Full spec in
> `blueprints/standalone-v1/` (README + S1–S6 + RECOMMENDATIONS +
> CHECKLIST), drafted against main `d103ef6` after PR #1 (Python
> fixes, 18 tests) and PR #2 (CI fixes) merged. Order: S1 MP6 device
> re-run → S2 native rename port → S3 SAF picker/grants → S4 Renamer
> screen → S5 MP7 Viewer → S6 MP8 parity + MP9 Flutter retirement.
> Phase 3 edits, rename templates, and the advanced lane stay out
> of v1. Open decisions D1–D12 are listed in
> `blueprints/standalone-v1/README.md` §5 — none settled in the
> spec PR.

## Phase 3 — Simple manipulation (explicit + verified) [x] (2026-11-24)
- [x] EXIF date-shift, GPS-strip, orientation-fix (in-place, write→read-back)
- [x] Crop / resize / compress (copy-default `*_edit`; replace only on opt-in)
- [x] Rename templates v1 (timestamp `yyyyMMdd_HHmmss` via `buildTemplates` → `buildPlan`)
- [x] `image`-package pixel ops (crop, resize/compress; no new app behavior beyond entry point)
- Gate: G3 — analyzer zero + host tests green (dart 29/29; flutter 54/54 at the Phase 3 session snapshot, before the erase/slideshow tests landed — end-of-session figure 60/60, current 64/64 at main `e5f25db`; native
  `:vision-android:testDebugUnitTest` green; rename_core `dart test` green).
  Device smoke for the Phase 3 session ran on the B160V instead of the
  Moto G (see evidence under G3 flips in CHECKPOINTS.md). The Moto G
  evidence cited for G3 elsewhere is the D2/2B record (2026-09-15),
  not the Phase 3 session.

## Phase 4 — Advanced lane [x] (all promoted slices implemented 2026-11-27)
- [x] BP-04 spec review; ADR-006: 4B honest resize (already shipped in Phase 3)
- [x] 4A eraser: ADR-007 cloud consent path + ADR-010 on-device TFLite segmenter
  (244 KB bundled model, `MaskFn` seam, `_edit.png` copy, source-byte proof,
  engine toggle). `flutter test` 64/64.
- [x] 4C slideshow: ADR-008 GIF, ADR-009 MP4 + optional user-supplied music
  (`ffmpeg_kit_flutter_new 5.0.0`, ADR-011 build fixes). `flutter test` 64/64.
- [x] Device suites authored: `on_device_erase_device_test.dart`,
  `mp4_device_test.dart`, `dcim_rename_device_test.dart`.
- [~] BP-04 residual (NOT claimed): general-object RMBG/U²-Net model,
  Real-ESRGAN-class upscale — deferred, larger models + perf gates needed.
- Gate: G4 — ADR-006..011 on record; host gates green; B160V device suite 9/9
  PASS (2026-11-27).

## S6 — MP8 parity + MP9 retirement [~] (MP8 done 2026-11-24; MP9 DEFERRED with a trigger, decided 2026-12-10)

> MP8 ran 2026-11-24 (`docs/parity-mp8.md`): 9 goldens byte-identical,
> parity probe green, FNV keys identical, native instrumented suites
> 17/17 green on the BLU B160V + Flutter 2C 1/1 green, discrepancy
> table empty, airplane-mode flow done. G2's only remaining item is
> the real-shot smoke (Glenn-side, B160V).
>
> **MP9 DECIDED 2026-12-10 (Glenn): DEFER WITH A TRIGGER.** `app/` is
> retired only after native `:vision-app` covers manip / erase /
> slideshow / the DCIM leg. Until the trigger fires, the Flutter app
> stays the product shell and the native app is the migration target.
> The frozen-reference program is retired in the same decision
> (Flutter is the active stack; no `flutter-final-v2` tag).

## Phase 5 — Android shell hardening [~] (shell + D2 done; DCIM round-trip done 2026-11-24)
- [x] BP-05 shell: `com.visionengine`, minSdk 26, compileSdk 37 (device-proven), 64-bit ABIs, permissions, settings persist, probe screen
- [x] D2 evidence CLOSED/PASS (Moto G 2026-09-15): raw rename via
  user-picked folder validated → SAF-pick + raw rename stays primary;
  MediaStore adapter NOT justified → deferred, rename_core/behavior frozen
- [x] DCIM round-trip: Phase 5 host Python byte-proof (2026-11-24) + app-on-device
  UI leg (2026-11-27): `DcimScreen` + `DcimRenameService` (folder pick, dry-run,
  FNV-1a before/after proof, CSV manifest, undo), new tab in `main.dart`.
