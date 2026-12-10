# PERF-1 — Device performance baseline (baseline profiles + macrobenchmark)

- **Item:** PERF-1 (pass-3 gap #2). Finding: no device performance
  baseline.
- **Status on main `cef63f8` (verified by direct read): OPEN.** No
  `baseline-prof.txt`, no benchmark module, no macrobenchmark dependency.
- **License verdict: REUSABLE-GATED (Now in Android, Apache-2.0).**
  The baseline-profile module pattern is license-compatible in principle,
  gated on OSS-D2 + attribution. **OSS-D2 gate: Vision has no license
  file on main; nothing may be copied in until Glenn decides OSS-D2.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Now in Android**, `android/nowinandroid`, head `2982e63`
  (2026-10-20), **Apache-2.0 — reusable-gated.** Pattern: a `:benchmarks`
  module with the **baselineprofile plugin**, targeting the app module
  (`targetProjectPath = ":app"`); **one baseline-profile generator per
  journey** (Startup / ForYou / Bookmarks / Interests in Now in Android —
  Vision's journeys are Startup / Rename / Viewer / Slideshow), each
  collecting with `includeInStartupProfile = true` for the startup
  journey; metrics = **startup timing + JIT-compilation % + class-init
  %**; a **startup benchmark** that runs **4 compilation modes** (None /
  Partial+Disable / Partial+Require / Full) **× 20 iterations, COLD**;
  a **nightly workflow** (cron `42 4 * * *`, GMD pixel6Api33); and a
  **benchmark-rules.pro** that requires `-dontobfuscate`. **Key finding:
  `baseline-prof.txt` is NOT committed** — it is generated in CI and
  embedded at build time. Do not commit a generated profile. Attribution:
  Now in Android is Apache-2.0 — its own license entry is required in
  `THIRD_PARTY_LICENSES.md` if the pattern is lifted.

## Current state on main `cef63f8` (verified by direct read)

- No `baseline-prof.txt`, no benchmark module, no macrobenchmark
  dependency (verified by direct grep).
- No `benchmarks/` module exists.
- `native/` (the Gradle project — the benchmarks module would live here).

## Behavior to implement

1. Add a `:benchmarks` module with the **baselineprofile plugin**,
   targeting the app module.
2. **One baseline-profile generator per journey** (Startup / Rename /
   Viewer / Slideshow), each collecting with `includeInStartupProfile =
   true` for the startup journey.
3. Metrics: **startup timing + JIT-compilation % + class-init %**.
4. A **startup benchmark** running **4 compilation modes** (None /
   Partial+Disable / Partial+Require / Full) **× 20 iterations, COLD**.
5. A **nightly workflow** (cron, GMD device) — the workflow file is
   Glenn's browser step (the token lacks workflow scope; see the
   Council pilot's D-0004 for the same constraint).
6. A **benchmark-rules.pro** requiring `-dontobfuscate`.
7. **Do NOT commit `baseline-prof.txt`** — it is generated in CI and
   embedded at build time.

## Target

- `native/benchmarks/` (new module)
- `native/settings.gradle.kts` (include the benchmarks module)
- `.github/workflows/` (the nightly workflow — **Glenn's browser step**,
  token lacks workflow scope)

## Acceptance

- (a) A baseline profile is generated in CI for each journey.
- (b) The startup benchmark runs 4 compilation modes × 20 iterations,
  COLD, and reports startup timing + JIT % + class-init %.
- (c) No `baseline-prof.txt` is committed to the repo.
- (d) The nightly workflow exists and runs.

## Verification

- Gradle gate (the benchmarks module's own gate — run from the laptop).
- **Device / CI check** — the baseline is a device-side measurement;
  the host cannot verify it. PERF-1 is a device-side / spec-only item
  until the nightly workflow runs.

## Sequence

- After G10-1 (frame measurement) — the baseline needs frame
  measurements to exist before it can record them. G10-1 first, PERF-1
  on top of it.

## What NOT to lift

- A committed `baseline-prof.txt` (it is generated in CI, never
  committed).
- Now in Android code (reusable-gated — the *pattern* is the takeaway,
  and only after OSS-D2 + attribution).

## Sources

- Pass-3 report §3 (PERF-1); auto-copy spec (PERF-1 gap item); Perf
  audit (PERF-1).
