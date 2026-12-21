package com.edwinguan.sprint;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 學校通知橋：App 本身唔做任何 Google 登入／OAuth。
 * 用家喺自己嘅 Google 帳戶整一個 Apps Script 網頁應用（見 App 內「學校」分頁嘅步驟），
 * 佢負責用 GmailApp 讀信，App 只係定時 GET 嗰條 URL 攞 JSON（URL 內含私密 token）。
 */
public class GmailInbox {
    static final String PREFS = "sprint_school";
    static final String KEY_URL = "script_url";
    static final String KEY_SYNC = "last_sync";

    static String getUrl(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_URL, "");
    }

    static void setUrl(Context c, String url) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_URL, url == null ? "" : url.trim()).apply();
    }

    static void clear(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_URL).remove(KEY_SYNC).apply();
    }

    static void touchSync(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putLong(KEY_SYNC, System.currentTimeMillis()).apply();
    }

    static String statusJson(Context c) {
        JSONObject o = new JSONObject();
        try {
            SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String url = sp.getString(KEY_URL, "");
            o.put("connected", url != null && !url.isEmpty());
            o.put("lastSync", sp.getLong(KEY_SYNC, 0));
        } catch (Exception ignored) {
        }
        return o.toString();
    }

    /** Blocking GET. Returns {"ok":true,"messages":[...]} or {"ok":false,"error":"..."} */
    static String fetchSync(String url, int max) {
        HttpURLConnection conn = null;
        try {
            String sep = url.indexOf('?') >= 0 ? "&" : "?";
            URL u = new URL(url + sep + "max=" + max);
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(25000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "SprintStudy/1.0");
            int code = conn.getResponseCode();
            InputStream in = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            String text = "";
            if (in != null) {
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                in.close();
                text = new String(bo.toByteArray(), "UTF-8").trim();
            }
            if (code < 200 || code >= 300) {
                return "{\"ok\":false,\"error\":\"http_" + code + "\"}";
            }
            // must be a JSON object with ok=true
            JSONObject j = new JSONObject(text);
            if (!j.optBoolean("ok", false)) {
                String err = j.optString("error", "bad_response");
                return "{\"ok\":false,\"error\":" + JSONObject.quote(err) + "}";
            }
            return text;
        } catch (Exception e) {
            String msg = e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
            return "{\"ok\":false,\"error\":" + JSONObject.quote(msg) + "}";
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
