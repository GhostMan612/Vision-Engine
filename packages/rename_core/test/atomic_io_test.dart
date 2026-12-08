// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

import 'package:rename_core/rename_core.dart';
import 'package:test/test.dart';

void main() {
  group('writeTextAtomically', () {
    test('creates the file and leaves no temp behind', () {
      final Directory dir = Directory.systemTemp.createTempSync('ve-atomic-');
      try {
        final File file = File('${dir.path}${Platform.pathSeparator}run.csv');
        writeTextAtomically(file, 'a,b\n1,2\n');
        expect(file.readAsStringSync(), 'a,b\n1,2\n');
        expect(
          dir.listSync().map((FileSystemEntity e) => e.path).toList(),
          <String>[file.path],
        );
      } finally {
        dir.deleteSync(recursive: true);
      }
    });

    test('replaces existing content without a partial window', () {
      final Directory dir = Directory.systemTemp.createTempSync('ve-atomic2-');
      try {
        final File file = File('${dir.path}${Platform.pathSeparator}run.csv');
        file.writeAsStringSync('old');
        writeTextAtomically(file, 'new-content');
        expect(file.readAsStringSync(), 'new-content');
        expect(File('${file.path}.tmp').existsSync(), isFalse);
      } finally {
        dir.deleteSync(recursive: true);
      }
    });

    test('a failed write leaves the previous file intact', () {
      final Directory dir = Directory.systemTemp.createTempSync('ve-atomic3-');
      try {
        final File file = File('${dir.path}${Platform.pathSeparator}run.csv');
        file.writeAsStringSync('old');
        Directory('${file.path}.tmp').createSync();
        expect(() => writeTextAtomically(file, 'new'), throwsA(anything));
        expect(file.readAsStringSync(), 'old');
      } finally {
        dir.deleteSync(recursive: true);
      }
    });
  });
}
