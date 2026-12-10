#!/usr/bin/env python3
# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
"""Synthetic-only regression tests: never use personal media or external dirs."""
from __future__ import annotations

import csv
import logging
import os
from pathlib import Path
import sys

import pytest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import rename_camera_prefixes as renamer

LOGGER = logging.getLogger("vision-test")


def seed(folder: Path, names: dict[str, bytes]) -> None:
    for name, blob in names.items():
        (folder / name).write_bytes(blob)


def read_rows(path: Path) -> list[dict[str, str]]:
    with path.open(newline="", encoding="utf-8") as handle:
        return list(csv.DictReader(handle))


def test_dryrun_manifest_is_planned_and_undo_ignores_it(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_001.jpg": b"image"})
    report = renamer.build_plan(tmp_path)
    manifest = tmp_path / "preview.csv"
    renamer.write_manifest(report, manifest)
    assert read_rows(manifest)[0]["status"] == "planned"
    count, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=False)
    assert count == 0 and errors
    assert (tmp_path / "IMG_001.jpg").read_bytes() == b"image"
    assert not (tmp_path / "001.jpg").exists()


def test_manifest_tracks_actual_execution_and_undo(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_ok.jpg": b"A", "VID_b.jpg": b"B"})
    report = renamer.build_plan(tmp_path)
    renamer.execute_plan(report, LOGGER)
    manifest = tmp_path / "actual.csv"
    renamer.write_manifest(report, manifest, executed=True)
    assert {r["status"] for r in read_rows(manifest)} == {"renamed"}
    count, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=False)
    assert (count, errors) == (2, [])
    assert (tmp_path / "IMG_ok.jpg").read_bytes() == b"A"
    assert (tmp_path / "VID_b.jpg").read_bytes() == b"B"


def test_chain_execution_vacates_destination_first_and_preserves_bytes(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_VID_a.jpg": b"first", "VID_a.jpg": b"second"})
    report = renamer.build_plan(tmp_path)
    assert len(report.planned) == 2
    renamer.execute_plan(report, LOGGER)
    assert report.renamed == 2
    assert (tmp_path / "VID_a.jpg").read_bytes() == b"first"
    assert (tmp_path / "a.jpg").read_bytes() == b"second"
    manifest = tmp_path / "chain.csv"
    renamer.write_manifest(report, manifest, executed=True)
    restored, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=False)
    # Reverse manifest/source-name order is NOT inherently dependency-safe;
    # this assertion pins that requirement rather than silently accepting
    # accidental success in one ordering.
    assert restored == 2, errors
    assert (tmp_path / "IMG_VID_a.jpg").read_bytes() == b"first"
    assert (tmp_path / "VID_a.jpg").read_bytes() == b"second"


def test_destination_appears_after_plan_does_not_overwrite(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"source"})
    report = renamer.build_plan(tmp_path)
    (tmp_path / "a.jpg").write_bytes(b"outside")
    renamer.execute_plan(report, LOGGER)
    assert report.renamed == 0
    assert report.skipped_collision
    manifest = tmp_path / "appeared.csv"
    renamer.write_manifest(report, manifest, executed=True)
    assert read_rows(manifest)[0]["status"] == "skipped"
    assert (tmp_path / "a.jpg").read_bytes() == b"outside"
    assert (tmp_path / "IMG_a.jpg").read_bytes() == b"source"


def test_execute_status_tracks_partial_result(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"A", "IMG_b.jpg": b"B"})
    report = renamer.build_plan(tmp_path)
    (tmp_path / "a.jpg").write_bytes(b"EXTERNAL")
    renamer.execute_plan(report, LOGGER)
    manifest = tmp_path / "mixed.csv"
    renamer.write_manifest(report, manifest, executed=True)
    rows = {row["original_name"]: row["status"] for row in read_rows(manifest)}
    assert rows == {"IMG_a.jpg": "skipped", "IMG_b.jpg": "renamed"}
    assert (tmp_path / "a.jpg").read_bytes() == b"EXTERNAL"
    count, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=False)
    assert count == 1
    assert errors == ["SKIP (not a completed rename): a.jpg (status=skipped)"]
    assert (tmp_path / "IMG_b.jpg").read_bytes() == b"B"


def test_undo_does_not_overwrite_preexisting_source(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"source"})
    report = renamer.build_plan(tmp_path)
    renamer.execute_plan(report, LOGGER)
    manifest = tmp_path / "undo.csv"
    renamer.write_manifest(report, manifest, executed=True)
    (tmp_path / "IMG_a.jpg").write_bytes(b"unrelated")
    count, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=False)
    assert count == 0 and errors
    assert (tmp_path / "IMG_a.jpg").read_bytes() == b"unrelated"
    assert (tmp_path / "a.jpg").read_bytes() == b"source"


def test_exclusive_manifest_does_not_overwrite(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"source", "existing.csv": b"keep"})
    report = renamer.build_plan(tmp_path)
    with pytest.raises(FileExistsError):
        renamer.write_manifest(report, tmp_path / "existing.csv")
    assert (tmp_path / "existing.csv").read_bytes() == b"keep"


def test_cli_refuses_source_as_manifest(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"source"})
    result = renamer.main([str(tmp_path), "--execute", "--manifest", str(tmp_path / "IMG_a.jpg")])
    assert result == 2
    assert (tmp_path / "IMG_a.jpg").read_bytes() == b"source"


def test_cli_partial_execution_exits_nonzero(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"source"})
    def planned_collision(report, logger, on_op=None):
        (tmp_path / "a.jpg").write_bytes(b"outside")
        return original_execute(report, logger, on_op=on_op)
    original_execute = renamer.execute_plan
    monkeypatch.setattr(renamer, "execute_plan", planned_collision)
    result = renamer.main([str(tmp_path), "--execute"])
    assert result == 2
    assert (tmp_path / "a.jpg").read_bytes() == b"outside"


@pytest.mark.skipif(os.name == "nt" or not hasattr(os, "symlink"), reason="POSIX symlink test")
def test_symlinks_are_not_sources_or_destinations(tmp_path: Path) -> None:
    seed(tmp_path, {"real.jpg": b"real", "IMG_b.jpg": b"B"})
    (tmp_path / "IMG_link.jpg").symlink_to(tmp_path / "real.jpg")
    (tmp_path / "IMG_dangling.jpg").symlink_to(tmp_path / "missing")
    (tmp_path / "b.jpg").symlink_to(tmp_path / "missing-dest")
    report = renamer.build_plan(tmp_path)
    assert report.skipped_symlink == 3
    assert report.skipped_no_prefix == 1
    # b.jpg is a dangling symlink occupying its destination name: the
    # rename onto it must be collision-skipped, not planned. A previous
    # version of this test asserted the opposite (planned == ["IMG_b.jpg"]).
    assert [op.old_name for op in report.planned] == []
    assert report.skipped_collision == ["IMG_b.jpg -> b.jpg (target exists)"]
    renamer.execute_plan(report, LOGGER)
    assert (tmp_path / "IMG_b.jpg").read_bytes() == b"B"
    assert (tmp_path / "b.jpg").is_symlink()
    assert (tmp_path / "IMG_link.jpg").is_symlink()
    assert (tmp_path / "IMG_dangling.jpg").is_symlink()


def test_recursive_staying_file_in_subfolder_does_not_block_top_level_rename(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_A.jpg": b"top"})
    (tmp_path / "sub").mkdir()
    seed(tmp_path / "sub", {"A.jpg": b"staying"})
    report = renamer.build_plan(tmp_path, recursive=True)
    assert [op.old_name for op in report.planned] == ["IMG_A.jpg"]
    assert report.skipped_collision == []
    renamer.execute_plan(report, LOGGER)
    assert (tmp_path / "A.jpg").read_bytes() == b"top"
    assert (tmp_path / "sub" / "A.jpg").read_bytes() == b"staying"


def test_recursive_dangling_symlink_destination_is_collision(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_A.jpg": b"top"})
    (tmp_path / "A.jpg").symlink_to(tmp_path / "missing-dest")
    (tmp_path / "sub").mkdir()
    seed(tmp_path / "sub", {"IMG_B.jpg": b"sub"})
    (tmp_path / "sub" / "B.jpg").symlink_to(tmp_path / "missing-dest")
    report = renamer.build_plan(tmp_path, recursive=True)
    assert [op.old_name for op in report.planned] == []
    assert sorted(report.skipped_collision) == [
        "IMG_A.jpg -> A.jpg (target exists)",
        "IMG_B.jpg -> B.jpg (target exists)",
    ]
    renamer.execute_plan(report, LOGGER)
    assert (tmp_path / "IMG_A.jpg").read_bytes() == b"top"
    assert (tmp_path / "sub" / "IMG_B.jpg").read_bytes() == b"sub"
    assert (tmp_path / "A.jpg").is_symlink()
    assert (tmp_path / "sub" / "B.jpg").is_symlink()


@pytest.mark.skipif(os.name == "nt" or not hasattr(os, "symlink"), reason="POSIX symlink test")
def test_recursive_symlinked_directory_is_never_descended(tmp_path: Path) -> None:
    outside = tmp_path / "outside"
    outside.mkdir()
    seed(outside, {"IMG_escape.jpg": b"outside"})
    target = tmp_path / "target"
    target.mkdir()
    seed(target, {"IMG_top.jpg": b"top"})
    (target / "linkdir").symlink_to(outside)
    report = renamer.build_plan(target, recursive=True)
    assert [op.old_name for op in report.planned] == ["IMG_top.jpg"]
    assert report.skipped_outside_jail == 1
    assert all("outside" not in str(op.src) for op in report.planned)
    renamer.execute_plan(report, LOGGER)
    assert (target / "top.jpg").read_bytes() == b"top"
    assert (outside / "IMG_escape.jpg").read_bytes() == b"outside"
    assert not (outside / "escape.jpg").exists()


def test_undo_from_manifest_refuses_rows_outside_the_target_directory(tmp_path: Path) -> None:
    outside = tmp_path / "outside"
    outside.mkdir()
    seed(outside, {"b.jpg": b"outside"})
    target = tmp_path / "target"
    target.mkdir()
    seed(target, {"a.jpg": b"inside"})
    manifest = tmp_path / "escape.csv"
    with manifest.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=renamer.MANIFEST_FIELDNAMES)
        writer.writeheader()
        writer.writerow({
            "original_name": "IMG_a.jpg",
            "new_name": "a.jpg",
            "original_path": str(target / "IMG_a.jpg"),
            "new_path": str(target / "a.jpg"),
            "status": "renamed",
        })
        writer.writerow({
            "original_name": "IMG_b.jpg",
            "new_name": "b.jpg",
            "original_path": str(outside / "IMG_b.jpg"),
            "new_path": str(outside / "b.jpg"),
            "status": "renamed",
        })
    restored, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=False, directory=target)
    assert restored == 1
    assert any("outside undo directory" in e for e in errors)
    assert (target / "IMG_a.jpg").read_bytes() == b"inside"
    assert not (target / "a.jpg").exists()
    assert (outside / "b.jpg").read_bytes() == b"outside"
    assert not (outside / "IMG_b.jpg").exists()


def test_chain_undo_dryrun_reports_both_restorations(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_VID_a.jpg": b"first", "VID_a.jpg": b"second"})
    report = renamer.build_plan(tmp_path)
    renamer.execute_plan(report, LOGGER)
    manifest = tmp_path / "chain_preview.csv"
    renamer.write_manifest(report, manifest, executed=True)
    restored, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=True)
    assert (restored, errors) == (2, [])
    assert (tmp_path / "VID_a.jpg").read_bytes() == b"first"
    assert (tmp_path / "a.jpg").read_bytes() == b"second"


def test_cli_no_runnable_plan_reports_collision(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"first", "a.jpg": b"second"})
    result = renamer.main([str(tmp_path), "--execute"])
    assert result == 2
    assert (tmp_path / "IMG_a.jpg").read_bytes() == b"first"
    assert (tmp_path / "a.jpg").read_bytes() == b"second"


def test_cli_ignore_case_flag(tmp_path: Path) -> None:
    seed(tmp_path, {"img_a.jpg": b"a", "VID_b.mp4": b"b", "IMG_c.jpg": b"c"})
    assert renamer.main([str(tmp_path), "--ignore-case", "--execute"]) == 0
    assert (tmp_path / "a.jpg").read_bytes() == b"a"
    assert (tmp_path / "b.mp4").read_bytes() == b"b"
    assert (tmp_path / "c.jpg").read_bytes() == b"c"
    # Case-sensitive default leaves the lowercase file alone.
    seed(tmp_path, {"img_d.jpg": b"d"})
    assert renamer.main([str(tmp_path), "--execute"]) == 0
    assert (tmp_path / "img_d.jpg").read_bytes() == b"d"


def test_cli_prefixes_flag(tmp_path: Path) -> None:
    seed(tmp_path, {"PHOTO_a.jpg": b"a", "IMG_b.jpg": b"b"})
    assert renamer.main([str(tmp_path), "--prefixes", "PHOTO_", "--execute"]) == 0
    assert (tmp_path / "a.jpg").read_bytes() == b"a"
    assert (tmp_path / "IMG_b.jpg").read_bytes() == b"b"


def test_cli_log_file_flag(tmp_path: Path) -> None:
    target = tmp_path / "dcim"
    target.mkdir()
    seed(target, {"IMG_a.jpg": b"a"})
    log = tmp_path / "run.log"
    assert renamer.main([str(target), "--execute", "--log-file", str(log)]) == 0
    text = log.read_text(encoding="utf-8")
    assert "Scanning:" in text
    assert "RENAMED: IMG_a.jpg -> a.jpg" in text


def test_cli_verbose_lists_every_planned_file(tmp_path: Path, capsys: pytest.CaptureFixture) -> None:
    seed(tmp_path, {f"IMG_{i:02d}.jpg": b"x" for i in range(12)})
    assert renamer.main([str(tmp_path), "--verbose"]) == 0
    out = capsys.readouterr().out
    assert out.count("WOULD RENAME") == 12
    assert "and " not in out or "more (use --verbose" not in out


def test_empty_prefix_is_usage_error_and_never_matches(tmp_path: Path) -> None:
    assert renamer.strip_leading_prefix("IMG_a.jpg", ("",)) is None
    assert renamer.strip_leading_prefix("IMG_a.jpg", ("", "IMG_")) == "a.jpg"
    seed(tmp_path, {"IMG_a.jpg": b"a"})
    with pytest.raises(SystemExit) as exc:
        renamer.main([str(tmp_path), "--prefixes", ""])
    assert exc.value.code == 2
    assert (tmp_path / "IMG_a.jpg").read_bytes() == b"a"


def test_case_insensitive_fold_never_mangles_length_changing_folds() -> None:
    # 'ß'.upper() is 'SS', so the old upper()+slice-by-prefix-length
    # approach matched prefix "SS" against "ßx.jpg" and sliced it to ".jpg".
    # The regex match returns no match here instead of a mangled name.
    assert renamer.strip_leading_prefix("ßx.jpg", ("SS",), case_sensitive=False) is None
    assert renamer.strip_leading_prefix("img_a.jpg", ("IMG_",), case_sensitive=False) == "a.jpg"
    assert renamer.strip_leading_prefix("IMG_a.jpg", ("img_",), case_sensitive=False) == "a.jpg"


def test_undo_malformed_manifest_returns_clean_error(tmp_path: Path) -> None:
    bad = tmp_path / "bad.csv"
    bad.write_text("original_name,new_name,status\nIMG_a.jpg,a.jpg,renamed\n", encoding="utf-8")
    restored, errors = renamer.undo_from_manifest(bad, LOGGER, dry_run=True)
    assert restored == 0
    assert len(errors) == 1
    assert "missing required column" in errors[0]
    assert "new_path" in errors[0]


def test_undo_duplicate_new_path_rows_are_not_silently_collapsed(tmp_path: Path) -> None:
    # Two rows share new_path X but point at different originals. The old
    # pending dict keyed by new_path kept one row and silently dropped the
    # other restore; both rows must now be accounted for.
    (tmp_path / "X.jpg").write_bytes(b"data")
    manifest = tmp_path / "dup.csv"
    with manifest.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=renamer.MANIFEST_FIELDNAMES)
        writer.writeheader()
        writer.writerow({"original_name": "IMG_A.jpg", "new_name": "X.jpg",
                         "original_path": str(tmp_path / "IMG_A.jpg"),
                         "new_path": str(tmp_path / "X.jpg"), "status": "renamed"})
        writer.writerow({"original_name": "IMG_B.jpg", "new_name": "X.jpg",
                         "original_path": str(tmp_path / "IMG_B.jpg"),
                         "new_path": str(tmp_path / "X.jpg"), "status": "renamed"})
    restored, errors = renamer.undo_from_manifest(manifest, LOGGER, dry_run=False)
    assert restored == 1
    assert len(errors) == 1
    assert "SKIP (not found)" in errors[0]


def test_undo_with_manifest_flag_warns_it_is_ignored(tmp_path: Path, capsys: pytest.CaptureFixture) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"a"})
    manifest = tmp_path / "run.csv"
    assert renamer.main([str(tmp_path), "--execute", "--manifest", str(manifest)]) == 0
    assert (tmp_path / "a.jpg").read_bytes() == b"a"
    result = renamer.main([str(tmp_path), "--undo", str(manifest), "--execute",
                           "--manifest", str(tmp_path / "other.csv")])
    assert result == 0
    assert (tmp_path / "IMG_a.jpg").read_bytes() == b"a"
    assert "--manifest is ignored in --undo mode" in capsys.readouterr().out


def test_cli_recursive_renames_nested_files(tmp_path: Path) -> None:
    sub = tmp_path / "sub"
    sub.mkdir()
    seed(tmp_path, {"IMG_a.jpg": b"a"})
    seed(sub, {"IMG_b.jpg": b"b"})
    assert renamer.main([str(tmp_path), "--execute", "--recursive"]) == 0
    assert (tmp_path / "a.jpg").read_bytes() == b"a"
    assert (sub / "b.jpg").read_bytes() == b"b"


def test_manifest_csv_is_exact_bytes(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"a"})
    manifest = tmp_path / "run.csv"
    assert renamer.main(
        [str(tmp_path), "--execute", "--manifest", str(manifest)],
    ) == 0
    expected = (
        "original_name,new_name,original_path,new_path,status\r\n"
        f"IMG_a.jpg,a.jpg,{tmp_path / 'IMG_a.jpg'},"
        f"{tmp_path / 'a.jpg'},renamed\r\n"
    )
    assert manifest.read_bytes() == expected.encode("utf-8")


def test_log_file_inside_target_directory_is_refused(tmp_path: Path) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"a"})
    result = renamer.main(
        [str(tmp_path), "--log-file", str(tmp_path / "run.log")],
    )
    assert result == 2
    assert not (tmp_path / "run.log").exists()


def test_undo_fallback_name_cannot_escape_target_directory(tmp_path: Path) -> None:
    outside = tmp_path / "outside"
    outside.mkdir()
    seed(outside, {"victim.txt": b"outside"})
    target = tmp_path / "target"
    target.mkdir()
    manifest = tmp_path / "escape_name.csv"
    with manifest.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=renamer.MANIFEST_FIELDNAMES)
        writer.writeheader()
        writer.writerow({
            "original_name": "IMG_victim.txt",
            "new_name": "../outside/victim.txt",
            "original_path": str(target / "IMG_victim.txt"),
            "new_path": str(target / "missing.txt"),
            "status": "renamed",
        })
    restored, errors = renamer.undo_from_manifest(
        manifest, LOGGER, dry_run=False, directory=target,
    )
    assert restored == 0
    assert any("outside undo directory" in e for e in errors)
    assert (outside / "victim.txt").read_bytes() == b"outside"
    assert not (target / "IMG_victim.txt").exists()


def test_undo_refuses_short_manifest_row_without_crashing(tmp_path: Path) -> None:
    target = tmp_path / "target"
    target.mkdir()
    manifest = tmp_path / "short.csv"
    manifest.write_text(
        "original_name,new_name,original_path,new_path,status\n"
        f"IMG_a.jpg,a.jpg,{target / 'IMG_a.jpg'}\n",
        encoding="utf-8",
    )
    restored, errors = renamer.undo_from_manifest(
        manifest, LOGGER, dry_run=False, directory=target,
    )
    assert restored == 0
    assert any("malformed manifest" in e for e in errors)


def test_execute_persists_manifest_before_and_during_renames(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch,
) -> None:
    seed(tmp_path, {"IMG_a.jpg": b"a", "IMG_b.jpg": b"b"})
    manifest = tmp_path / "crash.csv"

    def crashing(report, logger, on_op=None):
        first = report.planned[0]
        os.rename(first.src, first.dst)
        report.renamed_ops.append(first)
        if on_op is not None:
            on_op(first, "renamed")
        raise RuntimeError("simulated crash")

    monkeypatch.setattr(renamer, "execute_plan", crashing)
    with pytest.raises(RuntimeError):
        renamer.main([str(tmp_path), "--execute", "--manifest", str(manifest)])

    rows = read_rows(manifest)
    assert [row["status"] for row in rows] == ["renamed", "planned"]

    restored, errors = renamer.undo_from_manifest(
        manifest, LOGGER, dry_run=False, directory=tmp_path,
    )
    assert restored == 1
    assert any("not a completed rename" in e for e in errors)
    assert (tmp_path / "IMG_a.jpg").exists()
    assert not (tmp_path / "a.jpg").exists()
