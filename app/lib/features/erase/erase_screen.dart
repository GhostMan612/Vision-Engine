// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'package:file_picker_platform_interface/file_picker_platform_interface.dart';
import 'package:flutter/material.dart';

import 'erase_service.dart';

class EraseScreen extends StatefulWidget {
  const EraseScreen({super.key});

  @override
  State<EraseScreen> createState() => _EraseScreenState();
}

class _EraseScreenState extends State<EraseScreen> {
  final EraseService _service = EraseService();
  final List<String> _log = <String>[];
  String _path = '';
  EraseReceipt? _receipt;
  bool _running = false;

  Future<void> _pick() async {
    final List<PlatformFile> result =
        await FilePickerPlatform.instance.pickFiles(type: FileType.image);
    if (result.isEmpty || result.first.path == null) {
      return;
    }
    if (!mounted) {
      return;
    }
    setState(() {
      _path = result.first.path!;
    });
  }

  Future<void> _run() async {
    if (_path.isEmpty || _running) {
      return;
    }
    setState(() {
      _running = true;
    });
    final EraseReceipt receipt = await _service.eraseBackground(_path);
    if (!mounted) {
      return;
    }
    setState(() {
      _receipt = receipt;
      _log.insert(
        0,
        '${receipt.usedFallback ? 'local fallback' : 'on-device model'}: '
        '${receipt.changed ? 'changed' : 'no change'}',
      );
      _running = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Background Eraser')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: <Widget>[
          const Text(
            'On-device eraser (ADR-010; cloud path cut per ADR-012). '
            'The source is never modified: the result is written as an '
            '`_edit` copy beside it.',
            style: TextStyle(fontStyle: FontStyle.italic),
          ),
          const SizedBox(height: 8),
          ListTile(
            title: const Text('Source file'),
            subtitle: Text(_path.isEmpty ? 'not picked' : _path),
            trailing: const Icon(Icons.folder_open),
            onTap: _pick,
          ),
          const SizedBox(height: 8),
          FilledButton.icon(
            onPressed: _run,
            icon: const Icon(Icons.auto_fix_high),
            label: const Text('Erase background'),
          ),
          const Divider(),
          if (_log.isNotEmpty) Text(_log.first),
          if (_receipt != null)
            ListTile(
              title: Text('Result: ${_receipt!.changed ? 'changed' : 'no change'}'),
              subtitle: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: <Widget>[
                  for (final String w in _receipt!.warnings) Text('warn: $w'),
                  if (_receipt!.outPath.isNotEmpty) Text(_receipt!.outPath),
                ],
              ),
            ),
        ],
      ),
    );
  }
}
