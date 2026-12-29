package com.pipmaker.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** Small gallery picture of a Pip. */
final class Thumbs {
    static Bitmap make(Painter painter, boolean face) {
        int h = 192;
        Bitmap out = Bitmap.createBitmap(h, h, Bitmap.Config.ARGB_8888);
        Bitmap pip = Bitmap.createBitmap(Sprite.render(painter.parts, painter.pixels, face, h, Pose.IDLE, 0, 1),
                Sprite.width(h), h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(0xFFDDF1FF);
        c.drawBitmap(pip, (h - pip.getWidth()) / 2, 0, null);
        return out;
    }
}
