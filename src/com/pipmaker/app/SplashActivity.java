package com.pipmaker.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

/** The iloke Games logo, then the game's name. Tap to skip. */
public class SplashActivity extends Activity {
    static final String STUDIO = "iloke Games";

    private final Handler handler = new Handler();
    private boolean done;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        Ui.init(this);
        setContentView(new Logo(this));
    }

    private final Runnable jingle = new Runnable() { public void run() { Ui.play(Ui.LOGO); } };
    private final Runnable next = new Runnable() { public void run() { carryOn(); } };

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(jingle, 450);   // the sounds need a moment to load
        handler.postDelayed(next, 3800);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_UP) carryOn();
        return true;
    }

    private void carryOn() {
        if (done) return;
        done = true;
        startActivity(new Intent(this, Profile.isSet(this) ? HomeActivity.class : SetupActivity.class));
        overridePendingTransition(R.anim.open_in, R.anim.open_out);
        finish();
    }

    /** A leaf-topped game button, with letters that drop into place. */
    private static final class Logo extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final long born = SystemClock.uptimeMillis();

        Logo(Context c) { super(c); }

        private static float drop(float t) {   // 0 to 1 with a little bounce
            if (t <= 0) return 0;
            if (t >= 1) return 1;
            float s = t - 1;
            return 1 + s * s * (2.7f * s + 1.7f);
        }

        @Override
        protected void onDraw(Canvas c) {
            float t = (SystemClock.uptimeMillis() - born) / 1000f, w = getWidth(), h = getHeight();
            boolean second = t > 2.5f;
            c.drawColor(second ? 0xFFBFE6FF : 0xFF232452);
            p.setTextAlign(Paint.Align.CENTER);
            if (second) {
                p.setTypeface(Ui.font(getContext(), Pen.TITLE));
                p.setTextSize(h * 0.18f * drop((t - 2.5f) * 2.5f));
                p.setColor(0xFF2D3A8C);
                c.drawText("Pip Maker", w / 2, h * 0.56f, p);
            } else {
                float k = drop(t * 2), u = h * 0.13f * k, cx = w / 2, cy = h * 0.34f;
                p.setColor(0xFFFF8A2A);
                r.set(cx - u * 1.2f, cy - u, cx + u * 1.2f, cy + u);
                c.drawRoundRect(r, u * 0.7f, u * 0.7f, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(cx - u * 0.82f, cy - u * 0.12f, cx - u * 0.18f, cy + u * 0.12f, p);
                c.drawRect(cx - u * 0.62f, cy - u * 0.32f, cx - u * 0.38f, cy + u * 0.32f, p);
                c.drawCircle(cx + u * 0.35f, cy + u * 0.15f, u * 0.17f, p);
                c.drawCircle(cx + u * 0.75f, cy - u * 0.2f, u * 0.17f, p);
                p.setColor(0xFF5BD06A);
                for (int side = -1; side <= 1; side += 2) {
                    c.save();
                    c.rotate(side * (35 + (float) Math.sin(t * 6) * 5), cx, cy - u);
                    r.set(cx - u * 0.18f, cy - u * 1.75f, cx + u * 0.18f, cy - u);
                    c.drawOval(r, p);
                    c.restore();
                }
                p.setTypeface(Ui.font(getContext(), Pen.ROUND));
                p.setTextSize(h * 0.15f);
                p.setColor(0xFFFFFFFF);
                float x = cx - p.measureText(STUDIO) / 2;
                p.setTextAlign(Paint.Align.LEFT);
                for (int i = 0; i < STUDIO.length(); i++) {
                    String s = STUDIO.substring(i, i + 1);
                    float d = drop((t - 0.3f - i * 0.07f) * 3);
                    if (d > 0) c.drawText(s, x, h * 0.72f - (1 - d) * h * 0.8f, p);
                    x += p.measureText(s);
                }
            }
            p.setTypeface(null);
            postInvalidateDelayed(30);
        }
    }
}
