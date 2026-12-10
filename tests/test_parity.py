#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Golden replay: tools/golden_cases.json against the Python truth.

The golden corpus is the shared expectation file written by
`python tools/parity_probe.py --write-golden`. This test proves the
corpus is fresh for the Python half: every case is replayed from its
recorded file/dir/symlink layout and the plan, collisions and counts
must match exactly. The Dart half is proven by the probe itself when
a Dart toolchain is present; CI is Python-only and says so.
"""
from __future__ import annotations

import importlib.util
import json
from pathlib import Path
import sys

import pytest

ROOT = Path(__file__).resolve().parents[1]
GOLDEN = ROOT / "tools" / "golden_cases.json"


def load_truth():
    spec = importlib.util.spec_from_file_location(
        "rename_truth_parity", ROOT / "rename_camera_prefixes.py"
    )
    mod = importlib.util.module_from_spec(spec)
    sys.modules[spec.name] = mod
    spec.loader.exec_module(mod)
    return mod


TRUTH = load_truth()
CASES = json.loads(GOLDEN.read_text(encoding="utf-8"))


@pytest.mark.parametrize("case", CASES, ids=[c["name"] for c in CASES])
def test_golden_case_replays_against_python_truth(
    case: dict,
    tmp_path: Path,
) -> None:
    for dirname in case.get("dirs", []):
        (tmp_path / dirname).mkdir(parents=True, exist_ok=True)
    for name in case["files"]:
        path = tmp_path / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(b"SYNTHETIC:" + name.encode())
    for link, dest in case.get("symlinks", {}).items():
        try:
            (tmp_path / link).symlink_to(tmp_path / dest)
        except OSError:
            pytest.skip("symlinks unavailable on this platform")
    opts = case.get("opts", {})
    report = TRUTH.build_plan(
        tmp_path,
        tuple(opts.get("prefixes", ("IMG_", "VID_"))),
        opts.get("recursive", False),
        not opts.get("ignore_case", False),
    )
    planned = [
        [op.old_name, op.new_name]
        for op in sorted(report.planned, key=lambda o: o.old_name)
    ]
    assert planned == case["planned"]
    assert sorted(report.skipped_collision) == case["collisions"]
    assert report.skipped_symlink == case["skippedSymlink"]
    assert {
        "scanned": report.scanned,
        "planned": len(report.planned),
        "skippedNoPrefix": report.skipped_no_prefix,
        "skippedIsDir": report.skipped_is_dir,
        "skippedEmptyResult": report.skipped_empty_result,
        "collisions": len(report.skipped_collision),
    } == case["counts"]
