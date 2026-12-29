#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"

# Set these in your environment before running. No secrets are stored in this repo.
: "${JAVA_HOME:?Set JAVA_HOME to your JDK path}"
: "${ANDROID_SDK:?Set ANDROID_SDK to your Android SDK path}"
: "${KEYSTORE:?Set KEYSTORE to your signing keystore path}"
: "${KEY_ALIAS:?Set KEY_ALIAS to your key alias}"
: "${KEYSTORE_PASSWORD:?Set KEYSTORE_PASSWORD in your environment}"

export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_SDK/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_SDK/platforms/android-34/android.jar"
OUT="$PWD/build/CurrencyWidget.apk"

mkdir -p build/classes build/dex build/gen
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" --manifest AndroidManifest.xml --java build/gen build/res.zip
find src build/gen -name '*.java' > build/sources.txt
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -classpath "$ANDROID_JAR" -d build/classes @build/sources.txt
"$BT/d8" --release --lib "$ANDROID_JAR" --output build/dex $(find build/classes -name '*.class')
cp build/unsigned.apk build/with-dex.apk
(cd build/dex && zip -q ../with-dex.apk classes.dex)
"$BT/zipalign" -f -p 4 build/with-dex.apk build/aligned.apk
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" --ks-pass "pass:$KEYSTORE_PASSWORD" --key-pass "pass:$KEYSTORE_PASSWORD" --out "$OUT" build/aligned.apk
"$BT/apksigner" verify --verbose "$OUT"
"$BT/aapt2" dump badging "$OUT"
"$BT/aapt2" dump permissions "$OUT"
ls -lh "$OUT"
