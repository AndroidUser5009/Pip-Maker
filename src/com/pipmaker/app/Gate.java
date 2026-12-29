package com.pipmaker.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import java.security.MessageDigest;
import java.util.Random;

/** Grown-ups only: their PIN, or a sum that is too hard for little ones. */
final class Gate {
    private static int misses;
    private static long lockedUntil;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("grownups", Context.MODE_PRIVATE); }

    static String hash(String pin) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(("pip:" + pin).getBytes("UTF-8"));
            StringBuilder s = new StringBuilder();
            for (byte b : d) s.append(String.format(java.util.Locale.US, "%02x", b));
            return s.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void open(final BaseActivity a, final Runnable then) {
        if (SystemClock.elapsedRealtime() < lockedUntil) {
            Ui.play(Ui.NOPE);
            Toast.makeText(a, "Wait a little, then try again.", Toast.LENGTH_SHORT).show();
            return;
        }
        final String pin = prefs(a).getString("pin", null);
        Random r = new Random();
        int x = 13 + r.nextInt(7), y = 6 + r.nextInt(4);
        final String answer = String.valueOf(x * y);
        final EditText in = new EditText(a);
        in.setInputType(InputType.TYPE_CLASS_NUMBER
                | (pin != null ? InputType.TYPE_NUMBER_VARIATION_PASSWORD : 0));
        new AlertDialog.Builder(a)
                .setTitle(pin != null ? "Grown-ups: type your PIN" : "Grown-ups: what is " + x + " \u00d7 " + y + "?")
                .setView(in)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String typed = in.getText().toString().trim();
                        if (pin != null ? hash(typed).equals(pin) : typed.equals(answer)) {
                            misses = 0;
                            then.run();
                        } else {
                            Ui.play(Ui.NOPE);
                            if (++misses >= 3) { misses = 0; lockedUntil = SystemClock.elapsedRealtime() + 30000; }
                        }
                    }
                }).setNegativeButton("Back", null).show();
    }
}
