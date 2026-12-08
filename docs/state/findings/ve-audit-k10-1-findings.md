# Vision-Engine adversarial audit — Track K10-1: Pack 7 (Scoped Storage / SAF / DataStore) + Pack 5 (Lifecycle / Process Death / SavedState / Navigation)

- **Repo:** GhostMan612/Vision-Engine, main `8ffc585` (docs handbooks #17, merged 2026-12-05 03:31:48 UTC)
- **Worktree:** `~/workspace/ve-audit-k10-1` (detached, read-only, no edits made)
- **Handbook:** Kotlin Android 10-Pack Masterbook notes, `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` (1,539 lines); Pack 7 §7.1–7.4, Pack 5 §5.1–5.4. Packs 1–3 NOT re-audited (unchanged from the 4-pack; covered by the Kotlin-handbook audit).
- **Cross-checked against:** Dec-4 adversarial audit (`vision-engine-adversarial-audit-2026-12-04.md`), Kotlin-handbook audit (`vision-engine-kotlin-handbook-audit-2026-12-04.md`), Graphics audit, FFmpeg+QA audit. Open draft PRs #14, #15, #16, #19, #20 checked via `gh pr view --json files` + `gh pr diff 16`.
- **Verdict: 0 BLOCKER / 0 MAJOR / 2 MINOR new.** The Pack 7/5 lens finds the native storage + lifecycle shape largely sound or already filed: the grant lifecycle is correct except C-M13, the manifest write is R-M2 (covered by PR #16), process-death loss is K2-2, and most Pack 7/5 rules verify as N/A with zero-hit grep evidence. The two new findings are a mechanical picker-contract migration and an unrun process-death test.

---

## NEW FINDINGS

### P5-1 — MINOR — Folder picker uses the untyped `StartActivityForResult` contract + a hand-built Intent instead of `ActivityResultContracts.OpenDocumentTree()`

- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/AppRoot.kt:129-130` (launcher), `native/vision-android/src/main/kotlin/com/visionengine/android/saf/SafPicker.kt:19-29` (`buildTreePickerIntent`), `AppRoot.kt:143-151` (fallback launch)
- **Rule:** Pack 5 §5.3 — `rememberLauncherForActivityResult` is the modern replacement for `startActivityForResult`; Pack 7 §7.2 — the SAF picker shape is the typed `ActivityResultContracts` contract (the handbook's sample uses `OpenDocument()` for files; the tree equivalent is `OpenDocumentTree()`).
- **Evidence:** the launcher is created with the generic contract and the result is parsed by hand:
  ```kotlin
  val pickerLauncher = rememberLauncherForActivityResult(
      ActivityResultContracts.StartActivityForResult(),
  ) { result ->
      val uri = result.data?.data
      ...
  }
  ```
  `buildTreePickerIntent` hand-builds `Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)` with the READ+WRITE+PERSISTABLE flags and `DocumentsContract.EXTRA_INITIAL_URI`, and `launchPicker()` wraps the call in a try/catch that retries with a null initial URI. Everything the hand-built path does is expressible through the typed contract: `OpenDocumentTree()` accepts the initial URI as its launch input (`launch(picturesTreeUri())`), returns the `Uri?` directly (no `result.data?.data` parsing), and the same try/catch retry works as `launch(null)`.
- **Consequence:** none observed — the current path works and was device-verified in S3. The cost is hand-rolled duplication of a platform contract: one more manual parse site, one more place a cancelled result (`result.data == null`) must be handled by convention rather than by type. Mechanical, low-risk.
- **Fix shape:** replace the launcher with `rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> ... }`; `launchPicker()` becomes `pickerLauncher.launch(picturesTreeUri())` with the existing fallback as `pickerLauncher.launch(null)`; delete `buildTreePickerIntent` (keep `picturesTreeUri()`). No change to grant handling — `handlePickedFolder` / `handleRepickedFolder` are untouched.
- **PR plan:** one PR, `refactor(native): typed OpenDocumentTree picker contract` — `AppRoot.kt` + `SafPicker.kt` (+ delete the now-dead `buildTreePickerIntent` + its unit tests if any reference it). Laptop verify: full Gradle gate (`.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/`) + device check on the B160V (pick folder, re-pick a lost folder, cancel the picker — no regression). **Not covered by any open PR** (PR #16 touches `RenamerScreen.kt`/`RenamerViewModel.kt`, not `AppRoot.kt`).

### P5-2 — MINOR — Pack 5's `am kill` process-death test has never been run or documented

- **Files:** zero hits for `am kill`, `process death`, or `SavedStateHandle` in `docs/` + `blueprints/` (grep, 2026-12-05). No runbook step, no recorded result.
- **Rule:** Pack 5 §5.2 — "Test process death in 2 seconds via ADB. Background the app (Home button), run `adb shell am kill com.your.app`, then reopen from Recents. If any screen crashes with a null ID, move that ID into `SavedStateHandle`."
- **Evidence:** the failure mode the test guards is live in code, in exactly the fields K2-2 lists: `RenamerViewModel` plain vars `lastOutcome`, `lastEntries`, `lastExistingPaths`, `lastContentUris`, `treeDocumentId`, `restoredNames` (`RenamerViewModel.kt:91-97`) + 14 `StateFlow`s; `ViewerViewModel` `_selectedRecord` (`ViewerViewModel.kt:86-88`), `lastSources` / `loadedCount` / `loadGeneration` / `pipeline` (`:90-95`); `AppRoot.kt:119-120` `repickTarget` / `tab` as `remember`. After a process kill all of these are null/empty. No crash is expected — every consumer null-checks (`ViewerScreen.kt:70-71` branches on `selectedRecord != null`; `RenamerScreen` shows "Select a folder first" paths) — but that graceful-degradation claim has never been verified on device, and the silent state loss (back at tab 0, no folder selected, manifest reference gone) is exactly what the test is meant to surface and record.
- **Consequence:** untested, not broken-known. The test is also the acceptance check for the K2-2 restore PR — without a recorded baseline, that PR cannot demonstrate improvement.
- **Fix shape:** add the `am kill` steps to the S5 device runbook (`blueprints/standalone-v1/S5-DEVICE-RUNBOOK.md`, alongside the existing install/instrumented steps), then run once on the B160V (`adb -s 7040016025040287 shell am kill com.visionengine`, reopen from Recents) and record the observed state (which tabs/fields survive, which reset, any crash) in the runbook. No code change.
- **PR plan:** docs + device-check item — fold into the K2-2 process-death restore PR as its verification leg, or land as a one-commit runbook addition with the recorded result. Laptop/device verify: the B160V run itself. **Related, NOT duplicate, to QAP-5/QAD-5** (FFmpeg+QA audit: scripted install + cold-launch + logcat FATAL gate) — that is a different test (cold start crash detection); this is background → kill → reopen → state check.

---

## DUPLICATES — re-verified still present at 8ffc585 (not re-filed)

| ID | Finding (one line) | Current evidence at 8ffc585 |
|---|---|---|
| K2-2 | Zero `SavedStateHandle` anywhere; no launch-time restore | `grep SavedStateHandle native/ app/android` = 0 hits. `MainActivity.kt:13-18` does no restore; `AppRoot.kt:152-154` `LaunchedEffect(Unit)` only calls `refreshHealth()` (re-reads persisted URIs). Selected grant, viewer records + pagination, renamer plan + manifest + `restoredNames`, tab all plain in-memory state. |
| K2-4 | No back-stack; system Back from viewer detail exits the app | `grep NavHost\|NavController\|BackHandler\|toRoute native/` = 0 hits. `ViewerScreen.kt:70-78` detail is a conditional branch on `selectedRecord != null`; only a "Back" Button (`:261-262`, `onBack = { viewerViewModel.clearSelection() }`). No `BackHandler`. |
| V-M4 | `repickTarget` / `tab` are `remember`, not `rememberSaveable` | `AppRoot.kt:119-120`. `grep rememberSaveable native/` = 0 hits repo-wide. Subsumed by K2-2's broader fix. |
| C-M13 | Grant health never refreshed — `markHealthy` has zero callers | `GrantStore.kt:112` is the only `markHealthy` occurrence (the definition). `lastSeenHealthyMs` is set only at pick/re-pick time (`MainViewModel.kt:68,97`, only when the pick-time discovery had no warnings). `deriveFolderStates` (`GrantModel.kt:95-101`) reports HEALTHY from that stale timestamp + persisted-URI membership — a folder picked healthy in November still shows HEALTHY after its folder is deleted, until the OS drops the persisted grant. **Not covered by PR #16** (no `markHealthy` in its diff). |
| R-M2 | Manifest written after renames, non-atomically, millisecond-epoch name | `RenamerViewModel.kt:279-284`: `val epoch = System.currentTimeMillis()`, `val file = File(filesDir, "renames_$epoch.csv")`, `file.writeText(csv)` — direct write, after `executePlan` (`:255-266`). No `AtomicFile` anywhere in the repo (0 hits); no tmp+rename on main. **COVERED-BY-PR-#16**: diff replaces the epoch name with `"renames_" + UUID.randomUUID() + ".csv"` and publishes via sibling `.tmp` + `renameTo` (diff lines 466-477), with `.tmp`-leftover cleanup in `scanResumableManifests`. |
| R-M6 | Undo history only in memory; manifest file on disk is unresumable after process death | `_manifestFile` (`RenamerViewModel.kt:72-73`) is an in-memory `StateFlow<File?>`; after process death the CSV still exists in `filesDir` but nothing re-scans for it. **COVERED-BY-PR-#16**: `scanResumableManifests()` + `resumeManifest()` (diff lines 582+). |
| R-M1 | No re-discovery after execute; second Preview/Execute runs on a stale snapshot | No `rediscover` on main. **COVERED-BY-PR-#16**: adds `rediscover()` (`RenamerViewModel.kt` in the diff, line 327) + a UI call site (`RenamerScreen.kt` diff line 231). |
| R-M12 | No sealed `UiState` — 14 parallel `StateFlow`s in `RenamerViewModel` | Counted 14 at `RenamerViewModel.kt:44-88` (`selectedGrant, grantLost, discovery, plan, planCounts, skippedRows, previewFresh, executing, executeResult, manifestFile, undoResult, undoRemaining, reportText, error`) — unchanged from the Kotlin audit's corrected count. |
| K1-2 | `exportManifest` swallows `CancellationException` (generic catch around IO) | `RenamerViewModel.kt:393-410`: two `withContext(Dispatchers.IO)` blocks inside `try`, `catch (e: Exception)` at `:405-409`. Verbatim still present. Not covered by PR #16. |
| K1-12 | Empty catches hide grant-permission release failures | `MainViewModel.kt:117-118` and `:139-140`: `catch (e: Exception) { }` around `releasePersistableUriPermission` in `handleRepickedFolder` and `forgetFolder`. Verbatim still present. |

---

## STANDING GAP — recorded once, NOT filed as new

**DocumentsContract is still absent from the handbook (Pack 7 gaps, changelog item 12).** Pack 7 covers `OpenDocument` + Photo Picker + `FileProvider` only. The renamer's core API is still `DocumentsContract`, confirmed live in the code at `8ffc585`:

- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt:22` — `DocumentsContract.renameDocument(resolver, Uri.parse(documentUri), newName)` — the rename itself.
- `SafRenameBackend.kt:46-55` — `buildChildDocumentsUriUsingTree` for destination preflight.
- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/SafDiscovery.kt:43,52` — `getTreeDocumentId`, `buildChildDocumentsUriUsingTree` for enumeration.
- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/FolderDisplayName.kt:16,20` — `getTreeDocumentId`, `buildDocumentUriUsingTree` for display names.
- `native/vision-android/src/main/kotlin/com/visionengine/android/saf/SafPicker.kt:11` — `buildTreeDocumentUri` for the Pictures initial URI.

The gap stands exactly as recorded in the 4-pack audit. No finding is filed for it; the handbook simply does not cover the renamer's central API.

---

## VERIFIED SOUND / N/A — with grep evidence (a verified N/A is a result)

| Check | Handbook rule | Evidence at 8ffc585 | Verdict |
|---|---|---|---|
| SAF grant = READ+WRITE (Glenn's 2026-11-15 choice) | Pack 7 §7.2 `takePersistableUriPermission` READ+WRITE | `grantFlags()` = `FLAG_GRANT_READ_URI_PERMISSION or FLAG_GRANT_WRITE_URI_PERMISSION` (`GrantHealth.kt:17-20`); called at `MainViewModel.kt:53,89`; picker intent adds the same flags + `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` (`SafPicker.kt:21-23`). `persistedGrantUris` (`GrantHealth.kt:14-16`) filters for grants holding BOTH read and write. | **Sound** |
| Grant persisted + re-checked on launch + revoke-then-re-pick | Pack 7 §7.2 | Persisted via DataStore `GrantStore.save` (`MainViewModel.kt:71-75`); re-checked on first composition (`AppRoot.kt:152-154` → `refreshHealth` → `persistedGrantUris`); re-pick replaces the entry and releases the old grant (`MainViewModel.kt:84-127`); Forget removes the entry and releases the grant (`:129-148`); a system-revoked grant surfaces as `GrantState.LOST` (`GrantModel.kt:95-96`) with a Re-pick button. | **Sound** (except C-M13, above) |
| Never `File(uri.path)` on a `content://` URI | Pack 7 §7.4 / decoder row 11 | `grep "File(.*\.path)\|File(uri" native/` = 0 hits; `.path` usages are only logical `RenameEntry.path` strings (`RenameExecution.kt:365,388`). Metadata + pipeline stream via `resolver.openFileDescriptor(uri, "r")` (`AndroidMetadataExtractor.kt:19`, `MediaPipeline.kt:57`). | **Sound** |
| AtomicFile vs manual tmp+rename for manifests | Pack 7 §7.2 | On main: neither — direct `file.writeText(csv)` (R-M2, above). PR #16's manual `.tmp` + `renameTo` **is equivalent to `AtomicFile` for this use**: single writer, manifest read only after publish (undo/export), no concurrent reader during the write window; `.tmp` leftovers from a crash between write and rename are cleaned by PR #16's `scanResumableManifests`. `AtomicFile`'s backup-file advantage (preserving the previous version for concurrent readers) does not apply — the manifest is written once per batch and never read mid-write. No new finding; the handbook's own "or write to `target.tmp` + `renameTo(target)`" alternative is satisfied by PR #16. | **Answered; covered by PR #16** |
| FileProvider / share path | Pack 7 §7.4 | Zero hits for `FileProvider`, `ACTION_SEND`, `createChooser`, `EXTRA_STREAM` in `native/` and `app/android`. The manifest export uses SAF `ActivityResultContracts.CreateDocument("text/csv")` (`RenamerScreen.kt:69-70`) and writes via `resolver.openOutputStream(uri)` (`RenamerViewModel.kt:399-407`) — no file:// URI ever leaves the app. The only `absolutePath` exposure is display text (`RenamerScreen.kt:220`), never an Intent extra. No `FileProvider` declared in either manifest — correctly absent, there is nothing to share. | **N/A, correctly absent** |
| PickVisualMedia / broad media permissions | Pack 7 §7.2 (zero-permission photo picker) | Zero hits for `PickVisualMedia`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_EXTERNAL_STORAGE` in `native/`. `native/vision-app/src/main/AndroidManifest.xml` declares **zero permissions** (SAF-only by design). The viewer enumerates SAF-granted folders; the app never picks individual photos/videos, so there is no picker call site to convert. | **N/A, correctly absent** |
| DataStore used correctly (async, never blocking Main) | Pack 7 §7.2–7.3 | `GrantStore.kt`: `suspend edit{}`, cold `Flow` via `data.map{}`; collected with `collectAsStateWithLifecycle(initialValue = …)` (`AppRoot.kt:117-119`); `context.applicationContext` (`GrantStore.kt:84-85`). Zero `runBlocking` / `.data.first()` in `native/*/src/main`. | **Sound** (re-verified; Kotlin audit agreed) |
| SharedPreferences remaining | Pack 7 §7.2 (DataStore replaces SharedPreferences) | One hit in native main code: `native/debug_overlay/.../ChecklistStore.kt:8,16-17` — the debug overlay's own checklist store, a dev-only surface, not the app's data path. The app's grant store is DataStore. Dart side: `app/lib/settings_store.dart:10,19` uses Flutter's `shared_preferences` plugin for Flutter settings — plugin internals, out of this track's scope; recorded, not filed. | **Sound (native); observed (Dart)** |
| Tokens / keys stored | Pack 7 §7.3 (DataStore + Tink AEAD for tokens) | `grep -ri "token|apiKey|api_key|secret" native/*/src/main` = 0 hits. No auth, no tokens, no keys anywhere in native. | **N/A, verified** |
| SavedStateHandle — new Pack 5 angles (Binder 1 MB limit) | Pack 5 §5.1–5.2, decoder row 7 | No navigation arguments or Bundles exist at all: `grep "arguments|Bundle" native/*/src/main` returns only `MainActivity.kt:13` `onCreate(savedInstanceState: Bundle?)`. No payloads pass through navigation because there is no navigation (see below). Nothing can throw `TransactionTooLargeException`. | **N/A, verified** |
| Type-safe Navigation 2.8+ | Pack 5 §5.2 | No `NavHost`/`NavController`/`toRoute`/serializable routes (0 hits). The app has 3 top-level tabs switched by an `Int` (`AppRoot.kt:120,121-126`) and one sub-screen (viewer detail) as a conditional branch — there is no deep navigation to make type-safe. Correctly absent for tabs; the detail's missing back-stack is K2-4 (duplicate, above), not a navigation-framework gap. | **N/A for tabs; K2-4 for detail** |
| One-shot events: `Channel(BUFFERED)` vs `SharedFlow(0)` | Pack 5 §5.4 | Zero `Channel<`, `MutableSharedFlow`, `SharedFlow<`, `Toast`, `Snackbar` in native main code. The app has **no one-shot transient events at all**. The two error flows are persistent banners with explicit dismiss (`pickFailure`: `AppRoot.kt:165-175`; `error`: `RenamerScreen.kt:244-253`, `dismissError()` at `RenamerViewModel.kt:412-414`) — sticky by design, no `LaunchedEffect` on error, so no re-fire on rotation and no missed event. `Channel(BUFFERED)` is correctly absent; if a Snackbar is ever added, §5.4 is the pattern to use. | **N/A, correctly absent** |
| `collectAsStateWithLifecycle` | Pack 5 §5.2–5.3 | 26 usages of `collectAsStateWithLifecycle(`, **0** bare `collectAsState(` in native main code — count unchanged from the Kotlin audit's 26. Single Activity, Compose-only (`MainActivity.kt:13-18` `setContent`), so `repeatOnLifecycle` in an Activity/Fragment is N/A. | **Sound** |
| `rememberLauncherForActivityResult` / legacy `startActivityForResult` | Pack 5 §5.3–5.4 | Both launchers use `rememberLauncherForActivityResult` (`AppRoot.kt:129`, `RenamerScreen.kt:69`). Zero legacy `startActivityForResult` API calls. The folder picker's *contract* is the untyped one — P5-1 (new, above). The export launcher uses the typed `CreateDocument("text/csv")` — sound. | **Sound except P5-1** |
| INTERNET permission (native) | Pack 7 §7.1 zones (native has no network zone) | Zero `HttpClient`/`OkHttp`/`java.net.URL`/`Retrofit` in native main code; manifest declares no `INTERNET`. The Dec-4 M21 INTERNET gap is Flutter-side only (4A cloud erase) — native needs none. | **N/A, verified** |

---

## OPEN-PR COVERAGE (checked 2026-12-05)

| PR | Files | Relevance to this track |
|---|---|---|
| #14 `fix/flutter-rename-integrity` | Dart only (`app/lib/**`, `packages/rename_core/**`) | None — no native files. |
| #15 `fix/flutter-slideshow-manip-safety` | Dart + Flutter-side `app/android/.../ExifOps.kt`, `MainActivity.kt` | None for native vision-app. (Native `ExifOps` twin, C-M12, untouched.) |
| #16 `fix/native-rename-safety` | `RenamerViewModel.kt`, `RenameExecution.kt`, `RenamerScreen.kt`, vision-core `Manifest.kt`/`Plan.kt` + tests | **Covers R-M2** (tmp+rename publish + UUID name), **R-M6** (scan/resume manifests), **R-M1** (`rediscover()`), C-M4. Does **not** cover C-M13 (no `markHealthy`), K1-2, K1-12, K2-2, K2-4, P5-1, P5-2. |
| #19 `docs/handbooks-ffmpeg-2026-12-04` | Docs + FFmpeg PDF | None. |
| #20 `docs/handbooks-kotlin-android-2026-12-04` | Docs + Kotlin 10-pack PDF | None (the handbook this audit used). |

## SUGGESTED PR SPLIT (new findings only; duplicates keep their existing plans)

1. **`refactor(native): typed OpenDocumentTree picker contract`** — P5-1. `AppRoot.kt` + `SafPicker.kt`. Laptop verify: Gradle gate + B160V pick/re-pick/cancel check.
2. **Process-death test + runbook entry** — P5-2. Docs-only + one B160V `am kill` run; fold into the K2-2 restore PR as its verification leg if that PR lands first.

## METHOD NOTE

Every finding above was checked against the worktree at `8ffc585` by grep and by reading the cited files in full (not by trusting the prior audits' line numbers — several shifted: K1-2's catch is now at `RenamerViewModel.kt:405-409`, K1-12's empty catches at `MainViewModel.kt:117-118,139-140`). Counts re-verified: `collectAsStateWithLifecycle` 26 / bare `collectAsState` 0; `SavedStateHandle` 0; `rememberSaveable` 0; `AtomicFile` 0; `FileProvider` 0; `Channel`/`SharedFlow` 0; `Toast`/`Snackbar` 0; `NavHost`/`NavController`/`BackHandler` 0; `am kill` in docs 0.
