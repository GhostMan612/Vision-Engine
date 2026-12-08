# Vision-Engine adversarial audit — Kotlin Android handbook lens (2026-12-04)

**Head:** main `b2f3503` ("fix(python): undo robustness, prefix edge cases, parity-probe cases; delete dead overlay tool (#13)")
**Lens:** Kotlin & Android Master Handbook, all 4 packs — notes at `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` (786 lines, undated, API 34–36 / Kotlin 2.1.0 / Room 2.7.0 era). Pack 1 (Kotlin core, coroutines, Flow), Pack 2 (architecture, Room, Hilt, WorkManager), Pack 3 (Gradle, NDK/16 KB, R8, ADB), Pack 4 (blueprints, decoder, prompt templates, Golden Rules).
**Method:** three parallel read-only tracks in detached worktrees at `b2f3503` (`~/workspace/ve-audit-kotlin-1/2/3`). No files modified, nothing cloned/fetched/pushed. Track findings files: `~/workspace/ve-audit-kotlin-1-findings.md` (language), `~/workspace/ve-audit-kotlin-2-findings.md` (architecture), `~/workspace/ve-audit-kotlin-3-findings.md` (build/release).
**Prior audit:** the Dec 4 adversarial deep-audit (`~/workspace/your_files/vision-engine-adversarial-audit-2026-12-04.md`, main `e5f25db`) is the baseline. Findings that duplicate it are listed as DUPLICATE, not re-counted. Two of its claims are CORRECTED below.
**Open PRs at audit time:** #14 Dart rename integrity, #15 Dart slideshow + manip safety, #16 native rename safety, #17 Kotlin handbooks (docs), #18 docs reconciliation. Coverage is checked per finding.

## Verdict: NOT RECONCILED under this lens, no green light

**0 BLOCKER / 16 MAJOR / 13 MINOR new findings** (K1: 0/7/6, K2: 0/3/3, K3: 0/6/4). No blocker because nothing found here corrupts data on the current paths — but three findings are one rotation, one install, or one release away from user-visible failure:

- **K1-1 / K2-1 (same root cause, two tracks):** zero `viewModelScope` anywhere; all work is launched from `rememberCoroutineScope()`. Rotate mid-execute and the batch aborts with files renamed, no manifest, no undo.
- **K3-1:** native and Flutter shells share `applicationId = "com.visionengine"`. Installing one silently overwrites the other.
- **K3-4:** the Flutter release is signed with the debug keystore; no minification or shrink anywhere.

The Dec 4 audit's proposed "Cancellation hygiene" PR (#5) must be rescoped — see Correction 1. Its mechanism was wrong for 50 of 51 sites.

---

## Track 1 — Kotlin language (Pack 1)

### MAJOR

#### K1-1 — Work lifetime is tied to composition, not the ViewModel
- **Files:** `RenamerViewModel.kt` (all public work is `suspend fun`: `selectGrant`, `preview`, `execute`, `undo`, `exportManifest`), `ViewerViewModel.kt` (`openFolder`, `loadMore`, `restoreThumb`), `MainViewModel.kt` (`handlePickedFolder`, `handleRepickedFolder`, `forgetFolder`); call sites `AppRoot.kt:128,136,194` (`rememberCoroutineScope()`), `RenamerScreen.kt:73,115,154,192,230`, `ViewerScreen.kt:111,174` (`scope.launch { viewModel.suspendFun() }`).
- **Rule:** Pack 1 §1.4 structured concurrency; Pack 2 §2.2 — the ViewModel survives rotation, the composition does not.
- **Evidence:** grep for `viewModelScope` in all main Kotlin code returns **zero** hits. Rotate mid-`execute()`: cancellation propagates out of `executeLocked` before the manifest write (`RenamerViewModel.kt:255-299`); renames already performed stay performed with no manifest and no undo (the R-M2 consequence, reached via rotation instead of a crash). PR #16 closes the no-manifest half (manifest written before execute) but the batch still aborts mid-way. Rotate mid-`openFolder()`: discovery outcome lost, records partial, user must re-pick.
- **Fix shape:** move launching into the ViewModels — `viewModelScope.launch { … }` inside the entry points (keep bodies as private suspend helpers); screens call plain functions and only observe state.
- **PR plan:** "ViewModel-owned coroutine scope" — `RenamerViewModel.kt`, `ViewerViewModel.kt`, `MainViewModel.kt`, `RenamerScreen.kt`, `ViewerScreen.kt`, `AppRoot.kt`, + rotation-cancel regression tests. Laptop gate: `.\gradlew.bat :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/`. **Not covered by PR #16** (zero `viewModelScope` in its diff). Same root cause as K2-1 — one PR fixes both.

#### K1-2 — The one real `CancellationException` swallow: `RenamerViewModel.exportManifest`
- **File:** `RenamerViewModel.kt:410` (`catch (e: Exception)` in `suspend fun exportManifest`, wrapping two `withContext(Dispatchers.IO)` blocks).
- **Rule:** Pack 1 §1.4 Golden Rule — never swallow `CancellationException`.
- **Evidence:** the **only** generic catch in main code that sits in a suspend function with suspension points inside its `try` block. A cancelled export completes *normally* instead of propagating cancellation. Full census: **51** `catch (e: Exception)` sites; exactly **1** is a live swallow (see Correction 1).
- **Fix shape:** one line — `catch (e: CancellationException) { throw e }` before the generic catch, or narrow to `IOException`.
- **PR plan:** fold into the rescoped cancellation-hygiene PR (with K1-3, K1-12). **Not covered by PR #16.**

#### K1-3 — No cooperative cancellation inside the blocking loops
- **Files:** `RenameExecution.kt` (`executePlan`, `undoRows` per-op loops); `MediaPipeline.kt` (`loadPage`, 50 metadata probes per call); `SafDiscovery.kt` (`discover`, whole-cursor enumeration).
- **Rule:** Pack 1 §1.4 — cancellation must be honored cooperatively; a coroutine that never suspends never notices it was cancelled.
- **Evidence:** `ensureActive()` appears in exactly **4** places, all in `ViewerViewModel.kt` (between records, never inside a page). The three loops contain zero suspension points and zero cancellation checks. The generic catches inside them do *not* swallow cancellation (they cannot — see Correction 1); the defect is the opposite: the loops never *check* for it.
- **Fix shape:** make the loops suspend-aware — `suspend fun loadPage` with `ensureActive()` per record, same for `executePlan`/`undoRows`/`discover`.
- **PR plan:** "cooperative cancellation in rename + pipeline loops" — `RenameExecution.kt`, `MediaPipeline.kt`, `SafDiscovery.kt`, `ViewerPipeline.kt` (interface change if functions become suspend), call sites in both ViewModels, tests asserting a cancelled load/execute stops after the current item. **Not covered by PR #16** (zero `ensureActive` in its diff).

#### K1-4 — Zero `Dispatchers.Default`: all CPU work runs on the IO pool
- **Files:** every `withContext` in main code — `RenamerViewModel.kt:255,281,324,358,396,399`, `ViewerViewModel.kt:144,229,267,287,332,338`, `AutoChecks.kt:58,72` — all `Dispatchers.IO`. `grep -rn "Dispatchers.Default"`: **0 hits**.
- **Rule:** Pack 1 §1.4 Dispatcher split — IO for network & disk; Default for CPU (decode, parse, sort, diff, hash).
- **Evidence:** `BitmapFactory` decode + `createScaledBitmap` + JPEG compress (`PhotoThumbs.kt`, `VideoFrames.kt`), `ExifInterface` parse, `MediaMetadataRetriever` passes, `sortSources`/`compareSources`, FNV thumb-key hashing — all CPU-bound, all on the bounded IO pool, starving real I/O (SAF reads, DataStore) behind CPU work.
- **Fix shape:** wrap decode/parse in `withContext(Dispatchers.Default)` at the ViewModel call sites (`thumbnailFor` + `decodeThumbBytes`), or make the pipeline dispatcher-aware (IO for reads, Default for decode/parse).
- **PR plan:** "dispatcher split: Default for decode/parse" — `ViewerViewModel.kt`, `MediaPipeline.kt` (or call sites only).

#### K1-5 — Sequential thumbnails, 100 dispatcher hops per page; zero `async`/`await`
- **File:** `ViewerViewModel.kt:267-330` (`loadNextPageLocked` per-record loop).
- **Rule:** Pack 1 §1.6 — `async` + `await()` to run independent tasks in parallel.
- **Evidence:** `grep -rn "async("`: **0 hits**. Each of 50 records per page is processed strictly sequentially, each costing two `withContext(Dispatchers.IO)` hops — 100 dispatcher hops per page, zero overlap between independent records.
- **Fix shape:** one `withContext` per page; inside it, `async` per record (chunked, e.g. `limitedParallelism(4)`), then `awaitAll()` and publish once (see K1-6). **Dependency:** `ThumbnailCache` is not thread-safe (Dec-4 C-M9, still present) — fix C-M9 first or serialize cache access inside the parallel block.
- **PR plan:** "parallel page thumbnails" — `ViewerViewModel.kt`, `MediaPipeline.kt`, `Cache.kt` (C-M9 prerequisite), page-load test asserting all 50 thumbs land and order is preserved.

#### K1-6 — O(n²) record-list updates, one StateFlow emission per record
- **Files:** `ViewerViewModel.kt` — `loadNextPageLocked`'s `loadPage` callback (`_records.value = _records.value + ViewerRecord(…)` per record, inside `withContext(Dispatchers.IO)`), `updateRecord` (full-list `map` copy per thumbnail), `enforceBitmapCap` (re-`map`s the whole list per evicted bitmap).
- **Rule:** Pack 1 §1.6 — `associateBy { it.id }` for O(1) lookup; avoid intermediate lists per step. Zero `associateBy` / `asSequence` / `groupBy` / `partition` uses in all main Kotlin.
- **Evidence:** `_records` grows to the full loaded library. Every thumbnail update copies the entire list and emits a new StateFlow value → a recomposition per thumbnail, 50 emissions per page, each O(n). Cost per page is O(n × page) list copies.
- **Fix shape:** index-based single-element update (find index once, `toMutableList()`, `set`, assign once); batch the page append — collect records in the IO block, assign `_records.value` once on Main; optionally keep a `Map<String, ViewerRecord>` (`associateBy { it.record.source.id }`) alongside the list. Also moves the publish off the IO dispatcher (see K1-13).
- **PR plan:** "indexed record updates + batched page publish" — `ViewerViewModel.kt`, test asserting one emission per page.

#### K1-7 — No sealed `UiState` anywhere: 14 + 8 + 4 parallel StateFlows
- **Files:** `RenamerViewModel.kt` (14 `MutableStateFlow`s), `ViewerViewModel.kt` (8), `MainViewModel.kt` (4 + 1 cold `Flow`). `grep -rn "sealed "` over all main Kotlin: **0 hits**. No `@JvmInline value class` either (0 hits).
- **Rule:** Pack 1 §1.2 — sealed interface for exhaustive screen states; Pack 1 §1.5 — screen `UiState` in a single `StateFlow`.
- **Evidence:** Dec-4 R-M12, re-verified with a **corrected count**: R-M12 said 13 parallel StateFlows in `RenamerViewModel`; the file has 14 (`selectedGrant, grantLost, discovery, plan, planCounts, skippedRows, previewFresh, executing, executeResult, manifestFile, undoResult, undoRemaining, reportText, error`). The file is unchanged since `e5f25db`, so the Dec-4 count was a miscount (see Correction 2). The 14 flows can describe impossible combinations (e.g. `executing=true` with a stale `executeResult` and `previewFresh=true`).
- **Fix shape:** one sealed `UiState` per screen exposed as a single `StateFlow` via `stateIn(WhileSubscribed(5_000))`; screens `collectAsStateWithLifecycle()` the one flow and `when` over it. Mechanical but wide — every collector changes (`RenamerScreen.kt` 13, `ViewerScreen.kt` 8, `AppRoot.kt` 5).
- **PR plan:** "sealed UiState per screen" — one PR per screen (renamer, viewer, main), each updating its ViewModel + screen + tests.

### MINOR

#### K1-8 — Raw `String` IDs everywhere; no `@JvmInline value class`
- **Files:** `RenameExecution.kt` (`srcPath`, `documentUri`, `treeUri`, `treeDocumentId`, `newName`, `originalName` — six string-typed identifiers), `MediaSource.kt` (`id: String`), `GrantModel.kt` (grant URIs as `String`).
- **Rule:** Pack 1 §1.2 — `@JvmInline value class` for type safety at zero allocation cost.
- **Evidence:** no observed mix-up bug — the current code is correct — but a wrong-string mix-up compiles fine today, and the rename path is where such a mix-up would silently rename the wrong file. Hardening only.
- **Fix shape:** `value class MediaId`, `DocumentUri`, `TreeDocumentId` in the rename pipeline; convert at the SAF boundary. Fold into a rename PR (e.g. with K1-1's renamer half).

#### K1-9 — `!!` in production code (3 sites, all currently safe)
- **Files:** `ChecklistProvider.kt:27` (`ChecklistStore(context!!)`), `VideoReader.kt:83` (`location.third!!`, guarded by a null check on the line above), `RenameExecution.kt:36` (`it.postRenameUri!!`, guarded by the adjacent filter).
- **Rule:** Pack 1 §1.1 — avoid `!!` outside tests.
- **Evidence:** all three provably safe *as written*; each is one careless edit away from an NPE. PR #16 leaves the `RenameExecution.kt:36` line untouched.
- **Fix shape:** `?.let`, `mapNotNull`, `requireNotNull(context)`. One line each. Fold into any nearby PR.

#### K1-10 — `AppUiState.ready` never changes; the "Starting" branch is dead
- **Files:** `MainViewModel.kt` (`AppUiState(ready: Boolean = true)`; zero writes to `_uiState.value`); `AppRoot.kt:157` (`Text(if (state.ready) "Native foundation ready" else "Starting")`).
- **Rule:** Pack 1 §1.2 — model state honestly; dead states are a smell.
- **Fix shape:** delete the flag (and the branch), or drive it from a real readiness signal. Fold into the K1-7 main-screen UiState PR.

#### K1-11 — `ViewerPipeline`'s off-Main contract is undocumented
- **File:** `ViewerPipeline.kt` (interface, 0 doc comments; `loadPage` / `thumbnailFor` are synchronous blocking functions doing disk reads, EXIF parsing, bitmap decode).
- **Rule:** Pack 1 §1.4 — the dispatcher split only works if the contract is stated.
- **Fix shape:** KDoc on the interface ("All functions block on disk I/O and CPU decode; call only from `Dispatchers.IO`/`Default`, never Main") — or, better, make the functions `suspend` and switch dispatchers internally (which also enables K1-3's `ensureActive`). Fold into the K1-3/K1-4 PR.

#### K1-12 — Empty catches hide grant-permission release failures
- **File:** `MainViewModel.kt:117,140` (`catch (e: Exception) {}` around `resolver.releasePersistableUriPermission`); two more of the same shape in `MediaPipeline.kt` around `descriptor.close()`.
- **Rule:** Pack 1 §1.4 — catch only specific exceptions; never silently swallow.
- **Evidence:** both are in suspend functions but their `try` blocks contain no suspension point (a binder call only), so they cannot trap `CancellationException` — this is *not* a cancellation finding. The defect is silence: a failed release leaves a stale persisted permission, grant state disagrees with the system, nothing is logged.
- **Fix shape:** log the failure (`Log.w`) and surface it in `_pickFailure` or a warning. Fold into the K1-2 hygiene PR.

#### K1-13 — Viewer state mutated from the IO dispatcher
- **File:** `ViewerViewModel.kt:229-248` (`loadPage`'s `onRecord` callback does `_records.value = _records.value + ViewerRecord(…)` *inside* `withContext(Dispatchers.IO)`).
- **Rule:** Pack 1 §1.4/§1.5 — UI state is Main-confined; `StateFlow.value` is thread-safe to set, but read-modify-write is not atomic across threads.
- **Evidence:** the callback's read-modify-write runs on IO while `updateRecord` (Main) does its own read-modify-write on the same flow. A `restoreThumb` update landing between the callback's read and write is silently clobbered. Narrowed in practice because the screen only fires `restoreThumb` when `!loading`, but the pattern is wrong.
- **Fix shape:** collect records in the IO block; publish once on Main (fold into K1-6's batched-publish fix).

### Duplicates — Dec-4 findings re-verified still present at `b2f3503` (K1 track)

| Dec-4 ID | Status |
|---|---|
| R-M4 | Discovery runs ContentResolver I/O on Main — still present. Two further call sites found: `MainViewModel.handlePickedFolder` / `handleRepickedFolder` call `discover()` + `resolveFolderDisplayName()` with no `withContext`; `AppRoot` `LaunchedEffect` → `refreshHealth` → `persistedGrantUris` (binder call) on Main. `ViewerViewModel.openFolderLocked` correctly wraps discovery in IO. **Not covered by PR #16.** |
| R-M12 | No sealed `UiState` — still present; count corrected to **14** (see K1-7 / Correction 2). |
| R-M15 | `skippedRowsFor` re-parses collision reasons out of display strings — still present (`RenameExecution.kt:364-391`). |
| V-M3 | `restoreThumb` has no non-cancellation catch — still present (`ViewerViewModel.kt:376-405`, `try/finally` only; call site `ViewerScreen.kt:160-162` bare `LaunchedEffect`). |
| V-M4 | `repickTarget` / `tab` are `remember`, not `rememberSaveable` — still present (`AppRoot.kt:119-120`). |
| C-M5 | File-path thumbnails `readBytes()` the whole file with no cap — still present (`MediaPipeline.kt:229-231`); the URI path caps at 64 MB, the file path does not. |
| C-M9 | `ThumbnailCache` not thread-safe — still present (`Cache.kt`: plain `HashMap` + `mutableList`, unsynchronized). Prerequisite for K1-5. |
| C-M12 | Native `ExifOps` has zero production callers — still present; the only `ExifOps.*` call sites are the Flutter `MainActivity.kt` calls to the *Flutter-side* `ExifOps`. |
| C-M13 | Grant health never refreshed — still present; `GrantStore.markHealthy` (`GrantStore.kt:112`) has zero callers. |
| Flutter M13 | MethodChannel handlers do file I/O on the UI thread — still present (`app/android/.../MainActivity.kt:20-40,47-74`). **Not covered by PR #15** (no dispatcher change in its diff). |
| Flutter M1 | `ExifOps.writeAndVerify` self-referential — still present on main; **covered by open PR #15**. |
| Minor | `compareSources` locale-sensitive sort (`lowercase()` with no `Locale`) — still present (`Ordering.kt:5`). |
| Minor | `pageOf` overflow (offset+limit can overflow `Int`) — still present in theory (`Ordering.kt:39-43`); unreachable in practice (only caller passes `PAGE_SIZE = 50`). |

---

## Track 2 — Architecture (Pack 2 + Pack 4 blueprints A–C)

### MAJOR

#### K2-1 — Long-running ViewModel work is launched from composition scope, not `viewModelScope`
- **Same root cause as K1-1.** Every ViewModel operation is a `suspend fun` launched from `rememberCoroutineScope()` in `AppRoot.kt:128`, passed down as `scope` to both screens (`RenamerScreen.kt:115,154,192,230,73`; `ViewerScreen.kt:111,174`; `AppRoot.kt:128` itself launches `handlePickedFolder` / `handleRepickedFolder` / `forgetFolder`).
- **Rule:** Pack 2 §2.5 — `viewModelScope` is the scope for work tied to the visible screen; it survives rotation and dies with the ViewModel.
- **Consequence:** rotate mid-`execute()` and the rename run is cancelled mid-batch. `executeLocked` (`RenamerViewModel.kt:247-310`) has no cancellation handling around the batch: renames already applied stay applied, the `finally` in `execute()` (`:221-245`) only resets `_executing`, and the manifest write (`:268-293`) never runs. Files renamed on disk, no manifest, no undo, no error — the Execute button simply re-enables. This turns Dec-4 R-M2 (crash-only window) into an everyday user action. Same shape, smaller blast radius, for `selectGrant`: cancellation mid-discovery leaves `_selectedGrant` set with `lastOutcome == null`, so the next Preview fails with "Discover a folder first" against a folder that looks selected.
- **Fix shape / PR plan:** one PR, `fix/native-viewmodel-scope` — convert the public entry points to non-suspend event functions that `viewModelScope.launch { … }` internally; screens call them directly and drop the `scope` parameter. Files: `RenamerViewModel.kt`, `ViewerViewModel.kt`, `MainViewModel.kt`, `RenamerScreen.kt`, `ViewerScreen.kt`, `AppRoot.kt`, + regression tests. Laptop gate: `.\gradlew.bat :vision-app:testDebugUnitTest` from `native/`. **Not covered by PR #16** (keeps the `suspend fun` shape). One PR fixes K1-1 and K2-1 together.

#### K2-2 — No process-death recovery anywhere: zero `SavedStateHandle`, no launch-time restore
- **Evidence:** `SavedStateHandle` appears **nowhere** in the repo (grep: zero hits in `native/` and `app/android/`). Selected grant, viewer records + pagination (`lastSources`, `loadedCount`), renamer plan + manifest + `restoredNames`, and tab all live in plain ViewModel fields / `remember` state. `MainActivity.kt` does no restore on launch; `AppRoot.kt:152-154` only calls `refreshHealth()` on first composition. The one durable store, `GrantStore` (DataStore Preferences), survives process death — so the folders list reappears — but nothing re-selects the last folder or re-runs discovery. After a process kill the user is back at tab 0 with no folder selected and must re-pick + re-discover manually.
- **Partial DUPLICATE:** Dec-4 V-M4 already covers `repickTarget` / `tab` as `remember` instead of `rememberSaveable` (`AppRoot.kt:120-121`). What is new is the ViewModel-level absence and the missing launch-time restore.
- **Rule:** Pack 2 §2.2 + Blueprint C + Golden Rule 6 — tiny keys in `SavedStateHandle`; re-hydrate full payloads from the store.
- **Fix shape:** (a) give the three ViewModels a `SavedStateHandle` (via factories) holding the selected grant URI + tab index — tiny strings/ints only, never payloads; (b) on launch, if a saved grant URI exists and is still in `GrantStore.entries`, auto-select it and re-run discovery so the screen re-hydrates without user action; (c) `rememberSaveable` for `tab` / `repickTarget` per V-M4. Do NOT put records, bitmaps, plans, or manifests in `SavedStateHandle` (Binder size).
- **PR plan:** one PR, `fix/native-process-death-restore` — `MainViewModel.kt`, `RenamerViewModel.kt`, `ViewerViewModel.kt`, `AppRoot.kt`, `MainActivity.kt` (pass-through only if needed), factories + tests. Laptop gate: `.\gradlew.bat :vision-app:testDebugUnitTest` + device check: background the app, `adb shell am kill com.visionengine`, relaunch, assert the last folder is re-selected and re-discovered. **Decision needed:** auto-restore the last grant + re-discover on launch, or restore selection only (user taps to re-discover)? The full auto-restore is the Blueprint C shape; the lighter version is less surprising if the folder moved.

#### K2-3 — No persistent media index and no repository layer: every open is a full SAF re-enumeration + full re-decode
- **Evidence:** No `Room` / `@Entity` / `@Dao` / `RoomDatabase` anywhere (grep: zero hits). No `Repository` class anywhere in `native/` (grep: zero hits). The de-facto repository is `MediaPipeline`, called directly by `ViewerViewModel`; `SafDiscovery.discover()` (`SafDiscovery.kt:44`, synchronous, whole-tree `ContentResolver` query) runs on every folder open; `loadPage` then probes EXIF/video metadata per record and `thumbnailFor` decodes per thumb. `ThumbnailCache` (`Cache.kt:44-97`) is memory-only: 100 entries / 32 MB LRU, no disk persistence. Every cold start re-runs the full decode pipeline for visible thumbs. No incremental discovery, no search, no offline metadata, no change detection — open cost is O(folder size) every time.
- **Rule:** Pack 2 §2.1 + Blueprint B — Room as Single Source of Truth; UI observes `Flow<List<Entity>>`; repository coordinates store + sync. The handbook's own per-repo table marks Vision-Engine "least direct" for Room SSOT ("filesystem/media is its source of truth more than Room"), so this is a design gap with a real cost, not a defect — **Glenn's decision either way.**
- **Fix shape (decision first):** either (a) adopt a Room media index per Template 1 — `@Entity MediaEntity` (id, displayName, mime, sizeBytes, modifiedMs, kind, exif JSON or columns), `@Dao` returning `Flow<List<MediaEntity>>` + `@Upsert`, explicit `Migration` objects, **SQL handbook governs** (WAL 5-PRAGMA block, `user_version`, `BEGIN IMMEDIATE`, `VACUUM INTO` for backup — the Kotlin handbook's migration guidance is thinner and must not be followed alone); discovery becomes upsert-into-Room + UI observes the Flow; thumbnails gain a disk cache keyed by the same IDs; or (b) Glenn records "filesystem-scan is the design" and this finding closes as accepted. **Do NOT build (a) without Glenn's call** — it is the largest architecture change in this audit.
- **PR plan (if Glenn picks (a)):** one PR per Template 1, `feat/native-room-media-index` — new `MediaDatabase.kt`, `MediaDao.kt`, `MediaEntity.kt`, `MediaRepository.kt`; `MediaPipeline.kt` (read-through to Room); `ViewerViewModel.kt` (observe Flow via `stateIn(WhileSubscribed(5_000))`); `SafDiscovery.kt` (upsert path); migration tests with `Room.inMemoryDatabaseBuilder` + `MigrationTestHelper`. Laptop gate: `.\gradlew.bat :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest` + device check on the B160V with a large folder.

### MINOR

#### K2-4 — No back-stack: system Back from the viewer detail exits the app instead of returning to the grid
- **Evidence:** no `NavController` and no `BackHandler` anywhere (grep: zero hits in `native/` and `app/lib/`). `ViewerScreen.kt:70-78` — detail view is a conditional branch on `selectedRecord != null` with a "Back" Button (`:270-272`, `onBack = { viewerViewModel.clearSelection() }`). No `BackHandler`, so the system back gesture/button pops the Activity instead of clearing the selection. Same shape for tabs: `AppRoot.kt:121` `tab` is an int with no back-stack.
- **Rule:** Pack 2 §2.6 + Blueprint A (one-shot nav via `Channel`).
- **Fix shape:** `BackHandler(enabled = selectedRecord != null) { viewerViewModel.clearSelection() }` in `ViewerScreen`, and `BackHandler(enabled = tab != 0) { tab = 0 }` in `AppRoot`. No `Channel` needed — state-driven back handling, not a one-shot nav event.
- **PR plan:** fold into the K2-2 PR (same files, same area) or a one-line follow-up.

#### K2-5 — Debug overlay still on SharedPreferences with Main-thread synchronous reads
- **Evidence:** `ChecklistStore.kt:8,16-17` — `context.getSharedPreferences("checklist", MODE_PRIVATE)`; `load()` (`:23-31`) does synchronous `getInt`/`getBoolean`/`getString` reads. Callers run on Main: `MainActivity.kt:66` `remember { mutableStateOf(store.load()) }` inside `setContent`, and `:59` `lifecycleScope.launch { runAutoChecks() }` (Main dispatcher). Also `ChecklistStore.kt:14` exposes `val context: Context` publicly, constructed with the Activity (`MainActivity.kt:33`).
- **Rule:** Pack 2 §2.6 — DataStore over SharedPreferences.
- **Fix shape:** migrate `ChecklistStore` to Preferences DataStore (`preferencesDataStore("checklist")`, same key scheme), expose `Flow<List<ChecklistItem>>`, collect with `collectAsStateWithLifecycle()`; hold `applicationContext`, make the context private.
- **PR plan:** one small PR, `fix/debug-overlay-datastore` — `ChecklistStore.kt`, `MainActivity.kt` (debug_overlay). Laptop gate: `.\gradlew.bat :debug_overlay:testDebugUnitTest` (if the module has a test task; otherwise `:vision-app:testDebugUnitTest` + build the overlay).

#### K2-6 — Flutter settings are still SharedPreferences-backed while native moved to DataStore
- **Evidence:** `app/lib/settings_store.dart:5,10,19` — `package:shared_preferences/shared_preferences.dart`, `SharedPreferences.getInstance()`, synchronous getters (`:24,39,45,51,57`). Keys: `prefixes`, `case_sensitive`, `recursive`, `eraser_endpoint`, `eraser_consent`.
- **Caveat (honest):** no functional defect in Dart — `load()` is async, reads are cached in-memory, and Dart has no Main-thread blocking concept here. The native side correctly uses DataStore; the Flutter side has no DataStore equivalent in the handbook (it is Android-native). Consistency note, not a bug: the two halves persist user settings through different mechanisms, and the Flutter store exposes no reactive stream, so settings changes are snapshot reads at construction.
- **Fix shape (optional):** none required; if Glenn wants parity, expose settings as a `Stream`/`ValueNotifier` from `SettingsStore` and have consumers subscribe, or document "snapshot at construction, restart to apply" as the behaviour. No PR proposed unless he asks.

### Duplicates — Dec-4 findings re-verified still present at `b2f3503` (K2 track)

| Dec-4 ID | Status |
|---|---|
| R-M12 | No sealed `UiState` — still open. PR #16 does not fix it. |
| R-M4 | Discovery runs `ContentResolver` I/O on Main — still open (`RenamerViewModel.kt:144`). Two more call sites: `MainViewModel.kt:60` (`handlePickedFolder`), `:96` (`handleRepickedFolder`). (`ViewerViewModel.kt:145` is the correct shape — inside `withContext(Dispatchers.IO)`.) |
| C-M13 | Grant health never refreshed — still open. `GrantStore.markHealthy` (`GrantStore.kt:112`) has zero callers; `refreshHealth` (`MainViewModel.kt:46`) only re-reads persisted URIs. |
| C-M9 | `ThumbnailCache` not thread-safe — still open (`Cache.kt:48-52`, unsynchronized `get`/`put` `:66-95`). |
| V-M4 | `repickTarget` / `tab` are `remember`, not `rememberSaveable` — still open (`AppRoot.kt:120-121`). Subsumed by K2-2's broader fix. |
| R-M9–M11 | Debug overlay: auto-check results never reach UI; `focus_offline`/`launch_offline` false positives; concurrent runs clobber results — still open (`MainActivity.kt:55` and `:59` launch `runAutoChecks()` independently). |

### Decisions needed from Glenn (K2 track)

1. **K2-3: Room media index or filesystem-scan-as-design?** The largest decision in this track.
2. **K2-1 vs PR #16 sequencing:** K2-1 touches the same two files PR #16 rewrites (`RenamerViewModel.kt`, `RenamerScreen.kt`). Build K2-1 after #16 merges (rebase onto the new main), or fold the scope move into #16 before it merges — Glenn's call; do not stack them blindly.
3. **K2-2 restore scope:** auto-restore the last grant + re-discover on launch, or restore selection only?

---

## Track 3 — Build / release (Pack 3 + Pack 4 Template 3)

### MAJOR

#### K3-1 — Two installable apps share one `applicationId`: installing one silently overwrites the other
- **Files:** `native/vision-app/build.gradle.kts:13` (`applicationId = "com.visionengine"`) and `app/android/app/build.gradle.kts:22` (`applicationId = "com.visionengine"`). Both also at `versionCode = 1` (native `:16`; Flutter via `flutter.versionCode` from `pubspec.yaml` `1.0.0+1`).
- **Rule:** Pack 3 §3.5 dual-device QA (`adb -s <serial> install -r`) assumes the APK you install is the app you test. `adb install -r` of the native debug APK replaces the Flutter APK on the device (and vice versa) with no warning, and `adb shell pm list packages | grep visionengine` shows a single entry either way.
- **Why it matters here:** the MP8 report's "app installs + opens" device evidence cannot distinguish which shell is installed by package name alone, and the S5 runbook's `installDebug` step can silently clobber a Flutter install mid-QA. `debug_overlay` is correctly distinct (`com.visionengine.debugoverlay`).
- **Context:** presumably dates from MP9's "native replaces Flutter" direction (Dec-4 Docs M2: MP9 unreconciled with active Flutter work). Until MP9 lands or is rejected, the collision is live.
- **Fix shape:** give the native shell a distinct id (e.g. `com.visionengine.native`) and audit `namespace`/manifest references for the rename; or, if the two shells are deliberately mutually exclusive, record that in the runbooks and add an `adb shell pm list packages | grep visionengine` + `dumpsys package com.visionengine | grep versionName` check before every device leg.
- **PR plan:** one PR — `vision-app/build.gradle.kts` applicationId + any `com.visionengine` references that assume the native shell + runbook note. Laptop verify: `installDebug` both APKs, `adb -s 7040016025040287 shell pm list packages | grep visionengine` shows both packages.

#### K3-2 — No version catalog; versions scattered and triplicated across 7 build files
- **Files:** no `gradle/libs.versions.toml` exists anywhere; `native/settings.gradle.kts` has no version-catalog block. Pins live inline in `native/build.gradle.kts:3-6` (AGP `9.1.0`, Kotlin `2.4.0`, Compose plugin `2.4.0`), `native/vision-app/build.gradle.kts:55,62,67,68`, `native/vision-android/build.gradle.kts:28-32,35`, `native/debug_overlay/build.gradle.kts:40,45`, `app/android/app/build.gradle.kts:65`.
- **Duplicated pins (currently agreeing — the hazard is drift, not present divergence):** Compose BOM `2024.09.00` (vision-app `:55`, debug_overlay `:40`); `kotlinx-coroutines-core:1.7.3` (vision-app `:62`, vision-android `:30`, debug_overlay `:45`); `androidx.exifinterface:exifinterface:1.4.1` (vision-android `:28`, app `:65`); `junit:junit:4.13.2` (3 files); `robolectric:4.17` (vision-app `:68`, vision-android `:32`).
- **Rule:** Pack 3 §3.1 — centralize every library version in `gradle/libs.versions.toml`.
- **Note on pins:** the handbook's example pins (Kotlin `2.1.0`, Room `2.7.0`) are STALE and must NOT be copied — the repo's actual pins (Kotlin `2.4.0`, AGP `9.1.0`, Gradle wrapper `9.3.1`) are newer. Centralize the repo's own versions; do not downgrade.
- **PR plan:** one PR — add `native/gradle/libs.versions.toml` + `app/android/gradle/libs.versions.toml` (or a shared catalog if the two Gradle roots can share one), convert all seven build files to `libs.*` references. Laptop verify: full host gate + `flutter analyze`/`flutter test` pass unchanged.

#### K3-3 — No Gradle, Flutter, or Dart job in CI; the documented host gate runs only on Glenn's laptop
- **Files:** `.github/workflows/` contains exactly one workflow, `python-app.yml` (pytest + flake8 + reference-gate check). Zero jobs run `:vision-core:test`, `:vision-android:testDebugUnitTest`, `:vision-app:testDebugUnitTest`, `:vision-app:lintDebug`, `flutter analyze`, `flutter test`, or `dart test`.
- **Rule:** Pack 4 Template 3 — "Run `./gradlew testDebugUnitTest`, build release APK/AAB, and verify on physical hardware."
- **Relation to Dec 4:** F5 ("CI runs pytest only") was the *Python-side* gap (fixed by PRs #12/#13). This is the *native/Flutter half*, not previously filed. Not a duplicate.
- **Caveat:** this VM's GitHub token lacks `workflow` scope — a workflow file cannot be pushed by `git push`; it needs the browser route (as PR #12's workflow edit did, with Glenn signing in). The PR plan must say so.
- **PR plan:** one PR — new `.github/workflows/native-app.yml` (or extend `python-app.yml`): JDK 17 setup + `./gradlew :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` from `native/`; a Flutter job is a second step (needs a Flutter setup action + the laptop's Flutter 3.47 pin). Laptop verify: the workflow file is committed via the browser route; the run goes green on the branch.

#### K3-4 — Flutter release is signed with the debug keystore; no minification or shrink anywhere
- **Files:** `app/android/app/build.gradle.kts:41-46` — release `buildTypes` has only `signingConfig = signingConfigs.getByName("debug")` (with a `TODO: Add your own signing config` comment) and no `isMinifyEnabled` (defaults `false`), no `shrinkResources`, no `proguard-rules.pro` (none exists anywhere in the repo). Native side: `native/vision-app/build.gradle.kts:20-24` release sets `isMinifyEnabled = false` explicitly, no signing config; `native/debug_overlay/build.gradle.kts` has no `buildTypes` block at all.
- **Rule:** Pack 3 §3.4 — R8 shrinking + a real signing config + `@Keep`/`proguard-rules.pro` for reflection-adjacent code; "always test a minified release build before shipping."
- **Why the debug signing is the sharp edge:** any `flutter run --release` / release APK is signed with the publicly-known debug keystore. Play rejects debug-signed uploads, and a debug-signed "release" build is indistinguishable from a debug build by signature — the release/debug boundary the runbooks assume does not exist for the Flutter shell. (The native half — R8 off, no shrinking — is DUPLICATE of Dec-4 C-M11, still present.)
- **Latent companion:** zero `@Keep` annotations anywhere in `native/` or `app/android` and no `proguard-rules.pro` content. Harmless while minify is off; the moment R8 is enabled, Room/serialization/JNI-adjacent code is unprotected.
- **PR plan:** one PR — real release signing config (keystore via `key.properties`, never committed) + `isMinifyEnabled = true` + `shrinkResources = true` + `proguard-rules.pro` with `@Keep` audit for ExifInterface/serialization call sites, in both the Flutter and native apps; or, if release is deliberately unshipped, record "debug-signed release is dev-only, Play upload blocked" in the runbook. Laptop verify: `flutter build apk --release` + `:vision-app:assembleRelease`, install, smoke the 4-point gate on the B160V.

#### K3-5 — 16 KB ELF alignment unproven for the Flutter shell's native libs; no NDK pin, no flag, no check (UNVERIFIED-HERE)
- **Files:** `app/pubspec.yaml:49-50` — `tflite_flutter: 0.12.1` and `ffmpeg_kit_flutter_new: ^5.0.0`, both of which ship native `.so` libraries. `app/android/app/build.gradle.kts:14` sets `ndkVersion = flutter.ndkVersion` (value resolved by the Flutter SDK, not pinned in-repo); `:37` sets `abiFilters += listOf("arm64-v8a", "x86_64")`. No `-Wl,-z,max-page-size=16384`, no `useLegacyPackaging`/`jniLibs` configuration, no alignment check anywhere.
- **Rule:** Pack 3 §3.3 — native `.so` LOAD segments must be 16 KB-aligned (NDK r28+ or the explicit linker flag), `jniLibs` uncompressed, verified with `llvm-readelf`. Play/API-35+ gate.
- **What is verified here:** the *native* Kotlin app is Kotlin-only — zero `.so`, zero JNI, zero `System.loadLibrary`/`external fun` under `native/` — so 16 KB is N/A for `vision-app`. The Flutter shell is the open question: its `.so` files live in the pub cache, not the repo, and there is no toolchain on this VM to build and inspect them. **No pass/fail is claimed.**
- **Relation to Dec 4:** C-M11 named "no 16 KB check" for the native release gate. This is the Flutter-side delta, not separately itemized there.
- **PR plan:** one PR — pin the NDK version explicitly (do not rely on `flutter.ndkVersion` defaulting to r28+; verify against the NDK release notes per the handbook's own caveat), add the max-page-size flag path if the pinned NDK predates the default, and add a release-gate check step. Laptop verify (exact commands): build the release APK, `unzip -l` it, then for each `.so`: `<ndk>/toolchains/llvm/prebuilt/windows-x86_64/bin/llvm-readelf -l <lib>.so` and confirm every `LOAD` segment has `p_align` 16384; then `zipalign -c -P 16 <apk>`.

#### K3-6 — Test pyramid tools absent: zero `runTest`, no `kotlinx-coroutines-test`, no Turbine in any test dependency
- **Files:** `grep -rn "runTest|StandardTestDispatcher|Turbine|coroutines-test" native/` returns **0** test files. No `kotlinx-coroutines-test` or Turbine dependency in any of the four native `build.gradle.kts` files (`vision-app` test deps are junit `4.13.2` `:67`, robolectric `4.17` `:68`, compose ui-test-junit4 `:69` only). 35 unit-test files + 5 androidTest files exist under `native/`.
- **Rule:** Pack 3 §3.6 — fast JVM unit tests with `runTest`, `StandardTestDispatcher`, and Turbine for ViewModels/Flow pipelines.
- **Visible symptom:** `ViewerViewModelTest.kt:71` still uses `Thread.sleep(thumbDelayMs)` inside the fake pipeline — the Dec-4 audit already noted this single `Thread.sleep` (verified still present at `b2f3503`; listed as DUPLICATE below). Without `runTest`/Turbine, Flow/ViewModel tests cannot control virtual time or assert emissions deterministically; the sleep is the workaround.
- **Fix shape:** add `testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>")` and Turbine to `vision-app`/`vision-android` test deps, migrate `ViewerViewModelTest` (and any other sleep/poll-based tests — grep found only the one `Thread.sleep`) to `runTest` + `StandardTestDispatcher` + Turbine.
- **PR plan:** one PR — test deps + migrate the sleep-based test(s). Laptop verify: full host gate green; the migrated test asserts the same behavior with no `Thread.sleep`.

### MINOR

#### K3-7 — Flutter `targetSdk` and NDK version delegated to `flutter.*` defaults; the resolved values are unpinned and unverified (UNVERIFIED-HERE)
- **Files:** `app/android/app/build.gradle.kts:27` (`targetSdk = flutter.targetSdkVersion`), `:14` (`ndkVersion = flutter.ndkVersion`). The file pins `compileSdk = 37` explicitly (`:13`, comment: `permission_handler_android` requires 37+), but leaves the two values that determine Play-policy behavior and the 16 KB default to whatever the installed Flutter SDK resolves.
- **Rule:** Pack 3 §3.1 — "Keep SDK targets explicit inside `app/build.gradle.kts`."
- **What is verified here:** nothing about the resolved values — no Flutter SDK on this VM. The native modules pin theirs explicitly (`targetSdk = 36`, `compileSdk = 37`, `minSdk = 26`).
- **PR plan:** fold into the K3-2 catalog PR or K3-5 — resolve and pin the values explicitly (or document the resolved values in a comment with the Flutter version they were resolved against). Laptop verify: `flutter --version`, then `aapt dump badging <release-apk> | grep -E "targetSdkVersion|sdkVersion"`.

#### K3-8 — No Baseline Profile for the viewer cold start
- **Files:** no `baseline-prof.txt` anywhere in the repo (searched all of `app/` and `native/`, excluding build dirs).
- **Rule:** Pack 3 §3.6 — generate `baseline-prof.txt` via Macrobenchmark so ART pre-compiles hot startup paths. (The handbook's "20–40% cold-start improvement" is an unsourced generic range — cited as guidance only.)
- **Why MINOR not MAJOR:** cold start is a documented concern for the viewer, but nothing ships to Play yet and there is no measured cold-start problem. Release-readiness gap, not a correctness bug.
- **PR plan:** one PR (or fold into K3-4) — add a Macrobenchmark module + `baseline-prof.txt` generation for the viewer launch path. Laptop verify: `./gradlew :macrobenchmark:generateBaselineProfile` + cold-start timing before/after on the B160V.

#### K3-9 — Handbook 4-point hardware smoke gate is 1 of 4 legs as a documented gate
- **Rule:** Pack 3 §3.6 — before tagging a release on a real phone, verify (1) Cold Start, (2) Screen Rotation, (3) Airplane/Offline Mode, (4) Background Return.
- **What exists:** leg (3) is documented and executed — `S5-DEVICE-RUNBOOK.md:119-126` (Step 4, airplane-mode run) and `docs/parity-mp8.md:71-85` (airplane-mode smoke done on the B160V). Dual-device ADB QA is documented (`adb -s 7040016025040287`, `logcat`, `pm clear`).
- **What is missing:** no documented gate leg for (1) Cold Start (a timed cold launch after `adb shell pm clear` / reboot), (2) Screen Rotation (rotate through renamer + viewer, state survives), or (4) Background Return (background the app, return, state intact).
- **PR plan:** docs-only PR — add the three missing legs to `S5-DEVICE-RUNBOOK.md` (or a release-gate checklist) with exact `adb` commands and pass criteria. Laptop/device verify: run all four legs on the B160V and paste results.

#### K3-10 — Version stamping is undisciplined across the three buildable apps
- **Files:** `native/vision-app/build.gradle.kts:16-17` (`versionCode = 1`, `versionName = "0.1.0"`); `native/debug_overlay/build.gradle.kts:19-20` (`versionCode = 1`, `versionName = "1.0"`); Flutter via `app/pubspec.yaml:version: 1.0.0+1`. Three apps, three schemes; the native app has sat at `versionCode 1` / `0.1.0` through 13 merged PRs.
- **Why it matters:** with K3-1's shared `applicationId`, two apps at `versionCode 1` are indistinguishable by version as well as by package — and a release process (K3-4) has no version-bump step to gate on.
- **PR plan:** fold into K3-1 or K3-4 — one versioning rule (single source, bump-per-release) + bring the native app's version current. Laptop verify: `aapt dump badging` on both APKs shows distinct packages and versions.

### Duplicates — Dec-4 findings confirmed still present at `b2f3503` (K3 track)

| Dec-4 ID | Status |
|---|---|
| C-M11 (release gate entirely absent: R8 off, no shrinking, no 16 KB check) | **Still present, native half.** `native/vision-app/build.gradle.kts:22` `isMinifyEnabled = false`; no `proguard-rules.pro`; no 16 KB check for native (N/A — Kotlin-only, verified). Deltas filed as new: K3-4 (Flutter debug signing), K3-5 (Flutter 16 KB), K3-10 (version stamping). |
| Docs M21 (`INTERNET` missing for 4A cloud erase) | **Still open, delta zero.** Main manifest still declares no `INTERNET`; `INTERNET` exists only in the `debug`/`profile` manifests. Live code path still present: `app/lib/features/erase/erase_service.dart:41-47` (`HttpClient`, `request.close()`). Needs the device check / ADR-012 decision recorded in the Dec-4 report. |
| Native MINOR (exported debug ContentProvider, no permission) | **Still present.** `native/debug_overlay/src/main/AndroidManifest.xml` — `ChecklistProvider`, `android:exported="true"`, no `android:permission`, no `android:grantUriPermissions`. Debug-only app; same finding, same severity. |
| `Thread.sleep` in `ViewerViewModelTest.kt:71` | **Still present.** Now filed as the symptom of K3-6 (missing `runTest`/Turbine deps) rather than as a standalone minor. |
| F5 (CI runs pytest only) | **Related, not duplicate.** F5 was the Python-side gap (fixed by PRs #12/#13). K3-3 is the native/Flutter half. |

---

## Corrections to the Dec-4 audit

### Correction 1 — C-M8 / R-M8: the "swallowed `CancellationException`" mechanism is overstated
The Dec-4 audit filed C-M8 ("`CancellationException` swallowed at ~20 pipeline sites") and R-M8 ("swallowed in 5 renamer places") and proposed a mechanical rethrow at ~25 sites (proposed PR #5, "Cancellation hygiene"). **That mechanism is wrong for nearly all of those sites.**

The pipeline layer is **entirely synchronous**: `ViewerPipeline.loadPage` / `thumbnailFor`, `AndroidMetadataExtractor.probe*`, `PhotoThumbs.decodeThumbnail`, `VideoFrames.grabFrame*`, `SafDiscovery.discover`, `RenameExecution.executePlan` / `undoRows`, `FolderDisplayName.resolveFolderDisplayName`, `MetadataBridge.*`, `MainActivity` channel handlers — all plain functions, none `suspend`, none containing a suspension point. A `CancellationException` can only be *thrown* at a suspension point; inside these call trees there is none, so a generic `catch (e: Exception)` there **cannot** trap one. The catches are broad (a smell), but they are not cancellation bugs.

Full census at `b2f3503` (all main Kotlin, excluding tests): **51** `catch (e: Exception)` sites, classified by whether a `CancellationException` could reach them:

- **1 live swallow:** `RenamerViewModel.kt:410` (`exportManifest`) — suspend fun, two `withContext(Dispatchers.IO)` blocks inside the `try`. Filed above as K1-2.
- **3 safe by construction:** `ViewerViewModel.kt:161,249,272` — each generic catch is preceded by `catch (e: CancellationException) { …; throw e }`. The viewer load path was already correct (Dec-4's "what is actually sound" note stands).
- **2 benign but silent:** `MainViewModel.kt:117,140` — suspend funs, but the `try` blocks contain only a non-suspend binder call; no suspension point, so no trap. Filed as K1-12 (silence, not cancellation).
- **45 non-suspend:** every other site sits in a plain function with no suspension point in its `try` block. Cannot trap cancellation.

**Consequence for proposed PR #5 ("Cancellation hygiene"):** do not do a mechanical rethrow at ~25 sites. The correct PR is K1-2 (one rethrow) + K1-3 (cooperative cancellation via `ensureActive()` in the blocking loops) + K1-12 (log the silent catches). The viewer needs no change on this axis. (Spot-checked by the parent: `exportManifest` confirmed `suspend` at `RenamerViewModel.kt:393`; zero `viewModelScope` / `Dispatchers.Default` / `async(` confirmed by grep.)

### Correction 2 — R-M12 count: 13 → 14
`RenamerViewModel` has 14 `MutableStateFlow`s, not 13. The file has 0 commits between `e5f25db` and `b2f3503`, so the Dec-4 count was a miscount, not a later addition. See K1-7.

---

## Verified clean (all three tracks)

- **`collectAsStateWithLifecycle()` everywhere.** All 26 collections across the three native screens use it (`AppRoot.kt` 5, `RenamerScreen.kt` 13, `ViewerScreen.kt` 8). Zero bare `collectAsState`.
- **No `GlobalScope`, no `runBlocking`, no `Thread.sleep` in main code.** `runBlocking` / `runTest` appear only in 4 test files, which is the sanctioned use.
- **Backing-property pattern followed everywhere.** Every `MutableStateFlow` is private with a public `StateFlow` exposure via `asStateFlow()`.
- **Scope functions used correctly.** `apply` for `Intent` config, `let` for null-safe transforms, `also` for side-effect assignment. No wrong-chooser cases found.
- **DataStore used correctly.** `GrantStore.kt`: `suspend edit{}`, cold `Flow` via `data.map{}`; collected with `collectAsStateWithLifecycle(initialValue = …)`; `context.applicationContext`.
- **Viewer cancellation handling is correct.** Three `catch (e: CancellationException) { throw e }` sites plus four `ensureActive()` checks between records.
- **vision-core collections are fine.** `dedupeSources` O(n) via `LinkedHashSet`, sorts O(n log n), `pageOf` O(1) `subList`, `ExecutionOrder` / `Plan` use set lookups.
- **No DI framework, no Context leak in production code.** No Hilt/Koin/Dagger. Manual factories pass only `filesDir` / `GrantStore` / nothing. `AppRoot.kt:100,106` uses `context.applicationContext`. `MediaPipeline` holds a `ContentResolver` (application-scoped service proxy). No `GlobalScope` / `runBlocking` in production code.
- **One-shot effects done correctly.** No `Channel`/`SharedFlow` exists because there are no one-shot effects in the native app — errors are sticky dismissible `StateFlow<String?>` state with explicit Dismiss buttons. Flutter's single snackbar is fired imperatively from a button handler.
- **Native SDK targets correct.** `vision-app` compileSdk 37 / minSdk 26 / targetSdk 36 — compileSdk ≥ targetSdk, targetSdk 36 current for Play policy (API 35/36 era), minSdk explicit. `debug_overlay` identical. `vision-android` (library) compileSdk 37 / minSdk 26, correctly omits `targetSdk`. `vision-core` is pure JVM — N/A.
- **`android:exported` on every Activity with an intent-filter.** API 31+ install rule satisfied.
- **No foreground service, no notifications owed.** No `ForegroundService`, `foregroundServiceType`, `POST_NOTIFICATIONS`, or `NotificationChannel` anywhere.
- **No `FileProvider` owed.** No share path exists; the only file export is the manifest CSV via SAF `CreateDocument`.
- **SAF usage correct.** Native renamer uses `ACTION_OPEN_DOCUMENT_TREE` — the folder-based pick the renamer needs.
- **Flutter runtime permissions at point-of-use.** `permission_handler` used correctly; manifest declares granular `READ_MEDIA_IMAGES`/`READ_MEDIA_VIDEO` + legacy `READ_EXTERNAL_STORAGE` capped at `maxSdkVersion 32`.
- **16 KB N/A for native.** Zero `.so`, zero JNI, zero `System.loadLibrary`/`external fun` under `native/`.
- **Gradle wrapper pinned.** Gradle `9.3.1`, consistent with AGP `9.1.0`.
- **Repository boundary, as designed.** No `Repository` class exists, but the UI never touches the filesystem/`ContentResolver` directly — every read goes ViewModel → `MediaPipeline`/`SafDiscovery` → `ContentResolver`. The SSOT is the live SAF tree; K2-3 is about the missing persistent index, not a boundary violation.

---

## Decisions needed from Glenn (nothing built until he calls these)

1. **K2-3: Room media index or filesystem-scan-as-design?** The largest decision in this audit. Building the index is a Template 1 PR; recording the scan as the design closes K2-3 as accepted with no code.
2. **K2-1 vs PR #16 sequencing:** K2-1 touches the same two files PR #16 rewrites (`RenamerViewModel.kt`, `RenamerScreen.kt`). Build K2-1 after #16 merges (rebase onto the new main), or fold the scope move into #16 before it merges — Glenn's call; do not stack them blindly.
3. **K2-2 restore scope:** auto-restore the last grant + re-discover on launch, or restore selection only (user taps to re-discover)?
4. **K3-1 vs MP9:** the shared `applicationId` presumably dates from MP9's "native replaces Flutter" direction. Until MP9 lands or is rejected, the collision is live. Distinct id now, or record the shells as mutually exclusive?
5. **K3-4 release posture:** real signing + R8 now, or record "debug-signed release is dev-only, Play upload blocked" in the runbook?
6. **Still open from Dec 4:** freeze re-freeze-vs-retire (B1); MP9 vs active Flutter stack; templates/library-pipeline wire-or-delete; DCIM leg + INTERNET permission (ADR-012); LICENSE (Glenn's alone).

---

## Suggested PR split (for Glenn's call — build order)

1. **Cancellation hygiene, rescoped** (K1-2 + K1-3 + K1-12): one rethrow, `ensureActive()` in the three loops, log the silent catches. Low risk, mechanical. *Replaces the Dec-4 proposed PR #5 as specified.*
2. **ViewModel-owned scope** (K1-1 + K2-1): move launching into the ViewModels. Medium risk (lifecycle behavior change); needs the rotation-cancel regression test. Sequence after PR #16 merges (same files).
3. **Dispatcher split + parallel thumbnails** (K1-4 + K1-5 + K1-13, with C-M9 cache fix as prerequisite): one `withContext` per page, `async` with a cap, decode on Default, publish once on Main.
4. **Indexed record updates** (K1-6): can ride with #3 (same file) or stand alone.
5. **Sealed UiState per screen** (K1-7 + K1-10): three small PRs, one per screen.
6. **Process-death restore** (K2-2 + K2-4): `SavedStateHandle` + launch-time restore + `BackHandler`. Needs the K2-2 restore-scope decision.
7. **Build hygiene** (K3-2 + K3-7 + K3-10): version catalog, pin Flutter targetSdk/NDK, one versioning rule. No behavior change; laptop gate only.
8. **CI for native/Flutter** (K3-3): new `.github/workflows/native-app.yml` (Gradle jobs + Flutter job). **Workflow file needs the browser route** — this VM's token lacks `workflow` scope.
9. **Release hardening** (K3-4 + K3-5 + K3-8): real signing + R8/proguard + NDK pin + 16 KB check + Baseline Profile. Needs the K3-4 release-posture decision. 16 KB verification is a laptop check (`llvm-readelf`, `zipalign -c -P 16`).
10. **Test pyramid tools** (K3-6): `kotlinx-coroutines-test` + Turbine deps, migrate the one `Thread.sleep` test to `runTest`.
11. **Hygiene** (K1-8 + K1-9 + K1-11, K2-5): value classes, `!!` removal, KDoc contract, debug-overlay DataStore. Fold into nearby PRs.
12. **Room media index** (K2-3): only if Glenn picks option (a). Largest PR in this audit.
13. **Docs** (K3-9): the three missing smoke-gate legs (cold start, rotation, background return) in the device runbook. Docs-only.

**Laptop verification for all of the above (Gradle gate, from `native/` in PowerShell with `$env:JAVA_HOME` / `$env:ANDROID_HOME` set per the repo runbook):** `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug` plus `:vision-app:assembleDebug` for the full gate. Flutter-side: `flutter analyze --no-pub`, `flutter test`. **No Dart/Python CI covers these changes — do not merge on python-only CI.**

## Handbook caveats applied

- Version pins are stale examples, not recommendations (Kotlin 2.1.0, Room 2.7.0 — do not copy; the repo's Kotlin 2.4.0 / AGP 9.1.0 / Gradle 9.3.1 are newer).
- 16 KB: same mandate as Godot, different tooling (NDK/linker + `llvm-readelf` here; Godot templates + `zipalign -P 16` there). Neither substitutes for the other.
- Hilt worker snippet is incomplete as printed (omits `@HiltWorker`); use Pack 4 Template 2.
- Room migrations: SQL handbook governs (BEGIN IMMEDIATE, `user_version`, busy_timeout, WAL 5-PRAGMA block, `VACUUM INTO`, STRICT); this set's guidance is thinner.
- "NDK r28+ defaults to 16 KB" — verify, don't trust; pass the flag explicitly.
- `SavedStateHandle` "< 50 KB" is guidance, not a constant.
- `StateFlow` "conflates duplicates" is imprecise (distinct-until-changed by `equals`).
- `Channel` is not the only one-shot-effect pattern (`SharedFlow(replay = 0, extraBufferCapacity = 1)` is the modern alternative).
- `adb reverse` example port is 8787 — generic; Pathfinder spoke uses 11450 (not this repo's concern).
- WorkManager "guaranteed" is overstated — eventual execution, not guaranteed timing.
- Baseline Profiles "20–40% cold-start improvement" is an unsourced range.
- No date/version printed — cite as "undated, API 34–36 / Kotlin 2.1.0 / Room 2.7.0 era".
- Gaps vs this repo: no DocumentsContract (the renamer's core API), no CMakeLists/externalNativeBuild, no proguard-rules.pro content.
