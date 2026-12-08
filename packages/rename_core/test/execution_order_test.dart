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
