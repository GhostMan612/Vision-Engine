// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'model.dart';

const List<String> manifestFieldnames = <String>[
  'original_name',
  'new_name',
  'original_path',
  'new_path',
  'content_uri',
  'status',
];

String _escape(String value) {
  if (value.contains(',') ||
      value.contains('"') ||
      value.contains('\n') ||
      value.contains('\r')) {
    return '"${value.replaceAll('"', '""')}"';
  }
  return value;
}

String manifestToCsv(
  List<RenameOp> ops, {
  Map<String, String> contentUris = const <String, String>{},
  String status = 'planned',
  Map<String, String> statuses = const <String, String>{},
}) {
  final StringBuffer sb = StringBuffer();
  sb.writeln(manifestFieldnames.join(','));
  for (final RenameOp op in ops) {
    sb.writeln(<String>[
      _escape(op.oldName),
      _escape(op.newName),
      _escape(op.srcPath),
      _escape(op.dstPath),
      _escape(contentUris[op.srcPath] ?? ''),
      _escape(statuses[op.srcPath] ?? status),
    ].join(','));
  }
  return sb.toString();
}

List<List<String>> _parseCsvRecords(String csv) {
  final List<List<String>> records = <List<String>>[];
  final List<String> fields = <String>[];
  final StringBuffer current = StringBuffer();
  bool inQuotes = false;
  int i = 0;
  while (i < csv.length) {
    final String ch = csv[i];
    if (inQuotes) {
      if (ch == '"') {
        if (i + 1 < csv.length && csv[i + 1] == '"') {
          current.write('"');
          i += 2;
        } else {
          inQuotes = false;
          i += 1;
        }
      } else {
        current.write(ch);
        i += 1;
      }
    } else if (ch == '"') {
      inQuotes = true;
      i += 1;
    } else if (ch == ',') {
      fields.add(current.toString());
      current.clear();
      i += 1;
    } else if (ch == '\n' || ch == '\r') {
      if (ch == '\r' && i + 1 < csv.length && csv[i + 1] == '\n') {
        i += 1;
      }
      fields.add(current.toString());
      current.clear();
      records.add(List<String>.from(fields));
      fields.clear();
      i += 1;
    } else {
      current.write(ch);
      i += 1;
    }
  }
  if (current.isNotEmpty || fields.isNotEmpty) {
    fields.add(current.toString());
    records.add(List<String>.from(fields));
  }
  return records;
}

List<ManifestRow> parseManifestCsv(String csv) {
  final List<List<String>> records = _parseCsvRecords(csv)
      .where((List<String> r) => !(r.length == 1 && r.first.isEmpty))
      .toList();
  if (records.isEmpty) {
    return <ManifestRow>[];
  }
  final List<String> header = records.first;
  final List<ManifestRow> rows = <ManifestRow>[];
  for (final List<String> fields in records.skip(1)) {
    final Map<String, String> byName = <String, String>{};
    for (int i = 0; i < header.length && i < fields.length; i++) {
      byName[header[i]] = fields[i];
    }
    rows.add(ManifestRow(
      originalName: byName['original_name'] ?? '',
      newName: byName['new_name'] ?? '',
      originalPath: byName['original_path'] ?? '',
      newPath: byName['new_path'] ?? '',
      contentUri: byName['content_uri'] ?? '',
      status: byName['status'] ?? '',
    ));
  }
  return rows;
}

/// Rows in a safe undo order: a row is only offered once every pending row
/// that still occupies its original name has been restored first.
///
/// Plain reversal restores only one row of a rename chain (the first hit
/// reports the original as already existing). Rows caught in a cycle are
/// appended after the resolvable ones, in reverse manifest order, so no row
/// is ever dropped.
List<ManifestRow> undoOrder(List<ManifestRow> rows) {
  final List<ManifestRow> pending = rows.reversed.toList();
  final List<ManifestRow> ordered = <ManifestRow>[];
  while (pending.isNotEmpty) {
    final Set<String> pendingNew =
        pending.map((ManifestRow r) => r.newPath).toSet();
    final List<ManifestRow> ready = pending
        .where((ManifestRow r) => !pendingNew.contains(r.originalPath))
        .toList();
    if (ready.isEmpty) {
      break;
    }
    ordered.addAll(ready);
    pending.removeWhere(ready.contains);
  }
  ordered.addAll(pending);
  return ordered;
}
