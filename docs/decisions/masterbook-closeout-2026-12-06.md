# Masterbook buildout — closeout decisions (Glenn, 6 Dec 2026)

60 sets across all 13 repos. Zero book-sized Matrix gaps left. Buildout closed.

Source: `~/workspace/your_files/masterbook-closeout-decisions-2026-12-06.md` (Glenn's six
closeout calls, 6 Dec 2026). Copied in full below; repo-relevant calls are flagged first.

## Repo-relevant calls — Vision-Engine

### QA D15 — MOST RELEVANT (adopted verbatim)

> Adopt the v1.2 M15 fields verbatim. One JSON file per run:
> `docs/qa/runs/<date>_<sha>.json` (avoids git merge conflicts across PR
> branches). Status enum: `pass | fail | flaky | quarantined`.

This settles the open D15 question from the QA v1.2 delta track
(`~/workspace/ve-audit-qa12-1-findings.md`, verdict 0/0/0, no new findings):
the track recommended one-file-per-run under `docs/qa/device_results/` with the
same enum — Glenn's call keeps the shape and the enum, and fixes the path to
`docs/qa/runs/<date>_<sha>.json`. Glenn's path wins over the track's
`docs/qa/device_results/<timestamp_utc>_<suite_name>.json` suggestion.

Glenn's D15 overrides the audit's "single accumulating file is fine"
recommendation — one-file-per-run, not `docs/qa/device_results.json`.

Applies to the G2 real-shot smoke when it runs (the eight v1.2 fields verbatim
— `timestamp_utc`, `suite_name`, `device_model`, `android_api`, `git_sha`,
`cold_start_ms`, `peak_rss_mb`, `status` — plus the rename evidence
before/after SHA-256 as run-specific evidence, per the QA12 track).

### CV v1.1 finding — live catch, repo-relevant (NOT a closeout call)

`tfliteMask()` creates a NEW TFLite Interpreter on every erase — no warmup,
reuse, or single-slot guard (`tflite_mask.dart:22` calls `_createInterpreter()`
per invocation, reloading the 249,537-byte `selfie_segmenter.tflite` asset and
constructing a fresh `Interpreter.fromBuffer(...)`, zero caching in `app/lib/`;
no leak — `close()` in `finally`). Fix shape (CV-D11): one warm Interpreter
reused behind a single-slot guard, dummy warmup tensor on load, closed on
dispose. Filed as CV11-1 (MINOR, Batch C, 5 Dec 2026, NOT RECONCILED). No open
PR covers it. Glenn-led code build from here.

### Flutter D1/C9 — ADJACENT (Vision-Engine is a Flutter app)

> C9 stays parked until the D1 product call — which Flutter apps, if any, to
> monetize.

Vision-Engine is one of the Flutter apps the D1 product call covers. No action
for this repo until Glenn makes the D1 call.

## The six calls in full

```
- QA D15: Adopt the v1.2 M15 fields verbatim. One JSON file per run:
  docs/qa/runs/<date>_<sha>.json (avoids git merge conflicts across PR
  branches). Status enum: pass | fail | flaky | quarantined.
- Geo D14: Pin the glyph builder to an exact version in package.json
  (never bare npx). Build Latin + extended ranges 0-255 through 768-1023
  for one compact fontstack (Noto Sans Regular/Bold). Extend the Pack 9
  §4 CI check to fail if assets/glyphs/ contains only .keep stubs.
- TS MCP D12: Pin floor = @modelcontextprotocol/server@^2.4.0 AND
  @modelcontextprotocol/node. Flag the v1.1 toNodeHandler import line
  as do-not-paste.
- Godot D11: Adopt the v1.1 in-frustum warmup wording. Require an active
  3D camera frustum; skip on pure-2D gl_compatibility loading screens.
- Federal D11: The v1.1 table row IS the spec — 5% compounded annually
  to Mar 24, 1986, then DOI general rate. Implement the two-phase
  function fresh in code, with tests pinned to both Federal Register
  notices (76 FR 43699; 78 FR 11160).
- Flutter D1/C9: C9 stays parked until the D1 product call — which
  Flutter apps, if any, to monetize.
```

Notes (from the source file):
- QA D15 overrides the audit's "single accumulating file is fine"
  recommendation — Glenn chose one-file-per-run.
- Pivot queued after closeout (not yet authorized as builds): merging
  PRs and fixing the live code catches — Pathfinder/Vault DNS-rebinding
  403, API 31+ data_extraction_rules.xml, IndiOSINT's inbound drop.

## Not applicable to Vision-Engine

- **Geo D14** — no MapLibre glyph/label surface in this repo (no
  `assets/glyphs/`, no glyph builder, no fontstack).
- **TS MCP D12** — no TypeScript MCP server surface in this repo.
- **Godot D11** — no Godot surface in this repo.
- **Federal D11** — no federal trust / probate accounting surface in this repo.
