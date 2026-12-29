package com.pipmaker.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

/** The Pip House: decorate a home for a saved Pip, or visit a special one. */
public class RoomActivity extends BaseActivity implements RoomView.Listener, VoiceBox.Stage, BaseActivity.Tumbler {
    @Override public void tumble() { if (view != null) view.tumble(); }
    private VoiceBox voice;
    private Ui.Button mic, mail;
    private RoomView view;
    private Painter painter;
    private String pip;
    private int special = -1;
    private boolean visitor;   // reached through the secret knock: nothing saved yet
    private LinearLayout categories, choices;
    private View drawer;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        painter = new Painter();
        pip = getIntent().getStringExtra("pip");
        visitor = pip == null;
        boolean face = true;
        Room room;
        if (visitor) {
            special = getIntent().getIntExtra("special", 0);
            painter.special(special);
            room = Room.special(special);
        } else {
            File skin = new File(new File(getFilesDir(), "pips"), pip);
            if (!Store.read(skin, painter.pixels)) { finish(); return; }
            face = !Store.isPhoto(skin);
            special = Store.special(skin);
            // special Pips keep their own ready-made homes
            room = special >= 0 ? Room.special(special) : Room.load(Store.homes(this).getString(pip, null));
        }
        view = new RoomView(this, room, painter, face, this);
        view.locked = special >= 0;
        voice = new VoiceBox(this, this);

        FrameLayout root = new FrameLayout(this);
        root.addView(view);
        LinearLayout bar = Ui.box(this, true);
        bar.addView(button(Icons.HOME, "Back", new Runnable() { public void run() { finish(); } }), size());
        if (special < 0) {
            Ui.Button add = button(Icons.ADD, "Things", new Runnable() { public void run() { toggle(); } });
            add.tint = 0xFF2FA84F;
            bar.addView(add, size());
            bar.addView(button(Icons.FORMAT_PAINT, "Wall", new Runnable() {
                public void run() { view.room.wall = (view.room.wall + 1) % Room.WALLS; Ui.play(Ui.FILL); changed(); }
            }), size());
            bar.addView(button(Icons.LAYERS, "Floor", new Runnable() {
                public void run() { view.room.floor = (view.room.floor + 1) % Room.FLOORS; Ui.play(Ui.PLACE); changed(); }
            }), size());
        }
        if (visitor) {
            Ui.Button keep = button(Icons.FAVORITE, "Keep", new Runnable() { public void run() { keep(); } });
            keep.tint = 0xFFFF4D6D;
            bar.addView(keep, size());
        }
        mail = button(Icons.MAIL, "Mail", new Runnable() {
            public void run() { go(new Intent(RoomActivity.this, MailActivity.class)); }
        });
        mail.tint = 0xFF2F9BE0;
        bar.addView(mail, size());
        mic = button(Icons.MIC, "Voice", new Runnable() { public void run() { voice.step(mic); } });
        mic.tint = 0xFFFF4D6D;
        bar.addView(mic, size());
        root.addView(bar, new FrameLayout.LayoutParams(-2, -2, Gravity.LEFT | Gravity.TOP));
        if (special >= 0) {
            TextView name = Ui.text(this, "\u2605 " + Traits.SPECIALS[special] + " \u2605", 34, Pen.TITLE);
            name.setBackgroundColor(0xDDFFFFFF);
            name.setPadding(Ui.dp(this, 20), Ui.dp(this, 4), Ui.dp(this, 20), Ui.dp(this, 4));
            root.addView(name, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_HORIZONTAL | Gravity.TOP));
        } else {
            root.addView(drawer(), new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        }
        setContentView(root);
        Ui.popIn(bar);
        if (visitor) view.party();
    }

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private LinearLayout.LayoutParams size() {
        int h = getResources().getDisplayMetrics().heightPixels;
        int s = Math.min(Ui.dp(this, 68), h / 6);
        return new LinearLayout.LayoutParams(s, s);
    }

    /** Catalogue: kinds along the bottom row, styles above. */
    private View drawer() {
        LinearLayout box = Ui.box(this, true);
        box.setBackgroundColor(0xEEFFFFFF);
        HorizontalScrollView a = new HorizontalScrollView(this), b = new HorizontalScrollView(this);
        choices = Ui.box(this, false);
        categories = Ui.box(this, false);
        a.addView(choices);
        b.addView(categories);
        box.addView(a);
        box.addView(b);
        for (int k = 1; k < Room.NAMES.length; k++) categories.addView(thumb(k, k == Room.CLOCK ? 2 : k == Room.TV ? 1 : 0,
                Room.NAMES[k], false), new LinearLayout.LayoutParams(Ui.dp(this, 76), Ui.dp(this, 68)));
        box.setVisibility(View.GONE);
        drawer = box;
        return box;
    }

    private void toggle() {
        boolean show = drawer.getVisibility() != View.VISIBLE;
        drawer.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            Ui.play(Ui.WHOOSH);
            drawer.setTranslationY(Ui.dp(this, 160));
            drawer.animate().translationY(0).setDuration(250);
            if (choices.getChildCount() == 0) styles(Room.FRIDGE);
        }
    }

    private void styles(int kind) {
        choices.removeAllViews();
        for (int v = 0; v < Room.VARIANTS[kind]; v++) {
            String label = "";
            if (kind == Room.FRIDGE || kind == Room.TV) label = Room.ERAS[v];
            if (kind == Room.CLOCK) label = Room.ERAS[v / 2] + (v % 2 == 0 ? " hands" : v == 1 ? " flip" : " digital");
            choices.addView(thumb(kind, v, label, true), new LinearLayout.LayoutParams(Ui.dp(this, 96), Ui.dp(this, 84)));
        }
    }

    private View thumb(final int kind, final int variant, final String label, final boolean add) {
        Thumb t = new Thumb(this, kind, variant, label);
        t.setContentDescription(Room.NAMES[kind] + " " + label);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (add) add(kind, variant);
                else if (Room.VARIANTS[kind] == 1) add(kind, 0);
                else { Ui.play(Ui.CLICK); styles(kind); }
            }
        });
        return t;
    }

    private void add(int kind, int variant) {
        int limit = Tier.high ? 30 : 16;
        if (view.room.items.size() >= limit) {
            Ui.play(Ui.NOPE);
            Toast.makeText(this, "The house is full! Drag something to the bin first.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (kind == Room.PHONE) for (Room.Item i : view.room.items) if (i.kind == kind) {
            Ui.play(Ui.NOPE);
            Toast.makeText(this, "This house already has a phone!", Toast.LENGTH_SHORT).show();
            return;
        }
        // drop new things at a slightly different spot each time
        float x = 250 + (view.room.items.size() * 137) % 500;
        float y = Room.onWall(kind) ? 220 : kind == Room.RUG ? 560 : 470;
        view.room.add(kind, variant, x, y);
        Ui.play(Ui.PLACE);
        drawer.setVisibility(View.GONE);
        changed();
    }

    private void keep() {
        boolean ok = Store.save(this, painter.pixels, "_s" + special, Thumbs.make(painter, true));
        Ui.play(ok ? Ui.YAY : Ui.NOPE);
        view.say(ok ? "I'm in your gallery!" : "No room to save");
        if (ok) view.party();
    }

    @Override
    public void changed() {
        if (special < 0 && pip != null) Store.homes(this).edit().putString(pip, view.room.save()).apply();
        view.invalidate();
    }

    @Override public void phone() { go(new Intent(this, PhoneActivity.class)); }

    @Override int music() { return Music.HOUSE; }

    @Override
    protected void onResume() {
        super.onResume();
        if (view == null) return;
        voice.resume();
        int n = Mail.unread(this);
        mail.label = n > 0 ? n + " new!" : "Mail";
        mail.chosen = n > 0;
        mail.invalidate();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (view == null) return;
        voice.pause();
        changed();
    }

    @Override protected void onDestroy() { super.onDestroy(); if (voice != null) voice.destroy(); }

    @Override
    public void onRequestPermissionsResult(int code, String[] names, int[] results) { voice.update(); }

    @Override public void mailbox() { go(new Intent(this, MailActivity.class)); }
    @Override public void move(int anim) { view.pose(anim); }
    @Override public void talk(long ms) { view.talk(ms); }
    @Override public void show(String text) { view.say(text); }
    @Override public boolean busy() { return false; }
    @Override public void level(float level) { mic.iconScale = 1 + level * 0.6f; mic.invalidate(); }
    @Override public void micBroken() { view.say("The microphone isn't working."); }

    private static final class Thumb extends View {
        private final int kind, variant;
        private final String label;
        private final AndroidPen pen;

        Thumb(Context c, int kind, int variant, String label) {
            super(c);
            this.kind = kind; this.variant = variant; this.label = label;
            pen = new AndroidPen(c);
            setSoundEffectsEnabled(false);
        }

        @Override
        protected void onDraw(Canvas c) {
            pen.canvas = c;
            float w = getWidth(), h = getHeight();
            pen.round(0xFFDDF1FF, 4, 4, w - 8, h - 8, h * 0.18f);
            float text = label.length() > 0 ? h * 0.22f : 0;
            float iw = Art.width(kind, variant) * 1.05f, ih = Art.height(kind, variant) * 1.05f;
            float s = Math.min((w - 14) / iw, (h - 14 - text) / ih);
            Art.Now n = new Art.Now();
            n.hour = 10; n.minute = 10; n.second = 30;
            pen.push(w / 2, (h - text) / 2 + ih * s / 2, s);
            Art.item(pen, new Room.Item(kind, variant, 0, 0), n);
            pen.pop();
            if (text > 0) pen.text(0xFF2D3A8C, label, w / 2, h - 9, label.length() > 7 ? text * 0.8f : text, Pen.ROUND);
        }
    }
}
