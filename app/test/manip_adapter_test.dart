// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:vision_engine/adapters/manip_adapter.dart';
import 'package:vision_engine/adapters/metadata_adapter.dart';

Map<String, dynamic> _node(Object? value, String provenance) =>
    <String, dynamic>{'value': value, 'provenance': provenance};

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late ManipAdapter adapter;
  late List<String> callsMade;
  late Map<String, Object?> Function(Map<String, Object?> args) script;
  late Map<String, dynamic> Function(String path) metaScript;

  const MethodChannel channel = MethodChannel(ManipAdapter.channelName);
  const MethodChannel metaChannel =
      MethodChannel(MetadataAdapter.channelName);

  setUp(() {
    callsMade = <String>[];
    script = (_) => const <String, dynamic>{
          'changed': true,
          'verified': true,
          'warnings': <String>[],
        };
    metaScript = (_) => <String, dynamic>{};
    adapter = ManipAdapter(channel: channel);
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (MethodCall call) async {
      callsMade.add(call.method);
      final Map<String, Object?> args =
          (call.arguments as Map).cast<String, Object?>();
      return script(args);
    });
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(metaChannel, (MethodCall call) async {
      final Map<String, Object?> args =
          (call.arguments as Map).cast<String, Object?>();
      return metaScript(args['path'] as String? ?? '');
    });
  });

  tearDown(() {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, null);
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(metaChannel, null);
  });

  test('shiftDateTime calls the channel with minutes', () async {
    final ManipReceipt receipt = await adapter.shiftDateTime('/t/IMG_a.jpg', minutes: -30);
    expect(callsMade, contains('shiftDateTime'));
    expect(receipt.changed, isTrue);
    expect(receipt.verified, isTrue);
  });

  test('stripGps and setOrientation reach the channel', () async {
    await adapter.stripGps('/t/a.jpg');
    await adapter.setOrientation('/t/a.jpg', orientation: 3);
    expect(callsMade, <String>['stripGps', 'setOrientation']);
  });

  test('receipt surfaces warnings from the channel', () async {
    script = (_) => const <String, dynamic>{
          'changed': true,
          'verified': false,
          'warnings': <String>['read-back mismatch'],
        };
    final ManipReceipt receipt = await adapter.setOrientation('/t/a.jpg', orientation: 3);
    expect(receipt.verified, isFalse);
    expect(receipt.warnings, contains('read-back mismatch'));
  });

  test('channel failure becomes unreadable receipt', () async {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (MethodCall call) async {
      throw PlatformException(code: 'BAD_ARGS', message: 'nope');
    });
    final ManipReceipt receipt = await adapter.stripGps('/t/a.jpg');
    expect(receipt.verified, isFalse);
    expect(receipt.warnings, anyElement(contains('nope')));
  });

  group('shiftExifDatetime', () {
    test('shifts forward and back across midnight', () {
      expect(shiftExifDatetime('2026:09:14 11:05:23', -30),
          '2026:09:14 10:35:23');
      expect(shiftExifDatetime('2026:09:14 00:15:00', -30),
          '2026:09:13 23:45:00');
      expect(shiftExifDatetime('2026:09:14 23:30:00', 1440),
          '2026:09:15 23:30:00');
    });

    test('rejects unparseable and out-of-range values', () {
      expect(shiftExifDatetime('not a date', 30), isNull);
      expect(shiftExifDatetime('2026:13:14 11:05:23', 30), isNull);
      expect(shiftExifDatetime('2026:09:14 25:05:23', 30), isNull);
    });
  });

  group('re-read verification', () {
    test('shiftDateTime verifies the shifted datetime against the re-read', () async {
      int probes = 0;
      metaScript = (_) {
        probes += 1;
        return probes == 1
            ? <String, dynamic>{
                'datetimeOriginal': _node('2026:09:14 11:05:23', 'exif'),
              }
            : <String, dynamic>{
                'datetimeOriginal': _node('2026:09:14 10:35:23', 'exif'),
              };
      };
      final ManipReceipt receipt =
          await adapter.shiftDateTime('/t/IMG_a.jpg', minutes: -30);
      expect(receipt.changed, isTrue);
      expect(receipt.verified, isTrue);
      expect(receipt.reRead, contains('re-read ok'));
      expect(receipt.reRead, contains('2026:09:14 10:35:23'));
    });

    test('shiftDateTime fails verification when the re-read datetime is stale', () async {
      metaScript = (_) => <String, dynamic>{
            'datetimeOriginal': _node('2026:09:14 11:05:23', 'exif'),
          };
      final ManipReceipt receipt =
          await adapter.shiftDateTime('/t/IMG_a.jpg', minutes: -30);
      expect(receipt.verified, isFalse);
      expect(receipt.warnings, anyElement(contains('re-read mismatch')));
      expect(receipt.reRead, contains('mismatch'));
    });

    test('stripGps verifies GPS is gone on the re-read', () async {
      final ManipReceipt receipt = await adapter.stripGps('/t/a.jpg');
      expect(receipt.verified, isTrue);
      expect(receipt.reRead, contains('re-read ok'));
    });

    test('stripGps fails verification when GPS survives', () async {
      metaScript = (_) => <String, dynamic>{
            'gpsLatitude': _node(44.9778, 'exif'),
            'gpsLongitude': _node(-93.2650, 'exif'),
          };
      final ManipReceipt receipt = await adapter.stripGps('/t/a.jpg');
      expect(receipt.verified, isFalse);
      expect(receipt.warnings, anyElement(contains('GPS still present')));
      expect(receipt.reRead, contains('mismatch'));
    });

    test('setOrientation verifies the orientation on the re-read', () async {
      metaScript = (_) => <String, dynamic>{
            'orientation': _node('3', 'exif'),
          };
      final ManipReceipt receipt =
          await adapter.setOrientation('/t/a.jpg', orientation: 3);
      expect(receipt.verified, isTrue);
      expect(receipt.reRead, contains('re-read ok'));
    });

    test('setOrientation fails verification on a mismatched orientation', () async {
      metaScript = (_) => <String, dynamic>{
            'orientation': _node('1', 'exif'),
          };
      final ManipReceipt receipt =
          await adapter.setOrientation('/t/a.jpg', orientation: 3);
      expect(receipt.verified, isFalse);
      expect(receipt.warnings, anyElement(contains('re-read mismatch')));
    });

    test('ops run on the exact path passed in', () async {
      final List<Map<String, Object?>> seen = <Map<String, Object?>>[];
      script = (Map<String, Object?> args) {
        seen.add(Map<String, Object?>.of(args));
        return const <String, dynamic>{
          'changed': true,
          'verified': true,
          'warnings': <String>[],
        };
      };
      await adapter.shiftDateTime('/t/copy_edit.jpg', minutes: 30);
      expect(seen.single['path'], '/t/copy_edit.jpg');
    });
  });
}
