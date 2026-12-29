#!/bin/bash
# Needs: javac, aapt, dalvik-exchange, zipalign, apksigner, android-sdk-platform-23 (Ubuntu packages).
set -e
cd "$(dirname "$0")"
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf build/gen build/classes build/*.apk build/classes.dex
mkdir -p build/gen build/classes
aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -I $JAR
javac -Xlint:-options -source 8 -target 8 -bootclasspath $JAR -classpath $JAR -d build/classes $(find src build/gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=14 --output=build/classes.dex build/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I $JAR -F build/unaligned.apk
(cd build && aapt add unaligned.apk classes.dex >/dev/null)
zipalign -f 4 build/unaligned.apk build/aligned.apk
[ -f release.keystore ] || keytool -genkeypair -keystore release.keystore -alias pip -storepass pipmaker -keypass pipmaker \
    -keyalg RSA -keysize 2048 -sigalg SHA1withRSA -validity 10950 -dname "CN=Pip Maker"
apksigner sign --ks release.keystore --ks-pass pass:pipmaker --min-sdk-version 14 --out build/PipMaker.apk build/aligned.apk
