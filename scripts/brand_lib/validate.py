"""Validate brand configuration and project consistency."""

from __future__ import annotations

import json
import sys
from pathlib import Path

from utils import BrandSettings, repo_root, resolve_brand_config

TEMPLATE_APPLICATION_ID = "com.ngoctientnt.template"
TEMPLATE_FIREBASE_PROJECTS = {"flutter-template-staging-tnt", "flutter-template-prod-tnt"}

RESOURCE_EXTENSIONS = {".xml", ".png", ".webp", ".jpg", ".jpeg", ".gif"}


def scan_duplicate_resources(res_dir: Path) -> list[str]:
    """Return error messages for duplicate resource stems within the same res folder."""
    errors: list[str] = []
    if not res_dir.is_dir():
        return errors

    for folder in sorted(path for path in res_dir.iterdir() if path.is_dir()):
        stems: dict[str, list[str]] = {}
        for file_path in folder.iterdir():
            if not file_path.is_file():
                continue
            name = file_path.name
            if name.endswith(".9.png"):
                stem = name[: -len(".9.png")]
            elif file_path.suffix.lower() in RESOURCE_EXTENSIONS:
                stem = file_path.stem
            else:
                continue
            stems.setdefault(stem, []).append(name)

        for stem, filenames in sorted(stems.items()):
            if len(filenames) > 1:
                joined = ", ".join(sorted(filenames))
                errors.append(
                    f"Duplicate resource '{stem}' in {folder.name}/: {joined} "
                    f"— run make brand-apply to clean up conflicting files"
                )
    return errors


def _read_firebase_packages(json_path: Path) -> list[str]:
    """Every app in the file: Firebase lists all Android apps of the project."""
    if not json_path.exists():
        return []
    clients = json.loads(json_path.read_text(encoding="utf-8")).get("client") or []
    return [client.get("client_info", {}).get("android_client_info", {}).get("package_name") for client in clients]


def firebase_problem(json_path: Path, application_id: str) -> str | None:
    """Why this Firebase config must not ship, or None when it belongs to this app."""
    if not json_path.exists():
        return "is missing"
    project_id = json.loads(json_path.read_text(encoding="utf-8")).get("project_info", {}).get("project_id", "")
    if not project_id or project_id.startswith("your-firebase"):
        return "is still the placeholder"
    if project_id in TEMPLATE_FIREBASE_PROJECTS and application_id != TEMPLATE_APPLICATION_ID:
        return f"belongs to the template ({project_id}), so your users' data would go there"
    return None


def validate(production: bool = False) -> int:
    root = repo_root()
    brand = BrandSettings.from_props(resolve_brand_config(root))

    errors: list[str] = []
    warnings: list[str] = []

    if brand.identity_changed:
        errors.append("config/brand.properties has a new identity that the sources do not use yet. Run make brand-apply.")

    for res_dir in sorted(root.glob("*/**/src/main/res")):
        errors.extend(scan_duplicate_resources(res_dir))

    for flavor, expected_id in [
        ("production", brand.application_id),
        ("staging", brand.staging_application_id),
    ]:
        relative = f"app/src/{flavor}/google-services.json"
        problem = firebase_problem(root / relative, brand.application_id)
        if problem:
            blocks_release = production and flavor == "production"
            (errors if blocks_release else warnings).append(
                f"{relative} {problem}. Download it from your own Firebase project into "
                f"brand/assets/firebase/{flavor}/ and run make brand-apply."
            )
        packages = _read_firebase_packages(root / relative)
        if packages and expected_id not in packages:
            errors.append(f"{relative} has no app '{expected_id}'; it lists {packages}")

    for flavor in ("staging", "production"):
        example = f"secrets/env.{flavor}.properties.example"
        if not (root / example).exists():
            errors.append(f"Missing {example}")

    for message in warnings:
        print(f"WARN: {message}")
    for message in errors:
        print(f"ERROR: {message}", file=sys.stderr)

    if errors:
        return 1
    print("Brand validation passed.")
    return 0


if __name__ == "__main__":
    sys.exit(validate())
