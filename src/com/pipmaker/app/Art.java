package com.pipmaker.app;

/** All the furniture, drawn from simple shapes. Items are centred on x=0 with the floor at y=0. */
public final class Art {
    /** Time shown by clocks. */
    public static final class Now {
        public int hour, minute, second;
        public boolean h24;
        public float t;   // seconds, for animation
    }

    private static final int INK = 0xFF2B2B35;

    /** width, height of each kind, for touching */
    private static final int[][] SIZE = {{130, 165}, {150, 300}, {230, 190}, {110, 110}, {150, 75}, {90, 90}, {260, 130},
            {270, 130}, {80, 220}, {80, 130}, {330, 90}, {150, 230}, {180, 160}, {130, 100}, {190, 110}, {110, 90}, {120, 85}, {90, 140}};

    public static int width(int kind, int v) { return kind == Room.TV && v == 1 ? 260 : SIZE[kind][0]; }
    public static int height(int kind, int v) { return SIZE[kind][1]; }

    public static void background(Pen p, int wall, int floor) {
        int[][] w = {{0xFFF4EBD6, 0xFFE4D5B5}, {0xFF8E2F5F, 0xFFC79A2E}, {0xFFF3E3B0, 0xFFB98A55}, {0xFFCDEFD9, 0xFF8FD3B0},
                {0xFFBFE6FF, 0xFFFFD3E2}, {0xFF232452, 0xFF3B3C7C}, {0xFFAEB8C4, 0xFF8C97A6}, {0xFFDDEBF7, 0xFFB5CFE8}};
        p.rect(w[wall][0], 0, 0, 1000, Room.FLOOR_Y);
        int stripe = w[wall][1];
        for (int i = 0; i < 16; i++) {
            float x = i * 66 + 20;
            if (wall == 5) { p.oval(0xFFFFF3A0, x, 40 + (i * 97) % 300, 3, 3); p.oval(0xFFFFFFFF, x + 30, 30 + (i * 151) % 320, 2, 2); }
            else if (wall == 4 || wall == 3) { for (int j = 0; j < 5; j++) p.oval(stripe, x + (j % 2) * 33, 45 + j * 75, 11, 11); }
            else if (wall == 6) { p.line(stripe, 4, x, 0, x, Room.FLOOR_Y); p.oval(INK, x + 10, 30, 3, 3); p.oval(INK, x + 10, 350, 3, 3); }
            else p.rect(stripe, x, 0, wall == 1 ? 10 : 18, Room.FLOOR_Y);
        }
        int[][] f = {{0xFFB57A47, 0xFF9A6437}, {0xFFF2F2EC, 0xFF7FB8E8}, {0xFF9E2B3A, 0xFF85202E}, {0xFF6F7A89, 0xFF5D6775},
                {0xFF7CCB62, 0xFF6AB652}, {0xFFD9B98C, 0xFFC9A470}};
        p.rect(f[floor][0], 0, Room.FLOOR_Y, 1000, 210);
        for (int i = 0; i < 16; i++) {
            if (floor == 1) { for (int j = 0; j < 4; j++) p.rect(f[floor][1], (i * 2 + j % 2) * 55, Room.FLOOR_Y + j * 55, 55, 55); }
            else if (floor == 4 || floor == 2) { for (int j = 0; j < 4; j++) p.oval(f[floor][1], i * 66 + (j % 2) * 33, 420 + j * 50, 14, 5); }
            else {   // floor boards, kept inside the room
                float x0 = i * 66 + 5;
                p.line(f[floor][1], 3, x0, Room.FLOOR_Y, Math.max(3, Math.min(997, x0 + (x0 - 500) * 0.3f)), 598);
            }
        }
        p.rect(0xFFFFFFFF, 0, Room.FLOOR_Y - 10, 1000, 12);
    }

    public static void item(Pen p, Room.Item i, Now now) {
        float t = now.t;
        int v = i.variant;
        switch (i.kind) {
            case Room.FRIDGE: fridge(p, v, i.open); break;
            case Room.TV: tv(p, v, i.on, i.channel, t); break;
            case Room.CLOCK: clock(p, v / 2, v % 2 == 1, now); break;
            case Room.CAR: car(p, v); break;
            case Room.PHONE: {
                p.round(0xFFD9DCE4, -45, -40, 90, 40, 10);
                p.round(0xFFF1F2F6, -48, -62, 34, 62, 14);
                for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) p.oval(0xFF9AA0B4, -2 + c * 15, -32 + r * 11, 5, 4);
                p.round(0xFF2F62E0, -5, -56, 40, 13, 5);
                p.oval(0xFFFF453A, 15, -50, 3, 3);
                break;
            }
            case Room.SOFA: {
                int[] c = {0xFFE4574C, 0xFF4F8FD8, 0xFF7A3E8E, 0xFF5A8F52};
                p.round(c[v], -115, -130, 230, 100, 30);
                p.round(shade(c[v], 1.15f), -105, -70, 102, 40, 14);
                p.round(shade(c[v], 1.15f), 3, -70, 102, 40, 14);
                p.round(shade(c[v], 0.85f), -130, -88, 36, 75, 16);
                p.round(shade(c[v], 0.85f), 94, -88, 36, 75, 16);
                p.round(shade(c[v], 0.85f), -105, -36, 210, 26, 8);
                p.rect(INK, -110, -12, 12, 12); p.rect(INK, 98, -12, 12, 12);
                break;
            }
            case Room.BED: {
                int[] c = {0xFFFF7BA9, 0xFF5A63D8, 0xFF52B7E8, 0xFF66BF5A};
                p.round(0xFF8A5A35, -135, -130, 30, 130, 10);
                p.round(0xFF8A5A35, 110, -80, 25, 80, 8);
                p.round(0xFFFFFFFF, -105, -68, 225, 44, 12);
                p.round(0xFFFFFFFF, -100, -92, 70, 34, 16);
                p.round(c[v], -45, -74, 165, 54, 14);
                p.rect(shade(c[v], 1.2f), -45, -74, 18, 54);
                for (int k = 0; k < 4; k++) p.oval(0xFFFFFFFF, -5 + k * 34, -47, 6, 6);
                break;
            }
            case Room.LAMP: {
                int[] c = {0xFFFFB347, 0xFF4FD1C5, 0xFFF47FB0};
                if (i.on) p.oval(0x55FFF29A, 0, -180, 90, 75);
                p.oval(INK, 0, -6, 30, 8);
                p.line(0xFF8C8C99, 8, 0, -6, 0, -170);
                p.poly(i.on ? 0xFFFFF29A : c[v], -26, -215, 26, -215, 40, -160, -40, -160);
                break;
            }
            case Room.PLANT: {
                float s = t - i.moving < 1 ? (float) Math.sin(t * 25) * 7 : 0;
                if (v == 1) {   // cactus
                    p.round(0xFF3E9B50, -16 + s / 2, -130, 32, 90, 16);
                    p.round(0xFF3E9B50, -38, -105, 20, 40, 10); p.rect(0xFF3E9B50, -30, -76, 22, 12);
                    p.round(0xFF3E9B50, 18, -115, 20, 40, 10); p.rect(0xFF3E9B50, 8, -86, 22, 12);
                    p.oval(0xFFFF6FA5, s / 2, -130, 9, 7);
                } else {
                    int leaf = v == 0 ? 0xFF46A758 : 0xFF2E7D5B;
                    for (int k = -2; k <= 2; k++) {
                        p.line(leaf, 5, 0, -45, k * 20 + s, -100 + Math.abs(k) * 14);
                        p.oval(leaf, k * 20 + s, -105 + Math.abs(k) * 14, 14, 20);
                        if (v == 2) p.oval(0xFFFFD23F, k * 20 + s, -112 + Math.abs(k) * 14, 6, 6);
                    }
                }
                p.poly(0xFFC96F45, -32, -48, 32, -48, 24, 0, -24, 0);
                p.rect(0xFFAD5A34, -36, -54, 72, 12);
                break;
            }
            case Room.RUG: {
                int[] a = {0xFF5C7CFA, 0xFFC0392B, 0xFF2FB7A0, 0xFF6C4BB6}, b = {0xFFFFE08A, 0xFFF2C14E, 0xFFFF8FAB, 0xFF54D1F0};
                p.oval(a[v], 0, -45, 165, 45); p.oval(b[v], 0, -45, 125, 32); p.oval(a[v], 0, -45, 80, 19); p.oval(b[v], 0, -45, 34, 8);
                break;
            }
            case Room.SHELF: {
                p.round(v == 0 ? 0xFF8A5A35 : 0xFF4A5568, -75, -230, 150, 230, 8);
                int[] books = {0xFFE4574C, 0xFF4F8FD8, 0xFFF2C14E, 0xFF5A8F52, 0xFF8A4FE0};
                for (int row = 0; row < 3; row++) {
                    float base = -158 + row * 72;
                    p.rect(0x44000000, -65, base - 60, 130, 62);
                    for (int k = 0; k < 7; k++) p.rect(books[(k + row * 2) % 5], -62 + k * 18, base - 40 - (k * 7 + row * 5) % 16, 14, 42 + (k * 7 + row * 5) % 16);
                }
                break;
            }
            case Room.WINDOW: {
                boolean night = (v == 1) != i.on;
                p.round(0xFFFFFFFF, -90, -160, 180, 160, 10);
                p.fade(night ? 0xFF14163F : 0xFF6EC6FF, night ? 0xFF3A3F85 : 0xFFD5F1FF, -78, -148, 156, 136, 4);
                if (night) {
                    p.oval(0xFFFFF4B8, 35, -115, 18, 18); p.oval(0xFF1D2054, 44, -121, 15, 15);
                    for (int k = 0; k < 8; k++) p.oval(0xFFFFFFFF, -65 + (k * 47) % 130, -135 + (k * 31) % 90, 2, 2);
                } else {
                    p.oval(0xFFFFD93D, 40, -112, 20, 20);
                    float c = (t * 8) % 90 - 45;
                    p.oval(0xFFFFFFFF, -25 + c, -80, 22, 13); p.oval(0xFFFFFFFF, -8 + c, -88, 16, 14);
                }
                p.line(0xFFFFFFFF, 7, 0, -150, 0, -10); p.line(0xFFFFFFFF, 7, -80, -80, 80, -80);
                p.round(0xFFE9E9EE, -100, -8, 200, 14, 6);
                break;
            }
            case Room.TOYS: {
                float up = t - i.moving < 1 ? (float) Math.sin((t - i.moving) * Math.PI) * 45 : 0;
                p.oval(0xFFFF453A, -25, -72 - up, 24, 24); p.oval(0xFFFFFFFF, -32, -80 - up, 7, 7);
                p.rect(0xFFFFD60A, 8, -98 - up / 2, 32, 32); p.text(INK, "A", 24, -73 - up / 2, 24, Pen.TITLE);
                p.round(v == 0 ? 0xFF2F9BE0 : 0xFFB05AD8, -65, -65, 130, 65, 10);
                p.rect(0xFFFFFFFF, -65, -52, 130, 8);
                break;
            }
            case Room.TABLE: {
                int wood = v == 0 ? 0xFFB9804C : 0xFF7D8899;
                p.rect(shade(wood, 0.8f), -78, -75, 14, 75); p.rect(shade(wood, 0.8f), 64, -75, 14, 75);
                p.round(wood, -95, -88, 190, 20, 8);
                if (v == 0) { p.oval(0xFFFF453A, -30, -102, 14, 14); p.oval(0xFF7ED957, 0, -101, 13, 13); p.round(0xFF5CCBF5, 25, -115, 22, 28, 5); }
                else { p.line(0xFFCBD2DC, 9, -40, -94, 20, -106); p.oval(0xFFCBD2DC, 27, -108, 12, 12); p.rect(0xFFFFB52E, 40, -108, 26, 20); }
                break;
            }
            case Room.PICTURE: {
                p.round(0xFFC9973F, -55, -90, 110, 90, 6);
                p.rect(0xFFCDEBFF, -46, -81, 92, 72);
                if (v == 0) { p.poly(0xFF5C9E54, -46, -9, -12, -58, 16, -9); p.poly(0xFF3F7F45, -8, -9, 22, -45, 46, -9); p.oval(0xFFFFD93D, 25, -62, 10, 10); }
                else if (v == 1) { p.oval(0xFFFF6FA5, -12, -52, 18, 18); p.oval(0xFFFF6FA5, 12, -52, 18, 18); p.poly(0xFFFF6FA5, -29, -46, 29, -46, 0, -17); }
                else { p.oval(0xFFFFFFFF, 0, -40, 20, 26); p.oval(INK, -7, -45, 3, 5); p.oval(INK, 7, -45, 3, 5); p.oval(0xFF46A758, -10, -70, 11, 5); p.oval(0xFF46A758, 10, -70, 11, 5); }
                break;
            }
            case Room.RADIO: {
                int c = v == 0 ? 0xFFA8723F : 0xFFFF6FB5;
                p.line(0xFF8C8C99, 4, 30, -55, 55, -85);
                p.round(c, -60, -58, 120, 58, 12);
                p.oval(INK, -28, -29, 21, 21); p.oval(0xFF66666F, -28, -29, 9, 9);
                p.round(0xFFFFF1C4, 4, -47, 45, 17, 4); p.oval(INK, 15, -16, 7, 7); p.oval(INK, 40, -16, 7, 7);
                if (t - i.moving < 3) for (int k = 0; k < 3; k++) {
                    float u = (t * 0.8f + k * 0.33f) % 1;
                    float x = -30 + k * 35 + (float) Math.sin(u * 7) * 10, y = -70 - u * 70;
                    p.oval(0xFF5A3FD0, x, y, 8, 6); p.line(0xFF5A3FD0, 3, x + 7, y, x + 7, y - 24);
                }
                break;
            }
            case Room.MAILBOX: {
                int c = v == 0 ? 0xFFE4574C : v == 1 ? 0xFF2F9BE0 : 0xFF3DBB56;
                p.rect(0xFF8A5A35, -7, -70, 14, 70);
                p.round(c, -42, -125, 84, 60, 26);
                p.round(shade(c, 0.75f), -30, -100, 60, 8, 4);
                p.line(0xFF55606E, 5, 46, -80, 46, -135);
                p.rect(0xFFFFD60A, 46, -137, 22, 15);
                break;
            }
            default: break;
        }
    }

    static int shade(int c, float k) {
        int r = Math.min(255, (int) (((c >> 16) & 255) * k)), g = Math.min(255, (int) (((c >> 8) & 255) * k)),
            b = Math.min(255, (int) ((c & 255) * k));
        return (c & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    private static void food(Pen p, float x, float y, float w, float h) {
        p.round(0xFFEAF7FF, x, y, w, h, 6);
        for (int k = 1; k < 4; k++) p.rect(0xFF9CC9DF, x, y + h * k / 4, w, 4);
        float s = h / 4;
        p.round(0xFFFFFFFF, x + 14, y + s - 40, 22, 40, 4); p.rect(0xFF2F62E0, x + 14, y + s - 26, 22, 12);
        p.oval(0xFFFF453A, x + 70, y + s - 13, 13, 13); p.oval(0xFF7ED957, x + 97, y + s - 12, 12, 12);
        p.poly(0xFFFFD60A, x + 15, y + 2 * s, x + 70, y + 2 * s, x + 70, y + 2 * s - 28);
        p.round(0xFFFF8A2A, x + 85, y + 2 * s - 34, 24, 34, 6);
        p.round(0xFFFF9AC1, x + 20, y + 3 * s - 24, 45, 24, 10); p.oval(0xFFFF453A, x + 42, y + 3 * s - 28, 6, 6);
        p.oval(0xFF3DBB56, x + 90, y + 3 * s - 15, 22, 14);
    }

    private static void fridge(Pen p, int era, boolean open) {
        int[] body = {0xFFD9A62E, 0xFFEFE8D3, 0xFFF4F4F1, 0xFF23232A, 0xFFBCC3CB};
        int c = body[era];
        p.round(shade(c, 0.82f), -72, -300, 144, 292, era >= 2 ? 16 : 8);
        p.rect(INK, -64, -10, 16, 10); p.rect(INK, 48, -10, 16, 10);
        if (open) {
            food(p, -62, -290, 124, 270);
            p.poly(c, 62, -298, 118, -318, 118, 4, 62, -12);
            p.line(shade(c, 0.7f), 6, 108, -220, 108, -100);
            return;
        }
        if (era == 4) {   // modern: steel, two doors on top, drawer below
            p.fade(0xFFDDE3EA, 0xFFA8B0BA, -72, -300, 144, 292, 6);
            p.line(0xFF7D858F, 3, 0, -298, 0, -112); p.line(0xFF7D858F, 3, -72, -110, 72, -110);
            p.line(0xFF6B737D, 7, -10, -270, -10, -150); p.line(0xFF6B737D, 7, 10, -270, 10, -150);
            p.line(0xFF6B737D, 7, -45, -92, 45, -92);
            p.round(0xFF1B2330, -55, -232, 34, 30, 4); p.text(0xFF6EE7FF, "3\u00b0", -38, -211, 17, Pen.ROUND);
            return;
        }
        float split = era == 3 ? 0 : -196;
        p.round(c, -72, -300, 144, 292, era == 2 ? 20 : era == 3 ? 14 : 7);
        if (era == 3) {   // glossy black side by side
            p.line(0xFF555560, 4, -12, -298, -12, -12);
            p.line(0xFFC9CED6, 8, -24, -240, -24, -110); p.line(0xFFC9CED6, 8, 0, -240, 0, -110);
            p.round(0xFF0E0E12, -60, -215, 30, 55, 6); p.oval(0xFF4FA8FF, -45, -205, 4, 4);
            p.line(0x55FFFFFF, 10, 25, -280, 55, -200);
        } else {
            p.line(shade(c, 0.65f), 4, -72, split, 72, split);
        }
        if (era == 0) {   // harvest gold, chrome handles
            p.line(0xFFE8E8E8, 9, 48, -270, 48, -215); p.line(0xFFE8E8E8, 9, 48, -175, 48, -90);
            p.rect(0xFFB07F16, -55, -285, 40, 8);
        } else if (era == 1) {   // almond, woodgrain handles on the left, little magnets
            for (int k = 0; k < 2; k++) {
                float y = k == 0 ? -285 : -188, h = k == 0 ? 87 : 100;
                p.round(0xFF6E4330, -68, y, 12, h, 4);
                p.line(0xFF9B6B4C, 2, -63, y + 6, -62, y + h - 6);
                p.rect(0xFFD4D4D0, -70, k == 0 ? y : y + h - 5, 16, 6);
            }
            p.round(0xFF77736A, 28, -282, 32, 9, 2);
            p.rect(0xFFE9E1C9, -35, -255, 22, 18); p.rect(0xFFE9E1C9, -14, -266, 20, 26);
            p.round(0xFF2D2D35, 44, -250, 18, 9, 3); p.oval(0xFFE0782F, 52, -232, 10, 8);
            for (int k = 0; k < 4; k++) p.oval(0xFFFFFFFF, -28, -183 + k * 11, 4, 4);
            p.oval(0xFF6C9A4B, -31, -136, 4, 9); p.rect(0xFF3C62B8, -8, -130, 10, 10); p.rect(0xFF6B5A4A, 14, -140, 10, 10);
        } else if (era == 2) {   // white, rounded, drawings stuck on
            p.line(0xFFD0D0CC, 10, 52, -265, 52, -220); p.line(0xFFD0D0CC, 10, 52, -170, 52, -120);
            p.rect(0xFFFFF7D6, -45, -160, 55, 65); p.oval(0xFFFF8A2A, -18, -135, 14, 14); p.line(0xFF3DBB56, 4, -38, -108, 2, -108);
            p.oval(0xFFFF453A, -18, -162, 7, 7); p.oval(0xFF2F62E0, -40, -255, 9, 9); p.oval(0xFFFFD60A, -5, -235, 9, 9);
        }
    }

    private static void screen(Pen p, float x, float y, float w, float h, float r, boolean on, int ch, float t) {
        if (!on) {
            p.fade(0xFF5A6768, 0xFF2C3538, x, y, w, h, r);
            p.line(0x44FFFFFF, 6, x + w * 0.1f, y + h * 0.35f, x + w * 0.3f, y + h * 0.1f);
            return;
        }
        if (ch == 0) {   // swooshy colour test
            p.fade(0xFF9BE8F2, 0xFF6CCBE0, x, y, w, h, r);
            float m = (float) Math.sin(t * 1.5) * h * 0.12f;
            p.line(0xFFE8FDFF, h * 0.13f, x + 4, y + h * 0.3f + m, x + w * 0.6f, y + h * 0.1f);
            p.line(0xFFF39AA0, h * 0.04f, x + 4, y + h * 0.85f - m, x + w - 4, y + h * 0.6f + m);
        } else if (ch == 1) {   // fish
            p.fade(0xFF2B8FD6, 0xFF0D4F8B, x, y, w, h, r);
            for (int k = 0; k < 3; k++) {
                float u = (t * (0.12f + k * 0.05f) + k * 0.4f) % 1, fx = x + 14 + u * (w - 28), fy = y + h * (0.25f + k * 0.25f);
                int c = k == 0 ? 0xFFFF9F1C : k == 1 ? 0xFFFFE066 : 0xFFFF6FB5;
                p.oval(c, fx, fy, w * 0.07f, h * 0.07f); p.poly(c, fx - w * 0.05f, fy, fx - w * 0.11f, fy - h * 0.07f, fx - w * 0.11f, fy + h * 0.07f);
                p.oval(INK, fx + w * 0.03f, fy - 2, 2, 2);
            }
        } else {   // a cheerful hill
            p.fade(0xFF8FD8FF, 0xFFE3F6FF, x, y, w, h, r);
            p.oval(0xFFFFD93D, x + w * 0.78f, y + h * 0.25f, h * 0.12f, h * 0.12f);
            p.poly(0xFF62B84F, x, y + h - 3, x + w * 0.35f, y + h * 0.5f, x + w * 0.75f, y + h - 3);
            p.poly(0xFF4A9E3E, x + w * 0.4f, y + h - 3, x + w * 0.72f, y + h * 0.62f, x + w, y + h - 3);
            float b = (float) Math.abs(Math.sin(t * 3)) * h * 0.2f;
            p.oval(0xFFFF453A, x + w * 0.35f, y + h * 0.4f - b, h * 0.09f, h * 0.09f);
        }
    }

    private static void tv(Pen p, int era, boolean on, int ch, float t) {
        if (era == 0) {   // 70s: round-cornered set on splayed legs, rabbit ears
            p.line(0xFF9A9AA2, 3, -10, -160, -60, -190); p.line(0xFF9A9AA2, 3, 10, -160, 55, -190);
            p.line(0xFF4A2E18, 10, -70, -40, -90, 0); p.line(0xFF4A2E18, 10, 70, -40, 90, 0);
            p.round(0xFFB4662B, -105, -165, 210, 130, 28);
            screen(p, -88, -150, 130, 100, 30, on, ch, t);
            p.round(0xFFE9C46A, 52, -150, 40, 100, 8);
            p.oval(0xFF4A2E18, 72, -130, 12, 12); p.oval(0xFF4A2E18, 72, -96, 12, 12); p.line(0xFF4A2E18, 3, 60, -70, 84, -70);
        } else if (era == 1) {   // 80s wooden console
            p.round(0xFF5A2E1B, -130, -190, 260, 17, 3);
            p.line(0xFF9A6440, 2, -122, -185, 122, -185);
            p.rect(0xFF43210F, -120, -175, 240, 167);
            p.rect(0xFFB9B5A8, -103, -165, 162, 112);
            screen(p, -93, -156, 142, 94, 12, on, ch, t);
            p.rect(0xFF23130B, 68, -165, 44, 112);
            p.rect(0xFF120806, 73, -159, 34, 15);
            if (on) p.text(0xFFFF3B30, "0" + (ch + 2), 92, -147, 13, Pen.ROUND);
            for (int k = 0; k < 5; k++) p.rect(0xFFB9B5A8, 73 + k * 7, -138, 5, 4);
            p.round(0xFF5A2E1B, 73, -128, 34, 20, 2);
            for (int k = 0; k < 12; k++) p.line(0xFF4A2A18, 2, 73, -103 + k * 4, 107, -103 + k * 4);
            p.rect(0xFF5A2E1B, -120, -50, 240, 6);
            p.round(0xFF52280F, -108, -41, 46, 24, 2); p.round(0xFF52280F, -55, -41, 110, 24, 2); p.round(0xFF52280F, 62, -41, 46, 24, 2);
            p.round(0xFFC9A04A, -12, -33, 24, 8, 3); p.oval(0xFFC9A04A, -85, -29, 5, 5); p.oval(0xFFC9A04A, 85, -29, 5, 5);
            p.rect(0xFF3A1C0C, -126, -12, 252, 12);
        } else if (era == 2) {   // 90s: big silver-grey tube
            p.round(0xFF9A9DA6, -108, -188, 216, 168, 8);
            p.rect(0xFFB9BCC4, -108, -188, 216, 6);
            p.rect(0xFF5A5D68, -99, -176, 198, 135);
            p.rect(0xFF15161A, -88, -170, 176, 125);
            screen(p, -83, -166, 166, 117, 3, on, ch, t);
            p.round(0xFFC9CCD3, -108, -34, 216, 18, 3);
            p.rect(0xFFE9EAEE, -52, -30, 104, 10);
            for (int k = 0; k < 5; k++) p.oval(0xFF33353D, -16 + k * 8, -25, 2, 2);
            p.oval(on ? 0xFF32D74B : 0xFFFF453A, 40, -25, 2, 2);
            p.poly(0xFF8A8D96, -70, -16, 70, -16, 90, 0, -90, 0);
        } else if (era == 3) {   // 2000s flat panel with side speakers on a glass stand
            p.round(0x886FB6C9, -105, -38, 210, 9, 4); p.line(0xFF8C8F99, 8, -85, -30, -95, 0); p.line(0xFF8C8F99, 8, 85, -30, 95, 0);
            p.rect(0xFF8C8F99, -14, -60, 28, 22);
            p.round(0xFFB8BCC6, -112, -175, 224, 120, 10);
            p.round(0xFF6F7480, -108, -170, 24, 110, 8); p.round(0xFF6F7480, 84, -170, 24, 110, 8);
            screen(p, -78, -167, 156, 104, 2, on, ch, t);
        } else {   // modern thin screen on a low cabinet
            p.round(0xFFEDE7DC, -115, -48, 230, 40, 8); p.line(0xFFB8AF9F, 2, 0, -46, 0, -10);
            p.rect(INK, -100, -8, 8, 8); p.rect(INK, 92, -8, 8, 8);
            p.rect(0xFF22222A, -25, -62, 50, 14);
            p.round(0xFF101014, -115, -190, 230, 130, 4);
            screen(p, -112, -187, 224, 124, 2, on, ch, t);
        }
    }

    private static void hands(Pen p, float r, Now n, int hourColor, int secColor) {
        double h = ((n.hour % 12) + n.minute / 60.0) / 12 * 2 * Math.PI;
        double m = (n.minute + n.second / 60.0) / 60 * 2 * Math.PI;
        double s = n.second / 60.0 * 2 * Math.PI;
        float cy = -55;
        p.line(hourColor, 6, 0, cy, (float) Math.sin(h) * r * 0.55f, cy - (float) Math.cos(h) * r * 0.55f);
        p.line(hourColor, 4, 0, cy, (float) Math.sin(m) * r * 0.82f, cy - (float) Math.cos(m) * r * 0.82f);
        p.line(secColor, 2, 0, cy, (float) Math.sin(s) * r * 0.85f, cy - (float) Math.cos(s) * r * 0.85f);
        p.oval(secColor, 0, cy, 4, 4);
    }

    public static String time(Now n) {
        int h = n.hour;
        if (!n.h24) { h = h % 12; if (h == 0) h = 12; }
        return h + ":" + (n.minute < 10 ? "0" : "") + n.minute;
    }

    private static void clock(Pen p, int era, boolean digital, Now n) {
        String s = time(n);
        if (digital) {
            if (era == 0) {   // flip clock
                p.round(0xFFD9772B, -68, -100, 136, 90, 20); p.rect(INK, -45, -12, 90, 8);
                String[] half = s.split(":");
                for (int k = 0; k < 2; k++) {
                    float x = -56 + k * 60;
                    p.round(0xFF17171B, x, -85, 52, 58, 6);
                    p.text(0xFFF5F2E8, half[k], x + 26, -42, 38, Pen.ROUND);
                    p.line(0xFF000000, 2, x, -56, x + 52, -56);
                }
            } else {
                int[] shell = {0, 0xFF3A2A20, 0xFF5B4BB7, 0xFFC5CAD3, 0xFFF2F2F2};
                int[] glass = {0, 0xFF140505, 0xFF9DB98A, 0xFF0D2A66, 0xFF16161C};
                int[] digit = {0, 0xFFFF3B30, 0xFF1D2A18, 0xFF7FD4FF, 0xFFFFFFFF};
                p.round(shell[era], -68, -96, 136, 80, era == 2 ? 30 : era == 4 ? 14 : 8);
                p.round(glass[era], -56, -84, 112, 54, 6);
                p.text(digit[era], s, 0, -44, 36, era == 4 ? Pen.FANCY : Pen.ROUND);
                if (era == 2) { p.oval(0xFFFFD60A, -40, -96, 14, 8); p.oval(0xFFFF6FB5, 40, -96, 14, 8); }
            }
            return;
        }
        if (era == 0) {   // sunburst
            for (int k = 0; k < 16; k++) {
                double a = k * Math.PI / 8;
                float len = k % 2 == 0 ? 58 : 46;
                p.line(0xFFC9973F, 5, 0, -55, (float) Math.sin(a) * len, -55 - (float) Math.cos(a) * len);
            }
            p.oval(0xFF7A4A21, 0, -55, 32, 32); p.oval(0xFFF6E7C1, 0, -55, 26, 26);
            hands(p, 26, n, INK, 0xFFD9772B);
        } else if (era == 1) {
            p.round(0xFF6E4330, -55, -110, 110, 110, 12); p.round(0xFFC9A04A, -45, -100, 90, 90, 8);
            p.oval(0xFFFFF9EA, 0, -55, 40, 40);
            for (int k = 0; k < 12; k++) { double a = k * Math.PI / 6; p.oval(INK, (float) Math.sin(a) * 33, -55 - (float) Math.cos(a) * 33, 2, 2); }
            hands(p, 38, n, INK, 0xFFC0392B);
        } else if (era == 2) {
            p.oval(0xFF7E3FC7, 0, -55, 55, 55); p.oval(0xFFFFFFFF, 0, -55, 44, 44);
            int[] c = {0xFFFF453A, 0xFFFFD60A, 0xFF32D74B, 0xFF0A84FF};
            for (int k = 0; k < 4; k++) { double a = k * Math.PI / 2; p.oval(c[k], (float) Math.sin(a) * 34, -55 - (float) Math.cos(a) * 34, 7, 7); }
            hands(p, 40, n, INK, 0xFFFF3EA5);
        } else if (era == 3) {
            p.oval(0xFF8E96A3, 0, -55, 55, 55); p.oval(0xFFD8DEE8, 0, -55, 48, 48); p.oval(0xFF2D5BD0, 0, -55, 40, 40);
            for (int k = 0; k < 12; k++) { double a = k * Math.PI / 6; p.line(0xFFFFFFFF, 3, (float) Math.sin(a) * 32, -55 - (float) Math.cos(a) * 32, (float) Math.sin(a) * 37, -55 - (float) Math.cos(a) * 37); }
            hands(p, 38, n, 0xFFFFFFFF, 0xFF6EE7FF);
        } else {
            p.oval(0xFF2B2B35, 0, -55, 52, 52); p.oval(0xFFFAFAFA, 0, -55, 48, 48);
            for (int k = 0; k < 4; k++) { double a = k * Math.PI / 2; p.line(INK, 3, (float) Math.sin(a) * 37, -55 - (float) Math.cos(a) * 37, (float) Math.sin(a) * 45, -55 - (float) Math.cos(a) * 45); }
            hands(p, 45, n, INK, 0xFFFF6B4A);
        }
    }

    private static void car(Pen p, int v) {
        int[] c = {0xFFE53935, 0xFF1E88E5, 0xFFFFC107, 0xFF43A047};
        p.round(c[v], -40, -74, 78, 40, 18);
        p.round(0xFFCDEBFF, -30, -67, 27, 23, 7); p.round(0xFFCDEBFF, 3, -67, 27, 23, 7);
        p.round(c[v], -75, -50, 150, 34, 16);
        p.oval(0xFFFFF6B0, 70, -38, 6, 7); p.oval(0xFFFF8A80, -71, -38, 4, 7);
        for (int k = -1; k <= 1; k += 2) { p.oval(INK, k * 45, -18, 19, 19); p.oval(0xFFD0D4DC, k * 45, -18, 8, 8); }
    }

    // ---------------- the toy telephone screen (1000 x 600) ----------------

    public static final String KEYS = "123456789*0#";

    public static float[] keyAt(int k) { return new float[]{300 + (k % 3) * 82, 250 + (k / 3) * 78}; }

    /** x, y, w, h of contact button n. */
    public static float[] contactAt(int n) { return new float[]{640, 92 + n * 98, 330, 84}; }

    public static void phone(Pen p, String[] names, int key, String display, boolean lifted, float t) {
        p.rect(0xFFBFE6FF, 0, 0, 1000, 600);
        p.round(0xFF9CA3B8, 70, 92, 540, 495, 46);
        p.round(0xFFE4E6EE, 70, 78, 540, 490, 46);
        float hx = lifted ? 20 : 100, hy = lifted ? 30 : 95;
        for (int k = 0; k < 24; k++) {   // curly cord
            float y = hy + 390 + k * 3.6f, x = hx + 40 - (float) Math.sin(k / 24f * Math.PI) * 55;
            p.oval(0xFFBFC4D4, x + (k % 2) * 8, y, 17, 9);
        }
        p.round(0xFFF4F5F9, hx + 14, hy + 20, 82, 360, 40);
        p.round(0xFFF4F5F9, hx, hy, 125, 120, 52);
        p.round(0xFFF4F5F9, hx, hy + 285, 125, 130, 52);
        p.line(0xFFD3D6E2, 6, hx + 55, hy + 130, hx + 55, hy + 270);
        p.round(0xFF2F62E0, 280, 105, 210, 100, 45);
        p.round(0xFF15171F, 318, 122, 134, 46, 12);
        p.text(0xFFFF453A, display, 385, 156, 32, Pen.ROUND);
        p.text(0xFFFFFFFF, "Pip Phone", 385, 196, 24, Pen.FANCY);
        for (int k = 0; k < 12; k++) {
            float[] a = keyAt(k);
            p.oval(0xFFB9BECF, a[0], a[1] + 4, 34, 31);
            p.oval(k == key ? 0xFFFFE066 : 0xFFFFFFFF, a[0], a[1], 34, 31);
            p.text(0xFF2D3A8C, String.valueOf(KEYS.charAt(k)), a[0], a[1] + 12, 34, Pen.ROUND);
        }
        for (int k = 0; k < 6; k++) p.oval(0xFFB9BECF, 555, 145 + k * 62, 17, 17);
        p.text(0xFF2D3A8C, "My People", 805, 70, 42, Pen.TITLE);
        int[] c = {0xFFFF6FB5, 0xFFFF8A2A, 0xFF3DBB56, 0xFF2F9BE0, 0xFF8A4FE0};
        for (int n = 0; n < 5; n++) {
            float[] a = contactAt(n);
            boolean has = names[n] != null && names[n].length() > 0;
            p.round(has ? c[n] : 0xFFD5DDE8, a[0], a[1], a[2], a[3], 30);
            p.oval(0xFFFFFFFF, a[0] + 45, a[1] + 42, 27, 27);
            p.text(has ? c[n] : 0xFF9AA5B5, String.valueOf(n + 1), a[0] + 45, a[1] + 53, 32, Pen.ROUND);
            p.text(has ? 0xFFFFFFFF : 0xFF7C889A, has ? names[n] : "empty", a[0] + 195, a[1] + 55, 36, Pen.ROUND);
        }
    }
}
