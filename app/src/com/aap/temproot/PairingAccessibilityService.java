package com.aap.temproot;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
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
import java.util.Locale;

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
    private static final long PAIR_MANUAL_TIMEOUT_MS = 3L * 60L * 1000L;
    private static final long CONNECT_ARM_TIMEOUT_MS = 3L * 60L * 1000L;
    private static final long SCAN_INTERVAL_MS = 800L;
    private static final long BACK_MIN_INTERVAL_MS = 1500L;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable periodicScan = new Runnable() {
        public void run() {
            SharedPreferences sp = getSharedPreferences("temp_root", MODE_PRIVATE);
            boolean pairArmed = sp.getBoolean("pair_auto_armed", false);
            boolean manualNav = sp.getBoolean("pair_manual_nav", false);
            boolean connectArmed = sp.getBoolean("connect_port_auto_armed", false);
            if (pairArmed) handlePairing(sp);
            else if (manualNav) navigateForManualPairing(sp);
            else if (connectArmed) scanConnectionPort(sp);
            // Always keep the loop scheduled. The armed flags are written by
            // the APP process (armA11yConnect after a network change,
            // PairReplyReceiver after notification pairing, etc.), and nothing
            // else wakes this service when no accessibility event happens to
            // be delivered. With the old "stop when idle" behaviour the
            // service only scanned after an external UI event (opening the
            // app / tapping / agent interaction), which is exactly why the
            // connection only recovered after "running something" here.
            main.postDelayed(this, (pairArmed || manualNav || connectArmed)
                    ? SCAN_INTERVAL_MS : 1500L);
        }
    };
    private boolean loopRunning;
    private long lastScanElapsed;
    private long lastBackElapsed;
    private volatile boolean attempting;
    private int lastAttemptPort = -1;
    private long lastAttemptElapsed;
    private long lastWdRestartElapsed;
    private int wdRestartCount;
    private long lastArmedAtSeen;
    private long lastNoPortLogElapsed;
    private long lastAttemptLogElapsed;
    private int lastLoggedPort = -1;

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
        else if (sp.getBoolean("pair_manual_nav", false)) navigateForManualPairing(sp);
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

    /**
     * Manual notification pairing: walk Settings to the Wireless debugging
     * page and tap "使用配对码配对设备" so the pairing dialog (with its code and
     * port) appears; the user then types the 6-digit code in the notification.
     * Never reads or auto-submits the code here.
     */
    private void navigateForManualPairing(SharedPreferences sp) {
        long armedAt = sp.getLong("pair_manual_nav_time", 0);
        if (armedAt > 0 && System.currentTimeMillis() - armedAt > PAIR_MANUAL_TIMEOUT_MS) {
            sp.edit().putBoolean("pair_manual_nav", false).apply();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastScanElapsed < 600) return;
        lastScanElapsed = now;
        if (!isSettingsOrSystemUi(activeWindowPackage())) return;
        String text = readActiveWindowText();
        if (text == null) return;
        // Pairing dialog already open: leave it to the user (notification input).
        PairingCodeParser.Info info = PairingCodeParser.parse(text);
        if (info != null && info.code != null) {
            // The user may tap "配对码生成/使用配对码配对设备" again after an
            // earlier record exists; Android can rotate the pairing port/IP.
            // Always publish the CURRENT pairing page address/port so the
            // notification reply pairs with the code shown on THIS page.
            if (info.host != null && !info.host.isEmpty() && info.port > 0) {
                sp.edit()
                        .putString("adb_host", info.host)
                        .putString("adb_pair_port", String.valueOf(info.port))
                        .putLong("pair_page_time", System.currentTimeMillis())
                        .apply();
            }
            return;
        }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        String page = pageTextLower(root);
        if (page.contains("无障碍") && (page.contains("一键配对")
                || page.contains("已下载的应用"))) return;
        if (confirmWirelessDebuggingDialog(root, text)) return;
        if (ensureWirelessDebuggingOn(root, text)) return;
        long navNow = SystemClock.elapsedRealtime();
        if (navNow - lastNavElapsed < 1500) return;
        if (clickNodeByText(root, "使用配对码配对设备", false)
                || clickNodeByText(root, "Pair device with pairing code", false)) {
            lastNavElapsed = navNow;
            A11yLog.log(getApplicationContext(),
                    "手动配对：已点开“使用配对码配对设备”，请在通知栏输入配对码");
            return;
        }
        if (clickNodeByText(root, "无线调试", true)) {
            lastNavElapsed = navNow;
            A11yLog.log(getApplicationContext(), "手动配对：已进入无线调试页面");
        }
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
        if (!isSettingsOrSystemUi(activeWindowPackage())) return;
        PairingCodeParser.Info info = PairingCodeParser.parse(text);
        if (info == null || info.code == null) {
            autoNavigateToPairing();
            return;
        }
        if (info.port <= 0 || info.port > 65535) {
            // The dialog sometimes renders the code before the port; wait for
            // the next scan instead of calling pair() with port -1.
            A11yLog.log(getApplicationContext(),
                    "配对页已显示配对码但端口未就绪，等待下一次扫描");
            return;
        }

        if (attempting) return;

        // Fresh page values win over possibly stale saved prefs.
        final String pageHost = info.host;
        final int pagePort = info.port;
        final String fCode = info.code;
        attempting = true;
        sp.edit()
                .putString("adb_host", pageHost == null ? "" : pageHost)
                .putString("adb_pair_port",
                        String.valueOf(pagePort <= 0 ? -1 : pagePort))
                .apply();

        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                // The pairing daemon may start listening a moment after the
                // dialog appears, so retry instead of disarming on the first
                // ConnectException — the code stays valid while the dialog is
                // open.
                for (int attempt = 0; attempt < 4 && !ok; attempt++) {
                    String host = sp.getString("adb_host", pageHost);
                    int port = pagePort;
                    try {
                        port = Integer.parseInt(sp.getString("adb_pair_port", "-1"));
                    } catch (Throwable ignored) {}
                    if (port <= 0 || port > 65535) port = pagePort;
                    if (port <= 0 || port > 65535) {
                        err = "配对端口尚未就绪";
                        if (attempt < 3) {
                            try { Thread.sleep(800L); } catch (Throwable ignored) {}
                            continue;
                        }
                        break;
                    }
                    try {
                        LocalAdb.init(getApplicationContext());
                        ok = LocalAdb.pair(host, port, fCode);
                        if (!ok) err = "ADB 未接受配对（配对码或端口可能已失效）";
                    } catch (Throwable t) {
                        err = t instanceof ConnectException
                                ? "配对端口尚未就绪或已失效"
                                : t.toString();
                    }
                    if (!ok && attempt < 3) {
                        try { Thread.sleep(1500L); } catch (Throwable ignored) {}
                    }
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
                        .putBoolean("pair_auto_armed", false).apply();
                if (ok) {
                    sp.edit().putBoolean("connect_port_auto_armed", true)
                            .putBoolean("connect_force_toggle", true)
                            .putLong("connect_port_auto_armed_time",
                                    System.currentTimeMillis()).apply();
                    startLoop();
                }
                try { PairNotifier.cancelPairing(getApplicationContext()); } catch (Throwable ignored) {}
                try { PairNotifier.postResult(getApplicationContext(), ok, err); } catch (Throwable ignored) {}
                A11yLog.log(getApplicationContext(), ok
                        ? "配对成功，开始读取连接端口"
                        : "配对失败: " + err);
                final boolean finalOk = ok;
                final String finalErr = err;
                main.post(new Runnable() {
                    public void run() {
                        Toast.makeText(getApplicationContext(),
                                finalOk
                                        ? "配对成功，正在自动连接，完成后回到 APP"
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
        if (armedAt > 0 && armedAt != lastArmedAtSeen) {
            lastArmedAtSeen = armedAt;
            wdRestartCount = 0;
            lastWdRestartElapsed = 0;
        }
        if (armedAt > 0 && System.currentTimeMillis() - armedAt > CONNECT_ARM_TIMEOUT_MS) {
            sp.edit().putBoolean("connect_port_auto_armed", false)
                    .putBoolean("connect_force_toggle", false).apply();
            main.post(new Runnable() {
                public void run() {
                    Toast.makeText(getApplicationContext(),
                            "未能自动读取连接端口，已为你打开 APP；可重试自动配对",
                            Toast.LENGTH_LONG).show();
                    bringAppToForeground();
                }
            });
            return;
        }
        if (attempting) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastScanElapsed < 600) return;
        lastScanElapsed = now;
        boolean forceToggle = sp.getBoolean("connect_force_toggle", false);
        if (LocalAdb.isConnected() && !forceToggle) {
            // The APP already connected on its own (mDNS / saved port / 5555);
            // nothing left for the accessibility service to read or toggle.
            sp.edit().putBoolean("connect_port_auto_armed", false).apply();
            wdRestartCount = 0;
            return;
        }
        String text = readActiveWindowText();
        String activePkg = activeWindowPackage();
        boolean settingsWindow = isSettingsOrSystemUi(activePkg);
        // text == null means our own APP (or another app) is in front: the
        // Wireless debugging page cannot be read, but the last known connect
        // port can still be tried on a worker thread. Foreign app text must
        // never be parsed (it produced bogus ports like 192 from home-screen
        // text and violated the service's stated settings-only scope).
        int excludePort = -1;
        try {
            excludePort = Integer.parseInt(sp.getString("adb_pair_port", "-1"));
        } catch (Throwable ignored) {}
        int savedPort = -1;
        try {
            savedPort = Integer.parseInt(sp.getString("adb_connect_port", "-1"));
        } catch (Throwable ignored) {}
        if (savedPort < 1024 || savedPort > 65535 || savedPort == excludePort) {
            savedPort = -1;
        }
        PairingCodeParser.Info info = (text != null && settingsWindow)
                ? PairingCodeParser.parseConnectionPort(text, excludePort) : null;
        int uiPort = (info != null && info.port >= 1024 && info.port <= 65535)
                ? info.port : -1;
        // Auto/manual "already paired" flow: explicitly cycle the Wireless
        // debugging switch OFF -> ON so the connection port appears in the
        // page, then connect. Do not toggle while an ADB session is active.
        if (forceToggle && settingsWindow && text != null) {
            if (LocalAdb.isConnected()) {
                // Explicit auto/manual pair request: drop the old session so the
                // switch cycle can reveal the new port, then reconnect.
                try { LocalAdb.disconnect(); } catch (Throwable ignored) {}
            }
            AccessibilityNodeInfo rootF = getRootInActiveWindow();
            if (rootF != null) {
                if (confirmWirelessDebuggingDialog(rootF, text)) return;
                boolean wdPageF = text.contains("IP 地址和端口")
                        || text.contains("IP address")
                        || text.contains("使用配对码配对设备")
                        || text.contains("Pair device with pairing code")
                        || text.contains("已配对的设备")
                        || text.contains("Paired devices");
                if (!wdPageF) {
                    navigateToWirelessDebuggingIfNeeded(text);
                    return;
                }
                AccessibilityNodeInfo swF = findSwitchNode(rootF, 0);
                if (swF == null) return;
                boolean checkedF = false;
                try { checkedF = swF.isChecked(); } catch (Throwable ignored) {}
                long nowF = SystemClock.elapsedRealtime();
                if (checkedF) {
                    if (nowF - lastNavElapsed >= 1500L) {
                        lastNavElapsed = nowF;
                        boolean okF = swF.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                        A11yLog.log(getApplicationContext(), okF
                                ? "自动关闭无线调试开关，下一步重新打开以刷新端口"
                                : "关闭无线调试开关失败");
                    }
                    return;
                } else {
                    if (nowF - lastNavElapsed >= 1500L) {
                        lastNavElapsed = nowF;
                        boolean okF = swF.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                        sp.edit().putBoolean("connect_force_toggle", false).apply();
                        A11yLog.log(getApplicationContext(), okF
                                ? "自动重新打开无线调试开关，等待端口显示"
                                : "打开无线调试开关失败");
                    }
                    return;
                }
            }
        }
        if (uiPort > 0) wdRestartCount = 0;
        if (settingsWindow && text != null && uiPort <= 0) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (confirmWirelessDebuggingDialog(root, text)) return;
            if (ensureWirelessDebuggingOn(root, text)) return;
            if (restartWirelessDebuggingIfNoPort(root, text)) return;
            PairingCodeParser.Info pairingPage = PairingCodeParser.parse(text);
            if (pairingPage != null && pairingPage.code != null) {
                // The pairing dialog is still on screen after a successful
                // pairing (auto or notification flow); close it to reveal the
                // Wireless debugging page with the connection port.
                long nowE = SystemClock.elapsedRealtime();
                if (nowE - lastBackElapsed > BACK_MIN_INTERVAL_MS) {
                    lastBackElapsed = nowE;
                    performGlobalAction(GLOBAL_ACTION_BACK);
                }
            } else {
                navigateToWirelessDebuggingIfNeeded(text);
            }
        }
        if (uiPort <= 0 && text != null && settingsWindow
                && now - lastNoPortLogElapsed > 6000L) {
            lastNoPortLogElapsed = now;
            String snip = text.replace('\n', '|');
            if (snip.length() > 260) snip = snip.substring(0, 260);
            A11yLog.log(getApplicationContext(), "未解析到连接端口，页面文本: " + snip);
        }
        if (savedPort <= 0 && uiPort <= 0) {
            // No page port and no saved port: still try adbd's legacy 5555
            // listener (throttled below) instead of giving up immediately.
            savedPort = 5555;
        }

        // The Wireless debugging page shows the current IP:port. Prefer that IP
        // (it tracks DHCP changes); if only the port is visible, fall back to the
        // current WiFi IPv4. Keep the saved host in sync so a changed IP is picked
        // up instead of reusing a stale address from the last pairing.
        String pageHost = (info != null && info.host != null) ? info.host.trim() : "";
        final String host = !pageHost.isEmpty() ? pageHost : currentWifiIPv4();
        String savedHost = sp.getString("adb_host", "");
        if (!host.isEmpty() && !host.equals(savedHost)) {
            sp.edit().putString("adb_host", host).apply();
            A11yLog.log(getApplicationContext(), savedHost.isEmpty()
                    ? "已获取无线调试 IP: " + host
                    : "已配对 IP 变化: " + savedHost + " -> " + host + "，已更新 IP");
        }
        final int primary = uiPort > 0 ? uiPort : savedPort;
        final int fallback = (uiPort > 0 && savedPort > 0) ? savedPort : -1;
        // Throttle repeated attempts against the same port: a wrong cached port
        // used to be retried on every scan, flooding the log and the ADB stack
        // with doomed TLS handshakes.
        if (primary == lastAttemptPort && now - lastAttemptElapsed < 4000L) return;

        attempting = true;
        lastAttemptPort = primary;
        lastAttemptElapsed = now;
        // Do not persist the scanned port yet: only a port that actually
        // connected is saved (a stale pairing/foreign port must not overwrite
        // a known-good one).
        if (uiPort > 0) {
            sp.edit().putString("adb_host", host).apply();
        }
        if (primary != lastLoggedPort || now - lastAttemptLogElapsed > 10000L) {
            lastLoggedPort = primary;
            lastAttemptLogElapsed = now;
            A11yLog.log(getApplicationContext(), "扫描连接端口: 页面=" + uiPort
                    + " 上次=" + savedPort + " 尝试=" + primary);
        }
        new Thread(new Runnable() {
            public void run() {
                boolean ok = tryConnect(host, primary);
                int okPort = primary;
                if (!ok && fallback > 0 && fallback != primary) {
                    ok = tryConnect(host, fallback);
                    if (ok) okPort = fallback;
                }
                // Fallback to adbd's legacy 5555 listener (reliable right after
                // a WiFi switch when wireless debugging's port changed).
                if (!ok) {
                    ok = tryConnect(host, 5555);
                    if (ok) okPort = 5555;
                }
                if (!ok) {
                    ok = tryConnect("127.0.0.1", 5555);
                    if (ok) okPort = 5555;
                }
                if (!ok) {
                    // Last resort: the page often hides the TLS port and mDNS
                    // is blocked on some Wi-Fi networks; find adbd's listening
                    // port locally (throttled inside findAndConnectWireless).
                    int scanned = LocalAdb.findAndConnectWireless(host);
                    A11yLog.log(getApplicationContext(),
                            "本机端口扫描结果: " + LocalAdb.lastScanInfo
                                    + (scanned > 0 ? " -> 连接 " + scanned : " -> 未找到可连的无线调试端口"));
                    if (scanned > 0) {
                        ok = true;
                        okPort = scanned;
                    }
                }
                if (!ok) ok = LocalAdb.isConnected();
                long done = SystemClock.elapsedRealtime();
                lastAttemptElapsed = done;
                if (primary != lastLoggedPort || ok
                        || done - lastAttemptLogElapsed > 10000L) {
                    lastAttemptLogElapsed = done;
                    A11yLog.log(getApplicationContext(), (ok ? "连接成功 " : "连接失败 ")
                            + host + ":" + okPort);
                }
                if (ok) {
                    sp.edit().putBoolean("connect_port_auto_armed", false)
                            .putBoolean("connect_force_toggle", false)
                            .putString("adb_connect_port", String.valueOf(okPort))
                            .putLong("adb_auto_connect_time", System.currentTimeMillis())
                            .apply();
                    main.post(new Runnable() {
                        public void run() {
                            Toast.makeText(getApplicationContext(),
                                    "无线调试已连接，已为你打开 APP",
                                    Toast.LENGTH_LONG).show();
                            bringAppToForeground();
                            attempting = false;
                        }
                    });
                } else {
                    // Keep the armed window open so later scans retry; no toast
                    // spam while the user stays on the settings page.
                    sp.edit().putBoolean("connect_port_auto_armed", true)
                            .putLong("connect_port_auto_armed_time",
                                    System.currentTimeMillis()).apply();
                    attempting = false;
                }
            }
        }).start();
    }

    private boolean tryConnect(String host, int port) {
        if (LocalAdb.isConnected()) return true;
        boolean ok = false;
        for (int attempt = 0; attempt < 2 && !ok; attempt++) {
            try { Thread.sleep(400L); } catch (Throwable ignored) {}
            try {
                LocalAdb.init(getApplicationContext());
                ok = LocalAdb.connect(host, port);
            } catch (Throwable ignored) {}
        }
        if (!ok) ok = LocalAdb.isConnected();
        return ok;
    }

    private String activeWindowPackage() {
        try {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null) return null;
            CharSequence pkg = root.getPackageName();
            return pkg == null ? null : pkg.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean isSettingsOrSystemUi(String pkg) {
        return pkg != null && (pkg.contains("settings") || pkg.contains("systemui"));
    }

    /**
     * In the connect phase, if a Settings page (e.g. Developer options) is in
     * front but the Wireless debugging page with IP:port is not, tap the
     * exact "无线调试" row to reach it. Never acts on non-Settings windows or
     * the accessibility settings page.
     */
    private void navigateToWirelessDebuggingIfNeeded(String text) {
        if (text.contains("IP 地址和端口") || text.contains("IP address")) return;
        if (!text.contains("无线调试")) return;
        if (text.contains("使用配对码配对设备")
                || text.contains("Pair device with pairing code")) return;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        String page = pageTextLower(root);
        if (page.contains("无障碍") && (page.contains("一键配对")
                || page.contains("已下载的应用"))) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastNavElapsed < 1500) return;
        lastNavElapsed = now;
        clickNodeByText(root, "无线调试", true);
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


    private static final String[] PAIRING_ROW_TEXTS = {
            "使用配对码配对设备", "pair device with pairing code",
            "与配对码配对设备"
    };

    /**
     * While one-tap pairing is armed, walk the Settings UI towards the pairing
     * dialog: on the developer-options page tap "无线调试", on the wireless
     * debugging page tap "使用配对码配对设备". Limited to the Settings app.
     */
    /** Finds the first Switch node (the Wireless debugging toggle on its page). */
    private AccessibilityNodeInfo findSwitchNode(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 30) return null;
        CharSequence cls = node.getClassName();
        if (cls != null && cls.toString().toLowerCase(Locale.ROOT).contains("switch")) {
            return node;
        }
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            AccessibilityNodeInfo hit = findSwitchNode(node.getChild(i), depth + 1);
            if (hit != null) return hit;
        }
        return null;
    }

    /**
     * On some ROMs the Wireless debugging switch stays ON after a WiFi change
     * while the page shows only "IP address & port: 192.168.x.x" (no port);
     * the debugging port is not listening until the switch is cycled. Toggle
     * it OFF once here; the next scan turns it back ON (and confirms the
     * "Allow wireless debugging on this network?" prompt).
     */
    private boolean restartWirelessDebuggingIfNoPort(AccessibilityNodeInfo root,
                                                     String text) {
        if (root == null || text == null) return false;
        // Never cycle the switch while the APP already holds a working ADB
        // connection: toggling wireless debugging off drops the connection
        // the root run is using (deploy/exploit would then stall).
        if (LocalAdb.isConnected()) return false;
        boolean wdPage = text.contains("IP 地址和端口") || text.contains("IP address")
                || text.contains("已配对的设备") || text.contains("Paired devices");
        if (!wdPage) return false;
        if (!text.contains("无线调试") && !text.contains("Wireless debugging")) return false;
        // Give the page/app 6 s after arming (mDNS probe and page refresh)
        // before cycling the switch. On this ROM toggling wireless debugging
        // off/on is what actually regenerates a dead debug port; v2.57 waited
        // 45 s and only tried once, which made post-pair connect look like an
        // endless "正在自动连接". Allow up to 3 cycles with 8 s spacing, but
        // never while the APP already holds a connection (guarded above).
        SharedPreferences spR = getSharedPreferences("temp_root", MODE_PRIVATE);
        long armedAtR = spR.getLong("connect_port_auto_armed_time", 0);
        if (armedAtR <= 0 || System.currentTimeMillis() - armedAtR < 6000L) return false;
        if (wdRestartCount >= 3) return false;
        AccessibilityNodeInfo sw = findSwitchNode(root, 0);
        if (sw == null) return false;
        boolean checked = false;
        try { checked = sw.isChecked(); } catch (Throwable ignored) {}
        if (!checked) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastWdRestartElapsed < 8000L) return false;
        lastWdRestartElapsed = now;
        wdRestartCount++;
        boolean ok = sw.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        A11yLog.log(getApplicationContext(), ok
                ? "无线调试开关开着但页面没有端口，正在重启无线调试开关"
                : "尝试重启无线调试开关失败");
        return true;
    }

    /**
     * The Android Wireless debugging switch is turned OFF when the phone
     * disconnects from WiFi (so switching networks leaves it off, and the page
     * then shows only the IP without a port). Turn it back on automatically.
     */
    private boolean ensureWirelessDebuggingOn(AccessibilityNodeInfo root, String text) {
        if (root == null || text == null) return false;
        if (LocalAdb.isConnected()) return false;
        boolean page = text.contains("无线调试") || text.contains("Wireless debugging");
        boolean marker = text.contains("IP 地址和端口") || text.contains("IP address")
                || text.contains("使用配对码配对设备")
                || text.contains("Pair device with pairing code")
                || text.contains("已配对的设备") || text.contains("Paired devices");
        if (!page || !marker) return false;
        AccessibilityNodeInfo sw = findSwitchNode(root, 0);
        if (sw == null) return false;
        boolean checked = false;
        try { checked = sw.isChecked(); } catch (Throwable ignored) {}
        if (checked) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastNavElapsed < 1500) return true;
        lastNavElapsed = now;
        boolean ok = sw.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        A11yLog.log(getApplicationContext(), ok
                ? "检测到无线调试开关关闭（换网络后常见），已自动打开"
                : "尝试打开无线调试开关失败");
        return true;
    }

    /** Confirms the "Allow wireless debugging on this network?" dialog. */
    private boolean confirmWirelessDebuggingDialog(AccessibilityNodeInfo root, String text) {
        if (root == null || text == null) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        boolean dialog = (lower.contains("允许") && lower.contains("无线调试"))
                || lower.contains("allow wireless debugging");
        if (!dialog) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastNavElapsed < 1500) return true;
        if (clickNodeByText(root, "允许", true)
                || clickNodeByText(root, "始终允许", true)
                || clickNodeByText(root, "仅此次允许", true)
                || clickNodeByText(root, "允许一次", true)
                || clickNodeByText(root, "Allow", true)
                || clickNodeByText(root, "Allow always", true)
                || clickNodeByText(root, "确定", true)
                || clickNodeByText(root, "OK", true)) {
            lastNavElapsed = now;
            A11yLog.log(getApplicationContext(), "已确认允许无线调试");
            return true;
        }
        return false;
    }

    private void autoNavigateToPairing() {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        CharSequence pkg = root.getPackageName();
        if (pkg == null || !pkg.toString().contains("settings")) return;
        // Never tap anything on the accessibility settings page: it lists our
        // own row ("无线调试一键配对") which contains-matches "无线调试" and a
        // click there would toggle the service off.
        String page = pageTextLower(root);
        if (page.contains("无障碍") && (page.contains("一键配对")
                || page.contains("已下载的应用"))) return;
        String raw = readActiveWindowText();
        if (confirmWirelessDebuggingDialog(root, raw)) return;
        if (ensureWirelessDebuggingOn(root, raw)) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastNavElapsed < 1500) return;
        lastNavElapsed = now;
        if (clickNodeByText(root, "使用配对码配对设备", false)
                || clickNodeByText(root, "Pair device with pairing code", false)
                || clickNodeByText(root, "配对码配对设备", false)) {
            return;
        }
        // The developer-options row is titled exactly "无线调试".
        clickNodeByText(root, "无线调试", true);
    }

    private String pageTextLower(AccessibilityNodeInfo root) {
        StringBuilder sb = new StringBuilder();
        appendTextLower(root, sb, 0);
        String s = sb.toString();
        return s.length() > 8000 ? s.substring(0, 8000) : s;
    }

    private void appendTextLower(AccessibilityNodeInfo node, StringBuilder sb, int depth) {
        if (node == null || depth > 20 || sb.length() > 8000) return;
        CharSequence text = node.getText();
        if (text != null && text.length() > 0) {
            sb.append(text.toString().toLowerCase()).append('\n');
        }
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            appendTextLower(node.getChild(i), sb, depth + 1);
        }
    }

    private boolean clickNodeByText(AccessibilityNodeInfo root, String wanted,
                                    boolean exact) {
        AccessibilityNodeInfo target = findNodeByText(root, wanted.toLowerCase(), 0, exact);
        if (target == null) return false;
        AccessibilityNodeInfo click = target;
        int depth = 0;
        while (click != null && !click.isClickable() && depth < 6) {
            click = click.getParent();
            depth++;
        }
        if (click == null) return false;
        return click.performAction(AccessibilityNodeInfo.ACTION_CLICK);
    }

    private AccessibilityNodeInfo findNodeByText(
            AccessibilityNodeInfo node, String wantedLower, int depth, boolean exact) {
        if (node == null || depth > 30) return null;
        CharSequence text = node.getText();
        if (text != null) {
            String t = text.toString().toLowerCase();
            if (t.equals(wantedLower) || (!exact && t.contains(wantedLower))) return node;
        }
        CharSequence desc = node.getContentDescription();
        if (desc != null) {
            String d = desc.toString().toLowerCase();
            if (d.equals(wantedLower) || (!exact && d.contains(wantedLower))) return node;
        }
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            AccessibilityNodeInfo hit = findNodeByText(child, wantedLower, depth + 1, exact);
            if (hit != null) return hit;
        }
        return null;
    }

    private long lastNavElapsed;

    private void bringAppToForeground() {
        try {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } catch (Throwable ignored) {}
    }

    @Override
    public void onDestroy() {
        main.removeCallbacks(periodicScan);
        super.onDestroy();
    }

    @Override
    public void onInterrupt() {}
}
