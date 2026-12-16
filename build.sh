#!/usr/bin/env bash
# Compile l'APK sans Gradle. Usage (Git Bash) : ./build.sh
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}"
BT="$SDK/build-tools/36.0.0"
JAR="$SDK/platforms/android-36/android.jar"

rm -rf build && mkdir -p build/gen build/classes build/dex

"$BT/aapt2.exe" compile --dir res -o build/res.zip
"$BT/aapt2.exe" link -I "$JAR" --manifest AndroidManifest.xml --java build/gen \
    -o build/unaligned.apk build/res.zip
javac --release 17 -encoding UTF-8 -classpath "$JAR" -d build/classes \
    $(find src build/gen -name '*.java')
"$BT/d8.bat" --min-api 34 --lib "$JAR" --output build/dex $(find build/classes -name '*.class')
(cd build/dex && jar uf ../unaligned.apk classes.dex)
"$BT/zipalign.exe" -f 4 build/unaligned.apk build/aligned.apk
"$BT/apksigner.bat" sign --ks "$HOME/.android/debug.keystore" --ks-pass pass:android \
    --out build/ecran-allume.apk build/aligned.apk
echo "OK : build/ecran-allume.apk"
