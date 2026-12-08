# Kotlin & Android Master Handbook — Cheat-Sheet Notes (all 10 packs)

**Source:** `~/workspace/user/files/kotlin_android_complete_10_pack_masterbook_6_b7lf.pdf`
(25 pages, A4; PDF metadata title "Kotlin & Android Complete 10-Pack Masterbook (All 10
Packs Combined)", Author Gemini, Producer pypdf). **This 10-pack supersedes the 4-pack
set** absorbed earlier the same day (`kotlin_android_master_handbook_all_4_packs_15_rr9k.pdf`
plus the four individual pack PDFs). Packs 1–3 are the same content, verified section by
section; Pack 4 is entirely new; Packs 5–9 are new; the old Pack 4 (visual gallery) is
now Pack 10 with revised content.
**Absorbed:** 4-pack 2026-12-04; 10-pack 2026-12-04 (evening). Kotlin 2.x & native
Android reference, 10 packs.
**Date/version:** **none printed** anywhere in the set. Era anchors from content only:
Kotlin `2.1.0` (Dec 2024), Room `2.7.0`, NDK `r28+`, Android API `34–36`, Play target
`35/36`. Content is current to roughly the Android 15 / API 35 era; the APIs it teaches
are not thereby wrong, but the version pins are illustrative, not current recommendations.
**How to use:** handbook content first, then a `→ Glenn` line where it touches his actual
code. "Call it by name" = the exact term/call to use in code and in prompts to coding agents.
**Layout note:** PDF text extraction scrambles multi-column tables throughout this set
(worst: Pack 10 p. 1–2 decoder, Pack 6 §3 FGS type table, Pack 2 §6, Pack 1 §6). Where
extraction was unrecoverable, Pack 10 was re-read from the extracted text cross-checked
against the 4-pack's visual read of the same templates. Numbers and code below were
cross-checked across the 10-pack and the 4-pack PDFs where they appear twice.

---

## Changelog — 10-pack vs 4-pack (what is new, changed, or corrected)

1. **Pack 4 is NEW — Networking, OkHttp, Retrofit & Offline-First Sync.** The old Pack 4
   (visual gallery) moved to Pack 10. New: kotlinx.serialization DTOs, OkHttp setup,
   `NetResult` + `safeApiCall`, Outbox pattern, Idempotency-Key, Authenticator, `callbackFlow`
   connectivity.
2. **Pack 5 is NEW — Lifecycle, Process Death, SavedState & Navigation.** Type-safe
   Navigation 2.8+ routes, `SavedStateHandle.getStateFlow` drafts, `am kill` process-death
   test, `ActivityResultContracts`, `Channel(BUFFERED)` one-shot events (explicitly NOT
   `SharedFlow(0)`), predictive back.
3. **Pack 6 is NEW — Foreground Services (API 34–36), Notifications & Doze.** Full FGS
   type/permission table, 6-hour `dataSync`/`mediaProcessing` quota + `onTimeout()`,
   `shortService` 3-minute limit, `ServiceCompat.startForeground` 5-second rule,
   `POST_NOTIFICATIONS`, expedited WorkManager.
4. **Pack 7 is NEW — Scoped Storage, MediaStore, SAF & DataStore.**
   `takePersistableUriPermission`, `AtomicFile`, `PickVisualMedia` (zero permissions),
   storage cheat table (GGUF/MBTiles → `getExternalFilesDir`), DataStore + Tink AEAD
   replacing deprecated `EncryptedSharedPreferences`.
5. **Pack 8 is NEW — Performance, Memory, StrictMode & Baseline Profiles.** 16.6 ms frame
   budget, debug StrictMode, `onTrimMemory` eviction, `dumpsys gfxinfo`/`meminfo`,
   `am start -W` cold start < 500 ms, 4 GB LMK rule (~600–900 MB RSS), Coil downsample,
   startup deferral off `Application.onCreate`.
6. **Pack 9 is NEW — Kotlin Testing, Turbine, Migrations & Compose UI QA.**
   `MainDispatcherRule`, Turbine `FakeRepo` test, `MigrationTestHelper`,
   Robolectric + `createComposeRule`, CI gate `testDebugUnitTest` + `lintVitalRelease`.
7. **Pack 10 (was Pack 4) revised.** Gallery reorganized into 4 new blueprints (SSOT stack;
   Process Death & Nav Guard; FGS & Scoped Storage; Perf/16 KB/Verified QA). Decoder
   expanded 13 → 15 rows (adds FGS `SecurityException` + `dataSync` 6-hour rows; drops
   `productFlavors` / `@Keep` / `adb reverse` rows). Templates rewritten A–C. Top 8 →
   Top 10 Golden Rules (adds "Test Real Migrations" + "Verify Real Hardware").
8. **Packs 1–3 content unchanged from the 4-pack**, verified section by section. Only the
   Pack 1 gaps note is updated (lifecycle collection is now Pack 5).
9. **Binder limit now quantified:** 1 MB shared Binder transaction buffer (Pack 5) vs the
   4-pack's "< 50 KB guidance" — same rule, now with the mechanism named.
10. **Pack 9 treats `MigrationTestHelper` as current practice** — softens the 4-pack's
    "status has shifted across Room versions" caution.
11. **Still undated, no version printed; same era anchors** (Kotlin 2.1.0, Room 2.7.0,
    NDK r28+, API 34–36).
12. **`DocumentsContract` still absent** (Pack 7 doesn't mention it) — the Vision-Engine
    renamer gap stands.

---

## Pack map

| Pack | Title | What's inside |
|---|---|---|
| 1 | Kotlin Core, Coroutines, Flow & Android Idioms | Null safety, sealed/value classes, scope functions, structured concurrency, cold Flow vs StateFlow vs SharedFlow vs Channel, collections |
| 2 | Architecture, Room, Hilt, WorkManager & Lifecycle | Offline-first SSOT, rotation vs process death, Room + migrations, Hilt DI, WorkManager vs ForegroundService, DataStore, type-safe nav |
| 3 | Gradle Kotlin DSL, Manifest, NDK/16 KB, R8 & ADB | Version catalogs, SDK targets, permissions + SAF, NDK/JNI + 16 KB ELF alignment, R8, ADB/dual-device QA, testing pyramid |
| 4 | Networking, OkHttp, Retrofit & Offline-First Sync | Room SSOT sync flow, kotlinx.serialization DTOs, OkHttp interceptors/timeouts, typed `NetResult`, Outbox, Idempotency-Key, Authenticator |
| 5 | Lifecycle, Process Death, SavedState & Navigation | State-preservation matrix, type-safe Navigation 2.8+ routes, `SavedStateHandle`, `collectAsStateWithLifecycle`, `am kill` test, `ActivityResultContracts` |
| 6 | Foreground Services (API 34–36), Notifications & Doze | Typed FGS + permissions, 6-hour quota + `onTimeout()`, `ServiceCompat.startForeground`, NotificationChannels, expedited WorkManager |
| 7 | Scoped Storage, MediaStore, SAF & DataStore | Storage zones, SAF persistable URIs, MediaStore, `FileProvider`, `AtomicFile`, DataStore + Tink AEAD |
| 8 | Performance, Memory, StrictMode & Baseline Profiles | 16.6 ms frame budget, StrictMode, LeakCanary, Baseline Profiles, `dumpsys gfxinfo`/`meminfo`, 4 GB RAM tuning, Coil downsample |
| 9 | Kotlin Testing, Turbine, Migrations & Compose UI QA | `MainDispatcherRule`, Fakes, Turbine, `MigrationTestHelper`, MockWebServer, Robolectric Compose UI, CI gates |
| 10 | Visual Gallery, Decoder & Master Index (capstone) | 4 architectural blueprints, 15-row symptom decoder, 3 copy-ready prompt-builder templates, Top 10 Golden Rules |

---
## Pack 1 — Kotlin Core, Coroutines & Flow

### 1.1 Null safety, immutability & smart casts

Kotlin bakes nullability into the type system, so `NullPointerException` becomes a
compile-time error instead of a runtime crash. Prefer `val` over `var` everywhere.

| Op | Name | What it does |
|---|---|---|
| `String?` | Nullable Type | Explicitly allows null; must be checked before access |
| `?.` | Safe Call | Runs property/method only if non-null; otherwise returns null |
| `?:` | Elvis Operator | Fallback value (or early return) when left side is null |
| `as?` | Safe Cast | Casts to target type or returns null without throwing |
| `is` | Smart Cast | Checks type and auto-casts inside the branch, for immutable values |
| `!!` | Not-Null Assert | Forces non-null; crashes if null. Avoid outside tests |

`val name = user?.name ?: "Guest"` · `val act = ctx as? Activity` ·
`user?.profile?.avatar`. Caveat: the `!!` row pairs the operator with
`requireNotNull(id) { "Missing" }` — that is the *recommended alternative*, not an
example of `!!` itself; don't misread the pairing.

→ **Glenn — all four repos:** baseline idiom. `as? Activity` casts, `?: "Guest"`
fallbacks, `is UiState.Ready` smart casts in every ViewModel/UI layer. Most immediate:
LexiForge Voice Orb state rendering, Pathfinder spoke GM-response parsing.

### 1.2 Modeling app state: data, sealed & value classes

- **`data class` — Immutable Models:** auto-generates `hashCode`, `toString`,
  destructuring, `copy()` for safe state updates without mutating fields.
- **`sealed interface` — Exhaustive States:** fixes all subtypes at compile time. A
  `when` over a sealed hierarchy forces handling of every screen state.
- **`@JvmInline value class` — Zero-Cost IDs:** wraps a primitive (`Long`/`String`)
  for type safety (e.g. `TrackId` vs `UserId`) without heap-allocation overhead.
- **`object` & `data object` — Singletons:** use for states, clean logging, zero-allocation
  singleton markers.

```kotlin
@JvmInline value class TrackId(val raw: String)

sealed interface PlayerState {
    data object Idle : PlayerState
    data class Playing(val id: TrackId, val bpm: Int) : PlayerState
    data class Error(val message: String) : PlayerState
}

fun render(state: PlayerState): String = when (state) {
    PlayerState.Idle -> "Stopped"
    is PlayerState.Playing -> "Playing ${state.id.raw} at ${state.bpm} BPM"
    is PlayerState.Error -> "Error: ${state.message}"
}
```

→ **Glenn — LexiForge strongest:** sealed `UiState` for Voice Orb / lexicon load /
persona states; `@JvmInline value class` for `WordId`/`LexemeId`/`RootId` instead of
raw `String`/`Long` in the Room/SQLite lexicon; `data object Loading` for orb/loading
states. Pathfinder spoke: sealed GM-stream states (`Thinking` / `Streaming` / `Error`).
IndiOSINT: sealed search/vault states.

### 1.3 Scope functions: which one do I pick?

Pick by (a) how you refer to the object (`it` vs `this`) and (b) what the block returns
(the object itself vs the lambda result). Memory trick, verbatim:
**"Apply Configures, Also Logs, Let Transforms."**

| Function | Ref | Returns | Best everyday Android use |
|---|---|---|---|
| `let` | `it` | Lambda result | Null-safe transform: `token?.let { fetchProfile(it) }` |
| `apply` | `this` | Context object | Configure right after creation: `Intent().apply { putExtra("id", 7) }` |
| `also` | `it` | Context object | Side effects without breaking a chain: `save(item).also { log("Saved $it") }` |
| `run` | `this` | Lambda result | Configure an object and immediately compute a final value |
| `with` | `this` | Lambda result | Group calls on a non-null object: `with(canvas) { drawRect(...); drawText(...) }` |

→ **Glenn — Vision-Engine strongest:** `with(canvas) { drawRect; drawText }` is
directly the viewer/drawing code; `apply` for `Intent`/builder config in the
DocumentsContract renamer; `let` for null-safe metadata/token handling in all four.

### 1.4 Coroutines & structured concurrency

Every coroutine runs inside a `CoroutineScope` (like `viewModelScope`), so cancelling
the screen cancels all child work. Dispatcher split:

| Dispatcher | Use for |
|---|---|
| `Dispatchers.Main` | UI thread: collect `StateFlow`, render 60–120 fps UI, never block here |
| `Dispatchers.IO` | Network & disk pool: Room SQLite, OkHttp/Ktor, File I/O, DataStore |
| `Dispatchers.Default` | CPU core pool: JSON parsing, sorting, diffing, audio/LLM prep |

**Golden Rule — Never Swallow `CancellationException`:** inside a `suspend` function,
catching generic `Exception` accidentally traps `CancellationException` and breaks
structured concurrency. Always rethrow (`if (e is CancellationException) throw e`) or
catch only specific exceptions like `IOException`.

→ **Glenn — all four:** `Dispatchers.IO` for Room/SQLite lexicon queries (LexiForge),
Room/FTS5 + SQLCipher vault I/O (IndiOSINT), file/metadata I/O (Vision-Engine),
OkHttp/Ktor Ollama client on port 11450 (Pathfinder spoke). `Dispatchers.Default` for
JSON parsing, sorting/diffing, audio/LLM prep (LexiForge syllable/audio prep, Pathfinder
GM JSON parsing, Vision-Engine thumbnail/metadata computation). The rethrow rule is
critical for Pathfinder Ollama SSE streaming cancellation and LexiForge TTS/orb
cancellation.

### 1.5 Cold Flow vs StateFlow vs SharedFlow vs Channel

Choose the right stream primitive so screen rotations never re-trigger network calls or
drop one-shot snackbars.

| Primitive | Type | Replay / State | When to use |
|---|---|---|---|
| `Flow<T>` | Cold | Re-runs per collector | Room DB queries, paginated streams, file reads, one-off pipelines |
| `StateFlow<T>` | Hot | Always holds 1 latest | Screen `UiState`. Needs an initial value |
| `SharedFlow<T>` | Hot | Configurable replay (0..N) | Multi-listener event bus, e.g. auth logout broadcast |
| `Channel<T>` | Hot | Single-consumer | One-shot UI effects (navigation, toast, queued snackbar) via `receiveAsFlow()` |

Copy-ready pattern — convert a cold Room/Repository `Flow` into a lifecycle-safe hot
`StateFlow`:

```kotlin
val uiState: StateFlow<List<Note>> = repo.observeNotes()
    .map { notes -> notes.sortedByDescending { it.updatedAt } }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )
```

Caveats: the handbook's "StateFlow conflates duplicates" is imprecise — `StateFlow`
only emits when the new value is not `equal` to the old one (distinct-until-changed by
`equals`); "conflates" is `SharedFlow` terminology. And `Channel` is presented as the
only one-shot-effect pattern; modern practice also accepts
`SharedFlow(replay = 0, extraBufferCapacity = 1)` to avoid `Channel`'s single-consumer /
missed-event pitfalls. The `Channel` + `receiveAsFlow()` pattern is still valid.

→ **Glenn — LexiForge strongest:** cold Room `Flow` → `stateIn(WhileSubscribed(5_000))`
for lexicon lists; `StateFlow<UiState>` for orb/persona. IndiOSINT: cold Room/FTS5 `Flow`
for search results; `SharedFlow` for auth/logout or vault events; `Channel` for one-shot
navigation/toast. Pathfinder spoke: `StateFlow` for GM chat state, `Channel` for one-shot
effects. Vision-Engine: cold `Flow` for paginated file/metadata streams.

### 1.6 Collections, extensions & everyday pitfalls

- **List vs Sequence (large data):** `list.filter {}.map {}` creates an intermediate
  list per step. Add `.asSequence()` for chains over 1,000+ items to evaluate lazily.
- **Extension functions:** add helpers to types you don't own
  (e.g. `fun Context.isDarkTheme(): Boolean`) without subclassing.
- `rawIds.mapNotNull { it.toLongOrNull() }` · `tracks.associateBy { it.id }` (O(1) lookup)
  · `songs.groupBy { it.album }` · `val (done, todo) = tasks.partition { it.isDone }`.
- **`launch` vs `async`:** `launch { }` for fire-and-forget; `async { }` + `await()` to
  run two or more independent tasks in parallel.
- **Avoid `GlobalScope` & `runBlocking`:** `GlobalScope` leaks past Activity destruction;
  `runBlocking` freezes Main and triggers ANRs. Reserve `runBlocking` for tests.
- **Backing property:** private `MutableStateFlow _state` exposed as public `StateFlow`.
- **Structured concurrency:** child coroutines live and die with their parent scope.

→ **Glenn — Vision-Engine strongest:** `.asSequence()` for 1,000+ photo lists,
`associateBy { it.id }` for O(1) media-ID lookup, `groupBy`/`partition` for metadata
buckets, `async`+`await()` to parallelise thumbnail + metadata work. IndiOSINT:
`associateBy`/`groupBy` for CadNSDI/tract records. LexiForge: `mapNotNull` for lexicon ID
parsing, `groupBy` for etymology/root grouping.

**Pack 1 gaps (10-pack):** no `collectLatest`, `flowOn`, `catch`, `debounce`,
`flatMapLatest`, `combine`, `distinctUntilChanged`, `CoroutineExceptionHandler`,
`SupervisorJob`, `Mutex`, `withTimeout` — Flow operator coverage is essentially `map` +
`stateIn` only. Do not treat this pack as a complete Flow reference. (Lifecycle
collection — `lifecycleScope`, `repeatOnLifecycle`, `collectAsStateWithLifecycle` — is
now Pack 5.)

---

## Pack 2 — Architecture, Room, Hilt, WorkManager & Lifecycle

### 2.1 Offline-first architecture (Single Source of Truth)

Android's official architecture: the local database (Room) is the **Single Source of
Truth (SSOT)**. UI never reads raw network JSON directly. Repository syncs remote
updates into Room and emits reactive Flows back up. Layers:

| Layer | Contents |
|---|---|
| UI | Compose / Activity, `collectAsStateWithLifecycle()`, `@HiltViewModel`, `StateFlow` + `SavedStateHandle` |
| Data (Repository) | Offline-first repository, maps Entity ↔ Domain, coordinates Room + Network, schedules WorkManager sync, main-safe `suspend` API |
| Local | Room SQLite + DataStore — local tables, FTS5, WAL, user prefs, `Flow<List<Entity>>` |
| Remote | Ktor / Retrofit / Local LLM / Sync; writes responses straight into Room |

→ **Glenn — LexiForge first:** offline etymology app; Room/SQLite lexicon is the SSOT;
Voice Orb / persona read from Room, never from network/LLM JSON directly. Then
IndiOSINT (Room/FTS5 + SQLCipher vaults as SSOT; CadNSDI/MapLibre reads derive from the
local store), then Pathfinder spoke (campaign/character state as local SSOT; the Ollama
GM client on port 11450 is the "remote/local LLM" that writes into Room, never straight
to UI). Least direct for Vision-Engine (filesystem/media is its source of truth more
than Room).

### 2.2 Lifecycle survival: rotation vs process death

| Mechanism | Rotation | Process Death | What belongs here |
|---|---|---|---|
| `remember` | Lost | Lost | Transient UI animations, scroll state, focus flags |
| `ViewModel` | Survives | Lost | Loaded screen data, active coroutines, UI state cache |
| `SavedStateHandle` | Survives | Survives | Tiny navigation IDs, search queries, selected tab (< 50 KB) |
| Room / DataStore | Survives | Survives | All real user data, drafts, settings, offline caches |

Caveat: the "< 50 KB" figure is guidance, not a platform constant — the real limit is
Binder transaction / Bundle size behaviour. Directionally right (keep it tiny),
numerically soft.

→ **Glenn — Pathfinder spoke and LexiForge first:** spoke (campaign ID / selected tab /
search query in `SavedStateHandle`; loaded campaign data in ViewModel; drafts in Room),
LexiForge (active word / orb state — the ViewModel vs `SavedStateHandle` vs Room
distinction matters for the Voice Orb and Sound It Out; never put syllable/lexicon
payloads in `SavedStateHandle`). Vision-Engine viewer (scroll/focus in `remember`,
loaded media in ViewModel).

### 2.3 Room & SQLite: reactive local persistence

- Room verifies SQL at compile time (via KSP) and turns queries into live Kotlin `Flow`
  streams that re-emit whenever a row changes.
- `@Upsert` to insert-or-update in one call.
- Wrap multi-table writes in `@Transaction` so partial failures roll back atomically.
- **Schema migrations:** always ship explicit `Migration(1, 2)` SQL in production.
  Reserve `fallbackToDestructiveMigration()` strictly for early prototypes.

```kotlin
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val updatedAt: Long
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Upsert
    suspend fun upsert(note: NoteEntity)
}
```

→ **Glenn — LexiForge first:** lexicon DB upgrades; the `syllable_text` waterfall /
slim vs full tiers are exactly migration-sensitive. **IndiOSINT second:** Room/FTS5
store; migrations are safety-critical for the vault. Pathfinder spoke third,
Vision-Engine least (metadata pipeline is file-centric; Room is secondary if used at all).

**Room guidance vs the SQL/SQLite handbook:** consistent in spirit, thinner in detail.
This pack says "explicit `Migration(1, 2)`" and never mentions `BEGIN IMMEDIATE`,
`user_version`, `busy_timeout`, the WAL 5-PRAGMA block, `VACUUM INTO` for live backups,
or `STRICT` tables — the SQL handbook's rules still govern. It also never mentions Room
auto-migrations (`@AutoMigration`) as an alternative, and FTS5/WAL appear only as words
in the §2.1 diagram ("Local tables, FTS5, WAL") with no FTS5 external-content table /
sync-trigger guidance and no `bm25` note. **Do not treat this pack as a source for
FTS5/WAL practice** — use the SQL/SQLite notes. SQLCipher/encryption is entirely absent.

### 2.4 Dependency injection with Hilt

- Hilt generates compile-time wiring so ViewModels, Repositories, and Workers receive
  dependencies automatically, without manual singleton factories or Context leaks.
- **Hilt Scope Rule:** never inject an Activity Context into a `@Singleton`. When a
  singleton repository or database needs a Context, inject
  `@ApplicationContext context: Context`. Passing an Activity context into a `@Singleton`
  leaks the entire Activity on every rotation.

| Annotation | Where | What it does |
|---|---|---|
| `@HiltAndroidApp` | Application class | Triggers Hilt code generation, creates the app-level container |
| `@AndroidEntryPoint` | Activity / Service | Enables field/ViewModel injection |
| `@HiltViewModel` | ViewModel class | Pairs with `@Inject constructor(...)` so `hiltViewModel()` works |
| `@Provides` | In a `@Module object` | Tells Hilt how to build third-party classes (Room DB, OkHttp, DataStore) |
| `@Binds` | Abstract `@Module` | Binds an interface (`NoteRepo`) to its impl (`NoteRepoImpl`) with less bytecode |
| `@Module`, `@Singleton`, `@ApplicationContext` | — | Module declaration, app-lifetime scope, leak-free Context qualifier |
| `@AssistedInject`, `@Assisted` | Worker constructor | Assisted injection for `CoroutineWorker` (see §2.5 caveat) |

→ **Glenn — all four Kotlin repos equally:** most concretely LexiForge (Room DB +
persona/orb deps), Pathfinder spoke (`@Provides` OkHttp for the Ollama client on 11450;
`@Binds` for GM/repo interfaces), IndiOSINT (SQLCipher DB + OkHttp live resolver via
`@Provides`), Vision-Engine (renamer/viewer repos).

### 2.5 Background work: WorkManager vs Foreground Service

Modern Android (API 34–36) aggressively freezes background apps; pick the right
background API so the OS does not kill sync, download, or audio recording mid-flight.

| Background API | Survives Reboot / Doze | Best use case |
|---|---|---|
| `viewModelScope` | No (cancels on exit) | Short API calls or DB reads tied to the currently visible screen |
| `WorkManager` | Yes (guaranteed) | Deferrable sync, log uploads, periodic backups, constrained downloads |
| `ForegroundService` | While notification lives | User-visible ongoing work: audio playback, mic capture, GPS tracking |
| `AlarmManager` | Exact clock wakeups | Strict user-facing alarms and calendar reminders (requires exact-alarm permission) |

Caveat: WorkManager "Yes (guaranteed)" overstates it — WorkManager guarantees
*eventual* execution subject to constraints, Doze, and quota, not guaranteed timing or
immediacy.

```kotlin
class SyncWorker @AssistedInject constructor(
    @Assisted ctx: Context,
    @Assisted params: WorkerParameters,
    private val repo: NoteRepo
) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result = try {
        repo.syncPending()
        Result.success()
    } catch (e: IOException) {
        Result.retry() // Exponential backoff handled by WorkManager
    }
}
```

**Caveat — the snippet as printed will not wire up:** it shows `@AssistedInject` /
`@Assisted` but omits `@HiltWorker` on the class and any `HiltWorkerFactory` /
`Configuration.Provider` setup. Treat it as the worker shape, not the complete wiring.
(Pack 10's Template B does name `@HiltWorker`.) Also: no `Result.failure()` path — any
non-`IOException` throws out of `doWork()`; the snippet's error handling is incomplete
as a production pattern. `ExistingWorkPolicy.KEEP` prevents duplicate jobs stacking up
— use it at enqueue (`enqueueUniqueWork(name, ExistingWorkPolicy.KEEP, req)`).

→ **Glenn — Vision-Engine first:** MP0–MP6 metadata+thumbnail pipeline is the textbook
deferrable/constrained WorkManager job. **LexiForge second:** deferred lexicon
sync/download; mic capture for the Voice Orb is the ForegroundService/`microphone` case.
**IndiOSINT third:** deferred CadNSDI sync / log uploads; GPS tracking is the
ForegroundService case. Pathfinder spoke least (mostly foreground GM interaction; sync
is opportunistic).

### 2.6 DataStore, navigation & architecture pitfalls

- **DataStore over SharedPreferences:** Preferences DataStore runs asynchronously,
  exposes a reactive `Flow`, and never blocks the UI thread or throws parse errors.
- **Type-safe navigation routes:** pass only primitive IDs
  (`@Serializable class Detail(val id: Long)`) between screens — never serialize huge
  objects in Bundles.
- **Foreground Service Types (API 34+):** declare exact `android:foregroundServiceType`
  (e.g. `microphone`, `dataSync`, `mediaPlayback`) in the Manifest + matching runtime
  permission.
- **Lifecycle-aware collection:** always collect Flows with `collectAsStateWithLifecycle()`
  (Compose) or `repeatOnLifecycle(STARTED)` so backgrounded UIs stop burning CPU.

→ **Glenn — LexiForge first:** settings via Preferences DataStore, not
SharedPreferences; `microphone` foreground-service type for the Voice Orb;
`collectAsStateWithLifecycle()` for the orb UI — directly echoes the rule against the
`collectAsState` battery drain. **Vision-Engine second:** viewer navigation by primitive
media IDs; `dataSync`/`mediaPlayback` types. Pathfinder spoke third
(`collectAsStateWithLifecycle()` for GM token streams), IndiOSINT fourth (DataStore prefs;
`dataSync` type).

**Pack 2 layout damage:** §2.6's four topics are the worst-scrambled section in the
pack — sentences are interleaved across cells and `repeatOnLifecycle(STARTED)` appears
as an orphaned fragment. All four topics are identifiable; exact cell pairings are
inferred, not verbatim. The §2.1 table and the vocab box are similarly scrambled.

---

## Pack 3 — Gradle, NDK, 16 KB, R8 & ADB

### 3.1 Gradle Kotlin DSL & version catalogs

Centralize every library version in `gradle/libs.versions.toml` so multi-module builds
stay in sync. Keep SDK targets explicit inside `app/build.gradle.kts`.

```toml
// gradle/libs.versions.toml
// --> referenced as implementation(libs.androidx.room.ktx)
[versions]
kotlin = "2.1.0"
room = "2.7.0"

[libraries]
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
```

| Setting | Rule as printed |
|---|---|
| `minSdk` | Oldest Android OS supported. Rule of thumb: API 26–28 covers ~97%+ of devices |
| `targetSdk` | Runtime behavior & Play policy. Match Google Play's current annual target (API policy 35/36) |
| `compileSdk` | APIs available to the compiler. Always ≥ `targetSdk`; safe to bump first without changing behavior |
| `buildTypes` | debug vs release. Controls R8 shrinking, signing config, `debuggable` flags, suffixes |
| `productFlavors` | Editions (e.g. free / pro). Separate app IDs, resources, `BuildConfig` flags per tier |

Caveats: `kotlin = "2.1.0"` and `room = "2.7.0"` are undated example pins — verify
against current releases before copying into a repo. `targetSdk` "API policy 35/36" is
vague (no year/effective date); correct as a rule, not a pinned requirement.
`minSdk` "~97%+ of devices" is an approximate, undated coverage claim — treat as a rough
rule of thumb, not a measured statistic.

→ **Glenn — all four; most immediately LexiForge and IndiOSINT** (multi-module,
Room-heavy). Both centralize Room and other deps; `minSdk 26–28` / `targetSdk 35/36` /
`compileSdk ≥ targetSdk` is the baseline every repo's `build.gradle.kts` should state
explicitly.

### 3.2 AndroidManifest, permissions & scoped storage

- **Runtime permission flow:** declare in the manifest **and** prompt at point-of-use
  with the `RequestPermission()` contract. **Never ask on cold launch.**
- **`android:exported` rule (API 31+):** every Activity, Service, or Receiver with an
  `<intent-filter>` must explicitly set `android:exported="true"` or `"false"`, or
  installation fails.
- **Scoped Storage & Photo Picker:** use the system Photo Picker or
  `ACTION_OPEN_DOCUMENT` (SAF) instead of broad storage permissions.
- Share files via **`FileProvider`** content URIs.
- **Notifications (API 33+):** `POST_NOTIFICATIONS` is a runtime permission. Create a
  `NotificationChannel` before posting any foreground-service or alert notification.

→ **Glenn — Vision-Engine primary, IndiOSINT second:** Vision-Engine's whole MP0–MP6
pipeline and `DocumentsContract` renamer live in SAF/scoped storage; Photo Picker +
`ACTION_OPEN_DOCUMENT` + `FileProvider` is its core file-access shape. IndiOSINT's vault
imports/exports and file sharing hit the same SAF/FileProvider rules. `android:exported`
(API 31+) and `POST_NOTIFICATIONS` (API 33+) apply to all four. Gap: **no
`DocumentsContract`** — the renamer's core API (`DocumentsContract.renameDocument` etc.)
is not mentioned; SAF coverage is only `ACTION_OPEN_DOCUMENT` + Photo Picker +
`FileProvider`.

### 3.3 NDK, JNI & 16 KB page alignment — Android 15+

Apps shipping native C/C++ libraries (**llama.cpp, audio DSP, SQLite extensions** are
the named examples) must align ELF `LOAD` segments to **16 KB boundaries** so they run
on modern 16 KB ARM64 Android devices and pass Google Play checks.

Native bridge shape (Figure 1, reconstructed from a scrambled diagram):

```kotlin
// Kotlin
System.loadLibrary(/* name */)
external fun infer()          // called on Dispatchers.Default
```

```c
// C/C++
Java_pkg_Cls_infer()          // convert jstring / ByteBuffer; release local refs
```

- Linker flag: `-Wl,-z,max-page-size=16384`.
- **NDK r28+ defaults to 16 KB** (otherwise pass the flag explicitly).
- Keep `jniLibs` **uncompressed** in the APK/AAB zip.
- Verify `LOAD` alignment via **`llvm-readelf`** (no full command line is printed).

Caveats: `Java_pkg_Cls_infer()` is a placeholder shape, not a real JNI name — the real
form is `Java_<package>_<Class>_<method>` with underscores encoding; do not copy
literally. "NDK r28+ defaults to 16 KB" is the handbook's flat claim with no per-ABI
qualification (32-bit ABIs are unaffected) and no full verification command. Verify
against the NDK release notes / the actual NDK version rather than relying on "defaults
to" — pass the flag explicitly. Missing: no `CMakeLists.txt` / `externalNativeBuild`
example, no `android:extractNativeLibs` / `useLegacyPackaging` mention, no Play 16 KB
alignment checker.

**The 16 KB rule vs the Godot 4 handbook's 16 KB rule — same mandate, different tooling.**
Both handbooks describe the same platform requirement: from Android 15, ARM64 devices
may use a 16 KB page size, so native ELF `LOAD` segments must be 16 KB-aligned or the
app fails to load / fails Play checks. This pack fixes it in the **native build** — NDK
r28+ (defaults to 16 KB) or the explicit linker flag `-Wl,-z,max-page-size=16384`, keep
`jniLibs` uncompressed, verify with `llvm-readelf`. The Godot handbook fixes it in the
**export pipeline** — Godot 4.4+ export templates (built with the aligned toolchain)
plus `zipalign -P 16` on the APK. The requirement, the 16 KB boundary, and the Play-store
consequence are identical; only the layer that produces the aligned `.so` differs.
Neither method substitutes for the other — a Godot game and a Kotlin app with JNI each
need their own toolchain's version of the same fix.

→ **Glenn — LexiForge primary, IndiOSINT secondary:** LexiForge is the named use case
almost verbatim — native C/C++ libs (llama.cpp-style on-device inference, audio DSP for
the Voice Orb) plus SQLite extensions. IndiOSINT second: SQLCipher vaults ship native
`.so`s that must be 16 KB-aligned. Vision-Engine and Pathfinder spoke are Kotlin-only
as described, so §3.3 applies to them only if/when they add native code.

### 3.4 Release hardening: R8 shrinking, signing & AAB

- **R8 pitfall — always test a minified release build before shipping.** R8 strips
  unused classes and renames fields. Reflection-heavy code (JSON DTOs, JNI callbacks,
  Room) can crash **only in Release** unless annotated with `@Keep` or protected in
  `proguard-rules.pro`.
- Prefer **Kotlinx Serialization (compile-time)** over reflection-based Gson.
- **`.aab` (App Bundle)** — required by Google Play. Play generates slim per-device
  APKs (ABI + screen-density splits).
- **`.apk` (Universal)** — direct sideloading via `adb install`, GitHub Releases, or
  internal QA hardware testing.
- `isMinifyEnabled` — enables R8 code shrinking, obfuscation, and DEX optimization in
  release builds.
- **`mapping.txt`** — upload to Play Console so obfuscated crash stack traces
  de-obfuscate back to Kotlin lines.

→ **Glenn — LexiForge and IndiOSINT primary, all four for release:** both are
reflection-adjacent (Room entities/DAOs, JSON DTOs, JNI callbacks) — exactly the code
the handbook warns crashes only in minified Release without `@Keep` /
`proguard-rules.pro`. The kotlinx-serialization-over-Gson advice and `mapping.txt`
upload apply to every Play-bound release. No `proguard-rules.pro` example content is
printed (only the filename).

### 3.5 ADB, Logcat & dual-device QA commands

When multiple phones are plugged in, **always target a specific device serial with
`adb -s <serial>`** so installs and logs never hit the wrong handset.

```bash
adb devices -l
adb -s <id> install -r app.apk
adb -s <id> logcat -v time *:E        # add -c first to clear
adb reverse tcp:8787 tcp:8787
adb shell pm clear com.pkg
./gradlew testDebugUnitTest
```

(The PDF extraction renders these as `adb devices-l`, `adb-s`, `install-r`,
`logcat-v` — spacing artifacts, not the real commands; the spaced forms above are
correct.)

- `adb reverse tcp:8787 tcp:8787` tunnels a local PC API/Ollama port to
  `127.0.0.1:8787` inside the phone. → **Glenn — Pathfinder spoke:** substitute the
  real port: `adb reverse tcp:11450 tcp:11450` for the Ollama GM hub. The handbook's
  8787 is only a generic example port, never Ollama/11450.
- `adb shell pm clear com.pkg` wipes app DB, DataStore, and cache for a clean
  cold-start test.
- `./gradlew testDebugUnitTest` — fast local JVM unit tests (JUnit/Turbine) without a phone.

→ **Glenn — all four; most operationally LexiForge and Pathfinder spoke:** LexiForge —
the Moto G / BLU dual-device checks (`adb -s <id>`, `install -r`, `logcat *:E`,
`pm clear` cold-start retests) are its device-verification workflow. Pathfinder spoke —
`adb reverse` is the Ollama-client workflow. Vision-Engine — dual-device QA for the
renamer/viewer on real hardware.

### 3.6 Testing pyramid & physical-hardware QA gates

- **Fast JVM unit tests (`src/test`):** ViewModels, Flow pipelines, Repositories in
  milliseconds using `runTest`, `StandardTestDispatcher`, and Turbine.
- **Room & Migration Tests:** `Room.inMemoryDatabaseBuilder` and `MigrationTestHelper`,
  verifying SQL queries and schema upgrades automatically in CI. (Check current Room
  docs — `MigrationTestHelper`'s status has shifted across Room versions; confirm the
  signature in the Room version actually pinned in each repo.)
- **Baseline Profiles (startup speed):** generate a `baseline-prof.txt` via
  Macrobenchmark so ART pre-compiles hot startup paths. The handbook's "cuts cold-start
  jank by 20–40%" is a generic, unsourced range — plausible as guidance, not a verified
  figure for any of Glenn's apps.
- **4-point hardware smoke gate** — before tagging a release on a real phone, verify:
  **(1) Cold Start, (2) Screen Rotation, (3) Airplane/Offline Mode, (4) Background
  Return.**

→ **Glenn — all four; most directly LexiForge and IndiOSINT:**
`Room.inMemoryDatabaseBuilder` + `MigrationTestHelper` maps directly onto LexiForge's
lexicon DB and IndiOSINT's Room/FTS5 + SQLCipher migrations. Baseline Profiles /
`baseline-prof.txt` matter most for LexiForge cold start. The 4-point smoke gate is the
release checklist for every repo; the airplane/offline leg is especially pointed for
LexiForge (offline-first) and Pathfinder spoke (offline fallback).

---


## Pack 4 — Networking, OkHttp, Retrofit & Offline-First Sync

### 4.1 Offline-first SSOT sync flow

Never bind UI directly to raw network calls. The UI observes Room `Flow` exclusively;
background sync fetches DTOs via Retrofit/OkHttp, validates them, and upserts into Room
so the app works instantaneously offline. Flow: Compose UI (`collectAsState()`, zero
direct HTTP) → Room SSOT (`Flow<List<Entity>>`, Outbox sync queue) → Repository
(DTO → Entity map) → OkHttp/API (Retrofit + TLS 1.3, Kotlinx JSON).

→ **Glenn — Pathfinder spoke first, IndiOSINT second:** the spoke's Ollama client is
exactly this shape — UI observes Room/chronicle `Flow`, the OkHttp client writes GM
responses into Room, never straight to UI. IndiOSINT: OkHttp live resolver + CadNSDI
sync into the Room/FTS5 store. LexiForge third (lexicon download/sync path). The
handbook names Retrofit + TLS 1.3; none of Glenn's repos is Retrofit-based as far as the
notes record — treat Retrofit as illustrative, OkHttp as the operative client.

### 4.2 kotlinx.serialization DTO + safe OkHttp setup

```kotlin
@Serializable
data class NoteDto(
    @SerialName("note_id") val id: String,
    val title: String,
    @SerialName("updated_at") val updatedAtMs: Long = 0L // safe default for missing fields
)

val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
val okHttp = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS)
    .addInterceptor { chain -> // attach auth header cleanly in one place
        chain.proceed(chain.request().newBuilder()
            .header("Accept", "application/json").build())
    }.build()
```

- **Separate DTOs from Room entities.** Keep `@Serializable NoteDto` strictly in the
  network layer and map it to `@Entity NoteEntity`. Backend API renames then never force
  destructive Room migrations.
- **Never swallow `CancellationException`.** In suspend network helpers, catching generic
  `Exception` breaks structured concurrency if it traps `CancellationException`. Always
  rethrow it before mapping IO/HTTP errors (see §4.4).

→ **Glenn — Pathfinder spoke first:** the DTO/Entity split is the Ollama-response
mapping rule; `ignoreUnknownKeys = true` + `coerceInputValues = true` is the defense
against the hub adding fields. LexiForge second (lexicon download DTOs). IndiOSINT
third (CadNSDI/GLO DTOs).

### 4.3 Networking patterns & common failure fixes

| Pattern | Best-practice implementation |
|---|---|
| `ignoreUnknownKeys = true` | Prevents older app installs from crashing when the backend adds new JSON fields |
| OkHttp Authenticator | Refreshes expired 401 Bearer tokens atomically with a lock so parallel calls don't stampede |
| Outbox Pattern | Write user edits to Room with `syncState = PENDING`; drain via WorkManager when online |
| Idempotency-Key | Send a client-generated UUID header on POST/PUT retries so flaky cellular never duplicates rows |
| `ConnectivityManager` | Observe `NET_CAPABILITY_VALIDATED` via `callbackFlow` instead of deprecated `NetworkInfo` |

→ **Glenn — Pathfinder spoke first:** Outbox + Idempotency-Key is the chronicle-sync
shape (flaky LAN/hub retries must not duplicate chronicle rows); Authenticator is the
401-refresh pattern for any bearer-token API. IndiOSINT second (CadNSDI sync queue).
LexiForge third (lexicon sync). Note: no SSE / token-streaming guidance — the spoke's
Ollama SSE stream is still not covered by any handbook.

### 4.4 Cancellation-safe network call wrapper

```kotlin
sealed interface NetResult<out T> {
    data class Ok<T>(val data: T) : NetResult<T>
    data class HttpError(val code: Int, val msg: String?) : NetResult<Nothing>
    data class Offline(val cause: Throwable) : NetResult<Nothing>
}

suspend inline fun <T> safeApiCall(block: () -> T): NetResult<T> = try {
    NetResult.Ok(block())
} catch (ce: CancellationException) {
    throw ce // CRITICAL: preserve coroutine cancellation!
} catch (e: HttpException) {
    NetResult.HttpError(e.code(), e.message())
} catch (e: IOException) {
    NetResult.Offline(e)
}
```

**Offline rule:** never block UI on network, always set explicit timeouts. OkHttp
defaults to 10 s timeouts — fine for REST but **too short for local LLM/Whisper
uploads** (use per-call or dedicated `OkHttpClient.newBuilder()` clients that share the
same connection pool). Always keep `ignoreUnknownKeys = true` in production JSON parsers.

→ **Glenn — Pathfinder spoke first, LexiForge second:** `safeApiCall` is the copy-ready
wrapper for the Ollama client (10 s default is too short for GM/LLM calls — use a
dedicated client with longer timeouts sharing the same connection pool) and for
LexiForge's lexicon download / Whisper uploads. `NetResult` (Ok / HttpError / Offline)
is the typed error shape for every repository network call. Connection-pool sharing via
`newBuilder()` from one singleton `OkHttpClient` — one client per app, not per call.

**Pack 4 gaps:** no Retrofit builder code despite "Retrofit" in the title (OkHttp is
what's shown); no SSE / streaming-response guidance; no certificate pinning here (that's
Pack 2 of the Android Security notes — OkHttp MODERN_TLS + dual SPKI pins); no
`HttpException` import context (it's `retrofit2.HttpException` — the wrapper assumes
Retrofit even though the setup shown is pure OkHttp).

---

## Pack 5 — Lifecycle, Process Death, SavedState & Navigation

### 5.1 What survives what? (state preservation matrix)

`ViewModel` survives screen rotation but NOT OS process death when Android reclaims RAM
in the background. Pair `SavedStateHandle` (small IDs/drafts) with Room/DataStore
(durable data) so cold restores feel seamless.

| Mechanism | Recomposition | Rotation / Theme | Process Death | App Reboot |
|---|---|---|---|---|
| `remember { }` | Lost on recomposition | Lost | Lost | Lost |
| `ViewModel` | Survives | Survives | Lost | Lost |
| `SavedStateHandle` | Survives | Survives | Survives | Lost |
| Room / DataStore | Survives | Survives | Survives | Survives |

Never store large bitmaps or lists in `SavedStateHandle` (1 MB Binder transaction
limit); store IDs and re-query Room. This quantifies the 4-pack's "< 50 KB" guidance:
Android shares a **1 MB Binder transaction buffer across the whole app**; passing full
JSON payloads or Bitmaps in Navigation routes or `SavedStateHandle` triggers
`TransactionTooLargeException`. Pass only primary keys (`Long` / `String`) and load full
objects from Room.

→ **Glenn — LexiForge first, Pathfinder spoke second:** LexiForge active word / orb
state (IDs in `SavedStateHandle`, payloads in Room — never syllable/lexicon payloads in
the handle); spoke campaign/session IDs for long GM sessions. Vision-Engine third
(selected media IDs), IndiOSINT fourth.

### 5.2 Type-safe Compose Navigation 2.8+ & SavedStateHandle

```kotlin
// 1. Type-safe Navigation 2.8+ routes (zero fragile string interpolation!)
@Serializable data object HomeRoute
@Serializable data class EntryDetailRoute(val entryId: Long)

NavHost(navController, startDestination = HomeRoute) {
    composable<HomeRoute> { HomeScreen(onOpen = {
        navController.navigate(EntryDetailRoute(it)) }) }
    composable<EntryDetailRoute> { EntryDetailScreen() }
}

// 2. ViewModel extracts route args & survives OS process death automatically
@HiltViewModel
class EntryDetailViewModel @Inject constructor(savedState: SavedStateHandle) :
    ViewModel() {
    private val route = savedState.toRoute<EntryDetailRoute>()
    val draft = savedState.getStateFlow("draft_text", "")
}
```

**Always use `collectAsStateWithLifecycle()`.** Plain `collectAsState()` keeps upstream
GPS/audio/DB flows running even when the app is backgrounded.
`collectAsStateWithLifecycle()` pauses collection cleanly at `ON_STOP`.

**Test process death in 2 seconds via ADB.** Background the app (Home button), run
`adb shell am kill com.your.app`, then reopen from Recents. If any screen crashes with
a null ID, move that ID into `SavedStateHandle`.

→ **Glenn — all four:** `am kill` is the 2-second process-death test for every repo —
LexiForge (orb/active word), Pathfinder spoke (campaign/session), Vision-Engine
(viewer), IndiOSINT (vault/search). `savedState.getStateFlow("draft_text", "")` is the
draft pattern for any text field that must survive process death. `toRoute<T>()` replaces
manual `Bundle`/`arguments` parsing everywhere.

### 5.3 Lifecycle & navigation APIs cheat table

| API / Pattern | When & how to use it safely |
|---|---|
| `collectAsStateWithLifecycle()` | Default way to observe `StateFlow` in Compose; stops upstream work in background |
| `SharingStarted.WhileSubscribed(5000)` | Keeps upstream `stateIn` alive for 5 s across rotation, then cancels when backgrounded |
| `rememberLauncherForActivityResult` | Modern replacement for deprecated `startActivityForResult` (permissions, SAF picker) |
| `repeatOnLifecycle(STARTED)` | Required when collecting Flows from an Activity/Fragment instead of `launchWhenStarted` |
| Predictive Back (`BackHandler`) | Handle custom back gestures cleanly for Android 14–16 predictive back animations |

### 5.4 One-time events & runtime permission launcher

```kotlin
// 1. Modern runtime permission request in Compose (zero legacy requestCode!)
val micLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
) { granted -> vm.onMicPermissionResult(granted) }

// 2. Single-shot UI events (Snackbar/Toast) via buffered Channel, NOT SharedFlow(0)
private val _events = Channel<UiEvent>(Channel.BUFFERED)
val events = _events.receiveAsFlow()
// Collect in Compose inside LaunchedEffect(lifecycleOwner) with repeatOnLifecycle(STARTED)
```

**Binder Limit Rule: keep SavedState & nav args tiny (< 50 KB).** Android shares a
1 MB Binder transaction buffer across the whole app. Passing full JSON payloads or
Bitmaps in Navigation routes or `SavedStateHandle` triggers
`TransactionTooLargeException`. Pass only primary keys (`Long` / `String`) and load full
objects from Room.

→ **Glenn — LexiForge first:** the mic-permission launcher is the Voice Orb's
`RECORD_AUDIO` request shape; `Channel(BUFFERED)` one-shot events is the orb/snackbar
pattern (the handbook explicitly says NOT `SharedFlow(0)` — aligns with the 4-pack
notes' Channel caveat). `rememberLauncherForActivityResult` also replaces the legacy
permission/SAF request paths in Vision-Engine and IndiOSINT.

**Pack 5 gaps:** no `lifecycleScope` / `repeatOnLifecycle` in a Fragment example (table
row only); no `SavedStateHandle` + `StateFlow` restoration test beyond the `am kill`
manual check; no navigation-argument size enforcement (the < 50 KB rule is guidance,
not a compile-time check).

---

## Pack 6 — Foreground Services (API 34–36), Notifications & Doze

### 6.1 Picking the right background execution tool

Android 14–16 aggressively blocks untyped background services. Choose WorkManager for
deferrable sync/uploads, typed Foreground Services only for user-visible active tasks
(mic recording, GPS tracking, media), and AlarmManager strictly for exact clock alarms.

| Tool | Scope | Best use |
|---|---|---|
| `viewModelScope` | UI-scoped | Cancels on leave |
| WorkManager | Deferrable / sync | Survives reboot |
| Typed FGS | User-visible live | Mic / GPS / audio |
| `AlarmManager` | Exact clock | Alarms / timers |

Starting a Foreground Service from the background throws
`ForegroundServiceStartNotAllowedException` on Android 12+.

→ **Glenn — LexiForge first, Vision-Engine second, IndiOSINT third:** LexiForge Voice
Orb mic capture is the `microphone` FGS case; Vision-Engine media playback / export is
the `mediaPlayback` / `dataSync` case; IndiOSINT GPS tracking is the `location` case.
This pack supersedes the 4-pack's Pack 2 §2.5 FGS table (which only said "while
notification lives").

### 6.2 Android 14–16 typed Foreground Service (manifest + Kotlin)

```xml
<!-- AndroidManifest.xml: declare BOTH general + specific FGS permission & type -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE" />
<service android:name=".voice.VoiceCaptureService" android:exported="false"
         android:foregroundServiceType="microphone" />
```

```kotlin
// Kotlin: call ServiceCompat.startForeground() within 5 seconds of start!
ServiceCompat.startForeground(
    this, NOTIF_ID, buildNotification(),
    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE // must match manifest + runtime perm!
)
```

**Android 15/16 FGS timeout rules.** `dataSync` and `mediaProcessing` foreground
services have a strict **6-hour OS quota per 24 h** on Android 15+. Always override
`onTimeout(startId, fgsType)` and call `stopSelf()` cleanly or the OS crashes the
process. **Android 13+ `POST_NOTIFICATIONS`.** Create `NotificationChannel`s at app
startup (idempotent), and request `Manifest.permission.POST_NOTIFICATIONS` at runtime
on API 33+ before showing alerts — FGS still runs if denied, just hidden in task
manager.

**API 34+ crash guard: check runtime permissions before `startForegroundService()`.**
On Android 14+, calling `startForeground(..., FOREGROUND_SERVICE_TYPE_MICROPHONE)`
without `RECORD_AUDIO` already granted throws an instant `SecurityException`. Always
gate FGS launch on verified runtime permissions and handle `onTimeout()` gracefully.

→ **Glenn — LexiForge first:** the Voice Orb's mic service is this exact shape —
manifest `microphone` type + `FOREGROUND_SERVICE_MICROPHONE` permission +
`RECORD_AUDIO` granted before launch + `ServiceCompat.startForeground` within 5 s.
The 6-hour quota is the reason long lexicon `dataSync` work belongs in WorkManager,
not an FGS. IndiOSINT second (GPS `location` FGS + `dataSync` sync), Vision-Engine
third (`mediaPlayback` / `dataSync` export).

### 6.3 Foreground service types & required permissions

| `foregroundServiceType` | Manifest permission | Runtime requirement (API 34–36) |
|---|---|---|
| `microphone` | `FOREGROUND_SERVICE_MICROPHONE` | `RECORD_AUDIO` granted before starting FGS |
| `location` | `FOREGROUND_SERVICE_LOCATION` | `ACCESS_FINE` or `COARSE_LOCATION` granted |
| `mediaPlayback` | `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Active `MediaSession` / audio playback |
| `dataSync` | `FOREGROUND_SERVICE_DATA_SYNC` | 6-hour timeout; prefer WorkManager instead |
| `shortService` | `FOREGROUND_SERVICE` only | Hard 3-minute limit; zero extra permissions |

### 6.4 Notification channel & WorkManager expedited sync

```kotlin
// 1. Idempotent NotificationChannel setup (safe to call in Application.onCreate)
val ch = NotificationChannel("sync", "Sync Status",
    NotificationManager.IMPORTANCE_LOW)
getSystemService(NotificationManager::class.java).createNotificationChannel(ch)

// 2. Expedited WorkManager job (runs immediately while respecting Doze & battery)
val req = OneTimeWorkRequestBuilder<SyncWorker>()
    .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
    .setConstraints(Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED).build())
    .build()
WorkManager.getInstance(ctx).enqueueUniqueWork("sync", ExistingWorkPolicy.KEEP, req)
```

**Vocab:** `foregroundServiceType` (mandatory Android 14+ manifest & runtime FGS
classification); `onTimeout()` (Android 15+ callback warning the FGS to call
`stopSelf()` immediately); Doze Mode (deep OS sleep deferring network/alarms until
maintenance windows); Expedited Work (high-priority WorkManager job exempt from short
Doze delays); `NotificationChannel` (user-controllable alert category, required since
API 26); `ExistingWorkPolicy.KEEP` (prevents duplicate queued jobs on repeated taps).

→ **Glenn — all four:** idempotent channel setup in `Application.onCreate` is the
shape for every repo's notifications; expedited WorkManager is the "sync now, respect
Doze" pattern for LexiForge lexicon sync, IndiOSINT CadNSDI sync, Vision-Engine
MP0–MP6 pipeline, Pathfinder chronicle sync.

**Pack 6 gaps:** no `FOREGROUND_SERVICE_DATA_SYNC` vs `mediaProcessing` type
distinction in the table (both share the 6-hour quota — the text names both, the table
only lists `dataSync`); no `startForegroundService()` vs `startService()` call-site
distinction; no Doze exemption / battery-optimization opt-in guidance.

---

## Pack 7 — Scoped Storage, MediaStore, SAF & DataStore

### 7.1 Android storage zones (where does every file belong?)

Android 10+ enforces Scoped Storage: raw `/sdcard/` paths fail. Use `filesDir` for
private app data (zero permissions), MediaStore for shared photos/audio, and SAF
(`OpenDocument`) for arbitrary user folders/files.

| Zone | Use | Notes |
|---|---|---|
| App-private (`filesDir` / `cacheDir`) | Private app data | Zero permissions |
| Settings / keys (DataStore + Tink) | Prefs, tokens | Async coroutine IO |
| Shared media (MediaStore / Picker) | Audio / photos / video | `content://` URIs |
| User docs (SAF `OpenDocument`) | Arbitrary files | Persistable URI grant |

Use `content://` URIs with `ContentResolver.openInputStream(uri)` instead of trying to
convert URIs back to `File` paths.

→ **Glenn — Vision-Engine first, IndiOSINT second:** the renamer/viewer lives in SAF +
MediaStore; vault imports/exports live in SAF + `FileProvider`. LexiForge third
(GGUF/MBTiles in `getExternalFilesDir`, settings in DataStore). Pathfinder spoke fourth
(campaign exports).

### 7.2 SAF file picker + persistent URI grant & DataStore

```kotlin
// 1. Storage Access Framework (SAF): pick & persist read/write permission across reboots
val picker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it, Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            vm.importUri(it)
        }
    }

// 2. Preferences DataStore (replaces SharedPreferences — never blocks Main thread!)
val Context.settingsStore by preferencesDataStore(name = "user_settings")
val DARK_MODE = booleanPreferencesKey("dark_mode")
val isDarkFlow: Flow<Boolean> = ctx.settingsStore.data.map { it[DARK_MODE] ?: true }
```

**Photo Picker needs ZERO permissions.** Use
`ActivityResultContracts.PickVisualMedia` on Android 11+ to let users pick
photos/videos with zero `READ_MEDIA_IMAGES` permission prompts — Google Play rejects
broad media permissions unless core to the app. **Atomic file writes prevent
corruption.** Writing JSON, SQLite exports, or models directly to the target file
corrupts it if the phone dies mid-write. Use `AtomicFile(target)` or write to
`target.tmp` + `renameTo(target)`.

→ **Glenn — Vision-Engine first:** `takePersistableUriPermission` is the renamer's
grant shape (survives reboots); `AtomicFile` / tmp+rename is the safe-write shape for
metadata exports. IndiOSINT second (vault import URIs + export integrity). LexiForge
third (lexicon downloads via tmp+rename, settings via DataStore).

### 7.3 Storage API selection cheat table

| Storage task | Modern Android API | Key gotcha |
|---|---|---|
| Large GGUF / MBTiles | `context.getExternalFilesDir(null)` | Deleted on uninstall; zero permissions needed |
| Export shareable PDF | `FileProvider.getUriForFile(...)` | Add `FLAG_GRANT_READ_URI_PERMISSION` to share Intent |
| Query device MP3s | `MediaStore.Audio.Media` | Request `READ_MEDIA_AUDIO` (API 33+); use `ContentUris` |
| Edit another app's media | `MediaStore.createWriteRequest()` | Shows one-tap OS consent dialog (API 30+) |
| Encrypted tokens | DataStore + Google Tink AEAD | Replaces deprecated `EncryptedSharedPreferences` |

### 7.4 Safe FileProvider sharing (zero FileUriExposedException)

```kotlin
// 1. Share a private PDF/audio export safely via FileProvider
val uri = FileProvider.getUriForFile(context,
    "${context.packageName}.fileprovider", pdfFile)
val shareIntent = Intent(Intent.ACTION_SEND).apply {
    type = "application/pdf"
    putExtra(Intent.EXTRA_STREAM, uri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // temporary scoped read grant!
}
context.startActivity(Intent.createChooser(shareIntent, "Share Export"))

// 2. Always close streams with .use { } on Dispatchers.IO
val bytes = withContext(Dispatchers.IO) {
    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
}
```

**Storage rule: never call `File(uri.path)` on a `content://` URI!** `content://`
URIs from SAF or MediaStore do not map to filesystem paths. Always stream via
`contentResolver.openInputStream(uri)` or `openFileDescriptor(uri, "r")` on
`Dispatchers.IO`, and copy to `cacheDir` only if a native C++/FFmpeg library requires a
POSIX path.

→ **Glenn — Vision-Engine first, IndiOSINT second:** the `cacheDir` copy rule is the
bridge for any native/FFmpeg step that needs a real path; `FileProvider` + grant flag
is the export/share shape for both. **Gap stands: no `DocumentsContract`** — the
renamer's core API (`DocumentsContract.renameDocument` etc.) is still not mentioned
anywhere in this set, same as the 4-pack. SAF coverage here is `OpenDocument` + Photo
Picker + `FileProvider` only.

**Pack 7 gaps:** no `DocumentsContract` (renamer); no `MediaStore` insert/write example
beyond `createWriteRequest`; no `getExternalFilesDir` vs `getExternalMediaDirs`
distinction; `EncryptedSharedPreferences` deprecation is asserted, not dated (matches
the Android Security notes' verification: security-crypto 1.1.0-alpha07, April 2025 —
DataStore + Tink + Keystore is Google's recommended stack).

---

## Pack 8 — Performance, Memory, StrictMode & Baseline Profiles

### 8.1 The 16.6 ms frame budget & zero-jank loop

At 60 Hz you have 16.6 ms (8.3 ms at 120 Hz) to compose, lay out, and draw every frame.
Any SQLite read, JSON parse, or Bitmap decode on `Dispatchers.Main` blows the budget
and triggers visible jank or ANRs. Loop: (1) StrictMode `detectDiskReads()` — debug
Main guard; (2) LeakCanary `debugImplementation` — catches retained UI; (3) Baseline
Profile — ART AOT pre-compile, 30%+ faster launch; (4) Release perf — R8 + Perfetto,
zero jank / ANR. **Always benchmark release builds with R8 enabled — debug builds
disable ART optimizations and run 3–5x slower.**

→ **Glenn — LexiForge first, Pathfinder spoke second:** the 16.6 ms budget is the
Voice Orb / Mind Map frame rule (never decode, parse, or query on Main); "never profile
a debuggable APK" is the standing rule for every perf claim in every repo. The 30%+
launch figure is the handbook's claim, not a measured figure for Glenn's apps.

### 8.2 Debug StrictMode & memory-trimming guard

```kotlin
// 1. Application.onCreate(): catch accidental Main-thread disk/network & leaks in debug
if (BuildConfig.DEBUG) {
    StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder()
        .detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build())
    StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder()
        .detectLeakedClosableObjects().detectActivityLeaks().penaltyLog().build())
}

// 2. Respect low-RAM / thermal pressure (critical for on-device GGUF / Filament apps!)
override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (level >= TRIM_MEMORY_UI_HIDDEN) imageCache.evictAll()
}
```

**Top 3 Android memory leaks:** (1) passing Activity Context instead of
`applicationContext` into a singleton/ViewModel; (2) unclosed `Cursor` / `InputStream`
(always use `.use { }`); (3) uncancelled coroutines/listeners outside
`viewModelScope`. **Baseline Profiles & R8 Full Mode:** Jetpack BaselineProfile
pre-compiles critical Compose startup & scroll paths to native AOT machine code on
install — eliminating first-run JIT jank on budget Snapdragon/MediaTek chips.

→ **Glenn — LexiForge first:** StrictMode in debug is the guard against the lexicon
DB reads that must never happen on Main; `onTrimMemory` eviction is the image/lexicon
cache rule; leak (1) is the same `@ApplicationContext` rule from Pack 2. Vision-Engine
second (thumbnail cache eviction), Pathfinder spoke third (GM token-stream listeners),
IndiOSINT fourth.

### 8.3 Performance diagnostics & ADB profiling commands

| Bottleneck | Tool / ADB command | What to look for |
|---|---|---|
| Slow cold start | `adb shell am start -W com.app/.MainActivity` | TotalTime < 500 ms; defer SDK init off `Application.onCreate` |
| Dropped frames | `adb shell dumpsys gfxinfo com.app framestats` | Keep janky frames < 5% and 95th percentile < 16 ms |
| RAM / native OOM | `adb shell dumpsys meminfo com.app` | Watch Native Heap (GGUF/Filament) & Graphics totals |
| Thermal throttle | `PowerManager.addThermalStatusListener` | Scale down LLM threads or GPU FPS at `THERMAL_STATUS_MODERATE` |
| Compose recomposition | Layout Inspector / `@Immutable` | Mark state classes `@Immutable`; use `key = { it.id }` in `LazyColumn` |

### 8.4 App startup deferral & Coil downsampled images

```kotlin
// 1. Never decode full 12MP camera photos into RAM — let Coil downsample to View size
AsyncImage(
    model = ImageRequest.Builder(context).data(uri).crossfade(true).build(),
    contentDescription = null, modifier = Modifier.size(96.dp)
)

// 2. Move heavy DB/model warmups off Application.onCreate onto Dispatchers.Default
class MyApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    override fun onCreate() { super.onCreate(); appScope.launch { warmIndex() } }
}
```

**4 GB RAM device rule: cap native heaps & measure release APKs only.** On 4 GB
devices (like Moto G), Android's Low Memory Killer (LMK) terminates background or
bloated processes around **~600–900 MB RSS**. Always release GGUF/Filament native
buffers in `onStop` / `onTrimMemory`, and never profile Compose performance on a
debuggable APK.

→ **Glenn — LexiForge first, Vision-Engine second:** the Coil downsample rule is the
Vision-Engine thumbnail rule (never decode a full 12 MP photo into RAM for a 96 dp
thumb); the LMK ~600–900 MB RSS figure is the LexiForge GGUF budget (release native
buffers in `onStop`/`onTrimMemory`); startup deferral off `onCreate` is the lexicon
warmup shape. `dumpsys gfxinfo` / `meminfo` / `am start -W` are the ADB profiling
commands for the Moto G / BLU dual-device checks.

**Pack 8 gaps:** no Macrobenchmark setup code (only the `baseline-prof.txt` mention
carried from Pack 3); no Perfetto trace walkthrough despite naming it; no
`dumpsys gfxinfo` full-command example (package + `framestats` only); the "30%+ faster
launch" and "20–40% cold-start jank cut" figures are unsourced ranges, not measurements
for Glenn's apps; no JankStats / FrameMetrics API (the Android Graphics notes flag the
same absence).

---

## Pack 9 — Kotlin Testing, Turbine, Migrations & Compose UI QA

### 9.1 Android test source sets (JVM fast vs instrumented device)

Put **85%+ of tests in `src/test/`** (runs on host JVM in seconds without an emulator).
Reserve `src/androidTest/` strictly for real SQLite/Room migrations, Keystore crypto,
and Compose UI / ADB smoke flows.

| Suite | Runs on | What lives here |
|---|---|---|
| `src/test` (JVM) | Host JVM, sub-second CI | `runTest` + Turbine, ViewModels, repos |
| Robolectric | JVM, no emulator | Compose UI via `createComposeRule()` |
| `src/androidTest` | Real Android ART | Room / Keystore, real migrations |
| Physical ADB | Moto G + BLU B160V | Release APK smoke |

Run `./gradlew testDebugUnitTest` on every commit; verify signed release APKs on
physical devices before tagging.

→ **Glenn — all four:** the 85%+ JVM rule is the shape for LexiForge (Turbine
ViewModel tests), IndiOSINT (Room/FTS5 migration tests), Pathfinder spoke (GM-stream
tests), Vision-Engine (renamer/viewer logic). `src/androidTest` is reserved for the
things that genuinely need a device — Room migrations, Keystore, Compose UI smoke.

### 9.2 MainDispatcherRule + ViewModel & Turbine test

```kotlin
// 1. Reusable JUnit Rule replacing Dispatchers.Main on the JVM
class MainDispatcherRule(val disp: TestDispatcher = UnconfinedTestDispatcher()) :
    TestWatcher() {
    override fun starting(d: Description) = Dispatchers.setMain(disp)
    override fun finished(d: Description) = Dispatchers.resetMain()
}

// 2. Deterministic ViewModel StateFlow test with Fake Repo + Turbine
@get:Rule val mainRule = MainDispatcherRule()
@Test fun `search emits Loading then Results`() = runTest {
    val vm = SearchViewModel(FakeLexiRepo(words = listOf("rhyme")))
    vm.state.test {
        assertEquals(UiState.Idle, awaitItem())
        vm.search("rhy")
        assertEquals(UiState.Success(listOf("rhyme")), awaitItem())
        cancelAndIgnoreRemainingEvents()
    }
}
```

**Robolectric runs Compose UI on JVM.** Pair `@RunWith(RobolectricTestRunner::class)`
with `createComposeRule()` to test Compose clicks, text input, and `testTag`
semantics right inside `./gradlew testDebugUnitTest` with zero emulator overhead.
**Always test Room migrations & FTS5.** Never ship a Room schema bump with
`fallbackToDestructiveMigration()` in production — test every `Migration(1, 2)` via
`MigrationTestHelper` so user data survives upgrades intact.

→ **Glenn — LexiForge first:** the Turbine test above is literally a LexiForge search
test (`FakeLexiRepo`, `UiState.Idle` → `Success`); `MainDispatcherRule` is the rule for
every ViewModel test in every repo. Note the handbook defaults the rule to
`UnconfinedTestDispatcher` (runs eagerly) — `StandardTestDispatcher` gives exact
virtual-time control; prefer Standard for time-dependent tests. Pack 9 treats
`MigrationTestHelper` as current practice — this softens the 4-pack's "status has
shifted across Room versions" caution.

### 9.3 Android testing toolkit reference

| Tool | Where & why to use it |
|---|---|
| `kotlinx-coroutines-test` | Provides `runTest`, `StandardTestDispatcher`, instant virtual clock control |
| Cash App Turbine | Clean `awaitItem()` / `awaitError()` assertions for Kotlin `StateFlow` & `SharedFlow` |
| OkHttp MockWebServer | Tests real Retrofit/OkHttp clients, JSON parsing, headers, 401/503 retries locally |
| `MigrationTestHelper` | Creates vN Room DBs from exported JSON schemas and validates `Migration(N, M)` |
| `HiltAndroidRule` | Swaps production modules with `@TestInstallIn` fakes in instrumented tests |

### 9.4 Room migration test & Compose UI semantics test

```kotlin
// 1. Verify Room v1 -> v2 migration preserves existing rows
@Test fun migrate1To2() {
    helper.createDatabase(DB_NAME, 1).apply {
        execSQL("INSERT INTO entries (id, title) VALUES (1, 'First')")
        close()
    }
    val db = helper.runMigrationsAndValidate(DB_NAME, 2, true, MIGRATION_1_2)
    db.query("SELECT title FROM entries WHERE id = 1").use { c ->
        assertTrue(c.moveToFirst()); assertEquals("First", c.getString(0))
    }
}

// 2. Compose UI test using stable testTag + waitUntil
rule.onNodeWithTag("sync_btn").performClick()
rule.waitUntil(3_000) {
    rule.onAllNodesWithTag("synced_icon").fetchSemanticsNodes().isNotEmpty()
}
```

**Gradle CI gate rule: always run `testDebugUnitTest` + `lintVitalRelease`.** Unit
tests verify logic, while `lintVitalRelease` catches missing permissions, broken
API-level calls, and invalid manifest flags that only trigger in release builds. Run
both in CI on every PR.

→ **Glenn — LexiForge first, IndiOSINT second:** the migration test is the lexicon
DB (slim/full tiers) and IndiOSINT vault upgrade test; `testTag` + `waitUntil` is the
Compose UI test shape for orb/persona screens. `lintVitalRelease` in CI on every PR is
the gate the Kotlin audit's K2 calls for (CI never builds a minified release) — Pack 9
+ Pack 3 §3.4 together are the fix shape. MockWebServer is the Pathfinder spoke's
Ollama-client test tool (local 401/503 retries without a live hub).

**Pack 9 gaps:** no `Unconfined` vs `Standard` guidance beyond naming them (see §9.2
note); no flaky-test quarantine/retention policy; no screenshot-test tooling; no
`androidTest` orchestration (sharding, managed devices); `MigrationTestHelper` needs
exported schemas (`exportSchema = true`) — never stated, but required for the helper to
find vN JSON.

---

## Pack 10 — Visual Gallery, "What Do I Call That?" & Master Index

### 10.1 Visual Blueprint Gallery — 4 core Android patterns

Four boxed wireframe diagrams (real boxes with arrows, not ASCII — readable on the
rendered pages). Reorganized vs the 4-pack's gallery (UDF loop / SSOT / process-death
safety net / JNI pipeline):

- **A. Offline-First SSOT Stack (Packs 1, 2, 4):** Compose UI — `StateFlow` — Room
  SSOT — OkHttp/API. Caption: "UI reads Room only; network syncs DTOs into Room
  safely."
- **B. Process Death & Nav Guard (Pack 5):** `@Serializable` Route — `SavedStateHandle`
  — pass IDs only (< 50 KB) — `WhileSubscribed(5000)`. Caption: "Survives rotation and
  OS background kills with zero crashes."
- **C. API 34–36 FGS & Scoped Storage (Packs 6, 7):** `foregroundServiceType` —
  SAF + `FileProvider` — `onTimeout()` + `stopSelf` — DataStore + Tink AEAD. Caption:
  "Android 14–16 compliant background services & `content://` URIs."
- **D. Perf, 16 KB & Verified QA (Packs 3, 8, 9):** StrictMode + BaselineProf — 16 KB
  ELF + R8 Full — `runTest` + Turbine + `MigrationTestHelper` + ADB Smoke. Caption:
  "60fps on 4 GB Moto G hardware with green CI & Play compliance."

→ **Glenn:** A — all four repos (LexiForge lexicon SSOT, Pathfinder chronicle SSOT,
IndiOSINT vault SSOT, Vision-Engine media index). B — LexiForge (orb/active word) and
Pathfinder spoke (long GM sessions) first. C — LexiForge (mic FGS) and Vision-Engine
(SAF) first. D — LexiForge first (cold start, 16 KB native libs, Turbine tests), then
all four.

### 10.2 "What Do I Call That?" — symptom-to-API decoder (15 rows)

Expanded from the 4-pack's 13 rows. Adds the FGS `SecurityException` row and the
`dataSync` 6-hour timeout row; drops the `productFlavors`, `@Keep`, and `adb reverse`
rows (those APIs still appear in Packs 3/5 — only the decoder rows are gone).

| # | When you want to… | Call it this | Pack |
|---|---|---|---|
| 1 | `catch (Exception)` breaks coroutine cancellation | Rethrow `CancellationException` explicitly | 1, 4 |
| 2 | Room upgrade crashes existing users' installs | Write `Migration(1, 2)` + `MigrationTestHelper` | 2, 9 |
| 3 | Play Store rejects native `.so` APK on Android 15+ | Build NDK r28+ with 16 KB ELF alignment | 3 |
| 4 | App crashes when backend adds a new JSON field | Set `Json { ignoreUnknownKeys = true }` | 4 |
| 5 | Flaky network retries create duplicate server records | Send UUID Idempotency-Key + Room Outbox | 4 |
| 6 | Screen crashes after OS kills background process | Store IDs in `SavedStateHandle`; test `am kill` | 5 |
| 7 | `TransactionTooLargeException` navigating screens | Pass primary keys only (< 50 KB), not JSON/Bitmaps | 5 |
| 8 | GPS/DB flows drain battery while app is minimized | Use `collectAsStateWithLifecycle()` + `WhileSubscribed` | 5 |
| 9 | `SecurityException` starting FGS on Android 14+ | Declare `foregroundServiceType` + verify runtime perm | 6 |
| 10 | Android 15+ kills `dataSync` FGS after 6 hours | Override `onTimeout()` + `stopSelf()` / use WorkManager | 6 |
| 11 | `File(uri.path)` fails on SAF/MediaStore file | Stream via `contentResolver.openInputStream(uri)` | 7 |
| 12 | `FileUriExposedException` sharing exported file | Use `FileProvider.getUriForFile` + `FLAG_GRANT_READ` | 7 |
| 13 | Jank / ANR or OOM on 4 GB Moto G device | Enable StrictMode, `onTrimMemory`, Baseline Profiles | 8 |
| 14 | ViewModel `StateFlow` unit test hangs or flakes | `MainDispatcherRule` + `runTest` + Cash App Turbine | 9 |
| 15 | JVM tests green but release APK crashes on phone | Run `lintVitalRelease` + ADB cold-start logcat smoke | 3, 9 |

Row 4's phrasing slightly overstates it: `WhileSubscribed(5_000)` keeps the *upstream*
alive for 5 s after the last subscriber leaves — a stop-timeout, not a rotation
guarantee (same caveat as the 4-pack's old row 4). → **Glenn — row 9 is the LexiForge
Voice Orb mic-service case; row 10 is the lexicon `dataSync` case (use WorkManager);
row 15 is the K2 release gate; row 6's `am kill` test applies to every repo.**

### 10.3 Copy-ready AI prompt-builder templates

Paste these directly into a coding agent so it generates idiomatic, crash-resistant
Kotlin & Android code on the first pass. Rewritten vs the 4-pack's Templates 1–3.

**TEMPLATE A: OFFLINE-FIRST FEATURE VERTICAL SLICE (PACKS 1, 2, 4, 5)**
> "Implement this feature offline-first: Room @Entity + Flow DAO as SSOT, separate
> @Serializable DTO with ignoreUnknownKeys=true, cancellation-safe safeApiCall wrapper,
> Hilt ViewModel storing route IDs in SavedStateHandle with
> SharingStarted.WhileSubscribed(5000), and Compose UI using
> collectAsStateWithLifecycle()."

**TEMPLATE B: ANDROID 14–16 BACKGROUND SERVICE & SCOPED STORAGE (PACKS 6, 7)**
> "Add a microphone/location Foreground Service compliant with API 34–36: declare
> foregroundServiceType and its specific FGS permission in AndroidManifest.xml, verify
> runtime permissions before launch, override onTimeout() to stopSelf(), and export files
> strictly via FileProvider + AtomicFile on Dispatchers.IO."

**TEMPLATE C: PERFORMANCE, MIGRATION & ZERO-FLAKE QA GATE (PACKS 3, 8, 9)**
> "Harden this Android module for 4 GB RAM devices: wire debug StrictMode, add
> onTrimMemory cache eviction, verify Room Migration(N, M) with MigrationTestHelper,
> write deterministic JVM tests using MainDispatcherRule + FakeRepo + Turbine, and verify
> with ./gradlew testDebugUnitTest lintVitalRelease."

### 10.4 Top 10 Golden Rules for shipping rock-solid Android apps

1. **Room as SSOT:** UI observes Room Flow; network only writes into Room.
2. **Never Swallow Cancellation:** Always rethrow `CancellationException` in suspend code.
3. **Survive Process Death:** Put IDs in `SavedStateHandle`; test with `adb shell am kill`.
4. **Lifecycle-Aware Flows:** Always use `collectAsStateWithLifecycle()` in Compose.
5. **Typed FGS Only:** Match `foregroundServiceType` + runtime permission + `onTimeout()`.
6. **Stream `content://` URIs:** Never call `File(uri.path)`; share via `FileProvider`.
7. **Zero Main-Thread I/O:** Enforce debug StrictMode and use `Dispatchers.IO`.
8. **Respect 4 GB RAM:** Evict caches in `onTrimMemory`; profile R8 release builds only.
9. **Test Real Migrations:** Export Room schemas and run `MigrationTestHelper`.
10. **Verify Real Hardware:** Run `lintVitalRelease` + physical ADB smoke before tagging.

(Rules 1–8 are the 4-pack's Top 8, reordered and reworded; rules 9–10 are new.)

### 10.5 Ten-pack Master Index (quick-jump map)

- **Pack 1:** Null safety (`?.`, `?:`, `as?`, smart casts); `data class`, `sealed
  interface`, `value class`; scope functions (`let`, `apply`, `also`, `run`, `with`);
  structured concurrency & Dispatcher diagram; cold `Flow` vs `StateFlow` vs
  `SharedFlow` vs `Channel`; Sequences, collection ops & ANR pitfalls.
- **Pack 2:** Offline-first SSOT 3-layer blueprint; rotation vs process death
  (`SavedStateHandle`); Room `@Entity`, `@Dao`, `@Upsert` & Migrations; Hilt DI
  annotations & Context leak rules; `WorkManager` vs `ForegroundService`; DataStore,
  type-safe nav & lifecycle collection.
- **Pack 3:** `libs.versions.toml`, SDK targets & flavors; runtime permissions, SAF &
  `android:exported`; NDK/JNI bridge & 16 KB ELF page alignment; R8 shrinking, `@Keep`
  rules & `.aab` vs `.apk`; dual-device `adb -s`, Logcat & reverse tunnels; JVM/Turbine
  tests, Baseline Profiles & QA gates.
- **Pack 4:** Room SSOT sync flow; kotlinx.serialization DTOs (`ignoreUnknownKeys`,
  `coerceInputValues`); OkHttp interceptors & timeouts; `NetResult` + `safeApiCall`;
  Outbox & Idempotency-Key; Authenticator; `callbackFlow` connectivity.
- **Pack 5:** State-preservation matrix; type-safe Navigation 2.8+ routes
  (`@Serializable` routes, `toRoute`); `SavedStateHandle` + `getStateFlow` drafts;
  `collectAsStateWithLifecycle` / `repeatOnLifecycle`; `am kill` process-death test;
  `ActivityResultContracts`; `Channel(BUFFERED)` one-shot events; Binder 1 MB limit.
- **Pack 6:** Background-tool chooser; typed FGS manifest + `ServiceCompat`;
  6-hour `dataSync`/`mediaProcessing` quota + `onTimeout()`; `shortService` 3-min
  limit; NotificationChannels; expedited WorkManager; `POST_NOTIFICATIONS`.
- **Pack 7:** Storage zones; SAF `OpenDocument` + `takePersistableUriPermission`;
  Photo Picker (zero permissions); `AtomicFile`; storage cheat table (GGUF/MBTiles,
  PDF export, MP3s, `createWriteRequest`, DataStore + Tink); `FileProvider` sharing.
- **Pack 8:** 16.6 ms frame budget; StrictMode debug setup; `onTrimMemory`; top-3
  leaks; Baseline Profiles + R8 Full Mode; diagnostics table (`am start -W`,
  `dumpsys gfxinfo`/`meminfo`, thermal listener); Coil downsample; startup deferral;
  4 GB LMK rule.
- **Pack 9:** Test source sets (85%+ JVM); `MainDispatcherRule`; Turbine `FakeRepo`
  test; Robolectric + `createComposeRule()`; `MigrationTestHelper`; toolkit table
  (coroutines-test, Turbine, MockWebServer, `HiltAndroidRule`); CI gate
  `testDebugUnitTest` + `lintVitalRelease`.
- **Pack 10:** 4 visual architectural blueprints; 15-row "What Do I Call That?"
  symptom decoder; 3 copy-ready Muse prompt templates; complete 10-pack
  cross-reference index; Top 10 Golden Rules; pairs directly with Jetpack Compose
  10-Pack.

---

## Per-repo application (where each pack lands hardest)

Packs 1–3 (unchanged from the 4-pack):

| Repo | Pack 1 | Pack 2 | Pack 3 |
|---|---|---|---|
| **LexiForge** | Sealed orb/persona `UiState`, `value class` IDs, `Dispatchers` split for lexicon/syllable work, `stateIn(WhileSubscribed(5_000))` | Room SSOT for the lexicon, explicit migrations (slim/full tiers), Hilt `@ApplicationContext` for the DB singleton, DataStore settings, `microphone` foreground service for the Orb | R8/`@Keep` for release (Room, serialization DTOs, JNI), Baseline Profiles for cold start, dual-device ADB for Moto G/BLU checks, 16 KB for native inference/audio libs |
| **IndiOSINT** | `Flow`/`StateFlow` search streams, `associateBy`/`groupBy` over allotment/tract records | Room/FTS5 SSOT, explicit migrations (vault-critical), `WorkManager` + `KEEP` for CadNSDI sync, DataStore prefs | SAF/`FileProvider` for operator imports, `adb reverse` for local hub/API, R8 keep rules |
| **Vision-Engine** | `Dispatchers.IO` vs `Default` split (file I/O vs thumbnail CPU), `.asSequence()` over 1,000+ media, `async`+`await()` parallel thumbnails, scope functions in viewer code | Room SSOT for the media index, `WorkManager` for the MP0–MP6 pipeline, DataStore settings, `SavedStateHandle` for selected IDs | Photo Picker / SAF, dual-device `adb -s` QA, Baseline Profiles for viewer cold start, `pm clear` clean-start tests |
| **Pathfinder spoke** | `StateFlow` UDF for GM chat/encounter UI, `Channel` one-shot effects, `viewModelScope` + `withContext(Dispatchers.IO)` for the Ollama client, `Flow` for streaming GM tokens (generic only — no SSE guidance) | Hilt for Ollama client/repo injection, Room as offline cache/chronicle SSOT, `SavedStateHandle` for campaign/session IDs, `WorkManager` for background chronicle sync | `adb reverse tcp:11450 tcp:11450` (handbook example is 8787 — substitute 11450); Ktor named as a remote-API option |

Packs 4–9 (new in the 10-pack):

| Repo | Pack 4 Networking | Pack 5 Lifecycle | Pack 6 FGS | Pack 7 Storage | Pack 8 Perf | Pack 9 Testing |
|---|---|---|---|---|---|---|
| **LexiForge** | Lexicon download DTOs, `safeApiCall` for downloads/Whisper uploads (longer timeouts than 10 s default) | Orb/active-word state, `am kill` test, mic-permission launcher | **Strongest:** Voice Orb `microphone` FGS, 6-hour quota → WorkManager for `dataSync` | GGUF via `getExternalFilesDir`, DataStore settings, tmp+rename downloads | **Strongest:** cold start, GGUF native heap, LMK ~600–900 MB RSS, StrictMode | **Strongest:** M16 soundItOut, Turbine `FakeLexiRepo` tests, lexicon migration tests |
| **IndiOSINT** | OkHttp live resolver, CadNSDI sync, Outbox + Idempotency-Key | Vault/search state, `am kill` test | GPS `location` FGS, `dataSync` sync | Vault imports/exports, DataStore + Tink tokens | Meminfo native heap (SQLCipher), cold start | Vault migration tests, `lintVitalRelease` gate |
| **Vision-Engine** | Least (file-centric) | Viewer state, selected media IDs | `mediaPlayback` / `dataSync` export | **Strongest:** SAF renamer, MediaStore, `FileProvider`, `AtomicFile` (no `DocumentsContract` — gap stands) | Coil downsample for 12 MP photos, thumbnail cache eviction | Renamer/viewer logic tests, `testTag` UI tests |
| **Pathfinder spoke** | **Strongest:** Ollama client — DTO/Entity split, `safeApiCall`, Outbox + Idempotency-Key for chronicle sync, dedicated long-timeout client | Campaign/session IDs, long GM sessions, `am kill` test | Least (mostly foreground GM interaction) | Campaign exports via `FileProvider` | Spoke cold start, GM token-stream listeners, `dumpsys gfxinfo` | GM-stream Turbine tests, MockWebServer Ollama tests |

Pack 10 applies to all four (blueprints A–D; 15-row decoder; Templates A–C; Top 10
Golden Rules). Template A is the feature-slice prompt for every repo; Template B is
LexiForge (mic FGS) + Vision-Engine (SAF export); Template C is the release/QA gate
for every repo.

**Not covered by this set (gaps vs Glenn's stacks):** SQLCipher vaults (IndiOSINT),
FTS5/`bm25` query specifics (IndiOSINT, Pathfinder RAG — Pack 9 tests FTS5 migrations
but never teaches FTS5 query syntax), MapLibre, DocumentsContract/SAF renamer detail
(Vision-Engine — still absent in Pack 7), Ollama API / SSE token-streaming / port 11450
(Pathfinder — Pack 4 covers generic OkHttp, not SSE), Whisper/TTS/STT specifics
(LexiForge), CameraX / EXIF (Pack 7 covers MediaStore, not EXIF), on-device LLM /
llama.cpp specifics beyond generic JNI, Retrofit builder code (named in Pack 4's title,
OkHttp is what's shown), Macrobenchmark setup code (Pack 8 names it, no walkthrough),
Perfetto trace walkthrough (named only), JankStats / FrameMetrics (absent — same gap
the Android Graphics notes flag). The set is generic Android — use it for the
language/architecture/build/test layer, not the domain APIs.

---
## Relation to the Jetpack Compose handbook (this morning)

**Overlap — same rules, two angles.** Both sets agree everywhere they touch the same
ground, with no contradictions found:
- `collectAsStateWithLifecycle()` over `collectAsState` (battery leak) — both.
- `sealed UiState` (Loading / Ready / Error) + `stateIn(WhileSubscribed(5_000))` — both.
- Room/FTS5 as SSOT, explicit `Migration` over `fallbackToDestructiveMigration()` on
  user vaults, FTS5 input sanitization — Compose Pack 4; this set's Pack 2 (thinner).
- WorkManager `enqueueUniqueWork(name, ExistingWorkPolicy.KEEP, req)` — both.
- Never swallow `CancellationException` — both.
- `@ApplicationContext` in `@Singleton` — both.
- 16 KB alignment as a ship-blocker (`zipalign -c -P 16` verify; AGP 8.5+
  `useLegacyPackaging = false`) — Compose Pack 5; this set's Pack 3 (native-build side).
- ADB essentials (`adb -s`, `logcat *:E`, `am force-stop`, `pidof`) and the release gate
  — Compose Pack 5; this set's Pack 3 §3.5–3.6.
- The Compose handbook's Pack 7 AI/voice/hardware quick-peek (llama.cpp JNI + GGUF,
  Whisper/STT voice loop, Keystore vault) is the on-device-AI complement to this set's
  generic JNI §3.3.

**Genuinely new in this set (not in the Compose handbook):** the Kotlin language core
itself — null safety operators, sealed/value classes, scope functions and the
"Apply Configures, Also Logs, Let Transforms" chooser, `Flow` vs `StateFlow` vs
`SharedFlow` vs `Channel` table, collection ops and `.asSequence()`; Hilt DI in depth
(`@HiltAndroidApp`, `@Provides`/`@Binds`, assisted worker injection); Gradle Kotlin DSL
and version catalogs (`libs.versions.toml`, SDK target rules, flavors); NDK/JNI bridge
mechanics and the 16 KB ELF/`llvm-readelf` side; manifest/permissions/SAF/FileProvider
detail; DataStore vs SharedPreferences; the WorkManager vs ForegroundService vs
AlarmManager decision table; the 13-row "What Do I Call That?" decoder; the 3
copy-ready prompt-builder templates; the 4-point hardware smoke gate; Baseline Profiles. New in the 10-pack: Pack 4 networking (`safeApiCall`, Outbox, Idempotency-Key, Authenticator), Pack 5 lifecycle/process-death/nav (`am kill` test, `Channel(BUFFERED)` events), Pack 6 typed FGS + 6-hour quota, Pack 7 SAF/DataStore/Tink, Pack 8 StrictMode/Baseline/`dumpsys` perf, Pack 9 Turbine/`MigrationTestHelper`/Robolectric testing, Pack 10's 15-row decoder + Top 10 rules.

**How they pair:** the Compose handbook is the **UI layer** (screens, Canvas/HUDs,
motion, theming, wireframes); this set is the **language + architecture + build layer**
(Kotlin idioms, UDF/Room/Hilt/WorkManager, Gradle/NDK/R8/ADB). Pack 10 says it outright:
it "pairs directly with Jetpack Compose 10-Pack." For any native Kotlin repo, load both
sets — Compose notes for what the user sees, these notes for what holds it up.

---

## Corrections, gaps & caveats

1. **Version pins are stale examples, not recommendations.** `kotlin = "2.1.0"` (Dec 2024)
   and `room = "2.7.0"` in the catalog; `targetSdk` "API 35/36"; `minSdk` "API 26–28
   covers ~97%+ of devices" (undated, unsourced). Verify against current releases and
   each repo's actual pins before copying.
2. **16 KB: same mandate as Godot, different tooling.** See §3.3 — NDK/linker +
   `llvm-readelf` here; Godot 4.4+ templates + `zipalign -P 16` there. Neither
   substitutes for the other.
3. **Hilt worker snippet is incomplete as printed.** Pack 2's `SyncWorker` omits
   `@HiltWorker` and the `HiltWorkerFactory` / `Configuration.Provider` setup; Pack 10's
   Template B names `@HiltWorker`. Use the template, not the snippet alone.
4. **Room migrations: consistent with the SQL handbook, thinner.** Explicit
   `Migration(1, 2)` matches the SQL notes' rule; this set never mentions
   `BEGIN IMMEDIATE`, `user_version`, `busy_timeout`, the WAL 5-PRAGMA block,
   `VACUUM INTO`, or `STRICT` tables, and never mentions `@AutoMigration`. The SQL
   handbook governs migrations; this set governs the Room API shape around them.
5. **"NDK r28+ defaults to 16 KB" — verify, don't trust.** Flat claim with no per-ABI
   qualification and no full verification command. Pass `-Wl,-z,max-page-size=16384`
   explicitly rather than relying on a default.
6. **`SavedStateHandle` "< 50 KB" is guidance, not a constant.** Real limit is Binder
   transaction / Bundle size behaviour. Keep it tiny either way.
7. **`StateFlow` "conflates duplicates" is imprecise.** `StateFlow` emits only when the
   new value is not `equal` to the old one; "conflates" is `SharedFlow` terminology.
8. **`Channel` is not the only one-shot-effect pattern.**
   `SharedFlow(replay = 0, extraBufferCapacity = 1)` is the modern alternative that
   avoids `Channel`'s single-consumer / missed-event pitfalls.
9. **`adb reverse` example port is 8787 — generic, not Glenn's.** Pathfinder spoke uses
   `adb reverse tcp:11450 tcp:11450`. The handbook never mentions Ollama or 11450.
10. **Extraction artifacts, not real commands.** `adb` commands print without spaces in
    extraction (`adb devices-l`, `adb-s`, `install-r`, `logcat-v`); the spaced forms in
    §3.5 are correct. `Java_pkg_Cls_infer()` is a placeholder JNI shape, not a real name.
11. **Baseline Profiles "20–40% cold-start improvement" is an unsourced range.**
    Plausible guidance, not a verified figure for any of Glenn's apps.
12. **WorkManager "guaranteed" is overstated.** Eventual execution subject to
    constraints, Doze, and quota — not guaranteed timing or immediacy.
13. **Layout scrambling is extensive but recoverable (4-pack).** Worst: old Pack 4 p. 2
    templates (recovered visually), Pack 2 §6 tables, Pack 1 §6, Pack 3 §2/§6. The old
    Pack 4's decoder merges two rows in extraction (the `productFlavors` and `@Keep` rows
    are separate).
    Where a snippet matters, the code blocks above are the cross-checked forms.
14. **No date/version printed.** Cite the set as "undated, API 34–36 / Kotlin 2.1.0 /
    Room 2.7.0 era" rather than assigning a date.

15. **Pack 4 is new; old Pack 4 is now Pack 10.** Decoder/templates/rules all revised —
    cite Pack 10, not Pack 4, for gallery/decoder/template material.
16. **Binder limit quantified (Pack 5):** 1 MB shared Binder transaction buffer; the
    < 50 KB rule stands.
17. **FGS 6-hour quota (Pack 6):** applies to `dataSync` AND `mediaProcessing` on Android
    15+; `shortService` 3-minute limit; `startForeground` within 5 s via `ServiceCompat`.
18. **DataStore + Tink AEAD replaces `EncryptedSharedPreferences`** (Pack 7) — matches
    the Android Security notes' verification (security-crypto 1.1.0-alpha07, April 2025).
19. **Cold-start gate (Pack 8):** TotalTime < 500 ms via `adb shell am start -W`; debug
    builds run 3–5x slower — never profile a debuggable APK; LMK kills at ~600–900 MB
    RSS on 4 GB devices.
20. **`MainDispatcherRule` defaults to `UnconfinedTestDispatcher`** (Pack 9) — prefer
    `StandardTestDispatcher` for time-dependent tests. `MigrationTestHelper` treated as
    current practice (softens the 4-pack caution — see changelog item 10).
21. **Robolectric + `createComposeRule()` runs Compose UI on JVM** (Pack 9) — no
    emulator needed; device-specific behavior (Keystore, real Room) still needs
    `androidTest`. `MigrationTestHelper` needs exported schemas (`exportSchema = true`)
    — never stated in the pack.
22. **Pack 4 shows OkHttp, not Retrofit** — "Retrofit" is in the title but no Retrofit
    builder code appears; `HttpException` in `safeApiCall` is `retrofit2.HttpException`.
23. **Layout scrambling in the 10-pack:** worst in Pack 10's decoder and Pack 6 §3's FGS
    table (reconstructed); Pack 4–9 code blocks are clean.
