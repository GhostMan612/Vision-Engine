// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';
import 'dart:typed_data';

import 'package:image/image.dart';

import 'erase_models.dart';
import 'tflite_mask.dart';

export 'erase_models.dart';
export 'tflite_mask.dart';

class EraseService {
  EraseService({MaskFn? maskFn, this.modelSide = 256})
      : _maskFn = maskFn ?? tfliteMask;

  final MaskFn _maskFn;
  final int modelSide;

  Future<EraseReceipt> eraseBackground(String path) async {
    try {
      final Uint8List sourceBytes = await File(path).readAsBytes();
      final Image? original = _decodeImage(sourceBytes);
      if (original == null) {
        return const EraseReceipt(
          changed: false,
          verified: false,
          warnings: <String>['source is not a decodable JPEG or PNG'],
        );
      }
      final Image resized = copyResize(
        original,
        width: modelSide,
        height: modelSide,
      );
      final Uint8List rgbBytes =
          resized.getBytes(order: ChannelOrder.rgb);
      final Float32List modelInput = Float32List(rgbBytes.length);
      for (int i = 0; i < rgbBytes.length; i++) {
        modelInput[i] = rgbBytes[i] / 255;
      }
      final MaskOutcome maskOutcome =
          await _maskFn(modelInput, modelSide, modelSide);
      final Uint8List? mask = maskOutcome.mask;
      if (mask == null || mask.length != modelSide * modelSide) {
        return EraseReceipt(
          changed: false,
          verified: false,
          usedFallback: !maskOutcome.fromModel,
          warnings: const <String>[
            'on-device model unavailable; source untouched (no upload)'
          ],
        );
      }
      final Uint8List rgba = original.getBytes(order: ChannelOrder.rgba);
      final int w = original.width;
      final int h = original.height;
      for (int y = 0; y < h; y++) {
        final int sy = (y * modelSide / h).clamp(0, modelSide - 1).toInt();
        for (int x = 0; x < w; x++) {
          final int sx = (x * modelSide / w).clamp(0, modelSide - 1).toInt();
          rgba[(y * w + x) * 4 + 3] = mask[sy * modelSide + sx];
        }
      }
      final Image cutout = Image.fromBytes(
        width: w,
        height: h,
        bytes: rgba.buffer,
        numChannels: 4,
        order: ChannelOrder.rgba,
      );
      final Uint8List png = encodePng(cutout);
      if (png.isEmpty) {
        return const EraseReceipt(
          changed: false,
          verified: false,
          warnings: <String>['encoder returned no bytes; source untouched'],
        );
      }
      final String target = _editPath(path, '.png');
      final File tmp = File('$target.tmp');
      try {
        tmp.writeAsBytesSync(png);
        tmp.renameSync(target);
      } finally {
        if (tmp.existsSync()) {
          tmp.deleteSync();
        }
      }
      final Uint8List after = await File(path).readAsBytes();
      final bool sourceIntact = _sameBytes(sourceBytes, after);
      return EraseReceipt(
        changed: true,
        verified: sourceIntact &&
            File(target).existsSync() &&
            File(target).lengthSync() == png.length,
        outPath: target,
        usedFallback: !maskOutcome.fromModel,
        warnings: sourceIntact
            ? const <String>[]
            : const <String>['WARNING: source bytes changed'],
      );
    } catch (e) {
      return EraseReceipt(
        changed: false,
        verified: false,
        warnings: <String>['on-device erase failed: $e'],
      );
    }
  }

  static Image? _decodeImage(Uint8List bytes) {
    try {
      final Image? jpeg = decodeJpg(bytes);
      if (jpeg != null) {
        return jpeg;
      }
    } catch (_) {}
    try {
      return decodePng(bytes);
    } catch (_) {
      return null;
    }
  }

  static String _editPath(String path, String extension) {
    final int dot = path.lastIndexOf('.');
    final String base = dot < 0 ? path : path.substring(0, dot);
    return '$base$_editSuffix$extension';
  }

  static const String _editSuffix = '_edit';

  static bool _sameBytes(List<int> a, List<int> b) {
    if (a.length != b.length) {
      return false;
    }
    for (int i = 0; i < a.length; i++) {
      if (a[i] != b[i]) {
        return false;
      }
    }
    return true;
  }
}
