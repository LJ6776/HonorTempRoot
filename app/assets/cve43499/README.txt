CVE-2026-43499 GhostLock bundle for HONOR 90 (REA-NX9)
=======================================================
Source: https://github.com/cyrrp/honor90-ghostlock (GhostLock / CVE-2026-43499
rtmutex remove_waiter UAF; upstream GhostLock by yakidango-official).
Verified by the upstream project on MagicOS 9.0.0.211, kernel
5.10.236-android12-9-00006-g71f3aedc8b92-ab14427738 (pure AOSP GKI).
Contents: setup.sh (device/PC driver), manifest, exploits/9.0.0.211/exploit
(exploit_static), kernelsu.ko/ksud/load_ko/magiskpolicy/kmsg_dumper/ksu_rules/
ksu_loader.tmpl. The app runs setup.sh directly from the Shizuku shell.
