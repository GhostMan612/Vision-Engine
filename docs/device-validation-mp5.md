# Device validation — Work Package MP5 thumbnails (+ MP4 suite)

> Human- or agent-run. FULL ALLOW (2026-11-24). App-private temp + bundled synthetic
> fixtures. Never points at DCIM, never renames, never writes user media.

## Run (ONE command, from `native/`, BLU B160V attached — serial `7040016025040287`)
```powershell
$env:JAVA_HOME = "C:\android\Android Studio\jbr"
$env:ANDROID_HOME = "C:\android\sdk"
$env:ANDROID_SERIAL = "7040016025040287"
cd native
.\gradlew.bat :vision-android:connectedDebugAndroidTest --console=plain
```
This runs BOTH instrumented suites: `ExtractorDeviceTest` (6 tests —
exact EXIF incl. decimal exposure + GPS, PNG unknowns, missing/corrupt
grace, container shape, untouched sources) and `ThumbsDeviceTest`
(6 tests — orientation decode 256x384, PNG 256x256, scan-less/garbage/
empty graceful nulls, trackless-video unavailable, cache round-trip,
untouched sources + work-dir deletion proof).

## Paste back into chat
1. The full terminal output (or at minimum `BUILD SUCCESSFUL` /
   the failure block with Expected/Actual lines).
2. Confirmation line: no folder picker appeared and no DCIM was touched
   (both suites are fully self-contained; none should).

## What success proves
Real Skia decode incl. explicit orientation transforms, real retriever
frame path (graceful `unavailable` on trackless media), real EXIF reads,
bounded cache behavior, and byte-identical sources afterwards — the last
platform-truth leg before MP6 builds the pipeline on it.
