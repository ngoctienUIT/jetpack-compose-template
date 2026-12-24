"""Install launcher and notification icons from brand/assets/icons/."""

from __future__ import annotations

import sys

from utils import BrandSettings, DryRunWriter, place_drawable, repo_root, resolve_brand_config

ICONS = {
    "ic_launcher_foreground": "app/src/main/res",
    "ic_launcher_background": "app/src/main/res",
    "ic_stat_notification": "core/notification/src/main/res",
}

SOLID_BACKGROUND = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="{color}"
        android:pathData="M0,0h108v108h-108z" />
</vector>
"""


def apply_icons(dry_run: bool = False) -> int:
    root = repo_root()
    writer = DryRunWriter(dry_run=dry_run)
    source_dir = root / "brand" / "assets" / "icons"
    applied: set[str] = set()

    for name, res_dir in ICONS.items():
        candidates = [source_dir / f"{name}{suffix}" for suffix in (".xml", ".png")]
        source = next((path for path in candidates if path.exists()), None)
        if source:
            place_drawable(source, root / res_dir, name, writer)
            applied.add(name)

    if "ic_launcher_foreground" in applied and "ic_launcher_background" not in applied:
        # Without this a new logo would sit on Android Studio's green grid.
        color = BrandSettings.from_props(resolve_brand_config(root)).splash_background_color
        res_dir = root / ICONS["ic_launcher_background"]
        for stale in res_dir.glob("drawable*/ic_launcher_background.*"):
            writer.remove(stale)
        writer.write_text(res_dir / "drawable/ic_launcher_background.xml", SOLID_BACKGROUND.format(color=color))

    print(f"Icons applied: {', '.join(sorted(applied)) or 'none in brand/assets/icons/, keeping current ones'}")
    return 0


if __name__ == "__main__":
    sys.exit(apply_icons(dry_run="--dry-run" in sys.argv))
