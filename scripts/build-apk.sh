#!/bin/bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APP="$ROOT/app/src/main"
OUT="$ROOT/build"
DIST="$ROOT/dist"
SDK="${ANDROID_HOME:-/opt/android-sdk}"
BT="$SDK/build-tools/35.0.0"
PLATFORM="$SDK/platforms/android-35"
KEY="$ROOT/debug.keystore"

[ -d "$BT" ] || { echo "geen build-tools in $BT"; exit 1; }

rm -rf "$OUT"
mkdir -p "$OUT"/{gen,classes,dex,apk} "$DIST"

"$BT/aapt2" compile --dir "$APP/res" -o "$OUT/gen/res.zip"

"$BT/aapt2" link -o "$OUT/apk/base.apk" \
  -I "$PLATFORM/android.jar" \
  --manifest "$APP/AndroidManifest.xml" \
  --java "$OUT/gen" \
  --min-sdk-version 26 --target-sdk-version 35 \
  --version-code "${VERSION_CODE:-1}" --version-name "${VERSION_NAME:-1.0.0}" \
  "$OUT/gen/res.zip"

find "$APP/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -classpath "$PLATFORM/android.jar" -d "$OUT/classes" \
  -encoding UTF-8 -nowarn @"$OUT/sources.txt"

find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$BT/d8" --release --min-api 26 --lib "$PLATFORM/android.jar" \
  --output "$OUT/dex" @"$OUT/classes.txt"

cp "$OUT/dex/classes.dex" "$OUT/apk/classes.dex"
cd "$OUT/apk"
"$BT/aapt" add -f base.apk classes.dex >/dev/null
rm -f classes.dex
"$BT/zipalign" -f 4 base.apk base-aligned.apk

if [ ! -f "$KEY" ]; then
  keytool -genkeypair -v -keystore "$KEY" \
    -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=App Updater, OU=Dev, O=michiel, C=NL" >/dev/null
fi

"$BT/apksigner" sign \
  --ks "$KEY" --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey \
  --min-sdk-version 26 \
  --out "$DIST/updater.apk" base-aligned.apk

"$BT/apksigner" verify --print-certs "$DIST/updater.apk" | head -3
ls -l "$DIST/updater.apk"
