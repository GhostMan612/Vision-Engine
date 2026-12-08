# Vision-Engine 10-pack audit — Pack 6 (FGS/Notifications/Doze) + Pack 9 (Testing/Turbine/Migrations/Compose UI QA) + Pack 10 (revised gallery/decoder/Top 10) track — 2026-12-04

**Head:** main `8ffc585` ("docs(handbooks): add Kotlin Android master handbook set (#17)")
**Lens:** Kotlin & Android Complete 10-Pack Masterbook notes, `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` (1,539 lines, undated, API 34–36 / Kotlin 2.1.0 / Room 2.7.0 era). Pack 6 is §6.1–6.4 (typed FGS + permissions, 6-hour `dataSync`/`mediaProcessing` quota + `onTimeout()`, `shortService` 3-minute limit, `ServiceCompat.startForeground` 5-second rule, `POST_NOTIFICATIONS`, expedited WorkManager); Pack 9 is §9.1–9.4 (test source sets 85%+ JVM, `MainDispatcherRule`, Turbine `FakeRepo` test, `MigrationTestHelper`, Robolectric + `createComposeRule`, CI gate `testDebugUnitTest` + `lintVitalRelease`); Pack 10 is §10.1–10.4 (4 blueprints, 15-row decoder, Templates A–C rewritten, Top 10 Golden Rules — rules 9–10 are NEW: "Test Real Migrations" + "Verify Real Hardware"). Packs 1–3 are UNCHANGED from the 4-pack and were NOT re-audited; the Kotlin-handbook audit already covered them.
**Method:** read-only. Worktree `~/workspace/ve-audit-k10-3` (detached at `8ffc585`). No file modified, nothing cloned/fetched/pushed. Every claim verified by reading the file at head or by grep.
**Verdict for this track: 0 BLOCKER / 0 MAJOR / 0 MINOR new findings.** This is a real result, not an empty one: every item in the Packs 6/9/10 scope was checked against the code, and each lands in exactly one of three buckets — (a) a duplicate of an earlier audit, re-verified still present at `8ffc585`; (b) verified N/A with grep evidence (the API the pack teaches has no call site in this repo, and correctly so); or (c) verified sound. The two places a new finding was most likely (a foreground service for long renames/exports; a `MainDispatcherRule` gap in the ViewModel tests) were both investigated and refuted on the evidence — see "Considered and rejected" below. The Pack 7 (storage) and Pack 8 (performance) tracks own their own findings; this track does not duplicate them.

## Baseline facts (grep evidence — read before the item table)

- **Zero FGS:** `grep -rniE "ForegroundService|startForeground|ServiceCompat|foregroundServiceType"` over `native/` + `app/android/` (`.kt`, `.kts`, `.xml`): **0 hits**. No `<service>` element in any manifest.
- **Zero WorkManager:** `grep -rniE "WorkManager|CoroutineWorker|WorkerParameters|HiltWorker"`: **0 hits**. Zero `AlarmManager` / `JobScheduler` / `JobService`: **0 hits**.
- **Zero notifications:** `grep -rniE "NotificationManager|NotificationChannel|POST_NOTIFICATIONS|NotificationCompat"`: **0 hits**. No `<uses-permission>` in `native/vision-app/src/main/AndroidManifest.xml` at all — the app is SAF-only; the only manifest entries are the `MainActivity` (launcher, `android:exported="true"`).
- **Zero Room:** `grep -rniE "androidx.room|@Entity|@Dao|Migration\(|RoomDatabase|inMemoryDatabaseBuilder"`: **0 hits**. No SQLite in native (only DataStore Preferences in `GrantStore.kt`, per the Kotlin audit).
- **Zero coroutines-test / Turbine:** `grep -rnE "runTest|Turbine|StandardTestDispatcher|UnconfinedTestDispatcher|MainDispatcherRule|Dispatchers.setMain"` over `native/`: **0 hits**. Zero `kotlinx-coroutines-test` / `turbine` / `mockwebserver` in any `build.gradle.kts` test dependency. Zero Hilt (`hilt|dagger`): **0 hits**.
- **Zero `lintVitalRelease` in CI:** `grep -rn "lintVitalRelease" .github/`: **0 hits**.
- **Zero `@Keep`, zero proguard files:** `grep -rn "@Keep" native/`: **0 hits**; `find native/ -name "proguard*" -o -name "*consumer-rules*"`: nothing. `isMinifyEnabled = false` at `native/vision-app/build.gradle.kts:22` (R8 explicitly off).
- **Zero `viewModelScope`:** **0 hits** (Kotlin audit K1-1/K2-1, re-verified). All work launches from `rememberCoroutineScope()`: `AppRoot.kt:128` (`scope.launch` at `:136`, `:194`), `RenamerScreen.kt:73,115,154,192,230`, `ViewerScreen.kt:111,174`.
- **Zero `SavedStateHandle`:** **0 hits** (K2-2, re-verified). Zero `NavHost` / `NavController` / `composable(` in main code: **0 hits** (K2-4, re-verified). Zero `BackHandler`: **0 hits**.
- **Zero `Dispatchers.Main` in main code and in tests:** **0 hits** both. Zero `delay(` in main code. Zero `Channel(`/`SharedFlow`/`MutableSharedFlow` in main code.
- **`collectAsStateWithLifecycle()`: 29 usages in main code; plain `collectAsState()`: 0.** Pack 5's lifecycle-collection rule is fully honored (verified, not assumed).
- **`rememberLauncherForActivityResult` used for the SAF picker** (`AppRoot.kt:129`) and the manifest-export launcher (`RenamerScreen.kt:69`) — Pack 5's modern launcher pattern is followed.
- **Compose UI tests exist and use the Pack 9 §9.4 shape except the selector half:** `createComposeRule()` in `AppRootTest.kt:25`, `RenamerScreenTest.kt:31`, `ViewerScreenTest.kt`; `performClick()` used; `waitUntil(5_000)` at 7 sites (RenamerScreenTest ×4, ViewerScreenTest ×3). Test selectors are copy text (`onNodeWithText`) — QAP-4, duplicate. **Zero `TextField`/`BasicTextField`/`OutlinedTextField` in native main code** — there is no text input in the native app, so Pack 9's "text input" seam has nothing to test.
- **Test source-set split: 260 JVM unit tests / 17 instrumented = 94% JVM**, exceeding Pack 9 §9.1's 85%+ rule. Instrumented tests are 4 files + 1 helper (`ExtractorDeviceTest`, `PipelineDeviceTest`, `UriPipelineDeviceTest`, `ThumbsDeviceTest`, `TestDocsProvider`) — all genuinely device-needing (SAF `ContentProvider`, real `Bitmap` decode on device).
- **`runBlocking` in tests: 39 sites** — all inside K3-6's scope (migrate to `runTest`); listed as K3-6 evidence below, not a new finding.
- **No custom `Application` class.** No `productFlavors`: **0 hits**.

## Item-by-item verification (the brief's 9 tasks, each resolved)

### 1. Foreground services — N/A WITH REASONING (not a finding)

No FGS is declared or started anywhere (0 hits, see baseline). The question is whether that is a gap. The long operations in this app are: rename batches (`RenamerViewModel.execute`, `RenamerViewModel.kt:221`, a `suspend fun` launched from composition scope at `RenamerScreen.kt:192`), undo (`:312`, launched at `RenamerScreen.kt:230`), thumbnail page loads (`ViewerViewModel.loadMore`, `:192`, launched at `ViewerScreen.kt:111,174`), and the Flutter-side MP4 export (FFmpegKit, Dart side). Every one of them is **user-initiated, foreground-UI-bound, and watched**: the user taps a button and stays on the screen while it runs. Doze does not apply to foreground work, and there is no deferrable/periodic/sync work in the app at all — no sync, no downloads, no backups, no periodic job — so WorkManager has no call site either (0 hits).

The only exposure is the one the Kotlin audit already filed: the work is launched from composition scope, so **rotation** cancels a batch mid-flight (K1-1/K2-1, duplicate), and **process death** loses in-memory state (K2-2, duplicate). Backgrounding (Home button) does not dispose the composition, so the coroutine keeps running while the app is stopped; the residual risk is LMK killing the backgrounded process mid-batch, which is exactly the process-death exposure K2-2 files and which open draft PR #16 addresses for the rename path with a planned manifest written before execute plus `scanResumableManifests()` / `resumeManifest()`. There is no *additional* Pack 6 gap beyond K1-1/K2-1/K2-2 + PR #16. Filing "no FGS" as its own finding would triple-count the same root cause. **Pack 6 is N/A-with-reasoning for this repo: no backgrounded work exists by design.**

The handbook names Vision-Engine's `mediaPlayback` / `dataSync` export as the Pack 6 case — but the app has no media playback and no sync/export service; the "export" is the manifest share (`RenamerViewModel.exportManifest`, `:393`) and the Flutter MP4 build, both foreground, seconds-to-minutes, user-watched. No FGS type fits them, and no `onTimeout()` / 6-hour quota question arises without an FGS to time out.

### 2. Notifications / POST_NOTIFICATIONS — N/A (not a finding)

Zero notification code (0 hits), zero `POST_NOTIFICATIONS`. All feedback is in-UI; the one feedback gap (no progress affordance on long operations) is already filed as Graphics audit G-1 — **do NOT re-file G-1**. The further question — does a backgrounded long operation complete with no user-visible signal the user would need? — is answered no on the evidence: no long operation runs backgrounded (see item 1), and the rename/export complete while the user is watching the screen that reports the result. There is nothing to notify about. Correctly absent.

### 3. Doze impact / expedited WorkManager — N/A

No WorkManager exists (0 hits), so the expedited-work pattern (§6.4) has no call site. Doze defers network/alarms/jobs; this app has no network (native), no alarms, no jobs. Nothing for Doze to defer. N/A.

### 4. MainDispatcherRule — DUPLICATE K3-6 (no new angle)

Zero `MainDispatcherRule` / `setMain` / `StandardTestDispatcher` / `UnconfinedTestDispatcher` in tests (0 hits) — but also **zero `Dispatchers.Main` usage anywhere in main code or tests** (0 hits both), and ViewModels do not use `viewModelScope`, so no test can crash on an unset Main dispatcher. There is no crash risk for a `MainDispatcherRule` to fix. The real gap is the one K3-6 already files: no `kotlinx-coroutines-test` dependency at all, so tests use `runBlocking` (39 sites, e.g. `RenamerScreenTest.kt:123,145,174`, `RenamerViewModelTest.kt:107,127,163,183,199`) with real dispatchers and real time instead of `runTest` + virtual clock. Those 39 sites are K3-6's migration list, not a new finding. **DUPLICATE K3-6.**

### 5. MigrationTestHelper — N/A (no Room)

Zero Room/SQLite in native (0 hits, re-verified at `8ffc585`). `MigrationTestHelper` (§9.2, §9.4) and Top 10 Rule 9 ("Test Real Migrations") have nothing to apply to. The DataStore Preferences in `GrantStore.kt` has no schema to migrate. **N/A, with evidence. Do NOT file.**

### 6. Robolectric + createComposeRule — SOUND except the QAP-4 half (duplicate)

The app uses Robolectric 4.17 + `createComposeRule()` for Compose UI tests on the JVM with zero emulator overhead — exactly Pack 9 §9.2's shape. The tests exercise the right seams for this app: clicks (`performClick()` in all three UI test files) and `waitUntil(5_000)` polling (7 sites). Text input is N/A (zero `TextField` in native main code — there is nothing to type into). `testTag` semantics are the missing half: zero `testTag` in main code, 77 `onNodeWithText` queries — that is QAP-4, already filed by the QA audit, **DUPLICATE QAP-4**, not re-filed here. `MainDispatcherRule` is not used by these tests — but as established in item 4, nothing in them touches `Dispatchers.Main`, so that is not a gap; it is K3-6's dependency gap. No new finding.

### 7. lintVitalRelease — DUPLICATE K2

Zero `lintVitalRelease` in `.github/` (0 hits, re-verified at `8ffc585`). CI never builds a minified release. The Kotlin audit filed this as K2. **DUPLICATE K2, do NOT re-file.** (The native release also has R8 explicitly off — `isMinifyEnabled = false`, `vision-app/build.gradle.kts:22` — which is Dec-4 C-M11's native half; see duplicates table.)

### 8. Pack 10 new decoder rows (9, 10, 14, 15) + Top 10 rules 9–10 — all duplicates or N/A

| Row / Rule | Status at `8ffc585` |
|---|---|
| Row 9 — `SecurityException` starting FGS on Android 14+ | **N/A.** No FGS exists (0 hits). There is no `startForegroundService()` call to throw. |
| Row 10 — Android 15+ kills `dataSync` FGS after 6 hours | **N/A.** No `dataSync` (or any) FGS exists. No `onTimeout()` to override. |
| Row 14 — ViewModel `StateFlow` unit test hangs/flakes (`MainDispatcherRule` + `runTest` + Turbine) | **DUPLICATE K3-6.** Still true: 0 hits for all three tools. The 39 `runBlocking` sites are the migration list. |
| Row 15 — JVM tests green but release APK crashes on phone (`lintVitalRelease` + ADB cold-start logcat smoke) | **DUPLICATE K2 + DUPLICATE QAP-5/QAD-5.** `lintVitalRelease` absent from CI (0 hits); no scripted ADB smoke gate exists (QAP-5/QAD-5 filed it). |
| Rule 9 — "Test Real Migrations" | **N/A.** No Room (0 hits). |
| Rule 10 — "Verify Real Hardware" (`lintVitalRelease` + physical ADB smoke before tagging) | **DUPLICATE K2 + DUPLICATE QAP-5/QAD-5.** Same evidence as row 15. |
| Dropped row — `productFlavors` | **N/A.** Zero `productFlavors` usage. The API still appears in Pack 3; only the decoder row is gone. |
| Dropped row — `@Keep` | **N/A as a row; DUPLICATE C-M11 as a gap.** Zero `@Keep` (0 hits), zero proguard files, R8 explicitly off (`isMinifyEnabled = false`). There is nothing for `@Keep` to protect until R8 is enabled, and enabling R8 is C-M11's release-gate fix. |
| Dropped row — `adb reverse` | **N/A.** The handbook's `adb reverse` is a generic example (port 8787); the repo's ADB usage is covered by K3-9 (smoke-gate legs) and QAP-5/QAD-5 (scripted gate). No gap left by the dropped row. |

### 9. Pack 10 blueprints A–D — all duplicates or N/A

| Blueprint | Status at `8ffc585` |
|---|---|
| A — Offline-First SSOT Stack (UI — `StateFlow` — Room SSOT — OkHttp/API) | **DUPLICATE K2-3** (Room media index vs filesystem-scan-as-design — Glenn's decision, do not re-litigate). The SSOT here is the filesystem/MediaStore, not Room; there is no OkHttp/API layer in native at all. |
| B — Process Death & Nav Guard (`@Serializable` Route — `SavedStateHandle` — IDs only — `WhileSubscribed(5000)`) | **DUPLICATE K2-2.** Zero `SavedStateHandle`, zero `NavHost`, zero `BackHandler`. The `WhileSubscribed(5000)` half is sound: `collectAsStateWithLifecycle()` is used 29 times, plain `collectAsState()` 0 times. |
| C — API 34–36 FGS & Scoped Storage (`foregroundServiceType` — SAF + `FileProvider` — `onTimeout()` + `stopSelf` — DataStore + Tink AEAD) | **FGS half: N/A** (item 1). **SAF/`FileProvider`/DataStore half: the Pack 7 track's scope** — do not duplicate its findings. (Note for the parent: no `FileProvider` usage was found in this track's greps — the Pack 7 track owns that question.) |
| D — Perf, 16 KB & Verified QA (StrictMode + BaselineProf — 16 KB ELF + R8 Full — `runTest` + Turbine + `MigrationTestHelper` + ADB Smoke) | **DUPLICATES K3-5 (16 KB) + K2/C-M11 (R8/release gate) + K3-6 (`runTest`/Turbine) + QAP-5/QAD-5 (ADB smoke).** `MigrationTestHelper` is N/A (no Room). StrictMode/Baseline Profiles are the Pack 8 track's scope. |

**No blueprint-level gap exists that none of the prior audits filed.** Stated explicitly, as the brief requires.

## Duplicates — already filed, re-verified still present at `8ffc585`

| Earlier ID | Finding | Status at `8ffc585` |
|---|---|---|
| K1-1 / K2-1 (Kotlin audit) | Zero `viewModelScope`; all work launched from `rememberCoroutineScope()` (`AppRoot.kt:128`). Rotate mid-execute cancels the batch. | **Still present, verbatim.** Re-verified: 0 `viewModelScope` hits; all launches from composition scope (`AppRoot.kt:128,136,194`; `RenamerScreen.kt:73,115,154,192,230`; `ViewerScreen.kt:111,174`). PR #16 does not fix it (0 `viewModelScope` hits in its diff). |
| K2-2 (Kotlin audit) | No process-death recovery: zero `SavedStateHandle`, no launch-time restore. | **Still present.** Re-verified: 0 `SavedStateHandle` hits. The `am kill` test (Pack 5 §5.2) has never been run on this app as far as the repo records. |
| K2-3 (Kotlin audit) | No persistent media index / repository layer: every open is a full SAF re-enumeration + re-decode. | **Still present.** Glenn's decision (Room index vs filesystem-scan-as-design) — not re-litigated. |
| K2-4 (Kotlin audit) | No back-stack: system Back from viewer detail exits the app. | **Still present.** Re-verified: 0 `NavHost`/`NavController`/`BackHandler` hits. |
| K2 (Kotlin audit) | CI never builds a minified release (`lintVitalRelease` absent). | **Still present.** Re-verified: 0 `lintVitalRelease` hits in `.github/`. |
| K3-3 (Kotlin audit) | No Gradle, Flutter, or Dart job in CI; python-only. | **Still present.** `.github/workflows/` contains only `python-app.yml` (re-verified by the QA audit; unchanged since). |
| K3-5 (Kotlin audit) | 16 KB ELF alignment unproven for the Flutter shell's native libs. | **Still present.** (Pack 8 track owns the performance angle; this track re-verifies only that nothing in Packs 6/9/10 changes it.) |
| K3-6 (Kotlin audit) | Zero `runTest`, no `kotlinx-coroutines-test`, no Turbine in any test dependency. | **Still present.** Re-verified: 0 hits for `runTest\|Turbine\|StandardTestDispatcher\|UnconfinedTestDispatcher\|MainDispatcherRule\|Dispatchers.setMain` across all of `native/`; zero coroutines-test/turbine in build files. The 39 `runBlocking` test sites are the migration list. |
| K3-9 (Kotlin audit) | Handbook 4-point smoke gate is 1 of 4 legs documented (airplane-mode only). | **Still present.** QAP-5/QAD-5 (scripted gate) is the related executable artifact, not a duplicate. |
| C-M11 (Dec-4 audit, native half) | Release gate entirely absent (R8 off, no shrinking, no 16 KB check). | **Still present.** Re-verified: `isMinifyEnabled = false` (`vision-app/build.gradle.kts:22`); zero `@Keep`; zero proguard files. |
| QAP-4 (FFmpeg+QA audit) | Native Compose UI tests query by copy text: zero `testTag` hooks (77 `onNodeWithText` queries). | **Still present.** The `waitUntil(5_000)` half of Pack 9 §9.4 IS honored (7 sites) — only the selector half is missing. |
| QAP-5 / QAD-5 (FFmpeg+QA audit) | No scripted ADB smoke gate (install + cold launch + logcat FATAL check exists nowhere). | **Still present.** Pack 10 row 15 / Rule 10 point at the same gap; not re-filed. |
| G-1 (Graphics audit) | No progress affordance on any long-running operation. | **Still present.** Pack 6's notification angle does not add to it (item 2). |

## Coverage matrix vs open PRs

| Item | PR #14 (Dart rename) | PR #15 (Dart slideshow) | PR #16 (native rename) | PR #19 (FFmpeg handbooks) | PR #20 (10-pack handbooks) |
|---|---|---|---|---|---|
| FGS / WorkManager / notifications (all N/A) | — (Dart only) | — (Dart only) | **Not covered** (0 FGS/WorkManager/testTag/`viewModelScope` hits in diff) | — (docs) | — (docs) |
| K3-6 (`runTest`/Turbine) | — | — | **Not covered** (0 `runTest` hits in diff; keeps `suspend fun` shape + `runBlocking` tests) | — | — |
| K2 (`lintVitalRelease`) | — | — | — | — | — |
| QAP-4 (`testTag`) | — | — | **Not covered** (touches `RenamerScreen.kt`, adds no `testTag`) | — | — |
| QAP-5/QAD-5 (ADB smoke) | — | — | — | — | — |

(PR #14/#15 touch zero native files. PR #19/#20 are docs-only: handbook PDFs + README + manifest.)

## Verified N/A (with grep evidence — a verified N/A is a result)

- **Foreground services — N/A, zero presence, correctly absent.** 0 hits for FGS/ServiceCompat/`foregroundServiceType`; no `<service>` in any manifest. No backgrounded work exists by design (item 1).
- **WorkManager / AlarmManager / JobScheduler — N/A, zero presence.** 0 hits. No deferrable/periodic/sync work exists in the app.
- **Notifications / `POST_NOTIFICATIONS` — N/A, zero presence.** 0 hits. All feedback is in-UI; no backgrounded completion to signal.
- **Room / SQLite / `MigrationTestHelper` — N/A, zero presence.** 0 hits for Room/`@Entity`/`@Dao`/`Migration(`/`RoomDatabase`. Top 10 Rule 9 has nothing to apply to.
- **OkHttp / MockWebServer (native) — N/A, zero presence.** No native HTTP client exists (the cloud-erase HTTP boundary is Dart-side; QAD-2 filed it). Pack 9's MockWebServer has no native call site.
- **Hilt / `HiltAndroidRule` — N/A, zero presence.** 0 `hilt|dagger` hits. No DI framework in the app.
- **FGS decoder rows 9–10 — N/A.** No FGS exists for either row to apply to.
- **`productFlavors` — N/A.** 0 hits; no flavors defined.
- **Text-input UI testing — N/A.** Zero `TextField` in native main code; there is nothing to type into.
- **Custom `Application` class — N/A (absent).** No `Application` subclass exists, so Pack 6 §6.4's "idempotent channel setup in `Application.onCreate`" has no home — moot, since there are no notifications or channels.
- **Doze / expedited work — N/A.** No WorkManager, no network, no alarms, no jobs for Doze to defer.

## Verified sound (no finding)

- **Lifecycle collection is fully correct (Pack 5).** `collectAsStateWithLifecycle()`: 29 usages in main code; plain `collectAsState()`: 0. The backgrounded-UI battery drain the rule exists to prevent cannot occur.
- **Modern activity-result launchers are used (Pack 5 §5.3).** `rememberLauncherForActivityResult` for the SAF folder picker (`AppRoot.kt:129`) and the manifest-export launcher (`RenamerScreen.kt:69`) — no legacy `startActivityForResult` / `requestCode` anywhere.
- **`android:exported` is set correctly (Pack 3 §3.2, via Pack 10's manifest rules).** Every Activity/Receiver with an `<intent-filter>` sets it explicitly (`vision-app` MainActivity, debug-overlay manifest, androidTest manifest). Installation cannot fail on the API 31+ rule.
- **No permissions declared, none needed (SAF-only).** Zero `<uses-permission>` in the vision-app manifest — the app's entire file access is SAF grants. Consistent with the Dec-4 audit.
- **Test source-set split exceeds Pack 9 §9.1's 85%+ JVM rule.** 260 JVM / 17 instrumented = 94% JVM; the 17 instrumented tests are genuinely device-needing (SAF provider, real decode).
- **Compose UI tests follow the Pack 9 §9.4 shape except the selector half.** Clicks (`performClick`), `waitUntil(5_000)` polling (7 sites), Robolectric + `createComposeRule()` on JVM. Only `testTag` is missing — QAP-4's finding, not this track's.
- **No `Dispatchers.Main` anywhere, no `delay(` in main code, no `Channel`/`SharedFlow` one-shot events in main code.** There is no one-shot-event pattern to get wrong (Pack 5 §5.4's `Channel(BUFFERED)`-vs-`SharedFlow(0)` choice has no call site — the app has no snackbars/toasts/navigation events in native code).

## Considered and rejected (not filed — the two closest calls, with reasoning)

- **"Add a foreground service for the rename batch / MP4 export" (Pack 6).** Rejected as a finding. The rename batch is user-initiated, foreground, and seconds-long; the MP4 export is the same shape on the Flutter side. Neither is a "user-visible ongoing task" in the handbook's sense (mic recording, GPS tracking, media playback) — there is no playback, no recording, no tracking. A `dataSync` FGS would be the wrong tool (6-hour quota, `onTimeout()` machinery) for a seconds-long watched operation, and WorkManager would be the wrong tool (deferrable work — a rename the user is watching is not deferrable). The real defects in this area are already filed: rotation cancels the batch (K1-1/K2-1), process death loses state (K2-2), the export await is unbounded with no cancel (FFM-3). An FGS would paper over none of them. If Glenn ever wants renames to survive the user leaving the app, the fix is K2-1 (ViewModel-owned scope) + PR #16's resumable manifest, not an FGS.
- **"Add `MainDispatcherRule` to the ViewModel tests" (Pack 9).** Rejected as a standalone finding. `MainDispatcherRule` exists to let JVM tests use `Dispatchers.Main`; no test in this repo touches `Dispatchers.Main` (0 hits), because the ViewModels don't use `viewModelScope` and the tests call `suspend fun`s directly under `runBlocking`. Adding the rule would be dead ceremony. The actual gap — no `kotlinx-coroutines-test` at all, so tests use real time instead of a virtual clock — is K3-6, and its PR plan (add the deps, migrate the 39 `runBlocking` sites to `runTest`) is the fix. This track adds the 39-site list to K3-6's evidence; it does not file a second finding for the same dependency.

## Suggested PR split (for the parent / Glenn's call)

**None from this track — there are no new findings to build.** The work this lens points at is the already-filed duplicates' PR plans, in their existing order:

1. **ViewModel-owned coroutine scope** (K1-1/K2-1): `RenamerViewModel.kt`, `ViewerViewModel.kt`, `MainViewModel.kt`, `RenamerScreen.kt`, `ViewerScreen.kt`, `AppRoot.kt` + rotation-cancel regression tests. Sequence after PR #16 merges (same files). Laptop verify: full Gradle gate.
2. **Process-death restore** (K2-2): `SavedStateHandle` for selected IDs + launch-time grant restore (needs Glenn's restore-scope decision: auto-restore + re-discover vs selection-only). Verify with the Pack 5 `am kill` test: background the app, `adb shell am kill com.visionengine`, reopen from Recents.
3. **Test pyramid tools** (K3-6): add `kotlinx-coroutines-test` + Turbine deps; migrate the 39 `runBlocking` test sites to `runTest` (+ the one `Thread.sleep` test at `ViewerViewModelTest.kt:71`). Laptop verify: `:vision-app:testDebugUnitTest`.
4. **Stable `testTag` hooks** (QAP-4): 3 screen files + 3 test files. Laptop verify: full Gradle gate.
5. **Scripted ADB smoke gate** (QAP-5/QAD-5): `tools/adb_smoke.ps1` + `tools/adb_smoke.sh`. Laptop verify: run both against the B160V.
6. **Release gate** (K2 + C-M11): `lintVitalRelease` in CI (Glenn's browser route — workflow file) + native R8 (`isMinifyEnabled`, keep rules). Laptop verify: minified release build + device smoke.
7. **Branch protection** (QAD-4): repo settings, Glenn-side — required check `build` on `main`.

**Laptop verification for all of the above:** `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/` in PowerShell with `$env:JAVA_HOME` / `$env:ANDROID_HOME` set per the repo runbook. **Do not merge Kotlin/Dart test PRs on python-only CI.**

## Handbook caveats applied

- No date/version printed — cite as "undated, API 34–36 / Kotlin 2.1.0 / Room 2.7.0 era" rather than assigning a date.
- Pack 6's table lists `dataSync` but not `mediaProcessing` (both share the 6-hour quota — the text names both); the gap is noted, moot here (no FGS).
- Pack 6 has no `startForegroundService()` vs `startService()` call-site distinction and no Doze-exemption / battery-optimization guidance — noted, moot here.
- Pack 9 defaults `MainDispatcherRule` to `UnconfinedTestDispatcher` (runs eagerly) — `StandardTestDispatcher` gives exact virtual-time control; prefer Standard for time-dependent tests (relevant to K3-6's migration, not a new finding).
- Pack 9's `MigrationTestHelper` needs exported schemas (`exportSchema = true`) — never stated in the pack; moot here (no Room).
- Pack 10 row 8's phrasing slightly overstates `WhileSubscribed(5_000)` (a stop-timeout, not a rotation guarantee) — same caveat as the 4-pack's old row 4; the `collectAsStateWithLifecycle()` usage it points at is verified sound here (29 usages, 0 plain).
- Pack 10's Templates A–C are the prompt shapes for the duplicates' PRs (Template A for K2-1/K2-2's ViewModel work, Template C for K3-6/QAP-5's QA gate) — cited as the fix shape, not as new findings.
- `DocumentsContract` is still absent from the set (Pack 7) — the renamer gap stands; it is the Pack 7 track's item, not this track's.
- No contradictions with the 4-pack notes on the rules that touch this repo (Packs 1–3 unchanged, verified section by section in the notes' changelog); no contradictions with the Compose, QA, FFmpeg, or Graphics handbooks on the rules that touch this repo.
