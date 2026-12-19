package com.edwinguan.sprint;

import android.app.Activity;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    private static final String HOME = "file:///android_asset/index.html";
    private static final int LIGHT_BG = 0xFFF4EEE1;
    private static final int DARK_BG = 0xFF14181A;
    private static final String GUARD_PREFS = "sprint_guard";
    private WebView web;
    private long lastBack = 0;
    private String pendingGuard = null;
    private boolean guardVisible = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (getIntent() != null) pendingGuard = getIntent().getStringExtra("guard_pkg");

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

        web.setWebChromeClient(new WebChromeClient());
        setContentView(web);
        web.loadUrl(HOME);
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
        final String safe = pkg == null ? "" : pkg.replace("'", "");
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    web.evaluateJavascript("window.__guard && window.__guard('" + safe + "')", null);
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

        /* ── 專注守衛 ── */
        @JavascriptInterface
        public String getGuardState() {
            SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
            JSONObject o = new JSONObject();
            try {
                o.put("enabled", sp.getBoolean("enabled", false));
                o.put("blocked", sp.getString("blocked", "com.instagram.android"));
                o.put("service", guardServiceEnabled());
            } catch (Exception ignored) {
            }
            return o.toString();
        }

        @JavascriptInterface
        public void setGuard(final String enabled, final String blocked) {
            SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
            sp.edit()
                .putBoolean("enabled", "1".equals(enabled) || "true".equals(enabled))
                .putString("blocked", blocked == null ? "" : blocked)
                .apply();
        }

        @JavascriptInterface
        public void setGuardVisible(final boolean visible) {
            guardVisible = visible;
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
            if (pkg == null) return;
            SharedPreferences sp = getSharedPreferences(GUARD_PREFS, MODE_PRIVATE);
            sp.edit().putLong("allow_" + pkg, System.currentTimeMillis() + minutes * 60000L).apply();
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
