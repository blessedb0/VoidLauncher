#!/usr/bin/env python3
"""Create a normalized, reproducible gzip-compressed tar archive of a tree."""
from __future__ import annotations

import argparse
import gzip
import tarfile
from pathlib import Path


def write_tree(root: Path, output: Path) -> None:
    if root.is_symlink():
        raise ValueError(f"archive root must not be a symbolic link: {root}")
    root = root.resolve()
    if not root.is_dir():
        raise ValueError(f"archive root must be a regular directory: {root}")
    output = output.resolve()
    if output == root or root in output.parents:
        raise ValueError("archive output must be outside the source tree")
    output.parent.mkdir(parents=True, exist_ok=True)

    paths = [root, *sorted(root.rglob("*"), key=lambda p: p.relative_to(root).as_posix())]
    with output.open("wb") as raw:
        with gzip.GzipFile(fileobj=raw, mode="wb", filename="", mtime=0, compresslevel=9) as gz:
            with tarfile.open(fileobj=gz, mode="w|", format=tarfile.PAX_FORMAT) as archive:
                for path in paths:
                    if path.is_symlink():
                        raise ValueError(f"symbolic links are not allowed in reproducible archives: {path}")
                    relative = "." if path == root else path.relative_to(root).as_posix()
                    info = tarfile.TarInfo(relative)
                    info.uid = 0
                    info.gid = 0
                    info.uname = ""
                    info.gname = ""
                    info.mtime = 0
                    info.pax_headers = {}
                    if path.is_dir():
                        info.type = tarfile.DIRTYPE
                        info.mode = 0o755
                        info.size = 0
                        archive.addfile(info)
                    elif path.is_file():
                        info.type = tarfile.REGTYPE
                        info.mode = 0o755 if path.suffix == ".so" else 0o644
                        info.size = path.stat().st_size
                        with path.open("rb") as stream:
                            archive.addfile(info, stream)
                    else:
                        raise ValueError(f"unsupported filesystem entry: {path}")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    try:
        write_tree(args.root, args.output)
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
    print(f"Created reproducible archive: {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
