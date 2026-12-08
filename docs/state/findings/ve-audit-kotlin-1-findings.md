# Vision-Engine Kotlin-language audit (Pack 1 lens) — 2026-12-04

**Head:** main `b2f3503` ("fix(python): undo robustness, prefix edge cases, parity-probe cases; delete dead overlay tool (#13)")
**Lens:** Kotlin Android Master Handbook, Pack 1 (§1.1–1.6) — null safety, sealed/value
classes, scope functions, structured concurrency + Dispatcher split, Flow primitives,
collections/`.asSequence()`, launch vs async. Notes:
`~/workspace/research_notes/kotlin-android-master-handbook-notes.md`.
**Method:** read-only. Worktree `~/workspace/ve-audit-kotlin-1` (detached at `b2f3503`).
Every claim verified by reading code at that head; greps counted, not estimated.
**Verdict for this track: 0 BLOCKER / 7 MAJOR / 6 MINOR new findings.**
11 Dec-4 findings re-verified still present (listed as DUPLICATEs, not re-filed);
2 corrections to the Dec-4 audit (its C-M8/R-M8 mechanism is overstated — see below).

Cross-checks: Dec-4 audit report
`~/workspace/your_files/vision-engine-adversarial-audit-2026-12-04.md` (head `e5f25db`);
open draft PRs #14 (Dart-only), #15 (Flutter slideshow/manip), #16 (native rename
safety) — diffs read via `gh pr diff`. PR #16 base is main; its head is `3f1e36b`.
PR #15 head is `80ec3d6`.

---

## New findings

### MAJOR

#### K1-1 — Work lifetime is tied to composition, not the ViewModel: rotation cancels in-flight preview / execute / undo / load
- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt`
  (all public work is `suspend fun`: `selectGrant`, `preview`, `execute`, `undo`,
  `exportManifest` — no `viewModelScope` anywhere in the file);
  `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt`
  (same shape: `openFolder`, `loadMore`, `restoreThumb` are `suspend fun`, no
  `viewModelScope`); `native/vision-app/src/main/kotlin/com/visionengine/app/MainViewModel.kt`
  (same shape: `handlePickedFolder`, `handleRepickedFolder`, `forgetFolder`);
  call sites `native/vision-app/src/main/kotlin/com/visionengine/app/AppRoot.kt:128,136,194`
  (`rememberCoroutineScope()`), `…/renamer/RenamerScreen.kt:73,115,154,192,230`,
  `…/viewer/ViewerScreen.kt:111,174` (`scope.launch { viewModel.suspendFun() }`).
- **Handbook rule:** Pack 1 §1.4 structured concurrency — work lives and dies with its
  parent scope; Pack 2 §2.2 — the ViewModel survives rotation, the composition does not.
  Long-running screen work belongs to `viewModelScope`, not to a scope that dies with
  the composable.
- **Evidence:** grep for `viewModelScope` in all main Kotlin code returns **zero** hits.
  Every unit of work is launched from `rememberCoroutineScope()`, which is cancelled
  when the composable leaves the composition — i.e. on rotation. Consequences:
  - Rotate mid-`execute()`: cancellation propagates out of `executeLocked` before the
    manifest write (`RenamerViewModel.kt:255-299`); the renames already performed stay
    performed with **no manifest and no undo** (the R-M2 consequence, reached via
    rotation instead of a crash). PR #16 (manifest written *before* execute) closes
    the no-manifest half but the batch still aborts mid-way.
  - Rotate mid-`openFolder()` discovery: the discovery outcome is lost; `_loading`
    resets, records stay partial, and nothing re-runs the load — the user must re-pick
    the folder (Load More can continue only if rotation happened after discovery,
    because `lastSources` survives in the ViewModel).
  - `ViewerViewModel.onCleared()` cancels `loadJob`, but the load's *owner* is still
    the composition scope, not the ViewModel — `onCleared` is a backstop, not ownership.
- **Fix shape:** move launching into the ViewModels — `viewModelScope.launch { … }`
  inside `execute()`/`undo()`/`preview()`/`openFolder()`/`loadMore()`/
  `handlePickedFolder()` (keep the bodies as private suspend helpers); screens call
  plain (non-suspend) functions and only observe state. Cancel explicitly from
  `onViewerHidden()` / `onCleared()` where the current code already does.
- **PR plan:** "ViewModel-owned coroutine scope" — `RenamerViewModel.kt`,
  `ViewerViewModel.kt`, `MainViewModel.kt`, `RenamerScreen.kt`, `ViewerScreen.kt`,
  `AppRoot.kt` (drop the passed-down `scope`), plus tests in
  `RenamerViewModelTest.kt` / `ViewerViewModelTest.kt` (rotation-cancel regression:
  launch execute, cancel the *composition* scope, assert the job continues).
  Laptop gate: `.\gradlew.bat :vision-app:testDebugUnitTest :vision-app:lintDebug`
  from `native/`. **Not covered by PR #16** (its diff contains zero `viewModelScope`).

#### K1-2 — The one real `CancellationException` swallow: `RenamerViewModel.exportManifest`
- **File:** `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt:410`
  (`catch (e: Exception)` in `suspend fun exportManifest`, wrapping two
  `withContext(Dispatchers.IO)` blocks: `file.readText()` and
  `resolver.openOutputStream(uri)`).
- **Handbook rule:** Pack 1 §1.4 Golden Rule — never swallow `CancellationException`;
  rethrow it or catch only specific exceptions.
- **Evidence:** this is the **only** generic catch in main code that sits in a suspend
  function with suspension points inside its `try` block. If the export coroutine is
  cancelled during the read or the stream open, the `CancellationException` is caught,
  converted to `_error.value = "Export failed: …"`, and the coroutine completes
  *normally* instead of propagating cancellation — the UI scope believes the export
  finished, and the caller's `finally` / parent cancellation handling never runs.
  Full census at `b2f3503`: **51** `catch (e: Exception)` sites in main code; exactly
  **1** is a live swallow (this one). See Corrections for why the other 50 are not.
- **Fix shape:** one line — `catch (e: CancellationException) { throw e }` before the
  generic catch, or narrow the catch to `IOException`.
- **PR plan:** fold into the cancellation-hygiene PR (with K1-3): `RenamerViewModel.kt`
  + a test that cancels an in-flight export and asserts the job is cancelled, not
  errored. Laptop gate as K1-1. **Not covered by PR #16** (its diff contains no change
  to this catch — the string `Export failed` does not appear in the PR #16 diff at all).

#### K1-3 — No cooperative cancellation inside the blocking loops
- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`
  (`executePlan`, per-op binder loop over the whole batch; `undoRows`, same);
  `native/vision-android/src/main/kotlin/com/visionengine/android/pipeline/MediaPipeline.kt`
  (`loadPage`, 50 metadata probes per call — each an EXIF parse or a
  `MediaMetadataRetriever` pass);
  `native/vision-android/src/main/kotlin/com/visionengine/android/saf/SafDiscovery.kt`
  (`discover`, whole-cursor enumeration loop).
- **Handbook rule:** Pack 1 §1.4 structured concurrency — cancellation must be honored
  cooperatively; a coroutine that never suspends never notices it was cancelled.
- **Evidence:** `ensureActive()` appears in exactly **4** places, all in
  `ViewerViewModel.kt` (between records, never inside a page). The three loops above
  contain **zero** suspension points and **zero** cancellation checks: a cancelled load
  still probes all 50 records' metadata before returning; a cancelled execute still
  renames the whole batch (each `backend.rename` is a binder call, not a suspension
  point) and only then discovers it was cancelled — after the manifest write has been
  skipped (see K1-1). The generic catches inside these loops do *not* swallow
  cancellation (they cannot — see Corrections); the defect is the opposite: the loops
  never *check* for it.
- **Fix shape:** make the loops suspend-aware — either make `executePlan`/`undoRows`/
  `loadPage`/`discover` `suspend` and call `ensureActive()` per iteration, or pass a
  `() -> Unit` cancellation check (`ensureActive` from the caller) into the loop.
  Cheapest correct form for the pipeline: `suspend fun loadPage` with
  `ensureActive()` per record.
- **PR plan:** "cooperative cancellation in rename + pipeline loops" —
  `RenameExecution.kt`, `MediaPipeline.kt`, `SafDiscovery.kt`, `ViewerPipeline.kt`
  (interface change if the functions become suspend), call sites in both ViewModels,
  tests asserting a cancelled load/execute stops after the current item. Laptop gate
  as K1-1. **Not covered by PR #16** (zero `ensureActive` in its diff).

#### K1-4 — Zero `Dispatchers.Default`: all CPU work runs on the IO pool
- **Files:** every `withContext` in main code — `RenamerViewModel.kt:255,281,324,358,396,399`,
  `ViewerViewModel.kt:144,229,267,287,332,338`, `AutoChecks.kt:58,72` — all
  `Dispatchers.IO`. `grep -rn "Dispatchers.Default"` over all main Kotlin: **0 hits**.
- **Handbook rule:** Pack 1 §1.4 Dispatcher split — `Dispatchers.IO` for network &
  disk; `Dispatchers.Default` for CPU: JSON parsing, sorting, diffing, audio/LLM prep.
  The notes name thumbnail/metadata computation as the Vision-Engine Default case.
- **Evidence:** everything the pipeline does is CPU-bound and currently runs inside
  `withContext(Dispatchers.IO)` (or on Main — see M13 duplicate): `BitmapFactory`
  decode + `createScaledBitmap` + JPEG compress (`PhotoThumbs.kt`,
  `VideoFrames.kt`), `ExifInterface` parse (`AndroidMetadataExtractor.kt`),
  `MediaMetadataRetriever` passes, `sortSources` / `compareSources`, FNV thumb-key
  hashing. The IO dispatcher is a bounded pool sized for *blocking* I/O; parking its
  threads on bitmap decode starves real I/O (SAF reads, DataStore) behind CPU work.
  The split is not just stylistic: on a 50-record page the VM does 50 sequential
  decode+parse cycles on IO threads that the SAF layer also needs.
- **Fix shape:** wrap decode/parse work in `withContext(Dispatchers.Default)` at the
  ViewModel call sites (`thumbnailFor` + `decodeThumbBytes` in `ViewerViewModel.kt`),
  or make the pipeline dispatcher-aware (suspend functions that switch internally:
  IO for reads, Default for decode/parse). Keep SAF/ContentResolver calls on IO.
- **PR plan:** "dispatcher split: Default for decode/parse" — `ViewerViewModel.kt`,
  `MediaPipeline.kt` (or the call sites only), tests unchanged (dispatcher is an
  implementation detail; assert behavior, not thread). Laptop gate as K1-1.

#### K1-5 — Sequential thumbnails, 100 dispatcher hops per page; zero `async`/`await`
- **File:** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt:267-330`
  (`loadNextPageLocked` per-record loop).
- **Handbook rule:** Pack 1 §1.6 — `launch` for fire-and-forget; `async` + `await()`
  to run two or more independent tasks in parallel. The notes name "async+await() to
  parallelise thumbnail + metadata work" as the Vision-Engine case.
- **Evidence:** `grep -rn "async("` over all main Kotlin: **0 hits**. Each of the 50
  records in a page is processed strictly sequentially, and each record costs **two**
  `withContext(Dispatchers.IO)` hops (`thumbnailFor`, then `decodeThumbBytes`) —
  **100 dispatcher hops per page**, each hop a suspend/resume round-trip, with zero
  overlap between independent records. Thumbnail fetch for record N+1 cannot start
  until record N's decode finishes, although the records are fully independent.
- **Fix shape:** one `withContext` per page; inside it, `async` per record (or a
  chunked `async` with a concurrency cap, e.g. `limitedParallelism(4)`), then
  `awaitAll()` and publish once (see K1-6). **Dependency:** `ThumbnailCache` is not
  thread-safe (Dec-4 C-M9, DUPLICATE below) — parallel fetches would race on the
  cache. Fix C-M9 first (synchronize the cache or confine it to one dispatcher) or
  serialize cache access inside the parallel block.
- **PR plan:** "parallel page thumbnails" — `ViewerViewModel.kt`, `MediaPipeline.kt`,
  `Cache.kt` (C-M9 fix, prerequisite), `ViewerViewModelTest.kt` (page-load test
  asserting all 50 thumbs land and order is preserved). Laptop gate as K1-1.

#### K1-6 — O(n²) record-list updates, one StateFlow emission per record
- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt`
  — `loadNextPageLocked`'s `loadPage` callback (`_records.value = _records.value +
  ViewerRecord(…)` per record, inside `withContext(Dispatchers.IO)`),
  `updateRecord` (`_records.value.map { … }` — full-list copy per thumbnail),
  `enforceBitmapCap` (re-`map`s the whole list once per evicted bitmap).
- **Handbook rule:** Pack 1 §1.6 — `associateBy { it.id }` for O(1) lookup; avoid
  intermediate lists per step on large data. (Zero `associateBy` / `asSequence` /
  `groupBy` / `partition` uses in all main Kotlin — the handbook's collection ops are
  entirely absent.)
- **Evidence:** `_records` grows to the full loaded library (hundreds to thousands of
  records). Every thumbnail update copies the *entire* list (`map` = O(n) allocation)
  and emits a new StateFlow value → a recomposition per thumbnail, 50 emissions per
  page, each O(n). `updateRecord` is called once per record *plus* once per bitmap
  eviction; `enforceBitmapCap` can re-map the list several times per record. Cost per
  page is O(n × page) list copies where n is the total loaded count — it grows
  quadratically with library size. The load path has the same shape in miniature:
  one list-copy + one emission per record instead of one publish per page.
- **Fix shape:** index-based single-element update (find the index once, copy the
  list once with `toMutableList()`, `set(index, copy)`, assign once); batch the page
  append — collect records in the IO block, assign `_records.value` once on Main;
  optionally keep a `Map<String, ViewerRecord>` (`associateBy { it.record.source.id }`)
  alongside the list for O(1) lookup. Also moves the publish off the IO dispatcher
  (see K1-13).
- **PR plan:** "indexed record updates + batched page publish" —
  `ViewerViewModel.kt`, `ViewerViewModelTest.kt` (assert one emission per page,
  update cost independent of list size). Laptop gate as K1-1.

#### K1-7 — No sealed `UiState` anywhere: 14 + 8 + 4 parallel StateFlows
- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt`
  (14 `MutableStateFlow`s), `…/viewer/ViewerViewModel.kt` (8), `…/MainViewModel.kt`
  (4 + 1 cold `Flow`). `grep -rn "sealed "` over all main Kotlin: **0 hits**.
  No `@JvmInline value class` either (0 hits).
- **Handbook rule:** Pack 1 §1.2 — sealed interface for exhaustive screen states
  (`Idle` / `Loading` / `Ready` / `Error`); a `when` over the hierarchy forces every
  state to be handled. Pack 1 §1.5 — screen `UiState` in a single `StateFlow`.
- **Evidence:** this is Dec-4 R-M12, re-verified at `b2f3503` with a **corrected
  count**: R-M12 said 13 parallel StateFlows in `RenamerViewModel`; the file has 14
  (`selectedGrant, grantLost, discovery, plan, planCounts, skippedRows, previewFresh,
  executing, executeResult, manifestFile, undoResult, undoRemaining, reportText,
  error`). The file is unchanged since `e5f25db` (`git log e5f25db..b2f3503` on it: 0
  commits), so the Dec-4 count was a miscount, not a later addition. The 14 flows can
  describe impossible combinations (e.g. `executing=true` with a stale `executeResult`
  and `previewFresh=true`); nothing enforces which combinations are legal. The
  viewer (8 flows) and main (4 flows + cold `entries`) have the same shape.
  `MainViewModel.AppUiState` is a plain data class, not sealed, and its `ready` flag
  is never written (see K1-10).
- **Fix shape:** one sealed `UiState` per screen (`sealed interface RenamerUiState`
  etc.) exposed as a single `StateFlow` via `stateIn(WhileSubscribed(5_000))`;
  screens `collectAsStateWithLifecycle()` the one flow and `when` over it. Mechanical
  but wide — every collector in `RenamerScreen.kt` (13 collections), `ViewerScreen.kt`
  (8), `AppRoot.kt` (5) changes.
- **PR plan:** "sealed UiState per screen" — one PR per screen (renamer, viewer,
  main), each updating its ViewModel + screen + tests. Laptop gate as K1-1.

### MINOR

#### K1-8 — Raw `String` IDs everywhere; no `@JvmInline value class`
- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt`
  (`executePlan` / `undoRows` / `RenameBackend` take `srcPath`, `documentUri`,
  `treeUri`, `treeDocumentId`, `newName`, `originalName` — six different
  string-typed identifiers), `native/vision-core/src/main/kotlin/com/visionengine/core/MediaSource.kt`
  (`id: String`), `native/vision-android/src/main/kotlin/com/visionengine/android/saf/GrantModel.kt`
  (grant URIs as `String`).
- **Handbook rule:** Pack 1 §1.2 — `@JvmInline value class` wraps a primitive for
  type safety (`TrackId` vs `UserId`) at zero allocation cost.
- **Evidence:** no observed mix-up bug — the current code is correct — but a
  wrong-string mix-up (document URI where a tree document ID is expected) compiles
  fine today, and the rename path is exactly where such a mix-up would silently
  rename the wrong file. Hardening only.
- **Fix shape:** `value class MediaId(val raw: String)`, `DocumentUri`, `TreeDocumentId`
  in the rename pipeline; convert at the SAF boundary. PR plan: fold into a rename
  PR (e.g. with K1-1's renamer half). Laptop gate as K1-1.

#### K1-9 — `!!` in production code (3 sites, all currently safe)
- **Files:** `native/debug_overlay/src/main/kotlin/com/visionengine/debugoverlay/ChecklistProvider.kt:27`
  (`ChecklistStore(context!!)` in `ContentProvider.onCreate()` — safe in practice,
  the framework guarantees a context after `attachInfo`, but `requireNotNull`
  would say so); `native/vision-android/src/main/kotlin/com/visionengine/android/meta/VideoReader.kt:83`
  (`warnings.add(location.third!!)` — guarded by `if (location.third != null)` on
  the line above; smart-cast does not apply to `Triple` component access, hence the
  `!!`); `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenameExecution.kt:36`
  (`it.postRenameUri!!` inside `.associate` — guarded by the adjacent filter
  `it.outcome == OpOutcome.RENAMED && it.postRenameUri != null`).
- **Handbook rule:** Pack 1 §1.1 — avoid `!!` outside tests; use `requireNotNull` or
  safe-call chains.
- **Evidence:** all three are provably safe *as written*; each is one careless edit
  away from an NPE (e.g. changing the `ExecuteResult.renamedUris` filter without
  touching the `associate`). PR #16's diff leaves the `RenameExecution.kt:36` line
  untouched (context line), so it survives the in-flight rename work.
- **Fix shape:** `location.third?.let { warnings.add(it) }`; `mapNotNull` for
  `renamedUris`; `requireNotNull(context) { … }` for the provider. One-line each.
  PR plan: fold into any nearby PR (K1-2/K1-3 hygiene or PR #16 follow-up).

#### K1-10 — `AppUiState.ready` never changes; the "Starting" branch is dead
- **Files:** `native/vision-app/src/main/kotlin/com/visionengine/app/MainViewModel.kt`
  (`AppUiState(ready: Boolean = true)`; `grep _uiState.value` in the file: zero
  writes); `native/vision-app/src/main/kotlin/com/visionengine/app/AppRoot.kt:157`
  (`Text(if (state.ready) "Native foundation ready" else "Starting")`).
- **Handbook rule:** Pack 1 §1.2 — model state honestly; dead states are a smell that
  the state model is not the real one.
- **Evidence:** `ready` is always `true`; "Starting" can never render. The flag
  presumably predates a real init sequence that no longer exists.
- **Fix shape:** delete the flag (and the branch), or drive it from a real readiness
  signal. One-line to few-line change; fold into the K1-7 main-screen UiState PR.

#### K1-11 — `ViewerPipeline`'s off-Main contract is undocumented
- **File:** `native/vision-android/src/main/kotlin/com/visionengine/android/pipeline/ViewerPipeline.kt`
  (interface, 0 doc comments; `loadPage` / `thumbnailFor` are synchronous blocking
  functions that do disk reads, EXIF parsing, and bitmap decode).
- **Handbook rule:** Pack 1 §1.4 — the dispatcher split only works if the contract is
  stated; a blocking API with no threading contract invites a Main-thread call.
- **Evidence:** two of the five call sites already get it wrong (see R-M4 duplicate:
  discovery is a different API, but the same implicit-contract failure mode applies
  to the pipeline — nothing in the interface says "do not call on Main"). The
  ViewModels happen to wrap the calls in `withContext(Dispatchers.IO)`; a future
  caller has no way to know it must.
- **Fix shape:** KDoc on the interface ("All functions block on disk I/O and CPU
  decode; call only from `Dispatchers.IO`/`Default`, never Main") — or, better, make
  the functions `suspend` and switch dispatchers internally (which also enables
  K1-3's `ensureActive`). Fold into the K1-3/K1-4 PR.

#### K1-12 — Empty catches hide grant-permission release failures
- **File:** `native/vision-app/src/main/kotlin/com/visionengine/app/MainViewModel.kt:117,140`
  (`catch (e: Exception) {}` around `resolver.releasePersistableUriPermission` in
  `handleRepickedFolder` and `forgetFolder`).
- **Handbook rule:** Pack 1 §1.4 — catch only specific exceptions; never silently
  swallow.
- **Evidence:** both are in suspend functions but their `try` blocks contain no
  suspension point (a binder call only), so they cannot trap `CancellationException`
  — this is *not* a cancellation finding. The defect is silence: if the release
  fails, the stale persisted permission survives, grant state disagrees with the
  system, and nothing is logged. (Two more empty catches of the same shape exist in
  `MediaPipeline.kt` around `descriptor.close()` — close failures, equally silent.)
- **Fix shape:** log the failure (`Log.w`) and, for the release case, surface it in
  `_pickFailure` or a warning. Fold into the K1-2 hygiene PR.

#### K1-13 — Viewer state mutated from the IO dispatcher
- **File:** `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerViewModel.kt:229-248`
  (`loadPage`'s `onRecord` callback does `_records.value = _records.value +
  ViewerRecord(…)` *inside* `withContext(Dispatchers.IO)`).
- **Handbook rule:** Pack 1 §1.4/§1.5 — UI state is Main-confined; `StateFlow.value`
  is thread-safe to set, but read-modify-write (`value = value + x`) is not atomic
  across threads.
- **Evidence:** the callback's read-modify-write runs on IO while `updateRecord`
  (Main) does its own read-modify-write on the same flow. A `restoreThumb` update
  landing between the callback's read and write is silently clobbered. The window is
  narrowed in practice because the screen only fires `restoreThumb` when `!loading`,
  but the pattern is wrong and the race is real if that guard ever changes.
- **Fix shape:** collect records in the IO block; publish once on Main (fold into
  K1-6's batched-publish fix).

---

## Duplicates — Dec-4 findings re-verified still present at `b2f3503`

Not re-filed as new. Each was checked against the code at this head (not copied from
the Dec-4 report).

| Dec-4 ID | Finding (one line) | Verification at `b2f3503` |
|---|---|---|
| R-M4 | Discovery runs ContentResolver I/O on Main | Still present. `RenamerViewModel.selectGrant` calls `discover()` with no `withContext` (caller is the screen's Main scope). **Two further call sites found by this track:** `MainViewModel.handlePickedFolder` / `handleRepickedFolder` call `discover()` + `resolveFolderDisplayName()` (binder query) with no `withContext`; `AppRoot` `LaunchedEffect` → `refreshHealth` → `persistedGrantUris` (binder call) on Main. `ViewerViewModel.openFolderLocked` correctly wraps discovery in `withContext(Dispatchers.IO)`. **Not covered by PR #16** — its `selectGrant` diff leaves the `discover()` call as an unchanged context line. |
| R-M12 | No sealed `UiState` (13 parallel StateFlows) | Still present; count corrected to **14** (see K1-7). File unchanged since `e5f25db`. |
| R-M15 | `skippedRowsFor` re-parses collision reasons out of display strings | Still present (`RenameExecution.kt:364-391`, `substringBefore/After` on `report.skippedCollision` lines). |
| V-M3 | `restoreThumb` has no non-cancellation catch; throw escapes into `LaunchedEffect` | Still present (`ViewerViewModel.kt:376-405` has `try/finally` only; call site `ViewerScreen.kt:160-162` is a bare `LaunchedEffect`). |
| V-M4 | `repickTarget` / `tab` are `remember`, not `rememberSaveable` | Still present (`AppRoot.kt:119-120`). |
| C-M5 | File-path thumbnails `readBytes()` the whole file with no cap | Still present (`MediaPipeline.kt:229-231` `file.readBytes()`); the URI path caps at 64 MB (`maxSourceBytes`), the file path does not. |
| C-M9 | `ThumbnailCache` not thread-safe, shared across two concurrent IO paths | Still present (`Cache.kt`: plain `HashMap` + `mutableList` + unsynchronized `hits/misses/evictions`; shared by the page-load path and `restoreThumb`, both on IO). Prerequisite for K1-5. |
| C-M12 | Native `ExifOps` has zero production callers | Still present — grep finds no callers in `native/`; the only `ExifOps.*` call sites are the Flutter `MainActivity.kt` calls to the *Flutter-side* `ExifOps`. |
| C-M13 | Grant health never refreshed, refresh API dead | Still present — `GrantStore.markHealthy` (`GrantStore.kt:112`) has **zero** callers anywhere in main code. |
| Flutter M13 | MethodChannel handlers do file I/O on the UI thread | Still present (`app/android/.../MainActivity.kt:20-40,47-74` — `MetadataBridge.probePhoto/probeVideo/getVideoFrame`, `ExifInterface(path)` construction, `ExifOps.*` writes, all synchronously on the platform/Main thread). **Not covered by PR #15** — its `MainActivity.kt` diff contains no dispatcher/launch change. |
| Flutter M1 | `ExifOps.writeAndVerify` self-referential (app/android) | Still present on main; **covered by open PR #15** (rewrites `ExifOps.kt` + `MainActivity.kt`). |
| Minor | `compareSources` locale-sensitive sort (`lowercase()` with no `Locale`) | Still present (`Ordering.kt:5`). |
| Minor | `pageOf` overflow (offset+limit can overflow `Int`) | Still present in theory (`Ordering.kt:39-43`); unreachable in practice (only caller passes `PAGE_SIZE = 50`). |

---

## Corrections to the Dec-4 audit

### Correction 1 — C-M8 / R-M8: the "swallowed `CancellationException`" mechanism is overstated
The Dec-4 audit filed C-M8 ("`CancellationException` swallowed at ~20 pipeline sites")
and R-M8 ("swallowed in 5 renamer places") and proposed a mechanical rethrow at ~25
sites (proposed PR #5, "Cancellation hygiene"). **That mechanism is wrong for nearly
all of those sites.**

The pipeline layer is **entirely synchronous**: `ViewerPipeline.loadPage` /
`thumbnailFor`, `AndroidMetadataExtractor.probe*`, `PhotoThumbs.decodeThumbnail`,
`VideoFrames.grabFrame*`, `SafDiscovery.discover`, `RenameExecution.executePlan` /
`undoRows`, `FolderDisplayName.resolveFolderDisplayName`, `MetadataBridge.*`,
`MainActivity` channel handlers — all plain functions, none `suspend`, none containing
a suspension point. A `CancellationException` can only be *thrown* at a suspension
point; inside these call trees there is none, so a generic `catch (e: Exception)`
there **cannot** trap one. The catches are broad (a smell), but they are not
cancellation bugs.

Full census at `b2f3503` (all main Kotlin, excluding tests): **51** `catch (e:
Exception)` sites. Classified by whether a `CancellationException` could reach them:

- **1 live swallow:** `RenamerViewModel.kt:410` (`exportManifest`) — suspend fun, two
  `withContext(Dispatchers.IO)` blocks inside the `try`. Filed above as K1-2.
- **3 safe by construction:** `ViewerViewModel.kt:161,249,272` — each generic catch is
  preceded by `catch (e: CancellationException) { …; throw e }`. The viewer load path
  was already correct (Dec-4's "what is actually sound" note stands).
- **2 benign but silent:** `MainViewModel.kt:117,140` — suspend funs, but the `try`
  blocks contain only a non-suspend binder call; no suspension point, so no trap.
  Filed as K1-12 (silence, not cancellation).
- **45 non-suspend:** every other site sits in a plain function with no suspension
  point in its `try` block. Cannot trap cancellation.

**Consequence for proposed PR #5 ("Cancellation hygiene"):** do not do a mechanical
rethrow at ~25 sites. The correct PR is K1-2 (one rethrow) + K1-3 (cooperative
cancellation via `ensureActive()` in the blocking loops) + K1-12 (log the silent
catches). The viewer needs no change on this axis.

### Correction 2 — R-M12 count: 13 → 14
`RenamerViewModel` has 14 `MutableStateFlow`s, not 13. The file has 0 commits between
`e5f25db` and `b2f3503`, so the Dec-4 count was a miscount, not a later addition.
See K1-7.

---

## Verified clean (Pack 1) — no finding

- **`collectAsStateWithLifecycle()` everywhere.** All 26 collections across the three
  screens use it (`AppRoot.kt` 5, `RenamerScreen.kt` 13, `ViewerScreen.kt` 8). Zero
  bare `collectAsState`. (Dec-4 verified two screens; this track verified the third.)
- **No `GlobalScope`, no `runBlocking`, no `Thread.sleep` in main code.** `runBlocking`
  / `runTest` appear only in 4 test files, which is the sanctioned use.
- **Backing-property pattern followed everywhere.** Every `MutableStateFlow` is
  private with a public `StateFlow` exposure via `asStateFlow()`.
- **Scope functions used correctly.** `apply` for `Intent` config (`AutoChecks.kt:31`,
  `SafPicker.kt:19`), `let` for null-safe transforms (`MetadataBridge.kt`,
  `MediaPipeline.kt` cache-hit early returns), `also` for side-effect assignment
  (`GrantModel.kt:56,68`, `ViewerViewModel.kt:224`). No wrong-chooser cases found.
- **DataStore used correctly.** `GrantStore.kt`: `suspend edit{}`, cold `Flow` via
  `data.map{}`; collected with `collectAsStateWithLifecycle(initialValue = …)`.
- **`LaunchedEffect(folders)` does not re-trigger per recomposition.**
  `FolderState` is a data class (`GrantModel.kt:31`), so the effect key compares
  structurally; it restarts only when folder states actually change.
- **Viewer cancellation handling is correct.** Three `catch (e:
  CancellationException) { throw e }` sites plus four `ensureActive()` checks between
  records (`ViewerViewModel.kt:144-161, 249, 272, 255, 281, 293, 335`).
- **vision-core collections are fine.** `dedupeSources` O(n) via `LinkedHashSet`,
  sorts O(n log n), `pageOf` O(1) `subList`, `ExecutionOrder` / `Plan` use set
  lookups, `skippedRowsFor` builds sets before scanning. The collection problems
  are confined to `ViewerViewModel` (K1-6).
- **`deriveFolderStates` is O(n)** with map lookups; recomputed per recomposition but
  cheap (`GrantModel.kt:88-109`).
- **`AutoChecks` cancellation is correct.** `waitForProcess` polls with `delay(500)`
  (a real suspension point); its generic catch wraps a non-suspend `startActivity`
  call and cannot trap cancellation.
- **`!!` count is 3, all guarded** (see K1-9); no other `!!` in main code.
- **No `Channel` / `SharedFlow` / `stateIn` / `SharingStarted` / `SupervisorJob` /
  `CoroutineExceptionHandler` / Flow `.catch` in main code.** (The two `Channel`
  grep hits are Flutter `MethodChannel`, not coroutines.) One-shot effects are done
  via persistent state + manual dismiss, which is adequate here — there is no
  snackbar/navigation one-shot to lose.

---

## Coverage matrix vs open PRs

| Finding | PR #14 | PR #15 | PR #16 |
|---|---|---|---|
| K1-1 scope ownership | — (Dart) | — | **Not covered** (0 `viewModelScope`) |
| K1-2 exportManifest swallow | — | — | **Not covered** (catch untouched) |
| K1-3 cooperative cancellation | — | — | **Not covered** (0 `ensureActive`) |
| K1-4 Default dispatcher | — | — | — |
| K1-5 parallel thumbnails | — | — | — |
| K1-6 O(n²) record updates | — | — | — |
| K1-7 sealed UiState | — | — | — |
| K1-8 value classes | — | — | — |
| K1-9 `!!` ×3 | — | — | **Not covered** (`:36` line unchanged) |
| K1-10 dead `ready` flag | — | — | — |
| K1-11 undocumented contract | — | — | — |
| K1-12 empty catches | — | — | — |
| K1-13 IO state mutation | — | — | — |
| R-M4 (duplicate) | — | — | **Not covered** (`discover()` unwrapped) |
| Flutter M13 (duplicate) | — | **Not covered** (no dispatcher change) | — |
| Flutter M1 (duplicate) | — | **Covered** | — |
| B1/R-M1/R-M2/R-M6/C-M4 | — | — | **Covered** (PR #16 scope) |

## Suggested PR split (for the parent / Glenn's call)

1. **Cancellation hygiene, rescoped** (K1-2 + K1-3 + K1-12): one rethrow, `ensureActive`
   in the three loops, log the silent catches. Low risk, mechanical. Replaces the
   Dec-4 proposed PR #5 as specified.
2. **ViewModel-owned scope** (K1-1): move launching into the ViewModels. Medium risk
   (lifecycle behavior change); needs the rotation-cancel regression test.
3. **Dispatcher split + parallel thumbnails** (K1-4 + K1-5 + K1-13, with C-M9 cache
   fix as prerequisite): one `withContext` per page, `async` with a cap, decode on
   Default, publish once on Main.
4. **Indexed record updates** (K1-6): can ride with #3 (same file) or stand alone.
5. **Sealed UiState per screen** (K1-7 + K1-10): three small PRs, one per screen.
6. **Hygiene** (K1-8 + K1-9 + K1-11): value classes, `!!` removal, KDoc contract.
   Fold into nearby PRs where convenient.

Laptop verification for all of the above (Gradle gate, from `native/` in PowerShell
with `$env:JAVA_HOME` / `$env:ANDROID_HOME` set per the repo runbook):
`.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest :vision-app:lintDebug`
plus `:vision-app:assembleDebug` for the full gate. No Dart/Python CI covers these
changes — do not merge on python-only CI.
