package com.pipmaker.app;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Safe chat: pick a person, pick a ready-made message. Sent as ordinary carrier texts. */
public class MailActivity extends BaseActivity {
    private LinearLayout inbox;
    private VoiceBox voice;
    private final Handler handler = new Handler();

    private final BroadcastReceiver arrived = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            // the mailbox receiver runs separately; give it a moment to file the message
            handler.postDelayed(new Runnable() { public void run() { fill(); } }, 800);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        voice = new VoiceBox(this, new VoiceBox.Stage() {   // only used to read mail aloud
            public void move(int anim) { }
            public void talk(long ms) { }
            public void show(String text) { }
            public void level(float level) { }
            public void micBroken() { }
            public boolean busy() { return true; }
        });
        LinearLayout root = Ui.box(this, false);
        root.setBackgroundColor(0xFFBFE6FF);
        LinearLayout bar = Ui.box(this, true);
        bar.addView(button(Icons.HOME, "Back", new Runnable() { public void run() { finish(); } }), Ui.weight(true));
        Ui.Button write = button(Icons.MAIL, "Write", new Runnable() { public void run() { pickPerson(); } });
        write.tint = 0xFF2FA84F;
        bar.addView(write, Ui.weight(true));
        bar.addView(button(Icons.LOCK, "Grown-ups", new Runnable() {
            public void run() {
                Gate.open(MailActivity.this, new Runnable() {
                    public void run() { go(new Intent(MailActivity.this, ParentActivity.class)); }
                });
            }
        }), Ui.weight(true));
        root.addView(bar, new LinearLayout.LayoutParams(Ui.dp(this, 92), -1));
        ScrollView scroll = new ScrollView(this);
        inbox = Ui.box(this, true);
        int pad = Ui.dp(this, 12);
        inbox.setPadding(pad, pad, pad, pad);
        scroll.addView(inbox);
        root.addView(scroll, Ui.weight(false));
        setContentView(root);
        Ui.popIn(bar);
    }

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private void fill() {
        inbox.removeAllViews();
        inbox.addView(Ui.text(this, "My Mailbox", 30, Pen.TITLE));
        JSONArray all = Mail.all(this);
        if (all.length() == 0) {
            inbox.addView(Ui.text(this, Gate.prefs(this).getBoolean("messages", false)
                    ? "No letters yet. Tap Write!" : "Ask a grown-up to switch on messages.", 20, Pen.ROUND));
        }
        for (int i = all.length() - 1; i >= 0; i--) {
            JSONObject m = all.optJSONObject(i);
            if (m == null) continue;
            boolean in = m.optBoolean("in");
            final String line = (in ? m.optString("who") + " says: " : "To " + m.optString("who") + ": ") + m.optString("text");
            TextView t = Ui.text(this, line, 20, Pen.ROUND);
            t.setBackgroundColor(in ? 0xFFFFFFFF : 0xFFDFF5D8);
            int pad = Ui.dp(this, 10);
            t.setPadding(pad, pad, pad, pad);
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { voice.read(line); }   // tap to hear it
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = Ui.dp(this, 8);
            inbox.addView(t, lp);
        }
        Mail.read(this);
    }

    private void pickPerson() {
        SharedPreferences p = Gate.prefs(this);
        if (!p.getBoolean("messages", false)) { tell("Ask a grown-up to switch on messages."); return; }
        final List<Integer> who = new ArrayList<Integer>();
        List<String> names = new ArrayList<String>();
        for (int i = 0; i < 5; i++) {
            if (p.getString("number" + i, "").length() > 0) {
                who.add(i);
                names.add(p.getString("name" + i, "Friend"));
            }
        }
        if (who.isEmpty()) { tell("Ask a grown-up to add your people."); return; }
        ask("Who is it for?").setItems(names.toArray(new String[0]), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) { pickKind(who.get(w)); }
        }).show();
    }

    private void pickKind(final int person) {
        if (!Profile.canType(this)) { pickPhrase(person); return; }
        ask("How do you want to write?").setItems(new String[]{"Ready-made words", "Type my own"},
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        if (w == 0) pickPhrase(person);
                        else type(person, "");
                    }
                }).show();
    }

    private void type(final int person, String start) {
        final android.widget.EditText in = new android.widget.EditText(this);
        in.setText(start);
        in.setSingleLine(true);
        in.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        in.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        in.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(100)});
        final String name = Gate.prefs(this).getString("name" + person, "Friend");
        ask("A letter for " + name).setView(in)
                .setPositiveButton("Send!", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        final String text = in.getText().toString().trim();
                        if (text.length() == 0) return;
                        int bad = WordFilter.check(text);
                        if (bad == WordFilter.OK) { send(person, text); return; }
                        String no = bad == WordFilter.RUDE ? WordFilter.NO_NO : WordFilter.NO_PRIVATE;
                        Ui.play(Ui.NOPE);
                        voice.read(no);
                        ask(no).setPositiveButton("Fix it", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d2, int x) { type(person, text); }
                        }).setNegativeButton("Never mind", null).show();
                    }
                }).setNegativeButton("Back", null).show();
    }

    private void pickPhrase(final int person) {
        ask("What do you want to say?").setItems(Mail.PHRASES, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, final int w) {
                String name = Gate.prefs(MailActivity.this).getString("name" + person, "Friend");
                voice.read(Mail.PHRASES[w]);
                ask("Send \"" + Mail.PHRASES[w] + "\" to " + name + "?")
                        .setPositiveButton("Send!", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d2, int x) { send(person, Mail.PHRASES[w]); }
                        }).setNegativeButton("No", null).show();
            }
        }).show();
    }

    private void send(int person, String text) {
        SharedPreferences p = Gate.prefs(this);
        String number = p.getString("number" + person, ""), name = p.getString("name" + person, "Friend");
        int limit = p.getInt("textLimit", 5);
        int used = PhoneActivity.today().equals(p.getString("textDay", "")) ? p.getInt("texts", 0) : 0;
        if (limit > 0 && used >= limit) { tell("That's all the letters for today!"); return; }
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY)) {
            tell("This device can't send texts.");
            return;
        }
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            tell("A grown-up needs to allow texting first.");
            return;
        }
        try {
            SmsManager.getDefault().sendTextMessage(number, null, text, null, null);
        } catch (RuntimeException e) {
            tell("The letter couldn't be sent.");
            return;
        }
        p.edit().putString("textDay", PhoneActivity.today()).putInt("texts", used + 1).commit();
        Mail.add(this, name, text, false);
        Ui.play(Ui.YAY);
        fill();
    }

    private void tell(String s) {
        Ui.play(Ui.NOPE);
        ask(s).setPositiveButton("OK", null).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        voice.resume();
        fill();
        registerReceiver(arrived, new IntentFilter("android.provider.Telephony.SMS_RECEIVED"),
                "android.permission.BROADCAST_SMS", null);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(arrived);
        handler.removeCallbacksAndMessages(null);
        voice.pause();
    }

    @Override protected void onDestroy() { super.onDestroy(); voice.destroy(); }
}
