电脑 USB ADB 直接提权工具（多漏洞链）

这个工具在电脑上运行，只使用电脑的 USB ADB 连接。
不需要手机上的 Shizuku，也不需要先打开荣耀临时 root 工具 APP。

适用设备
- 荣耀 WIN（AAP-AN00），Android 17
- CVE-2026-99491：6.12.58-android16-6-g142ddad31e60-abogki576095858-4k（已验证）
- CVE-2026-98260：g142 / g3a7ac / gfde（实验备用）
- CVE-2026-53361：仅 g142（实验备用）
- 手机至少安装一个 KernelSU 系管理器
- 98260 / 53361 备用链只支持 KernelSU 官方管理器

电脑要求
- Windows 10/11，或 Linux / macOS
- 已安装 Android platform-tools（adb），并且 adb 在 PATH 中
- 手机开启 USB 调试，USB 连接电脑并在手机上允许调试

使用方法
1. 把整个文件夹复制到电脑（不要只复制脚本，payload 目录也需要）。
2. 手机连接电脑，确认电脑执行 `adb devices` 能看到设备。
3. 推荐先重启手机并等待至少 5 分钟，因为同一开机周期只能安全执行一次。
4. Windows：双击 usb_root.bat，会先出现漏洞链菜单，输入 1 / 2 / 3 后回车。
   也可以直接用参数选择漏洞链：
     usb_root.bat -Chain 99491
     usb_root.bat -Chain 98260
     usb_root.bat -Chain 53361
   选择管理器：
     usb_root.bat -Manager kernelsu
     usb_root.bat -Manager ksunext
     usb_root.bat -Manager sukisu
     usb_root.bat -Manager nova
   Linux/macOS：
     chmod +x usb_root.sh
     ./usb_root.sh
     （不带参数时会显示漏洞链菜单）
      ./usb_root.sh --chain 99491
     ./usb_root.sh --chain 98260 --manager kernelsu
5. 期间保持手机亮屏，不要触摸屏幕、不要切换应用。
6. 看到“临时 ROOT 成功”后，打开手机上的 KernelSU 管理器确认状态是“工作中”。

漏洞链
- 99491：主链 · 已验证 · g142，支持所有已安装的 KernelSU 系管理器
- 98260：实验备用 · g142 / g3a7ac / gfde，仅 KernelSU 官方
- 53361：实验备用 · g142，仅 KernelSU 官方
- CVE-2026-98499 是 99491 的 KASLR 辅助链，不单独运行

管理器包名
  kernelsu : me.weishu.kernelsu
  ksunext  : com.rifsxd.ksunext
  sukisu   : com.sukisu.ultra
  nova     : com.sukisu.nova

脚本会做什么
- 检查设备、内核版本、当前是否已经 root、PARKED/exp.bootid 标记、开机时间
- 如果开机不足 5 分钟，会自动等待
- 把所选漏洞链的 payload 推到手机
- 99491 支持从非 KernelSU 管理器 APK 中提取 ksud/LKM
- 运行所选漏洞链的提权
- 最后检查 su -c id 是否为 uid=0

常见问题
- 提示 PARKED 或 exp.bootid：当前开机已经失败/运行过一次，必须完整重启手机并等待 5 分钟后再试。
- 已经显示临时 root 成功：不要在同一开机周期再运行。
- 提示找不到 adb：先安装 platform-tools，或把 adb 所在目录加入 PATH。
- 提示管理器未安装：先在手机上安装对应管理器，或者使用默认 kernelsu。
- 98260 / 53361 提示管理器不支持：请改用 kernelsu 官方管理器。
- 如果手机弹出 KernelSU 授权提示，请点允许。
- 本次 root 仅在当前开机有效，重启后失效。

注意
- 这是内核提权工具，请只在自己的设备上使用，风险自负。
- 失败后可能留下内核异常状态；请立即重启手机，不要在同一开机周期重试。
