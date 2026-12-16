#!/usr/bin/env bash
# Direct USB-ADB temporary root for HONOR WIN (AAP-AN00).
# Runs on a computer and does NOT need Shizuku or the phone app.
set -u

HERE="$(cd "$(dirname "$0")" && pwd)"
PAYLOAD="$HERE/payload"
ADB="${ADB:-adb}"
WORK="/data/local/tmp/cve99491"
REL="6.12.58-android16-6-g142ddad31e60-abogki576095858-4k"
KERNELS_98260=(
  "$REL"
  "6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k"
  "6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k"
)
SERIAL=""
MANAGER="kernelsu"
CHAIN="99491"
INITIAL_ARGS=$#

usage() {
  cat <<'EOF'
用法:
  ./usb_root.sh [--serial 设备序列号] [--manager kernelsu|ksunext|sukisu|nova]
                [--chain 99491|98260|53361]

漏洞链:
  99491  主链 · 已验证 · 内核 6.12.58
  98260  实验备用 · 内核 6.12.58 / 6.12.38
  53361  实验备用 · 仅内核 6.12.58

默认:
  漏洞链 99491，管理器 kernelsu（KernelSU 官方）

管理器:
  kernelsu : me.weishu.kernelsu
  ksunext  : com.rifsxd.ksunext
  sukisu   : com.sukisu.ultra
  nova     : com.sukisu.nova
  98260 / 53361 备用链仅支持 kernelsu 官方管理器。

要求:
  - 电脑已安装 adb 并在 PATH 中
  - 手机已开启 USB 调试并授权电脑
  - 手机已安装对应管理器
EOF
}

die() {
  echo "错误: $*" >&2
  exit 1
}

while [ $# -gt 0 ]; do
  case "$1" in
    --serial|-s)
      [ $# -ge 2 ] || die "--serial 需要设备序列号"
      SERIAL="$2"
      shift 2
      ;;
    --manager|-m)
      [ $# -ge 2 ] || die "--manager 需要管理器名称"
      MANAGER="$2"
      shift 2
      ;;
    --chain|-c)
      [ $# -ge 2 ] || die "--chain 需要漏洞链编号"
      CHAIN="$2"
      shift 2
      ;;
    --help|-h)
      usage
      exit 0
      ;;
    *)
      die "未知参数: $1（使用 --help 查看用法）"
      ;;
  esac
done

if [ "$INITIAL_ARGS" -eq 0 ] && [ -t 0 ]; then
  echo
  echo "荣耀临时 root 工具 · USB 调试电脑版"
  echo "=============================================="
  echo "  1. CVE-2026-99491  主链 · 已验证 · 6.12.58"
  echo "  2. CVE-2026-98260  实验备用 · 6.12.58 / 6.12.38"
  echo "  3. CVE-2026-53361  实验备用 · 6.12.58"
  echo
  read -r -p "请选择漏洞链 [1/2/3，默认 1]: " choice || true
  case "${choice:-1}" in
    1|99491|cve99491) CHAIN="99491" ;;
    2|98260|cve98260) CHAIN="98260" ;;
    3|53361|cve53361) CHAIN="53361" ;;
    *) die "无效选择: $choice" ;;
  esac
  echo "已选择 CVE-2026-$CHAIN；管理器使用 KernelSU 官方（可用 --manager 切换）。"
  echo
fi

case "$CHAIN" in
  99491|cve99491) CHAIN="99491" ;;
  98260|cve98260) CHAIN="98260" ;;
  53361|cve53361) CHAIN="53361" ;;
  *) die "不支持的漏洞链: $CHAIN（可用: 99491, 98260, 53361）" ;;
esac

case "$MANAGER" in
  kernelsu) PKG="me.weishu.kernelsu"; FLAVOR="kernelsu"; LABEL="KernelSU" ;;
  ksunext)  PKG="com.rifsxd.ksunext"; FLAVOR="next"; LABEL="KernelSU Next" ;;
  sukisu)   PKG="com.sukisu.ultra"; FLAVOR="sukisu"; LABEL="SukiSU Ultra" ;;
  nova)     PKG="com.sukisu.nova"; FLAVOR="nova"; LABEL="SukiSU Nova" ;;
  *) die "不支持的管理器: $MANAGER（可用: kernelsu, ksunext, sukisu, nova）" ;;
esac

if [ "$CHAIN" != "99491" ] && [ "$MANAGER" != "kernelsu" ]; then
  die "CVE-2026-$CHAIN 备用链仅支持 KernelSU 官方管理器（kernelsu）。"
fi

case "$CHAIN" in
  99491)
    CHAIN_DIR="$PAYLOAD"
    BASE_FILES=(exp ksud kernelsu.ko profile.json extract_manager.sh)
    ;;
  98260)
    CHAIN_DIR="$PAYLOAD/cve98260"
    BASE_FILES=(run.sh root_stage.sh magicroot libmagicroot.so clean.sh)
    ;;
  53361)
    CHAIN_DIR="$PAYLOAD/cve53361"
    BASE_FILES=(cve53361 ksu_chain.sh cve53361-post.sh hb-manager.ko
                ko_patch ksud-cleanroom syms_kernel.txt run_53361.sh)
    ;;
esac

command -v "$ADB" >/dev/null 2>&1 || die "找不到 adb。请安装 Android platform-tools，并把 adb 加入 PATH。"

for f in "${BASE_FILES[@]}"; do
  [ -f "$CHAIN_DIR/$f" ] || die "payload 缺少 $f。请完整解压本文件夹。"
done

if [ -z "$SERIAL" ]; then
  all_devices=()
  usb_devices=()
  while IFS=$'\t' read -r serial state rest; do
    state="${state%$'\r'}"
    if [ "$state" = "device" ]; then
      all_devices+=("$serial")
      case "$serial" in
        *:*|*_adb-tls-connect*) ;;
        *) usb_devices+=("$serial") ;;
      esac
    fi
  done < <("$ADB" devices 2>/dev/null)

  if [ "${#usb_devices[@]}" -eq 1 ]; then
    SERIAL="${usb_devices[0]}"
  elif [ "${#all_devices[@]}" -eq 1 ]; then
    SERIAL="${all_devices[0]}"
  else
    echo "未检测到唯一的 USB 调试设备。当前设备列表:" >&2
    "$ADB" devices >&2
    echo "请连接并授权 USB 调试，或用 --serial 指定设备。" >&2
    exit 1
  fi
fi

STATE=$("$ADB" -s "$SERIAL" get-state 2>&1 | tr -d '\r' | head -n 1)
[ "$STATE" = "device" ] || die "ADB 设备 $SERIAL 当前状态为 '$STATE'。请确认 USB 调试已开启并允许调试。"

run_shell() {
  "$ADB" -s "$SERIAL" shell "$1" 2>&1 | tr -d '\r'
}
run_shell_line() {
  run_shell "$1" | head -n 1 | tr -d ' \t'
}

MODEL=$(run_shell_line "getprop ro.product.model")
KERNEL=$(run_shell_line "uname -r")
echo "ADB 设备: $SERIAL"
echo "设备型号: $MODEL"
echo "内核版本: ${KERNEL%%-*}"
echo "漏洞链: CVE-2026-$CHAIN"

case "$CHAIN" in
  99491|53361)
    [ "$KERNEL" = "$REL" ] || die "CVE-2026-$CHAIN 仅支持内核 6.12.58"
    ;;
  98260)
    kernel_ok=0
    for k in "${KERNELS_98260[@]}"; do
      if [ "$KERNEL" = "$k" ]; then
        kernel_ok=1
        break
      fi
    done
    [ "$kernel_ok" = "1" ] || die "CVE-2026-98260 仅支持内核 6.12.58 / 6.12.38"
    ;;
esac

if [ "$CHAIN" = "98260" ]; then
  SYMS="ko-syms-$KERNEL.txt"
  [ -f "$CHAIN_DIR/$SYMS" ] || die "payload 缺少当前内核符号表: $SYMS"
elif [ "$CHAIN" = "99491" ]; then
  SYMS="ko-syms-$REL.txt"
  [ -f "$CHAIN_DIR/$SYMS" ] || die "payload 缺少 6.12.58 符号表"
fi

MODS=$(run_shell "grep '^kernelsu ' /proc/modules 2>/dev/null")
if [ -n "$MODS" ]; then
  echo "检测到 KernelSU 内核模块已加载。"
  echo "如果手机弹出 KernelSU 授权，请允许。"
  SU=$(run_shell "su -c id 2>&1")
  echo "$SU"
  case "$SU" in
    *"uid=0"*)
      echo "当前已经是临时 root（本次开机有效），不需要重复执行。"
      exit 0
      ;;
  esac
  die "KernelSU 模块已加载但 su 不可用，请重启手机后再试。"
fi

BOOT_ID=$(run_shell_line "cat /proc/sys/kernel/random/boot_id 2>/dev/null")
PARKED=$(run_shell_line "cat $WORK/PARKED 2>/dev/null")
if [ -n "$BOOT_ID" ] && [ "$BOOT_ID" = "$PARKED" ]; then
  die "当前开机周期存在 PARKED 标记。必须完整重启手机并等待至少 5 分钟后再试。"
fi
if [ "$CHAIN" = "98260" ]; then
  PARKED2=$(run_shell_line "cat /data/local/tmp/cve98260/PARKED 2>/dev/null")
  if [ -n "$BOOT_ID" ] && [ "$BOOT_ID" = "$PARKED2" ]; then
    die "98260 在当前开机周期留下了 PARKED 标记。必须完整重启手机后再试。"
  fi
fi
RAN=$(run_shell_line "cat $WORK/exp.bootid 2>/dev/null")
if [ -n "$BOOT_ID" ] && [ "$BOOT_ID" = "$RAN" ]; then
  die "本次开机已经运行过一次提权。请重启手机并等待至少 5 分钟后再试。"
fi

if [ "$CHAIN" != "99491" ]; then
  PKG="me.weishu.kernelsu"
  LABEL="KernelSU"
  FLAVOR="kernelsu"
fi

PKG_PATH=$(run_shell "pm path $PKG 2>/dev/null" | sed -n 's/^package://p' | head -n 1)
[ -n "$PKG_PATH" ] || die "手机上未安装所选管理器 $LABEL ($PKG)。请先安装，或换用 --manager kernelsu。"
echo "管理器: $LABEL ($PKG)"

UP=$(run_shell_line "cut -d. -f1 /proc/uptime 2>/dev/null")
if [[ "$UP" =~ ^[0-9]+$ ]]; then
  echo "已开机: $UP 秒"
  if [ "$UP" -lt 300 ]; then
    REMAIN=$((300 - UP))
    echo "开机不足 5 分钟，等待 $REMAIN 秒后自动继续（Ctrl+C 可取消）..."
    while [ "$REMAIN" -gt 0 ]; do
      printf '\r等待中... %s 秒' "$REMAIN"
      sleep 1
      REMAIN=$((REMAIN - 1))
    done
    printf '\n'
  fi
else
  echo "[!] 未读取到开机时间，继续执行。"
fi
if [[ "$UP" =~ ^[0-9]+$ ]] && [ "$UP" -gt 900 ]; then
  die "本次开机已经运行 $UP 秒，超过 15 分钟。请重启手机，开机后等待至少 5 分钟并在 15 分钟内再试。"
fi

if [ "$CHAIN" != "99491" ]; then
  run_shell "mkdir -p $WORK && printf '%s\\n' '$BOOT_ID' > $WORK/exp.bootid" >/dev/null
fi

echo
echo "部署 CVE-2026-$CHAIN payload ..."
case "$CHAIN" in
  99491)
    run_shell "mkdir -p $WORK; rm -rf $WORK/cache; rm -f $WORK/exp $WORK/kernelsu.ko $WORK/ksud $WORK/profile.json $WORK/extract_manager.sh $WORK/$SYMS $WORK/ksu-patched.ko $WORK/ksu-patched2.ko" >/dev/null
    for f in "${BASE_FILES[@]}" "$SYMS"; do
      echo "  push $f"
      "$ADB" -s "$SERIAL" push "$CHAIN_DIR/$f" "$WORK/$f" >/dev/null || die "adb push 失败: $f"
    done
    run_shell "chmod 755 $WORK/exp $WORK/ksud" >/dev/null

    if [ "$MANAGER" = "kernelsu" ]; then
      KSUD="$WORK/ksud"
      KO="$WORK/kernelsu.ko"
      echo "使用内置 KernelSU 官方 ksud/LKM。"
    else
      echo "从管理器安装包中提取 ksud/LKM..."
      EX=$(run_shell "sh $WORK/extract_manager.sh $PKG $WORK 2>&1")
      echo "$EX"
      case "$EX" in
        *MGR_OK*) ;;
        *) die "管理器载荷提取失败。请确认管理器已安装，或改用 --manager kernelsu。" ;;
      esac
      KSUD="$WORK/cache/ksud"
      KO="$WORK/cache/kernelsu.ko"
    fi
    CMD="cd $WORK && CVE99491_KSUD=$KSUD CVE99491_KO=$KO CVE99491_KSU_MANAGER=$PKG CVE99491_FLAVOR=$FLAVOR ./exp --mode=real_cred --ksu --profile ./profile.json --workdir $WORK --pm-backend=pm --syms ./$SYMS 2>&1"
    ;;
  98260)
    TARGET="/data/local/tmp/cve98260"
    run_shell "mkdir -p $TARGET; rm -rf $TARGET/cache; rm -f $TARGET/*" >/dev/null
    for f in "${BASE_FILES[@]}" "$SYMS"; do
      echo "  push $f"
      "$ADB" -s "$SERIAL" push "$CHAIN_DIR/$f" "$TARGET/$f" >/dev/null || die "adb push 失败: $f"
    done
    run_shell "chmod 755 $TARGET/magicroot $TARGET/libmagicroot.so $TARGET/run.sh $TARGET/root_stage.sh" >/dev/null
    CMD="cd $TARGET && sh run.sh 2>&1"
    ;;
  53361)
    TARGET="/data/local/tmp/pc53361"
    run_shell "mkdir -p $TARGET; rm -f $TARGET/*" >/dev/null
    for f in "${BASE_FILES[@]}"; do
      echo "  push $f"
      "$ADB" -s "$SERIAL" push "$CHAIN_DIR/$f" "$TARGET/$f" >/dev/null || die "adb push 失败: $f"
    done
    run_shell "chmod 755 $TARGET/cve53361 $TARGET/ksu_chain.sh $TARGET/cve53361-post.sh $TARGET/ksud-cleanroom $TARGET/ko_patch $TARGET/run_53361.sh" >/dev/null
    CMD="CVE53361_SRC=$TARGET CVE53361_MANAGER_PKG=me.weishu.kernelsu sh $TARGET/run_53361.sh 2>&1"
    ;;
esac

echo
echo "开始执行 CVE-2026-$CHAIN 提权，通常需要 1-3 分钟。"
echo "请保持手机亮屏，不要触摸屏幕、不要切换应用。"
"$ADB" -s "$SERIAL" shell "$CMD" 2>&1

echo
echo "检查 root 是否生效..."
echo "如果手机弹出 KernelSU 授权，请允许。"
SU=$(run_shell "su -c id 2>&1")
echo "$SU"
case "$SU" in
  *"uid=0"*)
    echo "临时 ROOT 成功（仅本次开机有效，重启后失效）。"
    echo "漏洞链: CVE-2026-$CHAIN"
    echo "请打开 KernelSU 管理器，确认状态显示“工作中”。"
    exit 0
    ;;
  *)
    echo "临时 ROOT 失败。请重启手机并等待至少 5 分钟后再试；不要在同一开机周期重复运行。" >&2
    exit 1
    ;;
esac
