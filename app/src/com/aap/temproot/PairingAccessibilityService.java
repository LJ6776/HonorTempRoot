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
 * Android does not expose the six-digit pairing code to ordinary apps.  When
 * the user explicitly arms one-tap pairing, this service reads only the system
 * "Pair device with pairing code" screen, extracts the address/port/code and
 * submits them while that screen is still in the foreground.
 */
public final class PairingAccessibilityService extends AccessibilityService {
    private static final long ARM_TIMEOUT_MS = 5L * 60L * 1000L;
    private final Handler main = new Handler(Looper.getMainLooper());
    private long lastScanElapsed;
    private volatile boolean attempting;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        CharSequence eventPackage = event.getPackageName();
        if (eventPackage != null && getPackageName().contentEquals(eventPackage)) return;

        final SharedPreferences sp = getSharedPreferences("temp_root", MODE_PRIVATE);
        if (!sp.getBoolean("pair_auto_armed", false)) return;
        long armedAt = sp.getLong("pair_auto_armed_time", 0);
        if (armedAt > 0 && System.currentTimeMillis() - armedAt > ARM_TIMEOUT_MS) {
            sp.edit().putBoolean("pair_auto_armed", false).apply();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastScanElapsed < 250) return;
        lastScanElapsed = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        List<String> texts = new ArrayList<>();
        collectText(root, texts, 0);
        if (texts.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (String text : texts) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(text);
        }
        PairingCodeParser.Info info = PairingCodeParser.parse(sb.toString());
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
                try { PairNotifier.cancelPairing(getApplicationContext()); } catch (Throwable ignored) {}
                try { PairNotifier.postResult(getApplicationContext(), ok, err); } catch (Throwable ignored) {}
                final boolean finalOk = ok;
                final String finalErr = err;
                main.post(new Runnable() {
                    public void run() {
                        Toast.makeText(getApplicationContext(),
                                finalOk
                                        ? "一键配对成功，请回到 APP 连接无线调试"
                                        : "一键配对失败: " + finalErr,
                                Toast.LENGTH_LONG).show();
                    }
                });
                attempting = false;
            }
        }).start();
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
