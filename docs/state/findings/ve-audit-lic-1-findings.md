# OSS Licensing / Compliance / SBOM 10-Pack Audit — Vision-Engine (handbook lens)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-lic-1` (detached at `4d08677`, read-only; no edits, commits, or pushes — clean at finish)
**Handbook:** `~/workspace/research_notes/oss-licensing-compliance-sbom-master-handbook-notes.md` (358 lines, read in full); source PDF in draft PR #37 (head `cff1e7e`, MERGEABLE/UNSTABLE, CI fail — manifest-check pattern, coordinator's queue; not touched)
**Baseline:** Dec-4 adversarial audit, FFmpeg+QA audit (0/2/12), Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings (QA10-1/2/3), CV 10-pack findings (CV10-1), Play Billing findings (tracks 1–3, all 0/0/0) — all read for dedup before filing.

**Verdict: NOT RECONCILED — 0 BLOCKER, 0 MAJOR, 2 MINOR.**
Two concrete missing-attribution instances for shipped components. No abstract "no SBOM" filing: the repo LICENSE itself is Glenn's decision alone (recorded in the repo's own `README.md:33` — "No `LICENSE` on main — the license decision is Glenn's alone") and is recorded as a standing decision, not a finding.

## New findings

### LIC-1 (MINOR) — Zero attribution for the shipped Full-GPL FFmpegKit binary

**Rule:** Pack 2 (LGPLv3 §4 checklist shape — prominent notice + full license text for a bundled copyleft binary) + Pack 5 §5 (AboutLibraries/attribution screen in every release) + Pack 8 (THIRD_PARTY_LICENSES.md) + Pack 10 Golden Rule 7 (check FFmpeg & dual-licensed C++ flags). GPL requires the license text to travel with the binary you convey.

**Evidence:**
- The shipped binary IS Full GPL, verified by the FFmpeg+QA audit (FFM-4, parent-verified, not re-filed here — FFM-4 is the stale *comment*, this is the missing *attribution*): `app/pubspec.yaml:50` pins `ffmpeg_kit_flutter_new: ^5.0.0`, locked at `5.0.0` in `app/pubspec.lock`; the fork's own pub.dev documentation states the base package is the Full GPL variant ("every supported library, including the GPL codecs") with Android on `com.antonkarpenko:ffmpeg-kit-full-gpl:2.3.0`; libx264 IS in the shipped build (`-c:v libx264` at `app/lib/features/slideshow/slideshow_service.dart:114` resolves against that binary).
- The GPL status is recorded NOWHERE a user or a scanner can see it:
  - `app/pubspec.yaml` carries zero `metadata` / `GPL` / `license` hits — ADR-009 (`blueprints/decisions/ADR-009-phase4-4c-v2.md:14`) recorded the intent ("License: GPL-3.0-or-later noted in pubspec `metadata`") and it **never landed**.
  - Zero `LICENSE` / `NOTICE` / `COPYING` / `THIRD_PARTY_LICENSES.md` / attribution files anywhere in the repo (repo-wide find, excluding `.git/` — empty).
  - Zero `AboutLibraries` / `showLicensePage` / `LicenseRegistry` / "Open Source Licenses" hits in `app/lib/` + `app/android/` + `native/` — there is no attribution surface in either shell.
  - The Settings screen (`app/lib/features/settings/settings_screen.dart`, read in full) has no About / Licenses / version row at all — prefixes, case-sensitivity, subfolders only.
  - The repo's only record of which native binary ships is the stale FFM-4 comment (`app/android/build.gradle.kts:5-9`) naming `ffmpeg-kit-https:6.0-2` — the wrong variant, which does NOT include libx264.
- Severity is MINOR, not MAJOR: the app is unreleased (versionCode 1 in all three buildable apps, no Play listing, no release.yml — C11), so no public distribution has triggered the obligation at scale; debug APKs go to Glenn's own devices. It becomes release-blocking at first distribution (any Play upload or APK shared outside Glenn's devices) — the fix must land before then, not after.
- Not covered by any open PR (checked live: none of #14/#15/#16/#26–#30/#32/#35–#39 touches a license/attribution file).

**Fix shape:** (1) add `THIRD_PARTY_LICENSES.md` at repo root naming `ffmpeg-kit-full-gpl:2.3.0` (GPL-3.0-or-later) with the GPL-3.0 license text or a pointer to it, plus the other shipped deps (exifinterface 1.4.1, tflite_flutter 0.12.1, datastore-preferences 1.1.1, kotlinx-coroutines-core 1.7.3, Compose BOM — licenses as published upstream); (2) land ADR-009's unlanded intent — record `GPL-3.0-or-later` in `app/pubspec.yaml` metadata; (3) wire a Licenses entry in Settings via Flutter's built-in `showLicensePage` + `LicenseRegistry.addLicense` for the native/asset licenses (Pack 5's Flutter path — NOT AboutLibraries, which is the OSS-D8 decision below); (4) leave the FFM-4 comment rewrite to FFM-4's own one-line PR (not re-filed here). Do NOT create a root `LICENSE` as part of this fix — that is OSS-D2, Glenn's call alone.

**PR plan (one line):** `THIRD_PARTY_LICENSES.md` (new) + `app/pubspec.yaml` (metadata note) + `app/lib/features/settings/settings_screen.dart` (Licenses entry via `showLicensePage`) + `app/lib/main.dart` (register native/asset licenses at startup); laptop verify: `flutter analyze --no-pub` + `flutter test` in `app/`, on-device Settings check that the Licenses entry lists FFmpegKit GPL-3.0.

### LIC-2 (MINOR) — No model-card manifest for the bundled TFLite selfie segmenter

**Rule:** Pack 3 — model-card compliance manifest committed alongside every bundled model (model_id, code_license, weight_license audited separately, commercial_ok, sha256, redistribution); Pack 7 — ML-BOM entry (`machine-learning-model` + SHA-256 + verified weight-license URL). Pack 10 decoder row 8 (ML-BOM) and row 7 (research-only weight check) both point here.

**Evidence:**
- The model ships in the app: `app/assets/models/selfie_segmenter.tflite`, 249,537 bytes, declared in `app/pubspec.yaml` (`assets: - assets/models/`), loaded by `app/lib/features/erase/tflite_mask.dart:80` (`rootBundle.load('assets/models/selfie_segmenter.tflite')`), driven by `tflite_flutter: 0.12.1` (locked in `app/pubspec.lock`).
- Zero model-card manifest exists: no `model_id` / `weight_license` / `commercial_ok` / `sha256` manifest anywhere in the repo (grep-verified); no license or terms file sits beside the model in `app/assets/models/` (directory contains the `.tflite` only); no entry in any `THIRD_PARTY_LICENSES.md` (none exists — see LIC-1).
- The weight license is UNVERIFIED and is NOT asserted here: the notes state no license for this specific model file, and this audit does not claim one (MediaPipe's selfie-segmentation terms are not in the repo and were not fetched). Decoder row 7 (ban CC-BY-NC/research-only weights) therefore cannot be adjudicated pass/fail today — that is the gap, not a verdict. If the weights turn out research-only, the commercial-ok flag flips the finding's severity; until verified, the finding is the missing manifest, MINOR.
- Not covered by any open PR (checked live — same list as LIC-1). Distinct from QA10-2 (eraser output-quality evaluation — the model's *behavior*; this is the model's *license provenance*) and from CV10-1 (EXIF write atomicity). No double-filing.
- Severity is MINOR: the model ships in every build, but the app is unreleased (same release-blocking logic as LIC-1) and the model is a segmentation utility, not a redistributed dataset.

**Fix shape:** verify the weight license from the model's upstream source (the MediaPipe selfie-segmentation model card), then commit a model-card manifest alongside the model (`app/assets/models/selfie_segmenter.tflite.MANIFEST.json` or an entry in `THIRD_PARTY_LICENSES.md`): model_id, weight_license as verified upstream, sha256 of the 249,537-byte file, commercial_ok, redistribution terms. If the weight license is research-only or CC-BY-NC, escalate to Glenn before any release — do not silently ship it.

**PR plan (one line):** verify weight license upstream (browser/manual) + manifest file + `THIRD_PARTY_LICENSES.md` entry (folds with LIC-1's file); laptop verify: `flutter test` in `app/` + `sha256sum` of the model matches the manifest.

## Verified N/A, covered, and duplicates (not findings)

### Pack 5 — Android attribution / native .so blind spot

| Item | Verdict |
|---|---|
| Handoff claim: "Pack 5's native .so blind spot is live via the ML Kit/CameraX AAR forced pins" | **WRONG for Vision — verified.** Zero `mlkit` / `ml-kit` / `camerax` / `camera-core` / `barhopper` hits in `app/android/` + `native/` (the only hit is the stale FFM-4 comment about `ffmpeg-kit-https:6.0-2`). The forced pins at `android/app/build.gradle.kts:161–175` are **Recovery's** (Play Billing notes C20, verified in code by the Play track 3). Vision's Flutter Gradle file has exifinterface 1.4.1 as its only dependency and zero 16 KB handling. Do NOT repeat the ML Kit/CameraX claim for Vision. |
| Native .so blind spot as such | **Subsumed by LIC-1, not a separate finding.** Vision's real native .so surface is the Flutter engine + the `ffmpeg-kit-full-gpl` AAR's `.so` files (libx264 etc.) + the tflite `.so` — and there is NO attribution/SBOM surface at all for any of them to be missing from. There is no SBOM to have a blind spot in. The gap is LIC-1 (no attribution surface), not a distinct .so-coverage gap. If LIC-1's `THIRD_PARTY_LICENSES.md` lands, its entries must name the native binaries explicitly (Pack 5's `config/licenses` override shape is the OSS-D8 follow-through for the native side). |
| AboutLibraries 15.3.0 adoption | **OSS-D8 decision, not a finding.** Notes C4 verified 15.3.0 current (13 Oct 2026, AGP 9 / Kotlin 2.4 / compileSdk 37 floor). Vision's native shell already meets the SDK floor (compileSdk 37, targetSdk 36 — Play track 3 verified); the Kotlin version is Flutter-managed with no local pin (Play track 1 verified), so the Kotlin 2.4 floor is a laptop check item, not a repo fact. LIC-1's fix deliberately uses Flutter's built-in `showLicensePage` + `LicenseRegistry` (no new plugin, no toolchain floor) so the attribution gap can close without waiting on OSS-D8. |

### Pack 6 — Polyglot auditing

| Item | Verdict |
|---|---|
| `pip-licenses --fail-on="GPL;AGPL;LGPL;UNKNOWN"` | **N/A — Python is stdlib-only.** All imports across `tools/*.py`, `rename_camera_prefixes.py`, `rename_min.py` are stdlib (`argparse`, `hashlib`, `binascii`, `json`, `struct`, `subprocess`, `pathlib`, `sys`, `zlib`, `logging`, `shutil`, `importlib.util` — grep-verified). Zero third-party Python dependencies, so there is nothing for pip-licenses to audit. |
| REUSE / SPDX headers | **Decision-dependent, not a finding.** Zero `SPDX-License-Identifier` hits (grep-verified). Headers cannot be written until the repo license is chosen — that is OSS-D2 (Glenn's call). Once OSS-D2 lands, the header pass is mechanical (`SPDX-License-Identifier: <chosen>`). |
| `ffmpeg -buildconf` (no `--enable-gpl`) | **Does NOT apply as printed.** Vision's FFmpeg IS Full GPL by design (FFM-4 verified; ADR-009 records the GPL flag deliberately). The book's "verify --enable-gpl is off" is for commercial closed apps. Here the obligation is attribution (LIC-1), not removing GPL. Same logic as the notes' C16 for Tagger. |

### Pack 7 — SBOM standards

| Item | Verdict |
|---|---|
| No SBOM generation / no CycloneDX 1.7 release SBOM | **OSS-D10 decision, not a finding.** Zero `trivy` / `syft` / `sbom` hits in `.github/workflows/` (notes C13 — zero license/SBOM CI gates in ANY repo). No release exists to attach an SBOM to (no release.yml, versionCode 1). The brief forbids filing "no SBOM" in the abstract; the concrete instance is LIC-1, and SBOM-per-release adoption order is OSS-D10 (Atlas #10 release job is the natural first). |
| ML-BOM for the bundled model | **LIC-2** (above). |
| PURL / CISA 2026 framing | PURL is OSS-D10's SBOM shape. "CISA 2026 elements" is unsourced framing (notes C18 — CISA's SBOM minimum-elements guidance is 2021); do not cite "CISA 2026" as a standard version. |

### Pack 8 — Commercial packaging / root layout

| Item | Verdict |
|---|---|
| No root LICENSE | **OSS-D2 standing decision, not a finding.** Zero `LICENSE` / `NOTICE` / `COPYING` at repo root (verified). `README.md:33` records it as Glenn's decision alone. The notes' C8 lists Vision among the four repos needing the D2 call (IndiOSINT / TCS / Vision / Atlas). |
| No NOTICE / THIRD_PARTY_LICENSES.md | **LIC-1's fix shape.** No NOTICE exists because no attribution surface exists. Apache-2.0 §4(d) NOTICE preservation for the AndroidX deps (exifinterface 1.4.1, datastore-preferences 1.1.1, kotlinx-coroutines-core 1.7.3, Compose BOM) is folded into LIC-1's `THIRD_PARTY_LICENSES.md` — not filed separately, since the missing surface is one gap, not one per dependency. |
| Trademark separation / TRADEMARKS.md | **N/A.** No third-party brand, logo, or trademark is used in the app (the app's own name/logo are Glenn's). No finding. |

### Pack 9 — CI license & SBOM gates

| Item | Verdict |
|---|---|
| Pack 9's CI gate as printed | **Broken two ways (+ one suspect), do NOT copy verbatim (notes C2/C3, verified by reading the notes).** (a) Mutable pins: `anchore/sbom-action@v0` (major-version tag) and `aquasecurity/trivy-action@master` (a branch) violate Glenn's recorded SHA-pin decision (Git/CI-CD book, resolved in favor of SHA pins). (b) Fragment: starts at `jobs:` — no `on:`, no `name:`, no checkout step, no JDK/Android setup, no permissions; cannot run as printed. (c) Suspect: `scanners: "license"` + `severity: "HIGH,CRITICAL"` — Trivy license-scan findings carry no severity, so the severity filter is either ignored or makes the gate silently pass; verify against Trivy's docs/behavior before copying. **Recorded as fix input for QAD-3 / OSS-D3, not a new finding.** Corrected shape: `on: pull_request` + `jobs:` + `runs-on:` + checkout at the verified v4.2.2 SHA (`actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683`), then re-pin sbom-action and trivy-action to full 40-char SHAs before copying into any repo. Workflow-file changes are token-blocked for this VM (draft-from-here, Glenn applies). |
| Pack 9 hard-block tier (GPL-* fails PR) | **Incompatible with a GPL-first repo as printed (notes C5) — N/A for Vision as a gate, noted for the policy.** Vision is not GPL-first by design (its own code is unlicensed, OSS-D2), but it SHIPS a GPL binary (LIC-1). A naive "block GPL-*" gate would fail Vision's own build on the FFmpegKit dependency. The policy needs the same carve-out logic as Tagger's (GPL in "Review Required" with a pinned waiver for the deliberate `ffmpeg-kit-full-gpl:2.3.0` dependency, by PURL) — that is OSS-D3/D4 policy work, not a code finding. |
| Zero license/SBOM CI gates anywhere | **C13, already recorded in the notes (zero hits across all nine repos' workflows).** Not re-filed; OSS-D3 owns the adoption order. |

### Pack 10 — 22-row decoder (adjudicated; count verified in the notes)

| Row | Prescription | Verdict |
|---|---|---|
| 1 | MIT / Apache-2.0 safest permissive | **N/A** — no repo license chosen (OSS-D2). |
| 2 | No LICENSE = All Rights Reserved | **LIVE for Vision's own code, recorded as OSS-D2** (no LICENSE; `README.md:33`). Not a finding per the judgement rule. |
| 3 | AGPL network copyleft | **N/A** — no backend, no AGPL deps (zero hits). |
| 4 | LGPL .so in APK (§4 notice + source) | **N/A** — no LGPL .so bundled (zero hits; zeroconf LGPL-2.1 is Pathfinder hub's, not Vision's). |
| 5 | IPC / wire boundary for GPL device/tool | **N/A** — no GPL device/tool is talked to; FFmpeg is linked in-process via FFmpegKit, not IPC — that is LIC-1's domain. |
| 6 | Clean-room GPL replacement | **N/A** — no GPL module is being replaced. |
| 7 | Ban CC-BY-NC / research-only AI weights | **Cannot adjudicate — weight license unverified** (see LIC-2). Not a pass, not a fail. |
| 8 | ML-BOM for GGUF/ONNX models | **LIC-2** (no manifest for the bundled `.tflite`). |
| 9 | OFL-1.1 fonts (Reserved Font Names) | **N/A** — zero bundled `.ttf` / `.otf` in `app/assets/` (the only font hit is a commented-out `TrajanPro_Bold.ttf` line in `app/pubspec.yaml:105`, noted by the Play track 2). |
| 10 | OSM ODbL attribution | **N/A** — no maps in Vision (zero hits). |
| 11 | freedoom2.wad for game CI | **N/A** — no game data. |
| 12 | AboutLibraries 15.3.0 + Compose M3 | **OSS-D8 decision** (adoption order + toolchain floor). |
| 13 | Native .so JSON overrides (`config/licenses`) | **Subsumed by LIC-1** (no attribution surface at all); the ML Kit/CameraX instance is Recovery's, not Vision's. |
| 14 | `pip-licenses --fail-on` | **N/A** — Python stdlib-only (Pack 6 row above). |
| 15 | `ffmpeg -buildconf` (no `--enable-gpl`) | **Does NOT apply** — FFmpeg IS Full GPL by design (Pack 6 row above); obligation is attribution (LIC-1). |
| 16 | SPDX headers (REUSE) | **Decision-dependent** — zero headers; blocked on OSS-D2. |
| 17 | CycloneDX 1.7 SBOM via syft | **OSS-D10 decision** (SBOM-per-release order). |
| 18 | PURL | **OSS-D10 decision** (same). |
| 19 | Preserve Apache NOTICE (§4d) | **Folded into LIC-1's fix shape** (one missing surface, not one finding per dep). |
| 20 | Separate TRADEMARKS.md | **N/A** — no third-party brand in use. |
| 21 | Fail-closed Trivy SBOM license scan | **OSS-D3 decision** (Pack 9 gate adoption + SHA re-pinning; C2/C3 breaks above). |
| 22 | Pinned `.license-waivers.json` | **N/A for now** — no gate exists to waive against (OSS-D3); the deliberate `ffmpeg-kit-full-gpl:2.3.0` dependency is the first waiver candidate when the gate lands. |

## Decisions (Glenn's — none filed as findings; OSS namespace to avoid collision with the Play book's D2/D3/D8)

- **OSS-D2 — Root LICENSE for IndiOSINT / TCS / Vision / Atlas.** MIT? GPL? LicenseRef-Proprietary? Pack 8's root layout is the shape; Glenn picks the license per repo. Vision's own code is All Rights Reserved by default until he picks. (Notes D2; `README.md:33` records it as his alone.)
- **OSS-D3 — Pack 9 gate adoption order + SHA re-pinning.** Which repos first; the workflow needs a SHA-pinned rewrite (C2/C3) before it lands anywhere. Token-blocked — draft-from-here, Glenn applies. The deliberate `ffmpeg-kit-full-gpl:2.3.0` dependency needs a pinned waiver (by PURL) in the policy, or the gate fails Vision's own build.
- **OSS-D8 — AboutLibraries 15.3.0 adoption order + toolchain bumps.** AGP 9 / Kotlin 2.4 / compileSdk 37 floor (notes C4). Vision's native shell already meets the SDK floor (compileSdk 37, targetSdk 36 — Play track 3 verified); the Kotlin 2.4 floor is a laptop check (Kotlin version is Flutter-managed, no local pin — Play track 1 verified). LIC-1's fix deliberately avoids waiting on this (Flutter built-in `showLicensePage` needs no new plugin).
- **OSS-D10 — SBOM-per-release (CycloneDX 1.7 + SHA256SUMS.txt).** Which repos first — Atlas #10 release job is the natural first (notes D10). Vision has no release to attach an SBOM to yet.
- Carried from the notes (not Vision decisions): OSS-D1 Atlas #16 disposition (qualified licensing review), OSS-D4 Tagger GPL carve-out, OSS-D5 LexiForge CC-BY-SA lexicon attribution + ML-BOM, OSS-D6 HuntingDog MobileCLIP rule-in-or-out, OSS-D7 TCS JUCE/Tracktion commercial license, OSS-D9 Atlas OSM tile pipeline.

## Book corrections recorded (do not copy the broken forms)

1. **The notes' Vision fit-table row is wrong on one point: "ML Kit/CameraX AARs with forced pins" does NOT apply to Vision.** Zero `mlkit`/`camerax`/`barhopper` hits in Vision (verified). Those pins are Recovery's (Play Billing notes C20, verified in code by the Play track 3). Vision's native .so surface is the Flutter engine + `ffmpeg-kit-full-gpl` AAR + tflite plugin — and the gap is that NO attribution surface exists for any of them (LIC-1), not a missing AAR-pin entry.
2. **C2 — Pack 9's CI gate violates the SHA-pin decision AND is a fragment** (mutable `@v0`/`@master` pins; starts at `jobs:` with no `on:`/checkout/setup). Do not copy verbatim. Corrected shape in the Pack 9 section above.
3. **C3 — `scanners: "license"` + `severity: "HIGH,CRITICAL"` is suspect** (license findings carry no severity). Verify against Trivy before copying.
4. **C1 (carried, cross-repo):** Pack 6 mislabels JUCE/Tracktion as AGPLv3 — both are GPLv3/commercial dual. AGPL would overstate the risk for hosted use. Do not cite "AGPL" for JUCE/Tracktion.
5. **C5 (carried, cross-repo):** Pack 9's hard-block tier (GPL-* fails PR) is incompatible with Tagger as printed — Tagger IS GPLv3 by design. The policy needs a GPL carve-out. Same carve-out logic applies to Vision's deliberate `ffmpeg-kit-full-gpl:2.3.0` dependency (OSS-D3).
6. **C17 (carried):** Pack 8's "Free + Pro Flavors" row is muddled wording — a shared core means GPL applies to the combined work in BOTH flavors; the flavor boundary contains nothing.
7. **C18 (carried):** "CISA 2026 elements" is unsourced framing (CISA's SBOM minimum-elements guidance is 2021). Do not cite "CISA 2026" as a standard version.
8. **C19 (carried, Atlas #16):** Pack 2's IPC boundary does not dispose of Atlas #16 — the copied `.proto` schema files are the whole issue, not the wire protocol.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

FFM-4 (stale ffmpeg-kit variant comment — the *comment*; LIC-1 is the missing *attribution*, a different defect at a different site), K3-4 (debug-signed release), K3-1 (shared applicationId), K3-5 (16 KB unproven), K3-10 (version stamping), K2/C-M11 (no minified release / no R8 gate), QAD-3 (CI gate honesty — Pack 9's corrected gate is its fix input), QAD-4 (main not branch-protected), QA10-1/2/3, CV10-1, DF-1/2/3, G10-1/2, SN-1, PERF-1/2/3/4/5, MCP-1, MCP-3, FF10-1. None of these is re-filed; LIC-1/LIC-2 are new.

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~11:40 CST)

| PR | State |
|---|---|
| #14 Flutter rename integrity | CONFLICTING / DIRTY (coordinator mid-rebase) |
| #15 Flutter slideshow/manip | CONFLICTING / DIRTY |
| #16 native rename safety | CONFLICTING / DIRTY |
| #26 fix(dart) MCP-1 | CONFLICTING / DIRTY |
| #27 fix(dart) FF10-1 | CONFLICTING / DIRTY |
| #28 fix(dart) MCP-3 Dart | CONFLICTING / DIRTY |
| #29 feat(native) PERF-2 | CONFLICTING / DIRTY |
| #30 perf(viewer) PERF-4 | CONFLICTING / DIRTY |
| #32 perf(renamer) PERF-5 | CONFLICTING / DIRTY |
| #35 Testing/QA 10-pack handbook docs | MERGEABLE / UNSTABLE (CI fail, manifest-check pattern) |
| #36 Play Billing handbook docs | MERGEABLE / UNSTABLE |
| #37 OSS Licensing handbook docs | MERGEABLE / UNSTABLE |
| #38 Multimedia handbook docs | MERGEABLE / UNSTABLE |
| #39 CV v1.1 handbook docs | MERGEABLE / UNSTABLE |

None of LIC-1/LIC-2 is covered by any of these PRs (checked: no open PR touches a license/attribution file, `pubspec.yaml` metadata, or the Settings screen).

## Method note

- Read in full: OSS Licensing notes (358 lines), Dec-4 adversarial audit, FFmpeg+QA audit (FFM-4 section re-read, not summarized), Kotlin 10-pack audit, Perf/MCP/FFmpeg-10pack report, Sensors findings, Graphics 10-pack findings, Dart/Flutter 10-pack findings, QA 10-pack findings, CV 10-pack findings, Play Billing findings (all three tracks).
- Every identifier cited above was grepped or read against the worktree before use. `settings_screen.dart` was read in full; `app/android/build.gradle.kts` was read in full; `app/pubspec.yaml` and `app/pubspec.lock` (locked versions: `ffmpeg_kit_flutter_new` 5.0.0, `tflite_flutter` 0.12.1) were read. Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM); laptop Flutter/Gradle gates apply to any fix PR.
- The Python suite was NOT re-run for this track: no Licensing/SBOM claim depends on test execution, and the QA audit already ran it read-only at this exact head (48 passed, 10.82s). No code, fixtures, or tests were edited; no clone/fetch/commit/push.
- The `~/workspace/ve-audit-lic-1/AGENTS.md` house rules were read before finishing; nothing in them conflicts with this read-only audit (RULES.md wins conflicts; no rule in AGENTS.md bears on a read-only grep audit).
