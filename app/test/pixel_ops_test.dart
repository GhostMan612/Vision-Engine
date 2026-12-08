// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:vision_engine/features/manip/pixel_ops.dart';

void main() {
  group('defaultEditCopy', () {
    test('appends _edit and keeps the extension', () {
      expect(defaultEditCopy(File('/t/IMG_a.jpg'))!.path, '/t/IMG_a_edit.jpg');
    });

    test('appends _edit without extension', () {
      expect(defaultEditCopy(File('/t/noext'))!.path, '/t/noext_edit');
    });
  });
}
