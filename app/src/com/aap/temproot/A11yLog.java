package com.aap.temproot;

import android.content.Context;
import android.content.SharedPreferences;

/** Small persisted ring of accessibility-service events shown in the app log. */
final class A11yLog {
    private static final int KEEP = 40;

    static void log(Context ctx, String msg) {
        try {
            SharedPreferences sp = ctx.getSharedPreferences("temp_root", Context.MODE_PRIVATE);
            long seq = sp.getLong("a11y_log_seq", 0) + 1;
            SharedPreferences.Editor e = sp.edit()
                    .putLong("a11y_log_seq", seq)
                    .putString("a11y_log_" + seq, msg);
            if (seq > KEEP) {
                e.remove("a11y_log_" + (seq - KEEP));
            }
            e.apply();
        } catch (Throwable ignored) {}
    }

    private A11yLog() {}
}
