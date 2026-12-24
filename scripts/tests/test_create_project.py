from __future__ import annotations

import contextlib
import io
import json
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(SCRIPTS), str(SCRIPTS / "brand_lib")]

import create_project  # noqa: E402

ROOT = SCRIPTS.parent


def run(output: Path, **overrides: str) -> tuple[int, str]:
    options = {
        "project-name": "acme-shop",
        "package": "com.acme.shop",
        "app-name": "Cửa hàng Acme",
        "staging-app-name": "Acme Staging",
        "staging-api-url": "https://staging-api.acme.com",
        "production-api-url": "https://api.acme.com/v1/",
        "primary-color": "#C62828",
        "output": str(output),
        **overrides,
    }
    argv = [part for key, value in options.items() for part in (f"--{key}", value)]
    captured = io.StringIO()
    with contextlib.redirect_stdout(captured), contextlib.redirect_stderr(io.StringIO()):
        try:
            code = create_project.main([*argv, "--skip-verify", "--json"])
        except SystemExit as error:
            code = int(error.code or 0)
    return code, captured.getvalue()


class CreateProjectTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.directory = tempfile.TemporaryDirectory()
        cls.addClassCleanup(cls.directory.cleanup)
        cls.secret = ROOT / "secrets/unit-test.keystore"
        cls.secret.write_text("not a real key", encoding="utf-8")
        cls.addClassCleanup(cls.secret.unlink)
        cls.project = Path(cls.directory.name) / "AcmeShop"
        cls.logo = Path(cls.directory.name) / "logo.png"
        cls.logo.write_bytes(b"\x89PNG logo")
        cls.code, cls.stdout = run(cls.project, icon=str(cls.logo))

    def text(self, path: str) -> str:
        return (self.project / path).read_text(encoding="utf-8")

    def test_prints_only_json(self) -> None:
        self.assertEqual(0, self.code)
        self.assertEqual("com.acme.shop", json.loads(self.stdout)["applicationId"])

    def test_leaves_no_trace_of_the_template_identity(self) -> None:
        leftovers = [
            str(path.relative_to(self.project))
            for path in self.project.rglob("*")
            if "ngoctientnt" in path.name
            or path.suffix in {".kt", ".kts", ".xml", ".json", ".md", ".pro", ".example", ".yml"}
            and "ngoctientnt" in path.read_text(encoding="utf-8")
        ]
        self.assertEqual([], leftovers)

    def test_hyphenated_name_gives_valid_kotlin(self) -> None:
        source = self.text("app/src/main/java/com/acme/shop/AcmeShopApplication.kt")
        self.assertIn("class AcmeShopApplication", source)

    def test_teammates_can_build_from_a_clone(self) -> None:
        self.assertNotIn("config/brand.properties", self.text(".gitignore"))
        self.assertIn("app_name_production=Cửa hàng Acme", self.text("config/brand.properties"))
        self.assertIn("API_BASE_URL=https://staging-api.acme.com/\n", self.text("secrets/env.staging.properties.example"))

    def test_clones_get_the_real_login_ids_and_never_made_up_ones(self) -> None:
        project = Path(self.directory.name) / "Login"
        run(project, **{"google-web-client-id": "123-abc.apps.googleusercontent.com"})
        for flavor in ("staging", "production"):
            example = (project / f"secrets/env.{flavor}.properties.example").read_text(encoding="utf-8")
            self.assertIn("GOOGLE_WEB_CLIENT_ID=123-abc.apps.googleusercontent.com\n", example)
            self.assertIn("FACEBOOK_APP_ID=\n", example)
            self.assertIn("FACEBOOK_CLIENT_TOKEN=\n", example)

    def test_brand_colour_is_applied(self) -> None:
        self.assertIn("#FFC62828", self.text("app/src/main/res/values/colors.xml"))
        colors = self.text("core/designsystem/src/main/java/com/acme/shop/core/designsystem/theme/Color.kt")
        self.assertIn("val LightPrimary = Color(0xFFC62828)", colors)

    def test_logo_replaces_the_adaptive_icon_layer(self) -> None:
        res = self.project / "app/src/main/res"
        self.assertEqual(self.logo.read_bytes(), (res / "drawable-nodpi/ic_launcher_foreground.png").read_bytes())
        self.assertFalse((res / "drawable/ic_launcher_foreground.xml").exists())
        self.assertIn('fillColor="#FDFCFF"', self.text("app/src/main/res/drawable/ic_launcher_background.xml"))

    def test_can_be_renamed_again_even_into_a_nested_package(self) -> None:
        project = Path(self.directory.name) / "Renamed"
        run(project)
        brand = project / "config/brand.properties"
        content = brand.read_text(encoding="utf-8")
        for package in ("com.acme.shop.vn", "com.acme"):
            brand.write_text(re.sub(r"(?m)^application_id=.*", f"application_id={package}", content), encoding="utf-8")
            command = [sys.executable, "scripts/brand_lib/cli.py", "apply", "identity"]
            subprocess.run(command, cwd=project, check=True, capture_output=True)
            content = brand.read_text(encoding="utf-8")

            source = project / "app/src/main/java" / Path(*package.split(".")) / "MainActivity.kt"
            self.assertTrue(source.read_text(encoding="utf-8").startswith(f"package {package}\n"))
            self.assertIn(f"\nlegacy.application_id={package}\n", content)

    def test_package_may_extend_the_template_package(self) -> None:
        project = Path(self.directory.name) / "Nested"
        self.assertEqual(0, run(project, package="com.ngoctientnt.template.shop")[0])

    def test_rename_keeps_firebase_files_that_already_use_the_new_package(self) -> None:
        project = Path(self.directory.name) / "Firebase"
        run(project)
        # One Firebase project usually lists every app, so the one that matters may not come first.
        content = json.dumps(
            {
                "project_info": {"project_id": "acme"},
                "client": [
                    {"client_info": {"android_client_info": {"package_name": package}}}
                    for package in ("com.acme.shop.vn", "com.acme.shop.vn.staging")
                ],
            }
        )
        for flavor in ("staging", "production"):
            source = project / f"brand/assets/firebase/{flavor}/google-services.json"
            source.parent.mkdir(parents=True)
            source.write_text(content, encoding="utf-8")
        brand = project / "config/brand.properties"
        renamed = re.sub(r"(?m)^application_id=.*", "application_id=com.acme.shop.vn", brand.read_text(encoding="utf-8"))
        brand.write_text(renamed, encoding="utf-8")

        for command in (["apply"], ["validate", "--production"]):
            result = subprocess.run(
                [sys.executable, "scripts/brand_lib/cli.py", *command], cwd=project, capture_output=True, text=True
            )
            self.assertEqual(0, result.returncode, result.stderr)
        self.assertEqual(content, source.read_text(encoding="utf-8"))

    def test_force_never_deletes_the_template_or_a_git_repository(self) -> None:
        other_case = Path(str(ROOT).swapcase())
        if other_case.exists():  # Only on case-insensitive disks, such as a Mac.
            self.assertEqual(2, create_project.output_problem(other_case, force=True)[0])
            self.assertEqual(2, create_project.output_problem(other_case / "new", force=True)[0])
        self.assertEqual(2, create_project.output_problem(ROOT, force=True)[0])

        project = Path(self.directory.name) / "InUse"
        run(project)
        self.assertIsNone(create_project.output_problem(project, force=True))
        (project / ".git").mkdir()
        self.assertEqual(2, create_project.output_problem(project, force=True)[0])

    def test_force_only_deletes_projects_made_by_this_command(self) -> None:
        folder = Path(self.directory.name) / "documents"
        folder.mkdir()
        (folder / "thesis.txt").write_text("keep me", encoding="utf-8")
        with mock.patch.object(create_project, "copy_template", side_effect=AssertionError):
            self.assertEqual(3, run(folder)[0])
            self.assertEqual(2, create_project.output_problem(folder, force=True)[0])
        self.assertTrue((folder / "thesis.txt").exists())

    def test_never_ships_template_firebase_or_local_secrets(self) -> None:
        for flavor in ("staging", "production"):
            self.assertIn("your-firebase", self.text(f"app/src/{flavor}/google-services.json"))
        self.assertFalse((self.project / "secrets/unit-test.keystore").exists())

    def test_template_only_parts_are_removed(self) -> None:
        for path in ("scripts/create_project.py", "docs/superpowers", "LICENSE"):
            self.assertFalse((self.project / path).exists(), path)
        for path in ("README.md", "Makefile", ".gitlab-ci.yml"):
            self.assertNotIn("template-only", self.text(path), path)
            self.assertNotIn("create_project", self.text(path), path)

    def test_rejects_bad_input_before_writing(self) -> None:
        target = Path(self.directory.name) / "rejected"
        for overrides in (
            {"package": "com.in.app"},
            {"package": "com.new.app"},
            {"package": "acme"},
            {"project-name": "9lives"},
            {"production-api-url": "http://api.acme.com/"},
            {"production-api-url": "api.acme.com"},
            {"staging-api-url": "https://staging_api.acme.com"},
            {"staging-api-url": "https://api.acme .com"},
        ):
            code, _ = run(target, **overrides)
            self.assertNotEqual(0, code, overrides)
            self.assertFalse(target.exists(), overrides)

    def test_refuses_to_replace_a_folder_around_or_inside_the_template(self) -> None:
        for output in (ROOT, ROOT.parent, ROOT / "app"):
            code, _ = run(output, **{"project-name": "Acme"})
            self.assertEqual(2, code, output)
        self.assertTrue((ROOT / "app/build.gradle.kts").exists())


if __name__ == "__main__":
    unittest.main()
