package com.pipmaker.app;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLDisplay;

/** Touch the Pip to paint it; drag beside it to turn it round. */
final class PipView extends GLSurfaceView {
    interface Tools {
        boolean isBucket();
        float radius();
        int[] colors();
        void touched();
    }

    final PipRenderer renderer;
    private final Painter painter;
    private Tools tools;
    /** One finger's stroke. */
    private static final class Touch {
        float x, y, downX, downY;
        boolean painting;
    }

    private final android.util.SparseArray<Touch> touches = new android.util.SparseArray<Touch>();

    boolean anyPainting() {
        for (int i = 0; i < touches.size(); i++) if (touches.valueAt(i).painting) return true;
        return false;
    }

    PipView(Context c, Painter p) {
        super(c);
        painter = p;
        setEGLContextClientVersion(2);
        if (Tier.high) {   // smooth edges and rich colour; the surface must match the config on old devices
            getHolder().setFormat(android.graphics.PixelFormat.RGBA_8888);
            setEGLConfigChooser(new Smooth());
        }
        renderer = new PipRenderer(p);
        setRenderer(renderer);
    }

    void setTools(Tools t) { tools = t; }

    /** 24-bit colour with 4x anti-aliasing where the device offers it. */
    private static final class Smooth implements EGLConfigChooser {
        public EGLConfig chooseConfig(EGL10 egl, EGLDisplay d) {
            int[][] wish = {{8, 4}, {8, 0}};
            for (int[] w : wish) {
                int[] spec = {EGL10.EGL_RED_SIZE, w[0], EGL10.EGL_GREEN_SIZE, w[0], EGL10.EGL_BLUE_SIZE, w[0],
                        EGL10.EGL_DEPTH_SIZE, 16, EGL10.EGL_RENDERABLE_TYPE, 4,
                        EGL10.EGL_SAMPLE_BUFFERS, w[1] > 0 ? 1 : 0, EGL10.EGL_SAMPLES, w[1], EGL10.EGL_NONE};
                EGLConfig[] out = new EGLConfig[1];
                int[] n = new int[1];
                if (egl.eglChooseConfig(d, spec, out, 1, n) && n[0] > 0) return out[0];
            }
            throw new IllegalStateException("No OpenGL configuration");
        }
    }

    private PipModel.Hit hit(float x, float y) {
        return PipModel.pick(painter.parts, x, y, getWidth(), getHeight(), renderer.yaw);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked(), index = e.getActionIndex();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                touches.clear();
                down(e.getPointerId(index), e.getX(index), e.getY(index));
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                down(e.getPointerId(index), e.getX(index), e.getY(index));
                break;
            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < e.getPointerCount(); i++) move(e.getPointerId(i), e.getX(i), e.getY(i));
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                Touch t = touches.get(e.getPointerId(index));
                touches.remove(e.getPointerId(index));
                if (t != null && tools == null && Math.hypot(e.getX(index) - t.downX, e.getY(index) - t.downY) < 20) {
                    int move = 1 + (int) (Math.random() * 5);
                    renderer.act(move);
                    Ui.voice(move);
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                touches.clear();
                break;
            default:
                break;
        }
        return true;
    }

    private void down(int id, float x, float y) {
        Touch t = new Touch();
        t.downX = t.x = x;
        t.downY = t.y = y;
        if (tools != null) {
            renderer.still();   // hold still to be painted
            PipModel.Hit h = hit(x, y);
            if (h != null) {
                if (!anyPainting()) painter.checkpoint();   // one Oops undoes all the fingers together
                t.painting = true;
                if (tools.isBucket()) painter.fill(h.part, tools.colors());
                else painter.dab(h, tools.radius(), tools.colors());
                tools.touched();
            }
        }
        touches.put(id, t);
    }

    private void move(int id, float x, float y) {
        Touch t = touches.get(id);
        if (t == null) return;
        if (t.painting) {
            if (!tools.isBucket()) {
                float step = Math.max(6, getHeight() / 70f);
                int n = Math.min(12, (int) (Math.hypot(x - t.x, y - t.y) / step));
                if (n == 0) return;   // wait until the finger has moved far enough
                for (int i = 1; i <= n; i++) {
                    PipModel.Hit h = hit(t.x + (x - t.x) * i / n, t.y + (y - t.y) * i / n);
                    if (h != null) painter.dab(h, tools.radius(), tools.colors());
                }
                tools.touched();
            }
        } else if (!anyPainting() && touches.indexOfKey(id) == 0) {   // one finger turns the Pip
            renderer.yaw += (x - t.x) * 360f / getWidth();
        }
        t.x = x;
        t.y = y;
    }
}
