# Vision-Engine MCP-lens audit — Pack 5 (Security/Sandboxing/Path Guards) + Pack 4 (Tool Schemas) — 2026-12-04

**Head:** main `8ffc585` ("docs(handbooks): add Kotlin Android master handbook set (#17)")
**Lens:** MCP Servers & Agent Orchestration Master Handbook notes,
`~/workspace/research_notes/mcp-servers-agent-orchestration-master-handbook-notes.md`
(1,099 lines, undated, Streamable HTTP spec 2025-03-26+ era). Pack 5 is §5.1–5.6
(canonical path jail, read-only vs destructive split, zero `shell=True`, secret
denylist, Bearer middleware); Pack 4 is §4.1–4.6 (tool schema design, flat enums,
workflow consolidation, <16 KB caps, self-healing errors, ok/fail envelope).
**Method:** read-only. Worktree `~/workspace/ve-audit-mcp-1` (detached at `8ffc585`).
No file modified, nothing cloned/fetched/pushed. Every claim verified by reading the
file at head or by grep; the one empirical check (Python `rglob` vs symlinked dir)
was run against the worktree's own code on this VM (Python 3.12.3) and the scratch
directory was removed afterwards.
**Fit note:** this is the lightest-fit lens of any repo (notes §10: Vision-Engine
= Packs 5 + 4 only). The repo has NO MCP server, NO MCP tools, NO agent interface
— verified, not assumed (zero hits for `mcp|FastMCP|McpServer|tools/list|tools/call`
across `*.py`/`*.dart`/`*.kt`/`*.kts`, excluding `docs/handbooks/`).
**Verdict for this track: 0 BLOCKER / 1 MAJOR / 2 MINOR new.**

---

## New findings (severity-ordered)

### MCP-1 — MAJOR — Dart renamer silently overwrites a dangling-symlink destination: F2's Dart twin, never fixed

**Where:** `app/lib/adapters/local_rename_adapter.dart:42-44` (discovery),
`:53-58` (`preview()` existing-set), `packages/rename_core/lib/src/plan.dart:71-75`
(Collision 1), `app/lib/adapters/local_rename_adapter.dart:75-77` (execute guard).
**Rule (Pack 5 §5.2 + §5.5):** a canonical path jail must treat a dangling symlink
as occupying its destination name (`lexists`, not `exists`). The Dec-4 audit's
Python F2 was the same defect class and was graded BLOCKER.
**Evidence (code reading + Dart semantics, no Dart toolchain on this VM):**
1. Discovery uses `directory.listSync(recursive: recursive, followLinks: false)`
   (`local_rename_adapter.dart:42`). With `followLinks: false`, a symlink is
   yielded as a `Link`, not a `File` — so it falls into the `else` branch
   (`:51-55`) and becomes `RenameEntry(path, name, isFile: false)`. A symlink
   SOURCE is therefore never renamed (sound half).
2. But `preview()` builds the existence set only from real files (`:53-58`):
   `if (!entry.isDir && entry.isFile) existing.add(entry.path)` — the `Link`
   entry is excluded. A dangling symlink sitting at a stripped destination name
   is invisible to Collision 1 (`plan.dart:71`: `existingPaths.contains(dst)`).
   Collision 2 cannot see it either: `stayingPaths` only collects entries that
   reach the prefix-strip branch, and `Link` entries are skipped earlier as
   `!isFile`.
3. Execute re-checks with `File(op.dstPath).existsSync()` (`:75`) — which
   follows the link, so a dangling symlink returns `false` — and then calls
   `File(op.srcPath).renameSync(op.dstPath)` (`:82`). POSIX `rename(2)`
   replaces the destination atomically: the dangling symlink is destroyed
   silently, and the plan reported no collision.
4. Zero test coverage: `grep -rni "symlink|isLink|Link(" packages/rename_core/test
   app/test` returns nothing, and `tools/golden_cases.json` carries
   `"symlinks": {}` (empty) in all 9 cases — the parity probe cannot express the
   case because `RenameEntry` has no symlink field (the F6 remainder, still open).
**Why MAJOR, not BLOCKER:** the precondition is narrow (a dangling symlink at the
exact stripped destination name inside the picked folder), and the destroyed object
is a dangling link whose target is already gone. Python F2 was graded BLOCKER when
it was the canonical path with a test pinning it; the Dart twin has zero coverage
and the same one-line fix. The consequence class is identical: silent destruction
of a filesystem entry the user never asked to touch, with a plan that reports no
collision.
**Relationship to prior audits:** NOT a duplicate of F2. F2 as filed (Dec-4 audit,
B-P1) is the Python renamer and was fixed by merged PR #11 (`7aed380`, lexists in
plan Collision 1 + execute TOCTOU guard). PR #11 touched Python only. The Dart
side was never examined for this — the Dec-4 parity table maps B-P1 to Python F2
alone — and no open PR covers it: PR #14's diff was checked (`gh pr diff 14`);
its `existsSync()` sites (lines 53/95/143/174/183 of the diff) are the same
follow-the-link checks, with no `Link`/`lexists` handling anywhere.
**Fix shape:** the Python PR #11 shape, ported to Dart. In `preview()`, build the
existence set with a lexists-equivalent: `FileSystemEntity.typeSync(path,
followLinks: false) != FileSystemEntityType.notFound` (or `Link(path).existsSync()`)
so dangling links count as occupying. In `execute()`, replace the
`File(op.dstPath).existsSync()` guard with the same lexists check. Add the
`RenameEntry` symlink field the F6 remainder calls for, and a golden case with a
dangling symlink at a destination name (probe + `rename_core` unit test).
**PR plan:** one PR, `fix/dart-rename-dangling-symlink`: `local_rename_adapter.dart`
+ `plan.dart` (no change needed if the lexists check lives in the adapter's
existing-set + execute guard) + `model.dart` (symlink field) + tests + one
golden case in `tools/golden_cases.json`; laptop verification `dart test` in
`packages\rename_core` + `flutter test` in `app` + the parity probe replaying the
new golden case.

### MCP-2 — MINOR — Python `build_plan` has no explicit canonical path jail; its safety rests on a `pathlib` default, not on code

**Where:** `rename_camera_prefixes.py:154-180` (`build_plan`, recursive enumeration
via `target_dir.rglob("*")` at `:162-165`); no `resolve()` / `is_relative_to`
check anywhere in the file (grep: zero hits for `resolve()` on candidates,
`is_relative_to`, `realpath`).
**Rule (Pack 5 §5.2):** canonicalize each candidate and verify it stays under the
root (`Path.resolve().is_relative_to(ROOT)`).
**Evidence:**
- Verified empirically on this VM (Python 3.12.3): a symlinked directory inside
  the target pointing at an outside folder holding `IMG_escape.jpg` was NOT
  descended — `build_plan(..., recursive=True)` scanned 3 entries (top file,
  the symlink itself, the real subdir) and planned only the in-tree rename.
  The outside file was never enumerated. Scratch directory removed after the run.
- The mechanism is `pathlib`, not the renamer: CPython 3.12's `rglob` is built on
  `Path.walk()` (`follow_symlinks=False` by default), and 3.13 documents
  `recurse_symlinks=False` as the `rglob` default. CI pins Python 3.14
  (`.github/workflows/python-app.yml:29`), so every runtime this repo actually
  runs on inherits the safe default.
- But the code never states the invariant: destinations are `src.with_name(...)`
  (`:197`), so IF an out-of-tree source were ever enumerated, its destination
  would be out-of-tree too, and nothing would stop the rename. The jail is
  inherited, not enforced — and `pathlib`'s symlink-following behavior for
  `rglob` is exactly the kind of default that has changed across versions.
- Non-recursive mode (`target_dir.iterdir()`, `:168`) cannot descend at all, and
  `rename_min.py` is `iterdir()`-only with no recursion — both sound as written.
- Crafted filenames cannot escape either: `with_name` keeps the destination in
  the source's own directory, and a stripped name of `..`/`.` resolves to an
  existing directory, which Collision 1 (`dst.exists()`) already skips.
**Why MINOR, not a duplicate of F2:** no escape is live on any pinned runtime —
this is a missing defense-in-depth guard, not a live hole. F2 (dangling-symlink
destination) is the adjacent, already-fixed half; this is the symlinked-directory
half, and it is closed today only by the `pathlib` default.
**Fix shape:** after enumeration in `build_plan`, resolve each candidate against
`target.resolve()` and skip + warn on any entry whose `Path.resolve()` is not
relative to it (one `is_relative_to` check, `recursive` branch only). Add a
regression test with a symlinked-directory fixture asserting the outside file is
never planned — the fixture pins the property in code instead of in `pathlib`.
**PR plan:** one PR, `fix/py-plan-path-jail`: `rename_camera_prefixes.py` +
`tests/test_rename_safety.py`; laptop verification `pytest -q tests/` (44 passed)
+ `flake8` clean; CI run must stay green.

### MCP-3 — MINOR — Manifest-driven undo restores to arbitrary absolute paths; the directory argument is accepted but never enforced (Python + Dart)

**Where:** Python — `rename_camera_prefixes.py:317-318`
(`undo_from_manifest(manifest_path, logger, dry_run)` takes no directory),
`:445-461` (`main()` checks `target.is_dir()` in undo mode, then never passes
`target` to the undo function). Dart — `app/lib/adapters/local_rename_adapter.dart:104-141`
(`undoRows(rows)` never references the adapter's `directory` field, though the
adapter holds it), `app/lib/features/rename/dcim_rename_service.dart:115-129`
(`undo(manifestPath)` reads any manifest file the caller names and restores its
rows as-is).
**Rule (Pack 5 §5.2 + §5.3):** destructive actions must be jailed to the granted
scope; a manifest is untrusted input until its paths are validated server-side.
**Evidence:** both undo paths read absolute `original_path`/`new_path` (Python)
or `originalPath`/`newPath` (Dart) straight from a CSV and call
`os.rename(src, orig_path)` / `src.renameSync(dst.path)` with no containment
check. The Python CLI even requires the `directory` positional in undo mode and
then ignores it except for the `is_dir()` check — the argument implies a scope
("undo renames in THIS folder") that the code does not enforce. A planted or
stale manifest naming paths outside the target folder would be honored as long
as the rows pass the existing guards (status `renamed`, source exists,
destination free). Precondition is narrow — it needs an explicit `--undo` /
`undo()` invocation with that manifest — which is why this is MINOR, not MAJOR.
The Dart `undoRows` dry-run default (`dryRun = false` at `:104` — note: unlike
the Python side, the Dart undo's default is to EXECUTE, not dry-run; the
`DcimRenameService.undo` caller passes no `dryRun`, so an undo call restores
immediately) sharpens it slightly on the Dart half.
**Fix shape:** resolve each row's `new_path`/`original_path` (Python:
`Path.resolve()`; Dart: canonicalize the path) and require containment under
the target directory (`is_relative_to(target.resolve())` / prefix check against
`directory.path`); skip + error any row outside the jail. Python: thread
`target` through `main()` into `undo_from_manifest`. Dart: check inside
`undoRows` against `this.directory`. Add a test in each suite with a crafted
manifest naming an outside path, asserting it is skipped and nothing is renamed.
**PR plan:** two small PRs (one per implementation, or one combined):
`fix/py-undo-path-jail` (`rename_camera_prefixes.py` + `tests/test_rename_safety.py`,
`pytest -q tests/`) and `fix/dart-undo-path-jail`
(`local_rename_adapter.dart` + `rename_core`/`app` tests, `dart test` +
`flutter test` on the laptop).

---

## Duplicates / already-fixed (not re-counted)

| ID | Finding (one line) | Status at `8ffc585` |
|---|---|---|
| F2 (Python) | Dangling-symlink destination silently overwritten (Dec-4 BLOCKER) | FIXED by merged PR #11 (`7aed380`): lexists in plan Collision 1 (`rename_camera_prefixes.py:214`) + execute TOCTOU guard (`:271`). Regression tests pass. The Dart twin is MCP-1 above — PR #11 was Python-only. |
| F13 | Empty `--prefixes` is a usage error; case-fold slicing | FIXED by merged PR #13. Verified live: `rename_camera_prefixes.py . --prefixes ""` prints `error: --prefixes must not contain an empty string (it matches every filename)`. |
| M3 / QAD-2 | Cloud-erase HTTP: no timeout, plain HTTP accepted, any 200 body written as output; no contract test | Still open, not re-filed. `_defaultErase` (`app/lib/features/erase/erase_service.dart:37-61`) unchanged. Pack 5 adds nothing: the endpoint is a remote URL from `SettingsStore.eraserEndpoint` (`:156`), not a local bridge. |
| FFM-2 / slideshow string command | MP4 command built by string interpolation (`$musicPath`, `$outPath` into one string, `FFmpegKit.execute(command)`) | COVERED-BY-PR-#15 (open draft): its diff replaces `final String command = ...` + `FFmpegKit.execute(command)` with `final List<String> command = mp4Command(...)` + `FFmpegKit.executeWithArguments(command)`. On main (`slideshow_service.dart:110-115`) the string form is still live — correctly left to #15, not re-filed here. Note: `FFmpegKit.execute(String)` tokenizes, it does not invoke a shell — the live risk on main is argument injection via crafted paths (a leading `-` becoming a flag, spaces splitting tokens), not shell injection. |
| FFM-3 | ffmpeg await unbounded, no cancel | Still open, not re-filed. Pack 6's async `job_id` pattern has no target here (no MCP bridge, no server). |
| B4 / M9 | DCIM manifest stamps `renamed` on ops that never renamed (`dcim_rename_service.dart`: manifest written with `status: 'renamed'` for all planned rows) | COVERED-BY-PR-#14 (open draft, per-op manifest statuses). Observed while reading the DCIM flow; not re-filed. |
| C-M4 | Plan demotion to a fixpoint (Python + Dart) | Still open as the known follow-up from PR #16's build; not in this track's scope (it is a plan-honesty bug, not a jail escape — a demoted op is skipped, never executed out-of-tree). |

## Verified sound / N/A (with evidence — do not re-litigate)

- **Native SAF renamer: jail is the OS grant + in-tree-by-construction discovery.**
  `SafDiscovery.discover` (`native/vision-android/.../saf/SafDiscovery.kt`) queries
  only the granted tree's children (`buildChildDocumentsUriUsingTree`), skips
  directories (top-level only, no recursion), and builds every document URI from
  the tree URI + provider-returned document IDs. `SafRenameBackend.rename`
  (`native/vision-app/.../renamer/SafRenameBackend.kt:22`) calls
  `DocumentsContract.renameDocument` with a bare new name — it renames in place
  and cannot relocate. `destinationExists` enumerates the tree's children by
  display name. No code path acts on a URI from outside the granted tree: the
  only non-discovery URI construction is undo's fallback
  (`RenamerViewModel.kt:367`, `documentUriForPath(treeUri, row.newPath)`), and
  its input is the app's OWN manifest in app-private `filesDir`
  (`renames_$epoch.csv`, written by `executeLocked`), never a user-imported file
  — there is no manifest-import path on main. A URI outside the grant throws
  `SecurityException` at the provider, which `executePlan`/`undoRows`
  (`RenameExecution.kt`) catch per-op into SKIPPED/ERROR, never a crash.
  SAF has no symlink API, so there is no native analog of MCP-1: a dangling
  symlink is either listed by the provider (then `destinationExists` blocks the
  rename) or not (provider-side behavior, unobservable from app code) — recorded
  as considered-and-rejected, not a finding.
- **Dart enumeration does not follow symlinked dirs.** `LocalRenameAdapter.listEntries`
  and `listMediaSources` (`app/lib/library/media_lister.dart:16`) both pass
  `followLinks: false`. Symlink FILES are classified `isFile: false` and never
  renamed (sound half of MCP-1); only the dangling-destination half escapes.
- **Python non-recursive mode + `rename_min.py`: sound.** `iterdir()`-only, no
  descent, destinations `with_name` of in-tree sources.
- **Read-only vs destructive split holds everywhere.** Python defaults to dry-run
  (`--execute` is `store_true`; `main()` dry-runs without it, and undo dry-runs
  unless `--execute` — verified in `rename_camera_prefixes.py:435-530`). Native
  `execute()` requires a fresh preview (`RenamerViewModel.kt:221-230`, "Run
  Preview first"). Dart `DcimRenameService.roundTrip` always previews first and
  executes only when the caller passes `execute: true` with a non-empty plan.
- **Zero `shell=True`, zero shell interpolation.** `grep -rn "shell\s*=\s*True|
  os.system" --include="*.py"` returns nothing. All `subprocess.run` calls are
  arg-lists with fixed binaries: `["git", "ls-files", "-z"]`
  (`tools/make_reference_manifest.py:38`), `["git", "ls-files", "-z", *args]`
  (`tools/verify_reference.py:38` — the only argv splat, into `git ls-files`,
  which rejects unknown options itself; operator-run dev tool, no shell),
  `[dart, "run", "tool/dump_plan.dart", ...]` with `timeout=120`
  (`tools/parity_probe.py:240`), `[sys.executable, "tools/make_reference_manifest.py",
  "--check"]` (`tests/test_reference_gate.py:37`). Dart: zero `Process.run` /
  `Process.start` / shell hits in `app/lib` and the three packages.
- **Zero secrets.** `grep -rniE "API_KEY|TOKEN|keystore|\.jks|\.pem|secret"`
  over the Python scripts, Dart packages, and native code returns nothing. No
  denylist finding can attach to secrets that do not exist.
- **Zero local HTTP servers.** `grep -rniE "uvicorn|Flask|FastAPI|HttpServer"`
  returns nothing anywhere (`*.py`/`*.dart`/`*.kt`). Pack 5 §5.6 (Bearer
  middleware, 127.0.0.1 binding) has no target: the only HTTP surface is the
  remote cloud-erase endpoint (M3/QAD-2, already filed). Note the QAD-2
  "HttpServer reference" is itself an absence (zero hits in `app/test/`) — this
  track re-verified the zero.
- **De-facto agent interface (the Python CLI) is a sound schema.** `argparse`
  with `--help` on every script (`rename_camera_prefixes.py`,
  `tools/verify_reference.py`, `tools/parity_probe.py` all print usage), F13
  live (empty `--prefixes` → usage error), exit codes 0/1/2 documented in the
  module docstring and honored (`main()` returns 0/1/2), dry-run default, and
  the manifest-path alias guard (`rename_camera_prefixes.py:492-499`). One
  considered-and-rejected micro-gap: the alias guard compares `abspath`, not
  `resolve()` — a manifest path reaching a planned source/destination through a
  symlinked directory component would pass the textual check. Benign as written:
  the manifest is opened `"x"` (exclusive create, refuses to overwrite) and the
  execute TOCTOU guard re-checks the destination, so the bypass can at worst
  leave a stray manifest file, never overwrite media. Not filed.
- **Pack 7 (orchestration) is process, not code — and the repo already matches
  it.** `SESSION_HANDOFF.md` and `blueprints/CURRENT_STATE.md` both exist at the
  repo root — the §7.6 state-file handoff pattern, already in place. No code
  finding.

## Packs 1–3, 6–10 verified N/A (one line each)

- **Pack 1 (architecture/transports):** N/A — no MCP server, so stdio vs
  Streamable HTTP, `initialize` → `tools/list` → `tools/call`, and `mcp.json`
  have no target. The repo's only JSON-RPC surface is none.
- **Pack 2 (FastMCP):** N/A — no server at all, so the §11.1 hand-rolled-stdlib
  correction (vault/chain servers are not FastMCP) does not apply here either;
  there is nothing to migrate.
- **Pack 3 (TS SDK):** N/A — no TypeScript MCP server in any repo today
  (forward-looking only, per notes §10); the `execFile`/Zod discipline has no
  call site here.
- **Pack 6 (hybrid bridges):** N/A — no bridge, no shared service layer, no
  Ollama client, no SSE stream in this repo. The async `job_id` pattern has no
  target; the MP4 export's unbounded await is FFM-3, already filed.
- **Pack 7 (orchestration):** N/A as code — see "Verified sound" (handoff files
  already exist). The Plan → Build → Audit loop is how this audit itself runs.
- **Pack 8 (context/RAG/memory):** N/A as code — no RAG surface, no FTS5,
  no sqlite-vec in this repo; the repo's docs ARE the memory (one canonical
  file per topic, updated in place).
- **Pack 9 (testing MCP servers):** N/A — no MCP server to test, so the
  stdout-purity gate, the in-memory protocol test, and golden tool-selection
  evals have no target. Recorded for any future server: the correct in-memory
  helper is `create_connected_server_and_client_session` from
  `mcp.shared.memory` (§11.2) — the book's `create_in_memory_session` does not
  exist.
- **Pack 10 (decoder):** row 7 (path jail) maps to MCP-1/MCP-2/MCP-3 above; the
  other 14 rows are MCP-server bugs (stdout pollution, esbuild startup,
  `isError` retries, tool consolidation, Bearer binding, async jobs, zombie
  processes, WO scope, context rot, RRF, stdout-purity CI) with no target in a
  repo that has no MCP server.

## Pack 4 spec note (not a finding, no PR plan)

If a renamer MCP tool is ever built for Vision-Engine — no such requirement
exists today and none is proposed here — Pack 4's shape would be: one workflow
tool, `preview_rename` (read-only: plan + collisions, returns counts and the
first 25 planned ops with a `truncated` flag) and one mutating tool,
`execute_rename` (requires the plan ID returned by `preview_rename`, dry-run
unless explicitly confirmed, returns the `{ok, data, truncated, next_cursor}`
envelope); flat arguments (`directory` as a jailed path, `prefixes` as an enum
of `IMG_`/`VID_`, `recursive` as a boolean, no nested objects); errors that
self-heal (`{"ok": false, "error_code": "COLLISION", "message": ...,
"hint": "destination X.jpg already exists; re-run with ...", "valid_ids": [...]}`);
every response capped at 16 KB with row counts instead of full manifests; and
the Pack 5 jail (MCP-2/MCP-3's containment check) enforced in the tool handler,
never in the description. The existing Python CLI already satisfies the
validation half of this (argparse, usage errors, exit codes); what it lacks is
the envelope and the jail.

## Open-PR coverage check

PR #14 (Dart rename integrity) does not cover MCP-1 (verified in its diff — same
`existsSync()` checks, no symlink handling). PR #15 (slideshow) covers the
string-command shape (FFM-2 adjacent) but not MCP-1/MCP-2/MCP-3. PR #16 (native)
touches native files + manifest only; the native manifest is app-private, so no
jail question arises there. PRs #19/#20/#21/#22 are docs-only (handbooks).
