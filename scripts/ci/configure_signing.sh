#!/usr/bin/env sh
set -eu

: "${RELEASE_KEYSTORE_BASE64:?RELEASE_KEYSTORE_BASE64 is required}"
: "${RELEASE_STORE_PASSWORD:?RELEASE_STORE_PASSWORD is required}"
: "${RELEASE_KEY_ALIAS:?RELEASE_KEY_ALIAS is required}"
: "${RELEASE_KEY_PASSWORD:?RELEASE_KEY_PASSWORD is required}"

mkdir -p secrets
printf '%s' "$RELEASE_KEYSTORE_BASE64" | base64 --decode > secrets/release.keystore
{
  printf 'storeFile=secrets/release.keystore\n'
  printf 'storePassword=%s\n' "$RELEASE_STORE_PASSWORD"
  printf 'keyAlias=%s\n' "$RELEASE_KEY_ALIAS"
  printf 'keyPassword=%s\n' "$RELEASE_KEY_PASSWORD"
} > secrets/signing.properties
