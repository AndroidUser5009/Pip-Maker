package com.pipmaker.app;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Talk to your Pip: chat, hear yourself in a squeaky voice, or clap together. */
public class TalkActivity extends BaseActivity implements VoiceBox.Stage {
    private final Handler handler = new Handler();
    private Painter painter;
    private PipView view;
    private VoiceBox voice;
    private boolean resumed, listeningForWords;
    private Ui.Button chatButton, copyButton, talkButton;
    private TextView bubble, status;
    private View meter;
    private SpeechRecognizer words;   // only ever the on-device kind

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        painter = new Painter();
        view = new PipView(this, painter);
        view.renderer.stage = true;
        choosePip();
        voice = new VoiceBox(this, this);
        if (state != null) voice.copyMe = state.getBoolean("copy");

        LinearLayout root = Ui.box(this, false);
        root.setBackgroundColor(0xFFDDF1FF);
        LinearLayout left = Ui.box(this, true), right = Ui.box(this, true);
        left.addView(button(Icons.HOME, "Home", new Runnable() { public void run() { finish(); } }), Ui.weight(true));
        chatButton = button(Icons.CHAT, "Chat", new Runnable() { public void run() { mode(false); } });
        copyButton = button(Icons.RECORD_VOICE_OVER, "Copy me", new Runnable() { public void run() { mode(true); } });
        left.addView(chatButton, Ui.weight(true));
        left.addView(copyButton, Ui.weight(true));
        Ui.Button askMe = button(Icons.FAVORITE, "Ask me", new Runnable() { public void run() { pipAsks(); } });
        askMe.tint = 0xFFFF4D6D;
        left.addView(askMe, Ui.weight(true));

        if (onDeviceWords()) {
            talkButton = button(Icons.MIC, "Talk", new Runnable() { public void run() { hearWords(); } });
            talkButton.tint = 0xFFFF4D6D;
            right.addView(talkButton, Ui.weight(true));
        }
        right.addView(ask(Icons.WAVING_HAND, "Hi", "hello"), Ui.weight(true));
        right.addView(ask(Icons.MOOD, "Joke", "joke"), Ui.weight(true));
        right.addView(ask(Icons.MUSIC_NOTE, "Sing", "sing"), Ui.weight(true));
        right.addView(button(Icons.CHAT, "Say", new Runnable() { public void run() { say(); } }), Ui.weight(true));

        FrameLayout stage = new FrameLayout(this);
        stage.addView(view);
        bubble = Ui.text(this, "", 24, Pen.FANCY);
        bubble.setBackgroundColor(0xEEFFFFFF);
        int pad = Ui.dp(this, 10);
        bubble.setPadding(pad, pad, pad, pad);
        bubble.setVisibility(View.INVISIBLE);
        stage.addView(bubble, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
        LinearLayout bottom = Ui.box(this, true);
        bottom.setGravity(Gravity.CENTER_HORIZONTAL);
        meter = new View(this);
        meter.setBackgroundColor(0xFF3DBB56);
        meter.setScaleX(0);
        bottom.addView(meter, new LinearLayout.LayoutParams(Ui.dp(this, 160), Ui.dp(this, 10)));
        status = Ui.text(this, "", 18, Pen.ROUND);
        bottom.addView(status);
        stage.addView(bottom, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        answers = Ui.box(this, true);
        stage.addView(answers, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));

        root.addView(left, new LinearLayout.LayoutParams(Ui.dp(this, 92), -1));
        root.addView(stage, Ui.weight(false));
        root.addView(right, new LinearLayout.LayoutParams(Ui.dp(this, 92), -1));
        setContentView(root);
        refresh();
        Ui.popIn(root);
        // ask for the microphone once; after that the Chat button asks, not every visit
        if (voice.allowed() || !askedForMic) {
            askedForMic = true;
            voice.setOn(true);
        }
        if (state == null) {
            handler.postDelayed(greet, 900);
        }
    }

    private static boolean askedForMic;
    private LinearLayout answers;
    private int asking = -1, lastAsked = -1, chats;

    private final Runnable greet = new Runnable() {
        public void run() {
            voice.say(new Replies.Reply("Hi, " + Profile.name(TalkActivity.this) + "!", Pose.WAVE));
        }
    };

    private final Runnable askSoon = new Runnable() { public void run() { pipAsks(); } };

    /** The Pip asks about a favorite; the answers are buttons, so every device and age can reply. */
    private void pipAsks() {
        handler.removeCallbacks(askSoon);
        if (listeningForWords) return;
        int q;
        do q = new Random().nextInt(Questions.count()); while (q == lastAsked);
        asking = lastAsked = q;
        answers.removeAllViews();
        String[] all = Questions.choices(q);
        LinearLayout row = null;
        for (int i = 0; i < all.length; i++) {
            if (i % 4 == 0) {
                row = Ui.box(this, false);
                answers.addView(row, new LinearLayout.LayoutParams(-1, Ui.dp(this, 52)));
            }
            final String choice = all[i];
            row.addView(button(Icons.FAVORITE, choice, new Runnable() {
                public void run() { answered(choice); }
            }), Ui.weight(false));
        }
        voice.say(new Replies.Reply(Questions.question(q), Pose.WAVE));
    }

    private void answered(String choice) {
        if (asking < 0) return;
        int q = asking;
        asking = -1;
        answers.removeAllViews();
        Profile.prefs(this).edit().putString("like_" + Questions.key(q), choice).commit();
        voice.say(new Replies.Reply(Questions.react(q, choice), Pose.HOP));
    }

    /** Everything said or typed to the Pip in words comes through here. */
    private void hear(String words) {
        int bad = WordFilter.check(words);
        if (bad != WordFilter.OK) {
            Ui.play(Ui.NOPE);
            voice.say(new Replies.Reply(bad == WordFilter.RUDE ? WordFilter.NO_NO : WordFilter.NO_PRIVATE, Pose.NONO));
            return;
        }
        if (asking >= 0) {
            String choice = Questions.match(asking, words);
            if (choice != null) { answered(choice); return; }
        }
        asking = -1;
        answers.removeAllViews();
        int q = Questions.recall(words);
        if (q >= 0) {
            String like = Profile.prefs(this).getString("like_" + Questions.key(q), null);
            voice.say(new Replies.Reply(like == null ? "I don't know yet. Tap Ask me!"
                    : "Your favorite " + Questions.key(q) + " is " + like + "!", Pose.GIGGLE));
            return;
        }
        voice.say(Replies.to(words));
        if (++chats % 3 == 0) handler.postDelayed(askSoon, 6000);
    }

    /** Safe chat for everyone; typing too for ages 6 to 8. */
    private void say() {
        final String[] safe = {"Hello!", "How are you?", "Tell me a joke.", "Sing to me!", "Let's dance!",
                "What's your name?", "I love you!", "Good night!", "I'm happy!", "I'm sad.", "I need help."};
        final boolean type = Profile.canType(this);
        String[] items = new String[safe.length + (type ? 1 : 0)];
        if (type) items[0] = "Type my own words...";
        System.arraycopy(safe, 0, items, type ? 1 : 0, safe.length);
        ask("Say something to your Pip").setItems(items, new android.content.DialogInterface.OnClickListener() {
            public void onClick(android.content.DialogInterface d, int w) {
                if (type && w == 0) type();
                else hear(safe[w - (type ? 1 : 0)].replace("I need help.", "help me"));
            }
        }).show();
    }

    private void type() {
        final android.widget.EditText in = new android.widget.EditText(this);
        in.setSingleLine(true);
        in.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        in.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(100)});
        ask("Type to your Pip").setView(in)
                .setPositiveButton("Say it", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        String s = in.getText().toString().trim();
                        if (s.length() > 0) hear(s);
                    }
                }).setNegativeButton("Back", null).show();
    }

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private Ui.Button ask(int icon, String label, final String topic) {
        return button(icon, label, new Runnable() {
            public void run() { if (!listeningForWords) voice.say(Replies.to(topic)); }
        });
    }

    /** The Pip from the house or gallery; a surprise one if there is none yet. */
    private void choosePip() {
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
    }

    private void mode(boolean copy) {
        voice.copyMe = copy;
        if (!voice.allowed()) voice.askForMic();
        else if (!voice.isOn()) voice.setOn(true);
        refresh();
    }

    private void refresh() {
        chatButton.chosen = !voice.copyMe;
        copyButton.chosen = voice.copyMe;
        chatButton.invalidate();
        copyButton.invalidate();
        status.setText(!voice.allowed() ? "The microphone is off. The buttons still work!"
                : voice.copyMe ? "Say something, or clap!"
                : talkButton != null ? "Tap Talk to chat, or clap!" : "Talk or clap. I listen to how you sound!");
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        if (voice.allowed()) voice.setOn(true);
        else voice.update();
        refresh();
    }

    @Override public void move(int anim) { view.renderer.act(anim); }
    @Override public void talk(long ms) { view.renderer.talk(ms); }
    @Override public boolean busy() { return listeningForWords; }
    @Override public void level(float level) { meter.setScaleX(Math.min(1, level * 2.5f)); }
    @Override public void micBroken() { status.setText("The microphone isn't working right now."); }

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

    /** The recogniser can go silent without ever answering; don't stay stuck. */
    private final Runnable giveUp = new Runnable() {
        public void run() {
            if (!listeningForWords) return;
            if (words != null) words.cancel();
            wordsDone(null);
        }
    };

    // ---------------- words, only on devices that understand them offline (Android 12+) ----------------

    private boolean onDeviceWords() {
        if (Build.VERSION.SDK_INT < 31) return false;
        try {   // newer than the build tools, so looked up by name
            return (Boolean) SpeechRecognizer.class.getMethod("isOnDeviceRecognitionAvailable", android.content.Context.class)
                    .invoke(null, this);
        } catch (Exception e) {
            return false;
        }
    }

    private void hearWords() {
        if (!voice.allowed()) { voice.askForMic(); return; }
        if (listeningForWords) return;
        voice.copyMe = false;
        refresh();
        listeningForWords = true;
        voice.release();
        Music.rest(this, true);
        try {
            if (words == null) {
                words = (SpeechRecognizer) SpeechRecognizer.class
                        .getMethod("createOnDeviceSpeechRecognizer", android.content.Context.class).invoke(null, this);
                words.setRecognitionListener(new Words());
            }
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US");
            status.setText("I'm listening...");
            words.startListening(i);
            handler.postDelayed(giveUp, 12000);
        } catch (Exception e) {
            wordsDone(null);
        }
    }

    private void wordsDone(String heard) {
        listeningForWords = false;
        handler.removeCallbacks(giveUp);
        Music.rest(this, false);
        if (!resumed) return;
        refresh();
        voice.update();
        if (heard != null) hear(heard);
        else show("I didn't catch that. Try again!");
    }

    private final class Words implements RecognitionListener {
        public void onResults(Bundle b) {
            ArrayList<String> l = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
            wordsDone(l == null || l.isEmpty() ? null : l.get(0));
        }
        public void onError(int error) { if (listeningForWords) wordsDone(null); }
        public void onReadyForSpeech(Bundle b) { }
        public void onBeginningOfSpeech() { }
        public void onRmsChanged(float db) { meter.setScaleX(Math.max(0, Math.min(1, db / 10))); }
        public void onBufferReceived(byte[] b) { }
        public void onEndOfSpeech() { }
        public void onPartialResults(Bundle b) { }
        public void onEvent(int type, Bundle b) { }
    }

    // ---------------- lifecycle: the microphone is only ever on while this screen is showing ----------------

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        view.onResume();
        voice.resume();
        refresh();
    }

    @Override
    protected void onPause() {
        super.onPause();
        resumed = false;
        listeningForWords = false;
        Music.rest(this, false);
        voice.pause();
        if (words != null) words.cancel();
        handler.removeCallbacksAndMessages(null);
        bubble.setVisibility(View.INVISIBLE);
        view.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("copy", voice.copyMe);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (words != null) words.destroy();
        voice.destroy();
    }
}
