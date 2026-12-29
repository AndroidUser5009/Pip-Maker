package com.pipmaker.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Who is playing. Ages 4 and 5 get safe chat only; 6 to 8 may also type, with the word filter. */
final class Profile {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("kid", Context.MODE_PRIVATE); }

    static boolean isSet(Context c) { return prefs(c).getInt("age", 0) >= 4; }

    static int age(Context c) { return prefs(c).getInt("age", 4); }

    static String name(Context c) { return prefs(c).getString("name", ""); }

    static boolean canType(Context c) { return age(c) >= 6 && Gate.prefs(c).getBoolean("typing", true); }

    static void save(Context c, String name, int age) {
        prefs(c).edit().putString("name", name).putInt("age", age).commit();
    }
}
