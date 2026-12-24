package com.aap.temproot;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional one-tap wireless-debugging pairing helper.
 *
 * Android does not expose the six-digit pairing code to ordinary apps. When
 * the user explicitly arms one-tap pairing, this service reads the system
 * pairing dialog, submits the code while that dialog is still in the
 * foreground, then closes the dialog and reads the connection port from the
 * Wireless debugging main page.
 *
 * Scanning runs on accessibility events AND on a periodic timer, because
 * some ROMs do not deliver content-changed events reliably. All reads are
 * gated behind user-armed flags with hard timeouts.
 */
public final class PairingAccessibilityService extends AccessibilityService {
    private static final long PAIR_ARM_TIMEOUT_MS = 5L * 60L * 1000L;
    private static final long CONNECT_ARM_TIMEOUT_MS = 3L * 60L * 1000L;
    private static final long SCAN_INTERVAL_MS = 800L;
    private static final long BACK_MIN_INTERVAL_MS = 1500L;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable periodicScan = new Runnable() {
        public void run() {
            SharedPreferences sp = getSharedPreferences("temp_root", MODE_PRIVATE);
            boolean pairArmed = sp.getBoolean("pair_auto_armed", false);
            boolean connectArmed = sp.getBoolean("connect_port_auto_armed", false);
            if (pairArmed) handlePairing(sp);
            else if (connectArmed) scanConnectionPort(sp);
            if (pairArmed || connectArmed) main.postDelayed(this, SCAN_INTERVAL_MS);
        }
    };
    private boolean loopRunning;
    private long lastScanElapsed;
    private long lastBackElapsed;
    private volatile boolean attempting;

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        startLoop();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        startLoop();
        if (event == null) return;
        CharSequence eventPackage = event.getPackageName();
        if (eventPackage != null && getPackageName().contentEquals(eventPackage)) return;
        SharedPreferences sp = getSharedPreferences("temp_root", MODE_PRIVATE);
        if (sp.getBoolean("pair_auto_armed", false)) handlePairing(sp);
        else if (sp.getBoolean("connect_port_auto_armed", false)) scanConnectionPort(sp);
    }

    private synchronized void startLoop() {
        if (loopRunning) return;
        loopRunning = true;
        main.postDelayed(periodicScan, SCAN_INTERVAL_MS);
    }

    private static String currentWifiIPv4() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> ifaces =
                    java.net.NetworkInterface.getNetworkInterfaces();
            java.net.InetAddress first = null;
            while (ifaces != null && ifaces.hasMoreElements()) {
                java.net.NetworkInterface nif = ifaces.nextElement();
                if (nif.isLoopback() || !nif.isUp()) continue;
                java.util.Enumeration<java.net.InetAddress> addrs = nif.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    java.net.InetAddress a = addrs.nextElement();
                    if (a.isLoopbackAddress() || !(a instanceof java.net.Inet4Address)) continue;
                    String ip = a.getHostAddress();
                    int zone = ip.indexOf('%');
                    if (zone > 0) ip = ip.substring(0, zone);
                    if (nif.getName() != null && nif.getName().startsWith("wlan")) return ip;
                    if (first == null) first = a;
                }
            }
            if (first != null) return first.getHostAddress();
        } catch (Throwable ignored) {}
        return "127.0.0.1";
    }

    private void handlePairing(SharedPreferences sp) {
        long armedAt = sp.getLong("pair_auto_armed_time", 0);
        if (armedAt > 0 && System.currentTimeMillis() - armedAt > PAIR_ARM_TIMEOUT_MS) {
            sp.edit().putBoolean("pair_auto_armed", false).apply();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastScanElapsed < 600) return;
        lastScanElapsed = now;
        String text = readActiveWindowText();
        if (text == null) return;
        PairingCodeParser.Info info = PairingCodeParser.parse(text);
        if (info == null || info.code == null) return;

        String host = info.host;
        int port = info.port;
        if (host == null || host.isEmpty() || port <= 0 || port > 65535) {
            host = sp.getString("adb_host", "");
            try {
                port = Integer.parseInt(sp.getString("adb_pair_port", ""));
            } catch (Throwable t) {
                port = -1;
            }
        }
        if (host == null || host.isEmpty() || port <= 0 || port > 65535) return;
        if (attempting) return;

        attempting = true;
        sp.edit().putBoolean("pair_auto_armed", false)
                .putString("adb_host", host)
                .putString("adb_pair_port", String.valueOf(port))
                .apply();

        final String fHost = host;
        final int fPort = port;
        final String fCode = info.code;
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                try {
                    LocalAdb.init(getApplicationContext());
                    ok = LocalAdb.pair(fHost, fPort, fCode);
                    if (!ok) err = "ADB 未接受配对（配对码或端口可能已失效）";
                } catch (Throwable t) {
                    err = t instanceof ConnectException
                            ? "配对端口已失效或被关闭；请重新打开系统配对码页面"
                            : t.toString();
                }
                long now2 = System.currentTimeMillis();
                long lastSuccess = sp.getLong("pair_last_success_time", 0);
                // A failed retry (e.g. the dialog already closed and the port
                // died) must not overwrite a successful pairing recorded
                // moments earlier.
                boolean keepSuccess = !ok && lastSuccess > 0
                        && now2 - lastSuccess < 10 * 60 * 1000L;
                if (ok) {
                    lastSuccess = now2;
                }
                if (!keepSuccess) {
                    sp.edit().putBoolean("pair_result_ok", ok)
                            .putString("pair_result_error", err)
                            .putLong("pair_result_time", now2)
                            .putBoolean("pair_prompt_pending", false)
                            .apply();
                }
                sp.edit().putLong("pair_last_success_time", lastSuccess)
                        .apply();
                if (ok) {
                    sp.edit().putBoolean("connect_port_auto_armed", true)
                            .putLong("connect_port_auto_armed_time",
                                    System.currentTimeMillis()).apply();
                    startLoop();
                }
                try { PairNotifier.cancelPairing(getApplicationContext()); } catch (Throwable ignored) {}
                try { PairNotifier.postResult(getApplicationContext(), ok, err); } catch (Throwable ignored) {}
                final boolean finalOk = ok;
                final String finalErr = err;
                main.post(new Runnable() {
                    public void run() {
                        Toast.makeText(getApplicationContext(),
                                finalOk
                                        ? "配对成功，请停留在系统无线调试页面，APP 正在读取连接端口"
                                        : "一键配对失败: " + finalErr,
                                Toast.LENGTH_LONG).show();
                    }
                });
                if (ok) main.postDelayed(new Runnable() {
                    public void run() {
                        closePairingDialogIfNeededAndScan(sp);
                    }
                }, 700L);
                attempting = false;
            }
        }).start();
    }

    private void closePairingDialogIfNeededAndScan(SharedPreferences sp) {
        String text = readActiveWindowText();
        boolean pairingPage = text != null && PairingCodeParser.parse(text) != null;
        if (pairingPage) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastBackElapsed > BACK_MIN_INTERVAL_MS) {
                lastBackElapsed = now;
                performGlobalAction(GLOBAL_ACTION_BACK);
            }
        }
    }

    private void scanConnectionPort(SharedPreferences sp) {
        long armedAt = sp.getLong("connect_port_auto_armed_time", 0);
        if (armedAt > 0 && System.currentTimeMillis() - armedAt > CONNECT_ARM_TIMEOUT_MS) {
            sp.edit().putBoolean("connect_port_auto_armed", false).apply();
            return;
        }
        if (attempting) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastScanElapsed < 600) return;
        lastScanElapsed = now;
        String text = readActiveWindowText();
        if (text == null) return;
        int excludePort = -1;
        try {
            excludePort = Integer.parseInt(sp.getString("adb_pair_port", "-1"));
        } catch (Throwable ignored) {}
        // The connection port usually stays unchanged while wireless debugging
        // stays on, so try the last known connect port before reading the UI.
        String savedHost = currentWifiIPv4();
        int savedPort = -1;
        try {
            savedPort = Integer.parseInt(sp.getString("adb_connect_port", "-1"));
        } catch (Throwable ignored) {}
        if (savedPort > 0 && savedPort != excludePort) {
            if (tryConnect(sp, savedHost, savedPort)) return;
        }
        PairingCodeParser.Info info = PairingCodeParser.parseConnectionPort(text, excludePort);
        if (info == null || info.host == null || info.host.isEmpty()
                || info.port <= 0 || info.port > 65535) return;

        attempting = true;
        final String host = currentWifiIPv4();
        sp.edit().putString("adb_host", host)
                .putString("adb_connect_port", String.valueOf(info.port))
                .apply();
        final int port = info.port;
        tryConnect(sp, host, port);
    }

    private boolean tryConnect(SharedPreferences sp, String host, int port) {
        if (LocalAdb.isConnected()) {
            sp.edit().putBoolean("connect_port_auto_armed", false).apply();
            return true;
        }
        boolean ok = false;
        for (int attempt = 0; attempt < 2 && !ok; attempt++) {
            try { Thread.sleep(400L); } catch (Throwable ignored) {}
            try {
                LocalAdb.init(getApplicationContext());
                ok = LocalAdb.connect(host, port);
            } catch (Throwable ignored) {}
        }
        if (!ok) ok = LocalAdb.isConnected();
        if (ok) {
            sp.edit().putBoolean("connect_port_auto_armed", false)
                    .putLong("adb_auto_connect_time", System.currentTimeMillis())
                    .apply();
            main.post(new Runnable() {
                public void run() {
                    Toast.makeText(getApplicationContext(),
                            "无线调试已连接，请返回 APP 提权",
                            Toast.LENGTH_LONG).show();
                }
            });
        } else {
            sp.edit().putBoolean("connect_port_auto_armed", true)
                    .putLong("connect_port_auto_armed_time",
                            System.currentTimeMillis()).apply();
        }
        return ok;
    }

    private String readActiveWindowText() {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return null;
        CharSequence pkg = root.getPackageName();
        if (pkg != null && getPackageName().contentEquals(pkg)) return null;
        List<String> texts = new ArrayList<>();
        collectText(root, texts, 0);
        if (texts.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (String text : texts) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(text);
        }
        return sb.toString();
    }

    private void collectText(AccessibilityNodeInfo node, List<String> texts, int depth) {
        if (node == null || depth > 30 || texts.size() > 600) return;
        CharSequence text = node.getText();
        if (text != null && text.length() > 0) texts.add(text.toString());
        CharSequence desc = node.getContentDescription();
        if (desc != null && desc.length() > 0) texts.add(desc.toString());
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) collectText(child, texts, depth + 1);
        }
    }

    @Override
    public void onInterrupt() {}
}
