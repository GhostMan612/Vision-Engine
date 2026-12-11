// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
export 'slideshow_models.dart';

import 'dart:io';
import 'dart:isolate';
import 'dart:typed_data';

import 'package:ffmpeg_kit_flutter_new/ffmpeg_kit.dart';
import 'package:ffmpeg_kit_flutter_new/ffmpeg_session.dart';
import 'package:ffmpeg_kit_flutter_new/log.dart';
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
      // Decode + encode are CPU-heavy: keep them off the UI isolate.
      return await Isolate.run(
        () => _buildSlideshowSync(paths, outPath, durationMs),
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
        int maxWidth = 0;
        int maxHeight = 0;
        for (int i = 0; i < paths.length; i++) {
          final Uint8List bytes = await File(paths[i]).readAsBytes();
          final Image? decoded = _decode(bytes);
          if (decoded == null) {
            continue;
          }
          maxWidth = max(maxWidth, decoded.width);
          maxHeight = max(maxHeight, decoded.height);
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
        final List<String> command = mp4Command(
          framesPattern:
              '${temp.path}${Platform.pathSeparator}f%03d.jpg',
          outPath: tmpPath,
          durationMs: durationMs,
          width: maxWidth,
          height: maxHeight,
          musicPath: musicPath,
        );
        final FFmpegSession session =
            await FFmpegKit.executeWithArguments(command);
        final rc = await session.getReturnCode();
        final bool ok = rc != null && rc.isValueSuccess();
        final bool verified =
            File(tmpPath).existsSync() && File(tmpPath).lengthSync() > 0;
        if (ok && verified) {
          File(tmpPath).renameSync(outPath);
        }
        final List<String> warnings = ok && verified
            ? const <String>[]
            : <String>[
                'ffmpeg session failed',
                ...await _ffmpegLogTail(session),
              ];
        return SlideshowReceipt(
          changed: ok && verified,
          verified: ok && verified,
          outPath: outPath,
          frames: frames,
          warnings: warnings,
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

/// Builds the GIF synchronously (runs inside [Isolate.run]).
///
/// Two passes, so memory stays bounded: the first pass measures the common
/// frame size, the second decodes one photo at a time, resizes it and hands
/// it straight to the streaming [GifEncoder]. The old version held every
/// full-resolution frame in memory before encoding.
SlideshowReceipt _buildSlideshowSync(
  List<String> paths,
  String outPath,
  int durationMs,
) {
  int width = 0;
  for (final String path in paths) {
    final Image? decoded = _decode(File(path).readAsBytesSync());
    if (decoded == null) {
      continue;
    }
    width = width == 0 ? decoded.width : max(width, decoded.width);
  }
  if (width == 0) {
    return const SlideshowReceipt(
      changed: false,
      verified: false,
      warnings: <String>['no decodable photos'],
    );
  }
  final GifEncoder encoder = GifEncoder(
    delay: durationMs ~/ 10,
    repeat: 0,
  );
  int frames = 0;
  for (final String path in paths) {
    final Image? decoded = _decode(File(path).readAsBytesSync());
    if (decoded == null) {
      continue;
    }
    encoder.addFrame(
      copyResize(decoded, width: width),
      duration: durationMs ~/ 10,
    );
    frames += 1;
  }
  final Uint8List? out = encoder.finish();
  if (out == null || out.isEmpty) {
    return const SlideshowReceipt(
      changed: false,
      verified: false,
      warnings: <String>['encoder returned no bytes'],
    );
  }
  final File tmp = File('$outPath.tmp');
  try {
    tmp.writeAsBytesSync(out);
    tmp.renameSync(outPath);
  } finally {
    if (tmp.existsSync()) {
      tmp.deleteSync();
    }
  }
  return SlideshowReceipt(
    changed: true,
    verified: File(outPath).existsSync() && File(outPath).lengthSync() > 0,
    outPath: outPath,
    frames: frames,
  );
}

/// Framerate for the MP4 image sequence, as an exact rational "num/den".
/// The old code used `1000 ~/ durationMs`, which is 0 for the 3000 ms
/// default — an invalid framerate that fails every UI-built MP4.
String mp4Framerate(int durationMs) {
  final int perFrameMs = durationMs <= 0 ? 1000 : durationMs;
  final int divisor = _gcd(1000, perFrameMs);
  return '${1000 ~/ divisor}/${perFrameMs ~/ divisor}';
}

int _gcd(int a, int b) {
  int x = a.abs();
  int y = b.abs();
  while (y != 0) {
    final int t = x % y;
    x = y;
    y = t;
  }
  return x == 0 ? 1 : x;
}

int _evenDown(int value) =>
    value <= 2 ? 2 : (value.isEven ? value : value - 1);

/// The ffmpeg invocation for the MP4 slideshow, as an argument list —
/// never interpolated into a shell-like string, so paths with spaces or
/// leading dashes cannot split into extra arguments or inject flags.
/// `-y` lets a rerun overwrite an existing output; the scale/pad filter
/// brings every frame to one common even size (libx264 + yuv420p need
/// uniform, even dimensions) without stretching, by scaling to fit and
/// centring on a pad.
List<String> mp4Command({
  required String framesPattern,
  required String outPath,
  required int durationMs,
  required int width,
  required int height,
  String? musicPath,
}) {
  final int targetWidth = _evenDown(width);
  final int targetHeight = _evenDown(height);
  return <String>[
    '-y',
    '-framerate',
    mp4Framerate(durationMs),
    '-i',
    framesPattern,
    if (musicPath != null && musicPath.isNotEmpty) ...<String>[
      '-i',
      musicPath,
      '-shortest',
      '-c:a',
      'aac',
    ],
    '-vf',
    'scale=$targetWidth:$targetHeight:force_original_aspect_ratio=decrease,'
        'pad=$targetWidth:$targetHeight:(ow-iw)/2:(oh-ih)/2',
    '-c:v',
    'libx264',
    '-pix_fmt',
    'yuv420p',
    // The output is written to a sibling ".tmp" first (atomic publish), so
    // the muxer cannot be inferred from the extension - name it explicitly.
    '-f',
    'mp4',
    outPath,
  ];
}

/// Last few ffmpeg log lines, so a failed session says why instead of
/// "see ffmpeg logs" with nowhere to see them.
Future<List<String>> _ffmpegLogTail(FFmpegSession session) async {
  try {
    final List<Log> logs = await session.getLogs();
    final List<String> lines = logs
        .map((Log l) => l.getMessage().trim())
        .where((String m) => m.isNotEmpty)
        .toList();
    return lines.length <= 3 ? lines : lines.sublist(lines.length - 3);
  } catch (_) {
    return const <String>['ffmpeg logs unreadable'];
  }
}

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
