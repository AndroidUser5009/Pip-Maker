package com.pipmaker.app;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Handler;

import java.util.HashSet;
import java.util.Set;

/** Background tunes. They play while a screen is showing and rest while a Pip is listening. */
final class Music {
    static final int MENU = R.raw.music_menu, PAINT = R.raw.music_paint, HOUSE = R.raw.music_house;
    private static MediaPlayer player;
    private static int playing, screens;
    private static final Set<Object> resting = new HashSet<Object>();
    private static final Handler handler = new Handler();

    static void show(Context c, int track) {
        screens++;
        handler.removeCallbacks(stopSoon);
        if (player != null && playing != track) stop();
        if (player == null) {
            try {
                player = MediaPlayer.create(c.getApplicationContext(), track);
                if (player == null) return;
                player.setLooping(true);
                playing = track;
            } catch (RuntimeException e) {
                player = null;
                return;
            }
        }
        update();
    }

    static void hide() {
        screens = Math.max(0, screens - 1);
        // wait a moment: the next screen may want the same tune to carry on
        if (screens == 0) handler.postDelayed(stopSoon, 700);
    }

    private static final Runnable stopSoon = new Runnable() {
        public void run() { if (screens == 0 && player != null && player.isPlaying()) player.pause(); }
    };

    static void rest(Object who, boolean yes) {
        if (yes) resting.add(who);
        else resting.remove(who);
        update();
    }

    static void update() {
        if (player == null) return;
        float v = Settings.music * 0.6f;
        player.setVolume(v, v);
        boolean want = screens > 0 && resting.isEmpty() && v > 0;
        if (want && !player.isPlaying()) player.start();
        else if (!want && player.isPlaying()) player.pause();
    }

    private static void stop() {
        player.release();
        player = null;
    }
}
