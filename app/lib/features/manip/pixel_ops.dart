// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

File? defaultEditCopy(File source) {
  final String path = source.path;
  if (path.isEmpty) {
    return null;
  }
  final String dir = source.parent.path;
  final int dot = path.lastIndexOf('.');
  final String base = dot < 0 ? path.substring(dir.length) : path.substring(dir.length, dot);
  final String ext = dot < 0 ? '' : path.substring(dot);
  return File('$dir${base}_edit$ext');
}
