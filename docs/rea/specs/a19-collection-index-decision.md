# A19 — K2-3: collection index decision brief (Room vs filesystem-scan-as-design)

- **Item:** A19 (auto-copy spec Part A, differentiator #19). Decision
  K2-3: whether Vision needs a collection index (Room/SQLite) or keeps
  filesystem-scan-as-design.
- **Status on main `cef63f8` (verified by direct read): DECISION BRIEF.**
  Do not build it. Present the brief and wait for Glenn's call.
- **License verdict: IDEAS-ONLY (Aves, BSD-3-Clause).** The Aves
  CollectionSource is a *reference* for what an index looks like — not
  code to lift. **No SQLite without the K2-3 decision.**

## Source (behavioral spec only — no candidate code is reproduced here)

- **Aves Libre**, `deckerst/aves`, `develop` head `a0a34d2c`, v1.15.14,
  **BSD-3-Clause — ideas-only for this item.** Pattern A-5 (pass-2
  correction C2): Aves's `CollectionSource` is a **SQLite-backed index**
  — `lib/model/source/collection_source.dart`, `lib/model/db/
  db_sqflite.dart`, schema/upgrade files, `sqflite:` in pubspec. The
  index is what makes Aves's collection fast (bulk rename, filtering,
  sorting all query the index, not the filesystem). The index is also
  what makes Aves *complex* (schema migrations, upgrade paths, a
  database that can drift from the filesystem).
- **Vision's current design:** filesystem-scan-as-design — no index,
  no SQLite, no Room. The renamer scans the granted folder each time.
  This is simpler and cannot drift, but it is slower on large folders
  and cannot answer "which files changed since last time" without a
  full scan.

## The decision (present to Glenn; do not settle)

- **Option 1 — Keep filesystem-scan-as-design.** No index, no SQLite,
  no Room. Simpler, cannot drift, slower on large folders. The renamer
  as built today.
- **Option 2 — Add a collection index (Room on native, or sqflite on
  the Flutter side).** Faster on large folders, enables "changed since
  last time" and filtering/sorting without a full scan. Costs: schema
  migrations, upgrade paths, a database that can drift from the
  filesystem, and a new storage dependency (Room or sqflite) that must
  be maintained.
- **What the decision must also answer:** if an index is added, where
  does it live (native Room or Flutter sqflite), and who owns the
  migration path when the schema changes.

## Current state on main `cef63f8` (verified by direct read)

- No SQLite in native; only DataStore Preferences in `GrantStore.kt`.
- No `sqlite3` in `tools/`.
- No Room, no repository, no index anywhere in the tree.

## What this spec does NOT do

- It does not add an index. It does not add Room or sqflite. It records
  the reference and the trade-off so Glenn can decide.

## Sources

- Pass-2 report §2.1 (Aves A-5) and correction C2 (SQLite
  CollectionSource confirmed with exact files); auto-copy spec A19;
  Kotlin handbook audit (K2-3).
