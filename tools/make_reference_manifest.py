#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Regenerate the tracked-file SHA-256 reference manifest.

Run from the repo root (or anywhere) with:
    C:\\venv-hub\\venv\\Scripts\\python.exe tools\\make_reference_manifest.py

Only git-tracked files are pinned, except the manifest itself. Stage all
intended changes first so the new files are part of `git ls-files`.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MANIFEST = ROOT / "blueprints" / "FLUTTER_REFERENCE_MANIFEST.json"
EXCLUDED = {MANIFEST.relative_to(ROOT).as_posix()}


def normalized_sha256(data: bytes) -> str:
    """SHA-256 with CRLF folded to LF, so a file hashes identically on a
    Windows (CRLF) worktree and a Linux (LF) worktree. The manifest pins
    content, not line endings — without this the gate fails on Linux for
    every file a Windows checkout touched (101 false mismatches at e5f25db).
    """
    return hashlib.sha256(data.replace(b"\r\n", b"\n")).hexdigest()


def build_payload() -> dict:
    tracked = subprocess.run(
        ["git", "ls-files", "-z"],
        cwd=ROOT,
        capture_output=True,
        check=True,
    ).stdout.decode("utf-8", errors="surrogateescape").split("\0")
    entries = []
    total = 0
    for rel in sorted(p for p in tracked if p and p not in EXCLUDED):
        target = ROOT / rel
        if not target.is_file():
            continue
        data = target.read_bytes()
        entries.append(
            {
                "path": rel,
                "bytes": len(data),
                "sha256": normalized_sha256(data),
            }
        )
        total += len(data)
    return {
        "tag": "flutter-final-v2",
        "scope": (
            "all git-tracked files except this manifest; pinned with "
            "line-ending-normalized SHA-256 (CRLF/LF-insensitive). The "
            "frozen-reference program was RETIRED 2026-12-10 (Glenn): "
            "Flutter is the active stack, `flutter-final` remains as the "
            "historical tag, and no `flutter-final-v2` tag exists. This "
            "manifest is the chain check for the current tree."
        ),
        "files": entries,
        "counts": {"files": len(entries), "bytes": total},
    }


def dump(payload: dict) -> str:
    return json.dumps(payload, indent=2, ensure_ascii=False) + "\n"


def main() -> int:
    parser = argparse.ArgumentParser(description="Regenerate the reference manifest.")
    parser.add_argument(
        "--check",
        action="store_true",
        help="compare the on-disk manifest with a fresh one; exit 1 if it differs",
    )
    args = parser.parse_args()
    payload = build_payload()
    if args.check:
        if not MANIFEST.is_file():
            print(f"MISSING: {MANIFEST.relative_to(ROOT)}")
            return 1
        current = json.loads(MANIFEST.read_text(encoding="utf-8"))
        fresh_paths = {e["path"]: e["sha256"] for e in payload["files"]}
        current_paths = {e["path"]: e["sha256"] for e in current["files"]}
        failures = 0
        for path in sorted(set(fresh_paths) | set(current_paths)):
            if path not in current_paths:
                print(f"NOT-PINNED: {path}")
                failures += 1
            elif path not in fresh_paths:
                print(f"STALE: {path}")
                failures += 1
            elif fresh_paths[path] != current_paths[path]:
                print(f"CHANGED: {path}")
                failures += 1
        if failures:
            print(f"manifest STALE: {failures} file(s) differ")
            return 1
        print(f"manifest up to date: {payload['counts']['files']} files")
        return 0
    tmp = MANIFEST.with_name(MANIFEST.name + ".tmp")
    tmp.write_text(dump(payload), encoding="utf-8")
    os.replace(tmp, MANIFEST)
    print(f"manifest refreshed: {payload['counts']['files']} files, {payload['counts']['bytes']} bytes")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
