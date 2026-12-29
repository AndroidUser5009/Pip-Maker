package com.pipmaker.app;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.util.List;
import java.util.Random;

/** Dance along: a tune, the words, and a Pip doing the moves. */
public class SongsActivity extends BaseActivity {
    private final Handler handler = new Handler();
    private Painter painter;
    private PipView view;
    private TextView words;
    private MediaPlayer player;
    private int song = -1, line;
    private final Ui.Button[] buttons = new Ui.Button[SongBook.TITLES.length];

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        painter = new Painter();
        view = new PipView(this, painter);
        view.renderer.stage = true;
        List<File> pips = Store.list(this);
        File chosen = pips.isEmpty() ? null : pips.get(0);
        String last = Store.homes(this).getString("last", null);
        for (File f : pips) if (f.getName().equals(last)) chosen = f;
        if (chosen != null && Store.read(chosen, painter.pixels)) {
            view.renderer.showFace = !Store.isPhoto(chosen);
            painter.dirty = true;
        } else {
            painter.random(new Random().nextInt(Traits.TOTAL));
        }

        LinearLayout root = Ui.box(this, true);
        root.setBackgroundColor(0xFFDDF1FF);
        FrameLayout stage = new FrameLayout(this);
        stage.addView(view);
        words = Ui.text(this, "Pick a song!", 24, Pen.FANCY);
        words.setBackgroundColor(0xEEFFFFFF);
        words.setPadding(Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6));
        stage.addView(words, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
        root.addView(stage, Ui.weight(true));
        LinearLayout row = Ui.box(this, false), second = Ui.box(this, false);
        row.addView(new Ui.Button(this, Icons.HOME, "Back", null, new Runnable() { public void run() { finish(); } }),
                Ui.weight(false));
        for (int i = 0; i < buttons.length; i++) {
            final int n = i;
            buttons[i] = new Ui.Button(this, Icons.MUSIC_NOTE, SongBook.TITLES[i], null, new Runnable() {
                public void run() { if (song == n) end("Pick a song!"); else start(n); }
            });
            buttons[i].tint = 0xFF8A4FE0;
            (i < 5 ? row : second).addView(buttons[i], Ui.weight(false));
        }
        second.addView(new android.view.View(this), Ui.weight(false));   // lines the two rows up
        root.addView(row, new LinearLayout.LayoutParams(-1, Ui.dp(this, 64)));
        root.addView(second, new LinearLayout.LayoutParams(-1, Ui.dp(this, 64)));
        setContentView(root);
        Ui.popIn(root);
    }

    private void start(int n) {
        end("");
        try {
            player = MediaPlayer.create(getApplicationContext(), SongBook.TRACKS[n]);
        } catch (RuntimeException e) {
            player = null;
        }
        if (player == null) {
            words.setText("That song won't play on this device.");
            return;
        }
        float v = Settings.music;   // muting music in Settings mutes songs too
        player.setVolume(v, v);
        player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            public void onCompletion(MediaPlayer m) { end("Great dancing, " + Profile.name(SongsActivity.this) + "!"); }
        });
        song = n;
        line = -1;
        buttons[n].chosen = true;
        buttons[n].invalidate();
        words.setText(v > 0 ? "Ready..." : "Music is turned off in Settings.");
        player.start();
        follow.run();
    }

    private final Runnable follow = new Runnable() {
        private long moved;

        public void run() {
            if (player == null) return;
            int at = player.getCurrentPosition();
            int[] starts = SongBook.AT[song];
            boolean fresh = false;
            while (line + 1 < starts.length && at >= starts[line + 1]) { line++; fresh = true; }
            if (line >= 0) {
                int move = SongBook.MOVES[song][line];
                long now = android.os.SystemClock.uptimeMillis();
                if (fresh) words.setText(SongBook.WORDS[song][line]);
                // claps play once per line; other moves keep going until the line ends
                if (fresh || move < Pose.CLAP && now - moved > Pose.length(move) * 1000) {
                    view.renderer.act(move > Pose.CLAP ? Pose.CLAP + 3 : move);
                    moved = now;
                }
            }
            handler.postDelayed(this, 60);
        }
    };

    private void end(String say) {
        handler.removeCallbacksAndMessages(null);
        if (player != null) player.release();
        player = null;
        if (song >= 0) {
            buttons[song].chosen = false;
            buttons[song].invalidate();
        }
        song = -1;
        words.setText(say);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Music.rest(this, true);   // the song takes the place of the background tune
        view.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        end("Pick a song!");
        Music.rest(this, false);
        view.onPause();
    }
}
