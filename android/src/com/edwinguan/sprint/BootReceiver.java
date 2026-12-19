package com.edwinguan.sprint;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Re-arms the daily reminder alarms after a reboot or an app update. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            ReminderScheduler.scheduleAll(context);
        } catch (Exception ignored) {
        }
    }
}
