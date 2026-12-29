package com.pipmaker.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.Random;

/** Block Sorting: place blocks 1, 2 and 3 under three pictures in order. */
public class SortingActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.addView(new Table(this));
        int s = Ui.dp(this, 68);
        root.addView(new Ui.Button(this, Icons.HOME, "Back", null, new Runnable() { public void run() { finish(); } }),
                new FrameLayout.LayoutParams(s, s));
        setContentView(root);
    }

    private final class Table extends View {
        private final Random random = new Random();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final Path star = new Path();
        private final Buddy buddy;
        private Sorting puzzle;
        private final int[] on = new int[3];      // which block each picture holds, 0 for none
        private int held = 1, won;
        private long solvedAt, wrongAt;
        private String message;

        Table(Context c) {
            super(c);
            buddy = new Buddy(c, this);
            next();
        }

        private void next() {
            puzzle = new Sorting(Profile.age(getContext()), random);
            on[0] = on[1] = on[2] = 0;
            held = 1;
            solvedAt = 0;
            message = Sorting.ASK[puzzle.kind];
            invalidate();
        }

        private float cardX(int i) { return getWidth() * (0.22f + i * 0.24f); }

        private void text(Canvas c, String s, float x, float y, float size, int color) {
            p.setColor(color);
            p.setTextSize(size);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Ui.font(getContext(), Pen.ROUND));
            float max = getWidth() * 0.82f, wide = p.measureText(s);
            if (wide > max) p.setTextSize(size * max / wide);
            c.drawText(s, x, y, p);
            p.setTypeface(null);
        }

        private void box(Canvas c, float x, float y, float hw, float hh, int color) {
            p.setColor(color);
            r.set(x - hw, y - hh, x + hw, y + hh);
            c.drawRoundRect(r, hh * 0.2f, hh * 0.2f, p);
        }

        private void block(Canvas c, float x, float y, float s, int n) {
            int[] colors = {0xFFEF3B3B, 0xFF2F62E0, 0xFF2FA84F};
            box(c, x, y, s, s, colors[n - 1]);
            text(c, String.valueOf(n), x, y + s * 0.45f, s * 1.3f, 0xFFFFFFFF);
        }

        private void star(Canvas c, float x, float y, float s) {
            star.reset();
            for (int i = 0; i < 10; i++) {
                double a = Math.PI * (i / 5.0 - 0.5);
                float d = i % 2 == 0 ? s : s * 0.45f;
                float px = x + (float) Math.cos(a) * d, py = y + (float) Math.sin(a) * d;
                if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
            }
            star.close();
            p.setColor(0xFFFFB300);
            c.drawPath(star, p);
        }

        private void picture(Canvas c, int i, float x, float y, float hw, float hh) {
            int v = puzzle.value[i];
            if (puzzle.kind == Sorting.DOTS) {
                float s = Math.min(hw / 4.2f, hh / 4f);
                int rows = (v + 2) / 3;
                for (int k = 0; k < v; k++) {
                    int row = k / 3, inRow = Math.min(3, v - row * 3);
                    star(c, x + (k % 3 - (inRow - 1) / 2f) * s * 2.3f, y + (row - (rows - 1) / 2f) * s * 2.1f, s);
                }
            } else if (puzzle.kind == Sorting.SIZES) {
                float s = Math.min(hw, hh) * (0.2f + 0.12f * v);
                p.setColor(0xFF8A4FE0);
                c.drawCircle(x, y, s, p);
                p.setColor(0xFFFFFFFF);
                c.drawCircle(x - s * 0.33f, y - s * 0.15f, s * 0.14f, p);
                c.drawCircle(x + s * 0.33f, y - s * 0.15f, s * 0.14f, p);
                p.setColor(0xFF5BD06A);
                c.drawCircle(x, y - s * 1.02f, s * 0.14f, p);
            } else if (puzzle.kind == Sorting.TOWERS) {
                float each = hh * 1.8f / 6, bottom = y + hh * 0.9f;
                for (int k = 0; k < v; k++) {
                    box(c, x, bottom - each * (k + 0.5f), hw * 0.3f, each * 0.45f, k % 2 == 0 ? 0xFFFF8A2A : 0xFF5CCBF5);
                }
            } else {
                text(c, puzzle.text[i], x, y + hh * 0.15f, hh * 0.5f, 0xFF2D3A8C);
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), hw = w * 0.1f, hh = h * 0.22f, s = Math.min(h * 0.08f, w * 0.05f);
            long now = SystemClock.uptimeMillis();
            c.drawColor(0xFFDDF1FF);
            text(c, "Block Sorting   \u2605 " + won, w / 2, h * 0.09f, h * 0.075f, 0xFF2D3A8C);
            text(c, message, w / 2, h * 0.19f, h * 0.055f, 0xFF223355);
            for (int i = 0; i < 3; i++) {
                float x = cardX(i) + (now - wrongAt < 500 ? (float) Math.sin(now / 30.0) * s * 0.2f : 0);
                box(c, x, h * 0.45f, hw, hh, 0xFFFFFFFF);
                picture(c, i, x, h * 0.45f, hw, hh * 0.9f);
                box(c, x, h * 0.75f, s * 1.15f, s * 1.15f, 0x33223355);
                if (on[i] > 0) block(c, x, h * 0.75f, s, on[i]);
            }
            for (int n = 1; n <= 3; n++) {
                if (placed(n)) continue;
                float x = w * (0.22f + (n - 1) * 0.24f);
                if (n == held) box(c, x, h * 0.91f, s * 1.3f, s * 1.3f, 0xFFFFE066);
                block(c, x, h * 0.91f, s, n);
            }
            buddy.draw(c, w * 0.9f, h * 0.86f, h * 0.4f, solvedAt > 0 ? (now - solvedAt) / 750f : 0);
            if (now - wrongAt < 500 || solvedAt > 0 && now - solvedAt < 1800) postInvalidateDelayed(30);
            else if (solvedAt > 0) next();
        }

        private boolean placed(int n) { return on[0] == n || on[1] == n || on[2] == n; }

        private int free() {
            for (int n = 1; n <= 3; n++) if (!placed(n)) return n;
            return 0;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a != MotionEvent.ACTION_DOWN && a != MotionEvent.ACTION_POINTER_DOWN || solvedAt > 0) return true;
            float x = e.getX(e.getActionIndex()), y = e.getY(e.getActionIndex()), w = getWidth(), h = getHeight();
            if (y > h * 0.83f) {
                for (int n = 1; n <= 3; n++) {
                    if (Math.abs(x - w * (0.22f + (n - 1) * 0.24f)) < w * 0.1f && !placed(n)) {
                        held = n;
                        Ui.play(Ui.CLICK);
                    }
                }
            } else if (y > h * 0.23f) {
                for (int i = 0; i < 3; i++) {
                    if (Math.abs(x - cardX(i)) > w * 0.11f) continue;
                    if (on[i] > 0) {
                        held = on[i];
                        on[i] = 0;
                        Ui.play(Ui.LIFT);
                    } else if (held > 0) {
                        on[i] = held;
                        held = free();
                        Ui.play(Ui.PLACE);
                        if (held == 0) check();
                    }
                }
            }
            invalidate();
            return true;
        }

        private void check() {
            int right = 0;
            for (int i = 0; i < 3; i++) {
                if (on[i] == puzzle.rank(i)) right++;
                else on[i] = 0;
            }
            if (right == 3) {
                for (int i = 0; i < 3; i++) on[i] = puzzle.rank(i);
                won++;
                solvedAt = SystemClock.uptimeMillis();
                message = "You sorted them! Hooray!";
                Ui.play(Ui.YAY);
            } else {
                wrongAt = SystemClock.uptimeMillis();
                held = free();
                message = right + " in the right place. Try the others again!";
                Ui.play(Ui.NOPE);
            }
        }
    }
}
