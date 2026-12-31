package com.aap.temproot;

import android.content.Context;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

/** Selects the privileged shell backend: Shizuku or on-device wireless ADB. */
public final class Shell {
    public static final int MODE_SHIZUKU = 0;
    public static final int MODE_ADB = 1;
    public static final int MODE_USB = 2;

    private static int mode = MODE_SHIZUKU;

    public static void setMode(int m) {
        mode = (m == MODE_ADB || m == MODE_USB) ? m : MODE_SHIZUKU;
    }

    public static int getMode() {
        return mode;
    }

    public static boolean isAdb() {
        return mode == MODE_ADB;
    }

    public static boolean isUsb() {
        return mode == MODE_USB;
    }

    public static boolean ready() {
        if (isUsb()) return false;
        return isAdb() ? LocalAdb.isConnected() : Shz.ready();
    }

    public static String exec(String cmd) {
        return exec(cmd, 0L);
    }

    /** Run on this device without needing the Shizuku/ADB shell channel. */
    public static String execLocal(String cmd, long timeoutMs) {
        return localExec(cmd, timeoutMs);
    }

    public static String exec(String cmd, long timeoutMs) {
        if (isUsb()) return "__ERR__ USB 模式需要由电脑端 ADB 执行\n";
        if (isAdb()) {
            if (LocalAdb.isConnected()) return LocalAdb.exec(cmd, timeoutMs);
            // The app may already have SukiSU/KernelSU root even though the
            // Shizuku/ADB shell channel is not connected.  Try the local
            // /system/bin/sh + su path; commands that already invoke `su`
            // run as-is, other commands are wrapped with `su -c` so storage
            // writes to /sdcard/Download/DSH-Go also work.
            return localRootExec(cmd, timeoutMs);
        }
        return Shz.exec(cmd);
    }

    private static String localRootExec(String cmd, long timeoutMs) {
        String trimmed = cmd.trim();
        if (trimmed.startsWith("su ") || trimmed.startsWith("su\t")) {
            return localExec(cmd, timeoutMs);
        }
        String quoted = cmd.replace("'", "'\\''");
        String rootOut = localExec("su -c '" + quoted + "'", timeoutMs);
        if (rootOut.contains("Permission denied")
                || rootOut.contains("inaccessible or not found")
                || rootOut.contains("su: ")
                || rootOut.contains("__ERR__ 本地命令")) {
            return localExec(cmd, timeoutMs);
        }
        return rootOut;
    }

    private static String localExec(final String cmd, long timeoutMs) {
        Process p = null;
        try {
            p = new ProcessBuilder("/system/bin/sh", "-c", cmd)
                    .redirectErrorStream(true)
                    .start();
            final InputStream in = p.getInputStream();
            final StringBuilder sb = new StringBuilder();
            Thread t = new Thread(new Runnable() {
                public void run() {
                    try {
                        byte[] buf = new byte[4096];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            sb.append(new String(buf, 0, n, "UTF-8"));
                        }
                    } catch (Throwable ignored) {}
                }
            });
            t.start();
            long wait = timeoutMs > 0 ? timeoutMs : 120000L;
            boolean done;
            try {
                done = p.waitFor(wait, TimeUnit.MILLISECONDS);
            } catch (Throwable e) {
                done = false;
            }
            if (!done) {
                try { p.destroy(); p.waitFor(2, TimeUnit.SECONDS); } catch (Throwable ignored) {}
            }
            try { t.join(2000L); } catch (Throwable ignored) {}
            String out = sb.toString();
            if (!done) out = out + "__ERR__ 本地命令超时\n";
            return out;
        } catch (Throwable e) {
            if (p != null) { try { p.destroy(); } catch (Throwable ignored) {} }
            return "__ERR__ 本地命令失败: " + e + "\n";
        }
    }

    public static String status() {
        if (isUsb()) return "USB 模式：由电脑端 ADB 执行\n";
        return isAdb() ? LocalAdb.status() : Shz.status();
    }

    /** Called once at application start to prepare the direct ADB key material. */
    public static void init(Context ctx) {
        LocalAdb.init(ctx);
    }

    private Shell() {}
}
