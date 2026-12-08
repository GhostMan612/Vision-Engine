// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'package:metadata_core/metadata_core.dart';
import 'package:test/test.dart';

void main() {
  group('ISO 6709', () {
    test('basic signed pair with variable precision', () {
      final Iso6709Location location = parseIso6709('+27.5916+086.5640')!;
      expect(location.latitude, closeTo(27.5916, 1e-9));
      expect(location.longitude, closeTo(86.564, 1e-9));
      expect(location.altitude, isNull);
    });

    test('negative hemispheres and integer precision', () {
      final Iso6709Location location = parseIso6709('-33.8688+151.2093')!;
      expect(location.latitude, closeTo(-33.8688, 1e-9));
      expect(location.longitude, closeTo(151.2093, 1e-9));
      final Iso6709Location west = parseIso6709('+40.6892-074.0444')!;
      expect(west.longitude, closeTo(-74.0444, 1e-9));
      final Iso6709Location small = parseIso6709('+1-2')!;
      expect(small.latitude, 1);
      expect(small.longitude, -2);
    });

    test('trailing slash (CRS marker) is accepted', () {
      expect(parseIso6709('+37.7749-122.4194/'), isNotNull);
      expect(parseIso6709('  +37.7749-122.4194/  '), isNotNull);
    });

    test('altitude is optional and may be signed', () {
      final Iso6709Location high = parseIso6709('+27.5916+086.5640+0200/')!;
      expect(high.altitude, closeTo(200, 1e-9));
      final Iso6709Location below = parseIso6709('+27.5916+086.5640-0012')!;
      expect(below.altitude, closeTo(-12, 1e-9));
    });

    test('malformed input is rejected, never throws', () {
      for (final String value in <String>[
        '',
        'abc',
        '+27.5916',
        '27.5916+086.5640',
        '+27.5916+086.5640/extra',
        '+91.0+0.0',
        '+0.0+181.0',
        '+1.2.3+4.5',
      ]) {
        expect(parseIso6709(value), isNull, reason: value);
      }
    });
  });
}
