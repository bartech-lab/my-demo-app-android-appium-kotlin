#!/usr/bin/env bash
# Downloads the pinned release of the app under test and verifies its checksum.
# The APK is not committed: the app repository has no licence file.
# The code knows only the stable name apps/my-demo-app.apk; the version is set here and in the README's manual steps.
set -euo pipefail

VERSION="2.3.0"
FILE="mda-${VERSION}-27.apk"
SHA256="bd3a3d6f2d50e076b2701ed2cc6a0ca82157b40a7033cf5be9f5d084b6591ec8"
URL="https://github.com/saucelabs/my-demo-app-android/releases/download/${VERSION}/${FILE}"

cd "$(dirname "$0")/.."
mkdir -p apps
target="apps/my-demo-app.apk"

sha256_of() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$1" | cut -d' ' -f1
  else
    shasum -a 256 "$1" | cut -d' ' -f1
  fi
}

if [[ ! -f "${target}" || "$(sha256_of "${target}")" != "${SHA256}" ]]; then
  echo "Downloading ${URL}"
  curl --fail --location --silent --show-error --output "${target}.part" "${URL}"
  mv "${target}.part" "${target}"
fi

actual="$(sha256_of "${target}")"
if [[ "${actual}" != "${SHA256}" ]]; then
  rm -f "${target}"
  echo "Checksum mismatch for ${URL}: expected ${SHA256}, got ${actual}. The file was removed." >&2
  exit 1
fi
echo "OK ${target} (My Demo App ${VERSION})"
