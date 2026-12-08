# Kotlin Android handbook audit — Architecture track (Pack 2 + Pack 4 blueprints A–C)

**Head:** main `b2f3503` ("fix(python): undo robustness, prefix edge cases, parity-probe cases; delete dead overlay tool (#13)")
**Lens:** Kotlin Android Master Handbook notes, `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` (786 lines, undated, API 34–36 / Kotlin 2.1.0 / Room 2.7.0 era). Pack 2 (§2.1–2.6) + Pack 4 blueprints A (UDF StateFlow loop), B (offline-first Room SSOT), C (process-death safety net) + Golden Rules 3, 4, 6.
**Method:** read-only. Worktree `~/workspace/ve-audit-kotlin-2` (detached at `b2f3503`). No file modified, nothing cloned/fetched/pushed.
**Verdict: NOT RECONCILED under this lens — 0 BLOCKERs, 3 MAJORs, 3 MINORs new.** The architecture is coherent as designed (filesystem-as-SSOT, SAF-only, no DI framework), but it has no process-death recovery at all, its long-running work is tied to composition scope instead of ViewModel scope, and it has no persistent media index. The Dec 4 audit's native MAJORs in this area (R-M12 no sealed UiState, C-M13 dead grant-health refresh, R-M4 Main-thread discovery) are all still open and are marked DUPLICATE below, not re-counted.

## New findings

### K2-1 — MAJOR — Long-running ViewModel work is launched from composition scope, not `viewModelScope`

**Handbook rule violated:** Pack 2 §2.5 — `viewModelScope` is the scope for work tied to the currently visible screen; it survives rotation and dies with the ViewModel. Pack 1 §1.4 structured concurrency — child coroutines live and die with their parent scope.

**Evidence:** Every ViewModel operation is a `suspend fun` launched from `rememberCoroutineScope()` in `AppRoot.kt:128`, passed down as `scope` to both screens:
- `RenamerScreen.kt:115` `selectGrant`, `:154` `preview`, `:192` `execute`, `:230` `undo`, `:73` `exportManifest`
- `ViewerScreen.kt:111` `openFolder`, `:174` `loadMore`
- `AppRoot.kt:128` itself launches `handlePickedFolder` / `handleRepickedFolder` / `forgetFolder` from the same scope (picker callback + FolderRow buttons).

`rememberCoroutineScope()` is cancelled when the composable leaves composition — on Activity recreation (rotation) the scope dies. `viewModelScope` appears **nowhere** in the repo (grep: zero hits in `native/`).

**Consequence (verified by reading the code, not by running it):** rotate the phone mid-`execute()` and the rename run is cancelled mid-batch. `executeLocked` (`RenamerViewModel.kt:247-310`) has no cancellation handling around the batch: renames already applied stay applied, the `finally` in `execute()` (`RenamerViewModel.kt:221-245`) only resets `_executing`, and the manifest write (`RenamerViewModel.kt:268-293`) never runs. The user ends up with files renamed on disk, no manifest, no undo, and no error — the Execute button simply re-enables. This turns Dec 4 R-M2 ("crash between last rename and manifest write leaves renamed files with no manifest") from a crash-only window into an everyday user action (rotation). Same shape, smaller blast radius, for `selectGrant` (`RenamerViewModel.kt:120-144`): cancellation mid-discovery leaves `_selectedGrant` set with `lastOutcome == null`, so the next Preview fails with "Discover a folder first" against a folder that looks selected.

**Not covered by open PRs:** PR #16 (`fix/native-rename-safety`) touches `RenamerViewModel.kt` and `RenamerScreen.kt` but keeps the `suspend fun` shape (`suspend fun preview()`, `suspend fun undo(...)` still present in its diff) and the screen still calls `scope.launch`. Verified from `gh pr diff 16`.

**Fix shape:** make the ViewModels own their scope — convert the public entry points to non-suspend event functions that `viewModelScope.launch { ... }` internally (`selectGrant`, `preview`, `execute`, `undo`, `exportManifest`, `openFolder`, `loadMore`, `handlePickedFolder`, `handleRepickedFolder`, `forgetFolder`); screens call them directly and drop the `scope` parameter. Keep the existing `withContext(Dispatchers.IO)` boundaries inside the locked helpers. Add a regression test: rotate (recreate) the composition mid-execute via a test harness that cancels the composition scope and asserts the batch still completes and the manifest is written — or, cheaper, assert `execute()` returns only after completion when launched from `viewModelScope` in a `runTest` with `StandardTestDispatcher`.

**PR plan:** one PR, `fix/native-viewmodel-scope`. Files: `RenamerViewModel.kt`, `ViewerViewModel.kt`, `MainViewModel.kt`, `RenamerScreen.kt`, `ViewerScreen.kt`, `AppRoot.kt`, + tests in `RenamerViewModelTest.kt` / `ViewerViewModelTest.kt`. Laptop gate: `.\gradlew.bat :vision-app:testDebugUnitTest` from `native/`.

### K2-2 — MAJOR — No process-death recovery anywhere: zero `SavedStateHandle`, no launch-time restore

**Handbook rule violated:** Pack 2 §2.2 + Blueprint C + Golden Rule 6 — tiny navigation IDs / selected tab in `SavedStateHandle`; re-hydrate full payloads from the store after process death. "Store tiny keys in `SavedStateHandle`; re-hydrate full payloads from Room after process death."

**Evidence:**
- `SavedStateHandle` appears **nowhere** in the repo (grep: zero hits in `native/` and `app/android/`).
- Selected grant, viewer records + pagination (`lastSources`, `loadedCount`), renamer plan + manifest + `restoredNames`, and tab all live in plain `ViewModel` fields / `remember` state. `MainActivity.kt` does no restore on launch; `AppRoot.kt:152-154` only calls `refreshHealth()` on first composition.
- The one durable store, `GrantStore` (DataStore Preferences, `GrantStore.kt`), survives process death — so the folders list reappears — but nothing re-selects the last folder or re-runs discovery. After a process kill the user is back at tab 0 with no folder selected and must re-pick + re-discover manually; viewer pagination and renamer plan are gone.
- Blueprint C's second half ("re-query Room") has no Room to re-query from (see K2-3) — and the re-discovery step that would substitute for it is not wired either.

**Partial DUPLICATE:** Dec 4 V-M4 already covers `repickTarget` / `tab` as `remember` instead of `rememberSaveable` (`AppRoot.kt:120-121`). That sub-part is NOT re-counted here. What is new is the ViewModel-level absence (no `SavedStateHandle` in any of the three ViewModels) and the missing launch-time restore.

**Fix shape:** (a) give `RenamerViewModel` / `ViewerViewModel` / `MainViewModel` a `SavedStateHandle` (via their factories) holding the selected grant URI + tab index — tiny strings/ints only, never payloads; (b) on launch, if a saved grant URI exists and is still in `GrantStore.entries`, auto-select it and re-run discovery (`selectGrant` / `openFolder`) so the screen re-hydrates without user action; (c) `rememberSaveable` for `tab` / `repickTarget` as Dec 4 V-M4 already specifies. Do NOT put records, bitmaps, plans, or manifests in `SavedStateHandle` (Binder size; handbook's "< 50 KB" is guidance, the real limit is Binder transaction behaviour).

**PR plan:** one PR, `fix/native-process-death-restore`. Files: `MainViewModel.kt`, `RenamerViewModel.kt`, `ViewerViewModel.kt`, `AppRoot.kt`, `MainActivity.kt` (pass-through only if needed), factories + tests. Laptop gate: `.\gradlew.bat :vision-app:testDebugUnitTest` + device check: background the app, `adb shell am kill com.visionengine` (or force-stop), relaunch, assert the last folder is re-selected and re-discovered. Needs Glenn's device-side confirmation; the unit half is host-verifiable.

### K2-3 — MAJOR — No persistent media index and no repository layer: every open is a full SAF re-enumeration + full re-decode

**Handbook rule violated:** Pack 2 §2.1 + Blueprint B — Room as Single Source of Truth; UI observes `Flow<List<Entity>>`; repository coordinates store + sync. The handbook's own per-repo table marks Vision-Engine "least direct" for Room SSOT ("filesystem/media is its source of truth more than Room"), so this is a design gap with a real cost, not a defect — Glenn's decision either way.

**Evidence:**
- No `Room` / `@Entity` / `@Dao` / `RoomDatabase` anywhere (grep: zero hits). No `Repository` class anywhere in `native/` (grep: zero hits). The de-facto repository is `MediaPipeline` (`MediaPipeline.kt`), called directly by `ViewerViewModel`; `SafDiscovery.discover()` (`SafDiscovery.kt:44`, synchronous, whole-tree `ContentResolver` query) runs on every folder open; `MediaPipeline.loadPage` then probes EXIF/video metadata per record and `thumbnailFor` decodes per thumb.
- `ThumbnailCache` (`Cache.kt:44-97`) is memory-only: 100 entries / 32 MB LRU, `HashMap` + `MutableList`, no disk persistence. Every cold start re-runs the full decode pipeline for visible thumbs. There is no incremental discovery, no search, no offline metadata, no change detection — the open cost is O(folder size) every time, in I/O + CPU.
- The only durable artifacts are `GrantStore` (grant URIs, DataStore) and manifest CSVs in `filesDir` (rename history). The UI even discloses the gap: `RenamerScreen.kt` shows "Clearing app data loses undo history."

**Cost (why MAJOR, not a note):** open cost scales with folder size with no ceiling; there is no query path at all (no "find by date / name / kind" without a full scan); and the thumbnail pipeline pays full decode on every process start. Dec 4's R-M7 (TOCTOU + O(n²) preflight) and C-M9 (cache thread-safety) are symptoms of the same missing layer, but this finding is the layer itself.

**Fix shape (decision first):** either (a) adopt a Room media index per Template 1 — `@Entity MediaEntity` (id, displayName, mime, sizeBytes, modifiedMs, kind, exif JSON or columns), `@Dao` returning `Flow<List<MediaEntity>>` + `@Upsert`, explicit `Migration` objects, SQL handbook governs (WAL 5-PRAGMA block, `user_version`, `BEGIN IMMEDIATE`, `VACUUM INTO` for backup — the Kotlin handbook's migration guidance is thinner than the SQL handbook and must not be followed alone); discovery becomes upsert-into-Room + UI observes the Flow; thumbnails gain a disk cache keyed by the same IDs; or (b) Glenn records "filesystem-scan is the design" and this finding closes as accepted. Do NOT build (a) without Glenn's call — it is the largest architecture change in this audit.

**PR plan (if Glenn picks (a)):** one PR per Template 1, `feat/native-room-media-index`. Files: new `native/vision-android/.../media/MediaDatabase.kt`, `MediaDao.kt`, `MediaEntity.kt`, `MediaRepository.kt`; `MediaPipeline.kt` (read-through to Room); `ViewerViewModel.kt` (observe Flow via `stateIn(WhileSubscribed(5_000))`); `SafDiscovery.kt` (upsert path); migration tests with `Room.inMemoryDatabaseBuilder` + `MigrationTestHelper`. Laptop gate: `.\gradlew.bat :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest` + device check on the B160V with a large folder. Design decision required first — see "Decisions needed" below.

### K2-4 — MINOR — No back-stack: system Back from the viewer detail exits the app instead of returning to the grid

**Handbook rule violated:** Pack 2 §2.6 (type-safe navigation; one-shot navigation events) + Blueprint A (one-shot nav via `Channel`). The app has no `NavController` and no `BackHandler` anywhere (grep: zero hits in `native/` and `app/lib/`).

**Evidence:** `ViewerScreen.kt:70-78` — detail view is a conditional branch on `selectedRecord != null` with a "Back" Button (`ViewerScreen.kt:270-272`, `onBack = { viewerViewModel.clearSelection() }`). There is no `BackHandler`, so the system back gesture/button pops the Activity instead of clearing the selection. Same shape for tabs: `AppRoot.kt:121` `tab` is an int with no back-stack, so Back from the Renamer/Viewer tab exits rather than returning to Folders.

**Fix shape:** add `BackHandler(enabled = selectedRecord != null) { viewerViewModel.clearSelection() }` in `ViewerScreen`, and `BackHandler(enabled = tab != 0) { tab = 0 }` in `AppRoot` (ties to K2-2's `rememberSaveable` tab). No `Channel` needed — this is state-driven back handling, not a one-shot nav event.

**PR plan:** fold into the K2-2 PR (same files, same area) or a one-line follow-up. Laptop gate: `.\gradlew.bat :vision-app:testDebugUnitTest` + device check (Back from detail returns to grid).

### K2-5 — MINOR — Debug overlay still on SharedPreferences with Main-thread synchronous reads

**Handbook rule violated:** Pack 2 §2.6 — "DataStore over SharedPreferences: Preferences DataStore runs asynchronously, exposes a reactive `Flow`, and never blocks the UI thread or throws parse errors."

**Evidence:** `native/debug_overlay/.../ChecklistStore.kt:8,16-17` — `context.getSharedPreferences("checklist", MODE_PRIVATE)`; `load()` (`:23-31`) does synchronous `getInt`/`getBoolean`/`getString` reads. Callers run on Main: `MainActivity.kt:66` `remember { mutableStateOf(store.load()) }` inside `setContent`, and `MainActivity.kt:59` `lifecycleScope.launch { runAutoChecks() }` (Main dispatcher; `runAutoChecks` calls `store.load()` + `store.save()`). Also `ChecklistStore.kt:14` exposes `val context: Context` publicly; it is constructed with the Activity (`MainActivity.kt:33` `ChecklistStore(this)`) and passed to `AutoChecks.launchOffline(store.context, ...)` — lifetime is the Activity's own `lazy` field so no leak beyond the Activity, but the public val invites misuse. Debug-only scope, tiny file — MINOR.

**Fix shape:** migrate `ChecklistStore` to Preferences DataStore (`preferencesDataStore("checklist")`, same key scheme), expose `Flow<List<ChecklistItem>>`, collect with `collectAsStateWithLifecycle()`; hold `applicationContext`, make the context private.

**PR plan:** one small PR, `fix/debug-overlay-datastore`. Files: `ChecklistStore.kt`, `MainActivity.kt` (debug_overlay). Laptop gate: `.\gradlew.bat :debug_overlay:testDebugUnitTest` (if the module has a test task; otherwise `:vision-app:testDebugUnitTest` + build the overlay).

### K2-6 — MINOR — Flutter settings are still SharedPreferences-backed while native moved to DataStore

**Handbook rule violated:** Pack 2 §2.6 (DataStore over SharedPreferences), applied to the Flutter half for consistency.

**Evidence:** `app/lib/settings_store.dart:5,10,19` — `package:shared_preferences/shared_preferences.dart`, `SharedPreferences.getInstance()`, synchronous getters (`getBool`/`getString` with defaults, `:24,39,45,51,57`). Keys: `prefixes`, `case_sensitive`, `recursive`, `eraser_endpoint`, `eraser_consent`.

**Caveat (honest):** no functional defect in Dart — `load()` is async, reads are cached in-memory, and Dart has no Main-thread blocking concept here. The native side correctly uses DataStore (`GrantStore.kt`); the Flutter side has no DataStore equivalent in the handbook (it is Android-native). This is a consistency note, not a bug: the two halves persist user settings through different mechanisms, and the Flutter store exposes no reactive stream, so settings changes are snapshot reads at construction. Verification limit: I did not trace whether settings changes propagate to already-constructed screens (PR #14 threads `settings` into `DcimScreen` at construction).

**Fix shape (optional):** none required; if Glenn wants parity, expose settings as a `Stream`/`ValueNotifier` from `SettingsStore` and have consumers subscribe, or document "snapshot at construction, restart to apply" as the behaviour. No PR proposed unless he asks.

## Duplicates of the Dec 4 audit (still open, not re-counted)

| Dec 4 ID | Finding | Status at `b2f3503` |
|---|---|---|
| R-M12 | No sealed `UiState` — 13 parallel `StateFlow`s in `RenamerViewModel`, 8 in `ViewerViewModel`, 5 in `MainViewModel` | Still open. PR #16 does not fix it. |
| R-M4 | Discovery runs `ContentResolver` I/O on Main | Still open. `RenamerViewModel.kt:144` `discover()` has no `withContext(IO)`. **Two more call sites with the same root cause found in this track:** `MainViewModel.kt:60` (`handlePickedFolder`) and `:96` (`handleRepickedFolder`) — both call `discover()` on the caller's dispatcher (composition scope → Main). (`ViewerViewModel.kt:145` is the correct shape — inside `withContext(Dispatchers.IO)`.) |
| C-M13 | Grant health never refreshed; refresh API dead | Still open. `GrantStore.markHealthy` (`GrantStore.kt:112`) has zero callers; `refreshHealth` (`MainViewModel.kt:46`) only re-reads persisted URIs. |
| C-M9 | `ThumbnailCache` not thread-safe, shared across two concurrent IO paths | Still open. `Cache.kt:48-52` plain `HashMap` + `MutableList`, `get`/`put` (`:66-95`) unsynchronized. |
| V-M4 | `repickTarget` / `tab` are `remember`, not `rememberSaveable` | Still open (`AppRoot.kt:120-121`). Subsumed by K2-2's broader fix. |
| R-M9–M11 | Debug overlay: auto-check results never reach UI; `focus_offline`/`launch_offline` false positives; concurrent runs clobber results | Still open. `MainActivity.kt:55` (button, `Dispatchers.IO`) and `:59` (`onCreate`, Main) launch `runAutoChecks()` independently — the concurrent-run shape R-M11 describes. |

## Covered by open draft PRs (not re-counted)

- **PR #16** (`fix/native-rename-safety`, draft) covers Dec 4 native B1, R-M1, R-M2, R-M6, C-M4. Verified from its file list (`RenamerViewModel.kt`, `RenameExecution.kt`, `RenamerScreen.kt`, `Manifest.kt`, `Plan.kt` + tests). It does **not** cover K2-1 (suspend-fun shape + `scope.launch` unchanged), K2-2, or K2-3.
- **PR #14** (`fix/flutter-rename-integrity`) and **PR #15** (`fix/flutter-slideshow-manip-safety`) touch only Flutter/Dart files (plus the Flutter host's `ExifOps.kt`/`MainActivity.kt` in #15); no native-architecture files. Nothing in this track is covered by them.

## Verified sound (no finding)

- **GrantStore / DataStore:** `GrantStore.kt:19,84-85` — `preferencesDataStore("vision_grants")`, `context.applicationContext`, async `edit{}`, `entries` as a cold `Flow`. Compliant with Pack 2 §2.6. No blocking reads on Main.
- **Lifecycle collection:** every native Compose collection uses `collectAsStateWithLifecycle()` — `AppRoot.kt:112-118`, `RenamerScreen.kt:45-67`, `ViewerScreen.kt:57-66`. Zero `collectAsState` in native main code. Debug overlay holds no `Flow` at all (plain `remember` state), so there is nothing to mis-collect there.
- **One-shot effects:** no `Channel`/`SharedFlow` exists because there are no one-shot effects in the native app — no navigation events, no toasts. Errors are sticky dismissible `StateFlow<String?>` state (`RenamerViewModel.error`, `ViewerViewModel.error`, `MainViewModel.pickFailure`) with explicit Dismiss buttons; that is the correct pattern for this UI, not a violation. Flutter's single snackbar (`settings_screen.dart:44-45`) is fired imperatively from a button handler — also the correct one-shot shape.
- **No DI framework, no Context leak in production code:** no Hilt/Koin/Dagger (grep: zero hits). Manual factories (`RenamerViewModelFactory`, `ViewerViewModelFactory`, `MainViewModelFactory`) pass only `filesDir` / `GrantStore` / nothing. `AppRoot.kt:100,106` uses `context.applicationContext` for both. `MediaPipeline` holds a `ContentResolver` (application-scoped service proxy, not an Activity reference). `SafRenameBackend` is created per-execute. No `GlobalScope` / `runBlocking` in production code (grep: zero hits in `native/*/src/main`).
- **Repository boundary, as designed:** no `Repository` class exists, but the UI never touches the filesystem/`ContentResolver` directly — every read goes ViewModel → `MediaPipeline`/`SafDiscovery` → `ContentResolver`. The SSOT is the live SAF tree and the layering is coherent for a filesystem-first app; K2-3 is about the missing persistent index, not about a boundary violation.
- **No `stateIn` / `WhileSubscribed(5_000)`:** none exists, and none is needed — there is no upstream cold repository `Flow` to convert (the only cold Flow, `GrantStore.entries`, is collected directly with an `initialValue` in `AppRoot.kt:113-115`). The 5 s rotation-keepalive benefit is moot without a `stateIn` conversion.

## Decisions needed from Glenn (nothing built until he calls these)

1. **K2-3: Room media index or filesystem-scan-as-design?** The largest decision in this track. Building the index is a Template 1 PR (Entity + DAO Flow + Upsert + explicit Migration, SQL handbook governs); recording the scan as the design closes K2-3 as accepted with no code.
2. **K2-1 vs PR #16 sequencing:** K2-1 touches the same two files PR #16 rewrites (`RenamerViewModel.kt`, `RenamerScreen.kt`). Build K2-1 after #16 merges (rebase onto the new main), or fold the scope move into #16 before it merges — Glenn's call; do not stack them blindly.
3. **K2-2 restore scope:** auto-restore the last grant + re-discover on launch, or restore selection only (user taps to re-discover)? The full auto-restore is the Blueprint C shape; the lighter version is less surprising if the folder moved.

## Handbook caveats applied

- WorkManager "guaranteed" is overstated (handbook's own caveat): eventual execution subject to constraints/Doze/quota, not guaranteed timing. No finding in this track depends on WorkManager timing — and no deferrable background work exists in the app today (no sync, no periodic backup, no pre-warm; the MP0–MP6 pipeline is foreground, on-demand loading while the user looks at the screen, for which `viewModelScope` — K2-1's fix — is the correct scope, not WorkManager). If a background pre-warm/index build is ever added, it is the WorkManager job per Template 2 (`@HiltWorker`, `Constraints(CONNECTED)`, `ExistingWorkPolicy.KEEP`, `Result.retry()` on `IOException`, rethrow `CancellationException`) — but that requires Hilt, which the repo does not have.
- `SavedStateHandle` "< 50 KB" is guidance, not a constant (handbook's own caveat); K2-2 stores only a URI string + tab int.
- The Kotlin handbook's Room migration guidance is thinner than the SQL handbook (no `BEGIN IMMEDIATE`, `user_version`, `busy_timeout`, WAL 5-PRAGMA block, `VACUUM INTO`, `STRICT`); K2-3's fix shape explicitly defers to the SQL handbook.
- `StateFlow` "conflates duplicates" is imprecise (handbook's own caveat) — not relied on anywhere in this track.
