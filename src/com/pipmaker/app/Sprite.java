package com.pipmaker.app;

import java.util.List;

/** Tiny software renderer: a see-through picture of a Pip to put in a room. */
public final class Sprite {
    private static final List<PipModel.Part> FACE = PipModel.faceParts();

    public static int width(int h) { return h * 4 / 5; }

    public static int[] render(List<PipModel.Part> parts, int[] skin, boolean showFace, int h,
                               int anim, float t, float clock) {
        int w = width(h);
        int[] out = new int[w * h];
        float[] depth = new float[w * h];
        for (int i = 0; i < depth.length; i++) depth[i] = -1e9f;
        float scale = h / 2.3f;
        float[] piv = new float[2], move = new float[2];
        for (int i = 0; i < parts.size(); i++) {
            float a = Pose.part(i, anim, t, clock, piv);
            Pose.shift(i, anim, t, move);
            draw(out, depth, w, h, scale, parts.get(i), skin, 0, a, piv[0], piv[1], 1, move[0], move[1]);
        }
        if (showFace) {
            float open = Pose.eyes(clock);
            for (PipModel.Part p : FACE) {
                boolean eye = p.cy > 0.3f;
                draw(out, depth, w, h, scale, p, null, p.group == 1 ? 0xFFFFFFFF : 0xFF222233, 0, 0, p.cy, eye ? open : 1, 0, 0);
            }
        }
        return out;
    }

    private static void draw(int[] out, float[] depth, int w, int h, float scale, PipModel.Part part,
                             int[] skin, int flat, float deg, float px, float py, float squash,
                             float dx, float dz) {
        float c = (float) Math.cos(Math.toRadians(deg)), s = (float) Math.sin(Math.toRadians(deg));
        float[] v = part.verts;
        int n = v.length / 8;
        float[] x = new float[n], y = new float[n], z = new float[n], light = new float[n];
        for (int i = 0; i < n; i++) {
            float vx = v[i * 8] - px, vy = (v[i * 8 + 1] - py) * squash;
            float rx = px + vx * c - vy * s, ry = py + vx * s + vy * c;
            x[i] = w / 2f + (rx + dx) * scale;
            y[i] = h / 2f - (ry - 0.18f) * scale;
            z[i] = v[i * 8 + 2] + dz;
            float nx = v[i * 8 + 3] * c - v[i * 8 + 4] * s, ny = v[i * 8 + 3] * s + v[i * 8 + 4] * c;
            light[i] = 0.62f + 0.42f * Math.max(0, -0.35f * nx + 0.55f * ny + 0.76f * v[i * 8 + 5]);
        }
        for (int k = 0; k < part.index.length; k += 3) {
            int a = part.index[k], b = part.index[k + 1], d = part.index[k + 2];
            float area = (x[b] - x[a]) * (y[d] - y[a]) - (x[d] - x[a]) * (y[b] - y[a]);
            if (area > -1e-6f && area < 1e-6f) continue;
            int x0 = Math.max(0, (int) Math.min(x[a], Math.min(x[b], x[d])));
            int x1 = Math.min(w - 1, (int) Math.ceil(Math.max(x[a], Math.max(x[b], x[d]))));
            int y0 = Math.max(0, (int) Math.min(y[a], Math.min(y[b], y[d])));
            int y1 = Math.min(h - 1, (int) Math.ceil(Math.max(y[a], Math.max(y[b], y[d]))));
            for (int j = y0; j <= y1; j++) {
                for (int i = x0; i <= x1; i++) {
                    float qx = i + 0.5f, qy = j + 0.5f;
                    float wa = ((x[b] - qx) * (y[d] - qy) - (x[d] - qx) * (y[b] - qy)) / area;
                    float wb = ((x[d] - qx) * (y[a] - qy) - (x[a] - qx) * (y[d] - qy)) / area;
                    float wd = 1 - wa - wb;
                    if (wa < -0.001f || wb < -0.001f || wd < -0.001f) continue;
                    float zz = wa * z[a] + wb * z[b] + wd * z[d];
                    int o = j * w + i;
                    if (zz <= depth[o]) continue;
                    depth[o] = zz;
                    int col = flat;
                    if (skin != null) {
                        int tu = (int) ((wa * v[a * 8 + 6] + wb * v[b * 8 + 6] + wd * v[d * 8 + 6]) * PipModel.TEX);
                        int tv = (int) ((wa * v[a * 8 + 7] + wb * v[b * 8 + 7] + wd * v[d * 8 + 7]) * PipModel.TEX);
                        col = skin[Math.min(511, tv) * PipModel.TEX + Math.min(511, tu)];
                    }
                    float l = wa * light[a] + wb * light[b] + wd * light[d];
                    int r = Math.min(255, (int) (((col >> 16) & 255) * l)), g = Math.min(255, (int) (((col >> 8) & 255) * l)),
                        bl = Math.min(255, (int) ((col & 255) * l));
                    out[o] = 0xFF000000 | (r << 16) | (g << 8) | bl;
                }
            }
        }
    }
}
