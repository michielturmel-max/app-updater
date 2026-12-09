#!/bin/bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
VERSION="${1:-}"

if [ -z "$VERSION" ]; then
  echo "gebruik: scripts/release.sh 1.0.1" >&2
  exit 1
fi

cd "$ROOT"
VERSION_CODE="${VERSION_CODE:-$(date +%s)}" VERSION_NAME="$VERSION" \
  docker run --rm --user "$(id -u):$(id -g)" -e HOME=/tmp \
  -e VERSION_CODE -e VERSION_NAME -v "$PWD:/work" android-news:build \
  bash /work/scripts/build-apk.sh

cp dist/updater.apk /tmp/updater.apk
gh release create "v$VERSION" "/tmp/updater.apk#updater.apk" \
  --title "v$VERSION" --notes "App Updater v$VERSION"
rm -f /tmp/updater.apk
