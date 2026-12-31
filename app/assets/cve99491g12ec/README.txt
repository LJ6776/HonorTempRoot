CVE-2026-99491 built-in profile for 6.1.157-android14-11-g12ec16899c1d
======================================================================

Source: https://github.com/Subtle-profound/ExtractKit (MIT License; see LICENSE)
Data:  app/src/main/assets/payload/ek99491tracefs/
  profiles/ek99491tracefs-6.1.157-android14-11-g12ec16899c1d.json
  ek99491tracefs_syms-6.1.157-android14-11-g12ec16899c1d.txt

The JSON profile matches the CVE-2026-99491 (FANXIAOCHAO) JSON profile
schema used by the app's own exp engine.  The syms table is the ko-syms
UND-union for the same exact kernel build (format 1 header included).

This adds the last unsupported Honor kernel (荣耀 X70 MTN-AN00 build) to
the 99491 built-in payload list.  Static profile: not device-verified here.
