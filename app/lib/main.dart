// ============================================================
// As Above, So Below. As Within, So Without.
// The Future Dictates the Past and the Past is Always Present.
// ============================================================
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:path_provider/path_provider.dart';

import 'adapters/local_rename_adapter.dart';
import 'features/erase/erase_screen.dart';
import 'features/manip/manip_screen.dart';
import 'features/slideshow/slideshow_screen.dart';
import 'features/probe/probe_screen.dart';
import 'features/rename/dcim_screen.dart';
import 'features/rename/rename_screen.dart';
import 'features/settings/settings_screen.dart';
import 'settings_store.dart';

void main() {
  runApp(const VisionApp());
}

class VisionApp extends StatelessWidget {
  const VisionApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Vision Engine',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.teal),
        useMaterial3: true,
      ),
      home: const HomeShell(),
    );
  }
}

class _Boot {
  const _Boot(this.docs, this.adapter, this.settings);

  final Directory docs;
  final LocalRenameAdapter adapter;
  final SettingsStore settings;
}

class HomeShell extends StatefulWidget {
  const HomeShell({super.key});

  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int _index = 0;
  _Boot? _boot;
  String? _bootError;

  @override
  void initState() {
    super.initState();
    _start();
  }

  Future<void> _start() async {
    _bootError = null;
    try {
      final Directory docs = await getApplicationDocumentsDirectory();
      final Directory demo = Directory(
        '${docs.path}${Platform.pathSeparator}vision_demo',
      );
      if (!demo.existsSync()) {
        demo.createSync(recursive: true);
      }
      final SettingsStore settings = await SettingsStore.load();
      if (!mounted) {
        return;
      }
      setState(() {
        _boot = _Boot(docs, LocalRenameAdapter(demo), settings);
      });
    } catch (e) {
      if (!mounted) {
        return;
      }
      setState(() {
        _bootError = 'Startup failed: $e';
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final _Boot? boot = _boot;
    if (boot == null) {
      final String? error = _bootError;
      if (error != null) {
        return BootErrorView(message: error, onRetry: _start);
      }
      return const Scaffold(
        body: Center(child: CircularProgressIndicator()),
      );
    }
    final List<Widget> tabs = <Widget>[
      RenameScreen(adapter: boot.adapter, settings: boot.settings),
      DcimScreen(settings: boot.settings),
      EraseScreen(settings: boot.settings),
      ManipScreen(),
      SlideshowScreen(),
      ProbeScreen(baseDir: boot.docs),
      SettingsScreen(settings: boot.settings),
    ];
    return Scaffold(
      appBar: AppBar(title: const Text('Vision Engine')),
      body: IndexedStack(index: _index, children: tabs),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (int value) {
          setState(() {
            _index = value;
          });
        },
        destinations: const <Widget>[
          NavigationDestination(
            icon: Icon(Icons.drive_file_rename_outline),
            label: 'Rename',
          ),
          NavigationDestination(
            icon: Icon(Icons.folder_copy),
            label: 'DCIM',
          ),
          NavigationDestination(
            icon: Icon(Icons.auto_fix_high),
            label: 'Erase',
          ),
          NavigationDestination(
            icon: Icon(Icons.auto_fix_high),
            label: 'Manip',
          ),
          NavigationDestination(
            icon: Icon(Icons.slideshow),
            label: 'Slideshow',
          ),
          NavigationDestination(
            icon: Icon(Icons.smartphone),
            label: 'Probe',
          ),
          NavigationDestination(
            icon: Icon(Icons.settings),
            label: 'Settings',
          ),
        ],
      ),
    );
  }
}

class BootErrorView extends StatelessWidget {
  const BootErrorView({
    required this.message,
    required this.onRetry,
    super.key,
  });

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: <Widget>[
              Text(message, textAlign: TextAlign.center),
              const SizedBox(height: 12),
              FilledButton(
                onPressed: onRetry,
                child: const Text('Retry'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
