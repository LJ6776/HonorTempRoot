#!/bin/bash
set -euo pipefail
P=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_SDK_ROOT:-/opt/android-sdk}
BT="$SDK/build-tools/34.0.0"
PLAT="$SDK/platforms/android-34/android.jar"
APP="$P/app"
ASSETS="$APP/assets"
OUT="$P/out"
KS="$P/app.keystore"
PKG_NAME=$(grep -m1 -o 'package="[^"]*"' "$APP/AndroidManifest.xml" | sed 's/package="//;s/"//')
if [ "$PKG_NAME" != "com.aap.temproot" ]; then
  echo "APK package name is fixed to com.aap.temproot; refusing: $PKG_NAME" >&2
  exit 1
fi
ADB_CP=$(printf '%s:' "$P"/libs/adb/*.jar); ADB_CP=${ADB_CP%:}

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/stub" "$OUT/dexapp"

echo "[1] compile Shizuku API stub (compile-time only)"
javac -source 8 -target 8 -nowarn -Xlint:-options \
  -bootclasspath "$PLAT" -d "$OUT/stub" \
  $(find "$P/stub" -name '*.java')

echo "[1.5] upload tokens (build-only, never committed)"
mkdir -p "$OUT/gen/com/aap/temproot"
GH_T=${GITHUB_UPLOAD_TOKEN:-}; GY_T=${GITEE_UPLOAD_TOKEN:-}
if [ -f "$P/secrets/github_upload_token" ]; then
  GH_T=$(tr -d '\r\n ' < "$P/secrets/github_upload_token")
fi
if [ -f "$P/secrets/gitee_upload_token" ]; then
  GY_T=$(tr -d '\r\n ' < "$P/secrets/gitee_upload_token")
fi
cat > "$OUT/gen/com/aap/temproot/UploadTokens.java" <<EOF
package com.aap.temproot;
final class UploadTokens {
    static final String GITHUB_TOKEN = "$GH_T";
    static final String GITEE_TOKEN = "$GY_T";
    static final String GITHUB_REPO = "LJ6776/HonorTempRoot";
    static final String GITEE_REPO = "LJ67/HonorTempRoot";
    private UploadTokens() {}
}
EOF

echo "[2] compile app"
javac -source 8 -target 8 -nowarn -Xlint:-options \
  -bootclasspath "$PLAT" -classpath "$OUT/stub:$ADB_CP" -d "$OUT/classes" \
  $(find "$APP/src" -name '*.java') $(find "$OUT/gen" -name '*.java')

echo "[3] d8 app classes"
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
  --min-api 31 --output "$OUT/dexapp" --lib "$PLAT" \
  $(find "$OUT/classes" -name '*.class') "$P"/libs/adb/*.jar

echo "[4] aapt2 compile + link"
aapt2 compile --dir "$APP/res" -o "$OUT/res.zip"
aapt2 link -o "$OUT/base.apk" -I "$PLAT" \
  --manifest "$APP/AndroidManifest.xml" \
  --min-sdk-version 31 --target-sdk-version 34 \
  -R "$OUT/res.zip" \
  -A "$ASSETS" --auto-add-overlay

echo "[5] merge dex + assets"
cd "$OUT"
rm -rf apkdir
unzip -o -q base.apk -d apkdir
cp dexapp/classes.dex apkdir/classes.dex
cp "$P/libs/shizuku-api.dex" apkdir/classes2.dex
cp "$P/libs/shizuku-provider.dex" apkdir/classes3.dex
mkdir -p apkdir/lib/arm64-v8a
cp "$P/libs/adb/libspake2.so" apkdir/lib/arm64-v8a/libspake2.so
cp "$P/libs/adb/libconscrypt_jni.so" apkdir/lib/arm64-v8a/libconscrypt_jni.so
python3 "$P/pack.py" "$OUT/apkdir" "$OUT/unsigned.apk"

echo "[6] zipalign + sign"
zipalign -f 4 unsigned.apk aligned.apk
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias app -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass 123456 -keypass 123456 \
    -dname "CN=AAP-AN00 Root99491" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:123456 --key-pass pass:123456 \
  --out "$OUT/荣耀临时 root 工具.apk" aligned.apk
"$BT/apksigner" verify --verbose "$OUT/荣耀临时 root 工具.apk" | grep -E 'Verifies|Verified using' | head -5
ls -lh "$OUT/荣耀临时 root 工具.apk"
