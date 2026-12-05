# Device validation — Work Package MP4 extraction

> Human-run. FULL ALLOW (2026-11-24). App-private temp + bundled synthetic fixtures.
> Never points at DCIM, never renames, never writes user media.

## Run (ONE command, from `native/`, BLU B160V attached — serial `7040016025040287`)
```powershell
$env:JAVA_HOME = "C:\android\Android Studio\jbr"
$env:ANDROID_HOME = "C:\android\sdk"
$env:ANDROID_SERIAL = "7040016025040287"
cd native
.\gradlew.bat :vision-android:connectedDebugAndroidTest --console=plain
```
(Or run the `ExtractorDeviceTest` configuration from Android Studio
with the B160V selected.) This installs the test APK, stages the three
synthetic fixtures into app-private temp (+ a zero-byte `empty.jpg`),
and asserts exact EXIF values
(incl. decimal exposure + GPS), unknown-field behavior, missing/corrupt
grace, minimal-container shape, and byte-identical sources afterwards.
**Correction 2026-12-04:** the runbook said "four synthetic fixtures";
`ExtractorDeviceTest.stage()` stages three fixtures (`ve_exif.jpg`
324B, `ve_plain.png` 454B, `ve_minimal.mp4` 150B) plus `empty.jpg`.

## Paste back into chat
1. The full terminal output (or at minimum `BUILD SUCCESSFUL` / the
   failure block with Expected/Actual lines).
2. Confirmation line: no folder picker appeared and no DCIM was touched
   (the suite is fully self-contained; none should).

## What success proves
Real ExifInterface + MediaMetadataRetriever behavior on hardware for the
exact mapping the JVM suites already pin: tag reads, GPS decimals,
orientation/dimension handling, retriever lifecycle, and graceful
degradation — the last platform-truth leg before MP5/MP6 build on it.
