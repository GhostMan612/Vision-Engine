# BP-05 — Android shell & permissions (adapter track)

> Phase 5 (runs alongside 1–3 as adapter work). BLU B160V is truth
> (hardware substitution for the Moto G, 2026-11-17); emulator is a hint.
>
> **As-built corrections (2026-12-04, main `e5f25db`):** compileSdk is
> **37**, not 36; the bottom nav has **7 tabs** (Rename, DCIM, Erase,
> Manip, Slideshow, Probe, Settings), not 4; the rename path is
> SAF-pick + raw rename in the user-picked folder (MediaStore
> `DISPLAY_NAME` update remains a deferred alternative, not the
> current path — see the matrix doc); the XOR settings backup below
> was **never implemented** (no XOR/backup code in `app/lib` or
> `native/`); ffmpeg/tflite shipped in Phase 4 (ADR-009/010/011) —
> the non-scope line below was pre-Phase-4 only. The DCIM leg as
> built is the Flutter `DcimScreen` + `DcimRenameService` (folder
> pick, dry-run, FNV-1a byte proof, CSV manifest, undo); the
> real-DCIM gap stands — stage (c) live DCIM was never run.

## Objective
App shell that can actually rename shared DCIM files on modern Android without tripping scoped-storage.

## Scope
- Scaffold: `app/` (`com.visionengine` proposal — D1), `minSdk 26 / compileSdk 37` (corrected 2026-12-04 — code pins 37, device-proven), 64-bit ABIs `arm64-v8a,x86_64` (tagger `build.gradle` pattern), launcher icon/label (Recovery `flutter_launcher_icons` pattern), `analysis_options.yaml` excludes.
- Permissions (`permission_handler`): `READ_MEDIA_IMAGES`/`READ_MEDIA_VIDEO` (33+), `READ_EXTERNAL_STORAGE` (≤32); request-before-batch; degraded viewer state when denied. No `MANAGE_EXTERNAL_STORAGE` unless D2 evidence demands it.
- Storage adapter: SAF folder picker (persisted URI) as folder source; MediaStore query for grid; rename commit via SAF-pick + raw rename in the user-picked folder (D2-validated primary; the MediaStore `DISPLAY_NAME` update + `createWriteRequest` consent on 11+ below is a deferred alternative, not the current path); app-private cache uses plain `File.rename`; temp/pre-op backups under `getTemporaryDirectory` with purge-on-both-paths.
- Shell UX: bottom-nav with 7 tabs (Rename, DCIM, Erase, Manip, Slideshow, Probe, Settings — corrected 2026-12-04), rename preview→confirm→execute→undo wired to `rename_core`, settings (prefix list, case toggle, recursive toggle). Settings backup/restore via XOR pattern: **never implemented** (no XOR/backup code in `app/lib` or `native/` at main `e5f25db`) — do not cite it as shipped.
- Signing: debug fallback (tagger `build.gradle:62` pattern); release keystore never committed (RULES.md §1.3).

## Non-scope
No `ffmpeg_kit`, no `tflite`, no Chaquopy/Python in APK (unlike tagger — Vision Engine has no yt-dlp need; keep APK lean).
**Scoped pre-Phase-4 (2026-12-04):** ffmpeg shipped via ADR-009/011
(MP4 slideshow, 2026-11-24/27) and TFLite via ADR-010 (on-device
eraser, 2026-11-27). The non-scope line above was true only until
Phase 4; Chaquopy/Python-in-APK remains out of scope.

## Verification (G5)
G5 as built (2026-12-04): the DCIM leg is the Flutter `DcimScreen` +
`DcimRenameService` (folder pick, dry-run, streamed FNV-1a before/after
byte proof, CSV manifest, undo) as a new app tab; integration test 9/9
PASS on B160V (2026-11-27, incl. the DCIM suite). The denied-permission
path and analyzer-zero + host-tests-green still stand as gates.
**Real-DCIM gap:** stage (c) live DCIM was never run (needs stages (a)
and (b) green plus Glenn's explicit go-ahead); stage (b) copied-DCIM
requirement is UNVERIFIED. The original "Moto G DCIM round-trip"
wording below is the 2026-09-15 plan, preserved as the record.

## Reference lineage
Tagger `build.gradle` + `StorageBridge` + permission runtime + signing fallback; Recovery `google-services`-absent-guarded-init + icon pipeline; Atlas `integration_test`-only-on-ask + device-claims-only-from-device.
