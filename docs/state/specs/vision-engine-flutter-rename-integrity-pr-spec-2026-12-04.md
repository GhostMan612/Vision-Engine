# Vision-Engine Flutter rename-integrity PR — implementation spec

**Status: SPEC ONLY — no code was written, no branch was created, no PR was opened.**
**Reason:** the fresh clone at `~/workspace/ve-pr-dart-rename` tripped an execution-risk
check on the clone output. Per that check (and this project's own precedent — fetched
content that trips the check needs Glenn's go-ahead before it is processed), I did
**not** edit, commit, push, or open a PR in that clone. Everything below was prepared
by plain file viewing only. The parent agent (or a local model) may apply this spec
after Glenn's go-ahead.

**Target:** branch `fix/flutter-rename-integrity`, base main `7aed380`
(`fix(python): dangling-symlink destinations are collisions … (#11)` — verified HEAD
of the fresh clone). DRAFT PR only; never merge from here.
**Audit source:** `~/workspace/your_files/vision-engine-adversarial-audit-2026-12-04.md`
(Flutter B3, B4, M7, M8, M9, M12).
**House rules applied:** genesis header on new files (exact form copied from existing
`.dart` files); no TODO/FIXME/placeholder comments; full code only; commit by explicit
paths only; never force-push; no LICENSE decisions; frozen-reference manifest and
reference-gate tools untouched.

## Files changed (14)

| File | Change |
|---|---|
| `packages/rename_core/lib/src/execution_order.dart` | NEW — B3 port of `_execution_order` |
| `packages/rename_core/lib/rename_core.dart` | export the new file |
| `packages/rename_core/lib/src/plan.dart` | M8 — dirs + empty-result entries join `stayingPaths` |
| `packages/rename_core/lib/src/manifest.dart` | M9 — per-op `statuses` parameter |
| `app/lib/adapters/local_rename_adapter.dart` | B3 — execute in `executionOrder`; M9 — `OpOutcome`/`outcomes`, undo skips non-`renamed` rows |
| `app/lib/features/rename/dcim_rename_service.dart` | B4 — missing destination counts as failed, honest `byteProofOk`, manifest with per-op statuses; M7 — `recursive` setting |
| `app/lib/features/rename/rename_screen.dart` | M9 — manifest written with per-op statuses |
| `app/lib/features/rename/dcim_screen.dart` | M7 — settings injected; M12 — try/catch/finally |
| `app/lib/main.dart` | M7 — `DcimScreen(settings: boot.settings)` |
| `packages/rename_core/test/execution_order_test.dart` | NEW — B3 tests |
| `packages/rename_core/test/plan_test.dart` | M8 tests |
| `packages/rename_core/test/manifest_test.dart` | M9 test |
| `app/test/rename_flow_test.dart` | B3 chain test + M9 manifest-truth test |
| `app/test/dcim_rename_service_test.dart` | B3/B4/M7 service tests |

---

## 1. B3 — `execution_order.dart` (NEW FILE, full contents)

Port of Python `rename_camera_prefixes.py::_execution_order` and Kotlin
`ExecutionOrder.kt`, same semantics: an op whose destination is another op's
source runs AFTER that op; stripped names are strictly shorter than sources so
no cycles can exist from `buildPlan` output; anything left over is reported as
cyclic rather than hung on. Ready ops are sorted by old name, then source path
(the path tiebreak only matters for same-name files in different folders under
`--recursive`; Python/Kotlin sort by old name only and rely on stable sort).

```dart
// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'model.dart';

class ExecutionOrder {
  const ExecutionOrder(this.ordered, this.cyclic);

  final List<RenameOp> ordered;
  final List<RenameOp> cyclic;
}

// Order planned renames so chains resolve instead of half-failing.
// An op whose destination is another op's source runs AFTER that op:
// VID_a.jpg -> a.jpg must execute before IMG_VID_a.jpg -> VID_a.jpg,
// or the second rename hits the "target exists" guard and is skipped.
// Returns ordered ops plus any leftovers. Stripped names are strictly
// shorter than sources, so no cycles can exist from buildPlan output;
// anything left over is reported as cyclic rather than hung on.
ExecutionOrder executionOrder(List<RenameOp> ops) {
  final List<RenameOp> pending = List<RenameOp>.of(ops);
  final List<RenameOp> ordered = <RenameOp>[];
  while (pending.isNotEmpty) {
    final Set<String> sources =
        pending.map((RenameOp op) => op.srcPath).toSet();
    final List<RenameOp> ready = pending
        .where((RenameOp op) => !sources.contains(op.dstPath))
        .toList();
    ready.sort((RenameOp a, RenameOp b) {
      final int byName = a.oldName.compareTo(b.oldName);
      if (byName != 0) {
        return byName;
      }
      return a.srcPath.compareTo(b.srcPath);
    });
    if (ready.isEmpty) {
      break;
    }
    ordered.addAll(ready);
    for (final RenameOp op in ready) {
      pending.remove(op);
    }
  }
  return ExecutionOrder(ordered, pending);
}
```

## 2. `rename_core.dart` — add the export (alphabetical order)

Old:
```dart
export 'src/manifest.dart';
```
New:
```dart
export 'src/execution_order.dart';
export 'src/manifest.dart';
```

## 3. M8 — `plan.dart`: directories and empty-result entries join `stayingPaths`

Old (directory branch):
```dart
    if (entry.isDir) {
      report.skippedIsDir += 1;
      continue;
    }
```
New:
```dart
    if (entry.isDir) {
      stayingPaths.add(entry.path);
      report.skippedIsDir += 1;
      continue;
    }
```

Old (empty-result branch):
```dart
    } else if (stripped.isEmpty) {
      report.skippedEmptyResult += 1;
    } else {
```
New:
```dart
    } else if (stripped.isEmpty) {
      stayingPaths.add(entry.path);
      report.skippedEmptyResult += 1;
    } else {
```

Why this is safe: `stayingPaths` holds full paths, so a directory (or an
`IMG_`-named file) only blocks a candidate whose destination is exactly that
path — the same directory a candidate would crash into at execute time. In
`LocalRenameAdapter.preview`, `existingPaths` is built from files only, so
directories are never in it; that is exactly why the plan-time check has to
come from `stayingPaths`.

## 4. M9 — `manifest.dart`: per-op statuses

Old signature:
```dart
String manifestToCsv(
  List<RenameOp> ops, {
  Map<String, String> contentUris = const <String, String>{},
  String status = 'planned',
}) {
```
New signature (only the signature and one row line change):
```dart
String manifestToCsv(
  List<RenameOp> ops, {
  Map<String, String> contentUris = const <String, String>{},
  String status = 'planned',
  Map<String, String> statuses = const <String, String>{},
}) {
```
Row line old:
```dart
      _escape(status),
```
Row line new:
```dart
      _escape(statuses[op.srcPath] ?? status),
```
`statuses` is keyed by `op.srcPath` (unique per plan). The `status` parameter
stays as the fallback for ops with no recorded outcome. Existing callers
(`storage_probe.dart`, existing tests) keep working unchanged.

## 5. B3 + M9 — `local_rename_adapter.dart`

### 5a. `OpOutcome` + `ExecuteResult.outcomes` (replace the `ExecuteResult` class)

Old:
```dart
class ExecuteResult {
  const ExecuteResult({
    required this.renamed,
    required this.skipped,
    required this.errors,
  });

  final int renamed;
  final int skipped;
  final List<String> errors;
}
```
New:
```dart
// Per-op execution status: 'renamed', 'skipped', or 'failed'. Every planned
// op gets exactly one outcome: executionOrder partitions the plan into
// ordered + cyclic, and each ordered op records its result below.
class OpOutcome {
  const OpOutcome(this.op, this.status);

  final RenameOp op;
  final String status;
}

class ExecuteResult {
  const ExecuteResult({
    required this.renamed,
    required this.skipped,
    required this.errors,
    required this.outcomes,
  });

  final int renamed;
  final int skipped;
  final List<String> errors;
  final List<OpOutcome> outcomes;

  Map<String, String> get statuses => <String, String>{
        for (final OpOutcome outcome in outcomes)
          outcome.op.srcPath: outcome.status,
      };
}
```
`ExecuteResult` has exactly one construction site (`execute` below); no other
file constructs it (verified: tests only read its fields).

### 5b. `execute` — replace the whole method

Old:
```dart
  ExecuteResult execute(RenameReport report) {
    int renamed = 0;
    int skipped = 0;
    final List<String> errors = <String>[];
    for (final RenameOp op in report.planned) {
      if (File(op.dstPath).existsSync()) {
        report.skippedCollision.add(
          'SKIP (appeared during run): '
          '${op.oldName} -> ${op.newName} (target exists)',
        );
        skipped += 1;
        continue;
      }
      try {
        File(op.srcPath).renameSync(op.dstPath);
        renamed += 1;
      } on FileSystemException catch (e) {
        errors.add('ERROR: ${op.oldName} -> ${op.newName}: ${e.message}');
      }
    }
    return ExecuteResult(renamed: renamed, skipped: skipped, errors: errors);
  }
```
New:
```dart
  ExecuteResult execute(RenameReport report) {
    int renamed = 0;
    int skipped = 0;
    final List<String> errors = <String>[];
    final List<OpOutcome> outcomes = <OpOutcome>[];
    final ExecutionOrder order = executionOrder(report.planned);
    for (final RenameOp op in order.cyclic) {
      errors.add(
        'ERROR: rename cycle, skipped: ${op.oldName} -> ${op.newName}',
      );
      outcomes.add(OpOutcome(op, 'failed'));
    }
    for (final RenameOp op in order.ordered) {
      if (File(op.dstPath).existsSync()) {
        report.skippedCollision.add(
          'SKIP (appeared during run): '
          '${op.oldName} -> ${op.newName} (target exists)',
        );
        skipped += 1;
        outcomes.add(OpOutcome(op, 'skipped'));
        continue;
      }
      try {
        File(op.srcPath).renameSync(op.dstPath);
        renamed += 1;
        outcomes.add(OpOutcome(op, 'renamed'));
      } on FileSystemException catch (e) {
        errors.add('ERROR: ${op.oldName} -> ${op.newName}: ${e.message}');
        outcomes.add(OpOutcome(op, 'failed'));
      }
    }
    return ExecuteResult(
      renamed: renamed,
      skipped: skipped,
      errors: errors,
      outcomes: outcomes,
    );
  }
```
Notes: the TOCTOU guard stays per-op at its turn, so a chain op's destination
is free by the time it runs (the op that owned it already moved away). The
existing test `execute re-checks targets that appear mid-run` still passes:
one op, renamed 0, skipped 1, `plan.collisionCount` 1. `executionOrder` comes
from the existing `package:rename_core/rename_core.dart` import; no new
import is needed.

### 5c. `undoRows` — skip rows that were never a completed rename

Insert at the top of the `for` loop, before `final File src = File(row.newPath);`:
```dart
    for (final ManifestRow row in undoOrder(rows)) {
      if (row.status.isNotEmpty && row.status != 'renamed') {
        skipped += 1;
        errors.add(
          'SKIP (not a completed rename): '
          '${row.newName} (status=${row.status})',
        );
        continue;
      }
```
The `status.isNotEmpty` guard mirrors Python `undo_from_manifest`
(`if row.get("status") and row["status"] != "renamed"`): manifests written
before per-op statuses existed carry an empty status and are treated as
renamed, as before. This is what stops Undo from chasing paths that never
existed (B4).

## 6. B4 + M7 — `dcim_rename_service.dart`

### 6a. `byteProofOk` (line ~34)

Old:
```dart
  bool get byteProofOk => toRename > 0 && byteProofFailed == 0;
```
New:
```dart
  bool get byteProofOk =>
      toRename > 0 && byteProofPassed == toRename && byteProofFailed == 0;
```
An all-missing run used to report OK (`passed == 0`, `failed == 0`). Now the
proof must account for every planned op.

### 6b. Constructor — add `recursive` (M7)

Old:
```dart
class DcimRenameService {
  const DcimRenameService(
    this.directory, {
    this.prefixes = const <String>['IMG_', 'VID_'],
    this.caseSensitive = true,
  });

  final Directory directory;
  final List<String> prefixes;
  final bool caseSensitive;
```
New:
```dart
class DcimRenameService {
  const DcimRenameService(
    this.directory, {
    this.prefixes = const <String>['IMG_', 'VID_'],
    this.caseSensitive = true,
    this.recursive = false,
  });

  final Directory directory;
  final List<String> prefixes;
  final bool caseSensitive;
  final bool recursive;
```
Defaults preserve existing behaviour, so the existing tests
(`DcimRenameService(dir)`) compile unchanged.

### 6c. `preview()` and `roundTrip()` — use the `recursive` field

Old (both methods):
```dart
      recursive: false,
```
New (both methods):
```dart
      recursive: recursive,
```

### 6d. `roundTrip()` proof loop — a missing destination counts as failed

Old:
```dart
    for (final RenameOp op in plan.planned) {
      final File dst = File(op.dstPath);
      if (!dst.existsSync()) {
        continue;
      }
```
New:
```dart
    for (final RenameOp op in plan.planned) {
      final File dst = File(op.dstPath);
      if (!dst.existsSync()) {
        failed += 1;
        continue;
      }
```

### 6e. `roundTrip()` manifest — per-op statuses, honest fallback

Old:
```dart
    File(manifestPath).writeAsStringSync(
      manifestToCsv(plan.planned, status: 'renamed'),
    );
```
New:
```dart
    File(manifestPath).writeAsStringSync(
      manifestToCsv(
        plan.planned,
        statuses: result.statuses,
        status: 'skipped',
      ),
    );
```
The fallback is `'skipped'`, not `'renamed'`: an op with no recorded outcome
did not rename, and the manifest must not claim otherwise. (Every planned op
does get an outcome from `execute`, so the fallback is a backstop, not a
live path.)

### 6f. `undo()` — proof only over rows that were actually renamed

Old:
```dart
  Future<DcimProof> undo(String manifestPath) async {
    final List<ManifestRow> rows =
        parseManifestCsv(File(manifestPath).readAsStringSync());
    final Map<String, int> before = <String, int>{};
    for (final ManifestRow row in rows) {
      final File src = File(row.newPath);
      if (src.existsSync()) {
        before[row.originalPath] = await _fnv1a(src);
      }
    }
    final UndoResult result =
        LocalRenameAdapter(directory).undoRows(rows);
    int passed = 0;
    int failed = 0;
    for (final ManifestRow row in rows) {
      final File restored = File(row.originalPath);
      if (!restored.existsSync()) {
        continue;
      }
      final int? expected = before[row.originalPath];
      if (expected != null && await _fnv1a(restored) == expected) {
        passed += 1;
      } else {
        failed += 1;
      }
    }
    return DcimProof(
      scanned: rows.length,
      toRename: rows.length,
```
New:
```dart
  Future<DcimProof> undo(String manifestPath) async {
    final List<ManifestRow> rows =
        parseManifestCsv(File(manifestPath).readAsStringSync());
    final List<ManifestRow> renamedRows = rows
        .where(
          (ManifestRow row) => row.status.isEmpty || row.status == 'renamed',
        )
        .toList();
    final Map<String, int> before = <String, int>{};
    for (final ManifestRow row in renamedRows) {
      final File src = File(row.newPath);
      if (src.existsSync()) {
        before[row.originalPath] = await _fnv1a(src);
      }
    }
    final UndoResult result =
        LocalRenameAdapter(directory).undoRows(rows);
    int passed = 0;
    int failed = 0;
    for (final ManifestRow row in renamedRows) {
      final File restored = File(row.originalPath);
      if (!restored.existsSync()) {
        failed += 1;
        continue;
      }
      final int? expected = before[row.originalPath];
      if (expected != null && await _fnv1a(restored) == expected) {
        passed += 1;
      } else {
        failed += 1;
      }
    }
    return DcimProof(
      scanned: rows.length,
      toRename: renamedRows.length,
```
A skipped/failed row was never renamed, so there is nothing to prove for it;
counting it in the proof would force `byteProofOk` false on an undo that
correctly restored everything that was renamed. `undoRows` still receives the
full row list and skips non-`renamed` rows itself (§5c), so the counts stay
consistent. The empty-status clause treats pre-status manifests as renamed,
as before.

## 7. M9 — `rename_screen.dart`: manifest with per-op statuses

Old:
```dart
    File(path).writeAsStringSync(
      manifestToCsv(plan.planned, status: 'renamed'),
    );
```
New:
```dart
    File(path).writeAsStringSync(
      manifestToCsv(plan.planned, statuses: result.statuses, status: 'skipped'),
    );
```
Same honest-fallback reasoning as §6e.

## 8. M7 + M12 — `dcim_screen.dart`

### 8a. Constructor — settings injected (M7)

Old:
```dart
import 'dcim_rename_service.dart';

class DcimScreen extends StatefulWidget {
  const DcimScreen({super.key});

  @override
  State<DcimScreen> createState() => _DcimScreenState();
}
```
New:
```dart
import '../../settings_store.dart';
import 'dcim_rename_service.dart';

class DcimScreen extends StatefulWidget {
  const DcimScreen({super.key, required this.settings});

  final SettingsStore settings;

  @override
  State<DcimScreen> createState() => _DcimScreenState();
}
```

### 8b. `_service()` — settings threaded through (M7)

Old:
```dart
    return DcimRenameService(Directory(_folder));
```
New:
```dart
    return DcimRenameService(
      Directory(_folder),
      prefixes: widget.settings.prefixes,
      caseSensitive: widget.settings.caseSensitive,
      recursive: widget.settings.recursive,
    );
```

### 8c. `_execute()` — try/catch/finally (M12)

Old:
```dart
  Future<void> _execute() async {
    final DcimRenameService? service = _service();
    if (service == null || _running) {
      return;
    }
    setState(() => _running = true);
    final DcimProof proof = await service.roundTrip(execute: true);
    if (!mounted) {
      return;
    }
    setState(() {
      _running = false;
      _proof = proof;
      _log = 'EXECUTE renamed=${proof.renamed}/${proof.toRename} '
          'skipped=${proof.skipped} errors=${proof.errors} '
          'byteProof=${proof.byteProofPassed}passed/'
          '${proof.byteProofFailed}failed';
    });
  }
```
New (mirrors `ManipScreen._run`'s try/catch/finally shape):
```dart
  Future<void> _execute() async {
    final DcimRenameService? service = _service();
    if (service == null || _running) {
      return;
    }
    setState(() => _running = true);
    try {
      final DcimProof proof = await service.roundTrip(execute: true);
      if (!mounted) {
        return;
      }
      setState(() {
        _proof = proof;
        _log = 'EXECUTE renamed=${proof.renamed}/${proof.toRename} '
            'skipped=${proof.skipped} errors=${proof.errors} '
            'byteProof=${proof.byteProofPassed}passed/'
            '${proof.byteProofFailed}failed';
      });
    } catch (e) {
      if (!mounted) {
        return;
      }
      setState(() {
        _log = 'EXECUTE failed: $e';
      });
    } finally {
      if (mounted) {
        setState(() => _running = false);
      }
    }
  }
```
The `_running = false` moves out of the success `setState` into `finally`,
so a throw (or an early return after disposal) can no longer leave the
buttons dead. The `mounted` guard in `finally` is the one deliberate
difference from `ManipScreen._run`: `setState` after dispose throws, and
`finally` runs on the disposed path too.

### 8d. `_undo()` — same shape (M12)

Old:
```dart
  Future<void> _undo() async {
    final DcimRenameService? service = _service();
    final String? manifest = _proof?.manifestPath;
    if (service == null || manifest == null || manifest.isEmpty || _running) {
      setState(() => _log = 'No manifest yet — Execute a rename first.');
      return;
    }
    setState(() => _running = true);
    final DcimProof proof = await service.undo(manifest);
    if (!mounted) {
      return;
    }
    setState(() {
      _running = false;
      _proof = proof;
      _log = 'UNDO restored=${proof.undone} skipped=${proof.skipped} '
          'errors=${proof.errors} '
          'byteProof=${proof.byteProofPassed}passed/'
          '${proof.byteProofFailed}failed';
    });
  }
```
New:
```dart
  Future<void> _undo() async {
    final DcimRenameService? service = _service();
    final String? manifest = _proof?.manifestPath;
    if (service == null || manifest == null || manifest.isEmpty || _running) {
      setState(() => _log = 'No manifest yet — Execute a rename first.');
      return;
    }
    setState(() => _running = true);
    try {
      final DcimProof proof = await service.undo(manifest);
      if (!mounted) {
        return;
      }
      setState(() {
        _proof = proof;
        _log = 'UNDO restored=${proof.undone} skipped=${proof.skipped} '
            'errors=${proof.errors} '
            'byteProof=${proof.byteProofPassed}passed/'
            '${proof.byteProofFailed}failed';
      });
    } catch (e) {
      if (!mounted) {
        return;
      }
      setState(() {
        _log = 'UNDO failed: $e';
      });
    } finally {
      if (mounted) {
        setState(() => _running = false);
      }
    }
  }
```

## 9. M7 — `main.dart`: wire settings into the DCIM tab

Old:
```dart
      const DcimScreen(),
```
New:
```dart
      DcimScreen(settings: boot.settings),
```
`DcimScreen` is the only other construction site (verified: `widget_test.dart`
does not construct it). `EraseScreen` already takes `settings: boot.settings`
the same way; this matches that pattern.

## 10. `storage_probe.dart` — deliberately UNCHANGED (M7 sub-point, decided)

The audit lists `storage_probe.dart:75,163` hardcoding `defaultPrefixes` under
M7. Do not change it in this PR: the probe is a controlled diagnostic whose
fixture seeds are `IMG_probe_a.jpg` / `VID_probe_b.mp4` by construction, and
it asserts the plan is exactly 2. Threading user settings through it would
make the probe fail (or lie) whenever the user's prefixes differ from the
seeds. Its `defaultPrefixes` matches its own fixture, not a user preference.
If Glenn wants the probe to run under custom prefixes, the seeds must change
with it — a separate, deliberate change, not a settings-threading fix.

---

## 11. Tests

### 11a. `packages/rename_core/test/execution_order_test.dart` (NEW FILE, full contents)

```dart
// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'package:rename_core/rename_core.dart';
import 'package:test/test.dart';

void main() {
  group('executionOrder', () {
    test('chain pair runs the inner rename first', () {
      final ExecutionOrder order = executionOrder(<RenameOp>[
        const RenameOp(srcPath: '/t/IMG_VID_a.jpg', dstPath: '/t/VID_a.jpg'),
        const RenameOp(srcPath: '/t/VID_a.jpg', dstPath: '/t/a.jpg'),
      ]);
      expect(
        order.ordered.map((RenameOp op) => op.oldName),
        <String>['VID_a.jpg', 'IMG_VID_a.jpg'],
      );
      expect(order.cyclic, isEmpty);
    });

    test('three-op chain resolves in dependency order', () {
      final ExecutionOrder order = executionOrder(<RenameOp>[
        const RenameOp(
          srcPath: '/t/IMG_VID_VID_a.jpg',
          dstPath: '/t/VID_VID_a.jpg',
        ),
        const RenameOp(srcPath: '/t/IMG_VID_a.jpg', dstPath: '/t/VID_a.jpg'),
        const RenameOp(srcPath: '/t/VID_a.jpg', dstPath: '/t/a.jpg'),
      ]);
      expect(
        order.ordered.map((RenameOp op) => op.oldName),
        <String>['IMG_VID_VID_a.jpg', 'VID_a.jpg', 'IMG_VID_a.jpg'],
      );
      expect(order.cyclic, isEmpty);
    });

    test('unrelated ops keep deterministic name order', () {
      final ExecutionOrder order = executionOrder(<RenameOp>[
        const RenameOp(srcPath: '/t/IMG_b.jpg', dstPath: '/t/b.jpg'),
        const RenameOp(srcPath: '/t/IMG_a.jpg', dstPath: '/t/a.jpg'),
      ]);
      expect(
        order.ordered.map((RenameOp op) => op.oldName),
        <String>['IMG_a.jpg', 'IMG_b.jpg'],
      );
      expect(order.cyclic, isEmpty);
    });

    test('cyclic leftovers are reported, never hung on', () {
      final ExecutionOrder order = executionOrder(<RenameOp>[
        const RenameOp(srcPath: '/t/a.jpg', dstPath: '/t/b.jpg'),
        const RenameOp(srcPath: '/t/b.jpg', dstPath: '/t/a.jpg'),
      ]);
      expect(order.ordered, isEmpty);
      expect(order.cyclic.length, 2);
    });

    test('empty input orders nothing', () {
      final ExecutionOrder order = executionOrder(<RenameOp>[]);
      expect(order.ordered, isEmpty);
      expect(order.cyclic, isEmpty);
    });
  });
}
```

Trace check for the three-op test: sources are
`{/t/IMG_VID_VID_a.jpg, /t/IMG_VID_a.jpg, /t/VID_a.jpg}`. Round 1 ready:
`IMG_VID_VID_a.jpg -> VID_VID_a.jpg` (destination not a source) and
`VID_a.jpg -> a.jpg` (destination not a source); `IMG_VID_a.jpg -> VID_a.jpg`
waits because its destination is still a source. Round 2: only
`IMG_VID_a.jpg -> VID_a.jpg` remains and its destination is now free.
Execution order `[IMG_VID_VID_a.jpg, VID_a.jpg, IMG_VID_a.jpg]` is correct:
each rename lands on a free name.

### 11b. `packages/rename_core/test/plan_test.dart` — M8 tests (append to the group)

```dart
    test('candidate whose stripped name equals a directory is a collision', () {
      final RenameReport report = buildPlan(
        entries: <RenameEntry>[
          file('/t/IMG_a.jpg', 'IMG_a.jpg'),
          const RenameEntry(path: '/t/a.jpg', name: 'a.jpg', isDir: true),
        ],
        existingPaths: <String>{'/t/IMG_a.jpg'},
      );
      expect(report.planned, isEmpty);
      expect(report.skippedIsDir, 1);
      expect(
        report.skippedCollision,
        <String>['IMG_a.jpg -> a.jpg (target exists)'],
      );
    });

    test('empty-result entries stay and block their own name', () {
      final RenameReport report = buildPlan(
        entries: <RenameEntry>[
          file('/t/IMG_IMG_', 'IMG_IMG_'),
          file('/t/IMG_', 'IMG_'),
        ],
        existingPaths: <String>{'/t/IMG_IMG_'},
      );
      expect(report.planned, isEmpty);
      expect(report.skippedEmptyResult, 1);
      expect(
        report.skippedCollision,
        <String>['IMG_IMG_ -> IMG_ (target exists)'],
      );
    });
```

Note: `existingPaths` deliberately omits the directory / the empty-result
file in both tests — that is the production shape (`LocalRenameAdapter.preview`
builds `existingPaths` from files only), and it proves the collision is
caught by `stayingPaths`, not by the on-disk check.

### 11c. `packages/rename_core/test/manifest_test.dart` — M9 test (append to the group)

```dart
    test('per-op statuses override the batch status', () {
      final List<RenameOp> ops = <RenameOp>[
        const RenameOp(srcPath: '/t/IMG_a.jpg', dstPath: '/t/a.jpg'),
        const RenameOp(srcPath: '/t/IMG_b.jpg', dstPath: '/t/b.jpg'),
      ];
      final String csv = manifestToCsv(
        ops,
        status: 'skipped',
        statuses: <String, String>{'/t/IMG_a.jpg': 'renamed'},
      );
      final List<ManifestRow> rows = parseManifestCsv(csv);
      expect(rows.length, 2);
      expect(rows[0].status, 'renamed');
      expect(rows[1].status, 'skipped');
    });
```

### 11d. `app/test/rename_flow_test.dart` — B3 chain test + M9 manifest-truth test (append)

```dart
  test('chained renames both execute and preserve bytes', () {
    final Directory dir = Directory.systemTemp.createTempSync('ve-chain-');
    try {
      File('${dir.path}${Platform.pathSeparator}IMG_VID_a.jpg')
          .writeAsBytesSync(<int>[1, 2]);
      File('${dir.path}${Platform.pathSeparator}VID_a.jpg')
          .writeAsBytesSync(<int>[3, 4, 5]);
      final LocalRenameAdapter adapter = LocalRenameAdapter(dir);
      final RenameReport plan = adapter.preview(
        prefixes: defaultPrefixes,
        caseSensitive: true,
        recursive: false,
      );
      expect(plan.toRename, 2);
      final ExecuteResult result = adapter.execute(plan);
      expect(result.renamed, 2);
      expect(result.errors, isEmpty);
      expect(_names(dir), <String>['VID_a.jpg', 'a.jpg']);
      expect(
        File('${dir.path}${Platform.pathSeparator}VID_a.jpg')
            .readAsBytesSync(),
        <int>[1, 2],
      );
      expect(
        File('${dir.path}${Platform.pathSeparator}a.jpg').readAsBytesSync(),
        <int>[3, 4, 5],
      );
      final String csv = manifestToCsv(
        plan.planned,
        statuses: result.statuses,
        status: 'skipped',
      );
      final List<ManifestRow> rows = parseManifestCsv(csv);
      expect(rows.length, 2);
      expect(rows.every((ManifestRow r) => r.status == 'renamed'), isTrue);
    } finally {
      dir.deleteSync(recursive: true);
    }
  });

  test('manifest records per-op status and undo skips non-renamed rows', () {
    final Directory dir = Directory.systemTemp.createTempSync('ve-manifest-');
    try {
      File('${dir.path}${Platform.pathSeparator}IMG_a.jpg')
          .writeAsBytesSync(<int>[1, 2, 3]);
      File('${dir.path}${Platform.pathSeparator}IMG_b.jpg')
          .writeAsBytesSync(<int>[4, 5]);
      final LocalRenameAdapter adapter = LocalRenameAdapter(dir);
      final RenameReport plan = adapter.preview(
        prefixes: defaultPrefixes,
        caseSensitive: true,
        recursive: false,
      );
      expect(plan.toRename, 2);
      File('${dir.path}${Platform.pathSeparator}b.jpg')
          .writeAsBytesSync(<int>[0]);
      final ExecuteResult result = adapter.execute(plan);
      expect(result.renamed, 1);
      expect(result.skipped, 1);
      final String csv = manifestToCsv(
        plan.planned,
        statuses: result.statuses,
        status: 'skipped',
      );
      final List<ManifestRow> rows = parseManifestCsv(csv);
      expect(rows.length, 2);
      expect(
        rows.map((ManifestRow r) => r.status).toSet(),
        <String>{'renamed', 'skipped'},
      );
      final UndoResult undo = adapter.undoRows(rows);
      expect(undo.restored, 1);
      expect(undo.skipped, 1);
      expect(
        File('${dir.path}${Platform.pathSeparator}IMG_a.jpg').existsSync(),
        isTrue,
      );
      expect(
        File('${dir.path}${Platform.pathSeparator}b.jpg').existsSync(),
        isTrue,
      );
    } finally {
      dir.deleteSync(recursive: true);
    }
  });
```

The chain test deliberately does **not** assert undo of the chain: Dart
`undoOrder` is still plain reversal, which restores only 1 of 2 chain rows —
the same bug Python fixed in PR #1 with dependency-ordered undo. That port
is out of this PR's scope; see "Follow-up found" below. The existing
non-chain round-trip test already covers undo for the non-chain case.

### 11e. `app/test/dcim_rename_service_test.dart` — B3/B4/M7 service tests (append)

Add the import at the top:
```dart
import 'package:rename_core/rename_core.dart';
```

Append these tests (existing `try/finally` temp-dir pattern, existing
`DcimRenameService(dir)` construction still compiles unchanged):

```dart
  test('chained renames both execute with byte proof', () async {
    final Directory dir = await Directory.systemTemp.createTemp('ve-dcim-chain-');
    try {
      final List<int> first = <int>[1, 2];
      final List<int> second = <int>[3, 4, 5];
      await File('${dir.path}${Platform.pathSeparator}IMG_VID_a.jpg')
          .writeAsBytes(first);
      await File('${dir.path}${Platform.pathSeparator}VID_a.jpg')
          .writeAsBytes(second);
      final DcimRenameService service = DcimRenameService(dir);
      final DcimProof done = await service.roundTrip(execute: true);
      expect(done.renamed, 2);
      expect(done.byteProofOk, isTrue);
      expect(done.byteProofPassed, 2);
      expect(done.byteProofFailed, 0);
      expect(
        await File('${dir.path}${Platform.pathSeparator}VID_a.jpg')
            .readAsBytes(),
        first,
      );
      expect(
        await File('${dir.path}${Platform.pathSeparator}a.jpg').readAsBytes(),
        second,
      );
      final List<ManifestRow> rows = parseManifestCsv(
        File(done.manifestPath).readAsStringSync(),
      );
      expect(rows.length, 2);
      expect(rows.every((ManifestRow r) => r.status == 'renamed'), isTrue);
    } finally {
      await dir.delete(recursive: true);
    }
  });

  test('undo counts a missing restored file as failed', () async {
    final Directory dir =
        await Directory.systemTemp.createTemp('ve-dcim-missing-');
    try {
      final List<int> payload = <int>[7, 8, 9];
      final File source =
          File('${dir.path}${Platform.pathSeparator}IMG_a.jpg');
      await source.writeAsBytes(payload);
      final DcimRenameService service = DcimRenameService(dir);
      final DcimProof done = await service.roundTrip(execute: true);
      expect(done.renamed, 1);
      expect(done.byteProofOk, isTrue);
      await File('${dir.path}${Platform.pathSeparator}a.jpg').delete();
      final DcimProof undone = await service.undo(done.manifestPath);
      expect(undone.undone, 0);
      expect(undone.byteProofFailed, 1);
      expect(undone.byteProofOk, isFalse);
    } finally {
      await dir.delete(recursive: true);
    }
  });

  test('service honors custom prefixes and recursive settings', () async {
    final Directory dir =
        await Directory.systemTemp.createTemp('ve-dcim-settings-');
    try {
      await File('${dir.path}${Platform.pathSeparator}PIC_a.jpg')
          .writeAsBytes(<int>[1]);
      await File('${dir.path}${Platform.pathSeparator}IMG_b.jpg')
          .writeAsBytes(<int>[2]);
      final Directory sub =
          Directory('${dir.path}${Platform.pathSeparator}sub');
      await sub.create();
      await File('${sub.path}${Platform.pathSeparator}PIC_c.jpg')
          .writeAsBytes(<int>[3]);
      final DcimRenameService custom = DcimRenameService(
        dir,
        prefixes: <String>['PIC_'],
        caseSensitive: true,
        recursive: true,
      );
      final RenameReport plan = custom.preview();
      expect(
        plan.planned.map((RenameOp op) => op.oldName).toList(),
        <String>['PIC_a.jpg', 'PIC_c.jpg'],
      );
      final DcimRenameService defaults = DcimRenameService(dir);
      expect(
        defaults.preview().planned.map((RenameOp op) => op.oldName).toList(),
        <String>['IMG_b.jpg'],
      );
    } finally {
      await dir.delete(recursive: true);
    }
  });
```

The service chain test also deliberately does **not** call `undo` (see §11d:
chain undo needs the dependency-ordered undo port, follow-up below).

---

## 12. PR body (verbatim, for `gh pr create --draft`)

```markdown
## fix(flutter): rename ordering + manifest/proof integrity (DRAFT)

**Branch:** `fix/flutter-rename-integrity` · **Base:** main `7aed380` · **Head:** <SHA>

From the adversarial deep-audit of 4 Dec 2026 (Flutter track). Fixes B3, B4,
M7, M8, M9, M12 — rename ordering, manifest/proof truth, DCIM settings, and
the DCIM screen's stuck-running state.

### B3 (BLOCKER) — chained renames half-failed in Dart

`plan.dart` sorted by old name only and `LocalRenameAdapter.execute` ran
ops in that order, skipping on a TOCTOU collision with no retry — so
`IMG_VID_a.jpg -> VID_a.jpg` ran before `VID_a.jpg -> a.jpg` freed the name,
and 1 of 2 chained renames failed. Python (`_execution_order`) and Kotlin
(`ExecutionOrder.kt`) both fixed this exact bug; Dart never ported it.
Fix: new `packages/rename_core/lib/src/execution_order.dart`, a faithful port
(op whose destination is another op's source runs after that op; no cycles
can exist from `buildPlan` output; leftovers reported as cyclic), wired into
`LocalRenameAdapter.execute`. Cyclic ops are recorded as `failed` outcomes,
not silently dropped. Tests mirror the Python chain tests
(`IMG_VID_a.jpg` + `VID_a.jpg` → both rename, bytes preserved), plus a
three-op chain and a hand-built cycle case.

### B4 (BLOCKER) — byte-proof and manifest lied

`DcimRenameService.roundTrip`: a missing destination `continue`d out of the
proof loop — dropped from BOTH passed and failed counts — and
`byteProofOk` never checked `passed`, so an all-missing run reported OK.
The manifest was stamped `status: 'renamed'` for ALL planned ops, and
`RenameScreen` did the same, so Undo chased paths that never existed.
Fix: a missing destination counts as `failed`; `byteProofOk` is now
`toRename > 0 && passed == toRename && failed == 0` (same gate in the undo
proof, over actually-renamed rows only); manifests carry per-op statuses (§M9).

### M9 — manifest has per-op status

`manifestToCsv` gains a `statuses` map (keyed by source path) that overrides
the batch `status` per row; `ExecuteResult` gains `outcomes` (one
`OpOutcome(op, 'renamed' | 'skipped' | 'failed')` per planned op) and a
`statuses` getter. Both manifest writers (`RenameScreen`, `DcimRenameService`)
now pass `result.statuses` with a `'skipped'` fallback — an op with no
recorded outcome did not rename and must not be stamped as if it did.
`LocalRenameAdapter.undoRows` skips rows whose status is non-empty and not
`'renamed'` (empty status = pre-status manifest, treated as renamed, as
before). This mirrors Python `write_manifest` / `undo_from_manifest`.

Reconciliation note (deliberate): B4's wording says "manifest rows only for
actually-renamed ops", M9 says each row carries its own status. I followed
the canonical Python shape — ALL planned ops listed, each with its true
status, and Undo acting only on `renamed` rows — because it preserves the
audit trail of skipped/failed ops while giving Undo exactly the same
guarantee (it only ever restores rows that actually renamed). If Glenn
prefers rows for non-renamed ops dropped from the file instead, that is a
one-line change at the two manifest write sites.

### M8 — `buildPlan` missed directory destinations

Directories `continue`d before entering `stayingPaths`, so a candidate whose
stripped name equalled an existing directory was planned and then
`File.renameSync` threw at execute. Fix: directory entries and
empty-result entries (`IMG_` → ``) join `stayingPaths`, so the collision is
caught at plan time. Full paths only, so the recursive-mode false-positive
shape from PR #11 cannot recur.

### M7 — settings honoured by only 1 of 3 rename entry points

`SettingsStore` was read by `RenameScreen` only; `DcimRenameService`
hardcoded `prefixes = ['IMG_', 'VID_']`, `caseSensitive = true`,
`recursive: false`, and `DcimScreen` was `const` with no settings — so the
DCIM tab (real camera folders) silently used defaults. Fix: `DcimScreen`
takes `required this.settings` (same pattern as `RenameScreen` /
`EraseScreen`), `DcimRenameService` takes `prefixes` / `caseSensitive` /
`recursive` from it, `main.dart` wires `DcimScreen(settings: boot.settings)`.
Service defaults are unchanged, so existing direct constructions keep
working. `storage_probe.dart` is deliberately unchanged: its
`defaultPrefixes` match its own fixture seeds (`IMG_probe_a.jpg` /
`VID_probe_b.mp4`) and it asserts a plan of exactly 2 — threading user
settings through it would break the probe by design.

### M12 — `DcimScreen` `_execute`/`_undo` had no try/finally

A throw left `_running` true forever, buttons dead, no error shown. Fix:
try/catch/finally mirroring `ManipScreen._run` (reset `_running` in
`finally`, surface the error in `_log`). One deliberate difference from
Manip: the `finally` guards `setState` with `mounted`, because `finally`
also runs on the disposed path and `setState` after dispose throws.

### Follow-up found while writing the chain tests (NOT in this PR)

Dart `undoOrder` is plain reversal, which restores only 1 of 2 chain rows —
the same bug Python fixed in PR #1 with dependency-ordered undo
(`undo_from_manifest`'s vacated-set algorithm). The chain tests in this PR
therefore assert execute + bytes + manifest, not chain undo. Next PR:
port the dependency-ordered undo into `undoOrder`/`undoRows` and extend the
chain tests to cover undo.

### Verification — DO NOT MERGE on python-only CI, needs laptop Flutter gate

No Dart/Flutter toolchain exists on the build VM, so nothing here was run:
verification was careful code reading only (every hunk re-read, method
names/arity checked against call sites and against the Python/Kotlin
implementations ported from). Run on the laptop before merging:

```powershell
cd packages\rename_core
dart analyze
dart test
cd ..\..\app
flutter analyze --no-pub
flutter test
```

Expected: rename_core suite grows by the 5 new `execution_order_test`
cases + 2 `plan_test` cases + 1 `manifest_test` case; app suite grows by
2 `rename_flow_test` cases + 3 `dcim_rename_service_test` cases; the
existing TOCTOU test (`execute re-checks targets that appear mid-run`) and
both existing DCIM tests still pass unchanged.
```

## 13. Laptop verification commands (exact)

```powershell
cd packages\rename_core
dart analyze
dart test
cd ..\..\app
flutter analyze --no-pub
flutter test
```

Expected deltas: rename_core +8 tests (5 execution-order, 2 plan, 1 manifest);
app +5 tests (2 rename-flow, 3 DCIM service). No existing test changes
behaviour: the TOCTOU test, both existing DCIM tests, the round-trip test,
and the golden tests must pass unchanged. `dart format` the touched files if
the formatter disagrees with the hand-written layout above.

## 14. What I could NOT verify (honest limits)

- No Dart/Flutter toolchain on this VM: no `dart analyze`, `dart test`, or
  `flutter test` was run. Every claim above rests on code reading: method
  names/arity checked against call sites, the port checked line-by-line
  against Python `_execution_order` (in `~/workspace/vision-engine`) and
  Kotlin `ExecutionOrder.kt`, and every test traced by hand (including the
  three-op ordering trace in §11a and the TOCTOU/manifest traces in §11d).
- No branch was created, nothing was committed or pushed, no PR exists.
  Applying this spec means: create `fix/flutter-rename-integrity` from main
  `7aed380`, apply §§1–11, run §13, then `gh pr create --draft` with the
  body in §12 (filling in the head SHA).
- Widget-level verification of the `DcimScreen` settings threading was not
  possible here: pumping the screen needs a `FilePicker` platform channel
  mock for the folder pick, so no widget test was written; the wiring is
  verified by reading (`main.dart` → `DcimScreen.settings` → `_service()`)
  plus the service-level M7 test in §11e.
- M12 has no automated test: a throw inside `roundTrip`/`undo` is only
  reachable with a failing service mock, and no such mock exists in the app
  tests. Manual check on the laptop: force a throw (e.g. delete the picked
  folder mid-run) and confirm the buttons come back with an error in the log.
