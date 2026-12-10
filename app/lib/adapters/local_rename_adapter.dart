// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

import 'package:rename_core/rename_core.dart';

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

class UndoResult {
  const UndoResult({
    required this.restored,
    required this.skipped,
    required this.errors,
  });

  final int restored;
  final int skipped;
  final List<String> errors;
}

String _canonicalPath(String path) {
  try {
    return File(path).resolveSymbolicLinksSync();
  } on FileSystemException {
    final String parent = File(path).parent.path;
    try {
      final String resolvedParent =
          Directory(parent).resolveSymbolicLinksSync();
      return '$resolvedParent${Platform.pathSeparator}${basenameOf(path)}';
    } on FileSystemException {
      return File(path).absolute.path;
    }
  }
}

bool _isWithinDirectory(String root, String path) {
  return path == root ||
      path.startsWith('$root${Platform.pathSeparator}');
}

class LocalRenameAdapter {
  const LocalRenameAdapter(this.directory);

  final Directory directory;

  List<RenameEntry> listEntries({required bool recursive}) {
    final List<RenameEntry> entries = <RenameEntry>[];
    for (final FileSystemEntity entity in directory.listSync(
      recursive: recursive,
      followLinks: false,
    )) {
      final String name = basenameOf(entity.path);
      if (entity is Directory) {
        entries.add(
          RenameEntry(path: entity.path, name: name, isDir: true, isFile: false),
        );
      } else if (entity is File) {
        entries.add(RenameEntry(path: entity.path, name: name));
      } else if (entity is Link) {
        entries.add(
          RenameEntry(path: entity.path, name: name, isFile: false, isSymlink: true),
        );
      } else {
        entries.add(
          RenameEntry(path: entity.path, name: name, isFile: false),
        );
      }
    }
    return entries;
  }

  RenameReport preview({
    required List<String> prefixes,
    required bool caseSensitive,
    required bool recursive,
  }) {
    final List<RenameEntry> entries = listEntries(recursive: recursive);
    final Set<String> existing = <String>{};
    for (final RenameEntry entry in entries) {
      if (!entry.isDir && (entry.isFile || entry.isSymlink)) {
        existing.add(entry.path);
      }
    }
    return buildPlan(
      entries: entries,
      existingPaths: existing,
      prefixes: prefixes,
      caseSensitive: caseSensitive,
      recursive: recursive,
    );
  }

  RenameReport previewTemplates({
    required bool recursive,
    String suffix = '',
    DateTime? now,
  }) {
    final List<RenameEntry> entries = listEntries(recursive: recursive);
    final Set<String> existing = <String>{};
    for (final RenameEntry entry in entries) {
      if (!entry.isDir && (entry.isFile || entry.isSymlink)) {
        existing.add(entry.path);
      }
    }
    return buildTemplates(
      entries: entries,
      existingPaths: existing,
      now: now,
      suffix: suffix,
    );
  }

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
      if (FileSystemEntity.typeSync(op.dstPath, followLinks: false) !=
          FileSystemEntityType.notFound) {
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

  UndoResult undoRows(List<ManifestRow> rows, {bool dryRun = false}) {
    int restored = 0;
    int skipped = 0;
    final List<String> errors = <String>[];
    final String root = _canonicalPath(directory.path);
    for (final ManifestRow row in undoOrder(rows)) {
      if (row.status.isNotEmpty && row.status != 'renamed') {
        skipped += 1;
        errors.add(
          'SKIP (not a completed rename): '
          '${row.newName} (status=${row.status})',
        );
        continue;
      }
      final File src = File(row.newPath);
      final File dst = File(row.originalPath);
      if (!_isWithinDirectory(root, _canonicalPath(row.newPath)) ||
          !_isWithinDirectory(root, _canonicalPath(row.originalPath))) {
        skipped += 1;
        errors.add('SKIP (outside undo directory): ${row.newName}');
        continue;
      }
      if (!src.existsSync()) {
        skipped += 1;
        errors.add('SKIP (not found): ${row.newName}');
        continue;
      }
      if (dst.existsSync()) {
        skipped += 1;
        errors.add('SKIP (original already exists): ${row.originalName}');
        continue;
      }
      if (dryRun) {
        restored += 1;
        continue;
      }
      try {
        src.renameSync(dst.path);
        restored += 1;
      } on FileSystemException catch (e) {
        errors.add('ERROR restoring ${row.newName}: ${e.message}');
      }
    }
    return UndoResult(restored: restored, skipped: skipped, errors: errors);
  }
}
