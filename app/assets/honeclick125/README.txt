HOneClick 2.1 Beta 2 exp125 payloads
====================================

Source: https://github.com/superboyyy/HOneClick (release v2.1-beta2)
Manager bundle: SukiSU Ultra (com.sukisu.ultra)

Supported 125 labels:
  AAK-125, AAP-125, BRM-125, BRS-125, BVL-125, CGA-125, CGL-125, DNP-125,
  ELI-125, FCP-125, MLM-125, ROD2-125, ROL-125, VKJ-125

Layout:
  exp/<label>       per-kernel exp125 binary
  lkm/<label>.ko    SukiSU Ultra LKM for that kernel
  syms/<label>.txt  compatible symbol table
  ko_patch, ksu_grant, ksu_grant.sh, ksud, root_stage.sh  shared helpers

The app stages:
  HONOR_WORK=/data/local/tmp/honor125
  exp125 --stage pwn --no-avc --spray 512
  ksu_grant

The payloads were copied from HOneClick 2.1 Beta 2 and verified for AAP-125
(HONOR AAP-AN00, 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k) by a
successful HOneClick 2.1 Beta 2 root session.

HOneClick is MIT-licensed for its original code. The CVE-2026-99491 research
and KernelSU/SukiSU components retain their upstream terms; this bundle is
included only for authorized personal-device research and is not an official
HOneClick, KernelSU, or SukiSU release.
