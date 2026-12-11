// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart';
import 'package:vision_engine/features/erase/erase_service.dart';

void main() {
  test('on-device mask -> _edit.png alpha cutout, source byte-identical',
      () async {
    final Directory dir = await Directory.systemTemp.createTemp('ve-erase-local-');
    try {
      final Image image = Image(width: 8, height: 8);
      for (int y = 0; y < 8; y++) {
        for (int x = 0; x < 8; x++) {
          image.setPixelRgba(x, y, 200, 20, 20, 255);
        }
      }
      final Uint8List sourceBytes = encodePng(image);
      final File source =
          File('${dir.path}${Platform.pathSeparator}local_a.png');
      await source.writeAsBytes(sourceBytes);
      final EraseService service = EraseService(
        maskFn: (Float32List rgb, int w, int h) async {
          final Uint8List mask = Uint8List(w * h);
          for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
              mask[y * w + x] = x < w ~/ 2 ? 255 : 0;
            }
          }
          return MaskOutcome(mask, fromModel: true);
        },
      );
      final EraseReceipt r = await service.eraseBackground(source.path);
      expect(r.changed, isTrue);
      expect(r.verified, isTrue);
      expect(r.usedFallback, isFalse);
      expect(r.outPath, endsWith('local_a_edit.png'));
      final Image out = decodePng(
        await File(r.outPath).readAsBytes(),
      )!;
      final Uint8List outBytes =
          out.getBytes(order: ChannelOrder.rgba);
      expect(outBytes[3], 255);
      expect(outBytes[(7 * 8 + 7) * 4 + 3], 0);
      expect(await source.readAsBytes(), sourceBytes);
    } finally {
      await dir.delete(recursive: true);
    }
  });

  test('on-device model unavailable -> no change, never uploads', () async {
    final Directory dir = await Directory.systemTemp.createTemp('ve-erase-offline-');
    try {
      final File source =
          File('${dir.path}${Platform.pathSeparator}local_b.png');
      await source.writeAsBytes(encodePng(Image(width: 4, height: 4)));
      final Uint8List before = await source.readAsBytes();
      final EraseService service = EraseService(
        maskFn: (Float32List rgb, int w, int h) async =>
            const MaskOutcome(null, fromModel: false),
      );
      final EraseReceipt r = await service.eraseBackground(source.path);
      expect(r.changed, isFalse);
      expect(r.usedFallback, isTrue);
      expect(r.warnings, anyElement(contains('model unavailable')));
      expect(await source.readAsBytes(), before);
    } finally {
      await dir.delete(recursive: true);
    }
  });
}
