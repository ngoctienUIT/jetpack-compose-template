#!/usr/bin/env python3
"""Create a new, already branded Android project from this template."""

from __future__ import annotations

import argparse
import json
import re
import shutil
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "brand_lib"))

from gen_feature_module import pascal_case  # noqa: E402
from utils import RESERVED_WORDS  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]

# Build output, machine files and local secrets.
IGNORED_NAMES = {".git", ".gradle", ".idea", ".kotlin", ".DS_Store", "build", "__pycache__", "local.properties"}
# Only the template itself needs these.
TEMPLATE_ONLY = {
    "LICENSE",
    "TEMPLATE.md",
    "brand/assets/firebase",
    "docs/superpowers",
    "scripts/ci/smoke_test.sh",
    "scripts/create_project.py",
    "scripts/tests/test_create_project.py",
}
TEMPLATE_ONLY_BLOCK = re.compile(r"(?ms)^[^\n]*template-only:start.*?template-only:end[^\n]*\n\n?")


def package_name(value: str) -> str:
    parts = value.split(".")
    if len(parts) < 2 or not all(re.fullmatch(r"[a-z][a-z0-9_]*", part) for part in parts):
        raise argparse.ArgumentTypeError(f"'{value}' must look like com.example.app, in lower case")
    reserved = RESERVED_WORDS.intersection(parts)
    if reserved:
        raise argparse.ArgumentTypeError(f"'{value}' contains the Kotlin or Java keyword '{min(reserved)}'")
    return value


def api_url(value: str) -> str:
    # Java rejects a host with an underscore, and AppConfig would then crash the app at launch.
    if not re.fullmatch(r"https://[A-Za-z0-9.-]+(:\d+)?(/[\w.~/-]*)?", value, re.ASCII):
        raise argparse.ArgumentTypeError(f"'{value}' must look like https://api.example.com/")
    return value.rstrip("/") + "/"


def app_name(value: str) -> str:
    # config/brand.properties is a Java properties file: one line, and a backslash starts an escape.
    if not value.strip() or re.search(r"[\\\n\r]", value):
        raise argparse.ArgumentTypeError("app name must be one line without a backslash")
    return value.strip()


def project_name(value: str) -> str:
    pascal_case(value)
    return value


def color(value: str) -> str:
    if not re.fullmatch(r"#[0-9A-Fa-f]{6}", value):
        raise argparse.ArgumentTypeError(f"'{value}' must look like #RRGGBB")
    return value.upper()


def id_suffix(value: str) -> str:
    package_name(f"app{value}")
    return value


def icon(value: str) -> Path:
    path = Path(value).expanduser()
    if not path.is_file() or path.suffix.lower() not in {".png", ".xml"}:
        raise argparse.ArgumentTypeError(f"'{value}' must be an existing PNG (432x432) or vector XML file")
    return path


def parser() -> argparse.ArgumentParser:
    result = argparse.ArgumentParser(description=f"{__doc__} Anything required that you omit is asked for.")
    result.add_argument("--project-name", type=project_name, help="folder and Gradle name, for example acme-shop")
    result.add_argument("--package", type=package_name, help="application id, for example com.acme.shop")
    result.add_argument("--app-name", type=app_name, help="name under the launcher icon")
    result.add_argument("--staging-app-name", type=app_name)
    result.add_argument("--staging-suffix", type=id_suffix, default=".staging")
    result.add_argument("--staging-api-url", type=api_url)
    result.add_argument("--production-api-url", type=api_url)
    result.add_argument("--google-web-client-id", default="")
    result.add_argument("--facebook-app-id", default="")
    result.add_argument("--facebook-client-token", default="")
    result.add_argument("--primary-color", type=color, default="#0061A4")
    result.add_argument("--primary-dark-color", type=color, default="#00497D")
    result.add_argument("--background-color", type=color, default="#FDFCFF")
    result.add_argument("--icon", type=icon, help="launcher logo: a 432x432 PNG or a vector XML, drawn inside the middle two thirds")
    result.add_argument("--output", type=Path, help="default: next to the template")
    result.add_argument("--force", action="store_true", help="replace a project this command created, unless it already has a git repository")
    result.add_argument("--dry-run", action="store_true")
    result.add_argument("--skip-verify", action="store_true", help="do not compile and test the new project")
    result.add_argument("--json", action="store_true", help="print only a machine-readable summary")
    return result


def ask_missing(args: argparse.Namespace) -> None:
    def ask(name: str, label: str, check, default: str) -> None:
        if getattr(args, name) is None:
            setattr(args, name, check(input(f"{label} [{default}]: ").strip() or default))

    ask("project_name", "Project name", project_name, "MyApp")
    ask("package", "Application id", package_name, "com.example.myapp")
    ask("app_name", "App name", app_name, args.project_name)
    ask("staging_app_name", "Staging app name", app_name, f"{args.app_name} Staging")
    ask("staging_api_url", "Staging API URL", api_url, "https://staging.example.com/")
    ask("production_api_url", "Production API URL", api_url, "https://api.example.com/")


def output_problem(output: Path, force: bool) -> tuple[int, str] | None:
    # samefile, not ==: on a Mac "template" and "Template" are the same folder.
    def same(first: Path, second: Path) -> bool:
        return first.exists() and first.samefile(second)

    if any(same(output, path) for path in (ROOT, *ROOT.parents)) or any(same(path, ROOT) for path in output.parents):
        return 2, f"{output} must be outside the template folder and must not contain it"
    if output.is_file():
        return 2, f"{output} is a file"
    if output.is_dir() and any(output.iterdir()):
        if not force:
            return 3, f"{output} is not empty; pass --force to replace it"
        if not (output / "config/brand.properties").is_file() or (output / ".git").exists():
            return 2, f"{output} is not a fresh project from this command, so --force will not delete it"
    return None


def copy_template(output: Path) -> None:
    def ignore(directory: str, names: list[str]) -> set[str]:
        folder = Path(directory).relative_to(ROOT)
        return {
            name
            for name in names
            if name in IGNORED_NAMES
            or (folder / name).as_posix() in TEMPLATE_ONLY
            or folder.name == "secrets" and not name.endswith(".example")
        }

    shutil.copytree(ROOT, output, ignore=ignore, dirs_exist_ok=True)


def edit(path: Path, pattern: str, replacement: str) -> None:
    """Replace one line, and fail loudly if the template no longer has it."""
    content, count = re.subn(rf"(?m)^{pattern}$", lambda _: replacement, path.read_text(encoding="utf-8"), count=1)
    if count == 0:
        raise ValueError(f"{path.name} has no line matching {pattern}")
    path.write_text(content, encoding="utf-8")


def configure(output: Path, args: argparse.Namespace) -> None:
    class_name = pascal_case(args.project_name)
    for key, value in {
        "application_id": args.package,
        "application_class": f"{class_name}Application",
        "gradle_project_name": args.project_name,
        "app_name_production": args.app_name,
        "app_name_staging": args.staging_app_name,
        "staging_application_id_suffix": args.staging_suffix,
        "primary_color": args.primary_color,
        "primary_dark_color": args.primary_dark_color,
        "background_color_light": args.background_color,
        "splash_background_color": args.background_color,
        "theme_name": f"Theme.{class_name}",
    }.items():
        edit(output / "config/brand.properties", f"{re.escape(key)}=.*", f"{key}={value}")

    for flavor, url, application_id in (
        ("staging", args.staging_api_url, args.package + args.staging_suffix),
        ("production", args.production_api_url, args.package),
    ):
        # None of these is a secret: all four ship inside the app. Committed in the example, they reach
        # everyone who clones, and CI.
        example = output / f"secrets/env.{flavor}.properties.example"
        for key, value in {
            "API_BASE_URL": url,
            "GOOGLE_WEB_CLIENT_ID": args.google_web_client_id,
            "FACEBOOK_APP_ID": args.facebook_app_id,
            "FACEBOOK_CLIENT_TOKEN": args.facebook_client_token,
        }.items():
            edit(example, f"{key}=.*", f"{key}={value}")

        firebase = output / f"app/src/{flavor}/google-services.json"
        placeholder = json.loads(firebase.with_suffix(".json.example").read_text(encoding="utf-8"))
        placeholder["client"][0]["client_info"]["android_client_info"]["package_name"] = application_id
        content = json.dumps(placeholder, indent=2) + "\n"
        firebase.write_text(content, encoding="utf-8")
        firebase.with_suffix(".json.example").write_text(content, encoding="utf-8")

    if args.icon:
        shutil.copy2(args.icon, output / f"brand/assets/icons/ic_launcher_foreground{args.icon.suffix.lower()}")

    for path in (*output.glob("*.md"), output / "Makefile", output / ".gitlab-ci.yml", *output.glob(".github/**/*.yml")):
        content = path.read_text(encoding="utf-8")
        path.write_text(TEMPLATE_ONLY_BLOCK.sub("", content), encoding="utf-8")
    edit(output / "README.md", "# .*", f"# {args.app_name}")

    local = ROOT / "local.properties"
    sdk = re.search(r"(?m)^sdk\.dir=.*$", local.read_text(encoding="utf-8")) if local.exists() else None
    if sdk:
        (output / "local.properties").write_text(f"{sdk[0]}\n", encoding="utf-8")


def run(command: list[str], cwd: Path, quiet: bool) -> bool:
    result = subprocess.run(
        command,
        cwd=cwd,
        text=True,
        stdout=subprocess.PIPE if quiet else None,
        stderr=subprocess.STDOUT if quiet else None,
    )
    if quiet and result.returncode:
        print(result.stdout, file=sys.stderr)
    return result.returncode == 0


def main(argv: list[str]) -> int:
    args = parser().parse_args(argv)
    try:
        ask_missing(args)
    except (argparse.ArgumentTypeError, EOFError) as error:
        print(f"ERROR: {error or 'missing options; see --help'}", file=sys.stderr)
        return 2

    output = (args.output or ROOT.parent / args.project_name).expanduser().resolve()
    problem = output_problem(output, args.force)
    if problem:
        print(f"ERROR: {problem[1]}", file=sys.stderr)
        return problem[0]

    summary = {
        "projectName": args.project_name,
        "applicationId": args.package,
        "output": str(output),
        "dryRun": args.dry_run,
    }
    if args.dry_run:
        print(json.dumps(summary, indent=2) if args.json else f"Would create {args.project_name} at {output}")
        return 0

    if output.exists():
        shutil.rmtree(output)
    copy_template(output)
    configure(output, args)
    if not run([sys.executable, "scripts/brand_lib/cli.py", "apply"], output, quiet=True):
        print(f"ERROR: branding failed; {output} is incomplete.", file=sys.stderr)
        return 1
    verify = ["./gradlew", "testDebugUnitTest", "testStagingDebugUnitTest", ":app:assembleStagingDebug"]
    if not args.skip_verify and not run(verify, output, quiet=args.json):
        print(f"ERROR: {output} was created but does not build; see the output above.", file=sys.stderr)
        return 1

    if args.json:
        print(json.dumps(summary, indent=2))
        return 0
    print(f"""Created {args.project_name} at {output}

Next:
  1. cd {output} && git init && git add -A && git commit -m "Initial commit"
  2. Put your Firebase files in brand/assets/firebase/{{staging,production}}/ and run make brand-apply.
     A production release is blocked until you do.
  3. make gen-feature NAME=OrderHistory""")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
