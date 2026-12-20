package com.edwinguan.sprint;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 衝刺守衛 — watches which app comes to the foreground. When a blocked package
 * (Instagram by default) is opened while the guard is on, it draws a full-screen
 * TYPE_ACCESSIBILITY_OVERLAY directly from this service. No Activity launch, so
 * there is no background-activity-start throttling and no WebView cold start:
 * the block appears within one frame and cannot be silently dropped by OriginOS.
 *
 * Only package names are read; no window content is inspected.
 */
public class SprintGuardService extends AccessibilityService {

    private static final String GUARD_PREFS = "sprint_guard";
    private static final long DEBOUNCE_MS = 350L;
    private static final int COUNTDOWN_SECS = 10;
    private static final int ALLOW_MINUTES = 3;
    private static final String[] DEEP_APPS = {
            "com.instagram.android", "com.instagram.barcelona", "com.google.android.youtube",
            "com.zhiliaoapp.musically", "com.ss.android.ugc.aweme", "com.ss.android.ugc.trill",
            "com.xingin.xhs", "tv.danmaku.bili", "com.sina.weibo", "com.smile.gifmaker",
            "com.tencent.qqlive", "com.qiyi.video"
    };

    private static final int C_BG = 0xFF101112;
    private static final int C_INK = 0xFFF2EFE6;
    private static final int C_DIM = 0xFF9A9689;
    private static final int C_RULE = 0xFF2E2F2C;
    private static final int C_RED = 0xFFD6513B;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Set<String> blockedPkgs = new HashSet<>();
    private final java.util.Map<String, Long> lastTriggerMs = new java.util.HashMap<>();

    private SharedPreferences sp;
    private WindowManager wm;
    private FrameLayout overlayView;
    private Button allowBtn;
    private String overlayPkg = null;
    private boolean guardEnabled = false;
    private long countdownEndMs = 0;
    private String cachedImePkg = "";
    private boolean serviceBound = false;
    private String lastForegroundPkg = "";
    private String allowPkg = null;

    private final SharedPreferences.OnSharedPreferenceChangeListener prefListener =
            new SharedPreferences.OnSharedPreferenceChangeListener() {
                @Override
                public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
                    if ("enabled".equals(key) || "blocked".equals(key)) {
                        reloadPrefs();
                        if (!guardEnabled) dismissOverlay();
                    }
                }
            };

    private final BroadcastReceiver screenOffReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            dismissOverlay();
        }
    };

    /* When the 3-minute pass expires while the blocked app is still on screen, block again. */
    private final Runnable allowRecheckRunnable = new Runnable() {
        @Override
        public void run() {
            if (!guardEnabled || sp == null) return;
            String pkg = allowPkg;
            if (pkg == null) return;
            long until = sp.getLong("allow_" + pkg, 0);
            if (System.currentTimeMillis() < until) {
                mainHandler.postDelayed(this, 1000L);
                return;
            }
            if (pkg.equals(lastForegroundPkg) && overlayView == null) {
                boolean deep = System.currentTimeMillis() < sp.getLong("deep_until", 0);
                showOverlay(pkg, deep);
            }
        }
    };

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            if (overlayView == null || allowBtn == null) return;
            long remainingMs = countdownEndMs - SystemClock.elapsedRealtime();
            int secs = (int) Math.ceil(remainingMs / 1000.0);
            if (secs > 0) {
                allowBtn.setEnabled(false);
                allowBtn.setText("仍然要開（" + secs + "）");
                allowBtn.setAlpha(0.38f);
                mainHandler.postDelayed(this, 250L);
            } else {
                allowBtn.setEnabled(true);
                allowBtn.setAlpha(1f);
                allowBtn.setText("仍然要開（" + ALLOW_MINUTES + " 分鐘）");
            }
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        serviceBound = true;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
        sp.registerOnSharedPreferenceChangeListener(prefListener);
        reloadPrefs();
        cachedImePkg = readDefaultImePkg();
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(screenOffReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(screenOffReceiver, filter);
            }
        } catch (Exception ignored) {
        }
    }

    private void reloadPrefs() {
        if (sp == null) return;
        guardEnabled = sp.getBoolean("enabled", false);
        blockedPkgs.clear();
        String csv = sp.getString("blocked", "com.instagram.android");
        if (csv != null && !csv.isEmpty()) {
            for (String p : csv.split(",")) {
                String t = p.trim();
                if (!t.isEmpty()) blockedPkgs.add(t);
            }
        }
    }

    private String readDefaultImePkg() {
        try {
            String ime = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
            if (ime != null && ime.contains("/")) return ime.substring(0, ime.indexOf('/'));
        } catch (Exception ignored) {
        }
        return "";
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pn = event.getPackageName();
        if (pn == null) return;
        String pkg = pn.toString();

        if (pkg.isEmpty() || pkg.equals("com.android.systemui") || pkg.equals("android") || pkg.equals(cachedImePkg)) {
            return;
        }

        // Our own windows: only dismiss when the study app's own activity comes up.
        if (pkg.equals(getPackageName())) {
            CharSequence cls = event.getClassName();
            if (cls != null && cls.toString().contains("MainActivity")) {
                dismissOverlay();
            }
            return;
        }

        lastForegroundPkg = pkg;

        if (!guardEnabled || sp == null) {
            if (overlayView != null) dismissOverlay();
            return;
        }

        long now = System.currentTimeMillis();
        boolean deep = now < sp.getLong("deep_until", 0);
        boolean blocked = blockedPkgs.contains(pkg) || (deep && isDeepApp(pkg));

        if (!blocked) {
            if (overlayView != null) dismissOverlay();
            return;
        }

        // Already blocked on this package.
        if (overlayView != null && pkg.equals(overlayPkg)) return;

        // A granted pass only applies outside 深度專注.
        if (!deep && now < sp.getLong("allow_" + pkg, 0)) {
            if (overlayView != null) dismissOverlay();
            return;
        }

        long mono = SystemClock.elapsedRealtime();
        Long prev = lastTriggerMs.get(pkg);
        if (prev != null && mono - prev < DEBOUNCE_MS) return;
        lastTriggerMs.put(pkg, mono);

        showOverlay(pkg, deep);
    }

    private boolean isDeepApp(String pkg) {
        for (String p : DEEP_APPS) {
            if (p.equals(pkg)) return true;
        }
        return false;
    }

    /* ---------- Native block overlay (TYPE_ACCESSIBILITY_OVERLAY) ---------- */

    private void showOverlay(final String pkg, final boolean deep) {
        if (wm == null || !serviceBound) return;
        dismissOverlay();
        try {
            final FrameLayout root = new FrameLayout(this) {
                @Override
                public boolean dispatchKeyEvent(KeyEvent event) {
                    if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                        goStudyApp();
                        return true;
                    }
                    return super.dispatchKeyEvent(event);
                }
            };
            root.setBackgroundColor(C_BG);
            root.setFocusable(true);
            root.setFocusableInTouchMode(true);
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    if (Build.VERSION.SDK_INT >= 30) {
                        Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                        v.setPadding(bars.left + dp(22), bars.top + dp(22), bars.right + dp(22), bars.bottom + dp(22));
                    } else {
                        v.setPadding(
                                insets.getSystemWindowInsetLeft() + dp(22),
                                insets.getSystemWindowInsetTop() + dp(22),
                                insets.getSystemWindowInsetRight() + dp(22),
                                insets.getSystemWindowInsetBottom() + dp(22));
                    }
                    return insets;
                }
            });

            JSONObject summary = readSummary();
            String appName = appDisplayName(pkg);
            boolean fresh = summary != null;
            int c = fresh ? summary.optInt("c", 0) : 0;
            int m = fresh ? summary.optInt("m", 0) : 0;
            int p = fresh ? summary.optInt("p", 0) : 0;

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);

            TextView kicker = makeText("專注守衛", 12, C_DIM, Typeface.NORMAL, 0.22f);
            col.addView(kicker);

            TextView stamp = makeText("攔 截", 30, C_RED, Typeface.BOLD, 0.16f);
            serif(stamp);
            GradientDrawable stampBg = new GradientDrawable();
            stampBg.setColor(Color.TRANSPARENT);
            stampBg.setStroke(dp(2), C_RED);
            stampBg.setCornerRadius(dp(3));
            stamp.setBackground(stampBg);
            stamp.setPadding(dp(16), dp(4), dp(16), dp(4));
            stamp.setRotation(-6f);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(18);
            slp.bottomMargin = dp(14);
            col.addView(stamp, slp);

            TextView title = makeText(appName + " 攔咗你", 30, C_INK, Typeface.BOLD, 0.02f);
            serif(title);
            title.setGravity(Gravity.CENTER);
            col.addView(title);

            boolean lockStrict = sp != null && System.currentTimeMillis() < sp.getLong("lock_until", 0)
                    && sp.getInt("lock_strict", 1) == 1;
            TextView reason = makeText(deep ? buildDeepReason(appName)
                    : (lockStrict ? buildLockReason(appName) : buildReason(appName, fresh, c, m)),
                    14, 0xFFC7C3B6, Typeface.NORMAL, 0f);
            reason.setLineSpacing(dp(6), 1f);
            reason.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = dp(12);
            rlp.bottomMargin = dp(22);
            col.addView(reason, rlp);

            // stats
            LinearLayout stats = new LinearLayout(this);
            stats.setOrientation(LinearLayout.HORIZONTAL);
            View topRule = new View(this);
            topRule.setBackgroundColor(C_RULE);
            col.addView(topRule, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
            stats.addView(statCell(fresh ? String.valueOf(c) : "–", "今日未做"));
            stats.addView(statDivider());
            stats.addView(statCell(fresh ? String.valueOf(m) : "–", "仲有分鐘"));
            stats.addView(statDivider());
            stats.addView(statCell(fresh ? String.valueOf(p) : "–", "總分"));
            col.addView(stats, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            View bottomRule = new View(this);
            bottomRule.setBackgroundColor(C_RULE);
            LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
            brlp.bottomMargin = dp(24);
            col.addView(bottomRule, brlp);

            View.OnClickListener backClick = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    goStudyApp();
                }
            };
            allowBtn = new Button(this);
            allowBtn.setAllCaps(false);
            allowBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            allowBtn.setText("仍然要開（" + COUNTDOWN_SECS + "）");
            allowBtn.setTextColor(C_INK);
            allowBtn.setBackground(buttonBg(false));
            allowBtn.setEnabled(false);
            allowBtn.setAlpha(0.38f);
            allowBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    allowFor(pkg);
                }
            });
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
            if (deep || lockStrict) {
                allowBtn.setVisibility(View.GONE);
                allowBtn.setOnClickListener(null);
            }
            col.addView(allowBtn, alp);

            Button backBtn = new Button(this);
            backBtn.setAllCaps(false);
            backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            backBtn.setText("返去溫習");
            backBtn.setTextColor(0xFF101112);
            backBtn.setBackground(buttonBg(true));
            backBtn.setOnClickListener(backClick);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
            blp.topMargin = dp(10);
            col.addView(backBtn, blp);

            TextView foot = makeText("守衛只讀 App 套件名，唔會讀你畫面內容。", 11, 0xFF6E6C62, Typeface.NORMAL, 0.02f);
            foot.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            flp.topMargin = dp(18);
            col.addView(foot, flp);

            root.addView(col, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                            | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT);
            if (Build.VERSION.SDK_INT >= 28) {
                lp.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30
                        ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                        : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            wm.addView(root, lp);
            overlayView = root;
            overlayPkg = pkg;
            root.requestFocus();

            countdownEndMs = SystemClock.elapsedRealtime() + COUNTDOWN_SECS * 1000L;
            mainHandler.removeCallbacks(tickRunnable);
            mainHandler.post(tickRunnable);
        } catch (Exception e) {
            overlayView = null;
            overlayPkg = null;
            allowBtn = null;
        }
    }

    private void allowFor(String pkg) {
        if (sp != null && System.currentTimeMillis() < sp.getLong("lock_until", 0)
                && sp.getInt("lock_strict", 1) == 1) {
            dismissOverlay();
            return;
        }
        long until = System.currentTimeMillis() + ALLOW_MINUTES * 60000L;
        try {
            if (sp != null) sp.edit().putLong("allow_" + pkg, until).commit();
        } catch (Exception ignored) {
        }
        allowPkg = pkg;
        dismissOverlay();
        mainHandler.removeCallbacks(allowRecheckRunnable);
        // +600ms so the pref check inside the runnable is definitely past the deadline
        mainHandler.postDelayed(allowRecheckRunnable, ALLOW_MINUTES * 60000L + 600L);
    }

    private void goStudyApp() {
        dismissOverlay();
        try {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        } catch (Exception ignored) {
        }
    }

    private void dismissOverlay() {
        mainHandler.removeCallbacks(tickRunnable);
        if (overlayView != null && wm != null) {
            try {
                wm.removeViewImmediate(overlayView);
            } catch (Exception ignored) {
            }
        }
        overlayView = null;
        overlayPkg = null;
        allowBtn = null;
    }

    private JSONObject readSummary() {
        try {
            if (sp == null) return null;
            String raw = sp.getString("summary", "");
            if (raw == null || raw.isEmpty()) return null;
            JSONObject o = new JSONObject(raw);
            String d = o.optString("d", "");
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            return today.equals(d) ? o : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String buildReason(String appName, boolean fresh, int c, int m) {
        if (!fresh) {
            return "而家開住會打斷溫習節奏。真係要開，過咗 10 秒冷靜期先。";
        }
        if (c > 0) {
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            return "而家 " + time + "，今日仲有 " + c + " 項未做（約 " + m + " 分鐘）。做完先開 " + appName + "。";
        }
        return "今日任務全清，你已經贏咗今日。真係要開就過咗 10 秒冷靜期先。";
    }

    private String buildLockReason(String appName) {
        String until = "";
        try {
            if (sp != null) {
                long lu = sp.getLong("lock_until", 0);
                until = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(lu));
            }
        } catch (Exception ignored) {
        }
        return "你上咗鎖（到 " + until + "），放行掣已經封埋。返去溫習啦，做完先開 " + appName + "。";
    }

    private String buildDeepReason(String appName) {
        long left = 0;
        try {
            if (sp != null) left = sp.getLong("deep_until", 0) - System.currentTimeMillis();
        } catch (Exception ignored) {
        }
        int mins = (int) Math.max(1, Math.ceil(left / 60000.0));
        if (mins >= 1) {
            return "深度專注進行中，仲有 " + mins + " 分鐘。做完先開 " + appName + "。";
        }
        return "深度專注進行中。做完先開 " + appName + "。";
    }

    private View statCell(String value, String label) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, dp(12), 0, dp(12));
        TextView v = makeText(value, 26, C_INK, Typeface.BOLD, 0f);
        serif(v);
        v.setGravity(Gravity.CENTER);
        TextView l = makeText(label, 11, C_DIM, Typeface.NORMAL, 0.08f);
        l.setGravity(Gravity.CENTER);
        box.addView(v);
        box.addView(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        box.setLayoutParams(lp);
        return box;
    }

    private View statDivider() {
        View d = new View(this);
        d.setBackgroundColor(C_RULE);
        d.setLayoutParams(new LinearLayout.LayoutParams(dp(1), LinearLayout.LayoutParams.MATCH_PARENT));
        return d;
    }

    private TextView makeText(String text, int sp, int color, int style, float letterSpacing) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create("sans-serif", style));
        if (letterSpacing > 0f) tv.setLetterSpacing(letterSpacing);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private void serif(TextView tv) {
        tv.setTypeface(Typeface.create("serif", Typeface.BOLD));
    }

    private GradientDrawable buttonBg(boolean primary) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(3));
        if (primary) {
            g.setColor(C_INK);
            g.setStroke(dp(1), C_INK);
        } else {
            g.setColor(Color.TRANSPARENT);
            g.setStroke(dp(1), 0xFF55564F);
        }
        return g;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    private String appDisplayName(String pkg) {
        if (pkg == null) return "呢個 App";
        switch (pkg) {
            case "com.instagram.android": return "Instagram";
            case "com.instagram.barcelona": return "Threads";
            case "com.google.android.youtube": return "YouTube";
            case "com.zhiliaoapp.musically": return "TikTok";
            case "com.xingin.xhs": return "小紅書";
            default: return "呢個 App";
        }
    }

    @Override
    public void onInterrupt() {
        dismissOverlay();
    }

    @Override
    public boolean onUnbind(Intent intent) {
        serviceBound = false;
        cleanup();
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        serviceBound = false;
        cleanup();
        super.onDestroy();
    }

    private void cleanup() {
        mainHandler.removeCallbacks(allowRecheckRunnable);
        dismissOverlay();
        if (sp != null) {
            try {
                sp.unregisterOnSharedPreferenceChangeListener(prefListener);
            } catch (Exception ignored) {
            }
        }
        try {
            unregisterReceiver(screenOffReceiver);
        } catch (Exception ignored) {
        }
    }
}
