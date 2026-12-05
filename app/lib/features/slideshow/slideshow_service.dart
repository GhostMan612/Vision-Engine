// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
export 'slideshow_models.dart';

import 'dart:io';
import 'dart:typed_data';

import 'package:ffmpeg_kit_flutter_new/ffmpeg_kit.dart';
import 'package:image/image.dart';
import 'slideshow_models.dart';

class SlideshowService {
  const SlideshowService();

  Future<SlideshowReceipt> buildSlideshow(
    List<String> paths, {
    required String outPath,
    int durationMs = 3000,
  }) async {
    if (paths.isEmpty) {
      return const SlideshowReceipt(
        changed: false,
        verified: false,
        warnings: <String>['no photos picked'],
      );
    }
    try {
      final List<Image> frames = <Image>[];
      int width = 0;
      int height = 0;
      for (final String path in paths) {
        final Uint8List bytes = await File(path).readAsBytes();
        final Image? decoded = _decode(bytes);
        if (decoded == null) {
          continue;
        }
        width = width == 0 ? decoded.width : max(width, decoded.width);
        height = height == 0 ? decoded.height : max(height, decoded.height);
        frames.add(decoded);
      }
      if (frames.isEmpty || width == 0) {
        return const SlideshowReceipt(
          changed: false,
          verified: false,
          warnings: <String>['no decodable photos'],
        );
      }
      final Image timeline = Image(width: width, height: height);
      timeline.loopCount = 0;
      timeline.frameDuration = durationMs;
      timeline.frames
        ..clear()
        ..addAll(frames.map((Image f) => copyResize(f, width: width)));
      final Uint8List out = encodeGif(timeline);
      File(outPath).writeAsBytesSync(out);
      return SlideshowReceipt(
        changed: out.isNotEmpty,
        verified: File(outPath).existsSync() && File(outPath).lengthSync() > 0,
        outPath: outPath,
        frames: frames.length,
      );
    } catch (e) {
      return SlideshowReceipt(
        changed: false,
        verified: false,
        warnings: <String>['slideshow failed: $e'],
      );
    }
  }

  Future<SlideshowReceipt> buildMp4(
    List<String> paths, {
    required String outPath,
    int durationMs = 3000,
    String? musicPath,
  }) async {
    if (paths.isEmpty) {
      return const SlideshowReceipt(
        changed: false,
        verified: false,
        warnings: <String>['no photos picked'],
      );
    }
    try {
      final Directory temp =
          await Directory.systemTemp.createTemp('ve-slideshow-mp4-');
      final String tmpPath = '$outPath.tmp';
      try {
        int frames = 0;
        for (int i = 0; i < paths.length; i++) {
          final Uint8List bytes = await File(paths[i]).readAsBytes();
          final Image? decoded = _decode(bytes);
          if (decoded == null) {
            continue;
          }
          final File dst = File(
            '${temp.path}${Platform.pathSeparator}f${(frames + 1).toString().padLeft(3, '0')}.jpg',
          );
          await dst.writeAsBytes(encodeJpg(decoded, quality: 85));
          frames += 1;
        }
        if (frames == 0) {
          return const SlideshowReceipt(
            changed: false,
            verified: false,
            warnings: <String>['no decodable photos'],
          );
        }
        final String command =
            '-framerate ${1000 ~/ durationMs} -i '
            '${temp.path}${Platform.pathSeparator}f%03d.jpg '
            '${musicPath != null && musicPath.isNotEmpty ? '-i $musicPath -shortest -c:a aac' : ''} '
            '-c:v libx264 -pix_fmt yuv420p $tmpPath';
        final session = await FFmpegKit.execute(command);
        final rc = await session.getReturnCode();
        final bool ok = rc != null && rc.isValueSuccess();
        final bool verified =
            File(tmpPath).existsSync() && File(tmpPath).lengthSync() > 0;
        if (ok && verified) {
          File(tmpPath).renameSync(outPath);
        }
        return SlideshowReceipt(
          changed: ok && verified,
          verified: ok && verified,
          outPath: outPath,
          frames: frames,
          warnings: ok && verified
              ? const <String>[]
              : const <String>['ffmpeg session failed (see ffmpeg logs)'],
        );
      } finally {
        temp.delete(recursive: true).ignore();
        if (File(tmpPath).existsSync()) {
          File(tmpPath).deleteSync();
        }
      }
    } catch (e) {
      return SlideshowReceipt(
        changed: false,
        verified: false,
        warnings: <String>['slideshow mp4 failed: $e'],
      );
    }
  }
}

int max(int a, int b) => a > b ? a : b;

Image? _decode(Uint8List bytes) {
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
