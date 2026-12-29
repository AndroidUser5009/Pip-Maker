package com.pipmaker.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/** Lets the camera app write one temporary photo into our private cache. Not exported. */
public class PhotoProvider extends ContentProvider {
    static final Uri URI = Uri.parse("content://com.pipmaker.app.photo/shot.jpg");

    static File file(Context c) { return new File(c.getCacheDir(), "shot.jpg"); }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"/shot.jpg".equals(uri.getPath())) throw new FileNotFoundException();
        int m = ParcelFileDescriptor.MODE_READ_ONLY;
        if (mode.contains("w")) m = ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE;
        // "rw" is used to add details to a finished photo, so it must not be emptied
        if ("w".equals(mode) || mode.contains("t")) m |= ParcelFileDescriptor.MODE_TRUNCATE;
        return ParcelFileDescriptor.open(file(getContext()), m);
    }

    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri uri) { return "image/jpeg"; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
