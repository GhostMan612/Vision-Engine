# OSS Licensing / Compliance / SBOM Master Handbook — Notes

## Source

- **File:** `~/workspace/user/files/oss_licensing_compliance_sbom_complete_masterbook_0_zd9d.pdf`
- **Size:** 1,492,269 bytes · **Pages:** 12 (A4) · **PDF:** 1.4 · **Producer:** pypdf
- **Metadata (real, unlike most sets):** Title "Open-Source Licensing, Commercial Compliance & SBOM Governance — Complete 10-Pack Masterbook" · Subject "SPDX, CycloneDX 1.7, AI Model Weights, Copyleft Boundaries, and Commercial Compliance CI" · Author Gemini · No date/version.
- **File order:** Pack 10 first (3 pp), then Packs 1–9 at 1 pp each (12 = 3 + 9×1). Index says "12 Pages Total" — verified.
- **Notes status:** NEW set, no 4-pack predecessor. No prior notes existed.
- **Ingested:** 5 Dec 2026, by Phoenix (subagent ingest, read-only verification against Glenn's repos).
- **v1.1 revision:** `~/workspace/user/files/oss_licensing_compliance_sbom_complete_masterbook_v1_1.pdf` — **1,494,330 bytes** (+2,061 vs v1) · **Pages:** 12 (A4, verified via pdfinfo) · **PDF:** 1.4 · **Producer:** pypdf · **Metadata:** Title "…Masterbook (v1.1 Patched)" · Author "Sovereign Engineering Masterbook Series" (was Gemini) · **Subject dropped** (v1 carried one) · No date/version. Diff method: full-text extraction of both PDFs (`pdftotext -layout`) and line diff — exactly **4 change sites**, all in Packs 6 and 9; everything else text-identical. See the v1.1 section below.
- **Notes status (v1.1):** rewritten in place 5 Dec 2026 — v1 content kept where it still stands; v1.1 section added after this Source block.

> Engineering reference, not legal advice — the book says so itself (Pack 1). Every
> "blocker" below is an engineering flag for qualified review, not a legal opinion.

## v1.1 Revision (5 Dec 2026) — diff against v1

**Scope of the revision: narrow.** Full-text extraction diff of v1 vs v1.1 finds exactly **4 change
sites**, all in Pack 6 (2 sites) and Pack 9 (2 sites). Packs 1–5, 7, 8, and 10 — including all
22 decoder rows, all 4 agent prompts, and all 10 Golden Rules — are text-identical. No new
packs, rows, prompts, or rules; no new content beyond the corrections below. File size
1,492,269 → 1,494,330 bytes (+2,061); pages still 12.

### Change sites

**Site 1 — Pack 6 ecosystem table, C++/DAW/Audio row: C1 NOT FIXED — the error swapped direction (Wave 4 delta track, T1-01).**
- v1: "Dual-licensed frameworks (JUCE/Tracktion AGPLv3 vs. Commercial)"
- v1.1: "Dual-licensed frameworks (JUCE/Tracktion GPLv3 vs. Commercial)"
- **CORRECTION (Wave 4 delta track, verified from the pinned upstream sources): JUCE 9.0.5 (d60b7a7) is AGPLv3/commercial dual; Tracktion (c629312) is GPLv3-or-later/commercial dual. So v1 was right for JUCE and wrong for Tracktion, and v1.1 is right for Tracktion and wrong for JUCE — one error swapped for another in the opposite direction. Correct text: "JUCE AGPLv3 / Tracktion GPLv3 (or later), each vs. Commercial". The AGPLv3 label is NOT gone from the table; it is now a GPLv3 mislabel for JUCE.**

**Site 2 — Pack 6 "Dual-Licensed C++ Frameworks" callout: C1 NOT FIXED — the error swapped direction (Wave 4 delta track, T1-01).**
- v1: "Frameworks like JUCE or Tracktion Engine offer AGPLv3/GPLv3 for open-source projects or a
  paid commercial license for closed-source builds. Track revenue thresholds and license keys
  explicitly."
- v1.1: "Frameworks like JUCE or Tracktion Engine offer GPLv3 (not AGPLv3—no SaaS network-use
  trigger) for open-source projects or a paid commercial license for closed-source builds. Track
  revenue thresholds explicitly."
- **CORRECTION: the v1.1 consequence ("no SaaS network-use trigger") is FALSE for JUCE — its AGPLv3 carries the §13 network-interaction clause, so the AGPL §13 consequence from Batch C DELTA-A1 STANDS. Whether §13 is triggered by TCS's loopback-only IPC (127.0.0.1:9450, Ollama 127.0.0.1:11450) remains a qualified-review question. Correct callout: JUCE AGPL-3.0-only OR commercial; Tracktion GPL-3.0-or-later OR commercial.** Minor wording loss stands: "and license keys" was dropped from the tracking sentence — the TCS lens should keep license-key tracking anyway (D7); the book no longer reminds the reader to do it.

**Site 3 — Pack 9 CI workflow: C2 PARTIALLY FIXED (fragment answered, SHA pins still
placeholders).**
- Header comment now reads "(Complete, SHA-Pinned Fail-Closed CI Gate)".
- Added `on: [pull_request, push]` — the workflow now has a trigger (note: push included, so
  the gate runs on push to main too, not PR-only).
- All three actions now pinned as `@<40-char-commit-sha>` placeholders with inline warnings:
  checkout "# pin exact commit SHA (never @v4)", sbom-action "# CycloneDX 1.7 JSON (never @v0)",
  trivy-action "# never @master!".
- Step `name:` labels were dropped (steps are now bare `- uses:` lines).
- Verdict: the **fragment** charge is substantially answered — trigger + `jobs:` + complete step
  list + checkout are all present now. The **SHA** charge is only half-answered: a placeholder
  is not a pin. The workflow still cannot be copied verbatim; real 40-char SHAs must be resolved
  first (D11). Still missing: a `name:` line, a `permissions:` block, and step names. No
  JDK/Android setup was added — correctly, since a pure SBOM/license gate needs none.

**Site 4 — Pack 9 policy tiers + exit-code comment: C5 PARTIALLY FIXED (carve-out named, not
designed).**
- Hard Block tier outcome: "Fails PR immediately; must swap dep or isolate process" →
  "Fails PR (exempt own GPL-3.0 on GPLv3-by-design repos)".
- Trivy step exit-code comment: "# Blocks PR on GPL/AGPL/CC-BY-NC/Unknown!" → "# For
  GPLv3-by-design repos, allowlist own GPL-3.0 in policy".
- Verdict: the GPL carve-out for a GPL-first repo is now **named in Pack 9 in two places** — a
  real improvement over v1, which never considered a GPL-first repo. But it is a parenthetical,
  not a worked policy: no allowlist snippet, no `.license-waivers.json` entry shape, no
  statement of how the exemption is expressed in Trivy config. And it is **not carried into
  Pack 10**: the decoder row ("Block GPL/research deps on pull requests — Fail-closed Trivy
  SBOM license scan") and Golden Rule 9 ("block GPL-*, AGPL-*, CC-BY-NC*, and NOASSERTION before
  code merges to main") still read as unconditional. The Tagger lens still has to design the
  carve-out mechanism (D4/D12) and reconcile it with the Pack 10 reading.

### Still wrong / untouched in v1.1

- **C3 — STILL WRONG.** `severity: "HIGH,CRITICAL"` is retained verbatim next to
  `scanners: "license"`. The suspect combination survives the revision untouched; the book
  still never explains the interaction. The delta track must verify Trivy's behavior before
  anyone copies the step.
- **C17 — STILL WRONG (wording).** Pack 8's Free + Pro Flavors row is unchanged — "never
  include GPL/CC-BY-NC code in Free if Pro links the same core" still reads as if the flavor
  boundary contains copyleft.
- **C18 — STILL UNSOURCED.** "CISA 2026 elements" framing in Pack 7 is unchanged. Still do not
  cite "CISA 2026" as a standard version.
- **C6 / C19 — UNTOUCHED.** Pack 2's clean-room text is unchanged; the Atlas #16 caution (a
  hand-coded reimplementation is NOT automatically clean-room; the question is the copied
  schema files) still needs attaching by the lens. Nothing in v1.1 disposes of #16.
- **C7–C16, C20 — stand as filed.** All repo-fact corrections are untouched by the revision;
  no v1.1 change bears on them.

### Re-verification spot-checks (this ingest, 5 Dec 2026)

Only where v1.1 touches a load-bearing claim — no re-audit of the set. Tagger LICENSE is still
GPL-3.0 and LICENSES.md still carries `gpl: true` (main de0942a) — C5's premise stands. TCS
main is still f60e30e with JUCE/Tracktion present. **CORRECTION (Wave 4 delta track, T1-01): C1's premise does NOT stand as the book states it — the v1.1 "fix" contradicts the pinned upstream sources (JUCE AGPLv3/commercial dual at d60b7a7; Tracktion GPLv3-or-later/commercial dual at c629312). The book's C1 fix agrees with the repo facts only for Tracktion, not for JUCE; see the corrected Sites 1–2 above.**

### Recommendation: DELTA TRACK, not a full re-audit

Reasons: (1) exactly 4 change sites, all in Packs 6 and 9; the other 8 packs are
text-identical in extraction. (2) The two substantive v1 errors the book fixed (C1 NOT fixed — see correction above; C2
and C5 in part) are book-side corrections that agree with already-verified repo facts — no
repo re-verification is needed beyond the spot-checks above. (3) The remaining open items
(C3 severity, the SHA placeholders, the carve-out mechanism) are narrow, answerable
questions, not a new audit surface. (4) All other v1 findings (C6–C19, D1–D10) stand as
filed. Delta-track scope: (a) re-verify both licenses from the pinned upstream sources — DONE by the Wave 4 delta track (T1-01): JUCE is AGPLv3/commercial dual, Tracktion is GPLv3-or-later/commercial dual; the v1.1 C1 "fix" is wrong for JUCE and the notes' C1 verdicts are corrected above; AGPLv3 language for JUCE must NOT be dropped; (b) resolve real 40-char SHAs + `permissions:` for the Pack 9
gate and verify Trivy's `severity` + `scanners: "license"` behavior (C3, D11); (c) design
the Tagger GPL carve-out mechanism and reconcile it with Pack 10's unconditional decoder
row / Rule 9 (D4/D12). No new placements beyond swapping the PDF in place on the eight
existing PRs (#50 LexiForge, #14 HuntingDog, #58 IndiOSINT, #24 Atlas, #144 Tagger, #37
Vision, #41 TCS, #56 vault) + the council-overlay local copy.

## Pack map

| Pack | Title | Core topics |
|------|-------|-------------|
| 1 | License Taxonomy | Permissive, weak/strong copyleft, source-available, no-license trap |
| 2 | Copyleft & Linking | Static vs. dynamic, LGPLv3 §4, IPC/wire boundaries, clean-room |
| 3 | AI Model & Weight Terms | Code vs. weight license, research-only traps, GGUF inheritance |
| 4 | Media, Fonts & Maps | SIL OFL 1.1, OSM ODbL, CC0/CC-BY/NC, game IWADs |
| 5 | Android Attribution | AboutLibraries 15.3.0 strict mode, native .so overrides, stores |
| 6 | Polyglot Auditing | pip-licenses, reuse, FFmpeg GPL flag, JUCE/Godot/Docker |
| 7 | SBOM Standards (2026) | CycloneDX 1.7, SPDX 3.0, CISA 2026 elements, PURL, ML-BOM |
| 8 | Dual-License & NOTICE | Apache NOTICE, Free/Pro flavors, CLAs, trademark separation |
| 9 | CI License & SBOM Gates | Fail-closed Trivy/Syft workflow, waivers, PR dependency review |
| 10 | Gallery, Decoder & Index | 4 blueprints, 22-row decoder, 4 agent prompts, 10 Golden Rules |

## Pack 10 — the four blueprints

- **A. Android Commercial App Gate** — AboutLibraries 15.3.0 Strict Mode, Native JSON, M3 License UI, Runtime Code, Weight Audit, CycloneDX 1.7. Packs 1, 5, 8, 9.
- **B. On-Device AI Supply Chain** — Apache-2.0/MIT, Block CC-BY-NC, ML-BOM + SHA-256. Packs 3, 7, 9.
- **C. Clean-Room Copyleft Isolation** — GPL Spec/Tool, Wire/IPC API, Clean-Room Log, Git Provenance. Packs 2, 6, 8.
- **D. Polyglot Release SBOM CI** — Syft/pip-lic, Trivy Policy, Release Assets, CDX + SHA-256. Packs 6, 7, 9.

## Pack 10 — 22-row decoder (count verified)

| When you want to… | Call it this | Category | Pack |
|---|---|---|---|
| Pick the safest permissive OSS license | MIT / Apache-2.0 (patent grant) | Permissive | 1 |
| Handle a GitHub repo with no LICENSE file | All Rights Reserved (treat as blocked) | Risk | 1 |
| Check SaaS/backend network copyleft risk | AGPL-3.0 (triggers over network APIs) | Copyleft | 1 |
| Comply when bundling an LGPL .so in APK | LGPLv3 §4 (notice + GPL/LGPL + source) | Linking | 2 |
| Talk to a GPL device/tool without linking | IPC / Wire-Protocol Boundary | Isolation | 2 |
| Replace a GPL library safely from scratch | Clean-Room Spec Implementation | Isolation | 2 |
| Avoid research-only AI weights in paid apps | Separate weight license check (ban CC-BY-NC) | AI Models | 3 |
| Inventory bundled GGUF/ONNX models | CycloneDX ML-BOM (machine-learning-model) | AI SBOM | 3 |
| Embed fonts legally in apps, PDFs & EPUBs | OFL-1.1 (honor Reserved Font Names) | Fonts | 4 |
| Attribute OpenStreetMap offline tiles | ODbL (© OpenStreetMap contributors) | Maps | 4 |
| Test GZDoom mods in CI without commercial IWAD | freedoom2.wad (BSD-3-Clause) | Game CI | 4 |
| Auto-build Android OSS Licenses screen | AboutLibraries 15.3.0 + Compose M3 | Android | 5 |
| Track NDK/C++ .so libs missed by Gradle | config/licenses/libraries/*.json overrides | Android | 5 |
| Audit Python venv licenses in CI | pip-licenses --fail-on="GPL;AGPL;UNKNOWN" | Python | 6 |
| Verify FFmpeg isn't built with GPL codecs | ffmpeg -buildconf (no --enable-gpl) | Media | 6 |
| Tag source files unambiguously for scanners | SPDX-License-Identifier: ... (REUSE) | Headers | 6 |
| Generate a security + VEX release SBOM | CycloneDX 1.7 (ECMA-424) via syft | SBOM | 7 |
| Identify packages uniquely across ecosystems | PURL (pkg:maven/..., pkg:pypi/...) | SBOM | 7 |
| Meet Apache-2.0 attribution requirements | Preserve upstream NOTICE file (§4d) | Attribution | 8 |
| Keep brand/logo rights outside OSS code | Separate TRADEMARKS.md policy | Brand IP | 8 |
| Block GPL/research deps on pull requests | Fail-closed Trivy SBOM license scan | CI Gate | 9 |
| Approve a vetted LGPL exception safely | Pinned .license-waivers.json (by PURL) | Governance | 9 |

## Pack 10 — 4 copy-paste agent prompts

1. **Android AboutLibraries + Strict Mode** — "Add com.mikepenz.aboutlibraries.plugin.android:15.3.0 with StrictMode.FAIL allowing only MIT/Apache-2.0/BSD/ISC/MPL-2.0, add manual JSON entries under config/licenses for our native .so libraries, and wire a Material 3 Open Source Licenses screen."
2. **AI Model & Asset License Audit** — "Audit every bundled model weight, font, icon, and map source in this repo. Create THIRD_PARTY_LICENSES.md separating code license from weight license, and flag any CC-BY-NC, research-only, or GPL/AGPL blockers."
3. **Fail-Closed SBOM + Trivy CI Gate** — "Add a GitHub Actions workflow using anchore/sbom-action (CycloneDX 1.7 JSON) and trivy-action (scanners: license) that fails PRs on GPL, AGPL, CC-BY-NC, or UNKNOWN licenses and attaches sbom.cdx.json to releases."
4. **LGPLv3 / Apache NOTICE Verification** — "Verify every Apache-2.0 dependency's upstream NOTICE text is preserved in our root NOTICE file, and audit whether any bundled .so or Python wheel introduces LGPLv3 §4 redistribution requirements."

## Pack 10 — Ten Golden Rules

1. No license means All Rights Reserved: never import code, weights, or assets from a repo lacking an explicit SPDX license.
2. Audit AI weights separately from code: an Apache-2.0 inference repo can still ship research-only or CC-BY-NC model weights.
3. Dynamic linking is not an LGPL free pass: bundling an LGPL .so inside your APK or installer still triggers LGPLv3 §4 duties.
4. Isolate GPL tools at process/wire boundaries: never link GPL SDKs into a closed commercial app; use permissive clients or clean-room specs.
5. Always preserve Apache-2.0 NOTICE files: dropping upstream NOTICE text violates Apache-2.0 §4(d).
6. Close the native .so & asset blind spot: Gradle/pip scanners miss NDK C++ libraries, fonts, icons, audio, and map tiles — manifest them explicitly.
7. Check FFmpeg & dual-licensed C++ flags: verify --enable-gpl is off in commercial builds and track JUCE/Tracktion commercial terms.
8. Emit CycloneDX 1.7 SBOMs on every release: include PURLs, SHA-256 hashes, transitive deps, and ML-BOM model entries.
9. Fail closed in CI at PR time: block GPL-*, AGPL-*, CC-BY-NC*, and NOASSERTION before code merges to main.
10. Prune dead dependencies continuously: unused libraries inflate APK size, CVE exposure, and compliance overhead for zero value.

## Pack 1 — License Taxonomy (detail)

Four tiers: Permissive (MIT/BSD/Apache-2.0) → Weak Copyleft (MPL-2.0/LGPLv3) → Strong Copyleft (GPLv2/GPLv3/AGPL) → Non-Commercial (CC-BY-NC/Research). Commercial closed-source risk rises left to right. Compatibility matrix: MIT/ISC/BSD-3 Green (safest default); Apache-2.0 Green, preferred enterprise standard (patent grant + NOTICE); MPL-2.0 Green (caution) — share changes only to modified MPL files; LGPL-2.1/3.0 Yellow — notice + GPL/LGPL text + relinkable/shared; GPL-2.0/3.0 Red — disclose full combined work under GPL, blocks closed-source apps & iOS App Store; AGPL-3.0 Red — discloses source even over network/SaaS API, triggers on hosted backend hubs too; CC-BY-NC/Research Red — no commercial use or paid tiers allowed.

## Pack 2 — Copyleft & Linking (detail)

Linking a GPL library statically or dynamically into your process creates a combined work governed by GPL. Talking to an independent GPL binary or hardware radio over a documented wire protocol, CLI stdin/stdout, or local HTTP/BLE service keeps your app separate.

LGPLv3 §4 checklist when bundling a shared library (.so/.dll): (1) prominent notice in app About/Licenses screen; (2) ship BOTH the full GNU GPLv3 text AND GNU LGPLv3 text in THIRD_PARTY_LICENSES; (3) never include an EULA clause forbidding reverse engineering for debugging library swaps; (4) dynamic linking alone does NOT waive source obligations if YOU bundle the .so inside your APK/installer — provide matching library source (or a 3-year written offer) + build scripts for the exact commit.

Boundary decision table: In-process SDK/JAR/.so → triggers GPL across entire linked binary (replace with Apache-2.0/MIT SDK or commercial license); LGPL .so bundled in APK → allowed only if §4 notices + source + relink rules met (prefer MIT/Apache alternative or strict §4 compliance pack); Subprocess CLI (e.g. FFmpeg) → separate process, still owe GPL source for the binary you ship (build FFmpeg without --enable-gpl, LGPL-only, or let user supply); Wire/BLE/Radio Protocol → implementing a public spec from scratch is clean (never copy GPL SDK code; write clean-room spec client).

**GPLv3 Mesh / Hardware Firmware Trap:** never vendor GPLv3 client SDKs (such as GPL radio/mesh companion libraries) into a closed commercial app. Either use a permissive protobuf/wire spec client or isolate behind an external companion boundary.

**Clean-Room Re-Implementation Rule:** if replacing a GPL module, document a clean-room spec: never paste, translate, or "lightly refactor" GPL source lines — author from public protocol docs and record provenance in Git.

## Pack 3 — AI Model & Weight Terms (detail)

Three-layer AI license check: (1) inference runtime (llama.cpp, ONNX Runtime, LiteRT), (2) model weights (.gguf, .onnx, .tflite), (3) tokenizer/dataset. All three must clear commercial distribution.

Model-card compliance manifest (commit alongside every bundled GGUF/ONNX/LiteRT model): model_id, code_license ("Apache-2.0"), weight_license ("Gemma-Terms-of-Use" — ALWAYS audit weights separately), commercial_ok (false for CC-BY-NC, Apple Research-Only e.g. MobileCLIP), sha256, redistribution ("include-terms-and-use-restrictions").

Weight license table: Apache-2.0/MIT Green (Whisper MIT, Qwen Apache, Nomic-Embed); Gemma/Llama Community Green (with notice) — commercial OK with acceptable-use policy + prohibited-use notice; AGPLv3 Models (e.g. Ultralytics) Red — buy commercial license or use Apache-2.0 detector; Apple/Research-Only/CC-BY-NC Red (Blocker) — MobileCLIP weights cannot ship in paid apps.

**Quantized GGUF inherits upstream terms:** converting or quantizing a model to Q4_K_M GGUF does not wash away a CC-BY-NC or research-only weight license — the derivative weights remain restricted. Track models in CycloneDX ML-BOM: every bundled or downloadable model weight listed with type "machine-learning-model", SHA-256 hash, and verified weight license URL.

## Pack 4 — Media, Fonts & Maps (detail)

Code scanners skip assets/, res/font/, maps/. Maintain a lightweight ASSETS_LICENSES.md manifest covering every bundled font, audio clip, icon set, map basemap, and game IWAD.

Asset matrix: Fonts (TTF/OTF) OFL-1.1/Apache-2.0 — embed freely in apps/PDFs/EPUBs; never sell font standalone; honor OFL Reserved Font Names if modifying glyphs. Map Data & Tiles ODbL-1.0 (OSM), CARTO/Esri — display visible © OpenStreetMap contributors attribution on map canvas; never scrape commercial tile servers offline without TOS rights. Icons & Audio CC0-1.0/CC-BY-4.0/MIT — CC0 needs no credit; CC-BY requires author + license link in About screen; ban CC-BY-NC and CC-BY-SA in closed apps. Game Data/IWADs Commercial vs. BSD-3 (Freedoom) — never commit commercial game IWADs (e.g. doom2.wad) to Git or releases; use open freedoom2.wad in CI. Dictionaries/Lexicons Public Domain, BSD (CMUdict), WordNet — keep WordNet/Wiktionary (CC-BY-SA) attribution & share-alike boundaries clear when bundling offline DBs.

CC quick-filter: CC0/Public Domain (zero conditions) → CC-BY 4.0 (credit + link, OK) → CC-BY-SA 4.0 (share-alike, caution) → CC-BY-NC/ND (banned in paid apps). Treat CC-BY-SA carefully for bundled data tables; ban CC-BY-NC and CC-BY-ND across all commercial repos.

**Offline Map Tile Scraping Rule:** OpenStreetMap's data is ODbL, but tile.openstreetmap.org is a donated community server that forbids bulk offline scraping. Build offline MBTiles from Geofabrik PBF extracts or licensed tile providers.

**Bundled PDF/EPUB Font Subsetting:** SIL OFL 1.1 and Apache-2.0 fonts (Inter, Merriweather, Noto, DejaVu) explicitly permit embedding and subsetting inside exported PDFs and EPUB 3.3 packages.

## Pack 5 — Android Attribution (detail)

AboutLibraries 15.3.0 (book: "Verified Oct 2026") + strict license gate. Plugin `com.mikepenz.aboutlibraries.plugin.android` version "15.3.0"; `aboutLibraries { license { strictMode = StrictMode.FAIL; allowedLicenses.addAll("MIT", "Apache-2.0", "BSD-2-Clause", "BSD-3-Clause", "ISC", "MPL-2.0") } collect { configPath = file("config/licenses") } }` — add manual JSON entries for native C++/.so libs. UI: `implementation("com.mikepenz:aboutlibraries-compose-m3:15.3.0")` → `LibrariesContainer()`.

Blind spots: Native C++/.so libs — CMake/NDK sub-deps (llama.cpp, SQLite, OpenCV) aren't in POMs → add custom JSON files under config/licenses/libraries/. Missing POM licenses — some Maven artifacts omit <licenses> tags → map explicitly in config/licenses; never ignore unknowns. Apple App Store + GPL — App Store DRM/TOS conflict with GPLv3 redistribution terms → zero GPL code in iOS/KMP/Flutter iOS targets. Google Play Metadata — Play expects accurate attribution & no unauthorized SDKs → expose Settings → Open Source Licenses in every release.

Flutter & KMP: in Flutter apps, call built-in `showLicensePage(context: context)` and register native/asset licenses via `LicenseRegistry.addLicense(...)` at app startup. **Zero Dead Dependencies:** prune unused dependencies (such as uncalled billing or analytics SDKs) from build.gradle.kts — unused libraries still inflate your SBOM, APK size, and compliance surface.

## Pack 6 — Polyglot Auditing (detail)

CLI commands (run offline against lockfiles/venvs): (1) `pip-licenses --format=json --with-license-file --fail-on="GPL;AGPL;LGPL;UNKNOWN" > licenses_py.json`; (2) `reuse lint` — every source file header `# SPDX-License-Identifier: Apache-2.0` (FSFE REUSE 3.2); (3) `ffmpeg -buildconf | grep -E "enable-gpl|enable-nonfree" && echo "BLOCKER: GPL FFmpeg!"`.

Ecosystem watch-outs: Python/FastAPI (pip-licenses, syft) — GPL packages (PyQt, chardet LGPL, unidecode GPL) pulled transitively; C++/DAW/Audio (scancode, reuse) — dual-licensed frameworks (JUCE/Tracktion AGPLv3 vs. Commercial); GPL VST2/FFTW; Godot 4 Games (engine license dump) — Godot itself is MIT, but bundled GDExtensions, shaders, or CC-BY-SA packs aren't; Node/Web/Electron (license-checker) — bundled web UIs ship minified JS, emit THIRD_PARTY_NOTICES.txt in dist; Docker Containers (trivy image, syft) — shipping a container image distributes Debian/Alpine OS packages (GPL/LGPL).

**Dual-licensed C++ frameworks:** JUCE or Tracktion Engine offer AGPLv3/GPLv3 for open-source projects or a paid commercial license for closed-source builds. Track revenue thresholds and license keys explicitly. *(See C1 — CORRECTED (Wave 4 delta track, T1-01): JUCE is AGPLv3/commercial dual, Tracktion is GPLv3-or-later/commercial dual; the v1 book was right for JUCE and wrong for Tracktion, the v1.1 book the reverse.)*

**Standardize SPDX file headers:** add `SPDX-License-Identifier: MIT` (or Apache-2.0 / LicenseRef-Proprietary) to source files so automated scanners never misclassify your own code as NOASSERTION.

## Pack 7 — SBOM Standards (detail)

An SBOM is a signed, versioned inventory of every first-party and third-party component in a build. Generate automatically from lockfiles and build outputs — never hand-maintain spreadsheets.

```bash
syft dir:. -o cyclonedx-json=sbom.cdx.json
syft dir:. -o spdx-json=sbom.spdx.json
```

Minimal CycloneDX component anatomy: `{"type": "library", "name": "okhttp", "version": "4.12.0", "purl": "pkg:maven/com.squareup.okhttp3/okhttp@4.12.0", "hashes": [{"alg": "SHA-256", "content": "<hex>"}], "licenses": [{"expression": "Apache-2.0"}]}`.

CycloneDX 1.7 (OWASP/ECMA-424) vs. SPDX 3.0 (Linux Foundation/ISO 5962): CycloneDX strengths are security, VEX exploitability, ML-BOM, CBOM; formats JSON, XML, Protocol Buffers; CISA 2026 fields serialNumber, lifecycles, purl, hashes, in-doc sig. SPDX strengths are license compliance, file-level provenance, AI/Dataset profiles; formats JSON-LD, RDF, Tag-Value; fields document namespace, sbomType, NOASSERTION, external sig. Recommended default: CycloneDX for app/container security & CVE triage; pair SPDX alongside when enterprise legal asks for it.

**CISA 2026 Unknowns Rule:** explicitly distinguish genuinely unknown fields (NOASSERTION) from intentionally redacted fields, and include full transitive dependency coverage — not just direct deps.

**Attach SBOMs to every GitHub release:** upload sbom.cdx.json + SHA256SUMS.txt alongside every release APK/ZIP so audits and CVE scans run in seconds without rebuilding old tags.

## Pack 8 — Commercial Packaging (detail)

Standard root compliance file layout:

```
repo-root/
  LICENSE                    # Your project license (or LicenseRef-Proprietary)
  NOTICE                     # Required Apache-2.0 upstream attributions (preserved verbatim!)
  THIRD_PARTY_LICENSES.md    # Human-readable list of code, fonts, icons, audio & AI model terms
  SBOM/release-v1.0.cdx.json # Machine-readable CycloneDX 1.7 inventory
  docs/CLEAN_ROOM_LOG.md     # Provenance record for any protocol/format re-implementations
```

Governance patterns: Apache-2.0 NOTICE — copy readable upstream NOTICE lines into your app's NOTICE (deleting NOTICE violates Apache-2.0 §4(d) even though Apache is permissive). Free + Pro Flavors — share one core module; gate Pro features via Play Billing/license key (never include GPL/CC-BY-NC code in Free if Pro links the same core — see C17, wording is muddled). Open-Core/Dual License — sole copyright holder offers GPL/AGPL + paid commercial license (accepting external PRs without a CLA prevents you from re-licensing later). Trademark Separation — code license does not grant brand name/logo rights (reserve app names and logos explicitly in TRADEMARKS.md).

**Private Repo ≠ License Immunity:** keeping a GitHub repository private does not exempt a distributed APK, desktop installer, or Play Store release from GPL, LGPL, or Apache NOTICE obligations once shipped to users.

**Check Transitive "Free" SDK Terms:** proprietary SDKs (Play Billing, Maps, Firebase, AdMob) carry click-through SDK Terms of Service prohibiting resale, reverse engineering, or unauthorized caching — track them alongside OSS licenses.

## Pack 9 — CI License & SBOM Gates (detail)

Fail-closed GitHub Actions compliance gate (as printed — see C2/C3, do NOT copy verbatim):

```yaml
jobs:
  license-audit:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Generate CycloneDX 1.7 SBOM
        uses: anchore/sbom-action@v0
        with: { format: "cyclonedx-json", output-file: "sbom.cdx.json" }
      - name: Fail-Closed License Policy Check (Trivy)
        uses: aquasecurity/trivy-action@master
        with:
          scan-type: "sbom"
          scan-ref: "sbom.cdx.json"
          scanners: "license"
          severity: "HIGH,CRITICAL"
          exit-code: "1" # Blocks PR on GPL/AGPL/CC-BY-NC/Unknown!
```

Policy-as-code rule tiers: Auto-Allow — MIT, ISC, BSD-2-Clause, BSD-3-Clause, Apache-2.0, CC0-1.0, OFL-1.1 (PR passes; auto-added to THIRD_PARTY_LICENSES). Review Required — MPL-2.0, LGPL-2.1, LGPL-3.0, EPL-2.0, CC-BY-4.0 (explicit waiver + linking/attribution check). Hard Block (CI=1) — GPL-*, AGPL-*, SSPL-*, CC-BY-NC*, NOASSERTION, UNKNOWN (fails PR immediately; must swap dep or isolate process).

**Versioned Waiver Allowlist (expiry dates):** if an LGPL or custom-licensed component is approved, pin its exact purl + version + justification in `.license-waivers.json` so a future license flip re-triggers CI automatically.

**Zero-noise diff reviews:** run `actions/dependency-review-action` on PRs to comment only on newly introduced dependencies — instant feedback before a forbidden library ever hits main.

---

## Corrections (verified in code or live, 5 Dec 2026)

### C1 — Pack 6 mislabels the copyleft family, differently in each version. CORRECTED (Wave 4 delta track, T1-01): JUCE is AGPLv3/commercial dual; Tracktion is GPLv3-or-later/commercial dual.

The Pack 6 table says "Dual-licensed frameworks (JUCE/Tracktion AGPLv3 vs. Commercial)" in v1 and "…GPLv3 vs. Commercial" in v1.1. Each version is half-wrong: v1 was right for JUCE and wrong for Tracktion; v1.1 is right for Tracktion and wrong for JUCE. JUCE is AGPL-3.0-only or a paid commercial license (verified at pinned d60b7a7: LICENSE.md L8–L12, root CMakeLists.txt L46–L48, JUCE.spdx.json "AGPL-3.0-only OR LicenseRef-JUCE-Commercial", repeated per module); Tracktion Engine is GPL-3.0-or-later or a paid commercial license (verified at pinned c629312: LICENSE.md L3–L4). The distinction matters: AGPL §13 triggers source-disclosure obligations on network interaction, so the AGPL §13 consequence STANDS for the JUCE half — whether TCS's loopback-only IPC (127.0.0.1:9450, Ollama 127.0.0.1:11450) triggers it is a qualified-review question. Do not cite "GPLv3" for JUCE, and do not cite "AGPL" for Tracktion.

→ Glenn: the TCS lens must use AGPLv3 for JUCE and GPLv3-or-later for Tracktion — two separate elections (D7), not one.

### C2 — Pack 9's CI workflow as printed violates Glenn's SHA-pin decision AND is a fragment. Do not copy verbatim.

Two problems. (a) The pins are mutable: `anchore/sbom-action@v0` (major-version tag) and `aquasecurity/trivy-action@master` (a branch). Glenn's recorded decision (Git/CI-CD book, resolved in favor of SHA pins) requires full 40-char SHA pins. (b) The "workflow" is a fragment: it starts at `jobs:` — no `on:`, no `name:`, no checkout step, no JDK/Android setup, no permissions. It cannot run as printed — the same fragment problem as the Play Billing book's Pack 9 gate (C4 there). Corrected shape: add the standard `on: pull_request` + `jobs:` + `runs-on:` + checkout at the verified v4.2.2 SHA (`actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683`), then re-pin sbom-action and trivy-action to SHAs before copying into any repo. Workflow-file changes are token-blocked for this VM anyway (draft-from-here, Glenn applies — same as the Git book).

→ Glenn: the Pack 9 gate needs a SHA-pinned rewrite before it lands anywhere (D3).

### C3 — Pack 9's `scanners: "license"` + `severity: "HIGH,CRITICAL"` combination is suspect. Verify before copying.

Trivy license-scan findings carry no severity; the severity filter applies to vulnerability scanning. With `scanners: "license"` set, the `severity: "HIGH,CRITICAL"` line is either ignored or makes the gate silently pass. The book never explains the interaction. Verify against Trivy's docs/behavior before copying the step — do not assume the gate fails closed as printed.

### C4 — AboutLibraries 15.3.0 VERIFIED current, but the book never states its toolchain floor.

Verified live 5 Dec 2026 (Gradle Plugin Portal + mikepenz/AboutLibraries README): 15.3.0 is the latest, created 13 Oct 2026; the release line reads "Compose 1.12.x | New UI | AGP 9 | Kotlin 2.4 | Compile 37 | v15.3.0". The book's "Verified Oct 2026" holds — but it never states that floor. Consequences for Glenn's repos: LexiForge (Kotlin 2.0.21, compileSdk 35), IndiOSINT (Kotlin 2.1.0), Atlas (Kotlin 2.1.0) would all need toolchain bumps to adopt 15.3.0; Tagger KGP 2.3.20 is below 2.4 too; only HuntingDog (Kotlin 2.2.10, compileSdk 37) is close. Also the snippet's `StrictMode.FAIL` / `collect { configPath = file("config/licenses") }` DSL shape is plausible but was not verified against the plugin reference — verify before pasting.

→ Glenn: AboutLibraries adoption order (D8) must include the AGP 9 / Kotlin 2.4 / compileSdk 37 floor.

### C5 — Pack 9's hard-block tier (GPL-* fails PR) is incompatible with Tagger as printed.

Tagger IS GPLv3 by design: root LICENSE is the full GPL-3.0 text, and LICENSES.md (112 lines) documents the deliberate `ffmpeg_kit_extended_flutter` `type: "full", gpl: true` build (libx264 + GPL DSP filters). Applied naively, the Pack 9 gate fails Tagger's own build. The allow-list needs a GPL carve-out for a GPL-first repo — GPL belongs in "Review Required" there, not "Hard Block". The book never considers a GPL-first repo; every repo in Glenn's program is not commercial-closed by default.

→ Glenn: Tagger policy needs the GPL carve-out (D4).

### C6 — Atlas #16: the book's Pack 2 clean-room rule is the shape of resolution path C, but issue #16 explicitly warns a hand-coded reimplementation is NOT automatically clean-room.

Issue #16 (OPEN, verified live via `gh issue view 16`) vendors ten upstream `meshtastic/protobufs` `.proto` files from tag `v2.8.2` / commit `ffd5ad428da6db4a7ddfe62e06548718cc2603e0` (see `UPSTREAM_PIN.json` and `LICENSE-GPL-3.0.txt`) and uses Square Wire to generate `org.meshtastic.proto.*` classes included in the SDK JAR. The upstream protobuf repository states GPL-3.0; the Meshtastic SDK team's licensing ADR distinguishes copyrightable schema source from the wire protocol itself — but this does NOT grant an alternate license for copied schema files. The issue's own words: "Do not infer that Firebase automatically violates GPL, nor that a hand-coded reimplementation is automatically clean-room." The book's clean-room rule ("author from public protocol docs and record provenance in Git") needs that caution attached — provenance alone does not dispose of the question. The ADR is a fact, not a license grant.

→ Glenn: #16 still needs the qualified licensing review; the book adds Pack 2's shape but no new facts (D1).

### C7 — Atlas has NO root LICENSE at all. Pack 8's root layout is entirely missing in the repo where the distribution blocker lives.

Verified 5 Dec: no `LICENSE`, `NOTICE`, `THIRD_PARTY_LICENSES.md`, `SBOM/`, or `.license-waivers.json` anywhere in the Atlas repo root; zero `SPDX-License-Identifier` hits in Kotlin sources. The Meshtastic vendoring itself is well-provenanced — `UPSTREAM_PIN.json` carries tag, commit, license GPL-3.0, licenseSha256, and per-file SHA-256 + bytes + URL for all ten files, and `LICENSE-GPL-3.0.txt` sits beside them — which is exactly the pinning practice Packs 7/9 want. The disposition is the blocker, not the provenance. But the repo's own license is undefined: Pack 1's rule ("no license = All Rights Reserved") applies to Glenn's own code here. Atlas AGENTS.md confirms the distribution hold is live-enforced (the 2026-11-27 operator grant "does not convert a distribution hold (Issue #16, Issue #9...) into a release approval").

### C8 — IndiOSINT, TCS, and Vision also have no root LICENSE file.

Verified 5 Dec: IndiOSINT (no LICENSE, no NOTICE, no THIRD_PARTY_LICENSES; zero SPDX headers; zero AboutLibraries), TCS (no LICENSE, no NOTICE; zero SPDX headers in `src/`), Vision Engine (no LICENSE, no NOTICE; zero AboutLibraries/SPDX/showLicensePage). Three more public repos whose own code is All Rights Reserved by default under Pack 1's rule. Contrast: HuntingDog (LICENSE = MIT, Glenn Lee Clark IV 2026), LexiForge (LICENSE = MIT), MemoirForge (LICENSE = MIT), vault (LICENSE = MIT code & shaders / CC0 1.0 art), Pathfinder hub (LICENSE = MIT + NOTICE.md), Recovery (LICENSE + NOTICE, MIT, Toxic Creationz), Tagger (LICENSE = GPL-3.0 full text + LICENSES.md).

→ Glenn: root-LICENSE decision for four repos (D2) — MIT? GPL? LicenseRef-Proprietary?

### C9 — LexiForge: llama.cpp is fetched at configure time; its MIT LICENSE lives only in the build dir, not the repo.

Verified: `android/app/src/main/cpp/CMakeLists.txt:11` `include(FetchContent)`; `:14-18` `FetchContent_Declare(llama_cpp GIT_REPOSITORY https://github.com/ggml-org/llama.cpp.git GIT_TAG v1.0.0-b12359-b1b770d GIT_SHALLOW TRUE)`; `:27` `FetchContent_MakeAvailable(llama_cpp)`. The fetched tree's LICENSE is not in the repo (only `CMakeLists.txt` + `jni.cpp` under `cpp/`). No NOTICE, no THIRD_PARTY_LICENSES. Pack 5's native .so blind spot + Pack 8's NOTICE are live here. The pin itself is good practice (exact tag, shallow fetch). Related, still open: zero SHA-256 checks on GGUF downloads (SE-M2 — zero `sha256`/`SHA-256` hits in `app/src/main/java`) — that is also the ML-BOM gap: no per-model SHA-256 manifest for downloaded weights (Pack 3's model-card manifest does not exist).

### C10 — LexiForge's lexicon data is CC-BY-SA-derived with no attribution surface found.

The ETL ingests Kaikki Wiktionary (CC-BY-SA 4.0) + CMUdict (BSD) + Open English WordNet; the shipped `lexicon_slim.db.gz` is a derivative of CC-BY-SA data. Verified 5 Dec: zero Wiktionary/Kaikki attribution hits in `app/src/main/java`, and zero attribution/license hits in `etl/build_lexicon.py`. Pack 4's "keep WordNet/Wiktionary (CC-BY-SA) attribution & share-alike boundaries clear when bundling offline DBs" and "treat CC-BY-SA carefully for bundled data tables" are live here — the attribution half is missing and the share-alike boundary (does the bundled DB inherit share-alike?) is unanswered.

### C11 — Atlas fetches OSM tiles from tile.openstreetmap.org; Pack 4's scraping rule is a live question for the offline-pack pipeline.

Verified: `OfflineProviders.kt:84` URL template `https://tile.openstreetmap.org/{z}/{x}/{y}.png`; `AndroidHttpDownloader.kt:31` cites the OSM Tile Usage Policy (missing UA gets an app blocked). Pack 4's rule: OSM's data is ODbL, but tile.openstreetmap.org is a donated community server that forbids bulk offline scraping — build offline MBTiles from Geofabrik PBF extracts or licensed tile providers. Whether Atlas's pack downloads count as bulk scraping is unanswered. The attribution half is DONE: `OfflineProviders.kt:90-91` carries "© OpenStreetMap contributors" and "ODbL (openstreetmap.org/copyright)" — verify, don't re-add.

### C12 — HuntingDog MobileCLIP: zero code hits — the licensing question is prospective only.

Verified: zero `mobileclip` hits anywhere in `app/src/main/java` or `docs/` except the CV handbook README (which records the D6 decision). No DJI SDK dependency in `app/build.gradle.kts` (the DJI adapter is a stub + sim — CV book C6). So there is no DJI SDK-terms exposure and no MobileCLIP exposure today; both decisions (CV D6 rule-in-or-out, DJI SDK terms when the real SDK lands) are prospective. HuntingDog's own LICENSE is MIT. The dead `billing-ktx:7.1.1` dependency (`app/build.gradle.kts:87`, `freeImplementation`) is also a Pack 5/Rule-10 prune: an unused library inflating the SBOM for zero value.

### C13 — Zero license/SBOM CI gates in ANY repo. Pack 9 is greenfield everywhere.

Verified 5 Dec: `trivy|syft|pip-licenses|reuse lint|license.*scan|sbom` — zero hits across all nine repos' `.github/workflows/` (Atlas, HuntingDog, IndiOSINT, LexiForge, TCS, Tagger, Vision, vault, Pathfinder). No repo emits an SBOM on release; no repo has a `.license-waivers.json`. Workflow-file changes are token-blocked for this VM (draft-from-here, Glenn applies — same as the Git book).

### C14 — zeroconf 0.151.3 in the hub is LGPL-2.1: Pack 9's "Review Required" tier, not a block.

Verified: `hub/requirements.txt:28` `zeroconf==0.151.3`. zeroconf is LGPL-2.1 — it needs a waiver entry (`.license-waivers.json`, by PURL), not a fail. The rest of the hub's pinned deps are permissive (fastapi, httpx, PyJWT, Pillow, cryptography, faster-whisper, sqlite-vec). The hub's NOTICE.md is otherwise genuinely careful: Paizo PRD text under OGL 1.0a, pf2ools JSON under MIT, gap-fill scrapes under Paizo's Community Use Policy, Product Identity deliberately not scraped. No PyQt/chardet/unidecode anywhere in the hub.

### C15 — The vault is the most compliant repo in the program. Pack 8 is its model, not its fix.

Verified: `LICENSE` (MIT code & shaders / CC0 1.0 art) + `THIRD_PARTY_LICENSES.md` with CC0 packs (sparklinlabs/superpowers-asset-packs, seloc0des/godot-dungeon-starter) and Poly Haven/ambientCG PBR materials with per-material source URLs. Godot itself is MIT (book correct). Remaining: zero SPDX headers in `tools/` + `studio_service/`, and no SBOM. The vault is the repo to copy the THIRD_PARTY_LICENSES pattern from.

### C16 — Tagger's LICENSES.md already documents the GPL FFmpeg decision. Pack 6's "verify --enable-gpl is off" does NOT apply.

Verified: `LICENSES.md` (112 lines, 23 GPL hits) documents `ffmpeg_kit_extended_flutter` 0.6.2 configured `type: "full", gpl: true` — a complete FFmpeg build including GPL-licensed libraries (libx264, GPL-gated DSP filters) — and states the combined work must be conveyed under GPL. Tagger is GPLv3 by design, not by accident. Zero `showLicensePage`/AboutLibraries/SPDX hits — governance is manual via LICENSES.md. Pack 5's "zero GPL code in iOS/KMP/Flutter iOS targets" is moot (Android-only).

### C17 — Pack 8's "Free + Pro Flavors" row is muddled wording, not substance.

"Never include GPL/CC-BY-NC code in Free if Pro links the same core" reads as if the flavor boundary contains copyleft. The real rule: if the core is shared and Pro links it, the GPL applies to the combined work in BOTH flavors. The flavor boundary doesn't contain anything. Flag the wording; the underlying point (shared-core GPL contaminates both editions) is right — and it matters for HuntingDog's free/pro dual editions.

### C18 — "CISA 2026 elements" is unsourced framing. Verify before citing as a 2026 standard.

CISA's SBOM minimum elements guidance is 2021; the book's "CISA 2026" label is the book's own framing. The underlying fields (serialNumber, lifecycles, purl, hashes, in-doc sig) are real CycloneDX 1.7 fields. Don't cite "CISA 2026" as a standard version until verified.

### C19 — Pack 2's IPC boundary does not dispose of Atlas #16. The schema-file question is the whole issue.

Atlas's Meshtastic path IS a wire/BLE protocol (not a linked GPL SDK) — Square Wire generates classes from vendored `.proto` schema files. The book's IPC boundary rule ("implementing a public spec from scratch is clean") would dispose of the question only if the schema files themselves weren't copied. They were — ten of them, pinned and hashed. The GPL question is about the copied schema source, exactly as issue #16 frames it. Don't file "use the wire protocol instead" as the fix for #16; the fix is the disposition decision (D1).

### C20 — Verified correct, no correction needed.

CycloneDX 1.7 = ECMA-424 ✓ (standardized 2025). SPDX 3.0 = ISO/IEC 5962:2021 ✓. Whisper MIT ✓. Qwen Apache-2.0 ✓. Nomic-Embed Apache-2.0 ✓. Ultralytics AGPL-3.0 ✓. Gemma Terms of Use / Llama Community License ✓. MobileCLIP Apple AMLR research-only ✓ (already verified in the CV book). Freedoom BSD-3-Clause ✓. CMUdict BSD ✓. Wiktionary CC-BY-SA ✓. OSM ODbL ✓. SIL OFL 1.1 ✓. PyQt GPL ✓. chardet LGPL-2.1 ✓. unidecode GPL-2.0 ✓. FFTW GPL/commercial dual ✓. Godot MIT ✓. `syft dir:. -o cyclonedx-json=sbom.cdx.json` valid syntax ✓. AboutLibraries 15.3.0 current ✓ (13 Oct 2026, verified live). "12 Pages Total" ✓. MapLibre pins confirmed in code (Atlas 13.3.1, HuntingDog 11.8.0).

## Overlap with the Git/CI-CD book — do not duplicate

The Git/CI-CD 10-pack already covered the CI-gate shape: Pack 5 (supply-chain & 40-char SHA pinning — resolved in favor of SHA pins, Glenn's recorded decision), Pack 6 (release engineering & attestations — release.yml is the answer for Atlas #10), Pack 9 (.gitattributes, hooks & secret purge). This book's Pack 9 duplicates the gate shape but violates the SHA rule itself (C2: `@v0` + `@master` pins). The lens must RE-PIN the Pack 9 workflow to SHAs per the Git book, not duplicate the Git book's work. Likewise the Security 10-pack's Pack 9 (SHA CI) overlaps the SBOM-release half. The new ground in this book is the licensing substance (taxonomy, copyleft boundaries, AI weights, media/maps, AboutLibraries, SBOM formats, NOTICE/dual-license governance) — the CI mechanics are already owned by the Git book.

## Repo fit table (verified 5 Dec)

| Repo | Root LICENSE | NOTICE / THIRD_PARTY | SPDX headers | AboutLibraries | Headline licensing surface |
|---|---|---|---|---|---|
| Atlas | NONE | none | 0 | none | #16 Meshtastic GPL-3.0 protos (blocker); OSM ODbL ✓; MapLibre 13.3.1 |
| Tagger | GPL-3.0 | LICENSES.md (112 lines) | 0 | none | GPL-first by design; FFmpeg full+gpl:true; Pack 9 gate needs GPL carve-out |
| IndiOSINT | NONE | none | 0 | none | Vendored llama.cpp (MIT, pinned b10786/de8656b); no root license |
| LexiForge | MIT | none | 0 | none | FetchContent llama.cpp v1.0.0-b12359-b1b770d; CC-BY-SA lexicon data; no GGUF SHA (SE-M2) |
| TCS | NONE | none | 0 | n/a (C++) | JUCE 9.0.5 AGPLv3 + Tracktion GPLv3-or-later, commercial dual; no commercial-license record visible |
| HuntingDog | MIT | none | 0 | none | MapLibre 11.8.0; dead billing-ktx 7.1.1 (prune); MobileCLIP/DJI prospective only |
| Vision | NONE | none | 0 | none | ML Kit/CameraX AARs with forced pins; no root license |
| Vault | MIT/CC0 | THIRD_PARTY_LICENSES.md | 0 | n/a | Most compliant repo; extend to SPDX/SBOM |
| Pathfinder hub | MIT | NOTICE.md (OGL/CUP) | 0 | n/a | zeroconf LGPL-2.1 waiver; otherwise careful |
| Recovery | MIT | NOTICE | — | — | Light; LICENSE+NOTICE exist |
| MemoirForge | MIT | none | — | — | Light; Pack 4 asset licensing for v0.1.0 bundle |
| Council overlay | — | — | — | — | Local copy only (not a git repo) |

## Decisions for Glenn (D1–D10)

- **D1 Atlas #16 disposition (the big one):** comply-with-GPL vs clean-room reimplementation vs drop Meshtastic — needs qualified licensing review. The book adds Pack 2's shape but no new facts. The 2026-11-27 operator grant does NOT lift the distribution hold.
- **D2 Root LICENSE for IndiOSINT / TCS / Vision / Atlas:** MIT? GPL? LicenseRef-Proprietary? Pack 8's root layout is the shape; Glenn picks the license per repo.
- **D3 Pack 9 gate adoption order + SHA re-pinning:** which repos first; the workflow needs a SHA-pinned rewrite (C2) before it lands anywhere. Token-blocked — draft-from-here, Glenn applies.
- **D4 Tagger GPL carve-out in the Pack 9 policy:** GPL in "Review Required", not "Hard Block", for a GPL-first repo.
- **D5 LexiForge CC-BY-SA lexicon attribution + ML-BOM:** model-card manifest per Pack 3 + SHA-256 for GGUF downloads (folds into SE-M2/K3); attribution surface for the Wiktionary-derived lexicon.
- **D6 HuntingDog MobileCLIP rule-in-or-out** (carried from CV book D6) + DJI SDK terms when the real SDK lands. Both prospective today.
- **D7 TCS JUCE/Tracktion commercial license:** record it or confirm GPL compliance (revenue thresholds, license keys). No record visible in the repo; do NOT assume Glenn lacks one — it is unverified.
- **D8 AboutLibraries 15.3.0 adoption order + toolchain bumps:** AGP 9 / Kotlin 2.4 / compileSdk 37 floor (C4). Which repo first?
- **D9 Atlas OSM tile pipeline:** Geofabrik PBF extracts vs tile.openstreetmap.org fetches (C11).
- **D10 SBOM-per-release (CycloneDX 1.7 + SHA256SUMS.txt):** which repos first — Atlas #10 release job is the natural first.
- **D11 (v1.1) Pack 9 gate is now a usable template, not a fragment — but the lens must resolve real 40-char SHAs** for actions/checkout, anchore/sbom-action, and aquasecurity/trivy-action before it lands anywhere, and add `permissions:` + `name:`. Do NOT paste the book's `<40-char-commit-sha>` placeholders. Also verify the C3 severity question (still open) as part of the same work.
- **D12 (v1.1) Tagger GPL carve-out policy shape:** the book now names the exemption but gives no mechanism — the lens must specify it (own GPL-3.0 allowlisted by PURL / repo scope in `.license-waivers.json`, or a Trivy policy exception) and reconcile it with Pack 10's unconditional decoder row and Golden Rule 9, which still read as "block GPL-*" with no exception.

## Placement plan (not executed — ingest and plan only)

Draft PRs (branch `docs/handbooks-oss-licensing-compliance-sbom-10pack-2026-12-04` off `origin/main`, PDF + README under `docs/handbooks/`, blob-verify 1,492,269 bytes):

| Repo | Fit | Branch note |
|---|---|---|
| **Atlas** | Strongest — #16 is THE blocker; Pack 2 is the disposition shape | No side chat — report in main chat |
| **Tagger** | Strong — GPL-first repo; LICENSES.md is the lens target; Pack 9 gate needs GPL carve-out | Use `--head` on `gh pr create` (known quirk) |
| **IndiOSINT** | Strong — no root LICENSE; vendored llama.cpp | — |
| **LexiForge** | Strong — FetchContent llama.cpp; CC-BY-SA lexicon data; SE-M2 ML-BOM gap | Clone is on main now (20a91db); verify before branching |
| **TCS** | Strong — JUCE/Tracktion dual-license; no LICENSE at all | — |
| **HuntingDog** | Medium — MIT exists; dead-dep prune + prospective DJI/MobileCLIP | No side chat — report in main chat |
| **Vision** | Medium — no root LICENSE; AAR pins | — |
| **Vault** | Medium — model repo; extend THIRD_PARTY_LICENSES → SPDX/SBOM | — |

Short loads only (no PR): **Pathfinder hub** (NOTICE already careful; zeroconf waiver + SBOM-per-release as the lens), **Recovery** (LICENSE+NOTICE exist; light), **MemoirForge** (LICENSE exists; Pack 4 asset licensing for the v0.1.0 bundle).

Local copy only: **council overlay** (`~/workspace/council-overlay/docs/handbooks/` + README entry, no PR — not a git repo).

No placement, no load: TacPlanShooter (no licensing surface beyond Godot MIT — verify at placement time if the parent wants it included; the vault covers the Godot angle).

## Audit-restart instruction (for the loads)

**v1.1: DELTA TRACK, not a full re-audit** — see the v1.1 section above for scope and reasons.
The v1 instruction below stands for the v1 findings, which are unchanged.

Glenn asked for the full adversarial deep-audit restarted against the new findings. Per book per repo: fresh read-only tracks against current main, findings with concrete implementation-PR plans as drafts, Glenn sole merge authority. Do NOT re-audit closed items. Do NOT duplicate the Git/CI-CD book's Pack 5/6 work — re-pin Pack 9 to SHAs instead. Atlas + HuntingDog have no side chat — their reports go in the main chat. Sequencing notes at placement time: LexiForge PF-1 + MC-1 building (draft PRs #36/#37 CI-green, unmerged); Tagger audit #3 NOT RECONCILED with W2-11 + W2-16 blocked on the execution-risk go-ahead; IndiOSINT reconciliation under merge-and-prune authorization; Atlas audit NOT RECONCILED with G1–G6 + first batch P1+P2+P4 awaiting Glenn; Pathfinder PR-B #71 RED, PR-C #58 needs Glenn's go-ahead — do not touch; Vision full reconciliation loop running under Glenn's instruction; Recovery D1–D4 wire-up running, keep merging on PR-head green.
