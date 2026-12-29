package com.pipmaker.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Daily play time and bedtime, chosen by a grown-up. */
final class Limits {
    private static long since = -1;

    private static String today() { return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()); }

    static int usedSeconds(Context c) {
        SharedPreferences p = Settings.prefs(c);
        return today().equals(p.getString("day", "")) ? p.getInt("used", 0) : 0;
    }

    /** Call often while a play screen is showing. */
    static void tick(Context c) {
        long now = SystemClock.elapsedRealtime();
        if (since < 0) { since = now; return; }
        int add = (int) ((now - since) / 1000);
        if (add <= 0) return;
        since += add * 1000L;
        Settings.prefs(c).edit().putInt("used", usedSeconds(c) + add).putString("day", today()).apply();
    }

    static void stop(Context c) {
        if (since >= 0) tick(c);
        since = -1;
    }

    /** Minutes allowed today, including any extra a grown-up gave. 0 = no limit. */
    static int allowedMinutes(Context c) {
        SharedPreferences p = Settings.prefs(c);
        int base = p.getInt("minutes", 0);
        return base == 0 ? 0 : base + (today().equals(p.getString("extraDay", "")) ? p.getInt("extra", 0) : 0);
    }

    static boolean inBedtime(int hour, int from, int to) {
        if (from < 0) return false;
        return from > to ? hour >= from || hour < to : hour >= from && hour < to;
    }

    /** Null when playing is fine, otherwise why not. */
    static String reason(Context c) {
        SharedPreferences p = Settings.prefs(c);
        if (System.currentTimeMillis() < p.getLong("pass", 0)) return null;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (inBedtime(hour, p.getInt("bedFrom", -1), 7)) return "It's bedtime. The Pips are sleeping.";
        int max = allowedMinutes(c);
        if (max > 0 && usedSeconds(c) >= max * 60) return "Time for a break! See you tomorrow.";
        return null;
    }

    /** A grown-up allows 15 more minutes. */
    static void more(Context c) {
        SharedPreferences p = Settings.prefs(c);
        int extra = today().equals(p.getString("extraDay", "")) ? p.getInt("extra", 0) : 0;
        int needed = Math.max(0, usedSeconds(c) / 60 - allowedMinutes(c));
        p.edit().putInt("extra", extra + needed + 15).putString("extraDay", today())
                .putLong("pass", System.currentTimeMillis() + 15 * 60000L).commit();
    }
}
