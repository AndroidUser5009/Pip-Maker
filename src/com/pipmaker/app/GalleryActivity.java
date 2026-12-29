package com.pipmaker.app;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.util.List;

public class GalleryActivity extends BaseActivity implements VoiceBox.Stage, BaseActivity.Tumbler {
    @Override
    public void tumble() {
        if (pips.isEmpty()) return;
        view.renderer.act(Pose.TUMBLE);
        for (int i = 0; i < strip.getChildCount(); i++) {   // the little pictures tip over too
            final View v = strip.getChildAt(i);
            v.animate().rotation(i % 2 == 0 ? -90 : 90).setStartDelay(i % 8 * 40).setDuration(350);
            handler.postDelayed(new Runnable() {
                public void run() { v.animate().rotation(0).setStartDelay(0).setDuration(400); }
            }, 1900);
        }
    }

    private VoiceBox voice;
    private Ui.Button mic;
    private TextView bubble;
    private final android.os.Handler handler = new android.os.Handler();

    private Painter painter;
    private PipView view;
    private List<File> pips;
    private int current;
    private LinearLayout strip;
    private TextView empty;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        painter = new Painter();
        view = new PipView(this, painter);
        view.renderer.stage = true;
        view.renderer.autoSpin = true;
        if (state != null) current = state.getInt("current");

        voice = new VoiceBox(this, this);
        LinearLayout root = Ui.box(this, true);
        root.setBackgroundColor(0xFFBFE6FF);
        LinearLayout middle = Ui.box(this, false);
        LinearLayout left = Ui.box(this, true), right = Ui.box(this, true);
        left.addView(button(Icons.HOME, "Home", new Runnable() { public void run() { finish(); } }), Ui.weight(true));
        Ui.Button house = button(Icons.COTTAGE, "House", new Runnable() { public void run() { openHouse(); } });
        house.tint = 0xFFFF8A2A;
        left.addView(house, Ui.weight(true));
        left.addView(button(Icons.CHEVRON_LEFT, "", new Runnable() { public void run() { show(current - 1); } }), Ui.weight(true));
        Ui.Button bye = button(Icons.DELETE, "Bye-bye", new Runnable() { public void run() { askDelete(); } });
        bye.tint = 0xFF777788;
        right.addView(bye, Ui.weight(true));
        Ui.Button dance = button(Icons.MUSIC_NOTE, "Dance", new Runnable() {
            public void run() { view.renderer.act(Pose.DANCE); Ui.play(Ui.TUNE); }
        });
        dance.tint = 0xFF8A4FE0;
        right.addView(dance, Ui.weight(true));
        mic = button(Icons.MIC, "Voice", new Runnable() {
            public void run() {
                if (pips.isEmpty()) return;
                voice.step(mic);
                view.renderer.autoSpin = !voice.isOn();   // face the child while chatting
                if (voice.isOn()) view.renderer.yaw = 0;
            }
        });
        mic.tint = 0xFFFF4D6D;
        right.addView(mic, Ui.weight(true));
        right.addView(button(Icons.CHEVRON_RIGHT, "", new Runnable() { public void run() { show(current + 1); } }), Ui.weight(true));

        FrameLayout stage = new FrameLayout(this);
        stage.addView(view);
        empty = Ui.text(this, "No Pips yet.\nGo make one!", 30, Pen.TITLE);
        empty.setBackgroundColor(0xFFDDF1FF);
        stage.addView(empty);
        bubble = Ui.text(this, "", 20, Pen.FANCY);
        bubble.setBackgroundColor(0xEEFFFFFF);
        bubble.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        bubble.setVisibility(View.INVISIBLE);
        stage.addView(bubble, new FrameLayout.LayoutParams(-1, -2, android.view.Gravity.TOP));

        middle.addView(left, new LinearLayout.LayoutParams(Ui.dp(this, 84), -1));
        middle.addView(stage, Ui.weight(false));
        middle.addView(right, new LinearLayout.LayoutParams(Ui.dp(this, 84), -1));
        root.addView(middle, Ui.weight(true));

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        strip = Ui.box(this, false);
        scroll.addView(strip);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, Ui.dp(this, 72)));
        setContentView(root);
        reload();
        Ui.popIn(root);
    }

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private void openHouse() {
        if (pips.isEmpty()) return;
        String name = pips.get(current).getName();
        Store.homes(this).edit().putString("last", name).commit();
        go(new Intent(this, RoomActivity.class).putExtra("pip", name));
    }

    private void reload() {
        pips = Store.list(this);
        strip.removeAllViews();
        for (int i = 0; i < pips.size(); i++) {
            final int n = i;
            ImageView v = new ImageView(this);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = Tier.high ? 1 : 2;
            v.setImageBitmap(BitmapFactory.decodeFile(Store.thumb(pips.get(i)).getPath(), o));
            v.setContentDescription("Pip " + (i + 1));
            int pad = Ui.dp(this, 4);
            v.setPadding(pad, pad, pad, pad);
            v.setOnClickListener(new View.OnClickListener() {
                public void onClick(View x) { Ui.play(Ui.CLICK); show(n); }
            });
            strip.addView(v, new LinearLayout.LayoutParams(Ui.dp(this, 72), Ui.dp(this, 72)));
        }
        empty.setVisibility(pips.isEmpty() ? View.VISIBLE : View.GONE);
        if (!pips.isEmpty()) show(Math.min(current, pips.size() - 1));
    }

    private void show(int i) {
        if (pips.isEmpty()) return;
        current = (i + pips.size()) % pips.size();
        File f = pips.get(current);
        synchronized (painter) {
            if (Store.read(f, painter.pixels)) painter.dirty = true;
            else painter.clear();
        }
        view.renderer.showFace = !Store.isPhoto(f);
        view.renderer.yaw = 0;
        view.renderer.act(Pose.WAVE);
        for (int k = 0; k < strip.getChildCount(); k++) {
            strip.getChildAt(k).setBackgroundColor(k == current ? 0xFFFFE066 : 0);
        }
    }

    private void askDelete() {
        if (pips.isEmpty()) return;
        ask("Say bye-bye to this Pip?")
                .setPositiveButton("Yes, bye", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Ui.play(Ui.POOF);
                        Store.delete(GalleryActivity.this, pips.get(current));
                        reload();
                    }
                }).setNegativeButton("No, keep!", null).show();
    }

    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); out.putInt("current", current); }
    @Override protected void onResume() { super.onResume(); view.onResume(); voice.resume(); }

    @Override
    protected void onPause() {
        super.onPause();
        voice.pause();
        handler.removeCallbacksAndMessages(null);
        bubble.setVisibility(View.INVISIBLE);
        for (int i = 0; i < strip.getChildCount(); i++) strip.getChildAt(i).setRotation(0);
        view.onPause();
    }

    @Override protected void onDestroy() { super.onDestroy(); voice.destroy(); }

    @Override
    public void onRequestPermissionsResult(int code, String[] names, int[] results) { voice.update(); }

    @Override public void move(int anim) { view.renderer.act(anim); }
    @Override public void talk(long ms) { view.renderer.talk(ms); }
    @Override public boolean busy() { return false; }
    @Override public void level(float level) { mic.iconScale = 1 + level * 0.6f; mic.invalidate(); }
    @Override public void micBroken() { show("The microphone isn't working right now."); }

    @Override
    public void show(String text) {
        bubble.setText(text);
        bubble.setVisibility(View.VISIBLE);
        handler.removeCallbacks(hide);
        handler.postDelayed(hide, 2500 + text.length() * 50L);
    }

    private final Runnable hide = new Runnable() {
        public void run() { bubble.setVisibility(View.INVISIBLE); }
    };
}
