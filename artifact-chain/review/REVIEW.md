# Review guide — Vision-Engine

Written before the diff exists: review passes, severity definitions,
and merge thresholds. Tighten the thresholds for the project's real
risks — these defaults are a floor, not a ceiling.

## Severity definitions

- **P0 — merge blocker.** Wrong behavior that ships to the user, a
  safety or data-integrity violation, a red verification gate, a
  requirement with no implementation or no check. Fix in the same PR;
  no merge with an open P0. Deleting a finding file is a P0.
- **P1 — fix before merge unless explicitly deferred** with a reason
  recorded in the PR. Wrong-but-contained behavior, missing tests for
  new behavior, docs describing behavior that changed.
- **P2 — fix or file.** Edge cases, hardening follow-ups, naming drift.
  If deferred, file it as a dated note in the PR or a new intent —
  never silently dropped.

## Review passes (in order)

1. **Spec trace.** Every spec requirement maps to code or a check;
   every code change maps to a requirement. Orphans are findings.
2. **Rename safety.** Any path that renames, moves, or deletes a real
   file is traced from trigger to effect against the canonical Python
   semantics (`rename_camera_prefixes.py`): dry-run default, two-phase
   plan→execute, leading-prefix-only strip, never overwrite (collision
   = skip), sorted deterministic order, CSV manifest + `--undo`. A
   rename that happened must be stamped with its true outcome and
   restorable from the manifest — a rename stamped `skipped` that
   actually happened is a P0. Chained renames execute in dependency
   order in every port (Python, Dart, Kotlin); a plain-reversal undo
   that restores only part of a chain is a P0.
3. **SAF / permission boundary.** Media access is SAF-only. Grants are
   READ+WRITE (Glenn's decision, 15 Nov 2026); a persisted grant that
   cannot be re-validated degrades safely and never silently widens.
   No network path is assumed for rename, viewer, or simple edits.
4. **Manifest honesty.** The manifest (and any byte-proof) says what
   actually happened — nothing more. A manifest written after execute,
   written non-atomically, or missing a per-operation status is a P1;
   a manifest that lies about a rename is a P0.
5. **Losslessness.** Rename and metadata-view never transcode,
   re-encode, or strip bytes silently. EXIF edits are in-place via
   ExifInterface; export preserves the source extension. A byte-changing
   op without explicit operator opt-in + write→read-back verification
   is a P0.
6. **Native boundary.** Interface contracts match on both sides:
   function and endpoint names, argument keys, constants, and error
   shapes agree — Dart ↔ Kotlin platform channels, native ↔ Flutter
   shell. Check both sides of every boundary the change touches.
   `buildPlan` semantics must remain behavior-identical to the Dart
   port / parity goldens.
7. **Failure behavior.** Every new failure mode is surfaced in words
   and leaves the system usable. Silent fallbacks and swallowed return
   values are findings. A review alone never satisfies a runtime,
   device, or integration check: the Flutter/Gradle gates on Glenn's
   laptop are the acceptance authority for native and Flutter code,
   and device results are recorded in
   `docs/qa/runs/<date>_<sha>.json`.
8. **Docs.** The docs that describe the changed behavior match the
   shipped behavior. Stale wording is a P1. The handbook index
   (`docs/handbooks/README.md`) is append-only in practice: a merge
   that drops index entries is a P1 against the merge, fixed by
   restoring the entries.

## Merge thresholds

- No open P0. No red verification gate — that includes the manifest
  gate (`make_reference_manifest.py --check` exit 0,
  `verify_reference.py` exit 0) and the chain-consistency check (no
  orphan requirements, no orphan tasks).
- Verification claimed in the plan is recorded (command, result, and
  where it ran). A review alone never satisfies a runtime, device, or
  integration check.
- For high-cost changes (data mutation, money, security): independent
  review pass — reviewer pass is not the builder's pass. Rename work
  is always high-cost.
- Project law honored: branching, staging, approval, and secrets rules
  from `RULES.md` (which wins every conflict).

## What review does not do

Review does not re-decide the intent. If review finds the intent itself
wrong, that is a reversal: record it dated in the intent (reason, what
it supersedes) and re-run the gates; do not quietly rewrite the intent
mid-review.
