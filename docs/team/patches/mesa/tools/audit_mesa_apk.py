#!/usr/bin/env python3
"""Audit that the VOID Mesa candidate AAR is correctly embedded in a launcher APK.

This is a packaging/ELF audit only. It does not initialize EGL, Vulkan, Zink,
Turnip, or Minecraft and must never be reported as a device runtime test.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile

EXPECTED_SOURCE = "959338a325b2ef29977b68cd67fd34df39a97093"
EXPECTED = {
    "arm64-v8a": {
        "machine": "AArch64",
        "libraries": ("libEGL_mesa.so", "libGLESv1_CM.so", "libGLESv2.so", "libgallium_dri.so", "libvulkan_freedreno.so"),
    },
    "armeabi-v7a": {
        "machine": "ARM",
        "libraries": ("libEGL_mesa.so", "libGLESv1_CM.so", "libGLESv2.so", "libgallium_dri.so"),
    },
    "x86": {
        "machine": "Intel 80386",
        "libraries": ("libEGL_mesa.so", "libGLESv1_CM.so", "libGLESv2.so", "libgallium_dri.so"),
    },
    "x86_64": {
        "machine": "Advanced Micro Devices X86-64",
        "libraries": ("libEGL_mesa.so", "libGLESv1_CM.so", "libGLESv2.so", "libgallium_dri.so"),
    },
}
PLATFORM_NEEDED = {
    "libc.so", "libm.so", "libdl.so", "liblog.so", "libz.so",
    "libhardware.so", "libnativewindow.so", "libsync.so",
}

def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()

def readelf(data: bytes, name: str) -> dict[str, str | list[str]]:
    with tempfile.NamedTemporaryFile(prefix="void-mesa-", suffix=".so") as tmp:
        tmp.write(data)
        tmp.flush()
        header = subprocess.run(
            ["readelf", "-h", tmp.name], check=True, capture_output=True, text=True
        ).stdout
        dynamic = subprocess.run(
            ["readelf", "-d", tmp.name], check=True, capture_output=True, text=True
        ).stdout
        program = subprocess.run(
            ["readelf", "-lW", tmp.name], check=True, capture_output=True, text=True
        ).stdout
    machine_match = re.search(r"^\s*Machine:\s*(.+)$", header, re.MULTILINE)
    soname_match = re.search(r"\(SONAME\).*\[(.*?)\]", dynamic)
    needed = re.findall(r"\(NEEDED\).*\[(.*?)\]", dynamic)
    rpath = re.findall(r"\((?:RPATH|RUNPATH)\).*\[(.*?)\]", dynamic)
    loads = [line.split()[-1] for line in program.splitlines()
             if re.match(r"^\s*LOAD\s", line)]
    if not machine_match or not soname_match or not loads:
        raise SystemExit(f"{name}: ELF header/SONAME/LOAD segment missing")
    return {
        "machine": machine_match.group(1).strip(),
        "soname": soname_match.group(1),
        "needed": needed,
        "rpath_runpath": rpath,
        "load_alignments": loads,
    }

def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--aar", required=True, type=Path)
    parser.add_argument("--apk", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()

    report: dict = {
        "aar": str(args.aar),
        "apk": str(args.apk),
        "source_revision": EXPECTED_SOURCE,
        "abis": {},
        "errors": [],
        "runtime_validation": "not_performed",
    }

    with ZipFile(args.aar) as aar, ZipFile(args.apk) as apk:
        names = set(aar.namelist())
        meta_path = "META-INF/void-mesa-build.json"
        license_path = "META-INF/LICENSES/mesa-upstream-licenses.tar.gz"
        if meta_path not in names or license_path not in names:
            raise SystemExit("AAR is missing build provenance or the upstream license bundle")
        metadata = json.loads(aar.read(meta_path))
        if metadata.get("source_revision") != EXPECTED_SOURCE:
            raise SystemExit("AAR Mesa source revision does not match the pinned official commit")
        if metadata.get("mesa_version") != "26.3.2" or metadata.get("android_api") != 29:
            raise SystemExit("AAR Mesa version or Android API does not match the approved candidate lock")
        if metadata.get("provenance", {}).get("runtime_validation") != "not_performed":
            raise SystemExit("AAR provenance has an unexpected runtime-validation state")

        expected_entries: set[str] = set()
        for abi, spec in EXPECTED.items():
            abi_report = {"machine": spec["machine"], "libraries": {}}
            for lib in spec["libraries"]:
                aar_path = f"jni/{abi}/{lib}"
                apk_path = f"lib/{abi}/{lib}"
                if aar_path not in names:
                    raise SystemExit(f"AAR is missing {aar_path}")
                if apk_path not in apk.namelist():
                    raise SystemExit(f"Launcher APK is missing {apk_path}")
                aar_bytes = aar.read(aar_path)
                apk_bytes = apk.read(apk_path)
                aar_elf = readelf(aar_bytes, aar_path)
                apk_elf = readelf(apk_bytes, apk_path)
                for source, elf in (("AAR", aar_elf), ("APK", apk_elf)):
                    if elf["machine"] != spec["machine"]:
                        raise SystemExit(f"{source} {abi}/{lib}: wrong ELF machine {elf['machine']}")
                    if elf["soname"] != lib:
                        raise SystemExit(f"{source} {abi}/{lib}: wrong SONAME {elf['soname']}")
                    if elf["rpath_runpath"]:
                        raise SystemExit(f"{source} {abi}/{lib}: unexpected RPATH/RUNPATH")
                    if any(int(str(value), 16) < 0x4000 for value in elf["load_alignments"]):
                        raise SystemExit(f"{source} {abi}/{lib}: LOAD alignment below 16 KiB")
                    unresolved = set(elf["needed"]) - PLATFORM_NEEDED - set(spec["libraries"])
                    if unresolved:
                        raise SystemExit(f"{source} {abi}/{lib}: unexpected DT_NEEDED {sorted(unresolved)}")
                if sha256(aar_bytes) != next(
                    item["sha256"] for item in metadata["libraries"]
                    if item["abi"] == abi and item["name"] == lib
                ):
                    raise SystemExit(f"AAR metadata checksum mismatch for {aar_path}")
                abi_report["libraries"][lib] = {
                    "aar_sha256": sha256(aar_bytes),
                    "apk_sha256": sha256(apk_bytes),
                    "apk_bytes_match_aar": aar_bytes == apk_bytes,
                    "elf_machine": apk_elf["machine"],
                    "soname": apk_elf["soname"],
                    "load_alignments": apk_elf["load_alignments"],
                }
                expected_entries.add(apk_path)
            report["abis"][abi] = abi_report

        unexpected_turnip = [
            path for path in apk.namelist()
            if path.endswith("/libvulkan_freedreno.so") and path != "lib/arm64-v8a/libvulkan_freedreno.so"
        ]
        if unexpected_turnip:
            raise SystemExit(f"Turnip unexpectedly packaged outside arm64-v8a: {unexpected_turnip}")

        report["apk_sha256"] = sha256(args.apk.read_bytes())
        report["aar_sha256"] = sha256(args.aar.read_bytes())
        report["expected_mesa_entries"] = sorted(expected_entries)
        report["errors"] = []
        report["result"] = "PASS: candidate AAR is embedded with expected ABIs and ELF contracts"
        report["runtime_validation"] = "not_performed"

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(report["result"])
    print(f"APK SHA-256: {report['apk_sha256']}")
    print(f"AAR SHA-256: {report['aar_sha256']}")
    print("Runtime validation: NOT PERFORMED")

if __name__ == "__main__":
    main()
