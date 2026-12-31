电脑 USB ADB 直接提权工具（多漏洞链）· v3.01

这个工具在电脑上运行，只使用电脑的 USB ADB 连接。
不需要手机上的 Shizuku，也不需要先打开荣耀临时 root 工具 APP。

适用机型与漏洞链（脚本会按 uname -r 自动校验，不匹配会拒绝）
- 6.12.58 g142（荣耀 WIN / MagicPad 3 Pro 13.3 / 荣耀 Magic9 旧固件）
  CVE-2026-99491（主链，支持所有 KernelSU 系管理器）
  CVE-2026-98260（备用，仅 KernelSU 官方）
  CVE-2026-53361（备用，仅 KernelSU 官方）
  CVE-2026-143204（支持所有 KernelSU 系管理器）
- 6.12.58 g3a7ac（MagicPad 3 Pro 13.3 / Magic9 / Magic8 Pro / WIN RT2）
  CVE-2026-98260（仅 KernelSU 官方）
- 6.12.38 gfde（MagicPad 3 Pro 13.3 / 荣耀 X70i）
  CVE-2026-98260（仅 KernelSU 官方）
- 6.12.81 g890797（荣耀 WIN / MagicPad 3 Pro 13.3 / Magic9 / Magic8 Pro /
  Magic8 Pro Air / WIN RT2）
  CVE-2026-143204（支持所有 KernelSU 系管理器）
- 5.10.236 g71（荣耀 90 / REA-NX9）
  CVE-2026-43499（GhostLock，仅 KernelSU 官方）
- 5.15.194 gd1cdcc（荣耀 90 GT / 荣耀 200 等）暂未收录到 PC 端，请使用 APP 的适配入口。

管理器包名
  kernelsu : me.weishu.kernelsu      KernelSU 官方
  ksunext  : com.rifsxd.ksunext      KernelSU Next
  sukisu   : com.sukisu.ultra        SukiSU Ultra
  nova     : com.sukisu.nova         SukiSU Nova

电脑要求
- Windows 10/11，或 Linux / macOS
- 已安装 Android platform-tools（adb），并且 adb 在 PATH 中
- 手机开启 USB 调试，USB 连接电脑并在手机上允许调试
- 手机已安装所选的 KernelSU 系管理器

使用方法
1. 把整个文件夹复制到电脑（不要只复制脚本，payload 目录也需要）。
2. 手机连接电脑，确认电脑执行 adb devices 能看到设备。
3. 推荐先重启手机并等待至少 5 分钟，因为同一开机周期只能安全执行一次。
4. Windows：双击 usb_root.bat；Linux/macOS：chmod +x usb_root.sh && ./usb_root.sh
   不带参数运行时的界面逻辑：
   - 先连接并识别设备型号、内核、适配机型
   - 显示当前内核支持的漏洞链（不支持的链会标记“当前内核不支持”）
   - 选择漏洞链（序号 1-5 或链编号）
   - 若该链支持多个管理器，再显示已安装状态并选择管理器
   - 98260 / 53361 / 43499 会强制使用 KernelSU 官方管理器
5. 也可以直接带参数：
     usb_root.bat -Chain 99491
     usb_root.bat -Chain 143204 -Manager nova
     usb_root.bat -Chain 43499 -Manager kernelsu
     usb_root.bat -Serial <序列号> -Chain 98260
   Linux/macOS：
     ./usb_root.sh --chain 99491
     ./usb_root.sh --chain 143204 --manager nova
     ./usb_root.sh --chain 43499 --manager kernelsu
     不带 --chain/--manager 时按当前内核支持的第一条链 + 默认 KernelSU 官方。
6. 期间保持手机亮屏，不要触摸屏幕、不要切换应用。
7. 看到“临时 ROOT 成功”后，打开手机上的管理器确认状态是“工作中”。

脚本会做什么
- 检查设备、型号、内核版本、当前是否已经 root、PARKED/exp.bootid 标记、开机时间
- 在菜单中只允许当前内核支持的漏洞链，并校验管理器安装情况
- 如果开机不足 5 分钟，会自动等待；超过 15 分钟会要求先重启手机
- 把所选漏洞链的 payload 推到手机：
  99491  : exp/ksud/kernelsu.ko/profile.json/extract_manager.sh + 6.12.58 符号表
          非 KernelSU 官方管理器会先从管理器 APK 提取 ksud/LKM
  98260  : magicroot/run.sh + 对应内核符号表
  53361  : cve53361/run_53361.sh 等（仅 6.12.58 g142）
  143204 : uar + profile-aap-6.12.81 或 profile-g142-6.12.58 + 对应 ksyms；
           后台运行并监视 run.log，结束后检查 su
  43499  : GhostLock 整包（setup.sh、exploit、kernelsu.ko、ksud 等），
           在手机上运行 sh setup.sh，结束后检查 su
- 最后检查 su -c id 是否为 uid=0

注意事项
- 每条链都是内核提权，只在自己的设备上使用，风险自负。
- 失败或出现 PARKED/QUARANTINE/exp.bootid 后，必须完整重启手机并等待至少 5 分钟，不要在同一开机周期重试。
- 143204 在 6.12.81 g890797 上以 SukiSU Nova 验证；6.12.58 g142 未实测；管理器需已安装。
- 43499 仅支持荣耀 90（REA-NX9）5.10.236，且必须使用 KernelSU 官方管理器；GhostLock 上游已在 REA-NX9 验证，APP/电脑端集成仍需实机确认。
- 98260 / 53361 仅支持 KernelSU 官方管理器。
- 其他未在表中的荣耀机型/内核，请使用 APP 的「适配手机」或对应漏洞链。
- 本次 root 仅在当前开机有效，重启后失效。
