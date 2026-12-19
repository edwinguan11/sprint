package com.edwinguan.sprint;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;

/**
 * 衝刺守衛 — watches which app comes to the foreground. When a blocked package
 * (Instagram by default) is opened while the guard is on, it brings the 衝刺
 * activity to the front with a "blocked" notice. Only package names are read;
 * no window content is inspected.
 */
public class SprintGuardService extends AccessibilityService {

    private static final String GUARD_PREFS = "sprint_guard";
    private long lastBlockAt = 0;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        try {
            AccessibilityServiceInfo info = getServiceInfo();
            if (info != null) {
                info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                        | AccessibilityEvent.TYPE_WINDOWS_CHANGED;
                info.notificationTimeout = 80;
                info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
                setServiceInfo(info);
            }
        } catch (Exception ignored) {
        }
    }

    private boolean isBlocked(String pkg, SharedPreferences sp) {
        String csv = sp.getString("blocked", "com.instagram.android");
        if (csv == null || csv.length() == 0) return false;
        for (String p : csv.split(",")) {
            if (p.trim().equals(pkg)) return true;
        }
        return false;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        int type = event.getEventType();
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && type != AccessibilityEvent.TYPE_WINDOWS_CHANGED) return;
        CharSequence pn = event.getPackageName();
        if (pn == null) return;
        String pkg = pn.toString();
        if (pkg.equals(getPackageName())) return;
        if (pkg.equals("com.android.systemui")) return;

        SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
        if (!sp.getBoolean("enabled", false)) return;
        if (!isBlocked(pkg, sp)) return;

        long now = System.currentTimeMillis();
        if (now < sp.getLong("allow_" + pkg, 0)) return;   // temporary pass granted from the app
        if (now - lastBlockAt < 1500) return;              // avoid bounce loops
        lastBlockAt = now;

        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        i.putExtra("guard_pkg", pkg);
        try {
            startActivity(i);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onInterrupt() {
    }
}
