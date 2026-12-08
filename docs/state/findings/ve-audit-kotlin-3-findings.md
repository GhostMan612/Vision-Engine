# Vision-Engine Kotlin-handbook audit — Build/release track (Pack 3 + Template 3)

**Head:** main `b2f3503` ("fix(python): undo robustness, prefix edge cases, parity-probe cases; delete dead overlay tool (#13)")
**Lens:** Kotlin Android Master Handbook notes (`~/workspace/research_notes/kotlin-android-master-handbook-notes.md`, 786 lines) — Pack 3 §3.1–3.6, Pack 4 §4.3 Template 3, §4.4 Golden Rules 1/7/8.
**Method:** read-only. Worktree `~/workspace/ve-audit-kotlin-3` (detached at `b2f3503`). Every claim verified by reading the file at head or by grep; nothing built, nothing run (no toolchain on this VM). Where a finding cannot be verified here it is labelled **UNVERIFIED-HERE** with the exact laptop command — never a claimed pass/fail.
**Verdict for this track: 0 BLOCKER / 6 MAJOR / 4 MINOR new findings.** Plus 4 Dec-4 duplicates confirmed still present, 0 findings covered by open PRs.

## New findings

### K3-1 (MAJOR) — Two installable apps share one `applicationId`: installing one silently overwrites the other

- **Files:** `native/vision-app/build.gradle.kts:13` (`applicationId = "com.visionengine"`) and `app/android/app/build.gradle.kts:22` (`applicationId = "com.visionengine"`). Both also at `versionCode = 1` (native `:16`; Flutter via `flutter.versionCode` from `pubspec.yaml` `1.0.0+1`).
- **Handbook rule:** Pack 3 §3.5 dual-device QA (`adb -s <serial> install -r`) assumes the APK you install is the app you test. Two shells with one package name break that assumption: `adb install -r` of the native debug APK replaces the Flutter APK on the device (and vice versa) with no warning, and `adb shell pm list packages | grep visionengine` shows a single entry either way.
- **Why it matters here:** the MP8 report's "app installs + opens" device evidence cannot distinguish which shell is installed by package name alone, and the S5 runbook's `installDebug` step can silently clobber a Flutter install mid-QA. `debug_overlay` is correctly distinct (`com.visionengine.debugoverlay`, `debug_overlay/build.gradle.kts:16`).
- **Context:** this presumably dates from MP9's "native replaces Flutter" direction (Dec 4 audit Docs M2: MP9 unreconciled with active Flutter work). Until MP9 lands or is rejected, the collision is live.
- **Fix shape:** give the native shell a distinct id (e.g. `com.visionengine.native`) and audit `namespace`/manifest references for the rename; or, if the two shells are deliberately mutually exclusive, record that in the runbooks and add an `adb shell pm list packages | grep visionengine` + `dumpsys package com.visionengine | grep versionName` check before every device leg.
- **PR plan:** one PR — `vision-app/build.gradle.kts` applicationId + any `com.visionengine` references that assume the native shell + runbook note. Laptop verify: `installDebug` both APKs, `adb -s 7040016025040287 shell pm list packages | grep visionengine` shows both packages.

### K3-2 (MAJOR) — No version catalog; versions scattered and triplicated across 7 build files

- **Files:** no `gradle/libs.versions.toml` exists anywhere; `native/settings.gradle.kts` has no version-catalog block. Pins live inline in `native/build.gradle.kts:3-6` (AGP `9.1.0`, Kotlin `2.4.0`, Compose plugin `2.4.0`), `native/vision-app/build.gradle.kts:55,62,67,68`, `native/vision-android/build.gradle.kts:28-32,35`, `native/debug_overlay/build.gradle.kts:40,45`, `app/android/app/build.gradle.kts:65`.
- **Duplicated pins (currently agreeing — the hazard is drift, not present divergence):** Compose BOM `2024.09.00` (vision-app `:55`, debug_overlay `:40`); `kotlinx-coroutines-core:1.7.3` (vision-app `:62`, vision-android `:30`, debug_overlay `:45`); `androidx.exifinterface:exifinterface:1.4.1` (vision-android `:28`, app `:65`); `junit:junit:4.13.2` (3 files); `robolectric:4.17` (vision-app `:68`, vision-android `:32`). Single-file pins: `lifecycle-*:2.8.7`, `activity-compose:1.10.1`, `datastore-preferences:1.1.1`, `androidx.test:*:1.5.0/1.1.5`.
- **Handbook rule:** Pack 3 §3.1 — centralize every library version in `gradle/libs.versions.toml` so multi-module builds stay in sync. A bump to coroutines today requires three identical edits in three files; the next bump will miss one.
- **Note on pins:** the handbook's example pins (Kotlin `2.1.0`, Room `2.7.0`) are STALE and must NOT be copied — the repo's actual pins (Kotlin `2.4.0`, AGP `9.1.0`, Gradle wrapper `9.3.1` per `native/gradle/wrapper/gradle-wrapper.properties`) are newer. Centralize the repo's own versions; do not downgrade to the handbook's examples.
- **PR plan:** one PR — add `native/gradle/libs.versions.toml` + `app/android/gradle/libs.versions.toml` (or a shared catalog if the two Gradle roots can share one), convert all seven build files to `libs.*` references. Laptop verify: full host gate `./gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` + `flutter analyze`/`flutter test` pass unchanged.

### K3-3 (MAJOR) — No Gradle, Flutter, or Dart job in CI; the documented host gate runs only on Glenn's laptop

- **Files:** `.github/workflows/` contains exactly one workflow, `python-app.yml` (pytest + flake8 + reference-gate check). Zero jobs run `:vision-core:test`, `:vision-android:testDebugUnitTest`, `:vision-app:testDebugUnitTest`, `:vision-app:lintDebug`, `flutter analyze`, `flutter test`, or `dart test`.
- **Handbook rule:** Pack 4 Template 3 — "Run `./gradlew testDebugUnitTest`, build release APK/AAB, and verify on physical hardware." The repo documents that gate in the S3/S4/S5 runbooks (module-qualified commands from `native/`) but nothing enforces it; a PR that breaks the Kotlin build (e.g. open PRs #14/#15/#16, all Dart/Kotlin) shows a green check from the Python-only workflow.
- **Relation to Dec 4:** F5 ("CI runs pytest only") was the *Python-side* gap (parity probe, reference check, fixture regen unwired — since fixed by PRs #12/#13). This is the *native/Flutter half*, not previously filed. Not a duplicate.
- **Caveat:** this VM's GitHub token lacks `workflow` scope — a workflow file cannot be pushed by `git push`; it needs the browser route (as PR #12's workflow edit did, with Glenn signing in). The PR plan must say so.
- **PR plan:** one PR — new `.github/workflows/native-app.yml` (or extend `python-app.yml`): JDK 17 setup + `./gradlew :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/`; a Flutter job is a second step (needs a Flutter setup action + the laptop's Flutter 3.47 pin). Laptop verify: the workflow file is committed via the browser route; the run goes green on the branch.

### K3-4 (MAJOR) — Flutter release is signed with the debug keystore; no minification or shrink anywhere

- **Files:** `app/android/app/build.gradle.kts:41-46` — release `buildTypes` has only `signingConfig = signingConfigs.getByName("debug")` (with a `TODO: Add your own signing config` comment) and no `isMinifyEnabled` (defaults `false`), no `shrinkResources`, no `proguard-rules.pro` (none exists anywhere in the repo). Native side: `native/vision-app/build.gradle.kts:20-24` release sets `isMinifyEnabled = false` explicitly, no signing config; `native/debug_overlay/build.gradle.kts` has no `buildTypes` block at all.
- **Handbook rule:** Pack 3 §3.4 — R8 shrinking + a real signing config + `@Keep`/`proguard-rules.pro` for reflection-adjacent code; "always test a minified release build before shipping."
- **Why the debug signing is the sharp edge:** any `flutter run --release` / release APK is signed with the publicly-known debug keystore. Play rejects debug-signed uploads, and a debug-signed "release" build is indistinguishable from a debug build by signature — the release/debug boundary the runbooks assume does not exist for the Flutter shell. (The native half — R8 off, no shrinking — is DUPLICATE of Dec 4 C-M11, still present; see Duplicates.)
- **Latent companion:** zero `@Keep` annotations anywhere in `native/` or `app/android` and no `proguard-rules.pro` content. Harmless while minify is off; the moment R8 is enabled, Room/serialization/JNI-adjacent code is unprotected. Filed here as part of this finding, not separately.
- **PR plan:** one PR — real release signing config (keystore via `key.properties`, never committed) + `isMinifyEnabled = true` + `shrinkResources = true` + `proguard-rules.pro` with `@Keep` audit for ExifInterface/serialization call sites, in both the Flutter and native apps; or, if release is deliberately unshipped, record "debug-signed release is dev-only, Play upload blocked" in the runbook. Laptop verify: `flutter build apk --release` + `:vision-app:assembleRelease`, install, smoke the 4-point gate on the B160V.

### K3-5 (MAJOR, UNVERIFIED-HERE) — 16 KB ELF alignment unproven for the Flutter shell's native libs; no NDK pin, no flag, no check

- **Files:** `app/pubspec.yaml:49-50` — `tflite_flutter: 0.12.1` and `ffmpeg_kit_flutter_new: ^5.0.0`, both of which ship native `.so` libraries. `app/android/app/build.gradle.kts:14` sets `ndkVersion = flutter.ndkVersion` (value resolved by the Flutter SDK, not pinned in-repo); `:37` sets `abiFilters += listOf("arm64-v8a", "x86_64")`. No `-Wl,-z,max-page-size=16384`, no `useLegacyPackaging`/`jniLibs` configuration, no alignment check anywhere.
- **Handbook rule:** Pack 3 §3.3 — native `.so` LOAD segments must be 16 KB-aligned (NDK r28+ or the explicit linker flag), `jniLibs` uncompressed, verified with `llvm-readelf`. Play/API-35+ gate.
- **What is verified here:** the *native* Kotlin app is Kotlin-only — zero `.so`, zero JNI, zero `System.loadLibrary`/`external fun` under `native/` — so 16 KB is N/A for `vision-app` (checked-clean). The Flutter shell is the open question: its `.so` files live in the pub cache, not the repo, and there is no toolchain on this VM to build and inspect them. **No pass/fail is claimed.**
- **Relation to Dec 4:** C-M11 named "no 16 KB check" for the native release gate. This is the Flutter-side delta (native-lib alignment of the two plugin `.so`s), not separately itemized there.
- **PR plan:** one PR — pin the NDK version explicitly (do not rely on `flutter.ndkVersion` defaulting to r28+; verify against the NDK release notes per the handbook's own caveat), add the max-page-size flag path if the pinned NDK predates the default, and add a release-gate check step. Laptop verify (exact commands): build the release APK, `unzip -l` it, then for each `.so`: `<ndk>/toolchains/llvm/prebuilt/windows-x86_64/bin/llvm-readelf -l <lib>.so` and confirm every `LOAD` segment has `p_align` 16384; then `zipalign -c -P 16 <apk>`.

### K3-6 (MAJOR) — Test pyramid tools absent: zero `runTest`, no `kotlinx-coroutines-test`, no Turbine in any test dependency

- **Files:** `grep -rn "runTest|StandardTestDispatcher|Turbine|coroutines-test" native/` returns **0** test files. No `kotlinx-coroutines-test` or Turbine dependency in any of the four native `build.gradle.kts` files (`vision-app` test deps are junit `4.13.2` `:67`, robolectric `4.17` `:68`, compose ui-test-junit4 `:69` only). 35 unit-test files + 5 androidTest files exist under `native/`.
- **Handbook rule:** Pack 3 §3.6 — fast JVM unit tests with `runTest`, `StandardTestDispatcher`, and Turbine for ViewModels/Flow pipelines.
- **Visible symptom:** `native/vision-app/src/test/kotlin/com/visionengine/app/viewer/ViewerViewModelTest.kt:71` still uses `Thread.sleep(thumbDelayMs)` inside the fake pipeline — the Dec 4 audit already noted this single `Thread.sleep` (verified still present at `b2f3503`; listed as DUPLICATE below). Without `runTest`/`Turbine`, Flow/ViewModel tests cannot control virtual time or assert emissions deterministically; the sleep is the workaround.
- **Fix shape:** add `testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>")` and Turbine to `vision-app`/`vision-android` test deps, migrate `ViewerViewModelTest` (and any other sleep/poll-based tests — grep found only the one `Thread.sleep`) to `runTest` + `StandardTestDispatcher` + Turbine.
- **PR plan:** one PR — test deps + migrate the sleep-based test(s). Laptop verify: full host gate green; the migrated test asserts the same behavior with no `Thread.sleep`.

### K3-7 (MINOR, UNVERIFIED-HERE) — Flutter `targetSdk` and NDK version delegated to `flutter.*` defaults; the resolved values are unpinned and unverified

- **Files:** `app/android/app/build.gradle.kts:27` (`targetSdk = flutter.targetSdkVersion`), `:14` (`ndkVersion = flutter.ndkVersion`). The file pins `compileSdk = 37` explicitly (`:13`, comment: `permission_handler_android` requires 37+), but leaves the two values that determine Play-policy behavior and the 16 KB default to whatever the installed Flutter SDK resolves.
- **Handbook rule:** Pack 3 §3.1 — "Keep SDK targets explicit inside `app/build.gradle.kts`."
- **What is verified here:** nothing about the resolved values — no Flutter SDK on this VM. The native modules pin theirs explicitly (`targetSdk = 36`, `compileSdk = 37`, `minSdk = 26` — checked-clean, see below). If the Flutter SDK's default `targetSdkVersion` lags Play policy, the app silently ships an old target.
- **PR plan:** fold into the K3-2 catalog PR or K3-5 — resolve and pin the values explicitly (or document the resolved values in a comment with the Flutter version they were resolved against). Laptop verify: `flutter --version`, then `aapt dump badging <release-apk> | grep -E "targetSdkVersion|sdkVersion"` and confirm `targetSdkVersion` is 35/36-era and the NDK version is r28+.

### K3-8 (MINOR) — No Baseline Profile for the viewer cold start

- **Files:** no `baseline-prof.txt` anywhere in the repo (searched all of `app/` and `native/`, excluding build dirs).
- **Handbook rule:** Pack 3 §3.6 — generate `baseline-prof.txt` via Macrobenchmark so ART pre-compiles hot startup paths. (The handbook's "20–40% cold-start improvement" is an unsourced generic range — cited as guidance only, not a promised figure.)
- **Why MINOR not MAJOR:** cold start is a documented concern for the viewer (S5 device runbook exercises launch), but nothing ships to Play yet and there is no measured cold-start problem. This is a release-readiness gap, not a correctness bug.
- **PR plan:** one PR (or fold into K3-4) — add a Macrobenchmark module + `baseline-prof.txt` generation for the viewer launch path. Laptop verify: `./gradlew :macrobenchmark:generateBaselineProfile` (or equivalent) + cold-start timing before/after on the B160V.

### K3-9 (MINOR) — Handbook 4-point hardware smoke gate is 1 of 4 legs as a documented gate

- **Handbook rule:** Pack 3 §3.6 — before tagging a release on a real phone, verify (1) Cold Start, (2) Screen Rotation, (3) Airplane/Offline Mode, (4) Background Return.
- **What exists:** leg (3) is documented and executed — `blueprints/standalone-v1/S5-DEVICE-RUNBOOK.md:119-126` (Step 4, airplane-mode run) and `docs/parity-mp8.md:71-85` (airplane-mode smoke done on the B160V, app installs + opens). Dual-device ADB QA is documented (`adb -s 7040016025040287`, `logcat`, `pm clear` in `docs/device-validation-mp8.md`, `docs/parity-mp8.md`, S1/S5 runbooks).
- **What is missing:** no documented gate leg for (1) Cold Start (a timed cold launch after `adb shell pm clear` / reboot), (2) Screen Rotation (rotate through renamer + viewer, state survives), or (4) Background Return (background the app, return, state intact). Grep for those legs as QA steps across `docs/`, `blueprints/standalone-v1/`, `SESSION_HANDOFF.md` finds only passing mentions (S5's "rotation, codec" is a metadata field, not a rotation test; `SESSION_HANDOFF.md`'s "cold-start" is a doc-map heading).
- **PR plan:** docs-only PR — add the three missing legs to `S5-DEVICE-RUNBOOK.md` (or a release-gate checklist) with exact `adb` commands and pass criteria. Laptop/device verify: run all four legs on the B160V and paste results.

### K3-10 (MINOR) — Version stamping is undisciplined across the three buildable apps

- **Files:** `native/vision-app/build.gradle.kts:16-17` (`versionCode = 1`, `versionName = "0.1.0"`); `native/debug_overlay/build.gradle.kts:19-20` (`versionCode = 1`, `versionName = "1.0"`); Flutter via `app/pubspec.yaml:version: 1.0.0+1`. Three apps, three schemes; the native app has sat at `versionCode 1` / `0.1.0` through 13 merged PRs.
- **Why it matters:** with K3-1's shared `applicationId`, two apps at `versionCode 1` are indistinguishable by version as well as by package — and a release process (K3-4) has no version-bump step to gate on.
- **PR plan:** fold into K3-1 or K3-4 — one versioning rule (single source, bump-per-release) + bring the native app's version current. Laptop verify: `aapt dump badging` on both APKs shows distinct packages and versions.

## Duplicates of the Dec 4 audit (confirmed still present at `b2f3503`, not re-filed)

| Dec 4 ID | Status at `b2f3503` | Note |
|---|---|---|
| C-M11 (release gate entirely absent: R8 off, no shrinking, no 16 KB check) | **Still present, native half.** `native/vision-app/build.gradle.kts:22` `isMinifyEnabled = false`; no `proguard-rules.pro`; no 16 KB check for native (N/A — Kotlin-only, verified). | Deltas filed as new: K3-4 (Flutter debug signing), K3-5 (Flutter 16 KB), K3-10 (version stamping). |
| Docs M21 (`INTERNET` missing for 4A cloud erase) | **Still open, delta zero.** Main manifest `app/android/app/src/main/AndroidManifest.xml` still declares no `INTERNET`; `INTERNET` exists only in the `debug`/`profile` manifests (Flutter template default, "required for development"). Live code path still present: `app/lib/features/erase/erase_service.dart:41-47` (`HttpClient`, `request.close()`). | Needs the device check / ADR-012 decision recorded in the Dec 4 report; nothing new to add from this track. |
| Native MINOR (exported debug ContentProvider, no permission) | **Still present.** `native/debug_overlay/src/main/AndroidManifest.xml` — `ChecklistProvider`, `android:exported="true"`, no `android:permission`, no `android:grantUriPermissions`. | Debug-only app; same finding, same severity. Not re-filed. (The `androidTest` manifest's `TestDocsProvider` at `native/vision-android/src/androidTest/AndroidManifest.xml` is test-scope only and never ships — checked, not a finding.) |
| `Thread.sleep` in `ViewerViewModelTest.kt:71` | **Still present.** Verified by grep at `b2f3503`. | Now filed as the symptom of K3-6 (missing `runTest`/Turbine deps) rather than as a standalone minor. |
| F5 (CI runs pytest only) | **Related, not duplicate.** F5 was the Python-side gap (fixed by PRs #12/#13). K3-3 is the native/Flutter half. | — |

## Covered-by-open-PRs check (none in this track's scope)

Checked `gh pr diff --name-only` for open drafts #14 (Dart rename integrity), #15 (Dart slideshow/manip + `app/android` ExifOps/MainActivity), #16 (native rename safety + manifest regen), #17 (handbook PDFs under `docs/handbooks/`). None touches a build file, manifest, version catalog, `proguard-rules.pro`, CI workflow, test dependency, or `applicationId`. **Zero findings covered by an open PR.**

## Checked-clean (verified, no finding)

- **SDK targets, native:** `vision-app` compileSdk 37 / minSdk 26 / targetSdk 36 (`:10,:14,:15`) — compileSdk ≥ targetSdk, targetSdk 36 is current for Play policy (API 35/36 era), minSdk explicit. `debug_overlay` identical (37/26/36). `vision-android` (library) compileSdk 37 / minSdk 26, correctly omits `targetSdk`. `vision-core` is pure JVM — N/A.
- **`android:exported`:** every Activity with an intent-filter sets it explicitly (native MainActivity, debug_overlay MainActivity, Flutter MainActivity) — API 31+ install rule satisfied.
- **No foreground service, no notifications:** grep finds no `ForegroundService`, `foregroundServiceType`, `POST_NOTIFICATIONS`, or `NotificationChannel` anywhere — so no `foregroundServiceType` declaration or notification-permission flow is owed.
- **No `FileProvider` needed:** no `ACTION_SEND`/share path exists; the only file export is the manifest CSV via SAF `CreateDocument` (`RenamerScreen.kt`, `ActivityResultContracts.CreateDocument`). Sharing via `FileProvider` is not owed for a flow that does not exist.
- **SAF usage correct:** native renamer uses `ACTION_OPEN_DOCUMENT_TREE` (`SafPicker.kt:19`) — the folder-based pick the renamer needs; the handbook's Photo Picker/`ACTION_OPEN_DOCUMENT` alternatives are for single-file picks, not this flow.
- **Runtime permission flow, Flutter side:** `permission_handler` used at point-of-use — `probe_screen.dart:47` requests `photos`/`videos`; `storage_probe.dart:22-24` checks status first. Manifest declares granular `READ_MEDIA_IMAGES`/`READ_MEDIA_VIDEO` + legacy `READ_EXTERNAL_STORAGE` capped at `maxSdkVersion 32` — correct per handbook §3.2. Native needs no runtime permissions (SAF-only) — verified, none declared.
- **No `runBlocking`/`GlobalScope`** in production code under `native/` or `app/android`.
- **16 KB N/A for native:** zero `.so`, zero JNI, zero `System.loadLibrary`/`external fun` under `native/`.
- **No product flavors:** single edition; flavors are an option in the handbook, not a mandate.
- **Documented gradle gate:** S3/S4/S5 runbooks give module-qualified commands from `native/` (`./gradlew :vision-android:testDebugUnitTest`, `:vision-app:lintDebug`, …), matching the handbook's `./gradlew testDebugUnitTest` shape. (Dec 4 Docs M11's wrong-path commands are a docs-track item, not re-filed here.)
- **Gradle wrapper pinned:** `native/gradle/wrapper/gradle-wrapper.properties` — Gradle `9.3.1`, consistent with AGP `9.1.0`.

## PR-plan summary (for the parent / Glenn's call)

| Plan | Findings | Files | Laptop gate |
|---|---|---|---|
| 1. Distinct applicationId + version rule | K3-1, K3-10 | `vision-app/build.gradle.kts`, runbooks | Install both APKs; `pm list packages` shows both |
| 2. Version catalog | K3-2, K3-7 | `gradle/libs.versions.toml` (both Gradle roots), 7 build files | Full host gate + `flutter analyze`/`flutter test` |
| 3. Native/Flutter CI job | K3-3 | `.github/workflows/native-app.yml` (browser route — token lacks `workflow` scope) | Run green on the branch |
| 4. Release hardening | K3-4, K3-8 | Both apps' `build.gradle.kts`, `proguard-rules.pro`, signing via `key.properties`, Macrobenchmark module | Release APK/AAB build + install + 4-point gate on B160V |
| 5. 16 KB verification + NDK pin | K3-5 | `app/android/app/build.gradle.kts`, release-gate check | `llvm-readelf` LOAD `p_align` 16384 per `.so`; `zipalign -c -P 16` |
| 6. Test-pyramid deps | K3-6 | `vision-app`/`vision-android` test deps, `ViewerViewModelTest.kt` | Full host gate, zero `Thread.sleep` in tests |
| 7. Docs: 4-point smoke gate | K3-9 | `S5-DEVICE-RUNBOOK.md` / release checklist | All four legs run on the B160V, results pasted |
