# A5 — C-M12: extend stripGps to the full 32-tag GPS IFD + identity set + XMP + thumbnail

- **Item:** A5 (auto-copy spec Part A, differentiator #5). Rewrites
  finding C-M12: the strip exists but is incomplete.
- **Status on main `cef63f8` (verified by direct read): OPEN.**
  `stripGps()` exists in both `ExifOps.kt` twins and is wired, but the
  `gpsTags` list still holds only **18 tags**; 14 GPS tags are missing,
  plus no identity tags, no MakerNote, no XMP packet, no embedded
  thumbnail.
- **License verdict: IDEAS-ONLY (Fossify GPL-3.0-only, exiv2
  GPL-2.0-or-later) + PATTERN-ONLY (exif_kit MIT).** Do NOT lift the
  Fossify 23-tag list and do NOT adopt exif_kit as a dependency. The
  exif_kit *shape* (cleaned copy + report) is the takeaway.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Fossify Gallery**, `FossifyOrg/Gallery`, `main` head
  `18e69d63eca307782ebfd5faf4fb2bc24b710c30`, v1.14.3, **GPL-3.0-only**.
  Pattern F-1: the strip implementation is in Commons,
  `ExifInterface.removeValues()` — it sets a FIXED list of 23 attributes
  to null then saves: aperture, datetimes, exposure, flash, f-number,
  focal length, GPS altitude/alt-ref, GPS datestamp, GPS
  latitude/lat-ref, GPS longitude/long-ref, GPS processing method, GPS
  timestamp, image dimensions, ISO, make, model, white balance.
  Orientation is deliberately NOT removed (comment: removing it could
  lead to unexpected behaviour at displaying the file). The Gallery side
  has a second, wider list — `AllNonDimensionExifAttributes` with ~130
  tags including ALL GPS tags, camera-owner name, body serial number,
  lens tags, and the XMP tag — used by a copy-non-dimension-attributes
  helper. Issue #1214 (still OPEN, 6 Nov 2026, v1.14.1, Xperia 1 III /
  LineageOS 20): after "remove EXIF", the reporter's hex dump still shows
  the ENTIRE XMP packet (full Sony `XperiaCamera` namespace), the OS
  build string, and `+01:00` timezone offsets. Root cause, visible in the
  code: the strip nulls 23 EXIF attributes via ExifInterface and never
  touches (a) the XMP packet, (b) the offset-time tags, (c) most GPS
  destination/direction/speed/track/DOP/satellite/status/measure-mode/
  area/differential/positioning-error/version tags, (d) image
  description, artist, copyright, software, user comment, MakerNote, or
  the embedded thumbnail. **Do NOT lift the 23-tag list**: an incomplete
  strip is worse than no strip — it creates false assurance while the
  XMP packet, offset-time tags, and 14 GPS tags survive. Lift the
  *shape* (strip-on-share as a user-visible privacy action, not a silent
  default), never the list.
- **exiv2**, `Exiv2/exiv2`, main `95e9f03`, v0.28.9 (`b0859fc`),
  **GPL-2.0-or-later**. Pattern X-2: GPS IFD tag enumeration (EXIF spec
  IDs 0x00–0x1F) — **32 tags**: GPSVersionID, GPSLatitude/Ref,
  GPSLongitude/Ref, GPSAltitude/Ref, GPSTimeStamp, GPSSatellites,
  GPSStatus, GPSMeasureMode, GPSDOP, GPSSpeed/Ref, GPSTrack/Ref,
  GPSImgDirection/Ref, GPSMapDatum, GPSDestLatitude/Ref,
  GPSDestLongitude/Ref, GPSDestBearing/Ref, GPSDestDistance/Ref,
  GPSProcessingMethod, GPSAreaInformation, GPSDateStamp, GPSDifferential,
  GPSHPositioningError. Camera-identity tags: Make, Model, Software,
  Artist, BodySerialNumber, LensMake, LensModel, LensSerialNumber,
  CameraOwnerName, ImageUniqueID, plus MakerNote, UserComment, XMP
  packet, EXIF thumbnail. Tag *names* are spec facts, usable in a
  clean-room spec.
- **exif_kit**, `AbdeldjalilChougui/exif_kit`, GitHub main `7665d35`,
  **MIT — pattern only, NOT the package.** Its sharing-preparation
  operation writes a cleaned **copy**, never touches the original,
  deletes the copy on failure, and returns a removed/changed report. Its
  default policy already covers the identity tags Vision misses (serials,
  owner, offset-time tags, GPS timestamp/datestamp, MakerNote, XMP).
  **Do NOT adopt exif_kit as a dependency as-is**: pub.dev 0.1.0 only,
  single maintainer, 2 months old; v0.2.0 exists on GitHub main/README
  only — NOT published to pub.dev. Its write/strip operations are
  in-place via ExifInterface (same non-atomicity as Vision's own code —
  does not fix CV10-1). Spec the *copy-then-report shape*, not the
  package.
- **F-Stop Gallery**, proprietary — **behavioral spec only.** Pattern
  FS-1: metadata written using the XMP standard — tags/ratings/title/
  caption written INTO JPEG files; XMP sidecar for other types. The flip
  side of #1214: if metadata is *written* as XMP, then a strip that only
  nulls EXIF attributes leaves the XMP copy behind. Any Vision
  metadata-write surface must write EXIF and XMP together, and any strip
  must remove both together.

## Current state on main `cef63f8` (verified by direct read)

- `stripGps()` EXISTS in both files —
  `app/android/app/src/main/kotlin/com/visionengine/ExifOps.kt:69` and
  `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifOps.kt:69`
  (both files 128 lines) — and IS wired
  (`app/android/app/src/main/kotlin/com/visionengine/MainActivity.kt:58`,
  via `app/lib/adapters/manip_adapter.dart:62-64`, "Strip GPS" button at
  `app/lib/features/manip/manip_screen.dart:140`).
- The `gpsTags` list holds only **18 tags**
  (`ExifOps.kt:24-41`, Flutter shell — verified by direct read):
  GPS_LATITUDE, GPS_LATITUDE_REF, GPS_LONGITUDE, GPS_LONGITUDE_REF,
  GPS_ALTITUDE, GPS_ALTITUDE_REF, GPS_SPEED, GPS_SPEED_REF,
  GPS_DEST_BEARING, GPS_DEST_BEARING_REF, GPS_DATESTAMP,
  GPS_DEST_LATITUDE, GPS_DEST_LATITUDE_REF, GPS_DEST_LONGITUDE,
  GPS_DEST_LONGITUDE_REF, GPS_DEST_DISTANCE, GPS_DEST_DISTANCE_REF,
  GPS_H_POSITIONING_ERROR.
- **14 missing:** GPSVersionID, GPSTimeStamp, GPSSatellites, GPSStatus,
  GPSMeasureMode, GPSDOP, GPSTrack, GPSTrackRef, GPSImgDirection,
  GPSImgDirectionRef, GPSMapDatum, GPSProcessingMethod,
  GPSAreaInformation, GPSDifferential. Plus no identity tags at all, no
  MakerNote, no XMP packet, no embedded thumbnail.
- Write path: `writeAndVerify` at `ExifOps.kt:102`, bare
  `exif.saveAttributes()` at :127 (Flutter shell) / :109 (native twin).

## Behavior to implement

Extend `stripGps` to the **full 32-tag GPS IFD + identity set**
(Make / Model / Software / Artist / BodySerialNumber / LensMake /
LensModel / LensSerialNumber / CameraOwnerName / ImageUniqueID)
**+ offset-time tags + MakerNote + UserComment + XMP packet + embedded
thumbnail**, in BOTH `ExifOps.kt` files (they are twins — keep them in
lockstep; a fix in one without the other is a regression). Keep
Fossify's orientation rule: **do NOT remove orientation** (it breaks
display). Follow the exif_kit *shape*: strip into a cleaned **copy**
(never mutate the original in place), delete the copy on failure, return
a removed/changed report naming what was removed. Verification must be
**hex-level**: re-read the raw bytes after the strip and assert the XMP
packet, the `+01:00` offsets, and every listed tag are gone —
ExifInterface re-read alone cannot see the XMP packet that #1214 proves
survives. A strip that misses fields is worse than no strip (false
assurance) — the spec must enumerate the full tag set; no "etc." in the
implementation.

## Target

- `app/android/app/src/main/kotlin/com/visionengine/ExifOps.kt:69`
  (and `:24-41` gpsTags, `:102` writeAndVerify, `:127` saveAttributes)
- `native/vision-android/src/main/kotlin/com/visionengine/android/meta/ExifOps.kt:69`
  (twin — lockstep)
- `app/android/app/src/main/kotlin/com/visionengine/MainActivity.kt:58`
  (wiring — unchanged)
- `app/lib/adapters/manip_adapter.dart:62-64`,
  `app/lib/features/manip/manip_screen.dart:140` (wiring — unchanged)

## Acceptance

- (a) After strip, a hex dump of the file contains no GPS tag values, no
  identity strings, no XMP packet (`iTXtXML:com.adobe.xmp` absent), no
  `+01:00` offsets, no MakerNote, no embedded thumbnail.
- (b) Orientation survives the strip and the image still displays
  correctly.
- (c) The original file is never mutated — the strip writes a cleaned
  copy and reports removed/changed.
- (d) Both `ExifOps.kt` twins behave identically (same tag list, same
  verification).

## Verification

- Gradle gate (`:vision-android:testDebugUnitTest` +
  `:vision-app:testDebugUnitTest` — add a strip test with a fixture JPEG
  carrying a full GPS IFD + XMP packet + MakerNote + thumbnail; assert
  hex-level absence after strip).
- Device check on B160V with a real camera photo (Glenn-supplied fixture
  — QA10-2 also needs a real-photo fixture from Glenn; request one
  fixture that serves both).

## Sequence

- After A6 (atomic EXIF writes) — the strip's copy must be written
  atomically (temp+rename), or the strip itself can leave a partial
  file. Do A6 first, A5 on top of it.

## What NOT to lift

- Fossify's 23-tag list (incomplete — false assurance).
- exif_kit as a dependency (unpublished v0.2.0, single maintainer, and
  its write/strip are in-place, not atomic).
- F-Stop code (proprietary).

## Sources

- Pass-2 report §2.2 (Fossify F-1, issue #1214), §2.9 (exiv2 X-2),
  §2.6 (F-Stop FS-1); auto-copy spec A5; pass-1 report §2b (F-1) and
  pass-2 correction C1 (18-tag list, 14 missing).
- Fossify Commons `ExifInterface.removeValues()`; Gallery
  `AllNonDimensionExifAttributes`; exiv2 GPS IFD enumeration.
