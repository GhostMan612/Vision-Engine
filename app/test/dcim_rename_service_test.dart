// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:rename_core/rename_core.dart';
import 'package:vision_engine/features/rename/dcim_rename_service.dart';

void main() {
  test('dry run changes nothing and reports planned count', () async {
    final Directory dir = await Directory.systemTemp.createTemp('ve-dcim-dry-');
    try {
      await File('${dir.path}${Platform.pathSeparator}IMG_a.jpg')
          .writeAsBytes(<int>[1, 2, 3]);
      final DcimRenameService service = DcimRenameService(dir);
      final DcimProof p = await service.roundTrip(execute: false);
      expect(p.toRename, 1);
      expect(p.renamed, 0);
      expect(File('${dir.path}${Platform.pathSeparator}IMG_a.jpg').existsSync(), isTrue);
    } finally {
      await dir.delete(recursive: true);
    }
  });

  test('execute proves byte preservation, undo restores it', () async {
    final Directory dir = await Directory.systemTemp.createTemp('ve-dcim-run-');
    try {
      final List<int> payload = List<int>.generate(4096, (int i) => i % 251);
      final File source =
          File('${dir.path}${Platform.pathSeparator}IMG_20261127_a.jpg');
      await source.writeAsBytes(payload);
      await File('${dir.path}${Platform.pathSeparator}keep.jpg')
          .writeAsBytes(<int>[9]);
      final DcimRenameService service = DcimRenameService(dir);

      final DcimProof done = await service.roundTrip(execute: true);
      expect(done.renamed, 1);
      expect(done.byteProofOk, isTrue);
      expect(done.byteProofPassed, 1);
      expect(done.byteProofFailed, 0);
      expect(
        File('${dir.path}${Platform.pathSeparator}20261127_a.jpg').existsSync(),
        isTrue,
      );
      expect(source.existsSync(), isFalse);

      final DcimProof undone = await service.undo(done.manifestPath);
      expect(undone.undone, 1);
      expect(undone.byteProofOk, isTrue);
      expect(await source.readAsBytes(), payload);
    } finally {
      await dir.delete(recursive: true);
    }
  });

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
}
