<!-- Genesis: new file, 7 Dec 2026 — Vision-Engine repo-root cognitive file, 4-file protocol pilot. -->
# brain.md — Vision-Engine

**What this file is.** Vision-Engine's repo-root cognitive file under the
4-file Cognitive Root Protocol. A map, not an encyclopedia: directory /
module topology, entry points, commands, and typed links to external
knowledge. Pointers only — never inline full docs. Every path in the
on-main sections below was verified against main's tree
(`c5f3a44`, 7 Dec 2026). Paths in open PRs are marked as such and are
NOT on main yet. Distinct from the Codex Brain skill and from the
Drive/SQLite Codex store. If this file disagrees with `RULES.md`,
`RULES.md` wins.

## Read order

`soul.md` → `intent.md` → `memory.md` → `brain.md`, before touching
code. (`AGENTS.md` carries the same instruction.)

## Topology (on main)

```
.                               # repo root
├── rename_camera_prefixes.py   # CANONICAL rename logic (stdlib-only, frozen truth)
├── rename_min.py               # minimal reference twin
├── AGENTS.md / RULES.md / SESSION_HANDOFF.md
│                               # AGENTS.md: how to work here; RULES.md: canonical law (wins
│                               # every conflict); SESSION_HANDOFF.md: live state
├── muse.md                     # pasted Flutter build-failure log (commit 9d5950f) + incident header
├── app/                        # Flutter shell — com.visionengine, minSdk 26
├── native/                     # Kotlin — vision-core + vision-android + vision-app (+ debug_overlay)
├── packages/                   # pure-Dart: rename_core, metadata_core, media_library
├── tools/                      # parity_probe.py, verify_reference.py, make_reference_manifest.py,
│                               # make_fixtures.py, golden_cases.json, smoke_checklist.ps1
├── tests/                      # Python suite (48 tests): test_rename, test_rename_safety,
│                               # test_reference_gate, test_benchmarks
├── blueprints/                 # MASTER_BLUEPRINT, ROADMAP, CURRENT_STATE, CHECKLIST,
│                               # CHECKPOINTS, ARCHITECTURE, FLUTTER_REFERENCE_MANIFEST.json,
│                               # FLUTTER_REFERENCE_BASELINE.md, blueprint-sections/BP-01..05,
│                               # decisions/ADR-001..011, standalone-v1/S1..S6
├── docs/                       # android-metadata-matrix.md, device runbooks
│                               # (device-validation-2b/2c/mp4/mp5/mp6, device-probe-moto-g),
│                               # extraction-boundary.md, parity-mp8.md, handbooks/
├── docs/handbooks/             # 8 books on main (see Knowledge links)
├── .github/workflows/          # python-app.yml — Python-only CI
├── .opencode/                  # agents/ (renamer, metadata, media-ops, library-pipeline),
│                               # commands/ (verify, analyze, probe)
└── dcim/                       # local sample tray (contents gitignored)
```

## Modules

- `native/vision-core` — pure-Kotlin rename engine: manifest, rename
  plan/execution, undo truth. Entry: `.../core/rename/Manifest.kt`
  (`isRestorable`, `undoOrder` lives in the Dart twin).
- `native/vision-android` — Android platform bridge: EXIF ops, video
  frames, thumbnails, SAF backend pieces.
- `native/vision-app` — Android app module: renamer + viewer screens,
  view models, platform channels.
- `packages/rename_core` — pure-Dart engine (behavior-identical port of
  the Python canonical core). Entry: `lib/src/manifest.dart`
  (`undoOrder` = plain reversal — see spec pack Package I).
- `packages/metadata_core` — pure-Dart models. `packages/media_library`
  — pure-Dart pipeline.
- `app/` — Flutter shell. Features under `app/lib/features/`
  (slideshow, erase, manip, viewer); adapters under
  `app/lib/adapters/` (incl. `manip_adapter.dart`, `metadata_adapter.dart`).

## Entry points

- `rename_camera_prefixes.py` (repo root) — canonical entry. Port
  faithfully; `buildPlan` semantics stay behavior-identical.
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/SafRenameBackend.kt`
  — SAF rename execution (READ+WRITE grants).
- `native/vision-app/src/main/kotlin/com/visionengine/app/renamer/RenamerViewModel.kt`
  — renamer screen state.
- `native/vision-app/src/main/kotlin/com/visionengine/app/viewer/ViewerScreen.kt`
  (+ `ViewerViewModel.kt`) — viewer.
- `app/lib/features/slideshow/slideshow_service.dart` — slideshow +
  MP4 export (`buildMp4`; B1 root cause at `:111`).
- `app/lib/features/erase/erase_service.dart` — eraser + cloud-erase
  boundary (QAD-2 lives here).
- `app/lib/features/manip/manip_screen.dart` — EXIF manip UI
  (`stripGps` button; C-M12 extension point).
- `tools/verify_reference.py` — prove the tree matches the manifest.
  `tools/make_reference_manifest.py` — regenerate the manifest.
  `tests/test_reference_gate.py` — the gate test.

## Commands (exact; laptop is the acceptance authority)

- Python suite (runs on this VM): `pytest tests/ -q` — 48 passed.
- Manifest: `python tools/make_reference_manifest.py` (regen),
  `python tools/make_reference_manifest.py --check` (exit 0),
  `python tools/verify_reference.py` (exit 0). Regen reads worktree
  contents, not git objects; the manifest pins content with
  line-ending-normalized SHA-256.
- Flutter gate (laptop, from `app/`): `flutter analyze --no-pub`,
  `flutter test`. Pure-Dart engine (laptop, from
  `packages/rename_core`): `dart analyze`, `dart test`.
- Gradle gate (laptop, from `native/`, PowerShell):
  `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest :vision-app:lintDebug`
  (+ `:vision-app:assembleDebug` for the full gate).
- Laptop per-terminal setup: `$env:JAVA_HOME = "C:\android\Android
  Studio\jbr"`, `$env:ANDROID_HOME = "C:\android\sdk"`.
- Device: BLU B160V, serial `7040016025040287`, Android 14 / API 34.

## Knowledge links (typed)

- **Handbooks on main** (`docs/handbooks/`, 8 books + `README.md`):
  Android Graphics; Android Sensors/GNSS/CameraX; Dart/Flutter;
  Kotlin Android; MCP Servers/Agent Orchestration; Media
  FFmpeg/yt-dlp; Performance Profiling; Flutter Play Billing
  (RTDN/Integrity/PAD). 9 more in open draft PRs (#35–#39, #42–#45).
- **Blueprints** (`blueprints/`): `VISION_ENGINE_MASTER_BLUEPRINT.md`,
  `ROADMAP.md`, `CURRENT_STATE.md`, `ARCHITECTURE.md`,
  `standalone-v1/S1..S6` (slice specs), `decisions/ADR-001..011`
  (locked decisions), `FLUTTER_REFERENCE_BASELINE.md`.
- **Device evidence** (`docs/`): `device-validation-mp6.md` (S1),
  `parity-mp8.md` (G2 status), `android-metadata-matrix.md`,
  `extraction-boundary.md`.
- **Drive — "coding cheat sheets" folder** (Google Drive, link only —
  do not move; the Codex Brain skill inventories it by path, 58 sets).
  PDFs are human reading; the canonical agent memory is Markdown.
- **Council Chain pilot branch** (`council-chain-pilot`, head
  `8792ac6`): `artifact-chain/` (CHAIN.md status board, PILOT.md,
  RSI.md), chain MCP server (`tools/chain-mcp/`), OpenCode wiring
  (`.opencode.json`), laptop watcher (`tools/chain-watcher.ps1`).
  Main untouched until Glenn's go/no-go after two full turns.

## Pending — in open PRs, NOT on main (do not cite as on-main paths)

- `docs/state/` — VM state handoff snapshot (README index, audits,
  findings, specs, REA reports, triaged notes). PR #46 (draft,
  MERGEABLE/CLEAN + CI green). Includes
  `docs/state/specs/vision-engine-local-model-reconciliation-spec-2026-12-05.md`
  (18 packages A–R) and
  `docs/state/rea/vision-engine-rea-autocopy-spec-2026-12-07.md`
  (A1–A19 + B1–B8, gated on OSS-D2).
- `docs/REPO_STATE.md` + `docs/decisions/` — closeout decisions +
  repo-state snapshot. PR #40 (draft, MERGEABLE/UNSTABLE, CI red on
  manifest staleness).
- `docs/handbooks/` additions — 9 books in PRs #35–#39, #42–#45 (all
  dirty after #41; rebase is Tinsel's job).
