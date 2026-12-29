package com.pipmaker.app;

import java.util.ArrayList;
import java.util.List;

/** The original "Pip" character, built from maths. Pure Java so it can be tested off-device. */
public final class PipModel {
    public static final int TEX = 512;
    public static final float Y_MIN = -0.88f, Y_MAX = 1.26f;
    public static final int BODY = 0, ARM = 1, FOOT = 2, TAIL = 3, SPROUT = 4;
    public static final float FOV = 30f, EYE_Y = 0.18f;

    public static final class Part {
        final boolean body;
        final float cx, cy, cz, rx, ry, rz, tilt;
        public final int group, tx, ty, tw, th, nu, nv;
        public float[] verts;    // x,y,z,nx,ny,nz,u,v
        public short[] index;

        Part(boolean body, int group, float[] c, float[] r, float tilt, int[] rect, int nu, int nv) {
            this.body = body; this.group = group;
            cx = c[0]; cy = c[1]; cz = c[2]; rx = r[0]; ry = r[1]; rz = r[2];
            this.tilt = (float) Math.toRadians(tilt);
            tx = rect[0]; ty = rect[1]; tw = rect[2]; th = rect[3];
            this.nu = nu; this.nv = nv;
            build();
        }

        /** u goes round the part (0.5 = front), v goes from the top (0) to the bottom (1). */
        void point(float u, float v, float[] o) {
            double a = (u - 0.5) * 2 * Math.PI, p = (1 - v) * Math.PI;
            float x, y, z;
            if (body) {
                double r = Math.sin(p) * (1 + 0.20 * Math.cos(p));
                x = (float) (rx * r * Math.sin(a));
                z = (float) (rz * r * Math.cos(a));
                y = (float) (-ry * Math.cos(p));
            } else {
                x = (float) (rx * Math.sin(p) * Math.sin(a));
                z = (float) (rz * Math.sin(p) * Math.cos(a));
                y = (float) (-ry * Math.cos(p));
            }
            float c = (float) Math.cos(tilt), s = (float) Math.sin(tilt);
            o[0] = cx + x * c - y * s;
            o[1] = cy + x * s + y * c;
            o[2] = cz + z;
        }

        void normal(float u, float v, float[] o) {
            float e = 0.002f;
            float vv = Math.max(e, Math.min(1 - e, v));
            float[] a = new float[3], b = new float[3], c = new float[3], d = new float[3];
            point(u + e, vv, a); point(u - e, vv, b); point(u, vv - e, c); point(u, vv + e, d);
            float ux = a[0] - b[0], uy = a[1] - b[1], uz = a[2] - b[2];
            float wx = c[0] - d[0], wy = c[1] - d[1], wz = c[2] - d[2];
            float nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx;
            float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            o[0] = nx / l; o[1] = ny / l; o[2] = nz / l;
        }

        private void build() {
            verts = new float[(nu + 1) * (nv + 1) * 8];
            float[] p = new float[3], n = new float[3];
            int k = 0;
            for (int j = 0; j <= nv; j++) {
                for (int i = 0; i <= nu; i++) {
                    float u = i / (float) nu, v = j / (float) nv;
                    point(u, v, p); normal(u, v, n);
                    verts[k++] = p[0]; verts[k++] = p[1]; verts[k++] = p[2];
                    verts[k++] = n[0]; verts[k++] = n[1]; verts[k++] = n[2];
                    verts[k++] = (tx + 0.5f + u * (tw - 1)) / TEX;
                    verts[k++] = (ty + 0.5f + v * (th - 1)) / TEX;
                }
            }
            index = new short[nu * nv * 6];
            k = 0;
            for (int j = 0; j < nv; j++) {
                for (int i = 0; i < nu; i++) {
                    int a = j * (nu + 1) + i, b = a + nu + 1;
                    index[k++] = (short) a; index[k++] = (short) b; index[k++] = (short) (a + 1);
                    index[k++] = (short) (a + 1); index[k++] = (short) b; index[k++] = (short) (b + 1);
                }
            }
        }
    }

    private static float[] f(float a, float b, float c) { return new float[]{a, b, c}; }
    private static int[] r(int x, int y, int w, int h) { return new int[]{x, y, w, h}; }

    public static List<Part> parts() {
        List<Part> l = new ArrayList<Part>();
        l.add(new Part(true, BODY, f(0, 0.09f, 0), f(0.64f, 0.84f, 0.55f), 0, r(0, 0, 512, 320), 64, 40));
        l.add(new Part(false, ARM, f(-0.66f, -0.10f, 0.02f), f(0.13f, 0.30f, 0.12f), -38, r(0, 320, 128, 128), 24, 16));
        l.add(new Part(false, ARM, f(0.66f, -0.10f, 0.02f), f(0.13f, 0.30f, 0.12f), 38, r(128, 320, 128, 128), 24, 16));
        l.add(new Part(false, FOOT, f(-0.29f, -0.74f, 0.10f), f(0.24f, 0.13f, 0.33f), 0, r(256, 320, 128, 128), 24, 16));
        l.add(new Part(false, FOOT, f(0.29f, -0.74f, 0.10f), f(0.24f, 0.13f, 0.33f), 0, r(384, 320, 128, 128), 24, 16));
        l.add(new Part(false, TAIL, f(0, -0.42f, -0.55f), f(0.15f, 0.15f, 0.15f), 0, r(0, 448, 128, 64), 20, 14));
        l.add(new Part(false, SPROUT, f(0, 1.01f, 0), f(0.035f, 0.13f, 0.035f), 0, r(128, 448, 128, 64), 10, 8));
        l.add(new Part(false, SPROUT, f(-0.17f, 1.15f, 0), f(0.19f, 0.065f, 0.11f), -24, r(256, 448, 128, 64), 20, 12));
        l.add(new Part(false, SPROUT, f(0.17f, 1.15f, 0), f(0.19f, 0.065f, 0.11f), 24, r(384, 448, 128, 64), 20, 12));
        return l;
    }

    /** Eyes, glints and mouth. Drawn on top, never painted. Result: {parts, isWhite flags}. */
    public static List<Part> faceParts() {
        List<Part> l = new ArrayList<Part>();
        int[] none = r(0, 0, 2, 2);
        for (int s = -1; s <= 1; s += 2) {
            l.add(new Part(false, 0, f(s * 0.18f, 0.40f, 0.485f), f(0.062f, 0.085f, 0.04f), 0, none, 16, 12));
            l.add(new Part(false, 1, f(s * 0.18f + 0.02f, 0.43f, 0.522f), f(0.022f, 0.026f, 0.012f), 0, none, 10, 8));
        }
        for (int i = -4; i <= 4; i++) {
            float x = i * 0.026f, y = 0.215f + i * i * 0.0038f;
            l.add(new Part(false, 0, f(x, y, surfaceZ(x, y) - 0.002f), f(0.019f, 0.019f, 0.014f), 0, none, 8, 6));
        }
        return l;
    }

    /** z of the front of the body at (x,y). */
    static float surfaceZ(float x, float y) {
        double p = Math.acos(Math.max(-1, Math.min(1, -(y - 0.09) / 0.84)));
        double r = Math.sin(p) * (1 + 0.20 * Math.cos(p));
        double s = x / (0.64 * r);
        return (float) (0.55 * r * Math.sqrt(Math.max(0, 1 - s * s)));
    }

    /** Camera distance that fits the whole character into a view of this shape. */
    public static float distance(float aspect) {
        double t = Math.tan(Math.toRadians(FOV / 2));
        return (float) Math.max(1.22 / t, 1.02 / (t * aspect)) + 0.4f;
    }

    public static final class Hit {
        public float x, y, z, nx, ny, nz, u, v;
        public int part;
    }

    /** What is under screen point (sx,sy) when the model is turned by yaw degrees? */
    public static Hit pick(List<Part> parts, float sx, float sy, int w, int h, float yaw) {
        float aspect = w / (float) h, t = (float) Math.tan(Math.toRadians(FOV / 2));
        float dx = (2 * sx / w - 1) * t * aspect, dy = (1 - 2 * sy / h) * t, dz = -1;
        float ox = 0, oy = EYE_Y, oz = distance(aspect);
        float c = (float) Math.cos(Math.toRadians(-yaw)), s = (float) Math.sin(Math.toRadians(-yaw));
        float rox = ox * c + oz * s, roz = -ox * s + oz * c;
        float rdx = dx * c + dz * s, rdz = -dx * s + dz * c;
        float best = Float.MAX_VALUE;
        Hit hit = null;
        for (int pi = 0; pi < parts.size(); pi++) {
            Part p = parts.get(pi);
            float[] v = p.verts;
            for (int i = 0; i < p.index.length; i += 3) {
                int a = p.index[i] * 8, b = p.index[i + 1] * 8, d = p.index[i + 2] * 8;
                float e1x = v[b] - v[a], e1y = v[b + 1] - v[a + 1], e1z = v[b + 2] - v[a + 2];
                float e2x = v[d] - v[a], e2y = v[d + 1] - v[a + 1], e2z = v[d + 2] - v[a + 2];
                float px = dy * e2z - rdz * e2y, py = rdz * e2x - rdx * e2z, pz = rdx * e2y - dy * e2x;
                float det = e1x * px + e1y * py + e1z * pz;
                if (det > -1e-9f && det < 1e-9f) continue;
                float tx = rox - v[a], ty = oy - v[a + 1], tz = roz - v[a + 2];
                float bu = (tx * px + ty * py + tz * pz) / det;
                if (bu < 0 || bu > 1) continue;
                float qx = ty * e1z - tz * e1y, qy = tz * e1x - tx * e1z, qz = tx * e1y - ty * e1x;
                float bv = (rdx * qx + dy * qy + rdz * qz) / det;
                if (bv < 0 || bu + bv > 1) continue;
                float dist = (e2x * qx + e2y * qy + e2z * qz) / det;
                if (dist > 0 && dist < best) {
                    best = dist;
                    if (hit == null) hit = new Hit();
                    hit.part = pi;
                    hit.x = rox + rdx * dist; hit.y = oy + dy * dist; hit.z = roz + rdz * dist;
                    float bw = 1 - bu - bv;
                    hit.u = bw * v[a + 6] + bu * v[b + 6] + bv * v[d + 6];
                    hit.v = bw * v[a + 7] + bu * v[b + 7] + bv * v[d + 7];
                    hit.nx = bw * v[a + 3] + bu * v[b + 3] + bv * v[d + 3];
                    hit.ny = bw * v[a + 4] + bu * v[b + 4] + bv * v[d + 4];
                    hit.nz = bw * v[a + 5] + bu * v[b + 5] + bv * v[d + 5];
                }
            }
        }
        return hit;
    }
}
