# Vision-Engine — Repo State Snapshot (6 Dec 2026)

Generated from LIVE state on 6 Dec 2026 (`gh api` / `gh pr list`), not memory.
Main SHA verified live; PR states verified live. See
`docs/decisions/masterbook-closeout-2026-12-06.md` for Glenn's 6 Dec closeout calls.

## Main

- **Repo:** `GhostMan612/Vision-Engine` (public)
- **Main SHA:** `4d086776df5eb0eb59a71d60193c6bf2ebfec540`
- **Head commit:** `docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)`
  (committed 2026-12-05T05:55:59Z; pushed 2026-12-06T11:04:32Z)
- **Default branch:** `main`
- **Local clone note:** `~/workspace/vision-engine` sits on
  `docs/handbooks-testing-qa-10pack-2026-12-04` at `c89499f` (= PR #35 head).
  No-fetch method used throughout; local main ref was not refreshed.

## Open PRs — 14 total, ALL DRAFT

### Handbook draft PRs (5) — all MERGEABLE / UNSTABLE

| # | Title | Head branch |
|---|-------|-------------|
| 39 | docs(handbooks): add CV / OCR / Drone 10-Pack Masterbook (v1.1 Patched) | docs/handbooks-cv-ocr-drone-10pack-2026-12-04 |
| 38 | docs(handbooks): add Multimedia / MediaStore / FFmpeg / Whisper 10-Pack Masterbook | docs/handbooks-multimedia-mediastore-ffmpeg-whisper-10pack-2026-12-04 |
| 37 | docs(handbooks): add OSS Licensing / Compliance / SBOM 10-Pack Masterbook (v1.1 Patched) | docs/handbooks-oss-licensing-compliance-sbom-10pack-2026-12-04 |
| 36 | docs(handbooks): add Play Billing & Store Release 10-Pack Masterbook | docs/handbooks-play-billing-release-10pack-2026-12-04 |
| 35 | docs(handbooks): add Testing / QA 10-Pack Masterbook (v1.2 Patched) | docs/handbooks-testing-qa-10pack-2026-12-04 |

### Code draft PRs (9) — all CONFLICTING / DIRTY (need rebase before merge)

| # | Title | Head branch |
|---|-------|-------------|
| 32 | perf(renamer): render plan preview in a keyed LazyColumn (PERF-5) | fix/perf-lazycolumn-renamer |
| 30 | perf(viewer): mark ViewerRecord and ViewerCounts @Immutable (PERF-4) | fix/perf-immutable-viewer |
| 29 | feat(native): Perfetto instrumentation — profileable + trace slices (PERF-2) | fix/perf-perfetto-instrumentation |
| 28 | fix(dart): contain manifest-driven undo inside the adapter directory (MCP-3) | fix/dart-undo-path-jail |
| 27 | fix(dart): failed MP4 export leaves no partial file at the destination (FF10-1) | fix/dart-mp4-atomic-output |
| 26 | fix(dart): dangling-symlink destination can no longer be overwritten (MCP-1) | fix/dart-rename-symlink |
| 16 | fix(native): rename-safety undo truth — unverified renames stay restorable, manifest written before execute, snapshot invalidated, undo resumable | fix/native-rename-safety |
| 15 | fix(flutter): MP4 slideshow framerate + EXIF manip safety | fix/flutter-slideshow-manip-safety |
| 14 | fix(flutter): rename ordering + manifest/proof integrity | fix/flutter-rename-integrity |

### Recently merged

- **PR #31** — `docs(handbooks): add Android Graphics 10-Pack Masterbook` —
  MERGED 2026-12-05T05:38:07Z.

## Reconciliation coordinator

- Glenn's full-reconciliation instruction (4 Dec 2026): "do anything and
  everything that you can do to fully reconcile this remote repo… Fix as much
  as you can from here and spec the rest for a local model to finish",
  repeated with "do it recursively… Merge and prune all green PRs."
- A reconciliation coordinator was dispatched 4 Dec to build batches off main,
  sequentially, one track at a time. It built the Wave 2 code PRs #26–#32
  (verified live 5 Dec) and PR #31 (merged). Main moved `8ffc585` → `2057fd6`
  (PR #24 merged) during its run.
- **Status at last flush: the Vision-Engine side chat's last visible reply to
  the instruction was a canned refusal after a safety-policy message removal.
  Phoenix sent that chat a recovery instruction (do not repeat the removed
  content, re-read the last coordinator handoff, check live state first, post
  a substantive status). Outcome of the recovery was still PENDING — not
  confirmed in this snapshot. Do NOT touch the coordinator's work; this
  knowledge-base operation is docs-only on a fresh branch.**
- Glenn is sole merge authority; nothing merges without his call.

## Open decisions (Glenn's call)

From the audit record (still standing, 4 Dec 2026):

- **Re-freeze vs retire the freeze** — honest re-freeze means: create/push
  `flutter-final-v2` at a real final head + regenerate the manifest from the
  tagged tree + verify exit 0.
- **Templates / library / settings wire-or-delete** — incl. `ExifOps`.
- **MP9 vs the active Flutter stack.**
- **DCIM ADR + INTERNET-permission call.**

From the 6 Dec 2026 closeout (see
`docs/decisions/masterbook-closeout-2026-12-06.md`):

- **QA D15 (closed by Glenn):** adopt the v1.2 M15 fields verbatim; one JSON
  file per run at `docs/qa/runs/<date>_<sha>.json`; status enum
  `pass | fail | flaky | quarantined`. Overrides the single-accumulating-file
  recommendation.
- **Flutter D1/C9 (parked):** C9 stays parked until the D1 product call —
  which Flutter apps, if any, to monetize. Vision-Engine is a Flutter app in
  scope of that call.

## Live catches (all NOT RECONCILED — Glenn-led code builds from here)

Batch C audits, DONE 5 Dec 2026 vs main `4d08677` — 5 new MINORs, 0 blockers,
0 majors. No open PR covers any of them:

- **CV11-1** (MINOR): `tfliteMask()` creates a NEW TFLite Interpreter on every
  erase — `tflite_mask.dart:22` calls `_createInterpreter()` per invocation,
  reloading the 249,537-byte `selfie_segmenter.tflite` asset; zero caching in
  `app/lib/`; no leak (`close()` in `finally`). Fix shape (CV-D11): one warm
  Interpreter behind a single-slot guard, dummy warmup tensor on load, closed
  on dispose. Findings: `~/workspace/ve-audit-cv11-1-findings.md`.
- **LIC-1** (MINOR): zero attribution for the shipped Full-GPL FFmpegKit
  binary — `ffmpeg_kit_flutter_new` 5.0.0 locked is the Full GPL variant
  (`ffmpeg-kit-full-gpl:2.3.0`, libx264 in build); ADR-009's
  "GPL-3.0-or-later noted in pubspec metadata" never landed; zero
  LICENSE/NOTICE/THIRD_PARTY files, zero AboutLibraries/`showLicensePage`
  surface. MINOR only because unreleased (versionCode 1, no Play listing);
  release-blocking at first distribution. Fix: `THIRD_PARTY_LICENSES.md` +
  pubspec metadata note + Settings Licenses entry via built-in
  `showLicensePage`; deliberately does NOT create a root LICENSE (OSS-D2,
  Glenn's call alone). Findings: `~/workspace/ve-audit-lic-1-findings.md`.
- **LIC-2** (MINOR): no model-card manifest for `selfie_segmenter.tflite`
  (249,537 bytes) — no model_id / weight_license / SHA-256 / terms; weight
  license unverified and not asserted.
- **MM-1** (MINOR): ExifInterface pinned 1.4.1 in both modules
  (`app/android/app/build.gradle.kts:65`,
  `native/vision-android/build.gradle.kts:28`) vs book's verified 1.4.2; safe
  bump, one version string in two files, no call-site change.
- **MM-2** (MINOR): GPL FFmpegKit build + libx264 encode
  (`slideshow_service.dart:114`) with zero buildconf verification in repo or
  CI; ADR-011:28-29 records the APK is GPL-3.0 affected. Decision MM-D6:
  LGPL build + MediaCodec, or explicitly accept the GPL-3.0 effect, before
  first Play upload. Findings: `~/workspace/ve-audit-mm-1-findings.md`.

Delta tracks, DONE 5–6 Dec 2026 vs main `4d08677`:

- **QA v1.2 delta — DONE 6 Dec, 0/0/0, no new findings.**
  `~/workspace/ve-audit-qa12-1-findings.md`. C2 fixed book-side (QA-M15 format
  complete); D15 settled by Glenn's closeout call above. QA11-1 still live
  (no rotation/config-change test); QA10-1/2/3 still live (manifest CSV
  exact-bytes golden; TFLite eraser output-quality eval — `erase_service.dart:136`
  still sets `changed: true` unconditionally; Python suite never run
  shuffled). No device-results log exists yet (`docs/qa/` does not exist).
- **OSS v1.1 delta — DONE 5 Dec, 0/0/2.**
  `~/workspace/ve-audit-oss11-1-findings.md`. OSS11-1: Pack 9 gate's severity
  filter does not block unknown licenses — fix is one token
  (`"UNKNOWN,HIGH,CRITICAL"`). OSS11-2: PR #37's `docs/handbooks/README.md`
  repeats two already-corrected claims (ML Kit/CameraX forced-pins sentence;
  "license findings carry no severity" premise) — two-line edit, foldable
  into the coordinator's manifest-regen pass. D12 designed: pinned PURL
  waiver (`.license-waivers.json`) for the two FFmpegKit entries, review_by
  2027-12-05; choosing LGPL + MediaCodec deletes the waivers. Also:
  **CVE-2026-33634 confirmed** — trivy-action tags force-pushed to
  credential-stealing malware 19 Mar 2026; the trivy-action SHA pin is
  non-negotiable.

## Wave 5 note

No repo-specific Wave 5 audit reports landed for Vision-Engine. Do not invent
any. The QA v1.2 delta findings above are a delta-track outcome, not a Wave 5
audit report.

## What this snapshot does NOT cover

- No code builds, no merges, no PR state changes — docs only. Code builds are
  Glenn-led from the side chats.
- Device-only verification (Moto G / laptop gates) is Glenn-side.
