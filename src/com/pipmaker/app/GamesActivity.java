package com.pipmaker.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Pick a game to play with your Pip. */
public class GamesActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = Ui.box(this, true);
        root.setBackgroundColor(0xFFBFE6FF);
        root.addView(Ui.text(this, "Play with your Pip, " + Profile.name(this) + "!", 30, Pen.TITLE),
                new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout row = Ui.box(this, false);
        row.addView(game(Icons.CIRCLE, "Falling Chip", 0xFFEF3B3B, ChipActivity.class), Ui.weight(false));
        row.addView(game(Icons.LAYERS, "Block Sorting", 0xFF2FA84F, SortingActivity.class), Ui.weight(false));
        row.addView(game(Icons.MOOD, "Copy the Pip", 0xFF8A4FE0, CopyActivity.class), Ui.weight(false));
        row.addView(game(Icons.MUSIC_NOTE, "Dance Songs", 0xFFFF8A2A, SongsActivity.class), Ui.weight(false));
        root.addView(row, new LinearLayout.LayoutParams(-1, 0, 1.6f));
        LinearLayout bottom = Ui.box(this, false);
        bottom.setGravity(android.view.Gravity.CENTER);
        bottom.addView(new Ui.Button(this, Icons.HOME, "Home", null, new Runnable() { public void run() { finish(); } }),
                new LinearLayout.LayoutParams(Ui.dp(this, 90), Ui.dp(this, 72)));
        root.addView(bottom, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        Ui.popIn(root);
    }

    private Ui.Button game(int icon, String label, int tint, final Class<?> c) {
        Ui.Button b = new Ui.Button(this, icon, label, null, new Runnable() {
            public void run() { go(new Intent(GamesActivity.this, c)); }
        });
        b.tint = tint;
        return b;
    }
}
