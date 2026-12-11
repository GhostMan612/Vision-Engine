// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart';
import 'package:vision_engine/features/slideshow/slideshow_service.dart';

Uint8List synthJpg(int w, int h) => encodeJpg(Image(width: w, height: h), quality: 85);

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  test('buildSlideshow writes a gif with frames', () async {
    final Directory dir = await Directory.systemTemp.createTemp('ve-slideshow-');
    try {
      final List<String> paths = <String>[];
      for (int i = 0; i < 3; i++) {
        final File f =
            File('${dir.path}${Platform.pathSeparator}p$i.jpg');
        await f.writeAsBytes(synthJpg(60, 40));
        paths.add(f.path);
      }
      final File out = File('${dir.path}${Platform.pathSeparator}out_slideshow.gif');
      final SlideshowReceipt r = await const SlideshowService()
          .buildSlideshow(paths, outPath: out.path);
      expect(r.changed, isTrue);
      expect(r.verified, isTrue);
      expect(r.frames, 3);
      expect(await out.exists(), isTrue);
      final Image decoded = decodeGif(await out.readAsBytes())!;
      expect(decoded.numFrames, 3);
      expect(await File('${out.path}.tmp').exists(), isFalse);
    } finally {
      await dir.delete(recursive: true);
    }
  });

  test('empty pick is a clean no-change receipt', () async {
    final SlideshowReceipt r = await const SlideshowService()
        .buildSlideshow(<String>[], outPath: 'nope.gif');
    expect(r.changed, isFalse);
    expect(r.warnings, isNotEmpty);
  });

  test('buildMp4 empty pick is a clean no-change receipt', () async {
    final SlideshowReceipt r = await const SlideshowService()
        .buildMp4(<String>[], outPath: 'nope.mp4');
    expect(r.changed, isFalse);
    expect(r.warnings, isNotEmpty);
  });

  test('buildMp4 failure leaves no partial file at the destination', () async {
    final Directory dir =
        await Directory.systemTemp.createTemp('ve-mp4-atomic-');
    try {
      final File photo =
          File('${dir.path}${Platform.pathSeparator}p.jpg');
      await photo.writeAsBytes(synthJpg(60, 40));
      final File out = File(
        '${dir.path}${Platform.pathSeparator}out_slideshow.mp4',
      );
      final SlideshowReceipt r = await const SlideshowService()
          .buildMp4(<String>[photo.path], outPath: out.path);
      expect(r.changed, isFalse);
      expect(r.verified, isFalse);
      expect(await out.exists(), isFalse);
      expect(await File('${out.path}.tmp').exists(), isFalse);
    } finally {
      await dir.delete(recursive: true);
    }
  });

  group('mp4Framerate', () {
    test('3000ms per photo is one frame every three seconds', () {
      expect(mp4Framerate(3000), '1/3');
    });

    test('1000ms per photo is one frame per second', () {
      expect(mp4Framerate(1000), '1/1');
    });

    test('500ms per photo is two frames per second', () {
      expect(mp4Framerate(500), '2/1');
    });

    test('2000ms per photo is one frame every two seconds', () {
      expect(mp4Framerate(2000), '1/2');
    });

    test('zero or negative duration falls back to one frame per second', () {
      expect(mp4Framerate(0), '1/1');
      expect(mp4Framerate(-30), '1/1');
    });

    test('never zero for any positive duration', () {
      for (final int ms in <int>[1, 7, 250, 999, 1001, 3000, 60000]) {
        expect(mp4Framerate(ms).split('/').first, isNot('0'));
      }
    });
  });

  group('mp4Command', () {
    test('overwrites, uses a rational framerate, scales to a common even size', () {
      final List<String> args = mp4Command(
        framesPattern: '/tmp/f%03d.jpg',
        outPath: '/tmp/out.mp4',
        durationMs: 3000,
        width: 101,
        height: 57,
      );
      expect(args.first, '-y');
      expect(args.last, '/tmp/out.mp4');
      expect(args[args.indexOf('-f') + 1], 'mp4');
      expect(args[args.indexOf('-framerate') + 1], '1/3');
      expect(args[args.indexOf('-i') + 1], '/tmp/f%03d.jpg');
      expect(
        args[args.indexOf('-vf') + 1],
        'scale=100:56:force_original_aspect_ratio=decrease,'
        'pad=100:56:(ow-iw)/2:(oh-ih)/2',
      );
      expect(args, contains('-c:v'));
      expect(args[args.indexOf('-c:v') + 1], 'libx264');
      expect(args, contains('yuv420p'));
      expect(args, isNot(contains('-shortest')));
    });

    test('music adds an audio input with -shortest and aac', () {
      final List<String> args = mp4Command(
        framesPattern: '/tmp/f%03d.jpg',
        outPath: '/tmp/out.mp4',
        durationMs: 1000,
        width: 60,
        height: 40,
        musicPath: '/tmp/song.mp3',
      );
      expect(args, contains('/tmp/song.mp3'));
      expect(args, contains('-shortest'));
      expect(args[args.indexOf('-c:a') + 1], 'aac');
      expect(args[args.indexOf('-framerate') + 1], '1/1');
    });
  });
}
