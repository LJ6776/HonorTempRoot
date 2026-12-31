#!/system/bin/sh
# Extract ONLY the selected manager's ksud from its installed APK.
# usage: extract_manager_ksud.sh <manager-package> <output-file>
MGR=${1:?usage: extract_manager_ksud.sh <package> <output-file>}
OUT=${2:?usage: extract_manager_ksud.sh <package> <output-file>}
APK=$(pm path "$MGR" 2>/dev/null | sed -n 's/^package://p' | head -1)
[ -n "$APK" ] && [ -f "$APK" ] || { echo "ERR=manager-apk:$MGR"; exit 2; }
TMP="${OUT}.probe.$$"
rm -f "$OUT" "$TMP" 2>/dev/null
unzip -p "$APK" "lib/arm64-v8a/libksud.so" > "$OUT" 2>/dev/null
if [ ! -s "$OUT" ]; then
    NAME=""
    for e in $(unzip -l "$APK" 2>/dev/null | grep -oE "lib/arm64-v8a/[^ ]+\\.so"); do
        unzip -p "$APK" "$e" > "$TMP" 2>/dev/null || continue
        [ -s "$TMP" ] || continue
        chmod 755 "$TMP" 2>/dev/null
        V=$("$TMP" --version 2>/dev/null | head -1)
        case "$V" in *ksud*) NAME=$e; break ;; esac
        SZ=$(wc -c < "$TMP" 2>/dev/null | tr -d ' ')
        if [ "${SZ:-0}" -gt 1000000 ] 2>/dev/null && grep -q 'late-load' "$TMP" 2>/dev/null; then
            NAME=$e
            break
        fi
    done
    rm -f "$TMP" 2>/dev/null
    [ -n "$NAME" ] || { echo "ERR=no-ksud:$MGR"; exit 3; }
    unzip -p "$APK" "$NAME" > "$OUT" 2>/dev/null
fi
[ -s "$OUT" ] || { echo "ERR=ksud-extract:$MGR"; exit 4; }
chmod 755 "$OUT" 2>/dev/null
V=$("$OUT" --version 2>/dev/null | head -1)
echo "KSUD_OK manager=$MGR version=$V"
exit 0
