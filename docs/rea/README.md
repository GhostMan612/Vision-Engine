# Vision-Engine REA Specs — Clean-Room Behavioral Specs

Distilled from REA passes 1–3 and the auto-copy spec pack into build
instructions a laptop model (Tinsel) can implement from without re-reading
the pass reports. **Docs only — no candidate code is pasted anywhere in
this directory.** Each spec describes the BEHAVIOR to implement, the source
candidate and its license verdict, the target Vision files, and acceptance
criteria + verification.

- **Distilled:** 2026-12-08, from main `cef63f8` (verified by direct read of
  the main tarball; zero open PRs at placement).
- **Sources:** `~/workspace/your_files/vision-engine-rea-pass-1-2026-12-07.md`,
  `vision-engine-rea-pass-2-2026-12-07.md`,
  `vision-engine-rea-pass-3-2026-12-08.md`,
  `vision-engine-rea-autocopy-spec-2026-12-07.md`,
  `rea-decomp-scope-2026-12-07.md`.
- **Status of the source items:** the auto-copy spec was written 7 Dec
  against main `4d08677`, when the nine code PRs were still open. By
  `cef63f8` all nine code PRs plus the splash PR have merged, and the P0
  remediation campaign (PRs #52–#54) landed. Each spec below records its
  status on `cef63f8` (OPEN / PARTIALLY DONE / DONE / DECISION /
  DEFERRED / DESIGN NOTE) as verified by direct read — items already
  implemented are recorded as DONE with the evidence, not re-spec'd as
  open work.

## The OSS-D2 gate (binding, on every spec)

**Vision-Engine has NO license file on main.** No code from any other
project — permissive or copyleft — may be copied into Vision until Glenn
makes the license decision (OSS-D2). Every spec marked
**reusable-gated** means: license-compatible in principle (permissive
license) + attribution kept, **gated on OSS-D2**. Every spec marked
**ideas-only** means: study the pattern and re-implement from scratch in
Vision's own code — never paste source, OSS-D2 or not. GPL / AGPL /
EUPL-1.2 and proprietary items are ideas-only in any case.

**The COPY half is NOT part of this distill.** These specs are the
distill (docs). The copies themselves are Tinsel's builds, one draft PR
each, only after OSS-D2 is decided. The auto-copy spec pack already
exists for Tinsel; these specs are its repo-placed, current-state form.

## How to read a spec

- **Status** — on main `cef63f8`, verified by direct read. DONE means the
  behavior is already in the tree (evidence cited); the remaining work, if
  any, is verification (usually a device check).
- **License verdict** — reusable-gated or ideas-only, with the source
  candidate, commit/release checked, and license.
- **Current state on main** — what the Vision code does today (file:line
  at `cef63f8`).
- **Behavior to implement** — behavioral description only. No candidate
  source code is reproduced.
- **Target** — exact Vision files.
- **Acceptance** — observable pass conditions.
- **Verification** — which laptop gate proves it (Gradle / Flutter /
  device on the BLU B160V, serial `7040016025040287`, Android 14 / API 34).
- **Sequence** — what it waits on.

## Index

| Spec | Item(s) | What it covers | Source candidate + license verdict | Status on `cef63f8` |
|---|---|---|---|---|
| `a1-rename-truth-saf-rename.md` | A1 | Post-rename truth on the null-URI path: re-read before stamping SKIPPED | Amaze (GPL-3.0) + Material Files (GPL-3.0-or-later) — ideas-only | PARTIALLY DONE — #53 fixed the non-null verification downgrade; null-URI → SKIPPED seam still open |
| `a2-saf-rename-architecture.md` | A2 | One SAF filesystem seam, not per-call-site DocumentFile handling | Amaze (GPL-3.0) + Material Files (GPL-3.0-or-later) — ideas-only | OPEN |
| `a3-bulk-rename-pattern-language.md` | A3 | Typed bulk-rename pattern language with live preview | Aves (BSD-3-Clause) — reusable-gated; X-plore (proprietary) — ideas-only | OPEN |
| `a4-conflict-handling-name-validation.md` | A4 | Deterministic conflict resolution + name validation at plan time | X-plore (proprietary) + Amaze (GPL-3.0) + Material Files (GPL-3.0-or-later) — ideas-only | OPEN |
| `a5-exif-gps-strip-full.md` | A5 (C-M12) | Extend stripGps to the full 32-tag GPS IFD + identity set + XMP + thumbnail | Fossify (GPL-3.0-only) + exiv2 (GPL-2.0-or-later) + exif_kit (MIT) — ideas-only / pattern-only | OPEN — gpsTags still 18 tags |
| `a6-atomic-exif-writes.md` | A6 (CV10-1) | Atomic EXIF writes: temp file + rename, verified by re-read | exiv2 (GPL-2.0-or-later) + exif_kit (MIT) — ideas-only / pattern-only | OPEN — bare saveAttributes still |
| `a7-a8-slideshow-mp4-export.md` | A7 (B1) + A8 (FF10-1) | Slideshow framerate fix + atomic MP4 export | Vision-native (FFmpeg docs) + exif_kit shape (MIT) | DONE on main — device verification still owed |
| `a9-mp4-computed-edits.md` | A9 | MP4 metadata edits as computed (offset, bytes) pairs | Aves (BSD-3-Clause) — reusable-gated | OPEN — follow-up design item |
| `a10-api-level-storage-adaptation.md` | A10 | Branch storage ops by API level | Aves (BSD-3-Clause) — reusable-gated | OPEN |
| `a11-metadata-stack-safe-wrappers.md` | A11 | metadata-extractor + Safe* wrappers for untrusted files | Aves (BSD-3-Clause) — reusable-gated | OPEN |
| `a12-grant-flow-hardening.md` | A12 | Boolean persist helper + URI-shape validation + per-grant records | Material Files (GPL-3.0-or-later) — ideas-only | OPEN |
| `a13-move-ladder-deferred.md` | A13 | Move ladder (same-parent rename, cross-parent moveDocument + copy+delete fallback) | Material Files (GPL-3.0-or-later) + X-plore (proprietary) — ideas-only | DEFERRED — design only, do not build |
| `a14-undo-verbs-shared-filename-flow.md` | A14 | Undo verb naming + shared filename flow | Material Files (GPL-3.0-or-later) + Fossify (GPL-3.0-only) — ideas-only | DESIGN NOTE — no code |
| `a15-ffmpegkit-migration-decision.md` | A15 (MM-D6) | FFmpegKit migration: three options, Glenn decides | FFmpegKitNext + maintained fork (LGPL-3.0) — decision input only | DECISION — do not settle |
| `a16-cloud-erase-hardening.md` | A16 (QAD-2) | Cloud-erase hardening (timeout, HTTPS-only, response validation, contract test) | Fossify (GPL-3.0-only) — ideas-only (posture) | OPEN — gated on CV-D12 keep/cut |
| `a19-collection-index-decision.md` | A19 (K2-3) | Collection index decision brief (Room vs filesystem-scan-as-design) | Aves (BSD-3-Clause) — ideas-only | DECISION BRIEF — do not build |
| `b1-pinch-zoom-pan.md` | B1 (G-3) | Pinch-zoom / pan (SSIV depth + PhotoView gestures + Aves magnifier) | SSIV (Apache-2.0) + PhotoView (Apache-2.0) — reusable-gated / pattern-only; Aves (BSD-3-Clause) + X-plore (proprietary) — ideas-only | OPEN |
| `b2-coil-loader-stack.md` | B2 | Coil 3 loader: constraint-sized decode, EXIF-first sampling, bounded cache | Coil (Apache-2.0) — reusable-gated | OPEN |
| `b3-video-thumbnail-rotation.md` | B3 (SN-1) | Video thumbnails respect rotation (one-line fix shape) | Coil (Apache-2.0) + SSIV (Apache-2.0) — reusable-gated | OPEN |
| `b4-thumbnail-cache-identity.md` | B4 | Thumbnail cache identity key incl. rotation | Amaze (GPL-3.0) — ideas-only; Coil (Apache-2.0) — reusable-gated | OPEN |
| `b5-dart-isolate-decode.md` | B5 (DF-2) | Isolate.run for Dart decode/encode (Vision-native; no candidate) | None — Vision-native | OPEN |
| `b6-gif-streaming-downsampled-decode.md` | B6 (DF-3) | GIF streaming / downsampled decode (native Coil half + Dart half) | Coil (Apache-2.0) — reusable-gated (native half); Dart half Vision-native | OPEN |
| `b7-editor-save-as-default.md` | B7 | Editor: Save As by default, Overwrite Original explicit | Fossify (GPL-3.0-only) — ideas-only | OPEN |
| `b8-gallery-strip-folder-slideshow.md` | B8 | Gallery strip + folder slideshow | X-plore (proprietary) — ideas-only | OPEN |
| `g10-1-jankstats-frame-measurement.md` | G10-1 (pass 3) | In-app frame measurement via JankStats | Now in Android (Apache-2.0) — reusable-gated | OPEN |
| `perf-1-device-performance-baseline.md` | PERF-1 (pass 3) | Device performance baseline (baseline profiles + macrobenchmark) | Now in Android (Apache-2.0) — reusable-gated | OPEN |
| `qa10-2-eraser-output-quality.md` | QA10-2 (pass 3) | Eraser output-quality evaluation (confidence rule + mask-health gate) | react-native-removebg (MIT) + seglint (MIT) — reusable-gated | OPEN — needs Glenn's real-photo fixture |
| `df1-atomic-dart-manifest-writes.md` | DF-1 (A17 + pass 3 §5) | Atomic Dart manifest writes + write-before-execute | NxFs / nucleus_flutter_toolkit (MIT) — reusable-gated; LibreKAT (EUPL-1.2) — ideas-only; exif_kit (MIT) — pattern-only | PARTIALLY DONE — #54 added writeTextAtomically; write-before-execute still open |
| `cv11-1-tflite-session-reuse.md` | CV11-1 (A18 + pass 3 §6) | Single TFLite Interpreter session + rotation as segmentation input | TFLite sample + ML Kit sample (Apache-2.0) — reusable-gated | OPEN |

## License table (all verdicts, one place)

| Candidate | License (verified live in passes 2–3) | Verdict for Vision |
|---|---|---|
| Aves Libre (`deckerst/aves`, `develop` `a0a34d2c`, v1.15.14) | BSD-3-Clause | Reusable-gated (permissive + attribution, OSS-D2-gated) |
| Fossify Gallery (`FossifyOrg/Gallery`, `main` `18e69d63`, v1.14.3) + Commons | GPL-3.0-only | Ideas-only — clean-room spec, never paste |
| Amaze File Manager (`TeamAmaze/AmazeFileManager`, `release/4.0` `a4326abf`, v3.11.5) | GPL-3.0 | Ideas-only — clean-room spec, never paste |
| Material Files (`zhanghai/materialfiles`, `master` `93c33396`, v1.7.5) | GPL-3.0-or-later | Ideas-only — clean-room spec, never paste |
| X-plore (Lonely Cat Games, v4.53.08) | Proprietary | Understanding-only — behavioral spec, never paste |
| F-Stop Gallery (Seelye Engineering, 5.5.502) | Proprietary | Ideas-only from public sources; APK not obtained, no decomp |
| PhotoView (`Baseflow/PhotoView`, `master` `565505d5`, tag 2.3.0) | Apache-2.0 | Pattern reference ONLY — do NOT adopt as a dependency (unmaintained since 2022) |
| Coil (`coil-kt/coil`, `main` `62da3e73`, 3.6.3) | Apache-2.0 | Reusable-gated — library dependency, OSS-D2-gated |
| exiv2 (`Exiv2/exiv2`, main `95e9f03`, v0.28.9) | GPL-2.0-or-later | Ideas-only — spec facts (tag names, render-then-swap), never paste |
| FFmpegKitNext (`arthenica/ffmpeg-kit-next`, main `d031df3`, 9.0.2) + maintained fork (`dev.ffmpegkit-maintained:ffmpeg-kit-full:8.1.9`) | LGPL-3.0 | Decision input only (A15); the fork artifact is the practical path if Option 1 is chosen |
| SubsamplingScaleImageView (`davemorrissey/subsampling-scale-image-view`, `master` `173e421f`, v3.10.0) | Apache-2.0 | Reusable-gated — library dependency, pin the artifact, fork plan required |
| TFLite image-segmentation sample (`tensorflow/examples`, `lite/examples/image_segmentation/android`) | Apache-2.0 | Reusable-gated — lifecycle pattern + Task API migration, OSS-D2-gated |
| exif_kit (`AbdeldjalilChougui/exif_kit`, main `7665d35`, pub.dev 0.1.0 only) | MIT | Pattern only — `prepareForSharing` shape, NOT the package |
| Glide (`bumptech/glide`, master `9e90449`, v5.0.10) | BSD/MIT/Apache-2.0 mix | License-only — no code pattern claimed, no Vision file maps to it |
| Now in Android (`android/nowinandroid`, head `2982e63`, 2026-10-20) | Apache-2.0 | Reusable-gated — JankStats wiring + baseline-profile module, OSS-D2-gated |
| react-native-removebg (`LordJayanta/react-native-removebg`, head `e11c3de`, release 0.1.1) | MIT | Reusable-gated — confidence → alpha rule, OSS-D2-gated |
| seglint (`Serdar1048/seglint`, default `main`, pushed 2026-12-05) | MIT | Reusable-gated — mask-health checks + thresholds, spec-only (Python dataset tool), OSS-D2-gated |
| nucleus_flutter_toolkit (`NxFs.writeAtomic`, v0.4.0, published 2026-10-01) | MIT | Reusable-gated — atomic-write shape, OSS-D2-gated |
| LibreKAT / Ocideck (`atomic_file.dart`, 504 lines) | EUPL-1.2 (copyleft) | Ideas-only — never copied |

## Decomp ledger (passes 2–3, carried)

- X-plore 4.53.08 APK (14,776,640 bytes; SHA-256
  `3af0e0e1888f8d6f389ddd4bbded02daebccca358d84f8ae6879fcb6b8d9cac8`) —
  obtained from the vendor's own site. apktool 3.0.3 decode SUCCEEDED;
  jadx 1.5.7 run 1 PARTIAL (OOM-killed at ~25%); jadx run 2 NOT COMPLETED
  (SIGTERM'd at ~3%); androguard 4.1.4 DEX scan COMPLETED (2 dex files,
  16,065 classes; app code only 50 classes under `com/lonelycatgames/`;
  zero invokes of `renameTo`, `ExifInterface`, `MediaStore`,
  `loadThumbnail`, `createWriteRequest` in app methods). Clean room:
  `~/workspace/rea-cleanrooms/vision-engine/x-plore/`. **No decompiled
  source appears in any pass report or in any spec in this directory;
  only the behavioral spec crosses.**
- F-Stop Gallery APK — **not obtained, decomp not performed.** No
  vendor-official APK download channel exists (only third-party mirrors,
  not used per scope rules). Ideas-only from public sources.
- Pass 3 — **no decomp performed.** No proprietary candidate was examined;
  no binary was decompiled; no clean room was created. All five gaps were
  answered by open-source candidates read directly.
- No other candidate was decompiled — the other candidates are
  open-source and were read from GitHub, not from binaries.

## What NOT to lift (carried from pass 2 §6 / auto-copy spec Appendix 1)

- **Fossify `removeValues()` 23-tag list** — an incomplete strip is worse
  than no strip (see A5).
- **Aves `FILE` branch** — direct file access; Vision is SAF-only by
  Glenn's S3 decision. The `FILE` branch is the regression path.
- **Amaze `SafRootHolder` single-global-root** — Vision's multi-grant
  `GrantStore` is already better; do not regress to one global root.
- **Amaze check-then-rename pre-checks** — the same TOCTOU shape as
  Vision's own `destinationExists` → `rename` bug.
- **exiv2 render-then-swap as "atomic"** — it is one rung below
  temp-file + rename (see A6).
- **FFmpegKit `full-gpl:2.3.0`** — what Vision ships now: retired,
  binary-removed, zero attribution. The migration is off it, not deeper
  into it (see A15).
- **libx264 under an LGPL migration** — the codec trap (A15): an LGPL
  `full` build cannot contain x264; swapping the group ID without
  changing the encoder breaks every encode.
- **PhotoView as a dependency** — unmaintained since 2022; pattern only
  (see B1).
- **SSIV upstream as a dependency without a fork plan** — quiet since Apr
  2024; pin the artifact or carry a fork (Jays2Kings / Mihon) (see B1).
- **exif_kit as a dependency as-is** — pub.dev 0.1.0 only, single
  maintainer, 2 months old; the `prepareForSharing` *shape* is the
  takeaway, not the package — and v0.2.0 isn't published (see A5).
- **X-plore / F-Stop anything as code** — proprietary; behavioral spec
  only, under Glenn's decision B.
- **Coil as a wholesale viewer replacement** — it is a loader; the viewer
  still needs its own gesture/matrix layer (see B1/B2).
- **Fossify recycle-bin-as-trash conflated with Vision's manifest
  undo** — different recovery models (trash vs manifest replay); do not
  merge the concepts (see A14).
- **Amaze M-3 thumbnail key copied verbatim without the rotation
  fix** — an identity key without rotation still serves rotated thumbs
  (see B4).
- **Glide cited as "Apache-2.0"** — it is a BSD/MIT/Apache mix (pass-2
  correction C7).
- **Any GPL code into Vision before OSS-D2** — the standing gate; Vision
  has no license file on main and Glenn alone decides it.

## House rules (carry into every build from these specs)

- No Chaquopy / no Python-in-Android. Python stdlib-only
  (`rename_camera_prefixes.py` is canonical frozen truth; the Dart port
  in `packages/rename_core/` must stay behavior-identical to it for
  existing prefix behavior).
- SAF-only (Glenn's S3 decision, READ+WRITE grants). Aves's API 21–28
  direct-I/O `FILE` branch is explicitly NOT to be lifted.
- No SQLite without the K2-3 decision (A19 is decision-only).
- Genesis header on every new `.dart`/`.kt`/`.py` file; no other comments
  in code.
- Full code only, no TODO stubs. Explicit git paths only, never
  `git add .`/`-A`, never force-push.
- **Attribution lives outside code comments** (house rule: no comments in
  code other than the Genesis header). For every permissive copy or
  dependency: (1) copy the source `LICENSE` file **verbatim** from the
  source repo at the checked commit into `docs/third-party/<name>-LICENSE`
  and record the exact copyright line from that file — do NOT invent a
  copyright line; (2) add an entry to `docs/THIRD_PARTY_LICENSES.md`
  (name, version, license, source URL, what it covers); (3) add a
  Settings Licenses entry via Flutter's built-in `showLicensePage` for
  the Flutter shell. Library dependencies carry their own license in the
  artifact — the `THIRD_PARTY_LICENSES.md` entry is still required.

## Laptop context (Tinsel)

- Laptop local main diverged — **fresh worktrees, never pull into it.**
- Gradle gate from `native/`:
  `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug`
  (+ `:vision-app:assembleDebug` for the full gate).
- Flutter gate: `flutter analyze --no-pub` + `flutter test` in `app`;
  `dart analyze` + `dart test` in `packages\rename_core`.
- Per-terminal PowerShell: `$env:JAVA_HOME = "C:\android\Android Studio\jbr"`,
  `$env:ANDROID_HOME = "C:\android\sdk"`.
- Device: BLU B160V, serial `7040016025040287`, Android 14 / API 34.
- Reconciliation stays laptop-gated; no code work follows from these specs
  on the VM.
