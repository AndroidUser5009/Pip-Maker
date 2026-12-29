package com.pipmaker.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

final class AndroidPen implements Pen {
    private final Context context;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF r = new RectF();
    private final Path path = new Path();
    Canvas canvas;

    AndroidPen(Context c) { context = c; }

    private void solid(int color) { p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(color); }

    public void rect(int color, float x, float y, float w, float h) { solid(color); canvas.drawRect(x, y, x + w, y + h, p); }

    public void round(int color, float x, float y, float w, float h, float rad) {
        solid(color);
        r.set(x, y, x + w, y + h);
        canvas.drawRoundRect(r, rad, rad, p);
    }

    public void fade(int top, int bottom, float x, float y, float w, float h, float rad) {
        solid(0xFF000000);
        p.setShader(new LinearGradient(0, y, 0, y + h, top, bottom, Shader.TileMode.CLAMP));
        r.set(x, y, x + w, y + h);
        canvas.drawRoundRect(r, rad, rad, p);
        p.setShader(null);
    }

    public void oval(int color, float cx, float cy, float rx, float ry) {
        solid(color);
        r.set(cx - rx, cy - ry, cx + rx, cy + ry);
        canvas.drawOval(r, p);
    }

    public void line(int color, float width, float x1, float y1, float x2, float y2) {
        solid(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(width);
        canvas.drawLine(x1, y1, x2, y2, p);
    }

    public void poly(int color, float... v) {
        solid(color);
        path.reset();
        path.moveTo(v[0], v[1]);
        for (int i = 2; i < v.length; i += 2) path.lineTo(v[i], v[i + 1]);
        path.close();
        canvas.drawPath(path, p);
    }

    public void text(int color, String s, float x, float y, float size, int font) {
        solid(color);
        p.setTypeface(Ui.font(context, font));
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(s, x, y, p);
        p.setTypeface(null);
    }

    public void image(Object img, float x, float y, float w, float h) {
        solid(0xFF000000);
        r.set(x, y, x + w, y + h);
        canvas.drawBitmap((Bitmap) img, null, r, p);
    }

    public void push(float dx, float dy, float scale) {
        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);
    }

    public void pop() { canvas.restore(); }
}
