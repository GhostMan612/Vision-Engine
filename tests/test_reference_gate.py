#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Tests for the reference gate (tools/make_reference_manifest.py,
tools/verify_reference.py). These run against the real repo checkout:
the manifest must be current and verify_reference must exit 0.
"""

from __future__ import annotations

import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "tools"))

import make_reference_manifest as maker
import verify_reference as verifier


def test_normalized_hash_is_crlf_invariant() -> None:
    assert maker.normalized_sha256(b"a\r\nb\r\n") == maker.normalized_sha256(b"a\nb\n")
    assert maker.normalized_sha256(b"a\r\nb") == verifier.normalized_sha256(b"a\nb")
    # Lone CR is content, not a line ending: must NOT be folded away.
    assert maker.normalized_sha256(b"a\rb") != maker.normalized_sha256(b"a\nb")


def test_verify_reference_exits_zero_on_current_checkout(monkeypatch) -> None:
    # verify_reference.main() rejects extra argv; pytest's argv would trip it.
    monkeypatch.setattr(sys, "argv", ["verify_reference.py"])
    assert verifier.main() == 0


def test_manifest_check_exits_zero_after_regen() -> None:
    result = subprocess.run(
        [sys.executable, "tools/make_reference_manifest.py", "--check"],
        cwd=Path(__file__).resolve().parent.parent,
        capture_output=True,
        text=True,
    )
    assert result.returncode == 0, result.stdout + result.stderr
