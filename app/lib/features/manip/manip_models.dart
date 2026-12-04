// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================

enum ManipKind { shiftDateTime, stripGps, setOrientation }

String kindName(ManipKind kind) => switch (kind) {
      ManipKind.shiftDateTime => 'Date shift',
      ManipKind.stripGps => 'GPS strip',
      ManipKind.setOrientation => 'Orientation fix',
    };

class ManipReceipt {
  const ManipReceipt({
    required this.kind,
    required this.changed,
    required this.verified,
    this.warnings = const <String>[],
    this.reRead = '',
  });

  final ManipKind kind;
  final bool changed;
  final bool verified;
  final List<String> warnings;

  /// Outcome of the post-op re-read against the expected end state:
  /// 're-read ok: ...', 're-read mismatch: ...', or an inconclusive note.
  /// Never empty after an op that reached the re-read step.
  final String reRead;

  ManipReceipt copyWith({
    ManipKind? kind,
    bool? changed,
    bool? verified,
    List<String>? warnings,
    String? reRead,
  }) {
    return ManipReceipt(
      kind: kind ?? this.kind,
      changed: changed ?? this.changed,
      verified: verified ?? this.verified,
      warnings: warnings ?? this.warnings,
      reRead: reRead ?? this.reRead,
    );
  }
}
