package com.pipmaker.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Volumes (kept in memory too, because they are read constantly). */
final class Settings {
    static float music = 0.5f, sound = 0.8f, dialog = 1f;
    static boolean fewerEffects;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("settings", Context.MODE_PRIVATE); }

    static void load(Context c) {
        SharedPreferences p = prefs(c);
        music = p.getFloat("music", 0.5f);
        sound = p.getFloat("sound", 0.8f);
        dialog = p.getFloat("dialog", 1f);
        fewerEffects = p.getBoolean("fewer", false);
    }

    static void save(Context c) {
        prefs(c).edit().putFloat("music", music).putFloat("sound", sound).putFloat("dialog", dialog)
                .putBoolean("fewer", fewerEffects).commit();
    }
}
