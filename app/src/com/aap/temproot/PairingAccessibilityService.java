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
 * foreground, then closes the pairing dialog and reads the connection port
 * from the Wireless debugging main page when accessible.
 */
public final class PairingAccessibilityService extends AccessibilityService {
    private static final long PAIR_ARM_TIMEOUT_MS = 5L * 60L * 1000L;
    private static final long CONNECT_ARM_TIMEOUT_MS = 2L * 60L * 1000L;
    private final Handler main = new Handler(Looper.getMainLooper());
    private long lastScanElapsed;
    private volatile boolean attempting;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        CharSequence eventPackage = event.getPackageName();
        if (eventPackage != null && getPackageName().contentEquals(eventPackage)) return;

        final SharedPreferences sp = getSharedPreferences("temp_root", MODE_PRIVATE);
        boolean pairArmed = sp.getBoolean("pair_auto_armed", false);
        boolean connectArmed = sp.getBoolean("connect_port_auto_armed", false);
        if (!pairArmed && !connectArmed) return;

        long nowElapsed = SystemClock.elapsedRealtime();
        if (nowElapsed - lastScanElapsed < 250) return;
        lastScanElapsed = nowElapsed;

        if (pairArmed) {
            handlePairing(sp);
            return;
        }
        if (connectArmed) {
            long armedAt = sp.getLong("connect_port_auto_armed_time", 0);
            if (armedAt > 0 && System.currentTimeMillis() - armedAt > CONNECT_ARM_TIMEOUT_MS) {
                sp.edit().putBoolean("connect_port_auto_armed", false).apply();
                return;
            }
            scanConnectionPort(sp);
        }
    }

    private void handlePairing(SharedPreferences sp) {
        long armedAt = sp.getLong("pair_auto_armed_time", 0);
        if (armedAt > 0 && System.currentTimeMillis() - armedAt > PAIR_ARM_TIMEOUT_MS) {
            sp.edit().putBoolean("pair_auto_armed", false).apply();
            return;
        }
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
                sp.edit().putBoolean("pair_result_ok", ok)
                        .putString("pair_result_error", err)
                        .putLong("pair_result_time", System.currentTimeMillis())
                        .putBoolean("pair_prompt_pending", false)
                        .apply();
                if (ok) {
                    sp.edit().putBoolean("connect_port_auto_armed", true)
                            .putLong("connect_port_auto_armed_time",
                                    System.currentTimeMillis()).apply();
                }
                try { PairNotifier.cancelPairing(getApplicationContext()); } catch (Throwable ignored) {}
                try { PairNotifier.postResult(getApplicationContext(), ok, err); } catch (Throwable ignored) {}
                final boolean finalOk = ok;
                final String finalErr = err;
                main.post(new Runnable() {
                    public void run() {
                        Toast.makeText(getApplicationContext(),
                                finalOk
                                        ? "配对成功，正在读取无线调试连接端口…"
                                        : "一键配对失败: " + finalErr,
                                Toast.LENGTH_LONG).show();
                    }
                });
                if (ok) main.postDelayed(new Runnable() {
                    public void run() {
                        closePairingDialogAndReadPort();
                    }
                }, 700L);
                attempting = false;
            }
        }).start();
    }

    private void closePairingDialogAndReadPort() {
        final SharedPreferences sp = getSharedPreferences("temp_root", MODE_PRIVATE);
        if (!sp.getBoolean("connect_port_auto_armed", false)) return;
        String text = readActiveWindowText();
        boolean pairingPage = text != null && PairingCodeParser.parse(text) != null;
        if (pairingPage) {
            performGlobalAction(GLOBAL_ACTION_BACK);
            main.postDelayed(new Runnable() {
                public void run() {
                    scanConnectionPort(sp);
                }
            }, 1000L);
        } else {
            scanConnectionPort(sp);
        }
    }

    private void scanConnectionPort(SharedPreferences sp) {
        String text = readActiveWindowText();
        if (text == null) return;
        PairingCodeParser.Info info = PairingCodeParser.parseConnectionPort(text);
        if (info == null || info.host == null || info.host.isEmpty()
                || info.port <= 0 || info.port > 65535) return;
        sp.edit().putBoolean("connect_port_auto_armed", false)
                .putString("adb_host", info.host)
                .putString("adb_connect_port", String.valueOf(info.port))
                .apply();
        final String host = info.host;
        final int port = info.port;
        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                try {
                    LocalAdb.init(getApplicationContext());
                    ok = LocalAdb.connect(host, port);
                    if (!ok) err = "ADB 未接受连接";
                } catch (Throwable t) {
                    err = t.toString();
                }
                if (ok) {
                    sp.edit().putLong("adb_auto_connect_time",
                            System.currentTimeMillis()).apply();
                    main.post(new Runnable() {
                        public void run() {
                            Toast.makeText(getApplicationContext(),
                                    "无线调试已连接，请返回 APP 提权",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                } else {
                    final String finalErr = err;
                    main.post(new Runnable() {
                        public void run() {
                            Toast.makeText(getApplicationContext(),
                                    "读取连接端口但连接失败: " + finalErr,
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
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
