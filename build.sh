#!/usr/bin/env bash
# Build reproduzível do NOVA GAME LAUNCHER sem Gradle:
# javac + aapt2 + d8 + zipalign + apksigner.
#
# Pré-requisitos (variáveis de ambiente ou ferramentas em ./tools):
#   JAVA_HOME     -> JDK 17 (ex.: Temurin)
#   ANDROID_JAR   -> .../platforms/android-34/android.jar
#   BUILD_TOOLS   -> pasta do build-tools 34 (aapt2, d8, zipalign, apksigner)
#
# Se ./tools existir com jdk-*/ , android-34/android.jar e android-14/
# (build-tools), o script detecta sozinho.
set -euo pipefail
cd "$(dirname "$0")"

# --- detectar ferramentas ---
if [ -z "${JAVA_HOME:-}" ]; then
  for d in tools/jdk-*; do [ -x "$d/bin/javac" ] && JAVA_HOME="$PWD/$d" && break; done
fi
if [ -z "${ANDROID_JAR:-}" ] && [ -f tools/android-34/android.jar ]; then
  ANDROID_JAR="$PWD/tools/android-34/android.jar"
fi
if [ -z "${BUILD_TOOLS:-}" ] && [ -x tools/android-14/aapt2 ]; then
  BUILD_TOOLS="$PWD/tools/android-14"
fi
: "${JAVA_HOME:?Defina JAVA_HOME (JDK 17)}"
: "${ANDROID_JAR:?Defina ANDROID_JAR (android-34/android.jar)}"
: "${BUILD_TOOLS:?Defina BUILD_TOOLS (pasta do build-tools 34)}"

JAVAC="$JAVA_HOME/bin/javac"
KEYTOOL="$JAVA_HOME/bin/keytool"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
OUT=build
rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/res-compiled"

echo "== aapt2 compile =="
"$BUILD_TOOLS/aapt2" compile --dir res -o "$OUT/res-compiled/res.zip"

echo "== aapt2 link =="
"$BUILD_TOOLS/aapt2" link \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  -o "$OUT/novapro-unsigned.apk" \
  "$OUT/res-compiled/res.zip"

echo "== javac =="
find src -name "*.java" > "$OUT/sources.txt"
"$JAVAC" -encoding UTF-8 -source 8 -target 8 \
  -cp "$ANDROID_JAR" \
  -d "$OUT/classes" @"$OUT/sources.txt"

echo "== d8 =="
"$BUILD_TOOLS/d8" --lib "$ANDROID_JAR" --min-api 26 \
  --output "$OUT" $(find "$OUT/classes" -name "*.class")

echo "== empacotar dex =="
cp "$OUT/novapro-unsigned.apk" "$OUT/novapro-with-dex.apk"
(cd "$OUT" && zip -q novapro-with-dex.apk classes.dex)

echo "== zipalign =="
"$BUILD_TOOLS/zipalign" -f 4 "$OUT/novapro-with-dex.apk" "$OUT/novapro-aligned.apk"

echo "== chave de assinatura (debug) =="
KEYSTORE="${KEYSTORE:-$PWD/debug.keystore}"
if [ ! -f "$KEYSTORE" ]; then
  "$KEYTOOL" -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias novapro-debug -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=NOVA Craft Debug, O=NOVA, C=BR"
fi

echo "== apksigner sign =="
"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" --ks-pass pass:android --key-pass pass:android \
  --out "$OUT/nova-launcher-pro.apk" "$OUT/novapro-aligned.apk"

echo "== apksigner verify =="
"$BUILD_TOOLS/apksigner" verify --verbose "$OUT/nova-launcher-pro.apk"

ls -lh "$OUT/nova-launcher-pro.apk"
echo "APK pronto: $OUT/nova-launcher-pro.apk"
