# Vision-Engine Sensors / GNSS / CameraX audit — 2026-12-05

**Head:** main `2057fd6` ("fix(py): contain manifest-driven undo inside the target directory (MCP-3) (#24)")
**Lens:** Android Sensors, GNSS & CameraX Master Handbook notes,
`~/workspace/research_notes/android-sensors-gnss-camerax-master-handbook-notes.md`
(1,328 lines, undated; 21 pp, Producer pypdf only). 28th set; FIRST coverage
anywhere in Glenn's collection for offline GNSS track recording,
compass/barometer fusion, CameraX, BLE/OTG field hardware, and field-device
QA. The Offline KG / sqlite-vec / ETL book has no fit here and was not placed
in this repo — not audited against.
**Method:** read-only. Worktree `~/workspace/ve-audit-sensors-1` (detached at
`2057fd6`). Nothing cloned, fetched, edited, committed, or pushed. Worktree
verified clean at the end (`git status --porcelain` empty). Every claim
verified by reading the file at head or by grep. No Dart/Flutter/Gradle
toolchain exists on this VM — verification is code-reading and grep only; the
laptop Gradle/Flutter gates apply to any fix PR.
**Open drafts at audit time (verified live with `gh pr view` at the start and
end of the audit):** #14 (Flutter rename integrity), #15 (Flutter
slideshow/manip safety), #16 (native rename safety) — all still open DRAFTs,
CONFLICTING after main moved (the concurrently running reconciliation
coordinator is rebasing them); #25 (Sensors 10-pack handbooks docs) — still
open DRAFT, MERGEABLE, head `d87da42`, CI failing on the manifest check (the
coordinator owns that fix). A PR merging mid-audit would not affect this
worktree (detached at `2057fd6`).
**Note:** an unrelated `~/MEMORY.md` update landed mid-audit (IndiOSINT state,
from another agent); it does not touch this repo or this audit.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 1 MINOR new.** The book barely
touches this repo: there is no GPS, no compass, no barometer, no CameraX, no
BLE, no GPX, and no field math anywhere in the tree — six of the ten packs
are verified N/A. The one pack with real bite (Pack 5, EXIF/thumbnails)
mostly confirms the native photo path is already correct, and yields exactly
one new defect: video thumbnails ignore rotation metadata while the record
right next to them displays the corrected dims. The book's unsourced ranges
(TTFF 3–5 s warm / 30–60 s cold, 40–60% GNSS duty-cycle cut, RDP 70% vertex
cut, 3 hPa storm rule, 3-hour battery drain, ~32 GATT handles, 15–20°
declination) are cited nowhere as facts about this repo.

## Baseline facts (grep evidence — read before the findings)

- **Zero-hit packs (whole tree, excluding `.git`):** `LocationManager` 0,
  `GnssStatus` 0, `SensorManager` 0, `TYPE_ROTATION_VECTOR` 0,
  `GeomagneticField` 0, `TYPE_PRESSURE` 0, `ProcessCameraProvider` 0,
  `ImageCapture` 0, `camera-core` 0, `camera-camera2` 0, `CameraX` 0,
  `BluetoothGatt` 0, `BLUETOOTH_SCAN` 0, `UsbManager` 0, `gpx`/`GPX` 0,
  `GeoJSON` 0, `track_points` 0, `Haversine` 0, `MGRS` 0, `SunCalc` 0,
  `elapsedRealtimeNanos` 0, `FUSED_PROVIDER` 0, `PickVisualMedia` 0,
  `IS_PENDING` 0, `WRITE_EXTERNAL_STORAGE` 0, `ZT4222BMWN` 0,
  `huntingdog`/`HuntingDog` 0 (the last two also 0 including docs — no
  placeholder serial or app name anywhere in the tree).
- **`ImageDecoder` 8 hits, `loadThumbnail` 1 hit — all in blueprint docs
  only, zero in code.** The blueprints describe ImageDecoder as the design
  (`NATIVE_ANDROID_MIGRATION_BLUEPRINT.md:175` "ImageDecoder primary
  (`setTargetSize(256)`, EXIF-aware)"); the code uses
  `BitmapFactory.decodeByteArray` + manual `applyOrientation` — equivalent
  outcome (orientation applied, subsampled), not a finding.
- **`MediaStore` 70 hits — 69 in docs/blueprints, 1 in code** (a string
  literal, `app/lib/adapters/storage_probe.dart:180`, `'MediaStore path
  required)'`). No MediaStore API is used in production code.
- **Zero share/export paths:** `ACTION_SEND` / `Share.share` /
  `share_plus` / `ACTION_VIEW`: 0 hits in `native/` + `app/` (decoder row 9
  N/A — no media ever leaves the app).
- **Manifests:** native `vision-app/src/main/AndroidManifest.xml` declares
  ZERO permissions (SAF-only app). Flutter
  `app/android/app/src/main/AndroidManifest.xml` declares
  `READ_MEDIA_IMAGES` + `READ_MEDIA_VIDEO` + `READ_EXTERNAL_STORAGE`
  (`maxSdkVersion="32"`) — the granular 33+ pattern, sound. `INTERNET`: 0
  hits in both manifests (Docs M21 standing, not re-filed).
- **ExifInterface:** `androidx.exifinterface:exifinterface:1.4.1` pinned in
  both `native/vision-android/build.gradle.kts:28` and
  `app/android/app/build.gradle.kts:65` — current and correct. Both
  `ExifReader.kt` / `ExifOps.kt` copies import the AndroidX class (never the
  legacy `android.media.ExifInterface` — the Tagger's import problem, §11.7,
  is not Vision's).
- **Manifest CSV formats no coordinates:** the manifest is rename rows
  (paths) only; the only `gps`/`lat`/`lon` hits in Python are JPEG fixture
  construction in `tools/make_fixtures.py` (GPS IFD bytes for synthetic
  fixtures). Pack 2's `Locale.US` rule is N/A — nothing formats coordinates.
- **Correct serial in runbooks:** `7040016025040287` in
  `docs/device-validation-2b.md`, `-2c.md`, `-mp4.md`, `-mp5.md`,
  `-mp6.md`, and `blueprints/standalone-v1/S5-DEVICE-RUNBOOK.md`.

---

## New findings (severity-ordered)

### SN-1 — MINOR — Video thumbnails ignore rotation metadata: a portrait video's grid/detail thumb renders sideways while the record displays corrected portrait dims (Pack 5)

**Files:**
- `native/vision-android/src/main/kotlin/com/visionengine/android/thumbs/VideoFrames.kt`
  — `frameToJpeg` (called by `grabFrame` / `grabFrameDescriptor`): calls
  `retriever.getFrameAtTime(positionUs, OPTION_CLOSEST_SYNC)`, scales to
  `maxSide` 512, JPEG-compresses. Never reads
  `METADATA_KEY_VIDEO_ROTATION`, never rotates.
- `app/android/app/src/main/kotlin/com/visionengine/MetadataBridge.kt`
  — `getVideoFrame` (`:126`): identical shape (`getFrameAtTime` +
  scale-to-512 + JPEG, no rotation read, no rotation applied). Latent only:
  its sole Dart caller is `ThumbStore._decodeVideo`
  (`app/lib/library/thumb_store.dart:177`), and `ThumbStore` has no
  production screen callers (tests only — see "Verified sound").

**Rule (Pack 5 §5.2, decoder row 7's video analog):** respect rotation on
thumbnails — a thumbnail must be displayed in the orientation the metadata
claims, not the stored pixel orientation.

**Why this is a live defect, not a theoretical one:**
- `MediaMetadataRetriever.getFrameAtTime` returns the frame in **stored**
  pixel orientation; the rotation lives only in the `METADATA_KEY_VIDEO_ROTATION`
  tag, which the player pipeline applies at render time and
  `ThumbnailUtils.createVideoThumbnail` applies itself — the raw retriever
  does not rotate. (This premise is documented Android platform behavior;
  it is NOT executable-verified on this VM — no toolchain, no device. The
  device proof leg is named in the fix shape below.)
- The record right next to the thumb **knows** the rotation and displays
  corrected dims: `VideoReader.readVideo` reads
  `METADATA_KEY_VIDEO_ROTATION` into `VideoMeta.rotation`
  (`native/vision-android/src/main/kotlin/com/visionengine/android/meta/VideoReader.kt:79`);
  `VideoMeta.kt:7-8` (`rotationSwapsAxes`, 90/270) + `:29`/`:39` swap
  raw width/height into corrected dims; `DetailFields.kt:80,88` displays
  "Raw W×H · rotation tag N". So a 90° portrait clip shows corrected dims
  1080×1920 in the record while its grid cell and detail view show a
  1920×1080 landscape first frame — the thumb contradicts the record it
  sits under.
- Both display paths show the same thumb: `ViewerScreen.kt:204-207` (grid
  cell) and `:264-267` (detail) both render `viewerRecord.thumbBitmap`,
  which is the `MediaPipeline` video-thumb bytes. The defect is visible in
  grid and detail alike.
- **Zero test coverage for this:** `rotation`/`ROTATION`/`90`: 0 hits in
  `VideoFramesTest.kt` and `ThumbsDeviceTest.kt`. The S5 runbook's
  instrumented video case is a trackless fixture (thumb unavailable) —
  no rotation case is tested anywhere, host or device.
- **Contrast with the photo path, which is correct:** `PhotoThumbs.decodeThumbnail`
  applies `applyOrientation` (all 8 EXIF values,
  `PhotoThumbs.kt:129-160`) and both `MediaPipeline` photo fetch paths pass
  `record.photo.orientation` (`MediaPipeline.kt`, `fetchPhotoThumb` /
  `fetchPhotoThumbUri` → `decodePhotoThumb`). The video path simply never
  got the equivalent step.

**Why MINOR, not MAJOR:** cosmetic only. Rotation metadata is correctly
recorded, displayed, and used for dims; the video file itself is untouched;
the thumb is a first-frame preview, not the content. A sideways preview of
a portrait clip is wrong but unmistakable, and the record's corrected dims
sit directly beside it.

**Fix shape:** in `VideoFrames.frameToJpeg`, after `getFrameAtTime`, read
`retriever.extractMetadata(METADATA_KEY_VIDEO_ROTATION)`, rotate the frame
bitmap 90/180/270 via a `Matrix` (mirror `PhotoThumbs.applyOrientation` —
consider a shared rotate helper) **before** the `maxSide` scale, and swap
the returned `VideoFrame` width/height for 90/270. Same one-spot fix in
`MetadataBridge.getVideoFrame` (it already holds the retriever; no
signature change needed in either place — `MediaPipeline.fetchVideoThumb`
does not need to pass the record). Add a JVM unit test for the rotation
helper (pure matrix math, no device needed) and a device test with a
rotation-carrying video fixture in `ThumbsDeviceTest` (fixture needs real
rotation metadata — build with `ffmpeg -metadata:s:v rotate=90`, or a
device-recorded portrait clip; record the recipe in the test).
**Device proof leg:** add "video thumb upright for a rotation=90 clip" to
the S5 runbook Step 3 checklist (see Spec notes) — the G2 real-shot smoke
is where this gets proven on the B160V.
**PR plan:** one PR, "fix(native): rotate video thumbnails by rotation
metadata" — `VideoFrames.kt` + `MetadataBridge.kt` + rotation-helper unit
test + `ThumbsDeviceTest` rotated-video case; laptop verification
`.\gradlew.bat :vision-android:testDebugUnitTest :vision-android:connectedDebugAndroidTest`
from `native/` on the B160V (serial `7040016025040287`).

---

## Resolved, not filed — the B2 tension (Pack 5, the sharpest check)

The notes claim Vision's `ExifReader.kt` "records `TAG_ORIENTATION` as
metadata" but "rotates no pixels and no thumbnail path in Vision was
verified to apply it". That claim is **stale/wrong at `2057fd6`** — the
Graphics audit was right and the notes are wrong on this point:

- `PhotoThumbs.decodeThumbnail` applies `applyOrientation` (all 8 EXIF
  values, `PhotoThumbs.kt:129-160`, matrix transforms for 2–8, identity
  otherwise) and both `MediaPipeline` photo fetch paths pass
  `record.photo?.orientation?.value?.toInt()` into it
  (`MediaPipeline.kt`, `fetchPhotoThumb` and `fetchPhotoThumbUri` →
  `decodePhotoThumb`). `ExifReader.readPhoto` records the tag as metadata
  (`ExifReader.kt:42-53,83-86`) — it reads; `PhotoThumbs` rotates. Both
  halves exist and are wired together.
- Both display paths show the orientation-applied thumbnail:
  `ViewerScreen.kt:204-207` (grid cell) and `:264-267` (detail) render
  `viewerRecord.thumbBitmap`. (The detail view shows the 256 px thumb, not
  a full decode — the S5 Q4 v1 scope decision, not a defect.)
- On-device proof already exists in the record: the S5 runbook Step 2
  instrumented case is orientation 6 (16×24 corrected, 256×384 thumb,
  cache hit on second call), and Step 3 requires a real shot "with EXIF
  orientation" with corrected dims observed. **Native photo B2 is CLOSED.**
- Flutter half is moot, not open: there is **no Flutter viewer grid** —
  zero `Image.memory` / `Image.file` / `GridView` / `thumbBitmap` hits in
  `app/lib`, and `thumbnailFor` / `ThumbStore` have only test callers
  (`app/test/pipeline_test.dart`, `app/test/thumb_store_test.dart`).
  `ThumbStore._decodePhoto` uses `ui.instantiateImageCodec(bytes,
  targetWidth: 256)` — the engine SkCodec path applies EXIF orientation
  for JPEG and decodes subsampled — sound, but with no production caller
  it proves nothing either way. The live Flutter decode paths
  (slideshow/manip/erase) use package:image `decodeJpg`, which applies
  EXIF orientation on JPEG decode (verified in the FFmpeg+QA audit). No
  Flutter sideways-thumbnail defect exists to file.
- The Tagger's §11.4 B2 refinement (grid's primary `loadThumbnail` path
  skips the rotation helper) stands for the Tagger; it does not transfer
  to Vision, which uses no `loadThumbnail` in code (0 hits — the single
  tree hit is a blueprint doc line).

Do not re-file B2 for Vision-Engine on the basis of the notes' §5 claim.

---

## Duplicates re-verified still present (not re-counted)

| ID | Finding (one line) | Status at `2057fd6` |
|---|---|---|
| C-M12 | Native `ExifOps` (`shiftDateTime`/`stripGps`/`setOrientation`) has zero production callers | Still true: the only `stripGps` hits are its definition (`ExifOps.kt:69`) and `ExifOpsTest.kt:53,57`. Note the nuance — the *Flutter-shell* copy (`app/android/.../ExifOps.kt`) IS wired via the MethodChannel (`MainActivity.kt:56-65`, `shiftDateTime`/`stripGps`/`setOrientation`); C-M12 stands for the native-module copy only. PR #15 fixed the Flutter M1 twin (`writeAndVerify` re-opens a fresh `ExifInterface`). |
| Flutter B2 | EXIF `_edit` copy made AFTER the source is mutated | Covered by open PR #15 (copy made BEFORE the op). Different bug from thumbnail orientation — do not conflate them. |
| FF10-1 | Failed MP4 export leaves a partial/corrupt file at `outPath` | Still on main verbatim: `slideshow_service.dart` `buildMp4` writes ffmpeg output directly to `outPath`; `finally` deletes only the temp input-frame dir. Not covered by PR #15 (its `mp4Command` passes `outPath` straight through). |
| FFM-1 / FFM-2 / FFM-3 | No `+faststart`, no `-nostdin`/`-hide_banner`, unbounded ffmpeg await | Still absent on main (`slideshow_service.dart` still the string command with `-framerate ${1000 ~/ durationMs}` — the B1 bug PR #15 fixes). |
| QAP-5 / QAD-5 | No scripted ADB smoke gate | Still true: `tools/smoke_checklist.ps1` only reads the debug-overlay checklist via `adb shell content query` — it installs nothing, cold-launches nothing, checks no logcat FATAL. Pack 9's `dumpsys` leak checks belong in this script when written (see Spec notes), not in a new finding. |
| K3-9 | Smoke-gate legs documented 1 of 4 | Still true (airplane-mode only, per the S5 runbook Step 4). |
| P5-2 | `am kill` process-death test never run/documented | Still true (zero hits in `docs/` + `blueprints/`). |
| M3 / QAD-2 | Cloud-erase HTTP: no timeout, plain HTTP accepted, any 200 body written as the output image | Still open (no PR fixes it; the contract-test PR is QAD-2's plan). |
| Docs M19 / M21 (ADR-012) | DCIM leg + INTERNET permission undecided; INTERNET missing from the main manifest | Still true: `INTERNET` 0 hits in both manifests. The MP4 export writing beside the source photo via raw `dart:io File` (`slideshow_screen.dart:97-105` → `slideshow_service.dart` `buildMp4`) is the live form of this question — Pack 8's MediaStore `IS_PENDING` pattern is a third export shape for the ADR-012 decision, not a new finding. |
| G-3 | ViewerDetail has no pinch-zoom/pan | Still true (static `FillWidth` `Image`, `ViewerScreen.kt:264-271`). A CameraX capture screen (D2) is separate from G-3 — do not merge them. |
| G-1 | No progress affordance on long-running ops | Still true (not re-verified line by line; unchanged since the Graphics audit). |
| PERF-4 / PERF-5 | `ViewerRecord` unstable Compose parameter; renamer preview renders the full plan eagerly | Still true (not re-verified line by line; unchanged since the Perf audit). |
| C-M5 | Uncapped `file.readBytes()` on the photo-thumb File path | Still verbatim at `MediaPipeline.kt` (`fetchPhotoThumb`); note the URI path IS capped (`readPhotoSourceBytes` enforces `maxSourceBytes`). Not new. |
| FFM-4 | Stale ffmpeg-kit comment (`ffmpeg-kit-https:6.0-2`) | Still verbatim at `app/android/build.gradle.kts:5-9`. |
| K3-5 | 16 KB alignment UNVERIFIED-HERE for the Flutter shell's `.so` libs | Still unproven (no NDK surface of Vision's own to check — see N/A). |

## Verified sound / N/A (with evidence — do not re-litigate)

- **Photo thumbnails EXIF-correct end to end (native).** See "Resolved, not
  filed" above — `applyOrientation` all 8 values, both fetch paths pass
  orientation, grid + detail both show the oriented thumb, instrumented
  orientation-6 case in the S5 runbook.
- **Photo thumbs downsampled, no OOM shape (decoder row 8, photo half).**
  Native: `inSampleSize` via `sampleSizeForBounds` (bound 1024 →
  256 px target, `PhotoThumbs.kt`), 12 MP peaks at ~12 MB decoded, plus
  the 64 MB `maxSourceBytes` guard. Flutter `ThumbStore`: `targetWidth:
  256` subsampled decode. Slideshow/manip/erase decode full frames via
  package:image — single user-picked photos, not a bulk scan (the
  Perf/MCP audit's C-M5-shape refutation stands).
- **Decoder row 9 (shared photo leaks home GPS): N/A.** Zero share/export
  paths (see Baseline). `ExifOps.stripGps` exists and is tested but has
  zero production callers in the native module (C-M12); the scrubber
  cannot leak what nothing shares. Scrub-list caveat for any future
  scrubber: the book's §5.2 list strips `TAG_DATETIME_ORIGINAL` — for
  Vision the capture date is load-bearing (the renamer keys off it), so
  never strip the date from working copies; scrub export copies only.
- **Decoder row 13 (Play rejects legacy storage permission): sound.**
  `WRITE_EXTERNAL_STORAGE`: 0 hits. Native manifest declares zero
  permissions; Flutter manifest uses the granular 33+ pattern.
- **Pack 1 (GNSS/LocationManager): N/A.** Zero hits for every API in the
  pack. No location code, no FGS location, no `elapsedRealtimeNanos`.
  Decoder rows 1 (GPS stops 60 s after screen lock) and 14 (background
  location denied) are N/A with it — there is no tracking to stop and no
  location permission to deny.
- **Pack 2 (track recording / GPX): N/A.** Zero GPX/GeoJSON/`track_points`
  hits; manifest CSV formats no coordinates. The `Locale.US` rule has no
  call site. RDP 70% figure is unsourced guidance — not quoted.
- **Pack 3 (compass / barometer / fusion): N/A.** Zero `SensorManager` /
  rotation-vector / `GeomagneticField` / `TYPE_PRESSURE` hits. The BLU
  B160V null-barometer fallback (decoder row 5) has no barometer code to
  fall back from — N/A, verified, not a missing guard.
- **Pack 4 (CameraX): N/A as code — D2 decision.** Zero CameraX hits in
  any `.kt`, `.dart`, `.gradle.kts`, `.toml`, or `.yaml`. Decoder row 6
  (CameraX freezes after 1 frame — `imageProxy.close()`) is N/A; the
  close-in-`finally` + `KEEP_ONLY_LATEST` rule belongs to D2's spec if
  CameraX is ever built.
- **Pack 6 (field math): N/A as code — new capability, not a defect.**
  Zero Haversine / bearing / MGRS / UTM / SunCalc hits. Pure-Kotlin,
  JVM-testable if ever wanted (see Spec notes). The wind/scent-cone row
  has no home anywhere — skipped.
- **Pack 7 (BLE / Wi-Fi Direct / USB OTG): N/A.** Zero BLE / GATT /
  `UsbManager` hits. The Meshtastic licensing note (§11.6) is Atlas's
  blocker (#16), not Vision's — out of scope. Wi-Fi Direct / Nearby has
  no home anywhere — skipped.
- **Pack 8 (permissions / MediaStore): sound-as-absent + one decision
  angle.** `PickVisualMedia`: 0 hits — Vision enumerates folders via SAF,
  not per-photo picking; N/A with the reason. `IS_PENDING` / MediaStore
  API: 0 hits in code. The MediaStore save pattern is available for the
  ADR-012 decision (see Spec notes), not a defect in any live path.
- **Pack 9 (field testing): the G2 shape is already the runbook.**
  `S5-DEVICE-RUNBOOK.md` already covers JVM orientation tests
  (vectors) + instrumented suite (orientation 6) + real-shot smoke with
  before/after SHA-256 + airplane mode + empty/lost-grant states. Pack 9's
  GPS stages (GPX replay Flows, ADB mock GPS on the live UI) are N/A —
  no GPS code to replay or feed. The `dumpsys sensorservice` /
  `dumpsys location` leak checks are vacuous here (zero listeners to
  leak) — N/A with the evidence, not a missing check. Dual-device smoke:
  B160V is primary with the Moto G substitution recorded ("do not claim
  Moto G coverage") — the missing Moto G leg is a recorded coverage
  caveat, not a new finding. Pack 9's stage-4 device checks
  (missing-barometer fallback, CameraX open/close, screen-off FGS
  survival 10+ min) are all N/A for Vision — no barometer, no CameraX,
  no FGS.
- **Book-internal inconsistencies recorded, not filed:** accuracy
  threshold 25f (Pack 1 §1.3/§1.4) vs 20f (Pack 2 filter, decoder row 2,
  Prompt 1) — pick one per app if GPS ever lands. "Moto G (2025) on
  Android 16" is unverified on Glenn's device — do not cite it as fact.

## Spec notes (not findings — Glenn's call if ever specced)

- **D2 — Vision CameraX capture: new scope or not.** Pack 4 is a full
  capture-screen spec (ProcessCameraProvider + ImageCapture.Metadata
  location + torch/zoom + ImageAnalysis). Vision's G2 is the real-shot
  read-only smoke — a capture screen is a new feature, not the smoke.
  Do not let Pack 4 expand G2. Prompt 2 is the pre-written work order.
  The book's "up to 3 use cases" limit is the safe default; newer
  CameraX relaxes it on capable devices — verify against the 1.7.0
  release notes before designing a 4-use-case pipeline.
- **D6 — CameraX pin 1.7.0** for any new Vision camera work (stable Nov
  18, 2026; the book pins no version for anything). Re-verify the build
  surface before bumping — the 1.7.0-alpha02 notes flag a Compose
  compileSdk 37 / AGP 9.2.0 implication; Vision native is compileSdk 35
  / AGP 9.1.0.
- **G2 runbook refinements (spec notes, not findings):** (a) Step 3 says
  "at least one photo with EXIF orientation" without naming values —
  name them (orientation 6 + a transpose value, 5 or 7) so the smoke
  covers the flip cases the instrumented suite does not; (b) add "video
  thumb upright for a rotation=90 clip" to Step 3 — the SN-1 proof leg;
  (c) the runbook's "main `e5f25db` or later" head reference is
  stale-but-true ("or later") — update to `2057fd6` at the next touch.
- **QAP-5 script, when written:** fold in Pack 9's `dumpsys
  sensorservice` / `dumpsys location` leak checks (with Glenn's serial
  `7040016025040287` and package `com.visionengine` substituted — never
  the book's `ZT4222BMWN` / `huntingdog` placeholders). Vacuous today
  (zero listeners); they become live the day CameraX or GPS lands.
- **ADR-012 (Docs M19/M21):** Pack 8's MediaStore `IS_PENDING` pattern is
  a third export shape alongside SAF (`ACTION_CREATE_DOCUMENT`) and raw
  `File` writes — record it as an option for the decision. If MediaStore
  is chosen for the MP4 export, the FF10-1 atomic-output rule still
  applies (write the `.tmp` via `IS_PENDING=1`, flip to `IS_PENDING=0`
  only on success).
- **Pack 6 field math as a future capability:** Haversine / bearing /
  MGRS / UTM / SunCalc are pure-Kotlin, zero Android dependencies,
  JVM-unit-testable on day one (pins if adopted: `mil.nga:mgrs` 2.1.3,
  `commons-suncalc` 3.11; SunCalc accuracy ~1 min per upstream docs —
  do not promise second-level legal-light precision). No defect, no
  product decision — note only.
- **Pack 3 compass HUD as a future capability:** `TYPE_ROTATION_VECTOR`
  + `GeomagneticField` declination + sin/cos smoothing is new work
  everywhere it lands; the `alpha = 0.15` low-pass is a tuning constant
  to verify per device (the BLU's magnetometer noise floor will differ
  from the Moto G's). No defect, no decision — note only.

## Suggested PR split (build order)

1. **SN-1 — rotate video thumbnails by rotation metadata**
   (`VideoFrames.kt` + `MetadataBridge.kt` + rotation-helper unit test +
   `ThumbsDeviceTest` rotated-video case). The only new finding; first and
   only. Laptop + B160V verification per the fix shape above.

None of the one is covered by open PRs #14, #15, #16, or #25 (verified
against their live states at audit time — #14/#15/#16 are rename/slideshow
code, #25 is the Sensors handbook docs; none touches `VideoFrames.kt` or
`MetadataBridge.kt`).
