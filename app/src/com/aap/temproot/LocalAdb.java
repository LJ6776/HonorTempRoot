package com.aap.temproot;

import android.content.Context;
import android.os.Build;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;
import io.github.muntashirakon.adb.AdbStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.concurrent.TimeUnit;

/**
 * Direct ADB-over-wireless transport. It connects to the phone's own adbd
 * (wireless debugging) and executes shell commands without Shizuku.
 */
public final class LocalAdb {
    private static volatile AdbManager manager;
    private static volatile boolean connected;

    private static final class AdbManager extends AbsAdbConnectionManager {
        private final PrivateKey key;
        private final Certificate cert;

        AdbManager(Context ctx) throws Exception {
            InputStream kin = ctx.getAssets().open("adb/adbkey.pk8");
            InputStream cin = ctx.getAssets().open("adb/adbcert.der");
            try {
                ByteArrayOutputStream ko = new ByteArrayOutputStream();
                byte[] b = new byte[8192];
                int n;
                while ((n = kin.read(b)) > 0) ko.write(b, 0, n);
                ByteArrayOutputStream co = new ByteArrayOutputStream();
                while ((n = cin.read(b)) > 0) co.write(b, 0, n);
                key = KeyFactory.getInstance("RSA")
                        .generatePrivate(new PKCS8EncodedKeySpec(ko.toByteArray()));
                cert = CertificateFactory.getInstance("X.509")
                        .generateCertificate(new java.io.ByteArrayInputStream(co.toByteArray()));
            } finally {
                kin.close();
                cin.close();
            }
            setApi(Build.VERSION.SDK_INT);
            setTimeout(25, TimeUnit.SECONDS);
            setThrowOnUnauthorised(true);
        }

        protected PrivateKey getPrivateKey() { return key; }
        protected Certificate getCertificate() { return cert; }
        protected String getDeviceName() { return "HonorTempRoot"; }
    }

    public static boolean init(Context ctx) {
        if (manager != null) return true;
        synchronized (LocalAdb.class) {
            if (manager == null) {
                try {
                    manager = new AdbManager(ctx.getApplicationContext());
                } catch (Throwable t) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Cached connection state. Never call AdbManager.isConnected() here: the
     * upstream library holds its internal monitor for the whole 25-second
     * connect()/pair() call, so querying it on the UI thread freezes the app.
     */
    public static boolean isConnected() {
        return connected && manager != null;
    }

    public static String status() {
        if (manager == null) return "ADB 未初始化\n";
        StringBuilder sb = new StringBuilder();
        sb.append("adb connected = ").append(connected).append("\n");
        sb.append("adb host      = ").append(manager.getHostAddress()).append("\n");
        return sb.toString();
    }

    public static synchronized boolean pair(String host, int port, String code) throws Exception {
        if (manager == null) return false;
        return manager.pair(host, port, code);
    }

    public static synchronized boolean connect(String host, int port) throws Exception {
        if (manager == null) return false;
        // Calling connect() while the library already holds a connection makes
        // needNoNewConnection() return true -> connect() returns false, which
        // used to clear our cached flag and made a working connection look
        // "disconnected". Treat an existing connection as success.
        if (manager.isConnected()) {
            connected = true;
            android.util.Log.i("LocalAdb", "connect " + host + ":" + port
                    + " -> already connected");
            return true;
        }
        connected = false;
        try { manager.disconnect(); } catch (Throwable ignored) {}
        android.util.Log.i("LocalAdb", "connect " + host + ":" + port + " ...");
        boolean ok = manager.connect(host, port);
        android.util.Log.i("LocalAdb", "connect " + host + ":" + port
                + " -> " + ok);
        connected = ok;
        return ok;
    }

    /**
     * Worker-thread liveness probe. Socket.isConnected() stays true after the
     * peer drops, so the only reliable check is running a trivial shell
     * command. Marks the connection dead when the probe fails.
     */
    public static boolean probeAlive() {
        if (manager == null || !connected) return false;
        String out = exec("echo __alive__", 8000L);
        boolean ok = out.contains("__alive__");
        if (!ok) connected = false;
        return ok;
    }

    public static void disconnect() {
        connected = false;
        if (manager == null) return;
        synchronized (LocalAdb.class) {
            try { manager.disconnect(); } catch (Throwable ignored) {}
        }
    }

    private static final long DEFAULT_EXEC_TIMEOUT_MS = 1200000L;

    public static String exec(String cmd) {
        return exec(cmd, DEFAULT_EXEC_TIMEOUT_MS);
    }

    /**
     * Runs a shell command over the wireless ADB stream. If timeoutMs > 0 and
     * the stream produces nothing / does not finish within that time, the
     * connection is treated as dead and an __ERR__ marker is returned instead
     * of blocking forever (a stalled stream used to freeze the whole root flow
     * with no progress output).
     */
    public static String exec(final String cmd, final long timeoutMs) {
        final long effectiveTimeout = timeoutMs > 0 ? timeoutMs : DEFAULT_EXEC_TIMEOUT_MS;
        StringBuilder sb = new StringBuilder();
        AdbStream stream = null;
        boolean completed = false;
        final java.util.concurrent.atomic.AtomicBoolean timedOut =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        Thread watchdog = null;
        try {
            if (manager == null || !connected) {
                return "__ERR__ADB 未连接\n";
            }
            final AdbStream opened = manager.openStream("shell:" + cmd);
            stream = opened;
            if (effectiveTimeout > 0) {
                watchdog = new Thread(new Runnable() {
                    public void run() {
                        try {
                            Thread.sleep(effectiveTimeout);
                        } catch (InterruptedException e) {
                            return;
                        }
                        timedOut.set(true);
                        connected = false;
                        try { opened.close(); } catch (Throwable ignored) {}
                        try { manager.disconnect(); } catch (Throwable ignored) {}
                    }
                });
                watchdog.setDaemon(true);
                watchdog.start();
            }
            InputStream in = stream.openInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            try {
                while ((n = in.read(b)) != -1) out.write(b, 0, n);
            } catch (java.io.IOException ioe) {
                if (timedOut.get()) throw ioe;
                // The library's AdbStream.read() throws "Stream closed." when
                // the remote closes the stream after the command finishes
                // while we are blocked waiting for EOF. That is normal
                // end-of-output, not a dropped connection — treating it as a
                // failure made the liveness heartbeat reconnect every 4 s.
                boolean streamEnded = String.valueOf(ioe.getMessage())
                        .contains("Stream closed");
                boolean alive = false;
                try { alive = manager.isConnected(); } catch (Throwable ignored) {}
                if (!streamEnded || (out.size() == 0 && !alive)) throw ioe;
            }
            String text = new String(out.toByteArray(), StandardCharsets.UTF_8);
            sb.append(text);
            completed = true;
        } catch (Throwable t) {
            connected = false;
            if (timedOut.get()) {
                sb.append("__ERR__命令超时（").append(effectiveTimeout / 1000L)
                        .append(" 秒无响应，无线调试连接可能已断开）\n");
            } else {
                sb.append("__ERR__").append(t).append("\n");
            }
        } finally {
            if (watchdog != null) watchdog.interrupt();
            if (stream != null) {
                try { stream.close(); } catch (Throwable ignored) {}
            }
        }
        if (completed) {
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') sb.append('\n');
            sb.append("__EXIT__0\n");
        }
        return sb.toString();
    }

    private LocalAdb() {}
}
