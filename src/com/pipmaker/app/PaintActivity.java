package com.pipmaker.app;

import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class PaintActivity extends BaseActivity implements PipView.Tools, BaseActivity.Tumbler {
    @Override public void tumble() { if (!view.anyPainting()) view.renderer.act(Pose.TUMBLE); }   // not mid-stroke
    static final String PHOTO = "photo";

    // red, orange, yellow, green, sky, blue, purple, pink, brown, black, gray, white
    private static final int[] SOLID = {0xFFEF3B3B, 0xFFFF8A2A, 0xFFFFDD33, 0xFF3DBB56, 0xFF5CCBF5, 0xFF2F62E0,
            0xFF8A4FE0, 0xFFFF6FB5, 0xFF8B5A2B, 0xFF222222, 0xFF9AA0A8, 0xFFFFFFFF};
    private static final int[][] GRADIENTS = {
            {0xFFEF3B3B, 0xFFFF8A2A, 0xFFFFDD33, 0xFF3DBB56, 0xFF2F62E0, 0xFF8A4FE0},   // rainbow
            {0xFFFFDD33, 0xFFFF8A2A, 0xFFFF5FA2},                                       // sunset
            {0xFFB8F3FF, 0xFF2FB7E0, 0xFF1F3FA8},                                       // ocean
            {0xFFD8F56B, 0xFF3DBB56, 0xFF14633A},                                       // forest
            {0xFFFF9AD5, 0xFFB77BFF, 0xFF6FD3FF},                                       // candy
    };

    private Painter painter;
    private PipView view;
    private boolean photo, fromPhoto, bucket, big;
    private int[] colors = {SOLID[0]};
    private int lastSolid = SOLID[0], beforeSolid = SOLID[2];
    private final List<Ui.Button> swatches = new ArrayList<Ui.Button>();
    private Ui.Button brushButton, bucketButton, sizeButton, mix;

    @Override int music() { return Music.PAINT; }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        fromPhoto = getIntent().getBooleanExtra(PHOTO, false);
        photo = state != null ? state.getBoolean(PHOTO) : fromPhoto;
        painter = new Painter();
        painter.undoSteps = Tier.high ? 10 : 3;
        // a new photo replaces the draft; otherwise carry on where we left off
        boolean fresh = state == null && getIntent().hasExtra("face");
        if (fresh) {
            painter.makeFromPhoto(getIntent().getIntArrayExtra("face"), getIntent().getIntExtra("size", 0),
                    getIntent().getIntExtra("skin", 0), getIntent().getIntExtra("hair", 0),
                    getIntent().getIntExtra("shirt", 0));
        } else if (Store.read(Store.draft(this, fromPhoto), painter.pixels)) {
            painter.dirty = true;
        }

        view = new PipView(this, painter);
        view.setTools(this);
        view.renderer.showFace = !photo;

        LinearLayout root = Ui.box(this, false);
        root.setBackgroundColor(0xFFBFE6FF);

        brushButton = button(Icons.BRUSH, "Brush", new Runnable() { public void run() { bucket = false; refresh(); } });
        bucketButton = button(Icons.FORMAT_COLOR_FILL, "Fill", new Runnable() { public void run() { bucket = true; refresh(); } });
        sizeButton = button(Icons.CIRCLE, "Big", new Runnable() { public void run() { big = !big; bucket = false; refresh(); } });
        Ui.Button undo = button(Icons.UNDO, "Oops", new Runnable() {
            public void run() { if (painter.undo()) Ui.play(Ui.UNDO); }
        });
        Ui.Button dice = button(Icons.CASINO, "Surprise", new Runnable() { public void run() { surprise(); } });
        Ui.Button turn = button(Icons.ROTATE_RIGHT, "Turn", new Runnable() { public void run() { view.renderer.yaw += 45; } });
        Ui.Button dance = button(Icons.MUSIC_NOTE, "Dance", new Runnable() {
            public void run() { view.renderer.act(Pose.DANCE); Ui.play(Ui.TUNE); }
        });
        Ui.Button fresh2 = button(Icons.ADD_CIRCLE, "New", new Runnable() { public void run() { askNew(); } });
        Ui.Button home = button(Icons.HOME, "Home", new Runnable() { public void run() { finish(); } });
        Ui.Button save = button(Icons.FAVORITE, "Keep", new Runnable() { public void run() { save(); } });
        dice.tint = 0xFF8A4FE0; dance.tint = 0xFFFF8A2A; save.tint = 0xFFFF4D6D; fresh2.tint = 0xFF2FA84F;
        root.addView(columns(new Ui.Button[]{brushButton, bucketButton, sizeButton, undo, dice},
                new Ui.Button[]{home, turn, dance, fresh2, save}), new LinearLayout.LayoutParams(0, -1, 1.6f));
        root.addView(view, new LinearLayout.LayoutParams(0, -1, 4));

        List<Ui.Button> all = new ArrayList<Ui.Button>();
        for (int c : SOLID) all.add(swatch(new int[]{c}));
        for (int[] g : GRADIENTS) all.add(swatch(g));
        mix = swatch(new int[]{lastSolid, beforeSolid});   // blends the last two colours picked
        mix.setContentDescription("My mix");
        all.add(mix);
        LinearLayout palette = Ui.box(this, false);
        for (int col = 0; col < 3; col++) {
            LinearLayout l = Ui.box(this, true);
            for (int row = 0; row < 6; row++) l.addView(all.get(col * 6 + row), Ui.weight(true));
            palette.addView(l, Ui.weight(false));
        }
        root.addView(palette, new LinearLayout.LayoutParams(0, -1, 1.7f));
        setContentView(root);
        refresh();
        Ui.popIn(root);
    }

    /** A tap for one of 215,000,000 Pips. */
    private void surprise() {
        int n = new java.util.Random().nextInt(Traits.TOTAL);
        painter.checkpoint();
        painter.random(n);
        photo = false;
        view.renderer.showFace = true;
        view.renderer.yaw = 0;
        view.renderer.act(Pose.SPIN);
        Ui.play(Ui.SPARKLE);
        if (toast != null) toast.cancel();
        toast = Toast.makeText(this, "Pip #" + java.text.NumberFormat.getIntegerInstance().format(n + 1L), Toast.LENGTH_SHORT);
        toast.show();
    }

    private Toast toast;
    private long lastBrush;

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private Ui.Button swatch(int[] c) {
        final Ui.Button[] self = new Ui.Button[1];
        self[0] = new Ui.Button(this, Ui.SWATCH, "colour", c, new Runnable() {
            public void run() { pickColor(self[0]); }
        });
        swatches.add(self[0]);
        return self[0];
    }

    private void pickColor(Ui.Button b) {
        colors = b.colors;
        if (b != mix && colors.length == 1 && colors[0] != lastSolid) {
            beforeSolid = lastSolid;
            lastSolid = colors[0];
            mix.colors = new int[]{lastSolid, beforeSolid};
        }
        refresh();
    }

    private LinearLayout columns(Ui.Button[] a, Ui.Button[] b) {
        LinearLayout both = Ui.box(this, false);
        for (Ui.Button[] set : new Ui.Button[][]{a, b}) {
            LinearLayout l = Ui.box(this, true);
            for (Ui.Button x : set) l.addView(x, Ui.weight(true));
            both.addView(l, Ui.weight(false));
        }
        return both;
    }

    private void refresh() {
        brushButton.chosen = !bucket;
        bucketButton.chosen = bucket;
        sizeButton.chosen = big;
        brushButton.invalidate(); bucketButton.invalidate(); sizeButton.invalidate();
        for (Ui.Button s : swatches) { s.chosen = s.colors == colors; s.invalidate(); }
    }

    @Override public boolean isBucket() { return bucket; }
    @Override public float radius() { return big ? 0.20f : 0.09f; }
    @Override public int[] colors() { return colors; }
    @Override
    public void touched() {
        if (bucket) Ui.play(Ui.FILL);
        else if (android.os.SystemClock.uptimeMillis() - lastBrush > 130) {
            lastBrush = android.os.SystemClock.uptimeMillis();
            Ui.play(Ui.BRUSH);
        }
    }

    private void askNew() {
        ask("Start a new Pip?")
                .setPositiveButton("Yes!", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        painter.checkpoint();
                        painter.clear();
                        Ui.play(Ui.POOF);
                        photo = false;
                        view.renderer.showFace = true;
                    }
                }).setNegativeButton("No", null).show();
    }

    private void save() {
        boolean ok;
        synchronized (painter) {
            ok = Store.save(this, painter.pixels, photo ? "_p" : "", Thumbs.make(painter, !photo));
        }
        if (ok) { Ui.play(Ui.YAY); view.renderer.act(Pose.HOP); }
        else Ui.play(Ui.NOPE);
        Toast.makeText(this, ok ? "Your Pip is in the gallery!" : "Couldn't save. Ask a grown-up to free some space.",
                Toast.LENGTH_SHORT).show();
    }

    @Override protected void onResume() { super.onResume(); view.onResume(); }

    @Override
    protected void onPause() {
        super.onPause();
        view.onPause();
        synchronized (painter) {
            Store.write(Store.draft(this, fromPhoto), Store.toBitmap(painter.pixels));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean(PHOTO, photo);
    }
}
