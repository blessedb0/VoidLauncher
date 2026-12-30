#!/usr/bin/env python3
"""Check explicit Java Android-component intents against the app manifest."""
from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JAVA_ROOT = ROOT / "app_void/src/main/java"
MANIFEST = ROOT / "app_void/src/main/AndroidManifest.xml"
GRADLE = ROOT / "app_void/build.gradle"
ANDROID = "{http://schemas.android.com/apk/res/android}"

INTENT_CLASS = re.compile(
    r"new\s+(?:[A-Za-z_$][\w$]*\.)*Intent\s*\([^;]*?,\s*"
    r"((?:[A-Za-z_$][\w$]*\.)*[A-Za-z_$][\w$]*)\s*\.class\s*\)",
    re.DOTALL,
)
PACKAGE = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.MULTILINE)
IMPORT = re.compile(r"^\s*import\s+([\w.]+)\s*;", re.MULTILINE)
NAMESPACE = re.compile(r"namespace\s*(?:=\s*)?['\"]([^'\"]+)['\"]")


def main() -> int:
    if not JAVA_ROOT.is_dir() or not MANIFEST.is_file() or not GRADLE.is_file():
        print("Activity reference check: required Android source files are missing", file=sys.stderr)
        return 2

    namespace_match = NAMESPACE.search(GRADLE.read_text(encoding="utf-8"))
    if not namespace_match:
        print("Activity reference check: could not resolve Android namespace", file=sys.stderr)
        return 2
    namespace = namespace_match.group(1)

    root = ET.parse(MANIFEST).getroot()
    declared: set[str] = set()
    declared_aliases: set[str] = set()
    for component_tag in ("activity", "activity-alias", "service", "receiver"):
        for element in root.findall(f"./application/{component_tag}"):
            name = element.get(ANDROID + "name")
            if not name:
                continue
            if name.startswith("."):
                name = namespace + name
            elif "." not in name:
                name = namespace + "." + name
            declared.add(name)
            if component_tag == "activity-alias":
                declared_aliases.add(name)

    source_classes: set[str] = set()
    sources: list[tuple[Path, str, str, dict[str, str]]] = []
    for path in JAVA_ROOT.rglob("*.java"):
        text = path.read_text(encoding="utf-8", errors="replace")
        package_match = PACKAGE.search(text)
        package = package_match.group(1) if package_match else ""
        imports = {item.rsplit(".", 1)[-1]: item for item in IMPORT.findall(text)}
        for class_name in re.findall(r"\b(?:class|interface|enum|record)\s+([A-Za-z_$][\w$]*)", text):
            source_classes.add(f"{package}.{class_name}" if package else class_name)
        sources.append((path, text, package, imports))

    failures: list[str] = []
    references = 0
    for path, text, package, imports in sources:
        for match in INTENT_CLASS.finditer(text):
            token = match.group(1)
            if "." in token:
                target = token
            elif token in imports:
                target = imports[token]
            else:
                target = f"{package}.{token}" if package else token
            references += 1
            # Validate VOID-owned classes against this module's source and manifest.
            # External library components may be supplied by dependency manifests.
            if target.startswith("git.artdeell.") and target not in source_classes and target not in declared_aliases:
                failures.append(f"{path.relative_to(ROOT)}: {token} resolves to missing VOID source class {target}")
            if target.startswith("git.artdeell.") and target not in declared:
                failures.append(f"{path.relative_to(ROOT)}: explicit VOID Intent target {target} is not declared as an Android component in AndroidManifest.xml")

    if failures:
        print("Android component intent validation failed:")
        for failure in failures:
            print(f" - {failure}")
        return 1

    print(f"Validated {references} explicit Intent class targets against {len(declared)} manifest components.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
