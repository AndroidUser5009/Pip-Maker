package com.pipmaker.app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Tips for grown-ups, behind the PIN or sum. */
public class ParentGuideActivity extends BaseActivity {
    private static final String[][] PAGES = {
        {"Getting started", "Settings (gear, top right) > Player changes your child's name and age. Set a 4-digit PIN "
            + "under Calls & mail; until you do, a sum protects grown-up areas. Write your PIN down: if you forget it, "
            + "clearing the app's data resets it but also erases every Pip."},
        {"Playing together", "Ask your child to tell you about their Pip: its name, its colors, who lives in its house. "
            + "Take turns in Copy the Pip. In Block Sorting, count the stars or blocks out loud. Dance to a song "
            + "together, or ask why they picked a favorite."},
        {"Tricks to show your child", "Tap a Pip to make it move. Clap near a listening Pip and it claps back. Shake the "
            + "device and the Pips tumble (hold it with both hands, over a bed or sofa). Secret: on the home screen, tap "
            + "the top right corner 3 times, then the bottom left corner 4 times."},
        {"Chat", "Ages 4 and 5 use ready-made words. Ages 6 to 8 may also type. A word filter blocks many unkind words "
            + "and private details, but no filter catches everything. The Pip's replies are written in advance; it does "
            + "not understand your child, and it is not a safety monitor. Talk with your child about anything that worries them."},
        {"Mailbox and phone", "Both are off until you add contacts and allow them, and both use your carrier plan, so "
            + "charges may apply. Letters also stay in your normal texting app. Read along now and then. This toy phone is "
            + "not for emergencies: teach your child how to call for help on a real phone."},
        {"Screen time", "Settings > Time limits sets minutes per day and a bedtime. When time is up, the approved phone "
            + "and mailbox still work. A child who changes the device clock could get round the limits."},
        {"Keeping them in the app", "On Android 5 and up you can use screen pinning (search for it in your device "
            + "settings) so your child stays in Pip Maker."},
        {"Privacy", "Pip Maker has no internet permission. Pips, pictures and answers stay on this device. The microphone "
            + "is used only while a Pip is listening, and nothing is recorded to a file."},
        {"If something isn't working", "No listening: allow the microphone in the device's app permissions. Texting "
            + "blocked on Android 13 and up: Settings > Apps > Pip Maker > menu > Allow restricted settings. Running "
            + "slowly: Settings > Effects > Fewer. No song sound: turn up the Music slider and the device volume."},
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout list = Ui.box(this, true);
        int pad = Ui.dp(this, 20);
        list.setPadding(pad, pad, pad, pad);
        list.addView(Ui.text(this, "Parents Guide", 32, Pen.TITLE));
        for (String[] page : PAGES) {
            TextView t = Ui.text(this, page[0], 20, Pen.ROUND);
            t.setGravity(android.view.Gravity.LEFT);
            t.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 4));
            list.addView(t);
            TextView b = new TextView(this);
            b.setText(page[1]);
            b.setTextSize(15);
            b.setTextColor(0xFF333344);
            list.addView(b);
        }
        Button back = new Button(this);
        back.setText("Back");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        list.addView(back);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFFFFFF);
        scroll.addView(list);
        setContentView(scroll);
    }
}
