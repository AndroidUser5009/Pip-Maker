package com.pipmaker.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.SoundPool;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Big picture buttons (most of our players can't read yet), fonts and sounds. */
final class Ui {
    static final int SWATCH = -1;

    static final int POP = 0, CLICK = 1, BRUSH = 2, FILL = 3, UNDO = 4, SPARKLE = 5, YAY = 6, SECRET = 7, WHOOSH = 8,
            POOF = 9, PLACE = 10, LIFT = 11, HELLO = 12, GIGGLE = 13, WEE = 14, BOING = 15, SNORE = 16, NOM = 17,
            DOOR = 18, TV = 19, HONK = 20, CHIME = 21, RING = 22, NOPE = 23, TUNE = 24, CLAP = 25,
            TICK = 26, LOGO = 27, TONE = 28;   // TONE to TONE + 3
    /** How long each sound lasts, so the microphone can ignore it. */
    private static final int[] MS = {100, 60, 100, 320, 240, 700, 850, 1800, 300, 360, 120, 120, 420, 600, 660, 360,
            1100, 520, 560, 360, 520, 1350, 650, 460, 2450, 120,
            60, 1800, 390, 390, 390, 390};
    private static volatile long quietAt;

    static void quiet(long ms) { quietAt = Math.max(quietAt, android.os.SystemClock.uptimeMillis() + ms); }

    static boolean noisy() { return android.os.SystemClock.uptimeMillis() < quietAt; }
    private static final int[] RAW = {R.raw.pop, R.raw.click, R.raw.brush, R.raw.fill, R.raw.undo, R.raw.sparkle,
            R.raw.yay, R.raw.secret, R.raw.whoosh, R.raw.poof, R.raw.place, R.raw.lift, R.raw.hello, R.raw.giggle,
            R.raw.wee, R.raw.boing, R.raw.snore, R.raw.nom, R.raw.door, R.raw.tv, R.raw.honk, R.raw.chime,
            R.raw.ring, R.raw.nope, R.raw.tune, R.raw.clap,
            R.raw.tick, R.raw.logo, R.raw.tone1, R.raw.tone2, R.raw.tone3, R.raw.tone4};
    private static SoundPool pool;
    private static final int[] ids = new int[RAW.length];
    private static Typeface[] fonts;

    static void init(Context c) {
        if (pool != null) return;
        Settings.load(c);
        Tier.detect(c);
        pool = new SoundPool(Tier.high ? 6 : 3, AudioManager.STREAM_MUSIC, 0);
        for (int i = 0; i < RAW.length; i++) ids[i] = pool.load(c.getApplicationContext(), RAW[i], 1);
    }

    static void play(int s) {
        // Pip noises and tunes follow the talking volume, everything else the effects volume
        boolean pip = s == HELLO || s == GIGGLE || s == WEE || s == SNORE || s == NOM;
        float v = pip ? Settings.dialog : Settings.sound;
        if (v <= 0 || pool == null) return;
        pool.play(ids[s], v, v, 1, 0, 1f);
        quiet(MS[s] + 200);
    }

    /** The sound that goes with a Pip movement. */
    static void voice(int anim) {
        play(anim == Pose.WAVE ? HELLO : anim == Pose.DANCE ? TUNE : anim == Pose.SPIN ? WEE
                : anim == Pose.HOP ? BOING : GIGGLE);
    }

    static Typeface font(Context c, int which) {
        if (fonts == null) {
            String[] names = {"ed", "vag", "flexure"};
            fonts = new Typeface[3];
            for (int i = 0; i < 3; i++) {
                try {
                    fonts[i] = Typeface.createFromAsset(c.getAssets(), "fonts/" + names[i] + ".ttf");
                } catch (RuntimeException e) {
                    fonts[i] = Typeface.DEFAULT_BOLD;   // never crash over a font
                }
            }
        }
        return fonts[which];
    }

    static TextView text(Context c, String s, int size, int font) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(0xFF2D3A8C);
        t.setTypeface(font(c, font));
        t.setGravity(android.view.Gravity.CENTER);
        return t;
    }

    static int dp(Context c, int v) { return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f); }

    static LinearLayout box(Context c, boolean vertical) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        return l;
    }

    static LinearLayout.LayoutParams weight(boolean vertical) {
        return new LinearLayout.LayoutParams(vertical ? -1 : 0, vertical ? 0 : -1, 1);
    }

    /** Buttons bounce in one after another when a screen opens. */
    static void popIn(View v) {
        if (!Tier.high) return;
        popIn(v, new int[1]);
    }

    private static void popIn(View v, int[] n) {
        if (v instanceof Button) {
            v.setScaleX(0);
            v.setScaleY(0);
            v.animate().scaleX(1).scaleY(1).setStartDelay(60 + 30 * n[0]++).setDuration(260)
                    .setInterpolator(new OvershootInterpolator(2f));
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) popIn(g.getChildAt(i), n);
        }
    }

    static final class Button extends View {
        private final int icon;
        String label;
        int tint = 0xFF2D6CDF;
        float iconScale = 1;
        int[] colors;
        boolean chosen;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();

        Button(Context c, int icon, String label, int[] colors, final Runnable action) {
            super(c);
            this.icon = icon; this.label = label; this.colors = colors;
            setContentDescription(label);
            setClickable(true);
            setSoundEffectsEnabled(false);
            setOnClickListener(new OnClickListener() {
                @Override public void onClick(View v) { play(POP); action.run(); }
            });
        }

        @Override
        public void setPressed(boolean pressed) {
            boolean was = isPressed();
            super.setPressed(pressed);
            if (was != pressed) {
                animate().scaleX(pressed ? 0.88f : 1).scaleY(pressed ? 0.88f : 1).setStartDelay(0).setDuration(90)
                        .setInterpolator(new OvershootInterpolator(3f));
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), m = Math.min(w, h) * 0.05f;
            float round = Math.min(w, h) * 0.26f;
            p.setStyle(Paint.Style.FILL);
            p.setShader(null);
            p.setColor(0x33223355);   // soft shadow
            r.set(m, m * 2.2f, w - m, h - m * 0.3f);
            c.drawRoundRect(r, round, round, p);
            r.set(m, m, w - m, h - m * 1.6f);
            p.setColor(isPressed() || (chosen && icon != SWATCH) ? 0xFFFFE066 : 0xFFFFFFFF);
            if (icon == SWATCH) {
                p.setColor(colors[0]);
                if (colors.length > 1) p.setShader(new LinearGradient(0, r.top, 0, r.bottom, colors, null, Shader.TileMode.CLAMP));
            }
            c.drawRoundRect(r, round, round, p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(chosen ? m * 2f : m * 0.6f);
            p.setColor(chosen ? 0xFF222233 : 0xFF9FB6CC);
            c.drawRoundRect(r, round, round, p);
            if (icon == SWATCH) return;
            boolean text = label.length() > 0 && h > dp(getContext(), 44);
            float s = Math.min(w * 0.62f, h * (text ? 0.48f : 0.66f)) * iconScale;
            float x = w / 2, y = text ? h * 0.36f : h * 0.47f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(tint);
            c.save();
            c.translate(x - s / 2, y - s / 2);
            c.scale(s / 24f, s / 24f);
            c.drawPath(Icons.get(icon), p);
            c.restore();
            if (text) {
                p.setColor(0xFF223355);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(font(getContext(), Pen.ROUND));
                float size = Math.min(h * 0.2f, w * 0.2f);
                p.setTextSize(size);
                float wide = p.measureText(label);
                if (wide > w * 0.82f) p.setTextSize(size * w * 0.82f / wide);
                c.drawText(label, x, h * 0.84f, p);
                p.setTypeface(null);
            }
        }
    }
}
