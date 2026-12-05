# Device validation — Work Package MP6 pipeline (+ MP5 re-run)

> Human- or agent-run. FULL ALLOW (2026-11-24). App-private temp + bundled synthetic
> fixtures. Never points at DCIM, never renames, never writes user media.
>
> **Resolved (2026-12-04):** the MP6 device run this runbook was
> written for is DONE — 13/13 PASS on BLU B160V, 2026-11-17
> (hardware substitution for the Moto G; see S1 §13). MP8 re-ran
> the full instrumented set 17/17 green on the B160V, 2026-11-24
> (`docs/parity-mp8.md`). This runbook is kept for re-runs; the
> "blocked" status below is the 2026-09-15 record.

## Status at authoring time
The MP6 device suite listed below was authored and COMPILED but could
not be executed here: `adb devices` reports an empty list (the Moto G
is not currently visible to adb — unplugged, USB mode changed,
debugging revoked, or powered off). An `adb kill-server` recovery
could not be attempted (executor process-spawn instability at the
time). Re-run as soon as the device reappears; no code changes needed.
**Resolved 2026-11-17 — see the note above.**

## Run (ONE command, from `native/`, BLU B160V attached — serial `7040016025040287`)
```powershell
$env:JAVA_HOME = "C:\android\Android Studio\jbr"
$env:ANDROID_HOME = "C:\android\sdk"
$env:ANDROID_SERIAL = "7040016025040287"
cd native
.\gradlew.bat :vision-android:connectedDebugAndroidTest --console=plain
```
This runs ALL instrumented suites (17 tests at main `7aed380`): `ExtractorDeviceTest` (6 tests),
`ThumbsDeviceTest` (6 tests), `PipelineDeviceTest` (1 test), and
`UriPipelineDeviceTest` (4 tests, added in PR #10):
stage fixtures → planDiscovery ordering on-device → load page (real
Exif/retriever reads) → photo/PNG/video/text thumbnails → cache hit →
untouched-bytes proof → work-dir deletion proof.

## Paste back into chat
1. The full terminal output (or at minimum `BUILD SUCCESSFUL` /
   the failure block with Expected/Actual lines).
2. Confirmation line: no folder picker appeared and no DCIM was touched
   (all suites are fully self-contained; none should).

## What success proves
End-to-end MP6 on hardware: discovery ordering, real extraction on
staged files, real Skia decode incl. orientation, real retriever frame
path (graceful `unavailable` on trackless media), bounded cache
behavior, and byte-identical sources afterwards — the last
platform-truth leg before MP7 builds the Viewer on it.
