# Android Gradle KTS, NDK & 16 KB — Cheat-Sheet Notes (all 10 packs)

**Source:** `~/workspace/user/files/android_gradle_kts_ndk_16kb_complete_masterbook_13_4qnk.pdf`
(21 pages, A4; PDF metadata: Producer pypdf only — no Title, Author, CreationDate, or
ModDate). **This is a NEW set (the 25th), not a rewrite of anything.** It is a deep
dive on the Kotlin 10-pack's Pack 3 (Gradle KTS, NDK, 16 KB & ADB QA) — the whole
build-and-release engineering layer, expanded from ~2 pages to a full 10-pack.
**Absorbed:** 2026-12-04 (evening).
**Date/version:** **none printed** anywhere in the set. Era anchors from content only:
AGP `8.7.3`, Kotlin `2.1.0`, Compose BOM `2025.01.00`, NDK `r27`/`r28`, build-tools
`35.0.0`, Android API `34–36`, Play target `35/36`. Content is current to roughly the
Android 15 / API 35 era; the APIs it teaches are not thereby wrong, but the version
pins are illustrative, not current recommendations.
**How to use:** handbook content first, then a `→ Glenn` line where it touches his
actual code. "Call it by name" = the exact term/call to use in code and in prompts to
coding agents.
**Layout note:** Pack 10 is printed first (pp. 1–3), then Packs 1–9 at 2 pp each.
Extraction scrambles multi-column tables throughout (worst: Pack 10 pp. 1–2 decoder
and gallery, Pack 1 §3 table, Pack 5 §2 CMake block line-wrapped mid-flag, Pack 9 §2
workflow line-wrapped mid-command). Where extraction was unrecoverable, code was
reconstructed from standard Gradle/NDK recipes and flagged below. Numbers and code
were cross-checked across the 10-pack where they appear twice (Pack 10 repeats most
of them).

---

## What this set is — and what it is not

The Kotlin 10-pack's Pack 3 covered this whole layer in one pack: version catalogs,
SDK targets, NDK/JNI + 16 KB alignment, R8, ADB/dual-device QA. This set is that
pack blown out to ten: KTS + catalogs (Pack 1), flavors (Pack 2), BOMs/KSP/convention
plugins (Pack 3), R8 (Pack 4), NDK/CMake/ABIs (Pack 5), Play 16 KB compliance
(Pack 6), signing/bundletool (Pack 7), build speed/cache isolation (Pack 8), Android
CI/CD (Pack 9), gallery/decoder (Pack 10).

It is **build engineering, not app engineering**: no Compose, no Room, no lifecycle,
no FGS. Its example app is a fictional "HuntingDog" (free/pro dual-edition dog app)
— the names in the code are placeholders, but the book is visibly tuned to Glenn's
hardware: Pack 9 names "your physical Moto G (2025, Android 16) + BLU B160V" for ADB
smoke tests, and Pack 5's CMake example is `tcs_audio_jni` (a TCS audio JNI library).

**The two things that matter most here:** Pack 6 is the first complete 16 KB
compliance treatment in any set (linker flag + `zipalign -P 16` + a copy-ready CI
gate script — with one real bug in the script, see §11.1), and Pack 9 is the first
complete Android CI workflow in any set (PR verification + tag-triggered release +
16 KB gate + Play Internal track — with three gaps vs Glenn's recorded rules, see
§11.3–11.5).

---

## Pack map

| Pack | Title | What's inside |
|---|---|---|
| 1 | Gradle KTS & Version Catalogs | 3-phase lifecycle, settings.gradle.kts, libs.versions.toml, lazy tasks, Provider API |
| 2 | Build Types & Product Flavors | Dual-edition free/pro flavors, applicationIdSuffix, FileProvider safety, flavor source sets |
| 3 | BOMs, KSP & Convention Plugins | implementation vs api, KSP replacing KAPT, build-logic, dependencyInsight |
| 4 | R8 Shrinking & ProGuard Rules | proguard-android-optimize, isShrinkResources, JNI @Keep, retrace, mapping.txt |
| 5 | Android NDK, CMake & ABIs | externalNativeBuild, arm64-v8a, c++_shared vs static, Prefab, jniLibs, useLegacyPackaging |
| 6 | Play Store 16 KB Compliance | NDK r27+/r28, -Wl,-z,max-page-size=16384, zipalign -P 16, readelf CI gate, sysconf page size |
| 7 | APK/AAB Signing & Bundletool | Upload Keys, V2/V3 apksigner verify, bundletool local split install, PKCS12 keystores |
| 8 | Build Speed & Cache Isolation | Config Cache, Build Cache, D: drive GRADLE_USER_HOME, --profile, Defender exclusions |
| 9 | Android CI/CD & Release Gates | GitHub Actions setup-gradle@v4, dual-flavor tests, 16 KB gate, Play Internal track |
| 10 | Master Index & Visual Gallery | 4 blueprints, 15-row bug decoder, 3 Muse prompts, Top 10 Golden Rules |

---

## Pack 1 — Gradle KTS & Version Catalogs

### 1.1 The three Gradle build phases

Every `./gradlew` command runs three distinct phases. Most slow builds happen because
developers accidentally run heavy work (git commands, file I/O) during Configuration
instead of Execution.

1. **Init** — `settings.gradle.kts`: discover modules.
2. **Configure** — `build.gradle.kts`: build the task DAG.
3. **Cache Check** — Config + inputs: skip up-to-date tasks.
4. **Execute** — task actions: compile & pack.

Configuration Cache skips the Configure phase on repeat runs unless scripts break
purity (see §1.3).

### 1.2 Modern settings.gradle.kts + gradle/libs.versions.toml

```kotlin
// settings.gradle.kts
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "HuntingDog"
include(":app", ":core:data", ":core:domain")
```

```toml
# gradle/libs.versions.toml
[versions]
agp = "8.7.3"; kotlin = "2.1.0"; composeBom = "2025.01.00"
[libraries]
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref =
"composeBom" }
[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
```

- **`FAIL_ON_PROJECT_REPOS`** prevents shadow repos: declaring repositories exclusively
  in `settings.gradle.kts` stops modules from sneaking in insecure or slow Maven URLs.
- **Always pin the Gradle Wrapper (`./gradlew`).** Never rely on a globally installed
  Gradle binary. Commit `gradlew`, `gradlew.bat`, and
  `gradle/wrapper/gradle-wrapper.properties` so local dev and GitHub Actions run the
  exact same version.

### 1.3 Core Gradle KTS files & modernization reference

| File / Construct | Role | Best practice |
|---|---|---|
| `settings.gradle.kts` | Project name, modules & repos | Keep lightweight; never put heavy logic or Android deps here |
| `libs.versions.toml` | Single source of truth for versions/plugins | Eliminates version drift across multi-module repos |
| `plugins { alias(...) }` | Type-safe plugin application from catalog | Use `apply false` in root `build.gradle.kts` |
| `tasks.register(...)` | Lazy task creation (only configures if run) | Never use eager `tasks.create(...)` — slows every sync |
| `gradle.properties` | JVM args, caching & AndroidX flags | Set `android.useAndroidX=true` & `android.nonTransitiveRClass=true` |
| `Provider<T>` API | Lazy value evaluation for tasks/paths | Required for Gradle Configuration Cache compatibility |

```kotlin
// Root build.gradle.kts (declare plugins once, apply in submodules)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}

// app/build.gradle.kts
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}
```

**Never run `ProcessBuilder` / `exec()` directly inside `build.gradle.kts`.** Calling
`Runtime.getRuntime().exec("git rev-parse")` at the top level executes on every IDE
sync and breaks Gradle Configuration Cache. Wrap external commands in a lazy
`ValueSource` or `providers.exec { ... }`.

Caveats: AGP `8.7.3` / Kotlin `2.1.0` / Compose BOM `2025.01.00` are undated example
pins — verify against current releases before copying. "Configuration Cache cuts repeat
build startup from 15s to <1s" is an unsourced range (same Gemini-cheat-sheet pattern
as the other sets). `android.nonTransitiveRClass=true` is the AGP 8+ default — setting
it explicitly is redundant but harmless.

→ **Glenn — all four Android repos, LexiForge first.** **No repo has
`libs.versions.toml`** (verified 2026-12-04: LexiForge, IndiOSINT, Pathfinder, Vision,
Tagger — all absent; IndiOSINT's only catalog is inside the vendored llama.cpp
example). Adopting the catalog is the single highest-leverage Pack 1 action, and it is
a decision, not a drive-by: it touches every module's `build.gradle.kts`. LexiForge
and IndiOSINT both still hardcode versions in their build files. IndiOSINT is Groovy,
not KTS (see §10.3) — the catalog works under Groovy too, but the KTS snippets here
do not copy verbatim into its `build.gradle`.

---

## Pack 2 — Build Types & Product Flavors (free vs pro)

### 2.1 How build types × product flavors form build variants

Android multiplies every Product Flavor (e.g. `free`, `pro`) by every Build Type
(`debug`, `release`) to produce Build Variants (`freeDebug`, `proRelease`). Each
variant merges `src/main` + `src/<flavor>/` + `src/<buildType>/` automatically.

### 2.2 Dual-edition free + pro flavor configuration (app/build.gradle.kts)

```kotlin
android {
    buildFeatures { buildConfig = true }
    flavorDimensions += "edition"
    productFlavors {
        create("free") {
            dimension = "edition"
            applicationIdSuffix = ".free"
            versionNameSuffix = "-free"
            buildConfigField("boolean", "IS_PRO", "false")
            resValue("string", "app_name", "Hunting Dog")
        }
        create("pro") {
            dimension = "edition"
            buildConfigField("boolean", "IS_PRO", "true")
            resValue("string", "app_name", "Hunting Dog Pro")
        }
    }
}
```

- **Install free & pro side-by-side on one phone:** `applicationIdSuffix = ".free"`
  (and `.debug` on the debug buildType) gives each variant a distinct Android package
  ID, so `freeDebug` and `proRelease` can be tested simultaneously on the Moto G 2025.
- **Use flavor source sets over spaghetti `if (IS_PRO)`.** Put a shared interface in
  `src/main/kotlin` and distinct implementations in `src/free/kotlin` vs
  `src/pro/kotlin`. Pro-only SDKs or assets never even compile into the Free APK.

### 2.3 Build variant, source set & manifest placeholder reference

| Mechanism | Where defined | Best practice |
|---|---|---|
| `flavorDimensions` | `android { ... }` | Every flavor must declare a dimension; keep to 1–2 dims max |
| `applicationIdSuffix` | BuildType or Flavor | Appends `.debug` or `.free` while keeping Kotlin namespace fixed |
| `buildConfigField` | DefaultConfig / Flavor | Requires `buildFeatures { buildConfig = true }` in AGP 8+ |
| `resValue` | Flavor / BuildType | Generates XML resources (e.g. `@string/app_name`) without duplicating `strings.xml` |
| `manifestPlaceholders` | Flavor / BuildType | Injects `${appAuthScheme}` or FileProvider authority into `AndroidManifest.xml` |
| `src/<flavor>/assets` | Directory tree | Ships heavy pro-only offline tiles or models exclusively in `pro` |
| `variantFilter` | `androidComponents` | Disables unused combos (e.g. `stagingDebug`) to speed up IDE sync |

### 2.4 Dynamic FileProvider authority (fixes side-by-side install collisions)

```xml
<!-- AndroidManifest.xml: NEVER hardcode android:authorities! -->
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.fileprovider"
    android:exported="false"
    android:grantUriPermissions="true" />
```

```kotlin
// Kotlin: always reference BuildConfig.APPLICATION_ID
val uri = FileProvider.getUriForFile(ctx,
    "${BuildConfig.APPLICATION_ID}.fileprovider", file)
```

Android forbids two installed apps from registering the same ContentProvider
authority. Always use `${applicationId}.fileprovider` in `AndroidManifest.xml` so
`free`, `pro`, and `debug` never collide with `INSTALL_FAILED_CONFLICTING_PROVIDER`.

Caveats: none of Glenn's four Android repos ships a free/pro dual edition today —
flavors are a **forward** pattern here, not a retrofit. The `src/pro/` heavy-asset
shape (pro-only offline tiles/models) maps directly onto LexiForge's slim/full
lexicon tiers if a flavor split is ever wanted, but that is a product decision, not
a build fix. `buildConfigField` requires `buildFeatures { buildConfig = true }` in
AGP 8+ (AGP 8 disables BuildConfig by default — decoder row 5).

→ **Glenn — LexiForge first (slim/full tiers are the natural flavor split if ever
wanted), all four second.** The FileProvider rule applies to every repo that shares
files — Vision-Engine (SAF renamer), IndiOSINT (vault imports/exports), Tagger
(media sharing) — none of which hardcode authorities today, but none of which has a
flavor dimension either. The `${applicationId}.fileprovider` rule is the one
copy-paste line from this pack that belongs in every `AndroidManifest.xml` the day a
second variant exists.

---

## Pack 3 — BOMs, KSP & Convention Plugins

### 3.1 Clean multi-module dependency architecture

Repeating 60 lines of Android/Kotlin/Compose boilerplate in every module's
`build.gradle.kts` creates drift. Extract shared configuration into an included
`build-logic` convention plugin: build-logic (shared Android config) → libs.toml
(BOMs + versions) → KSP (Room/Hilt) → modules (`impl` vs `api`).

### 3.2 Using BOMs, KSP (zero KAPT) & strict implementation scoping

```kotlin
// app/build.gradle.kts
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)          // Replaces slow KAPT for Room & Moshi!
}
dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui) // Version governed by BOM automatically
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)          // Runs natively on Kotlin symbols (no stubs)
    testImplementation(libs.junit5)
}
```

- **`implementation` vs `api` (rebuild blast radius).** Always default to
  `implementation`: changing a dependency's internals only recompiles that module.
  Use `api` only when a library's types appear in the module's public function
  signatures.
- **KSP is 2x faster than legacy KAPT.** KAPT forces Kotlin to generate synthetic
  Java stubs before running Java annotation processors. KSP (Kotlin Symbol
  Processing) inspects Kotlin ASTs directly — cutting Room/Moshi/Hilt compile times
  in half. (Unsourced "2x" — same pattern as the other sets; direction is right,
  number is not measured.)

### 3.3 Dependency configurations & conflict resolution cheat sheet

| Configuration / Tool | Purpose | Best practice / gotcha |
|---|---|---|
| `implementation` | Compile + runtime dep hidden from consumers | Default for 95% of deps; maximizes incremental build hits |
| `api` | Compile + runtime dep exposed to consumers | Use sparingly (e.g. shared model types in `:core:model`) |
| `platform(bom)` | Bill of Materials aligning library versions | Use for Compose, OkHttp, Firebase, Kotlin Coroutines |
| `ksp(...)` | Kotlin Symbol Processing codegen | Requires KSP version prefix matching exact Kotlin version |
| `compileOnly` | Available at compile time, not packaged | Use for annotations or platform-provided APIs |
| `./gradlew :app:dependencies` | Prints full transitive dependency tree | Add `--configuration releaseRuntimeClasspath` to debug conflicts |
| `build-logic` | Included composite build for convention plugins | Replaces legacy buildSrc (doesn't invalidate whole cache on edit) |

```bash
# 1. Find which library pulled in a conflicting transitive dependency
./gradlew :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency guava

# 2. Exclude a conflicting transitive module cleanly in build.gradle.kts
implementation(libs.some.sdk) {
    exclude(group = "org.jetbrains", module = "annotations-java5")
}
```

**Avoid buildSrc — use `includeBuild("build-logic")` instead.** Editing a single
line in legacy `buildSrc` invalidates Gradle's cache for every module and every task
in the repo. Composite `includeBuild("build-logic")` isolates plugin builds and
preserves full build-cache speed.

Caveats: KSP version prefix must match the Kotlin version exactly (decoder row 14) —
pin both side-by-side in `libs.versions.toml`. The book's KSP examples name Room and
Moshi; Glenn's repos use Room (LexiForge, IndiOSINT) and Hilt — same rule, same
migration (KAPT → KSP) where KAPT is still in use.

→ **Glenn — LexiForge first, IndiOSINT second.** Both are Room-heavy multi-module
builds with no catalog and no `build-logic` today. LexiForge's `app/build.gradle.kts`
is a single-module file; the convention-plugin payoff lands when (not if) the app
splits further. IndiOSINT is Groovy — KSP applies there too, but the KTS snippets
do not copy verbatim. Pathfinder spoke and Vision-Engine are smaller modules; the
`implementation`-by-default rule still applies.

---

## Pack 4 — R8 Shrinking, ProGuard Rules, Resource Shrinking & Retrace

### 4.1 How R8 shrinks, optimizes & obfuscates release builds

R8 replaces legacy ProGuard + D8 in one pass: it traces reachable bytecode from
`AndroidManifest.xml` entry points, strips dead classes/methods, shrinks unused XML
resources, and writes `mapping.txt`.

### 4.2 Enabling R8 code + resource shrinking & native debug symbols

```kotlin
// app/build.gradle.kts
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk { debugSymbolLevel = "FULL" } // Uploads native .so symbols to Play!
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

- **Use `proguard-android-optimize.txt` (not default).** It enables R8's inlining,
  class merging, and dead-branch elimination — delivering both smaller APKs and
  faster startup than the non-optimized default.
- **Test release minified builds on real hardware.** Reflection, JNI callbacks, and
  JSON deserializers work fine in Debug (where R8 is off) and crash with
  `NoSuchFieldException` or `MissingFieldException` in Release. Always smoke-test
  `assembleRelease` on device!

### 4.3 Essential ProGuard / R8 keep rules & crash deobfuscation

| Library / Pattern | Why R8 breaks it | Exact keep rule / fix |
|---|---|---|
| JNI native calls | C/C++ calls Java/Kotlin method by name | `-keepclasseswithmembernames class * { native <methods>; }` |
| JNI callbacks | C++ invokes Kotlin callback via `GetMethodID` | Annotate callback class/method with `@androidx.annotation.Keep` |
| Kotlinx Serialization | Generated `$$serializer` companion | Bundled consumer rules handle most; keep custom serializers explicitly |
| Gson / Moshi reflect | Reflective field names get renamed to `a`, `b` | Prefer KSP codegen (Moshi/Kotlinx) or add `@Keep` on DTOs |
| Room entities | Generated DAOs reference constructors | Room bundles consumer rules; keep custom `@TypeConverter` classes |
| Keep rules scope | Over-broad `-keep class com.app.** { *; }` | Defeats R8 completely! Scope rules to specific packages or `@Keep` |
| Stack trace decode | Obfuscated `a.b.c(SourceFile:12)` | Upload `mapping.txt` to Play Console or run retrace CLI |

```bash
# 1. Locate mapping.txt after every release build (archive it with the APK/AAB!)
app/build/outputs/mapping/proRelease/mapping.txt

# 2. Decode an obfuscated stack trace using Android SDK's retrace tool
$ANDROID_HOME/cmdline-tools/latest/bin/retrace \
  app/build/outputs/mapping/proRelease/mapping.txt crash_stack.txt
```

**Archive `mapping.txt` for every published release version.** If signed APKs are
distributed outside Google Play (e.g. GitHub Releases) and `mapping.txt` is not
saved, production crash logs become unreadable gibberish (`a.b.c()`). Upload
`mapping.txt` as a private CI artifact on every release tag.

Caveats: "Cut release APK/AAB size by 40–60%" is an unsourced range. `debugSymbolLevel
= "FULL"` is the correct AGP 8.1+ API. The retrace path
`$ANDROID_HOME/cmdline-tools/latest/bin/retrace` is correct. The book's keep-rule
table is the same shape as the Kotlin Pack 3 §3.4 table, expanded with the
kotlinx-serialization and Room-entity rows.

→ **Glenn — LexiForge first (K2), IndiOSINT second.** LexiForge's release block
already has `isMinifyEnabled = true` + `proguard-android-optimize.txt` (verified in
`android/app/build.gradle.kts` on main) — **but CI never builds it** (see §9.3), so
the R8-strips-JNI-callback failure mode has never been exercised in CI. That is the
whole K2 finding in one sentence. IndiOSINT has `minifyEnabled true` in its Groovy
release block too — same CI gap. Neither repo archives `mapping.txt` in CI today.
`@Keep` on JNI callbacks is the rule that protects LexiForge's native inference
bridge and IndiOSINT's `llama_bridge.cpp` callbacks.

---

## Pack 5 — Android NDK, CMake Integration, ABIs & Native .so Packaging

### 5.1 How Gradle + AGP invoke CMake & package native .so libraries

Gradle's `externalNativeBuild` delegates C/C++ compilation to CMake and the Android
NDK toolchain per ABI, then strips debug symbols and packs the resulting `.so` files
into `lib/<abi>/`.

### 5.2 Configuring NDK, CMake, arm64-v8a & c++_shared in build.gradle.kts

```kotlin
android {
    ndkVersion = "27.2.12479018"   // Pin exact NDK r27+ for 16 KB ELF support!
    defaultConfig {
        ndk {
            abiFilters += listOf("arm64-v8a") // Add "armeabi-v7a" only if 32-bit needed
        }
        externalNativeBuild {
            cmake {
                cppFlags += listOf("-std=c++20", "-O3", "-fexceptions")
                arguments += listOf("-DANDROID_STL=c++_shared", "-
DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON")
            }
        }
    }
    externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt");
version = "3.31.1" } }
}
```

- **`c++_shared` vs `c++_static` STL rule.** Use `c++_static` if you have exactly
  one `.so` library (saves ~1 MB). Use `c++_shared` whenever your app loads two or
  more C++ `.so` libraries so they share one allocator and RTTI/exception table.
  Mixing static STLs across 2+ `.so`s causes heap corruption.
- **Pin `ndkVersion` explicitly in every repo.** Never let AGP pick a random NDK
  version on CI! Pin `ndkVersion = "27.2.12479018"` (or r28+) so local Windows builds
  and Linux GitHub runners compile identical 16 KB-aligned binaries.

### 5.3 Android NDK, ABI & packaging reference

| Setting / Concept | Recommended value | Why it matters |
|---|---|---|
| `abiFilters` | `arm64-v8a` (add `x86_64` for emu) | Play Store requires 64-bit; omitting x86 shrinks release APKs by 40% |
| `ndkVersion` | Pin NDK r27+ (r28 defaults 16 KB) | Eliminates silent toolchain drift between dev PC and CI |
| `ANDROID_STL` | `c++_shared` (multi-.so) / `c++_static` (1 .so) | Mixing static STLs across 2+ `.so`s causes heap corruption |
| `prefab = true` | `buildFeatures { prefab = true }` | Consumes C/C++ headers & libs cleanly from AARs (e.g. Oboe) |
| `jniLibs` | `src/main/jniLibs/<abi>/*.so` | Drop-in folder for prebuilt native libs (must pass 16 KB check!) |
| `useLegacyPackaging` | `false` (default in AGP 8+) | Stores `.so` uncompressed & page-aligned so OS mmaps directly |
| `pickFirst` | `packaging { jniLibs { pickFirsts += ... } }` | Resolves duplicate `libc++_shared.so` across two AARs |

### 5.4 Minimal CMakeLists.txt for a fast, 16 KB-ready Android JNI library

```cmake
cmake_minimum_required(VERSION 3.22.1)
project(tcs_audio_jni LANGUAGES CXX)

add_library(tcs_audio_jni SHARED jni_bridge.cpp dsp_core.cpp)
target_link_libraries(tcs_audio_jni PRIVATE log android)
# Guarantee 16 KB ELF LOAD segment alignment even on older linkers:
target_link_options(tcs_audio_jni PRIVATE "-Wl,-z,max-page-size=16384")
```

**Always use `packaging { jniLibs { useLegacyPackaging = false } }`.** Setting
`useLegacyPackaging = true` compresses `.so` files inside the APK, forcing Android to
extract duplicate copies to disk on install (doubling storage footprint) and breaking
modern 16 KB direct-mmap verification.

Caveats: `ndkVersion = "27.2.12479018"` (NDK r27c) is a real pin; CMake `3.31.1` is
real. The `tcs_audio_jni` example is a placeholder project name, not a real TCS
module. "Omitting x86 shrinks release APKs by 40%" is an unsourced figure. The
`cppFlags` line in the extracted text wraps mid-flag (`"-` / `DANDROID_SUPPORT_...`)
— reconstructed from the standard recipe; the flag itself is correct and is the one
LexiForge is missing (see §10.1).

→ **Glenn — LexiForge first, IndiOSINT second, Tagger third.** LexiForge pins
`ndkVersion = "27.0.12077973"` (r27.0) and filters `arm64-v8a` only — both match the
book — **but its CMake arguments are only `-DANDROID_STL=c++_shared`**: no
`-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON` and no `-Wl,-z,max-page-size=16384`
anywhere. That is K1 in one grep. IndiOSINT also pins r27 (`ndkVersion
'27.0.12077973'` in Groovy) and has real native code (`llama_bridge.cpp`,
`security_core.cpp`) — same missing-flag question, unverified in its CMakeLists.
Tagger's NDK is Flutter-managed (`ndkVersion = flutter.ndkVersion`), so the pin rule
does not apply directly — but the `jniLibs`/prebuilt-AAR warning does (FFmpegKit).
`prefab = true` is the Oboe path: the Android/Oboe APK shell candidate (TCS WO-040+)
has no handbook coverage in any set, and this is the closest any book gets to it.

---

## Pack 6 — Google Play 16 KB Page-Size Compliance (Android 15/16 Gate)

### 6.1 Why 16 KB pages break legacy 4 KB native libraries

Android 15+ devices can boot with 16 KB memory pages instead of 4 KB for faster app
launch and lower battery use. Any `.so` whose ELF LOAD segments align to 4 KB
(`0x1000`) instead of 16 KB (`0x4000`) crashes with `dlopen failed` or is rejected
by Google Play. **Both** ELF LOAD segment alignment (`0x4000`) **and** APK zip
alignment (`-P 16`) must pass for every `.so` in the APK/AAB.

### 6.2 Automated CI verification script: check every .so inside an APK/AAB

```bash
#!/usr/bin/env bash
set -euo pipefail
APK="$1"
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
unzip -q "$APK" "lib/arm64-v8a/*.so" -d "$TMP" || true

FAIL=0
for so in "$TMP"/lib/arm64-v8a/*.so; do
  [ -e "$so" ] || continue
  BAD=$(readelf -lW "$so" | awk '/LOAD/ { align=$NF; if (strtonum(align) < 16384)
print align }')
  if [ -n "$BAD" ]; then
     echo "FAIL 16KB ELF alignment: $(basename "$so") -> $BAD"; FAIL=1
  else
     echo "PASS 16KB ELF alignment: $(basename "$so")"
  fi
done
zipalign -c -P 16 -v 4 "$APK" >/dev/null || { echo "FAIL zipalign -P 16"; FAIL=1;
}
exit $FAIL
```

**Two separate checks: ELF alignment + zip alignment.** Passing `readelf -lW`
(ELF Align = `0x4000`) is only half the battle — the APK container itself must also
store uncompressed `.so` files on 16 KB boundaries, verified by
`zipalign -c -P 16 -v 4 app.apk`.

**Watch out for prebuilt third-party AARs & Godot/Flutter .so.** Even if your own
C++ code uses NDK r28, a single outdated AAR (SQLite, OpenSSL, FFmpegKit, old
llama.cpp) ships a 4 KB-aligned `.so` that fails Play submission. Run the CI gate on
the final assembled APK!

### 6.3 16 KB page-size compliance matrix (toolchain & audit checks)

| Layer | Minimum version / flag | How to verify |
|---|---|---|
| Android NDK | NDK r27 (with flag) or NDK r28+ (default) | `-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON` |
| Linker flag | `-Wl,-z,max-page-size=16384` | Required for custom CMake / Rust / Go / Godot native builds |
| AGP & Bundletool | AGP 8.5.1+ + `useLegacyPackaging = false` | Aligns uncompressed `.so` on 16 KB zip boundaries |
| C/C++ code | Never hardcode 4096 / `PAGE_SIZE` | Always query `sysconf(_SC_PAGESIZE)` or `getpagesize()` |
| APK audit | `readelf -lW *.so` + `zipalign -c -P 16` | Every LOAD segment must show `0x4000` (16384) or higher |
| Device check | `adb shell getconf PAGE_SIZE` | Returns 16384 on 16 KB emulator / Pixel / Android 15+ toggle |

### 6.4 Verifying 16 KB alignment on prebuilt Rust / Godot / Android libraries

```bash
# 1. Inspect a single .so ELF program headers directly
llvm-readelf -lW app/src/main/jniLibs/arm64-v8a/libllama.so | grep LOAD
# Expected: LOAD ... Align 0x4000 (FAIL if 0x1000!)

# 2. Rust cargo-ndk / .cargo/config.toml for 16 KB Android builds
[target.aarch64-linux-android]
rustflags = ["-C", "link-arg=-Wl,-z,max-page-size=16384"]
```

**Hardcoded `PAGE_SIZE = 4096` in C++ causes silent mmap crashes.** Even when ELF
headers pass `0x4000`, legacy C/C++ code calling `mmap()` or `mprotect()` with
hardcoded 4096 fails with `EINVAL` on 16 KB devices. Grep native code for `4096` and
`PAGE_SIZE` and replace with `sysconf(_SC_PAGESIZE)`.

Caveats — **the CI script has a real bug (§11.1): `strtonum()` is a gawk extension;
on `ubuntu-latest` runners `/usr/bin/awk` is mawk, which does not have it — the
script fails as written on the very runners Pack 9 prescribes.** Fix by calling
`gawk` explicitly, installing `gawk`, or parsing the hex alignment without
`strtonum` (e.g. `grep -q "0x1000"` on the LOAD lines). Second limitation: the
script only checks `lib/arm64-v8a/*.so` — it misses `x86_64`/`armeabi-v7a` and any
`.so` outside `lib/`. Third: the book's own matrix is more precise than the Kotlin
notes — "NDK r27 (with flag) or NDK r28+ (default)" vs the Kotlin Pack 3 flat "NDK
r28+ defaults to 16 KB" — **this book corrects the Kotlin notes** (see §11.2).
`adb shell getconf PAGE_SIZE` is the correct device check. AGP 8.5.1+ for
`zipalign -P 16` is correct.

→ **Glenn — LexiForge first (K1), IndiOSINT second, Tagger third.** This pack IS
the K1 fix, end to end: flag + CMake argument + zipalign + readelf gate + device
check. LexiForge has none of the four (r27 pinned, no flag, no FLEXIBLE_PAGE_SIZES,
no CI gate) — and Play blocks API 35+ updates from 1 Feb 2027, so K1 is a dated
ship-blocker, not a hygiene item. IndiOSINT has the same shape (r27, native
llama.cpp bridge, no gate — unverified whether its CMakeLists carries the flag).
Tagger's live case is the prebuilt-AAR warning: FFmpegKit ships native `.so`s, and
the gate must run on the final assembled APK, not on Tagger's own code. Pathfinder
spoke and Vision-Engine are Kotlin-only as described — Pack 6 applies to them only
if/when they add native code.

---

## Pack 7 — APK vs AAB Signing, Play App Signing & Keystore Security

### 7.1 Upload Key vs Play App Signing & local AAB testing

Google Play requires `.aab` (Android App Bundle) signed with your Upload Key; Google
then re-signs device-optimized split APKs with the Play App Signing Key. For
direct/sideload builds, sign APKs with V2+V3 schemes. Always upload `.aab`
(`bundleRelease`) to Google Play so users download only their ABI/DPI splits
(30–50% smaller — unsourced range). Build signed `.apk` (`assembleRelease`) for
direct ADB testing and GitHub Releases. If you lose your local Upload Keystore,
Google Play Support can reset your Upload Key without forcing you to abandon your
app's `applicationId` — as long as Play App Signing is enabled.

### 7.2 CI-safe signingConfigs in app/build.gradle.kts (zero hardcoded secrets)

```kotlin
android {
    signingConfigs {
        create("release") {
            val ksPath = System.getenv("RELEASE_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("RELEASE_STORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
    }
    buildTypes { release { signingConfig = signingConfigs.getByName("release") } }
}
```

### 7.3 Signing schemes, verification & bundletool reference

| Tool / Scheme | Purpose | Best practice |
|---|---|---|
| V2 + V3 schemes | Full-APK cryptographic signing (Android 7+/9+) | Required on Android 11+ (targetSdk 30+); V1 alone is rejected |
| `apksigner verify` | Verifies APK signature schemes & cert SHA-256 | Run `apksigner verify --verbose --print-certs app.apk` in CI |
| `bundletool build-apks` | Generates device-specific APKs from an `.aab` | Add `--connected-device` to test exact Moto G / BLU splits |
| `bundletool install-apks` | Installs split APKs from `.apks` archive | Catches missing dynamic features or ABI splits before Play upload |
| `keytool -genkeypair` | Creates PKCS12 release upload keystore | Use RSA 4096 or EC, `-storetype PKCS12`, 25-year validity |
| `.gitignore` guard | Blocks `*.jks`, `*.keystore`, `*.p12` | Store base64 keystore ONLY in GitHub Actions Secrets + offline vault |

```bash
# 1. Verify V2/V3 signature + print cert SHA-256 fingerprint
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --verbose --print-certs app-pro-release.apk

# 2. Convert AAB -> device-matched split APKs and install to connected phone
java -jar bundletool.jar build-apks --bundle=app-pro-release.aab --output=out.apks \
  --connected-device --ks=upload.p12 --ks-key-alias=upload --ks-pass=env:STORE_PASS
java -jar bundletool.jar install-apks --apks=out.apks
```

**Always run zipalign BEFORE apksigner (never after!).** Gradle handles ordering
automatically, but in custom scripts running `zipalign` after `apksigner` invalidates
the V2/V3 signature immediately. Order is always: `zipalign -P 16 4 in.apk
aligned.apk` → `apksigner sign aligned.apk`.

Caveats: "V1 alone is rejected" on Android 11+ is correct (V2 required for
targetSdk 30+). `bundletool --connected-device` needs a physical device — it is a
local QA step, not a CI step; the book's CI section (Pack 9) correctly does not use
it. `build-tools/35.0.0` is a real version. **No repo has a signing config or a
release keystore anywhere** (verified across all repos in the Windows book) — Pack 7
is entirely forward guidance for Glenn's repos; there is nothing to retrofit, only
a first-time setup to decide (and the signing decision D1 from the Windows book —
Azure Trusted Signing vs SignPath vs unsigned — is the same decision).

→ **Glenn — LexiForge first, IndiOSINT second.** Both will need an Upload Key the
day either ships to Play; neither has one, and neither has `release.yml` or signing
config. The env-var `signingConfigs` shape (§7.2) is the copy-ready block for that
day. Tagger's Android release is sideload/GitHub today — V2+V3 `apksigner verify`
still applies to its release APKs.

---

## Pack 8 — Gradle Build Performance, Configuration Cache & Disk Isolation

### 8.1 Where Gradle build time actually goes

Slow Android builds come from four bottlenecks: un-cached configuration, JVM GC
thrashing, recompiling unchanged modules, and Windows Defender scanning Gradle
caches. Combining D-drive cache isolation, Configuration Cache, and Build Cache cuts
incremental builds to seconds ("3–5x" — unsourced).

### 8.2 High-speed gradle.properties template (Windows dev + Linux CI)

```properties
# gradle.properties
org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g -XX:+HeapDumpOnOutOfMemoryError -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configuration-cache=true
org.gradle.configuration-cache.problems=warn
kotlin.incremental=true
android.useAndroidX=true
android.nonTransitiveRClass=true
android.defaults.buildfeatures.buildconfig=false
```

- **Isolate caches on D: drive (Windows dev machines).** Set
  `GRADLE_USER_HOME=D:\caches\gradle` and `ANDROID_USER_HOME=D:\caches\android` so
  multi-GB NDK/Gradle caches never fill `C:\Users` — and add Defender exclusions
  for those cache folders.
- **Why Build Cache + Parallel need pure tasks.** When `org.gradle.caching=true`,
  Gradle hashes every task's inputs and reuses outputs across branches. Never embed
  `System.currentTimeMillis()` into `BuildConfig` in Debug builds or you bust the
  cache on every run!

### 8.3 Gradle performance flags & profiling tools reference

| Flag / Tool | Impact | Gotcha / best practice |
|---|---|---|
| `org.gradle.caching=true` | Reuses compiled outputs across git branches | Keep timestamps out of Debug BuildConfig to preserve hits |
| `configuration-cache=true` | Skips configuration phase (~5–20s saved) | Use `problems=warn` while migrating legacy plugins |
| `-Xmx4g` | Prevents GC pauses on large Compose/KSP apps | Match CI runner RAM (`-Xmx3g` on 7 GB GitHub runners) |
| `--no-daemon` (CI only) | Frees JVM cleanly on ephemeral runners | Keep daemon ON locally; pass `--no-daemon` in CI |
| `gradle/actions/setup-gradle` | Official GitHub Action with auto cache | Caches `~/.gradle` + Configuration Cache safely across PRs |
| `./gradlew --profile` | Generates local HTML timing report | Opens `build/reports/profile/` showing exact slow tasks |

### 8.4 Profiling a slow build & pinning debug build timestamp correctly

```bash
# 1. Generate local build timing breakdown (zero cloud upload needed)
./gradlew :app:assembleProDebug --profile --rerun-tasks

# 2. Avoid busting build cache on Debug builds:
val buildTime = if (isRelease) Instant.now().toString() else "dev-cached"
buildConfigField("String", "BUILD_TIME", "\"$buildTime\"")
```

**Never put dynamic Git SHAs or timestamps into Debug BuildConfig.** Injecting
`System.currentTimeMillis()` or `git rev-parse` into Debug BuildConfig forces Gradle
to recompile `BuildConfig.java` and every Kotlin file that imports it on every single
click of Run. Gate dynamic build metadata to Release only!

Caveats: internal tension — the §8.2 template sets `-Xmx4g` while the §8.3 table
says `-Xmx3g` on 7 GB GitHub runners; the table is right for CI, the template is
right for the Latitude (16 GB). "3–5x" and "~5–20s saved" are unsourced ranges.
`configuration-cache.problems=warn` is the correct migration setting. The D: drive
isolation is Windows-dev guidance — it does not apply to Linux CI runners (where
`~/.gradle` caching is the `setup-gradle` action's job). Defender exclusions apply
to Glenn's Latitude, not to CI.

→ **Glenn — LexiForge first, all four second.** The Debug-timestamp rule is the
one that bites today: any repo stamping `BUILD_TIME` or a git SHA into Debug
BuildConfig pays a full recompile per Run. The Latitude is the Windows dev machine
this pack is written for (D: caches, Defender exclusions) — CI is the other half,
and Pack 9 covers it.

---

## Pack 9 — GitHub Actions Android CI/CD, 16 KB Gates & Release Tracks

### 9.1 Complete Android PR & release CI/CD pipeline

Separate fast PR Verification (JVM tests + Lint + Debug APK + 16 KB check) from
tag-triggered Release Shipping (signed AAB + Pro APK + apksigner + Play Internal
track / GitHub Release).

### 9.2 Production GitHub Actions Android workflow (.github/workflows/android.yml)

```yaml
name: Android CI & 16 KB Gate
on: [push, pull_request]
jobs:
  build-and-verify:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: "17" }
      - uses: gradle/actions/setup-gradle@v4
      - name: Run JVM Unit Tests & Lint
        run: ./gradlew testFreeDebugUnitTest testProDebugUnitTest lintProDebug --no-daemon
      - name: Assemble Release & Enforce 16 KB ELF Gate
        run: |
          ./gradlew assembleProRelease --no-daemon
          bash scripts/check_16kb.sh app/build/outputs/apk/pro/release/*.apk
```

**Decode release keystore into Runner Temp only.** On tag releases, decode
`secrets.KEYSTORE_B64` into `$RUNNER_TEMP/upload.p12` (outside the workspace so it
can never be zipped/uploaded), sign, verify with `apksigner`, and delete in `if:
always()`. **Pair CI with real-device ADB smoke tests.** JVM tests catch logic
regressions, while ADB smoke on the physical Moto G (2025, Android 16) + BLU B160V
verifies real 16 KB native loading, GPU rendering, and memory RSS budgets.

### 9.3 Android CI/CD & release gate checklist

| Gate / Action | Exact command / action | What it catches |
|---|---|---|
| Setup Gradle | `gradle/actions/setup-gradle@v4` | Automatic caching + dependency graph submission |
| Dual-flavor tests | `testFreeDebugUnitTest` `testProDebugUnitTest` | Ensures neither free nor pro source set drifts |
| Android Lint | `lintProRelease --no-daemon` | Catches missing permissions, API level bugs, unused res |
| 16 KB ELF gate | `readelf -lW` + `zipalign -c -P 16` | Blocks Play Store 16 KB rejections before merge |
| Signature verify | `apksigner verify --verbose` | Confirms V2/V3 scheme and expected publisher cert |
| Play upload | `r0adkll/upload-google-play@v1` | Pushes signed `.aab` + `mapping.txt` to Internal track |

### 9.4 Safe keystore decode & cleanup step for tag-triggered releases

```yaml
  - name: Decode Keystore & Build Signed AAB
    env:
      RELEASE_KEYSTORE_PATH: ${{ runner.temp }}/upload.p12
      RELEASE_STORE_PASSWORD: ${{ secrets.RELEASE_STORE_PASSWORD }}
      RELEASE_KEY_ALIAS: ${{ secrets.RELEASE_KEY_ALIAS }}
      RELEASE_KEY_PASSWORD: ${{ secrets.RELEASE_KEY_PASSWORD }}
    run: |
      echo "${{ secrets.KEYSTORE_B64 }}" | base64 -d > "$RELEASE_KEYSTORE_PATH"
      ./gradlew bundleProRelease assembleProRelease --no-daemon
```

**Always use staged rollouts & Internal Testing track first.** Never push a
brand-new release straight to 100% Production on Google Play. Upload via CI to the
Internal Testing track, verify install + crash-free launch on a real phone, then
promote to 10% → 50% → 100% Production.

Caveats — **three gaps vs Glenn's recorded rules (§11.3–11.5): the workflow is
tag-pinned, not SHA-pinned** (`actions/checkout@v4`, `actions/setup-java@v4`,
`gradle/actions/setup-gradle@v4`, `r0adkll/upload-google-play@v1` — Glenn's recorded
decision is full 40-char SHA pins; re-pin before copying, same as the Windows
Pack 9 correction); **no `paths:` filter** (`on: [push, pull_request]` runs the full
Android build on docs-only pushes — the git-cicd G3-2 gap); **no `concurrency:
cancel-in-progress`** (the Recovery cancel-cascade lesson — duplicate runs queue
instead of cancelling). Internal inconsistency: §9.2 runs `lintProDebug`, §9.3
checklist says `lintProRelease` — pick one (release lint is the gate that matters).
`r0adkll/upload-google-play@v1` is a third-party action — trust review + SHA pin
before use. JDK 17 is correct for AGP 8.7 (AGP 8.x requires JDK 17).

→ **Glenn — LexiForge first (K2), IndiOSINT second.** LexiForge's CI today is a
single job running `./gradlew :app:testDebugUnitTest` (verified in
`.github/workflows/ci.yml` on main) — no `assembleRelease`, no lint leg, no 16 KB
gate, no `mapping.txt` archive. That is K2 verbatim: the release block exists in the
build file and CI never builds it. IndiOSINT's CI is debug-only too
(`assembleDebug` + `testDebugUnitTest`, verified in `.github/workflows/android.yml`
on main) — same gap, plus no zipalign step. This pack's workflow is the template for
fixing both — **after** the §11.3–11.5 corrections (SHA pins, paths filter,
concurrency) and the §11.1 script fix. Workflow-file changes are token-blocked for
this VM (same as the Tagger M7 patch): draft-from-here, Glenn applies it. No repo
has `release.yml` or signing config — the tag-triggered half of this pack (§9.4) is
entirely forward work.

---

## Pack 10 — Master Index & Visual Gallery

Four blueprints (reconstructed from the scrambled gallery):

- **A. KTS, Catalogs & Dual Flavors (Packs 1–3).** Centralize versions in
  `libs.versions.toml`, separate free/pro flavors, use KSP + `build-logic`.
- **B. NDK & Play 16 KB Gate (Packs 5–6).** Pin NDK r27+, pass
  `-Wl,-z,max-page-size=16384`, disable legacy packaging, verify `0x4000` +
  `zipalign -P 16`.
- **C. R8, Signing & Bundletool (Packs 4, 7).** Enable
  `proguard-android-optimize` + `isShrinkResources`, save `mapping.txt`, verify
  V2/V3 splits.
- **D. Fast Caches & Android CI/CD (Packs 8–9).** Isolate caches on D:, keep Config
  Cache hot, gate every PR with dual-flavor tests + 16 KB verification.

### Top 10 Golden Rules

1. Pin wrapper & NDK: commit `./gradlew` and pin exact `ndkVersion` (r27+) in Gradle.
2. Centralize in TOML: keep every library & plugin version in
   `gradle/libs.versions.toml`.
3. Dynamic authorities: always use `${applicationId}.fileprovider` for side-by-side
   flavors.
4. KSP over KAPT: use KSP + `implementation` + `build-logic` for fast rebuilds.
5. Test minified builds: always smoke-test R8 Release builds on device & archive
   `mapping.txt`.
6. Enforce 0x4000 ELF: gate every PR with `readelf -lW` (16 KB) + `zipalign -c -P 16`.
7. Zero hardcoded 4096: use `sysconf(_SC_PAGESIZE)` in all native C/C++/Rust/NDK code.
8. Never commit keys: decode base64 keystores into `$RUNNER_TEMP` only; verify V2/V3.
9. Keep Debug pure: avoid timestamps in Debug BuildConfig so Build & Config Cache
   stay hot.
10. Internal track first: ship signed AABs to Play Internal track + ADB smoke before
    100% rollout.

### 15-row bug decoder (condensed — full rows in the PDF pp. 1–2)

| # | Symptom | Root cause | Fix |
|---|---|---|---|
| 1 | Play rejects APK/AAB: `.so` Align `0x1000` | 16 KB not enforced | NDK r27+, `-Wl,-z,max-page-size=16384`, rebuild/update AARs |
| 2 | `dlopen failed` on Android 15/16 | Compressed `.so` or failed `zipalign -P 16` | `useLegacyPackaging = false`, AGP 8.5.1+, `zipalign -c -P 16` |
| 3 | `INSTALL_FAILED_CONFLICTING_PROVIDER` | Hardcoded FileProvider authority across flavors | `${applicationId}.fileprovider` in `AndroidManifest.xml` |
| 4 | Release crashes, Debug works | R8 stripped JNI callback or reflection DTO | `@Keep` on JNI/DTO classes or switch to KSP codegen; test Release |
| 5 | Unresolved reference: `BuildConfig` | AGP 8+ disables BuildConfig by default | `buildFeatures { buildConfig = true }` |
| 6 | Duplicate `libc++_shared.so` error | Two AARs both bundle `libc++_shared.so` | `packaging { jniLibs { pickFirsts += "**/libc++_shared.so" } }` |
| 7 | Configuration Cache invalidated | Top-level `exec()` or timestamp in Gradle | `providers.exec` / `ValueSource`, static Debug BuildConfig |
| 8 | Every sync takes 60+ seconds | Legacy buildSrc or KAPT stubs running | `includeBuild("build-logic")`, replace KAPT with KSP |
| 9 | C: drive full after 2 Android repos | Default `~/.gradle` + NDK caches on C: | `GRADLE_USER_HOME` & `ANDROID_USER_HOME` to `D:\caches` |
| 10 | Android 11+ refuses APK install | Signed only with V1, or aligned after sign | `zipalign -P 16` BEFORE `apksigner` (enables V2+V3) |
| 11 | `mmap()` EINVAL on 16 KB device | Native C/C++ hardcoded 4096 page size | `sysconf(_SC_PAGESIZE)` across all native code |
| 12 | Unreadable `a.b.c` crash log | `mapping.txt` not archived for release | Archive `mapping.txt` in CI; decode via retrace / Play Console |
| 13 | Huge 120 MB release APK | Bundled x86/x86_64/armeabi-v7a + R8 off | `abiFilters += "arm64-v8a"`, enable R8 + `isShrinkResources` |
| 14 | KSP version mismatch build fail | KSP plugin prefix doesn't match Kotlin ver | Pin matching Kotlin + KSP versions side-by-side in `libs.versions.toml` |
| 15 | Keystore leaked in git history | Committed `*.jks` or `signing.properties` | Gitignore keystores; decode base64 into `$RUNNER_TEMP` in CI only |

### Copy-ready Muse prompts (paste directly into your coding agent)

- **Prompt 1 — Enforce Play Store 16 KB ELF + Zipalign CI Gate.** Audit this Android
  repo for Google Play 16 KB compliance: pin NDK r27+, add
  `-Wl,-z,max-page-size=16384` and `ANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON`, set
  `useLegacyPackaging = false`, grep native code for hardcoded 4096 page sizes, and
  add a CI script running `readelf -lW` (Align >= `0x4000`) + `zipalign -c -P 16`
  on the assembled Release APK.
- **Prompt 2 — Dual-Edition Product Flavors (free + pro) & Safe Providers.**
  Configure `flavorDimensions += "edition"` with free (`.free` applicationIdSuffix,
  `IS_PRO=false`) and pro (`IS_PRO=true`) in `app/build.gradle.kts`. Replace any
  hardcoded FileProvider authority with `${applicationId}.fileprovider`, isolate
  pro-only assets in `src/pro/`, and update GitHub Actions to test both
  `testFreeDebugUnitTest` and `testProDebugUnitTest`.
- **Prompt 3 — R8 Release Hardening, KSP Migration & Build Speed Audit.** Enable R8
  full optimization (`proguard-android-optimize.txt`, `isShrinkResources = true`,
  `debugSymbolLevel = "FULL"`), add scoped `@Keep` rules for JNI callbacks, migrate
  KAPT to KSP in `libs.versions.toml`, enable Configuration Cache + Build Cache
  without Debug timestamp cache-busting, and archive `mapping.txt` in CI.

Caveats: Prompt 1 is the K1 work order, pre-written — but it inherits the §11.1
`strtonum` script bug if the agent copies the Pack 6 script verbatim; fix the script
first. Prompt 2 assumes a free/pro product decision that has not been made for any
repo. Prompt 3's `debugSymbolLevel = "FULL"` is correct (AGP 8.1+).

→ **Glenn — all four Android repos.** Prompt 1 is the K1 fix as a paste-ready work
order (LexiForge first). The decoder's row 13 (120 MB APK) is already answered in
LexiForge (`abiFilters += "arm64-v8a"` only, verified on main) and in Tagger
(64-bit only, `armeabi-v7a` dropped with a comment citing the ~30% bloat saving).
Row 6 (duplicate `libc++_shared.so`) is the live risk wherever two AARs bundle the
STL — LexiForge (llama.cpp-style native libs + SQLCipher-adjacent native code) and
Tagger (FFmpegKit) are the places to watch.

---

## 11. Corrections & caveats — what this book gets wrong or leaves out

### 11.1 The Pack 6 CI script is broken as written — `strtonum()` is gawk-only

```bash
BAD=$(readelf -lW "$so" | awk '/LOAD/ { align=$NF; if (strtonum(align) < 16384) print align }')
```

`strtonum()` is a **gawk extension**. On `ubuntu-latest` runners `/usr/bin/awk` is
**mawk**, which does not have it — the `awk` invocation errors out, and under
`set -euo pipefail` the gate fails (or, worse, the `BAD` capture swallows the error
and the gate passes vacuously depending on how the failure propagates). The script
fails on the very runners Pack 9 prescribes. Fix one of: call `gawk` explicitly
(`sudo apt-get install -y gawk` first on the runner), or avoid `strtonum` entirely
— e.g. compare the hex string directly (`grep -q "0x1000"` on the LOAD lines fails
the gate; `0x4000` or higher passes), or use `llvm-readelf` + `python3` for the
parse. **Do not copy the Pack 6 script verbatim into any repo's CI.**

### 11.2 This book corrects the Kotlin notes on NDK r28

The Kotlin 10-pack Pack 3 §3.3 states flatly: "NDK r28+ defaults to 16 KB" — no
per-ABI qualification, no verification command. The Kotlin notes already flagged
that as "verify, don't trust." This book is more precise: **NDK r27 (with the flag)
or NDK r28+ (default)**, with the flag named in three places (Pack 5 §5.2, Pack 6
§6.3 matrix, Pack 10 Prompt 1) and the CMake argument
`-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON` added. The correction stands: pass
`-Wl,-z,max-page-size=16384` explicitly on r27, and pass it explicitly on r28 too
until a `readelf` gate proves the default holds for the repo's exact toolchain.
Both LexiForge and IndiOSINT pin r27 (`27.0.12077973`, verified on main) — the flag
is **required**, not optional, for both. Neither has it.

### 11.3 The Pack 9 workflow is tag-pinned, not SHA-pinned

`actions/checkout@v4`, `actions/setup-java@v4`, `gradle/actions/setup-gradle@v4`,
`r0adkll/upload-google-play@v1` — all tags. Glenn's recorded decision (git-cicd
Pack 3, re-verified live 5 Dec) is **full 40-char SHA pins**. Re-pin every action
before copying the workflow into any repo — same correction as the Windows Pack 9
workflow. `r0adkll/upload-google-play@v1` additionally needs a trust review: it is
a third-party action that receives the signed AAB and the Play service-account
credentials.

### 11.4 The Pack 9 workflow has no `paths:` filter

`on: [push, pull_request]` runs the full Android build (unit tests + lint + release
assemble + 16 KB gate) on every push, including docs-only pushes. That is the
git-cicd G3-2 gap verbatim ("no paths: filters — docs-only pushes run full Android
builds"). Add a `paths:` filter (or `paths-ignore:` for `docs/**`, `**.md`) when
adopting the workflow.

### 11.5 The Pack 9 workflow has no `concurrency: cancel-in-progress`

Without it, a fast merge loop queues duplicate runs instead of cancelling the
superseded ones — the Recovery-for-All cancel cascade (verified 4–5 Dec: seven
merges in ~3 minutes, each cancelling the previous main run within ~30s) is the
working example of the shape this workflow needs. Add the `concurrency` block from
the git-cicd notes when adopting.

### 11.6 Internal inconsistencies

- **Lint leg:** §9.2 runs `lintProDebug`; §9.3 checklist says `lintProRelease`.
  Pick one — release lint is the gate that matters (it lints the minified variant).
- **`-Xmx` tension:** §8.2 template sets `-Xmx4g`; §8.3 table says `-Xmx3g` on
  7 GB GitHub runners. The table is right for CI; the template is right for the
  Latitude (16 GB).
- **Scope of the 16 KB gate script:** it only checks `lib/arm64-v8a/*.so` — it
  misses `x86_64`/`armeabi-v7a` and any `.so` outside `lib/`. Extend the glob (or
  run `readelf` over every `.so` in the unzipped APK) when adopting.

### 11.7 Unsourced figures (guidance, not measurements)

"3–5x" build-time cut (Pack 8), "40–60%" APK/AAB size cut (Pack 4), "30–50%"
smaller AAB splits (Pack 7), "15s to <1s" Config Cache startup (Pack 1), "~5–20s
saved" (Pack 8), "KSP 2x faster" (Pack 3), "40%" APK shrink from omitting x86
(Pack 5), "60+ seconds" sync (decoder row 8). Same Gemini-cheat-sheet pattern as
every other set — direction right, numbers unverified for Glenn's apps.

### 11.8 What the book does not cover

- **No Play target-SDK deadline.** The book says "match Google Play's current annual
  target" but never names API 36 (required for new apps/updates since 31 Aug 2026)
  or the 1 Feb 2027 API 35+ update block. LexiForge and IndiOSINT are both on
  `targetSdk 35` (verified on main) — the deadline is the audit's finding, not the
  book's.
- **No KTS migration path for Groovy repos.** IndiOSINT is Groovy (`build.gradle`,
  `settings.gradle`) — the book is KTS-only and never addresses migration. Groovy →
  KTS is a decision (and a diff Glenn reviews), not a snippet swap.
- **No `libs.versions.toml` adoption path.** The book assumes the catalog exists;
  none of Glenn's repos has one. The migration (one module at a time, catalog first,
  aliases second) is not in the book.
- **No release.yml / signing decision.** Pack 7 teaches signing mechanics; it does
  not answer who holds the Upload Key, where the keystore lives, or whether the
  signing route is Azure Trusted Signing vs SignPath vs unsigned (Windows book D1).
- **No JankStats/FrameMetrics, no Macrobenchmark setup code, no Perfetto
  walkthrough** — same measurement gap the perf book left (in-app frame measurement
  still has no source in any set).

---

## 12. Verified repo facts (checked against origin/main, 2026-12-04)

| Fact | Repo | Value on main |
|---|---|---|
| `ndkVersion` | LexiForge | `"27.0.12077973"` (r27) — flag required, absent |
| `ndkVersion` | IndiOSINT | `'27.0.12077973'` (r27, Groovy) — flag status in CMakeLists unverified |
| `ndkVersion` | Tagger | `flutter.ndkVersion` (Flutter-managed, not pinned) |
| `compileSdk` / `targetSdk` | LexiForge | 35 / 35 |
| `compileSdk` / `targetSdk` | IndiOSINT | 35 / 35 (Groovy `build.gradle`) |
| `compileSdk` / `targetSdk` | Tagger | 36 / `flutter.targetSdkVersion` (Flutter-managed) |
| `minSdk` | LexiForge / IndiOSINT / Tagger | 26 / 30 / 26 |
| `abiFilters` | LexiForge | `arm64-v8a` only (decoder row 13 already answered) |
| `abiFilters` | Tagger | 64-bit only (comment cites ~30% bloat saving) |
| `isMinifyEnabled` / `minifyEnabled` | LexiForge / IndiOSINT / Tagger | `true` (all three, release block) |
| `isShrinkResources` | LexiForge | **absent** (release block has minify + proguard files only) |
| `ANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES` | LexiForge | **absent** from CMake arguments |
| `-Wl,-z,max-page-size=16384` | LexiForge | **absent** anywhere in the build |
| `libs.versions.toml` | All five repos | **absent** (only hit: vendored llama.cpp example in IndiOSINT) |
| CI builds release? | LexiForge / IndiOSINT | **No** — LexiForge CI runs only `testDebugUnitTest`; IndiOSINT CI runs `assembleDebug` + `testDebugUnitTest` |
| 16 KB CI gate? | LexiForge / IndiOSINT | **No** — no readelf/zipalign step in either workflow |
| `mapping.txt` archived in CI? | LexiForge / IndiOSINT | **No** |
| Native code present | IndiOSINT | Yes — `llama_bridge.cpp`, `security_core.cpp` + vendored llama.cpp |
| Native code present | LexiForge | Yes — `src/main/cpp/CMakeLists.txt`, `c++_shared` STL |
| Version name | LexiForge | `0.1.0-alpha` (stale — v0.2.0-alpha released; same Q8 note as the Windows book's CMake 0.1.0 vs tag v2.3.0) |
| Gradle flavor | LexiForge / IndiOSINT / Tagger | KTS / **Groovy** / **Groovy** (Flutter) — the book is KTS-only |

---

## 13. Per-repo fit

| Pack | LexiForge | IndiOSINT | Pathfinder spoke | Tagger | Vision-Engine |
|---|---|---|---|---|---|
| 1 KTS & catalogs | ★ first (no catalog) | ★ (no catalog; Groovy) | ★ (no catalog) | ○ (Flutter-managed) | ★ (no catalog) |
| 2 Flavors | ○ forward (slim/full tiers) | ○ forward | — | — | — |
| 3 BOMs/KSP/build-logic | ★ first (Room-heavy) | ★ (Room-heavy; Groovy) | ○ | ○ | ○ |
| 4 R8 & retrace | ★ first (K2) | ★ (K2) | ★ | ★ (release APKs) | ★ |
| 5 NDK/CMake/ABIs | ★ first (K1) | ★ (llama bridge) | — Kotlin-only | ○ (FFmpegKit AARs) | — Kotlin-only |
| 6 16 KB compliance | ★ first (K1) | ★ (K1) | — unless native added | ★ (FFmpegKit AARs) | — unless native added |
| 7 Signing/bundletool | ★ first (no Upload Key) | ★ (no Upload Key) | ○ | ★ (sideload APKs) | ○ |
| 8 Build speed/caches | ★ (Latitude dev) | ★ | ★ | ○ | ★ |
| 9 Android CI/CD | ★ first (K2) | ★ (CI debug-only) | ★ (spoke CI) | ○ | ★ |
| 10 Gallery/decoder | ★ all | ★ all | ★ all | ★ all | ★ all |

**No pack fits nothing** — every pack lands on at least one repo. The narrowest are
Pack 2 (flavors — forward pattern, no repo ships a dual edition today) and Pack 5/6
for the spoke and Vision-Engine (Kotlin-only as described; they apply only if/when
native code is added).

### Packs speaking directly to K1 (16 KB) and K2 (minified release)

- **K1 — Pack 6 entire pack + Pack 5 §5.2–5.4.** The flag, the CMake argument, the
  zipalign step, the readelf gate, the device check, and the prebuilt-AAR warning —
  with the §11.1 script bug fixed first. Pack 10 Prompt 1 is the pre-written K1
  work order.
- **K2 — Pack 4 §4.2 + Pack 9 §9.2–9.3.** The release block already exists in
  LexiForge and IndiOSINT; what is missing is CI ever building it. Pack 9's
  `assembleProRelease` + 16 KB gate + `mapping.txt` archive is the K2 fix — after
  the §11.3–11.5 workflow corrections (SHA pins, paths filter, concurrency) and the
  §11.1 script fix.
- **The dated edge:** Play blocks API 35+ updates from **1 Feb 2027** (K1) and API 36
  has been required since **31 Aug 2026** (targetSdk 35 in both repos). The book does
  not name either date — the audit findings supply them.

### Decisions for Glenn (recorded here, not decided)

- **D1 — `libs.versions.toml` adoption across all four Android repos.** One module
  at a time, catalog first, aliases second. Touches every module's build file.
- **D2 — NDK 16 KB flag adoption (K1).** `-Wl,-z,max-page-size=16384` +
  `-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON` in LexiForge + IndiOSINT CMake
  arguments, plus the fixed readelf/zipalign CI gate. Dated: Play blocks API 35+
  updates from 1 Feb 2027.
- **D3 — CI builds the minified release (K2).** Add `assembleRelease` (+ lint +
  `mapping.txt` archive) to LexiForge `ci.yml` and IndiOSINT `android.yml`, with
  SHA pins, paths filter, and concurrency. Workflow-file changes are token-blocked
  for this VM — draft-from-here, Glenn applies it.
- **D4 — IndiOSINT Groovy → KTS migration.** The book is KTS-only; IndiOSINT is
  Groovy. Migrate or keep Groovy and translate the snippets — a diff Glenn reviews,
  not a snippet swap.
- **D5 — Free/pro flavors.** No repo ships a dual edition today. LexiForge's
  slim/full lexicon tiers are the natural flavor split if ever wanted — a product
  decision, not a build fix.
- **D6 — Upload Key & signing route.** Still open from the Windows book (D1):
  Azure Trusted Signing vs SignPath vs unsigned; who holds the keystore; where it
  lives.

---

## 14. Cross-references to the other sets

- **Kotlin 10-pack Pack 3** — the parent pack this set expands. §3.3's "NDK r28+
  defaults to 16 KB" is corrected by this book (§11.2: r27 with flag, r28 default).
  §3.1's catalog guidance is the same rule, expanded here to full KTS + build-logic.
  §3.4's R8/signing table is the same shape, expanded here with kotlinx-serialization
  and Room-entity rows.
- **Perf book Pack 3** (Startup & Baseline Profiles) — the release-build side of K2:
  Baseline Profiles only work on a minified release build; CI never building release
  means no Baseline Profile can ever be generated in CI. Pack 9's
  `assembleProRelease` is the prerequisite.
- **Perf book Pack 9** (Benchmarks/CI Gates) — the 15%/20%/20–25% regression-threshold
  inconsistency from that book applies to any perf gate added alongside Pack 9's
  workflow; pick one threshold per context.
- **Git/CI-CD Pack 3** — SHA pins (this book's workflow is tag-pinned; re-pin),
  `concurrency: cancel-in-progress` (this book's workflow lacks it), `paths:`
  filters (this book's workflow lacks them). The git-cicd notes are the authority
  for workflow shape; this book is the authority for the Android steps inside the
  workflow.
- **QA Pack 3** — CI gates (`testDebugUnitTest` + `lintVitalRelease`); this book's
  workflow runs `lintProDebug` in §9.2 and `lintProRelease` in §9.3 — reconcile to
  the QA gate shape when adopting.
- **Windows book Pack 9** — same three workflow corrections (windows-latest/VS 2022
  pin, tag-pinned actions, no release.yml anywhere). The Windows book's D3 (Inno
  GUID + release.yml) and this book's D3 (CI builds release) are the two halves of
  the same release story: one ships Windows, one ships Android.
- **Media/FFmpeg 10-pack Pack 9** — restates K1 for media `.so` libs (16 KB ELF
  alignment) and gives the Media3-vs-FFmpegKit APK-bloat answer; this book's Pack 6
  is the same rule with the CI gate attached.
- **MCP book Pack 6** — the vault's `--http` endpoint and the TCS DAW bridge are
  unaffected by this set (no Android build content); the `asyncio.to_thread` rule
  from perf Pack 6 is the Python-side analogue of this book's "never run heavy work
  during Configuration" rule.
