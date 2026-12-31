# 成功率统计（仓库汇总）

APP 不再显示本机成功率；**每次临时 root 成功后**，APP 会把“自上次成功上报以来的尝试次数与成功次数”作为增量直接合并进 `community/stats/root-rate.json`（GitHub / Gitee），不包含个人数据。

- 失败尝试会累计进 `attempts`，直到下一次成功一起上报，所以成功率分母包含失败次数。
- 文件格式：`model|kernel -> { attempts, successes, rate }`；成功率 = `successes / attempts`。
- APP 显示“仓库成功率”时读取的就是这个文件；无数据时显示 `—`，不会回退到本机统计。
- 并发更新时 APP 会先读取仓库当前内容再合并写入（GitHub 使用 SHA 更新，Gitee 使用 access_token + SHA）。
