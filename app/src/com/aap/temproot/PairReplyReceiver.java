package com.aap.temproot;

import android.app.RemoteInput;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import java.net.ConnectException;

/**
 * Receives the pairing code typed directly in the notification.
 *
 * The mDNS discovery may not have resolved the pairing port yet when the user
 * submits the code (the notification now appears before discovery finishes),
 * so the port is re-read for up to ~20 seconds — the system pairing code stays
 * valid for about 30 seconds.
 */
public class PairReplyReceiver extends BroadcastReceiver {
    static final String ACTION_PAIR_CODE = "com.aap.temproot.ACTION_PAIR_CODE";
    private static final int PORT_WAIT_MS = 20000;

    @Override
    public void onReceive(final Context context, Intent intent) {
        if (!ACTION_PAIR_CODE.equals(intent.getAction())) return;
        Bundle results = RemoteInput.getResultsFromIntent(intent);
        final String code = results == null ? "" : results.getString(PairNotifier.KEY_CODE, "");
        PairNotifier.cancelPairing(context);

        final SharedPreferences sp =
                context.getSharedPreferences("temp_root", Context.MODE_PRIVATE);
        sp.edit().putBoolean("pair_prompt_pending", false).apply();
        final PendingResult pending = goAsync();

        new Thread(new Runnable() {
            public void run() {
                boolean ok = false;
                String err = "";
                try {
                    LocalAdb.init(context);
                    if (code == null || code.trim().length() != 6) {
                        err = "配对码无效（需要 6 位数字）";
                    } else {
                        // Wait for discovery to resolve the CURRENT pairing port.
                        long deadline = System.currentTimeMillis() + PORT_WAIT_MS;
                        String host = null;
                        int port = -1;
                        while (System.currentTimeMillis() < deadline) {
                            host = sp.getString("adb_host", "");
                            String ps = sp.getString("adb_pair_port", "");
                            try { port = Integer.parseInt(ps); } catch (Throwable t) { port = -1; }
                            if (host != null && !host.isEmpty() && port > 0 && port <= 65535) {
                                break;
                            }
                            Thread.sleep(1000L);
                        }
                        if (port <= 0 || port > 65535 || host == null || host.isEmpty()) {
                            err = "未发现有效的配对服务端口；请重新打开系统配对码页面并重试";
                        } else {
                            for (int attempt = 0; attempt < 3 && !ok; attempt++) {
                                try {
                                    ok = LocalAdb.pair(host, port, code.trim());
                                    if (!ok) err = "ADB 未接受配对（配对码或端口可能已失效）";
                                } catch (Throwable t) {
                                    err = t.toString();
                                }
                                if (!ok && attempt < 2) Thread.sleep(1500L);
                            }
                        }
                    }
                } catch (Throwable t) {
                    err = t instanceof ConnectException
                            ? "配对端口已失效或被关闭；请重新打开系统配对码页面，"
                            + "保持该页面在前台并立即重试"
                            : t.toString();
                }
                long lastSuccess = sp.getLong("pair_last_success_time", 0);
                long now = System.currentTimeMillis();
                boolean keepSuccess = !ok && lastSuccess > 0
                        && now - lastSuccess < 10 * 60 * 1000L;
                if (ok) {
                    lastSuccess = now;
                    // Pairing succeeded: hand over to the connect phase. The
                    // accessibility service closes the pairing dialog, reads
                    // the connection port from the Wireless debugging page,
                    // connects and then brings the APP to the foreground.
                    sp.edit().putBoolean("connect_port_auto_armed", true)
                            .putLong("connect_port_auto_armed_time", now)
                            .putBoolean("pair_manual_nav", false)
                            .putBoolean("pair_auto_armed", false)
                            .putBoolean("pair_prompt_pending", false)
                            .apply();
                } else {
                    sp.edit().putBoolean("pair_manual_nav", false).apply();
                }
                if (ok) {
                    sp.edit().putLong("pair_last_success_time", lastSuccess).apply();
                }
                if (!keepSuccess) {
                    sp.edit()
                            .putBoolean("pair_result_ok", ok)
                            .putString("pair_result_error", err)
                            .putLong("pair_result_time", now)
                            .apply();
                }
                PairNotifier.postResult(context, ok, err);
                pending.finish();
            }
        }).start();
    }
}
