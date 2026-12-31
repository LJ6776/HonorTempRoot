# HonorTempRoot

荣耀手机的临时 root 研究工具。基于匹配内核的公开漏洞链获取本次开机有效的 root，并可加载 KernelSU 系管理器。

当前应用包名：`com.aap.temproot`  
当前版本：`v3.19 (211)`

项目地址：<https://github.com/LJ6776/HonorTempRoot>

> 仅用于本人设备或已获得明确授权的设备上的安全研究与学习。使用本工具可能触发内核崩溃或重启，请自行评估风险。

## 功能

- 运行通道：
  - Shizuku
  - 无线调试（免 Shizuku）
  - USB 调试（电脑命令，支持 CVE-2026-99491 / 98260 / 53361）
- 漏洞：
  - **CVE-2026-99491**（主链，NVD 公开日期 2026-11-19）：g142 tracefs 主链；14 个 HOneClick 125 内核使用 exp125；另有 8 个 HAPT 内置 profile/syms 内核（6.18.21 gfee/g928、6.12.38 g4b36/gfde、6.12.23 gcd、6.6.89 g082e5、6.1.157 g19a/g264）与 6.1.157 g12ec（ExtractKit 内置 JSON profile + 379 符号表）；另扩展荣耀 600 / LYN / GT Pro / 200 Pro / 400 Pro / Magic V3 / Magic6 / GT / X70 / X70 Pro Max / WIN RT 等多机型内核。
  - **CVE-2026-98260**（实验备用，NVD 公开日期 2026-10-06）：支持 g142 / g3a7ac / gfde。
  - **CVE-2026-53361**（实验备用，NVD 公开日期 2026-07-04）：当前仅 g142。
  - **CVE-2026-143204**（2026-12-28）：TCP OOO 队列 UAF 提权链；荣耀 6.12.81（AAP-AN00 g890797）已验证可用（SukiSU Nova）：timerfd storm → KASLR/cred → uid=0 → SukiSU Nova ksud late-load + 管理器用户态初始化。KernelSU / KernelSU Next / SukiSU Ultra / SukiSU Nova 均可选择（SukiSU Nova 已实测）；g142 未实测。每次开机只能运行一次，失败可能触发内核 panic/重启。目前只在 APP 内提供。
- 漏洞按“公开日期从新到旧”排列；点击当前漏洞可查看它支持的内核。
- 支持 KernelSU、KernelSU Next、SukiSU Ultra、SukiSU Nova。
- 提权过程中显示居中的代码执行弹窗；成功后向下滑出并回到主页面。
- 提权成功后主页面顶部显示绿色成功卡片（LKM / 临时 root / 提权成功 / 版本 / 对勾图标）；同一次开机重启 APP 仍显示，重启手机后消失。
- 启动或回到 APP、以及检查 Shizuku 时会自动检测当前系统是否已 root：先读取 `/proc/modules`、`/sys/module` 或 `su` 文件；不可见时按可用通道检查——Shizuku/无线调试 shell 或 APP 内置 ADB key 自动连接本机 adbd（默认 `127.0.0.1:5555`，或已保存的无线调试地址），最后尝试直接 `su -c id`。不要求 Shizuku 正在运行；检测到 root 也显示顶部成功卡片。
- 顶部左侧电源菜单：关机、重启、软重启（保留临时 root）、关闭屏幕、重启至恢复模式、重启至 FastbootD、重启至 Bootloader / Fastboot、重启至 EDL 9008、重启至 Download 模式。
- 顶部右侧设置菜单：语言、主题、发送日志、日志保存位置、清除缓存、运行软件下载、关于。
- 设置页改为自定义居中卡片：分组标题、圆角行、说明文字、当前值与箭头，底部显示版本和关闭操作。
- 设置内的语言、主题、运行软件下载、日志保存位置、清除缓存、关于与更新结果等三级界面，统一为与主界面一致的圆角卡片风格。
- 机型/内核选择器为自定义悬浮卡片，顶部可切换“品牌型号 / 内核”两种视图；品牌型号视图列出支持的荣耀机型，点进去查看该机型的内核；内核视图直接列出全部已支持内核。数据库和本机镜像文件入口合并在此。
- 内核视图的“按漏洞查看”改为纵向手风琴列表：默认只显示各漏洞名称（主链/备用/实验标签，不换行），点击一个漏洞名才展开它支持的内核并自动收起其他漏洞；展开后可点“设为当前漏洞链”。
- 设备状态默认只显示设备、内核、安全补丁、开机时长、Bootloader 状态、Root 状态、系统版本、启动槽位；点击“展开”显示基带、指纹、SELinux 状态。下方只列当前机型适配的 CVE 编号。
- 电脑版 USB 工具是独立包（不在 APK 内运行）：源码/资产在 `tools/pc-usb-root`，发布页提供 `HonorTempRoot-PC-v3.01.zip` 下载；APK 的「复制电脑命令」也只是从手机拉取同一套电脑包。支持 5 条链：99491（6.12.58 g142）/ 98260（6.12.58 g142/g3a7ac、6.12.38 gfde）/ 53361（6.12.58 g142）/ 143204（6.12.81 g890797、6.12.58 g142）/ 43499（5.10.236 g71 荣耀90）；98260/53361/43499 仅 KernelSU 官方管理器，99491/143204 支持所有管理器。
- 电脑版 USB 工具会先识别设备/内核/适配机型，只允许当前内核支持的漏洞链，并提供已安装管理器菜单；适配机型覆盖 6.12.58、6.12.38、6.12.81、5.10.236；90 GT 的 5.15.194 gd1cdcc 暂未收录到电脑版。
- “检查数据库”入口已删除；不再在选择器里显示数据库概览。
- “适配手机”改为步骤式卡片：输出目录、三步流程、权限提示和底部操作。
- “适配手机”现在一次提取当前槽位的 `boot_x.img`、`init_boot_x.img`、`vendor_boot_x.img`，并生成包含三个 SHA-256 的 `adapt-info.json` 与说明文件。
- “适配手机”定位为未适配机型采集入口：先采集当前槽位镜像、`vmlinux.btf`、`kernel-config.gz` 与设备/内核资料，再按需下载 Android Python 运行时生成本机 `profile.json` 与 `ko-syms.txt`；仍需接入对应漏洞链才能提权。
- 适配运行时（v2：按内核 KMI 选择 5.15/6.1/6.6/6.12/6.18 的 ko-syms 符号模板）单独托管在 [adapt-runtime-v2](https://github.com/LJ6776/HonorTempRoot/releases/tag/adapt-runtime-v2)（约 26 MB，Android arm64）；首次生成时自动下载、校验 SHA-256、解压到 `/data/local/tmp/adaptenv`，之后复用，不随 APK 分发。
- 生成成功后自动记录当前内核的 profile / ko-syms；若该内核没有内置 99491 载荷，99491 链会自动使用生成文件，并从已选管理器安装包按当前内核 KMI 动态提取 ksud / LKM。界面会标记“本机生成”，不会冒充已验证。
- 用本机生成的适配文件提权成功后，每个内核版本首次会弹出“是否愿意上传当前适配文件帮助更多用户”；只有提权成功才询问，失败不询问；升级系统后内核版本变化并再次提权成功，会针对新内核再询问一次。点“愿意，上传”后 APP 会把 `profile.json`、`ko-syms.txt`、`adapt-info.json` 三个文件分别上传到 GitHub 与 Gitee 仓库的 `community/adapt/` 目录，文件名前缀为 `<型号>-<内核>-<时间>-`（APP 内置仅对该仓库有 Contents 写权限的受限令牌，不保存用户凭据）；本机也会留一份 `/sdcard/Download/DSH-Go/适配贡献/<前缀>/`。维护者取 `community/adapt/<前缀>-*` 三个文件即可继续“适配更多机型”。
- 已有本机适配文件时，打开“适配手机”会直接显示临时 root 和管理器状态；未 root 显示“开始提权”，已 root 直接提供“打开 root 管理器”按钮，不再自动弹窗。
- “适配手机”新增“选择本地 boot.img”入口：未 root 或分区读取失败时，可选择当前设备对应的本地 boot.img，配合当前 BTF/内核配置生成 profile / ko-syms；本地导入适配成功后的结果卡片会显示“开始提权”按钮，点击后关闭结果并直接调用 99491 提权流程。
- 普通“开始提取”读取分区需要临时 root，成功时设备已经处于 root 状态，因此该结果卡片不再显示“开始提权”按钮，避免无效操作；生成的适配文件会保留，重启后仍可在主界面开始提权。
- 提权成功和“已处于 root”都改用与主界面一致的自定义卡片；检测到已 root 时先显示该卡片，约 2 秒后自动跳转 KernelSU，卡片在返回 APP 时仍保留。
- 99491（g142）默认使用 tracefs 模式：从开始只清 `enforcing`（`selinux_state-7`），保留 `initialized`，避免临时 root 后相机 HAL/Binder 异常（对照 Honor rootkit v1.0.16）。`real_cred` 的同类修改会在 cred swap 阶段触发内核 panic，已撤回。当前开机已被旧状态破坏时仍需硬重启。
- HOneClick 2.1 Beta 2 的 14 个 99491/125 载荷已内嵌：`exp125 --stage pwn --no-avc --spray 512` 后运行 `ksu_grant`，LKM 绑定 SukiSU Nova（`com.sukisu.nova`）；AAP-125 已在 AAP-AN00 上由 HOneClick 成功验证。HOneClick 提权后建议做一次软重启以加载管理器用户态；软重启不会卸载内核 LKM，临时 root 保留。
- 提权流程按“系统指纹 + 内核版本 + 机型”记录成功/失败；顶部两张卡片为“01 机型 / 内核”和“02 管理器”，等高显示；“适配手机”移到下方。
- 成功判定以 `su -c id` 实际可用为准，修复仅加载 KernelSU 模块就显示“提权成功”的误判。
- 日志保存位置设置项下方显示当前实际路径，弹窗同时显示应用日志目录和 DSH-Go 日志目录路径。
- 日志保存位置支持“选择其他位置…”，通过系统目录选择器选择任意可写文件夹并持久化授权；选择后立即保存当前日志。
- 日志位置弹窗改为明确的可点击目录列表（应用目录 / DSH-Go 目录 / 自定义目录 / 选择其他位置…），避免只显示文字提示。
- 提权失败弹窗明确提示失败的 UAF 可能留下内核异常（如相机黑屏/闪退），并提供“立即重启”和“保存日志”按钮；开机超过 15 分钟后尝试提权会要求先重启（不再允许“仍然尝试”），电脑版 USB 工具同样执行该限制。
- 无线调试（配对方式、手动配对、连接方式、手动连接、通知提示）和 USB 调试说明弹窗统一为与主界面一致的自定义卡片，输入框也改为圆角样式。配对方式包括：1. 自动配对（无障碍读取系统配对页）；2. 通知栏输入配对码；3. 手动输入 IP / 配对端口 / 6 位配对码。
- USB 调试说明只保留说明内容，复制 Windows 命令只保留主界面的一个入口。
- 电源按钮菜单、各电源操作确认弹窗与执行失败提示统一为与主界面一致的自定义卡片风格。
- USB 调试复制 Windows / Linux/macOS 命令时，点击后立即写入对应命令，再在后台生成提权包，避免生成期间剪贴板仍残留上一条命令。
- 运行通道卡片内同步显示当前状态；检查 Shizuku 或请求授权后，授权结果会自动刷新显示，不需要再手动点检查。
- 顶部重复的“当前状态”卡片已移除，只保留运行通道卡片内的当前状态。
- “需要先重启”弹窗改为与主页一致的自定义卡片；“立即重启”会在当前通道不可用时自动尝试 Shizuku / 无线调试，仍不可用时会明确提示手动长按电源键重启。
- 电源操作会进一步尝试临时 root；若 Shizuku 正在运行但尚未授权，会先请求授权，授权成功后自动继续原先的电源操作。
- 主界面设备信息新增“启动槽位”行，动态读取 `ro.boot.slot_suffix`，只显示当前槽位；具体镜像和两槽共用的 `vmlinux.btf`、`kernel-config.gz` 在“适配手机”弹窗的“本机镜像文件”中查看。
- Root 状态改为以 `su -c id` 实际可用为准；如果 KernelSU 模块已加载但 su 不可用，会显示“KSU 已加载，但 su 不可用（需重启）”，避免误报已获取 root。
- 清理、开机倒计时、提权失败、实验链启用确认、管理器下载提示等系统默认灰色弹窗全部改为与主界面一致的卡片风格；其余提示类弹窗也统一使用自定义卡片。
- 主界面设备信息在内核版本下新增安全补丁、基带、开机时长、Bootloader 状态、Root 状态；开机时长超过一天显示“天/小时/分”，不足一天显示“小时/分”，不足一小时显示“分”。
- 主界面已移除“使用流程”卡片，保留机型/内核、管理器、漏洞、运行方式、开始提权和管理器卡片的简洁顺序。
- “适配手机”弹窗在荣耀 WIN（AAP-AN00）上显示“本机镜像文件”按钮，可查看并下载当前 6.12.81 版本的 A/B 两槽 `boot`、`init_boot`、`vendor_boot` 镜像，以及两槽共用的 `vmlinux.btf`、`kernel-config.gz`；文件托管在 [device-resources-6.12.81](https://github.com/LJ6776/HonorTempRoot/releases/tag/device-resources-6.12.81)。
- 本机镜像文件弹窗新增“查看使用说明”，说明三个分区以及 BTF/内核配置的用途、永久 root 打补丁方式、恢复注意事项和刷错风险；并明确 BTF/内核配置不是可刷写镜像。
- 机型 AAP-AN00 在“适配手机”弹窗中显示独立的“本机镜像文件”按钮；如果当前系统指纹或内核与文件不匹配，会明确提示这些文件属于另一系统版本，不要在当前系统直接刷入。
- “适配手机”提取过程中显示同风格的进行中卡片，成功/失败结果仍使用卡片弹窗。
- 关于页面内包含检查更新和 GitHub 项目按钮。
- 顶部卡片横排：01 机型 / 内核、02 管理器；管理器右侧标签可切换；下方“适配手机”弹窗内提供本机镜像文件按钮。
- 品牌型号视图点击机型后查看该机型支持的内核；内核视图直接列出全部支持内核；选择后自动执行 Shizuku 状态检查。
- 「选择机型 / 内核」的“品牌型号”按荣耀系列分大类：**WIN（最上）→ V Purse → Magic → 数字 → Play → 畅玩 → X → GT → Power → 其他**；每个系列下列出小类机型，再点进该机型的内核版本。39 个已内置载荷的内核全部映射到了机型（含 荣耀 X70i / X70 / Magic9 的 6.12.23/6.1.157 等新映射）。
- **荣耀 90 / 90 GT**：荣耀 90（REA-NX9，5.10.236-g71f3aedc8b92）接入第 5 条链 **CVE-2026-43499（GhostLock，rtmutex remove_waiter UAF）**，内置 GhostLock 的 exploit_static / kernelsu.ko / ksud 等（来源 cyrrp/honor90-ghostlock，上游已在 REA-NX9 验证；APP 内集成未实机验证），仅支持 KernelSU 官方管理器；荣耀 90 GT（MAG-AN00，5.15.104-gaca42938ab0b）已加入机型/内核条目，标注“需本机适配”（用「适配手机」生成 5.15 的 profile/ko-syms 后走 99491 链）。
- 无线调试：配对成功后无障碍服务会自动关闭配对弹窗；页面没有连接端口时会自动开关一次无线调试（最多 3 次）并确认“允许无线调试”提示后读取端口。**已有配对记录时**，点「一键配对」或「连接无线调试 → 用已配对记录连接」会跳过配对码，直接打开无线调试页：IP 未变时只读取/开关取端口，IP 变化时会重新获取无线调试页/当前 Wi-Fi 的 IP 并更新后再取端口（需已开启无障碍服务）。需要重新配对时仍可用通知栏输入配对码或手动填写 IP/端口/配对码。
- USB 调试电脑版已更新：支持 5 条链 **99491 / 98260 / 53361 / 143204 / 43499**，脚本会先识别设备/内核，再按当前内核只显示可用的漏洞链，并支持已安装管理器菜单；适配机型覆盖 6.12.58(g142/g3a7ac)、6.12.38(gfde)、6.12.81(g890797)、5.10.236(g71，荣耀90)；143204 与 43499 已打包进电脑端 ZIP。
- 荣耀 90 GT（gd1cdcc）143204 改用研究验证的优化载荷 `pwn_stage_c24t2`（scan_total=1、combo {2,3,4,7}、timing {0,2000}）并加 `REBIRTH_DELAYS=48 REBIRTH_SCAN_PASSES=128`，减少无效扫描/尝试；只对 gd1cdcc 使用，其他机型仍用通用 pwn_stage。
- 修复 APP 无法真正启动 pwn_stage：不再用 `&` 后台启动（ADB stream 关闭会杀掉子进程），改为独立线程保持 ADB Shell 通道在前台运行 pwn；用本机 Shell 读取 pwn_auto.log 监控（不再依赖易掉线的无线 ADB）；PWN_SUCCESS 后 kallsyms/ko_patch/insmod/root_stage 全部走本地 root socket。
- 修复 90 GT 误报“pwn_stage 仍在运行”：pidof 结果再用 /proc/<pid>/comm 确认进程名，只有确实叫 pwn_stage 才拦截，避免 pidof 误报导致 5 分钟后无法继续提权。
- 修复 90 GT 提权重试误报“已有 pwn_stage 在运行”：检测到已有 pwn 任务时不再先删除 pwn_auto.log，也不再启动第二个，只提示“任务仍在运行，请等待；超时/失败后完整重启”，避免抹掉正在跑的任务日志；提权/倒计时期间保持屏幕常亮并提示等待。
- 修复无线调试开关无法自动重新打开/自动/手动模式不触发开关：强制关开逻辑在开关关闭页面也能识别并重新打开；自动/手动模式即使显示已连接也可强制断开→关开无线调试→重连刷新端口；无障碍未开启时会提示并跳到设置；手动输入对话框增加“自动关开无线调试，显示 IP/端口”按钮。
- 修复刚开机十几秒点“开始提权”后按钮变暗像卡住：开机时长检查与倒计时提前到无线连接检查之前，并用本机 Shell 读取 uptime，点击后立即弹出等待倒计时/取消（之后再进行无线调试连接）。
- 无线调试入口改为“开启配对”（v3.18：菜单仅保留自动配对/连接、手动配对（开关无线调试）、手动输入 IP/端口/配对码；去掉“保底”字样和通知栏输入选项）：自动检测已配对/首次配对。自动=无障碍配对（配对后自动关开无线调试开关显示端口并连接）；手动=自动关开无线调试开关获取连接端口后直连（无需配对码）；手动输入 IP/端口/配对码保留。
- 手动配对无线调试支持“6 位配对码可留空”：已保存配对记录时，留空配对码并填无线调试主页的“连接端口”即可直接连接；填配对码时仍走配对流程并自动查找连接端口；端口预填上次连接端口，说明区分配对端口/连接端口。
- 修复无线调试配对码与 IP/端口不一致：通知栏配对时以当前“使用配对码配对设备”页面显示的 IP/端口为准，不再被已有配对记录/旧 mDNS 端口覆盖；再次点击“配对码生成”后也会更新为新页面地址，配对成功后再自动读取连接端口。
- 修复未满 5 分钟点击“开始提权”时系统状态先显示“正在提权”的问题：现在先显示“正在检查提权条件…”，开机不足 5 分钟只显示等待倒计时，真正开始漏洞链后才显示“正在提权”。
- 开机时长自动刷新：主界面“开机时长”每秒更新；荣耀 90 GT 在开机 5～10 分钟时自动附带“这个时间最合适”，进入/离开窗口会实时变化。
- 荣耀 90 GT（5.15.194 gd1cdcc）最佳提权时间提示：开机后 5～10 分钟时在设备“开机时长”显示“这个时间最合适”，提权确认/倒计时/超时警告都说明 5～10 分钟最佳窗口。
- 修复荣耀 90 GT（5.15.194 gd1cdcc）适配提取后被错误自动选到 99491、随后提示“本机生成适配文件不可用”的问题：该内核只支持 CVE-2026-143204，启动/提权时会强制使用 143204，99491 不再视为支持（也没有 profile/ko-syms 需求）。
- 成功率改为仓库统计：APP 不再显示本机成功率；每次临时 root 成功后把本次尝试/成功增量直接合并更新到 `community/stats/root-rate.json`（GitHub SHA 更新 / Gitee SHA 更新，失败下次成功重试）；APP 读取该仓库文件显示“仓库成功率”，无数据时显示 `—`（不回退本地）。
- 管理器更新与同步：管理器按包名识别，更新后仍能识别；主界面管理器选择器新增“管理器更新 / 已安装版本同步”，显示已安装与内置版本，可更新到内置 APK 或打开官方更新页；143204（含 90 GT）与 HOneClick125 流程优先从已安装管理器 APK 提取 ksud，LKO UAPI 动态读取 `ksud --version`（不再固定 UAPI 6），失败才回退内置 ksud。
- 修复“适配手机”提取与“本机适配文件已存在”：Shizuku/ADB 通道未连接但本 APP 已获 su 授权时，改用本地 `/system/bin/sh` + su 兜底读取分区；错误提示按真实原因区分（通道未连接 / 已 root 但 APP 未授权 / 真未 root）；90 GT 143204 提取后记住本机适配目录，不需要 profile/ko-syms，重新打开会显示“本机适配文件已存在”。
- CVE-2026-143204：新增 **荣耀 90 GT (MAG-AN00, 内核 5.15.194-android13-8-gd1cdcc28f0f7)** 的 PGS 流程（HOneClick `pwn_stage`/`root_payload` + `ko_patch` + `ksu-uar.ko` + `insmod allow_shell=1` + `root_stage.sh`）；管理器中 SukiSU Ultra / SukiSU Nova 使用 UAPI 6（已实测），KernelSU 官方使用 UAPI 5。检测到 90 GT 该内核时，漏洞链自动匹配 CVE-2026-143204。
- 本机镜像文件：新增 **荣耀 90 GT（MAG-AN00 / 11.0.0.125 / SP1C00E125R8P2，内核 5.15.194 gd1cdcc28f0f7）** 的设备资源；当 APP 检测到当前机型为 荣耀 90 GT 且系统指纹匹配该版本时，“适配手机”里显示 **“本机镜像文件”**（本机镜像参考），包含 A/B 两个槽的 boot / init_boot / vendor_boot / dtbo / vbmeta / vbmeta_system / vbmeta_vendor 共 14 个镜像，以及两槽共用的 vmlinux.btf 和 kernel-config.gz；文件从 GitHub release `device-resources-90gt-11.0.0.125` 下载。
- 选中的内核版本会实际控制漏洞链：g142 使用 99491 主链，3 个 g142/g3a7ac/gfde 内核使用 98260，14 个 HOneClick 125 内核使用 99491 exp125，8 个 HAPT 内核使用 99491 HAPT 引擎（key=value profile + 226 符号表），6.1.157 g12ec 使用 99491 JSON 引擎（ExtractKit profile + 379 符号表）；提权前校验所选版本是否等于当前设备实际内核。CVE-2026-143204 作为第四条漏洞链可手动选择，支持 6.12.81（g890797，SukiSU Nova 已验证成功）与 6.12.58（g142，未测），不会自动成为首选链；143204 链下不再限制管理器选择（KernelSU / KernelSU Next / SukiSU Ultra / SukiSU Nova 均可选），运行时会按当前所选管理器传入 UAR_MANAGER，且每次开机只允许运行一次。
- HOneClick 125 内核自动选择 SukiSU Nova；HAPT 内核使用所选管理器（KernelSU / KernelSU Next / SukiSU Ultra / SukiSU Nova 均可选，静态 profile，未实机验证）；其余未内置载荷的内核仍可通过“适配手机”尝试本机适配。
- 顶部“02 管理器”卡片右侧标签可切换管理器；已安装时点击卡片直接打开管理器，未安装时点击卡片调用内置管理器 APK 并打开系统安装页。
- 运行软件下载页可下载 Shizuku、Shizuku-Next 及 KernelSU 系管理器。
- 自助适配会尝试读取当前 boot 分区；Shizuku 只有 shell 权限，未获得临时 root 时会提示读取失败。

## 已支持机型

以下来自 APP 内置机型/内核表（`MainActivity` 的 `KERNELS`、`HONEY_KERNELS`、`MODEL_VERSIONS`）。
除“已验证”外均为实验适配；同一内核的不同荣耀机型共用同一漏洞链。

### 已验证（g142，6.12.58）

| 机型 | 型号 | 内核版本 | 漏洞链 | 状态 |
|---|---|---|---|---|
| 荣耀 WIN | AAP-AN00 | 6.12.58-android16-6-g142ddad31e60-abogki576095858-4k | CVE-2026-99491（g142）；CVE-2026-53361（备用） | 已验证 |
| 荣耀 MagicPad 3 Pro 13.3 英寸 | YLP-W00 | 6.12.58-android16-6-g142ddad31e60-abogki576095858-4k | CVE-2026-99491（g142）；CVE-2026-53361（备用） | 上游已验证 |
| 荣耀 Magic9 | MLY-AN00 | 6.12.58-android16-6-g142ddad31e60-abogki576095858-4k | CVE-2026-99491（g142）；CVE-2026-53361（备用） | 实验适配（同 g142 内核，未在 Magic9 验证） |

### HOneClick 125 内置载荷（14 个内核，实验；LKM 绑定 SukiSU Nova）

> AAP-125 已由 HOneClick 上游在 AAP-AN00（6.12.81-g890797）验证成功；其余 13 个内核未经本机实机验证。

| 机型 | 型号 | 内核 release | 载荷 | 状态 |
|---|---|---|---|---|
| 荣耀 WIN | AAP-AN00 | 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k | AAP-125 | 实验适配 |
| 荣耀 MagicPad 3 Pro 13.3 英寸 | YLP-W00 | 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k | AAP-125 | 实验适配 |
| 荣耀 Magic9 | MLY-AN00 | 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k | AAP-125 | 实验适配 |
| 荣耀 Magic8 Pro Air | LDY-AN00 | 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k | AAP-125 | 实验适配 |
| 荣耀 Magic8 Pro | BKQ-AN10 | 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k | AAP-125 | 实验适配 |
| 荣耀 WIN RT | AAK-AN00 | 6.6.139-android15-8-g160d27909d27-abogki586174352-4k | AAK-125 | 实验适配 |
| 荣耀 WIN RT2 | BRT-AN00 | 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k | AAP-125 | 实验适配 |
| 荣耀 200 | ELI-AN00 / N09 / N39 / N39I / TN00 | 5.15.194-android13-8-00038-g853eb7b6b965-ab15936612 | ELI-125 | 实验适配 |
| 荣耀 Magic V3 | FCP-AN10 / AN20 / N49 | 6.1.157-android14-11-g0587e0ec075e | FCP-125 | 实验适配 |
| 荣耀 MagicPad 3 12.5 英寸 | CGL-W00 / W10 / W60 | 6.1.157-android14-11-g17aaa32c57d4 | CGL-125 | 实验适配 |
| 荣耀 MagicPad 3 13.3 英寸 | CGA-W00 / W09 | 6.1.157-android14-11-g2089e0a5e930 | CGA-125 | 实验适配 |
| 荣耀 MagicPad 2 12.3 / 平板 GT Pro 12.3 | ROD2-W09 / W69 | 6.1.157-android14-11-gce4c681b9fb2 | ROD2-125 | 实验适配 |
| 荣耀 400 Pro | DNP-AN00 / N09 / N39 | 6.1.157-android14-11-ge27fb19dd3b8 | DNP-125 | 实验适配 |
| 荣耀平板 10 Pro 11.5 / V9 11.5 / GT 11.5 | ROL-W00 / W10 / W60 | 6.1.157-android14-11-gff6ee03ef986 | ROL-125 | 实验适配 |
| 荣耀 Magic9 超能版 | MLM-AN00 | 6.12.81-android16-6-g52d15df5db87-abogki576042287-4k | MLM-125 | 实验适配 |
| 荣耀 WIN2 | BRM-AN00 | 6.18.21-android17-5-gd8d5fa48deb7-abogki586114169-4k | BRM-125 | 实验适配 |
| 荣耀 600 Super | VKJ-AN00 / AN90 | 6.6.118-android15-8-gc901ea41aa32-ab15981388-4k | VKJ-125 | 实验适配 |
| 荣耀 WIN Turbo2 | BRS-AN00 | 6.6.139-android15-8-g51a21ba1eeac-abogki583315530-4k | BRS-125 | 实验适配 |

### CVE-2026-98260 备用链（实验）

| 机型 | 型号 | 内核版本 | 漏洞链 |
|---|---|---|---|
| 荣耀 MagicPad 3 Pro 13.3 英寸 | YLP-W00 | 6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k | CVE-2026-98260（备用） |
| 荣耀 MagicPad 3 Pro 13.3 英寸 | YLP-W00 | 6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k | CVE-2026-98260（备用） |
| 荣耀 Magic9 | MLY-AN00 | 6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k | CVE-2026-98260（备用） |
| 荣耀 Magic8 Pro | BKQ-AN10 | 6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k | CVE-2026-98260（备用） |
| 荣耀 WIN RT2 | BRT-AN00 | 6.12.58-android16-6-g3a7ac1674240-abogki541502914-4k | CVE-2026-98260（备用） |

### HAPT 99491 内置载荷（静态 profile，未实机验证）

来自 hapt-99491 v2.1.2 的每内核 profile 与符号表，APP 内置运行引擎（exp99491，按所选管理器提取 ksud/LKM）：

| 机型 | 型号 | 内核版本 | token |
|---|---|---|---|
| 荣耀 Magic9 Pro Max | WKL-AN20 / WKL-AN80 | 6.18.21-android17-5-g928d1bb4f1d7-abogki542339678-4k | g928d1bb4f1d7 |
| 荣耀 Magic9 Pro Max | WKL-AN20 / WKL-AN80 | 6.18.21-android17-5-gfee2325de189-abogki572422516-4k | gfee2325de189 |
| 荣耀 Magic8 Pro Air | LDY-AN00 | 6.12.38-android16-5-g4b3671e1f5b7-abogki460618149-4k | g4b3671e1f5b7 |
| 荣耀 MagicPad 3 Pro 13.3 英寸 | YLP-W00 | 6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k | gfde7767f6ef6 |
| 荣耀 Magic9 | MLY-AN00 | 6.12.23-android16-5-gcd85666d7884-abogki452537391-4k | gcd85666d7884 |
| 荣耀 WIN RT | AAK-AN00 | 6.6.89-android15-8-g082e5a98dac1-abogki463734347-4k | g082e5a98dac1 |
| 荣耀 GT | AMG-AN00 | 6.1.157-android14-11-g2646292297b1 | g2646292297b1 |
| 荣耀 X70 | MTN-AN00 | 6.1.157-android14-11-g19a495a97bff | g19a495a97bff |

另：以下内核内置 ExtractKit 的 `ek99491tracefs` JSON profile 与
ko-syms 表（MIT License，见 `assets/cve99491builtin/`），走现有 99491 JSON
引擎；均为静态 profile，未在本机实机验证：
- `6.1.157-android14-11-g12ec16899c1d`（荣耀 X70 MTN）
- `6.1.157-android14-11-g8ad5c88ab453`（荣耀 X70 MTN）
- `6.6.118-android15-8-ga812a1946391-abogki576098434-4k`（荣耀 WIN RT / X70 Pro Max）

本次另外扩展的 HAPT 内置内核（静态、未实机验证）：
- 荣耀 600（MEY/MEP/AAK）：`6.6.118-g554929766a0d`
- 荣耀 LYN-AN00：`6.6.118-g893e848657cc`
- 荣耀 GT Pro（VKJ-AN90）：`6.6.118-gf17133276a57`
- 荣耀 200 Pro：`6.1.157-g8d63307071ad`、`6.1.157-g7d3922fade43`
- 荣耀 400 Pro（DNP）：`6.1.157-g3306a328b7be`、`6.1.99-g54d40b4fb287`
- 荣耀 Magic V3（FCP）：`6.1.157-g77f76e323a02`
- 荣耀 Magic6（BVL）：`6.1.157-g84ffa64b710b`、`6.1.99-gce84935796c9`
- 荣耀 GT（AMG）：`6.1.157-g08de1e2b38ba`、`6.1.99-g5859fbdbad8c`

当前内核列表内的所有内核都已有内置载荷；新的内核仍可用「适配手机」生成
`profile.json` / `ko-syms.txt` 后走 99491 链。

- 新内核（如 6.1.157-android14-11-gc7dd3fa941b3-ab15371444，HONOR CGA-W00 / MagicPad 3 13.3）可先用「适配手机」生成 `profile.json` / `ko-syms.txt`，再走 CVE-2026-99491 链（实验，未实机验证）。
- 适配运行时 v2 支持 5.15 / 6.1 / 6.6 / 6.12 / 6.18 内核的符号模板（按 KMI 自动选择）。

## 当前支持范围

### CVE-2026-99491

- 已验证：荣耀 WIN（AAP-AN00）、荣耀 MagicPad 3 Pro 13.3 英寸（YLP-W00），g142 内核。
- HOneClick 125：14 个内核（5.15.194 ELI、6.1.157 FCP/CGL/CGA/ROD2/DNP/BVL/ROL、6.12.81 MLM/AAP、6.18.21 BRM、6.6.118 VKJ、6.6.139 AAK/BRS）接入 HOneClick 2.1 Beta 2 的 99491/125 载荷，LKM 实际绑定 SukiSU Nova；AAP-125 已由 HOneClick 在 AAP-AN00（g890797）上验证成功。
- 实验适配：荣耀 Magic9、荣耀 Magic9 Pro Max、荣耀 Magic8 Pro Air、荣耀 Magic8 Pro、荣耀 WIN RT、荣耀 WIN RT2、荣耀 GT、荣耀 X70。
- 上述 g142 与 HOneClick 125 之外的内核可在“适配手机”生成 `profile.json` / `ko-syms.txt` 后自动接入本机 99491 链，但这些本机生成适配尚未实机验证。
- 适配运行时 v2 按内核 KMI（5.15 / 6.1 / 6.6 / 6.12 / 6.18）选择 ko-syms 符号模板，修复 6.1 内核因缺少 6.12 符号（如 `__alloc_pages_noprof`、`__kmalloc_cache_noprof`、`mem_alloc_profiling_key`、`sized_strscpy`）而在 gen_syms 失败的问题。
  - 例：6.1.157-android14-11-gc7dd3fa941b3-ab15371444（HONOR CGA-W00，MagicPad 3 13.3）尚无内置 HOneClick 125 载荷，先用「适配手机」生成 profile / ko-syms 后走 99491 链（实验，未实机验证）。

### CVE-2026-98260

- 已验证：荣耀 MagicPad 3 Pro 13.3 英寸（YLP-W00），g142 / g3a7ac / gfde。
- 实验适配：荣耀 WIN（AAP-AN00，g142）、荣耀 Magic9（MLY-AN00，g142/g3a7ac）、荣耀 Magic8 Pro（BKQ-AN10，g3a7ac）、荣耀 WIN RT2（BRT-AN00，g3a7ac）。
- 需要 KernelSU 官方管理器。当前只在 YLP-W00 上公开验证，其他机型需要实测。

### CVE-2026-53361

- 当前引擎仅 g142。
- 公开验证目标为 YLP-W00；AAP-AN00 上此前未验证成功，作为实验备用链提供。
- 需要 KernelSU 官方管理器。

## 设备镜像文件使用说明

[`device-resources-6.12.81`](https://github.com/LJ6776/HonorTempRoot/releases/tag/device-resources-6.12.81) Release 中的 6 个分区镜像是荣耀 WIN（AAP-AN00）在 **MagicOS 11.0.0.125 / 6.12.81-g890797** 下的 A/B 两槽原始镜像；当前设备启动 **A 槽**，B 槽为备用槽，两槽镜像内容一致。它们**不是已经打好永久 root 补丁的镜像**。另附两槽共用的 `vmlinux.btf` 和 `kernel-config.gz`，它们不是可刷写镜像，只用于生成临时 root 的 profile / ko-syms 适配资料。发布还附带 `device-info.json`，内含系统指纹、内核版本和各文件 SHA-256。

### 文件作用

- `boot_a.img` / `boot_b.img`：A/B 槽 boot 分区镜像，包含内核和启动数据；当前 A 槽，B 槽为备用槽；两槽内容一致。
- `init_boot_a.img` / `init_boot_b.img`：A/B 槽 init_boot 镜像，包含通用 ramdisk；部分 Android 13+ 设备的永久 root 方案会修改该分区，具体以工具实际检测为准。
- `vendor_boot_a.img` / `vendor_boot_b.img`：A/B 槽 vendor_boot 镜像，包含厂商 ramdisk/DTB 等；通常不是 root 补丁目标，主要用于恢复、分析和救砖。
- `vmlinux.btf`：当前内核的 BTF 类型信息，不是可刷写镜像；用于配合 `boot.img` 生成临时 root 的 `profile` / `ko-syms` 适配资料。
- `kernel-config.gz`：当前内核配置，不是可刷写镜像；用于生成适配资料时判断内核配置项。
- A 槽文件与 B 槽文件对应；文件名中的 `_a` / `_b` 必须与实际槽位一致。

### 使用前必须确认

1. 必须是**同一机型、同一系统指纹、同一内核**；系统或内核不匹配时不要刷入。
2. 当前启动槽位为 **A 槽**，只刷 A 槽对应镜像；不要拿 B 槽镜像混刷 A 槽，反之亦然。当前这两个槽镜像内容相同，但刷写时仍必须按实际槽位选择。
3. 确认 bootloader 已解锁；**未解锁时不要刷入修补过的 `boot` / `init_boot` 等未签名镜像**，会通不过 bootloader 校验，可能导致无法开机、需要救砖或送修，个别机型可能永久变砖。解锁可能清除数据并失去保修。
4. 刷写前保留原文件并核对 SHA-256；建议先做完整备份。

### 永久 root 与恢复

- 当前 APP 的临时 root 不需要刷这些镜像。
- 永久 root 请按 KernelSU / APatch 的官方文档，使用对应工具对正确的 boot 或 init_boot 镜像打补丁后再刷；不要直接刷未打补丁的原厂镜像来获取 root。
- `vendor_boot` 通常不用于 root 补丁，仅在恢复或工具明确要求时刷入。
- 恢复原厂时只刷对应槽位的镜像；刷错可能导致无法开机、数据损坏或需要救砖。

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
