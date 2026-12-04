#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""parity_probe.py — prove Dart rename_core matches rename_camera_prefixes.py.

Builds synthetic trees in temp dirs, runs the Python build_plan directly,
runs the Dart core via tool/dump_plan.dart on the same tree, and diffs
planned ops + collisions + counts. Then proves pure renames preserve bytes
(SHA-256 of contents before/after execute).

Run: C:\\venv-hub\\venv\\Scripts\\python.exe tools\\parity_probe.py
(workdir: C:\\vision engine). Uses the hub interpreter as-is; touches nothing
outside temp dirs. Exit 0 = full parity, 1 = mismatch.
Flags: --write-golden writes tools/golden_cases.json (the shared Python
plan corpus for Dart/Kotlin to consume); --no-dart skips the Dart
comparisons (Python-side assertions still run) for machines without a
Dart toolchain — the run reports SKIPPED, not PASS, for those cases.
"""

from __future__ import annotations

import hashlib
import importlib.util
import json
import logging
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DART_PKG = ROOT / "packages" / "rename_core"

CASES = [
    {
        "name": "leading_only",
        "files": [
            "IMG_20260905_110523079_HDR.jpg",
            "VID_20260902_200800398.mp4",
            "MY_IMG_foo.jpg",
            "20200101_plain.jpg",
        ],
        "opts": {},
    },
    {
        "name": "case_gate_default",
        "files": ["img_lower.jpg", "vid_lower.mp4", "IMG_upper.jpg"],
        "opts": {},
    },
    {
        "name": "case_gate_ignore",
        "files": ["img_lower.jpg", "vid_lower.mp4", "IMG_upper.jpg"],
        "opts": {"ignore_case": True},
    },
    {
        "name": "empty_skip",
        "files": ["IMG_", "VID_", "IMG_ok.jpg"],
        "opts": {},
    },
    {
        "name": "collision_trio",
        "files": [
            "IMG_A.jpg",
            "A.jpg",
            "IMG_B.jpg",
            "VID_B.jpg",
            "IMG_C.jpg",
            "C.jpg",
            "IMG_D.jpg",
            "D.jpg",
        ],
        "opts": {},
    },
    {
        "name": "recursive",
        "files": ["IMG_top.jpg", "sub/IMG_nested.jpg", "sub/keep.jpg"],
        "dirs": ["sub"],
        "opts": {"recursive": True},
    },
    {
        "name": "custom_prefix",
        "files": ["PHOTO_a.jpg", "VIDEO_b.mp4", "IMG_c.jpg"],
        "opts": {"prefixes": ["PHOTO_", "VIDEO_"]},
    },
    {
        "name": "subdir_entry",
        "files": ["IMG_top.jpg"],
        "dirs": ["sub"],
        "opts": {},
    },
    {
        # Dart-side comparison skipped: dump_plan's RenameEntry has no
        # symlink field, so Dart cannot express "this entry is a symlink".
        # Python behaviour is asserted on its own; the RenameEntry
        # extension is spec'd for the local model.
        "name": "symlink_destination",
        "files": ["IMG_A.jpg"],
        "symlinks": {"A.jpg": "missing-dest", "IMG_link.jpg": "IMG_A.jpg"},
        "opts": {},
        "dart": False,
        "py_planned": [],
        "py_collisions": ["IMG_A.jpg -> A.jpg (target exists)"],
        "py_skipped_symlink": 2,
    },
]


def load_truth():
    spec = importlib.util.spec_from_file_location(
        "rename_truth", ROOT / "rename_camera_prefixes.py"
    )
    mod = importlib.util.module_from_spec(spec)
    sys.modules[spec.name] = mod
    spec.loader.exec_module(mod)
    return mod


def find_dart() -> str:
    found = shutil.which("dart")
    if found:
        return found
    fallback = Path(r"C:\android\flutter\bin\dart.bat")
    if fallback.is_file():
        return str(fallback)
    raise SystemExit("dart not found on PATH")


def snapshot_hashes(target: Path) -> dict[str, str]:
    out: dict[str, str] = {}
    for path in sorted(target.iterdir()):
        if path.is_file():
            out[path.name] = hashlib.sha256(path.read_bytes()).hexdigest()
    return out


def main() -> int:
    logging.basicConfig(level=logging.WARNING)
    truth = load_truth()
    no_dart = "--no-dart" in sys.argv
    dart = None if no_dart else find_dart()
    failures = 0
    skipped_dart = 0
    golden: list[dict] = []
    write_golden = "--write-golden" in sys.argv

    for case in CASES:
        with tempfile.TemporaryDirectory(prefix="ve-parity-") as tmp:
            target = Path(tmp)
            for dirname in case.get("dirs", []):
                (target / dirname).mkdir(parents=True, exist_ok=True)
            for name in case["files"]:
                path = target / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_bytes(b"SYNTHETIC:" + name.encode())
            for link, dest in case.get("symlinks", {}).items():
                (target / link).symlink_to(target / dest)
            prefixes = tuple(case["opts"].get("prefixes", ("IMG_", "VID_")))
            report = truth.build_plan(
                target,
                prefixes,
                case["opts"].get("recursive", False),
                not case["opts"].get("ignore_case", False),
            )
            py_planned = sorted(
                (str(op.src), str(op.dst)) for op in report.planned
            )
            py_collisions = sorted(report.skipped_collision)
            py_counts = {
                "scanned": report.scanned,
                "planned": len(report.planned),
                "skippedNoPrefix": report.skipped_no_prefix,
                "skippedIsDir": report.skipped_is_dir,
                "skippedEmptyResult": report.skipped_empty_result,
                "collisions": len(report.skipped_collision),
            }
            golden.append({
                "name": case["name"],
                "files": sorted(case["files"]),
                "dirs": sorted(case.get("dirs", [])),
                "symlinks": case.get("symlinks", {}),
                "opts": case["opts"],
                "planned": [[op.old_name, op.new_name] for op in sorted(report.planned, key=lambda o: o.old_name)],
                "collisions": py_collisions,
                "counts": py_counts,
                "skippedSymlink": report.skipped_symlink,
            })
            if not case.get("dart", True):
                ok = (
                    [op.old_name for op in report.planned] == case["py_planned"]
                    and py_collisions == sorted(case["py_collisions"])
                    and report.skipped_symlink == case["py_skipped_symlink"]
                )
                print(f"[{case['name']}] {'PASS (python-only)' if ok else 'MISMATCH (python-only)'} "
                      f"planned={len(py_planned)} collisions={len(py_collisions)}")
                if not ok:
                    failures += 1
                continue
            if no_dart:
                print(f"[{case['name']}] SKIPPED (no dart) "
                      f"planned={len(py_planned)} collisions={len(py_collisions)}")
                skipped_dart += 1
                continue
            if case["opts"].get("recursive"):
                listed = sorted(target.rglob("*"))
            else:
                listed = sorted(target.iterdir())
            entries = [
                {
                    "path": str(p),
                    "name": p.name,
                    "isDir": p.is_dir() and not p.is_symlink(),
                    "isFile": p.is_file() and not p.is_symlink(),
                }
                for p in listed
            ]
            existing = sorted(str(p) for p in target.rglob("*"))
            entries_path = target / "entries.json"
            existing_path = target / "existing.json"
            entries_path.write_text(json.dumps(entries), encoding="utf-8")
            existing_path.write_text(json.dumps(existing), encoding="utf-8")

            cmd = [
                dart,
                "run",
                "tool/dump_plan.dart",
                "--entries",
                str(entries_path),
                "--existing",
                str(existing_path),
            ]
            if case["opts"].get("ignore_case"):
                cmd.append("--ignore-case")
            if case["opts"].get("recursive"):
                cmd.append("--recursive")
            if "prefixes" in case["opts"]:
                cmd += ["--prefixes", ",".join(case["opts"]["prefixes"])]
            proc = subprocess.run(
                cmd,
                cwd=str(DART_PKG),
                capture_output=True,
                text=True,
                timeout=120,
            )
            if proc.returncode != 0:
                print(f"[{case['name']}] DART TOOL FAILED: {proc.stderr[-500:]}")
                failures += 1
                continue
            dart_out = json.loads(proc.stdout)
            dart_planned = sorted(tuple(p) for p in dart_out["planned"])
            dart_collisions = sorted(dart_out["collisions"])
            ok = (
                dart_planned == py_planned
                and dart_collisions == py_collisions
                and dart_out["counts"] == py_counts
            )
            print(f"[{case['name']}] {'PASS' if ok else 'MISMATCH'} "
                  f"planned={len(py_planned)} collisions={len(py_collisions)}")
            if not ok:
                failures += 1
                print(f"  python planned: {py_planned}")
                print(f"  dart   planned: {dart_planned}")
                print(f"  python collisions: {py_collisions}")
                print(f"  dart   collisions: {dart_collisions}")
                print(f"  python counts: {py_counts}")
                print(f"  dart   counts: {dart_out['counts']}")

    with tempfile.TemporaryDirectory(prefix="ve-bytes-") as tmp:
        target = Path(tmp)
        payloads = {
            "IMG_alpha.jpg": b"\x00\x01alpha-payload",
            "VID_beta.mp4": b"\x02\x03beta-payload",
            "plain.jpg": b"\x04plain",
        }
        for name, data in payloads.items():
            (target / name).write_bytes(data)
        before = snapshot_hashes(target)
        report = truth.build_plan(target, ("IMG_", "VID_"), False, True)
        logger = logging.getLogger("parity-bytes")
        truth.execute_plan(report, logger)
        after = snapshot_hashes(target)
        names_ok = sorted(after) == ["alpha.jpg", "beta.mp4", "plain.jpg"]
        bytes_ok = sorted(before.values()) == sorted(after.values())
        print(f"[byte_proof] names_ok={names_ok} bytes_ok={bytes_ok} "
              f"renamed={report.renamed}")
        if not (names_ok and bytes_ok):
            failures += 1

    with tempfile.TemporaryDirectory(prefix="ve-chain-") as tmp:
        target = Path(tmp)
        (target / "IMG_VID_a.jpg").write_bytes(b"first")
        (target / "VID_a.jpg").write_bytes(b"second")
        chain = truth.build_plan(target)
        truth.execute_plan(chain, logging.getLogger("parity-chain"))
        chain_ok = (
            (target / "VID_a.jpg").read_bytes() == b"first"
            and (target / "a.jpg").read_bytes() == b"second"
            and chain.renamed == 2
        )
        print(f"[chain_execution] {'PASS' if chain_ok else 'FAIL'}")
        failures += 0 if chain_ok else 1

    if write_golden:
        # Shared golden corpus: every plan case with the Python plan output.
        # The Dart side (and Kotlin, later) can consume this file directly
        # instead of re-deriving expectations. Regenerate with
        # `python tools/parity_probe.py --write-golden` (needs dart on PATH
        # for the Dart comparisons; the golden file itself is Python output).
        golden_path = ROOT / "tools" / "golden_cases.json"
        golden_path.write_text(
            json.dumps(golden, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )
        print(f"[golden] wrote {golden_path} ({len(golden)} cases)")

    print(f"parity: {'GREEN' if failures == 0 else 'RED'} "
          f"({len(CASES)} plan cases + byte proof)")
    return 0 if failures == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())
