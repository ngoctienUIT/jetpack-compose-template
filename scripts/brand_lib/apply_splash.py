"""Install the splash logo from brand/assets/splash/."""

from __future__ import annotations

import sys

from utils import DryRunWriter, place_drawable, repo_root

SPLASH_CANDIDATES = ("splash_logo.png", "splash_icon.png", "splash_logo.xml", "splash_icon.xml")


def apply_splash(dry_run: bool = False) -> int:
    root = repo_root()
    writer = DryRunWriter(dry_run=dry_run)
    source_dir = root / "brand" / "assets" / "splash"
    res_dir = root / "app" / "src" / "main" / "res"

    source = next((source_dir / name for name in SPLASH_CANDIDATES if (source_dir / name).exists()), None)
    if source is None:
        print("No splash logo in brand/assets/splash/ — the splash screen shows the launcher icon.")
        return 0

    if source.suffix == ".xml" and "<adaptive-icon" in source.read_text(encoding="utf-8"):
        # Android 7 cannot read adaptive icons, so it keeps the drawable/ version.
        writer.copy(source, res_dir / "drawable-v26" / "splash_icon.xml")
    else:
        place_drawable(source, res_dir, "splash_icon", writer)
    print(f"Splash logo applied from {source.name}")
    return 0


if __name__ == "__main__":
    sys.exit(apply_splash(dry_run="--dry-run" in sys.argv))
