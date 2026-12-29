package com.pipmaker.app;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** A telephone that only rings the five people a grown-up chose. The keypad is for play. */
public class PhoneActivity extends BaseActivity {
    private final String[] names = new String[5], numbers = new String[5];
    private Phone phone;
    private ToneGenerator tones;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        phone = new Phone(this);
        root.addView(phone);
        LinearLayout bar = Ui.box(this, true);
        Ui.Button back = new Ui.Button(this, Icons.HOME, "Back", null, new Runnable() { public void run() { finish(); } });
        Ui.Button lock = new Ui.Button(this, Icons.LOCK, "Grown-ups", null, new Runnable() {
            public void run() {
                Gate.open(PhoneActivity.this, new Runnable() {
                    public void run() { go(new Intent(PhoneActivity.this, ParentActivity.class)); }
                });
            }
        });
        int s = Ui.dp(this, 64);
        bar.addView(back, new LinearLayout.LayoutParams(s, s));
        bar.addView(lock, new LinearLayout.LayoutParams(s, s));
        root.addView(bar, new FrameLayout.LayoutParams(-2, -2, Gravity.LEFT | Gravity.TOP));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences p = Gate.prefs(this);
        for (int i = 0; i < 5; i++) {
            names[i] = p.getString("name" + i, "");
            numbers[i] = p.getString("number" + i, "");
            if (numbers[i].length() == 0) names[i] = "";
        }
        try {
            tones = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
        } catch (RuntimeException e) {
            tones = null;
        }
        phone.invalidate();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (tones != null) tones.release();
        tones = null;
    }

    private void press(int key) {
        int tone = key < 9 ? ToneGenerator.TONE_DTMF_1 + key
                : key == 9 ? ToneGenerator.TONE_DTMF_S : key == 10 ? ToneGenerator.TONE_DTMF_0 : ToneGenerator.TONE_DTMF_P;
        if (tones != null) tones.startTone(tone, 160);
    }

    private void choose(final int n) {
        if (names[n].length() == 0) { Ui.play(Ui.NOPE); return; }
        Ui.play(Ui.HELLO);
        ask("Call " + names[n] + "?")
                .setPositiveButton("Yes, call!", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { call(n); }
                }).setNegativeButton("No", null).show();
    }

    static String today() { return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()); }

    private void call(int n) {
        SharedPreferences p = Gate.prefs(this);
        int limit = p.getInt("limit", 5);
        int used = today().equals(p.getString("day", "")) ? p.getInt("calls", 0) : 0;
        if (limit > 0 && used >= limit) {
            Ui.play(Ui.NOPE);
            ask("That's all the calls for today!").setPositiveButton("OK", null).show();
            return;
        }
        boolean real = getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
                && (Build.VERSION.SDK_INT < 23
                || checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED);
        if (real) {
            try {
                startActivity(new Intent(Intent.ACTION_CALL, Uri.fromParts("tel", numbers[n], null)));
                p.edit().putString("day", today()).putInt("calls", used + 1).commit();
                return;
            } catch (RuntimeException e) {
                real = false;
            }
        }
        Ui.play(Ui.RING);
        ask("Pretend call: " + names[n] + " says hi!\n(This device can't make real calls yet.)")
                .setPositiveButton("Bye!", null).show();
    }

    private final class Phone extends View {
        private final AndroidPen pen;
        private int key = -1;
        private String typed = "Hello!";
        private float scale = 1, left, top;

        Phone(Context c) {
            super(c);
            pen = new AndroidPen(c);
        }

        @Override
        protected void onDraw(Canvas c) {
            scale = Math.min(getWidth() / 1000f, getHeight() / 600f);
            left = (getWidth() - 1000 * scale) / 2;
            top = (getHeight() - 600 * scale) / 2;
            pen.canvas = c;
            c.drawColor(0xFFBFE6FF);
            pen.push(left, top, scale);
            Art.phone(pen, names, key, typed, false, 0);
            pen.pop();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();
            int index = action == MotionEvent.ACTION_POINTER_DOWN ? e.getActionIndex() : 0;
            float x = (e.getX(index) - left) / scale, y = (e.getY(index) - top) / scale;
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                for (int k = 0; k < 12; k++) {
                    float[] a = Art.keyAt(k);
                    if (Math.hypot(x - a[0], y - a[1]) < 40) {
                        key = k;
                        if (typed.equals("Hello!") || typed.length() > 6) typed = "";
                        typed += Art.KEYS.charAt(k);
                        press(k);
                    }
                }
                for (int n = 0; n < 5; n++) {
                    float[] a = Art.contactAt(n);
                    if (x >= a[0] && x <= a[0] + a[2] && y >= a[1] && y <= a[1] + a[3]) choose(n);
                }
            } else if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                key = -1;
            }
            invalidate();
            return true;
        }
    }
}
