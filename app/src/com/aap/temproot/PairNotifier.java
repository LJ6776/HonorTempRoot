package com.aap.temproot;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;

/** Notification used to collect the six-digit wireless debugging pairing code. */
final class PairNotifier {
    private static final String CHANNEL = "adb_pairing";
    private static final String TAG = "adb_pairing";
    private static final int ID_PAIR = 41001;
    private static final int ID_RESULT = 41002;
    static final String KEY_CODE = "code";

    static String channelId() {
        return CHANNEL;
    }

    static void ensureChannel(Context ctx) {
        NotificationManager nm =
                (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel ch = new NotificationChannel(
                CHANNEL, "无线调试配对", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("在通知栏输入无线调试配对码");
        nm.createNotificationChannel(ch);
    }

    static void postCodeRequest(Context ctx) {
        ensureChannel(ctx);
        NotificationManager nm =
                (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        Intent reply = new Intent(ctx, PairReplyReceiver.class)
                .setAction(PairReplyReceiver.ACTION_PAIR_CODE);
        PendingIntent replyPi = PendingIntent.getBroadcast(ctx, 1001, reply,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
        RemoteInput ri = new RemoteInput.Builder(KEY_CODE)
                .setLabel("6 位配对码")
                .build();
        Notification.Action action = new Notification.Action.Builder(
                Icon.createWithResource(ctx, android.R.drawable.ic_menu_send),
                "输入配对码", replyPi)
                .addRemoteInput(ri)
                .build();

        Intent open = new Intent(ctx, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(ctx, 1002, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("无线调试配对")
                .setContentText("展开通知点「输入配对码」；或点通知在 APP 输入")
                .setStyle(new Notification.BigTextStyle().bigText(
                        "配对服务已找到。请保持系统的配对码页面在前台，展开本通知后点「输入配对码」，"
                        + "直接输入系统显示的 6 位配对码；如果通知上没有输入按钮，点通知正文在 APP 内输入。"
                        + "配对码页面关闭或端口变化后旧端口会失效，请尽快输入。"))
                .setContentIntent(openPi)
                .setAutoCancel(false)
                .setPriority(Notification.PRIORITY_HIGH)
                .setCategory(Notification.CATEGORY_MESSAGE)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .addAction(action)
                .build();
        nm.notify(TAG, ID_PAIR, notification);
    }

    static void cancelPairing(Context ctx) {
        NotificationManager nm =
                (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(TAG, ID_PAIR);
    }

    static void cancelAll(Context ctx) {
        NotificationManager nm =
                (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.cancel(TAG, ID_PAIR);
            nm.cancel(TAG, ID_RESULT);
        }
    }

    static void postResult(Context ctx, boolean ok, String err) {
        ensureChannel(ctx);
        NotificationManager nm =
                (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Intent open = new Intent(ctx, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(ctx, 1003, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String title = ok ? "无线调试配对成功" : "无线调试配对失败";
        String text = ok
                ? "配对成功。回到 APP 会自动查找连接端口并连接；连接成功后会提示可以提权。"
                : ("配对失败，请回到 APP 重试"
                    + (err == null || err.isEmpty() ? "" : "：" + err));
        Notification n = new Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(openPi)
                .setAutoCancel(true)
                .build();
        nm.notify(TAG, ID_RESULT, n);
    }

    private PairNotifier() {}
}
