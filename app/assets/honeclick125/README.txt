HOneClick 2.1 Beta 2 PNM-125 payload
====================================

Source: https://github.com/superboyyy/HOneClick (release v2.1-beta2)
Verified on: HONOR AAP-AN00, 6.12.81-android16-6-g890797cbdad4-abogki586174351-4k
Manager bundle: SukiSU Ultra (com.sukisu.ultra)

These files are the assets staged by HOneClick in a successful root session:
  /data/local/tmp/honor-run-6c64ce63aa

The phone app runs:
  exp125 --stage pwn --no-avc --spray 512
and then:
  ksu_grant

HOneClick is MIT-licensed for its original code. The CVE-2026-99491 research
and KernelSU/SukiSU components retain their upstream terms; this bundle is
included only for authorized personal-device research and is not an official
HOneClick, KernelSU, or SukiSU release.

SHA-256:
d285482a5a971bc8810a85b21faed2ae8cf9451ece22932c58210740aae59087  exp125
2d39eec056f5893c794fb7fe96cb4dc237418d961e2d83ee5f54b456aa99b36e  ko_patch
06b0697ef9b515cf29425b7ace5902d32d3325ea76f0a9c69edb7f3217e1c550  ko_syms-125.txt
669eca7dad156c407ccb6c85a58bf1d6e05e409e7c4db119cace9b0e4b0c906f  ksu-template-125.ko
ddb5fa4ab100f49e24248423983a7875b34ffa0d3efc649a76ee5e38271e0d4f  ksu_grant
20eb77f225b91c344c1d8d7e99f029f570fe649b1c74bc59f9c0f31b91858271  ksu_grant.sh
dec34535789f28e3ecda2788618a2e57c70f77b17b5ce129ff50026b9ba42f35  ksud
15f6840970a97ceb9d0876dc8061a3934a6585001f3853a8366b9481f0a1b20d  root_stage.sh
