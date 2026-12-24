"""Apply brand identity: package, Application class, theme and Gradle project name."""

from __future__ import annotations

import re
import sys
from pathlib import Path

from utils import (
    BrandSettings,
    DryRunWriter,
    repo_root,
    resolve_brand_config,
    update_settings_gradle,
    walk_replace,
)


def _source_paths(root: Path, pattern: str) -> list[Path]:
    generated = {".git", ".gradle", "build"}
    return sorted(path for path in root.glob(pattern) if generated.isdisjoint(path.relative_to(root).parts))


def _move_sources(root: Path, brand: BrandSettings, writer: DryRunWriter) -> None:
    if brand.legacy_application_id == brand.application_id:
        return

    for java_root in _source_paths(root, "**/src/*/java"):
        source = java_root / brand.legacy_package_path
        if source.exists():
            writer.move_tree(source, java_root / brand.package_path, java_root)

    # Room names its schema folder after the database class, so migration tests need the new package.
    for schema in _source_paths(root, f"**/schemas/{brand.legacy_application_id}.*"):
        writer.rename(schema, schema.with_name(schema.name.replace(brand.legacy_application_id, brand.application_id)))


def _rename_application_class(root: Path, brand: BrandSettings, writer: DryRunWriter) -> None:
    package_dir = root / "app" / "src" / "main" / "java" / brand.package_path
    legacy_file = package_dir / f"{brand.legacy_application_class}.kt"
    if brand.legacy_application_class != brand.application_class and legacy_file.exists():
        writer.rename(legacy_file, package_dir / f"{brand.application_class}.kt")


def _remember_identity(root: Path, brand: BrandSettings, writer: DryRunWriter) -> None:
    """Record what the sources now use, so the next rename starts from here."""
    path = root / "config" / "brand.properties"
    content = path.read_text(encoding="utf-8")
    for key, value in {
        "legacy.application_id": brand.application_id,
        "legacy.application_class": brand.application_class,
        "legacy.theme_name": brand.theme_name,
    }.items():
        content = re.sub(rf"(?m)^{re.escape(key)}=.*$", f"{key}={value}", content)
    writer.write_text(path, content)


def apply_identity(dry_run: bool = False) -> int:
    root = repo_root()
    brand = BrandSettings.from_props(resolve_brand_config(root))
    writer = DryRunWriter(dry_run=dry_run)

    changed: list[Path] = []
    if brand.identity_changed:
        _move_sources(root, brand, writer)
        _rename_application_class(root, brand, writer)
        changed = walk_replace(
            root,
            {
                brand.legacy_application_id: brand.application_id,
                brand.legacy_package_path.as_posix(): brand.package_path.as_posix(),
                brand.legacy_application_class: brand.application_class,
                brand.legacy_theme_name: brand.theme_name,
            },
            writer,
        )
        _remember_identity(root, brand, writer)
    update_settings_gradle(root, brand.gradle_project_name, writer)

    print(f"Identity applied. {len(changed)} file(s) updated.")
    return 0


if __name__ == "__main__":
    sys.exit(apply_identity(dry_run="--dry-run" in sys.argv))
