package com.pipmaker.app;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.media.ExifInterface;
import android.media.FaceDetector;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Take or choose a picture, line the face up in the oval, and become a Pip. */
public class PhotoActivity extends BaseActivity implements BaseActivity.Tumbler {
    @Override public void tumble() { frame.tumble(); }
    private static final int SHOOT = 1, PICK = 2, FACE = 256;
    private Frame frame;
    private Ui.Button ok;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = Ui.box(this, false);
        root.setBackgroundColor(0xFFBFE6FF);
        LinearLayout left = Ui.box(this, true), right = Ui.box(this, true);
        left.addView(button(Icons.HOME, "Home", new Runnable() { public void run() { finish(); } }), Ui.weight(true));
        left.addView(button(Icons.PHOTO_CAMERA, "Camera", new Runnable() { public void run() { shoot(); } }), Ui.weight(true));
        left.addView(button(Icons.LOCK, "Grown-ups", new Runnable() {
            public void run() { Gate.open(PhotoActivity.this, new Runnable() { public void run() { album(); } }); }
        }), Ui.weight(true));
        frame = new Frame(this);
        ok = button(Icons.CHECK, "That's me!", new Runnable() { public void run() { finishFace(); } });
        ok.tint = 0xFF2FA84F;
        right.addView(button(Icons.ROTATE_RIGHT, "Turn", new Runnable() { public void run() { frame.turn(); } }), Ui.weight(true));
        right.addView(ok, Ui.weight(true));
        root.addView(left, new LinearLayout.LayoutParams(Ui.dp(this, 96), -1));
        root.addView(frame, Ui.weight(false));
        root.addView(right, new LinearLayout.LayoutParams(Ui.dp(this, 96), -1));
        setContentView(root);
        ok.setVisibility(View.INVISIBLE);
        if (state != null) load();   // the system may have closed us while the camera was open
    }

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private void shoot() {
        PhotoProvider.file(this).delete();
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        i.putExtra(MediaStore.EXTRA_OUTPUT, PhotoProvider.URI);
        i.putExtra("android.intent.extras.CAMERA_FACING", 1);
        int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
        i.addFlags(flags);
        for (ResolveInfo r : getPackageManager().queryIntentActivities(i, 0)) {
            grantUriPermission(r.activityInfo.packageName, PhotoProvider.URI, flags);
        }
        try {
            startActivityForResult(i, SHOOT);
        } catch (ActivityNotFoundException e) {
            say("This device has no camera app.");
        } catch (SecurityException e) {
            say("The camera couldn't open.");
        }
    }

    private void album() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        i.putExtra(Intent.EXTRA_LOCAL_ONLY, true);
        try {
            startActivityForResult(i, PICK);
        } catch (ActivityNotFoundException e) {
            say("No photo album found.");
        }
    }

    private void say(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        revokeUriPermission(PhotoProvider.URI,
                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        if (result != RESULT_OK) return;
        if (request == PICK && data != null && data.getData() != null) {
            try {
                InputStream in = getContentResolver().openInputStream(data.getData());
                OutputStream out = new FileOutputStream(PhotoProvider.file(this));
                try {
                    byte[] buf = new byte[16384];
                    for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                } finally {
                    in.close();
                    out.close();
                }
            } catch (Exception e) {
                say("Couldn't open that picture.");
                return;
            }
        }
        load();
    }

    private void load() {
        File f = PhotoProvider.file(this);
        if (!f.exists()) return;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getPath(), o);
        if (o.outWidth <= 0) return;
        o.inSampleSize = 1;
        while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > (Tier.high ? 1024 : 640)) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        Bitmap b = BitmapFactory.decodeFile(f.getPath(), o);
        if (b == null) return;
        try {
            int e = new ExifInterface(f.getPath()).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
            int degrees = e == 6 ? 90 : e == 3 ? 180 : e == 8 ? 270 : 0;
            if (degrees != 0) b = rotate(b, degrees);
        } catch (IOException ignored) {
            // no orientation info: the Turn button covers it
        }
        frame.setPhoto(b);
        ok.setVisibility(View.VISIBLE);
    }

    static Bitmap rotate(Bitmap b, int degrees) {
        Matrix m = new Matrix();
        m.postRotate(degrees);
        return Bitmap.createBitmap(b, 0, 0, b.getWidth(), b.getHeight(), m, true);
    }

    private void finishFace() {
        if (frame.photo == null || frame.getWidth() == 0) return;
        int[] face = new int[FACE * FACE];
        Bitmap crop = frame.crop(FACE);
        crop.getPixels(face, 0, FACE, 0, 0, FACE, FACE);
        RectF o = frame.oval();
        float cx = o.centerX(), w = o.width(), h = o.height();
        int skin = frame.average(cx, o.centerY() + h * 0.08f, w * 0.18f, 0xFFD9A47C);
        int hair = frame.average(cx, o.top - h * 0.02f, w * 0.14f, 0xFF4A3020);
        int shirt = frame.average(cx, o.bottom + h * 0.30f, w * 0.20f, 0xFF3D8BEF);
        PhotoProvider.file(this).delete();   // the full picture isn't kept
        Intent i = new Intent(this, PaintActivity.class);
        i.putExtra(PaintActivity.PHOTO, true);
        i.putExtra("face", face);   // 256 KB, within the Binder limit
        i.putExtra("size", FACE);
        i.putExtra("skin", skin);
        i.putExtra("hair", hair);
        i.putExtra("shirt", shirt);
        go(i);
        finish();
    }

    /** Photo with an oval guide. One finger moves, two fingers zoom. */
    static final class Frame extends View {
        Bitmap photo;
        private final Matrix m = new Matrix();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private float lastX, lastY, lastSpread;
        private boolean needsFit;

        private final Buddy buddy;   // the child's Pip keeps them company
        private long fellAt = -10000;

        Frame(Context c) {
            super(c);
            buddy = new Buddy(c, this);
        }

        void tumble() {
            fellAt = android.os.SystemClock.uptimeMillis();
            invalidate();
        }

        void setPhoto(Bitmap b) { photo = b; needsFit = true; invalidate(); }

        void turn() { if (photo != null) setPhoto(rotate(photo, 90)); }

        RectF oval() {
            float h = getHeight() * 0.56f, w = h * Painter.FACE_RX / Painter.FACE_RY;
            if (w > getWidth() * 0.8f) { w = getWidth() * 0.8f; h = w * Painter.FACE_RY / Painter.FACE_RX; }
            float cx = getWidth() / 2f, cy = getHeight() * 0.45f;
            return new RectF(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2);
        }

        private void fit() {
            needsFit = false;
            RectF o = oval();
            float s = Math.max(getWidth() / (float) photo.getWidth(), getHeight() / (float) photo.getHeight());
            m.reset();
            m.postScale(s, s);
            m.postTranslate((getWidth() - photo.getWidth() * s) / 2, (getHeight() - photo.getHeight() * s) / 2);
            // try to find the face for the child (works offline, built into Android)
            int w = photo.getWidth() & ~1;
            if (w < 2) return;
            Bitmap small = Bitmap.createBitmap(w, photo.getHeight(), Bitmap.Config.RGB_565);
            new Canvas(small).drawBitmap(photo, 0, 0, null);
            FaceDetector.Face[] found = new FaceDetector.Face[1];
            if (new FaceDetector(w, photo.getHeight(), 1).findFaces(small, found) > 0 && found[0] != null) {
                PointF mid = new PointF();
                found[0].getMidPoint(mid);
                float eyes = found[0].eyesDistance();
                s = o.width() * 0.45f / eyes;
                m.reset();
                m.postScale(s, s);
                m.postTranslate(o.centerX() - mid.x * s, o.centerY() - o.height() * 0.07f - mid.y * s);
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            if (photo != null) {
                if (needsFit) fit();
                c.drawBitmap(photo, m, paint);
            }
            RectF o = oval();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Ui.dp(getContext(), 6));
            paint.setColor(0xFFFFE066);
            c.drawOval(o, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(Ui.dp(getContext(), 20));
            paint.setColor(0xFF2D3A8C);
            paint.setTypeface(Ui.font(getContext(), Pen.ROUND));
            c.drawText(photo == null ? "Tap the camera!" : "Put your face in the circle",
                    getWidth() / 2f, getHeight() - Ui.dp(getContext(), 12), paint);
            float since = (android.os.SystemClock.uptimeMillis() - fellAt) / 1000f;
            float fall = Pose.fallen(since / Pose.length(Pose.TUMBLE));
            float size = getHeight() * 0.28f, x = getWidth() - size * 0.6f, floor = getHeight() * 0.96f;
            c.save();
            c.rotate(-85 * fall, x, floor - size * 0.25f * fall);
            buddy.draw(c, x, floor, size, 0);
            c.restore();
            if (since < 3) postInvalidateDelayed(30);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (photo == null) return true;
            float x = e.getX(), y = e.getY(), spread = 0;
            if (e.getPointerCount() > 1) {
                spread = (float) Math.hypot(e.getX(1) - x, e.getY(1) - y);
                x = (x + e.getX(1)) / 2;
                y = (y + e.getY(1)) / 2;
            }
            if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                m.postTranslate(x - lastX, y - lastY);
                if (spread > 10 && lastSpread > 10) m.postScale(spread / lastSpread, spread / lastSpread, x, y);
                invalidate();
            }
            // when a finger is added or lifted, restart from the new positions
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_POINTER_UP) {
                int other = e.getActionIndex() == 0 ? 1 : 0;
                x = e.getX(other); y = e.getY(other); spread = 0;
            }
            lastX = x; lastY = y; lastSpread = spread;
            return true;
        }

        private Bitmap render(RectF area, int w, int h) {
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            Matrix t = new Matrix(m);
            t.postTranslate(-area.left, -area.top);
            t.postScale(w / area.width(), h / area.height());
            c.drawBitmap(photo, t, new Paint(Paint.FILTER_BITMAP_FLAG));
            return out;
        }

        Bitmap crop(int size) { return render(oval(), size, size); }

        /** Average photo colour in a small square of the screen. */
        int average(float x, float y, float half, int fallback) {
            int[] px = new int[64];
            render(new RectF(x - half, y - half, x + half, y + half), 8, 8).getPixels(px, 0, 8, 0, 0, 8, 8);
            long r = 0, g = 0, b = 0;
            int n = 0;
            for (int c : px) {
                if ((c >>> 24) < 250) continue;   // outside the photo
                r += (c >> 16) & 255; g += (c >> 8) & 255; b += c & 255;
                n++;
            }
            if (n < 16) return fallback;
            return 0xFF000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
        }
    }
}
