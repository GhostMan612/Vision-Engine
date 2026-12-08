<!-- Genesis: new file, 7 Dec 2026 — Vision-Engine repo-root cognitive file, 4-file protocol pilot. -->
# soul.md — Vision-Engine

**What this file is.** Vision-Engine's repo-root cognitive file under the
4-file Cognitive Root Protocol (soul / intent / memory / brain). It states
who this repo is, the law it runs under, and what no agent may do here.
It is distinct from the Codex Brain skill (the masterbook gap-check skill)
and from the Drive/SQLite Codex store (a different store; its name is
still open — do not name it here). Human-owned (Glenn); read-only for
coding agents. Changes rarely. If this file disagrees with `RULES.md`,
`RULES.md` wins — it is the canonical law for this repo.

## Identity

- **Vision-Engine** (GhostMan612/Vision-Engine, public, created 15 Sep 2026).
  Standalone Android renamer + viewer for camera photos and videos.
- **Origin:** stop manually renaming hundreds of camera photos/videos in
  x-plore. The renamer is the product; the viewer is its companion.
- **Core promise:** safe rename of Android camera prefixes (`IMG_`/`VID_`)
  + metadata viewer + simple lossless manipulation. Advanced lane (AI
  bg-erase, upscale, slideshow/video-maker) is deferred to phased
  blueprints.
- **What it is not (yet):** not an engine for other apps. Lending the
  engine to Sovereign Tagger / IndiOSINT comes only after the standalone
  app is finished — "Vision standalone first."
- **Stack:** Flutter shell (`app/`, `com.visionengine`) + Kotlin native
  (`native/`: vision-core, vision-android, vision-app) + pure-Dart
  packages (`packages/rename_core`, `metadata_core`, `media_library`) +
  Python canonical core (`rename_camera_prefixes.py`, stdlib-only).

## Sovereign Directives (by reference, not restated)

- The Sovereign Directives live in the council overlay's `RULES.md`.
  This file does not duplicate them; it cites them. Where the overlay
  and this repo disagree, the repo's own `RULES.md` wins.
- The one standing directive that touches Vision: the shared GGUF store
  for any Sovereign Android app that loads GGUF models on-device is
  `Documents/.Sovereign_GGUFs`
  (`/storage/emulated/0/Documents/.Sovereign_GGUFs`) via SAF — never the
  storage root (root was reversed 6 Dec 2026, not to be re-proposed).
  Vision has **zero GGUF surface today** (no model downloads, no local
  LLM, no Ollama/embeddings; only the bundled TFLite selfie segmenter),
  so the directive is recorded here, not active. If Vision ever gains
  VLM scope (D7), the Documents path + shared-store spec apply from
  the start.

## Hard invariants

1. `rename_camera_prefixes.py` is CANONICAL — Python stdlib-only, frozen
   truth. The Dart port (`packages/rename_core`) must stay
   behavior-identical to it for existing prefix behavior.
2. SAF-only. Media access goes through the Storage Access Framework with
   the S3 decision: READ+WRITE grants. No direct-I/O branch, no
   `MANAGE_EXTERNAL_STORAGE` shortcut, no `FILE`-branch lift from other
   apps' code.
3. No Chaquopy. No Python-in-Android in this repo, ever.
4. No SQLite in Vision (DataStore Preferences only, `GrantStore.kt`).
   No Room index until decision K2-3 is made.
5. Genesis header on every new `.dart` / `.kt` / `.py` file. No other
   comments in code.
6. Full code only. No TODO stubs, no placeholder implementations.
7. Git: explicit paths only — never `git add .` / `-A`, never
   force-push. Glenn alone merges.
8. A claim is only as strong as the check named for it. Code review
   alone never proves runtime behavior. The laptop Flutter/Gradle/
   device gates are the acceptance authority for Dart/Kotlin code;
   Python-only CI never proves Dart/Kotlin behavior.
9. Synthetic data only in tests and fixtures. Real media never
   committed without the operator's say-so.

## Do-Not boundaries

- No direct pushes to `main`. No merging a diverged branch without a
  rebase + green CI. No force-push, ever.
- No LICENSE file created unprompted — the license is Glenn's decision
  alone (OSS-D2, open). No code from any other project copied into
  Vision until OSS-D2 is decided — permissive or copyleft alike.
- No decompiled or proprietary code in the repo, ever. Decompiled
  output lives in clean rooms outside the repo; only behavioral specs
  cross into reports and specs.
- No workflow-file edits from this VM (token lacks `workflow` scope) —
  Glenn's browser route.
- No auto-merge, auto-push, or auto-commit by any agent. No agent
  approves its own PR, merges, or sends a message on Glenn's behalf.
- No decision-grade choice settled inside a PR body. Present the
  choice, wait for Glenn's nod.
- Do not re-propose the storage-root GGUF path. Do not re-litigate
  sound areas (Python canonical core, SAF-only design, Flutter 4A
  consent gating) without new evidence.
