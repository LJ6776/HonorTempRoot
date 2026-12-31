CVE-2026-99491 HAPT per-kernel profiles and symbol tables
==========================================================

Source: https://github.com/FatBrother1/hapt-99491 (release v2.1.2)
Base: Aoki-Shinshi/CVE-2026-99491 (GPL-2.0-only) and the public
FANXIAOCHAO adaptation.  The exp99491 binary here was rebuilt from the
shipped GPL source with only two changes:
  - ensure_ksud() prefers the staged manager ksud (CVE99491_KSUD) over a
    possibly stale /data/adb/ksud from another manager;
  - userspace install also runs "ksud feature set su_compat 1" and moves
    a non-directory /data/adb/ksu{,/bin} aside like the 99491 fork does.

Per-kernel files (profile-<token>, syms-<token>) are copied from the
HAPT per-kernel release zip for the 6.18.21 / 6.12.38 / 6.12.23 /
6.6.89 / 6.1.157 builds that had no built-in 99491 payload before.
They are static (generated from the kernel image, not device-verified).
