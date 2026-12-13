#!/bin/bash
# Build manual do p3TV (sem Gradle): aapt2 + javac + d8 + zipalign + apksigner.
# Funciona local e no GitHub Actions. Variáveis que você pode ajustar:
#   ANDROID_HOME  pasta do Android SDK (padrão: $HOME/Android/Sdk)
#   BT            pasta das build-tools 35 (padrão: $ANDROID_HOME/build-tools/35.0.0)
#   ANDROID_JAR   android.jar da API 35
#   KEYSTORE      arquivo .keystore de assinatura (padrão: ~/.android/debug.keystore)
#   KEY_ALIAS, KEYSTORE_PASSWORD, KEY_PASSWORD
set -eo pipefail
ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
BT="${BT:-$ANDROID_HOME/build-tools/35.0.0}"
ANDROID_JAR="${ANDROID_JAR:-$ANDROID_HOME/platforms/android-35/android.jar}"
KEYSTORE="${KEYSTORE:-$HOME/.android/debug.keystore}"
KEY_ALIAS="${KEY_ALIAS:-androiddebugkey}"
KEYSTORE_PASSWORD="${KEYSTORE_PASSWORD:-android}"
KEY_PASSWORD="${KEY_PASSWORD:-android}"
cd "$(dirname "$0")"
# Ícones/banner/logo ficam em base64 no repositório; decodifica se faltarem.
if [ -d assets-base64 ]; then
  find assets-base64 -name '*.b64' | while read -r b; do
    out="${b#assets-base64/}"; out="${out%.b64}"
    if [ ! -f "$out" ]; then mkdir -p "$(dirname "$out")"; base64 -d "$b" > "$out"; fi
  done
fi
# Playlist embutida (fallback offline): baixa a lista pública se não existir.
if [ ! -f app/src/main/assets/playlist.m3u8 ]; then
  mkdir -p app/src/main/assets
  curl -fsSL https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8 \
    -o app/src/main/assets/playlist.m3u8
fi
rm -rf build && mkdir -p build/compiled_res build/gen build/classes build/dex

"$BT/aapt2" compile --dir app/src/main/res -o build/compiled_res.zip
"$BT/aapt2" link -o build/p3tv-unsigned.apk \
  -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  -A app/src/main/assets \
  --java build/gen \
  --min-sdk-version 21 --target-sdk-version 35 \
  --version-code 5 --version-name 3.2 \
  build/compiled_res.zip

find app/src/main/java build/gen -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d build/classes @build/sources.txt 2>&1 | grep -v 'bootstrap class path' || true

"$BT/d8" --lib "$ANDROID_JAR" --min-api 21 --output build/dex \
  $(find build/classes -name '*.class')

cd build/dex && zip -q ../p3tv-unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 build/p3tv-unsigned.apk build/p3tv-aligned.apk
"$BT/apksigner" sign \
  --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KEYSTORE_PASSWORD" --key-pass "pass:$KEY_PASSWORD" \
  --out p3tv.apk build/p3tv-aligned.apk
"$BT/apksigner" verify --print-certs p3tv.apk | head -3
ls -lh p3tv.apk
