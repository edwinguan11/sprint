package com.edwinguan.sprint;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

/** Daily reminders (08:00 / 13:00 / 20:30 / 22:15) via AlarmManager — no androidx, no WorkManager. */
public final class ReminderScheduler {

    public static final String PREFS = "sprint_reminders";
    public static final String KEY_ON = "on";
    public static final String[] SLOT_KEYS = {"m", "a", "e", "n"};
    public static final int[] SLOT_HOURS = {8, 13, 20, 22};
    public static final int[] SLOT_MINUTES = {0, 0, 30, 15};
    private static final int[] SLOT_REQ = {2101, 2102, 2103, 2104};

    private ReminderScheduler() {
    }

    public static String enabledCsv(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ON, "e,n");
    }

    public static boolean isSlotOn(Context c, int slot) {
        String csv = enabledCsv(c);
        if (csv == null) return false;
        for (String s : csv.split(",")) {
            if (s.trim().equals(SLOT_KEYS[slot])) return true;
        }
        return false;
    }

    public static void scheduleAll(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            for (int i = 0; i < SLOT_KEYS.length; i++) {
                PendingIntent pi = pending(c, i);
                if (isSlotOn(c, i)) {
                    scheduleSlot(am, i, pi, nextTrigger(SLOT_HOURS[i], SLOT_MINUTES[i]));
                } else {
                    am.cancel(pi);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static void scheduleSlot(AlarmManager am, int slot, PendingIntent pi, long at) {
        try {
            boolean exact = false;
            if (Build.VERSION.SDK_INT >= 31) exact = am.canScheduleExactAlarms();
            if (Build.VERSION.SDK_INT >= 23) {
                if (exact) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                }
            } else {
                am.set(AlarmManager.RTC_WAKEUP, at, pi);
            }
        } catch (Exception ignored) {
        }
    }

    private static PendingIntent pending(Context c, int slot) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction("com.edwinguan.sprint.REMIND_" + SLOT_KEYS[slot]);
        i.putExtra("slot", slot);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, SLOT_REQ[slot], i, flags);
    }

    public static long nextTrigger(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis() + 5000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }
}
