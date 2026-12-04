#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""verify_reference.py — prove a checkout matches the frozen reference.

Compares worktree files against blueprints/FLUTTER_REFERENCE_MANIFEST.json
(SHA-256 per file). Exit 0 = intact, 1 = mismatch/missing, 2 = usage error.
Untracked-but-unignored files are reported as warnings only (scratch space
is allowed; the manifest pins tracked content, not worktree tidiness).

Run: C:\\venv-hub\\venv\\Scripts\\python.exe tools\\verify_reference.py
"""

from __future__ import annotations

import hashlib
import json
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MANIFEST = ROOT / "blueprints" / "FLUTTER_REFERENCE_MANIFEST.json"


def normalized_sha256(data: bytes) -> str:
    """SHA-256 with CRLF folded to LF — must match make_reference_manifest.
    A Windows (CRLF) worktree and a Linux (LF) worktree hash identically;
    without this the gate reports every CRLF-touched file as MISMATCH.
    """
    return hashlib.sha256(data.replace(b"\r\n", b"\n")).hexdigest()


def _git_ls_files(args: list[str]) -> set[str]:
    try:
        out = subprocess.run(
            ["git", "ls-files", "-z", *args],
            cwd=ROOT,
            capture_output=True,
            check=True,
        ).stdout.decode("utf-8", errors="surrogateescape")
    except (subprocess.CalledProcessError, FileNotFoundError):
        return set()
    return {p for p in out.split("\0") if p}


def main() -> int:
    if len(sys.argv) > 1:
        print(f"usage: {Path(sys.argv[0]).name}")
        return 2
    if not MANIFEST.is_file():
        print(f"MISSING manifest: {MANIFEST.relative_to(ROOT)}")
        print("run: python tools/make_reference_manifest.py")
        return 2
    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    failures = 0
    pinned = set()
    for entry in manifest["files"]:
        pinned.add(entry["path"])
        target = ROOT / entry["path"]
        if not target.is_file():
            print(f"MISSING: {entry['path']}")
            failures += 1
            continue
        digest = normalized_sha256(target.read_bytes())
        if digest != entry["sha256"]:
            print(f"MISMATCH: {entry['path']}")
            failures += 1
    # Warnings only (exit code unaffected): tracked files the manifest does
    # not pin, and untracked-but-unignored files. The manifest pins tracked
    # content, not worktree tidiness.
    tracked = _git_ls_files([])
    for path in sorted(tracked - pinned - {MANIFEST.relative_to(ROOT).as_posix()}):
        print(f"NOT-PINNED: {path}")
    for path in sorted(_git_ls_files(["--others", "--exclude-standard"])):
        print(f"UNTRACKED: {path}")
    if failures:
        print(f"reference BROKEN: {failures} file(s) differ")
        return 1
    print(f"reference INTACT: {manifest['counts']['files']} files verified")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
