# HonorTempRoot

荣耀手机的临时 root 研究工具。基于匹配内核的公开漏洞链获取本次开机有效的 root，并可加载 KernelSU 系管理器。

当前应用包名：`com.aap.temproot`  
当前版本：`v1.41 (42)`

项目地址：<https://github.com/LJ6776/HonorTempRoot>

> 仅用于本人设备或已获得明确授权的设备上的安全研究与学习。使用本工具可能触发内核崩溃或重启，请自行评估风险。

## 功能

- 运行通道：
  - Shizuku
  - 无线调试（免 Shizuku）
  - USB 调试（电脑命令，目前仅支持 CVE-2026-99491）
- 漏洞链：
  - **CVE-2026-99491**（主链，NVD 公开日期 2026-11-19）：已验证 g142。
  - **CVE-2026-98260**（实验备用，NVD 公开日期 2026-10-06）：支持 g142 / g3a7ac / gfde。
  - **CVE-2026-53361**（实验备用，NVD 公开日期 2026-07-04）：当前仅 g142。
- 漏洞链按“公开日期从新到旧”排列；卡片中同时展示本机安全补丁、系统构建日期与按日期粗判的时效性参考。
- 支持 KernelSU、KernelSU Next、SukiSU Ultra、SukiSU Nova。
- 提权过程中显示居中的代码执行弹窗；成功后向下滑出并回到主页面。
- 提权成功后主页面顶部显示绿色成功卡片（LKM / 临时 root / 提权成功 / 版本 / 对勾图标）；同一次开机重启 APP 仍显示，重启手机后消失。
- 启动或回到 APP、以及检查 Shizuku 时会自动检测当前系统是否已 root：先读取 `/proc/modules`、`/sys/module` 或 `su` 文件；不可见时按可用通道检查——Shizuku/无线调试 shell 或 APP 内置 ADB key 自动连接本机 adbd（默认 `127.0.0.1:5555`，或已保存的无线调试地址），最后尝试直接 `su -c id`。不要求 Shizuku 正在运行；检测到 root 也显示顶部成功卡片。
- 顶部左侧电源菜单：关机、重启、软重启、关闭屏幕、重启至恢复模式、重启至 Fastboot。
- 顶部右侧设置菜单：语言、主题、发送日志、日志保存位置、清除缓存、运行软件下载、关于。
- 设置页改为自定义居中卡片：分组标题、圆角行、说明文字、当前值与箭头，底部显示版本和关闭操作。
- 日志保存位置设置项下方显示当前实际路径，弹窗同时显示应用日志目录和 DSH-Go 日志目录路径。
- 日志保存位置支持“选择其他位置…”，通过系统目录选择器选择任意可写文件夹并持久化授权；选择后立即保存当前日志。
- 日志位置弹窗改为明确的可点击目录列表（应用目录 / DSH-Go 目录 / 自定义目录 / 选择其他位置…），避免只显示文字提示。
- 关于页面内包含检查更新和 GitHub 项目按钮。
- 快捷卡片横排：选择机型、检查数据库、适配手机。
- 选择机型后可继续选择内核版本，然后自动执行 Shizuku 状态检查。
- 选中的内核版本会实际控制漏洞链：g142 使用 99491 主链，g3a7ac/gfde 切换到 98260，并在提权前校验所选版本是否等于当前设备实际内核。
- g890797、g160d279 等 125 构建目前只有机型映射，尚未内置 125 载荷；选择后会被标记为“未内置载荷”并拦截提权，需要后续接入 HOneClick 125 的 exp/LKM/syms。
- 运行软件下载页可下载 Shizuku、Shizuku-Next 及 KernelSU 系管理器。
- 自助适配会尝试读取当前 boot 分区；Shizuku 只有 shell 权限，未获得临时 root 时会提示读取失败。

## 当前支持范围

### CVE-2026-99491

- 已验证：荣耀 WIN（AAP-AN00）、荣耀 MagicPad 3 Pro 13.3 英寸（YLP-W00），g142 内核。
- 实验适配：荣耀 Magic9、荣耀 Magic9 Pro Max、荣耀 Magic8 Pro Air、荣耀 Magic8 Pro、荣耀 WIN RT、荣耀 WIN RT2、荣耀 GT、荣耀 X70。
- 当前仅 g142 内置完整 99491 载荷，其他内核条目为公开映射/实验 profile，需要匹配载荷并实机验证。

### CVE-2026-98260

- 已验证：荣耀 MagicPad 3 Pro 13.3 英寸（YLP-W00），g142 / g3a7ac / gfde。
- 实验适配：荣耀 WIN（AAP-AN00，g142）、荣耀 Magic9（MLY-AN00，g142/g3a7ac）、荣耀 Magic8 Pro（BKQ-AN10，g3a7ac）、荣耀 WIN RT2（BRT-AN00，g3a7ac）。
- 需要 KernelSU 官方管理器。当前只在 YLP-W00 上公开验证，其他机型需要实测。

### CVE-2026-53361

- 当前引擎仅 g142。
- 公开验证目标为 YLP-W00；AAP-AN00 上此前未验证成功，作为实验备用链提供。
- 需要 KernelSU 官方管理器。

## 构建

需要 JDK、Android SDK Platform 34、Build Tools 34.0.0 和本机 Android 环境。

```bash
./build.sh
```

产物：

```text
out/荣耀临时 root 工具.apk
```

说明：仓库不包含用于发布签名的 `app.keystore`。如需从源码构建，请自行提供 keystore，或修改 `build.sh` 使用自己的签名配置。不要提交签名密钥。

## 签名密钥

用于发布签名的密钥保存在单独的私有仓库中，不放入此公开仓库：
<https://github.com/LJ6776/HonorTempRoot-private>

## 更新

应用内“设置 → 关于 → 检查更新”会查询本仓库 GitHub Releases 的最新版本，并打开对应的发布页。

## 语言与主题

- 语言：简体中文 / English。当前英文覆盖主界面、快捷卡片、机型选择、设置、关于和电源菜单；部分旧的详细说明和技术日志仍为中文。
- 主题：深色 / 浅色。

## 第三方研究来源

- CVE-2026-98260 相关公开适配：[woshigenm/CVE-2026-98260](https://github.com/woshigenm/CVE-2026-98260)
- CVE-2026-53361 研究：[Aoki-Shinshi/CVE-2026-53361](https://github.com/Aoki-Shinshi/CVE-2026-53361)
- KernelSU 系管理器与临时 root 生态的公开资料：[HOneClick](https://github.com/superboyyy/HOneClick)
- 应用内 `app/assets/cve98260`、`app/assets/cve53361` 保留了相应许可证和第三方声明。

## 免责声明

本项目不保证漏洞链在所有固件或内核版本上可用；日期时效性只作为粗略参考，最终应以目标内核实测为准。请勿用于未经授权的设备。
