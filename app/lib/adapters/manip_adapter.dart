// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

import 'package:flutter/services.dart';

import 'metadata_adapter.dart';
import '../features/manip/manip_models.dart';
import '../features/manip/pixel_ops.dart';

export '../features/manip/manip_models.dart';
export '../features/manip/pixel_ops.dart';

/// EXIF date-time values are "yyyy:MM:dd HH:mm:ss".
final RegExp _exifDate = RegExp(r'^(\d{4}):(\d{2}):(\d{2}) (\d{2}):(\d{2}):(\d{2})$');

/// Shift an EXIF date-time string by [minutes], or null when it does not
/// parse. Range-checked before constructing, so a rolled-over value like
/// month 13 is rejected rather than normalised.
String? shiftExifDatetime(String raw, int minutes) {
  final RegExpMatch? match = _exifDate.firstMatch(raw);
  if (match == null) {
    return null;
  }
  final List<int> parts = <int>[
    for (int i = 1; i <= 6; i++) int.parse(match.group(i)!),
  ];
  if (parts[1] < 1 ||
      parts[1] > 12 ||
      parts[2] < 1 ||
      parts[2] > 31 ||
      parts[3] > 23 ||
      parts[4] > 59 ||
      parts[5] > 59) {
    return null;
  }
  final DateTime shifted = DateTime(
    parts[0],
    parts[1],
    parts[2],
    parts[3],
    parts[4],
    parts[5],
  ).add(Duration(minutes: minutes));
  String two(int n) => n.toString().padLeft(2, '0');
  return '${shifted.year.toString().padLeft(4, '0')}:${two(shifted.month)}:${two(shifted.day)} '
      '${two(shifted.hour)}:${two(shifted.minute)}:${two(shifted.second)}';
}

class ManipAdapter {
  ManipAdapter({MethodChannel? channel})
      : _channel = channel ?? const MethodChannel(channelName);

  static const String channelName = 'vision_engine/exif_ops';

  final MethodChannel _channel;

  Future<ManipReceipt> _exif(
    ManipKind kind,
    Map<String, Object?> args,
  ) async {
    try {
      final String method = args.remove('method') as String;
      final Map<Object?, Object?>? raw =
          await _channel.invokeMapMethod<String, Object?>(method, args);
      final List<String> warnings = <String>[];
      for (final Object? w in raw?['warnings'] as List? ?? const <Never>[]) {
        if (w is String && w.isNotEmpty) {
          warnings.add(w);
        }
      }
      return ManipReceipt(
        kind: kind,
        changed: raw?['changed'] == true,
        verified: raw?['verified'] == true,
        warnings: warnings,
      );
    } on PlatformException catch (e) {
      return ManipReceipt(
        kind: kind,
        changed: false,
        verified: false,
        warnings: <String>['${e.code}: ${e.message}'],
      );
    }
  }

  Future<ManipReceipt> shiftDateTime(
    String path, {
    required int minutes,
  }) async {
    final String? before = await _probeDatetime(path);
    final ManipReceipt receipt = await _exif(ManipKind.shiftDateTime,
        <String, Object?>{'path': path, 'method': 'shiftDateTime', 'minutes': minutes});
    return _verifyShift(receipt, path, minutes, before);
  }

  Future<ManipReceipt> stripGps(String path) async {
    final ManipReceipt receipt = await _exif(ManipKind.stripGps,
        <String, Object?>{'path': path, 'method': 'stripGps'});
    return _verifyStrip(receipt, path);
  }

  Future<ManipReceipt> setOrientation(String path, {required int orientation}) async {
    final ManipReceipt receipt = await _exif(ManipKind.setOrientation,
        <String, Object?>{'path': path, 'method': 'setOrientation', 'orientation': orientation});
    return _verifyOrientation(receipt, path, orientation);
  }

  String defaultEditCopyPath(String path) =>
      defaultEditCopy(File(path))?.path ?? path;

  /// Re-read the file after the op and check the post-condition the op
  /// promised. A definite mismatch downgrades the receipt to unverified;
  /// an unreadable or inconclusive re-read leaves the native verdict
  /// standing and says so in [ManipReceipt.reRead].
  Future<ManipReceipt> _verifyShift(
    ManipReceipt receipt,
    String path,
    int minutes,
    String? before,
  ) async {
    if (!receipt.changed || !receipt.verified) {
      return receipt.copyWith(reRead: 're-read skipped: op not verified');
    }
    final String? expected =
        before == null ? null : shiftExifDatetime(before, minutes);
    if (expected == null) {
      return receipt.copyWith(
        reRead: 're-read inconclusive: no readable datetime before op',
      );
    }
    final String? after = await _probeDatetime(path);
    if (after == null) {
      return receipt.copyWith(
        reRead: 're-read inconclusive: datetime not readable after op',
      );
    }
    if (after == expected) {
      return receipt.copyWith(reRead: 're-read ok: datetime $after');
    }
    return receipt.copyWith(
      verified: false,
      warnings: <String>[
        ...receipt.warnings,
        're-read mismatch: datetime $after, expected $expected',
      ],
      reRead: 're-read mismatch: datetime $after, expected $expected',
    );
  }

  Future<ManipReceipt> _verifyStrip(
    ManipReceipt receipt,
    String path,
  ) async {
    if (!receipt.changed || !receipt.verified) {
      return receipt.copyWith(reRead: 're-read skipped: op not verified');
    }
    final PhotoResult? after = await _probe(path);
    if (after == null || after.status == ExtractStatus.unreadable) {
      return receipt.copyWith(
        reRead: 're-read inconclusive: file unreadable after op',
      );
    }
    if (!after.meta.gpsLatitude.isKnown &&
        !after.meta.gpsLongitude.isKnown) {
      return receipt.copyWith(reRead: 're-read ok: no GPS tags');
    }
    return receipt.copyWith(
      verified: false,
      warnings: <String>[
        ...receipt.warnings,
        're-read mismatch: GPS still present after strip',
      ],
      reRead: 're-read mismatch: GPS still present after strip',
    );
  }

  Future<ManipReceipt> _verifyOrientation(
    ManipReceipt receipt,
    String path,
    int orientation,
  ) async {
    if (!receipt.changed || !receipt.verified) {
      return receipt.copyWith(reRead: 're-read skipped: op not verified');
    }
    final PhotoResult? after = await _probe(path);
    if (after == null || after.status == ExtractStatus.unreadable) {
      return receipt.copyWith(
        reRead: 're-read inconclusive: file unreadable after op',
      );
    }
    final int? actual = after.meta.orientation.value;
    if (actual == null) {
      return receipt.copyWith(
        reRead: 're-read inconclusive: orientation not readable after op',
      );
    }
    if (actual == orientation) {
      return receipt.copyWith(reRead: 're-read ok: orientation $actual');
    }
    return receipt.copyWith(
      verified: false,
      warnings: <String>[
        ...receipt.warnings,
        're-read mismatch: orientation $actual, expected $orientation',
      ],
      reRead: 're-read mismatch: orientation $actual, expected $orientation',
    );
  }

  Future<PhotoResult?> _probe(String path) async {
    try {
      return await MetadataAdapter().probePhoto(path);
    } catch (_) {
      return null;
    }
  }

  Future<String?> _probeDatetime(String path) async {
    final PhotoResult? result = await _probe(path);
    if (result == null || !result.meta.datetimeOriginal.isKnown) {
      return null;
    }
    return result.meta.datetimeOriginal.value;
  }
}
