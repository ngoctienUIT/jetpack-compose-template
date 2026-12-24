"""Apply brand colours to the Compose palette and to res/values*/colors.xml."""

from __future__ import annotations

import re
import sys
from pathlib import Path

from utils import BrandSettings, DryRunWriter, repo_root, resolve_brand_config

WHITE = "#FFFFFF"
BLACK = "#000000"


def _channels(color: str) -> tuple[int, int, int]:
    if not re.fullmatch(r"#[0-9A-Fa-f]{6}", color):
        raise ValueError(f"'{color}' in config/brand.properties must look like #RRGGBB")
    return int(color[1:3], 16), int(color[3:5], 16), int(color[5:7], 16)


def _mix(color: str, other: str, amount: float) -> str:
    pairs = zip(_channels(color), _channels(other))
    return "#" + "".join(f"{round(a + (b - a) * amount):02X}" for a, b in pairs)


def _contrast(first: str, second: str) -> float:
    """WCAG 2 contrast ratio."""

    def luminance(color: str) -> float:
        linear = [
            value / 12.92 if value <= 0.04045 else ((value + 0.055) / 1.055) ** 2.4
            for value in (channel / 255 for channel in _channels(color))
        ]
        return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]

    dark, light = sorted((luminance(first), luminance(second)))
    return (light + 0.05) / (dark + 0.05)


def _readable(background: str, light: str, dark: str) -> str:
    return max(light, dark, key=lambda color: _contrast(background, color))


def compose_palette(primary: str, primary_dark: str, background: str) -> dict[str, str]:
    """Colours in Color.kt that follow the brand; secondary, tertiary and error stay as they are."""
    light_container, deep = _mix(primary, WHITE, 0.82), _mix(primary, BLACK, 0.7)
    dark_primary = _mix(primary, WHITE, 0.6)
    return {
        "LightPrimary": primary.upper(),
        "LightOnPrimary": _readable(primary, WHITE, BLACK),
        "LightPrimaryContainer": light_container,
        "LightOnPrimaryContainer": deep,
        "LightBackground": background.upper(),
        "LightSurface": background.upper(),
        "DarkPrimary": dark_primary,
        "DarkOnPrimary": _readable(dark_primary, WHITE, deep),
        "DarkPrimaryContainer": primary_dark.upper(),
        "DarkOnPrimaryContainer": _readable(primary_dark, light_container, deep),
    }


def _color_file(root: Path) -> Path:
    return next((root / "core/designsystem/src/main/java").rglob("theme/Color.kt"))


def _kotlin_colors(source: str) -> dict[str, str]:
    return {name: f"#{value.upper()}" for name, value in re.findall(r"val (\w+) = Color\(0xFF(\w{6})\)", source)}


def _colors_xml(colors: dict[str, str]) -> str:
    lines = "".join(f'    <color name="{name}">#FF{value[1:].upper()}</color>\n' for name, value in colors.items())
    return f'<?xml version="1.0" encoding="utf-8"?>\n<resources>\n{lines}</resources>\n'


def apply_colors(dry_run: bool = False) -> int:
    root = repo_root()
    brand = BrandSettings.from_props(resolve_brand_config(root))
    writer = DryRunWriter(dry_run=dry_run)
    _channels(brand.splash_background_color)

    path = _color_file(root)
    source = path.read_text(encoding="utf-8")
    palette = compose_palette(brand.primary_color, brand.primary_dark_color, brand.background_color_light)
    current = _kotlin_colors(source)
    # The derived shades are only a starting point. Leave them alone, along with any tuning a designer
    # made by hand, until one of the brand colours themselves changes.
    if any(current[name] != palette[name] for name in ("LightPrimary", "DarkPrimaryContainer", "LightBackground")):
        for name, value in palette.items():
            source = re.sub(rf"(val {name} = Color\(0xFF)\w{{6}}", rf"\g<1>{value[1:]}", source)
        writer.write_text(path, source)
        current = _kotlin_colors(source)

    res_dir = root / "app" / "src" / "main" / "res"
    light = {
        "primary": brand.primary_color,
        "primary_dark": brand.primary_dark_color,
        "background": brand.background_color_light,
        "splash_background": brand.splash_background_color,
    }
    night = {
        "primary": current["DarkPrimary"],
        "primary_dark": current["DarkOnPrimary"],
        "background": current["DarkBackground"],
    }
    writer.write_text(res_dir / "values" / "colors.xml", _colors_xml(light))
    writer.write_text(res_dir / "values-night" / "colors.xml", _colors_xml(night))
    print("Colours applied to the Compose palette and colors.xml")
    return 0


if __name__ == "__main__":
    sys.exit(apply_colors(dry_run="--dry-run" in sys.argv))
