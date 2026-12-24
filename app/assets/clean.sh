#!/system/bin/sh
# Clean known temporary-root leftovers from /data/local/tmp.
# With the --deep argument (and root available) it also removes KernelSU /
# SukiSU leftovers under /data/adb: ksud, ksu/, modules_update and ksu-family
# module entries. APatch (/data/adb/ap) and personal files are never touched.
# Keeps the current boot's safety markers so cleanup cannot enable a second
# exploit attempt in the same boot.
TMP=/data/local/tmp
DEEP=0
[ "$1" = "--deep" ] && DEEP=1
BOOT=$(cat /proc/sys/kernel/random/boot_id 2>/dev/null)
KEEP="$TMP/.rootclean_keep_$$"
mkdir -p "$KEEP" 2>/dev/null

keep_current() {
    [ -f "$1" ] || return 0
    v=$(cat "$1" 2>/dev/null)
    [ -n "$BOOT" ] && [ "$v" = "$BOOT" ] || return 0
    cp "$1" "$KEEP/$2" 2>/dev/null
}
keep_current "$TMP/cve99491/PARKED" PARKED
keep_current "$TMP/cve99491/exp.bootid" exp.bootid
keep_current "$TMP/.magicroot-98260-parked" magic-parked

for p in \
    "$TMP/cve99491" \
    "$TMP/honor125" \
    "$TMP/exp125" \
    "$TMP/ko_syms-125.txt" \
    "$TMP/ksu-template-125.ko" \
    "$TMP/ksu-patched-125.ko" \
    "$TMP/cve53361" \
    "$TMP/cve53361-post.sh" \
    "$TMP/cve53361-test" \
    "$TMP/cve53361_engine" \
    "$TMP/cve53361_options" \
    "$TMP/cve53361segK" \
    "$TMP/ksu_chain.sh" \
    "$TMP/hb-manager.ko" \
    "$TMP/hb-manager-patched.ko" \
    "$TMP/ko_patch" \
    "$TMP/ksu-32767.ko" \
    "$TMP/ksud-cleanroom" \
    "$TMP/syms_kernel.txt" \
    "$TMP/uaf_progress" \
    "$TMP/mt_h.txt" \
    "$TMP/ui.xml" \
    "$TMP/credinfo" \
    "$TMP/cve53361.done" \
    "$TMP/magic" \
    "$TMP/magic61" \
    "$TMP/timeroot" \
    "$TMP/.trprofile" \
    "$TMP/.magicroot-98260-parked" \
    "$TMP/ksu-a13.ko" \
    "$TMP/ksu-patched.ko" \
    "$TMP/maplog.txt" \
    "$TMP/HyperBreak" \
    "$TMP/cleanroom.log" \
    "$TMP/cleanroom.profile" \
    "$TMP/maplesu-recovery.sh" \
    "$TMP/wacom-99491" ; do
    rm -rf "$p" 2>/dev/null
done
rm -rf "$TMP"/honor-run-* 2>/dev/null
rm -f "$TMP"/credchild_* "$TMP"/execprobe_* 2>/dev/null

# Root-owned leftovers (boot image dumps, exploit job logs, extracted device
# images, /data/adb entries) can only be removed while root is available.
SU_BIN=""
command -v su >/dev/null 2>&1 && SU_BIN=su
[ -z "$SU_BIN" ] && [ -x /data/adb/ksu/bin/su ] && SU_BIN=/data/adb/ksu/bin/su
[ -z "$SU_BIN" ] && [ -x /system/bin/su ] && SU_BIN=/system/bin/su

ROOT_LEFT=""
deep_clean() {
    $SU_BIN -c "rm -rf /data/adb/ksu /data/adb/ksud /data/adb/modules_update \
        /data/adb/modules/*kernelsu* /data/adb/modules/*sukisu* \
        /data/adb/modules/*ksu* \
        /data/local/tmp/eta /data/local/tmp/device-images-6.12.81" >/dev/null 2>&1
}

if [ -n "$SU_BIN" ]; then
    $SU_BIN -c 'rm -f /data/local/tmp/boot_b.img /data/local/tmp/init_boot_b.img /data/local/tmp/vendor_boot_b.img /data/local/tmp/kernel_b.bin /data/local/tmp/ramdisk_b.trim.lz4' >/dev/null 2>&1
    if [ "$DEEP" = "1" ]; then
        deep_clean
    fi
fi
rm -f "$TMP/boot_b.img" "$TMP/init_boot_b.img" "$TMP/vendor_boot_b.img" \
      "$TMP/kernel_b.bin" "$TMP/ramdisk_b.trim.lz4" 2>/dev/null

mkdir -p "$TMP/cve99491" 2>/dev/null
[ -f "$KEEP/PARKED" ] && cp "$KEEP/PARKED" "$TMP/cve99491/PARKED" 2>/dev/null
[ -f "$KEEP/exp.bootid" ] && cp "$KEEP/exp.bootid" "$TMP/cve99491/exp.bootid" 2>/dev/null
[ -f "$KEEP/magic-parked" ] && cp "$KEEP/magic-parked" "$TMP/.magicroot-98260-parked" 2>/dev/null
rm -rf "$KEEP" 2>/dev/null

echo "CLEAN_DONE"
if [ "$DEEP" = "1" ]; then
    LEFT=0
    for p in /data/adb/ksu /data/adb/ksud /data/local/tmp/eta \
             /data/local/tmp/device-images-6.12.81; do
        [ -e "$p" ] && LEFT=1
    done
    if [ -z "$SU_BIN" ]; then
        echo "DEEP_NEED_ROOT"
    elif [ "$LEFT" = "1" ]; then
        echo "DEEP_LEFT"
    else
        echo "DEEP_DONE"
    fi
fi
for f in /data/local/tmp/boot_b.img /data/local/tmp/init_boot_b.img \
         /data/local/tmp/vendor_boot_b.img /data/local/tmp/kernel_b.bin \
         /data/local/tmp/ramdisk_b.trim.lz4 /data/local/tmp/eta \
         /data/local/tmp/device-images-6.12.81; do
    [ -e "$f" ] && echo "ROOT_ONLY_LEFT:$f"
done
exit 0
