package com.pipmaker.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The Pip House mailbox: the last 40 texts to and from approved contacts. */
final class Mail {
    /** Children can only send these. */
    static final String[] PHRASES = {
            "Hi!", "I love you!", "I miss you!", "Good morning!", "Good night!", "How are you?",
            "I'm happy today!", "I made a new Pip!", "I painted something!", "Guess what?", "Thank you!", "Yes!",
            "No, thank you.", "See you soon!", "Can you call me?", "Can you come get me?", "I'm having fun!",
            "I'm hungry!", "When are you home?", "You're the best!"};

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("mail", Context.MODE_PRIVATE); }

    static synchronized JSONArray all(Context c) {
        try {
            return new JSONArray(prefs(c).getString("list", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    static synchronized void add(Context c, String who, String text, boolean incoming) {
        JSONArray old = all(c), out = new JSONArray();
        try {
            for (int i = Math.max(0, old.length() - 39); i < old.length(); i++) out.put(old.get(i));
            out.put(new JSONObject().put("who", who).put("text", text).put("in", incoming)
                    .put("at", System.currentTimeMillis()));
        } catch (JSONException e) {
            return;
        }
        SharedPreferences.Editor e = prefs(c).edit().putString("list", out.toString());
        if (incoming) e.putInt("unread", unread(c) + 1);
        e.commit();
    }

    static int unread(Context c) { return prefs(c).getInt("unread", 0); }

    static void read(Context c) { prefs(c).edit().putInt("unread", 0).commit(); }

    /** Same phone number? Compares the last ten digits; very short numbers must match exactly. */
    static boolean sameNumber(String a, String b) {
        String x = a.replaceAll("[^0-9]", ""), y = b.replaceAll("[^0-9]", "");
        if (x.length() < 7 || y.length() < 7) return x.length() > 0 && x.equals(y);
        int n = Math.min(10, Math.min(x.length(), y.length()));
        return x.substring(x.length() - n).equals(y.substring(y.length() - n));
    }

    /** No web links in a child's mailbox. */
    static String clean(String text) {
        String t = text.replaceAll("(?i)\\b(https?://|www\\.)\\S+|\\b\\S+\\.(com|net|org|io|ly|co|me|info|xyz)\\b\\S*", "(link removed)");
        t = WordFilter.mask(t);
        return t.length() > 200 ? t.substring(0, 200) + "..." : t;
    }
}
