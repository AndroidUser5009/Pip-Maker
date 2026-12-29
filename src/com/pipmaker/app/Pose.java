package com.pipmaker.app;

/** How the Pip moves. Shared by the 3D view and the little room sprite. */
public final class Pose {
    public static final int IDLE = 0, WAVE = 1, DANCE = 2, SPIN = 3, HOP = 4, GIGGLE = 5, NONO = 6, TUMBLE = 7;
    /** CLAP + n means "clap n times". */
    public static final int CLAP = 10;
    public static final float CLAP_TIME = 0.36f;

    public static float length(int anim) {
        if (anim > CLAP) return (anim - CLAP) * CLAP_TIME;
        return anim == DANCE ? 2.4f : anim == WAVE ? 1.4f : anim == SPIN ? 0.9f : anim == HOP ? 0.8f
                : anim == GIGGLE ? 1.0f : anim == NONO ? 1.2f : anim == TUMBLE ? 3f : 0;
    }

    /** out: {hop, turn degrees, lean degrees, width, height} */
    public static void body(int anim, float t, float clock, float[] out) {
        float breathe = (float) Math.sin(clock * 2.2) * 0.012f;
        out[0] = 0; out[1] = 0; out[2] = 0; out[3] = 1 - breathe * 0.6f; out[4] = 1 + breathe;
        float s = length(anim);
        if (s == 0 || t >= s) return;
        float p = t / s;
        if (anim == HOP) {
            out[0] = (float) Math.abs(Math.sin(p * Math.PI * 2)) * 0.2f * (1 - p * 0.4f);
        } else if (anim == SPIN) {
            out[1] = 360 * p * p * (3 - 2 * p);
            out[0] = (float) Math.sin(p * Math.PI) * 0.15f;
        } else if (anim == DANCE) {
            out[2] = (float) Math.sin(t * Math.PI * 3.3) * 9;
            out[1] = (float) Math.sin(t * Math.PI * 1.65) * 28;
            out[0] = (float) Math.abs(Math.sin(t * Math.PI * 3.3)) * 0.07f;
        } else if (anim == TUMBLE) {
            out[2] = fallen(p) * 88;
            if (p > 0.22f && p < 0.62f) out[2] += (float) Math.sin(t * 14) * 4;   // kicking while down
            if (p > 0.86f) out[0] = (float) Math.sin((p - 0.86f) / 0.14f * Math.PI) * 0.18f;
        } else if (anim == NONO) {
            out[1] = (float) Math.sin(t * 16) * 30 * (1 - p * 0.5f);
        } else if (anim == GIGGLE) {
            float w = (float) Math.sin(t * 34) * 0.07f * (1 - p);
            out[3] = 1 + w; out[4] = 1 - w;
        }
    }

    /** 0 standing, 1 flat on the floor, over the course p (0 to 1) of a tumble. */
    public static float fallen(float p) {
        if (p < 0 || p >= 0.86f) return 0;
        if (p < 0.2f) return (p / 0.2f) * (p / 0.2f);   // falls faster and faster
        if (p < 0.62f) return 1;
        float u = (p - 0.62f) / 0.24f;
        return 1 - u * u * (3 - 2 * u);
    }

    /** Turn (degrees) of one part about the pivot written to out[0],out[1]. */
    public static float part(int i, int anim, float t, float clock, float[] out) {
        boolean moving = length(anim) > 0 && t < length(anim);
        float a = 0;
        out[0] = 0; out[1] = 0;
        if (i == 1 || i == 2) {
            float side = i == 1 ? -1 : 1;
            out[0] = side * 0.55f; out[1] = 0.08f;
            a = side * (float) Math.sin(clock * 2.2) * 2.5f;
            if (moving && anim == WAVE && i == 2) a = 85 + (float) Math.sin(t * 17) * 28;
            if (moving && anim == DANCE) a = side * (60 + (float) Math.sin(t * Math.PI * 3.3 + side) * 50);
            if (moving && (anim == HOP || anim == SPIN)) a = side * 65 * (float) Math.sin(t / length(anim) * Math.PI);
            if (moving && anim > CLAP) a = -side * 22 * reach(anim, t);
            if (moving && anim == TUMBLE) a = side * (75 + (float) Math.sin(t * 19 + side) * 35) * Math.min(1, fallen(t / length(anim)) * 3);
        } else if (i >= 6) {
            out[0] = 0; out[1] = 0.93f;
            a = (float) Math.sin(clock * 1.7) * 5 + (moving ? (float) Math.sin(t * 18) * 9 : 0);
        }
        return a;
    }

    /** 0..1: how far the hands have come together; 1 is the moment of the clap. */
    private static float reach(int anim, float t) {
        if (anim <= CLAP || t >= length(anim)) return 0;
        float phase = (t % CLAP_TIME) / CLAP_TIME;
        return 0.6f + 0.4f * (1 - Math.abs(phase - 0.5f) * 2);
    }

    /** Slides the arms in and forward so they can meet: {sideways, forward}. */
    public static void shift(int i, int anim, float t, float[] out) {
        float k = (i == 1 || i == 2) ? reach(anim, t) : 0;
        out[0] = (i == 1 ? 1 : -1) * 0.50f * k;
        out[1] = 0.62f * k;
    }

    /** 1 = eyes open, small = blinking. */
    public static float eyes(float clock) {
        float c = clock % 3.7f;
        return c < 0.14f ? 0.12f : 1;
    }
}
