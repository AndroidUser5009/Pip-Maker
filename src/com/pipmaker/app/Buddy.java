package com.pipmaker.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import java.io.File;
import java.util.List;
import java.util.Random;

/** The child's own Pip (or a surprise one) as a little picture for the games. */
final class Buddy {
    private static final Paint P = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private volatile Bitmap picture;

    Buddy(Context c, final View repaint) {
        final Painter painter = new Painter();
        List<File> pips = Store.list(c);
        File chosen = pips.isEmpty() ? null : pips.get(0);
        String last = Store.homes(c).getString("last", null);
        for (File f : pips) if (f.getName().equals(last)) chosen = f;
        final boolean face;
        if (chosen != null && Store.read(chosen, painter.pixels)) {
            face = !Store.isPhoto(chosen);
        } else {
            painter.random(new Random().nextInt(Traits.TOTAL));
            face = true;
        }
        new Thread() {
            @Override public void run() {
                int h = Tier.high ? 300 : 180;
                picture = Bitmap.createBitmap(Sprite.render(painter.parts, painter.pixels, face, h, Pose.IDLE, 0, 1),
                        Sprite.width(h), h, Bitmap.Config.ARGB_8888);
                repaint.postInvalidate();
            }
        }.start();
    }

    /** Draws with its feet at (x, bottom); hop is 0 to 1. */
    void draw(Canvas c, float x, float bottom, float height, float hop) {
        Bitmap b = picture;
        if (b == null) return;
        float up = (float) Math.abs(Math.sin(hop * Math.PI * 2)) * height * 0.12f;
        r.set(x - height * 0.4f, bottom - height - up, x + height * 0.4f, bottom - up);
        c.drawBitmap(b, null, r, P);
    }
}
