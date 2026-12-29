package com.pipmaker.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;
import java.util.Random;

/** Main menu: a new crowd of random Pips every time the app is opened. */
public class HomeActivity extends BaseActivity implements BaseActivity.Tumbler {
    @Override public void tumble() { crowd.tumble(); }
    // the secret knock: top right three times, then bottom left four times
    private int knocks;
    private long lastKnock;
    private static int lastSpecial = -1;
    private View content;
    private Crowd crowd;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.addView(new Bubbles(this));
        LinearLayout column = Ui.box(this, true);
        TextView title = Ui.text(this, getString(R.string.app_name), 46, Pen.TITLE);
        title.setRotation(-3);
        column.addView(title, new LinearLayout.LayoutParams(-1, 0, 0.9f));
        // the same crowd survives a rebuild of this screen; a fresh launch picks new ones
        long seed = state != null ? state.getLong("seed") : new Random().nextLong();
        crowd = new Crowd(this, seed);
        column.addView(crowd, new LinearLayout.LayoutParams(-1, 0, 2.1f));
        LinearLayout row = Ui.box(this, false);
        // keeps the buttons clear of the bottom corners
        row.setPadding(Ui.dp(this, 92), 0, Ui.dp(this, 92), Ui.dp(this, 16));
        Ui.Button paint = button(Icons.BRUSH, "Paint", open(PaintActivity.class));
        Ui.Button me = button(Icons.PHOTO_CAMERA, "Me!", open(PhotoActivity.class));
        Ui.Button talk = button(Icons.MIC, "Talk", open(TalkActivity.class));
        Ui.Button gallery = button(Icons.PHOTO_LIBRARY, "Gallery", open(GalleryActivity.class));
        Ui.Button house = button(Icons.COTTAGE, "Pip House", new Runnable() { public void run() { openHouse(); } });
        me.tint = 0xFF2FA84F; talk.tint = 0xFFFF4D6D; gallery.tint = 0xFF8A4FE0; house.tint = 0xFFFF8A2A;
        for (Ui.Button b : new Ui.Button[]{paint, me, talk, gallery, house}) row.addView(b, Ui.weight(false));
        column.addView(row, new LinearLayout.LayoutParams(-1, 0, 1.5f));
        root.addView(column);
        // settings sit top right, sharing the corner with the secret knock
        Ui.Button gear = button(Icons.SETTINGS, "", new Runnable() { public void run() { openSettingsSoon(); } });
        int s = Ui.dp(this, 56);
        root.addView(gear, new FrameLayout.LayoutParams(s, s, android.view.Gravity.TOP | android.view.Gravity.RIGHT));
        Ui.Button games = button(Icons.CASINO, "Games", open(GamesActivity.class));
        games.tint = 0xFFEF3B3B;
        root.addView(games, new FrameLayout.LayoutParams(Ui.dp(this, 92), Ui.dp(this, 76),
                android.view.Gravity.TOP | android.view.Gravity.LEFT));
        setContentView(root);
        content = root;
    }

    private final android.os.Handler handler = new android.os.Handler();
    private final Runnable settings = new Runnable() {
        public void run() {
            knocks = 0;
            go(new Intent(HomeActivity.this, SettingsActivity.class));
        }
    };

    /** Waits a moment: three quick taps mean the secret knock, not settings. */
    private void openSettingsSoon() {
        handler.removeCallbacks(settings);
        if (knocks < 3) handler.postDelayed(settings, 650);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(settings);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong("seed", crowd.seed);
    }

    @Override
    protected void onResume() {
        super.onResume();
        knocks = 0;
        Ui.popIn(content);
    }

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private Runnable open(final Class<?> c) {
        return new Runnable() {
            @Override public void run() { go(new Intent(HomeActivity.this, c)); }
        };
    }

    private void openHouse() {
        List<File> pips = Store.list(this);
        if (pips.isEmpty()) {
            Ui.play(Ui.NOPE);
            Toast.makeText(this, "Make a Pip and tap Keep first!", Toast.LENGTH_SHORT).show();
            return;
        }
        File f = pips.get(0);
        String chosen = Store.homes(this).getString("last", null);
        for (File p : pips) if (p.getName().equals(chosen)) f = p;
        go(new Intent(this, RoomActivity.class).putExtra("pip", f.getName()));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) knock(e.getX(), e.getY());
        return super.dispatchTouchEvent(e);
    }

    private void knock(float x, float y) {
        View d = getWindow().getDecorView();
        int corner = Ui.dp(this, 88);
        boolean topRight = x > d.getWidth() - corner && y < corner;
        boolean bottomLeft = x < corner && y > d.getHeight() - corner;
        long now = SystemClock.uptimeMillis();
        handler.removeCallbacks(settings);
        if (now - lastKnock > 4000) knocks = 0;
        lastKnock = now;
        if (knocks < 3 && topRight) knocks++;
        else if (knocks >= 3 && bottomLeft) knocks++;
        else knocks = topRight ? 1 : 0;
        if (knocks == 7) {
            knocks = 0;
            int n;
            do n = new Random().nextInt(10); while (n == lastSpecial);   // never the same twice running
            lastSpecial = n;
            Ui.play(Ui.SECRET);
            startActivity(new Intent(this, RoomActivity.class).putExtra("special", n));
            overridePendingTransition(R.anim.open_in, R.anim.open_out);
        }
    }

    /** The random Pips. They are drawn once in the background, then just bounced about. */
    static final class Crowd extends View {
        final long seed;
        private final int count = Tier.high ? 5 : 3;
        private final Bitmap[] open = new Bitmap[5], shut = new Bitmap[5];
        private final float[] poked = new float[5];
        private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final long born = SystemClock.uptimeMillis();

        Crowd(Context c, long seed) {
            super(c);
            this.seed = seed;
            new Thread() {
                @Override public void run() { make(); }
            }.start();
        }

        private void make() {
            Painter painter = new Painter();
            Random random = new Random(seed);
            final int h = Tier.high ? 300 : 180, w = Sprite.width(h);
            for (int i = 0; i < count; i++) {
                painter.random(random.nextInt(Traits.TOTAL));
                final Bitmap a = Bitmap.createBitmap(Sprite.render(painter.parts, painter.pixels, true, h,
                        Pose.IDLE, 0, 1), w, h, Bitmap.Config.ARGB_8888);
                final Bitmap b = Bitmap.createBitmap(Sprite.render(painter.parts, painter.pixels, true, h,
                        Pose.IDLE, 0, 0.05f), w, h, Bitmap.Config.ARGB_8888);
                final int k = i;
                post(new Runnable() { public void run() { open[k] = a; shut[k] = b; invalidate(); } });
            }
        }

        private float fellAt = -10;

        void tumble() {
            fellAt = time();
            invalidate();
        }

        private float time() { return (SystemClock.uptimeMillis() - born) / 1000f; }

        @Override
        protected void onDraw(Canvas c) {
            float t = time(), w = getWidth() / (float) count, h = getHeight();
            float size = Math.min(h * 0.92f, w * 1.3f);
            for (int i = 0; i < count; i++) {
                if (open[i] == null) continue;
                float since = t - poked[i];
                float hop = poked[i] > 0 && since < 0.8f ? (float) Math.abs(Math.sin(since * 8)) * h * 0.1f : 0;
                float breathe = (float) Math.sin(t * 2.4f + i * 1.7f) * 0.025f;
                float ph = size * (1 + breathe), pw = size * 0.8f * (1 - breathe * 0.6f);
                float cx = w * (i + 0.5f), bottom = h - hop;
                r.set(cx - pw / 2, bottom - ph, cx + pw / 2, bottom);
                float fall = Pose.fallen((t - fellAt - i * 0.09f) / Pose.length(Pose.TUMBLE));
                c.save();
                c.rotate((i % 2 == 0 ? -1 : 1) * 85 * fall, cx, bottom - pw * 0.3f * fall);
                c.drawBitmap((t + i * 1.3f) % 3.7f < 0.14f ? shut[i] : open[i], null, r, p);
                c.restore();
            }
            postInvalidateDelayed(Tier.high ? 33 : 100);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
                int i = Math.max(0, Math.min(count - 1, (int) (e.getX(e.getActionIndex()) * count / getWidth())));
                poked[i] = time();
                Ui.play(i % 2 == 0 ? Ui.GIGGLE : Ui.HELLO);
            }
            return true;
        }
    }

    /** Sky with drifting bubbles (still on smaller devices). */
    static final class Bubbles extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Bubbles(Context c) { super(c); }

        @Override
        protected void onDraw(Canvas c) {
            c.drawColor(0xFFBFE6FF);
            float t = SystemClock.uptimeMillis() / 1000f, w = getWidth(), h = getHeight();
            int[] colors = {0x66FFFFFF, 0x55FF8FC0, 0x55FFE066, 0x558CE58C, 0x55B59BFF};
            int n = Tier.high ? 26 : 8;
            for (int i = 0; i < n; i++) {
                float r = h * (0.02f + (i * 37 % 10) * 0.005f);
                float speed = Tier.high ? 0.02f + (i % 5) * 0.008f : 0;
                float y = 1.15f - ((i * 0.137f + t * speed) % 1.3f);
                float x = (i * 0.618f % 1) * w + (float) Math.sin(t + i) * r;
                p.setColor(colors[i % colors.length]);
                c.drawCircle(x, y * h, r, p);
            }
            if (Tier.high) postInvalidateDelayed(33);
        }
    }
}
