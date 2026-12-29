package com.pipmaker.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.Random;

/** Falling Chip: drop five chips through the pegs and collect stars. */
public class ChipActivity extends BaseActivity {
    private Board board;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        board = new Board(this);
        if (state != null) {
            board.stars = state.getInt("stars");
            board.chips = state.getInt("chips");
        }
        root.addView(board);
        int s = Ui.dp(this, 68);
        root.addView(new Ui.Button(this, Icons.HOME, "Back", null, new Runnable() { public void run() { finish(); } }),
                new FrameLayout.LayoutParams(s, s));
        setContentView(root);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("stars", board.stars);
        out.putInt("chips", board.chips);
    }

    private final class Board extends View {
        int stars, chips = 5;
        private final Plinko p = new Plinko(new Random());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final Buddy buddy;
        private float unit, left, top, aim = Plinko.WIDTH / 2;
        private long last, cheer, ticked;
        private int landed = -1;
        private String message = "Slide your finger, then let go!";

        Board(Context c) {
            super(c);
            buddy = new Buddy(c, this);
        }

        private void text(Canvas c, String s, float x, float y, float size, int color) {
            paint.setColor(color);
            paint.setTextSize(size);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Ui.font(getContext(), Pen.ROUND));
            c.drawText(s, x, y, paint);
            paint.setTypeface(null);
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            unit = Math.min(h / (Plinko.HEIGHT + 0.8f), w * 0.6f / Plinko.WIDTH);
            left = (w - unit * Plinko.WIDTH) / 2;
            top = (h - unit * (Plinko.HEIGHT + 0.8f)) / 2;
            long now = SystemClock.uptimeMillis();
            if (p.falling) {
                int slot = p.step(Math.min(0.05f, (now - last) / 1000f));
                if (p.bumped && now - ticked > 90) { ticked = now; Ui.play(Ui.TICK); }
                if (slot >= 0) land(slot);
            }
            last = now;

            c.drawColor(0xFF2F62B8);
            paint.setColor(0xFFFFF3C4);
            r.set(left, top, left + unit * Plinko.WIDTH, top + unit * (Plinko.HEIGHT + 0.8f));
            c.drawRoundRect(r, unit * 0.3f, unit * 0.3f, paint);
            paint.setColor(0xFF8A4FE0);
            for (int row = 0; row < Plinko.ROWS; row++) {
                for (int i = 0; i < Plinko.pegs(row); i++) {
                    c.drawCircle(left + Plinko.pegX(row, i) * unit, top + Plinko.pegY(row) * unit, Plinko.PEG * unit * 1.3f, paint);
                }
            }
            int[] colors = {0xFF5CCBF5, 0xFF3DBB56, 0xFFFF8A2A, 0xFFFF6FB5, 0xFFEF3B3B};
            for (int i = 0; i < Plinko.STARS.length; i++) {
                paint.setColor(i == landed && now - cheer < 1500 && now / 150 % 2 == 0 ? 0xFFFFE066 : colors[Math.min(i, 8 - i)]);
                r.set(left + i * unit + 2, top + unit * (Plinko.HEIGHT - 0.1f), left + (i + 1) * unit - 2,
                        top + unit * (Plinko.HEIGHT + 0.75f));
                c.drawRoundRect(r, unit * 0.15f, unit * 0.15f, paint);
                text(c, String.valueOf(Plinko.STARS[i]), r.centerX(), r.centerY() + unit * 0.18f, unit * 0.5f, 0xFFFFFFFF);
            }
            float cx = p.falling || chips < 5 && now - cheer < 1500 ? p.x : aim;
            float cy = p.falling || chips < 5 && now - cheer < 1500 ? p.y : 0.5f;
            if (p.falling || chips > 0 || now - cheer < 1500) {
                paint.setColor(0xFFEF3B3B);
                c.drawCircle(left + cx * unit, top + cy * unit, Plinko.CHIP * unit, paint);
                paint.setColor(0xFFFFE066);
                c.drawCircle(left + cx * unit, top + cy * unit, Plinko.CHIP * unit * 0.55f, paint);
            }
            float side = left / 2;
            text(c, "Falling Chip", side, h * 0.3f, Math.min(unit * 0.8f, left * 0.17f), 0xFFFFFFFF);
            text(c, "\u2605 " + stars, side, h * 0.46f, unit * 1.2f, 0xFFFFE066);
            text(c, "Chips: " + chips, side, h * 0.58f, unit * 0.6f, 0xFFFFFFFF);
            text(c, message, w / 2, top + unit * 1.25f, unit * 0.42f, 0xFF2D3A8C);
            float hop = now - cheer < 1500 ? (now - cheer) / 750f : 0;
            buddy.draw(c, w - side, h * 0.85f, Math.min(h * 0.5f, left * 1.1f), hop);
            if (p.falling || now - cheer < 1600) postInvalidateDelayed(16);
        }

        private void land(int slot) {
            landed = slot;
            cheer = SystemClock.uptimeMillis();
            stars += Plinko.STARS[slot];
            Ui.play(Plinko.STARS[slot] >= 5 ? Ui.YAY : Ui.CHIME);
            message = chips > 0 ? "+" + Plinko.STARS[slot] + " stars!"
                    : "You got " + stars + " stars! Tap to play again.";
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (p.falling || unit == 0) return true;
            int a = e.getActionMasked();
            if (chips == 0) {
                if (a == MotionEvent.ACTION_UP && SystemClock.uptimeMillis() - cheer > 1200) {
                    chips = 5;
                    stars = 0;
                    message = "Slide your finger, then let go!";
                    Ui.play(Ui.POP);
                    invalidate();
                }
                return true;
            }
            aim = Math.max(Plinko.CHIP, Math.min(Plinko.WIDTH - Plinko.CHIP, (e.getX() - left) / unit));
            cheer = 0;
            if (a == MotionEvent.ACTION_UP) {
                chips--;
                p.drop(aim);
                last = SystemClock.uptimeMillis();
                message = "";
                Ui.play(Ui.POP);
            }
            invalidate();
            return true;
        }
    }
}
