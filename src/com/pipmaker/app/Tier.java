package com.pipmaker.app;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;

/** Newer devices, and roomy older ones (a Galaxy S4, say), get the extra sparkle. */
final class Tier {
    static boolean high;

    static void detect(Context c) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        boolean lowRam = Build.VERSION.SDK_INT >= 19 && am.isLowRamDevice();
        high = !Settings.fewerEffects && !lowRam && (Build.VERSION.SDK_INT >= 26 || am.getMemoryClass() >= 128);
    }
}
