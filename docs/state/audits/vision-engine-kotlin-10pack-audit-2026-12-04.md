# Vision-Engine adversarial deep-audit — Kotlin & Android 10-Pack Masterbook lens — 2026-12-04

**Head:** main `8ffc585` ("docs(handbooks): add Kotlin Android master handbook set (#17)")
**Lens:** Kotlin & Android Complete 10-Pack Masterbook notes, `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` (1,539 lines, undated, API 34–36 / Kotlin 2.1.0 / Room 2.7.0 era). The 10-pack supersedes the 4-pack: Packs 1–3 unchanged (verified section by section), Pack 4 NEW (Networking/OkHttp/Offline-First Sync), Pack 5 NEW (Lifecycle/Process Death/SavedState/Navigation), Pack 6 NEW (Foreground Services/Notifications/Doze), Pack 7 NEW (Scoped Storage/MediaStore/SAF/DataStore), Pack 8 NEW (Performance/Memory/StrictMode/Baseline Profiles), Pack 9 NEW (Kotlin Testing/Turbine/Migrations/Compose UI QA), Pack 10 revised gallery (decoder 13 → 15 rows, Top 8 → Top 10 Golden Rules).
**Method:** three parallel read-only tracks against main `8ffc585` in worktrees `~/workspace/ve-audit-k10-1/2/3` (detached, untouched). Nothing edited, committed, or pushed. Packs 1–3 were NOT re-audited (the 4-pack Kotlin audit already covered them). Every finding below was spot-verified by the coordinator against the code at head before consolidation.
**Open drafts at audit time:** #14 (Flutter rename integrity), #15 (Flutter slideshow/manip safety), #16 (native rename safety), #19 (FFmpeg handbooks docs, CI green), #20 (10-pack handbooks docs).

## Verdict: NOT RECONCILED under this lens, no green light — 0 BLOCKER / 0 MAJOR / 4 MINOR new

Four MINORs, all small and all buildable as one-line-to-one-file PRs. No new BLOCKER or MAJOR: the 10-pack's new material mostly confirms the shape the earlier audits already established, and the places a new MAJOR was most likely (a foreground service for long renames/exports; a `MainDispatcherRule` crash risk; a "no Coil" downsample gap) were investigated and refuted on the evidence (see "Considered and rejected").

---

## New findings

### P5-1 — MINOR — Folder picker uses the untyped `StartActivityForResult` contract + a hand-built Intent instead of `ActivityResultContracts.OpenDocumentTree()`

**Where:** `native/vision-app/src/main/kotlin/com/visionengine/app/AppRoot.kt:129-130` (launcher), `native/vision-android/src/main/kotlin/com/visionengine/android/saf/SafPicker.kt:19-29` (hand-built `ACTION_OPEN_DOCUMENT_TREE` Intent).
**Rule (Pack 5 §5.3–5.4):** use the typed `ActivityResultContracts` (`OpenDocumentTree()` for a folder tree) instead of hand-building Intents and the untyped `StartActivityForResult` contract.
**Evidence:** the picker works and was device-verified (S3/S4 device evidence), so this is polish, not a defect. It hand-rolls what the typed contract provides: the result parsing, the grant flags, and the contract's null-safety are all manual.
**Fix shape:** replace the `StartActivityForResult` launcher with `rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> ... }` and delete the hand-built Intent in `SafPicker.kt` (or keep `SafPicker` as the grant-persistence wrapper around the typed result). One file pair, no behavior change.
**PR plan:** one PR, `fix/picker-typed-contract`: `AppRoot.kt` + `SafPicker.kt`; laptop verification `.\gradlew.bat :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest` + device pick-a-folder smoke on the B160V.

### P5-2 — MINOR — Pack 5's `am kill` process-death test has never been run or documented

**Where:** zero hits for `am kill` in `docs/` + `blueprints/` (verified by grep). The failure mode it guards is live in code: `SavedStateHandle` is zero everywhere (K2-2 duplicate, re-verified), so the selected grant, pagination, and manifest reference are all plain ViewModel fields that die with the process.
**Rule (Pack 5 §5.2):** "Test process death in 2 seconds via ADB — background the app, run `adb shell am kill <package>`, reopen from Recents. If any screen crashes with a null ID, move that ID into `SavedStateHandle`."
**Evidence:** the test has never been run or recorded for this repo. Graceful degradation after process death is unproven on device — the null-ID crash mode is exactly what K2-2's fields expose, and no leg of the 4-point smoke gate documents it (K3-9 duplicate for the legs as a whole; this finding is the specific unrun test).
**Fix shape:** run the test on the B160V (`adb -s 7040016025040287 shell am kill com.visionengine` after backgrounding each of the three screens), record the result in the S5/MP7 runbook or `docs/`, and file whatever it finds as a follow-up. No code change unless the test finds a crash.
**PR plan:** docs-only PR (or a runbook entry in the existing S5 device-runbook): record the three-screen `am kill` results; laptop verification is the device run itself, pasted into the PR body.

### P8-1 — MINOR — No debug StrictMode anywhere, so live Main-thread disk I/O has no tripwire

**Where:** zero hits for `StrictMode` in `native/` + `app/android/` (verified by grep). No `Application` class exists; `MainActivity.onCreate` is trivial.
**Rule (Pack 8 §8.2):** enable debug StrictMode (`detectDiskReads()`, `detectDiskWrites()`, `detectNetwork()`, `penaltyLog()`) in `Application.onCreate` so accidental Main-thread I/O is caught in debug instead of shipping as jank.
**Evidence:** Main-thread discovery I/O is live (R-M4, re-verified and now scoped to 3 sites — the viewer half is fixed since the Kotlin audit). Nothing trips on it today: no StrictMode, no test asserting dispatcher use. The fix is the handbook's 6-line block.
**Fix shape:** add the `StrictMode` thread + VM policy block (debug-gated) in `MainActivity.onCreate` (no `Application` class exists, so `onCreate` is the install point), then run the folder-pick flow and confirm a `DiskReadViolation` is logged for the R-M4 sites. Do NOT fix R-M4 in this PR — this PR is the tripwire; R-M4's fix is its own PR.
**PR plan:** one PR, `fix/strictmode-tripwire`: `MainActivity.kt`; laptop verification `.\gradlew.bat :vision-app:testDebugUnitTest` + device run showing the violation logged on folder pick.

### P8-2 — MINOR — No `onTrimMemory` eviction; the thumbnail cache and decoded bitmaps stay resident when the app backgrounds

**Where:** zero hits for `onTrimMemory` / `ComponentCallbacks2` in `native/` + `app/android/` (verified by grep). Cache: `native/vision-core/src/main/kotlin/com/visionengine/core/Cache.kt:38` (`ThumbnailCache`, max 100 entries / 32 MB, eviction enforced on both bounds in `put()` — verified sound, see below). UI bitmaps capped at 12.
**Rule (Pack 8 §8.2):** `override fun onTrimMemory(level: Int) { if (level >= TRIM_MEMORY_UI_HIDDEN) imageCache.evictAll() }` — release image caches under memory pressure so the LMK (~600–900 MB RSS on 4 GB devices) does not kill the app while backgrounded.
**Evidence:** the cache evicts correctly on insert, but nothing ever evicts it on trim: the 32 MB of thumbnails and the 12 retained decoded bitmaps stay resident when the app backgrounds. On a 4 GB device that is exactly the resident set the LMK targets.
**Fix shape:** add a `releaseThumbs()` on `ViewerViewModel` that calls the existing `ThumbnailCache.clear()` seam (verified present at `Cache.kt`, `fun clear()` — resets entries/order), wired via a `ComponentCallbacks2` registered in `AppRoot`. `clear()` does not reset the hits/misses/evictions counters — acceptable; the counters are diagnostics, not state.
**PR plan:** one PR, `fix/trim-memory-eviction`: `ViewerViewModel.kt` + `AppRoot.kt`; laptop verification `.\gradlew.bat :vision-android:testDebugUnitTest :vision-app:testDebugUnitTest` + a device background/foreground check that the cache empties (logcat or the debug overlay).

---

## Duplicates re-verified still present (not re-counted)

Every item below was re-checked at `8ffc585` with the current line numbers. Only the strongest are listed in full; the track files carry the complete tables.

| ID | Finding (one line) | Status at `8ffc585` |
|---|---|---|
| K2-2 | Zero `SavedStateHandle` anywhere | Still 0 hits. No nav args/Bundles either — no Binder payload risk today. |
| K2-4 | No back-stack (system Back from viewer detail exits the app) | Still 0 `NavHost`/`NavController`/`BackHandler` in main code. |
| K1-1/K2-1 | Zero `viewModelScope`; all work from `rememberCoroutineScope()` (`AppRoot.kt:128`) | Still 0 hits. Rotate mid-`execute()` still cancels the batch. |
| C-M13 | `GrantStore.markHealthy` (`GrantStore.kt:112`) has zero callers | Still 0 callers — the HEALTHY label in `deriveFolderStates` is a stale pick-time timestamp, not a live probe. PR #16 does not cover it. |
| C-M5 | Uncapped `file.readBytes()` in thumbnail fetch | Still verbatim at `MediaPipeline.kt:230` (`val bytes = try { file.readBytes() }`). |
| R-M4 | Main-thread discovery | Now scoped to 3 sites (viewer half fixed since the Kotlin audit). |
| C-M9 | `ThumbnailCache` thread-safety | Still a plain unsynchronized `HashMap` + `MutableList` (`Cache.kt:38`) — prerequisite for any parallel-thumbnail work. |
| K3-6 | Zero `runTest`/Turbine/`MainDispatcherRule` | Still 0 hits; 39 `runBlocking` test sites listed as the migration list in the Pack 9 track file. |
| K2 | CI never builds a minified release (`lintVitalRelease` absent) | Still 0 hits in `.github/`; `isMinifyEnabled = false` at `native/vision-app/build.gradle.kts:22`, zero `@Keep`/proguard (C-M11 re-confirmed). |
| K3-5 | 16 KB alignment UNVERIFIED-HERE for the Flutter shell's `.so` libs | Still unproven; laptop `llvm-readelf`/`zipalign -c -P 16` check stands. |
| K3-3 | CI is Python-only (only `python-app.yml` exists) | Still true. |
| K2-3 | No Room/SQLite, no repository layer (filesystem-scan-as-design) | Still true — Glenn's decision, not re-litigated. |
| QAP-4 | Native Compose UI tests query by copy text (77 `onNodeWithText`, zero `testTag`) | Still true; the Pack 9 track adds that the tests otherwise use the §9.4 shape (clicks + `waitUntil` at 7 sites). |
| QAP-5/QAD-5 | No scripted ADB smoke gate | Still true; Top 10 Rule 10 ("Verify Real Hardware") is the same gap restated. |
| M3/QAD-2 | Cloud-erase HTTP defects (no timeout, plain HTTP, any-200-body) + no contract test | Still true; Pack 4 adds nothing beyond them (see below). |
| G-1 | No progress affordance on long operations | Still true. |

## Verified sound / N/A (with evidence — do not re-litigate)

- **Hand-rolled downsample is correct — no "no Coil" finding.** `PhotoThumbs.kt:86` sets `options.inSampleSize` via `sampleSizeForBounds`; bound 1024 → 256 px thumbs. A 12 MP photo peaks at ~12 MB decoded, not 48 MB. The handbook prescribes Coil, but the hand-rolled path satisfies the rule it exists to enforce. (Track B)
- **Cache eviction enforced on both bounds.** `ThumbnailCache.put()` (`Cache.kt`) evicts the oldest entry while `entries.size > maxEntries || currentBytes > maxBytes`; `clear()` exists as the eviction seam. Only the `onTrimMemory` trigger is missing (P8-2). (Track B)
- **PR #16's manifest write is equivalent to `AtomicFile` for this single-writer manifest.** The planned manifest is written via atomic `.tmp` + rename publish with UUID filenames; `AtomicFile`'s backup-file handling covers a failure mode (crash between rename and fsync) that does not apply differently here. No finding. (Track A)
- **Pack 6 is correctly absent.** Zero FGS, WorkManager, notifications, or alarms (0 hits each). All long work — rename batches, page loads, MP4 export — is user-initiated, foreground-UI-bound, and watched; the rotation/process-death exposure is already filed as K1-1/K2-1/K2-2 and mitigated for renames by open draft PR #16. (Track C)
- **Pack 4 has no native call site by design.** Zero OkHttp/Retrofit/HttpClient/`java.net.URL` in `native/`. The Dart erase path adds nothing beyond filed M3/QAD-2: no retry (so Idempotency-Key is N/A), no sync (so Outbox is N/A), and `EraseReceipt` already serves as the typed `NetResult` shape. (Track B)
- **Lifecycle collection fully honored.** `collectAsStateWithLifecycle()`: 26 usages (Track A) / 29 (Track C, different grep scope — same conclusion); plain `collectAsState()`: 0. (Tracks A + C)
- **No `File(uri.path)` anywhere; no FileProvider needed.** Export is SAF `CreateDocument`, not `ACTION_SEND`; the manifest has zero permissions (SAF-only, only `MainActivity` declared). PickVisualMedia not needed (folder enumeration only, no broad media permissions). (Track A)
- **No one-shot-event gap.** Zero `Channel`/`SharedFlow`/`MutableSharedFlow` in main code; error flows are persistent dismissable banners, not one-shot events — so Pack 5's `Channel(BUFFERED)`-not-`SharedFlow(0)` rule has no call site. (Tracks A + C)
- **Test split exceeds Pack 9's rule.** 260 JVM unit tests / 17 instrumented = 94% JVM (Pack 9 asks 85%+); instrumented tests are genuinely device-needing (SAF `ContentProvider`, real `Bitmap` decode). (Track C)
- **Pack 10 new decoder rows resolve to duplicates or N/A.** Row 9 (FGS `SecurityException`) N/A — no FGS. Row 10 (`dataSync` 6-hour) N/A — no `dataSync` FGS. Row 14 (Turbine/`MainDispatcherRule`) = K3-6 duplicate. Row 15 (release-APK smoke) = K2 + QAP-5/QAD-5 duplicates. Rule 9 ("Test Real Migrations") N/A — no Room. Rule 10 ("Verify Real Hardware") = QAP-5/QAD-5. All four blueprints resolve to earlier findings (K2-3, K2-2, K3-5/K2/QAP-5) or the Pack 7 track's scope. (Track C)
- **No `Application` class; `MainActivity.onCreate` trivial.** Recorded for P8-1's install point. (Track B)
- **Zero `Dispatchers.Main` in main code and in tests.** So no `MainDispatcherRule` crash risk exists despite K3-6. (Track C)
- **Zero text input in the native app** (`TextField`/`BasicTextField`/`OutlinedTextField`: 0 hits) — Pack 9's text-input test seam has nothing to test. (Track C)

## Considered and rejected (investigated, not filed)

- **A foreground service for long renames/exports.** Refuted: all long work is foreground-UI-bound and watched; the risk is rotation/process death, already filed. Adding an FGS would add manifest permissions, a notification channel, and a 6-hour quota for work the user is staring at. (Track C)
- **A `MainDispatcherRule` gap.** Refuted: zero `Dispatchers.Main` usage anywhere means no test can crash for lack of the rule; the real gap is K3-6 (no `runTest`/Turbine at all). (Track C)
- **"No Coil" as a finding.** Refuted: the hand-rolled `inSampleSize` path is correct (see Verified sound). (Track B)
- **Adding networking to the native app (Pack 4).** Refuted: the native app is file-centric by design; Pack 4's OkHttp/Outbox/Idempotency-Key patterns have no call site and no requirement. (Track B)
- **Re-filing the `am kill` gap as a code defect.** Filed as P5-2 (MINOR, docs/test) instead: the test is unrun, not the code proven broken. (Track A)

## Standing gap (recorded, not filed as new)

**`DocumentsContract` is still absent from the handbook — the renamer gap stands.** Pack 7 does not mention it (changelog item 12 of the notes). The renamer's core API is live in code (`SafRenameBackend.kt:22` `renameDocument`, plus `SafDiscovery.kt`, `FolderDisplayName.kt`). This was already known from the 4-pack audit; the 10-pack does not close it. (Track A)

## Suggested PR split (build order)

1. **P8-1 — debug StrictMode tripwire** (`MainActivity.kt`). One file, handbook's 6-line block, verified by a logged `DiskReadViolation` on folder pick. Do first — it makes R-M4 visible.
2. **P8-2 — `onTrimMemory` cache eviction** (`ViewerViewModel.kt` + `AppRoot.kt`). One seam (`ThumbnailCache.clear()`), one wiring point.
3. **P5-1 — typed folder-picker contract** (`AppRoot.kt` + `SafPicker.kt`). No behavior change; device pick-a-folder smoke.
4. **P5-2 — `am kill` process-death test, run + recorded** (docs-only). Three screens on the B160V; file whatever it finds as a follow-up.

None of the four is covered by open PRs #14, #15, #16, #19, or #20 (verified against their diffs).

## Decisions (none new from this audit)

This audit adds no new decision items. The standing decisions from the earlier audits still await Glenn's calls: frozen-reference re-freeze-vs-retire (B1); MP9 vs active Flutter stack; templates/library-pipeline wire-or-delete; DCIM leg + INTERNET permission (ADR-012); LICENSE; Kotlin-audit K2-3 Room index, K2-1 sequencing, K2-2 restore scope, K3-1 applicationId, K3-4 release posture; FFmpeg+QA-audit branch protection (QAD-4), coverage ratchet (QAP-2), cloud-erase hardening split (QAD-2), ADB smoke script shape, MP4 hardening fold-into-#15 vs follow-up, pinch-zoom (G-3).

## Track findings files

- Pack 7 + Pack 5: `~/workspace/ve-audit-k10-1-findings.md` (20,628 bytes)
- Pack 8 + Pack 4: `~/workspace/ve-audit-k10-2-findings.md` (18,289 bytes)
- Pack 6 + Pack 9 + Pack 10: `~/workspace/ve-audit-k10-3-findings.md` (27,616 bytes)
