# ADR-012 — Cloud erase cut, DCIM rename path, INTERNET (2026-12-10)

## Context
The 2026-12-08 re-audit left one P0 decision: the 4A cloud-erase path
(`erase_service.dart`) is unreachable in a release build (the main manifest
declares no `INTERNET`), accepts any HTTP-200 body as the output image, has
no timeout, and does not require HTTPS. The DCIM rename leg also had no ADR
(spec pack Package L / audit decision #4).

## Decision (Glenn, 2026-12-10)
- **Cloud erase is CUT.** The endpoint URL + consent settings, the cloud
  branch of `EraseService`, and their UI are removed. The on-device eraser
  (TFLite model with the deterministic local fallback, ADR-010) stays.
  No `INTERNET` permission is added. Vision is offline-first for erase.
- **DCIM rename path:** raw rename in a user-picked folder (validated by D2
  on the Moto G and by the Phase 5 round trips) remains the path.
  MediaStore stays deferred until evidence justifies it (K1 stays closed).
- If cloud erase ever returns, it needs a new ADR, a real endpoint contract
  test, HTTPS enforcement, a timeout, image-response validation, and the
  `INTERNET` permission.

## Consequences
- `SettingsStore` loses the eraser endpoint/consent keys (device prefs
  migrate silently: unknown keys are ignored).
- The eraser has a single engine; the engine selector disappears.
- No network surface remains in the app.
