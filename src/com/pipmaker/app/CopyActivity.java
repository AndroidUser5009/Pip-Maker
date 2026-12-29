package com.pipmaker.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Copy the Pip: watch the colors light up, then tap them in the same order. */
public class CopyActivity extends BaseActivity {
    private static final int WIN = 12;
    private final Handler handler = new Handler();
    private Pads pads;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        pads = new Pads(this);
        root.addView(pads);
        int s = Ui.dp(this, 68);
        root.addView(new Ui.Button(this, Icons.HOME, "Back", null, new Runnable() { public void run() { finish(); } }),
                new FrameLayout.LayoutParams(s, s));
        setContentView(root);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacksAndMessages(null);
        pads.stop();
    }

    private final class Pads extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final Random random = new Random();
        private final List<Integer> order = new ArrayList<Integer>();
        private final Buddy buddy;
        private final boolean little = Profile.age(CopyActivity.this) < 6;
        private int lit = -1, next, mistakes, happy;
        private boolean playing, showing;
        private String message = "Tap the Pip to start!";

        Pads(Context c) {
            super(c);
            buddy = new Buddy(c, this);
        }

        void stop() {
            showing = false;
            lit = -1;
            playing = false;
            message = "Tap the Pip to start!";
            invalidate();
        }

        private int best() { return Profile.prefs(getContext()).getInt("best", 0); }

        private void start() {
            order.clear();
            order.add(random.nextInt(4));
            if (!little) order.add(random.nextInt(4));
            mistakes = 0;
            playing = true;
            happy = 0;
            demonstrate("Watch me!");
        }

        private void demonstrate(String say) {
            showing = true;
            message = say;
            lit = -1;
            invalidate();
            final int slot = little ? 900 : 620;
            for (int i = 0; i < order.size(); i++) {
                final int pad = order.get(i);
                handler.postDelayed(new Runnable() { public void run() { light(pad); } }, 900 + i * slot);
                handler.postDelayed(new Runnable() { public void run() { lit = -1; invalidate(); } }, 900 + i * slot + slot * 2 / 3);
            }
            handler.postDelayed(new Runnable() {
                public void run() { showing = false; next = 0; message = "Your turn!"; invalidate(); }
            }, 900 + order.size() * slot);
        }

        private void light(int pad) {
            lit = pad;
            Ui.play(Ui.TONE + pad);
            invalidate();
        }

        private float padX(int i) { return getWidth() * (i % 2 == 0 ? 0.24f : 0.76f); }
        private float padY(int i) { return getHeight() * (i < 2 ? 0.34f : 0.73f); }

        private void text(Canvas c, String s, float y, float size) {
            p.setColor(0xFFFFFFFF);
            p.setTextSize(size);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Ui.font(getContext(), Pen.ROUND));
            c.drawText(s, getWidth() / 2f, y, p);
            p.setTypeface(null);
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            c.drawColor(0xFF232452);
            int[] dim = {0xFF9C2B2B, 0xFF1F3FA8, 0xFF1F7A38, 0xFFB08A10};
            int[] bright = {0xFFFF6B6B, 0xFF6FA8FF, 0xFF6CF08A, 0xFFFFEE66};
            for (int i = 0; i < 4; i++) {
                float grow = lit == i ? 1.08f : 1;
                r.set(padX(i) - w * 0.15f * grow, padY(i) - h * 0.17f * grow, padX(i) + w * 0.15f * grow,
                        padY(i) + h * 0.17f * grow);
                p.setColor(lit == i ? bright[i] : dim[i]);
                c.drawRoundRect(r, h * 0.08f, h * 0.08f, p);
                // a different number of dots on each, so color is not the only clue
                p.setColor(0x88FFFFFF);
                for (int k = 0; k <= i; k++) c.drawCircle(padX(i) + (k - i / 2f) * h * 0.06f, padY(i), h * 0.018f, p);
            }
            text(c, "Copy the Pip", h * 0.11f, h * 0.08f);
            buddy.draw(c, w / 2, h * 0.72f, h * 0.4f, happy > 0 ? 0.25f : lit >= 0 ? 0.1f * (lit + 1) : 0);
            text(c, message, h * 0.84f, h * 0.065f);
            text(c, (playing ? "Round " + order.size() + "   " : "") + "Best: " + best(), h * 0.95f, h * 0.05f);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a != MotionEvent.ACTION_DOWN && a != MotionEvent.ACTION_POINTER_DOWN || showing) return true;
            float x = e.getX(e.getActionIndex()), y = e.getY(e.getActionIndex()), w = getWidth(), h = getHeight();
            if (!playing) {
                if (Math.abs(x - w / 2) < w * 0.09f && y > h * 0.3f && y < h * 0.75f) start();
                return true;
            }
            int hit = -1;
            for (int i = 0; i < 4; i++) {
                if (Math.abs(x - padX(i)) < w * 0.16f && Math.abs(y - padY(i)) < h * 0.18f) hit = i;
            }
            if (hit < 0) return true;
            happy = 0;
            light(hit);
            handler.postDelayed(new Runnable() { public void run() { if (!showing) { lit = -1; invalidate(); } } }, 260);
            if (hit != order.get(next)) miss();
            else if (++next == order.size()) win();
            return true;
        }

        private void miss() {
            Ui.play(Ui.NOPE);
            // little ones can try as often as they like; older players get one second chance
            if (little || ++mistakes < 2) {
                demonstrate("Oops! Watch again.");
            } else {
                playing = false;
                message = "Good try! Tap the Pip to play again.";
                invalidate();
            }
        }

        private void win() {
            showing = true;
            happy = 1;
            if (order.size() > best()) Profile.prefs(getContext()).edit().putInt("best", order.size()).commit();
            handler.postDelayed(new Runnable() {
                public void run() {
                    Ui.play(Ui.YAY);
                    if (order.size() >= WIN) {
                        showing = false;
                        playing = false;
                        message = "WOW! You copied all " + WIN + "!";
                        invalidate();
                    } else {
                        order.add(random.nextInt(4));
                        mistakes = 0;
                        demonstrate("Great copying!");
                    }
                }
            }, 500);
        }
    }
}
