# CLAUDE.md — Vision-Engine

Session brief for the Vision-Engine council pilot. Keep this file to
about one page. Detail belongs in skills and in the chain artifacts,
not here.

## The artifact chain (read first)

This project builds with an artifact chain. See `CHAIN.md` for the loop.

- `intent/<slug>.md` — the why. One per change.
- `spec/<slug>.md` — the what. Written from the accepted intent.
- `plan/<slug>.md` — the how. Written from the approved spec.
- `review/REVIEW.md` — review passes, severities, merge thresholds.
- `templates/` — blank templates. Copy them; don't edit in place.
- `skills/` — grilling, spec-generation, plan-generation, review,
  decision-capture skills.

Gates: intent accepted → spec; spec approved → implementation; review
passed → merge. A reversal (intent edited after the first spec commit)
is recorded as a dated entry in `decisions/DECISIONS.md`, never a
silent rewrite. Glenn alone merges.

## Project

Vision-Engine is an Android-first camera-file studio: safe rename of
Android camera prefixes (`IMG_`/`VID_`) + metadata viewer + simple
lossless manipulation. `rename_camera_prefixes.py` is CANONICAL — the
Dart/Kotlin ports must stay behavior-identical to it (see
`blueprints/FLUTTER_REFERENCE_BASELINE.md` and the parity goldens).
Done means: the renamer + viewer work end to end on device, the
manifest is honest about what happened, and undo restores it.

## Stack & commands

- Python (canonical renamer, stdlib only): `python
  rename_camera_prefixes.py <dir> --verbose`; suite `python -m
  pytest tests/ -q` (48 passed on main `4d08677`).
- Manifest gate: `python tools/make_reference_manifest.py --check`
  and `python tools/verify_reference.py` — both exit 0, or the gate
  is red. Regenerate the manifest from a clean worktree whose contents
  exactly match the commit (`python
  tools/make_reference_manifest.py`).
- Chain-consistency check: `bash artifact-chain/evals/check-chain.sh
  artifact-chain`.
- Flutter app (`app/`): `flutter analyze --no-pub`, `flutter test`.
  Pure-Dart engine (`packages/rename_core/`): `dart analyze`, `dart test`.
- Native (`native/`): Gradle gate
  `.\gradlew.bat :vision-core:test :vision-android:testDebugUnitTest
  :vision-app:testDebugUnitTest :vision-app:lintDebug` (+
  `:vision-app:assembleDebug` for the full gate). Laptop only.
- Device: BLU B160V (`7040016025040287`), Android 14 / API 34.
  Device results go in `docs/qa/runs/<date>_<sha>.json` (status
  pass | fail | flaky | quarantined).

## Conventions & constraints

- `RULES.md` wins every conflict. Read it before repo work.
- Genesis header on every new `.dart`/`.kt`/`.py` file; no other
  comments in code. Exception, recorded in
  `decisions/DECISIONS.md` (D-0005): `tools/chain-mcp/server.py` and
  its smoke test are vendored byte-identical to the sovereign-chain
  reference — do not add headers to them.
- Full code only, no TODO stubs. Explicit git paths only, never
  `git add .` / `-A`, never force-push.
- SAF only for media access. `rename_camera_prefixes.py` semantics
  are frozen: dry-run default, two-phase plan→execute,
  leading-prefix-only strip, never overwrite (collision = skip),
  sorted deterministic order, CSV manifest + `--undo`.
- No Chaquopy / Python-in-Android in this repo. Synthetic data only
  in tests/fixtures.
- Human builds in Android Studio. Glenn's laptop Gradle/Flutter gates
  are the acceptance authority for native/Flutter code; those gates
  cannot run on this VM. Never claim a gate passed that did not run.

## Read before touching code

1. The intent and spec for the change you are working on.
2. The plan's task list and proof requirements.
3. `review/REVIEW.md` — the bar the diff will be held to.
4. `RULES.md` — canonical law. Then `SESSION_HANDOFF.md` (live state)
   and `blueprints/CURRENT_STATE.md`.
