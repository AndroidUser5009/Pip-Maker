package com.pipmaker.app;

import java.util.Random;

/** The physics of Falling Chip, on a board 9 wide and 11 tall. */
public final class Plinko {
    public static final float WIDTH = 9, HEIGHT = 11, PEG = 0.08f, CHIP = 0.3f;
    public static final int[] STARS = {1, 3, 5, 2, 10, 2, 5, 3, 1};
    public static final int ROWS = 9;

    public float x, y, vx, vy;
    public boolean falling;
    /** True for the step in which a peg was struck. */
    public boolean bumped;
    private float time, low, lowSince;
    private final Random random;

    public Plinko(Random r) { random = r; }

    // every other row also has a bumper on each wall, so chips can't slide straight down the sides
    public static int pegs(int row) { return row % 2 == 0 ? 8 : 9; }
    public static float pegX(int row, int i) {
        if (row % 2 == 0) return 1f + i;
        return i == 0 ? 0.15f : i == 8 ? WIDTH - 0.15f : 0.5f + i;
    }
    public static float pegY(int row) { return 1.8f + row; }

    public void drop(float from) {
        x = Math.max(CHIP, Math.min(WIDTH - CHIP, from)) + (random.nextFloat() - 0.5f) * 0.06f;
        y = 0.5f;
        vx = vy = 0;
        time = 0;
        low = y;
        lowSince = 0;
        falling = true;
    }

    /** Moves on by dt seconds; returns the slot the chip landed in, or -1 while it is still falling. */
    public int step(float dt) {
        bumped = false;
        if (!falling) return -1;
        int n = Math.max(1, (int) Math.ceil(dt / (1 / 240f)));
        float h = dt / n;
        for (int s = 0; s < n; s++) {
            time += h;
            vy += 14 * h;
            x += vx * h;
            y += vy * h;
            if (x < CHIP) { x = CHIP; vx = Math.abs(vx) * 0.5f; }
            if (x > WIDTH - CHIP) { x = WIDTH - CHIP; vx = -Math.abs(vx) * 0.5f; }
            for (int row = 0; row < ROWS; row++) {
                float py = pegY(row);
                if (Math.abs(y - py) > 1) continue;
                for (int i = 0; i < pegs(row); i++) bounce(pegX(row, i), py);
            }
            if (y > low + 0.05f) { low = y; lowSince = time; }
            if (time - lowSince > 1.2f) {   // resting somewhere: give it a flick
                vx += (x < WIDTH / 2 ? 1 : -1) * (0.6f + random.nextFloat());
                vy -= 1.5f;
                lowSince = time;
            }
            if (y >= HEIGHT - CHIP || time > 20) {
                falling = false;
                y = HEIGHT - CHIP;
                return Math.max(0, Math.min(STARS.length - 1, (int) x));
            }
        }
        return -1;
    }

    private void bounce(float px, float py) {
        float dx = x - px, dy = y - py, reach = CHIP + PEG;
        float d2 = dx * dx + dy * dy;
        if (d2 >= reach * reach) return;
        float d = (float) Math.sqrt(d2);
        if (d < 0.001f) { dx = 0.001f; dy = -0.001f; d = 0.0014f; }
        float nx = dx / d, ny = dy / d;
        x = px + nx * reach;
        y = py + ny * reach;
        float into = vx * nx + vy * ny;
        if (into >= 0) return;
        vx -= 1.55f * into * nx;
        vy -= 1.55f * into * ny;
        vx += (random.nextFloat() - 0.5f) * 0.9f;   // so no two drops are alike
        if (into < -1) bumped = true;
    }
}
