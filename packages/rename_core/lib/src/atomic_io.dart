// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

/// Writes [contents] to [file] atomically.
///
/// The text goes to a sibling `<file>.tmp` first (flushed to the OS),
/// then the temp file is renamed over the destination. An interrupted
/// write therefore leaves the previous manifest intact instead of a
/// truncated one, and a crash can never leave half a CSV where undo
/// expects a complete one.
void writeTextAtomically(File file, String contents) {
  final File tmp = File('${file.path}.tmp');
  try {
    tmp.writeAsStringSync(contents, flush: true);
    tmp.renameSync(file.path);
  } finally {
    if (tmp.existsSync()) {
      try {
        tmp.deleteSync();
      } on FileSystemException {
        // Cleanup must never mask the write error that brought us here.
      }
    }
  }
}
