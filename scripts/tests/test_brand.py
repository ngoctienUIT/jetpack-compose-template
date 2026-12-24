from __future__ import annotations

import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(SCRIPTS), str(SCRIPTS / "brand_lib")]

import apply_colors  # noqa: E402
import validate  # noqa: E402


class ComposePaletteTest(unittest.TestCase):
    def test_brand_colour_reaches_both_schemes(self) -> None:
        palette = apply_colors.compose_palette("#C62828", "#8E0000", "#FFFFFF")

        self.assertEqual("#C62828", palette["LightPrimary"])
        self.assertEqual("#8E0000", palette["DarkPrimaryContainer"])
        self.assertEqual("#FFFFFF", palette["LightSurface"])

    def test_text_on_primary_stays_readable(self) -> None:
        self.assertEqual("#FFFFFF", apply_colors.compose_palette("#0061A4", "#00497D", "#FFFFFF")["LightOnPrimary"])
        self.assertEqual("#000000", apply_colors.compose_palette("#FFEB3B", "#C8B900", "#FFFFFF")["LightOnPrimary"])


class FirebaseCheckTest(unittest.TestCase):
    def problem(self, project_id: str, application_id: str) -> str | None:
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "google-services.json"
            path.write_text(json.dumps({"project_info": {"project_id": project_id}}), encoding="utf-8")
            return validate.firebase_problem(path, application_id)

    def test_flags_placeholder_and_template_projects(self) -> None:
        self.assertIsNotNone(self.problem("your-firebase-project-id", "com.acme.app"))
        self.assertIsNotNone(self.problem("flutter-template-prod-tnt", "com.acme.app"))

    def test_accepts_own_project_and_the_template_itself(self) -> None:
        self.assertIsNone(self.problem("acme-prod", "com.acme.app"))
        self.assertIsNone(self.problem("flutter-template-prod-tnt", "com.ngoctientnt.template"))

    def test_production_check_fails_where_normal_check_only_warns(self) -> None:
        with mock.patch.object(validate, "firebase_problem", return_value="placeholder"):
            self.assertEqual(0, validate.validate())
            self.assertEqual(1, validate.validate(production=True))


if __name__ == "__main__":
    unittest.main()
