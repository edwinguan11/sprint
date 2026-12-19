package com.edwinguan.sprint;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Fires the daily reminders and re-arms tomorrow's alarm. */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        int slot = intent != null ? intent.getIntExtra("slot", -1) : -1;
        if (slot < 0 || slot >= ReminderScheduler.SLOT_KEYS.length) return;
        try {
            post(context, slot);
        } catch (Exception ignored) {
        }
        ReminderScheduler.scheduleAll(context);
    }

    private void post(Context c, int slot) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        String ch = "sprint_reminders";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(ch, "溫習提醒", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("每日定時提示：早上、午間、晚上、睡前");
            nm.createNotificationChannel(channel);
        }

        String title;
        switch (slot) {
            case 0: title = "衝刺 · 早晨"; break;
            case 1: title = "衝刺 · 午間"; break;
            case 2: title = "衝刺 · 晚上"; break;
            default: title = "衝刺 · 準備睡覺"; break;
        }
        String text = buildText(c, slot);

        Intent open = new Intent(c, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(c, 2200 + slot, open, flags);

        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            b = new Notification.Builder(c, ch);
        } else {
            b = new Notification.Builder(c);
        }
        b.setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(new Notification.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setColor(0xFF101112);
        nm.notify(2300 + slot, b.build());
    }

    private String buildText(Context c, int slot) {
        int count = -1;
        int mins = 0;
        String raw;
        try {
            SharedPreferences gp = c.getSharedPreferences("sprint_guard", Context.MODE_PRIVATE);
            raw = gp.getString("summary", "");
            if (raw != null && !raw.isEmpty()) {
                JSONObject o = new JSONObject(raw);
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                if (today.equals(o.optString("d", ""))) {
                    count = o.optInt("c", 0);
                    mins = o.optInt("m", 0);
                }
            }
        } catch (Exception ignored) {
        }

        if (slot == 3) {
            if (count > 0) return "22:30 上床。今日仲有 " + count + " 項未做——做唔完都聽日先，早睡要緊。";
            if (count == 0) return "今日已清晒，22:30 準時上床。";
            return "22:30 上床，早啲休息，記憶靠睡眠鞏固。";
        }
        if (count < 0) return "打開衝刺睇下今日要溫咩。";
        if (count == 0) return "今日任務已清晒，休息下或者重溫錯題。";
        if (slot == 0) return "今日有 " + count + " 項任務（約 " + mins + " 分鐘）。挑最重嗰項先開工。";
        if (slot == 1) return "仲有 " + count + " 項未做（約 " + mins + " 分鐘），開個番茄鐘？";
        return "今晚仲有 " + count + " 項（約 " + mins + " 分鐘）未做。";
    }
}
