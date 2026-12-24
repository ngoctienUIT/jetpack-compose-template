#!/usr/bin/env sh
# Replays what a team does with this template: create a project, clone it, add a feature, then build
# and test the clone. The clone matters: it only contains what was committed.
set -eu

root=$(cd "$(dirname "$0")/../.." && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
label="Tom & Jerry's Cửa hàng"

# A package that sorts after androidx/dagger/kotlinx, a hyphen, and a name full of special characters.
python3 "$root/scripts/create_project.py" \
  --project-name smoke-shop \
  --package vn.smoke.shop \
  --app-name "$label" \
  --staging-app-name "$label" \
  --staging-api-url https://staging-api.example.com \
  --production-api-url https://api.example.com \
  --primary-color "#C62828" \
  --primary-dark-color "#8E0000" \
  --output "$work/smoke-shop" \
  --skip-verify

cd "$work/smoke-shop"
git init -q
git add -A
# Background maintenance would move objects while the clone below copies them.
git -c maintenance.auto=false -c user.name=smoke -c user.email=smoke@example.com commit -qm "Initial commit"
git clone -q "$work/smoke-shop" "$work/clone"
[ -n "${ANDROID_HOME:-}" ] || cp local.properties "$work/clone/"

cd "$work/clone"
make gen-feature NAME=OrderHistory
make verify

# With signing in place the check must pass, also with Gradle's configuration cache.
touch secrets/smoke.jks
printf 'storeFile=secrets/smoke.jks\nstorePassword=x\nkeyAlias=x\nkeyPassword=x\n' > secrets/signing.properties
./gradlew :app:validateProductionSigning
# No route to a release may skip the two checks, whichever task a person or plugin starts from.
for task in installProductionRelease signProductionReleaseBundle; do
  plan=$(./gradlew ":app:$task" --dry-run)
  for check in validateProductionFirebase validateProductionSigning; do
    printf '%s\n' "$plan" | grep -q ":app:$check " || {
      echo "ERROR: $task does not run $check" >&2
      exit 1
    }
  done
done
if ./gradlew :app:validateProductionFirebase; then
  echo "ERROR: a production release must be blocked while Firebase is a placeholder" >&2
  exit 1
fi

sdk=${ANDROID_HOME:-$(sed -n 's/^sdk\.dir=//p' local.properties)}
aapt2=$(ls "$sdk"/build-tools/*/aapt2 | tail -n 1)
badging=$("$aapt2" dump badging app/build/outputs/apk/staging/debug/app-staging-debug.apk)
for locale in "" "-vi"; do
  printf '%s\n' "$badging" | grep -qF "application-label$locale:'$label'" || {
    echo "ERROR: wrong app name; expected $label" >&2
    printf '%s\n' "$badging" | grep application-label >&2
    exit 1
  }
done
echo "Smoke test passed."
