package com.pipmaker.app;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.List;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Small OpenGL ES 2.0 renderer (works on Android 4.0). */
final class PipRenderer implements GLSurfaceView.Renderer {
    private static final String VS =
        "uniform mat4 uMvp; uniform mat4 uModel;" +
        "attribute vec3 aPos; attribute vec3 aNor; attribute vec2 aUv;" +
        "varying vec3 vNor; varying vec2 vUv;" +
        "void main(){ vNor = mat3(uModel[0].xyz,uModel[1].xyz,uModel[2].xyz)*aNor; vUv = aUv;" +
        " gl_Position = uMvp*vec4(aPos,1.0); }";
    private static final String FS =
        "precision mediump float;" +
        "uniform sampler2D uTex; uniform vec4 uColor; uniform float uUseTex;" +
        "varying vec3 vNor; varying vec2 vUv;" +
        "void main(){ vec3 n = normalize(vNor); vec3 l = normalize(vec3(-0.35,0.55,0.76));" +
        " vec3 base = uUseTex>0.5 ? texture2D(uTex,vUv).rgb : uColor.rgb;" +
        " float d = 0.62+0.42*max(dot(n,l),0.0);" +
        " float s = pow(max(dot(n,normalize(l+vec3(0.0,0.0,1.0))),0.0),40.0)*0.22;" +
        " gl_FragColor = vec4(base*d+vec3(s),1.0); }";

    private static final class Mesh {
        final FloatBuffer v; final ShortBuffer i; final int count;
        Mesh(PipModel.Part p) {
            v = ByteBuffer.allocateDirect(p.verts.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            v.put(p.verts).position(0);
            i = ByteBuffer.allocateDirect(p.index.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
            i.put(p.index).position(0);
            count = p.index.length;
        }
    }

    volatile Painter painter;
    volatile float yaw;
    volatile boolean showFace = true;
    boolean stage;              // gallery: draw a little pedestal and bounce
    volatile boolean autoSpin;
    private volatile int anim;
    private volatile long animAt;
    private final long born = System.currentTimeMillis();
    private final float[] body = new float[5], pivot = new float[2], base = new float[16];

    void act(int which) { anim = which; animAt = System.currentTimeMillis(); }
    void still() { anim = Pose.IDLE; }

    private volatile long talkUntil;
    private Mesh mouth;
    private final float[] slide = new float[2];
    void talk(long ms) { talkUntil = System.currentTimeMillis() + ms; }

    private Mesh[] skin, face;
    private Mesh stand;
    private int[] faceWhite;
    private float[] faceY;
    private Bitmap bmp;
    private int program, tex, w = 1, h = 1;
    private int aPos, aNor, aUv, uMvp, uModel, uColor, uUseTex;
    private final float[] proj = new float[16], view = new float[16], model = new float[16],
            tmp = new float[16], mvp = new float[16];

    PipRenderer(Painter p) { painter = p; }

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, shader(GLES20.GL_VERTEX_SHADER, VS));
        GLES20.glAttachShader(program, shader(GLES20.GL_FRAGMENT_SHADER, FS));
        GLES20.glLinkProgram(program);
        aPos = GLES20.glGetAttribLocation(program, "aPos");
        aNor = GLES20.glGetAttribLocation(program, "aNor");
        aUv = GLES20.glGetAttribLocation(program, "aUv");
        uMvp = GLES20.glGetUniformLocation(program, "uMvp");
        uModel = GLES20.glGetUniformLocation(program, "uModel");
        uColor = GLES20.glGetUniformLocation(program, "uColor");
        uUseTex = GLES20.glGetUniformLocation(program, "uUseTex");

        int[] ids = new int[1];
        GLES20.glGenTextures(1, ids, 0);
        tex = ids[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        bmp = Bitmap.createBitmap(PipModel.TEX, PipModel.TEX, Bitmap.Config.ARGB_8888);
        upload(true);

        List<PipModel.Part> parts = painter.parts, f = PipModel.faceParts();
        skin = new Mesh[parts.size()];
        for (int i = 0; i < skin.length; i++) skin[i] = new Mesh(parts.get(i));
        face = new Mesh[f.size()];
        faceWhite = new int[f.size()];
        faceY = new float[f.size()];
        for (int i = 0; i < face.length; i++) {
            face[i] = new Mesh(f.get(i)); faceWhite[i] = f.get(i).group; faceY[i] = f.get(i).cy;
        }
        mouth = new Mesh(new PipModel.Part(false, 0, new float[]{0, 0.20f, PipModel.surfaceZ(0, 0.20f)},
                new float[]{0.085f, 0.065f, 0.02f}, 0, new int[]{0, 0, 2, 2}, 20, 12));
        // the pedestal is a flattened ball
        stand = new Mesh(new PipModel.Part(false, 0, new float[]{0, -0.98f, 0}, new float[]{0.85f, 0.11f, 0.85f},
                0, new int[]{0, 0, 2, 2}, 40, 16));
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
    }

    private static int shader(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        return s;
    }

    private void upload(boolean first) {
        Painter p = painter;
        synchronized (p) {
            p.dirty = false;
            bmp.setPixels(p.pixels, 0, PipModel.TEX, 0, 0, PipModel.TEX, PipModel.TEX);
        }
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        if (first) GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
        else GLUtils.texSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, bmp);
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        w = width; h = height;
        GLES20.glViewport(0, 0, w, h);
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        if (painter.dirty) upload(false);
        if (autoSpin) yaw += 0.6f;
        draw(yaw, w / (float) h, stage, true);
    }

    private void draw(float turn, float aspect, boolean withStand, boolean moving) {
        GLES20.glClearColor(0.87f, 0.945f, 1f, 1f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(program);
        float d = PipModel.distance(aspect);
        Matrix.perspectiveM(proj, 0, PipModel.FOV, aspect, 0.5f, 40f);
        Matrix.setLookAtM(view, 0, 0, PipModel.EYE_Y, d, 0, PipModel.EYE_Y, 0, 0, 1, 0);
        if (withStand) {
            Matrix.setIdentityM(model, 0);
            mesh(stand, 0xFFFFC94D);
        }
        long now = System.currentTimeMillis();
        int a = moving ? anim : Pose.IDLE;
        float t = (now - animAt) / 1000f, clock = moving ? (now - born) / 1000f : 1;
        if (moving) Pose.body(a, t, clock, body);
        else { body[0] = 0; body[1] = 0; body[2] = 0; body[3] = 1; body[4] = 1; }
        // whole-body movement, anchored at the feet
        Matrix.setIdentityM(base, 0);
        // a fallen Pip stays in the middle and rests on the floor instead of sinking into it
        float lying = a == Pose.TUMBLE && t < Pose.length(a) ? (float) Math.sin(Math.toRadians(body[2])) : 0;
        Matrix.translateM(base, 0, 0.8f * lying, body[0] - 0.85f + 0.5f * lying, 0);
        Matrix.rotateM(base, 0, body[2], 0, 0, 1);
        Matrix.rotateM(base, 0, turn + body[1], 0, 1, 0);
        Matrix.scaleM(base, 0, body[3], body[4], body[3]);
        Matrix.translateM(base, 0, 0, 0.85f, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        for (int i = 0; i < skin.length; i++) {
            float deg = 0;
            slide[0] = 0;
            slide[1] = 0;
            if (moving) {
                deg = Pose.part(i, a, t, clock, pivot);
                Pose.shift(i, a, t, slide);   // hands coming together for a clap
            }
            System.arraycopy(base, 0, model, 0, 16);
            Matrix.translateM(model, 0, slide[0], 0, slide[1]);
            if (deg != 0) {
                Matrix.translateM(model, 0, pivot[0], pivot[1], 0);
                Matrix.rotateM(model, 0, deg, 0, 0, 1);
                Matrix.translateM(model, 0, -pivot[0], -pivot[1], 0);
            }
            mesh(skin[i], 0);
        }
        if (!showFace) return;
        float open = moving ? Pose.eyes(clock) : 1;
        for (int i = 0; i < face.length; i++) {
            System.arraycopy(base, 0, model, 0, 16);
            if (faceY[i] > 0.3f && open < 1) {
                Matrix.translateM(model, 0, 0, faceY[i], 0);
                Matrix.scaleM(model, 0, 1, open, 1);
                Matrix.translateM(model, 0, 0, -faceY[i], 0);
            }
            mesh(face[i], faceWhite[i] == 1 ? 0xFFFFFFFF : 0xFF222233);
        }
        if (moving && now < talkUntil) {   // mouth opening and closing while the Pip talks
            float openness = 0.25f + 0.75f * (float) Math.abs(Math.sin(now / 90.0));
            System.arraycopy(base, 0, model, 0, 16);
            Matrix.translateM(model, 0, 0, 0.20f, 0);
            Matrix.scaleM(model, 0, 1, openness, 1);
            Matrix.translateM(model, 0, 0, -0.20f, 0);
            mesh(mouth, 0xFF7A1F3D);
        }
    }

    /** color 0 means "use the painted skin". */
    private void mesh(Mesh m, int color) {
        Matrix.multiplyMM(tmp, 0, view, 0, model, 0);
        Matrix.multiplyMM(mvp, 0, proj, 0, tmp, 0);
        GLES20.glUniformMatrix4fv(uMvp, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uModel, 1, false, model, 0);
        GLES20.glUniform1f(uUseTex, color == 0 ? 1 : 0);
        GLES20.glUniform4f(uColor, ((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f, (color & 255) / 255f, 1);
        m.v.position(0);
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 32, m.v);
        m.v.position(3);
        GLES20.glVertexAttribPointer(aNor, 3, GLES20.GL_FLOAT, false, 32, m.v);
        m.v.position(6);
        GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, 32, m.v);
        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aNor);
        GLES20.glEnableVertexAttribArray(aUv);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, m.count, GLES20.GL_UNSIGNED_SHORT, m.i);
    }
}
