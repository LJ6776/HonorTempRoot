param(
    [string]$Serial = "",
    [string]$Manager = "",
    [string]$Chain = "",
    [Alias("h")]
    [switch]$Help
)

$ErrorActionPreference = "Stop"
$HERE = Split-Path -Parent $MyInvocation.MyCommand.Path
$PAYLOAD = Join-Path $HERE "payload"
$WORK = "/data/local/tmp/cve99491"
$REL_61258 = "6.12.58-android16-6-g142ddad31e60-abogki576095858-4k"
$REL_61258_B = "6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k"
$REL_61238 = "6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k"
$REL_61281 = "6.12.81-android16-6-g890797cbdad4-abogki586174351-4k"
$REL_510236 = "5.10.236-android12-9-00006-g71f3aedc8b92-ab14427738"

function Usage {
    Write-Host @"
用法:
  .\usb_root.bat [-Serial 设备序列号] [-Manager kernelsu|ksunext|sukisu|nova]
                 [-Chain 99491|98260|53361|143204|43499]

漏洞链（会按当前内核自动校验）:
  99491  主链 · 6.12.58 (g142)
  98260  备用 · 6.12.58 (g142/g3a7ac) / 6.12.38 (gfde)
  53361  备用 · 6.12.58 (g142)
  143204 6.12.81 (g890797) / 6.12.58 (g142)
  43499  GhostLock · 5.10.236 (g71 · 荣耀 90)

管理器:
  kernelsu : me.weishu.kernelsu      KernelSU 官方
  ksunext  : com.rifsxd.ksunext      KernelSU Next
  sukisu   : com.sukisu.ultra        SukiSU Ultra
  nova     : com.sukisu.nova         SukiSU Nova

说明:
  - 98260 / 53361 / 43499 只支持 KernelSU 官方管理器。
  - 99491 / 143204 支持所有已安装的 KernelSU 系管理器。
  - 不带参数直接运行会先检测设备，再显示当前内核支持的漏洞链与已安装管理器菜单。
  - 每一步只运行一次；失败或运行过后请完整重启手机，等待至少 5 分钟再试。

已适配机型（按内核）:
  6.12.58 g142  : 荣耀 WIN / MagicPad 3 Pro 13.3 / 荣耀 Magic9（旧固件）
  6.12.58 g3a7ac: MagicPad 3 Pro 13.3 / 荣耀 Magic9 / 荣耀 Magic8 Pro / 荣耀 WIN RT2
  6.12.38 gfde  : MagicPad 3 Pro 13.3 / 荣耀 X70i
  6.12.81 g890797: 荣耀 WIN / MagicPad 3 Pro 13.3 / 荣耀 Magic9 / 荣耀 Magic8 Pro /
                   荣耀 Magic8 Pro Air / 荣耀 WIN RT2
  5.10.236 g71  : 荣耀 90（REA-NX9）
  5.15.194 gd1cdcc（荣耀 90 GT / 荣耀 200 等）暂未收录到 PC 端，请用 APP。
"@
}

if ($Help) {
    Usage
    exit 0
}

if ($PSBoundParameters.Count -eq 0 -and -not $Serial -and -not $Manager -and -not $Chain) {
    $interactive = $true
} else {
    $interactive = $false
}
$managerGiven = [bool]$Manager
$chainGiven = [bool]$Chain

function Fail([string]$message) {
    Write-Host ""
    Write-Host "错误: $message" -ForegroundColor Red
    exit 1
}

function Chain-Supports([string]$c, [string]$k) {
    if ($c -eq "99491") { return ($k -eq $REL_61258) }
    if ($c -eq "98260") {
        return ($k -eq $REL_61258 -or $k -eq $REL_61258_B -or $k -eq $REL_61238)
    }
    if ($c -eq "53361") { return ($k -eq $REL_61258) }
    if ($c -eq "143204") { return ($k -eq $REL_61281 -or $k -eq $REL_61258) }
    if ($c -eq "43499") { return ($k -eq $REL_510236) }
    return $false
}

function Chain-Desc([string]$c) {
    switch ($c) {
        "99491"  { return "主链 · 6.12.58 (g142)" }
        "98260"  { return "备用 · 6.12.58 / 6.12.38" }
        "53361"  { return "备用 · 6.12.58" }
        "143204" { return "6.12.81 (g890797) / 6.12.58 (g142)" }
        "43499"  { return "GhostLock · 5.10.236 (荣耀 90)" }
    }
    return ""
}

function Chain-NeedsKernelsu([string]$c) {
    return ($c -eq "98260" -or $c -eq "53361" -or $c -eq "43499")
}

function Kernel-Models([string]$k) {
    if ($k -eq $REL_61258) { return "荣耀 WIN / MagicPad 3 Pro 13.3 / 荣耀 Magic9（6.12.58 旧固件）" }
    if ($k -eq $REL_61258_B) { return "荣耀 MagicPad 3 Pro 13.3 / 荣耀 Magic9 / 荣耀 Magic8 Pro / 荣耀 WIN RT2" }
    if ($k -eq $REL_61238) { return "荣耀 MagicPad 3 Pro 13.3 / 荣耀 X70i" }
    if ($k -eq $REL_61281) { return "荣耀 WIN / 荣耀 MagicPad 3 Pro 13.3 / 荣耀 Magic9 / 荣耀 Magic8 Pro / 荣耀 Magic8 Pro Air / 荣耀 WIN RT2" }
    if ($k -eq $REL_510236) { return "荣耀 90（REA-NX9）" }
    return "未收录"
}

function Supported-Chains([string]$k) {
    $out = @()
    foreach ($c in @("99491", "98260", "53361", "143204", "43499")) {
        if (Chain-Supports $c $k) { $out += $c }
    }
    return $out
}

function Manager-Pkg([string]$m) {
    switch ($m) {
        "kernelsu" { return "me.weishu.kernelsu" }
        "ksunext"  { return "com.rifsxd.ksunext" }
        "sukisu"   { return "com.sukisu.ultra" }
        "nova"     { return "com.sukisu.nova" }
    }
    return ""
}

function Manager-Label([string]$m) {
    switch ($m) {
        "kernelsu" { return "KernelSU 官方" }
        "ksunext"  { return "KernelSU Next" }
        "sukisu"   { return "SukiSU Ultra" }
        "nova"     { return "SukiSU Nova" }
    }
    return ""
}

function Manager-Flavor([string]$m) {
    switch ($m) {
        "kernelsu" { return "kernelsu" }
        "ksunext"  { return "next" }
        "sukisu"   { return "sukisu" }
        "nova"     { return "nova" }
    }
    return ""
}

$adbCmdInfo = Get-Command adb -ErrorAction SilentlyContinue
if (-not $adbCmdInfo) {
    Fail "找不到 adb。请安装 Android platform-tools，并把 adb 加入 PATH。"
}
$adbCmd = $adbCmdInfo.Source
if (-not $adbCmd) { $adbCmd = "adb" }

if (-not $Serial) {
    $allDevices = @()
    & $adbCmd devices | Select-Object -Skip 1 | ForEach-Object {
        if ($_ -match '^(\S+)\s+device\s*$') {
            $allDevices += $Matches[1]
        }
    }
    if ($allDevices.Count -eq 0) {
        Write-Host "未检测到已授权的 USB 调试设备。" -ForegroundColor Yellow
        & $adbCmd devices
        Fail "请开启 USB 调试、连接电脑并在手机上允许调试。"
    }
    $usbDevices = @($allDevices | Where-Object { $_ -notmatch ':' -and $_ -notmatch '_adb-tls-connect' })
    if ($usbDevices.Count -eq 1) {
        $Serial = $usbDevices[0]
    } elseif ($allDevices.Count -eq 1) {
        $Serial = $allDevices[0]
    } else {
        Write-Host "检测到多台设备:" -ForegroundColor Yellow
        $allDevices | ForEach-Object { Write-Host "  $_" }
        Fail "请连接唯一设备，或使用 -Serial 指定序列号，例如: usb_root.bat -Serial <序列号>"
    }
}

function Get-ShellOutput([string]$Command) {
    $out = & $adbCmd -s $Serial shell $Command 2>&1
    return ((($out -join "`n") -replace "`r", "").Trim())
}

function Get-ShellLine([string]$Command) {
    $out = Get-ShellOutput $Command
    if (-not $out) { return "" }
    return (($out -split "`n")[0]).Trim()
}

$state = (& $adbCmd -s $Serial get-state 2>&1 | Out-String).Trim()
if ($state -ne "device") {
    Fail "ADB 设备 $Serial 当前状态为 '$state'。请确认 USB 调试已开启并允许调试。"
}

$model = Get-ShellLine "getprop ro.product.model"
$kernel = Get-ShellLine "uname -r"
$models = Kernel-Models $kernel
$supported = @(Supported-Chains $kernel)
Write-Host "ADB 设备: $Serial"
Write-Host "设备型号: $model"
Write-Host "内核版本: $kernel"
Write-Host "适配机型: $models"
$supportedText = if ($supported.Count -gt 0) { $supported -join " " } else { "无" }
Write-Host "当前内核支持的漏洞链: $supportedText"

$didMenu = $false
if (-not $chainGiven) {
    if ($interactive -and $supported.Count -gt 0) {
        $didMenu = $true
        Write-Host ""
        Write-Host "荣耀临时 root 工具 · USB 调试电脑版"
        Write-Host "=============================================="
        Write-Host "当前内核 $kernel"
        Write-Host "适配机型: $models"
        Write-Host ""
        $chains = @("99491", "98260", "53361", "143204", "43499")
        $defaultIdx = 1
        $first = $true
        for ($i = 0; $i -lt $chains.Count; $i++) {
            $c = $chains[$i]
            $ok = Chain-Supports $c $kernel
            $mark = if ($ok) { "当前内核支持" } else { "当前内核不支持" }
            if ($ok -and $first) { $defaultIdx = $i + 1; $first = $false }
            Write-Host ("  {0}. CVE-2026-{1,-6} {2,-40} [{3}]" -f ($i + 1), $c, (Chain-Desc $c), $mark)
        }
        Write-Host ""
        $choice = Read-Host "请选择漏洞链 [1-5，默认 $defaultIdx]"
        if ($null -eq $choice) { $choice = "" } else { $choice = $choice.Trim() }
        if (-not $choice) { $choice = [string]$defaultIdx }
        switch ($choice) {
            "1" { $Chain = "99491" }
            "99491" { $Chain = "99491" }
            "cve99491" { $Chain = "99491" }
            "2" { $Chain = "98260" }
            "98260" { $Chain = "98260" }
            "cve98260" { $Chain = "98260" }
            "3" { $Chain = "53361" }
            "53361" { $Chain = "53361" }
            "cve53361" { $Chain = "53361" }
            "4" { $Chain = "143204" }
            "143204" { $Chain = "143204" }
            "cve143204" { $Chain = "143204" }
            "5" { $Chain = "43499" }
            "43499" { $Chain = "43499" }
            "cve43499" { $Chain = "43499" }
            default { Fail "无效选择: $choice" }
        }
    } elseif ($supported.Count -gt 0) {
        $Chain = $supported[0]
    } else {
        Fail "当前内核 $kernel 暂无 PC 端适配的漏洞链（已适配机型见 -Help）。"
    }
}

$Chain = $Chain.Trim()
if ($Chain -eq "cve99491") { $Chain = "99491" }
if ($Chain -eq "cve98260") { $Chain = "98260" }
if ($Chain -eq "cve53361") { $Chain = "53361" }
if ($Chain -eq "cve143204") { $Chain = "143204" }
if ($Chain -eq "cve43499") { $Chain = "43499" }
if (@("99491", "98260", "53361", "143204", "43499") -notcontains $Chain) {
    Fail "不支持的漏洞链: $Chain（可用: 99491, 98260, 53361, 143204, 43499）"
}
if (-not (Chain-Supports $Chain $kernel)) {
    Fail "CVE-2026-$Chain 不支持当前内核 $kernel；当前内核支持的链: $supportedText。"
}

if ($managerGiven) {
    if (@("kernelsu", "ksunext", "sukisu", "nova") -notcontains $Manager) {
        Fail "不支持的管理器: $Manager（可用: kernelsu, ksunext, sukisu, nova）"
    }
}

if (Chain-NeedsKernelsu $Chain) {
    if ($managerGiven -and $Manager -ne "kernelsu") {
        Fail "CVE-2026-$Chain 仅支持 KernelSU 官方管理器（kernelsu）。"
    }
    $Manager = "kernelsu"
} elseif (-not $managerGiven) {
    if ($interactive) {
        Write-Host ""
        Write-Host "选择管理器（当前漏洞链支持所有 KernelSU 系管理器）:"
        $mgrs = @("kernelsu", "ksunext", "sukisu", "nova")
        $defaultM = 1
        $firstInstalled = -1
        for ($i = 0; $i -lt $mgrs.Count; $i++) {
            $m = $mgrs[$i]
            $mp = Manager-Pkg $m
            $p = Get-ShellLine "pm path $mp 2>/dev/null"
            $mark = if ($p) { "已安装" } else { "未安装" }
            if ($p -and $firstInstalled -lt 0) { $firstInstalled = $i + 1 }
            Write-Host ("  {0}. {1,-18} {2} [{3}]" -f ($i + 1), (Manager-Label $m), $mp, $mark)
        }
        if ($firstInstalled -gt 0) { $defaultM = $firstInstalled }
        $mchoice = Read-Host "请选择管理器 [1-4，默认 $defaultM]"
        if ($null -eq $mchoice) { $mchoice = "" } else { $mchoice = $mchoice.Trim() }
        if (-not $mchoice) { $mchoice = [string]$defaultM }
        switch ($mchoice) {
            "1" { $Manager = "kernelsu" }
            "kernelsu" { $Manager = "kernelsu" }
            "2" { $Manager = "ksunext" }
            "ksunext" { $Manager = "ksunext" }
            "3" { $Manager = "sukisu" }
            "sukisu" { $Manager = "sukisu" }
            "4" { $Manager = "nova" }
            "nova" { $Manager = "nova" }
            default { Fail "无效管理器选择: $mchoice" }
        }
    } else {
        $Manager = "kernelsu"
    }
}

$PKG = Manager-Pkg $Manager
$FLAVOR = Manager-Flavor $Manager
$LABEL = Manager-Label $Manager

$pkgPath = Get-ShellLine "pm path $PKG 2>/dev/null"
if ($pkgPath -notmatch '^package:') {
    Fail "手机上未安装所选管理器 $LABEL ($PKG)。请先安装，或换用 -Manager kernelsu。"
}

Write-Host ""
Write-Host "已选择: CVE-2026-$Chain（$(Chain-Desc $Chain)）"
Write-Host "管理器: $LABEL ($PKG)"
if (Chain-NeedsKernelsu $Chain) {
    Write-Host "管理器限制: 此漏洞链仅支持 KernelSU 官方管理器。"
} else {
    Write-Host "管理器限制: 支持 KernelSU 系管理器；需先在手机上安装。"
}

$mods = Get-ShellLine "grep '^kernelsu ' /proc/modules 2>/dev/null"
if ($mods) {
    Write-Host "检测到 KernelSU 内核模块已加载。"
    Write-Host "如果手机弹出 KernelSU 授权，请允许。"
    $su = Get-ShellOutput "su -c id 2>&1"
    Write-Host $su
    if ($su -match "uid=0") {
        Write-Host "当前已经是临时 root（本次开机有效），不需要重复执行。" -ForegroundColor Green
        exit 0
    }
    Fail "KernelSU 模块已加载但 su 不可用，请重启手机后再试。"
}

$bootId = Get-ShellLine "cat /proc/sys/kernel/random/boot_id 2>/dev/null"
$parked = Get-ShellLine "cat $WORK/PARKED 2>/dev/null"
if ($bootId -and ($bootId -eq $parked)) {
    Fail "当前开机周期存在 PARKED 标记。必须完整重启手机并等待至少 5 分钟后再试。"
}
if ($Chain -eq "98260") {
    $parked2 = Get-ShellLine "cat /data/local/tmp/cve98260/PARKED 2>/dev/null"
    if ($bootId -and ($bootId -eq $parked2)) {
        Fail "98260 在当前开机周期留下了 PARKED 标记。必须完整重启手机后再试。"
    }
}
if ($Chain -eq "143204") {
    $parked143 = Get-ShellLine "cat /data/local/tmp/cve143204/exp.bootid 2>/dev/null"
    if ($bootId -and ($bootId -eq $parked143)) {
        Fail "143204 在当前开机周期已经运行过。必须完整重启手机后再试。"
    }
}
$ran = Get-ShellLine "cat $WORK/exp.bootid 2>/dev/null"
if ($bootId -and ($bootId -eq $ran)) {
    Fail "本次开机已经运行过一次提权。请重启手机并等待至少 5 分钟后再试。"
}

$upText = Get-ShellLine "cut -d. -f1 /proc/uptime 2>/dev/null"
$up = 0
if ([int]::TryParse($upText, [ref]$up)) {
    Write-Host "已开机: $up 秒"
    if ($up -lt 300) {
        $remain = 300 - $up
        Write-Host "开机不足 5 分钟，等待 $remain 秒后自动继续（Ctrl+C 可取消）..."
        while ($remain -gt 0) {
            Write-Host "`r等待中... $remain 秒" -NoNewline
            Start-Sleep -Seconds 1
            $remain--
        }
        Write-Host ""
    }
} else {
    Write-Host "[!] 未读取到开机时间，继续执行。"
}
if ($up -gt 900) {
    Fail "本次开机已经运行 $up 秒，超过 15 分钟。请重启手机，开机后等待至少 5 分钟并在 15 分钟内再试。"
}

function Write-Marker {
    if ($bootId) {
        $markOut = Get-ShellOutput "mkdir -p $WORK && printf '%s\n' '$bootId' > $WORK/exp.bootid 2>&1"
        if ($markOut -match "Permission denied") { Fail "写入本次开机标记失败: $markOut" }
    }
}

Write-Host ""
Write-Host "部署 CVE-2026-$Chain payload ..."

$cmd = ""
if ($Chain -eq "99491") {
    $syms = "ko-syms-$REL_61258.txt"
    $baseFiles = @("exp", "ksud", "kernelsu.ko", "profile.json", "extract_manager.sh", $syms)
    foreach ($f in $baseFiles) {
        if (-not (Test-Path (Join-Path $PAYLOAD $f))) { Fail "payload 缺少 $f。请完整解压本文件夹。" }
    }
    $remove = "mkdir -p $WORK; rm -rf $WORK/cache; rm -f $WORK/exp $WORK/kernelsu.ko $WORK/ksud $WORK/profile.json $WORK/extract_manager.sh $WORK/$syms $WORK/ksu-patched.ko $WORK/ksu-patched2.ko"
    $removeOut = Get-ShellOutput $remove
    if ($removeOut -match "Permission denied") { Fail "部署前清理旧文件失败: $removeOut" }
    foreach ($f in $baseFiles) {
        Write-Host "  push $f"
        & $adbCmd -s $Serial push (Join-Path $PAYLOAD $f) "$WORK/$f" | Out-Null
        if ($LASTEXITCODE -ne 0) { Fail "adb push 失败: $f" }
    }
    Get-ShellOutput "chmod 755 $WORK/exp $WORK/ksud" | Out-Null
    if ($Manager -eq "kernelsu") {
        $ksud = "$WORK/ksud"
        $ko = "$WORK/kernelsu.ko"
        Write-Host "使用内置 KernelSU 官方 ksud/LKM。"
    } else {
        Write-Host "从管理器安装包中提取 ksud/LKM..."
        $ex = Get-ShellOutput "sh $WORK/extract_manager.sh $PKG $WORK 2>&1"
        Write-Host $ex
        if ($ex -notmatch "MGR_OK") {
            Fail "管理器载荷提取失败。请确认管理器已安装，或改用 -Manager kernelsu。"
        }
        $ksud = "$WORK/cache/ksud"
        $ko = "$WORK/cache/kernelsu.ko"
    }
    $cmd = "cd $WORK && CVE99491_KSUD=$ksud CVE99491_KO=$ko CVE99491_KSU_MANAGER=$PKG CVE99491_FLAVOR=$FLAVOR ./exp --mode=tracefs --ksu --profile ./profile.json --workdir $WORK --pm-backend=pm --syms ./$syms 2>&1"
} elseif ($Chain -eq "98260") {
    $target = "/data/local/tmp/cve98260"
    $syms = "ko-syms-$kernel.txt"
    $baseFiles = @("run.sh", "root_stage.sh", "magicroot", "libmagicroot.so", "clean.sh", $syms)
    foreach ($f in $baseFiles) {
        if (-not (Test-Path (Join-Path $PAYLOAD "cve98260\$f"))) { Fail "payload 缺少 cve98260/$f。请完整解压本文件夹。" }
    }
    $removeOut = Get-ShellOutput "mkdir -p $target; rm -rf $target/cache; rm -f $target/*"
    foreach ($f in $baseFiles) {
        Write-Host "  push $f"
        & $adbCmd -s $Serial push (Join-Path $PAYLOAD "cve98260\$f") "$target/$f" | Out-Null
        if ($LASTEXITCODE -ne 0) { Fail "adb push 失败: $f" }
    }
    Get-ShellOutput "chmod 755 $target/magicroot $target/libmagicroot.so $target/run.sh $target/root_stage.sh" | Out-Null
    Write-Marker
    $cmd = "cd $target && sh run.sh 2>&1"
} elseif ($Chain -eq "53361") {
    $target = "/data/local/tmp/pc53361"
    $baseFiles = @("cve53361", "ksu_chain.sh", "cve53361-post.sh", "hb-manager.ko",
        "ko_patch", "ksud-cleanroom", "syms_kernel.txt", "run_53361.sh")
    foreach ($f in $baseFiles) {
        if (-not (Test-Path (Join-Path $PAYLOAD "cve53361\$f"))) { Fail "payload 缺少 cve53361/$f。请完整解压本文件夹。" }
    }
    $removeOut = Get-ShellOutput "mkdir -p $target; rm -f $target/*"
    foreach ($f in $baseFiles) {
        Write-Host "  push $f"
        & $adbCmd -s $Serial push (Join-Path $PAYLOAD "cve53361\$f") "$target/$f" | Out-Null
        if ($LASTEXITCODE -ne 0) { Fail "adb push 失败: $f" }
    }
    Get-ShellOutput "chmod 755 $target/cve53361 $target/ksu_chain.sh $target/cve53361-post.sh $target/ksud-cleanroom $target/ko_patch $target/run_53361.sh" | Out-Null
    Write-Marker
    $cmd = "CVE53361_SRC=$target CVE53361_MANAGER_PKG=me.weishu.kernelsu sh $target/run_53361.sh 2>&1"
} elseif ($Chain -eq "143204") {
    $target = "/data/local/tmp/cve143204"
    if ($kernel -eq $REL_61281) {
        $profName = "profile-aap-6.12.81.json"
        $ksyms = "ksyms_raw-aap-6.12.81.txt"
    } elseif ($kernel -eq $REL_61258) {
        $profName = "profile-g142-6.12.58.json"
        $ksyms = "ksyms_raw-g142-6.12.58.txt"
    } else {
        Fail "143204 未适配当前内核: $kernel"
    }
    foreach ($f in @("uar", $profName, $ksyms)) {
        if (-not (Test-Path (Join-Path $PAYLOAD "cve143204\$f"))) { Fail "payload 缺少 cve143204/$f。请完整解压本文件夹。" }
    }
    $removeOut = Get-ShellOutput "mkdir -p $target; rm -rf $target/cache; rm -f $target/uar $target/run.log $target/$profName $target/$ksyms"
    foreach ($f in @("uar", $profName, $ksyms)) {
        Write-Host "  push $f"
        & $adbCmd -s $Serial push (Join-Path $PAYLOAD "cve143204\$f") "$target/$f" | Out-Null
        if ($LASTEXITCODE -ne 0) { Fail "adb push 失败: $f" }
    }
    Get-ShellOutput "chmod 755 $target/uar" | Out-Null
    $cpOut = Get-ShellOutput "cp $target/$ksyms /data/local/tmp/ksyms_raw.txt 2>&1"
    if ($cpOut -match "Permission denied") { Fail "准备 ksyms 失败: $cpOut" }
    Write-Marker
    if ($bootId) {
        Get-ShellOutput "printf '%s\n' '$bootId' > $target/exp.bootid 2>&1" | Out-Null
    }
    Write-Host "  profile=$profName manager=$LABEL"
} elseif ($Chain -eq "43499") {
    $target = "/data/local/tmp/cve43499"
    $baseFiles = @("setup.sh", "ksu_loader.tmpl", "ksu_rules", "kernelsu.ko", "load_ko",
        "magiskpolicy", "ksud", "kmsg_dumper", "manifest", "LICENSE", "README.txt")
    foreach ($f in $baseFiles) {
        if (-not (Test-Path (Join-Path $PAYLOAD "cve43499\$f"))) { Fail "payload 缺少 cve43499/$f。请完整解压本文件夹。" }
    }
    $exploitPath = Join-Path $PAYLOAD "cve43499\exploits\9.0.0.211\exploit"
    if (-not (Test-Path $exploitPath)) { Fail "payload 缺少 cve43499/exploits/9.0.0.211/exploit。" }
    $removeOut = Get-ShellOutput "mkdir -p $target/exploits/9.0.0.211; rm -f $target/*.sh $target/*.tmpl $target/ksu_rules $target/kernelsu.ko $target/load_ko $target/magiskpolicy $target/ksud $target/kmsg_dumper $target/manifest $target/LICENSE $target/README.txt $target/exploits/9.0.0.211/exploit"
    foreach ($f in $baseFiles) {
        Write-Host "  push $f"
        & $adbCmd -s $Serial push (Join-Path $PAYLOAD "cve43499\$f") "$target/$f" | Out-Null
        if ($LASTEXITCODE -ne 0) { Fail "adb push 失败: $f" }
    }
    Write-Host "  push exploits/9.0.0.211/exploit"
    & $adbCmd -s $Serial push $exploitPath "$target/exploits/9.0.0.211/exploit" | Out-Null
    if ($LASTEXITCODE -ne 0) { Fail "adb push 失败: exploit" }
    Get-ShellOutput "chmod 755 $target/setup.sh $target/exploits/9.0.0.211/exploit $target/load_ko $target/magiskpolicy $target/ksud $target/kmsg_dumper" | Out-Null
    Write-Marker
    $cmd = "cd $target && sh setup.sh 2>&1"
}

Write-Host ""
if ($Chain -eq "143204") {
    Write-Host "开始执行 CVE-2026-143204 提权（后台运行并监视日志，通常 1-5 分钟）..."
    Write-Host "请保持手机亮屏，不要触摸屏幕、不要切换应用。"
    $launchOut = Get-ShellOutput "cd $target && rm -f run.log && (UAR_MANAGER=$PKG nohup ./uar --profile ./$profName < /dev/null > run.log 2>&1 &)"
    $deadline = (Get-Date).AddSeconds(420)
    $out = ""
    while ((Get-Date) -lt $deadline) {
        Start-Sleep -Seconds 2
        $out = Get-ShellOutput "cat $target/run.log 2>/dev/null"
        if ($out -match 'LATE_LOAD_END live=|VIEW_FAIL|GATE_FAIL|WRITE_FAIL|VERIFY_FAIL|LEAK_FAIL|CRED_LEAK_FAIL|SELECT_FAIL') {
            break
        }
    }
    Write-Host $out
    if (-not $out) {
        Write-Host "[-] 未读取到 143204 日志（可能仍在运行）"
    }
} elseif ($Chain -eq "43499") {
    Write-Host "开始执行 CVE-2026-43499 GhostLock（荣耀 90 / 5.10.236），通常 1-5 分钟..."
    Write-Host "请保持手机亮屏，不要触摸屏幕、不要切换应用。"
    & $adbCmd -s $Serial shell $cmd 2>&1 | ForEach-Object { Write-Host $_ }
} else {
    Write-Host "开始执行 CVE-2026-$Chain 提权，通常需要 1-3 分钟。"
    Write-Host "请保持手机亮屏，不要触摸屏幕、不要切换应用。"
    & $adbCmd -s $Serial shell $cmd 2>&1 | ForEach-Object { Write-Host $_ }
}

Write-Host ""
Write-Host "检查 root 是否生效..."
Write-Host "如果手机弹出 KernelSU 授权，请允许。"
$su = Get-ShellOutput "su -c id 2>&1"
Write-Host $su
if ($su -match "uid=0") {
    Write-Host "临时 ROOT 成功（仅本次开机有效，重启后失效）。" -ForegroundColor Green
    Write-Host "漏洞链: CVE-2026-$Chain"
    Write-Host "机型: $model / $models"
    Write-Host "管理器: $LABEL ($PKG)"
    Write-Host "请打开 $LABEL 管理器，确认状态显示“工作中”。"
    exit 0
}

Write-Host "临时 ROOT 失败。请重启手机并等待至少 5 分钟后再试；不要在同一开机周期重复运行。" -ForegroundColor Red
exit 1
