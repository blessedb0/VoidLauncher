#!/usr/bin/env python3
"""Regression tests for the static explicit Android-component Intent checker."""
from __future__ import annotations

import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

REPOSITORY_ROOT = Path(__file__).resolve().parents[3]
CHECKER = REPOSITORY_ROOT / ".github/scripts/check_activity_references.py"
ANDROID_NS = "http://schemas.android.com/apk/res/android"


class ActivityReferenceCheckerTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        (self.root / ".github/scripts").mkdir(parents=True)
        (self.root / "app_void/src/main/java/git/artdeell/mojo").mkdir(parents=True)
        (self.root / "app_void").mkdir(exist_ok=True)
        shutil.copy2(CHECKER, self.root / ".github/scripts/check_activity_references.py")
        (self.root / "app_void/build.gradle").write_text(
            "namespace 'git.artdeell.mojo'\n", encoding="utf-8"
        )
        self.write_manifest(
            activities=["MainActivity"],
            services=["WorkerService"],
            receivers=["BootReceiver"],
            providers=["FolderProvider"],
            aliases=["LegacyEntry"],
            application="MainApplication",
        )
        self.write_java("MainActivity.java", "public class MainActivity extends android.app.Activity {}")
        self.write_java("WorkerService.java", "public class WorkerService extends android.app.Service {}")
        self.write_java("BootReceiver.java", "public class BootReceiver extends android.content.BroadcastReceiver {}")
        self.write_java("FolderProvider.java", "public class FolderProvider extends android.content.ContentProvider {}")
        self.write_java("MainApplication.java", "public class MainApplication extends android.app.Application {}")
        self.write_java(
            "Caller.java",
            """
            public class Caller {
                void launch() {
                    new android.content.Intent(this, MainActivity.class);
                    new android.content.Intent(this, WorkerService.class);
                    new android.content.Intent(this, BootReceiver.class);
                    new android.content.Intent(this, LegacyEntry.class);
                    new android.content.Intent(this, com.vendor.lib.ExternalActivity.class);
                }
            }
            """,
        )

    def tearDown(self) -> None:
        self.temp.cleanup()

    def write_java(self, name: str, body: str) -> None:
        (self.root / "app_void/src/main/java/git/artdeell/mojo" / name).write_text(
            "package git.artdeell.mojo;\n" + body + "\n", encoding="utf-8"
        )

    def write_manifest(
        self,
        activities: list[str],
        services: list[str] | None = None,
        receivers: list[str] | None = None,
        aliases: list[str] | None = None,
        providers: list[str] | None = None,
        application: str | None = None,
    ) -> None:
        services = services or []
        receivers = receivers or []
        aliases = aliases or []
        providers = providers or []
        components = []
        components.extend(f'<activity android:name=".{name}" />' for name in activities)
        components.extend(f'<service android:name=".{name}" />' for name in services)
        components.extend(f'<receiver android:name=".{name}" />' for name in receivers)
        components.extend(f'<provider android:name=".{name}" />' for name in providers)
        components.extend(
            f'<activity-alias android:name=".{name}" android:targetActivity=".MainActivity" />'
            for name in aliases
        )
        xml = (
            f'<manifest xmlns:android="{ANDROID_NS}"><application' + (f' android:name=".{application}"' if application else '') + '>'
            + "".join(components)
            + "</application></manifest>"
        )
        (self.root / "app_void/src/main/AndroidManifest.xml").write_text(xml, encoding="utf-8")

    def run_checker(self) -> subprocess.CompletedProcess[str]:
        return subprocess.run(
            [sys.executable, str(self.root / ".github/scripts/check_activity_references.py")],
            cwd=self.root,
            text=True,
            capture_output=True,
            check=False,
        )

    def test_accepts_declared_activities_services_receivers_aliases_and_external_components(self) -> None:
        result = self.run_checker()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn("Validated 5 explicit Intent", result.stdout)

    def test_resolves_imported_void_component_name(self) -> None:
        package_dir = self.root / "app_void/src/main/java/git/artdeell/voidlauncher/ui"
        package_dir.mkdir(parents=True)
        (package_dir / "ImportedActivity.java").write_text(
            "package git.artdeell.voidlauncher.ui; "
            "public class ImportedActivity extends android.app.Activity {}",
            encoding="utf-8",
        )
        manifest = self.root / "app_void/src/main/AndroidManifest.xml"
        xml = manifest.read_text(encoding="utf-8").replace(
            "</application>",
            '<activity android:name="git.artdeell.voidlauncher.ui.ImportedActivity" />'
            "</application>",
        )
        manifest.write_text(xml, encoding="utf-8")
        caller = self.root / "app_void/src/main/java/git/artdeell/mojo/Caller.java"
        caller.write_text(
            "package git.artdeell.mojo;\n"
            "import git.artdeell.voidlauncher.ui.ImportedActivity;\n"
            "public class Caller { void launch() { "
            "new android.content.Intent(this, ImportedActivity.class); } }",
            encoding="utf-8",
        )
        result = self.run_checker()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn("Validated 1 explicit Intent", result.stdout)

    def test_rejects_void_source_component_missing_from_manifest(self) -> None:
        self.write_java("UnregisteredActivity.java", "public class UnregisteredActivity extends android.app.Activity {}")
        caller = self.root / "app_void/src/main/java/git/artdeell/mojo/Caller.java"
        caller.write_text(
            caller.read_text(encoding="utf-8").replace(
                "new android.content.Intent(this, LegacyEntry.class);",
                "new android.content.Intent(this, UnregisteredActivity.class);",
            ),
            encoding="utf-8",
        )
        result = self.run_checker()
        self.assertEqual(result.returncode, 1)
        self.assertIn("not declared as an Android component", result.stdout)

    def test_rejects_manifest_component_with_missing_void_source_class(self) -> None:
        self.write_manifest(
            activities=["MainActivity", "MissingActivity"],
            services=["WorkerService"],
            receivers=["BootReceiver"],
            aliases=["LegacyEntry"],
        )
        caller = self.root / "app_void/src/main/java/git/artdeell/mojo/Caller.java"
        caller.write_text(
            caller.read_text(encoding="utf-8").replace(
                "new android.content.Intent(this, LegacyEntry.class);",
                "new android.content.Intent(this, MissingActivity.class);",
            ),
            encoding="utf-8",
        )
        result = self.run_checker()
        self.assertEqual(result.returncode, 1)
        self.assertIn("declared VOID component has no source class", result.stdout)

    def test_rejects_manifest_component_without_source_even_when_unreferenced(self) -> None:
        self.write_manifest(
            activities=["MainActivity", "OrphanActivity"],
            services=["WorkerService"],
            receivers=["BootReceiver"],
            aliases=["LegacyEntry"],
        )
        result = self.run_checker()
        self.assertEqual(result.returncode, 1)
        self.assertIn("declared VOID component has no source class", result.stdout)

    def test_rejects_application_class_without_source(self) -> None:
        self.write_manifest(
            activities=["MainActivity"],
            application="MissingApplication",
        )
        result = self.run_checker()
        self.assertEqual(result.returncode, 1)
        self.assertIn("declared VOID component has no source class", result.stdout)

    def test_rejects_provider_without_source(self) -> None:
        self.write_manifest(
            activities=["MainActivity"],
            providers=["MissingProvider"],
            application="MainApplication",
        )
        self.write_java("MainApplication.java", "public class MainApplication extends android.app.Application {}")
        result = self.run_checker()
        self.assertEqual(result.returncode, 1)
        self.assertIn("declared VOID component has no source class", result.stdout)

    def test_rejects_activity_alias_with_undeclared_target(self) -> None:
        manifest = self.root / "app_void/src/main/AndroidManifest.xml"
        xml = manifest.read_text(encoding="utf-8").replace(
            'android:targetActivity=".MainActivity"',
            'android:targetActivity=".MissingTarget"',
        )
        manifest.write_text(xml, encoding="utf-8")
        result = self.run_checker()
        self.assertEqual(result.returncode, 1)
        self.assertIn("activity alias", result.stdout)
        self.assertIn("targets undeclared activity", result.stdout)


if __name__ == "__main__":
    unittest.main()
