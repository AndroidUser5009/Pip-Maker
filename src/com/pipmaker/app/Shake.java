package com.pipmaker.app;

/** Notices hard shaking (several jolts close together), not walking or gentle tilting. */
public final class Shake {
    private long first = -10000, last = -10000, fired = -10000;
    private int jolts;

    /** Acceleration in m/s\u00b2 and the time in milliseconds; true when the Pips should fall. */
    public boolean feel(float x, float y, float z, long now) {
        if (x * x + y * y + z * z < 21.6f * 21.6f || now - last < 100) return false;   // under 2.2 g
        if (now - first > 1500 || now - last > 600) { first = now; jolts = 0; }
        last = now;
        if (++jolts < 5 || now - fired < 5000) return false;
        fired = now;
        jolts = 0;
        return true;
    }
}
