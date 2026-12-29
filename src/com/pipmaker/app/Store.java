package com.pipmaker.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Saved Pips live in the app's private storage. "_p" in the name marks a photo Pip. */
final class Store {
    private static File dir(Context c) {
        File d = new File(c.getFilesDir(), "pips");
        d.mkdirs();
        return d;
    }

    static List<File> list(Context c) {
        List<File> out = new ArrayList<File>();
        File[] all = dir(c).listFiles();
        if (all != null) for (File f : all) if (f.getName().endsWith(".skin.png")) out.add(f);
        Collections.sort(out, Collections.reverseOrder());
        return out;
    }

    static File thumb(File skin) { return new File(skin.getPath().replace(".skin.png", ".thumb.png")); }

    static boolean isPhoto(File skin) { return skin.getName().contains("_p"); }

    /** 0-9 for a special Pip, otherwise -1. */
    static int special(File skin) {
        int i = skin.getName().indexOf("_s");
        return i < 0 ? -1 : skin.getName().charAt(i + 2) - '0';
    }

    static boolean save(Context c, int[] pixels, String tag, Bitmap thumb) {
        File skin = new File(dir(c), "pip" + System.currentTimeMillis() + tag + ".skin.png");
        boolean ok = write(skin, toBitmap(pixels)) && write(thumb(skin), thumb);
        if (!ok) delete(c, skin);
        return ok;
    }

    static void delete(Context c, File skin) {
        homes(c).edit().remove(skin.getName()).commit();
        thumb(skin).delete();
        skin.delete();
    }

    static SharedPreferences homes(Context c) { return c.getSharedPreferences("homes", Context.MODE_PRIVATE); }

    static Bitmap toBitmap(int[] pixels) {
        return Bitmap.createBitmap(pixels, PipModel.TEX, PipModel.TEX, Bitmap.Config.ARGB_8888);
    }

    static boolean write(File f, Bitmap b) {
        try {
            File tmp = new File(f.getPath() + ".tmp");
            FileOutputStream o = new FileOutputStream(tmp);
            boolean ok;
            try {
                ok = b.compress(Bitmap.CompressFormat.PNG, 100, o);
            } finally {
                o.close();
            }
            return ok && tmp.renameTo(f);
        } catch (IOException e) {
            return false;
        }
    }

    static boolean read(File f, int[] into) {
        Bitmap b = BitmapFactory.decodeFile(f.getPath());
        if (b == null || b.getWidth() != PipModel.TEX || b.getHeight() != PipModel.TEX) return false;
        b.getPixels(into, 0, PipModel.TEX, 0, 0, PipModel.TEX, PipModel.TEX);
        return true;
    }

    static File draft(Context c, boolean photo) { return new File(c.getFilesDir(), photo ? "draft_p.png" : "draft.png"); }
}
