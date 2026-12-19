package com.edwinguan.sprint;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Cache provider: serves the downloaded update APK to the package installer and a
 * writable capture.jpg target to the camera (file:// URIs are rejected since Android 7).
 */
public class ApkProvider extends ContentProvider {

    public static final String AUTHORITY = "com.edwinguan.sprint.apk";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/update.apk");
    public static final Uri CAPTURE_URI = Uri.parse("content://" + AUTHORITY + "/capture.jpg");

    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) {
        String last = u == null ? "" : String.valueOf(u.getLastPathSegment());
        return "capture.jpg".equals(last) ? "image/jpeg" : "application/vnd.android.package-archive";
    }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String last = uri == null ? "" : String.valueOf(uri.getLastPathSegment());
        File f = "capture.jpg".equals(last)
                ? new File(getContext().getCacheDir(), "capture.jpg")
                : new File(getContext().getCacheDir(), "update.apk");
        boolean write = mode != null && mode.indexOf('w') >= 0;
        int flags = write
                ? (ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE)
                : ParcelFileDescriptor.MODE_READ_ONLY;
        return ParcelFileDescriptor.open(f, flags);
    }
}
