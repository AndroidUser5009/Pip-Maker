package com.pipmaker.app;

/**
 * Listens to 16 kHz sound in 20 ms frames and tells claps from talking.
 * Pure Java so it can be tested without a device. Nothing is ever stored.
 */
public final class Hearing {
    public static final int RATE = 16000, FRAME = 320;
    private static final int MAX = RATE * 6, PRE = 5;

    public interface Ears {
        /** n claps, reported once the clapping stops. */
        void claps(int n);
        /** A stretch of talking. */
        void speech(short[] sound, int length);
    }

    private final Ears ears;
    private final short[] buf = new short[MAX];
    private final short[][] pre = new short[PRE][FRAME];
    private int preAt, preCount;
    private double floor = 200;

    private boolean inSound;
    private int length, frames, loudFrames, quiet, claps, sinceClap;
    private float level, peak, sharp;

    public Hearing(Ears e) { ears = e; }

    /** 0..1, for the on-screen meter. */
    public float level() { return level; }

    public void reset() {
        inSound = false;
        length = frames = loudFrames = quiet = claps = preCount = preAt = 0;
        level = 0;
    }

    public void frame(short[] s) {
        double sum = 0, diff = 0;
        int top = 0;
        for (int i = 0; i < FRAME; i++) {
            sum += (double) s[i] * s[i];
            if (i > 0) { double d = s[i] - s[i - 1]; diff += d * d; }
            top = Math.max(top, Math.abs(s[i]));
        }
        double rms = Math.sqrt(sum / FRAME);
        level = (float) Math.min(1, rms / 6000);
        double start = Math.max(700, floor * 3.5);
        boolean loud = rms > (inSound ? Math.max(500, floor * 2.2) : start);

        if (claps > 0 && !inSound && ++sinceClap > 35) {   // 0.7 s of quiet: clapping is over
            ears.claps(claps);
            claps = 0;
        }
        if (!inSound) {
            if (!loud) {
                floor = Math.min(2000, floor * 0.95 + rms * 0.05);   // learn the room
                System.arraycopy(s, 0, pre[preAt], 0, FRAME);
                preAt = (preAt + 1) % PRE;
                preCount = Math.min(PRE, preCount + 1);
                return;
            }
            inSound = true;
            length = frames = loudFrames = quiet = 0;
            peak = sharp = 0;
            for (int k = preCount; k > 0; k--) append(pre[(preAt - k + PRE) % PRE]);
            preCount = 0;
        }
        append(s);
        frames++;
        if (loud) {
            quiet = 0;
            loudFrames = frames;
            if (top > peak) {
                peak = top;
                sharp = (float) Math.sqrt(diff / Math.max(1, sum));   // claps are hissy, voices are smooth
            }
        } else {
            quiet++;
        }
        // a clap is loud, hissy and over almost at once
        if (quiet == 5 && loudFrames <= 9 && peak > 6000 && sharp > 0.6f) {
            claps = Math.min(8, claps + 1);
            sinceClap = 0;
            inSound = false;
            return;
        }
        if (quiet >= 30 || length + FRAME > MAX) {
            inSound = false;
            if (loudFrames >= 12) {   // at least a quarter of a second
                claps = 0;
                ears.speech(buf, Math.max(FRAME, length - Math.max(0, quiet - 8) * FRAME));
            }
        }
    }

    private void append(short[] s) {
        if (length + FRAME <= MAX) {
            System.arraycopy(s, 0, buf, length, FRAME);
            length += FRAME;
        }
    }
}
