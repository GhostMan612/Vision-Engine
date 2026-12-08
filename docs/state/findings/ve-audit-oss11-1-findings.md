# OSS Licensing / SBOM 10-Pack v1.1 Delta Audit — Vision-Engine (handbook lens)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-oss11-1` (detached at `4d08677`, read-only; no edits, commits, or pushes — clean at finish)
**Handbook:** `~/workspace/research_notes/oss-licensing-compliance-sbom-master-handbook-notes.md`, v1.1 Revision section (lines 17–110) — the delta scope; source PDF in draft PR #37 (head `a739cec`, MERGEABLE/UNSTABLE, CI fail — manifest-check pattern, coordinator's queue; not touched)
**Baseline:** v1 LIC audit (`~/workspace/ve-audit-lic-1-findings.md`, 0/0/2) — read for dedup before filing.

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 2 MINOR.**
One real gate hole (the severity filter misses unknown licenses) and one placement-text defect (PR #37's README repeats two already-corrected claims). The headline work of this track is not a finding: **C1 is CLOSED, C3 is RESOLVED, D11's SHAs are resolved, and D12's carve-out mechanism is designed** (see §3–§4). v1.1 is a narrow, honest patch — 4 change sites, all verified against the PR #37 PDF blob itself.

## New findings

### OSS11-1 (MINOR) — Pack 9 gate's severity filter does not block unknown licenses

**Rule:** Pack 9 Hard Block tier as printed ("Blocks PR on GPL/AGPL/CC-BY-NC/Unknown!") + the v1.1 exit-code comment ("allowlist own GPL-3.0 in policy"). A gate that claims to block "Unknown" must actually fail on an unrecognized license.

**Evidence:**
- The v1 suspicion is RESOLVED — and it was wrong in the direction that matters. Trivy license findings **do** carry severity. Trivy's own docs ("How Trivy license scanning works"): "It uses the Google License Classification to categorize licenses into several levels, which are then mapped to specific severities." The mapping table, verbatim from the docs:
  | Classification | Severity |
  |---|---|
  | Forbidden | CRITICAL |
  | Restricted | HIGH |
  | Reciprocal | MEDIUM |
  | Notice | LOW |
  | Permissive | LOW |
  | Unencumbered | LOW |
  | Unknown | UNKNOWN |
  "Note: Licenses that Trivy fails to recognize are classified as `UNKNOWN`."
  Corroborated in code: `pkg.go.dev/github.com/aquasecurity/trivy/pkg/types` — `DetectedLicense` carries a `Severity string` field alongside `Category LicenseCategory`. The deckhouse Trivy policy doc prints the identical table.
- Consequence for the gate as printed (`scanners: "license"`, `severity: "HIGH,CRITICAL"`, `exit-code: "1"`, verified verbatim in the v1.1 PDF at lines 515–517): GPL-3.0 → Restricted → HIGH → **blocks** (the Hard Block tier works for the license it cares most about). AGPL-3.0 / CC-BY-NC-4.0 → Forbidden → CRITICAL → **blocks**. LGPL → Reciprocal → MEDIUM → passes (correct — that is the Review Required tier, not Hard Block). MIT/Apache-2.0 → Notice → LOW → passes.
- The residual hole is exactly one class: **Unknown → UNKNOWN never matches `HIGH,CRITICAL`**, so a license Trivy cannot recognize (NOASSERTION / unrecognized) slips through the filter and the gate passes it silently — while the book's own Hard Block tier names "Unknown!" as a blocking class. The gate as printed is fail-closed for every named copyleft family and fail-open for the one class whose whole point is "we could not tell what this is."
- **Fix shape:** `severity: "UNKNOWN,HIGH,CRITICAL"` in the Trivy step (one token in the draft workflow). The `UNKNOWN` entry is what makes the "Unknown!" half of the Hard Block comment true.
- Severity is MINOR, not MAJOR: the gate exists nowhere yet (zero license/SBOM CI gates in any repo — C13); the fix lands in a draft workflow before the gate ever runs.
- **PR plan (one line):** `.github/workflows/license-sbom-gate.yml` (new, draft-from-here — workflow edits are token-blocked for this VM, Glenn applies via browser) with `severity: "UNKNOWN,HIGH,CRITICAL"` + `tools/check_license_gate.py` (new, stdlib-only, see D12 below) + a test for the checker; laptop verify: run the checker against a fixture Trivy JSON containing an UNKNOWN-license package and confirm exit 1, and against the waived fixture and confirm exit 0; merge criteria: gate green on a PR that adds no new license, red on a fixture PR that adds an unwaived GPL dep.

### OSS11-2 (MINOR) — PR #37's README entry repeats two claims this program already corrected

**Rule:** Placement text must not re-introduce corrections the audits already filed. PR #37's `docs/handbooks/README.md` OSS section (added by this placement — the whole section is `+` lines in the PR #37 diff vs main) carries two stale lines.

**Evidence:**
- (a) The ML Kit/CameraX claim, verbatim from the PR #37 README diff: "Pack 5's native .so blind spot is live: ML Kit / CameraX AARs carry forced pins for bundled .so files that are 16 KB-aligned (android/app/build.gradle.kts:161–175) — those pins are the manual JSON entries Pack 5 wants under config/licenses." This is the v1 LIC audit's correction #1, already recorded as WRONG for Vision: zero `mlkit`/`camerax`/`barhopper` hits in Vision (re-verified this track — zero hits; the only "CameraX" string in the worktree is a `docs/handbooks/README.md` mention of the Performance Profiling book's Pack 6 topic list, not a dependency). Those pins are Recovery's (Play Billing notes C20). The placement text re-introduces the false claim into the repo's own docs.
- (b) The C3 premise, verbatim from the PR #37 README diff: "C3 — scanners: \"license\" + severity HIGH,CRITICAL is suspect (license findings carry no severity)." Resolved by this track (see OSS11-1): license findings DO carry severity — Forbidden→CRITICAL, Restricted→HIGH, etc., per Trivy's own docs. The README states the old suspicion as current fact.
- Both lines are in an unmerged draft PR, so the blast radius is one README section — but the section is exactly what a future reader will trust as the repo's record of the book.
- **Fix shape:** two-line edit to `docs/handbooks/README.md` (OSS section) on the PR #37 branch before merge: delete the ML Kit/CameraX sentence (replace with the LIC correction — Vision's native .so surface is the Flutter engine + `ffmpeg-kit-full-gpl` AAR + tflite plugin, and the gap is that no attribution surface exists at all); rewrite the C3 line to the resolved mapping ("license findings carry Trivy severities — Forbidden→CRITICAL, Restricted→HIGH — but UNKNOWN never matches HIGH,CRITICAL; see OSS11-1"). Optional, not a finding: append D11/D12 to the section's Decisions line — the v1.1 decisions are not mentioned in the README at all.
- Severity is MINOR: docs-only, in an unmerged draft.
- **PR plan (one line):** `docs/handbooks/README.md` (OSS section, on the PR #37 branch) — the two-line correction above; laptop verify: `git diff` shows only the README lines changed; fold into the coordinator's manifest-regen pass before merge (no separate PR needed).

## Delta adjudication (v1.1 change sites, verified against the PR #37 PDF blob)

Every site below was verified from the PDF in PR #37's head (`a739cec`), not from the notes' summary: blob extracted via `git cat-file blob origin/pr-37-head:docs/handbooks/oss_licensing_compliance_sbom_complete_masterbook_v1_1.pdf`, read with `pdfinfo` + `pdftotext -layout`. Blob is **1,494,330 bytes** (matches the notes' +2,061 exactly), **12 pp A4**, PDF 1.4, Producer pypdf, Title "Open-Source Licensing, Commercial Compliance & SBOM Governance — Complete 10-Pack Masterbook (v1.1 Patched)", Author "Sovereign Engineering Masterbook Series". v1.1 is in place. Diff vs main is exactly 2 files (`docs/handbooks/README.md` + the v1.1 PDF).

### Site 1+2 — C1 FIXED, now CLOSED for Vision's lens

- v1.1 PDF line 387: "Dual-licensed frameworks (JUCE/Tracktion GPLv3 vs. Commercial)". Line 398: "GPLv3 (not AGPLv3—no SaaS network-use trigger)". The AGPLv3 mislabel is gone from both sites, and the consequence (no AGPL network-use trigger) is now stated.
- `AGPLv3` appears exactly **2×** in the whole v1.1 PDF: line 254 (the Pack 1 taxonomy table — AGPLv3 as a license family, legitimate) and line 398 (the correction itself). Zero remaining AGPLv3 mislabels of JUCE/Tracktion.
- Vision-side: zero `juce`/`tracktion` hits in code (verified — the only hit tree-wide is the handbook README's mention of the Profiling book's topic list); zero `agpl` hits anywhere. **C1 is closed for Vision.** Do not cite "AGPL" for JUCE/Tracktion anywhere.
- Wording loss noted, not filed: "and license keys" was dropped from the tracking sentence ("Track revenue thresholds explicitly"). License-key tracking is kept as a TCS-side practice (notes D7). **N/A for Vision** — the app has no license-key surface (LIC track: zero license surfaces in either shell).

### Site 3 — C2 PARTIALLY FIXED; the SHA half is now RESOLVED (D11)

- Fragment charge — **answered**, verified from the PDF (lines 499–517): header "(Complete, SHA-Pinned Fail-Closed CI Gate)", `on: [pull_request, push]` (:501), `jobs: license-audit:` + `runs-on: ubuntu-latest`, a complete step list, checkout present. The workflow is no longer a fragment.
- Full workflow block as printed (PDF lines 499–517, verbatim):
  ```
  # .github/workflows/license-sbom-gate.yml (Complete, SHA-Pinned Fail-Closed CI Gate)
  on: [pull_request, push]
  jobs:
    license-audit:
      runs-on: ubuntu-latest
      steps:
         - uses: actions/checkout@<40-char-commit-sha>        # pin exact commit SHA (never @v4)
         - uses: anchore/sbom-action@<40-char-commit-sha>     # CycloneDX 1.7 JSON (never @v0)
           with: { format: "cyclonedx-json", output-file: "sbom.cdx.json" }
         - uses: aquasecurity/trivy-action@<40-char-commit-sha> # never @master!
           with:
             scan-type: "sbom"
             scan-ref: "sbom.cdx.json"
             scanners: "license"
             severity: "HIGH,CRITICAL"
             exit-code: "1" # For GPLv3-by-design repos, allowlist own GPL-3.0 in policy
  ```
  Note the Trivy step scans the SBOM (`scan-type: "sbom"`, `scan-ref: "sbom.cdx.json"`) — the waiver design in D12 matches on SBOM package PURLs for exactly this reason.
- SHA charge — **RESOLVED by this track.** Real 40-char SHAs, resolved via `gh api` and cross-checked by two independent paths (tag-ref dereference + `commits/<tag>`, both agreeing):
  | Action | Tag (latest at audit) | Published | Full commit SHA |
  |---|---|---|---|
  | `actions/checkout` | `v7.0.1` | 2026-07-20 | `3d3c42e5aac5ba805825da76410c181273ba90b1` |
  | `anchore/sbom-action` | `v0.24.4` | 2026-11-23 | `dfcb83b97731532d72be422cbc51ee64adb6fd56` |
  | `aquasecurity/trivy-action` | `v0.36.0` | 2026-04-22 | `ed142fd0673e97e23eac54620cfb913e5ce36c25` |
  Fallback (previously verified in the QA notes, still valid for its tag): `actions/checkout` v4.2.2 → `11bd71901bbe5b1630ceea73d27597364c9af683`. The gate should pin the current latest above; v4.2.2 is the fallback only if the runner fleet is pinned older.
- Still missing from the printed gate (verified from the PDF block — bare `- uses:` steps, zero `permissions:` / workflow-`name:` / step-`name:` hits in the block): a workflow `name:`, a `permissions:` block, and step names. No JDK/Android setup was added — correct, a pure SBOM/license gate needs none. The corrected gate draft is in §4 below.
- **Push-trigger consideration (not a finding):** `on: [pull_request, push]` runs the gate on push to main too. A push-to-main failure is post-merge (fix-forward), while a PR failure blocks the merge. Keep both triggers while main is unprotected (QAD-4 — direct pushes to main are possible); once branch protection lands, PR-only is the tighter shape. Recorded for OSS-D3.
- **Urgency note on SHA-pinning trivy-action specifically:** two secondary sources (attested-delivery.github.io, devopsness.com, both accessed via search 5 Dec 2026) report CVE-2026-33634 — in March 2026 the `aquasecurity/trivy-action` version tags were force-pushed to credential-stealing malware, with SHA-pinning named as the remediation. NOT independently verified against the advisory itself — label it reported, not confirmed — but it makes the `ed142fd0…` pin above non-negotiable rather than merely preferred.

### Site 4 — C5 PARTIALLY FIXED; the carve-out is now DESIGNED (D12)

- Carve-out named in two places, verified in the PDF: exit-code comment "For GPLv3-by-design repos, allowlist own GPL-3.0 in policy" (:517) and the tier table "Fails PR (exempt own GPL-3.0 on GPLv3-by-design repos)" (:533). Real improvement over v1, which never considered a GPL-first repo.
- Still not carried into Pack 10 (verified — Packs 1–5, 7, 8, 10 are text-identical per the notes' diff, and the PDF confirms it): decoder row line 92, "Block GPL/research deps on pull — Fail-closed Trivy SBOM license scan — CI Gate — Pack 9", still reads as unconditional. Golden Rule 9 likewise. The design below reconciles the Pack 10 reading without editing the book (v1.1-patched; the unconditional wording is a book-side gap for the next revision).

## Decisions

### D11 (v1.1) — RESOLVED: real SHAs + permissions:/name: for the Pack 9 gate

SHAs are in the table above (§3, Site 3). The corrected gate draft (DRAFT — workflow edits are token-blocked for this VM; Glenn applies via browser when OSS-D3 lands it):

```yaml
# .github/workflows/license-sbom-gate.yml — DRAFT (OSS11-1 + D11 + D12 applied)
# Corrected reading of Pack 10 decoder row / Golden Rule 9: block GPL-*, AGPL-*,
# CC-BY-NC* and NOASSERTION/unknown EXCEPT entries pinned by PURL in
# .license-waivers.json with a live review_by date (see D12).
name: license-sbom-gate
on: [pull_request, push]
permissions:
  contents: read
jobs:
  license-audit:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
      - name: Generate SBOM (CycloneDX 1.7 JSON)
        uses: anchore/sbom-action@dfcb83b97731532d72be422cbc51ee64adb6fd56 # v0.24.4
        with: { format: "cyclonedx-json", output-file: "sbom.cdx.json" }
      - name: Scan licenses with Trivy (JSON out, checker owns the verdict)
        uses: aquasecurity/trivy-action@ed142fd0673e97e23eac54620cfb913e5ce36c25 # v0.36.0
        with:
          scan-type: "sbom"
          scan-ref: "sbom.cdx.json"
          scanners: "license"
          severity: "UNKNOWN,HIGH,CRITICAL"
          format: "json"
          output: "trivy-licenses.json"
          exit-code: "0"
      - name: Apply waiver file, fail on unwaived findings
        run: python3 tools/check_license_gate.py trivy-licenses.json .license-waivers.json
```

Notes on the draft: `permissions: contents: read` suffices for this gate as printed (no SARIF upload step — if one is added later, add `security-events: write`). `exit-code: "0"` on the Trivy step is deliberate — the checker owns the pass/fail verdict so the waiver logic is in one place. If the SARIF upload is ever added, `limit-severities-for-sarif` is a separate concern, not this gate's.

### D12 (v1.1) — DESIGNED: the Vision GPL carve-out mechanism

**Vision's shape is not Tagger's.** Tagger IS GPLv3 by design (root LICENSE is the full GPL-3.0 text); Vision is NOT GPL-first by design — its own code is unlicensed (OSS-D2, Glenn's call) — but it SHIPS a GPL binary deliberately: `ffmpeg-kit-full-gpl:2.3.0` via `ffmpeg_kit_flutter_new` 5.0.0, encoding with libx264 (ADR-011 records the GPL-3.0 effect; LIC-1 is the missing attribution). A naive "block GPL-*" gate fails Vision's own build on its deliberate dependency on every PR, forever, until waived. The carve-out is therefore a **pinned waiver for a named dependency**, not a repo-wide exemption.

**Mechanism (primary — deterministic, tool-agnostic): JSON + checker script.**
1. Trivy emits JSON with `exit-code: "0"` (see the draft gate above).
2. A Python stdlib-only checker (`tools/check_license_gate.py`, new — repo convention is stdlib-only Python) reads `trivy-licenses.json` + `.license-waivers.json`, drops findings whose package PURL matches a **live** waiver entry, and exits 1 iff any remaining finding has severity UNKNOWN, HIGH, or CRITICAL.
3. The waiver file (new, repo root) — exact schema, Vision's two entries:
```json
{
  "version": 1,
  "waivers": [
    {
      "purl": "pkg:pub/ffmpeg_kit_flutter_new@5.0.0",
      "license": "GPL-3.0-or-later",
      "justification": "Deliberate: ADR-011 records the GPL-3.0 effect; the slideshow encodes with libx264, which requires the Full GPL build. Attribution is LIC-1's THIRD_PARTY_LICENSES.md.",
      "review_by": "2027-12-05",
      "scope": "repo-wide"
    },
    {
      "purl": "pkg:maven/com.antonkarpenko/ffmpeg-kit-full-gpl@2.3.0",
      "license": "GPL-3.0-or-later",
      "justification": "The GPL binary inside the Flutter plugin — the .so that actually ships in the APK. Same ADR-011 basis as the Pub package entry.",
      "review_by": "2027-12-05",
      "scope": "repo-wide"
    }
  ]
}
```
Both PURLs are listed because the SBOM may surface either depending on scan depth (the Pub package from `pubspec.lock`, the Maven AAR from the Gradle graph). The checker matches on exact PURL + version; a version bump re-triggers the gate (the waiver does not silently carry forward). A waiver is honored **only while `review_by` is in the future** — an expired waiver fails the build with "waiver expired, re-review", per the notes' Versioned Waiver Allowlist rule (expiry dates). The 12-month review date above is a draft value; Glenn sets the cadence.
4. **Pack 10 reconciliation (the corrected reading):** the decoder row ("Block GPL/research deps on pull requests — Fail-closed Trivy SBOM license scan") and Golden Rule 9 ("block GPL-*, AGPL-*, CC-BY-NC*, and NOASSERTION before code merges to main") are read as "...EXCEPT entries pinned by PURL in `.license-waivers.json` with a live `review_by` date." That reading is recorded in the gate file's header comment (see the draft above) and in `THIRD_PARTY_LICENSES.md` (LIC-1's file, which names the GPL binary and points at the waiver). The book itself is not edited — v1.1 is patched and the unconditional wording is a book-side gap for the next revision.
5. **MM-D6 tie-in:** this waiver is the "accept the GPL-3.0 effect" branch of MM-D6. If Glenn instead chooses the LGPL build + MediaCodec, both waiver entries are deleted (the GPL dependency leaves the tree) and the gate becomes unconditional — no policy change needed, the waiver file simply empties.

**Alternative (Trivy-native): OPA ignore-policy.** `trivy-action` exposes an `ignore-policy` input ("filter vulnerabilities with OPA rego language" — verified in the action's `action.yaml`, 25+ inputs) and a `trivy-config` input for a checked-in `trivy.yaml`. A Rego policy could drop license findings matching a waived PURL inside Trivy itself. Kept as the alternative, not the primary: the Rego rule shape for license findings was NOT verified at field level against Trivy's docs — it must be validated at build time — while the JSON + checker script is fully specifiable now and deterministic regardless of the action's policy evaluation.

**Rejected: trivy.yml license re-categorization.** Trivy lets a `trivy.yml` list a license under a second category — but the deckhouse Trivy policy doc verifies the pick is nondeterministic: "The license is then in two categories, and Trivy picks one of them anew on every run, whether or not the code or the configuration changed." Re-categorizing GPL-3.0 downward as the waiver mechanism would make the gate flaky by design. Do not use it.

**D12 PR plan (one line, draft):** `.license-waivers.json` (new, schema above) + `tools/check_license_gate.py` (new, stdlib) + its test + the gate workflow (draft above, Glenn applies via browser) + `THIRD_PARTY_LICENSES.md` pointer (folds with LIC-1's file); laptop verify: checker exits 0 on the waived fixture, 1 on an unwaived GPL-3.0 fixture and on an expired-waiver fixture; merge criteria: gate green on main, red on a fixture PR that adds an unwaived GPL dep. Sequenced behind LIC-1 (the waiver's justification points at LIC-1's attribution file) and behind OSS-D3 (gate adoption order).

### Standing decisions (unchanged by v1.1)

- **OSS-D2** — root LICENSE (Glenn alone). No v1.1 change bears on it.
- **OSS-D3** — Pack 9 gate adoption order + SHA re-pinning. D11 resolves the SHA half; the adoption order is still Glenn's call. Token-blocked — draft-from-here, Glenn applies.
- **OSS-D8** — AboutLibraries 15.3.0 adoption order + toolchain bumps. Untouched by v1.1.
- **OSS-D10** — SBOM-per-release (CycloneDX 1.7 + SHA256SUMS.txt). Untouched by v1.1.

## Still wrong / untouched in v1.1 (stand as filed — not re-audited)

- **C17** — Pack 8 Free + Pro Flavors wording ("never include GPL/CC-BY-NC code in Free if Pro links the same core") still reads as if the flavor boundary contains copyleft. Unchanged in v1.1.
- **C18** — "CISA 2026 elements" framing in Pack 7 still unsourced. Unchanged in v1.1. Do not cite "CISA 2026" as a standard version.
- **C6 / C19** — Pack 2 clean-room text unchanged; the Atlas #16 caution (a hand-coded reimplementation is NOT automatically clean-room; the question is the copied schema files) still needs attaching by the lens. Nothing in v1.1 disposes of #16.
- **C7–C16, C20** — stand as filed. No v1.1 change bears on them.
- **LIC-1 / LIC-2 still live on main** (re-verified this track, not re-filed): zero `LICENSE`/`NOTICE`/`THIRD_PARTY_LICENSES.md` files; `app/pubspec.yaml:50` pins `ffmpeg_kit_flutter_new: ^5.0.0`, libx264 at `app/lib/features/slideshow/slideshow_service.dart:114`, zero GPL/license metadata in `pubspec.yaml`; `app/assets/models/` contains `selfie_segmenter.tflite` only. v1.1 changes nothing about either finding — both are repo facts, the revision is book-side only.

## Book corrections recorded (do not copy the broken forms)

1. **C3's premise is corrected, not merely suspect.** The v1 notes (and PR #37's README) said "license findings carry no severity." Wrong: Trivy maps license categories to severities (Forbidden→CRITICAL, Restricted→HIGH, Reciprocal→MEDIUM, Notice/Permissive/Unencumbered→LOW, Unknown→UNKNOWN) per Trivy's own docs and the `DetectedLicense.Severity` field. The live defect is narrower — UNKNOWN never matches `HIGH,CRITICAL` (OSS11-1).
2. **C1 is closed.** JUCE/Tracktion are GPLv3/commercial dual, not AGPLv3. The v1.1 PDF says so in both Pack 6 sites; AGPLv3 survives in the book only as a taxonomy entry and inside the correction itself.
3. **C2's fragment half is closed; the SHA half is resolved, not just named.** The gate now has a trigger, a job, a runner, and a complete step list; the three real SHAs are in §3 above. What remains is `name:` / `permissions:` / step names — supplied in the §4 draft.
4. **C5's carve-out is named, not designed, in the book.** The design is D12 above. The book's Pack 10 still reads as unconditional — that is a book-side gap for the next revision, reconciled in-repo by the waiver-file rule.
5. **PR #37's README repeats two corrected claims** (OSS11-2). The ML Kit/CameraX forced-pins sentence and the C3 "no severity" line must be fixed on the PR branch before merge.
6. **Count correction (repo state, not the book):** the standing "ten code PRs" figure is wrong — there are **nine** code PRs open (#14, #15, #16, #26, #27, #28, #29, #30, #32) plus five handbook PRs (#35–#39), 14 open total. The "ten" was a miscount that listed nine numbers; verified live below.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

LIC-1, LIC-2 (still live, above); FFM-4 (stale ffmpeg-kit variant comment — the *comment*; LIC-1 is the missing *attribution*); MM-2 (no buildconf verification — the FFmpeg-specific half; D12's waiver is the policy half, not a re-filing); K3-4, K3-1, K3-5, K3-10, QAD-3 (CI gate honesty — this track's gate draft is its fix input), QAD-4 (main not branch-protected), QA10-1/2/3, CV10-1, CV11-1, DF-1/2/3, G10-1/2, SN-1, PERF-1/2/3/4/5, MCP-1, MCP-3, FF10-1. None re-filed; OSS11-1/OSS11-2 are new.

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~18:25 CST)

| PR | Head | State |
|---|---|---|
| #14 Flutter rename integrity | `2e2ff1b` | CONFLICTING / DIRTY (coordinator mid-rebase) |
| #15 Flutter slideshow/manip | `3b6a3f4` | CONFLICTING / DIRTY |
| #16 native rename safety | `aeb5be2` | CONFLICTING / DIRTY |
| #26 fix(dart) MCP-1 | `751d089` | CONFLICTING / DIRTY |
| #27 fix(dart) FF10-1 | `21cd005` | CONFLICTING / DIRTY |
| #28 fix(dart) MCP-3 Dart | `ca41cab` | CONFLICTING / DIRTY |
| #29 feat(native) PERF-2 | `888f250` | CONFLICTING / DIRTY |
| #30 perf(viewer) PERF-4 | `236830a` | CONFLICTING / DIRTY |
| #32 perf(renamer) PERF-5 | `4d1aa36` | CONFLICTING / DIRTY |
| #35 Testing/QA 10-pack handbook docs (v1.1 Patched) | `7db9d6f` | MERGEABLE / UNSTABLE (CI fail, manifest-check pattern) |
| #36 Play Billing handbook docs | `d9d363e` | MERGEABLE / UNSTABLE (head moved from `8015de3` — coordinator rebased) |
| #37 OSS Licensing handbook docs (v1.1 Patched) | `a739cec` | MERGEABLE / UNSTABLE (v1.1 PDF blob-verified in place) |
| #38 Multimedia handbook docs | `308842f` | MERGEABLE / UNSTABLE |
| #39 CV v1.1 handbook docs | `3cad387` | MERGEABLE / UNSTABLE |

Neither OSS11-1 nor OSS11-2 is covered by any open PR (checked: no open PR touches a workflow file, `.license-waivers.json`, a checker script, or the PR #37 README text — the README fix folds into #37 itself).

## Method note

- Read in full: OSS Licensing notes v1.1 Revision section (lines 17–110) + Corrections C1/C2/C3/C5 (lines 300–345) + Decisions D11/D12 (lines 433–434); v1 LIC findings in full.
- Every identifier cited above was grepped or read against the worktree before use. The v1.1 PDF was read from the PR #37 head blob itself (`git fetch origin pull/37/head`, `git cat-file blob`, `pdfinfo` + `pdftotext -layout`) — the workflow block (lines 499–517), the C1 lines (387, 398), the carve-out lines (517, 533), the decoder row (line 92), and the AGPLv3 count (2) are all from that extraction, not from the notes' summary.
- SHAs resolved via `gh api` and cross-checked by two independent paths (tag-ref dereference + `commits/<tag>`); both agreed for all three actions.
- C3 resolved against Trivy's own docs (license classification → severity mapping, via the Algolia docsearch mirror of `github.com/aquasecurity/trivy`) + `pkg.go.dev/github.com/aquasecurity/trivy/pkg/types` (`DetectedLicense.Severity`) + the deckhouse Trivy policy doc (identical table). The CVE-2026-33634 tag-compromise report is from two secondary sources (attested-delivery.github.io, devopsness.com) and is labeled reported, not independently verified.
- The Python suite was NOT re-run for this track: nothing in this scope depends on test execution, and the QA audit already ran it read-only at this exact head (48 passed, 10.82s). No code, fixtures, or tests were edited; no clone/fetch/commit/push beyond the read-only `git fetch origin pull/37/head` ref. Worktree clean at finish (0 modified files; scratch PDF/text extracted under `~/workspace/` and removed after reading).
- The `~/workspace/ve-audit-oss11-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
