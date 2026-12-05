# Android Sensors / GNSS / CameraX Complete 10-Pack Masterbook (Dec 2026)

Reference set handed over by Glenn, 4 Dec 2026. Keep in repo so any agent working the app can read the same source.

- `android_sensors_gnss_camerax_complete_masterbook_15_xcdv.pdf` — Android Sensors / GNSS / CameraX Complete 10-Pack Masterbook, all 10 packs, 21 pp (Offline GNSS & LocationManager; Track Recording/GPX/Battery; Compass/Barometer/Fusion; CameraX Preview & Capture; EXIF/Geotagging/Thumbnails; Field Math/Grids/Solar-Lunar; BLE/Wi-Fi Direct/USB OTG; Permissions/MediaStore/Doze; Field Testing & Device QA; Master Index & Visual Gallery)

Fit here, first: Pack 9 — this pack IS the G2 test shape (JVM + GPX replay + ADB mock GPS + dual-device smoke on Moto G + BLU B160V). Pack 5 — the B2 fix shape (ImageDecoder auto-rotate). Pack 4 — CameraX capture, new scope (see below). Pack 2 light (GPX replay for tests).

Corrections, verified in code: Vision has ZERO CameraX hits anywhere (no ProcessCameraProvider/ImageCapture/dependency in any .kt/.dart/.gradle.kts/.toml) — CameraX capture is entirely new scope, NOT the G2 smoke. Do NOT let Pack 4 expand G2 (decision D2). Vision's ExifReader.kt records TAG_ORIENTATION as metadata with provenance/warnings but rotates no pixels. Vision already pins androidx.exifinterface:exifinterface:1.4.1 — current and correct. CameraX current stable is 1.7.0 (Nov 18, 2026); the book pins no version for anything. Pack 9 hardcodes ADB serial ZT4222BMWN — substitute Glenn's serial and package before running anything.

Decision for Glenn: D2 Vision CameraX capture scope (new feature vs G2 smoke); D6 CameraX pin 1.7.0 for any new Vision camera work.

Working notes (tuned to this repo): `~/workspace/research_notes/android-sensors-gnss-camerax-master-handbook-notes.md` (1,328 lines) on Phoenix's side.
