// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================

/// A location in decimal degrees, per ISO 6709.
class Iso6709Location {
  const Iso6709Location({
    required this.latitude,
    required this.longitude,
    this.altitude,
  });

  final double latitude;
  final double longitude;
  final double? altitude;
}

/// Latitude, then longitude, each signed; altitude and a trailing `/`
/// (the coordinate reference system marker) are optional. Decimal
/// precision is variable: `+1.5-2.25`, `+27.5916+086.5640+0200/`.
final RegExp _iso6709Pattern = RegExp(
  r'^([+-]\d+(?:\.\d+)?)([+-]\d+(?:\.\d+)?)([+-]\d+(?:\.\d+)?)?/?$',
);

/// Parses an ISO 6709 string into [Iso6709Location], or null when the
/// string is not a well-formed in-range coordinate pair.
///
/// Android's MediaMetadataRetriever emits the trailing-slash form
/// (`+37.7749-122.4194/`) and may append altitude; both used to be
/// rejected, which silently dropped every video GPS location.
Iso6709Location? parseIso6709(String value) {
  final RegExpMatch? match = _iso6709Pattern.firstMatch(value.trim());
  if (match == null) {
    return null;
  }
  final double? latitude = double.tryParse(match.group(1)!);
  final double? longitude = double.tryParse(match.group(2)!);
  if (latitude == null || longitude == null) {
    return null;
  }
  if (latitude < -90 || latitude > 90 ||
      longitude < -180 || longitude > 180) {
    return null;
  }
  final String? altitude = match.group(3);
  return Iso6709Location(
    latitude: latitude,
    longitude: longitude,
    altitude: altitude == null ? null : double.tryParse(altitude),
  );
}
