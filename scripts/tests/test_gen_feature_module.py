from __future__ import annotations

import argparse
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(SCRIPTS), str(SCRIPTS / "brand_lib")]

import gen_feature_module as generator  # noqa: E402

NAVIGATION = "core/navigation/src/main/java/com/acme/app/core/navigation"


class FeatureGeneratorTest(unittest.TestCase):
    def setUp(self) -> None:
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root = Path(directory.name)
        self.write("config/brand.properties", "application_id=com.acme.app\n")
        self.write("settings.gradle.kts", 'include(":app")\n')
        self.write(
            "app/build.gradle.kts",
            'dependencies {\n    implementation(project(":feature:home"))\n\n    implementation(libs.x)\n}\n',
        )
        self.write(f"{NAVIGATION}/Route.kt", "@Serializable\ndata class DetailRoute(val id: String) : NavKey\n")

    def write(self, path: str, content: str) -> None:
        target = self.root / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(content, encoding="utf-8")

    def read(self, path: str) -> str:
        return (self.root / path).read_text(encoding="utf-8")

    def test_wires_feature_into_the_app(self) -> None:
        generator.generate(self.root, "orderHistory")

        self.assertEqual(1, self.read("settings.gradle.kts").count('include(":feature:order-history")'))
        self.assertIn(
            '    implementation(project(":feature:home"))\n    implementation(project(":feature:order-history"))\n',
            self.read("app/build.gradle.kts"),
        )
        self.assertIn("data object OrderHistoryRoute : NavKey", self.read(f"{NAVIGATION}/OrderHistoryRoute.kt"))

    def test_uses_the_project_package_not_the_template_one(self) -> None:
        module = generator.generate(self.root, "Settings")

        sources = [path.read_text(encoding="utf-8") for path in module.rglob("*.kt*")]
        self.assertTrue(any("com.acme.app.feature.settings" in source for source in sources))
        self.assertFalse(any("ngoctientnt" in source for source in sources))

    def test_refuses_existing_feature_route_and_reserved_names_without_leaving_files(self) -> None:
        generator.generate(self.root, "settings")
        before = sorted(self.root.rglob("*"))

        with self.assertRaises(FileExistsError):
            generator.generate(self.root, "settings")
        with self.assertRaises(FileExistsError):
            generator.generate(self.root, "detail")
        # "build" is git-ignored, and "Base" would generate a second BaseViewModel.
        for name in ("new", "class", "build", "Base", "1st", "a/b", ""):
            with self.assertRaises(argparse.ArgumentTypeError, msg=name):
                generator.generate(self.root, name)

        self.assertEqual(before, sorted(self.root.rglob("*")))


if __name__ == "__main__":
    unittest.main()
