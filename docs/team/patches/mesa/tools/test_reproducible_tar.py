#!/usr/bin/env python3
from __future__ import annotations

import hashlib
import os
import tarfile
import tempfile
import unittest
from pathlib import Path

from create_reproducible_tar import write_tree


class ReproducibleTarTests(unittest.TestCase):
    def test_archive_is_independent_of_source_mtime(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "tree"
            root.mkdir()
            (root / "lib").mkdir()
            binary = root / "lib" / "libsample.so"
            text = root / "NOTICE.txt"
            binary.write_bytes(b"ELF-like test payload\x00\x01")
            text.write_text("license notice\n", encoding="utf-8")
            os.utime(binary, (100, 100))
            os.utime(text, (200, 200))

            first = Path(temp) / "first.tar.gz"
            second = Path(temp) / "second.tar.gz"
            write_tree(root, first)

            os.utime(binary, (1700000000, 1700000000))
            os.utime(text, (1800000000, 1800000000))
            write_tree(root, second)

            self.assertEqual(hashlib.sha256(first.read_bytes()).digest(),
                             hashlib.sha256(second.read_bytes()).digest())
            with tarfile.open(first, "r:gz") as archive:
                members = {item.name: item for item in archive.getmembers()}
                self.assertEqual(members["."].mtime, 0)
                self.assertEqual(members["lib/libsample.so"].mode, 0o755)
                self.assertEqual(members["NOTICE.txt"].mode, 0o644)
                for item in members.values():
                    self.assertEqual(item.uid, 0)
                    self.assertEqual(item.gid, 0)
                    self.assertEqual(item.mtime, 0)
                    self.assertEqual(item.uname, "")
                    self.assertEqual(item.gname, "")

    def test_symlinks_are_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "tree"
            root.mkdir()
            target = root / "target"
            target.write_text("data", encoding="utf-8")
            (root / "link").symlink_to(target)
            with self.assertRaisesRegex(ValueError, "symbolic links"):
                write_tree(root, Path(temp) / "out.tar.gz")


if __name__ == "__main__":
    unittest.main()
