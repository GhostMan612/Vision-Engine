# Play Billing & Store Release 10-Pack Audit — Vision-Engine (handbook lens, track 3 of 3: Packs 6–9)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-play-3` (detached at `4d08677`, read-only; no edits, commits, or pushes)
**Handbook:** `~/workspace/research_notes/play-billing-release-master-handbook-notes.md` (338 lines, read in full); source PDF `docs/handbooks/play_billing_release_complete_masterbook_4_eitb.pdf` (14 pp, no date/version/metadata; Pack 10 sits first in file order, then Packs 1–9)
**Scope:** Packs 6–9 + the Pack 10 decoder rows mapping to Packs 6–9 only. Packs 1–5 belong to tracks 1 and 2 (PB-A / PB-B); nothing from them is filed here.
**Baseline:** Dec-4 adversarial audit, FFmpeg+QA audit (0/2/12), Kotlin handbook audit, Kotlin 10-pack audit (0/0/4), Perf/MCP/FFmpeg-10pack report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings (QA10-1/2/3), CV/OCR findings (CV10-1) — all read for dedup before filing.

**Verdict: NOT RECONCILED under this lens — 0 BLOCKER, 0 MAJOR, 0 MINOR new.**
Zero new findings. This is not a clean bill: the lens's rules are still unmet, but entirely through standing open findings — K3-4 (debug-signed release, both shells), K3-1 (shared applicationId), K3-5 (16 KB unproven for the Flutter shell's `.so` libs), K3-10 (version stamping undisciplined), K2/C-M11 (no minified release, no R8/shrink/16 KB gate), QAD-3 (CI gate honesty). Packs 6–9 name no defect in code that exists today beyond those. The live fit is decisions, not defects: D2 (signing route), D3 (release.yml adoption order), D4 (versionCode scheme), D8 (backup rules-or-off), D12 (Pack 9 gate fix-then-land). The one correction that matters: the handoff's claim that Pack 7 §2's AAR-pin handling is "already handled in-repo" for Vision is WRONG — the pins at `android/app/build.gradle.kts:161–175` are Recovery's (notes C20), not Vision's. Vision has zero 16 KB handling in either shell (verified: zero `max-page-size` / `readelf` / `zipalign` / `debugSymbolLevel` / `proguard` hits anywhere).

## Pack 6 — App Signing & AAB Hygiene

Verified live, all from the worktree at `4d08677`:

- **Release = debug signingConfig, both shells.** Flutter: `app/android/app/build.gradle.kts:41-46` — release `buildTypes` has only `signingConfig = signingConfigs.getByName("debug")` (`:45`) with the `TODO: Add your own signing config for the release build` comment (`:43-44`) and no `isMinifyEnabled`. Native: `native/vision-app/build.gradle.kts:20-23` — release sets only `isMinifyEnabled = false` (`:22`); no `signingConfig` at all, so the native release is debug-signed by default too. **DUPLICATE of K3-4** — K3-4's filing already covers both shells explicitly ("Native side: `native/vision-app/build.gradle.kts:20-24` release sets `isMinifyEnabled = false` explicitly, no signing config"). Not re-filed.
- **No keystore exists anywhere.** Zero `.jks` / `.keystore` / `key.properties` files; zero `storeFile` hits; the only `signingConfig` hit in the whole worktree is the debug one at `app/android/app/build.gradle.kts:45`. The `.gitignore` keystore guard exists (Gradle audit: only `*.p12` missing — hygiene note, not re-filed). The upload-key generation itself is **D2 (Glenn's open decision)**: 4096-bit RSA upload key + CI base64 secret (Pack 6 as printed) vs Azure Trusted Signing (~$10/mo) vs SignPath (free for OSS — all these repos are public). Nothing can ship to Play until D2 is decided. D2 is a decision, not a finding.
- **No AAB artifacts, no release.yml.** Zero `bundleRelease` / `.aab` hits in `.github/` + `native/` + `app/android/`; the only workflow file is `.github/workflows/python-app.yml` — no `release.yml`. **Correction C11 verified for this repo.** The release.yml adoption order is **D3 (Glenn's decision, token-blocked, draft-from-here, Glenn applies)** — see Pack 9.
- **versionCode is 1.** Native `native/vision-app/build.gradle.kts:16` (`versionCode = 1`); `native/debug_overlay/build.gradle.kts:19` (`versionCode = 1`); Flutter via `flutter.versionCode` from `app/pubspec.yaml:19` (`version: 1.0.0+1`). **Correction C10 verified; DUPLICATE of K3-10** (version stamping undisciplined across the three buildable apps). The deterministic-derivation rule is **D4 (Glenn's decision)**. Not re-filed.
- **No `.debug` applicationIdSuffix.** Zero `applicationIdSuffix` hits anywhere (C14 verified). This is the fix shape for **K3-1** (native + Flutter share `applicationId = "com.visionengine"` — re-verified in code: native `native/vision-app/build.gradle.kts:13`, Flutter `app/android/app/build.gradle.kts:23`; both versionCode 1) — Pack 6's separate-debug-applicationId rule is how K3-1 gets fixed, not a new finding. K3-1's own sequencing (MP9 vs active Flutter stack) is still Glenn's call.
- **apksigner / bundletool verification: N/A.** No signed release APK/AAB exists to verify; no split-APK config exists to test. The commands are the D2/D3 follow-through, not a finding.

## Pack 7 — R8, Symbols & 16 KB / API 36

- **R8 / minify / shrink: DUPLICATE of K3-4 + K2 + C-M11.** Native `isMinifyEnabled = false` (`native/vision-app/build.gradle.kts:22`); Flutter shell release block has no minify config at all; zero `isShrinkResources` / `proguardFiles` / `proguard-rules.pro` (no such file exists anywhere) / `@Keep` hits. C-M11 ("release gate entirely absent: R8 off, no shrinking, no 16 KB check", native half) and K2 ("CI never builds a minified release") already file this. Not re-filed. The "always smoke-test the minified release APK" rule maps to K2 + QAD-5/QAD-5 (release-APK smoke) — duplicates, per the Kotlin 10-pack audit's decoder-row mapping.
- **16 KB: DUPLICATE of K3-5 + C-M11, with one correction.** Zero `max-page-size` / `readelf` / `zipalign` / `debugSymbolLevel` / `proguard` hits anywhere in the worktree — Vision has NO 16 KB handling in either shell: no NDK flag, no AAR pin, no readelf gate, no CI check. That is exactly what K3-5 ("16 KB ELF alignment unproven for the Flutter shell's native libs; no NDK pin, no flag, no check") and C-M11 ("no 16 KB check") already file. **CORRECTION — the handoff's Pack 7 §2 claim does NOT apply to Vision:** the forced pins for 16 KB-aligned ML Kit / CameraX AARs at `android/app/build.gradle.kts:161–175`, with the comment naming the 4 KB offenders `libbarhopper_v3.so` and `libimage_processing_util_jni.so`, live in **Recovery's** repo (notes C20), not Vision's. Vision's `app/android/app/build.gradle.kts` is 64 lines long; its only dependency is `androidx.exifinterface:exifinterface:1.4.1` (`:64`) — no ML Kit, no CameraX, no pins, no comment. Do not cite C20 as Vision coverage. The native modules have no native code, so the 16 KB question is N/A there by design (Kotlin-only code — the Kotlin audit verified this); the live question is the Flutter shell's `.so` libs (Flutter engine + plugins), which is K3-5's laptop `llvm-readelf` / `zipalign -c -P 16` check — still unverified, do NOT claim it verified.
- **API 36: native VERIFIED, Flutter shell UNVERIFIED (check item, not a finding).** Native `targetSdk = 36` (`native/vision-app/build.gradle.kts:15`), `compileSdk = 37` (`:10`) — the native shell already meets the Aug 31, 2026 gate, which is LIVE (C19: the date has passed; this is not upcoming). Flutter shell `targetSdk = flutter.targetSdkVersion` (`app/android/app/build.gradle.kts:27`), `compileSdk = 37` (`:13`) — Flutter-managed, per Flutter version; the value cannot be resolved from this VM (no Flutter SDK here). Expected 36 on Flutter 3.35+ (Glenn's laptop runs Flutter 3.47.7), but that is an expectation, not a verification. Laptop check: `flutter --version` + confirm the resolved `targetSdkVersion` is 36. Not a finding.
- **`mapping.txt` + `debugSymbolLevel="FULL"`: N/A until minify exists.** `mapping.txt` is produced only when R8 runs; minify is off, so there is nothing to upload — covered by K2/C-M11's minify leg. `debugSymbolLevel` has zero hits; the native modules have no own native code (no NDK symbols to bundle), and the Flutter shell's engine/plugin symbols are the Flutter tool's job — whether the Flutter Gradle plugin bundles them without an explicit `debugSymbolLevel` is UNVERIFIED from this VM. Recorded as a laptop check item (build the release AAB, inspect it for native debug symbols / confirm Play Console does not report them missing), NOT a finding — filing it would be guessing.
- **Correction C5 carried (book correction, not a repo finding):** the Feb 1, 2027 16 KB date was VERIFIED against Google's official page-size guide ("Starting February 1, 2027, if your app updates don't support 16 KB memory page sizes, you won't be able to release these updates") — but Google moved this date before (May 2025 said Nov 1, 2025). Re-check Play Console before release; do not treat the date as fixed.
- **Correction C17 carried:** Pack 7's AGP 8.5.1+ floor is verified correct (Google's guide). Vision's AGP is 9.1.0 per the Flutter shell's build comment (`app/android/app/build.gradle.kts:10-12` — "Proven device build: AGP 9.1.0 + Gradle 9.3.1") — clears the floor. Not a finding.

## Pack 8 — Tracks, Vitals & Auto Backup (the live fit — investigated in full)

### The backup default, verified

Both manifests were read in full. Neither declares ANY backup attribute:

- `native/vision-app/src/main/AndroidManifest.xml` — 13 lines, `<application>` carries only `android:label` and `android:theme`. Zero `allowBackup` / `fullBackupContent` / `backupAgent` / `dataExtractionRules`.
- `app/android/app/src/main/AndroidManifest.xml` — `<application>` carries only `android:label`, `android:name`, `android:icon`. Same zero.

Worktree-wide grep for `allowBackup|fullBackupContent|backupAgent|dataExtractionRules|backup_rules|noBackupFilesDir` returns **zero hits**. So Auto Backup defaults ON with no exclusions, exactly as the handoff states. **Correction C12 verified for Vision** (the other exception alongside Atlas; the other four repos are OFF).

### What Auto Backup would actually restore

Read the stores, not the book's assumptions:

- **Grant store (native):** `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantStore.kt` — DataStore Preferences named `"vision_grants"` (`:19-21`), which the DataStore default writes to `filesDir/datastore/vision_grants.preferences_pb` — inside Auto Backup scope. It holds: `grant_uris` (string set of SAF tree URIs, `:23`), per-URI `displayName`, `displayNameSource`, `grantedMs`, `lastSeenHealthyMs` (`:25-38`). No tokens, no keys, no secrets — verified: zero `token` / `secret` / `password` / `apiKey` / `api_key` hits in the grant/app Kotlin code.
- **Rename manifests (native):** `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt:268` — `File(filesDir, "renames_$epoch.csv")`. Manifest CSVs live in app-specific `filesDir`, inside Auto Backup scope.
- **Rename manifests (Flutter shell):** written into the SAF directory itself, NOT filesDir — `app/lib/features/rename/dcim_rename_service.dart:96-99` (`'${directory.path}/renames_${...}.csv'`) and `app/lib/features/rename/rename_screen.dart:77-79` (`'${widget.adapter.directory.path}/renames_${...}.csv'`). Outside backup scope.
- **Settings (Flutter shell):** `app/lib/settings_store.dart` — SharedPreferences holding prefix list, `caseSensitive`, `recursive`, `eraserEndpoint` (a user-entered cloud URL string, `:51`), `eraserConsent` (`:57`). SharedPreferences is inside Auto Backup scope by default. No credentials.
- **Flutter shell persists no grants:** zero `grant` / `persistedUri` / `takePersist` hits in `app/lib/`. Its backup scope is settings only.
- **Thumbnail cache is in-memory:** `ThumbnailCache` is a `HashMap` + `MutableList` (`native/vision-core/src/main/kotlin/com/visionengine/core/Cache.kt:38,42`) — nothing on disk. No GGUF models, no MBTiles, no large offline packs exist anywhere in the app. **The 25 MB Auto Backup quota is N/A** — `filesDir` holds only small manifest CSVs + a tiny DataStore file + tiny shared_prefs. The book's quota warning (Pack 8's core rule) has no live target here.

### The restored-grant path fails safe — the whole chain, verified in code

This is the question Pack 8 actually turns on, and the answer is fail-safe at every step:

1. **System-side persisted URI permissions do NOT survive uninstall** (they are held by the system per package + signing key; Auto Backup carries the DataStore file, not the system-side grant). On a fresh install after a backup restore, the stored entries reappear but the system holds no matching permission.
2. **Health is re-derived on every launch:** `native/vision-app/src/main/kotlin/com/visionengine/app/AppRoot.kt:153` — `LaunchedEffect(Unit) { viewModel.refreshHealth(resolver) }`, which sets `_persistedUris` from the system truth (`MainViewModel.kt:46-48`, `persistedGrantUris(resolver)`).
3. **Stale entries degrade to LOST, never to usable:** `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantModel.kt:88-109` — `deriveFolderStates` marks an entry `GrantState.LOST` when its URI is not in `persistedUris` (`:97-99`).
4. **LOST is rendered with a working re-pick, in both places:** folder list (`AppRoot.kt:64-67` — "…Re-pick the folder to restore it."; `:83` Re-pick button) and renamer screen (`RenamerScreen.kt:128-135` — "Vision lost access to … Re-pick the folder to restore it." + Re-pick button).
5. **LOST can never reach execute:** `RenamerViewModel.selectGrant` early-returns on LOST without calling `discover()` (`RenamerViewModel.kt:120-134`); `onFoldersChanged` flips `_grantLost = true` and `_previewFresh = false` when the selected folder becomes LOST (`:112-115`); Preview is gated on `!grantLost` (`RenamerScreen.kt:156`); Execute is gated on `previewFresh && toRename > 0 && !executing` (`RenamerScreen.kt:190-196`).
6. **Undo on a dead URI degrades to per-row errors, not a crash:** the Undo button is NOT gated on `grantLost` (`RenamerScreen.kt:232` — `enabled = undoRemaining.isNotEmpty() && !executing`), but `undoRows` catches `Exception` at every SAF touchpoint — `destinationExists` (`RenameExecution.kt:207-217`), `backend.rename` (`:243-248`), `backend.displayName` (`:256-260`) — and `SecurityException` is an `Exception` subclass, so a dead-URI undo reports per-row ERROR outcomes. Zero `SecurityException` catches in the backend are needed because the per-item `catch (e: Exception)` already covers it.

Two honest residuals, neither a finding:

- **Restored manifests are orphaned on a fresh install.** The `renames_<epoch>.csv` files in `filesDir` ARE backed up, but `_manifestFile` is in-memory state — nothing on main re-loads manifests on launch (PR #16's `scanResumableManifests()` + `resumeManifest()` is unmerged, PR #16 CONFLICTING). So undo history does NOT survive a device transfer even though its files do. The files are kilobytes; this is a product limitation (backup preserves files the app cannot resume), not a defect — and the renamer screen is honest about it (`RenamerScreen.kt:220` — "Clearing app data loses undo history."). It is the D8 decision's substance, not a finding.
- **`GrantStore.markHealthy` has zero callers (C-M13, already filed).** The HEALTHY label is a stale pick-time timestamp, not a live probe. The LOST derivation above does not depend on it (it compares against the system-side `persistedUris`), so C-M13 does not weaken the fail-safe chain. Not re-filed.

### Pack 8 verdict

**NOT a finding. D8 decision (Glenn's call):** Auto Backup ON with no exclusions is the default, the data it carries is non-sensitive, the quota does not bite, and the restored-grant path fails safe. The decision is rules-or-off, with two concrete shapes:
- **(a) `android:allowBackup="false"`** on both manifests — matches Tagger, LexiForge, IndiOSINT, HuntingDog (all OFF). Kills the phantom LOST rows on restore; loses settings backup (prefixes, case sensitivity, eraser consent) on device transfer.
- **(b) `data_extraction_rules.xml` (API 31+) + `backup_rules.xml` (API ≤ 30)** excluding `files/datastore/vision_grants.preferences_pb` and `files/renames_*.csv`, keeping SharedPreferences settings — the nuanced shape: no phantom LOST rows, settings survive transfer, manifests stay local-only. Note the manifests are orphaned on transfer anyway (no resume on main), so excluding them loses nothing today; if PR #16's resume lands, revisit (b).

### Tracks / Vitals: N/A

The app is unreleased: versionCode 1 in all three buildable apps, never published, no Play Console tracks exist. Vitals thresholds (crash < 1.09%, ANR < 0.47% — verified against Google's docs per the notes) have no data to violate. "No tracks" is the app's current state, not a defect — not filed. Data Safety Form / privacy policy URL / content rating / FGS justification videos: no Play listing exists; Vision declares no FGS (zero FGS hits, Kotlin 10-pack audit) so no justification video is owed. N/A, not filed. The closed-test "12 testers / 14 days" rule (C15) is personal-accounts-only and Glenn's Play account type is unverified — check item before planning a closed test around it, not a finding.

## Pack 9 — Billing QA & Release CI

- **Correction C4 — Pack 9's CI gate is broken three ways; do NOT copy it verbatim.** Named from the notes (§10), without reproducing the gate: **(a)** the "workflow" is a fragment, not a workflow — two bare steps with no `on:`, no `jobs:`, no `runs-on:`, no checkout step, no JDK/Android setup, no secrets wiring; it cannot run as printed. **(b)** The Python assertion is a substring check on the whole `readelf -l` output — if ANY `LOAD` segment has Align `0x4000`, the gate passes, even if another `LOAD` in the same `.so` is `0x1000`. A correct gate parses **every** `PT_LOAD` segment's `p_align`. (The `0x10000` half is fine — 64 KB is a multiple of 16 KB.) **(c)** `./gradlew :app:bundleProRelease` only exists in HuntingDog (the only `pro` flavor); every other repo needs `bundleRelease` — the command is flavor-specific, not universal. Also: no SHA pins, no `paths:`, no `concurrency:` — the same three gaps as every other book's CI template; the gate checks only `arm64-v8a` `.so` files (acceptable for Glenn's 64-bit-only apps, but unstated). The corrected shape (notes §10, not the book): unzip the AAB; for each `.so`, run `readelf -l`, parse every `PT_LOAD` line, assert every `p_align` is `0x4000` or a multiple of it; fail the job otherwise. Wire it into the real `release.yml` (D3/D12), not as a standalone fragment.
- **Correction C11 (re-verified, Pack 6 above):** no `release.yml` in any repo's own workflows; no `bundleRelease` in any CI. **D3 (Glenn's decision):** release.yml adoption order — token-blocked, draft-from-here, Glenn applies. Pack 9's fragment needs the §10 fixes first (**D12**).
- **Pack 9 vs QAD-3: REFINEMENT of the fix shape, not a duplicate and not a new finding.** QAD-3 (FFmpeg+QA audit) is "CI has no failure artifacts + tag-pinned actions" — the honesty of the existing `python-app.yml`. Pack 9 prescribes a NEW `release.yml` with the corrected 16 KB gate + a SHA-256 release manifest (versionCode, git SHA, AAB SHA-256, 16 KB gate output as a workflow summary per release tag). The manifest shape is new input for D3/D12's draft, not a new defect — "no release CI" is not filed as a finding, per the brief and per QAD-3's coverage. The SHA pins for the D3 draft are the QA audit's re-verified ones (checkout v4.2.2 `11bd71901bbe…`, upload-artifact v4.6.2 `ea165f8d65b6e…`).
- **License Testers / Billing Lab / 5-minute renewals: N/A for this track.** No billing exists in Vision (Packs 1–3 are tracks 1 and 2's scope); there is nothing to test with License Testers. Recorded as N/A here — if tracks 1/2 file a billing surface, the QA half rides with them.

## Pack 10 decoder rows mapping to Packs 6–9

22 rows total (count verified in the notes); only the rows mapping to signing/AAB, R8/symbols/16KB/API36, tracks/vitals/backup, and release CI are adjudicated here. Packs 1–5 rows belong to tracks 1 and 2.

| Decoder row | Prescription | Verdict |
|---|---|---|
| Upload Key + Play App Signing, 4096-bit | Generate upload key, Play holds signing key | **D2 decision** (no keystore anywhere — verified zero). Not a finding. |
| `bundletool build-apks --connected-device` | Test split APKs via bundletool | **N/A** — no AAB exists to test. |
| `targetSdk = 36` (live Aug 31, 2026) | Target API 36 | **Covered / check item** — native VERIFIED 36 (`native/vision-app/build.gradle.kts:15`); Flutter shell Flutter-managed, unverified per version (laptop check). Not a finding. |
| `-Wl,-z,max-page-size=16384` (`0x4000`) | 16 KB ELF alignment | **DUPLICATE of K3-5 + C-M11.** Zero hits anywhere; no flag, no gate. |
| `mapping.txt` + `debugSymbolLevel="FULL"` | Crash deobfuscation + native symbols | **N/A until minify exists** (K2/C-M11); no own native code; Flutter-engine symbols unverified (laptop check item). Not a finding. |
| `noBackupFilesDir` + `data_extraction_rules.xml` | Exclude offline packs from backup | **D8 decision** — see Pack 8. The rule's quota half is N/A (tiny files); the exclusion half is D8's shape (b). Not a finding. |
| Vitals crash < 1.09% / ANR < 0.47% | Bad-behavior thresholds | **N/A** — unreleased, no Vitals data. |
| License Testers + Billing Lab (5-min renewals) | Billing QA | **N/A for this track** — no billing; tracks 1/2 own the billing surface. |
| CI `readelf -l` gate on AAB `.so` files | 16 KB gate in release CI | **D12 / C-M11 + K3-5** — corrected per-`PT_LOAD` shape recorded above (C4). Not a new finding. |

## Decisions (Glenn's — none filed as findings)

- **D2 — Signing route.** Upload key + CI base64 secret (Pack 6 as printed) vs Azure Trusted Signing (~$10/mo) vs SignPath (free for OSS — all these repos are public). Still open from Windows D1 / Gradle D6 / Git D2. No keystore exists in any repo; nothing can ship to Play until decided.
- **D3 — release.yml adoption order.** Token-blocked, draft-from-here, Glenn applies. Pack 9's fragment needs the C4 fixes first (D12).
- **D4 — versionCode scheme.** Adopt Pack 6's deterministic derivation (`major*10000 + minor*100 + patch`, or CI run number) before any first Play upload — every repo sits at versionCode 1 (C10). Atlas's env override is the only mechanism today.
- **D8 — Backup: Vision rules-or-off.** Shape (a) `allowBackup="false"` (matches the other four repos) or shape (b) `data_extraction_rules.xml` + `backup_rules.xml` excluding `vision_grants` + `renames_*.csv`, keeping settings. See Pack 8 for the full evidence.
- **D12 — Pack 9 CI gate: fix then land.** Adopt the §10 corrected gate shape (per-`PT_LOAD` parse, real workflow scaffolding, per-repo bundle task) — and in which repo first (D3 order).

## Book corrections recorded (do not copy the broken forms)

1. **C20 is Recovery's, not Vision's.** The forced ML Kit / CameraX AAR pins at `android/app/build.gradle.kts:161–175` (comment naming 4 KB offenders `libbarhopper_v3.so`, `libimage_processing_util_jni.so`) live in Recovery's repo. Vision's `app/android/app/build.gradle.kts` is 64 lines, its only dependency is exifinterface 1.4.1, and Vision has zero 16 KB handling anywhere. The handoff's "already handled in-repo" reading of Pack 7 §2 for Vision is wrong.
2. **C4 — Pack 9's CI gate is broken three ways** (fragment, substring assertion, `bundleProRelease` flavor-specificity) — see Pack 9. Do not copy verbatim. Corrected shape in Pack 9 above.
3. **C5 — Feb 1, 2027 16 KB date VERIFIED, with a warning.** Google's official page-size guide: "Starting February 1, 2027, if your app updates don't support 16 KB memory page sizes, you won't be able to release these updates." Google moved this date before (May 2025 said Nov 1, 2025). Re-check Play Console before release.
4. **C10 — versionCode is 1 everywhere** (verified for Vision: native `:16`, debug_overlay `:19`, Flutter `pubspec.yaml:19` `1.0.0+1`). Pack 6's derivation rule is unadopted (D4).
5. **C11 — no release.yml, no bundleRelease in any CI** (verified for Vision: only `python-app.yml` exists).
6. **C14 — Pack 6's `.debug` suffix advice is unadopted everywhere** (zero hits). It is K3-1's fix shape, not a new finding.
7. **C19 — the API 36 gate is ALREADY live, not upcoming.** Aug 31, 2026 has passed. Native is at 36 (verified); the Flutter shell is Flutter-managed (laptop check).

## Unverified check items (recorded, not findings)

- **Flutter shell `targetSdkVersion`.** `flutter.targetSdkVersion` (`app/android/app/build.gradle.kts:27`) cannot be resolved from this VM. Laptop: `flutter --version` (expect 3.47.x) + confirm the resolved targetSdk is 36.
- **Flutter shell native debug symbols.** Whether the Flutter Gradle plugin bundles engine/plugin `.so` symbols into the release AAB without an explicit `ndk.debugSymbolLevel`. Laptop: build the release AAB and inspect it for native debug symbols; confirm Play Console does not report them missing.
- **K3-5's laptop check (standing).** `llvm-readelf -l` on every Flutter-shell `.so` + `zipalign -c -P 16` on the release APK. Still unrun.
- **C15 closed-test rule.** "12 testers / 14 days" is personal-accounts-only; Glenn's Play account type is unverified. Verify before planning a closed test around it.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

K3-4 (debug-signed release, both shells — Pack 6's whole signing half), K3-1 (shared applicationId — Pack 6's `.debug` suffix is its fix shape), K3-10 (version stamping — C10/D4), K3-5 (16 KB unproven, Flutter shell — Pack 7's 16 KB half), K2 (no minified release — Pack 7's R8 half), C-M11 (release gate entirely absent: R8 off, no shrinking, no 16 KB check — Pack 7's gate half), QAD-3 (CI gate honesty — Pack 9's CI half; Pack 9's corrected gate shape is its fix input), QAD-4 (main not branch-protected — the release.yml decision rides on it), QA10-1/2/3, CV10-1 (in-place EXIF writes non-atomic — the same tmp+rename *shape* as Pack 7's manifest/release gates, but a different site; not a re-filing), DF-1/DF-2/DF-3, G10-1/G10-2, SN-1, PERF-1/2/3/4/5, MCP-1, MCP-3, FF10-1, P5-2 (`am kill` test never run — the process-death leg of the release gate), C-M13 (`GrantStore.markHealthy` zero callers — does not weaken the Pack 8 fail-safe chain, which rests on the system-side `persistedUris`, not on the stale HEALTHY timestamp).

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~04:40 CST)

All nine code PRs still **CONFLICTING / DIRTY** (coordinator mid-rebase, heads unchanged since ~01:30 CST); #35 and #36 MERGEABLE/UNSTABLE (CI fail, manifest-check pattern):

| PR | State |
|---|---|
| #14 Flutter rename integrity | CONFLICTING |
| #15 Flutter slideshow/manip | CONFLICTING |
| #16 native rename safety | CONFLICTING |
| #26 fix(dart) MCP-1 | CONFLICTING |
| #27 fix(dart) FF10-1 | CONFLICTING |
| #28 fix(dart) MCP-3 Dart | CONFLICTING |
| #29 feat(native) PERF-2 | CONFLICTING |
| #30 perf(viewer) PERF-4 | CONFLICTING |
| #32 perf(renamer) PERF-5 | CONFLICTING |
| #35 Testing/QA 10-pack handbook docs | MERGEABLE, UNSTABLE |
| #36 Play Billing & Store Release 10-pack handbook docs | MERGEABLE, UNSTABLE |

No open PR covers any Pack 6–9 standing item: checked the changed files of all nine code PRs — none touches a release/signing/backup file (the only Gradle/manifest touches are PR #29's `native/vision-android/build.gradle.kts` for the `androidx.tracing` dependency and its `<profileable>` manifest addition, neither of which is signing, R8, backup, or release CI). None of PB-C1… exists because no new finding was filed.

## Method note

- Read in full: Play Billing notes (338 lines), Dec-4 adversarial audit, FFmpeg+QA audit, Kotlin handbook audit (K3-1/K3-4/K3-5/K3-10/C-M11 wording re-read, not summarized), Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings, CV/OCR findings (landed during this track, 04:36 CST — read before finishing).
- Every identifier cited above was grepped or read against the worktree before use. Both manifests were read in full. `GrantStore.kt`, `GrantModel.kt`, `MainViewModel.kt`, `RenamerViewModel.kt` (selectGrant / execute / undo paths), `RenameExecution.kt` (`undoRows`), `AppRoot.kt` (LOST UI, `LaunchedEffect` health refresh), `RenamerScreen.kt` (grantLost banner, Preview/Execute/Undo enablement), both `build.gradle.kts` release blocks, and `pubspec.yaml` were read, not skimmed. Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- The Python suite was NOT re-run for this track: nothing in Packs 6–9 hinges on Python test behavior, and the QA audit already ran it read-only at this exact head (48 passed, 10.82s). No code, fixtures, or tests were edited; no clone/fetch/commit/push.
- The `~/workspace/ve-audit-play-3/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
