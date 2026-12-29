package com.pipmaker.app;

/** 215,000,000 random looks, plus ten hand-made special Pips. */
public final class Traits {
    /** body, accent, pattern, arms, feet, leaves, belly sticker */
    static final int[] SIZES = {25, 20, 10, 10, 10, 10, 43};
    public static final int TOTAL = 215000000;

    static final int[] BODY = {0xFFF7F4EE, 0xFFEF3B3B, 0xFFFF6B4A, 0xFFFF8A2A, 0xFFFFB52E, 0xFFFFDD33, 0xFFC8E63C,
            0xFF7ED957, 0xFF3DBB56, 0xFF1E8C5A, 0xFF2EC4B6, 0xFF5CCBF5, 0xFF3D9BF0, 0xFF2F62E0, 0xFF3C3FA8,
            0xFF8A4FE0, 0xFFB77BFF, 0xFFE264D8, 0xFFFF6FB5, 0xFFFFB3C7, 0xFFFFD2A8, 0xFFC68A5C, 0xFF8B5A2B,
            0xFF9AA0A8, 0xFF3A3A48};
    static final int[] ACCENT = {0xFFFFFFFF, 0xFFD81E5B, 0xFFFF7A00, 0xFFFFC300, 0xFFFFF27A, 0xFFA4DE02, 0xFF00A859,
            0xFF7DF9E0, 0xFF00B4D8, 0xFFA9DEFF, 0xFF1D4ED8, 0xFF1B1F6B, 0xFF6A2CC2, 0xFFD6B4FF, 0xFFFF3EA5,
            0xFFFFCBE0, 0xFFFFE8C9, 0xFF6B3F1D, 0xFF62666F, 0xFF17171F};
    static final int[] LIMB = {0xFFFAFAF5, 0xFFE53935, 0xFFFB8C00, 0xFFFDD835, 0xFF43A047, 0xFF00ACC1, 0xFF1E63D6,
            0xFF7E3FC7, 0xFFF0549E, 0xFF2B2B36};
    static final int[] STICKER = {0xFFFF2D55, 0xFFFF9500, 0xFFFFD60A, 0xFF30C04F, 0xFF0A84FF, 0xFF9B4DEB, 0xFF22222C};

    public static int[] decode(int index) {
        int[] t = new int[SIZES.length];
        for (int i = 0; i < SIZES.length; i++) { t[i] = index % SIZES[i]; index /= SIZES[i]; }
        return t;
    }

    public static final String[] SPECIALS = {"Goldie", "Galaxy", "Rainbow", "Beep-Bot", "Melon", "Buzzy",
            "Frosty", "Lava", "Hoppy", "Bamboo"};

    private static float fract(double v) { return (float) (v - Math.floor(v)); }
    private static float noise(float x, float y, float z) { return fract(Math.sin(x * 12.99 + y * 78.23 + z * 37.72) * 43758.5); }

    /** Distance to the nearest point of a scattered dot grid. */
    static float dots(float x, float y, float z, float cell) {
        float dx = (fract(x / cell) - 0.5f) * cell, dy = (fract(y / cell) - 0.5f) * cell,
              dz = (fract(z / cell) - 0.5f) * cell;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Is (x,y), measured in sticker sizes, inside the shape? */
    static boolean shape(int s, float x, float y) {
        double r = Math.sqrt(x * x + y * y), a = Math.atan2(x, y);
        switch (s) {
            case 0: {   // star
                double k = Math.abs(fract(a / (2 * Math.PI) * 5) - 0.5) * 2;
                return r < 0.45 + 0.6 * k * k;
            }
            case 1: {   // heart
                double hx = x * 1.15, hy = y * 1.15 + 0.1, q = hx * hx + hy * hy - 0.75;
                return q * q * q - hx * hx * hy * hy * hy < 0;
            }
            case 2: return r < 0.85;
            case 3: return r < 0.95 && Math.hypot(x - 0.45, y - 0.25) > 0.75;
            case 4: return r < 0.55 + 0.4 * Math.abs(Math.cos(a * 3));
            default: return Math.abs(x) * 1.35 + Math.abs(y) < 1.0;
        }
    }

    static int random(int[] t, int group, float x, float y, float z) {
        int body = BODY[t[0]], acc = ACCENT[t[1]];
        if (group == PipModel.ARM) return LIMB[t[3]];
        if (group == PipModel.FOOT) return LIMB[t[4]];
        if (group == PipModel.SPROUT) return LIMB[t[5]];
        if (group == PipModel.TAIL) return acc;
        double ang = Math.atan2(x, z);
        boolean on;
        switch (t[2]) {
            case 0: on = fract(y * 3.6) < 0.45f; break;                               // stripes
            case 1: on = dots(x, y, z, 0.34f) < 0.11f; break;                         // spots
            case 2: return Painter.mix(body, acc, Math.max(0, Math.min(1, (y + 0.4f) / 1.1f)));  // fade
            case 3: on = x > 0; break;                                                // half and half
            case 4: on = z > 0 && x * x / 0.17f + (y + 0.25f) * (y + 0.25f) / 0.2f < 1; break;  // tummy
            case 5: on = Math.abs(y + 0.2f - Math.abs(fract(ang * 2.2) - 0.5f) * 0.45f) < 0.11f; break; // zigzag
            case 6: on = (((int) Math.floor(ang * 3.2) + (int) Math.floor(y * 4.2)) & 1) == 0; break;  // checks
            case 7: on = fract(y * 2.2 + ang / (2 * Math.PI) * 2) < 0.4f; break;      // swirl
            case 8: on = y > 0.62f; break;                                            // cap
            default: on = y < -0.22f; break;                                          // shorts
        }
        int c = on ? acc : body;
        if (t[6] > 0 && z > 0) {
            int s = (t[6] - 1) / 7, col = STICKER[(t[6] - 1) % 7];
            float sx = x / 0.19f, sy = (y + 0.22f) / 0.19f;
            if (shape(s, sx, sy)) return col;
            if (shape(s, sx * 0.78f, sy * 0.78f)) return 0xFFFFFFFF;   // white edge keeps it visible
        }
        return c;
    }

    static int special(int which, int group, float x, float y, float z) {
        boolean body = group == PipModel.BODY;
        boolean tummy = body && z > 0 && x * x / 0.19f + (y + 0.25f) * (y + 0.25f) / 0.21f < 1;
        double ang = Math.atan2(x, z);
        switch (which) {
            case 0:   // gold with sparkles
                if (dots(x, y, z, 0.31f) < 0.045f) return 0xFFFFFFFF;
                return Painter.mix(0xFFFFF08A, 0xFFC98A00, Math.max(0, Math.min(1, (float) (0.5 + 0.5 * Math.sin(y * 7 + x * 4)))));
            case 1:   // galaxy
                if (dots(x, y, z, 0.19f) < 0.022f + 0.02f * noise((int) (x * 5), (int) (y * 5), (int) (z * 5))) return 0xFFFFF6B0;
                return Painter.mix(0xFF14144A, 0xFF7B2FBF, (float) (0.5 + 0.5 * Math.sin(x * 3 + z * 2 + y * 3.5)));
            case 2: {
                int[] r = {0xFFEF3B3B, 0xFFFF8A2A, 0xFFFFDD33, 0xFF3DBB56, 0xFF2F62E0, 0xFF8A4FE0};
                return r[(int) (fract(y * 0.95 + 0.1) * 6) % 6];
            }
            case 3:   // robot
                if (group == PipModel.FOOT || group == PipModel.ARM) return 0xFF55606E;
                if (group == PipModel.SPROUT) return 0xFFFF3B30;
                if (body && z > 0 && Math.abs(x) < 0.27f && y > -0.42f && y < 0.0f) {
                    if (Math.hypot(x + 0.13f, y + 0.12f) < 0.065f) return 0xFFFF453A;
                    if (Math.hypot(x, y + 0.12f) < 0.065f) return 0xFFFFD60A;
                    if (Math.hypot(x - 0.13f, y + 0.12f) < 0.065f) return 0xFF32D74B;
                    return 0xFF2E3846;
                }
                if (fract(y * 3.0) < 0.05f) return 0xFF707C8C;
                return 0xFFC3CCD8;
            case 4:   // watermelon
                if (group == PipModel.SPROUT) return 0xFF2E7D32;
                if (tummy) return dots(x, y, 0, 0.17f) < 0.028f ? 0xFF201010 : 0xFFFF4D5E;
                return Math.sin(ang * 11 + Math.sin(y * 14) * 0.8) > 0.25 ? 0xFF1F6B2A : 0xFF6CC644;
            case 5:   // bumblebee
                if (group == PipModel.ARM || group == PipModel.FOOT || group == PipModel.SPROUT) return 0xFF262020;
                if (group == PipModel.TAIL) return 0xFF262020;
                return (y < 0.12f && fract(y * 3.1) < 0.5f) ? 0xFF262020 : 0xFFFFD21F;
            case 6:   // snow
                if (body && dots(x, y, z, 0.29f) < 0.05f) return 0xFFFFFFFF;
                if (group == PipModel.FOOT || group == PipModel.TAIL) return 0xFFFFFFFF;
                return Painter.mix(0xFF66B8EE, 0xFFE4F8FF, Math.max(0, Math.min(1, (y + 0.7f) / 1.7f)));
            case 7: {   // lava
                double crack = Math.abs(Math.sin(x * 9 + Math.sin(y * 7) * 2) + Math.sin(y * 11 + Math.sin(z * 8) * 2));
                if (crack < 0.22) return 0xFFFFE14A;
                if (crack < 0.55) return 0xFFFF6A00;
                return 0xFF3A2226;
            }
            case 8:   // frog
                if (body && z > 0 && Math.hypot(Math.abs(x) - 0.33f, y - 0.22f) < 0.085f) return 0xFFFF8FA8;
                if (tummy) return 0xFFF0FFB8;
                return dots(x, y, z, 0.43f) < 0.07f ? 0xFF2E8B3A : 0xFF63C94B;
            default:   // panda
                if (group == PipModel.ARM || group == PipModel.FOOT) return 0xFF2A2A32;
                if (group == PipModel.SPROUT) return 0xFF4C9A2A;
                if (body && z > 0) {
                    float ex = (Math.abs(x) - 0.19f) / 0.14f, ey = (y - 0.39f) / 0.17f;
                    float d = ex * ex + ey * ey;
                    if (d < 1) return Math.hypot(Math.abs(x) - 0.18f, y - 0.40f) < 0.1f ? 0xFFE9E9EE : 0xFF2A2A32;
                }
                return 0xFFFAF8F2;
        }
    }
}
