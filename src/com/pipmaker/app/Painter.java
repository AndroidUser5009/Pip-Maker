package com.pipmaker.app;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/** Owns the character's skin. Paints in 3D space, so there are no seams. */
public final class Painter {
    private static final int T = PipModel.TEX, TILE = 16, TILES = T / TILE;
    public int undoSteps = 8;

    public final int[] pixels = new int[T * T];
    public final List<PipModel.Part> parts = PipModel.parts();
    public volatile boolean dirty = true;

    private float[] pos, nor, box;
    private int[] owner;
    private final LinkedList<int[]> undo = new LinkedList<int[]>();

    public Painter() { clear(); }

    /** Works out where every dot of paint sits in 3D. Only needed once painting starts. */
    private synchronized void prepare() {
        if (owner != null) return;
        pos = new float[T * T * 3];
        nor = new float[T * T * 3];
        box = new float[TILES * TILES * 6];
        owner = new int[T * T];
        for (int i = 0; i < owner.length; i++) owner[i] = -1;
        for (int k = 0; k < parts.size(); k++) {
            PipModel.Part part = parts.get(k);
            for (int y = 0; y < part.th; y++) {
                for (int x = 0; x < part.tw; x++) {
                    int i = (part.ty + y) * T + part.tx + x;
                    float u = x / (float) (part.tw - 1), v = y / (float) (part.th - 1);
                    // blend the mesh corners: much quicker than redoing the maths on old devices
                    float gu = u * part.nu, gv = v * part.nv;
                    int cu = Math.min(part.nu - 1, (int) gu), cv = Math.min(part.nv - 1, (int) gv);
                    float fu = gu - cu, fv = gv - cv;
                    int a = (cv * (part.nu + 1) + cu) * 8, b = a + (part.nu + 1) * 8;
                    float[] m = part.verts;
                    for (int q = 0; q < 6; q++) {
                        float top = m[a + q] + (m[a + 8 + q] - m[a + q]) * fu;
                        float bot = m[b + q] + (m[b + 8 + q] - m[b + q]) * fu;
                        float val = top + (bot - top) * fv;
                        if (q < 3) pos[i * 3 + q] = val; else nor[i * 3 + q - 3] = val;
                    }
                    owner[i] = k;
                }
            }
        }
        for (int t = 0; t < TILES * TILES; t++) {
            for (int a = 0; a < 3; a++) { box[t * 6 + a] = 1e9f; box[t * 6 + 3 + a] = -1e9f; }
        }
        for (int i = 0; i < T * T; i++) {
            if (owner[i] < 0) continue;
            int t = (i / T / TILE) * TILES + (i % T) / TILE;
            for (int a = 0; a < 3; a++) {
                box[t * 6 + a] = Math.min(box[t * 6 + a], pos[i * 3 + a]);
                box[t * 6 + 3 + a] = Math.max(box[t * 6 + 3 + a], pos[i * 3 + a]);
            }
        }
    }

    public synchronized void clear() {
        for (int i = 0; i < pixels.length; i++) pixels[i] = 0xFFF7F4EE;
        dirty = true;
    }

    public synchronized void load(int[] src) {
        System.arraycopy(src, 0, pixels, 0, pixels.length);
        dirty = true;
    }

    public synchronized void checkpoint() {
        undo.addLast(pixels.clone());
        while (undo.size() > undoSteps) undo.removeFirst();
    }

    public synchronized boolean undo() {
        if (undo.isEmpty()) return false;
        load(undo.removeLast());
        return true;
    }

    /** Colour of a fill at height y: one colour, or a top-to-bottom blend. */
    public static int shade(int[] colors, float y) {
        if (colors.length == 1) return colors[0];
        float t = (PipModel.Y_MAX - 0.1f - y) / (PipModel.Y_MAX - PipModel.Y_MIN - 0.2f);
        t = Math.max(0, Math.min(0.9999f, t)) * (colors.length - 1);
        int i = (int) t;
        return mix(colors[i], colors[i + 1], t - i);
    }

    static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    public synchronized void dab(PipModel.Hit h, float radius, int[] colors) {
        prepare();
        float r2 = radius * radius, soft = radius * 0.75f;
        for (int t = 0; t < TILES * TILES; t++) {
            int b = t * 6;
            float dx = Math.max(0, Math.max(box[b] - h.x, h.x - box[b + 3]));
            float dy = Math.max(0, Math.max(box[b + 1] - h.y, h.y - box[b + 4]));
            float dz = Math.max(0, Math.max(box[b + 2] - h.z, h.z - box[b + 5]));
            if (dx * dx + dy * dy + dz * dz > r2) continue;
            int x0 = (t % TILES) * TILE, y0 = (t / TILES) * TILE;
            for (int y = y0; y < y0 + TILE; y++) {
                for (int x = x0; x < x0 + TILE; x++) {
                    int i = y * T + x;
                    if (owner[i] < 0) continue;
                    float ax = pos[i * 3] - h.x, ay = pos[i * 3 + 1] - h.y, az = pos[i * 3 + 2] - h.z;
                    float d2 = ax * ax + ay * ay + az * az;
                    if (d2 > r2) continue;
                    // don't bleed through to the far side of thin parts
                    if (nor[i * 3] * h.nx + nor[i * 3 + 1] * h.ny + nor[i * 3 + 2] * h.nz < -0.2f) continue;
                    float d = (float) Math.sqrt(d2);
                    int c = shade(colors, pos[i * 3 + 1]);
                    pixels[i] = d < soft ? c : mix(pixels[i], c, (radius - d) / (radius - soft));
                }
            }
        }
        dirty = true;
    }

    /** Paint bucket: everything of one kind (body, both arms, both feet...). */
    public synchronized void fill(int partIndex, int[] colors) {
        prepare();
        int group = parts.get(partIndex).group;
        for (int i = 0; i < pixels.length; i++) {
            if (owner[i] >= 0 && parts.get(owner[i]).group == group) pixels[i] = shade(colors, pos[i * 3 + 1]);
        }
        dirty = true;
    }

    public static final float FACE_Y = 0.40f, FACE_RX = 0.40f, FACE_RY = 0.42f;

    /** Dress the Pip as the child: face photo on the head, hair/shirt colours around it. */
    public synchronized void makeFromPhoto(int[] face, int size, int skin, int hair, int shirt) {
        prepare();
        int shoes = mix(shirt, 0xFF222233, 0.6f);
        for (int i = 0; i < pixels.length; i++) {
            if (owner[i] < 0) continue;
            float x = pos[i * 3], y = pos[i * 3 + 1], z = pos[i * 3 + 2];
            int group = parts.get(owner[i]).group;
            int c;
            if (group == PipModel.BODY) {
                if (y < -0.06f) c = shirt;
                else c = (z < 0.12f || y > 0.72f) ? hair : skin;
                float ex = x / FACE_RX, ey = (y - FACE_Y) / FACE_RY;
                float d = (float) Math.sqrt(ex * ex + ey * ey);
                if (z > 0 && d < 1) {
                    int px = Math.max(0, Math.min(size - 1, (int) ((ex + 1) * 0.5f * size)));
                    int py = Math.max(0, Math.min(size - 1, (int) ((1 - ey) * 0.5f * size)));
                    int p = face[py * size + px];
                    p = (p >>> 24) < 128 ? skin : p | 0xFF000000;   // outside the photo
                    c = d < 0.82f ? p : mix(p, c, (d - 0.82f) / 0.18f);
                }
            } else if (group == PipModel.ARM) {
                c = y < -0.24f ? skin : shirt;
            } else if (group == PipModel.FOOT) {
                c = shoes;
            } else if (group == PipModel.TAIL) {
                c = shirt;
            } else {
                c = hair;
            }
            pixels[i] = c;
        }
        dirty = true;
    }

    /** Random look number 0 .. Traits.TOTAL-1. */
    public synchronized void random(int index) {
        prepare();
        int[] t = Traits.decode(index);
        for (int i = 0; i < pixels.length; i++) {
            if (owner[i] >= 0) pixels[i] = Traits.random(t, parts.get(owner[i]).group, pos[i * 3], pos[i * 3 + 1], pos[i * 3 + 2]);
        }
        dirty = true;
    }

    public synchronized void special(int which) {
        prepare();
        for (int i = 0; i < pixels.length; i++) {
            if (owner[i] >= 0) pixels[i] = Traits.special(which, parts.get(owner[i]).group, pos[i * 3], pos[i * 3 + 1], pos[i * 3 + 2]);
        }
        dirty = true;
    }
}
