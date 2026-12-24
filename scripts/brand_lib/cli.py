#!/usr/bin/env python3
"""Brand CLI entry point invoked by scripts/brand and Gradle tasks."""

from __future__ import annotations

import argparse
import shutil
import sys
from pathlib import Path

BRAND_LIB_DIR = Path(__file__).resolve().parent
sys.path.insert(0, str(BRAND_LIB_DIR))

from apply_colors import apply_colors
from apply_firebase import apply_firebase
from apply_icons import apply_icons
from apply_identity import apply_identity
from apply_splash import apply_splash
from utils import repo_root
from validate import validate


def cmd_init() -> int:
    root = repo_root()
    # signing.properties is left out: a copied example passes the "is signing configured" check.
    for name in ("env.staging.properties", "env.production.properties"):
        example = root / "secrets" / f"{name}.example"
        dest = root / "secrets" / name
        if example.exists() and not dest.exists():
            shutil.copy2(example, dest)
            print(f"Created secrets/{name}")
    print("Ready. Edit config/brand.properties to rebrand and secrets/env.*.properties for API keys.")
    return 0


def main(argv: list[str]) -> int:
    steps = {
        "identity": apply_identity,
        "colors": apply_colors,
        "icons": apply_icons,
        "splash": apply_splash,
        "firebase": apply_firebase,
    }
    parser = argparse.ArgumentParser(prog="brand", description="Rebrand this project from config/brand.properties.")
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("init", help="create local secrets files from the examples")
    check = commands.add_parser("validate", help="check brand, Firebase and resources")
    check.add_argument("--production", action="store_true", help="also require this app's own Firebase project")
    apply = commands.add_parser("apply", help="apply the brand to the sources")
    apply.add_argument("step", nargs="?", default="all", choices=["all", *steps])
    apply.add_argument("--dry-run", action="store_true")
    args = parser.parse_args(argv)

    try:
        if args.command == "init":
            return cmd_init()
        if args.command == "validate":
            return validate(production=args.production)
        for step in steps.values() if args.step == "all" else [steps[args.step]]:
            step(dry_run=args.dry_run)
        return 0 if args.dry_run or args.step != "all" else validate()
    except (FileNotFoundError, FileExistsError, ValueError) as error:
        print(f"ERROR: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
