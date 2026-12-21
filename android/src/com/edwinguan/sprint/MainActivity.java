package com.edwinguan.sprint;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.net.URL;

public class MainActivity extends Activity {

    private static final String HOME = "file:///android_asset/index.html";
    private static final int LIGHT_BG = 0xFFF4EEE1;
    private static final int DARK_BG = 0xFF14181A;
    private static final String GUARD_PREFS = "sprint_guard";
    private WebView web;
    private long lastBack = 0;
    private String pendingGuard = null;
    private boolean guardVisible = false;
    private ValueCallback<Uri[]> fileChooserCb = null;
    private Uri captureUri = null;
    private static final int REQ_FILE = 1001;
    private static final int REQ_NOTIF = 1002;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (getIntent() != null) {
            pendingGuard = getIntent().getStringExtra("guard_pkg");
            getIntent().removeExtra("guard_pkg");
        }

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        s.setAllowFileAccess(true);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        if (Build.VERSION.SDK_INT >= 33) {
            s.setAlgorithmicDarkeningAllowed(false);
        }

        web.setBackgroundColor(LIGHT_BG);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                return route(req.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return route(url);
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                try {
                    v.evaluateJavascript(
                        "(function(){try{var t=document.documentElement.getAttribute('data-theme')||'light';AndroidBridge.setTheme(t);}catch(e){}})()",
                        null);
                } catch (Exception ignored) {
                }
                if (pendingGuard != null) {
                    String pkg = pendingGuard;
                    pendingGuard = null;
                    deliverGuard(pkg);
                }
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (fileChooserCb != null) fileChooserCb.onReceiveValue(null);
                fileChooserCb = cb;
                Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                pick.addCategory(Intent.CATEGORY_OPENABLE);
                pick.setType("image/*");
                pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                Intent capture = null;
                try {
                    capture = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    captureUri = ApkProvider.CAPTURE_URI;
                    capture.putExtra(MediaStore.EXTRA_OUTPUT, captureUri);
                    capture.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    if (capture.resolveActivity(getPackageManager()) == null) capture = null;
                } catch (Exception e) {
                    capture = null;
                }
                Intent chooser = Intent.createChooser(pick, "揀錯題相片");
                if (capture != null) chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{capture});
                try {
                    startActivityForResult(chooser, REQ_FILE);
                    return true;
                } catch (Exception e) {
                    fileChooserCb = null;
                    return false;
                }
            }
        });
        setContentView(web);
        try {
            ReminderScheduler.scheduleAll(this);
        } catch (Exception ignored) {
        }
        web.loadUrl(HOME);
        web.postDelayed(new Runnable() {
            @Override
            public void run() {
                checkForUpdate(false);
            }
        }, 1500);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == REQ_FILE) {
            Uri[] out = null;
            if (res == RESULT_OK) {
                try {
                    if (data != null && data.getClipData() != null) {
                        int n = data.getClipData().getItemCount();
                        out = new Uri[n];
                        for (int i = 0; i < n; i++) out[i] = data.getClipData().getItemAt(i).getUri();
                    } else if (data != null && data.getData() != null) {
                        out = new Uri[]{data.getData()};
                    } else if (captureUri != null) {
                        out = new Uri[]{captureUri};
                    }
                } catch (Exception ignored) {
                }
            }
            if (fileChooserCb != null) {
                fileChooserCb.onReceiveValue(out);
                fileChooserCb = null;
            }
            captureUri = null;
            return;
        }
        super.onActivityResult(req, res, data);
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] grant) {
        super.onRequestPermissionsResult(req, perms, grant);
        if (req == REQ_NOTIF) {
            // nothing else to do — reminders will simply start showing once granted
        }
    }

    private boolean notifPermissionGranted() {
        if (Build.VERSION.SDK_INT < 33) return true;
        return checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null) {
            String pkg = intent.getStringExtra("guard_pkg");
            if (pkg != null) {
                if (web == null) pendingGuard = pkg;
                else deliverGuard(pkg);
            } else if (web != null) {
                // Opened normally from the launcher / recents: dismiss any lingering block screen
                guardVisible = false;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            web.evaluateJavascript("window.__guardClear && window.__guardClear()", null);
                        } catch (Exception ignored) {
                        }
                    }
                });
            }
        }
    }

    private void deliverGuard(final String pkg) {
        final String quoted = JSONObject.quote(pkg == null ? "" : pkg);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    web.evaluateJavascript("window.__guard && window.__guard(" + quoted + ")", null);
                } catch (Exception ignored) {
                }
            }
        });
    }

    private boolean route(String url) {
        if (url.startsWith("file:///android_asset/")) return false;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {
        }
        return true;
    }

    private void applyTheme(String mode) {
        boolean light = !"dark".equals(mode);
        int bg = light ? LIGHT_BG : DARK_BG;
        Window w = getWindow();
        web.setBackgroundColor(bg);
        w.setStatusBarColor(bg);
        w.setNavigationBarColor(bg);
        View decor = w.getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (Build.VERSION.SDK_INT >= 23) {
            if (light) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            if (light) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        decor.setSystemUiVisibility(flags);
    }

    private boolean guardServiceEnabled() {
        try {
            String enabled = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (enabled == null) return false;
            String full = getPackageName() + "/" + SprintGuardService.class.getName();
            String shortName = getPackageName() + "/.SprintGuardService";
            return enabled.contains(full) || enabled.contains(shortName);
        } catch (Exception e) {
            return false;
        }
    }

    /* ---------- App 內更新 ---------- */
    private static final String VERSION_URL = "https://edwinguan11.github.io/sprint/version.json";

    private int appVerCode() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    private String appVerName() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionName == null ? "" : pi.versionName;
        } catch (Exception e) {
            return "";
        }
    }

    private void toastOnUi(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {
                }
            }
        });
    }

    private void checkForUpdate(final boolean manual) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String body = null;
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(VERSION_URL + "?t=" + System.currentTimeMillis()).openConnection();
                    c.setConnectTimeout(6000);
                    c.setReadTimeout(6000);
                    c.setInstanceFollowRedirects(true);
                    InputStream in = c.getInputStream();
                    ByteArrayOutputStream bo = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                    in.close();
                    body = bo.toString("UTF-8");
                } catch (Exception e) {
                    body = null;
                }
                if (body == null) {
                    if (manual) toastOnUi("檢查更新失敗：請檢查網絡");
                    return;
                }
                try {
                    JSONObject o = new JSONObject(body);
                    final int code = o.optInt("versionCode", 0);
                    final String name = o.optString("versionName", "");
                    final String apk = o.optString("apk", "");
                    final String notes = o.optString("notes", "");
                    if (code > appVerCode() && apk.startsWith("https://")) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                showUpdateDialog(name, notes, apk);
                            }
                        });
                    } else if (manual) {
                        toastOnUi("已經係最新版本 v" + appVerName());
                    }
                } catch (Exception e) {
                    if (manual) toastOnUi("檢查更新失敗：版本資料格式有誤");
                }
            }
        }).start();
    }

    private void showUpdateDialog(String name, String notes, final String apkUrl) {
        if (isFinishing()) return;
        String msg = ((notes == null || notes.isEmpty()) ? "有新版本可以使用。" : notes)
                + "\n\n要而家更新到 v" + name + "？（下載完會自動開安裝器）";
        try {
            new AlertDialog.Builder(this)
                .setTitle("有新版本 v" + name)
                .setMessage(msg)
                .setPositiveButton("更新", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        startUpdateInstall(apkUrl);
                    }
                })
                .setNegativeButton("稍後", null)
                .show();
        } catch (Exception ignored) {
        }
    }

    private void startUpdateInstall(final String apkUrl) {
        if (Build.VERSION.SDK_INT >= 26) {
            boolean allowed;
            try {
                allowed = getPackageManager().canRequestPackageInstalls();
            } catch (Exception e) {
                allowed = true;
            }
            if (!allowed) {
                new AlertDialog.Builder(this)
                    .setTitle("需要允許安裝更新")
                    .setMessage("請在下一頁允許「衝刺」安裝應用程式，返回後再按一次「更新」即可。")
                    .setPositiveButton("前往設定", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            try {
                                startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                        Uri.parse("package:" + getPackageName())));
                            } catch (Exception e) {
                                try {
                                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)));
                                } catch (Exception ignored) {
                                }
                            }
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
                return;
            }
        }
        downloadAndInstall(apkUrl);
    }

    private void downloadAndInstall(final String apkUrl) {
        final ProgressDialog pd = new ProgressDialog(this);
        pd.setTitle("正在下載更新");
        pd.setMessage("請稍候…");
        pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        pd.setMax(100);
        pd.setCancelable(false);
        pd.show();

        new Thread(new Runnable() {
            @Override
            public void run() {
                final File tmp = new File(getCacheDir(), "update.apk");
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(apkUrl).openConnection();
                    c.setConnectTimeout(15000);
                    c.setReadTimeout(30000);
                    c.setInstanceFollowRedirects(true);
                    c.connect();
                    int total = c.getContentLength();
                    InputStream in = c.getInputStream();
                    FileOutputStream out = new FileOutputStream(tmp);
                    byte[] buf = new byte[16384];
                    int n;
                    long done = 0, last = 0;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        done += n;
                        if (total > 0 && System.currentTimeMillis() - last > 120) {
                            last = System.currentTimeMillis();
                            final int pct = (int) (done * 100 / total);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        pd.setProgress(pct);
                                    } catch (Exception ignored) {
                                    }
                                }
                            });
                        }
                    }
                    out.close();
                    in.close();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                pd.dismiss();
                            } catch (Exception ignored) {
                            }
                            if (tmp.length() < 50000) {
                                Toast.makeText(MainActivity.this, "下載檔案不完整，請再試一次", Toast.LENGTH_LONG).show();
                                return;
                            }
                            installApk();
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                pd.dismiss();
                            } catch (Exception ignored) {
                            }
                            Toast.makeText(MainActivity.this, "下載失敗：" + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void installApk() {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(ApkProvider.CONTENT_URI, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "無法開啟安裝器：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_BACK) {
            if (guardVisible) {
                // Don't let BACK reveal the blocked app underneath — just dismiss the block screen.
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            web.evaluateJavascript("window.__guardBack && window.__guardBack()", null);
                        } catch (Exception ignored) {
                        }
                    }
                });
                return true;
            }
            if (web.canGoBack()) {
                web.goBack();
                return true;
            }
            long now = System.currentTimeMillis();
            if (now - lastBack < 2000) return super.onKeyDown(code, e);
            lastBack = now;
            Toast.makeText(this, "再按一次返回離開", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onKeyDown(code, e);
    }

    private void postSchoolResult(String json) {
        try {
            if (json != null && json.contains("\"ok\":true")) {
                GmailInbox.touchSync(this);
            }
        } catch (Exception ignored) {
        }
        final String quoted = JSONObject.quote(json == null ? "{\"ok\":false}" : json);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    web.evaluateJavascript("window.__schoolCb && window.__schoolCb(" + quoted + ")", null);
                } catch (Exception ignored) {
                }
            }
        });
    }

    public class Bridge {
        @JavascriptInterface
        public void setTheme(final String mode) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    applyTheme(mode);
                }
            });
        }

        /* ── App 內更新 ── */
        @JavascriptInterface
        public String versionName() {
            return appVerName();
        }

        @JavascriptInterface
        public int versionCode() {
            return appVerCode();
        }

        @JavascriptInterface
        public void checkUpdate() {
            checkForUpdate(true);
        }

        /* ── 自選攔截 App：列出所有有桌面圖示嘅已安裝 App ── */
        @JavascriptInterface
        public String getInstalledApps() {
            JSONArray arr = new JSONArray();
            try {
                PackageManager pm = getPackageManager();
                Intent main = new Intent(Intent.ACTION_MAIN, null);
                main.addCategory(Intent.CATEGORY_LAUNCHER);
                List<ResolveInfo> list = pm.queryIntentActivities(main, 0);
                Set<String> seen = new HashSet<String>();
                for (int i = 0; i < list.size(); i++) {
                    ResolveInfo ri = list.get(i);
                    if (ri.activityInfo == null) continue;
                    String pkg = ri.activityInfo.packageName;
                    if (pkg == null || pkg.equals(getPackageName())) continue;
                    if (!seen.add(pkg)) continue;
                    String label = "";
                    try {
                        label = String.valueOf(ri.loadLabel(pm));
                    } catch (Exception ignored) {
                        label = pkg;
                    }
                    JSONObject o = new JSONObject();
                    o.put("pkg", pkg);
                    o.put("name", label);
                    arr.put(o);
                }
            } catch (Exception ignored) {
            }
            return arr.toString();
        }

        /* ── 學校通知橋（Apps Script URL，唔使 OAuth） ── */
        @JavascriptInterface
        public String schoolStatus() {
            return GmailInbox.statusJson(MainActivity.this);
        }

        @JavascriptInterface
        public void schoolSetConfig(final String url) {
            GmailInbox.setUrl(MainActivity.this, url);
        }

        @JavascriptInterface
        public void schoolClear() {
            GmailInbox.clear(MainActivity.this);
        }

        @JavascriptInterface
        public void copyText(final String text) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("sprint", text == null ? "" : text));
                        Toast.makeText(MainActivity.this, "已複製", Toast.LENGTH_SHORT).show();
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public void openUrl(final String url) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public void schoolFetch() {
            final String url = GmailInbox.getUrl(MainActivity.this);
            if (url == null || url.isEmpty()) {
                postSchoolResult("{\"ok\":false,\"error\":\"not_connected\"}");
                return;
            }
            new Thread(new Runnable() {
                @Override
                public void run() {
                    String res = GmailInbox.fetchSync(url, 30);
                    postSchoolResult(res);
                }
            }).start();
        }

        /* ── 深度專注：番茄鐘期間攔截所有娛樂 App（時限由 JS 傳入 epoch ms，0 = 關） ── */
        @JavascriptInterface
        public void setDeepFocus(final long untilMs) {
            try {
                getSharedPreferences(GUARD_PREFS, MODE_PRIVATE).edit().putLong("deep_until", untilMs).apply();
            } catch (Exception ignored) {
            }
        }

        /* ── 定時提醒 ── */
        @JavascriptInterface
        public String getReminderState() {
            JSONObject o = new JSONObject();
            try {
                o.put("on", ReminderScheduler.enabledCsv(MainActivity.this));
                o.put("perm", notifPermissionGranted());
            } catch (Exception ignored) {
            }
            return o.toString();
        }

        @JavascriptInterface
        public void setReminders(final String csv) {
            try {
                getSharedPreferences(ReminderScheduler.PREFS, MODE_PRIVATE)
                        .edit().putString(ReminderScheduler.KEY_ON, csv == null ? "" : csv).apply();
                ReminderScheduler.scheduleAll(MainActivity.this);
            } catch (Exception ignored) {
            }
            if (csv != null && !csv.isEmpty() && !notifPermissionGranted()) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIF);
                        } catch (Exception ignored) {
                        }
                    }
                });
            }
        }

        @JavascriptInterface
        public void requestNotificationPermission() {
            if (notifPermissionGranted()) return;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIF);
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        /* ── 專注守衛 ── */
        @JavascriptInterface
        public String getGuardState() {
            SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
            JSONObject o = new JSONObject();
            try {
                o.put("enabled", sp.getBoolean("enabled", false));
                o.put("blocked", sp.getString("blocked", "com.instagram.android"));
                o.put("service", guardServiceEnabled());
                long lu = sp.getLong("lock_until", 0);
                o.put("lockUntil", lu > System.currentTimeMillis() ? lu : 0);
                o.put("lockStrict", sp.getInt("lock_strict", 1) == 1);
            } catch (Exception ignored) {
            }
            return o.toString();
        }

        @JavascriptInterface
        public void setGuard(final String enabled, final String blocked) {
            SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
            // While a lock is active the native side refuses every change (the app UI can't override it).
            if (System.currentTimeMillis() < sp.getLong("lock_until", 0)) return;
            sp.edit()
                .putBoolean("enabled", "1".equals(enabled) || "true".equals(enabled))
                .putString("blocked", blocked == null ? "" : blocked)
                .apply();
        }

        @JavascriptInterface
        public void setGuardLock(final long untilMs, final boolean strict) {
            SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
            if (untilMs > System.currentTimeMillis()) {
                // locking implies the guard is on with at least Instagram blocked
                String blocked = sp.getString("blocked", "com.instagram.android");
                if (blocked == null || blocked.isEmpty()) blocked = "com.instagram.android";
                sp.edit()
                    .putBoolean("enabled", true)
                    .putString("blocked", blocked)
                    .putLong("lock_until", untilMs)
                    .putInt("lock_strict", strict ? 1 : 0)
                    .apply();
            } else {
                sp.edit().putLong("lock_until", 0).apply();
            }
        }

        @JavascriptInterface
        public void setGuardVisible(final boolean visible) {
            guardVisible = visible;
        }

        @JavascriptInterface
        public void setGuardSummary(final String json) {
            if (json == null) return;
            try {
                getSharedPreferences(GUARD_PREFS, MODE_PRIVATE).edit().putString("summary", json).apply();
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public void openAppSettings() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + getPackageName()));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public boolean isGuardServiceEnabled() {
            return guardServiceEnabled();
        }

        @JavascriptInterface
        public void openAccessibilitySettings() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent i = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public void allowOnce(final String pkg, final int minutes) {
            if (pkg == null || pkg.trim().isEmpty()) return;
            int m = Math.max(1, Math.min(60, minutes));
            SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
            sp.edit().putLong("allow_" + pkg.trim(), System.currentTimeMillis() + m * 60000L).apply();
        }

        @JavascriptInterface
        public void openApp(final String pkg) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent lp = getPackageManager().getLaunchIntentForPackage(pkg);
                        if (lp != null) {
                            lp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(lp);
                        }
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public void goHome() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent i = new Intent(Intent.ACTION_MAIN);
                        i.addCategory(Intent.CATEGORY_HOME);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public void saveFile(final String name, final String mime, final String base64) {
            try {
                final byte[] data = Base64.decode(base64, Base64.DEFAULT);
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
                    cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                    cv.put(MediaStore.Downloads.IS_PENDING, 1);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri == null) return;
                    OutputStream os = getContentResolver().openOutputStream(uri);
                    os.write(data);
                    os.close();
                    cv.clear();
                    cv.put(MediaStore.Downloads.IS_PENDING, 0);
                    getContentResolver().update(uri, cv, null, null);
                } else {
                    File dir = getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS);
                    if (dir == null) dir = getFilesDir();
                    if (!dir.exists()) dir.mkdirs();
                    File f = new File(dir, name);
                    FileOutputStream fos = new FileOutputStream(f);
                    fos.write(data);
                    fos.close();
                }
                prune(name, 5);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this, "已儲存到 Downloads：" + name, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception ex) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this, "儲存失敗", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }

        private void prune(String justSaved, int keep) {
            if (Build.VERSION.SDK_INT < 29) return;
            Cursor c = null;
            try {
                String prefix = justSaved.length() > 12 ? justSaved.substring(0, justSaved.lastIndexOf('-') + 1) : justSaved;
                Uri col = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
                c = getContentResolver().query(col,
                        new String[]{MediaStore.Downloads._ID},
                        MediaStore.Downloads.DISPLAY_NAME + " LIKE ?",
                        new String[]{prefix + "%"},
                        MediaStore.Downloads.DATE_ADDED + " DESC");
                if (c == null) return;
                int idCol = c.getColumnIndexOrThrow(MediaStore.Downloads._ID);
                int n = 0;
                while (c.moveToNext()) {
                    if (++n <= keep) continue;
                    getContentResolver().delete(
                            ContentUris.withAppendedId(col, c.getLong(idCol)), null, null);
                }
            } catch (Exception ignored) {
            } finally {
                if (c != null) c.close();
            }
        }
    }
}
