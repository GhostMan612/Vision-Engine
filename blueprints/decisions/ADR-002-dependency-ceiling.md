# ADR-002 — Dependency ceiling + justification gate

> Status: ACCEPTED 2026-09-14. v1 set resolved: rename_core (path),
> path_provider, shared_preferences, permission_handler, file_picker 12.3.0.

## Context
Media deps (`ffmpeg_kit`, `video_player`, `permission_handler`, `file_picker`, `tflite_flutter`) carry size, GPL, and win32-ceiling risks proven in tagger sessions.

## Decision
- v1 allowed without fresh ADR: `path`, `path_provider`, `shared_preferences`, `permission_handler`, `file_picker`, `intl`, `exif`, `image`, `mime`, `video_player` (preview only), `share_plus`, `flutter_lints`, `flutter_test`.
- Requires fresh ADR + operator sign-off: `ffmpeg_kit_flutter` (BP-04 only), `tflite_flutter` (BP-04 only), any Chaquopy/Python-in-APK, any cloud SDK, any `--major-versions` bump.
- `flutter pub upgrade --major-versions` is banned without a dedicated session.

## Amendments (2026-12-04, main `e5f25db` — shipped deps the v1 set never listed)

- `tflite_flutter: 0.12.1` — allowed per ADR-010 (on-device eraser, 2026-11-27).
- `ffmpeg_kit_flutter_new: ^5.0.0` — allowed per ADR-009/011 (MP4 slideshow, 2026-11-24/27; the original `ffmpeg_kit_flutter 6.0.3` does not compile on Flutter 3.47).
- `file_picker_platform_interface: 3.4.0` — direct dependency in `app/pubspec.yaml`, imported by `app/lib/features/slideshow/slideshow_screen.dart`; no ADR coverage — recorded here as an allowed direct dep (it is the platform interface of the already-allowed `file_picker`).
- `cupertino_icons: ^1.0.8` — in `app/pubspec.yaml` (template default); no imports found in `app/lib` — unused, kept as the template dep, not a functional dependency.
- `image: ^4.0.0` — allowed per ADR-002 (`image` was already in the v1 set; the Phase 3 pixel ops use it — recorded here for completeness).

## Consequences
Rename/viewer/simple-edit stay lean and shippable while advanced lane can't bloat the APK by accident.
