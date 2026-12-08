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
