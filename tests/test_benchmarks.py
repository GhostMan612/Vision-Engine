#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Report-only performance benchmarks (PERF-3, Python half).

Two benchmarks, both over the same 1,000-file synthetic dir:
test_benchmark_build_plan runs build_plan; test_benchmark_manifest_verify
runs the read + normalized-SHA-256 hashing step that manifest verification
performs (tools/make_reference_manifest.py hashes via git ls-files over
the repo tree and takes no directory argument, so the hashing step over
the synthetic dir is the honest proxy for the manifest cost).

Report-only: no --benchmark-compare-fail until a baseline exists, no
threshold imposed day one (the book's 15% / 20% / 20-25% spread is
unreconciled). CI runs these only when pytest-benchmark is installed;
the workflow installs flake8 + pytest only, so the module skips itself
there via importorskip and CI stays green. Pin: pytest-benchmark==5.3.1
(see the CI-gate draft in ~/workspace/your_files/).
Run: pytest -q tests/test_benchmarks.py --benchmark-only
"""

from __future__ import annotations

import importlib.util
import sys
from pathlib import Path

import pytest

pytest.importorskip("pytest_benchmark")

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))

import rename_camera_prefixes as rcp

FILE_COUNT = 1000


def _load_manifest_tool():
    spec = importlib.util.spec_from_file_location(
        "make_reference_manifest", ROOT / "tools" / "make_reference_manifest.py"
    )
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


@pytest.fixture(scope="module")
def thousand_file_dir(tmp_path_factory):
    target = tmp_path_factory.mktemp("thousand")
    for index in range(FILE_COUNT):
        (target / f"IMG_{index:04d}.jpg").write_bytes(b"\x00" * 1024)
    return target


def test_benchmark_build_plan(benchmark, thousand_file_dir):
    report = benchmark(rcp.build_plan, thousand_file_dir)
    assert report.scanned == FILE_COUNT
    assert report.to_rename == FILE_COUNT


def test_benchmark_manifest_verify(benchmark, thousand_file_dir):
    manifest_tool = _load_manifest_tool()
    files = sorted(thousand_file_dir.iterdir())

    def _hash_all():
        return [manifest_tool.normalized_sha256(path.read_bytes()) for path in files]

    digests = benchmark(_hash_all)
    assert len(digests) == FILE_COUNT
    assert all(len(digest) == 64 for digest in digests)
