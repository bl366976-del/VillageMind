"""Offline regression coverage for the verification entry point."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
import zipfile
from unittest.mock import patch

import verify


def java_properties(version, home):
    return subprocess.CompletedProcess(
        [], 0, "", f"Property settings:\n    java.specification.version = {version}\n    java.home = {home}\n")


class JdkPreflightTests(unittest.TestCase):
    def test_uses_matching_jdk_for_server_and_gradle(self):
        with tempfile.TemporaryDirectory(prefix="JDK test ") as tmp:
            home = Path(tmp)
            bin_path = home / "bin"
            bin_path.mkdir()
            java, javac = ("java.exe", "javac.exe") if os.name == "nt" else ("java", "javac")
            (bin_path / javac).touch()
            env = {}
            with patch.object(verify.subprocess, "run", return_value=java_properties(25, home)) as run:
                self.assertEqual(verify.require_jdk25(env), str(bin_path / java))
                self.assertEqual(run.call_args.args[0][0], java)
                self.assertEqual(env["JAVA_HOME"], str(home))

    def test_java_home_with_spaces_and_missing_compiler(self):
        with tempfile.TemporaryDirectory(prefix="JRE test ") as tmp:
            env = {"JAVA_HOME": tmp}
            with patch.object(verify.subprocess, "run", return_value=java_properties(25, tmp)) as run:
                with self.assertRaisesRegex(RuntimeError, "javac"):
                    verify.require_jdk25(env)
                self.assertEqual(Path(run.call_args.args[0][0]).parent, Path(tmp) / "bin")

    def test_fails_before_fetch_under_java_21(self):
        with patch.object(verify.subprocess, "run", return_value=java_properties(21, "/jdk")), \
                patch.object(verify, "fetch") as fetch, patch("sys.argv", ["verify.py"]), \
                patch("sys.stderr"):
            with self.assertRaises(SystemExit) as result:
                verify.main()
            self.assertEqual(result.exception.code, 2)
            fetch.assert_not_called()

    def test_reports_missing_executable_and_timeout(self):
        for error in (FileNotFoundError(), subprocess.TimeoutExpired("java", 10)):
            with self.subTest(error=error), patch.object(verify.subprocess, "run", side_effect=error):
                with self.assertRaisesRegex(RuntimeError, "JAVA_HOME"):
                    verify.require_jdk25({})

    def test_unreadable_java_version_is_not_assumed_compatible(self):
        with patch.object(verify.subprocess, "run", return_value=subprocess.CompletedProcess([], 0, "", "")):
            with self.assertRaisesRegex(RuntimeError, "não identificado"):
                verify.require_jdk25({})


class PackageTests(unittest.TestCase):
    def check_resources(self, filename, replacement):
        resources = verify.root / "src/main/resources"
        with tempfile.TemporaryDirectory() as tmp:
            archive = Path(tmp) / "resources.zip"
            with zipfile.ZipFile(archive, "w") as out:
                for path in resources.rglob("*"):
                    if path.is_file():
                        name = path.relative_to(resources).as_posix()
                        if name == filename:
                            if replacement is not None:
                                out.writestr(name, replacement)
                        else:
                            out.write(path, name)
            verify.verify_package(archive)

    def test_missing_desk_top(self):
        with self.assertRaisesRegex(KeyError, "drafting_table_top"):
            self.check_resources("assets/villagemind/textures/block/drafting_table_top.png", None)

    def test_corrupt_sawmill_side(self):
        with self.assertRaisesRegex(RuntimeError, "Textura inválida"):
            self.check_resources("assets/villagemind/textures/block/sawmill_side.png", b"")

    def test_invalid_farmer_atlas(self):
        with self.assertRaisesRegex(RuntimeError, "Atlas inválido"):
            self.check_resources("assets/villagemind/textures/entity/resident/farmer.png", b"bad")

    def test_missing_client_mixin(self):
        with self.assertRaisesRegex(RuntimeError, "Renderizador"):
            self.check_resources("villagemind.mixins.json", b"{}")

    def test_missing_english_keys(self):
        with self.assertRaisesRegex(RuntimeError, "traduções"):
            self.check_resources("assets/villagemind/lang/en_us.json", b"{}")


if __name__ == "__main__":
    unittest.main()
