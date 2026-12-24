#!/usr/bin/env sh
# Installs the Android command-line tools and accepts the licences. Gradle downloads the platform and
# build tools it needs by itself after that.
set -eu
: "${ANDROID_HOME:?ANDROID_HOME is required}"

sdkmanager="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$sdkmanager" ]; then
  archive=$(mktemp)
  curl -fsSL -o "$archive" https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip
  mkdir -p "$ANDROID_HOME/cmdline-tools"
  unzip -q "$archive" -d "$ANDROID_HOME/cmdline-tools"
  mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
  rm "$archive"
fi
yes | "$sdkmanager" --licenses > /dev/null
