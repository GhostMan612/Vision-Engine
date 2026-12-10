#!/usr/bin/env python3
"""
rename_camera_prefixes.py — Safely strip Android camera prefixes (IMG_, VID_) from filenames.

Purpose
-------
Moto G (and most Android devices) save camera files as:
    IMG_20260905_110523079_HDR.jpg
    VID_20260902_200800398.mp4

This script renames them to:
    20260905_110523079_HDR.jpg
    20260902_200800398.mp4

Safety guarantees (archival-grade)
----------------------------------
1. ONLY removes a leading IMG_ / VID_ prefix. Nothing else in the name is touched.
2. Case-sensitive by default (only exact uppercase IMG_ / VID_). `img_` is left alone
   unless you pass --ignore-case.
3. Never overwrites: if the stripped name already exists, that file is SKIPPED.
4. Never touches file contents, timestamps, or attributes — uses os.rename() only,
   which on the same filesystem preserves all metadata.
5. Two-phase operation: PLAN first (scan + validate), EXECUTE second.
6. Dry-run is the DEFAULT. Nothing changes unless you pass --execute.
7. Sorted, deterministic order. Directories/symlinks are never renamed.
8. Writes a CSV manifest of every rename so you can audit or UNDO later.
9. Optional --undo restores original names from a manifest.

Usage
-----
# 1. Preview only (safe, default — changes nothing):
python rename_camera_prefixes.py "C:\\photos\\camera"

# 2. Preview with verbose per-file output:
python rename_camera_prefixes.py "C:\\photos\\camera" --verbose

# 3. Actually rename (after you reviewed the dry-run):
python rename_camera_prefixes.py "C:\\photos\\camera" --execute

# 4. Rename + save audit manifest + log:
python rename_camera_prefixes.py "C:\\photos\\camera" --execute --manifest renames.csv --log-file rename.log

# 5. Undo a previous run:
python rename_camera_prefixes.py "C:\\photos\\camera" --undo renames.csv

# 6. Include subfolders:
python rename_camera_prefixes.py "C:\\photos\\camera" --execute --recursive

# 7. PowerShell one-liner alternative (no script, preview only):
# Get-ChildItem -LiteralPath "C:\\photos\\camera" | Where-Object { $_.Name -match '^(IMG_|VID_)' } | ForEach-Object { "$($_.Name)  ->  $($_.Name.Substring(4))" }

Exit codes
----------
0 = success (clean run, or clean undo).
1 = fatal error: target is not a directory, manifest not found.
2 = usage error (argparse exits 2) or collisions, skips, or errors
    (dry-run and execute alike — a partial run is not silent success).
"""

from __future__ import annotations

import argparse
import csv
import logging
import os
import re
import sys
from dataclasses import dataclass, field
from pathlib import Path
from typing import Callable, List, Optional, Tuple

DEFAULT_PREFIXES: Tuple[str, ...] = ("IMG_", "VID_")
MANIFEST_FIELDNAMES = ["original_name", "new_name", "original_path", "new_path", "status"]


# ---------------------------------------------------------------------------
# Data structures
# ---------------------------------------------------------------------------

@dataclass
class RenameOp:
    """A single planned rename: src -> dst."""
    src: Path
    dst: Path

    @property
    def old_name(self) -> str:
        return self.src.name

    @property
    def new_name(self) -> str:
        return self.dst.name


@dataclass
class RenameReport:
    """Outcome of a scan (plan) or execution."""
    scanned: int = 0
    planned: List[RenameOp] = field(default_factory=list)
    skipped_no_prefix: int = 0
    skipped_is_dir: int = 0
    skipped_empty_result: int = 0
    skipped_symlink: int = 0
    skipped_outside_jail: int = 0
    skipped_collision: List[str] = field(default_factory=list)
    renamed: int = 0
    renamed_ops: List[RenameOp] = field(default_factory=list)
    errors: List[str] = field(default_factory=list)

    @property
    def to_rename(self) -> int:
        return len(self.planned)


# ---------------------------------------------------------------------------
# Core logic (pure, testable — no I/O side effects except Path existence checks)
# ---------------------------------------------------------------------------

def strip_leading_prefix(
    filename: str,
    prefixes: Tuple[str, ...] = DEFAULT_PREFIXES,
    case_sensitive: bool = True,
) -> Optional[str]:
    """Return filename with leading prefix removed, or None if no prefix matched.

    ONLY strips at position 0. Never strips mid-string occurrences.
    Returns None (not empty string) when there is no match, so callers can
    distinguish "skip" from "would become empty". Empty prefixes never
    match (an empty prefix would match every filename and plan a self-rename).
    """
    for prefix in prefixes:
        if not prefix:
            continue
        if case_sensitive:
            if filename.startswith(prefix):
                stripped = filename[len(prefix):]
                if not stripped:
                    return ""  # signals empty-result -> caller must skip
                return stripped
        else:
            # Case-insensitive match must slice by the length of the text
            # actually matched in the filename, not by len(prefix): case
            # folding can change length ('ß'.upper() -> 'SS'), so slicing
            # by the prefix length mangles the name. re.IGNORECASE returns
            # the exact span in the original string.
            match = re.match(re.escape(prefix), filename, re.IGNORECASE)
            if match:
                stripped = filename[match.end():]
                if not stripped:
                    return ""  # signals empty-result -> caller must skip
                return stripped
    return None


def build_plan(
    target_dir: Path,
    prefixes: Tuple[str, ...] = DEFAULT_PREFIXES,
    recursive: bool = False,
    case_sensitive: bool = True,
) -> RenameReport:
    """Phase 1: scan directory and build a validated rename plan. Changes nothing."""
    report = RenameReport()

    entries: List[Path]
    if recursive:
        entries = sorted(
            (p for p in target_dir.rglob("*") if p.is_file() or p.is_dir()),
            key=lambda p: str(p),
        )
    else:
        entries = sorted(target_dir.iterdir(), key=lambda p: p.name)

    # Canonical path jail (recursive only): a symlinked directory inside
    # the target must never let an out-of-tree file into the plan. rglob
    # does not descend into symlinked directories today, but that is a
    # pathlib default, not a guarantee — enforce containment in code.
    target_root = target_dir.resolve() if recursive else None

    # Track destinations to catch intra-batch collisions
    # (e.g., IMG_X.jpg and VID_X.jpg would both -> X.jpg — impossible here
    #  since timestamps differ, but we check anyway).
    seen_destinations: set[Path] = set()
    # Pre-register full paths of entries that will NOT be renamed, so we
    # never overwrite a file that is staying put. Full paths, not bare
    # names: in --recursive mode a staying file in a subfolder (sub/A.jpg)
    # must not block a top-level rename to A.jpg.
    staying_paths: set[Path] = set()
    # First pass: classify.
    candidates: List[Tuple[Path, str]] = []
    for entry in entries:
        report.scanned += 1
        if target_root is not None and not entry.resolve().is_relative_to(target_root):
            # Entry (or a symlink component of its path) resolves outside
            # the target directory — never plan it, whatever it is.
            report.skipped_outside_jail += 1
            continue
        if entry.is_symlink():
            # Symlink (to a file, a dir, or broken) — never renamed, even
            # when it points at a regular file. The docstring promises
            # symlinks are never renamed; is_file() alone would let a
            # symlink-to-file through. Register it as staying: a dangling
            # symlink still occupies its destination name.
            report.skipped_symlink += 1
            staying_paths.add(entry)
            continue
        if entry.is_dir():
            report.skipped_is_dir += 1
            continue
        if not entry.is_file():
            # Fifo / socket etc. — never touch.
            report.skipped_no_prefix += 1
            continue
        stripped = strip_leading_prefix(entry.name, prefixes, case_sensitive)
        if stripped is None:
            staying_paths.add(entry)
            report.skipped_no_prefix += 1
        elif stripped == "":
            report.skipped_empty_result += 1
        else:
            candidates.append((entry, stripped))

    candidate_sources = {c[0] for c in candidates}
    for src, stripped_name in candidates:
        dst = src.with_name(stripped_name)
        # Collision 1: destination already exists on disk AND is not itself
        # part of this rename batch (i.e., would be overwritten). lexists,
        # not exists: Path.exists() returns False for a dangling symlink,
        # so a plain exists() check would plan a rename straight over one.
        if (dst.is_symlink() or dst.exists()) and dst not in candidate_sources:
            report.skipped_collision.append(f"{src.name} -> {stripped_name} (target exists)")
            continue
        # Collision 2: destination equals a file that is staying put.
        if dst in staying_paths:
            report.skipped_collision.append(f"{src.name} -> {stripped_name} (target exists)")
            continue
        # Collision 3: two sources map to the same destination.
        if dst in seen_destinations:
            report.skipped_collision.append(f"{src.name} -> {stripped_name} (duplicate target in batch)")
            continue
        seen_destinations.add(dst)
        report.planned.append(RenameOp(src=src, dst=dst))

    # Deterministic order: sort by source name.
    report.planned.sort(key=lambda op: op.old_name)
    return report


def _execution_order(ops: List[RenameOp]) -> Tuple[List[RenameOp], List[RenameOp]]:
    """Order renames so chains resolve instead of half-failing.

    An op whose destination is another op's source runs AFTER that op:
    VID_a.jpg -> a.jpg must execute before IMG_VID_a.jpg -> VID_a.jpg,
    or the second rename hits the "target exists" guard and is skipped.
    Stripped names are strictly shorter than sources, so no cycles can
    exist; anything left over is reported as a cycle rather than hung on.
    """
    pending = list(ops)
    ordered: List[RenameOp] = []
    while pending:
        sources = {op.src for op in pending}
        ready = sorted(
            (op for op in pending if op.dst not in sources),
            key=lambda op: op.old_name,
        )
        if not ready:
            break
        ordered.extend(ready)
        for op in ready:
            pending.remove(op)
    return ordered, pending


def execute_plan(
    report: RenameReport,
    logger: logging.Logger,
    on_op: Optional[Callable[[RenameOp, str], None]] = None,
) -> RenameReport:
    """Phase 2: execute a previously validated plan. Uses os.rename (metadata-preserving).

    on_op, when given, receives (op, outcome) after every decided op
    ("renamed" / "skipped" / "failed") so a caller can persist per-item
    completion state: a crash mid-batch then never loses undo truth.
    """
    ordered, cyclic = _execution_order(report.planned)
    for op in cyclic:
        msg = f"ERROR: rename cycle, skipped: {op.old_name} -> {op.new_name}"
        logger.error(msg)
        report.errors.append(msg)
        if on_op is not None:
            on_op(op, "skipped")
    for op in ordered:
        try:
            # Final guard at execution time (TOCTOU protection): re-check target.
            # lexists, not exists: a dangling symlink must block the rename
            # exactly as an existing file does.
            if op.dst.is_symlink() or op.dst.exists():
                msg = f"SKIP (appeared during run): {op.old_name} -> {op.new_name} (target exists)"
                logger.warning(msg)
                report.skipped_collision.append(msg)
                if on_op is not None:
                    on_op(op, "skipped")
                continue
            os.rename(op.src, op.dst)  # same-filesystem: preserves content + timestamps
            logger.info(f"RENAMED: {op.old_name} -> {op.new_name}")
            report.renamed += 1
            report.renamed_ops.append(op)
            if on_op is not None:
                on_op(op, "renamed")
        except OSError as exc:
            msg = f"ERROR: {op.old_name} -> {op.new_name}: {exc}"
            logger.error(msg)
            report.errors.append(msg)
            if on_op is not None:
                on_op(op, "failed")
    return report


def _manifest_rows(
    report: RenameReport,
    executed: bool,
    statuses: Optional[dict] = None,
) -> List[dict]:
    renamed_keys = {(op.src, op.dst) for op in report.renamed_ops}
    rows: List[dict] = []
    for op in report.planned:
        key = (op.src, op.dst)
        if statuses is not None and key in statuses:
            status = statuses[key]
        elif not executed:
            status = "planned"
        elif key in renamed_keys:
            status = "renamed"
        else:
            status = "skipped"
        rows.append({
            "original_name": op.old_name,
            "new_name": op.new_name,
            "original_path": str(op.src),
            "new_path": str(op.dst),
            "status": status,
        })
    return rows


def _dump_manifest(f, report: RenameReport, executed: bool, statuses: Optional[dict]) -> None:
    writer = csv.DictWriter(f, fieldnames=MANIFEST_FIELDNAMES)
    writer.writeheader()
    for row in _manifest_rows(report, executed, statuses):
        writer.writerow(row)


def write_manifest(
    report: RenameReport,
    manifest_path: Path,
    executed: bool = False,
    statuses: Optional[dict] = None,
) -> None:
    """Write CSV audit log of planned/executed renames (for review or --undo).

    Status is honest about what actually happened: "planned" on a dry run,
    "renamed" only for ops that really executed, "skipped" for planned ops
    that did not run. A dry-run manifest previously claimed "renamed" for
    every row, which made --undo try to restore renames that never happened.
    Exclusive create: never overwrites an existing manifest.
    """
    with manifest_path.open("x", newline="", encoding="utf-8") as f:
        _dump_manifest(f, report, executed, statuses)


def replace_manifest(
    report: RenameReport,
    manifest_path: Path,
    executed: bool = False,
    statuses: Optional[dict] = None,
) -> None:
    """Atomically replace an existing manifest (sibling temp + fsync + os.replace).

    Used to persist per-item completion state during execution and to
    finalize it afterwards. A crash mid-write leaves the previous manifest
    intact instead of a truncated file, so undo truth is never silently lost.
    """
    tmp = manifest_path.with_name(manifest_path.name + ".tmp")
    try:
        with tmp.open("w", newline="", encoding="utf-8") as f:
            _dump_manifest(f, report, executed, statuses)
            f.flush()
            os.fsync(f.fileno())
        os.replace(tmp, manifest_path)
    finally:
        if tmp.exists():
            tmp.unlink()


def undo_from_manifest(manifest_path: Path, logger: logging.Logger, dry_run: bool = True, directory: Optional[Path] = None) -> Tuple[int, List[str]]:
    """Restore original names from a manifest CSV. Returns (restored_count, errors).

    Rows restore in dependency order, not plain reverse manifest order: a
    row whose original name is still occupied by another pending row waits
    until that row vacates it. Plain reversal restores only 1 of 2 chain
    rows (the first hit reports the original as already existing).

    When directory is given, a row is restored only if both its paths
    resolve inside it — a manifest naming absolute paths outside the
    undo target can never restore files there. When directory is None
    (direct library callers), no containment check is applied.
    """
    restored = 0
    errors: List[str] = []
    with manifest_path.open("r", newline="", encoding="utf-8") as f:
        reader = csv.DictReader(f)
        rows = list(reader)
    required = set(MANIFEST_FIELDNAMES)
    present = set(reader.fieldnames or [])
    missing = sorted(required - present)
    if missing:
        errors.append(
            "ERROR: manifest is missing required column(s): "
            + ", ".join(missing)
            + " — refusing to undo from a malformed manifest"
        )
        return restored, errors
    # A row can be short even when the header is complete (DictReader fills
    # missing cells with None), and a None cell used to crash Path(None)
    # with TypeError mid-undo. Validate every cell we will use, up front,
    # and refuse rather than restore half a batch. status may be empty
    # (older manifests) but must be a string when present.
    for line_no, row in enumerate(rows, start=2):
        bad = [
            name for name in MANIFEST_FIELDNAMES
            if not isinstance(row.get(name), str)
            or (name != "status" and not row.get(name).strip())
            or "\x00" in (row.get(name) or "")
        ]
        if bad:
            errors.append(
                f"ERROR: manifest row {line_no} has invalid value(s) for: "
                + ", ".join(bad)
                + " — refusing to undo from a malformed manifest"
            )
            return restored, errors
    # Canonical path jail for undo: when a target directory is given,
    # no row may restore a file outside it. A manifest is untrusted
    # input — it may name absolute paths anywhere on disk.
    root = directory.resolve() if directory is not None else None
    # Keyed by row index, not by new_path: two rows may legitimately share
    # a new_path (duplicate manifest rows), and keying by new_path silently
    # collapses them so one restore is lost.
    pending: dict[int, dict] = {}
    for i, row in enumerate(reversed(rows)):
        if row.get("status") and row["status"] != "renamed":
            # A dry-run ("planned") or skipped row was never renamed; there
            # is nothing to restore. Skipping here is what stops a dry-run
            # manifest from undoing renames that never happened.
            errors.append(f"SKIP (not a completed rename): {row['new_name']} (status={row['status']})")
            continue
        pending[i] = row
    vacated: set[str] = set()
    while pending:
        pending_new = {row["new_path"] for row in pending.values()}
        ready = [(i, row) for i, row in pending.items()
                 if row["original_path"] not in pending_new]
        if not ready:
            errors.append("SKIP: cyclic undo dependencies; manual recovery required")
            break
        for i, row in ready:
            try:
                new_path = Path(row["new_path"])
                orig_path = Path(row["original_path"])
                if root is not None and (
                    not new_path.resolve().is_relative_to(root)
                    or not orig_path.resolve().is_relative_to(root)
                ):
                    errors.append(f"SKIP (outside undo directory): {row['new_name']}")
                    continue
                # Manifest stores absolute paths; fall back to names if paths moved.
                src = new_path if new_path.exists() else Path(orig_path.parent) / row["new_name"]
                # The fallback is built from untrusted CSV text, so it must
                # pass the same jail as the manifest paths themselves: a
                # new_name like "../outside/victim" must never move a file
                # from outside the undo directory into it.
                if root is not None and not src.resolve().is_relative_to(root):
                    errors.append(f"SKIP (outside undo directory): {row['new_name']}")
                    continue
                if not src.exists():
                    errors.append(f"SKIP (not found): {row['new_name']}")
                    continue
                if os.path.lexists(orig_path) and str(orig_path) not in vacated:
                    errors.append(f"SKIP (original already exists): {row['original_name']}")
                    continue
                if dry_run:
                    logger.info(f"WOULD RESTORE: {src.name} -> {orig_path.name}")
                    vacated.add(str(src))
                    restored += 1
                else:
                    os.rename(src, orig_path)
                    logger.info(f"RESTORED: {src.name} -> {orig_path.name}")
                    vacated.add(str(src))
                    restored += 1
            except OSError as exc:
                errors.append(f"ERROR restoring {row.get('new_name', '?')}: {exc}")
            finally:
                pending.pop(i, None)
    return restored, errors


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------

def parse_args(argv: Optional[List[str]] = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Safely strip IMG_/VID_ prefixes from Android camera files. Dry-run by default.",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="Example: python rename_camera_prefixes.py \"C:\\photos\\camera\" --execute",
    )
    parser.add_argument("directory", help="Folder containing the photos/videos.")
    parser.add_argument(
        "--prefixes", nargs="+", default=list(DEFAULT_PREFIXES),
        help=f"Prefixes to strip (default: {' '.join(DEFAULT_PREFIXES)}). Only leading matches are removed.",
    )
    parser.add_argument("--execute", action="store_true",
                        help="Actually rename. Without this flag, only a dry-run preview is shown.")
    parser.add_argument("--recursive", action="store_true",
                        help="Also process subfolders (default: top folder only).")
    parser.add_argument("--ignore-case", action="store_true",
                        help="Match prefixes case-insensitively (default: case-sensitive, exact IMG_/VID_ only).")
    parser.add_argument("--manifest", default=None,
                        help="Write CSV audit manifest of renames to this path (enables --undo later).")
    parser.add_argument("--undo", metavar="MANIFEST_CSV", default=None,
                        help="Restore original names from a manifest CSV instead of renaming.")
    parser.add_argument("--verbose", action="store_true", help="List every file decision.")
    parser.add_argument("--log-file", default=None, help="Also write log output to this file.")
    args = parser.parse_args(argv)
    if any(p == "" for p in args.prefixes):
        parser.error("--prefixes must not contain an empty string (it matches every filename)")
    return args


def setup_logging(verbose: bool, log_file: Optional[str]) -> logging.Logger:
    logger = logging.getLogger("rename_prefixes")
    logger.setLevel(logging.DEBUG if verbose else logging.INFO)
    logger.handlers.clear()
    handler = logging.StreamHandler(sys.stdout)
    handler.setFormatter(logging.Formatter("%(message)s"))
    logger.addHandler(handler)
    if log_file:
        fh = logging.FileHandler(log_file, encoding="utf-8")
        fh.setFormatter(logging.Formatter("%(asctime)s | %(levelname)s | %(message)s"))
        logger.addHandler(fh)
    return logger


def main(argv: Optional[List[str]] = None) -> int:
    args = parse_args(argv)
    target = Path(args.directory)
    if args.log_file and target.is_dir():
        try:
            Path(args.log_file).resolve().relative_to(target.resolve())
            inside = True
        except ValueError:
            inside = False
        if inside:
            print(
                "ERROR: --log-file must not be inside the scanned directory "
                "(the log would be planned as media and block renames)",
                file=sys.stderr,
            )
            return 2
    logger = setup_logging(args.verbose, args.log_file)

    if not target.is_dir():
        logger.error(f"ERROR: not a directory: {target}")
        return 1

    prefixes = tuple(args.prefixes)
    case_sensitive = not args.ignore_case

    # ---- Undo mode ----
    if args.undo:
        if args.manifest is not None:
            # --manifest is the output path for rename mode; undo reads the
            # manifest given to --undo and writes none. Say so loudly
            # instead of silently ignoring it.
            logger.warning("--manifest is ignored in --undo mode (undo reads the manifest given to --undo; it writes none)")
        manifest = Path(args.undo)
        if not manifest.is_file():
            logger.error(f"ERROR: manifest not found: {manifest}")
            return 1
        dry = not args.execute
        logger.info(f"UNDO mode ({'DRY-RUN' if dry else 'EXECUTING'}) from: {manifest}")
        restored, errors = undo_from_manifest(manifest, logger, dry_run=dry, directory=target)
        logger.info(f"Undo summary: would-restore={restored}" if dry else f"Undo summary: restored={restored}")
        for e in errors:
            logger.warning(e)
        return 0 if not errors else 2

    # ---- Phase 1: plan ----
    logger.info(f"Scanning: {target.resolve()}")
    logger.info(f"Prefixes: {' '.join(prefixes)} "
                f"({'case-sensitive' if case_sensitive else 'case-insensitive'}, leading-only)"
                f"{' + subfolders' if args.recursive else ''}")
    report = build_plan(target, prefixes, args.recursive, case_sensitive)

    logger.info(f"Scanned={report.scanned} | to_rename={report.to_rename} | "
                f"already_clean={report.skipped_no_prefix} | dirs_skipped={report.skipped_is_dir}")
    if report.skipped_empty_result:
        logger.warning(f"Skipped {report.skipped_empty_result} file(s) that would become empty names.")
    if report.skipped_symlink:
        logger.warning(f"Skipped {report.skipped_symlink} symlink(s) — symlinks are never renamed.")
    if report.skipped_outside_jail:
        logger.warning(f"Skipped {report.skipped_outside_jail} entr(ies) resolving outside the target directory.")
    for c in report.skipped_collision:
        logger.warning(f"COLLISION-SKIP: {c}")

    if args.verbose or not args.execute:
        # Show full plan (capped display, full count in summary).
        preview_n = len(report.planned) if args.verbose else min(10, len(report.planned))
        for op in report.planned[:preview_n]:
            logger.info(f"  {'WOULD RENAME' if not args.execute else 'PLAN'}: {op.old_name} -> {op.new_name}")
        if not args.verbose and len(report.planned) > preview_n:
            logger.info(f"  ... and {len(report.planned) - preview_n} more (use --verbose to list all)")

    manifest_path = Path(args.manifest) if args.manifest else None
    if manifest_path is not None:
        planned_paths = {os.path.normcase(os.path.abspath(path))
                         for op in report.planned for path in (op.src, op.dst)}
        if os.path.normcase(os.path.abspath(manifest_path)) in planned_paths:
            logger.error("ERROR: manifest path aliases a planned media source/destination")
            return 2
        if os.path.lexists(manifest_path):
            logger.error(f"ERROR: manifest already exists, refusing to overwrite: {manifest_path}")
            return 2

    # The manifest is written AFTER the dry-run/execute decision, so its
    # status column can tell the truth: "planned" on a dry run, "renamed"
    # / "skipped" per op after execution.
    if not args.execute:
        if manifest_path is not None:
            try:
                write_manifest(report, manifest_path, executed=False)
            except OSError as exc:
                logger.error(f"ERROR: cannot create a new manifest without overwrite: {exc}")
                return 2
            logger.info(f"Manifest written: {args.manifest}")
        logger.info("DRY-RUN only — nothing was changed. Re-run with --execute to rename.")
        blocked = bool(report.skipped_collision or report.skipped_empty_result or report.skipped_symlink or report.skipped_outside_jail)
        return 2 if blocked else 0

    if not report.planned:
        if manifest_path is not None:
            try:
                write_manifest(report, manifest_path, executed=False)
            except OSError as exc:
                logger.error(f"ERROR: cannot create a new manifest without overwrite: {exc}")
                return 2
            logger.info(f"Manifest written: {args.manifest}")
        blocked = bool(report.skipped_collision or report.skipped_empty_result or report.skipped_symlink or report.skipped_outside_jail)
        if blocked:
            logger.info("Nothing to rename — every candidate was skipped.")
            return 2
        logger.info("Nothing to rename — all files already clean.")
        return 0

    # Persist the plan BEFORE executing, then checkpoint after every
    # decided op: a kill/crash mid-batch leaves a manifest that still
    # tells the truth (completed ops "renamed", undecided "planned"),
    # so undo can recover exactly what actually happened.
    manifest_statuses: dict = {}

    def _record(op: RenameOp, outcome: str) -> None:
        manifest_statuses[(op.src, op.dst)] = (
            "skipped" if outcome == "failed" else outcome
        )
        if manifest_path is not None:
            try:
                replace_manifest(report, manifest_path, statuses=manifest_statuses)
            except OSError as exc:
                logger.error(f"ERROR: manifest checkpoint failed: {exc}")

    if manifest_path is not None:
        try:
            write_manifest(report, manifest_path, executed=False)
        except OSError as exc:
            logger.error(f"ERROR: cannot create a new manifest without overwrite: {exc}")
            return 2
        logger.info(f"Manifest (planned) written: {args.manifest}")

    logger.info(f"Executing {len(report.planned)} renames (metadata-preserving os.rename)...")
    report = execute_plan(report, logger, on_op=_record)
    if manifest_path is not None:
        try:
            replace_manifest(report, manifest_path, executed=True)
        except OSError as exc:
            logger.error(f"ERROR: manifest refresh failed (review recovery manually): {exc}")
            report.errors.append(f"manifest refresh failed: {exc}")
        else:
            logger.info(f"Manifest written: {args.manifest}")
    logger.info(f"DONE: renamed={report.renamed}/{report.to_rename} "
                f"errors={len(report.errors)} collision_skips={len(report.skipped_collision)}")
    for e in report.errors:
        logger.error(e)
    complete = (
        not report.errors
        and not report.skipped_collision
        and not report.skipped_empty_result
        and not report.skipped_symlink
        and not report.skipped_outside_jail
        and report.renamed == report.to_rename
    )
    return 0 if complete else 2


if __name__ == "__main__":
    raise SystemExit(main())
