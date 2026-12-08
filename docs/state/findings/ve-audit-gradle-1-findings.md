# Vision-Engine Gradle KTS / NDK / 16 KB audit — 2026-12-04

**Head:** main `8ffc585` ("docs(handbooks): add Kotlin Android master handbook set (#17)")
**Lens:** Android Gradle KTS, NDK & 16 KB Master Handbook notes,
`~/workspace/research_notes/android-gradle-kts-ndk-16kb-master-handbook-notes.md`
(1,142 lines, undated; era anchors AGP 8.7.3 / Kotlin 2.1.0 / Compose BOM
2025.01.00 / NDK r27/r28 / API 34–36). This set is a deep dive on the Kotlin
10-pack's Pack 3 (Gradle KTS, NDK, 16 KB & ADB QA) — the whole build-and-release
engineering layer. The Audio/Oboe/Whisper book has no fit here and was not
placed in this repo — not audited against.
**Method:** read-only. Worktree `~/workspace/ve-audit-gradle-1` (detached at
`8ffc585`). Nothing cloned, fetched, edited, committed, or pushed. Worktree
verified clean at the end (`git status --porcelain` empty). Every claim verified
by reading the file at head or by grep. No Dart/Flutter/Gradle toolchain exists
on this VM — verification is code-reading and grep only; the laptop Gradle gate
applies to any fix PR.
**Open drafts at audit time (verified live with `gh pr list` at the start of
the audit):** #14 (Flutter rename integrity), #15 (Flutter slideshow/manip
safety), #16 (native rename safety), #19 (FFmpeg 10-pack handbooks docs), #20
(Kotlin 10-pack docs), #21 (perf docs), #22 (MCP docs) — all still open DRAFTs;
the concurrently running reconciliation coordinator had merged none of them at
that check. A PR merging mid-audit would not affect this worktree (detached at
`8ffc585`).
**Note:** an unrelated `~/MEMORY.md` update landed mid-audit (LexiForge state,
from another agent); it does not touch this repo or this audit.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 2 MINOR new.** The build layer
is in better shape than the book assumes: the wrapper is pinned identically in
both projects, the native project already sets `FAIL_ON_PROJECT_REPOS`, all
dependencies are `implementation`, there is zero KAPT/KSP/buildSrc, zero
top-level `exec()` in any build file, zero `BuildConfig` references, and the
Kotlin-only native app has no NDK surface at all. The two new findings are both
build-speed/hygiene gaps with nameable costs, not correctness defects. The
book's unsourced ranges (3–5x build-time cut, 40–60% APK cut, 15s to <1s Config
Cache, KSP 2x faster, 40% APK shrink) are cited nowhere as facts about this repo.

## Baseline facts (grep evidence — read before the findings)

- **No version catalog:** `libs.versions.toml`: **0 hits** in the whole tree
  (K3-2 duplicate — see below).
- **Two separate Gradle projects, 7 build files:** `native/` (root +
  `vision-core` + `vision-android` + `vision-app` + `debug_overlay`) and
  `app/android/` (root + `app`). Two `settings.gradle.kts`, two
  `gradle.properties`, two wrappers — both pin **Gradle 9.3.1-all**
  (committed wrapper, same version — Pack 1 "always pin the wrapper" satisfied).
- **Plugin pins centralized in the two root build files** (all `apply false`):
  AGP `9.1.0` (native root `:2-3`, app settings `:20`), Kotlin `2.4.0`
  (native root `:4-5`, app settings `:21`), Flutter plugin-loader `1.0.0`
  (app settings `:19`). Library pins are triplicated across the 7 files
  (K3-2's enumeration re-verified: Compose BOM `2024.09.00` in vision-app
  `:55` + debug_overlay `:40`; `kotlinx-coroutines-core:1.7.3` in vision-app
  `:62`, vision-android `:30`, debug_overlay `:45`; `exifinterface:1.4.1` in
  vision-android `:28` + app `:65`; `junit:4.13.2` in 3 files;
  `robolectric:4.17` in vision-app `:68` + vision-android `:32`).
- **Zero native code:** `*.cpp` / `*.c` / `*.h` / `CMakeLists.txt`: **0 files**
  under `native/` + `app/` (Packs 5/6 N/A for the repo's own code).
- **Zero `externalNativeBuild`, zero `ndkVersion` in `native/`** (the only
  `ndkVersion` in the tree is `flutter.ndkVersion` at
  `app/android/app/build.gradle.kts:14` — K3-5/K3-7, duplicates).
- **Zero `useLegacyPackaging`, zero `pickFirsts`, zero `jniLibs`, zero `.so`
  files** in the tree (prebuilt libs live in the pub cache, not the repo).
- **Zero `isShrinkResources`, zero `proguard`, zero `@Keep`,
  zero `getDefaultProguardFile`** in `native/` + `app/android/` (K2/C-M11).
- **Zero `signingConfigs` / release keystore** (the only signing line is
  `signingConfig = signingConfigs.getByName("debug")` at
  `app/android/app/build.gradle.kts:45` — K3-4 duplicate).
- **Zero `productFlavors` / `flavorDimensions`** (Pack 2 N/A, forward pattern).
- **Zero `api(`, zero `kapt` / `KAPT`, zero `ksp`, zero `buildSrc`** (the only
  `includeBuild` is the Flutter plugin loader at
  `app/android/settings.gradle.kts:11`).
- **Zero top-level `exec(` / `ProcessBuilder` / `rev-parse` /
  `currentTimeMillis` / `BUILD_TIME` / `buildConfigField`** in any `.kts`
  (Config Cache purity + Debug-timestamp rule both sound).
- **Zero `tasks.create`** (the one custom task is `tasks.register<Delete>
  ("clean")` — lazy, Pack 1 rule satisfied).
- **Zero `BuildConfig` references** in `native/` + `app/` (`.kt` / `.dart` /
  `.kts`) — decoder row 5 N/A (see below).
- **Cache flags:** `configuration-cache` / `org.gradle.caching` /
  `org.gradle.parallel`: **0 hits** in both `gradle.properties` files
  (GR-1 below).
- **`.gitignore` keystore guard exists** in all three files (`*.keystore`,
  `*.jks`; `app/android/.gitignore` also `**/*.keystore`, `**/*.jks`) — but
  `*.p12` is missing from all three (one-line note, see Spec notes).
- **CI is python-only:** `.github/workflows/` contains exactly one workflow,
  `python-app.yml` (flake8 + pytest + reference-gate check). No `paths:`
  filter, no `concurrency` block, `actions/checkout@v4` +
  `actions/setup-python@v5` tag-pinned, no `--junitxml`, no `if: failure()`
  upload step, `permissions: contents: read`, no `continue-on-error` /
  `|| true`, Python 3.14 pinned but `pip install flake8 pytest` unpinned
  (all K3-3 / QAD-3 / G3-2 / F5-remainder duplicates — see below).
- **Version stamping (K3-10 duplicate):** native `versionCode 1` /
  `versionName "0.1.0"` (`vision-app/build.gradle.kts:16-17`), debug_overlay
  `versionCode 1` / `versionName "1.0"`, Flutter `pubspec.yaml: version:
  1.0.0+1`. Three apps, three schemes.

---

## New findings (severity-ordered)

### GR-1 — MINOR — No Configuration Cache, Build Cache, or parallel execution in either `gradle.properties` (Pack 8)

**Files:** `native/gradle.properties` (2 lines total: `android.useAndroidX=true`,
`kotlin.code.style=official`) and `app/android/gradle.properties` (Flutter
template: `org.gradle.jvmargs=-Xmx8G ...`, `android.useAndroidX=true`,
`android.newDsl=false`, `android.builtInKotlin=false`). Zero hits for
`org.gradle.configuration-cache`, `org.gradle.caching`, or
`org.gradle.parallel` in either file.
**Rule (Pack 8 §8.2–8.3):** enable `org.gradle.configuration-cache=true`
(+ `problems=warn` while migrating), `org.gradle.caching=true`, and
`org.gradle.parallel=true`. Configuration Cache skips the Configure phase on
repeat runs; Build Cache reuses compiled outputs across branches; parallel
runs independent modules concurrently.
**Concrete cost (named, not assumed):** every `./gradlew` invocation re-runs
the Configure phase for all 4 native modules (plus the Flutter project's
subprojects) on every sync and every build, and every branch switch recompiles
everything from scratch instead of reusing cached outputs. The repo's own
history shows the scale: PR #10's host gate ran 103 Gradle tasks in a single
gate invocation — all of it re-configured and re-compiled from cold every time.
**Why MINOR, not a spec note:** the cost is real and measurable on the laptop
(`--profile` will show the Configure-phase time directly), but the payoff is
small at this module count (4 native modules; no KAPT/KSP to cache around) —
this is a minutes-per-week saving, not a build blocker. The Debug-timestamp
half of Pack 8 is SOUND (zero `BUILD_TIME` / `currentTimeMillis` / `rev-parse`
in any `.kts`, zero `buildConfigField` — nothing busts the cache once it is
enabled).
**Fix shape:** add the four lines to both `gradle.properties` files:
`org.gradle.parallel=true`, `org.gradle.caching=true`,
`org.gradle.configuration-cache=true`,
`org.gradle.configuration-cache.problems=warn`. Consider adding
`org.gradle.jvmargs=-Xmx4g` to `native/gradle.properties` (it has no jvmargs
at all today — Gradle's default heap — while the book's template sets `-Xmx4g`;
the app project's `-Xmx8G` is the Flutter template value for a 16 GB laptop
and stays as-is). Do NOT copy the book's `-Xmx` values blindly: the §8.2
template says `-Xmx4g` and the §8.3 table says `-Xmx3g` on 7 GB GitHub
runners — the table is right for CI, the template is right for the Latitude
(16 GB); verify with `./gradlew --profile` on the laptop before settling the
native value. The one pattern to re-check when enabling the cache is the
`afterEvaluate` block in `app/android/build.gradle.kts` (the documented ADR-011
workaround forcing Java 17 onto Flutter plugins) — it configures task
properties at configuration time and should be compatible, but run the gate
with `problems=warn` and read the report before promoting to `fail`.
**PR plan:** one PR, "build speed: enable Configuration Cache + Build Cache +
parallel" — `native/gradle.properties` + `app/android/gradle.properties`;
laptop verification `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug --profile` from `native/` (paste the Configure-phase time before/after) + `flutter analyze` / `flutter test` in `app/`.

### GR-2 — MINOR — Flutter project has no `FAIL_ON_PROJECT_REPOS`; repositories declared in `allprojects`, so a plugin can add a shadow repo (Pack 1)

**Files:** `app/android/build.gradle.kts` (`allprojects { repositories {
google(); mavenCentral(); maven { url =
uri("https://maven-central.storage-download.googleapis.com/maven2/") } } }`)
and `app/android/settings.gradle.kts` (no `dependencyResolutionManagement`
block at all). Contrast the native project: `native/settings.gradle.kts`
sets `repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)` with
`google()` + `mavenCentral()` only — the book's rule, already followed.
**Rule (Pack 1 §1.2):** declare repositories exclusively in
`settings.gradle.kts` with `FAIL_ON_PROJECT_REPOS` — it "prevents shadow
repos: declaring repositories exclusively in `settings.gradle.kts` stops
modules from sneaking in insecure or slow Maven URLs."
**Concrete cost (named):** there is no enforcement on the Flutter side. Any
Flutter plugin (`tflite_flutter`, `ffmpeg_kit_flutter_new`,
`permission_handler`, or a future addition) can declare its own repository in
its `build.gradle`, and Gradle will silently resolve dependencies from it —
the build has no mechanism to reject a repository that is not one of the
three documented ones. The Google Maven mirror itself is NOT the problem: it
is a legitimate Google-operated mirror, documented with a comment citing the
2026-11-27 verification (the `ffmpeg-kit-https:6.0-2` POM 404 on
repo.maven.apache.org — that stale comment is FFM-4, already filed, not
re-filed here). The gap is the missing enforcement around it.
**Why MINOR, not MAJOR:** no plugin in the tree today is known to declare a
shadow repo (the pub cache is not on this VM, so the plugin POMs could not be
checked — the gap is the absence of the guard, not a live shadow repo). The
fix is also Flutter-template-shaped: the `allprojects` block is the legacy
Flutter template, and moving repository declarations into settings needs the
laptop to prove `flutter build apk` still works.
**Fix shape:** in `app/android/settings.gradle.kts`, add a
`dependencyResolutionManagement` block with
`repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)` and the same
three repositories (`google()`, `mavenCentral()`, the Google mirror with its
existing comment preserved), and delete the `allprojects { repositories { ...
} }` block from `app/android/build.gradle.kts`. Keep the mirror — move it,
do not drop it.
**PR plan:** one PR, "Flutter project: FAIL_ON_PROJECT_REPOS + move repos to
settings" — `app/android/settings.gradle.kts` +
`app/android/build.gradle.kts`; laptop verification `flutter build apk --debug`
on the B160V (or at minimum `flutter analyze` + a debug APK build) to prove
no plugin relied on declaring its own repository.

---

## Duplicates re-verified still present (not re-counted)

| ID | Finding (one line) | Status at `8ffc585` |
|---|---|---|
| K3-2 | No version catalog; versions scattered and triplicated across 7 build files | Still true: `libs.versions.toml` 0 hits; triplication re-verified line by line (see Baseline facts). The catalog adoption is decision D1 — touches every module's build file. GR-1/GR-2 are separable from it (cache flags and repo enforcement, not version centralization). |
| K3-3 | No Gradle, Flutter, or Dart job in CI; CI is python-only | Still true: `.github/workflows/` contains exactly `python-app.yml`. The `gradle/actions/setup-gradle@v4` action (Pack 9 §9.2) is the concrete mechanism for K3-3's plan #8 — record as a spec note (SHA-pin it per Glenn's rule), not a new finding. |
| K3-4 | Flutter release signed with the debug keystore; no minification or shrink anywhere | Still true: `app/android/app/build.gradle.kts:45` `signingConfig = signingConfigs.getByName("debug")` with the TODO comment; native `isMinifyEnabled = false` (`vision-app/build.gradle.kts:22`) is the C-M11 duplicate half. `isShrinkResources` absence is part of this same release-hardening plan (meaningless while minify is off; K3-4's PR plan already includes `shrinkResources = true`) — not filed separately. `apksigner verify` in CI is part of K3-4's release-posture decision, not a new finding. |
| K3-5 | 16 KB ELF alignment UNVERIFIED-HERE for the Flutter shell's `.so` libs; no NDK pin, no flag, no check | Still unproven: `ndkVersion = flutter.ndkVersion` (unpinned, Flutter-managed), zero `-Wl,-z,max-page-size=16384`, zero `useLegacyPackaging`/`jniLibs` configuration, zero alignment check. The prebuilt-AAR warning (Pack 6 §6.2) is this finding. The linker flag and `ANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON` are N/A for Vision-Engine's own code (no CMakeLists). |
| K3-7 | Flutter `targetSdk` and NDK version delegated to `flutter.*` defaults; resolved values unpinned and unverified | Still true (`targetSdk = flutter.targetSdkVersion` at `:27`, `ndkVersion = flutter.ndkVersion` at `:14`). Not re-filed. Laptop verify per K3-7's plan: `flutter --version`, then `aapt dump badging <release-apk> \| grep -E "targetSdkVersion\|sdkVersion"`. |
| K3-10 | Version stamping undisciplined across the three buildable apps | Still true: native `1` / `0.1.0`, debug_overlay `1` / `1.0`, Flutter `1.0.0+1`. The native-vs-Flutter versionName skew (0.1.0 vs 1.0.0) is this finding, not a new one. |
| K2 / C-M11 | CI never builds a minified release; no R8/shrink/16 KB zipalign in the native release gate | Still true: `isMinifyEnabled = false`, zero `isShrinkResources`, zero proguard/`@Keep`, zero `mapping.txt` archive. The `mapping.txt` CI archive step is NOT separable from K2 — there is no release build in CI to archive from; it belongs to the same PR that adds `assembleRelease` (K3-3's plan #8 / K2's plan #9). `proguard-android-optimize.txt` vs default is N/A until minify is enabled. `debugSymbolLevel` is N/A (no native code). |
| QAD-3 | CI gate has no failure artifacts and pins actions by tag, not SHA; no `concurrency` block | Still true: `actions/checkout@v4` + `actions/setup-python@v5` tag-pinned, bare `pytest -q tests/` with no `--junitxml`, no `if: failure()` upload step, no `concurrency` block. (Verified sound, not wrong: no `continue-on-error` / `\|\| true`, `permissions: contents: read` set.) |
| G3-2 | No `paths:` filters — docs-only pushes run full builds | Still absent (the workflow has no `paths:` / `paths-ignore:`), but its filed cost never materialized: there is no Android build in CI to run on docs pushes, and the Python gate is ~10 s. The `paths:` filter belongs to K3-3's plan #8 (add it when the Android CI lands), not to a new finding. |
| F5 remainder | flake8/pytest unpinned in CI (`pip install flake8 pytest`, no versions) | Still true (Python 3.14 is pinned; flake8/pytest float). Already filed as the F5 leftover; not re-filed. |
| FFM-4 | Stale dependency comment misstates which native FFmpegKit binary is pinned | Still present verbatim at `app/android/build.gradle.kts:5-9` (`ffmpeg-kit-https:6.0-2`). The comment lives in the `allprojects` block GR-2 moves — the move must preserve the comment (and FFM-4's correction) verbatim. |

## Verified sound / N/A (with evidence — do not re-litigate)

- **Wrapper pinned identically in both projects** — Gradle `9.3.1-all` in
  `native/gradle/wrapper/gradle-wrapper.properties` and
  `app/android/gradle/wrapper/gradle-wrapper.properties` (Pack 1 "always pin
  the wrapper" satisfied; the repo's pins are NEWER than the book's example
  pins — centralize, don't downgrade, per K3-2's rule).
- **Native project already sets `FAIL_ON_PROJECT_REPOS`** —
  `native/settings.gradle.kts` (google + mavenCentral only). GR-2 is the
  Flutter-project half only.
- **Config Cache purity: sound.** Zero top-level `exec(` / `ProcessBuilder` /
  `rev-parse` in any `.kts` (decoder row 7's trigger absent). The one
  file-reading block — `app/android/settings.gradle.kts` reading
  `local.properties` for `flutter.sdk` in a `run {}` block during settings
  evaluation — is the Flutter template's SDK resolution, required by the
  plugin loader, not Glenn's build logic; not a finding. `local.properties`
  itself is gitignored (both `.gitignore` files) and absent from the tree.
- **Debug-timestamp rule: sound.** Zero `BUILD_TIME` / `currentTimeMillis` /
  `rev-parse` / `buildConfigField` in any `.kts`. Nothing busts the cache
  once GR-1 enables it.
- **Lazy tasks only.** Zero `tasks.create`; the one custom task is
  `tasks.register<Delete>("clean")`.
- **`implementation`-by-default holds everywhere.** Zero `api(` in any build
  file; all dependencies (including `project(":vision-android")` and
  `project(":vision-core")`) are `implementation`. No module exposes another
  module's types in a public signature that would need `api`.
- **No annotation processing at all.** Zero `kapt` / `KAPT` / `ksp` / `buildSrc`
  — no Room/Hilt in Vision-Engine, so the KSP migration (decoder row 14) has
  no target. `build-logic` / convention plugins are absent; the payoff lands
  when the app splits further (the book's own caveat) — spec note, not a
  finding.
- **Decoder row 5 (`BuildConfig` unresolved): N/A, sound.** Zero
  `BuildConfig` references in `native/` + `app/` (`.kt` / `.dart` / `.kts`),
  and `buildFeatures { buildConfig = true }` is absent everywhere — correctly
  so, since nothing uses it. If `BuildConfig` is ever referenced, the flag
  must be added first.
- **Decoder row 3 (`INSTALL_FAILED_CONFLICTING_PROVIDER`): N/A for the
  shipped app.** Zero `productFlavors` / `flavorDimensions`; the shipped app
  has no `FileProvider` at all (export is SAF `CreateDocument`). The
  debug_overlay provider already uses the book's rule
  (`android:authorities="${applicationId}.checklist"`,
  `native/debug_overlay/src/main/AndroidManifest.xml:16`). The one hardcoded
  authority — `com.visionengine.test.docs` in
  `native/vision-android/src/androidTest/AndroidManifest.xml:7`
  (`TestDocsProvider`) — is test-only, a single instance in the repo, with no
  second variant to collide with. The `${applicationId}.fileprovider` rule
  applies the day a second variant exists — forward guidance, not a finding.
  No free/pro flavor split is proposed (no product decision exists).
- **Decoder row 13 (huge 120 MB APK): sound.** The Flutter shell filters
  `arm64-v8a` + `x86_64` only (`app/android/app/build.gradle.kts:37`, comment
  cites the ~30% bloat saving); PR #10's host gate produced a 9.7 MB APK.
  There is no `splits {}` block (only a template comment about split APKs).
- **Decoder row 2 (`dlopen failed` / compressed `.so`): sound by default.**
  `useLegacyPackaging` is unset, and AGP 8+ defaults it to `false` (uncompressed
  `.so`, direct mmap). The 16 KB half of the row is K3-5, already filed.
- **Decoder row 6 (duplicate `libc++_shared.so`): considered-and-rejected.**
  No `pickFirsts` rule exists, and both `tflite_flutter: 0.12.1` and
  `ffmpeg_kit_flutter_new: ^5.0.0` (`app/pubspec.yaml:49-50`) ship native
  `.so` libs — but the Flutter shell builds on the laptop (PR #10's host gate
  produced a 9.7 MB APK; Flutter device builds are in the S5 evidence), so no
  live duplicate-`.so` conflict is demonstrable from this VM. The AARs live
  in the pub cache, not the repo; if a conflict ever surfaces at build time,
  the fix is `packaging { jniLibs { pickFirsts += "**/libc++_shared.so" } }`.
  Not filed.
- **Decoder row 8 (60+ second sync): N/A.** No `buildSrc`, no KAPT.
- **Decoder row 9 (C: drive full): Windows-dev guidance, not a repo finding.**
  Drive isolation and Defender exclusions are for Glenn's Latitude, not the
  repo. (Recorded here so the next reader does not file them.)
- **Decoder row 10 (V1-only signing / align-after-sign): part of K3-4.**
  The Flutter release is debug-signed; the ordering rule (`zipalign` before
  `apksigner`) is Gradle-handled. Not double-filed.
- **Decoder row 11 (`mmap()` EINVAL on hardcoded 4096): N/A.** Zero native
  C/C++ code in this repo.
- **Decoder row 12 (unreadable crash log): same as item 3c.** `mapping.txt`
  archiving belongs to K2's release PR, not a separate finding.
- **Decoder row 15 (keystore leaked): same as item 6c.** The `.gitignore`
  guard exists (see below); no keystore exists to leak.
- **Pack 7 signing: sound-as-absent.** Zero signing config, zero release
  keystore anywhere (the book's own §12 table confirms this for Vision-Engine
  too). The signing decision (Azure Trusted Signing vs SignPath vs unsigned —
  Windows book D1) is Glenn's, not a finding. `bundletool
  --connected-device` is a local QA step, not CI — spec note for the device
  gate (see below).
- **Pack 9 §11.1 `strtonum` script bug: no target in this repo.** The Pack 6
  CI gate script does NOT exist here, so there is no bug to file. Recorded as
  a WARNING for any future 16 KB gate script (see Spec notes) — do not copy
  Pack 6's script verbatim.
- **Pack 8 `-Xmx` tension: book-internal.** §8.2 template `-Xmx4g` vs §8.3
  table `-Xmx3g` on 7 GB GitHub runners — the table is right for CI, the
  template is right for the Latitude (16 GB). The app project's `-Xmx8G` is
  the Flutter template value. No finding.
- **Pack 9 lint leg: book-internal.** §9.2 runs `lintProDebug`, §9.3 says
  `lintProRelease` — release lint is the gate that matters. Guidance, not a
  finding.

## Spec notes (not findings — Glenn's call if ever specced)

- **`gradle/actions/setup-gradle@v4` is the mechanism for K3-3's plan #8.**
  The book's workflow is tag-pinned (`actions/checkout@v4`,
  `actions/setup-java@v4`, `gradle/actions/setup-gradle@v4`,
  `r0adkll/upload-google-play@v1` — §11.3); re-pin every action to full
  40-char SHAs per Glenn's rule before copying, add the `paths:` filter
  (G3-2) and the `concurrency: cancel-in-progress` block (QAD-3 / Recovery
  cancel-cascade lesson), and resolve the SHAs live at apply time.
  `r0adkll/upload-google-play@v1` additionally needs a trust review (a
  third-party action receiving the signed AAB and Play service-account
  credentials). Workflow-file changes are token-blocked for this VM
  (draft-from-here, Glenn applies it).
- **16 KB gate script — fixed form (do NOT copy Pack 6's script verbatim).**
  The book's script is broken on `ubuntu-latest`: `strtonum()` is a gawk
  extension and `/usr/bin/awk` is mawk, so the `awk` invocation errors out
  under `set -euo pipefail` (or, worse, the `BAD` capture swallows the error
  and the gate passes vacuously). Fixed form, one of: call `gawk` explicitly
  (`sudo apt-get install -y gawk` first), or avoid `strtonum` entirely —
  compare the hex string directly (`grep -q "0x1000"` on the LOAD lines fails
  the gate; `0x4000` or higher passes), or parse with `llvm-readelf` +
  `python3`. Also extend the glob: the book's script only checks
  `lib/arm64-v8a/*.so` and misses `x86_64`/`armeabi-v7a` and any `.so` outside
  `lib/` — run `readelf` over every `.so` in the unzipped APK (§11.6).
- **`bundletool --connected-device` is a device-gate step, not CI.** It needs
  a physical device (Moto G / BLU B160V); record it in the release-gate
  runbook when the signing decision lands, alongside the `apksigner verify
  --verbose --print-certs` step.
- **`build-logic` / convention plugins: spec note, not a finding.** The
  payoff lands when the app splits further (the book's own caveat); with 4
  native modules and plugin pins already centralized in the two root build
  files, there is nothing to extract yet. Revisit if a fifth module lands.
- **`.gitignore` hygiene (one line):** `*.p12` is missing from all three
  `.gitignore` files (the book's §7.3 guard is `*.jks`, `*.keystore`,
  `*.p12`). No keystore exists today and the signing decision is unmade, so
  this is a one-line note, not a finding — add `*.p12` to the three files
  when the signing decision lands (or now, zero risk either way).
- **K3-7's laptop verification stands:** `flutter --version`, then `aapt dump
  badging <release-apk> | grep -E "targetSdkVersion|sdkVersion"` to record
  the resolved `flutter.targetSdkVersion` / `flutter.ndkVersion` against the
  installed Flutter SDK. The Play target-SDK deadline (API 36 required since
  31 Aug 2026; Play blocks API 35+ updates from 1 Feb 2027) is the audit's
  finding, not the book's — the book never names either date (§11.8).

## Suggested PR split (build order)

1. **GR-1 — build speed: Configuration Cache + Build Cache + parallel**
   (`native/gradle.properties` + `app/android/gradle.properties`). First —
   zero behavior change, laptop-verifiable in one gate run, and it speeds up
   every subsequent PR's verification.
2. **GR-2 — Flutter project: `FAIL_ON_PROJECT_REPOS` + move repos to
   settings** (`app/android/settings.gradle.kts` +
   `app/android/build.gradle.kts`, preserving the Google-mirror comment and
   FFM-4's correction verbatim). Second — needs a laptop `flutter build apk`
   to prove no plugin relied on declaring its own repository; pairs naturally
   with the K3-2 catalog PR (D1) if Glenn calls that decision, but is
   separable from it.

None of the two is covered by open PRs #14, #15, #16, #19, #20, #21, or #22
(verified against their live states at audit time — all seven are docs or
rename/slideshow code, none touches `gradle.properties` or repository
declarations).
